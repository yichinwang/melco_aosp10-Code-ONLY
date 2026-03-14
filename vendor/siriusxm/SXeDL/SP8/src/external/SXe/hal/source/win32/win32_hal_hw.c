/************************************************************************
 *                                                                      *
 *            SXM_HAL_HW.C                                              *
 *            ================                                          *
 *                                                                      *
 *                                 Copyright 2016 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Interface through a standard windows COM port                     *
 *                                                                      *
 ************************************************************************/

#include "win32_hal_options.h"
#include <tchar.h>

#if (_MSC_VER >= 1900)
#pragma comment(lib, "legacy_stdio_definitions.lib") 
#endif

#if !defined(__MINGW32__) && !defined(__MINGW64__)
#include <strsafe.h>
#else
#include <stdio.h>
#define vsprintf_s vsnprintf
#endif

typedef struct {
    /** UART related device */
    HANDLE uart_fd;
    /** Port name */
    char spUartPortName[UART_PORTNAME_SIZE];
    /** Callback function to print log data */
    SXMHALPrintCallback_t print_callback;
    /** An event that we'll use to signal data available */
    OVERLAPPED ovStatus;
    /** This variable stores a state of serial device */
    BOOL statusWait;
    /** Unblocking event */
    HANDLE hEventUnblock;
} Win32HAL;

/** HAL Instance */
static Win32HAL gInst = {
    /* uart_fd = */ INVALID_HANDLE_VALUE,
    /* spUartPortName = */ {0},
    /* print_callback = */ NULL,
    /* ovStatus = */ {0},
    /* statusWait = */ FALSE,
    /* hEventUnblock = */ NULL
};

/************************************************************************
 *
 *            Utility Functions
 *            ==================
 *
 ************************************************************************/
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
    SXMHALPrintCallback_t callback = gInst.print_callback;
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
* Function    : print_error_text
*
* Description : A separate metod to print errors to the console; unlike the rest of our
*               driver, this uses Windows-style LPCSTRs instead of regular C strings, so we
*               keep this weirdness quarantined in PrintError()
*
* Parameters  : none
*
* Returns     : none
*
*******************************************************************************/
static void print_error_text( void )
{ 
    LPTSTR lpMsgBuf;

    //
    // The message returned will be the textual representation of
    // whatever the value of GetLastError() is.
    //

    FormatMessage(
        FORMAT_MESSAGE_ALLOCATE_BUFFER | 
        FORMAT_MESSAGE_FROM_SYSTEM |
        FORMAT_MESSAGE_IGNORE_INSERTS,
        NULL,
        GetLastError(),
        MAKELANGID(LANG_NEUTRAL, SUBLANG_DEFAULT),
        (LPTSTR) &lpMsgBuf,
        0, NULL );
    SXM_HAL_ERROR("Error Description: %s", lpMsgBuf);

    //
    // We have to clear the buffer handed to us by FormatMessage or
    // leak memory.
    //

    LocalFree(lpMsgBuf);
    return;
}

/*******************************************************************************
*
* Function    : print_comm_error
*
* Description : Print errors in accordance with supplied dwErrors
*
* Parameters  : dwErrors - errors bit flags value
*
* Returns     : none
*
*******************************************************************************/
static void print_comm_error( DWORD dwErrors )
{
    // Windows doesn't provide us (AFAICT) with a way to convert comm port error codes
    // to their string equivalent, so we need to do that ourselves.

    if ( 0 < (CE_BREAK & dwErrors) )
    {
        SXM_HAL_ERROR("Break ");
    }

    if ( 0 < (CE_FRAME & dwErrors) )
    {
        SXM_HAL_ERROR("Framing ");
    }

    if ( 0 < (CE_OVERRUN & dwErrors) )
    {
        SXM_HAL_ERROR("CharBuf Overrun ");
    }

    if ( 0 < (CE_RXOVER & dwErrors) )
    {
        SXM_HAL_ERROR("InpBuf Overrun ");
    }

    if ( 0 < (CE_RXPARITY & dwErrors) )
    {
        SXM_HAL_ERROR("Parity ");
    }
    return;
}

