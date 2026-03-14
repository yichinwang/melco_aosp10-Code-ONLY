/************************************************************************
 *                                                                      *
 *            SXM_LINK_IO.C                                             *
 *            ===============                                           *
 *                                                                      *
 *                                 Copyright 2016 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Common Link I/O layer                                             *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>

#if (!SXM_USE_GEN8)

#define DEBUG_TAG "link_io"

#include <util/sxm_common_internal.h>
#include "sxm_link_internal.h"

#define SXM_LNK_MESSAGE_TYPE_MAX SXI_AUDIO_MSG_PAYLOAD_TYPE

/* Default link setup timeout to let Link Layer to establish the link */
#define SXM_LINK_SETUP_TIMEOUT_DEFAULT_MILLISEC (60 * SXM_MILLISEC_PER_SEC)
#define SXM_LINK_STATS_TIMEOUT_DEFAULT_MILLISEC (10 * SXM_MILLISEC_PER_SEC)

/*==========================> TYPE DEFINITIONS <===============================*/
typedef struct 
{
    unsigned int handle;
    sxm_link_message_callback cbs[SXM_LNK_MESSAGE_TYPE_MAX + 1];
    void * users[SXM_LNK_MESSAGE_TYPE_MAX + 1];
} LnkDevice;
/*==========================> STATIC PARAMETERS <==============================*/
// Link Module termination state
#define SXM_LNK_INITIALIZED   0
#define SXM_LNK_INIT_PENDING  1
#define SXM_LNK_TERM_PENDING  2
#define SXM_LNK_UNINITIALIZED 3
#define SXM_LNK_TESTMODE      4
static int sLnkModuleState = SXM_LNK_UNINITIALIZED;

#define MAX_OPENED_DEVS 64  // maximum number of open connections

// The list of devices to handle the messages
static LnkDevice sLnkDevicesList[MAX_OPENED_DEVS];

static uint sLnkNextHandle = 0;

// TEMP WRITE BUFFER
//  output is buffered here until the hardware is ready to accept it
static byte sTempWriteBuffer[RAD_WRITE_SIZE];
static unsigned int sTempWriteBufferSize = 0;

// LINK STATE
static uint sLinkLayerState = LNK_NULL_ST;

//  Link layer state lock
static SXMMutex_t sLock = SXM_PAL_MUTEX_INITIALIZER;

//  Link layer write lock
static SXMMutex_t sWriteLock = SXM_PAL_MUTEX_INITIALIZER;

/******************************/
/*  LINK THREAD DEBUG LEVEL    */
/******************************/
/* Link thread debugging level */
unsigned int sxm_link_debug_level = 0;

extern SXMLinkExtendedStats ext_stat;

/************************************************************************
 *                                                                      *
 *            Utility Functions                                         *
 *            ========================                                  *
 *                                                                      *
 ************************************************************************/

/*******************************************************************************
*
* Function    :  sxm_link_io_pass_up
*
* Description :  when a SXI message is found and this fuction will pass it up to the
*                client.
*
*
* Parameters  : dmi     = Data Multiplex Index
*             : buffer  = where the data is stored
*             : pl      = payload length or size of the data
*
*
* Returns     : none
*
*******************************************************************************/
void sxm_link_io_pass_up(int dmi, const byte *buffer, unsigned int pl)
{
    int type = 0;
    int handle = 0;

    //  Verification of input arguments:
    if  ( NULL == buffer )
    {
        ERROR_LLI("NULL buffer pointer");
        return;
    }
    
    if  ( (0 == pl) || (pl > RAD_READ_SIZE) )
    {
        ERROR_LLI("Invalid length of buffer: %u:", pl);
        return;
    }

    //  Processing:
    switch ( dmi )
    {
        //Is this link payload ?
        case RAD_LINK_LAYER_DMI_MARKER:
        {
            type = LNK_MSG_PAYLOAD_TYPE;
            break;
        }
        //Is this SXI payload?
        case RAD_SXI_LAYER_DMI_MARKER:
        {
            type = SXI_CONTROL_PAYLOAD_TYPE;
            break;
        }
        default:
        {
            if ( (dmi < RAD_DMI_NUM) && (dmi >= 0) )
            {
                type = SXI_DATA_MSG_PAYLOAD_TYPE;
            }
            else
            {
                ERROR_LLI("Invalid number of dmi: %d:", dmi);
                return;
            }
            break;
        }
    }

    sxm_mutex_lock(&sLock);
    for (handle = 0; handle < MAX_OPENED_DEVS; handle++) 
    {
        if (sLnkDevicesList[handle].handle != 0) 
        {
            sxm_link_message_callback cb = sLnkDevicesList[handle].cbs[type];
            if ( NULL != cb ) 
            {
                if (cb(type, buffer, pl, sLnkDevicesList[handle].users[type]) != SXM_E_OK)
                {
                    switch (type) {
                        case LNK_MSG_PAYLOAD_TYPE:
                            ext_stat.link_error++;
                            break;
                        case SXI_CONTROL_PAYLOAD_TYPE:
                            ext_stat.sxi_error++;
                            break;
                        case SXI_DATA_MSG_PAYLOAD_TYPE:
                            ext_stat.data_error++;
                            break;
                        default:
                            break;
                    }
                }
            }
        }
        else
        {
            break;
        }
    }
    sxm_mutex_unlock(&sLock);

    return;
}

