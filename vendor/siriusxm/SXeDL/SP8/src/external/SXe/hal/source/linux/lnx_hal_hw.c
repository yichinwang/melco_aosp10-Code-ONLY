/************************************************************************
 *                                                                      *
 *              SXM_HAL_HW.C                                            *
 *            ================                                          *
 *                                                                      *
 *    Interface through a standard serial port                          *
 *                                                                      *
 ************************************************************************/

#include <errno.h>
#include <fcntl.h>
#include <stdarg.h>
#include <stdio.h>
#include <string.h>
#include <sys/ioctl.h>
#include <sys/select.h>
#include <sys/stat.h>
#include <termios.h>
#include <unistd.h>
#include <poll.h>

#include "lnx_hal_options.h"

static int uart_fd = INVALID_FD;
static char uart_port_name[MAX_PORT_NAME_LENGTH];
static int uart_pipe[2] = {INVALID_FD, INVALID_FD};

// Callback function to print log data
static void (*sxm_hal_print_callback)(int, const char*);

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
        vsnprintf(buffer, sizeof(buffer), fmt, ap);
        callback(type, buffer);
        va_end(ap);
    }
    return;
}

/*******************************************************************************
*
* Function    : map_baud_to_termios_speed
*
* Description : Maps baud value to termios speed
*
* Parameters  :
*          1  :  baud = baud value
*
* Returns     :  none
*
*******************************************************************************/
static unsigned int map_baud_to_termios_speed(unsigned int baud) {
    switch(baud) {
    case 57600:
        return B57600;
    case 115200:
        return B115200;
    case 230400:
        return B230400;
    case 460800:
        return B460800;
    case 921600:
        return B921600;

    default:
        // Fallback to the 115200 for unknown speed
        return B115200;
    }
}