/***************************************************************************//**
 * Initializes port
 *
 * \param[in] hal the instance of the HAL
 * \param[in] portname  a port name
 *
 *******************************************************************************/
static BOOL serial_setup(Win32HAL *hal, const char* portname)
{
    // 
    // We use a do-while(0) construct here; if initialization succeeds this function
    // will return TRUE (success) from the end of the loop; otherwise, we break out
    // of the loop and perform a cleanup before returning false.
    // 

    switch (0) { default: {
        DCB dcbSerialParams = {0};
        COMMTIMEOUTS stCOM_TimeOuts;
        BOOL bResult;

        //
        // Win32 uses the standard Windows CreateFile API to open everything from
        // files to COM ports to Pipe; will return an invalid handle on failure.
        // We specify Overlapped mode for asynchronous RX & TX.
        //

        SXM_HAL_DEBUG("Opening Comm Port");

        hal->uart_fd = CreateFileA(&portname[0],              // Name of the port
                               GENERIC_READ | GENERIC_WRITE, // Desired access
                               0,                            // Share Mode (None)
                               0,                            // Security (None)
                               OPEN_EXISTING,                // Creation
                               FILE_FLAG_OVERLAPPED,         // Flags
                               0 );                          // Template (None)

        if (INVALID_HANDLE_VALUE == hal->uart_fd)
        {
            SXM_HAL_ERROR("Could not open com port: ");
            print_error_text();
            return FALSE;
        }

        SXM_HAL_DEBUG("Setting up Comm Port");

        //
        // Set the input buffer and output buffer size. Note that these are actually
        // taken only as a recommendation, and the underlying hardware may choose to
        // ignore whatever we specify here.
        //

        bResult = SetupComm( hal->uart_fd, // The serial port
                             HW_BUFSIZE,   // The input buffer size
                             0 );          // The output buffer size

        if ( TRUE != bResult )
        {
            SXM_HAL_ERROR("Could not set up com port: ");
            print_error_text();
            break;
        }

        SXM_HAL_DEBUG("Purging Comm Port.");

        //
        // Purge whatever's in the COM port before we do anything with it
        //

        bResult = PurgeComm(hal->uart_fd, PURGE_TXABORT |
                                        PURGE_RXABORT |
                                        PURGE_TXCLEAR |
                                        PURGE_RXCLEAR );

        if ( TRUE != bResult )
        {
            SXM_HAL_ERROR("Could not purge com port:");
            print_error_text();
            break;
        }

        SXM_HAL_DEBUG("Getting Comm Port State");

        //
        // We need to set up the communications settings for the com port; 
        // the first step is to retrieve the current settings of the device
        // so we don't alter any settings we're not interested in. These
        // settings come in the form of a device control block.
        //

        bResult = GetCommState(hal->uart_fd, &dcbSerialParams);

        if ( TRUE != bResult )
        {
            SXM_HAL_ERROR("Could not retrieve comm state: ");
            print_error_text();
            break;
        }
    
        //
        // The DCBlength parameter needs to be set per MSDN. Weird but
        // true. See http://msdn.microsoft.com/en-US/library/aa363214.aspx
        //

        dcbSerialParams.DCBlength=sizeof(dcbSerialParams);

        //
        // We start at 56k initially
        //

        dcbSerialParams.BaudRate = CBR_57600;


        //
        // Set comms to N;8;1
        //

        dcbSerialParams.Parity   = NOPARITY;
        dcbSerialParams.ByteSize = 8;
        dcbSerialParams.StopBits = ONESTOPBIT;

        //
        // Now that we've set the DCB the way we like it,
        // it's time to apply these settings back to the device
        //

        SXM_HAL_DEBUG("Setting Comm State");
        bResult = SetCommState(hal->uart_fd, &dcbSerialParams);

        if ( TRUE != bResult )
        {
            SXM_HAL_ERROR("Could not set comm state");
            break;
        }

        //
        // The comm mask setting is used to tell windows which events
        // we'd like to receive. We're only really concerned with the receipt
        // of a new character (byte)
        //

        SXM_HAL_DEBUG("Setting Comm Mask");
        bResult = SetCommMask(hal->uart_fd, EV_RXCHAR);

        if ( TRUE != bResult )
        {
            SXM_HAL_ERROR("Could not set comm mask:");
            print_error_text();
            break;
        }

        //
        // Get the current timeout settings from the device
        //

        SXM_HAL_DEBUG("Getting Comm Timeouts.");
        bResult = GetCommTimeouts(hal->uart_fd, &stCOM_TimeOuts);

        if ( TRUE != bResult )
        {
            SXM_HAL_ERROR("Could not get comm timeouts: ");
            print_error_text();
            break;
        }

        //
        // Setting MAXDWORD for the ReadIntervalTimeout (combined with all 0s
        // for everything else) tells the serial port to return immediately from
        // a read attempt. This is what we want as we'll only attempt a read when
        // we've received an event specifying new data.
        // See http://msdn.microsoft.com/en-us/library/aa363190(v=vs.85).ASPX
        //

        stCOM_TimeOuts.ReadIntervalTimeout = MAXDWORD;
        stCOM_TimeOuts.ReadTotalTimeoutMultiplier = 0;
        stCOM_TimeOuts.ReadTotalTimeoutConstant = 0;
        stCOM_TimeOuts.WriteTotalTimeoutMultiplier = 0;
        stCOM_TimeOuts.WriteTotalTimeoutConstant = 0;

        //
        // Now write the timeout settings back to the device
        //
        SXM_HAL_DEBUG("Setting Comm Timeouts");
        bResult = SetCommTimeouts(hal->uart_fd, &stCOM_TimeOuts);

        if ( TRUE != bResult )
        {
            SXM_HAL_ERROR("Could not set comm timeouts:");
            print_error_text();
            break;
        }

        // 
        // If we got here, all is well!
        //

        return TRUE;

    }};

    //
    // If we got here, we failed somehow. Make sure we attempt to close the COM port if we
    // ever got around to opening it.
    //

    if (hal->uart_fd != INVALID_HANDLE_VALUE) {
        CloseHandle(hal->uart_fd);
        hal->uart_fd = INVALID_HANDLE_VALUE;
    }

    return FALSE;
}

