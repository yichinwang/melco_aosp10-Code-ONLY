/************************************************************************
 *                                                                      *
 *                UARTIP.C                                              *
 *            ================                                          *
 *                                                                      *
 *    UARTIP protocol implementation                                    *
 *                                                                      *
 ************************************************************************/
#include "uartip_hal_options.h"

#include "uartip.h"

/*******************************************************************************
*                            Global definitions                                *
*******************************************************************************/

#define THREAD_CONTINUE 1
#define THREAD_STOP 0

#define REQS_QUEUE_SIZE 128

#define UARTIP_READING_POLL_TIMEOUT_MS (1 * SXM_HAL_MILLISEC_PER_SEC) //1 sec

static int sReqNum = 0;
static int sReqNumMax = 0;

#define PTHREAD_MUTEX_DESTROY_TIME_DELAY (100 * SXM_HAL_NANOSEC_PER_MILLISEC)  //100 ms

/*******************************************************************************
*                              Type definitions                                *
*******************************************************************************/

enum MsgTypeWait{
    MSG_TW_COM_HDR,
    MSG_TW_RECV_REP,
    MSG_TW_RECV_REP_DATA
};

enum UartipStateType{
    UARTIP_STATE_OPENING,
    UARTIP_STATE_WORKING,
    UARTIP_STATE_STOPPING,
    UARTIP_STATE_CLOSING
};

enum UartipRequestStateType{
    UARTIP_REQ_STATE_NEW,
    UARTIP_REQ_STATE_WAIT_SENDING,
    UARTIP_REQ_STATE_SENDING,
    UARTIP_REQ_STATE_WAIT_REPLY,
    UARTIP_REQ_STATE_RECEIVING_REPLY,
    UARTIP_REQ_STATE_RECEIVED_REPLY,
    UARTIP_REQ_STATE_DROPPED,
    UARTIP_REQ_STATE_TIMEOUT
};

/* Request object structure */
typedef struct uartip_request_t {
    struct uartip_op_common* common_hdr;
    void* req_hdr;
    void* rep_hdr;
    void* pData;
    enum UartipRequestStateType state;
    pthread_mutex_t state_lock;
    pthread_cond_t  wait_cond;
    struct uartip_request_t* next;
} uartip_request;

/* UART object structure */
typedef struct uartip_uart_attr_t {
    uint8_t uart;
    bool is_configured;
    uartip_request* recv_queue;
    pthread_mutex_t recv_queue_lock;
    uartip_request* send_queue;
    pthread_mutex_t send_queue_lock;
    uartip_request* conf_queue;
    pthread_mutex_t conf_queue_lock;
    struct uartip_uart_attr_t* next;
} uartip_uart_attr;

/* Main UARTIP interface object structure */
typedef struct uartip_obj_t {
    SXE_SOCKET ext_socket_fd;
    SXE_SOCKET loc_pair_socket_fd[2];
    int thread_flag;
    pthread_t rd_thread;
    pthread_t wr_thread;

    uartip_uart_attr* uarts;
    pthread_mutex_t uarts_lock;

    uint32_t seqno;
    pthread_mutex_t seqno_lock;

    enum UartipStateType state;
    int err;
    struct sockaddr_in sockaddr;
} uartip_obj;

/*******************************************************************************
*                            Internal functions                                *
*******************************************************************************/

/*******************************************************************************
*
* Function    : pack_uint32_t
*
* Description : pack (pack = 1) or unpack (pack = 0) word for/from network transfer
*
* Parameters  :
*          1  :  pack - pack (pack = 1) or unpack (pack = 0)
*          2  :  num  - variable for conversion
*
* Returns     :  none
*
*******************************************************************************/
static void pack_uint32_t(int pack, uint32_t *num){
    if(pack){
        *num = htonl(*num);
     } else{
        *num = ntohl(*num);
     }
}

/*******************************************************************************
*
* Function    : pack_uint16_t
*
* Description : pack (pack = 1) or unpack (pack = 0) half-word for/from network transfer
*
* Parameters  :
*          1  :  pack - pack (pack = 1) or unpack (pack = 0)
*          2  :  num  - variable for conversion
*
* Returns     :  none
*
*******************************************************************************/
static void pack_uint16_t(int pack, uint16_t *num){
    if(pack){
        *num = htons(*num);
     } else{
        *num = ntohs(*num);
     }
}

/*******************************************************************************
*
* Function    : send_wrap
*
* Description : Sends data buffer of the specified size to the specified socket
*
* Parameters  :
*          1  :  fd - socket handle
*          2  :  vptr - pointer to the buffer
*          3  :  n - size of the buffer
*
* Returns     :  Number of bytes sent or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
static int send_wrap(SXE_SOCKET fd, const void *vptr, size_t n)
{
#ifdef WIN32
    int      ntail;
#else
    size_t      ntail;
#endif
    int     nwritten;
    const char  *ptr;
    int err = 0;
    int ntry = 0;

    ptr = (char *)vptr;
    ntail = n;

    while (ntail > 0) {
#ifdef WIN32
        WSAPOLLFD pollFds[1];
#else
        struct pollfd pollFds[1];
#endif
        pollFds[0].fd = fd;
        pollFds[0].events = POLLOUT;
        pollFds[0].revents = 0;

        // Check if socket is ready for writing
#ifdef WIN32
        nwritten = WSAPoll(&pollFds[0], 1, SOCKET_READY_TIME_USEC / SXM_HAL_MICROSEC_PER_MILLISEC);
#else
        nwritten = poll(&pollFds[0], 1, SOCKET_READY_TIME_USEC / SXM_HAL_MICROSEC_PER_MILLISEC);
#endif
        if (nwritten > 0) {
            if (pollFds[0].revents & POLLOUT) {
                // Yes, try sending data
                if ((nwritten = (int)send(fd, ptr, ntail, 0)) < 0) {
                    err = errno;
                    SXM_HAL_ERROR_SOCKET("send() call failed", nwritten);

                    switch (err) {
                    case EINTR:
                    case EWOULDBLOCK:
#if (EAGAIN != EWOULDBLOCK)
                    case EAGAIN:
#endif
                    case ENOBUFS:
                        // Temporarily busy, try again
                        nwritten = 0;
                        if (++ntry > MAX_RESEND_ATTEMPTS) {
                            // No more attempts, exit
                            SXM_HAL_ERROR("Max %d attempts to send() failed, let's give up.", ntry);
                            errno = EPIPE;
                            return SXM_HAL_EXIT_FAIL;
                        }
                        break;

                    case ECONNRESET:
                    case EPIPE:
                        errno = EPIPE;
                        return SXM_HAL_EXIT_FAIL;
                        break;

                    case EACCES:
                    case EBADF:
                    case EDESTADDRREQ:
                    case EFAULT:
                    case EINVAL:
                    case EISCONN:
                    case EMSGSIZE:
                    case ENOMEM:
                    case ENOTCONN:
                    case ENOTSOCK:
                    case EOPNOTSUPP:
                    default:
                        errno = EBADFD;
                        return SXM_HAL_EXIT_FAIL;
                        break;
                    }
                }
            }
            else {
                SXM_HAL_ERROR("poll(), has returned error, revents = %d, let's give up.", pollFds[0].revents);
                errno = EPIPE;
                return SXM_HAL_EXIT_FAIL;
            }
        }
        else if (nwritten == 0) {
            // No, exit
            SXM_HAL_ERROR("Timeout in poll(), let's give up.");
            errno = ETIMEDOUT;
            return SXM_HAL_EXIT_FAIL;
        }
        else {
            // Error occured
            err = errno;
            if (err != EINTR) {
                SXM_HAL_ERROR_SOCKET("poll() call failed: result = %d: (%d) %s", nwritten);
                errno = err;
                return SXM_HAL_EXIT_FAIL;
            }
            nwritten = 0;
        }

        ntail -= (size_t)nwritten;
        ptr   += nwritten;
    }
    return (int)(n);
}

/*******************************************************************************
*
* Function    : find_uart_attr
*
* Description : Searches for the specified uart in the list of opened uarts
*
* Parameters  :
*          1  :  begin - pointer to the first element in list
*          2  :  uart - index of the uart
*
* Returns     :  Pointer to the corresponding element or NULL if it could not be found
*
*******************************************************************************/
static uartip_uart_attr* find_uart_attr(uartip_uart_attr* begin, uint8_t uart){
    uartip_uart_attr* pCur = begin;

    while (NULL != pCur){
        if (uart == pCur->uart){
            break;
        }
        pCur = pCur->next;
    }

    return pCur;
}

/*******************************************************************************
*
* Function    : push_uart_attr
*
* Description : Pushes new uart to the list of opened uarts
*
* Parameters  :
*          1  :  begin - pointer to the variable containing pointer to first element in list
*          2  :  new_uart_attr - pointer to the uart being added
*
* Returns     :  Pointer to the new element
*
*******************************************************************************/
static uartip_uart_attr* push_uart_attr(uartip_uart_attr** begin, uartip_uart_attr* new_uart_attr){
    uartip_uart_attr* pEnd = *begin;

    if (NULL != new_uart_attr){
        while (NULL != pEnd){
            if (new_uart_attr->uart == pEnd->uart){
                //object is already exist
                return pEnd;
            }
            if (NULL == pEnd->next){
                break;
            }
            pEnd = pEnd->next;
        }


        if (NULL != pEnd){
            pEnd->next = new_uart_attr;
        }else {
            *begin = new_uart_attr;
        }
    }

    return new_uart_attr;
}
#if 0
/*******************************************************************************
*
* Function    : pop_uart_attr
*
* Description : Pops the specified uart from the list of opened uarts
*
* Parameters  :
*          1  :  begin - pointer to the variable containing pointer to first element in list
*          2  :  uart - index of the uart to pop
*
* Returns     :  Pointer to the popped element
*
*******************************************************************************/
static uartip_uart_attr* pop_uart_attr(uartip_uart_attr** begin, uint8_t uart){
    uartip_uart_attr* pCur = *begin;
    uartip_uart_attr* pPrev = NULL;

    while (NULL != pCur){
        if (uart == pCur->uart){
            if(NULL != pPrev){
                pPrev->next = pCur->next;
            } else{
                *begin = NULL;
            }
            break;
        }
        pPrev = pCur;
        pCur = pCur->next;
    }

    return pCur;
}
/*******************************************************************************
*
* Function    : find_request
*
* Description : Searches for the specified request on the request queue
*
* Parameters  :
*          1  :  begin - pointer to the first element in queue
*          2  :  seqno - sequence number of the request to search
*
* Returns     :  Pointer to the found request or NULL if nothing was found
*
*******************************************************************************/
static uartip_request* find_request(uartip_request* begin, uint32_t seqno){
    uartip_request* pCur = begin;

    while (NULL != pCur){
        if (NULL != pCur->common_hdr && seqno == pCur->common_hdr->seqno){
            break;
        }
        pCur = pCur->next;
    }

    return pCur;
}
#endif
/*******************************************************************************
*
* Function    : push_request
*
* Description : Pushes the specified request to the request queue
*
* Parameters  :
*          1  :  begin - pointer to the first element in queue
*          2  :  new_req - the request to push
*
* Returns     :  Pointer to the pushed request or NULL if request with the same
*                seqno already exists
*
*******************************************************************************/
static uartip_request* push_request(uartip_request** begin, uartip_request* new_req){
    uartip_request* pEnd = *begin;

    if (NULL != new_req){
        while (NULL != pEnd){
            if (pEnd == new_req ||
                ( NULL != pEnd->common_hdr && NULL != new_req->common_hdr &&
                  new_req->common_hdr->seqno == pEnd->common_hdr->seqno )){
                //object is already exist
                return NULL;
            }
            if (NULL == pEnd->next){
                break;
            }
            pEnd = pEnd->next;
        }

        if (NULL != pEnd){
            pEnd->next = new_req;
        }else {
            *begin = new_req;
        }
        
        sReqNum++;
        if(sReqNum > sReqNumMax){
            sReqNumMax = sReqNum;
        }
    }

    return new_req;
}
#if 0
/*******************************************************************************
*
* Function    : pop_request_with_seqno
*
* Description : Pops the request with specified seqno from the request queue
*
* Parameters  :
*          1  :  begin - pointer to the first element in queue
*          2  :  seqno - sequence number of the request to search
*
* Returns     :  Pointer to the found request or NULL if nothing was found
*
*******************************************************************************/
static uartip_request* pop_request_with_seqno(uartip_request** begin, uint32_t seqno){
    uartip_request* pCur = *begin;
    uartip_request* pPrev = NULL;

    while (NULL != pCur){
        if (NULL != pCur->common_hdr && seqno == pCur->common_hdr->seqno){
            if(NULL != pPrev){
                pPrev->next = pCur->next;
            } else{
                *begin = NULL;
            }
            
            sReqNum--;
            
            break;
        }
        pPrev = pCur;
        pCur = pCur->next;
    }

    return pCur;
}
#endif
/*******************************************************************************
*
* Function    : pop_request
*
* Description : Pops the specified request from the request queue
*
* Parameters  :
*          1  :  begin - pointer to the first element in queue
*          2  :  req - the request to pop
*
* Returns     :  Pointer to the found request or NULL if nothing was found
*
*******************************************************************************/
static uartip_request* pop_request(uartip_request** begin, uartip_request* req){
    uartip_request* pCur = *begin;
    uartip_request* pPrev = NULL;

    while (NULL != pCur){
        if (req == pCur){
            if(NULL != pPrev){
                pPrev->next = pCur->next;
            } else{
                *begin = NULL;
            }
            
            sReqNum--;
            
            break;
        }
        pPrev = pCur;
        pCur = pCur->next;
    }

    return pCur;
}

