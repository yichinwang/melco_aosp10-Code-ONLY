/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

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

#include "msm_hal_options.h"

#ifdef MSM_HAL_LOG_ENABLE
#define LOG_TAG "MSM-HAL"
#include <android/log.h> // to support NDK as well
#endif

static int uart_fd = INVALID_FD;
static char uart_port_name[MAX_PORT_NAME_LENGTH];
static int is_first_start = 1;

// Callback function to print log data
static void (*sxm_hal_print_callback)(int, const char*);
#ifdef MSM_HAL_LOG_ENABLE
void msm_log_print(int type, const char *buffer)
{
    switch (type)
    {
    case SXM_HAL_PRINT_TYPE_DEBUG:
        __android_log_print(ANDROID_LOG_DEBUG, LOG_TAG, "%s", buffer);
        break;
    case SXM_HAL_PRINT_TYPE_ERROR:
        __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, "%s", buffer);
        break;
    case SXM_HAL_PRINT_TYPE_ENTER_API:
        __android_log_print(ANDROID_LOG_VERBOSE, LOG_TAG, "%s", buffer);
        break;
    case SXM_HAL_PRINT_TYPE_LEAVE_API:
        __android_log_print(ANDROID_LOG_VERBOSE, LOG_TAG, "%s", buffer);
        break;
    default:
        __android_log_print(ANDROID_LOG_WARN, LOG_TAG, "%s", buffer);
        break;
    }
}
#endif

void sxm_hal_io_print(int type, const char *fmt, ...)
{
    SXMHALPrintCallback_t callback = sxm_hal_print_callback;
    if ((NULL != callback) && (NULL != fmt))
    {
        char buffer[1024];
        va_list ap;

        va_start(ap, fmt);
        vsnprintf(buffer, sizeof(buffer), fmt, ap);
        callback(type, buffer);
#ifdef MSM_HAL_LOG_ENABLE
        msm_log_print(type, buffer);
#endif
        va_end(ap);
    }
#ifdef MSM_HAL_LOG_ENABLE
    else if (NULL != fmt)
    {
        char buffer[1024];
        va_list ap;
        va_start(ap, fmt);
        vsnprintf(buffer, sizeof(buffer), fmt, ap);
        msm_log_print(type, buffer);
        va_end(ap);
    }
#endif
}