/*******************************************************************************
*
* Function    :  sxm_link_io_link_established
*
* Description : This function is called when the link layer enters the established
*               state. the client may have been transfer data to the driver via write
*               operation. If there is data, then transmitted it. (called from
*               when link layer receives a keep alive message)
*
* Parameters  : None
*
*
* Returns     : None
*
*******************************************************************************/
void sxm_link_io_link_established(void)
{
    //Was a SXI message received via write operation before the link
    //was established ?
    if  (sTempWriteBufferSize > 0)
    {
        //YES there is SXI message pending. transmitted it now
        sxm_hal_hw_tx(sTempWriteBuffer, sTempWriteBufferSize);
    }
    
    //SXI data transmitted
    sTempWriteBufferSize = 0;
    //SXI link layer is now established
    sLinkLayerState = LNK_ESTABLISH_ST;     // fully-operational

    DEBUG_LLI(" === LINK ESTABLISHED === Module Powered Up");

    return;
}

/*******************************************************************************
*
* Function    :  sxm_link_io_link_loss
*
* Description :  SDAR link is loss and no longer active. Lets clean up the driver
*                and unblock the clients read operation.
*
*
* Parameters  : None
*
*
*
* Returns     : None
*
*******************************************************************************/
void sxm_link_io_link_loss(void)
{
    /* SDAR module is in reset or power down condition */
    WARN_LLI(" === LINK LOSS === Module Powered Down");

    /* loss link, change link state to NULL */
    sLinkLayerState = LNK_NULL_ST;
}

/************************************************************************
 *
 *            Generic I/O Data Routines
 *            =========================
 *
 ************************************************************************/