/*******************************************************************************
*
* Function    : setup_uart
*
* Description : Maps baud value to termios speed
*
* Parameters  :
*          1  : baud = baud value
*
* Returns     : SXM_HAL_EXIT_FAIL in case of failure
*               SXM_HAL_EXIT_OK in case of success
*
*******************************************************************************/
static int setup_uart(unsigned int baud) {
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    struct termios options;
    unsigned int value = map_baud_to_termios_speed(baud);

    SXM_HAL_DEBUG("Setup_uart start %d", baud);
    tcgetattr(uart_fd, &options);

    options.c_iflag = IGNPAR;
    options.c_oflag = 0;
    options.c_lflag = 0;

    cfsetispeed(&options, value);
    cfsetospeed(&options, value);

    tcflush(uart_fd, TCIFLUSH);

    result = tcsetattr(uart_fd, TCSANOW, &options);

    err = errno;

    if (0 != result)
    {
        SXM_HAL_ERROR("tcsetattr() error:");
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    result = SXM_HAL_EXIT_OK;
    goto success;

    error:
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

    success:
    return result;
}

/*******************************************************************************
*
* Function    : lnx_hal_hw_set_signal
*
* Description : Allows the caller to set RTS and DTR on the provided port
*
* Parameters  :
*           1 : eSignal  = COM signal type
*           2 : bEnable  = signal value
*
* Returns     : 0 => Ok, otherwise -1
*
*******************************************************************************/
int lnx_hal_hw_set_signal(SXM_HAL_COM_SIGNAL eSignal, int bEnable)
{
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    int signals = 0;

    /* Get port status */
    result = ioctl(uart_fd, TIOCMGET, &signals);

    if (0 != result) {
        err = errno;
        goto error;
    }
    else {
        SXM_HAL_DEBUG("Got port status: (%d)", (int)signals);

        switch (eSignal) {
            case SXM_HAL_RTS: {
                signals = bEnable ? signals | TIOCM_RTS : signals & ~(TIOCM_RTS);
            }
            break;
            case SXM_HAL_DTR: {
                signals = bEnable ? signals | TIOCM_DTR : signals & ~(TIOCM_DTR);
            }
            break;
            default: {
                SXM_HAL_DEBUG("Unknown signal %d", (int)eSignal);
                result = SXM_HAL_EXIT_FAIL;
            }
            break;
        }

        if (result != SXM_HAL_EXIT_OK) {
            goto error;
        }

        /* Set port status */
        result = ioctl(uart_fd, TIOCMSET, &signals);

        if (0 != result) {
            err = errno;
            goto error;
        }
    }

    goto success;

error:
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    result = SXM_HAL_EXIT_FAIL;
    errno = err;

success:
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
* Description : Initializes qdriver setting port number
*
* Parameters  :
*           1 : device_path  = a device path
*           2 : print_callback - callback function to log debug and error messages
*
* Returns     : none
*
*******************************************************************************/
int sxm_hal_hw_init(const char* device_path, void (*print_callback)(int, const char *)) {
    int result = SXM_HAL_EXIT_OK;
    int err = 0;

    sxm_hal_print_callback = print_callback;

    SXM_HAL_ENTER_API("");

    if ((device_path != NULL) && (strlen(device_path) < MAX_PORT_NAME_LENGTH)) {
        struct stat file_stat_buffer;
        result = stat(device_path, &file_stat_buffer);

        if ( 0 == result ) {
            strncpy(uart_port_name, device_path, MAX_PORT_NAME_LENGTH);
            SXM_HAL_DEBUG("Setting port number %s", uart_port_name);
        } else {
            err = errno;
            SXM_HAL_ERROR("Wrong serial port name");
            goto error;
        }
    } else {
        // Wrong parameter - use default serial port
        SXM_HAL_ERROR("Setting Default port number");
        strncpy(uart_port_name, DEFAULT_SERIAL_PORT, MAX_PORT_NAME_LENGTH);
        uart_port_name[MAX_PORT_NAME_LENGTH - 1] = '\0';
    }

    /* Open the uart */
    uart_fd = open(uart_port_name, O_RDWR);
    if (INVALID_FD == uart_fd) {
        err = errno;
        goto error;
    }

    /* Set non-blocking mode */
    result = fcntl(uart_fd, F_GETFL, NULL);
    if (result < 0) {
        err = errno;
        SXM_HAL_ERROR("Error fcntl(..., F_GETFL)");
        SXM_FD_CLOSE(uart_fd);
        goto error;
    }

    result |= O_NONBLOCK;
    result = fcntl(uart_fd, F_SETFL, result);
    if (result < 0) {
        err = errno;
        SXM_HAL_ERROR("Error fcntl(..., F_SETFL)");
        SXM_FD_CLOSE(uart_fd);
        goto error;
    }

    /* initialize control pipes */
    result = pipe(uart_pipe);
    if (0 != result) {
        err = errno;
        SXM_HAL_ERROR("pipe() failed, %d", err);
        SXM_FD_CLOSE(uart_fd); 
        goto error; 
    }

    /* This part is working good for the Gen7 module, for gen8 this code
     * adds one redundant config since on this speed no one does communication
     * and later the speed will be switched to 460800
     */
    result = setup_uart(57600U);
    if (result != SXM_HAL_EXIT_OK) {
        SXM_FD_CLOSE(uart_fd);
        SXM_FD_CLOSE(uart_pipe[0]);
        SXM_FD_CLOSE(uart_pipe[1]);
        err = EFAULT;
        goto error;
    }

    sxm_hw_gpio_init();

    SXM_HAL_DEBUG("Success: uart_fd = (%d)", uart_fd);
    goto success;

error:
    result = SXM_HAL_EXIT_FAIL;
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    SXM_HAL_LEAVE_API("");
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

    sxm_hw_gpio_term();

    SXM_FD_CLOSE(uart_fd);
    SXM_FD_CLOSE(uart_pipe[0]);
    SXM_FD_CLOSE(uart_pipe[1]);

    SXM_HAL_LEAVE_API("");

    return;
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
    int result, err,repeat;
    struct pollfd pollFds[2];
    pollFds[0].fd = uart_fd;
    pollFds[0].events = POLLIN;
    pollFds[0].revents = 0;
    pollFds[1].fd = uart_pipe[0];
    pollFds[1].events = POLLIN;
    pollFds[1].revents = 0;

    SXM_HAL_ENTER_API("timeout: %d", timeout);

    do {
        repeat = 0;

        result = poll(&pollFds[0], sizeof(pollFds) / sizeof(pollFds[0]), timeout);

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
            /* Check the data first */
            if (((pollFds[0].revents | pollFds[1].revents) & (POLLERR | POLLHUP | POLLNVAL)) != 0) {
                SXM_HAL_ERROR("poll() revents error: [1]%08x, [1]%08x", pollFds[0].revents, pollFds[1].revents);
                result = -1;
            }
            else if (((pollFds[0].revents | pollFds[1].revents) & POLLIN) != 0) {
                result = 1;
            }
            else {
                result = 0;
            }
        }
    } while (repeat);

    SXM_HAL_LEAVE_API("result: %d", result);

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
* Returns     : count of bytes aclually read or -1 if an error happened
*
*******************************************************************************/
int sxm_hal_hw_rx(unsigned char *buffer, unsigned int pl) {
    int result = 0;
    SXM_HAL_ENTER_API("buffer: %p, pl: %u", buffer, pl);

    if ((buffer == NULL) || (pl == 0U)) {
        SXM_HAL_ERROR("Empty buffer provided");
        SXM_HAL_LEAVE_API("Error");
        result = SXM_HAL_EXIT_FAIL;
    }
    else {
        result = (int)read(uart_fd, buffer, pl);
        if (result < 0) {
            SXM_HAL_ERROR("Failed to read from serial driver");
        }
    }

    SXM_HAL_LEAVE_API("result: %d", result);

    return result;
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_tx
*
* Description : Transmits data. If both \p buffer and \p pl are nil-like values
*               the function does unlock of the waiter's thread which may be
*               blocked on the uart file descriptor.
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

    SXM_HAL_ENTER_API("buffer: %p, pl: %u", buffer, pl);

    /* Process the special case */
    if ((buffer == NULL) && (pl == 0U) && (uart_pipe[1] != INVALID_FD)) {
        SXM_HAL_DEBUG("Earlier termination required");
        if (write(uart_pipe[1], &uart_pipe[0], sizeof(uart_pipe)) == sizeof(uart_pipe)) {
            err = SXM_HAL_EXIT_OK;
            SXM_HAL_DEBUG("Pipe write() ok");
        }
        else {
            err = SXM_HAL_EXIT_FAIL;
            SXM_HAL_DEBUG("Pipe write() failed, %d", errno);
        }
        SXM_HAL_LEAVE_API("err: %d", err);
        return err;
    }

    if ((NULL == buffer) || (pl == 0))
    {
        SXM_HAL_ERROR("Empty buffer provided");
        SXM_HAL_LEAVE_API("Error");
        return SXM_HAL_EXIT_FAIL;
    }

    while ((writtenSum < pl) && (i <= pl)) {
        written = (int)write(uart_fd, buffer + writtenSum, pl - writtenSum);
        if (written < 0) {
            err = errno;
            SXM_HAL_ERROR("Failed to write to uart driver:");
            goto error;
        }
        writtenSum += (unsigned int)written;
        i++;
    }

    if ((writtenSum < pl) && (i > pl)) {
        err = ECANCELED;
        goto error;
    }

    goto success;

error:
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    SXM_HAL_LEAVE_API("Written: %d bytes", writtenSum);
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
    int result;

    SXM_HAL_ENTER_API("baud_rate: %u", baud_rate);

    result = setup_uart(baud_rate);

    SXM_HAL_LEAVE_API("");

    return result;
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

    return callback("uart", &gInterface, arg);
}
#endif