static unsigned int map_baud_to_termios_speed(unsigned int baud)
{
    switch(baud)
    {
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

static int setup_uart(unsigned int baud, int fast)
{
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    struct termios options;
    SXM_HAL_ENTER_API("");
    unsigned int value = map_baud_to_termios_speed(baud);
    (void)fast;
    SXM_HAL_DEBUG("start baud: %d, fast: %d", baud, fast);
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
        SXM_HAL_ERROR("error: tcsetattr() returned error result: %d", result);
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    result = SXM_HAL_EXIT_OK;
    goto success;

    error:
    SXM_HAL_ERROR("error: %s", strerror(err));
    errno = err;

    success:
    SXM_HAL_LEAVE_API("");
    return result;
}

int msm_hal_hw_set_signal(SXM_HAL_COM_SIGNAL eSignal, int bEnable)
{
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    int signals = 0;

    SXM_HAL_ENTER_API("");
    /* Get port status */
    result = ioctl(uart_fd, TIOCMGET, &signals);

    if (0 != result)
    {
        err = errno;
        goto error;
    }
    else
    {
        SXM_HAL_DEBUG("Got port status: (%d)", (int)signals);

        switch (eSignal)
        {
            case SXM_HAL_RTS:
            {
                signals = bEnable ? signals | TIOCM_RTS : signals & ~(TIOCM_RTS);
            }
            break;
            case SXM_HAL_DTR:
            {
                signals = bEnable ? signals | TIOCM_DTR : signals & ~(TIOCM_DTR);
            }
            break;
            default:
            {
                SXM_HAL_DEBUG("Unknown signal %d", (int)eSignal);
                result = SXM_HAL_EXIT_FAIL;
            }
            break;
        }

        if (result != SXM_HAL_EXIT_OK)
        {
            goto error;
        }

        /* Set port status */
        result = ioctl(uart_fd, TIOCMSET, &signals);

        if (0 != result)
        {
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
    SXM_HAL_LEAVE_API("");
    return result;
}

int sxm_hal_hw_init(const char* device_path, void (*print_callback)(int, const char *))
{
    int result = SXM_HAL_EXIT_OK;
    int err = 0;

    sxm_hal_print_callback = print_callback;

    SXM_HAL_ENTER_API("");
    SXM_HAL_DEBUG("device_path: %s, print_callback: %zu", device_path, print_callback);

    if (device_path != NULL && strlen(device_path) < (MAX_PORT_NAME_LENGTH))
    {
        struct stat file_stat_buffer;
        result = stat(device_path, &file_stat_buffer);

        if ( 0 == result )
        {
            strncpy(uart_port_name, device_path, MAX_PORT_NAME_LENGTH);
            SXM_HAL_DEBUG("Setting port number %s", uart_port_name);
        }
        else
        {
            err = errno;
            SXM_HAL_ERROR("Wrong serial port name");
            result = SXM_HAL_EXIT_FAIL;
            goto error;
        }
    }
    else
    {
        // Wrong parameter - use default serial port
        SXM_HAL_ERROR("Setting Default port number");
        strcpy(uart_port_name, DEFAULT_SERIAL_PORT);
    }

    if ((uart_fd = open(uart_port_name, O_RDWR)) == -1)
    {
        err = errno;
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    if (setup_uart(57600, 0) != SXM_HAL_EXIT_OK)
    {
        close(uart_fd);
        err = EFAULT;
        result = SXM_HAL_EXIT_FAIL;
        goto error;
    }

    // sxm module powered up by vcpu, skip this on first boot
    // but call init in all subsequent cases when reinitialization required
    sxm_hw_gpio_init(is_first_start);
    is_first_start = 0;

    SXM_HAL_DEBUG("Success: uart_fd = (%d)", uart_fd);
    goto success;

error:
    SXM_HAL_ERROR("error: (%d) %s", err, strerror(err));
    errno = err;

success:
    SXM_HAL_LEAVE_API("");
    return result;
}

void sxm_hal_hw_term(void)
{
    SXM_HAL_ENTER_API("");

    sxm_hw_gpio_term();
    // termination due to shutdown or re-initialization
    // should not be called durnig STR
    is_first_start = 1;

    if (INVALID_FD != uart_fd)
    {
        close(uart_fd);
        uart_fd = INVALID_FD;
    }

    SXM_HAL_LEAVE_API("");
}

int sxm_hal_hw_select(int timeout)
{
    int result;
    int err;
    int repeat;
    struct pollfd pollFds[1];
    pollFds[0].fd = uart_fd;
    pollFds[0].events = POLLIN;
    pollFds[0].revents = 0;

    SXM_HAL_ENTER_API("");
    SXM_HAL_DEBUG("timeout: %d", timeout);

    do
    {
        repeat = 0;

        result = poll(&pollFds[0], 1, timeout);

        if (result < 0)
        {
            err = errno;
            if (err != EINTR)
            {
                SXM_HAL_ERROR("error: poll() returned result = %d, errno = %d(%s)", result, err, strerror(err));
            }
            else
            {
                /* poll() has been interrupted by a signal, repeat */
                repeat = 1;
            }
        }
        else if (result == 0)
        {
            SXM_HAL_DEBUG("poll() returned result = 0");
        }
        else
        {
            SXM_HAL_DEBUG("poll() returned result = %d, pollFds[0].revents = %d", result, pollFds[0].revents);
            if (pollFds[0].revents & (POLLERR | POLLHUP | POLLNVAL))
            {
                SXM_HAL_ERROR("poll() revents error: %d", pollFds[0].revents);
                result = -1;
            }
            else if (pollFds[0].revents & POLLIN)
            {
                result = 1;
            }
            else
            {
                result = 0;
            }
        }
    } while (repeat);

    SXM_HAL_DEBUG("result: %d", result);
    SXM_HAL_LEAVE_API("");

    return result;
}

int sxm_hal_hw_rx(unsigned char *buffer, unsigned int pl)
{
    int result = 0;
    SXM_HAL_ENTER_API("");

    if (NULL == buffer || pl == 0)
    {
        SXM_HAL_ERROR("error: Empty buffer provided");
        SXM_HAL_LEAVE_API("Error");
        return SXM_HAL_EXIT_FAIL;
    }

    result = (int)read(uart_fd, buffer, pl);

    if (result < 0)
    {
        SXM_HAL_ERROR("error: Failed to read from serial driver");
    }

    SXM_HAL_DEBUG("Bytes read: %d", (int)result);
    SXM_HAL_LEAVE_API("");

    return result;
}

int sxm_hal_hw_tx(unsigned char *buffer, unsigned int pl)
{
    int err = 0;
    int written = 0;
    unsigned int writtenSum = 0;
    unsigned int i = 0;

    SXM_HAL_ENTER_API("");

    if (NULL == buffer || pl == 0)
    {
        SXM_HAL_ERROR("error: Empty buffer provided");
        SXM_HAL_LEAVE_API("Error");
        return SXM_HAL_EXIT_FAIL;
    }

    while ((writtenSum < pl) && (i <= pl))
    {
        written = (int)write(uart_fd, buffer + writtenSum, pl - writtenSum);
        if (written < 0)
        {
            err = errno;
            SXM_HAL_ERROR("error: Failed to write to uart driver");
            goto error;
        }
        writtenSum += (unsigned int)written;
        i++;
    }

    if ((writtenSum < pl) && (i > pl))
    {
        SXM_HAL_ERROR("error: written not all buffer");
        err = ECANCELED;
        goto error;
    }

    goto success;

error:
    SXM_HAL_ERROR("error: (%d) %s", err, strerror(err));
    errno = err;

success:
    SXM_HAL_DEBUG("writtenSum: %d bytes", writtenSum);
    SXM_HAL_LEAVE_API("");
    return ((!err) ? SXM_HAL_EXIT_OK : SXM_HAL_EXIT_FAIL);
}

int sxm_hal_hw_change_baud_rate(unsigned int baud_rate)
{
    int result = 0;

    SXM_HAL_ENTER_API("");
    SXM_HAL_DEBUG("baud_rate: %d", baud_rate);

    result = setup_uart(baud_rate, 0);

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