/*******************************************************************************
*
* Function    :  sxm_link_write
*
* Description : Attempts to write nbytes bytes to the module from the buffer 
*               pointed to by buffer. 
*
* Parameters  :
*          1  :  type   = The type of message that is going to be written.
*          2  :  buffer = A pointer to a buffer that contains the data you want to write. 
*          3  :  nbytes = The number of bytes to write. 
*
* Returns     :  SXM_E_OK => Ok, otherwise corresponding SXM error code.
*
*******************************************************************************/
int sxm_link_write(unsigned int type, const void *buffer, unsigned int nbytes)
{
    int result = SXM_E_OK;

    ENTER_LLI("(type: %u, buffer: %p, nbytes: %u)", type, buffer, nbytes);

    //  Verification of input arguments:
    if ( (type != SXI_CONTROL_PAYLOAD_TYPE) &&
         (type != SXI_AUDIO_MSG_PAYLOAD_TYPE) )
    {
        ERROR_LLI("Invalid payload type: %u", type);
        result = SXM_E_INVAL;
        goto error;
    }

    if ( NULL == buffer )
    {
        ERROR_LLI("NULL buffer pointer");
        result = SXM_E_FAULT;
        goto error;
    }

    //  Processing:
    if ( SXM_LNK_INITIALIZED != sLnkModuleState )
    {
        ERROR_LLI("Link module is in inappropriate state: %d",
                  sLnkModuleState);
        result = SXM_E_STATE;
        goto error;
    }

    if  ( nbytes <= 0 )
    {
        result = SXM_E_OK;
        goto error;
    }
    /* SAFETY CHECK -- Is the size of the client data greater than the drivers buffer size ? */
    /* Since the driver is building the SXI link layer payload header in the same buffer, need a
    few bytes for overhead (LNK_PACKET_NUM) */
    if  ( (nbytes+LNK_PACKET_NUM) > RAD_WRITE_SIZE )
    {
        ERROR_LLI("Input packet (%u bytes) exceeds %u bytes", nbytes, RAD_WRITE_SIZE - LNK_PACKET_NUM);
        result = SXM_E_INVAL;
        goto error;
    }

    sxm_mutex_lock(&sWriteLock);
    //GET CLIENT DATA
    memcpy(sTempWriteBuffer+LNK_PAYLOAD_DATA_OFFSET0, buffer, nbytes);

    //PROCESS CLIENT DATA
    switch ( type )
    {
        /************************/
        /*  SXI LAYER MSG       */
        /************************/
        case SXI_CONTROL_PAYLOAD_TYPE:
        {
            //transmitting an SXI message to the SDAR module
            //build the link layer header and link layer checksum around the SXI message
            sxm_link_mill_build_packet(SXI_CONTROL_PAYLOAD_TYPE,
                                       sTempWriteBuffer, (int)nbytes);

            //Is the link established ?
            if ( LNK_NULL_ST == sLinkLayerState )
            {
                //link in null state, lets save SXI message until link is established
                unsigned int n = nbytes+LNK_PACKET_NUM;
                sTempWriteBufferSize = n;
            }
            else
            {
                //link is established, lets transmit the SXI message
                sxm_hal_hw_tx(sTempWriteBuffer, nbytes + LNK_PACKET_NUM);
            }
            break;
        }
        /************************/
        /*  SXI AUDIO LAYER MSG */
        /************************/
        case SXI_AUDIO_MSG_PAYLOAD_TYPE:
        {
            //Is the link established ?
            if ( LNK_NULL_ST != sLinkLayerState )
            {
                // build the link layer header and link layer checksum around the SXI message
                sxm_link_mill_build_packet(SXI_AUDIO_MSG_PAYLOAD_TYPE,
                                           sTempWriteBuffer, (int)nbytes);

                //link is established, lets transmit the SXI message
                sxm_hal_hw_tx(sTempWriteBuffer, nbytes + LNK_PACKET_NUM);

                ext_stat.audio_count++;
            }
            break;
        }
        default:
        {
            break;
        }
    }

    sxm_mutex_unlock(&sWriteLock);

error:
    LEAVE_LLI("%s", sxm_sdk_format_result(result));

    return result;
}

/*******************************************************************************
*
* Function    :  sxm_link_stats
*
* Description : This function requests the link statistics information
*
********************************************************************************/
SXESDK_API int sxm_link_stats(void)
{
    int result = SXM_E_OK;
    SXMSem_t stat_var;

    ENTER_LLI("");

    if ( SXM_LNK_INITIALIZED != sLnkModuleState )
    {
        ERROR_LLI("Link Module is in inappropriate state: %d",
                  sLnkModuleState);
        result = SXM_E_STATE;
        goto error;
    }

    /* Link Stats command semaphore. Need to wait
    for SXM Module to return connection statistics */
    sxm_sem_init(&stat_var, 0);

    sxm_link_mill_link_stats(&stat_var);

    /* waiting for UARTLinkStats message */
    result = sxm_result_from_pal_result(sxm_sem_timedwait(&stat_var, SXM_LINK_STATS_TIMEOUT_DEFAULT_MILLISEC));
    
    sxm_link_mill_link_stats_cancel();
    sxm_sem_destroy(&stat_var);

error:
    LEAVE_LLI("%s", sxm_sdk_format_result(result));

    return result;
}

/*******************************************************************************
*
* Function    :  sxm_link_loss_detection_enable
*
* Description : This function request the Link layer to enable/disable connection
*               activity detection based on timers
*
* Parameters  : isActive - TRUE to active timer and FALSE to stop it
*
*
* Returns       rc -        SXM_E_OK = function completed successfully.
*                           SXM_E_STATE = Service is not running.
*                           SXM_E_PIPE = Failed due to Low Level Interface Pipe error
*
*******************************************************************************/
SXESDK_API int sxm_link_loss_detection_enable(BOOL isActive) {
    int result = SXM_E_OK;

    ENTER_LLI("");

    // Switch activity timer detection
    result = sxm_link_mill_link_activity_timer_enable(isActive);

    LEAVE_LLI("%s", sxm_sdk_format_result(result));

    return result;
}