/***************************************************************************//**
 * Changes hw baud rate
 * \param[in] hal the instance of the HAL
 * \param[in] rate baud rate value
 * \retval SXM_HAL_EXIT_OK Success
 * \retval SXM_HAL_EXIT_FAIL Failure
 *******************************************************************************/
static int set_baud(Win32HAL *hal, unsigned int rate)
{
    DCB dcbSerialParams = {0};
    BOOL bResult;

    SXM_HAL_DEBUG("hal: %p, rate: %u", hal, rate);

    //
    // Grab the current serial parameters (as we only
    // really want to change the baud rate and leave
    // everything else the same.)
    //

    bResult = GetCommState(hal->uart_fd, &dcbSerialParams);

    if ( TRUE != bResult )
    {
        SXM_HAL_ERROR("Could not retrieve comm state: ");
        print_error_text();
        return SXM_HAL_EXIT_FAIL;
    }

    //
    // Now change the rate and write the DCB back to the device
    //

    dcbSerialParams.BaudRate = (DWORD)rate;
    bResult = SetCommState(hal->uart_fd, &dcbSerialParams);

    if ( TRUE != bResult )
    {
        SXM_HAL_ERROR("Could not set comm state: ");
        print_error_text();
        return SXM_HAL_EXIT_FAIL;
    }

    //
    // If we got here, everything is good.
    //

    return SXM_HAL_EXIT_OK;
}