/*******************************************************************************
*
* Function    : find_top_request_in_all_uarts
*
* Description : Searches for the request with specified seqno on the top of
*               all request queues in all registered uarts
*
* Parameters  :
*          1  :  begin - pointer to the first element in uarts list
*          2  :  seqno - sequence number of the request to search
*          3  :  out   - pointer to the variable where the uart containing the 
                         found request will be returned
*
* Returns     :  Pointer to the found request or NULL if nothing was found or
*                found request has timedout
*
*******************************************************************************/
static uartip_request* find_top_request_in_all_uarts(uartip_uart_attr* begin, uint32_t seqno, uartip_uart_attr** out){
    uartip_uart_attr* pUartCur = begin;
    uartip_request* pResult = NULL;

    while (NULL != pUartCur){
        pthread_mutex_lock(&(pUartCur->conf_queue_lock));
        pthread_mutex_lock(&(pUartCur->recv_queue_lock));
        pthread_mutex_lock(&(pUartCur->send_queue_lock));
        if (NULL != pUartCur->recv_queue && seqno == pUartCur->recv_queue->common_hdr->seqno){
            pResult = pUartCur->recv_queue;
            break;
        } else if (NULL != pUartCur->send_queue && seqno == pUartCur->send_queue->common_hdr->seqno){
            pResult = pUartCur->send_queue;
            break;
        } else if (NULL != pUartCur->conf_queue && seqno == pUartCur->conf_queue->common_hdr->seqno){
            pResult = pUartCur->conf_queue;
            break;
        }
        pthread_mutex_unlock(&(pUartCur->conf_queue_lock));
        pthread_mutex_unlock(&(pUartCur->recv_queue_lock));
        pthread_mutex_unlock(&(pUartCur->send_queue_lock));
        pUartCur = pUartCur->next;
    }

    if (NULL == pResult) {
        *out = NULL;
    } else if (UARTIP_REQ_STATE_TIMEOUT == pResult->state){
        pResult = NULL;
        *out = NULL;
    } else {
        *out = pUartCur;
    }

    if (NULL != pUartCur){
        pthread_mutex_unlock(&(pUartCur->conf_queue_lock));
        pthread_mutex_unlock(&(pUartCur->recv_queue_lock));
        pthread_mutex_unlock(&(pUartCur->send_queue_lock));
    }

    return pResult;
}

/*******************************************************************************
*
* Function    : drop_all_requests_for_all_uarts
*
* Description : Cleans all the request queues in all uarts and deletes all the
*               requests they contain
*
* Parameters  :
*          1  :  begin - pointer to the first element in uarts list
*
* Returns     :  None
*
*******************************************************************************/
static void drop_all_requests_for_all_uarts(uartip_uart_attr* begin){
    uartip_uart_attr* pUartCur = begin;
    uartip_request* pCurReq = NULL;
    uartip_request* pTempReq = NULL;

    SXM_HAL_DEBUG("NUMBER OF REQUESTS = %d, MAX = %d", sReqNum, sReqNumMax);
    
    while (NULL != pUartCur){
        pthread_mutex_lock(&(pUartCur->conf_queue_lock));
        pthread_mutex_lock(&(pUartCur->recv_queue_lock));
        pthread_mutex_lock(&(pUartCur->send_queue_lock));

        pCurReq = pUartCur->conf_queue;
        pUartCur->conf_queue = NULL;
        while (NULL != pCurReq){
            pthread_mutex_lock(&(pCurReq->state_lock));
            pTempReq = pCurReq;
            pCurReq = pTempReq->next;
            pTempReq->next = NULL;
            if(UARTIP_REQ_STATE_TIMEOUT != pTempReq->state){
                pTempReq->state = UARTIP_REQ_STATE_DROPPED;
                pthread_cond_signal(&(pTempReq->wait_cond));
            }
            pthread_mutex_unlock(&(pTempReq->state_lock));
        }

        pCurReq = pUartCur->recv_queue;
        pUartCur->recv_queue = NULL;
        while (NULL != pCurReq){
            pthread_mutex_lock(&(pCurReq->state_lock));
            pTempReq = pCurReq;
            pCurReq = pTempReq->next;
            pTempReq->next = NULL;
            if(UARTIP_REQ_STATE_TIMEOUT != pTempReq->state){
                pTempReq->state = UARTIP_REQ_STATE_DROPPED;
                pthread_cond_signal(&(pTempReq->wait_cond));
            }
            pthread_mutex_unlock(&(pTempReq->state_lock));
        }

        pCurReq = pUartCur->send_queue;
        pUartCur->send_queue = NULL;
        while (NULL != pCurReq){
            pthread_mutex_lock(&(pCurReq->state_lock));
            pTempReq = pCurReq;
            pCurReq = pTempReq->next;
            pTempReq->next = NULL;
            if(UARTIP_REQ_STATE_TIMEOUT != pTempReq->state){
                pTempReq->state = UARTIP_REQ_STATE_DROPPED;
                pthread_cond_signal(&(pTempReq->wait_cond));
            }
            pthread_mutex_unlock(&(pTempReq->state_lock));
        }

        pthread_mutex_unlock(&(pUartCur->conf_queue_lock));
        pthread_mutex_unlock(&(pUartCur->recv_queue_lock));
        pthread_mutex_unlock(&(pUartCur->send_queue_lock));

        pUartCur = pUartCur->next;
    }
    
    sReqNum = 0;
}

/*******************************************************************************
*
* Function    : recv_wrap
*
* Description : Receives data from the specified socket
*
* Parameters  :
*          1  :  fd - socket handle
*          2  :  buf - pointer to the buffer to store received data
*          3  :  n - size of the buffer
*          4  :  flags - flags for the recv system call.
*
* Returns     :  Number of bytes received or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
static int recv_wrap(SXE_SOCKET fd, void *buf, size_t n, int flags)
{
    int result = SXM_HAL_EXIT_FAIL;
    int err= 0;
    result = (int)recv(fd, buf, n, flags);

    if (0 == result){
        SXM_HAL_ERROR("recv() call: result = %d, EOF: connection was closed by server", result);
        err = EPIPE;
        goto error;

    } else if (result < 0){
        err = errno;
        SXM_HAL_ERROR_SOCKET("recv() call failed: result = %d: (%d) %s", result);

        switch (err){

        case EWOULDBLOCK:
#if (EAGAIN != EWOULDBLOCK)
        case EAGAIN:
#endif
        case EINTR:
            result = SXM_HAL_EXIT_OK;
            break;

        case ECONNREFUSED:
        case ENOTCONN:
            err = EPIPE;
            goto error;
            break;

        case EFAULT:
        case EBADF:
        case EINVAL:
        case ENOMEM:
        case ENOTSOCK:
        default:
            err = EBADFD;
            goto error;
            break;
        }
    }

    goto success;

    error:
    result = SXM_HAL_EXIT_FAIL;
    SXM_HAL_ERROR_SOCKET("Error", result);
    errno = err;

    success:
    return result;
}

/*******************************************************************************
*
* Function    : complete_request
*
* Description : Lets the waiting thread know the request has been completed
*
* Parameters  :
*          1  :  loc_fd - local socket handle to notify writing thread
*          2  :  pUartAttr - pointer to the uart of the completed request
*          3  :  pReq - pointer to the completed request
*
* Returns     :  SXM_HAL_EXIT_OK in case of success or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
static int complete_request(SXE_SOCKET loc_fd, uartip_uart_attr* pUartAttr, uartip_request* pReq)
{
    int result = SXM_HAL_EXIT_OK;
    int err= 0;
    uartip_request** pQueue = NULL;
    pthread_mutex_t* pMutex = NULL;

    switch (pReq->common_hdr->code&0xFF){
        case UARTIP_OP_CONFIGURE:
            pMutex = &(pUartAttr->conf_queue_lock);
            pQueue = &(pUartAttr->conf_queue);
            break;
        case UARTIP_OP_SEND:
            pMutex = &(pUartAttr->send_queue_lock);
            pQueue = &(pUartAttr->send_queue);
            break;
        case UARTIP_OP_RECV:
            pMutex = &(pUartAttr->recv_queue_lock);
            pQueue = &(pUartAttr->recv_queue);
            break;
        default:
            SXM_HAL_ERROR("unknown code!");
            err = EPIPE;
            goto error;
            break;
    }

    pthread_mutex_lock(pMutex);
    if (pop_request(pQueue, pReq) == NULL){
        SXM_HAL_ERROR("FROM SERVER: request object was not found in queue");
        err = EBADFD;
        goto error;
    }

    pthread_mutex_lock(&(pReq->state_lock));

    pReq->state = UARTIP_REQ_STATE_RECEIVED_REPLY;
    result = pthread_cond_signal(&(pReq->wait_cond));

    pthread_mutex_unlock(&(pReq->state_lock));

    if (0 != result){
        err = result;
        SXM_HAL_ERROR("FROM SERVER: pthread_cond_signal() call failed for uart = %d, seqno = %d",
                    pUartAttr->uart,
                    pReq->common_hdr->seqno);
        err = EBADFD;
        goto error;
    }

    //notify writing thread about changes on uart queues:
    if( send_wrap(loc_fd, &(pUartAttr->uart), sizeof(pUartAttr->uart)) < (int)sizeof(pUartAttr->uart)){
        err = errno;
        goto error;
    }

    pthread_mutex_unlock(pMutex);
    goto success;

error:
    if (NULL != pMutex) {
        pthread_mutex_unlock(pMutex);
    }
    result = SXM_HAL_EXIT_FAIL;
    SXM_HAL_ERROR_SOCKET("Error", result);
    errno = err;

success:
    return result;
}

/*******************************************************************************
*
* Function    : socket_connect
*
* Description : Opens the external socket and inilializes the connection
*
* Parameters  :
*          1  :  pFd - pointer to the main uartip object
*
* Returns     :  SXM_HAL_EXIT_OK in case of success or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
static int socket_connect(uartip_obj* pFd) {
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    int flag = 1;
#ifdef WIN32
    unsigned long arg = 0;
#endif

    //OPEN EXTERNAL TCP SOCKET:
    pFd->ext_socket_fd = socket(AF_INET, SOCK_STREAM, 0);
    if (-1 == pFd->ext_socket_fd) {
        err = errno;
        SXM_HAL_ERROR("AF_INET SOCK_STREAM socket creating failed!");
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    SXM_HAL_DEBUG("ext_socket_fd = %d", pFd->ext_socket_fd);

    result = setsockopt(pFd->ext_socket_fd, IPPROTO_TCP, TCP_NODELAY, (char *)&flag, sizeof(int));
    if (result < 0)
    {   /* Not fatal error, just let us know for debugging */
        err = errno;
        SXM_HAL_ERROR_SOCKET("TCP_NODELAY option setting failed", result);
    }

    // Set non-blocking mode
#ifdef WIN32
    arg = 1;
    result = ioctlsocket(pFd->ext_socket_fd, FIONBIO, &arg);
    if (err < 0)
    {
        SXM_HAL_ERROR_SOCKET("Error ioctlsocket(..., FIONBIO, ...)", err);
        goto error;
    }