/*******************************************************************************
*
* Function    :  sxm_link_subscribe
*
* Description : Subscribes the client to receive callback notifications about 
*               the data received from module.
*
* Parameters  :
*          1  :  type  = The type of messages you want to subscribe to.
*          2  :  handle = The pointer to the contaier that will receive the
*                         handle to control the subscription.
*          3  :  cb = The callback function.
*          4  :  user = The user defined pointer provided to callback
*
* Returns     :  0 if successful, otherwise -1
*
*******************************************************************************/
int sxm_link_subscribe(unsigned int type,
                       unsigned int *handle,
                       sxm_link_message_callback cb,
                       void *user)
{
    int i = 0;
    int result = SXM_E_OK;

    ENTER_LLI("(type: %u, handle: %p, cb: %p, user: %p)", type, handle, cb, user);

    //  Verification of input arguments:
    if ( type > SXM_LNK_MESSAGE_TYPE_MAX )
    {
        ERROR_LLI("Invalid message type specified: %u", type);
        result = SXM_E_INVAL;
        goto error2;
    }

    if ( NULL == cb || NULL == handle )
    {
        ERROR_LLI("NULL pointer provided");
        result = SXM_E_FAULT;
        goto error2;
    }

    sxm_mutex_lock(&sLock);

    if ( SXM_LNK_INITIALIZED != sLnkModuleState )
    {
        ERROR_LLI("Link Module is in inappropriate state: %d",
                  sLnkModuleState);
        result = SXM_E_STATE;
        goto error;
    }

    if ( 0 == *handle )
    {
        //Register the new message handler:
        for  ( i = 0; i < MAX_OPENED_DEVS; i++ )
        {
            if ( 0 == sLnkDevicesList[i].handle )
            {
                *handle = ++sLnkNextHandle;
                sLnkDevicesList[i].handle = *handle;
                sLnkDevicesList[i].cbs[type] = cb;
                sLnkDevicesList[i].users[type] = user;
                break;
            }
        }

        if ( 0 == *handle )
        {
            ERROR_LLI("Message handlers list overflow! Max list length = [%d]",
                      MAX_OPENED_DEVS);
            result = SXM_E_RESOURCE;
            goto error;
        }
    }
    else
    {
        //Find the provided message handler:
        for  ( i = 0; i < MAX_OPENED_DEVS; i++ )
        {
            if ( *handle == sLnkDevicesList[i].handle )
            {
                sLnkDevicesList[i].cbs[type] = cb;
                sLnkDevicesList[i].users[type] = user;
                break;
            }
        }

        if ( MAX_OPENED_DEVS == i )
        {
            ERROR_LLI("Could not find message handler [%d] in the handlers list", *handle);
            result = SXM_E_NOENT;
            goto error;
        }
    }

    DEBUG_LLI("Returns handle [%d] for message type [%d]", *handle, type);

error:
    sxm_mutex_unlock(&sLock);

error2:
    LEAVE_LLI("%s", sxm_sdk_format_result(result));

    return result;
}