/*******************************************************************************
*
* Function    : win32_hw_set_signal
*
* Description : Sets signal.
*               DTR / RTS signal control can be handled by setting
*               serial parameters in the com port's DCB.
*
* Parameters  :
*           1 : eSignal  = com signal
*           2 : bEnable  = enable\disable flag
*
* Returns     :  0 => Ok, otherwise -1
*
*******************************************************************************/
int win32_hw_set_signal(SXM_HAL_COM_SIGNAL eSignal, BOOL bEnable)
{
    DCB dcbSerialParams;
    BOOL bResult;

    //
    // We can use GetCommState to get the device's DCB.
    //

    bResult = GetCommState(gInst.uart_fd, &dcbSerialParams);

    if ( FALSE == bResult )
    {
        SXM_HAL_ERROR("Error in getting the comm state: ");
        print_error_text();
        return SXM_HAL_EXIT_FAIL;
    }

    //
    // Now switch on (or off) the appropriate signal in the DCB
    //

    if ( SXM_HAL_RTS == eSignal )
    {
        dcbSerialParams.fRtsControl = (FALSE == bEnable) ? RTS_CONTROL_DISABLE : RTS_CONTROL_ENABLE;
    }
    else if ( SXM_HAL_DTR == eSignal )
    {
        dcbSerialParams.fDtrControl = (FALSE == bEnable) ? DTR_CONTROL_DISABLE : DTR_CONTROL_ENABLE;
    }

    //
    // Write the DCB back to the device
    //

    SXM_HAL_DEBUG("Setting Comm State");
    bResult = SetCommState(gInst.uart_fd, &dcbSerialParams);

    if ( FALSE == bResult )
    {
        SXM_HAL_ERROR("Could not set comm state: ");
        print_error_text();
        return SXM_HAL_EXIT_FAIL;
    }

    //
    // If we got here, everything is good.
    //

    return SXM_HAL_EXIT_OK;
}

/***************************************************************************//**
 * Blocking wait for event with timeout.
 * \param[in] hal the instance of the HAL
 * \param[in] timeout max wait time in ms
 * \retval 1 data is ready
 * \retval SXM_HAL_EXIT_OK no data yet
 * \retval SXM_HAL_EXIT_FAIL error
 *******************************************************************************/
static int wait_for_event(Win32HAL *hal, int timeout) {
    int iResult = SXM_HAL_EXIT_FAIL;
    HANDLE ahEvents[2];

    ahEvents[0] = hal->ovStatus.hEvent;
    ahEvents[1] = hal->hEventUnblock;

    DWORD dwWait = WaitForMultipleObjects (
        sizeof(ahEvents) / sizeof(ahEvents[0]),
        &ahEvents[0],
        FALSE,
        (DWORD)timeout);
    // Switch on the event that was signaled; WAIT_OBJECT_0 in 
    // Win32-speak means "the first object
    // that you were waiting on." As we were only waiting on a 
    // single object, it had *better* be
    // WAIT_OBJECT_0 or something's wrong.

    switch ( dwWait )
    {
        case WAIT_TIMEOUT:
        {
            iResult = SXM_HAL_EXIT_OK;
            hal->statusWait = TRUE;
        }
        break;

        case WAIT_OBJECT_0:
        case WAIT_OBJECT_0 + 1: {
            iResult = 1;
            hal->statusWait = FALSE;
        }
        break;

        case WAIT_FAILED: {
            hal->statusWait = FALSE;
            SXM_HAL_ERROR("WaitForMultipleObjects() returns WAIT_FAILED: ");
            print_error_text();
        }
        break;

        default: {
            hal->statusWait = FALSE;
            SXM_HAL_ERROR("WaitForMultipleObjects() returns unsupported value: %d", dwWait);
        }
        break;
    }

    return iResult;
}

/************************************************************************
 *
 *            External Interface
 *            ==================
 *
 ************************************************************************/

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
    int iResult = SXM_HAL_EXIT_FAIL;

    SXM_HAL_ENTER_API("timeout: %d", timeout);

    if (INVALID_HANDLE_VALUE == gInst.uart_fd) {
        SXM_HAL_ERROR("Invalid Port handle value: Could not set up serial port");
        SXM_HAL_LEAVE_API("Error");
        return iResult;
    }

    if (gInst.ovStatus.hEvent == NULL) {
        SXM_HAL_ERROR("Invalid Event handle value: Could not set up Event object");
        SXM_HAL_LEAVE_API("Error");
        return iResult;
    }

    if (gInst.statusWait == FALSE) {
        DWORD dwEventMask = 0U;
        BOOL bResult;
        bResult = WaitCommEvent(gInst.uart_fd,      // the port
            &dwEventMask,         // the event mask (tells us which event)
            &gInst.ovStatus);     // our overlapped structure

        // As we're using overlapped I/O, WaitCommEvent will return FALSE
        // although it's just waiting on I/O.
        if (FALSE == bResult) {
            DWORD error = GetLastError();
            if (error == ERROR_IO_PENDING) {
                // The event we created earlier will be signaled on 
                // an event (which will be
                // incoming data). This call will block.
                iResult = wait_for_event(&gInst, timeout);
            }
            else {
                gInst.statusWait = FALSE;
                SXM_HAL_ERROR("WaitCommEvent Failed: ");
                print_error_text();
                SXM_HAL_LEAVE_API("Error");
                return SXM_HAL_EXIT_FAIL;
            }
        }
        else {
            gInst.statusWait = FALSE;
            // Reset the event
            ResetEvent(gInst.ovStatus.hEvent);
            iResult = 1;
        }
    }
    else {
        iResult = wait_for_event(&gInst, timeout);
    }

    SXM_HAL_LEAVE_API("Result = %d", iResult);
    return iResult;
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
    // We need an overlapped structure for the asynchronous read
    OVERLAPPED ovRead = {0};
    COMSTAT sStat;
    DWORD dwErrors, dwNumToRead, dwBytesRead = 0;
    BOOL bResult;

