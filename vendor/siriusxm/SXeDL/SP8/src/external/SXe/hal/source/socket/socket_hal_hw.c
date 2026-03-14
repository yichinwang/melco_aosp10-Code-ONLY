/************************************************************************
 *                                                                      *
 *            SXM_HAL_HW.C                                              *
 *            ============                                              *
 *                                                                      *
 *    Interface through TCP/IP protocol                                 *
 *                                                                      *
 ************************************************************************/

/* Detect the Windows build if that platform has not been
 * chosen as SXe expects
 */
#if !defined(WIN32) && (defined(_WIN32) || defined(__WIN32) || defined(__WIN32__))
    #define WIN32
#endif

#include <errno.h>
#include <stdio.h>

#ifdef WIN32
    #include <pthread.h> // just for timespec
    #include <sys/timeb.h>
    #include <WinSock2.h>
    #include <ws2tcpip.h>
    #ifndef EBADFD
    #   define EBADFD 77
    #endif

    // The SDK uses "nanosleep" in the POSIX sense of the API (where the argument is measured 
    // in nanoseconds.) The Win32 Sleep() call is specified in milliseconds, so we have
    // to convert before making the call.
    #define nanosleep(_a, _b) \
        Sleep((long)((_a)->tv_sec) * SXM_HAL_MILLISEC_PER_SEC + ((_a)->tv_nsec) / SXM_HAL_NANOSEC_PER_MILLISEC)
    #define usleep(x) \
        Sleep(x / 1000)
    #if !defined(__MINGW32__) && !defined(__MINGW64__)
    #   include <strsafe.h>
    #else
    #   define vsprintf_s vsnprintf
    #endif
    #if defined(_MSC_VER) && (_MSC_VER < 1800)
    #   define sxm_snprintf _snprintf
    #else
    #   define sxm_snprintf snprintf
    #endif
    #define SXE_POLLFD WSAPOLLFD
    typedef SOCKET SXE_SOCKET;
    #define INVALID_FD INVALID_SOCKET
    #define sxe_poll(_fds, _fds_cnt, _timeout) \
        WSAPoll(&(_fds)[0], (_fds_cnt), (_timeout))
    #define sxe_send(_socket, _buf, _len, _flags) \
        (int)send((_socket), (_buf), (int)(_len), (_flags))
    #define sxe_close_socket(_fd) closesocket((_fd));
#else
    #if defined(__QNX___) || defined(__QNXNTO__)
    #   include <sys/select.h>
    #endif
    #include <time.h>
    #include <stdarg.h>
    #include <string.h>
    #include <stdlib.h>
    #include <fcntl.h>
    #include <arpa/inet.h>
    #include <sys/ioctl.h>
    #include <sys/socket.h>
    #include <netinet/in.h>
    #include <netinet/tcp.h>
    #include <unistd.h>
    #include <poll.h>
    #define vsprintf_s vsnprintf
    #define sxm_snprintf snprintf
    #define SXE_POLLFD struct pollfd
    typedef int SXE_SOCKET;
    #define INVALID_FD               -1
    #define sxe_poll(_fds, _fds_cnt, _timeout) \
        poll(&(_fds)[0], (_fds_cnt), (_timeout))
    #define sxe_send(_socket, _buf, _len, _flags) \
        (int)send((_socket), (_buf), (_len), (_flags))
    #define sxe_close_socket(_fd) close((_fd))
#endif

#define SXM_HAL_MODULE IP
#include "sxm_hal_internal.h"

#define SOCKET_READ_BUFFER_SIZE       256
#define MAX_IP_ADDR_LENGTH     (64)
#define STABILIZE_TIME      10000000
#define STABILIZE_TIME_LONG 50000000
#define CONNECTION_TIMEOUT_SEC    10
#define RESPONSE_TIMEOUT_SEC      1

#define SIGNAL_BATTERY   "battery"
#define SIGNAL_ENABLE    "enable"
#define SIGNAL_RESET     "reset"
#define SIGNAL_STATE_ON  "on"
#define SIGNAL_STATE_OUT "out"
#define SIGNAL_STATE_OFF "off"
#define SIGNAL_STATE_IN  "in"

// Socket file descriptor to be used to transmit data
static SXE_SOCKET sock_fd = INVALID_FD;
static char ipaddr[MAX_IP_ADDR_LENGTH];
static unsigned short ctrl_port = 0;
static unsigned short stream_port = 0;