/*******************************************************************************
*
* Function    :  sxm_link_unsubscribe_all
*
* Description : Unsubscribes the client from receiving all callback notifications.
*
* Parameters  :
*          1  :  handle = The handle of the receiver.
*
* Returns     :  SXM_E_OK => Ok, otherwise appropriate SXM error code.
*
*******************************************************************************/
int sxm_link_unsubscribe_all(unsigned int handle) {
    int result = SXM_E_OK;
    uint index = 0;

    ENTER_LLI("(handle: %u)", handle);

    //  Verification of input arguments:
    if ( handle == 0 )
    {
        ERROR_LLI("Invalid handle: %u", handle);
        result = SXM_E_INVAL;
        goto error;
    }

    DEBUG_LLI("Closing message handle %d for all types", handle);

    sxm_mutex_lock(&sLock);

    if ( (SXM_LNK_INITIALIZED != sLnkModuleState) &&
            (SXM_LNK_TERM_PENDING != sLnkModuleState) )
    {
        ERROR_LLI("Link Module is in inappropriate state: %d",
                  sLnkModuleState);
        result = SXM_E_STATE;
        goto error;
    }

    for (index = 0; index < MAX_OPENED_DEVS; index++)
    {
        if (sLnkDevicesList[index].handle == handle)
        {
            break;
        }
    }

    if  ( MAX_OPENED_DEVS == index )
    {
        result = SXM_E_NOENT;
        goto error;
    }

    if ( index < (MAX_OPENED_DEVS - 1) )
    {
        memmove(&sLnkDevicesList[index],
                &sLnkDevicesList[index+1],
                sizeof(LnkDevice) * (MAX_OPENED_DEVS - index - 1));
    }
    memset(&sLnkDevicesList[MAX_OPENED_DEVS - 1], 0, sizeof(LnkDevice));

error:
    sxm_mutex_unlock(&sLock);

    LEAVE_LLI("%s", sxm_sdk_format_result(result));

    return result;
}

