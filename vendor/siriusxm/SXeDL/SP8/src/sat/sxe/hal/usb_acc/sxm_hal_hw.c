/************************************************************************
 *                                                                      *
 *            SXM_HAL_HW.C                                              *
 *            ================                                          *
 *                                                                      *
 *    Interface through FTDI client library                             *
 *                                                                      *
 ************************************************************************/

#include "sxm_hal_options.h"
#include "android_ftdi_proxy.h"
#include <fcntl.h>
#include <termios.h>
#include <sys/ioctl.h>
#include <unistd.h>
#include <stdarg.h>
#include <stdio.h>
#include <string.h>
#include <errno.h>

#define MAX_PORT_NAME_LENGTH     (64)
#define INVALID_FD               -1

static int uart_fd = INVALID_FD;
static char uart_port_name[MAX_PORT_NAME_LENGTH];

// Callback function to print log data
static void (*sxm_hal_print_callback)(int, const char*) = NULL;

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
void sxm_hal_io_print(int type, const char* fmt, ...) {
    void (*callback)(int, const char*) = sxm_hal_print_callback;
    if (NULL != callback && NULL != fmt) {
        char buffer[1024];
        va_list ap;

        va_start(ap, fmt);
        vsnprintf(buffer, sizeof(buffer), fmt, ap);
        callback(type, buffer);
        va_end(ap);
    }
}

/************************************************************************
 *                                                  *
 *            External Interface                    *
 *            ==================                    *
 *                                                  *
 ************************************************************************/

/*******************************************************************************
*
* Function    : sxm_hal_hw_init
*
* Description : Initializes qdriver setting port number
*
* Parameters  :
*           1 : portname  = a port name
*
* Returns     : none
*
*******************************************************************************/
int sxm_hal_hw_init(const char* portname, void (*print_callback)(int, const char *)) {
    int result = SXM_HAL_EXIT_OK;

    sxm_hal_print_callback = print_callback;

    SXM_HAL_ENTER_API("");

    do {
        if (portname != NULL && strlen(portname) < (MAX_PORT_NAME_LENGTH)) {
            // The Implementation is using uart for manipulate DTR/RTS signal from GPIO part. So need to open port early.
            if ((uart_fd = android_ftdi_proxy_open(portname)) == -1) {
                SXM_HAL_ERROR("android_ftdi_proxy_open failed\n");
                result = SXM_HAL_EXIT_FAIL;
                break;
            }
        }

        strcpy(uart_port_name, portname);
        if (android_ftdi_proxy_setup_uart(uart_fd, 57600) != 0) {
            android_ftdi_proxy_close(uart_fd);
            SXM_HAL_ERROR("Failed to setup UART (%d)");
            uart_fd = INVALID_FD;
            result = SXM_HAL_EXIT_FAIL;
            break;
        }

        sxm_hw_gpio_init();

    } while (0);

    SXM_HAL_LEAVE_API("result = %d, uart_fd = (%d)", result, uart_fd);

    return result;
}

 /*******************************************************************************
 *
 * Function    : sxm_hal_hw_term
 *
 * Description : Terminates qdriver hw
 *
 * Parameters  : none
 *
 * Returns     : none
 *
 *******************************************************************************/
void sxm_hal_hw_term(void){

    SXM_HAL_ENTER_API("");

    if (uart_fd != INVALID_FD) {
        sxm_hw_gpio_term();
        android_ftdi_proxy_close(uart_fd);
        uart_fd = INVALID_FD;
    }

    SXM_HAL_LEAVE_API("");
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_select
*
* Description : Checks for data available in port and waits for the specified timeout
*
* Parameters  :
*           1 : timeout  = select timeout in milliseconds
*
* Returns     : * Returns     :  0 if timeout has expired,
*                                1 if data has become available,
*                                -1 if an error has happened.
*
*******************************************************************************/
int sxm_hal_hw_select(int timeout) {
    int result = 0;

    SXM_HAL_ENTER_API("");

    result = android_ftdi_proxy_select_for_read(uart_fd, timeout);

    if  (result != 1) {
        SXM_HAL_DEBUG("select result = %d, timeout=%u", result, timeout);
    }

    SXM_HAL_LEAVE_API("");

    return result;
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_rx
*
* Description : Transmits data.
*
* Parameters  :
*           1 : buffer  = pointer to a transmitt buffer
*           2 : pl      = buffer length
*
* Returns     : * Returns     :  0 => Ok, otherwise -1
*
*******************************************************************************/
int sxm_hal_hw_rx(unsigned char *buffer, unsigned int pl) {
    int result = 0;

    SXM_HAL_ENTER_API("");

    if (NULL == buffer || pl == 0)
    {
        SXM_HAL_ERROR("Empty buffer provided.");
        SXM_HAL_LEAVE_API("Error.");
        return SXM_HAL_EXIT_FAIL;
    }

    result = android_ftdi_proxy_read(uart_fd, buffer, pl);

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
*           1 : buffer  = pointer to a transmitt buffer
*           2 : pl      = buffer length
*
* Returns     : * Returns     :  0 => Ok, otherwise -1
*
*******************************************************************************/
int sxm_hal_hw_tx(unsigned char *buffer, unsigned int pl) {
    int err = 0;
    int written = 0;
    int writtenSum = 0;
    int i = 0;

    SXM_HAL_ENTER_API("");

    while (writtenSum < pl && i <= pl) {
        written = android_ftdi_proxy_write(uart_fd, buffer + writtenSum, pl - writtenSum);
        if (-1 == written){
            SXM_HAL_ERROR("Failed to write to uart driver: (%d) %s", errno, strerror(errno));
            return writtenSum;
        }
        writtenSum += written;
        i++;
    }

    if (writtenSum < pl && i > pl) {
        SXM_HAL_ERROR("Failed to write to uart driver: (%d) %s", ECANCELED, strerror(ECANCELED));
        errno = ECANCELED;
    }

    SXM_HAL_LEAVE_API("bytes written: (%d)", writtenSum);

    return writtenSum;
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
int sxm_hal_hw_change_baud_rate(uint baud_rate) {
    int result = 0;
    SXM_HAL_ENTER_API("");

    result = android_ftdi_proxy_setup_uart(uart_fd, baud_rate);

    SXM_HAL_LEAVE_API("");

    return result;
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_set_signal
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
int sxm_hal_hw_set_signal(SXM_HAL_COM_SIGNAL eSignal, int bEnable)
{
    switch (eSignal) {
    case SXM_HAL_RTS:
        if (android_ftdi_proxy_control_rts(uart_fd, bEnable) != 0) {
            SXM_HAL_ERROR("Failed to write to change rts to %d", bEnable);
            return SXM_HAL_EXIT_FAIL;
        }
        break;

    case SXM_HAL_DTR:
        if (android_ftdi_proxy_control_dtr(uart_fd, bEnable) != 0) {
            SXM_HAL_ERROR("Failed to write to change dtr to %d", bEnable);
            return SXM_HAL_EXIT_FAIL;
        }
        break;

    default:
        SXM_HAL_DEBUG("Unknown Signal Requested");
        break;
    }

    return SXM_HAL_EXIT_OK;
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

    return callback("usbacc", &gInterface, arg);
}
#endif