#else
    result = fcntl(pFd->ext_socket_fd, F_GETFL, NULL);
    if (result < 0) {
        err = errno;
        SXM_HAL_ERROR_SOCKET("Error fcntl(..., F_GETFL)", result);
        goto error;
    }
    result |= O_NONBLOCK;
    result = fcntl(pFd->ext_socket_fd, F_SETFL, result);
    if (result < 0) {
        err = errno;
        SXM_HAL_ERROR_SOCKET("Error fcntl(..., F_SETFL)", result);
        goto error;
    }
#endif

    //Connect to server
    result = connect(pFd->ext_socket_fd, (struct sockaddr *)&(pFd->sockaddr), sizeof(struct sockaddr));
    if (result < 0)
    {
#ifdef WIN32
        if (WSAGetLastError() == WSAEWOULDBLOCK)
#else
        if (errno == EINPROGRESS) 
#endif
        {
            SXM_HAL_DEBUG("Connection in progress...");
            do {
#ifdef WIN32
                WSAPOLLFD pollFds[1];
#else
                struct pollfd pollFds[1];
#endif
                pollFds[0].fd = pFd->ext_socket_fd;
                pollFds[0].events = POLLOUT;
                pollFds[0].revents = 0;

                // Wait for the socket to become ready for writing
#ifdef WIN32
                result = WSAPoll(&pollFds[0], 1, CONNECTION_TIMEOUT_SEC * SXM_HAL_MILLISEC_PER_SEC);
#else
                result = poll(&pollFds[0], 1, CONNECTION_TIMEOUT_SEC * SXM_HAL_MILLISEC_PER_SEC);
#endif
                if (result < 0) {
                    err = errno;
                    if (err != EINTR) {
                        SXM_HAL_ERROR_SOCKET("Error poll()", result);
                        goto error;
                    }
                }
                else if (result > 0) {
                    if (pollFds[0].revents & POLLOUT) {
                        // Socket selected for write
                        socklen_t lon = sizeof(int);
                        int opt = 0;
#ifdef WIN32
                        result = getsockopt(pFd->ext_socket_fd, SOL_SOCKET, SO_ERROR, (char*)(&opt), &lon); 
#else
                        result = getsockopt(pFd->ext_socket_fd, SOL_SOCKET, SO_ERROR, (void*)(&opt), &lon);
#endif
                        if (result < 0) {
                            err = errno;
                            SXM_HAL_ERROR_SOCKET("Error getsockopt()", result);
                            goto error;
                        }
                        // Check the value returned...
                        if (opt) {
                            SXM_HAL_ERROR("Error in delayed connection: %d", opt);
                            goto error;
                        }
                        SXM_HAL_DEBUG("Socket connected successfully");
                        break;
                    }
                    else {
                        SXM_HAL_ERROR("Error in poll(), revents = %d", pollFds[0].revents);
                        goto error;
                    }
                }
                else {
                    SXM_HAL_ERROR("Timeout in poll() - Cancelling!");
                    goto error;
                }
            } while (1);
        }
        else {
            err = errno;
            SXM_HAL_ERROR_SOCKET("Socket connection failed", result);
            goto error;
        }
    }

    SXM_HAL_DEBUG("Successfully connected to uartip server.");
    goto success;

error:
    SXM_HAL_ERROR_SOCKET("", result);
    result = SXM_HAL_EXIT_FAIL;
    errno = err;

success:
    return result;
}

/*******************************************************************************
*
* Function    : uartip_rd_func
*
* Description : Reading thread function
*
* Parameters  :
*          1  :  arg - pointer to the corresponding uart object
*
* Returns     :  None
*
*******************************************************************************/
static void * uartip_rd_func(void *arg){
    uartip_obj* fd = (uartip_obj*)arg;
    int result = 0;
    enum MsgTypeWait externalSockState = MSG_TW_COM_HDR;
    unsigned int externalSockReceivedBytes = 0;
    struct uartip_op_common commonHdr;
    struct uart_op_recv_reply recvRepHdr;
    int err = 0;
    uartip_request* pReq = NULL;
    uartip_uart_attr* pUartAttr = NULL;

    if (NULL == arg){
        SXM_HAL_ERROR("input parameter arg is NULL");
        return NULL;
    }

    memset(&commonHdr, 0, sizeof(commonHdr));
    memset(&recvRepHdr, 0, sizeof(recvRepHdr));

    while(THREAD_CONTINUE == fd->thread_flag) {

#ifdef WIN32
        WSAPOLLFD pollFds[1];
#else
        struct pollfd pollFds[1];
#endif

        pollFds[0].fd = fd->ext_socket_fd;
        pollFds[0].events = POLLIN;
        pollFds[0].revents = 0;

        err = 0;

#ifdef WIN32
        result = WSAPoll(pollFds, 1, UARTIP_READING_POLL_TIMEOUT_MS);
#else
        result = poll(pollFds, 1, UARTIP_READING_POLL_TIMEOUT_MS);
#endif

        if (0 == result){
            SXM_HAL_DEBUG("poll() call timed out and no file descriptors were ready, continue: timeout = %d msec", UARTIP_READING_POLL_TIMEOUT_MS);
            SXM_HAL_DEBUG("NUMBER OF REQUESTS = %d, MAX = %d", sReqNum, sReqNumMax);
            continue;

        } else if  (result < 0) {
            err = errno;
            SXM_HAL_ERROR_SOCKET("Failed to poll for reading from sockets", result);

            switch(err){
            case EINTR:
                SXM_HAL_DEBUG("Continue...");
                break;
            case EFAULT:
            case EINVAL:
            case ENOMEM:
            default:
                err = EBADFD;
                fd->thread_flag = THREAD_STOP;
                SXM_HAL_DEBUG("THREAD_STOP");
                break;
            }
            continue;
        }

        if (pollFds[0].revents & POLLHUP) {
            SXM_HAL_DEBUG("EXTERNAL SOCKET HANGUP, trying to reconnect...");
#ifdef WIN32
            result = closesocket(fd->ext_socket_fd);
#else
            result = close(fd->ext_socket_fd);
#endif
            if (SXM_HAL_EXIT_OK == result) {
                fd->ext_socket_fd = INVALID_FD;
                result = socket_connect(fd);
                if (SXM_HAL_EXIT_OK != result) {
                    err = errno;
                    SXM_HAL_ERROR_SOCKET("Failed to reconnect socket", result);
                }
            }
            else {
                err = errno;
                SXM_HAL_ERROR_SOCKET("Failed to close socket", result);
            }

            if (SXM_HAL_EXIT_OK != result) {
                err = EPIPE;
                fd->thread_flag = THREAD_STOP;
                SXM_HAL_DEBUG("THREAD_STOP");
            }

            continue;
        }

        if(pollFds[0].revents & (POLLERR | POLLNVAL)){
            SXM_HAL_ERROR("EXTERNAL SOCKET: revents = 0x%x", pollFds[0].revents);
            err = EPIPE;
            fd->thread_flag = THREAD_STOP;
            SXM_HAL_DEBUG("THREAD_STOP");
            continue;
        }

        //READING FROM EXTERNAL SOCKET:
        if(pollFds[0].revents & POLLIN){

            switch(externalSockState){

            case MSG_TW_COM_HDR:
                result = recv_wrap(fd->ext_socket_fd, ((char*)&commonHdr)+externalSockReceivedBytes, sizeof(commonHdr) - externalSockReceivedBytes, 0);
                if (SXM_HAL_EXIT_FAIL == result){
                    err = errno;
                    SXM_HAL_ERROR_SOCKET("recv_wrap() call failed", result);
                    fd->thread_flag = THREAD_STOP;
                    SXM_HAL_DEBUG("THREAD_STOP");
                    continue;

                } else if(sizeof(commonHdr) == ((unsigned int)result + externalSockReceivedBytes)){
                    pReq = NULL;
                    pUartAttr = NULL;

                    UART_PACK_OP_COMMON(UNPACK, &commonHdr);

                    if (UARTIP_VERSION != commonHdr.version){
                        err = EPROTONOSUPPORT;
                        SXM_HAL_ERROR("Protocol version is incorrect! We use ver.=0x%x, but server reply contains ver.=0x%x.", UARTIP_VERSION, commonHdr.version);
                        SXM_HAL_DEBUG("FROM SERVER: reply seqno = %d code = 0x%x.",
                                        commonHdr.seqno,
                                        commonHdr.code);
                        fd->thread_flag = THREAD_STOP;
                        SXM_HAL_DEBUG("THREAD_STOP");
                        continue;
                    }

                    pthread_mutex_lock(&(fd->uarts_lock));
                    pReq = find_top_request_in_all_uarts(fd->uarts, commonHdr.seqno, &pUartAttr);
                    if (NULL != pReq){
                        pthread_mutex_lock(&(pReq->state_lock));
                        pReq->state = UARTIP_REQ_STATE_RECEIVING_REPLY;
                        pthread_mutex_unlock(&(pReq->state_lock));
                    }
                    pthread_mutex_unlock(&(fd->uarts_lock));

                    if (NULL == pReq){
                        err = EBADFD;
                        SXM_HAL_ERROR("find_top_request_in_all_uarts() call failed!");
                        SXM_HAL_DEBUG("FROM SERVER: reply seqno = %d code = 0x%x. AFTER TIMEOUT!",
                                        commonHdr.seqno,
                                        commonHdr.code);
                        fd->thread_flag = THREAD_STOP;
                        SXM_HAL_DEBUG("THREAD_STOP");
                        continue;
                    }

                    switch(commonHdr.code){
                    case (UARTIP_OP_CONFIGURE|UARTIP_OP_FLAG_REPLY):
                    case (UARTIP_OP_SEND|UARTIP_OP_FLAG_REPLY):
                    {
                        if(UARTIP_ST_OK == commonHdr.status){
                            SXM_HAL_DEBUG("FROM SERVER: received REPLY: OK");
                        } else{
                            SXM_HAL_DEBUG("FROM SERVER: received REPLY: NA");
                        }

                        memcpy(pReq->common_hdr, &commonHdr, sizeof(struct uartip_op_common));
                        SXM_HAL_DEBUG("FROM SERVER: reply uart = %d seqno = %d code = 0x%x.",
                                    pUartAttr->uart,
                                    commonHdr.seqno,
                                    commonHdr.code);

                        result = complete_request(fd->loc_pair_socket_fd[0], pUartAttr, pReq);
                        if (SXM_HAL_EXIT_OK != result){
                            err = errno;
                            SXM_HAL_ERROR("FROM SERVER: complete_request() call failed for uart = %d, seqno = %d",
                                        pUartAttr->uart,
                                        commonHdr.seqno);
                            fd->thread_flag = THREAD_STOP;
                            SXM_HAL_DEBUG("THREAD_STOP");
                            continue;
                        }

                        //set next step:
                        externalSockState = MSG_TW_COM_HDR;
                        break;
                    }
                    case (UARTIP_OP_RECV|UARTIP_OP_FLAG_REPLY):
                    {
                        if(UARTIP_ST_OK == commonHdr.status){
                            SXM_HAL_DEBUG("FROM SERVER: received RECV REPLY: OK");

                            memcpy(pReq->common_hdr, &commonHdr, sizeof(struct uartip_op_common));
                            SXM_HAL_DEBUG("FROM SERVER: RECV REPLY uart = %d, seqno = %d, code = 0x%x.",
                                        pUartAttr->uart,
                                        commonHdr.seqno,
                                        commonHdr.code);

                            //set next step:
                            externalSockState = MSG_TW_RECV_REP;

                        } else{
                            SXM_HAL_DEBUG("FROM SERVER: received RECV REPLY: NA");

                            result = complete_request(fd->loc_pair_socket_fd[0], pUartAttr, pReq);
                            if (SXM_HAL_EXIT_OK != result){
                                err = errno;
                                SXM_HAL_ERROR("FROM SERVER: complete_request() call failed for uart = %d, seqno = %d",
                                            pUartAttr->uart,
                                            commonHdr.seqno);
                                fd->thread_flag = THREAD_STOP;
                                SXM_HAL_DEBUG("THREAD_STOP");
                                continue;
                            }

                            //set next step:
                            externalSockState = MSG_TW_COM_HDR;
                        }
                        break;
                    }
                    default:
                        SXM_HAL_ERROR("unknown code");
                        err = EPIPE;
                        fd->thread_flag = THREAD_STOP;
                        SXM_HAL_DEBUG("THREAD_STOP");
                        continue;
                        break;
                    }

                    externalSockReceivedBytes = 0;

                } else if(((unsigned int)result + externalSockReceivedBytes) < sizeof(commonHdr)){
                    externalSockReceivedBytes += (unsigned int)result;
                }
                break;

            case MSG_TW_RECV_REP:
                result = recv_wrap(fd->ext_socket_fd, ((char*)&recvRepHdr)+externalSockReceivedBytes, sizeof(recvRepHdr) - externalSockReceivedBytes, 0);
                if (SXM_HAL_EXIT_FAIL == result){
                    err = errno;
                    SXM_HAL_ERROR_SOCKET("FROM SERVER: recv_wrap() call failed", result);
                    fd->thread_flag = THREAD_STOP;
                    SXM_HAL_DEBUG("THREAD_STOP");
                    continue;

                } else if(sizeof(recvRepHdr) == ((unsigned int)result + externalSockReceivedBytes)){

                    UART_PACK_OP_RECV_REPLY(UNPACK, &recvRepHdr);
                    SXM_HAL_DEBUG("FROM SERVER: received RECV REPLY HDR: uart = %d, len = %d, seqno = %d.",
                                recvRepHdr.uart,
                                recvRepHdr.len,
                                commonHdr.seqno);

                    memcpy(pReq->rep_hdr, &recvRepHdr, sizeof(struct uart_op_recv_reply));

                    if (recvRepHdr.len > 0){
                        SXM_HAL_DEBUG("FROM SERVER: DATA reading...");
                        //set next step:
                        externalSockState = MSG_TW_RECV_REP_DATA;
                    } else{
                        //set next step:
                        externalSockState = MSG_TW_COM_HDR;

                        result = complete_request(fd->loc_pair_socket_fd[0], pUartAttr, pReq);
                        if (SXM_HAL_EXIT_OK != result){
                            err = errno;
                            SXM_HAL_ERROR("FROM SERVER: complete_request() call failed for uart = %d, seqno = %d",
                                        pUartAttr->uart,
                                        commonHdr.seqno);
                            fd->thread_flag = THREAD_STOP;
                            SXM_HAL_DEBUG("THREAD_STOP");
                            continue;
                        }
                    }
                    externalSockReceivedBytes = 0;
                } else if(((unsigned int)result + externalSockReceivedBytes) < sizeof(recvRepHdr)){
                    externalSockReceivedBytes += (unsigned int)result;
                }
                break;

            case MSG_TW_RECV_REP_DATA:
                    SXM_HAL_DEBUG("FROM SERVER: DATA storing to request object...");

                    result = recv_wrap(fd->ext_socket_fd, ((char*)(pReq->pData))+externalSockReceivedBytes, recvRepHdr.len - externalSockReceivedBytes, 0);
                    if (SXM_HAL_EXIT_FAIL == result){
                        err = errno;
                        SXM_HAL_ERROR_SOCKET("recv_wrap() call failed", result);
                        fd->thread_flag = THREAD_STOP;
                        SXM_HAL_DEBUG("THREAD_STOP");
                        continue;

                    }  else if(recvRepHdr.len == ((unsigned int)result + externalSockReceivedBytes)){
                        //set next step:
                        externalSockState = MSG_TW_COM_HDR;
                        externalSockReceivedBytes = 0;

                        result = complete_request(fd->loc_pair_socket_fd[0], pUartAttr, pReq);
                        if (SXM_HAL_EXIT_OK != result){
                            err = errno;
                            SXM_HAL_ERROR("FROM SERVER: complete_request() call failed for uart = %d, seqno = %d",
                                        pUartAttr->uart,
                                        commonHdr.seqno);
                            fd->thread_flag = THREAD_STOP;
                            SXM_HAL_DEBUG("THREAD_STOP");
                            continue;
                        }

                    } else if(((unsigned int)result + externalSockReceivedBytes) < recvRepHdr.len){
                        externalSockReceivedBytes += (unsigned int)result;
                    }
                break;
            }
        }
    }

    if (UARTIP_STATE_CLOSING != fd->state){

        fd->err = err;
        fd->state = UARTIP_STATE_STOPPING;

        pthread_mutex_lock(&(fd->uarts_lock));
        drop_all_requests_for_all_uarts(fd->uarts);
        pthread_mutex_unlock(&(fd->uarts_lock));
    }

    return NULL;

}