/*******************************************************************************
*
* Function    : sxm_link_init
*
* Description : Initializes link module and establishes the connection.
*               Note: A repeated function call can be done after 
*                     sxm_qdriver_term() call only
*
* Parameters  :
*          1  :  device_path     = device path
*          2  :  baud_rate_index = port baud rate index
* Returns     :  SXM_E_OK => Ok, otherwise appropriate SXM error code.
*
*******************************************************************************/
int sxm_link_init(const char* device_path, unsigned int baud_rate_index)
{
    SXMSem_t init_var;
    int rc = SXM_E_OK;

    ENTER_LLI("(device_path: %s, baud_rate_index: %u)",
              device_path, baud_rate_index);

    /* Verification of input arguments */
    if ( SXM_LNK_BAUD_MAX_INDEX <= baud_rate_index )
    {
        ERROR_LLI("Baud rate is out of limits: %u",
                  baud_rate_index);
        rc = SXM_E_INVAL;

        LEAVE_LLI("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    /* Processing */
    sxm_mutex_lock(&sLock);
    if ( SXM_LNK_UNINITIALIZED != sLnkModuleState )
    {
        if ( SXM_LNK_INIT_PENDING == sLnkModuleState )
        {
            rc = SXM_E_BUSY;
            ERROR_LLI("Link module is in SXM_LINK_INIT_PENDING state");
        }
        else
        {
            rc = SXM_E_STATE;
            ERROR_LLI("Link module is in inappropriate state: %d",
                      sLnkModuleState);
        }
        sxm_mutex_unlock(&sLock);

        LEAVE_LLI("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    sLnkModuleState = SXM_LNK_INIT_PENDING;

    sLnkNextHandle = 0;
    memset(sLnkDevicesList, 0, sizeof(sLnkDevicesList));
    sxm_mutex_unlock(&sLock);

    /* SXM Module initialization or power up semaphore. Need to wait
    for SXM Module to complete power up or start up sequence */
    rc = sxm_sem_init(&init_var, 0);
    if (SXM_E_OK != rc)
    {
        ERROR_LLI("Unable to initialize power up semaphore (rc=%d)", rc);
        sLnkModuleState = SXM_LNK_UNINITIALIZED;

        LEAVE_LLI("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    rc = sxm_link_mill_init(device_path);
    if ( SXM_E_OK != rc)
    {
        ERROR_LLI("Unable to initialize Link mill (rc=%d)", rc);
        goto error;
    }

    /* set baud rate index after starting mill thread */
    rc = sxm_link_mill_set_baud_rate((int)baud_rate_index);
    if ( SXM_E_OK != rc )
    {
        ERROR_LLI("sxm_link_mill_set_baud_rate (rc=%d)", rc);
        goto error;
    }

    sLnkModuleState = SXM_LNK_INITIALIZED;

    sLinkLayerState = LNK_NULL_ST;
    /*start the link layer with default baud rate  */
    sxm_link_mill_start(&init_var);

    /* waiting to complete the SXM Module start up sequence */
    sxm_sem_timedwait(&init_var, SXM_LINK_SETUP_TIMEOUT_DEFAULT_MILLISEC);

    /* If Link was not established, return error */
    if (LNK_ESTABLISH_ST != sLinkLayerState)
    {
        ERROR_LLI("Link establish failed");
        rc = SXM_E_PIPE;
    }

error:
    if (SXM_E_OK != rc) {
        sxm_link_mill_term();
        sLnkModuleState = SXM_LNK_UNINITIALIZED;
    }

    sxm_sem_destroy(&init_var);

    LEAVE_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_link_term
*
* Description : Frees resources allocated with Link Module
*
* Parameters  : none
*
* Returns     : SXM_E_OK => Ok, otherwise appropriate SXM error code.
*
*******************************************************************************/
int sxm_link_term(void)
{
    int result = SXM_E_OK;

    ENTER_LLI("");

    //  Processing:
    sxm_mutex_lock(&sLock);
    if ( SXM_LNK_INITIALIZED != sLnkModuleState )
    {
        if ( SXM_LNK_TERM_PENDING == sLnkModuleState )
        {
            result = SXM_E_BUSY;
            ERROR_LLI("Link Module is in QDRV_LIB_TERM_PENDING state");
        }
        else
        {
            result = SXM_E_STATE;
            ERROR_LLI("Inappropriate Link Module state: %d",
                      sLnkModuleState);
        }
        sxm_mutex_unlock(&sLock);
        goto error;
    }

    sLnkModuleState = SXM_LNK_TERM_PENDING;

    memset(&sLnkDevicesList, 0, sizeof(sLnkDevicesList));
    sxm_mutex_unlock(&sLock);

    DEBUG_LLI("CLOSE LINK LAYER AND RESET RADIO MODULE!");

    sxm_link_mill_stop();
    //link layer is no longer established
    sLinkLayerState = LNK_NULL_ST;

    sxm_link_mill_term();

    sLnkModuleState = SXM_LNK_UNINITIALIZED;

error:
    LEAVE_LLI("%s", sxm_sdk_format_result(result));

    return result;
}

/*******************************************************************************
*
* Function    : sxm_link_set_debug (ENGINEERING ONLY)
*
* Description : Not an SXI command to the Module. This function is used 
*               to set the debugging level for the SXI thread.
*
* Parameters  : debugLevel - debugging level
*
* Returns     :
*             : SXM_E_OK    on success
*             : SXM_E_STATE if service is not running
*
*******************************************************************************/

int sxm_link_set_debug(int debugLevel)
{
    sxm_link_debug_level = (unsigned int)debugLevel;
    DEBUG_LLI("(debugLevel: %d)", debugLevel);
    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    : sxm_link_testmode (ENGINEERING ONLY)
*
* Description : This function is used to control module SHDN and RESET signals
*               while the link is closed. When test mode is started the SHDN and
*               RESET signals are set to powerup state, when stopped - to powerdown.
*
* Parameters  :
*          1  :  device_path     = device path
*          2  :  start           = nonzero value to start test mode, zero to stop
*                                  test mode and return to uninitialized state.
*
* Returns     :
*             : SXM_E_OK    on success
*             : SXM_E_STATE if link is active or being initialized on start or not in
*                           testmode state on stop.
*             : SXM_E_PIPE  in case of any HAL error.
*
*******************************************************************************/
SXESDK_API int sxm_link_testmode(const char* device_path, int start)
{
    int rc = SXM_E_OK;

    ENTER_API("start = %d", start);

    sxm_mutex_lock(&sLock);

    if ((0 != start) && (SXM_LNK_UNINITIALIZED == sLnkModuleState))
    {
        rc = sxm_hal_hw_init(device_path, sxm_link_mill_hal_print_callback);
        if (SXM_HAL_EXIT_OK == rc)
        {
            sLnkModuleState = SXM_LNK_TESTMODE;
            sxm_hal_hw_powerup();
        }
        else
        {
            rc = SXM_E_PIPE;
        }
    }
    else if ((0 == start) && (SXM_LNK_TESTMODE == sLnkModuleState))
    {
        sxm_hal_hw_powerdown();
        sxm_hal_hw_term();
        sLnkModuleState = SXM_LNK_UNINITIALIZED;
    }
    else
    {
        rc = SXM_E_STATE;
    }

    sxm_mutex_unlock(&sLock);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

#endif /* !SXM_USE_GEN8 */