#if WIN32_HAL_MEASURE
    // We use this variable to keep track of the number of reads; we use this to 
    // print an INPUT_CHAR glyph to the screen every IO_DIVISOR reads;
    static DWORD dwReads = 0;
#endif

    SXM_HAL_ENTER_API("buffer: %p, pl: %u", buffer, pl);

    if ((NULL == buffer) || (pl == 0))
    {
        SXM_HAL_ERROR("Empty buffer provided");
        SXM_HAL_LEAVE_API("Error");
        return SXM_HAL_EXIT_FAIL;
    }

    // Use ClearCommError to check how many bytes
    // are waiting for us in the input queue
    ClearCommError(gInst.uart_fd, &dwErrors, &sStat);

    if ( 0 != (dwErrors & !CE_FRAME)) 
    {
        SXM_HAL_ERROR("Com Port Shows Error:");
        print_comm_error(dwErrors);
        SXM_HAL_LEAVE_API("Error");
        return SXM_HAL_EXIT_FAIL;
    }

    // Make sure we don't overflow our buffer (this should never happen often, however.)
    // If this happens, the host computer may be slower or the driver may be getting 
    // interrupted.
    if ( pl < sStat.cbInQue )
    {
        SXM_HAL_ERROR("More than %d bytes in buffer: %d", pl, sStat.cbInQue);
        dwNumToRead = pl;
    }
    else
    {
        dwNumToRead = sStat.cbInQue;
    }

    // When performing overlapped I/O, the # of bytes read from readfile might not actually
    // be the *real* number of bytes read. We get that from the overlapped result call below.
    // See http://msdn.microsoft.com/en-us/library/windows/desktop/aa365467(v=vs.85).aspx
    bResult = ReadFile(gInst.uart_fd, // com port
                       buffer,        // buffer pointer
                       dwNumToRead,   // number of bytes to read
                       NULL,          // number of bytes read
                       &ovRead);      // overlap structure

    // The result will be FALSE in two cases: the overlapped read didn't complete right away or
    // something went wrong.
    if ( FALSE == bResult )
    {
        // Our overlapped read will return "pending"; if that's not case, something
        // actually went wrong.
        if ( GetLastError() != ERROR_IO_PENDING )
        {
            SXM_HAL_ERROR("ReadFile Error:");
            print_error_text();
            SXM_HAL_LEAVE_API("Error");
            return SXM_HAL_EXIT_FAIL;
        }

        // Now get the resut; this will tell us how many bytes were read
        bResult = GetOverlappedResult(gInst.uart_fd,  // Com port
                                      &ovRead,        // Overlapped structure
                                      &dwBytesRead,   // Actual number of bytes read
                                      TRUE);          // Wait for completion

        if ( bResult == 0 )
        {
            SXM_HAL_ERROR("GetOverlappedResult Error:");
            print_error_text();
            SXM_HAL_LEAVE_API("Error");
            return SXM_HAL_EXIT_FAIL;
        }
    }
    else
    {
        // If the read completed right away, then we received the number
        // of bytes that we asked for (which is everything that was in
        // the received queue at the time we "peeked" into it.
        dwBytesRead = dwNumToRead;
    }

