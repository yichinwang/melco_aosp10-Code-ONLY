/************************************************************************
 *                                                                      *
 *              SXM_HAL_HW.C                                            *
 *            ================                                          *
 *                                                                      *
 *    Interface through a standard serial port                          *
 *                                                                      *
 ************************************************************************/

#include <time.h>
#include <fcntl.h>
#include <errno.h>
#include <stdarg.h>
#include <stdio.h>
#include <termios.h>
#include <string.h>
#include <sys/select.h>
#include <poll.h>
#include "qnx_hal_options.h"

#ifdef SXM_HAL_GPIO_ON_UART
#include "uart_gpio.h"
#endif

#define MAX_PORT_NAME_LENGTH     (64)

#define MINIMAL_UART_PACKET 1
#define MAXIMUM_WAIT_TIME   1
#define DEFAULT_SERIAL_PORT "/dev/ser2"
#define UART_STABILIZE_TIME      10000

static int uart_fd = -1;
static char uart_port_name[MAX_PORT_NAME_LENGTH];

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
        vsnprintf(buffer, sizeof(buffer), fmt, ap);
        callback(type, buffer);
        va_end(ap);
    }
    return;
}

/* On QNX there are no definitions defined higher than B115200 at the same time the speed is simply passed as a value.
 * Create our own definitions to be passed to standard UART driver
 */
#ifndef B230400
#define B230400 230400L
#endif

#ifndef B460800
#define B460800 460800L
#endif