// Local print macros for socket errors
#ifdef SXM_DEBUG_PRODUCTION
#   define SXM_HAL_ERROR_SOCKET(_MSG, e)
#else
#ifdef WIN32
#define SXM_HAL_ERROR_SOCKET(_MSG, e)  \
            LPSTR lp_str = NULL; \
            int last_err_code = WSAGetLastError(); \
            FormatMessageA(FORMAT_MESSAGE_ALLOCATE_BUFFER | FORMAT_MESSAGE_FROM_SYSTEM, \
                          NULL, \
                          last_err_code, \
                          0, \
                          (LPSTR)&lp_str, \
                          0, \
                          NULL); \
            if (lp_str != NULL) \
            { \
                SXM_HAL_ERROR(_MSG ": result = %d, error: %s(%d)", e, lp_str, last_err_code); \
                LocalFree(lp_str); \
            } 
#else
#define SXM_HAL_ERROR_SOCKET(_MSG, e) \
            int last_err_code =  errno; \
            SXM_HAL_ERROR(_MSG ": result = %d, error: %s(%d)", e, strerror(last_err_code), last_err_code);
#endif
#endif

// Callback function to print log data
static SXMHALPrintCallback_t sxm_hal_print_callback;

/*******************************************************************************
*
* Function    : sxm_hal_io_print
*
* Description : Prints logs
*
* Parameters  :
*          1  :  type  = log type
*          2  :  fmt   = log format
*
* Returns     :  none
*
*******************************************************************************/
void sxm_hal_io_print(int type, const char *fmt, ...) {
    SXMHALPrintCallback_t callback = sxm_hal_print_callback;
    if ((NULL != callback) && (NULL != fmt)) {
        char buffer[1024];
        va_list ap;

        va_start(ap, fmt);
        vsprintf_s(buffer, sizeof(buffer), fmt, ap);
        callback(type, buffer);
        va_end(ap);
    }
    return;
}

/*******************************************************************************
*
* Function    : parse_ip_and_port
*
* Description : Parses supplied pair ip:port into separate entities.
*               The parsed port number here is a control port.
*
* Parameters  :
*          1  :  ip_addr - initial pair ip:port 
*
* Returns     :  none
*
*******************************************************************************/
static int parse_ip_and_port(const char* ip_addr) {
    int result = SXM_HAL_EXIT_FAIL;
    const char divider[2]=":";
    char input_buffer[MAX_IP_ADDR_LENGTH];
    char *token;

    if ((NULL == ip_addr) || (ip_addr[0] == '\0'))
    {
        SXM_HAL_ERROR("Failed to parse port number. Supplied ip:port is NULL");
        goto error;
    }

    SXM_HAL_DEBUG("%s", ip_addr);

    memset(input_buffer, 0, sizeof(input_buffer));
    strncpy(input_buffer, ip_addr, sizeof(input_buffer) - 1);

    token = strtok(input_buffer, divider);

    if (NULL != token)
    {
        memset(ipaddr, 0, sizeof(ipaddr));
        strncpy(ipaddr, token, sizeof(ipaddr) - 1);

        token = strtok(NULL, divider);

        if (NULL != token)
        {
            // Here token represents port number
            ctrl_port = (unsigned short)atoi(token);    
        }
        else
        {
            SXM_HAL_ERROR("Failed to parse port number");
            goto error;
        }
    }
    else {
        SXM_HAL_ERROR("Failed to parse ip address");
        goto error;
    }

    SXM_HAL_DEBUG("Parsed ip %s and port num %d", ipaddr, ctrl_port);
    result = SXM_HAL_EXIT_OK;

error:
    return result;
}