#if WIN32_HAL_MEASURE
    // We may, however, read nothing. This may happen with overlapped I/O if some other thread is
    // doing a write to the serial port. In this case, we just go back to waiting.
    if ( 0 < dwBytesRead )
    {   
        // Write an "i" character to the screen so 
        // the user knows if we got data (and that this process isn't 
        // locked up). The frequency of this output can be controlled
        // by changing IO_DIVISOR.

        dwReads++;
        if ( 0 == (dwReads % IO_DIVISOR))
        {
            SXM_HAL_DEBUG(INPUT_CHAR);
        }
    }
#endif

    SXM_HAL_LEAVE_API("Bytes read: %d", dwBytesRead);
    return dwBytesRead;
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_init
*
* Description : Initializes HAL setting port number and callbacks
*
* Parameters  :
*           1 : device_path  = a communication device path
*           2 : print_callback - callback function to log debug and error messages
*
* Returns     : none
*
*******************************************************************************/
int sxm_hal_hw_init(const char* device_path, SXMHALPrintCallback_t print_callback)
{
    BOOL bResult = TRUE;
    size_t result = 0;

    gInst.print_callback = print_callback;

    SXM_HAL_ENTER_API("device_path: %s, print_callback: %p",
        ((device_path == NULL) ? "(null)" : device_path), print_callback);

    // Validate parameters
    if (device_path == NULL)
    {
        SXM_HAL_LEAVE_API("Error: invalid parameters");
        return SXM_HAL_EXIT_FAIL;
    }
    
    result = strlen(device_path);
    if ((result > 0) && (result < sizeof(gInst.spUartPortName))) {
        memcpy(gInst.spUartPortName, device_path, result + 1);
    }

    //Open serial port for gpio functionality thru serial with Mimosa under Win
    if (INVALID_HANDLE_VALUE == gInst.uart_fd) {
        bResult = serial_setup(&gInst, &gInst.spUartPortName[0]);

        // Make sure that succeeded.
        if ( !bResult )
        {
            SXM_HAL_ERROR("Could not setup serial port!");
        }
    }

    if (bResult == TRUE)
    {
        gInst.statusWait = FALSE;
        gInst.ovStatus.hEvent = CreateEvent(0, TRUE, FALSE, 0);
        if (gInst.ovStatus.hEvent != NULL) {
            gInst.hEventUnblock = CreateEvent(0, TRUE, FALSE, 0);
            if (gInst.hEventUnblock != NULL) {
                sxm_hw_gpio_init();
            } else {
                CloseHandle(gInst.ovStatus.hEvent);
                gInst.ovStatus.hEvent = NULL;
                bResult = FALSE;
            }
        }
        else {
            bResult = FALSE;
        }
    }

    SXM_HAL_LEAVE_API("Result: %d", bResult);

    return (bResult == TRUE) ? SXM_HAL_EXIT_OK : SXM_HAL_EXIT_FAIL;
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_term
*
* Description : Terminates hw
*
* Parameters  : none
*
* Returns     : none
*
*******************************************************************************/
void sxm_hal_hw_term(void)
{
    SXM_HAL_ENTER_API("");

    sxm_hw_gpio_term();

    if (gInst.ovStatus.hEvent != NULL) {
        CloseHandle(gInst.ovStatus.hEvent);
        gInst.ovStatus.hEvent = NULL;
    }
    if (gInst.hEventUnblock != NULL) {
        CloseHandle(gInst.hEventUnblock);
        gInst.hEventUnblock = NULL;
    }

    gInst.statusWait = FALSE;

    if (INVALID_HANDLE_VALUE != gInst.uart_fd) {
        CloseHandle(gInst.uart_fd);
        gInst.uart_fd = INVALID_HANDLE_VALUE;
    }

    SXM_HAL_LEAVE_API("");
    return;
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
    int iResult;

    SXM_HAL_ENTER_API("baud_rate: %u", baud_rate);

    iResult = set_baud(&gInst, baud_rate);

    SXM_HAL_LEAVE_API("Result = %d", iResult);

    return iResult;
}

/*******************************************************************************
*
* Function    : sxm_hal_hw_tx
*
* Description :
*
* Parameters  :
*           1 : buffer  = pointer to a transmit buffer
*           2 : pl      = buffer length
*
* Returns     : SXM_HAL_EXIT_FAIL in case of failure
*               SXM_HAL_EXIT_OK in case of success
*
*******************************************************************************/
int sxm_hal_hw_tx(unsigned char *b, unsigned int pl)
{
    OVERLAPPED sOverlap = {0};
    BOOL bResult;
    DWORD dwNumBytesWritten;

#if WIN32_HAL_MEASURE
    // We use this variable to keep track of how many writes we've done.
    // We'll use this to output a write glyph to the screen every 
    // IO_DIVISOR writes.
    static DWORD dwNumWrites = 0;
#endif

    SXM_HAL_ENTER_API("b: %p, pl: %u", b, pl);
    if ((b == NULL) && (pl == 0U) && (gInst.hEventUnblock != NULL)) {
        SXM_HAL_DEBUG("Earlier termination required");
        bResult = SetEvent(gInst.hEventUnblock);
        if (bResult == FALSE) {
            SXM_HAL_ERROR("SetEvent Error: ");
            print_error_text();
            return SXM_HAL_EXIT_FAIL;
        }
        return SXM_HAL_EXIT_OK;
    }

    // Create an event to use for this I/O operation, lets Windows use
    // the device handle as the signal (which is discouraged). See:
    // http://msdn.microsoft.com/en-us/library/windows/desktop/ms683209(v=vs.85).aspx

    sOverlap.hEvent = CreateEvent(0, TRUE, FALSE, 0);

#if WIN32_HAL_MEASURE
    // Regardless of whether we're debugging, make sure we print an "o" to the screen so the
    // user knows this process isn't locked up. We'll print this ever IO_DIVISOR writes.
    dwNumWrites++;
    if ( 0 == (dwNumWrites % IO_DIVISOR) )
    {
        SXM_HAL_DEBUG(OUTPUT_CHAR);
    }
#endif

    // When performing overlapped I/O, the # of bytes written (reported) might not actually
    // be the real number of bytes written. We get that from the overlapped result call below.
    // See http://msdn.microsoft.com/en-us/library/windows/desktop/aa365467(v=vs.85).aspx
    bResult = WriteFile(gInst.uart_fd,  // our com port handle
                         b,             // data to send (buffer)
                         pl,            // # of bytes (payload length)
                         NULL,          // # of bytes written
                         &sOverlap );    // overlapped structure

    // We use a switch() here to make breaking out (for handle cleanup purposes) easier.
    switch (0) { default: {
        // The result can be false if the write failed, or (the usual case) the overlapped write is 
        // still pending.
        if ( FALSE == bResult )
        {
            if ( ERROR_IO_PENDING != GetLastError() )
            {
                SXM_HAL_ERROR("WriteFile Error: ");
                print_error_text();
                break;
            }

            // Find out how it went (and get the # of bytes written)
#if _WIN32_WINNT >= 0x0602
            bResult = GetOverlappedResultEx(gInst.uart_fd,
                &sOverlap,
                &dwNumBytesWritten,
                UART_WRITE_TIMEOUT,
                TRUE);
#else
            bResult = GetOverlappedResult(gInst.uart_fd,
                &sOverlap,
                &dwNumBytesWritten,
                TRUE);
#endif
            // Report any errors (failure to write / improper # of bytes written)
            if ( FALSE == bResult )
            {
                SXM_HAL_ERROR("GetOverlappedResult Error: ");
                print_error_text();
                break;
            }

            // If we didn't write as many bytes as we expected to the COM port, print a message to
            // the console.
            if ( dwNumBytesWritten != pl )
            {
                SXM_HAL_ERROR("Only %u bytes of %d were written to the com port: ", dwNumBytesWritten, pl );
                print_error_text();
            }
        }

    }};

    // We have to release / close the event we created, otherwise we'll have a handle leak.
    CloseHandle( sOverlap.hEvent );

    SXM_HAL_LEAVE_API("Result = %d", bResult);

    return ( bResult ? SXM_HAL_EXIT_OK : SXM_HAL_EXIT_FAIL );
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