#ifndef B921600
#define B921600 921600L
#endif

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
static int map_baud_to_termios_speed(uint baud) {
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
*          2  : fast
*
* Returns     : none
*
*******************************************************************************/
static int setup_uart(uint baud, int fast) {
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    int value = 0;

    struct termios options;

    tcgetattr(uart_fd, &options);

    value = map_baud_to_termios_speed(baud);
    cfsetospeed(&options, value);
    cfsetispeed(&options, value);
    options.c_cflag = CS8 | CLOCAL | CREAD;

    options.c_iflag = 0;
    options.c_oflag = 0;
    options.c_lflag = 0;

    options.c_cc[VMIN] = MINIMAL_UART_PACKET;
    options.c_cc[VTIME] = MAXIMUM_WAIT_TIME;

    tcflush(uart_fd, TCIFLUSH);
    result = tcsetattr(uart_fd, TCSANOW, &options);
    err = errno;

    if ( 0 != result )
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

#ifdef SXM_HAL_GPIO_ON_UART
/*******************************************************************************
*
* Function    : sxm_hal_hw_set_signal
*
* Description : Allows the caller to set signal on the provided port
*
* Parameters  :
*           1 : data  = data to be passed
*
* Returns     : 0 => Ok, otherwise -1
*
*******************************************************************************/
static int sxm_hal_hw_set_signal(int data) {
    int result;
    int err = 0;

    result = devctl(uart_fd, (int)DCMD_CHR_SERCTL, &data, sizeof(data), NULL);
    err = errno;

    if (0 != result) {
        SXM_HAL_ERROR("devctl() error:");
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

int sxm_hal_hw_set_uart_shdn_signal(int state) {
    return sxm_hal_hw_set_signal(_CTL_RTS_CHG | ((state==GPIO_SHDN_PWRDWN) ? _CTL_RTS : 0));
}

int sxm_hal_hw_set_uart_reset_signal(int state) {
    return sxm_hal_hw_set_signal(_CTL_DTR_CHG | ((state==GPIO_RESET_LOW) ? _CTL_DTR : 0));
}
#endif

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
* Description : Initializes hal setting port number
*
* Parameters  :
*           1 : portname  = a port name
*           2 : print_callback - callback function to log debug and error messages
*
* Returns     : 0 => Ok, otherwise -1
*
*******************************************************************************/

int sxm_hal_hw_init(const char* portname, SXMHALPrintCallback_t print_callback) {
    int result = SXM_HAL_EXIT_OK;
    int err = 0;

    sxm_hal_print_callback = print_callback;

    SXM_HAL_ENTER_API("");

    if (portname != NULL && strlen(portname) < (MAX_PORT_NAME_LENGTH)) {
        struct stat file_stat_buffer;
        result = stat(portname, &file_stat_buffer);

        if ( 0 == result ) {
            strncpy(uart_port_name, portname, MAX_PORT_NAME_LENGTH);
            SXM_HAL_DEBUG("Setting port number %s", uart_port_name);
        } else {
            err = errno;
            SXM_HAL_ERROR("Wrong serial port name!");
            result = SXM_HAL_EXIT_FAIL;
            goto error;
        }
    } else {
        // Wrong parameter - use default serial port
        SXM_HAL_DEBUG("Setting Default port number");
        strcpy(uart_port_name, DEFAULT_SERIAL_PORT);
    }

    if ((uart_fd = open(uart_port_name, O_RDWR)) == -1) {
        err = EFAULT;
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    // Set non-blocking mode
    result = fcntl(uart_fd, F_GETFL, NULL);
    if (result < 0) {
        err = errno;
        SXM_HAL_ERROR("Error fcntl(..., F_GETFL)");
        goto error;
    }
    result |= O_NONBLOCK;
    result = fcntl(uart_fd, F_SETFL, result);
    if (result < 0) {
        err = errno;
        SXM_HAL_ERROR("Error fcntl(..., F_SETFL)");
        goto error;
    }

    if (setup_uart(57600, 0) != SXM_HAL_EXIT_OK) {
       SXM_FD_CLOSE(uart_fd);
       err = EFAULT;
       result = SXM_HAL_EXIT_FAIL;
       goto error;
    }

    sxm_hw_gpio_init();

    goto success;

error:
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
    struct pollfd pollFds[1];
    pollFds[0].fd = uart_fd;
    pollFds[0].events = POLLRDNORM;
    pollFds[0].revents = 0;

    SXM_HAL_ENTER_API("");

    do {
        repeat = 0;

        result = poll(&pollFds[0], 1, timeout);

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
            else if (pollFds[0].revents & POLLRDNORM) {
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
        SXM_HAL_ERROR("Empty buffer provided.");
        SXM_HAL_LEAVE_API("Error.");
        return SXM_HAL_EXIT_FAIL;
    }

    result = read(uart_fd, buffer, pl);

    if (result < 0) {
        SXM_HAL_ERROR("Failed to read from serial driver");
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
    uint writtenSum = 0;
    uint i = 0;

    SXM_HAL_ENTER_API("");

    if (NULL == buffer || pl == 0)
    {
        SXM_HAL_ERROR("Empty buffer provided.");
        SXM_HAL_LEAVE_API("Error.");
        return SXM_HAL_EXIT_FAIL;
    }

    while (writtenSum < pl && i <= pl) {
        written = write(uart_fd, buffer + writtenSum, pl - writtenSum);

        if (-1 == written) {
            err = errno;
            SXM_HAL_ERROR("Failed to write to uart driver:");
            goto error;
        }

        writtenSum += (uint)written;
        i++;
    }

    if (writtenSum < pl && i > pl) {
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
    int result = 0;

    SXM_HAL_ENTER_API("");

    result = setup_uart(baud_rate, 0);
    /* time for UART to stabilize */
    usleep(UART_STABILIZE_TIME);
    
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
#if defined(SXM_HAL_GPIO_ON_UART)
    return callback("uart", &gInterface, arg);
#elif defined(SXM_HAL_GPIO_ON_I2C)
    return callback("i2c", &gInterface, arg);
#elif defined(SXM_HAL_GPIO_STANDARD)
    return callback("uart_sp8", &gInterface, arg);
#else
    return DYNO_ENOENT;
#endif
}
#endif
