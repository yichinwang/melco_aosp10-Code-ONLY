/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * \file lnxgpio_hal_hw.c
 * \author Alexander Pylchagin
 * \date 6/27/2018
 * 
 * Interface through a standard serial port and controlled by two GPIO via
 * user space access.
 *
 ******************************************************************************/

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

#include "lnxgpio_hal_options.h"
#include "sxm_hal_parser.h"

/** HAL instance
 * \internal
 */
static LinuxGPIOHALInstance gInstance = {
    /* uartFd = */ INVALID_FD,
    /* callback = */ (SXMHALPrintCallback_t)NULL,
    /* resetPin = */ 0,
    /* powerPin = */ 0,
    /* uartPipes[2] = */ {INVALID_FD, INVALID_FD}
};

/***************************************************************************//**
 * Prints logs
 * \param[in] type  log type
 * \param[in] fmt   log format
 *******************************************************************************/
void sxm_hal_io_print(int type, const char *fmt, ...) {
    SXMHALPrintCallback_t callback = gInstance.callback;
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
 * Maps baud value to termios speed
 * \param[in] baud baud value
 *
 * \return platform specific value to reflect the baud
 *******************************************************************************/
static unsigned int map_baud_to_termios_speed(unsigned int baud) {
    switch (baud) {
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
            SXM_HAL_ERROR("Unknown baud value %u detected", baud);
            break;
    }
    /* Fallback to the 115200 for unknown speed */
    return B115200;
}

/***************************************************************************//**
 * Maps baud value to termios speed
 * \param[in] baud = baud value
 * \return error code; SXM_HAL_EXIT_OK in case of success
 ******************************************************************************/
static int setup_uart(unsigned int baud) {
    int result;
    int err;
    struct termios options;
    const unsigned int value = map_baud_to_termios_speed(baud);

    SXM_HAL_DEBUG("Setup_uart start %d", baud);
    tcgetattr(gInstance.uartFd, &options);

    options.c_iflag = IGNPAR;
    options.c_oflag = 0;
    options.c_lflag = 0;

    cfsetispeed(&options, value);
    cfsetospeed(&options, value);

    tcflush(gInstance.uartFd, TCIFLUSH);

    result = tcsetattr(gInstance.uartFd, TCSANOW, &options);

    err = errno;

    if (0 != result) {
        SXM_HAL_ERROR("tcsetattr() error: (%d) %s", err, strerror(err));
        errno = err;
        result = SXM_HAL_EXIT_FAIL;
    }
    else {
        result = SXM_HAL_EXIT_OK;
    }
    return result;
}

/***************************************************************************//**
 * Parses the passed string as comma separated in the format
 * <port name>[,rst=rpin-id][,pwr=ppin-id]
 * where \b rpin-id is reset pin, \b ppin-id is a power pin.
 * 
 * \warning both pins have to be provided if needed.
 * 
 * \param[in] portname device/port provided by the SXe user via sxm_sdk_start
 * \param[out] port the port name place holder which shall be extracted from
 *                  the portname
 * \param[in] size size of the \p port in bytes
 * \param[out] rpin extracted RPIN if exists, if not - keep value as-is
 * \param[out] rpin = extracted PPIN if exists, if not - keep value as-is
 * 
 * \return error code, #SXM_HAL_EXIT_OK in case of success
 *******************************************************************************/
static int parse_port(const char *device_path, char *port, size_t size, int *rpin, int *ppin) {
    int rc = SXM_HAL_EXIT_FAIL;
    SXM_HAL_DEBUG("device_path: %s, port: %p, size: %d, rpin: %p, ppin: %p",
        device_path, port, (int)size, rpin, ppin);

    if ((device_path != NULL) && (device_path[0] != '\0')) {
        SXeHALArgParser args;
        parser_init(&args, &device_path[0]);

        /* Set-up default pins */
        *rpin = RESET_PIN_DEFAULT;
        *ppin = POWER_PIN_DEFAULT;
        rc = SXM_HAL_EXIT_OK;
        while ((parser_read(&args) == PRC_OK) && (rc == SXM_HAL_EXIT_OK)) {
            const char *key = parser_get_key(&args);
            if (key == NULL) {
                SXM_HAL_ERROR("Key not found");
                rc = SXM_HAL_EXIT_FAIL;
            }
            else if (strcmp(key, "rst") == 0) {
                *rpin = parser_get_int(&args, RESET_PIN_DEFAULT, 10);
            }
            else if (strcmp(key, "pwr") == 0) {
                *ppin = parser_get_int(&args, POWER_PIN_DEFAULT, 10);
            }
            else {
                const char *arg_port = parser_get_str(&args, DEFAULT_SERIAL_PORT);
                const size_t len = strlen(arg_port);
                if (len < size) {
                    strncpy(port, arg_port, size);
                }
                else {
                    SXM_HAL_ERROR("Path too long, %d vs %d", (int)len, (int)size);
                    rc = SXM_HAL_EXIT_FAIL;
                } 
            }
        }
        SXM_HAL_DEBUG("Device is %s, rpin: %d, ppin: %d", &port[0],  *rpin, *ppin);
    }
    else {
        SXM_HAL_ERROR("Nil device path provided");
    }

    return rc;
}

/***************************************************************************//**
 * \name External Interface
 * @{
 *******************************************************************************/

/***************************************************************************//**
 * This functions performs SAT receiver power up sequence with required timings
 *******************************************************************************/
void sxm_hal_hw_powerup(void) {
    int rc;
    SXM_HAL_ENTER_API("");
    rc = linux_gpio_powerup(&gInstance);
    (void)rc; /* to avoid compilation warning in release */
    SXM_HAL_LEAVE_API("rc: %d", rc);
    return;
}

/***************************************************************************//**
 * This functions performs SAT receiver power down sequence with required timings
 *******************************************************************************/
void sxm_hal_hw_powerdown(void) {
    int rc;
    SXM_HAL_ENTER_API("");
    rc = linux_gpio_powerdown(&gInstance);
    (void)rc; /* to avoid compilation warning in release */
    SXM_HAL_LEAVE_API("rc: %d", rc);
    return;
}

/***************************************************************************//**
 * Initializes driver setting port and logging function
 *
 * \param[in] device_path a device path
 * \param[in] print_callback callback function to log debug and error messages
 *
 * \return error code
 *******************************************************************************/
int sxm_hal_hw_init(const char* device_path, SXMHALPrintCallback_t print_callback) {
    int result;
    int err = 0;
    int reset_pin = -1, power_pin = -1;
    char uart_port_name[MAX_PORT_NAME_LENGTH];

    gInstance.callback = print_callback;

    SXM_HAL_ENTER_API("device_path: %s, print_callback: %p", device_path, print_callback);

    result = parse_port(device_path, uart_port_name, sizeof(uart_port_name), &reset_pin, &power_pin);
    if (result == SXM_HAL_EXIT_OK) {
        struct stat file_stat_buffer;
        result = stat(&uart_port_name[0], &file_stat_buffer);
        if (0 != result) {
            err = errno;
            SXM_HAL_ERROR("Wrong serial port name");
            goto error;
        }
        SXM_HAL_DEBUG("Setting port number %s", &uart_port_name[0]);
    }
    else {
        /* Wrong parameter - use default serial port */
        strncpy(&uart_port_name[0], DEFAULT_SERIAL_PORT, sizeof(uart_port_name) - 1);
        SXM_HAL_ERROR("Setting Default port number %s", &uart_port_name[0]);
        goto error;
    }

    gInstance.uartFd = open(uart_port_name, O_RDWR);
    if (gInstance.uartFd == INVALID_FD) {
        err = errno;
        goto error;
    }

    /* Set non-blocking mode */
    result = fcntl(gInstance.uartFd, F_GETFL, NULL);
    if (result < 0) {
        err = errno;
        SXM_HAL_ERROR("Error fcntl(..., F_GETFL)");
        SXM_FD_CLOSE(gInstance.uartFd);
        goto error;
    }

    result |= O_NONBLOCK;
    result = fcntl(gInstance.uartFd, F_SETFL, result);
    if (result < 0) {
        err = errno;
        SXM_HAL_ERROR("Error fcntl(..., F_SETFL)");
        SXM_FD_CLOSE(gInstance.uartFd);
        goto error;
    }

    /* initialize control pipes */
    result = pipe(gInstance.uartPipes);
    if (0 != result) {
        err = errno;
        SXM_HAL_ERROR("pipe() failed, %d", err);
        SXM_FD_CLOSE(gInstance.uartFd); 
        goto error; 
    }

    /* This part is working good for the Gen7 module, for gen8 this code
     * adds one redundant config since on this speed no one does communication
     * and later the speed will be switched to 460800
     */
    if (setup_uart(57600) != SXM_HAL_EXIT_OK) {
        SXM_FD_CLOSE(gInstance.uartFd);
        SXM_FD_CLOSE(gInstance.uartPipes[0]);
        SXM_FD_CLOSE(gInstance.uartPipes[1]);
        err = EFAULT;
        goto error;
    }

    SXM_HAL_DEBUG("pins -> reset is %d, power is %d", reset_pin, power_pin);
    if (sxm_hw_gpio_init(&gInstance, reset_pin, power_pin) != 0) {
        SXM_FD_CLOSE(gInstance.uartFd);
        err = EFAULT;
        goto error;
    }

    SXM_HAL_DEBUG("Success: gInstance.uartFd = (%d)", gInstance.uartFd);
    goto success;

error:
    result = SXM_HAL_EXIT_FAIL;
    SXM_HAL_ERROR("(%d) %s", err, strerror(err));
    errno = err;

success:
    SXM_HAL_LEAVE_API("(%d)", result);
    return result;
}

 /***************************************************************************//**
  * Terminates hal hw
  *******************************************************************************/
void sxm_hal_hw_term(void){
    int rc;
    SXM_HAL_ENTER_API("");

    rc = sxm_hw_gpio_term(&gInstance);
    
    SXM_FD_CLOSE(gInstance.uartFd);
    SXM_FD_CLOSE(gInstance.uartPipes[0]);
    SXM_FD_CLOSE(gInstance.uartPipes[1]);

    (void)rc;
    SXM_HAL_LEAVE_API("rc: %d", rc);
    
    gInstance.callback = NULL;

    return;
}

/***************************************************************************//**
 * Checks for data available in port and waits for the specified timeout
 *
 * \param[in] timeout timeout to wait in milliseconds
 *
 * \retval 0 if timeout has expired, 
 * \retval 1 if data has become available,
 * \retval -1 if an error has happened.
 *******************************************************************************/
int sxm_hal_hw_select(int timeout) {
    int result, err,repeat;
    struct pollfd pollFds[2];
    pollFds[0].fd = gInstance.uartFd;
    pollFds[0].events = POLLIN;
    pollFds[0].revents = 0;
    pollFds[1].fd = gInstance.uartPipes[0];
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

/***************************************************************************//**
 * Reads data from port
 *
 * \param[out] buffer pointer to the buffer to store data
 * \param[in] pl size of the buffer
 *
 * \return count of bytes aclually read or -1 if an error happened
 *******************************************************************************/
int sxm_hal_hw_rx(unsigned char *buffer, unsigned int pl) {
    int result;
    SXM_HAL_ENTER_API("buffer: %p, pl: %u", buffer, pl);

    if ((buffer == NULL) || (pl == 0U)) {
        SXM_HAL_ERROR("Empty buffer provided");
        SXM_HAL_LEAVE_API("Error");
        result = SXM_HAL_EXIT_FAIL;
    }
    else {
        result = (int)read(gInstance.uartFd, buffer, pl);
        if (result < 0) {
            SXM_HAL_ERROR("Failed to read from serial driver");
        }
    }

    SXM_HAL_LEAVE_API("result: %d", result);

    return result;
}

/***************************************************************************//**
 * Transmits data.
 * \note if both \p buffer and \p pl are nil-like values the function does
 *       unlock of the waiter's thread which may be blocked on the uart file
 *       descriptor.
 * \param[in] buffer pointer to a transmit buffer
 * \param[in] pl buffer length
 *
 * \retval SXM_HAL_EXIT_FAIL in case of failure
 * \retval SXM_HAL_EXIT_OK in case of success
 *******************************************************************************/
int sxm_hal_hw_tx(unsigned char *buffer, unsigned int pl) {
    int err = 0;
    int written = 0;
    unsigned int writtenSum = 0;
    unsigned int i = 0;

    SXM_HAL_ENTER_API("buffer: %p, pl: %u", buffer, pl);

    /* Process the special case */
    if ((buffer == NULL) && (pl == 0U) && (gInstance.uartPipes[1] != INVALID_FD)) {
        SXM_HAL_DEBUG("Earlier termination required");
        if (write(gInstance.uartPipes[1], &gInstance.uartPipes[0], sizeof(gInstance.uartPipes)) == sizeof(gInstance.uartPipes)) {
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

    if ((buffer == NULL) || (pl == 0)) {
        SXM_HAL_ERROR("Empty buffer provided");
        SXM_HAL_LEAVE_API("Error");
        return SXM_HAL_EXIT_FAIL;
    }

    while ((writtenSum < pl) && (i <= pl)) {
        written = (int)write(gInstance.uartFd, buffer + writtenSum, pl - writtenSum);
        if (written < 0) {
            err = errno;
            SXM_HAL_ERROR("Failed to write to uart driver:");
            goto error;
        }
        writtenSum += (unsigned int)written;
        ++i;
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
    return (err == 0) ? SXM_HAL_EXIT_OK : SXM_HAL_EXIT_FAIL;
}

/***************************************************************************//**
 * Changes hw baud rate
 * \param[in] baud_rate  = baud rate value
 * \return 0 => Ok, otherwise -1
 *******************************************************************************/
int sxm_hal_hw_change_baud_rate(unsigned int baud_rate) {
    int result;
    SXM_HAL_ENTER_API("baud_rate: %d", baud_rate);
    result = setup_uart(baud_rate);
    SXM_HAL_LEAVE_API("result: %d", result);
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

    return callback("uart_gpio", &gInterface, arg);
}
#endif

/** @} */