/*******************************************************************************
*
* Function    : wr_func
*
* Description : Sends a request to the specified socket
*
* Parameters  :
*          1  :  fd - handle of the socket
*          2  :  pReq - request to send
*
* Returns     :  SXM_HAL_EXIT_OK in case of success or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
static int wr_func(SXE_SOCKET fd, uartip_request* pReq)
{
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    uint32_t size = 0;

    if (NULL == pReq){
        err = EBADFD;
        SXM_HAL_ERROR("input parameter pReq is NULL");
        goto error;
    }

    //COMMON HEADER:
    UART_PACK_OP_COMMON(PACK, pReq->common_hdr);
    result = send_wrap(fd, pReq->common_hdr, sizeof(struct uartip_op_common));
    UART_PACK_OP_COMMON(UNPACK, pReq->common_hdr);
    pReq->common_hdr->status = UARTIP_ST_NA;

    if(result < (int)sizeof(struct uartip_op_common)){
        err = errno;
        SXM_HAL_ERROR("TO SERVER: Could not write common header of request (seqno = %d) to fd = %d",
                    pReq->common_hdr->seqno, fd);
        goto error;
    }

    //REQUEST HEADER:
    switch(pReq->common_hdr->code){
    case (UARTIP_OP_CONFIGURE|UARTIP_OP_FLAG_REQUEST):
        size = sizeof(struct uart_op_configure_request);
        UART_PACK_OP_CONFIGURE_REQUEST(PACK, (struct uart_op_configure_request*)pReq->req_hdr);
        result = send_wrap(fd, pReq->req_hdr, size);
        UART_PACK_OP_CONFIGURE_REQUEST(UNPACK, (struct uart_op_configure_request*)pReq->req_hdr);
        break;
    case (UARTIP_OP_RECV|UARTIP_OP_FLAG_REQUEST):
        size = sizeof(struct uart_op_recv_request);
        UART_PACK_OP_RECV_REQUEST(PACK, (struct uart_op_recv_request*)pReq->req_hdr);
        result = send_wrap(fd, pReq->req_hdr, size);
        UART_PACK_OP_RECV_REQUEST(UNPACK, (struct uart_op_recv_request*)pReq->req_hdr);
        break;
    case (UARTIP_OP_SEND|UARTIP_OP_FLAG_REQUEST):
        size = sizeof(struct uart_op_send_request);
        UART_PACK_OP_SEND_REQUEST(PACK, (struct uart_op_send_request*)pReq->req_hdr);
        result = send_wrap(fd, pReq->req_hdr, size);
        UART_PACK_OP_SEND_REQUEST(UNPACK, (struct uart_op_send_request*)pReq->req_hdr);
        break;
    }
    if(result < (int)size){
        err = errno;
        SXM_HAL_ERROR("TO SERVER: Could not write request header of request (seqno = %d) to fd = %d",
                    pReq->common_hdr->seqno, fd);
        err = EPIPE;
        goto error;
    }

    //DATA:
    if((UARTIP_OP_SEND|UARTIP_OP_FLAG_REQUEST) == pReq->common_hdr->code){
        size = ((struct uart_op_send_request*)pReq->req_hdr)->len;
        result = send_wrap(fd, pReq->pData, size);
        if(result < (int)size){
            err = errno;
            SXM_HAL_ERROR("TO SERVER: Could not write request header of request (seqno = %d) to ext_socket_fd = %d",
                        pReq->common_hdr->seqno, fd);
            goto error;
        }
    }

    SXM_HAL_DEBUG("TO SERVER: sent request seqno = %d code = 0x%x.",
                pReq->common_hdr->seqno,
                pReq->common_hdr->code);


    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR_SOCKET("", result);
    result = SXM_HAL_EXIT_FAIL;
    errno = err;

success:
    return result;
}

/*******************************************************************************
*
* Function    : uartip_wr_func
*
* Description : Writing thread function
*
* Parameters  :
*          1  :  arg - pointer to the corresponding uart object
*
* Returns     :  None
*
*******************************************************************************/
static void * uartip_wr_func(void *arg){
    uartip_obj* fd = (uartip_obj*)arg;
    int result = 0;
    unsigned int localSockReceivedBytes = 0;
    uint8_t uart = 0;
    int err = 0;

    if (NULL == arg){
        SXM_HAL_ERROR("input parameter arg is NULL");
        return NULL;
    }

    while(THREAD_CONTINUE == fd->thread_flag) {

#ifdef WIN32
        WSAPOLLFD pollFds[1];
#else
        struct pollfd pollFds[1];
#endif

        pollFds[0].fd = fd->loc_pair_socket_fd[1];
        pollFds[0].events = POLLIN;
        pollFds[0].revents = 0;

        err = 0;

#ifdef WIN32
        result = WSAPoll(pollFds, 1, UARTIP_READING_POLL_TIMEOUT_MS);
#else
        result = poll(pollFds, 1, UARTIP_READING_POLL_TIMEOUT_MS);
#endif

        if (0 == result){
            SXM_HAL_DEBUG("poll() call timed out and no file descriptors were ready, continue: timeout = %d msec", UARTIP_READING_POLL_TIMEOUT_MS);
            SXM_HAL_DEBUG("NUMBER OF REQUESTS = %d, MAX = %d", sReqNum, sReqNumMax);
            continue;

        } else if  (result < 0) {
            err = errno;
            SXM_HAL_ERROR_SOCKET("Failed to poll for reading from sockets", result);

            switch(err){
            case EINTR:
                SXM_HAL_DEBUG("Continue...");
                break;
            case EFAULT:
            case EINVAL:
            case ENOMEM:
            default:
                err = EBADFD;
                fd->thread_flag = THREAD_STOP;
                SXM_HAL_DEBUG("THREAD_STOP");
                break;
            }
            continue;
        }

        if(pollFds[0].revents & (POLLERR | POLLHUP | POLLNVAL)){
            SXM_HAL_ERROR("LOCAL SOCKET: revents = 0x%x", pollFds[0].revents);
            err = EBADFD;
            fd->thread_flag = THREAD_STOP;
            SXM_HAL_DEBUG("THREAD_STOP");
            continue;
        }

        //READING FROM LOCAL SOCKET:
        if(pollFds[0].revents & POLLIN){

#ifdef WIN32
            result = recv_wrap(fd->loc_pair_socket_fd[1], (char *)(((uint8_t*)&uart) + localSockReceivedBytes), sizeof(uart) - localSockReceivedBytes, 0);
#else
            result = recv_wrap(fd->loc_pair_socket_fd[1], (void *)(((uint8_t*)&uart) + localSockReceivedBytes), sizeof(uart) - localSockReceivedBytes, 0);
#endif

            if (SXM_HAL_EXIT_FAIL == result){
                err = errno;
                SXM_HAL_ERROR_SOCKET("recv_wrap() call failed", result);
                err = EBADFD;
                fd->thread_flag = THREAD_STOP;
                SXM_HAL_DEBUG("THREAD_STOP");
                continue;

            } else if(sizeof(uart) == ((unsigned int)result + localSockReceivedBytes)){
                uartip_request* pReq1 = NULL;
                uartip_request* pReq2 = NULL;
                uartip_uart_attr* pUartAttr = NULL;

                SXM_HAL_DEBUG("TO SERVER: check changes on uart = %d...", uart);

                //FIND UART ATTR OBJECT:
                pthread_mutex_lock(&(fd->uarts_lock));
                pUartAttr = find_uart_attr(fd->uarts, uart);
                pthread_mutex_unlock(&(fd->uarts_lock));

                if (NULL == pUartAttr){
                    SXM_HAL_ERROR("UART = %d has never been configured!", uart);
                    err = EBADFD;
                    fd->thread_flag = THREAD_STOP;
                    SXM_HAL_DEBUG("THREAD_STOP");
                    continue;
                }

                pthread_mutex_lock(&(pUartAttr->conf_queue_lock));
                pthread_mutex_lock(&(pUartAttr->recv_queue_lock));
                pthread_mutex_lock(&(pUartAttr->send_queue_lock));

                if (NULL!= pUartAttr->conf_queue) pthread_mutex_lock(&(pUartAttr->conf_queue->state_lock));
                if (NULL!= pUartAttr->recv_queue) pthread_mutex_lock(&(pUartAttr->recv_queue->state_lock));
                if (NULL!= pUartAttr->send_queue) pthread_mutex_lock(&(pUartAttr->send_queue->state_lock));

                if (NULL != pUartAttr->conf_queue && UARTIP_REQ_STATE_WAIT_SENDING == pUartAttr->conf_queue->state /*&&
                        (NULL == pUartAttr->recv_queue || (NULL != pUartAttr->recv_queue && UARTIP_REQ_STATE_WAIT_SENDING == pUartAttr->recv_queue->state)) &&
                        (NULL == pUartAttr->send_queue || (NULL != pUartAttr->send_queue && UARTIP_REQ_STATE_WAIT_SENDING == pUartAttr->send_queue->state))*/ ){
                    pReq1 = pUartAttr->conf_queue;
                } else if ( NULL == pUartAttr->conf_queue ){
                    if (NULL != pUartAttr->recv_queue && UARTIP_REQ_STATE_WAIT_SENDING == pUartAttr->recv_queue->state){
                        pReq1 = pUartAttr->recv_queue;
                    }
                    if (NULL != pUartAttr->send_queue && UARTIP_REQ_STATE_WAIT_SENDING == pUartAttr->send_queue->state){
                        pReq2 = pUartAttr->send_queue;
                    }

                }

                if (NULL != pUartAttr->conf_queue && pUartAttr->conf_queue != pReq1 && pUartAttr->conf_queue != pReq2) pthread_mutex_unlock(&(pUartAttr->conf_queue->state_lock));
                if (NULL != pUartAttr->recv_queue && pUartAttr->recv_queue != pReq1 && pUartAttr->recv_queue != pReq2) pthread_mutex_unlock(&(pUartAttr->recv_queue->state_lock));
                if (NULL != pUartAttr->send_queue && pUartAttr->send_queue != pReq1 && pUartAttr->send_queue != pReq2) pthread_mutex_unlock(&(pUartAttr->send_queue->state_lock));

                if (NULL != pReq1){
                    pReq1->state = UARTIP_REQ_STATE_SENDING;
                    result = wr_func(fd->ext_socket_fd, pReq1);
                    err = errno;
                    pReq1->state = UARTIP_REQ_STATE_WAIT_REPLY;
                    pthread_mutex_unlock(&(pReq1->state_lock));

                    if (SXM_HAL_EXIT_OK != result){
                        SXM_HAL_ERROR("wr_func() call failed! UART = %d, seqno = %d!", uart, pReq1->common_hdr->seqno);
                        fd->thread_flag = THREAD_STOP;
                        SXM_HAL_DEBUG("THREAD_STOP");
                    }
                }
                
                if (NULL != pReq2){
                    pReq2->state = UARTIP_REQ_STATE_SENDING;
                    result = wr_func(fd->ext_socket_fd, pReq2);
                    err = errno;
                    pReq2->state = UARTIP_REQ_STATE_WAIT_REPLY;
                    pthread_mutex_unlock(&(pReq2->state_lock));

                    if (SXM_HAL_EXIT_OK != result){
                        SXM_HAL_ERROR("wr_func() call failed! UART = %d, seqno = %d!", uart, pReq2->common_hdr->seqno);
                        fd->thread_flag = THREAD_STOP;
                        SXM_HAL_DEBUG("THREAD_STOP");
                    }
                }

                pthread_mutex_unlock(&(pUartAttr->conf_queue_lock));
                pthread_mutex_unlock(&(pUartAttr->recv_queue_lock));
                pthread_mutex_unlock(&(pUartAttr->send_queue_lock));

                localSockReceivedBytes = 0;

            } else if(((unsigned int)result + localSockReceivedBytes) < sizeof(uart)){
                localSockReceivedBytes += (unsigned int)result;
            }
        }
    }

    if (UARTIP_STATE_CLOSING != fd->state){

        fd->err = err;
        fd->state = UARTIP_STATE_STOPPING;

        pthread_mutex_lock(&(fd->uarts_lock));
        drop_all_requests_for_all_uarts(fd->uarts);
        pthread_mutex_unlock(&(fd->uarts_lock));
    }

    return NULL;

}