/*******************************************************************************
*
* Function    : compose_http_request
*
* Description : Composes a controlling http request
*
* Parameters  : 

*          1  :  signal - controlling signal.
*                Note: if signal is NULL it assumes the get info request is required
*          2  :  state - state to be set
*
* Returns     :  none
*

*******************************************************************************/
static char* compose_http_request(const char* signal, const char* state) {
    char *query = NULL;
    int result = 0;

    if (NULL != signal)
    {
        const char request_format[] = "POST /%s/%s HTTP/1.1\r\nHost: %s:%d\r\nConnection: keep-alive\r\nContent-Length: 0\r\n\r\n";
        result = sxm_snprintf(NULL, 0, request_format, signal, state, ipaddr, ctrl_port);
        if (result > 0) {
            query = (char *)malloc(((size_t)result + 1) * sizeof(char));
            if (NULL != query)
            {
                sprintf(query, request_format, signal, state, ipaddr, ctrl_port);
            }
        }
    }
    else
    {
        const char request_format[] = "GET /info HTTP/1.1\r\nHost: %s:%d\r\nConnection: keep-alive\r\nContent-Length: 0\r\n\r\n";
        result = sxm_snprintf(NULL, 0, request_format, ipaddr, ctrl_port);
        if (result > 0) {
            query = (char *)malloc(((size_t)result + 1) * sizeof(char));
            if (NULL != query)
            {
                sprintf(query, request_format, ipaddr, ctrl_port);
            }
        }
    }
    
    if(0 > result)
    {
        // Some error
        if (NULL != query)
        {
            free(query);
            query = NULL;
        }
    }

    SXM_HAL_DEBUG("%s", query);
    return query;
}

