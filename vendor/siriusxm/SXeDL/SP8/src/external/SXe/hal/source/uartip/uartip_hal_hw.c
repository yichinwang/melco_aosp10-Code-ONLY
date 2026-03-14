/************************************************************************
 *                                                                      *
 *            SXM_HAL_HW.C                                              *
 *            ================                                          *
 *                                                                      *
 *    Interface through IP protocol                                     *
 *                                                                      *
 ************************************************************************/
#include "uartip_hal_options.h"

#include "uartip.h"

#ifdef ANDROID
#include <dlfcn.h>
#include <sys/system_properties.h>
#endif

static void* uart_fd = NULL;
static unsigned int uart_rx_data_size = 0;
static unsigned int uart_rx_read_position = 0;
static unsigned char uart_rx_buffer[UART_RXBUFFER_SIZE];
static char uartip_server_addr[MAX_UARTIP_SERV_ADDR_LENGTH];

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

static void sxm_hal_io_dump(const void *data, size_t bc)
{
    char buffer[64];
    char temp[16];
    size_t ix;

    for (ix = 0; ix < bc; ix++) {
    if  ((ix & 15) == 0)
        sprintf(buffer, "%6d:", (int)ix);
    sprintf(temp, " %02x", *((const unsigned char*)data + ix));
    strcat(buffer, temp);
    if  ((ix & 15) == 15)
        sxm_hal_io_print(SXM_HAL_PRINT_TYPE_DEBUG, buffer);
    }
    if  ((ix & 15) != 0)
    sxm_hal_io_print(SXM_HAL_PRINT_TYPE_DEBUG, buffer);
}

typedef int (*setNetworkFunc)(unsigned );

/**
 * This function connects to the bionic libc, find the setNetworkForProcess from libnetd_client and calls it - and set
 * a network to the network id specified by shark.netid property.
 */
static void sxm_hal_hw_init_network(void) {
#ifdef ANDROID
    void* setFunc = dlsym(RTLD_DEFAULT, "setNetworkForProcess");

    if (setFunc != NULL) {
        unsigned netId;
        int len;
        int err;
        char value[16];
        const char* key = "sys.shark.net.id";

        setNetworkFunc setNetwork = (setNetworkFunc) setFunc;
        len = __system_property_get(key, value);
        if (len > 0) {
            netId = (unsigned)atoi(value);
            err = setNetwork(netId);
            SXM_HAL_ERROR(" SetNetworkForProcess(%d) returned %d\n", netId, err);
        } else {
            SXM_HAL_ERROR("No network ID specified. Using platform  default\n");
        }

    } else {
        SXM_HAL_ERROR("No netd client in the process. Using default routing\n");
    }
#endif
}

