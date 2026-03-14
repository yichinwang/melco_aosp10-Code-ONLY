/************************************************************************
 *                                                                      *
 *            SXM_HAL_GPIO.C                                            *
 *            ==================                                        *
 *                                                                      *
 *    Control Handler for Radio with reset, and pin remapping           *
 *    This uses the DTR/RTS pins to control a module or mimosa          *
 *                                                                      *
 ************************************************************************/
#include "uartip_hal_options.h"

#include "gpioip.h"

static SXE_SOCKET gpioip_fd = INVALID_FD;

/*******************************************************************************
*
* Function    : gpioip_pack_uint16_t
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
static void gpioip_pack_uint16_t(int pack, uint16_t *num) {
    if (pack) {
    	*num = htons(*num);
    } else {
        *num = ntohs(*num);
    }
}

/*******************************************************************************
*
* Function    : sxm_hal_gpio_open
*
* Description : Opens the connection to the specified address and port
*
* Parameters  :
*           1 : addr  = address string
*
* Returns     : SXM_HAL_EXIT_FAIL in case of failure
*               SXM_HAL_EXIT_OK in case of success
*
*******************************************************************************/
static int sxm_hal_gpio_open(const char* addr){
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    SXE_SOCKET fd = INVALID_FD;
    const char divider[2]=":";
    char* input_buffer = NULL;
    size_t input_buffer_len = 0;
    char* token = NULL;
    char* ipAddr = NULL;
    unsigned short ipPort2 = 0;
    struct sockaddr_in sockaddr;
    int flag = 1;
#ifdef WIN32
    unsigned long arg = 0;
#endif

    if (NULL == addr) {
        SXM_HAL_ERROR("failed to parse ip and port number. Supplied ip:port is NULL.");
        err = EINVAL;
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

        if (NULL == token)
        {
            err = EINVAL;
            SXM_HAL_ERROR("failed to parse first port number");
            goto error;
        }
        
        token = strtok(NULL, divider);

        if (NULL != token)
        {
            // Here token represents port number
            int port = atoi(token);
            if ((port >= 0) && (port < 0x10000)) {
                ipPort2 = (unsigned short)port;
            }
            else {
                err = EINVAL;
                SXM_HAL_ERROR("the second port number exceeds the range (0-65535)");
                goto error;
            }

        }
        else
        {
            err = EINVAL;
            SXM_HAL_ERROR("failed to parse the second port number");
            goto error;
        }        
    }
    else {
        err = EINVAL;
        SXM_HAL_ERROR("failed to parse ip address");
        goto error;
    }

    SXM_HAL_DEBUG("successfully parsed ip %s and port2 num %d", ipAddr, ipPort2);

    //OPEN EXTERNAL TCP SOCKET:
    fd = socket(AF_INET, SOCK_STREAM, 0);
    if (INVALID_FD == fd) {
        err = errno;
        SXM_HAL_ERROR("AF_INET SOCK_STREAM socket creating failed!");
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    result = setsockopt(fd, IPPROTO_TCP, TCP_NODELAY, (char *)&flag, sizeof(int));
    if (result < 0)
    {   /* Not fatal error, just let us know for debugging */
        err = errno;
        SXM_HAL_ERROR("TCP_NODELAY option setting failed: result = %d, error : %s(%d)", result, strerror(err), err);
    }

    memset(&sockaddr, 0, sizeof(sockaddr));
    sockaddr.sin_family = AF_INET;

    // Set destination IP number
    if ((result = inet_pton(AF_INET, ipAddr, &(sockaddr.sin_addr))) == 0)
    {
        SXM_HAL_ERROR("Invalid address: %s", ipAddr);
        err = EFAULT;
        goto error;
    }
    else if (SXM_HAL_EXIT_FAIL == result) {
        err = errno;
        SXM_HAL_ERROR("Failed inet_pton() call!");
        goto error;
    }

    // Set destination port number
    sockaddr.sin_port = htons(ipPort2);

    // Set non-blocking mode
#ifdef WIN32
    arg = 1;
    result = ioctlsocket(fd, FIONBIO, &arg);
    if (err < 0)
    {
        SXM_HAL_ERROR_SOCKET("Error ioctlsocket(..., FIONBIO, ...)", err);
        goto error;
    }
#else
    result = fcntl(fd, F_GETFL, NULL);
    if (result < 0) {
        err = errno;
        SXM_HAL_ERROR("Error fcntl(..., F_GETFL): result = %d, error : %s(%d)", result, strerror(err), err);
        goto error;
    }
    result |= O_NONBLOCK;
    result = fcntl(fd, F_SETFL, result);
    if (result < 0) {
        err = errno;
        SXM_HAL_ERROR("Error fcntl(..., F_SETFL): result = %d, error : %s(%d)", result, strerror(err), err);
        goto error;
    }
#endif

    //Connect to server
    result = connect(fd, (struct sockaddr *)&sockaddr, sizeof(struct sockaddr));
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
                // Wait for the socket to become ready for writing
#ifdef WIN32
                WSAPOLLFD pollFds[1];
#else
                struct pollfd pollFds[1];
#endif
                pollFds[0].fd = fd;
                pollFds[0].events = POLLOUT;
                pollFds[0].revents = 0;

#ifdef WIN32
                result = WSAPoll(&pollFds[0], 1, CONNECTION_TIMEOUT_SEC * SXM_HAL_MILLISEC_PER_SEC);
#else
                result = poll(&pollFds[0], 1, CONNECTION_TIMEOUT_SEC * SXM_HAL_MILLISEC_PER_SEC);
#endif
                if (result < 0) {
                    err = errno;
                    if (err != EINTR) {
                        SXM_HAL_ERROR("Error poll(): result = %d, error : %s(%d)", result, strerror(err), err);
                        goto error;
                    }
                }
                else if (result > 0) {
                    if (pollFds[0].revents & POLLOUT) {
                        // Socket selected for write
                        socklen_t lon = sizeof(int);
                        int opt = 0;
                        result = getsockopt(fd, SOL_SOCKET, SO_ERROR, (void*)(&opt), &lon);
                        if (result < 0) {
                            err = errno;
                            SXM_HAL_ERROR("Error getsockopt(): result = %d, error : %s(%d)", result, strerror(err), err);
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
                        SXM_HAL_ERROR("Error poll(): revents = %d", pollFds[0].revents);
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
            SXM_HAL_ERROR("Socket connection failed: result = %d, error : %s(%d)", result, strerror(err), err);
            goto error;
        }
    }

    SXM_HAL_DEBUG("Successfully connected to gpioip server.");

    gpioip_fd = fd;
    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    if (INVALID_FD != fd){
#ifdef WIN32
        if (SXM_HAL_EXIT_FAIL == closesocket(fd)) {
#else
        if(SXM_HAL_EXIT_FAIL == close(fd)){
#endif
#ifndef SXM_DEBUG_PRODUCTION
            int lerr = errno;
            SXM_HAL_ERROR("(%d) %s", lerr, strerror(lerr));
#endif
        }
        fd = INVALID_FD;
    }

    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    result = SXM_HAL_EXIT_FAIL;
    errno = err;

success:
    if (NULL != input_buffer){
        free(input_buffer);
    }

    return result;
}

/*******************************************************************************
*
* Function    : sxm_hal_gpio_write
*
* Description : Writes data to the specified socket, performs non-blocking operation
*
* Parameters  :
*           1 : fd      = fd of the destination socket
*           2 : vptr    = pointer to the buffer containing data
*           3 : n       = number of bytes to write
*
* Returns     : Number of bytes written or (SXM_HAL_EXIT_FAIL) in case of error
*
*******************************************************************************/
static int sxm_hal_gpio_write(SXE_SOCKET fd, const void *vptr, size_t n)
{
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    int ntry = 0;

    do {
        // Check if socket is ready for writing
#ifdef WIN32
        WSAPOLLFD pollFds[1];
#else
        struct pollfd pollFds[1];
#endif
        pollFds[0].fd = fd;
        pollFds[0].events = POLLOUT;
        pollFds[0].revents = 0;

#ifdef WIN32
        result = WSAPoll(&pollFds[0], 1, SOCKET_READY_TIME_USEC / SXM_HAL_MICROSEC_PER_MILLISEC);
#else
        result = poll(&pollFds[0], 1, SOCKET_READY_TIME_USEC / SXM_HAL_MICROSEC_PER_MILLISEC);
#endif
        if (result < 0) {
            err = errno;
            if (err != EINTR) {
                SXM_HAL_ERROR("Error poll(): result = %d, error : %s(%d)", result, strerror(err), err);
                break;
            }
        } 
        else if (result > 0) {
            if (pollFds[0].revents & POLLOUT) {
                // Yes, try to write data
                result = (int)send(fd, vptr, n, 0);
                if (result < 0) {
                    err = errno;
                    if ((err != EINTR) &&
                        (err != ENOBUFS) &&
                        (err != EWOULDBLOCK)
#if (EAGAIN != EWOULDBLOCK)
                        && (err != EAGAIN)
#endif
                        ) {
                        // Fatal error, exit.
                        SXM_HAL_ERROR("Error write(): result = %d, error : %s(%d)", result, strerror(err), err);
                        break;
                    }
                }
                else {
                    // Write Ok, exit;
                    break;
                }
            }
            else {
                SXM_HAL_ERROR("Error poll(): revents = %d", pollFds[0].revents);
                break;
            }
        }
        else {
            SXM_HAL_ERROR("Timeout in poll(), exit.");
            break;
        }
    } while (++ntry <= MAX_RESEND_ATTEMPTS);

    if (ntry > MAX_RESEND_ATTEMPTS) { 
        SXM_HAL_ERROR("Max %d attempts to write failed, let's give up", ntry);
    }

    return result;
}

/*******************************************************************************
*
* Function    : sxm_hal_gpio_sendLevel
*
* Description : Sends the request to the server to set the specified gpio to the
*               specified level
*
* Parameters  :
*           1 : sockfd  = fd of the destination socket
*           2 : gpio    = gpio number
*           3 : level   = level value
*
* Returns     : None
*
*******************************************************************************/
static void sxm_hal_gpio_sendLevel(SXE_SOCKET sockfd, uint8_t gpio, uint8_t level) {
    struct gpioip_op_common header;
    char* pHeader = (char*)&header;
    struct gpioip_op_level lvl;

    memset(&header, 0, sizeof(header));
    header.version = GPIOIP_VERSION;
    header.code = GPIOIP_OP_FLAG_REQUEST | GPIOIP_OP_LEVEL;
    GPIOIP_PACK_OP_COMMON(PACK, &header);
   
    if ((int)sizeof(header) > sxm_hal_gpio_write(sockfd, pHeader, sizeof(header))) {
        SXM_HAL_ERROR("failed to send header");
        return;
    }

    memset(&lvl, 0, sizeof(lvl));
    lvl.gpio = gpio;
    lvl.level = level;
    GPIOIP_PACK_OP_LEVEL(PACK, &lvl);

    if ((int)sizeof(lvl) > sxm_hal_gpio_write(sockfd, &lvl, sizeof(lvl))) {
        SXM_HAL_ERROR("failed to send level");
        return;
    }
}

/*******************************************************************************
*
* Function    : sxm_hal_gpio_sendLevel
*
* Description : Receives the gpio level value
*
* Parameters  :
*           1 : sockfd  = fd of the destination socket
*           2 : gpio    = pointer to the variable that will contain gpio number
*           3 : level   = pointer to the variable that will contain level value
*
* Returns     : SXM_HAL_EXIT_FAIL in case of failure
*               SXM_HAL_EXIT_OK in case of success
*
*******************************************************************************/
static int sxm_hal_gpio_recvLevel(SXE_SOCKET sockfd, uint8_t* gpio, uint8_t* level) {
    struct gpioip_op_level lvl;

    if (0 >= recv(sockfd, (char *)&lvl, sizeof(lvl), 0)) {
        SXM_HAL_ERROR("failed to get level");
        return SXM_HAL_EXIT_FAIL;
    }

    GPIOIP_PACK_OP_LEVEL(UNPACK, &lvl);
    *gpio = lvl.gpio;
    *level = lvl.level;

    return SXM_HAL_EXIT_OK;
}

/*******************************************************************************
*
* Function    : sxm_hal_gpio_recvCommon
*
* Description : Receives the common reply from the server
*
* Parameters  :
*           1 : sockfd  = fd of the destination socket
*           2 : op      = pointer to the variable that will contain reply code
*
* Returns     : SXM_HAL_EXIT_FAIL in case of failure
*               SXM_HAL_EXIT_OK in case of success
*
*******************************************************************************/
static int sxm_hal_gpio_recvCommon(SXE_SOCKET sockfd, uint16_t *op) {
    struct gpioip_op_common header;

    if (0 >= recv(sockfd, (char *)&header, sizeof(header), 0)) {
        SXM_HAL_ERROR("failed to receive header");
        return SXM_HAL_EXIT_FAIL;
    }
    GPIOIP_PACK_OP_COMMON(UNPACK, &header);
    if (header.version != GPIOIP_VERSION) {
        SXM_HAL_ERROR("invalid version");
        return SXM_HAL_EXIT_FAIL;
    }

    if ((header.code & GPIOIP_OP_FLAG_REQUEST) != GPIOIP_OP_FLAG_REPLY) {
        SXM_HAL_ERROR("invalid reply code");
        return SXM_HAL_EXIT_FAIL;
    }
    *op = header.code & (uint16_t)(~GPIOIP_OP_FLAG_REQUEST);

    return SXM_HAL_EXIT_OK;
}

/*******************************************************************************
*
* Function    : sxm_hal_gpio_set_signal
*
* Description : Allows the caller to set RTS and DTR on the provided port
*
* Parameters  :
*           1 : eSignal  = COM signal type
*           2 : bEnable  = signal value
*
* Returns     : SXM_HAL_EXIT_FAIL in case of failure
*               SXM_HAL_EXIT_OK in case of success
*
*******************************************************************************/
static int sxm_hal_gpio_set_signal(SXM_HAL_COM_SIGNAL eSignal, int bEnable)
{
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    uint8_t gpio = 0;
    uint8_t level = bEnable ? GPIOIP_LEVEL_LOW : GPIOIP_LEVEL_HIGH;
#ifdef WIN32
    WSAPOLLFD pollFds[1];
#else
    struct pollfd pollFds[1];
#endif
    pollFds[0].fd = gpioip_fd;
    pollFds[0].events = POLLIN;
    pollFds[0].revents = 0;

    if (INVALID_FD == gpioip_fd) {
        err = EPIPE;
        SXM_HAL_ERROR("Not initialized");
        goto error;
    }

   if ( SXM_HAL_RTS == eSignal )
    {
        gpio = GPIOIP_INDEX_SXM_SHDN;
        SXM_HAL_DEBUG("RTS/GPIOIP_INDEX_SXM_SHDN");
    }
    else /* ( SXM_HAL_DTR == eSignal ) */
    {
        gpio = GPIOIP_INDEX_SXM_RESET_M;
        SXM_HAL_DEBUG("DTR/GPIOIP_INDEX_SXM_RESET_M");
    }

    SXM_HAL_DEBUG("sendLevel: fd = %d, gpio = %d, level = %d", gpioip_fd, gpio, level);
    sxm_hal_gpio_sendLevel(gpioip_fd, gpio, level);

#ifdef WIN32
    result = WSAPoll(&pollFds[0], 1, GPIOIP_RESPONSE_TIME_USEC / SXM_HAL_MICROSEC_PER_MILLISEC);
#else
    result = poll(&pollFds[0], 1, GPIOIP_RESPONSE_TIME_USEC / SXM_HAL_MICROSEC_PER_MILLISEC);
#endif
    if(result > 0) {
        if (pollFds[0].revents & POLLIN) {
            uint16_t r_op = 0;
            uint8_t  r_gpio = 0;
            uint8_t  r_level = 0;

            result = sxm_hal_gpio_recvCommon(gpioip_fd, &r_op);
            if (result < 0) {
                err = errno;
                SXM_HAL_ERROR("Failed to read server reply header.");
                goto error;
            }
            SXM_HAL_DEBUG("Server replied with op = %d", r_op);
            if (GPIOIP_OP_LEVEL != r_op) {
                err = EFAULT;
                SXM_HAL_ERROR("Unexpected server reply.");
                goto error;
            }
            result = sxm_hal_gpio_recvLevel(gpioip_fd, &r_gpio, &r_level);
            if (result < 0) {
                err = errno;
                SXM_HAL_ERROR("Failed to read server reply content.");
                goto error;
            }
            if (gpio != r_gpio || level != r_level) {
                err = EFAULT;
                SXM_HAL_ERROR("Invalid vaules received in the response: gpio = %d, level = %d", r_gpio, r_level);
                goto error;
            }
        }
        else {
            SXM_HAL_ERROR("poll() returned revents = %d for gpioip_fd = %d", pollFds[0].revents, gpioip_fd);
            goto error;
        }
    } else if (result < 0) {
        err = errno;
        SXM_HAL_ERROR("poll() failed for gpioip_fd = %d", gpioip_fd);
        goto error;
    } else {
        SXM_HAL_DEBUG("poll() return 0 for gpioip_fd = %d", gpioip_fd);
    }

    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    result = SXM_HAL_EXIT_FAIL;
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    return result;
}

/*******************************************************************************
*
* Function    : sxm_hw_gpio_init
*
* Description : Initializes the gpio interface
*
* Parameters  : 
*           1 : addr  = the string containing destination address in the form
*                       X.X.X.X:AA:BB, where X.X.X.X - destination ip address,
*                       AA - uart interface port, BB - gpio interface port
*
* Returns     : SXM_HAL_EXIT_FAIL in case of failure
*               SXM_HAL_EXIT_OK in case of success
*
*******************************************************************************/
int sxm_hw_gpio_init(const char* addr) {
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    struct timespec sleepSpec = {0U, 0L};

    SXM_HAL_DEBUG("Init GPIOIP interface");

    if (INVALID_FD != gpioip_fd) {
        SXM_HAL_DEBUG("Socket opened already: gpioip_fd = %d", gpioip_fd);
    } else {
        result = sxm_hal_gpio_open(addr);
        if (-1 == result) {
            err = errno;
            SXM_HAL_ERROR("Open socket failed");
            goto error;
        }
    }

    SXM_HAL_DEBUG("Put the board in reset and remove power");

    result = sxm_hal_gpio_set_signal(SXM_HAL_DTR, 1);

    if (SXM_HAL_EXIT_OK != result)
    {
        err = errno;
        SXM_HAL_ERROR("Setting signal failed: DTR 1");
        goto error;
    }

    result = sxm_hal_gpio_set_signal(SXM_HAL_RTS, 1);

    if (SXM_HAL_EXIT_OK != result)
    {
        err = errno;
        SXM_HAL_ERROR("Setting signal failed: RTS 1");
        goto error;
    }

    sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
    sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

    SXM_HAL_DEBUG("Success");
    result = SXM_HAL_EXIT_OK;
    goto success;

error:
    result = SXM_HAL_EXIT_FAIL;
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    return result;
}

/*******************************************************************************
*
* Function    :  sxm_hw_gpio_term

* Description :  Terminates the gpio interface
*
* Parameters  :  None
*
* Returns     :  None
*
*
*******************************************************************************/
void sxm_hw_gpio_term(void) {
    if (INVALID_FD != gpioip_fd) {
        SXM_HAL_DEBUG("Close socket gpioip_fd = %d", gpioip_fd);
#ifdef WIN32
        if (closesocket(gpioip_fd) != 0) {
#else
        if(close(gpioip_fd) != 0) {
#endif
#ifndef SXM_DEBUG_PRODUCTION
            int err = errno;
            SXM_HAL_ERROR("(%d) %s", err, strerror(err));
#endif
        }
        gpioip_fd = INVALID_FD;
    } else {
        SXM_HAL_DEBUG("gpioip_fd socket is uninitialized");
    }
}

/************************************************************************
 *                                                                      *
 *            External Interface                                        *
 *            ==================                                        *
 *                                                                      *
 ************************************************************************/

/*******************************************************************************
*
* Function    :  sxm_hal_hw_powerdown

* Description :  This functions performs SAT receiver power down sequence with required timings
*
* Parameters  :  None
*
* Returns     :  None
*
*
*******************************************************************************/
void sxm_hal_hw_powerdown(void) {
    struct timespec sleepSpec;

    SXM_HAL_ENTER_API("");

    sxm_hal_gpio_set_signal(SXM_HAL_DTR, 1);    //reset
    sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
    sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

    sxm_hal_gpio_set_signal(SXM_HAL_RTS, 1);    //shdn
    sleepSpec.tv_sec = UART_RESET_CONTINUE_TIME_SEC;
    sleepSpec.tv_nsec = UART_RESET_CONTINUE_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

    SXM_HAL_LEAVE_API("");
}

/*******************************************************************************
*
* Function    :  sxm_hal_hw_powerup

* Description :  This functions performs SAT receiver power up sequence with required timings
*
* Parameters  :  None
*
* Returns     :  None
*
*
*******************************************************************************/
void sxm_hal_hw_powerup(void) {
    struct timespec sleepSpec;

    SXM_HAL_ENTER_API("");

    sxm_hal_gpio_set_signal(SXM_HAL_RTS, 0);    //shdn
    sleepSpec.tv_sec = UART_SHDN_RESET_TIME_SEC;
    sleepSpec.tv_nsec = UART_SHDN_RESET_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

    sxm_hal_gpio_set_signal(SXM_HAL_DTR, 0);    //reset
    sleepSpec.tv_sec = UART_RESET_CONTINUE_TIME_SEC;
    sleepSpec.tv_nsec = UART_RESET_CONTINUE_TIME_NSEC;
    nanosleep(&sleepSpec, NULL);

    SXM_HAL_LEAVE_API("");
}