/*******************************************************************************
* Function    : open_control_socket
*
* Description : Opens control socket
*
* Parameters  : none
*
* Returns     : fd of the opened socket
*******************************************************************************/
static SXE_SOCKET open_control_socket(void) 
{
    int err = 0;
    struct sockaddr_in sockaddr;
    SXE_SOCKET socket_fd = INVALID_FD;
#ifdef WIN32
    unsigned long arg = 0;
#endif
    int flag = 1;

    if ((socket_fd = socket(AF_INET, SOCK_STREAM, 0)) < 0) {
        SXM_HAL_ERROR_SOCKET("Error socket()", socket_fd);
        goto error;
    }

    err = setsockopt(socket_fd,
                            IPPROTO_TCP,
                            TCP_NODELAY,
                            (char *) &flag,
                            sizeof(int));
    if (err < 0)
    {   /* Not fatal error, just let us know for debugging */
        SXM_HAL_ERROR_SOCKET("TCP_NODELAY option setting failed", err);
    }

    memset(&sockaddr, 0, sizeof(sockaddr));
    sockaddr.sin_family = AF_INET;

    // Set destination IP number
    err = inet_pton(AF_INET, ipaddr, &(sockaddr.sin_addr));
    if (err == 0)
    {
        SXM_HAL_ERROR("Invalid address: %s", ipaddr);
        err = EFAULT;
        goto error;
    }
    else if (err < 0) {
        SXM_HAL_ERROR_SOCKET("Error inet_pton()", err);
        goto error;
    }

    // Set destination port number
    sockaddr.sin_port = htons(ctrl_port);

    // Set non-blocking
#ifdef WIN32
    arg = 1;
    err = ioctlsocket(socket_fd, FIONBIO, &arg);
    if (err < 0)
    {
        SXM_HAL_ERROR_SOCKET("Error ioctlsocket(..., FIONBIO, ...)", err);
        goto error;
    }
#else
    err = fcntl(socket_fd, F_GETFL, NULL);
    if (err < 0) { 
        SXM_HAL_ERROR_SOCKET("Error fcntl(..., F_GETFL)", err);
        goto error;
    }
    err |= O_NONBLOCK; 
    err = fcntl(socket_fd, F_SETFL, err);
    if(err < 0) { 
        SXM_HAL_ERROR_SOCKET("Error fcntl(..., F_SETFL)", err); 
        goto error;
    }
#endif

    err = connect(socket_fd, (struct sockaddr *)&sockaddr, sizeof(struct sockaddr));

    if (err < 0)
    {
#ifdef WIN32
        if (WSAGetLastError() == WSAEWOULDBLOCK)
#else
        if (errno == EINPROGRESS)
#endif
        {
            SXM_HAL_DEBUG("Connection in progress...");
            do {
                SXE_POLLFD pollFds[1];
                pollFds[0].fd = socket_fd;
                pollFds[0].events = POLLOUT;
                pollFds[0].revents = 0;

                // Wait for the socket to become ready for writing
                err = sxe_poll(pollFds, 1, CONNECTION_TIMEOUT_SEC * SXM_HAL_MILLISEC_PER_SEC);
                if (err < 0) {
                    if (errno != EINTR) {
                        SXM_HAL_ERROR_SOCKET("Error poll()", err);
                        goto error;
                    }
                } else if (err > 0) {
                    if (pollFds[0].revents & POLLOUT) {
                        // Socket selected for write
                        socklen_t lon = sizeof(int);
                        int opt = 0;
#ifdef WIN32
                        err = getsockopt(socket_fd, SOL_SOCKET, SO_ERROR, (char*)(&opt), &lon);
#else
                        err = getsockopt(socket_fd, SOL_SOCKET, SO_ERROR, (void*)(&opt), &lon);
#endif
                        if (err < 0) {
                            SXM_HAL_ERROR_SOCKET("Error getsockopt()", err);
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
                        SXM_HAL_ERROR("poll() returned error revents = %d. Cancelling!", pollFds[0].revents);
                        goto error;
                    }
                } else {
                    SXM_HAL_ERROR("Timeout in poll() - Cancelling!"); 
                    goto error;
                }
            } while (1);
        } else {
            SXM_HAL_ERROR_SOCKET("Socket connection failed", err);
            goto error;
        }
    }

    // Set to blocking mode again... 
#ifdef WIN32
    arg = 0;
    err = ioctlsocket(socket_fd, FIONBIO, &arg);
    if (err < 0)
    {
        SXM_HAL_ERROR_SOCKET("Error ioctlsocket(..., FIONBIO, ...)", err);
        goto error;
    }
#else    
    err = fcntl(socket_fd, F_GETFL, NULL);
    if (err < 0) { 
        SXM_HAL_ERROR_SOCKET("Error fcntl(..., F_GETFL)", err);
        goto error;
    }
    err &= ~O_NONBLOCK; 
    err = fcntl(socket_fd, F_SETFL, err);
    if(err < 0) { 
        SXM_HAL_ERROR_SOCKET("Error fcntl(..., F_SETFL)", err); 
        goto error;
    }
#endif

    SXM_HAL_DEBUG("Success");
    goto success;

error:
    if (INVALID_FD != socket_fd)
    {
        err = sxe_close_socket(socket_fd);
        if (0 != err) {
            SXM_HAL_ERROR_SOCKET("open_control_socket() error for close function", err);
        }
        socket_fd = INVALID_FD;
    }

success:
    return socket_fd;
}

/*******************************************************************************
* Function    : read_ctrl_resp
*
* Description : Reads control response from socket
*
* Parameters  : 
*            1: ctrl_sock_fd - socket to read from
*            2: buf - buffer to place the response
*            3: len - size of the buffer
*
* Returns     : number of bytes actually read or -1 in case of error.
*******************************************************************************/
static int read_ctrl_resp(
                 SXE_SOCKET ctrl_sock_fd,
                 char* buf,
                 int len)
{
    int result = SXM_HAL_EXIT_FAIL;
    int err = 0;
    SXE_POLLFD pollFds[1];
    pollFds[0].fd = ctrl_sock_fd;
    pollFds[0].events = POLLIN;
    pollFds[0].revents = 0;
    err = sxe_poll(pollFds, 1, RESPONSE_TIMEOUT_SEC * SXM_HAL_MILLISEC_PER_SEC);

    if (err > 0)
    {
        if (pollFds[0].revents & POLLIN) {
#ifdef WIN32
            err = recv(ctrl_sock_fd, buf, len, 0);
#else
            err = (int)recv(ctrl_sock_fd, buf, (size_t)len, 0);
#endif
            if (err >= 0)
            {
                result = err;
            }
            else
            {
                SXM_HAL_ERROR_SOCKET("recv() failed", err);
            }
        }
        else {
            SXM_HAL_ERROR("poll() returned error revents = %d", pollFds[0].revents);
        }
    }
    else
    {
        SXM_HAL_ERROR_SOCKET("poll() failed", err);
    }

    return result;
}

/*******************************************************************************
* Function    : send_ctrl_req_w_confirm
*
* Description : Sends control request to the socket and waits for the response
*
* Parameters  : 
*            1: ctrl_sock_fd - socket to send request to
*            2: signal - request to be sent
*            3: state - state of the signal
*
* Returns     : 0 => Ok, otherwise -1
*******************************************************************************/
static int send_ctrl_req_w_confirm(
                 SXE_SOCKET ctrl_sock_fd,
                 const char* signal,
                 const char* state) {
    int err = 0;
    char* httpReq;
    int result = SXM_HAL_EXIT_FAIL;
    char socket_read_buf[SOCKET_READ_BUFFER_SIZE];

    httpReq = compose_http_request(signal, state);
    if (httpReq != NULL)
    {
        err = sxe_send(ctrl_sock_fd, httpReq, strlen(httpReq), 0);
        if (err < 0)
        {
            SXM_HAL_ERROR_SOCKET("Send http request error", err);
            SXM_HAL_ERROR("Failed to send %s %s request", signal, state);
            goto error;
        }

        memset(socket_read_buf, 0, sizeof(socket_read_buf));

        if((err = read_ctrl_resp(ctrl_sock_fd, socket_read_buf, sizeof(socket_read_buf) - 1)) > 0)
        {
            char* ok_resp_pos = 0;

            SXM_HAL_DEBUG("Received response: %s", socket_read_buf);
            ok_resp_pos = strstr(socket_read_buf, "200 OK");

            if (NULL != ok_resp_pos)
            {
                result = SXM_HAL_EXIT_OK;
            }
            else
            {
                SXM_HAL_ERROR("Received response but not OK");
            }
        }
        else
        {
            SXM_HAL_ERROR_SOCKET("Failed to get response", err);
        }
    }

error:
    if (httpReq != NULL)
    {
        free(httpReq);
    }

    return result;
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_start
*
* Description : Starts hal thread execution
*
* Parameters  : none
*
* Returns     : 0 => Ok, otherwise -1
*
*******************************************************************************/
static int sxm_hal_hw_start(void) {
    int result = SXM_HAL_EXIT_FAIL;
    int err = 0;
    struct sockaddr_in sockaddr;
    int flag = 1;

    SXM_HAL_ENTER_API("");

    // Open stream socket
    if ((sock_fd = socket(AF_INET, SOCK_STREAM, 0)) == -1) {
        SXM_HAL_ERROR_SOCKET("Error opening socket()", sock_fd);
        goto error;
    }

    err = setsockopt(sock_fd,
                            IPPROTO_TCP,
                            TCP_NODELAY,
                            (char *) &flag,
                            sizeof(int));
    if (err < 0)
    {   /* Not fatal error, just let us know for debugging */
        SXM_HAL_ERROR_SOCKET("TCP_NODELAY option setting failed", result);
    }

    memset(&sockaddr, 0, sizeof(sockaddr));
    sockaddr.sin_family = AF_INET;

    // Set destination IP number
    err = inet_pton(AF_INET, ipaddr, &(sockaddr.sin_addr));
    if (err == 0)
    {
        SXM_HAL_ERROR("Invalid address: %s", ipaddr);
        goto error;
    }
    else if (err < 0) {
        SXM_HAL_ERROR_SOCKET("Error inet_pton()", err);
        goto error;
    }

    /* Set destination port number */
    sockaddr.sin_port = htons(stream_port);              

    err = connect(sock_fd, (struct sockaddr *)&sockaddr, sizeof(struct sockaddr));
    if (err < 0)
    {
        SXM_HAL_ERROR_SOCKET("Stream socket connection failed", err);
        goto error;
    }

    result = SXM_HAL_EXIT_OK;

error:
    SXM_HAL_LEAVE_API("result = %d", result);
    return result;
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_stop
*
* Description : Stops hal thread execution
*
* Parameters  : none
*
* Returns     : 0 => Ok, otherwise -1
*
*******************************************************************************/
static int sxm_hal_hw_stop(void) {
    int result = SXM_HAL_EXIT_OK;

    SXM_HAL_ENTER_API("");

    //Close sock_fd. It will make "poll()" go out of loop
    if (INVALID_FD != sock_fd) {
        result = sxe_close_socket(sock_fd);
        if (0 != result) {
            SXM_HAL_ERROR_SOCKET("Error for close function", result);
        }
        sock_fd = INVALID_FD;
    }

    SXM_HAL_LEAVE_API("result = %d", result);

    return result;
}

/************************************************************************
 *                                                                      *
 *            External Interface                                        *
 *            ==================                                        *
 *                                                                      *
 ************************************************************************/
/*******************************************************************************
*
* Function    : sxm_hal_hw_init
*
* Description : Initializes hal setting ip address and port
*
* Parameters  :
*           1 : ip_addr  = a port name
*           2 : print_callback - callback function to log debug and error messages
*
* Returns     : none
*
*******************************************************************************/
int sxm_hal_hw_init(const char* ip_addr, SXMHALPrintCallback_t print_callback) {
    int result = SXM_HAL_EXIT_FAIL;
    int err = 0;
    SXE_SOCKET ctrl_sock_fd = INVALID_FD;
    char* httpReq = NULL;
    char socket_read_buf[SOCKET_READ_BUFFER_SIZE];
    char *stream_port_number_start;
    char *stream_port_number_end;
    char stream_port_buf[7];

    sxm_hal_print_callback = print_callback;

    SXM_HAL_ENTER_API("");

    err = parse_ip_and_port(ip_addr);
    if (SXM_HAL_EXIT_OK != err) {
        // Wrong parameter
        SXM_HAL_ERROR("Wrong ip_address:port");
        goto error;
    }

#ifdef WIN32
    {
        WSADATA wsaData;

        err = WSAStartup(MAKEWORD(2, 2), &wsaData);
        if (err != 0) {
            /* Tell that we could not find a usable */
            /* Winsock DLL.                         */
            SXM_HAL_ERROR_SOCKET("WSAStartup failed with error", err);
            goto error;
        }
    }
#endif

    ctrl_sock_fd = open_control_socket();

    if (INVALID_FD != ctrl_sock_fd)
    {
        // Request stream port number
        httpReq = compose_http_request(NULL, NULL);

        if (httpReq != NULL)
        {
            err = sxe_send(ctrl_sock_fd, httpReq, strlen(httpReq), 0);
            if (err < 0)
            {
                SXM_HAL_ERROR_SOCKET("Failed to send INFO http request", err);
                goto error;
            }

            memset(socket_read_buf, 0, sizeof(socket_read_buf));
            memset(stream_port_buf, 0, sizeof(stream_port_buf));

            while((err = read_ctrl_resp(ctrl_sock_fd, socket_read_buf, sizeof(socket_read_buf) - 1)) > 0)
            {
                stream_port_number_start = strstr(socket_read_buf, "\"streamPort");

                if (NULL != stream_port_number_start)
                {
                    /* A streamPort found in the responce.
                       Now parse it.*/
                    stream_port_number_start += 15; 
                    /* 15 is the length of "streamPort": " substring. 
                       Now the stream_port_number_start points exactly on stream port number.
                       Find end of the port number substring*/
                    SXM_HAL_DEBUG("Found stream port in the responce: %s ", stream_port_number_start);

                    stream_port_number_end = strstr(stream_port_number_start, "\",");

                    if (NULL != stream_port_number_end)
                    {
                        // Copy stream port number substring
                        strncpy(stream_port_buf, stream_port_number_start, sizeof(stream_port_buf) - 1);

                        SXM_HAL_DEBUG("Stream port number has been parsed: %s ", stream_port_buf);
                        break;
                    }
                }
            }
        }
    }
    else
    {
        SXM_HAL_ERROR_SOCKET("Open ctrl socket failed", ctrl_sock_fd);
        goto error; 
    }

    stream_port = (unsigned short)atoi(stream_port_buf);

    SXM_HAL_DEBUG("Stream port is %d ", stream_port);

    if (stream_port != 0) {
        result = sxm_hal_hw_start();
    }

error:
    if (NULL != httpReq)
    {
        free(httpReq);
    }    
    
    if (INVALID_FD != ctrl_sock_fd)
    {
        err = sxe_close_socket(ctrl_sock_fd);
        if (0 != err) {
            SXM_HAL_ERROR_SOCKET("Error for close function", err);
        }
    }

    SXM_HAL_LEAVE_API("result = %d", result);

    return result;
}

 /*******************************************************************************
 *
 * Function    : sxm_hal_hw_term
 *
 * Description : Terminates hal hw
 *
 * Parameters  : none
 *
 * Returns     : none
 *
 *******************************************************************************/
void sxm_hal_hw_term(void){
    SXM_HAL_ENTER_API("");

    sxm_hal_hw_stop();
#ifdef WIN32
    WSACleanup();
#endif

    SXM_HAL_LEAVE_API("");
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_select
*
* Description : Checks for data available in port and waits for the specified timeout
*
* Parameters  :
*           1 : timeout - timeout to wait in milliseconds
*
* Returns     : 0 if timeout has expired, 
*               1 if data has become available,
*              -1 if an error has happened.
*
*******************************************************************************/
int sxm_hal_hw_select(int timeout)
{
    int result;
    int err;
    int repeat;

    SXM_HAL_ENTER_API("");

    do {
        SXE_POLLFD pollFds[1];
        pollFds[0].fd = sock_fd;
        pollFds[0].events = POLLIN;
        pollFds[0].revents = 0;

        result = sxe_poll(pollFds, 1, timeout);
        repeat = 0;

        if (result < 0) {
            err = errno;
            if (err != EINTR) {
                SXM_HAL_ERROR("poll() result = %d, errno = %d(%s)", result, err, strerror(err));
            }
            else {
                /* poll() has been interrupted by a signal, repeat */
                repeat = 1;
            }
        }
        else if (result == 0) {
            SXM_HAL_DEBUG("poll() result = 0");
        }
        else {
            SXM_HAL_DEBUG("poll() result = %d, pollFds[0].revents = %d", result, pollFds[0].revents);
            if (pollFds[0].revents & (POLLERR | POLLHUP | POLLNVAL)) {
                SXM_HAL_ERROR("poll() revents error: %d", pollFds[0].revents);
                result = -1;
            }
            else if (pollFds[0].revents & POLLIN) {
                result = 1;
            }
            else {
                result = 0;
            }
        }
    } while (repeat);

    SXM_HAL_LEAVE_API("");

    return result;
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_rx
*
* Description : Reads data from port
*
* Parameters  :
*           1 : buffer - pointer to the buffer to store data
*           2 : pl - size of the buffer
*
* Returns     : count of bytes actually read or -1 if an error happened
*
*******************************************************************************/
int sxm_hal_hw_rx(unsigned char *buffer, unsigned int pl)
{
    int result = 0;
    SXM_HAL_ENTER_API("");

    if (NULL == buffer || pl == 0)
    {
        SXM_HAL_ERROR("Empty buffer provided");
        SXM_HAL_LEAVE_API("Error");
        return SXM_HAL_EXIT_FAIL;
    }

#ifdef WIN32
    result = recv(sock_fd, (char *)buffer, pl, 0);
#else
    result = (int)read(sock_fd, buffer, pl);
#endif

    if (result < 0) {
        SXM_HAL_ERROR("Failed to read from socket");
    }

    SXM_HAL_LEAVE_API("Bytes read: %d", result);

    return result;
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_tx
*
* Description : Transmits data.
*
* Parameters  :
*           1 : buffer  = pointer to a transmit buffer
*           2 : pl      = buffer length
*
* Returns     : SXM_HAL_EXIT_FAIL in case of failure
*               SXM_HAL_EXIT_OK in case of success
*
*******************************************************************************/
int sxm_hal_hw_tx(unsigned char *buffer, unsigned int pl) {
    int err = 0;
    int written = 0;
    unsigned int writtenSum = 0;
    unsigned int i = 0;

    SXM_HAL_ENTER_API("");

    if (NULL == buffer || pl == 0)
    {
        SXM_HAL_ERROR("Empty buffer provided");
        SXM_HAL_LEAVE_API("Error");
        return SXM_HAL_EXIT_FAIL;
    }

    while ((writtenSum < pl) && (i <= pl)) {
#ifdef WIN32
        written = send(sock_fd, (const char *)(buffer + writtenSum), pl - writtenSum, 0);
#else
        written = (int)write(sock_fd, buffer + writtenSum, pl - writtenSum);
#endif
        if (written < 0){
            SXM_HAL_ERROR_SOCKET("Failed to write to the socket", written);
            err = -1;
            goto error;
        }
        writtenSum += (unsigned int)written;
        i++;
    }

    if (writtenSum < pl && i > pl) {
        SXM_HAL_ERROR("Written bytes %d instead of requested %d", writtenSum, pl);
        err = -1;
    }

error:
    SXM_HAL_LEAVE_API("Bytes written: %d", writtenSum);

    return ((!err) ? SXM_HAL_EXIT_OK : SXM_HAL_EXIT_FAIL);
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_change_baud_rate
*
* Description : Changes hw baud rate
*
* Parameters  :
*           1 : baud_rate  = baud rate value
*
* Returns     : 0 => Ok, otherwise -1
*
*******************************************************************************/
int sxm_hal_hw_change_baud_rate(unsigned int baud_rate) {
    // Nothing to do here
    (void)baud_rate;
    return 0;
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_powerup
*
* Description : Allows the caller to power on
*
* Parameters  : none
*
* Returns     : 0 => Ok, otherwise -1
*
*******************************************************************************/
void sxm_hal_hw_powerup(void)
{
    int err = 0;
    SXE_SOCKET ctrl_sock_fd;
    struct timespec sleepSpec;

    SXM_HAL_ENTER_API("");

    ctrl_sock_fd = open_control_socket();
    if (INVALID_FD == ctrl_sock_fd)
    {
        SXM_HAL_ERROR_SOCKET("Open ctrl socket failed", ctrl_sock_fd);
        goto error; 
    }

    err = send_ctrl_req_w_confirm(ctrl_sock_fd, SIGNAL_BATTERY, SIGNAL_STATE_ON);
    if (err < 0) goto error;

    sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
    sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

    err = send_ctrl_req_w_confirm(ctrl_sock_fd, SIGNAL_ENABLE, SIGNAL_STATE_ON);
    if (err < 0) goto error;

    nanosleep(&sleepSpec, NULL);

    err = send_ctrl_req_w_confirm(ctrl_sock_fd, SIGNAL_RESET, SIGNAL_STATE_OUT);
    if (err < 0) goto error;

    sleepSpec.tv_sec = UART_RESET_CONTINUE_TIME_SEC;
    sleepSpec.tv_nsec = UART_RESET_CONTINUE_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

error:
    if (INVALID_FD != ctrl_sock_fd)
    {
        err = sxe_close_socket(ctrl_sock_fd);
        if (0 != err) {
            SXM_HAL_ERROR_SOCKET("Error for close function", err);
        }
    }

    SXM_HAL_LEAVE_API("");
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_powerdown
*
* Description : Allows the caller to power off
*
* Parameters  : none
*
* Returns     : 0 => Ok, otherwise -1
*
*******************************************************************************/
void sxm_hal_hw_powerdown(void)
{
    int err = 0;
    SXE_SOCKET ctrl_sock_fd;
    struct timespec sleepSpec;

    SXM_HAL_ENTER_API("");

    ctrl_sock_fd = open_control_socket();
    if (INVALID_FD == ctrl_sock_fd)
    {
        SXM_HAL_ERROR_SOCKET("Open ctrl socket failed", ctrl_sock_fd);
        goto error; 
    }

    err = send_ctrl_req_w_confirm(ctrl_sock_fd, SIGNAL_RESET, SIGNAL_STATE_IN);
    if (err < 0) goto error;

    sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
    sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

    err = send_ctrl_req_w_confirm(ctrl_sock_fd, SIGNAL_ENABLE, SIGNAL_STATE_OFF);
    if (err < 0) goto error;

    nanosleep(&sleepSpec, NULL);

    err = send_ctrl_req_w_confirm(ctrl_sock_fd, SIGNAL_BATTERY, SIGNAL_STATE_OFF);
    if (err < 0) goto error;

    sleepSpec.tv_sec = UART_RESET_CONTINUE_TIME_SEC;
    sleepSpec.tv_nsec = UART_RESET_CONTINUE_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

error:
    if (INVALID_FD != ctrl_sock_fd)
    {
        err = sxe_close_socket(ctrl_sock_fd);
        if (0 != err) {
            SXM_HAL_ERROR_SOCKET("Error for close function", err);
        }
    }

    SXM_HAL_LEAVE_API("");
}

#if defined(SXM_HAL_DYNO_INIT_FUNC)
/***************************************************************************//**
 * Dyno HAL entry point prototype for multiple HAL registrations
 * \param[in] callback the function to be called by the implementation
 * \param[in] arg the callback function's argument which the caller has to pass
 *                along with every call to \p callback
 *******************************************************************************/
SXM_HAL_DYNO_INIT_FUNC {
    static const DynoHALInterface gInterface = {
        &sxm_hal_hw_powerup,
        &sxm_hal_hw_powerdown,
        &sxm_hal_hw_init,
        &sxm_hal_hw_term,
        &sxm_hal_hw_tx,
        &sxm_hal_hw_rx,
        &sxm_hal_hw_select,
        &sxm_hal_hw_change_baud_rate
    };

    return callback("ip", &gInterface, arg);
}
#endif