/*******************************************************************************
*
* Function    : setup_uart
*
* Description : Setup new baud value for uart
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
    struct uart_op_configure_request conf = {SXM_HAL_DEFAULT_SERIAL_PORT, UARTIP_PAR_NO, baud, 0};

    SXM_HAL_DEBUG("setup_uart start %u ", baud);

    result = uartip_config(uart_fd, &conf, MAIN_RDWR_TIMEOUT);
    if (SXM_HAL_EXIT_FAIL == result){
        err = errno;
        SXM_HAL_ERROR("uartip_config() call failed:");
        goto error;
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
* Description : Initializes hardware interface
*
* Parameters  :
*           1 : addr  = the string containig destination address in the form
*                       X.X.X.X:AA:BB, where X.X.X.X - destination ip address,
*                       AA - uart interface port, BB - gpio interface port
*           2 : print_callback - callback function to log debug and error messages
*
* Returns     : SXM_HAL_EXIT_FAIL in case of failure
*               SXM_HAL_EXIT_OK in case of success
*
*******************************************************************************/
int sxm_hal_hw_init(const char* addr, SXMHALPrintCallback_t print_callback) {
    int result = SXM_HAL_EXIT_OK;
    int err = 0;

    sxm_hal_print_callback = print_callback;

    SXM_HAL_ENTER_API("");

    sxm_hal_hw_init_network();

#ifdef WIN32
    {
        WSADATA wsaData;

        result = WSAStartup(MAKEWORD(2, 2), &wsaData);
        if (result != 0) {
            /* Tell that we could not find a usable */
            /* Winsock DLL.                         */
            SXM_HAL_ERROR_SOCKET("WSAStartup failed with error", result);
            goto error;
        }
    }
#endif

    if (addr != NULL && strlen(addr) < (MAX_UARTIP_SERV_ADDR_LENGTH)) {

        result = uartip_open(addr, &uart_fd, SXM_HAL_THREAD_STACK_SIZE);
        if (SXM_HAL_EXIT_OK != result) {
            err = errno;
            SXM_HAL_ERROR("uartip_open() call failed!");
            goto error;
        }

        memset(uartip_server_addr, 0, sizeof(uartip_server_addr));
        strncpy(uartip_server_addr, addr, MAX_UARTIP_SERV_ADDR_LENGTH - 1);
        SXM_HAL_DEBUG("Setting addr %s", addr);
    } else {
        // Wrong parameter - use default serial port
        SXM_HAL_ERROR("Setting Default port number");
        strcpy(uartip_server_addr, SXM_HAL_DEFAULT_UARTIP_SERV_ADDR);
    }

    if (NULL == uart_fd && ((result = uartip_open(uartip_server_addr, &uart_fd, SXM_HAL_THREAD_STACK_SIZE)) == SXM_HAL_EXIT_FAIL)) {
        err = EFAULT;
        SXM_HAL_ERROR("uartip_open() call failed for: %s", uartip_server_addr);
        goto error;
    }

    if (setup_uart(57600) != SXM_HAL_EXIT_OK) {
        uartip_close(&uart_fd);
        err = EFAULT;
        goto error;
    }

    result = sxm_hw_gpio_init(uartip_server_addr);
    if (SXM_HAL_EXIT_OK != result) {
        err = errno;
        SXM_HAL_ERROR("sxm_hal_gpio_init() call failed!");
        goto error;
    }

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
 * Description : Terminates hardware interface
 *
 * Parameters  : none
 *
 * Returns     : none
 *
 *******************************************************************************/
void sxm_hal_hw_term(void){
    SXM_HAL_ENTER_API("");

    sxm_hw_gpio_term();
    if (SXM_HAL_EXIT_FAIL == uartip_close(&uart_fd))
    {
        SXM_HAL_ERROR("uartip_close() call failed!");
    }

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
* Returns     : SXM_HAL_EXIT_OK if timeout has expired, 
*               1 if data has become available,
*               SXM_HAL_EXIT_FAIL if an error has happened.
*
*******************************************************************************/
int sxm_hal_hw_select(int timeout) 
{
    int result = SXM_HAL_EXIT_OK;
    int err = 0;
    int read_bytes = 0;
    struct uart_op_recv_request rd = {SXM_HAL_DEFAULT_SERIAL_PORT, UART_RXBUFFER_SIZE};

    SXM_HAL_ENTER_API("");

    if (uart_rx_data_size > 0) {
        SXM_HAL_DEBUG("select() called when previous data has not been fully read. %u bytes already in buffer", uart_rx_data_size);
        result = 1;
    } else {
        read_bytes = uartip_read(uart_fd, uart_rx_buffer, &rd, timeout * SXM_HAL_MICROSEC_PER_MILLISEC);
        
        if  (read_bytes < 0) {
            err = errno;
            if (ETIMEDOUT == err) {
                SXM_HAL_DEBUG("uartip_read() exited due to timeout");
                uart_rx_data_size = 0;
            } else {
                SXM_HAL_ERROR("uartip_read() error, errno== %d ", err);
                uart_rx_data_size = 0;
                result = SXM_HAL_EXIT_FAIL;
            }
        } else if (0 == read_bytes) {
            SXM_HAL_DEBUG("uartip_read() zero bytes read");
            uart_rx_data_size = 0;
        } else {
            SXM_HAL_DEBUG("uartip_read() read %d bytes", read_bytes);
            sxm_hal_io_dump(uart_rx_buffer, (size_t)read_bytes);
            uart_rx_data_size = (unsigned int)read_bytes;
            result = 1;
        }
    }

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
* Returns     : count of bytes actually read or 
*               SXM_HAL_EXIT_FAIL if an error happened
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

    if (uart_rx_data_size > 0) {
        if (pl >= uart_rx_data_size) {
            memcpy(buffer, &uart_rx_buffer[uart_rx_read_position], uart_rx_data_size);
            result = (int)uart_rx_data_size;
            uart_rx_read_position = 0;
            uart_rx_data_size = 0;
        } else {
            memcpy(buffer, &uart_rx_buffer[uart_rx_read_position], pl);
            result = (int)pl;
            uart_rx_read_position += pl;
            uart_rx_data_size -= pl;
        }
    } else {
        SXM_HAL_DEBUG("read() called, but no data is available.");
        result = 0;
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
* Returns     : SXM_HAL_EXIT_FAIL in case of failure
*               SXM_HAL_EXIT_OK in case of success
*
*******************************************************************************/
int sxm_hal_hw_tx(unsigned char *buffer, unsigned int pl) {
    int err = 0;
    int written = 0;
    unsigned int writtenSum = 0;
    unsigned int i = 0;
    struct uart_op_send_request wr = {SXM_HAL_DEFAULT_SERIAL_PORT, 0};

    SXM_HAL_ENTER_API("");

    while (writtenSum < pl && i <= pl) {
        written = (int)(pl - writtenSum);
        if (written > UARTIP_MAX_SIZE) {
            written = UARTIP_MAX_SIZE;
        }
        wr.len = (uint16_t)written;
        written = uartip_write(uart_fd, buffer + writtenSum, &wr, MAIN_RDWR_TIMEOUT);
        if (SXM_HAL_EXIT_FAIL == written){
            err = errno;
            SXM_HAL_ERROR("uartip_write() call failed!");
            goto error;
        }
        writtenSum += (unsigned int)written;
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
* Returns     : SXM_HAL_EXIT_FAIL in case of failure
*               SXM_HAL_EXIT_OK in case of success
*
*******************************************************************************/
int sxm_hal_hw_change_baud_rate(unsigned int baud_rate) {
    int result = SXM_HAL_EXIT_OK;

    SXM_HAL_ENTER_API("");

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

    return callback("uartip", &gInterface, arg);
}
#endif