/*******************************************************************************
*
* Function    :  mutex_init
*
* Description :  Initialize a mutex
*
* Parameters  :  mutex = mutex pointer
*
* Returns     :  SXM_HAL_EXIT_OK in case of success or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
static int mutex_init(pthread_mutex_t *mutex)
{
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    pthread_mutexattr_t mutexattr_normal;

    //  Verification of input arguments:
    if (NULL == mutex){
        err = EINVAL;
        goto error;
    }

    result = pthread_mutexattr_init(&mutexattr_normal);
    if ( 0 != result ){
        err = result;
        SXM_HAL_ERROR("pthread_mutexattr_init() error:");
        goto error;
    }

    result = pthread_mutexattr_settype(&mutexattr_normal, PTHREAD_MUTEX_NORMAL);
    if ( 0 != result ){
        err = result;
        pthread_mutexattr_destroy(&mutexattr_normal);
        SXM_HAL_ERROR("pthread_mutexattr_settype() error:");
        goto error;
    }

    result = pthread_mutex_init(mutex, &mutexattr_normal);
    pthread_mutexattr_destroy(&mutexattr_normal);
    if ( 0 != result ){
        err = result;
        SXM_HAL_ERROR("pthread_mutex_init() error:");
        goto error;
    }

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR_SOCKET("", result);
    result = SXM_HAL_EXIT_FAIL;
    errno = err;

success:
    return result;
}

/*******************************************************************************
*
* Function    :  cond_init
*
* Description :  Initialize a condition variable
*
* Parameters  :  cond = condition variable pointer
*
* Returns     :  SXM_HAL_EXIT_OK in case of success or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
static int cond_init(pthread_cond_t *cond)
{
    int result = SXM_HAL_EXIT_OK;
    int err = 0;

    pthread_condattr_t condattr;
    result = pthread_condattr_init(&condattr);
    if (result != 0) {
        err = result;
        SXM_HAL_ERROR("pthread_condattr_init() error:");
        goto error;
    }

#if SXM_HAL_USE_SEM_MONOTONIC && !defined(WIN32) && !defined(__APPLE__) && !(defined(__ANDROID_API__) && __ANDROID_API__ < 21)
    result = pthread_condattr_setclock(&condattr, CLOCK_MONOTONIC);
    if (result != 0) {
        err = result;
        pthread_condattr_destroy(&condattr);
        SXM_HAL_ERROR("pthread_condattr_setclock() error:");
        goto error;
    }
#endif

    result = pthread_cond_init(cond, &condattr);
    pthread_condattr_destroy(&condattr);
    if (result != 0)
    {
        err = result;
        SXM_HAL_ERROR("pthread_cond_init() error:");
        goto error;
    }

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR_SOCKET("", result);
    result = SXM_HAL_EXIT_FAIL;
    errno = err;

success:
    return result;
}

/*******************************************************************************
*
* Function    :  mutex_destroy
*
* Description :  Destroys a mutex
*
* Parameters  :  mutex = mutex pointer
*
* Returns     :  SXM_HAL_EXIT_OK in case of success or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
static int mutex_destroy(pthread_mutex_t * mutex)
{
    int result = SXM_HAL_EXIT_OK;
    int err = 0;

    //  Verification of input arguments:
    if ( NULL == mutex )
    {
        err = EFAULT;
        goto error;
    }

    //  Processing:
    result = pthread_mutex_destroy(mutex);

    if ( EBUSY == result )
    {
        int i = 0;

        struct timespec sleepSpec = {0U, 0L};
        sleepSpec.tv_nsec = PTHREAD_MUTEX_DESTROY_TIME_DELAY;

        //try to destroy mutex during 5 secs
        while ((EBUSY == result) && (i < 50) )
        {
            nanosleep(&sleepSpec, NULL);
            i++;
            result = pthread_mutex_destroy(mutex);
        }
    }

    if ( 0 != result )
    {
        SXM_HAL_ERROR("pthread_mutex_destroy() error:");
        err = result;
        goto error;
    }

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR_SOCKET("", result);
    result = SXM_HAL_EXIT_FAIL;
    errno = err;

success:
    return result;
}

/*****************************************************************************
* Function    :  uartip_clock_gettime
*
* Description :  This function returns current timestamp.
*
* Parameters  :
*          1  : pTO pointer to timespec structure which will get populated.
*
* Returns     :  SXM_HAL_EXIT_OK in case of success or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
static int uartip_clock_gettime(struct timespec *pTO)
{
    int result = SXM_HAL_EXIT_FAIL;

    if (pTO) {
#ifdef WIN32
        // Windows PTHREAD implementation has no support of monotonic cond-wait
        // thus, the code should use real time clock

        struct _timeb currSysTime;
        //Uses _ftime_s() function because of pthread-win32 lib also used it
        //in realisation of sem_timedwait()/ptw32_relmillisecs() function
#if defined(__MINGW32__) || defined(__MINGW64__)
        _ftime(&currSysTime);
        result = (errno == 0) ? 0 : -1;
#else
        result = _ftime_s(&currSysTime);
#endif
        if (result == SXM_HAL_EXIT_OK) {
            pTO->tv_sec = currSysTime.time;
            pTO->tv_nsec = (long)currSysTime.millitm * (long)SXM_HAL_NANOSEC_PER_MILLISEC;
        }
        else {
            memset(pTO, 0, sizeof(struct timespec));
        }

#else

#if SXM_HAL_USE_SEM_MONOTONIC
        result = clock_gettime(CLOCK_MONOTONIC, pTO);
#else
        result = clock_gettime(CLOCK_REALTIME, pTO);
#endif
        if (result != SXM_HAL_EXIT_OK) {
            memset(pTO, 0, sizeof(struct timespec));
        }

#endif
    }
    return result;
}

/*******************************************************************************
*
* Function    :  wait_reply
*
* Description :  Waits for the reply to the request
*
* Parameters  :
*          1  :  fd - pointer to the main uartip object
*          2  :  pUartAttr - pointer to the uart where the request has been sent to
*          3  :  pReq - the request to wait for reply
*          4  :  timeout_usec - request timeout in microseconds
*
* Returns     :  SXM_HAL_EXIT_OK in case of success or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
static int wait_reply(uartip_obj* fd, uartip_uart_attr* pUartAttr, uartip_request* pReq, int timeout_usec){
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    struct timespec abstime = {0U, 0L};
    long nanosecs = 0;

    if (NULL == fd){
        SXM_HAL_ERROR("fd input param is NULL.");
        err = EINVAL;
        goto error;
    }

    if (NULL == pReq){
        SXM_HAL_ERROR("pReq input param is NULL.");
        err = EINVAL;
        goto error;
    }

    result = pthread_mutex_lock(&pReq->state_lock);
    if (result != 0) {
        err = result;
        SXM_HAL_ERROR("pthread_mutex_lock() error:");
        goto error;
    }

    if (timeout_usec > 0){
        //Calculate a limit on the amount of time that the call should block
        result = uartip_clock_gettime(&abstime);
        if( -1 == result ) {
            err = errno;
            pthread_mutex_unlock(&pReq->state_lock);
            SXM_HAL_ERROR("uartip_clock_gettime() error for getting clock:");
            goto error;
        }

        nanosecs += abstime.tv_nsec;
        nanosecs += timeout_usec * SXM_HAL_NANOSEC_PER_MICROSEC;

        while( nanosecs >= SXM_HAL_NANOSEC_PER_SEC)
        {
            abstime.tv_sec++;
            nanosecs -= SXM_HAL_NANOSEC_PER_SEC;
        }
        abstime.tv_nsec = nanosecs;
    }

    //notify writing thread about changes on uart queues:
    if( send_wrap(fd->loc_pair_socket_fd[0], &(pUartAttr->uart), sizeof(pUartAttr->uart)) < (int)sizeof(pUartAttr->uart)){
        err = errno;
        pthread_mutex_unlock(&pReq->state_lock);
        goto error;
    }

    /* Wait reply from server on our request with timeout if timeout was set.
     * Spurious wakeups from the pthread_cond_timedwait() or pthread_cond_wait() functions may occur so we have to
     * check the reqest reply has been actually received or the request has been dropped. */
    if (timeout_usec < 0) {
        do {
            result = pthread_cond_wait(&pReq->wait_cond, &pReq->state_lock);  
        } while ((result == 0) && (pReq->state != UARTIP_REQ_STATE_DROPPED) && (pReq->state != UARTIP_REQ_STATE_RECEIVED_REPLY));

        if ( result != 0)
        {
            err = result;
            pthread_mutex_unlock(&pReq->state_lock);
            SXM_HAL_ERROR("pthread_cond_wait() error:");
            goto error;
        }
    } else if (timeout_usec > 0){
        do {
#if SXM_HAL_USE_SEM_MONOTONIC && (defined(__ANDROID_API__) && __ANDROID_API__ < 21)
            result = pthread_cond_timedwait_monotonic_np(&pReq->wait_cond, &pReq->state_lock, &abstime);  
#else
            result = pthread_cond_timedwait(&pReq->wait_cond, &pReq->state_lock, &abstime);            
#endif
        } while ((result == 0) && (pReq->state != UARTIP_REQ_STATE_DROPPED) && (pReq->state != UARTIP_REQ_STATE_RECEIVED_REPLY));

        if ( result != 0)
        {
            err = result;
            if (ETIMEDOUT == err) {
                enum UartipRequestStateType state;

                SXM_HAL_ERROR("pthread_cond_timedwait() exit on timeout.");

                while (fd->thread_flag == THREAD_CONTINUE) {
                    state = pReq->state;
                    if (UARTIP_REQ_STATE_SENDING != state && UARTIP_REQ_STATE_RECEIVING_REPLY != state) {
                        pReq->state = UARTIP_REQ_STATE_TIMEOUT;
                        break;
                    }

                    pthread_mutex_unlock(&pReq->state_lock);
                    usleep(50 * SXM_HAL_MICROSEC_PER_MILLISEC);
                    pthread_mutex_lock(&pReq->state_lock);
                }

                pthread_mutex_unlock(&pReq->state_lock);
                goto error;
            } else {
                pthread_mutex_unlock(&pReq->state_lock);
                SXM_HAL_ERROR("pthread_cond_timedwait() error:");
                goto error;
            }
        }
    }

    pthread_mutex_unlock(&pReq->state_lock);

    SXM_HAL_DEBUG("success");
    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR_SOCKET("", result);
    result = SXM_HAL_EXIT_FAIL;
    errno = err;

success:
    return result;
}


#ifdef WIN32

static int uartip_socketpair(SOCKET socks[2])
{
    struct sockaddr_in addr;
    SOCKET listener;
    int e;
    socklen_t addrlen = sizeof(addr);
    int reuse = 1;

    if (socks == 0) {
        WSASetLastError(WSAEINVAL);
        return SOCKET_ERROR;
    }

    listener = socket(AF_INET, SOCK_STREAM, IPPROTO_TCP);
    if (listener == INVALID_SOCKET)
        return SOCKET_ERROR;

    memset(&addr, 0, sizeof(addr));
    addr.sin_family = AF_INET;
    addr.sin_addr.s_addr = htonl(INADDR_LOOPBACK);
    addr.sin_port = 0;

    socks[0] = socks[1] = INVALID_SOCKET;
    do {
        if (setsockopt(listener, SOL_SOCKET, SO_REUSEADDR,
            (char*)&reuse, (socklen_t) sizeof(reuse)) == -1)
            break;
        if (bind(listener, (struct sockaddr *)&addr, sizeof(addr)) == SOCKET_ERROR)
            break;
        if (getsockname(listener, (struct sockaddr *)&addr, &addrlen) == SOCKET_ERROR)
            break;

        addr.sin_addr.s_addr = htonl(INADDR_LOOPBACK);
        addr.sin_family = AF_INET;

        if (listen(listener, 1) == SOCKET_ERROR)
            break;
        socks[0] = WSASocket(AF_INET, SOCK_STREAM, 0, NULL, 0, WSA_FLAG_OVERLAPPED);
        if (socks[0] == INVALID_SOCKET)
            break;
        if (connect(socks[0], (struct sockaddr *)&addr, sizeof(addr)) == SOCKET_ERROR)
            break;
        socks[1] = accept(listener, NULL, NULL);
        if (socks[1] == INVALID_SOCKET)
            break;

        closesocket(listener);
        return 0;

    } while (0);

    e = WSAGetLastError();
    closesocket(listener);
    closesocket(socks[0]);
    closesocket(socks[1]);
    WSASetLastError(e);
    return SOCKET_ERROR;
}

#else

static int uartip_socketpair(int socks[2])
{
    return socketpair(AF_LOCAL, SOCK_STREAM, 0, socks);
}

#endif

/*******************************************************************************
*                          Interface functions                                 *
*******************************************************************************/

/*******************************************************************************
*
* Function    :  uartip_open
*
* Description :  Creates the uartip instance and establishes the connection to
*                the specified destination address
*
* Parameters  :
*          1  :  addr - address of the destination to connect in the form
*                       X.X.X.X:AA, where X.X.X.X - destination ip address,
*                       AA - uart interface port
*          2  :  ppFd - pointer to the variable where opened uartip object hande
*                       will be returned
*          3  :  stacksize - size of the stack for the internal threads
*
* Returns     :  SXM_HAL_EXIT_OK in case of success or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
int uartip_open(const char* addr, void** ppFd, size_t stacksize){
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    const char divider[2]=":";
    char* input_buffer = NULL;
    size_t input_buffer_len = 0;
    char* token = NULL;
    char* ipAddr = NULL;
    uint16_t ipPort = 0;
    pthread_attr_t ptAttr;
    uartip_obj* pFd = NULL;

    SXM_HAL_ENTER_API("");

    if (NULL == addr) {
        SXM_HAL_ERROR("failed to parse ip and port number. Supplied ip:port is NULL.");
        err = EINVAL;
        goto error;
    }

    if (NULL == ppFd){
        SXM_HAL_ERROR("ppFd input argument is NULL.");
        err = EINVAL;
        goto error;
    }

    if (NULL != *ppFd){
        SXM_HAL_ERROR("*ppFd input argument is not NULL. Previously opened uartip interface was not properly closed!");
        err = EINVAL;
        goto error;
    }

    pFd = (uartip_obj *)malloc(sizeof(uartip_obj));
    if (NULL == pFd){
        err = ENOMEM;
        SXM_HAL_ERROR("could not allocate memory for uartip_obj (%d bytes)", sizeof(uartip_obj));
        goto error;
    }
    memset(pFd, 0, sizeof(uartip_obj));

    pFd->state = UARTIP_STATE_OPENING;

    pFd->ext_socket_fd = INVALID_FD;
    pFd->loc_pair_socket_fd[0] = INVALID_FD;
    pFd->loc_pair_socket_fd[1] = INVALID_FD;

    //MUTEX INITIALIZATION:
    result = mutex_init(&(pFd->uarts_lock));
    if ( SXM_HAL_EXIT_OK != result )
    {
        err = errno;
        SXM_HAL_ERROR("mutex_init() call failed!");
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    result = mutex_init(&(pFd->seqno_lock));
    if ( SXM_HAL_EXIT_OK != result )
    {
        err = errno;
        SXM_HAL_ERROR("mutex_init() call failed!");
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    //ADDRESS STRING PARSING:
    SXM_HAL_DEBUG("parse addr: %s", addr);

    input_buffer_len = strlen(addr)+1;
    input_buffer = (char *)malloc(input_buffer_len);

    if (NULL == input_buffer){
        err = ENOMEM;
        SXM_HAL_ERROR("could not allocate memory for input_buffer (%d bytes)", input_buffer_len);
        goto error;
    }
    (void)strncpy(input_buffer, addr, input_buffer_len);

    token = strtok(input_buffer, divider);

    if (NULL != token)
    {
        ipAddr = token;

        token = strtok(NULL, divider);

        if (NULL != token)
        {
            // Here token represents port number
            int port = atoi(token);
            if ((port >= 0) && (port < 65536)) {
                ipPort = (uint16_t)port;
            }
            else {
                err = EINVAL;
                SXM_HAL_ERROR("port number exceeds the range (0-65535)");
                goto error;
            }
        }
        else
        {
            err = EINVAL;
            SXM_HAL_ERROR("failed to parse port number");
            goto error;
        }
    }
    else {
        err = EINVAL;
        SXM_HAL_ERROR("failed to parse ip address");
        goto error;
    }

    SXM_HAL_DEBUG("successfully parsed ip %s and port num %d", ipAddr, ipPort);

    memset(&(pFd->sockaddr), 0, sizeof(struct sockaddr));
    pFd->sockaddr.sin_family = AF_INET;

    // Set destination IP number
    if ((result = inet_pton(AF_INET, ipAddr, &(pFd->sockaddr.sin_addr))) == 0)
    {
        SXM_HAL_ERROR("Invalid address: %s", ipAddr);
        err = EFAULT;
        goto error;
    }
    else if (-1 == result) {
        err = errno;
        SXM_HAL_ERROR("Failed inet_pton() call!");
        goto error;
    }

    // Set destination port number
    pFd->sockaddr.sin_port = htons(ipPort);

    result = socket_connect(pFd);
    if (SXM_HAL_EXIT_OK != result) {
        err = errno;
        SXM_HAL_ERROR("Failed to connect to uartip server.");
        goto error;
    }

    //OPEN PAIR OF LOCAL SOCKETS
    result = uartip_socketpair(pFd->loc_pair_socket_fd);
    if (-1 == result)
    {
        err = errno;
        SXM_HAL_ERROR("socketpair call failed");
        goto error;
    }
    SXM_HAL_DEBUG("Successfully created pair of local sockets.");
    SXM_HAL_DEBUG("loc_pair_socket_fd[0] = %d, loc_pair_socket_fd[1] = %d,",
                pFd->loc_pair_socket_fd[0],
                pFd->loc_pair_socket_fd[1]);


    //START THREADS FOR READING AND WRITING FROM AND TO EXTERNAL SOCKET
    result = pthread_attr_init(&ptAttr);
    if (0 != result){
        err = result;
        result = SXM_HAL_EXIT_FAIL;
        SXM_HAL_ERROR("pthread_attr_init() call failed!");
        goto error;
    }

    if (0 != stacksize){
        result = pthread_attr_setstacksize(&ptAttr, stacksize);
        if (0 != result){
            err = result;
            result = SXM_HAL_EXIT_FAIL;
            SXM_HAL_ERROR("pthread_attr_setstacksize() call failed!");
            result = pthread_attr_destroy(&ptAttr);
            if (0 != result) {
                SXM_HAL_ERROR("pthread_attr_destroy() call failed!");
            }
            goto error;
        }
    }

    pFd->thread_flag = THREAD_CONTINUE;
    result = pthread_create(&(pFd->wr_thread), &ptAttr, uartip_wr_func, (void*)pFd);
    if (0 != result){
        err = result;
        result = SXM_HAL_EXIT_FAIL;
        SXM_HAL_ERROR("Failed to create the uartip writing thread");
        result = pthread_attr_destroy(&ptAttr);
        if (0 != result) {
            SXM_HAL_ERROR("pthread_attr_destroy() call failed!");
        }
        goto error;
    }

    result = pthread_create(&(pFd->rd_thread), &ptAttr, uartip_rd_func, (void*)pFd);
    if (0 != result){
        err = result;
        result = SXM_HAL_EXIT_FAIL;
        SXM_HAL_ERROR("Failed to create the uartip reading thread");
        result = pthread_attr_destroy(&ptAttr);
        if (0 != result) {
            SXM_HAL_ERROR("pthread_attr_destroy() call failed!");
        }
        goto error;
    }

    result = pthread_attr_destroy(&ptAttr);
    if (0 != result){
        SXM_HAL_ERROR("pthread_attr_destroy() call failed!");
    }


    SXM_HAL_DEBUG("uartip reading and writing threads successfully started.");

    pFd->state = UARTIP_STATE_WORKING;

    SXM_HAL_DEBUG("success");
    result = SXM_HAL_EXIT_OK;
    goto success;


error:
    if (NULL != ppFd && NULL != pFd){
        mutex_destroy(&(pFd->uarts_lock));
        mutex_destroy(&(pFd->seqno_lock));

        if (THREAD_CONTINUE == pFd->thread_flag){
            pFd->thread_flag = THREAD_STOP;
            SXM_HAL_DEBUG("THREAD_STOP");
            result = pthread_join(pFd->wr_thread, NULL);
            if (result != 0) {
                err = result;
                SXM_HAL_ERROR("Failed to join the reading/writing thread");
            }
            result = pthread_join(pFd->rd_thread, NULL);
            if (result != 0) {
                err = result;
                SXM_HAL_ERROR("Failed to join the reading/writing thread");
            }
        }

#ifdef WIN32
        if (INVALID_FD != pFd->ext_socket_fd){
            closesocket(pFd->ext_socket_fd);
            pFd->ext_socket_fd = INVALID_FD;
        }

        if (INVALID_FD != pFd->loc_pair_socket_fd[0]){
            closesocket(pFd->loc_pair_socket_fd[0]);
            pFd->loc_pair_socket_fd[0] = INVALID_FD;
        }

        if (INVALID_FD != pFd->loc_pair_socket_fd[1]){
            closesocket(pFd->loc_pair_socket_fd[1]);
            pFd->loc_pair_socket_fd[1] = INVALID_FD;
        }
#else
        if (INVALID_FD != pFd->ext_socket_fd) {
            close(pFd->ext_socket_fd);
            pFd->ext_socket_fd = INVALID_FD;
        }

        if (INVALID_FD != pFd->loc_pair_socket_fd[0]) {
            close(pFd->loc_pair_socket_fd[0]);
            pFd->loc_pair_socket_fd[0] = INVALID_FD;
        }

        if (INVALID_FD != pFd->loc_pair_socket_fd[1]) {
            close(pFd->loc_pair_socket_fd[1]);
            pFd->loc_pair_socket_fd[1] = INVALID_FD;
        }
#endif

        free(pFd);
        pFd = NULL;
    }

    SXM_HAL_ERROR_SOCKET("", result);
    result = SXM_HAL_EXIT_FAIL;
    errno = err;


success:
    if (NULL != ppFd && NULL == *ppFd){
        *ppFd = (void*)pFd;
    }
    if (NULL != input_buffer){
        free(input_buffer);
    }

    SXM_HAL_LEAVE_API("");

    return result;
}

/*******************************************************************************
*
* Function    :  uartip_config
*
* Description :  Configures the remote uart
*
* Parameters  :
*          1  :  pFd - hande of the opened uartip connection
*          2  :  pConf - configuration request
*          3  :  timeout_usec - timeout in microseconds for the operation to complete
*                               set negative value for infinite
*
* Returns     :  SXM_HAL_EXIT_OK in case of success or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
int uartip_config(void* pFd, struct uart_op_configure_request* pConf, int timeout_usec){
    uartip_obj* fd = (uartip_obj*)pFd;
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    struct uartip_op_common comHdr;
    uartip_request req;
    uartip_request* pReq = NULL;
    uartip_uart_attr* pUartAttr = NULL;
    uartip_uart_attr* pTempUartAttr = NULL;

    SXM_HAL_ENTER_API("");

    memset((void*)&req, 0, sizeof(req));
    result = mutex_init(&(req.state_lock));
    if (SXM_HAL_EXIT_OK != result){
        err = errno;
        SXM_HAL_ERROR("mutex_init() call failed for req.state_lock");
        SXM_HAL_LEAVE_API("");

        return result;
    }

    result = cond_init(&(req.wait_cond));
    if (SXM_HAL_EXIT_OK != result) {
        err = errno;
        SXM_HAL_ERROR("cond_init() call failed for req.wait_cond");

        if (SXM_HAL_EXIT_OK != mutex_destroy(&(req.state_lock))) {
            SXM_HAL_ERROR("mutex_destroy() call failed");
        }

        SXM_HAL_LEAVE_API("");

        return result;
    }

    if (NULL == fd){
        SXM_HAL_ERROR("fd input param is NULL.");
        err = EINVAL;
        goto error;
    }

    if (NULL == pConf){
        SXM_HAL_ERROR("pConf input param is NULL.");
        err = EINVAL;
        goto error;
    }
    
    if (fd->state != UARTIP_STATE_WORKING){
        err = EBADFD;
        SXM_HAL_ERROR("internal state is not UARTIP_STATE_WORKING!");
        goto error;
    }

    //FIND OR CREATE UART ATTR OBJECT:
    pthread_mutex_lock(&(fd->uarts_lock));
    pUartAttr = find_uart_attr(fd->uarts, pConf->uart);
    pthread_mutex_unlock(&(fd->uarts_lock));

    if (NULL == pUartAttr){
        pTempUartAttr = (uartip_uart_attr *)malloc(sizeof(uartip_uart_attr));
        if (NULL == pTempUartAttr){
            err = errno;
            SXM_HAL_ERROR("malloc() call failed for creating uartip_uart_attr");
            pthread_mutex_unlock(&(fd->uarts_lock));
            goto error;
        }

        memset(pTempUartAttr, 0, sizeof(uartip_uart_attr));

        pTempUartAttr->uart = pConf->uart;
        pTempUartAttr->is_configured = false;

        result = mutex_init(&(pTempUartAttr->recv_queue_lock));
        if (SXM_HAL_EXIT_OK != result){
            err = errno;
            SXM_HAL_ERROR("mutex_init() call failed for recv_queue_lock");
            goto error;
        }
        result = mutex_init(&(pTempUartAttr->send_queue_lock));
        if (SXM_HAL_EXIT_OK != result){
            err = errno;
            SXM_HAL_ERROR("mutex_init() call failed for send_queue_lock");
            goto error;
        }
        result = mutex_init(&(pTempUartAttr->conf_queue_lock));
        if (SXM_HAL_EXIT_OK != result){
            err = errno;
            SXM_HAL_ERROR("mutex_init() call failed for conf_queue_lock");
            goto error;
        }

        pthread_mutex_lock(&(fd->uarts_lock));
        pUartAttr = push_uart_attr(&(fd->uarts), pTempUartAttr);
        pthread_mutex_unlock(&(fd->uarts_lock));
        if (pTempUartAttr == pUartAttr){
            pTempUartAttr = NULL;
        }
    }

    SXM_HAL_DEBUG("pConf->baud = %d", pConf->baud);
    
    pUartAttr->is_configured = false;

    //CREATE NEW REQUEST:
    memset((void*)&comHdr, 0, sizeof(comHdr));

    comHdr.version = UARTIP_VERSION;
    comHdr.code = UARTIP_OP_CONFIGURE|UARTIP_OP_FLAG_REQUEST;

    pthread_mutex_lock(&(fd->seqno_lock));
    comHdr.seqno = fd->seqno++;
    pthread_mutex_unlock(&(fd->seqno_lock));

    req.state = UARTIP_REQ_STATE_NEW;
    req.common_hdr = &comHdr;
    req.req_hdr = (void*)pConf;
    req.rep_hdr = NULL;
    req.pData = NULL;

    pthread_mutex_lock(&(pUartAttr->conf_queue_lock));
    req.state = UARTIP_REQ_STATE_WAIT_SENDING;
    pReq = push_request(&(pUartAttr->conf_queue), &req);
    pthread_mutex_unlock(&(pUartAttr->conf_queue_lock));
    if (&req != pReq){
        err = EBUSY;
        SXM_HAL_ERROR("push_request() call failed");
        goto error;
    }

    result = wait_reply(fd, pUartAttr, &req, timeout_usec);
    if (result == SXM_HAL_EXIT_FAIL){
        err = errno;
        SXM_HAL_ERROR("wait_reply() call failed");
        goto error;
    }

    if (UARTIP_ST_OK != comHdr.status){
        SXM_HAL_ERROR("We received not OK reply:");
        err = EIO;
        goto error;
    }
    
    SXM_HAL_DEBUG("success, CONFIG REPLY OK");

    if (NULL == pUartAttr->conf_queue){
        pUartAttr->is_configured = true;
        SXM_HAL_DEBUG("uart = %d was configured!", pUartAttr->uart);
    }

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR_SOCKET("", result);
    result = SXM_HAL_EXIT_FAIL;
    errno = err;

success:
    // Search for uart again because it might be destroyed at this point
    if ((NULL != fd) && (NULL != pConf) && (&req == pReq)) {
        pthread_mutex_lock(&(fd->uarts_lock));
        pUartAttr = find_uart_attr(fd->uarts, pConf->uart);

        if (NULL != pUartAttr && NULL != pUartAttr->conf_queue){
            pthread_mutex_lock(&(pUartAttr->conf_queue_lock));
            pop_request(&pUartAttr->conf_queue, &req);
            pthread_mutex_unlock(&(pUartAttr->conf_queue_lock));
        }
        pthread_mutex_unlock(&(fd->uarts_lock));
    }

    if (NULL != pTempUartAttr){
        mutex_destroy(&(pTempUartAttr->recv_queue_lock));
        mutex_destroy(&(pTempUartAttr->send_queue_lock));
        mutex_destroy(&(pTempUartAttr->conf_queue_lock));
        free(pTempUartAttr);
    }

    if (0 != pthread_cond_destroy(&(req.wait_cond))) {
        SXM_HAL_ERROR("pthread_cond_destroy() call failed");
    }

    if (SXM_HAL_EXIT_OK != mutex_destroy(&(req.state_lock))){
        SXM_HAL_ERROR("mutex_destroy() call failed");
    }

    SXM_HAL_LEAVE_API("");

    return result;
}

/*******************************************************************************
*
* Function    :  uartip_read
*
* Description :  Performs reading from the remote uart. Will wait for the reading
*                request to complete
*
* Parameters  :
*          1  :  pFd - hande of the opened uartip connection
*          2  :  buf - pointer to the buffer to store received data
*          2  :  pRd - read request
*          3  :  timeout_usec - timeout in microseconds for the operation to complete
*                               set negative value for infinite
*
* Returns     :  SXM_HAL_EXIT_OK in case of success or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
int uartip_read(void* pFd, void *buf, struct uart_op_recv_request* pRd, int timeout_usec) {
    uartip_obj* fd = (uartip_obj*)pFd;
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    struct uartip_op_common comHdr;
    struct uart_op_recv_reply recvRepHdr;
    uartip_request req;
    uartip_request* pReq = NULL;
    uartip_uart_attr* pUartAttr = NULL;

    SXM_HAL_ENTER_API("");

    memset((void*)&req, 0, sizeof(req));
    result = mutex_init(&(req.state_lock));
    if (SXM_HAL_EXIT_OK != result) {
        err = errno;
        SXM_HAL_ERROR("mutex_init() call failed for req.state_lock");
        SXM_HAL_LEAVE_API("");

        return result;
    }

    result = cond_init(&(req.wait_cond));
    if (SXM_HAL_EXIT_OK != result) {
        err = errno;
        SXM_HAL_ERROR("cond_init() call failed for req.wait_cond");

        if (SXM_HAL_EXIT_OK != mutex_destroy(&(req.state_lock))) {
            SXM_HAL_ERROR("mutex_destroy() call failed");
        }

        SXM_HAL_LEAVE_API("");

        return result;
    }

    if (NULL == fd) {
        SXM_HAL_ERROR("fd input param is NULL.");
        err = EINVAL;
        goto error;
    }

    if (NULL == buf) {
        SXM_HAL_ERROR("buf input param is NULL.");
        err = EINVAL;
        goto error;
    }

    if (NULL == pRd) {
        SXM_HAL_ERROR("pRd input param is NULL.");
        err = EINVAL;
        goto error;
    }

    if (fd->state != UARTIP_STATE_WORKING) {
        err = EBADFD;
        SXM_HAL_ERROR("internal state is not UARTIP_STATE_WORKING!");
        goto error;
    }

    //FIND UART ATTR OBJECT:
    pthread_mutex_lock(&(fd->uarts_lock));
    pUartAttr = find_uart_attr(fd->uarts, pRd->uart);
    pthread_mutex_unlock(&(fd->uarts_lock));

    if (NULL == pUartAttr) {
        err = ENODEV;
        SXM_HAL_ERROR("UART = %d has never been configured!", pRd->uart);
        goto error;
    }

    if (!pUartAttr->is_configured) {
        err = ENODEV;
        SXM_HAL_DEBUG("uart = %d is not configured now!", pUartAttr->uart);
        goto error;
    }

    //CREATE NEW REQUEST:
    memset((void*)&comHdr, 0, sizeof(comHdr));
    memset((void*)&recvRepHdr, 0, sizeof(recvRepHdr));

    comHdr.version = UARTIP_VERSION;
    comHdr.code = UARTIP_OP_RECV | UARTIP_OP_FLAG_REQUEST;

    pthread_mutex_lock(&(fd->seqno_lock));
    comHdr.seqno = fd->seqno++;
    pthread_mutex_unlock(&(fd->seqno_lock));

    req.state = UARTIP_REQ_STATE_NEW;
    req.common_hdr = &comHdr;
    req.req_hdr = (void*)pRd;
    req.rep_hdr = &recvRepHdr;
    req.pData = (void*)buf;

    pthread_mutex_lock(&(pUartAttr->recv_queue_lock));
    req.state = UARTIP_REQ_STATE_WAIT_SENDING;
    pReq = push_request(&(pUartAttr->recv_queue), &req);
    pthread_mutex_unlock(&(pUartAttr->recv_queue_lock));
    if (&req != pReq) {
        err = EBUSY;
        SXM_HAL_ERROR("push_request() call failed");
        goto error;
    }

    result = wait_reply(fd, pUartAttr, &req, timeout_usec);
    if (result == SXM_HAL_EXIT_FAIL) {
        err = errno;
        SXM_HAL_ERROR("wait_reply() call failed");
        goto error;
    }

    if (UARTIP_ST_OK != comHdr.status) {
        SXM_HAL_ERROR("We received not OK reply:");
        err = EIO;
        goto error;
    }

    if (pRd->uart != recvRepHdr.uart) {
        SXM_HAL_ERROR("We received reply from uart [%d] instead of [%d]:", recvRepHdr.uart, pRd->uart);
        err = EBADMSG;
        goto error;
    }

    result = recvRepHdr.len;
    SXM_HAL_DEBUG("success, RECV REPLY OK");
    goto success;

error:
    SXM_HAL_ERROR_SOCKET("", result);
    result = SXM_HAL_EXIT_FAIL;
    errno = err;

success:
    // Search for uart again because it might be destroyed at this point
    if ((NULL != fd) && (NULL != pRd) && (&req == pReq)) {
        pthread_mutex_lock(&(fd->uarts_lock));
        pUartAttr = find_uart_attr(fd->uarts, pRd->uart);

        if (NULL != pUartAttr && NULL != pUartAttr->recv_queue) {
            pthread_mutex_lock(&(pUartAttr->recv_queue_lock));
            pop_request(&pUartAttr->recv_queue, &req);
            pthread_mutex_unlock(&(pUartAttr->recv_queue_lock));
        }
        pthread_mutex_unlock(&(fd->uarts_lock));
    }

    if (0 != pthread_cond_destroy(&(req.wait_cond))) {
        SXM_HAL_ERROR("pthread_cond_destroy() call failed");
    }

    if (SXM_HAL_EXIT_OK != mutex_destroy(&(req.state_lock))) {
        SXM_HAL_ERROR("mutex_destroy() call failed");
    }

    SXM_HAL_LEAVE_API("");

    return result;
}

/*******************************************************************************
*
* Function    :  uartip_write
*
* Description :  Performs writing to the remote uart. Will wait for the writing
*                request to complete
*
* Parameters  :
*          1  :  pFd - hande of the opened uartip connection
*          2  :  buf - pointer to the data to send
*          3  :  pWr - write request
*          4  :  timeout_usec - timeout in microseconds for the operation to complete
*                               set negative value for infinite
*
* Returns     :  SXM_HAL_EXIT_OK in case of success or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
int uartip_write(void* pFd, const void *buf, struct uart_op_send_request* pWr, int timeout_usec){
    uartip_obj* fd = (uartip_obj*)pFd;
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    struct uartip_op_common comHdr;
    uartip_request req;
    uartip_request* pReq = NULL;
    uartip_uart_attr* pUartAttr = NULL;

    SXM_HAL_ENTER_API("");

    memset((void*)&req, 0, sizeof(req));
    result = mutex_init(&(req.state_lock));
    if (SXM_HAL_EXIT_OK != result) {
        err = errno;
        SXM_HAL_ERROR("mutex_init() call failed for req.state_lock");
        SXM_HAL_LEAVE_API("");

        return result;
    }

    result = cond_init(&(req.wait_cond));
    if (SXM_HAL_EXIT_OK != result) {
        err = errno;
        SXM_HAL_ERROR("cond_init() call failed for req.wait_cond");

        if (SXM_HAL_EXIT_OK != mutex_destroy(&(req.state_lock))) {
            SXM_HAL_ERROR("mutex_destroy() call failed");
        }

        SXM_HAL_LEAVE_API("");

        return result;
    }

    if (NULL == fd){
        SXM_HAL_ERROR("fd input param is NULL.");
        err = EINVAL;
        goto error;
    }

    if (NULL == buf){
        SXM_HAL_ERROR("buf input param is NULL.");
        err = EINVAL;
        goto error;
    }

    if (NULL == pWr){
        SXM_HAL_ERROR("pWr input param is NULL.");
        err = EINVAL;
        goto error;
    }

    if (fd->state != UARTIP_STATE_WORKING){
        err = EBADFD;
        SXM_HAL_ERROR("internal state is not UARTIP_STATE_WORKING!");
        goto error;
    }

    //FIND UART ATTR OBJECT:
    pthread_mutex_lock(&(fd->uarts_lock));
    pUartAttr = find_uart_attr(fd->uarts, pWr->uart);
    pthread_mutex_unlock(&(fd->uarts_lock));
    if (NULL == pUartAttr){
        err = ENODEV;
        SXM_HAL_ERROR("UART = %d has never been configured!", pWr->uart);
        goto error;
    }

    if (!pUartAttr->is_configured){
        err = ENODEV;
        SXM_HAL_DEBUG("uart = %d is not configured now!", pUartAttr->uart);
        goto error;
    }

    //CREATE NEW REQUEST:
    memset((void*)&comHdr, 0, sizeof(comHdr));

    comHdr.version = UARTIP_VERSION;
    comHdr.code = UARTIP_OP_SEND|UARTIP_OP_FLAG_REQUEST;

    pthread_mutex_lock(&(fd->seqno_lock));
    comHdr.seqno = fd->seqno++;
    pthread_mutex_unlock(&(fd->seqno_lock));

    req.state = UARTIP_REQ_STATE_NEW;
    req.common_hdr = &comHdr;
    req.req_hdr = (void*)pWr;
    req.rep_hdr = NULL;
    req.pData = (void*)buf;

    pthread_mutex_lock(&(pUartAttr->send_queue_lock));
    req.state = UARTIP_REQ_STATE_WAIT_SENDING;
    pReq = push_request(&(pUartAttr->send_queue), &req);
    pthread_mutex_unlock(&(pUartAttr->send_queue_lock));
    if (&req != pReq){
        err = EBUSY;
        SXM_HAL_ERROR("push_request() call failed");
        goto error;
    }

    result = wait_reply(fd, pUartAttr, &req, timeout_usec);
    if(result == SXM_HAL_EXIT_FAIL){
        err = errno;
        SXM_HAL_ERROR("wait_reply() call failed");
        goto error;
    }

    if (UARTIP_ST_OK != comHdr.status){
        SXM_HAL_ERROR("We received not OK reply:");
        err = EIO;
        goto error;
    }

    result = pWr->len;
    SXM_HAL_DEBUG("success, SEND REPLY OK");
    goto success;

error:
    SXM_HAL_ERROR_SOCKET("", result);
    result = SXM_HAL_EXIT_FAIL;
    errno = err;

success:
    // Search for uart again because it might be destroyed at this point
    if ((NULL != fd) && (NULL != pWr) && (&req == pReq)) {
        pthread_mutex_lock(&(fd->uarts_lock));
        pUartAttr = find_uart_attr(fd->uarts, pWr->uart);

        if (NULL != pUartAttr && NULL != pUartAttr->send_queue){
            pthread_mutex_lock(&(pUartAttr->send_queue_lock));
            pop_request(&pUartAttr->send_queue, &req);
            pthread_mutex_unlock(&(pUartAttr->send_queue_lock));
        }
        pthread_mutex_unlock(&(fd->uarts_lock));
    }

    if (0 != pthread_cond_destroy(&(req.wait_cond))) {
        SXM_HAL_ERROR("pthread_cond_destroy() call failed");
    }

    if (SXM_HAL_EXIT_OK != mutex_destroy(&(req.state_lock))){
        SXM_HAL_ERROR("mutex_destroy() call failed");
    }

    SXM_HAL_LEAVE_API("");

    return result;
}

/*******************************************************************************
*
* Function    :  uartip_close
*
* Description :  Closes uartip connection and frees all the corresponding resources
*
* Parameters  :
*          1  :  ppFd - pointer to the variable containing hande of the opened uartip connection
*
* Returns     :  SXM_HAL_EXIT_OK in case of success or SXM_HAL_EXIT_FAIL in case of error
*
*******************************************************************************/
int uartip_close(void** ppFd){
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    uartip_obj* pFd = NULL;
    uartip_uart_attr* pUartAttrNext = NULL;
    uartip_uart_attr* pUartAttrCur = NULL;
    enum UartipStateType fd_state;

    SXM_HAL_ENTER_API("");

    SXM_HAL_DEBUG("NUMBER OF REQUESTS = %d, MAX = %d", sReqNum, sReqNumMax);

    if (NULL == ppFd){
        SXM_HAL_ERROR("ppFd input argument is NULL.");
        err = EINVAL;
        goto error;
    }

    if (NULL == *ppFd){
        SXM_HAL_ERROR("uartip_obj is NULL.");
        err = EINVAL;
        goto error;
    }

    pFd = (uartip_obj*)*ppFd;
    *ppFd = NULL;

    fd_state = pFd->state;
    if (fd_state != UARTIP_STATE_WORKING && fd_state != UARTIP_STATE_STOPPING){
        err = EBADFD;
        SXM_HAL_ERROR("internal state is not UARTIP_STATE_WORKING and not UARTIP_STATE_STOPPING!");
        goto error;
    }

    pFd->state = UARTIP_STATE_CLOSING;
    pFd->err = ECANCELED;

    if (THREAD_CONTINUE == pFd->thread_flag){
        pFd->thread_flag = THREAD_STOP;
        SXM_HAL_DEBUG("THREAD_STOP");
    }

    result = pthread_join(pFd->rd_thread, NULL);
    if (result != 0) {
        err = result;
        SXM_HAL_ERROR("Failed to join the reading thread");
        goto error;
    }

    result = pthread_join(pFd->wr_thread, NULL);
    if (result != 0) {
        err = result;
        SXM_HAL_ERROR("Failed to join the writing thread");
        goto error;
    }

    pthread_mutex_lock(&(pFd->uarts_lock));
    drop_all_requests_for_all_uarts(pFd->uarts);
    pUartAttrCur = pFd->uarts;
    pFd->uarts = NULL;

    while (NULL != pUartAttrCur){
        pUartAttrNext = pUartAttrCur->next;
        free(pUartAttrCur);
        pUartAttrCur = pUartAttrNext;
    }
    pthread_mutex_unlock(&(pFd->uarts_lock));


    if (INVALID_FD != pFd->ext_socket_fd){
#ifdef WIN32
        result = closesocket(pFd->ext_socket_fd);
#else
        result = close(pFd->ext_socket_fd);
#endif
        if (-1 == result){
            err = errno;
            SXM_HAL_ERROR("Could not close ext_socket_fd = [%d]", pFd->ext_socket_fd);
            goto error;
        }
        pFd->ext_socket_fd = INVALID_FD;
    }

    if (INVALID_FD != pFd->loc_pair_socket_fd[0]){
#ifdef WIN32
        result = closesocket(pFd->loc_pair_socket_fd[0]);
#else
        result = close(pFd->loc_pair_socket_fd[0]);
#endif
        if (-1 == result){
            err = errno;
            SXM_HAL_ERROR("Could not loc_pair_socket_fd[0] = [%d]", pFd->loc_pair_socket_fd[0]);
            goto error;
        }
        pFd->loc_pair_socket_fd[0] = INVALID_FD;
    }

    if (INVALID_FD != pFd->loc_pair_socket_fd[1]){
#ifdef WIN32
        result = closesocket(pFd->loc_pair_socket_fd[1]);
#else
        result = close(pFd->loc_pair_socket_fd[1]);
#endif
        if (-1 == result){
            err = errno;
            SXM_HAL_ERROR("Could not close loc_pair_socket_fd[1] = [%d]", pFd->loc_pair_socket_fd[1]);
            goto error;
        }
        pFd->loc_pair_socket_fd[1] = INVALID_FD;
    }

    result = mutex_destroy(&(pFd->uarts_lock));
    if (SXM_HAL_EXIT_OK != result){
        err = errno;
        SXM_HAL_ERROR("Could not destroy mutex uarts_lock");
        goto error;
    }

    result = mutex_destroy(&(pFd->seqno_lock));
    if (SXM_HAL_EXIT_OK != result){
        err = errno;
        SXM_HAL_ERROR("Could not destroy mutex seqno_lock");
        goto error;
    }

    free(pFd);
    pFd = NULL;

    SXM_HAL_DEBUG("success");
    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    SXM_HAL_ERROR_SOCKET("", result);
    result = SXM_HAL_EXIT_FAIL;
    errno = err;

    if(pFd != NULL){
        *ppFd = (void*)pFd;
        pFd->state = UARTIP_STATE_STOPPING;
        pFd->err = ECANCELED;
    }

success:
    SXM_HAL_LEAVE_API("");

    return result;
}

