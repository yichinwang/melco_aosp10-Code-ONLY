/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
*
*   \file sxm_sxi.c
*   \author Leslie French (refactoring by Victor Abreu)
*   \date 12/03/2013
*
*   Implementation of the SiriusXM Interface. This code is expected
*   to be multi-threaded, hence the mutexes. Write_mutex simply ensures
*   that all the data for a packet goes out in a single operation.
*   The 'mutex' ensures that only one operation is ever active
*   at a time. This is a module restriction. The way it works is The SXI
*   thread is spawned from a main thread, with a semaphore. The thread 
*   locks the mutex, open up the X65 Radio driver, starts the configuration,
*   and posts the semaphore. The main thread is waiting on the semaphore.
*   By the time the  main thread wakes up, the SXI thread holds the mutex.
*   Once the SXI thread completes initialization, it releases the mutex lock, 
*   and starts to read SXi responses. When a thread wants to send an SXI command
*   it first locks the mutex, the prepares the command buffer, and sends it to the
*   device, setting the 'expected' response code and waits on a semaphore.
*   The SXI thread is reading responses from the device. When it sees one that
*   matches the last command it posts the semaphore. If it doesn't see one 
*   after a few seconds, it flags the command as timed-out and posts the semaphore.
*   Note this is happening with the mutex lock still held.
*   The sending thread wakes up on the semaphore, checks for timeout,
*   and unlocks the mutex, allowing the next thread to send. 
*
********************************************************************************/
#include <sxm_build.h>

#if (!SXM_USE_GEN8)

#define DEBUG_VAR sxm_sxi_debug_level
#define DEBUG_TAG "sxi"

/*==========================> INCLUDE FILES <==================================*/

#include <fcntl.h>
#include <stdarg.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_noname_internal.h>
#include "sxm_sxi.h"
#include "sxm_sxi_internal.h"
#include "sxm_link.h"

#if SXM_USE_PIX
#include <pix/sxm_pix_internal.h>
#endif
#if SXM_USE_WBMD
#include <wbmd/sxm_wbmd_internal.h>
#endif

#include <audio/sxm_hla_audio_incl.h>
#include <util/sxm_msg_queue_incl.h>

/*==========================> DEFINITION <====================================*/

/** SXI service thread message queue size */
#define SXI_MSG_QUEUE_SIZE  (64)
/** SXi thread associated queue name */
#define SXI_QUEUE_NAME      "sxi_queue"
/** SXi working thread name */
#define SXI_THREAD_NAME     "sxi_thread"
/** Dedicated SXi thread stop message */
#define SXI_STOP_MSG_TYPE 0xFFFF

/** \name SXI commands
 * the host sends SXI command to the SXM module
 * @{
 */
#define SXI_CFG                 SXI_MODULE_CFG_CMD,         "bbbbbbbbbbbbb"
#define SXI_PWRMODE             SXI_PWR_MODE_CMD,           "bb"
#define SXI_TIME                SXI_TIME_CFG_CMD,           "bbb"
#define SXI_SMON                SXI_STATUS_MON_CMD,         "bbb:B"
#define SXI_FMON                SXI_FEATURE_MON_CMD,        "bbb:B"
#define SXI_EXTMON              SXI_EXT_METADATA_MON_CMD,   "bbbb:S"
#define SXI_PING                SXI_PING_CMD,               "b"
#define SXI_IPDEVAUTH           SXI_IP_DEVICE_AUTH_CMD,     "bB"
#define SXI_AUTHSTATE           SXI_AUTH_STATE_CMD,         "b"
#define SXI_MUTE                SXI_AUDIO_MUTE_CMD,         "bb"
#define SXI_VOLUME              SXI_AUDIO_VOL_CMD,          "bb"
#define SXI_TONE                SXI_AUDIO_TONAL_CMD,        "bbb"
#define SXI_EQ                  SXI_AUDIO_EQ_CMD,           "bB"
#define SXI_TONEGEN             SXI_TONE_GEN_CMD,           "bbbb"
#define SXI_CHBROWSE            SXI_CHAN_BROWSE_CMD,        "bbhbb"
#define SXI_USERCAT             SXI_USER_CAT_CFG_CMD,       "bbsI"
#define SXI_TUNE                SXI_CHAN_SELECT_CMD,        "bbhbbb"
#define SXI_CHATTR              SXI_CHAN_ATTRIB_CFG_CMD,    "bbI"
#define SXI_CHSELECT            SXI_CHAN_SELECT_CFG_CMD,    "bbbbhh"
#define SXI_CHATTRLIST          SXI_CHAN_ATTRIB_LIST_CMD,   "bbh:S"
#define SXI_SEEK_B              SXI_SEEK_MON_CMD,           "bbbhb:bBb:Sb"
#define SXI_SEEK_S              SXI_SEEK_MON_CMD,           "bbbhb:bSb:Sb"
#define SXI_SEEK_I              SXI_SEEK_MON_CMD,           "bbbhb:bIb:Sb"
#define SXI_IRPLAY              SXI_IR_PLAYBACK_CONTROL_CMD,"bbhh"
#define SXI_BULLETIN_MON        SXI_BULLETIN_MON_CMD,       "bbb:S"
#define SXI_AUDIO_PLAYBACK      SXI_PLAYBACK_AUD_PACKET_CMD,"bibbbh:B"
#define SXI_DMON                SXI_DATA_SERVICE_MON_CMD,   "bbh"
#define SXI_DFILTER             SXI_DATA_SERVICE_FILTER_CMD,"bbhb:S"
#define SXI_FW_UP_PROG          SXI_FWU_PROG_CMD,           "b"
#define SXI_FW_UP_CFG           SXI_FWU_CFG_CMD,            "bii"
#define SXI_FW_UP_PKT           SXI_FWU_PACKET_CMD,         "bhB"
#define SXI_ENG_ACTIVATE        SXI_FA_CMD,                 "bbhs"
#define SXI_PKG                 SXI_FA_PKG_CMD,             "bbb"
#define SXI_ENG_RESET           SXI_MODULE_RESET_CMD,       "bb"
#define SXI_ENG_WRITE_B         SXI_MEM_WRITE_CMD,          "bbih:bB"
#define SXI_ENG_WRITE_S         SXI_MEM_WRITE_CMD,          "bbih:bS"
#define SXI_ENG_WRITE_I         SXI_MEM_WRITE_CMD,          "bbih:bI"
#define SXI_ENG_MONITOR         SXI_MEM_MON_SETUP_CMD,      "bbbihbh"
#define SXI_ENG_UNMONITOR       SXI_DELETE_MEM_MON_CMD,     "bb"
#define SXI_ENG_TUNNEL          SXI_TUNNEL_RESP_CMD,        "bh:B"
#define SXI_ENG_DEBUG           SXI_DEBUG_ENABLE_CMD,       "bbbb"
/** @} */

/** SXI Indication Message Handlers */
typedef struct {
    /**  Indication code */
    int opcode;
    /** Indication handler */
    void (*h)(byte *, int);
    /** Confirmation sender with corresponding code */
    SXMResultCode (*cfm)(ushort op, byte tid, byte *, int);
} IndHandler;

/*==========================> STATIC PARAMETERS <==============================*/

/******************************/
/*  X65 RADIO DRIVER HANDLER  */
/******************************/
static unsigned int radio = 0U;

/******************************/
/*  SXI THREAD CONTROL        */
/******************************/
/* used to report the state of the SXI thread to 
the higher layer. Is it running or stopped ?  */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/* semaphore to inform higher thread when SXI
transaction is completed. A transaction is completed when
Host sends SXI Command and SXM Module replies back with 
SXI Response */
static SXMSem_t semvar;

/** used to enforce assembling and transmitting only 
 * one SXI command at a time from a higher thread
 */
static SXMMutex_t mutex = SXM_PAL_MUTEX_INITIALIZER;

/** since a higher thread can transmit SXI commands and 
 * SXI thread can transmit SXI confirmation, this mutex enforces
 * one SXI transmission at one time
 */
static SXMMutex_t write_mutex = SXM_PAL_MUTEX_INITIALIZER;

/** SXI thread pid */
static SXMThread_t pid;

/** Thread attributes */
static const SXMThreadAttrs_t gThreadAttrs = { SXI_THREAD_NAME, 0U, 0U};

/** SXI queue */
static MSG_QUEUE_STRUCT mq;
/** Queue associated mutex */
static SXMMutex_t qmutex = SXM_PAL_MUTEX_INITIALIZER;

#if SXM_USE_WBMD
static BOOL MRefDisabled = FALSE;
#endif

/******************************/
/*  SXI MESSAGE PARAMETERS    */
/******************************/
/* transaction ID of the current transmitted SXI command */
static int tid = 0;

/* the expected transaction ID from SXM Module in the 
SXI response message */
static byte etid = 0;

/* the SXI response message opcode which the SXM Module is expected 
to transmit back to the Host to acknowledge the previously 
transmitted SXI command from the host */
static ushort expected_response = 0;
static ushort expected_indication = 0;

/* The time the SXI command was transmitted to the SXM Module. If is no
acknowledgment from SXM Module within (current time - etimer) interval,
then a timeout error condition is declared */
static SXMTimeSpec etimer;

/* Keeps current executed command timeout in milliseconds */
static uint stimeout = 0;

/** Keeps current sxi message reading timeout in milliseconds */
static uint squeuetimeout = 0;

/* Keeps current executed indication timeout in milliseconds */
static uint sindtimeout = 0;

/*  timeout status to indicate the SXM Module did not reply  back or  
did not acknowledged receiving the previously transmitted SXM Command */
static uint timeout = 0U;

/* parameters used in assembling the SXI command from the higher layer */
static int vector_size = 0;
static int update_packet_size = 0;

/* If the SXM does not transmit a SXI response to the previously transmitted
command, then SXI layer will retry transmitting the command */
static uint sxi_cmd_retry = 0U;

/* determine the whether the SXM Module is powered up or powered down */
static int sxm_module_requested_pwr_status = SXI_PWR_MODE_DOWN;
static int sxm_module_pwr_status = SXI_PWR_MODE_DOWN;

/** Keeps current communication statistics */
static SXMSXiStats sxiStat = { 0U, 0U, 0U, 0U, 0U, 0U, 0U, 0U, 0U, 0U };

/******************************/
/*  SXI MESSAGE BUFFERS       */
/******************************/
/* The buffer used to assembly SXI commands. The 
SXI commands assembling and transmission to the SXM Module
are requested by a higher level thread. */
static int locked_command_size = 0;
static byte locked_command[SXI_CMD_BUFFER_SIZE];

/* the buffer used to assembly SXM commands which requires no 
response frm the SXM Module. For example, PlaybackAudioPacket 
does not require a SXI response from the module */
static byte noresp_command[SXI_CMD_BUFFER_SIZE];

/* The buffer used by the SXI thread to basically 
transmit SXI confirmation messages to the SXM Module */
static byte transmit[SXI_CMD_BUFFER_SIZE];

/* Defines default reading timeout */
#define SXM_COMMAND_READ_TIMEOUT_DEFAULT (200U)

/* Defines number of retries for the commands */
#define SXI_COMMAND_RETRY_COUNT (3U)

/* Adjusts timeout */
#define SXI_ADJUST_TIMEOUT(_v) (((_v) * 125U) / 100U)

/******************************/
/*  CALLBACK FUNCTION         */
/******************************/
/* a function pointer passed into the SXI thread by a higher level 
thread. The SXI thread uses the function pointer to report back 
status or error conditions to the higher thread */
static void (*sxi_callback)(int, int);

/* defines DSI callback */
typedef void (*SXMSxiDsiCallback)(int type, int dsi, void *arg);
/* defines DSI callback structure */
typedef struct {
    SXMSxiDsiCallback cb; //!< Callback
    void *arg; //!< Callback argument
} SXMSxiDsiCallbackStruct;
/* protection for the list of callbacks */
static SXMMutex_t dsi_callback_mutex = SXM_PAL_MUTEX_INITIALIZER;
/* Keeps the max DSI which has been registered prior the SXi start */
static int dsi_callback_max = 0;
/* callback function to process the SXI Data Service Status Indication 
message from the SXM module for a given DSI */
static SXMSxiDsiCallbackStruct dsi_callback[SXI_SP_MAX_DSI_CNT];

/******************************/
/*  CHANNEL CONFIG SELECT     */
/******************************/
static ChanSelectCfg chan_select_cfg = {
0,                                              /* Feature Control - (deprecated) */
SXI_ADV_IR_PLAY_AT_LIVE,                        /* Playpoint - (where track begins when playing) */ 
PLAY_SEC_DEFAULT,                               /* PlaySeconds - (number of seconds to scan) */
(SXI_SMT_FAV_INCLUDE | SXI_INC_LIST_INCLUDE),   /* ChannelScanInclude - (group of channel to include in scan) */
SXI_EXC_LIST_EXCLUDE};                          /* ChannelScanExclude - (group of channel to exclude from scan) */

/******************************/
/*  SMART FAVORITE LIST       */
/******************************/
static SmartFavList smart_fav_list = {
0};                                             /* No smart favorite - sidcount is zero */

/******************************/
/*  AUDIO MUTE CONFIGURATION  */
/******************************/
static int mute_status = {
SXI_MUTE_AUDIO};                                 /* default state is audio unmute */


/******************************/
/*  SXI THREAD DEBUG LEVEL    */
/******************************/
/** SXI thread debugging level */
uint sxm_sxi_debug_level = 0U;

/** The type capable to keep any kind of parsed indication data */
typedef union {
    SXMScanItems          scanitems;
    SXMDisplay            display;
    AudioTune             audtune;
    ChanInfoInd           chaninfo;
    MetadataInd           metadata;
    LAMetadataInd         la;
    IRPlaybackInfoInd     irpbinfo;
    IRPlaybackMetadataInd irpbmeta;
    IRRecordInfoInd       irrecinfo;
    IRRecordMetadataInd   irrecmeta;
    BulletinStatusInd     bulletin;
    FlashInd              flash;
    AudioRequestInd       audreq;
    SXMSeek               seek;
} AllParsedIndType;

/** Since all indications are parsed in context of sxi thread, they are parsed
 * one by one. In order to reduce stack usage, this variable is used to
 * temporary keep the parsed indication data
 */
static AllParsedIndType parsed;

/***************************************************************************//**
* This function builds the SXI command and transmit it to the SXM Module via
* the HAL.
* 
* The format string is the sequence of the following symbols:
* |  Symbol    | Descriptions                                |
* |:----------:|---------------------------------------------|
* |    \0      | end of the format                           |
* |     b      | byte data type (8 bits)                     |
* |     h      | short integer data type (16 bits)           |
* |     i      | integer data type (32 bits)                 |
* |     s      | nil-terminated string                       |
* |     0      | reserved (set to field to 0) (8 bits)       |
* |     :      | array with size equal to the value before it|
* |     B      | byte array data type (8 bits)               |
* |     S      | short integer array data type (32 bits)     |
* |     I      | integer array data type (32 bits)           |
*
* \param[in] b buffer where to build the SXI message.
* \param[in] op opcode of the SXI message.
* \param[in] fmt format of the SXI message. Format could be bytes, short integer,...,etc.
* \param[in] ap a variable list of the SXI parameters
*
* \return the size of the built SXI message.
*******************************************************************************/
static int sxi_build_command(byte *b, ushort op, const char *fmt, va_list ap) {

    int j = 0, k;
    
    /* add the SXI message opcode to SXI message build buffer */
    b[j++] = (byte)(op >> 8U);
    b[j++] = (byte)(op & 0xFF);

    /* using the format, build the SXI message. */ 
    for (; *fmt != '\0'; ++fmt) 

        switch (*fmt) {
            /************************/
            /* FORMAT: 0            */
            /************************/
            /* FORMAT: 0 - Is the format to add zero (aka reserved field)
            to the SXI message build buffer ? */
            case '0': {
                b[j++] = 0;
                break;
            }


            /************************/
            /* FORMAT: BYTE         */
            /************************/
            /* FORMAT: BYTE - Is the format  to add a byte (8 bits)
            to the SXI message build buffer ? */
            case 'b': {
                /* get the byte and add it to the build buffer */
                const byte bv = (byte)va_arg((ap), int);
                b[j++] = bv;

                /* Is the byte the size of the next format ? */
                /* For example,  the next format could be an array of characters */
                if (fmt[1] == ':') {
                    /* next format is collection or array data type and the current byte is the size */
                    vector_size = bv;
                    ++fmt;
                }
                break;
            }


            /*************************/
            /* FORMAT: SHORT INTEGER */
            /*************************/
            /* FORMAT: SHORT INTEGER - Is the format to add a short integer (16 bits) 
            to the  SXI message build buffer ? */
            case 'h': {
                /* get the short integer and add it to the build buffer */
                const int hv = va_arg((ap), int);
                b[j++] = (byte)((hv >> 8U) & 0xFF);
                b[j++] = (byte)(hv & 0xFF);

                /* Is the integer the size of the next format ? */
                if (fmt[1] == ':') {
                    /* next format is collection or array data type and
                     * the current short integer is the size */
                    vector_size = hv;
                    ++fmt;
                }
                break;
            }


            /************************/
            /* FORMAT: INTEGER      */
            /************************/
            /* FORMAT: INTEGER - Is the format to add an integer (32 bits) 
            to the  SXI message build buffer ? */
            case 'i': {
                const int iv = va_arg((ap), int);
                b[j++] = (byte)((iv >> 24U) & 0xFF);
                b[j++] = (byte)((iv >> 16U) & 0xFF);
                b[j++] = (byte)((iv >> 8U) & 0xFF);
                b[j++] = (byte)(iv & 0xFF);
                if (fmt[1] == ':') {
                    vector_size = iv;
                    ++fmt;
                }
                break;
           }


            /************************/
            /* FORMAT: STRING       */
            /************************/
            /* FORMAT: STRING - Is the format to add a string 
            to the SXI message build buffer ? */
            case 's': {
                /* get a pointer to the string and copy it to build buffer */
                const char *s = va_arg((ap), char *);
                const size_t len = strlen(s) + 1;
                memcpy(b + j, s, len);
                j += (int)len;
                break;
            }


            /************************/
            /* FORMAT: BYTE ARRAY   */
            /************************/
            /* FORMAT: BYTE ARRAY - Is the format to add  a byte array (8 bits data type) 
            to the SXI message build buffer ? */
            case 'B': {
                /* get a pointer to the start of the byte array and copy it to build buffer */
                const byte *bv = va_arg((ap), byte *);
                memcpy(b + j, bv, (size_t)vector_size);
                j += vector_size;
                break;
            }


            /*************************/
            /* FORMAT: INTEGER ARRAY */
            /*************************/
            /* FORMAT: INTEGER ARRAY - Is the format to add an integer array (32 bits data type)
            to the SXI message build buffer ? */
            case 'I': {
                /* get a pointer to the start of the integer array and copy it to build buffer */
                uint *bv = va_arg((ap), uint *);

                for (k = 0; k < vector_size; k++) {
                    b[j++] = (byte)((bv[k] >> 24) & 0xFF);
                    b[j++] = (byte)((bv[k] >> 16) & 0xFF);
                    b[j++] = (byte)((bv[k] >> 8) & 0xFF);
                    b[j++] = (byte)(bv[k] & 0xFF);
                }
                break;
            }


            /*************************/
            /* FORMAT: SHORT INTEGER */
            /* ARRAY                 */
            /*************************/
            /* FORMAT SHORT INTEGER ARRAY - Is the format to add a short integer array (16 bits data type)
            to the SXI message build buffer ? */
            case 'S': {
                /* get a pointer to the start of the short integer array and copy it to build buffer */
                ushort *bv = va_arg((ap), ushort *);

                for (k = 0; k < vector_size; k++) {
                    b[j++] = (byte)(bv[k] >> 8U);
                    b[j++] = (byte)(bv[k] & 0xFF);
                }
                break;
            }
    }
    
    /* return the size of the SXI message */
    return j;
}

/***************************************************************************//**
* This function transmit the SXI command in the buffer. No locks inside.
*
* \param[in] dev SXi device in write mode
* \param[in] b buffer where the SXI command to transmit is stored
* \param[in] pl size of the SXI command to transmit.
*
* \retval SXM_E_OK for successful communication with the Module
* \retval SXM_E_PIPE for failure in communication with the Module
*******************************************************************************/
static SXMResultCode sxi_send_command_unlocked(int dev, const byte *b, int pl) {
    SXMResultCode rc;

    DEBUG_PKT("Send %04x, tid %u", x2(b, 0), b[2]);
    DUMPB_PKT(b, (uint)pl);

    /* Is the SXI layer communication with the X65 Radio Driver open ? */
    if (dev != -1) {
        /* YES communication with X65 Radio Driver open, lets transmit the SXI command */
        rc = sxm_link_write((uint)dev, b, (uint)pl);
        if (rc != SXM_E_OK) {
            ERROR_PKT("Failed to write %d byte(s), rc = %d", pl, rc);
            rc = SXM_E_PIPE;
        }
    }
    else {
        /* NO - communication with X65 Radio Driver is not open */
        ERROR_PKT("Sending on unopened file");
        rc = SXM_E_PIPE;
    }

    return rc;
}

/***************************************************************************//**
* This function transmit the SXI command in the buffer.
* For using from the places where sxi thread status is well known.
*
* \param[in] dev SXi device in write mode
* \param[in] b buffer where the SXI command to transmit is stored
* \param[in] pl size of the SXI command to transmit.
*
* \retval SXM_E_OK for successful communication with the Module
* \retval SXM_E_PIPE for failure in communication with the Module
*******************************************************************************/
static SXMResultCode sxi_send_command(int dev, const byte *b, int pl) {
    SXMResultCode rc;

    /* No other application is allowed to write to the buffer which SXI layer
       is transmitting the SXI command from buffer */
    LOCK(write_mutex);

    rc = sxi_send_command_unlocked(dev, b, pl);

    /* DONE with transmission of the SXI command in the buffer */
    UNLOCK(write_mutex);
    return rc;
}

/***************************************************************************//**
* This function transmit the SXI command in the buffer.
* Does the transmission if only sxi is running.
*
* \param[in] dev SXi device in write mode
* \param[in] b buffer where the SXI command to transmit is stored
* \param[in] pl size of the SXI command to transmit.
*
* \retval SXM_E_OK for successful communication with the Module
* \retval SXM_E_PIPE for failure in communication with the Module
* \retval SXM_E_STATE failure, sxi thread is not running
*******************************************************************************/
static SXMResultCode sxi_external_send_command(int dev, const byte *b, int pl) {
    SXMResultCode rc;

    /* No other application is allowed to write to the buffer which SXI layer
       is transmitting the SXI command from buffer */
    LOCK(write_mutex);

    if (status.service == SXM_E_OK)
    {
        rc = sxi_send_command_unlocked(dev, b, pl);
    }
    else
    {
        rc = SXM_E_STATE;
    }

    /* DONE with transmission of the SXI command in the buffer */
    UNLOCK(write_mutex);
    return rc;
}

/***************************************************************************//**
* This function builds the SXI command and transmit it to the SXM Module via
* the HAL.
*
* \param[in] op opcode of the SXI command.
* \param[in] fmt format of the SXI command.
* \param[in] ... variable list of the SXI command parameters.
*
* \retval SXM_E_OK for successful communication with the Module
* \retval SXM_E_PIPE for failure in communication with the Module
*******************************************************************************/
static SXMResultCode sxi_command(ushort op, const char *fmt, ...) {

    va_list ap;
    int pl;

    va_start(ap, fmt);
    pl = sxi_build_command(transmit, op, fmt, ap);
    va_end(ap);

    return sxi_send_command(SXI_CONTROL_PAYLOAD_TYPE, transmit, pl);
}

/***************************************************************************//**
* This function initializes the variable list and builds the SXI command 
* with the passed in format. The SXI command is build in the locked_command 
* buffer. 
*
* \param[in] op opcode of the SXI command.
* \param[in] fmt format of the SXI command.
* \param[in] ... variable list of the SXI command parameters.
*
* \return size of the SXI command.
*******************************************************************************/
    
static int sxi_prepare(ushort op, const char *fmt, ...) {

    va_list ap;
    int pl;

    /* initialize the variable list */
    va_start(ap, fmt);

    /* build the SXI command and get the size of the SXI command */ 
    pl = sxi_build_command(locked_command, op, fmt, ap);

    /* done with the variable list */
    va_end(ap);

    return pl;
}

/***************************************************************************//**
* Initialization for the transmission of the SXI command by loading the 
* expected SXI response from SXM Module to the  SXI command transmission.
* In the SXI protocol, every command from host receives a response 
* from the SXM Module 
*
* \param[in] sxi_response_opcode expected SXI response from SXM Module to 
*                                soon to tx SXI command.
* \param[in] sxi_response_timeout response timeout in milliseconds
*******************************************************************************/

static void sxi_external_init(ushort sxi_response_opcode, uint sxi_response_timeout) {

    /* Lock mutex to complete SXI message sequence of 
    SXI command (from host)/SXI response (from SXM Module) */
    LOCK(mutex);

    /* save the expected SXI response from SXM Module to soon to be transmitted 
    SXI command */
    expected_response = sxi_response_opcode;
    expected_indication = 0;

    /* initialize timeout status to FALSE */
    timeout = 0;

    /* Initialize the response timeouts */
    stimeout = sxi_response_timeout;
    squeuetimeout = stimeout;

    /* Indication timeout is not needed any longer */
    sindtimeout = 0;

    /* initialize the expected timer to the current timer. 
    (aka this timer are counters that measures interval of X period time) */
    sxm_clock_gettime(SXM_PAL_CLOCK_MONO, &etimer);

    /* initialize the SXI command retransmission counter. If the SDAR Module
    does not response to a SXI command, then SXI layer will retry the 
    transmission */
    sxi_cmd_retry = 0U;

    return;
}

/***************************************************************************//**
* Transmit the SXI command in the locked_command buffer and wait for 
* a SXI response from the SXM Module that indicates successful reception of the 
* SXI command.
*
* \param[in] pl  length of the SXI command to transmit
*
* \retval SXM_E_OK for successful transmission of the SXI message.
* \retval SXM_E_TIMEOUT for failure in receiving a reply from SXM Module
* \retval SXM_E_PIPE for failure in communication with the module.
*******************************************************************************/

static SXMResultCode sxi_external_execNR(int pl) {
    SXMResultCode rc;

    /* Is the SXI layer communication with the X65 Radio Driver open ? */
    if  (radio == 0) {
        /* NO - communication with the X65 Radio Driver NOT open */
        return SXM_E_PIPE;
    }

    /* get the transaction identifier of the current SXI command to transmit */
    etid = locked_command[SXI_TRANSACTION_ID_OFFSET];

    /* Just in case retransmission of the SXI command is needed, lets save the size
    of the SXI command */
    locked_command_size = pl;

    /* lets send or transmit the SXI command stored in the locked_command buffer */
    /* Was the transmission SUCCESSFUL ? */
    rc = sxi_external_send_command(SXI_CONTROL_PAYLOAD_TYPE, locked_command, locked_command_size);
    if (rc == SXM_E_OK) {
        /* YES SXI command was transmitted, lets wait for SXI response from SXM Module */
        /* Calculate semaphore timeout based on number of attempts to send the command
         * and response wait timeout taking into account that the command is sent
         * at least one time */
        uint timeout_msec;

        /* Count the command */
        ++sxiStat.cmd_count;

        if (sxi_cmd_retry > SXI_COMMAND_RETRY_COUNT){
            timeout_msec = 0U;
        }
        else {
            /* The time shall be at least one second */
            timeout_msec = SXI_ADJUST_TIMEOUT(stimeout * (1U + SXI_COMMAND_RETRY_COUNT - sxi_cmd_retry));
            if (timeout_msec < SXM_MILLISEC_PER_SEC) {
                timeout_msec = SXM_MILLISEC_PER_SEC;
            }

            /* Increase the timeout if indication is also expected */
            if (0 != expected_indication) {
                timeout_msec += SXI_ADJUST_TIMEOUT(sindtimeout);
            }
        }

        DEBUG_PKT("Wait semvar %04x during %u msec(s)",
                  x2(locked_command, 0), timeout_msec);

        /* wait for SXI indication from SXM Module */
        /* check if got out because of timeout */
        if (sxm_sem_timedwait(&semvar, timeout_msec) == SXM_EPAL_TIMEOUT) {
            timeout = 1U;
        } 
        /* Was the SXI response received or a timeout occurred while waiting for the 
        SXI response from SXM Module ? */
        rc = (timeout != 0U) ? SXM_E_TIMEOUT : SXM_E_OK;
    }
    else {
        /* Count the command */
        ++sxiStat.cmd_error_count;
    }

    return rc;
}

/***************************************************************************//**
* Transmit the SXI command,wait for response, and unlocked mutex to 
* to let other thread access to the SXI interface 
*
* \param[in] pl  length of the SXI command to transmit
*
* \retval SXM_E_OK for successful transmission of the SXI message.
* \retval SXM_E_TIMEOUT for failure in receiving a reply from SXM Module
* \retval SXM_E_PIPE for failure in communication with the module.
*******************************************************************************/

static SXMResultCode sxi_external_exec(int pl) {

    /* transmit the SXI command and wait for a SXI response from the SXM Module */
    SXMResultCode rc;
    rc = sxi_external_execNR(pl);

    /* let other thread use the SXI interface */
    UNLOCK(mutex);

    return rc;
}

/***************************************************************************//**
* Transmit the SXI command,wait for SXI response, wait for SXI indication, 
* and unlocked mutex to let other thread access to the SXI interface.
*
* \param[in] pl  length of the SXI command to transmit
* \param[in] sxi_indication_opcode indication code to be waited for
*
* \retval SXM_E_OK for successful transmission of the SXI message.
* \retval SXM_E_TIMEOUT for failure in receiving a reply from SXM Module
* \retval SXM_E_PIPE for failure in communication with the module.
*******************************************************************************/

static SXMResultCode sxi_external_execW(int pl, ushort sxi_indication_opcode) {
    
    SXMResultCode rc;

    /* store the expected indication code */
    expected_indication = sxi_indication_opcode;

    /* transmit the SXI command and wait for a SXI response from the SXM Module */
    rc = sxi_external_execNR(pl);

    /* let other thread use the SXI interface */
    UNLOCK(mutex);
    
    return rc;
}

/***************************************************************************//**
* Transmit the SXI command and do not wait for response.
*
* \param[in] op message op code
* \param[in] fmt message parameters format
* \param[in] ... parameters in accordance whit the format \p fmt
*
* \retval SXM_E_OK for successful transmission of the SXI message.
* \retval SXM_E_PIPE for failure in communication with module.
*******************************************************************************/

static SXMResultCode sxi_external_execNoResp(ushort op, char *fmt, ...) {
    SXMResultCode rc;
    va_list ap;
    int j;

    va_start(ap, fmt);
    j = sxi_build_command(noresp_command, op, fmt, ap);
    va_end(ap);

    rc = sxi_external_send_command(SXI_AUDIO_MSG_PAYLOAD_TYPE, noresp_command, j);

    /* count the command send */
    if (rc == SXM_E_OK) {
        ++sxiStat.cmd_count;
    }
    else {
        ++sxiStat.cmd_error_count;
    }
    return rc;
}

/***************************************************************************//**
* Confirmation handler which sends no confirmation to the host. It's applicable
* for indications which are not required confirmations in accordance with the
* SXi protocol specification
*
* \param[in] opcode expected confirmation code
* \param[in] atid corresponding transaction id
* \param[in] b The buffer where the SXI indication message is stored.
* \param[in] pl The size of the SXI indication message.
* \retval SXM_E_INVAL This callback is designed to issue no confirmations
*******************************************************************************/

static SXMResultCode sxi_voidcfm(ushort opcode, byte atid, byte *b, int pl)
{
    UNUSED_VAR(opcode);
    UNUSED_VAR(atid);
    UNUSED_VAR(b);
    UNUSED_VAR(pl);

    DEBUG_PKT("(opcode=%04X, atid=%u, b=%p, pl=%d)", (uint)opcode, (uint)atid, b, pl);

    return SXM_E_INVAL;
}

/*******************************************************************************
*
* Function    : sxi_configured
*
* Description : This function processes the SXI Module Configuration Indication 
*               message received from the SXM Module. 
*
*
* Parameters  :  b -     The buffer where the SXI indication message is stored.
*               nc -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_configured(byte *b, int pl) {       //SXI_MODULE_CFG_IND
    
    sxm_sxi_update_radio(b, pl);

    /* Notified the higher layer reception of the SXI indication message */
    (*sxi_callback)(SXM_SXI_CALLBACK_RADIO, b[SXI_IND_STATUS_CODE_OFFSET]);

    return;
}

/***************************************************************************//**
* Confirmation for Power Mode indication where the additional argument shall
* be provided.
*
* \param[in] opcode expected confirmation code
* \param[in] atid corresponding transaction id
* \param[in] b The buffer where the SXI indication message is stored.
* \param[in] pl The size of the SXI indication message.
* \retval SXM_E_OK Confirmation has been sent
* \retval SXM_E_PIPE Communication errors
* \retval SXM_E_INVAL Confirmation has not been sent since was considered invalid
*******************************************************************************/

static SXMResultCode sxi_powercfm(ushort opcode, byte atid, byte *b, int pl)
{
    SXMResultCode rc;

    UNUSED_VAR(pl);

    DEBUG_PKT("(opcode=%04X, atid=%u, b=%p, pl=%d)", (uint)opcode, (uint)atid, b, pl);

    /* Is the power mode indication valid ? */
    if ((b[SXI_IND_STATUS_CODE_OFFSET] == IC_NOMINAL) ||
         (b[SXI_IND_STATUS_CODE_OFFSET] == IC_FAIL))
    {
        /* Host confirms the reception of the SXI indication message */
        rc = sxi_command(opcode, "b", atid);
    }
    else {
        rc = SXM_E_INVAL;
    }
    return rc;
}

/*******************************************************************************
*
* Function    :  sxi_power
*
* Description : The Module sends the Power Mode Indication after the Module 
*               completes the transition to the PowerMode requested in the PwrModeCmd.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_power(byte *b, int pl) {            //SXI_PWR_MODE_IND

    /* Is the power mode indication valid ? */
    if((b[SXI_IND_STATUS_CODE_OFFSET] == IC_NOMINAL) ||
        (b[SXI_IND_STATUS_CODE_OFFSET] == IC_FAIL))
    {

        /* Did the application requested the SXM to power down or enter low power mode ? */
        if((sxm_module_requested_pwr_status == SXI_PWR_MODE_DOWN) || 
            (sxm_module_requested_pwr_status == SXI_PWR_FACTORY_DEFAULT))
        {
            /* YES - a power down was requested */
            sxm_sxi_update_power_mode(b, pl);

            /* SXM module is powered down */
            sxm_module_pwr_status = SXI_PWR_MODE_DOWN;
        }

        /* Notified the higher layer reception of the SXI indication message */
        (*sxi_callback)(SXM_SXI_CALLBACK_POWER, b[SXI_IND_STATUS_CODE_OFFSET]);
    }
    return;
}

/*******************************************************************************
*
* Function    : sxi_subscribed
*
* Description : The Module sends the Subscription Status Indication to report the
*               overall Module subscription status. The SubStatusInd is used to report
*              Module Subscription State which are:
*                       Module Not Subscribed 
*                       Module Subscribed 
*                       Module Suspended
*                       Module Suspend Alert
*                       Module Radio ID
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_subscribed(byte *b, int pl) {       //SXI_SUB_STATUS_IND
#if (SXM_USE_WBMD)
    int rc;
#endif

    /* Is SXM Module subscribed ? */
    if((b[SXI_IND_STATUS_CODE_OFFSET] == IC_NOMINAL) && 
        ((b[SXI_SUB_STATUS_OFFSET] == SXI_SUBSCRIBED) || 
          b[SXI_SUB_STATUS_OFFSET] == SXI_SUSPEND_ALERT))
    {
        status.substate = SXM_SUBS_FULL;
    }
    else
    {
        status.substate = SXM_SUBS_NONE;
    }

    sxm_sxi_update_subscription(b, pl);

#if (SXM_USE_WBMD)
    rc = sxm_wbmd_send_message(NULL, 0, WBMD_SUBS_UPDATED);
    if (rc != SXM_E_OK)
    {
        DEBUG_PKT("Couldn't send the message to WBMD, rc = %d", rc);
    }
#endif

    /* Notified the higher layer reception of the SXI indication message */
    (*sxi_callback)(SXM_SXI_CALLBACK_SUBS, b[SXI_SUB_STATUS_OFFSET]);

    return;
}

/*******************************************************************************
*
* Function    :  sxi_ip_device_auth
*
* Description : The Module sends the IP Device Authentication Indication as a
*               result of receiving a IP Device Authentication Command containing
*               a Challenge Request parameter.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_ip_device_auth(byte *b, int pl) {       //SXI_IP_DEVICE_AUTH_IND
    if (b[SXI_IND_STATUS_CODE_OFFSET] == IC_NOMINAL) {
        if (sxm_sxi_update_ip_device_auth(b, pl) == TRUE) {
            /* Notified the higher layer reception of the SXI indication message */
            (*sxi_callback)(SXM_SXI_CALLBACK_IPDEVAUTH, 0);
        }
    }
    return;
}

/*******************************************************************************
*
* Function    :  sxi_auth_state
*
* Description : The Module sends the Authorization State Indication as a result
*               of receiving a Authorization State Command requesting the current
*               authorization state or when an authorization state change is detected.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_auth_state(byte *b, int pl) {       //SXI_AUTH_STATE_IND
    if (b[SXI_IND_STATUS_CODE_OFFSET] == IC_NOMINAL) {
        if (sxm_sxi_update_auth_state(b, pl) == TRUE) {
            /* Notified the higher layer reception of the SXI indication message */
            (*sxi_callback)(SXM_SXI_CALLBACK_AUTHSTATE, 0);
        }
    }
    return;
}

/*******************************************************************************
*
* Function    : sxi_time
*
* Description : The Module sends the Time Indication to provide the current 
*               SiriusXM network date and time to the Host.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_time(byte *b, int pl) {             //SXI_TIME_IND
    sxm_sxi_update_time(b, pl);
    
    /* Notified the higher layer reception of the SXI indication message */
    (*sxi_callback)(SXM_SXI_CALLBACK_TIME, 0);

    return;
}

/*******************************************************************************
*
* Function    : sxi_eventind
*
* Description : The Module sends the Event Indication to notify the Host of 
*               a status or error event that has occurred. The Host should take the
*               appropriate action based on the event type and the Event Code.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_eventind(byte *b, int pl) {         //SXI_EVENT_IND
    sxm_sxi_update_event(b, pl);

    /* Notified the higher layer reception of the SXI indication message */
    if  (b[SXI_IND_STATUS_CODE_OFFSET] == 0)
        (*sxi_callback)(SXM_SXI_CALLBACK_EVENT, b[SXI_IND_STATUS_CODE_OFFSET]);
    else if (b[SXI_IND_STATUS_CODE_OFFSET] == 1)
        (*sxi_callback)(SXM_SXI_CALLBACK_ERROR, SXM_E_RESET);
    return;
}

/***************************************************************************//**
* Confirmation for Status indication where the additional argument shall
* be provided.
*
* \param[in] opcode expected confirmation code
* \param[in] atid corresponding transaction id
* \param[in] b The buffer where the SXI indication message is stored.
* \param[in] pl The size of the SXI indication message. 
* \retval SXM_E_OK Confirmation has been sent
* \retval SXM_E_PIPE Communication errors
*******************************************************************************/

static SXMResultCode sxi_smoncfm(ushort opcode, byte atid, byte *b, int pl)
{
    SXMResultCode rc;

    UNUSED_VAR(pl);

    DEBUG_PKT("(opcode=%04X, atid=%u, b=%p, pl=%d)", (uint)opcode, (uint)atid, b, pl);

    /* Host confirms the reception of the SXI indication message */
    rc = sxi_command(opcode, "bb", atid, b[4]);

    return rc;
}

/*******************************************************************************
*
* Function    : sxi_smonind
*
* Description : The Module sends the Status Indication to provide the current value \
*               of the monitored Status Item.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_smonind(byte *b, int pl) {          //SXI_STATUS_IND
    
    if (b[SXI_IND_PAYLOAD_OFFSET] == SXI_MONITOR_SCAN_AVAILABLE_ITEMS) {
        if (SXM_E_OK != sxm_sxi_parse_scan_available_items(b, pl, &parsed.scanitems))
            return;

        HLA_SEND(HLA_SCAN_ITEMS_IND, parsed.scanitems);
        sxm_sxi_update_scan_available_items_from(&parsed.scanitems);
    } else {
        sxm_sxi_update_smon(b, pl);
    }

    /* Notified the higher layer reception of the SXI indication message */
    (*sxi_callback)(SXM_SXI_CALLBACK_SMON, b[SXI_IND_PAYLOAD_OFFSET]);
    return;
}

/*******************************************************************************
*
* Function    : sxi_display_advisory
*
* Description : The Module sends the Display Advisory Indication to 
*               notify the Host of a change required on the Host user display. 
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_display_advisory(byte *b, int pl) {     //SXI_DISP_ADVISORY_IND

    if (SXM_E_OK == sxm_sxi_parse_disp_advisory_ind(b, pl, &parsed.display)) {

        sxm_sxi_update_display_from(&parsed.display);

        HLA_SEND(HLA_DISP_ADVISORY_IND, parsed.display);

        /* Notified the higher layer reception of the SXI indication message */
        (*sxi_callback)(SXM_SXI_CALLBACK_DISPLAY, b[SXI_IND_STATUS_CODE_OFFSET]);
    }
    return;
}

/*******************************************************************************
*
* Function    : sxi_chbrowse_ind
*
* Description : The Module sends the Channel Browse Indication as a one time 
*               indication following the Channel Browse Command to report information
*               about the channel specified in the request.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_chbrowse_ind(byte *b, int pl) {         //SXI_CHAN_BROWSE_IND
    sxm_sxi_update_channel_browse(b, pl);

    /* Notified the higher layer reception of the SXI indication message */
    (*sxi_callback)(SXM_SXI_CALLBACK_BROWSE, x2(b, 6));

    return;
}

/***************************************************************************//**
* Confirmation for category info indication where the additional argument shall
* be provided.
*
* \param[in] opcode expected confirmation code
* \param[in] atid corresponding transaction id
* \param[in] b The buffer where the SXI indication message is stored.
* \param[in] pl The size of the SXI indication message.
* \retval SXM_E_OK Confirmation has been sent
* \retval SXM_E_PIPE Communication errors
*******************************************************************************/

static SXMResultCode sxi_catcfm(ushort opcode, byte atid, byte *b, int pl)
{
    SXMResultCode rc;
    UNUSED_VAR(pl);
    DEBUG_PKT("(opcode=%04X, atid=%u, b=%p, pl=%d)", (uint)opcode, (uint)atid, b, pl);

    /* Host confirms the reception of the SXI indication message */
    rc = sxi_command(opcode, "bb", atid, b[4]);

    return rc;
}

/*******************************************************************************
*
* Function    : sxi_catind
*
* Description : The Module sends the Category Information Indication to report
*               changes to any category; including network, user and AllChannels categories. 
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_catind(byte *b, int pl) {               //SXI_CAT_INFO_IND
    
    sxm_sxi_update_category(b, pl);

    /* Notified the higher layer reception of the SXI indication message */
    (*sxi_callback)(SXM_SXI_CALLBACK_CATEGORY, b[SXI_IND_PAYLOAD_OFFSET]);
}

/*******************************************************************************
*
* Function    : sxi_tune_ind
*
* Description : The Module sends the Channel Select Indication following the 
*               Channel Select Command to report information about the channel 
*               specified in the Channel Select Command. 
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_tune_ind(byte *b, int pl ){             //SXI_CHAN_SELECT_IND

    if (SXM_E_OK == sxm_sxi_parse_chan_select_ind(b, pl, &parsed.audtune)) {

        sxm_sxi_update_channel_tune_from(&parsed.audtune);

        HLA_SEND(HLA_CHAN_SELECT_IND, parsed.audtune);

        /* Notified the higher layer reception of the SXI indication message */
        (*sxi_callback)(SXM_SXI_CALLBACK_TUNE, x2(b, 6));
    }
    return;
}

/***************************************************************************//**
* Confirmation for Channel Info, Metadata, Channel Metadata and LA Metadata
* indications where the additional argument shall be provided.
*
* \param[in] opcode expected confirmation code
* \param[in] atid corresponding transaction id
* \param[in] b The buffer where the SXI indication message is stored.
* \param[in] pl The size of the SXI indication message.
* \retval SXM_E_OK Confirmation has been sent
* \retval SXM_E_PIPE Communication errors
*******************************************************************************/

static SXMResultCode sxi_chaninfocfm(ushort opcode, byte atid, byte *b, int pl)
{
    SXMResultCode rc;
    UNUSED_VAR(pl);
    DEBUG_PKT("(opcode=%04X, atid=%u, b=%p, pl=%d)", (uint)opcode, (uint)atid, b, pl);

    /* Host confirms the reception of the SXI indication message */
    rc = sxi_command(opcode, "bh", atid, x2(b, 6));

    return rc;
}
 
/*******************************************************************************
*
* Function    : sxi_channelind
*
* Description : The Module sends the Channel Information Indication to report 
*               changes regarding broadcast channels monitored with channel 
*               information monitors. 
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_channelind(byte *b, int pl) {           //SXI_CHAN_INFO_IND

    if (SXM_E_OK == sxm_sxi_parse_chan_info_ind(b, pl, &parsed.chaninfo)) {

        SXMSXiChannelAction action = sxm_sxi_update_channel_info_from(&parsed.chaninfo);

        HLA_SEND(HLA_CHAN_INFO_IND, parsed.chaninfo);

        /* Notified the higher layer reception of the SXI indication message */
        (*sxi_callback)(SXM_SXI_CALLBACK_CHANNEL, SXM_SXI_CHANNEL_PACK(action, (ushort)x2(b, 6)));
    }
    return;
}

/*******************************************************************************
*
* Function    : sxi_metaind
*
* Description : The Module sends the Metadata Indication to report information
*               about the current content (e.g., song, talk-show, sports, etc.) 
*               for the specified channel. 
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_metaind(byte *b, int pl) {              //SXI_META_DATA_IND
    if (SXM_E_OK == sxm_sxi_parse_metadata_ind(b, pl, &parsed.metadata)) {

        sxm_sxi_update_pad_from(&parsed.metadata);

        HLA_SEND_LEGACY(HLA_META_DATA_IND, parsed.metadata);

        /* Notified the higher layer reception of the SXI indication message */
        (*sxi_callback)(SXM_SXI_CALLBACK_PAD, x2(b, 6));
    }
    return;
}

/*******************************************************************************
*
* Function    : sxi_channel_metaind
*
* Description : The Module sends the Channel Metadata Indication to report 
*               Extended Metadata for a Channel.  Channel Metadata is enabled using
*               the ExtMetadataMonCmd.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_channel_metaind(byte *b, int pl) {      //SXI_CHAN_METADATA_IND
    const int rc = sxm_sxi_update_channel_meta(b, pl);
    if (rc == SXM_E_OK) {
        /* Notified the higher layer reception of the SXI indication message */
        (*sxi_callback)(SXM_SXI_CALLBACK_EXT_CHANNEL, x2(b, 6));
    } else {
        DEBUG_PKT("Invalid Channel Metadata Indication is received, rc = %d", rc);
    }
    return;
}

/*******************************************************************************
*
* Function    : sxi_gdata_metaind
*
* Description : The Module sends the Global Metadata Indication to report 
*               changes in Extended Global Metadata.  Global Metadata is 
*               enabled using the ExtMetadataMonCmd
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_gdata_metaind(byte *b, int pl) {            //SXI_GLOBAL_METADATA_IND
    sxm_sxi_update_global(b, pl);
    
    /* Notified the higher layer reception of the SXI indication message */
    (*sxi_callback)(SXM_SXI_CALLBACK_GLOBAL, 0);
    
    return;
}

/*******************************************************************************
*
* Function    : sxi_lmetaind
*
* Description : The Module sends the LA Metadata Indication to report Look 
*               Ahead Track Metadata for a future track to be played on a 
*               specified channel. Look Ahead Track Metadata is enabled using 
*               the ExtMetadataMonCmd.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_lmetaind(byte *b, int pl) {                 //SXI_LA_METADATA_IND
    
    if (SXM_E_OK == sxm_sxi_parse_la_metadata_ind(b, pl, &parsed.la)) {
        const int sid = x2(b, 6);

        sxm_sxi_update_la_pad_from(&parsed.la);

        /* Notified the higher layer reception of the SXI indication message */
        (*sxi_callback)(SXM_SXI_CALLBACK_LOOKAHEAD, sid);
    }

    return;
}

/*******************************************************************************
*
* Function    : sxi_seekind
*
* Description : The Module sends the Seek Indication to report information about a 
*               detected track metadata match as a result of a Seek Monitor previously 
*               established through the Seek Monitor Command.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_seekind(byte *b, int pl) {                  //SXI_SEEK_IND

    if (SXM_E_OK == sxm_sxi_parse_seek_ind(b, pl, &parsed.seek)) {

        HLA_SEND(HLA_SEEK_IND, parsed.seek);
    }
    return;
}

#if SXM_USE_WBMD
/***************************************************************************//**
* Confirmation for MRef indication where the additional argument shall be provided
*
* \param[in] opcode expected confirmation code
* \param[in] atid corresponding transaction id
* \param[in] b The buffer where the SXI indication message is stored.
* \param[in] pl The size of the SXI indication message. 
* \retval SXM_E_OK Confirmation has been sent
* \retval SXM_E_PIPE Communication errors
*******************************************************************************/

static SXMResultCode sxi_mrefcfm(ushort opcode, byte atid, byte *b, int pl)
{
    SXMResultCode rc;
    UNUSED_VAR(pl);
    DEBUG_PKT("(opcode=%04X, atid=%u, b=%p, pl=%d)", (uint)opcode, (uint)atid, b, pl);

    /* Host confirms the reception of the SXI indication message */
    rc = sxi_command(opcode, "bh", atid, x2(b, 5));

    return rc;
}

/*******************************************************************************
*
* Function    : sxi_mrefind
*
* Description : The Module sends the MRef Indication to report information about a 
*               detected Mref Trigger.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -    The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_mrefind(byte *b, int pl) {                  //SXI_MREF_IND
    /* At this point let's try to send the original message in any case */
    const int rc = sxm_wbmd_send_message(b, (UINT32)pl, WBMD_TRIGGER_MSG);
    if (rc != SXM_E_OK) {
        DEBUG_PKT("Couldn't send the message to WBMD, rc = %d", rc);
    }
    return;
}

/***************************************************************************//**
* Confirmation for LA MRef indication where the additional argument shall be provided
*
* \param[in] opcode expected confirmation code
* \param[in] atid corresponding transaction id
* \param[in] b The buffer where the SXI indication message is stored.
* \param[in] pl The size of the SXI indication message. 
* \retval SXM_E_OK Confirmation has been sent
* \retval SXM_E_PIPE Communication errors
*******************************************************************************/
static SXMResultCode sxi_lamrefcfm(ushort opcode, byte atid, byte *b, int pl)
{
    SXMResultCode rc;
    UNUSED_VAR(pl);
    DEBUG_PKT("(opcode=%04X, atid=%u, b=%p, pl=%d)", (uint)opcode, (uint)atid, b, pl);

    /* Host confirms the reception of the SXI indication message */
    rc = sxi_command(opcode, "bh", atid, x2(b, 4));

    return rc;
}

/*******************************************************************************
*
* Function    : sxi_lamrefind
*
* Description : The Module sends the Look Ahead MRef Indication to report 
*               information about a detected Look Ahead Mref Arm.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -    The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/
static void sxi_lamrefind(byte *b, int pl) {                  //SXI_LAMREF_IND
    const int rc = sxm_wbmd_send_message(b, (UINT32)pl, WBMD_ARM_MSG);
    if (rc != SXM_E_OK) {
        DEBUG_PKT("Couldn't to send message to WBMD, rc=%d", rc);
    }
    return;
}
#endif

/*******************************************************************************
*
* Function    : sxi_replay_ind
*
* Description : The Module sends the IR Playback Information Indication 
*               whenever there is a change to the Instant Replay playback 
*               audio stream. 
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -    The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_replay_ind(byte *b, int pl) {   // SXI_IR_PLAYBACK_INFO_IND

    if (SXM_E_OK == sxm_sxi_parse_ir_playback_info_ind(b, pl, &parsed.irpbinfo)) {

        sxm_sxi_update_replay_from(&parsed.irpbinfo);

        HLA_SEND(HLA_IR_PLAYBACK_INFO_IND, parsed.irpbinfo);
    }
    return;
}

/*******************************************************************************
*
* Function    : sxi_replay_meta_ind
*
* Description : The Module sends the IR Playback Metadata Indication to 
*               provide information to the Host about the Instant Replay playback 
*               audio content.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -    The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_replay_meta_ind(byte *b, int pl) {          //SXI_IR_PLAYBACK_METADATA_IND
    if (SXM_E_OK == sxm_sxi_parse_ir_playback_metadata_ind(b, pl, &parsed.irpbmeta)) {

        sxm_sxi_update_replay_meta_from(&parsed.irpbmeta);

        HLA_SEND(HLA_IR_PLAYBACK_METADATA_IND, parsed.irpbmeta);
    }
    return;
}

/*******************************************************************************
*
* Function    : sxi_record_info
*
* Description : The Module sends the IR Record Information Indication 
*               whenever there is a change to the Instant Replay audio 
*               recording status.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -    The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_record_info(byte *b, int pl) {              //SXI_IR_RECORD_INFO_IND
    if (SXM_E_OK == sxm_sxi_parse_ir_record_info_ind(b, pl, &parsed.irrecinfo)) {

        sxm_sxi_update_record_from(&parsed.irrecinfo);
    
        HLA_SEND(HLA_IR_RECORD_INFO_IND, parsed.irrecinfo);

        /* Notified the higher layer reception of the SXI indication message */
        (*sxi_callback)(SXM_SXI_CALLBACK_RECORD, parsed.irrecinfo.ri.state);
    }
    return;
}

/*******************************************************************************
*
* Function    : sxi_record_meta_ind
*
* Description : The Module sends the IR Record Metadata Indication to provide 
*               information to the Host about the Instant Replay audio content 
*               being recorded.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -    The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_record_meta_ind(byte *b, int pl) {          //SXI_IR_RECORD_METADATA_IND
    if (SXM_E_OK == sxm_sxi_parse_ir_record_metadata_ind(b, pl, &parsed.irrecmeta)) {

        sxm_sxi_update_record_meta_from(&parsed.irrecmeta);

        HLA_SEND(HLA_IR_RECORD_METADATA_IND, parsed.irrecmeta);
    }
    return;
}

/*******************************************************************************
*
* Function    : sxi_bulletin_status_ind
*
* Description : The Module sends the Bulletin Status Indication to report 
*               information about a detected Bulletin match or playback status 
*               of a Bulletin as a result of a monitor previously established with 
*               the Bulletin Monitor Command.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -    The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_bulletin_status_ind(byte *b, int pl) {          //SXI_BULLETIN_STATUS_IND
    if (SXM_E_OK == sxm_sxi_parse_bulletin_status_ind(b, pl, &parsed.bulletin)) {

        sxm_sxi_update_bulletin_status_from(&parsed.bulletin);

        HLA_SEND(HLA_BULLETIN_STATUS_IND, parsed.bulletin);

        /* Notified the higher layer reception of the SXI indication message */
        (*sxi_callback)(SXM_SXI_CALLBACK_BULLETIN, parsed.bulletin.bs.type);
    }
    return;
}

/*******************************************************************************
*
* Function    : sxi_flash_ind
*
* Description : The Module sends the Flash Indication to report 
*               information about a Module detected Flash event as
*               a results of a flash monitor previously established through 
*               the channel attribute list command
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -    The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_flash_ind(byte *b, int pl) {          //SXI_FLASH_IND

    if (SXM_E_OK == sxm_sxi_parse_flash_ind(b, pl, &parsed.flash)) {

        sxm_sxi_update_flash_status_from(&parsed.flash);
         
        HLA_SEND(HLA_FLASH_IND, parsed.flash);

        /* Notified the higher layer reception of the SXI indication message */
        (*sxi_callback)(SXM_SXI_CALLBACK_FLASH, parsed.flash.fs.type);
    }

    return;
}

/*******************************************************************************
*
* Function    : sxi_audio_next
*
* Description : The Module sends the Audio Request Indication to the Host to
*               indicate the Module is ready for the next audio packet in the
*               audio stream.  The Host responds by sending a Playback Audio
*               Packet to the Module.  There is no confirmation message for
*               this indication.
*               If the Module does not receive an PlaybackAudioPacket with a
*               correct ReadingByteIndex in response to a AudioRequestInd within
*               300 msec the Module will resend the AudioRequestInd.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -    The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_audio_next(byte *b, int pl) {           //SXI_AUDIO_REQUEST_IND

    if (SXM_E_OK == sxm_sxi_parse_audio_request_ind(b, pl, &parsed.audreq)) {

        HLA_SEND(HLA_AUDIO_REQUEST_IND, parsed.audreq);

        (*sxi_callback)(SXM_SXI_CALLBACK_NEXT, (int)parsed.audreq.rbi);
    }
    return;
}

/*******************************************************************************
*
* Function    : sxi_data_statusind
*
* Description : The Module sends the Data Service Status Indication in 
*               response to a previously issued Data Service Monitor Command,
*               and thereafter whenever the status of a monitored service changes. 
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_data_statusind(byte *b, int pl) {           //SXI_DATA_SERVICE_STATUS_IND
    const int dsi = x2(b, 4);

    sxm_sxi_update_dmilist(b, pl);

    if ((dsi >= SXI_DSI_MIN_NUM) && (dsi <= SXI_DSI_MAX_NUM)) {
        SXMSxiDsiCallbackStruct *pCbStr = &dsi_callback[dsi];
        LOCK(dsi_callback_mutex);
        /* Notified the higher layer reception of the SXI indication message */
        if (pCbStr->cb != NULL) {
            pCbStr->cb(SXM_CALLBACK_SUBS, dsi, pCbStr->arg);
        }
        UNLOCK(dsi_callback_mutex);
    }
    return;
}


/***************************************************************************//**
* Confirmation for FW Erase indication where the additional argument shall
* be provided.
*
* \param[in] opcode expected confirmation code
* \param[in] atid corresponding transaction id
* \param[in] b The buffer where the SXI indication message is stored.
* \param[in] pl The size of the SXI indication message. 
* \retval SXM_E_OK Confirmation has been sent
* \retval SXM_E_PIPE Communication errors
* \retval SXM_E_INVAL Confirmation has not been sent since was considered invalid
*******************************************************************************/

static SXMResultCode sxi_fw_erase_cfm(ushort opcode, byte atid, byte *b, int pl)
{
    SXMResultCode rc;
    UNUSED_VAR(pl);
    DEBUG_PKT("(opcode=%04X, atid=%u, b=%p, pl=%d)", (uint)opcode, (uint)atid, b, pl);

    /* Is the firmware erase indication valid ? */
    if((b[SXI_IND_STATUS_CODE_OFFSET] == IC_NOMINAL) ||
        (b[SXI_IND_STATUS_CODE_OFFSET] == IC_FAIL))
    {
        rc = sxi_command(opcode, "b", atid);
    }
    else {
        rc = SXM_E_INVAL;
    }
    return rc;
}

/*******************************************************************************
*
* Function    : sxi_fw_erase_ind
*
* Description : The Module sends the Firmware Update Erase Indication to 
*               report completion of the erasure of the Module's nonvolatile 
*               memory to be used for storing the new firmware. 
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -    The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_fw_erase_ind(byte *b, int pl) {             //SXI_FWU_ERASE_IND

    UNUSED_VAR(pl);

    /* Is the firmware erase indication valid ? */
     if((b[SXI_IND_STATUS_CODE_OFFSET] == IC_NOMINAL) ||
         (b[SXI_IND_STATUS_CODE_OFFSET] == IC_FAIL)) {

        /* Notified the higher layer reception of the SXI indication message */
        (*sxi_callback)(SXM_SXI_CALLBACK_ERASE, b[SXI_IND_STATUS_CODE_OFFSET]);
    }

    return;
}

/*******************************************************************************
*
* Function    : sxi_fa_ind
*
* Description : The Module sends the Factory Activation Indication to report 
*               completion or failure of the Factory Activation Command.  
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -    The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_fa_ind(byte *b, int pl) {               //SXI_FA_IND

    sxm_sxi_update_fa(b, pl);
    
    /* Notified the higher layer reception of the SXI indication message */
    (*sxi_callback)(SXM_SXI_CALLBACK_FA, b[SXI_IND_STATUS_CODE_OFFSET]);
    return;
}

/*******************************************************************************
*
* Function    : sxi_pkg_ind
*
* Description : The Module sends the Package Indication to report completion status 
*               and results of the Package Command.
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -     The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_pkg_ind(byte *b, int pl) {              //SXI_FA_PKG_IND

    sxm_sxi_update_package(b, pl);

    /* Notified the higher layer reception of the SXI indication message */
    (*sxi_callback)(SXM_SXI_CALLBACK_PACKAGE, b[SXI_IND_STATUS_CODE_OFFSET]);
    
    return;
}

/*******************************************************************************
*
* Function    : sxi_mem_monitor
*
* Description : The Module sends this message to the Host in response to 
*               a Memory Monitor Setup Message. If the memory monitor is 
*               set up for repeated reads then thereafter this message is
*               built and sent after the interval specified in the corresponding 
*               Memory Monitor Setup Message.  
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -    The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_mem_monitor(byte *b, int pl) {          //SXI_MEM_MON_IND
    
    sxm_sxi_update_memory(b, pl);

    /* Notified the higher layer reception of the SXI indication message */
    (*sxi_callback)(SXM_SXI_CALLBACK_MEMORY, 0);

    return;
}

/*******************************************************************************
*
* Function    : sxi_content_buffered_ind
*
* Description : The Module sends this message to the Host to indicate which audio 
*				tracks are currently buffered within the Module. This message is used 
*				by the Host to determine which Realtime Images should be cached by the 
*				Host, in case the user performs actions that play back the buffered tracks. 
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -    The size of the SXI indication message. 
*
*
* Returns     : None. 
*
*******************************************************************************/

static void sxi_content_buffered_ind(byte *b, int pl) {          //SXI_CONTENT_BUFFERED_IND
    int rc;
    UNUSED_VAR(pl);
    UNUSED_VAR(rc);

#if SXM_USE_PIX
    /* notify instant pix service */
    sxm_pix_send_message(b, (uint)pl, PIX_STORED_CONTENT_CHANGED);
#endif
#if SXM_USE_WBMD
    rc = sxm_wbmd_send_message(b, (UINT32)pl, WBMD_CONTENT_MSG);
    if (rc != SXM_E_OK) {
        DEBUG_PKT("Couldn't to send message to WBMD, rc=%d", rc);
    }
#endif

    /* Notify the higher layer reception of the SXI indication message */
    (*sxi_callback)(SXM_SXI_CALLBACK_CONTENT_BUFFER, x2(b, 6));

    return;
}

/*******************************************************************************
*
* Function    : sxi_debug_ind
*
* Description : This message is sent by the Module across the SXi interface, 
*               providing software or system debug information to give insight 
*               into the product's operation at the engineering level. This message
*               is intended for interpretation and logging by the SiriusXM development
*               tools and should be ignored by the Host. 
*
*
* Parameters  : b -     The buffer where the SXI indication message is stored.
*               pl -    The size of the SXI indication message. 
*
*
* Returns     : None. 

*
*******************************************************************************/

static void sxi_debug_ind(byte *b, int pl) {            //SXI_DEBUG_MODULE_IND

    sxm_sxi_update_debug(b, pl);
    
    /* Notified the higher layer reception of the SXI indication message */
    (*sxi_callback)(SXM_SXI_CALLBACK_DEBUG, 0);

    return;
}

/*******************************************************************************/
/* SXI INDICATION HANDLER FUNCTION POINTER ARRAY                               */
/* NOTE: IN ORDER TO PROVIDE BETTER PERFOMANCE THIS TABLE HAS TO BE ASC SORTED */
/* BY OP-CODE                                                                  */
/*******************************************************************************/

static const IndHandler h[] = {
    {SXI_MODULE_CFG_IND,           &sxi_configured,           NULL},
    {SXI_PWR_MODE_IND,             &sxi_power,                &sxi_powercfm},
    {SXI_TIME_IND,                 &sxi_time,                 NULL},
    {SXI_EVENT_IND,                &sxi_eventind,             NULL}, 
    {SXI_STATUS_IND,               &sxi_smonind,              &sxi_smoncfm},
    {SXI_DISP_ADVISORY_IND,        &sxi_display_advisory,     NULL},
    {SXI_SUB_STATUS_IND,           &sxi_subscribed,           NULL},
    {SXI_IP_DEVICE_AUTH_IND,       &sxi_ip_device_auth,       NULL},
    {SXI_AUTH_STATE_IND,           &sxi_auth_state,           NULL},
    {SXI_CHAN_BROWSE_IND,          &sxi_chbrowse_ind,         NULL},
    {SXI_CAT_INFO_IND,             &sxi_catind,               &sxi_catcfm},
    {SXI_CHAN_SELECT_IND,          &sxi_tune_ind,             NULL,},
    {SXI_CHAN_INFO_IND,            &sxi_channelind,           &sxi_chaninfocfm},
    {SXI_META_DATA_IND,            &sxi_metaind,              &sxi_chaninfocfm},
    {SXI_CHAN_METADATA_IND,        &sxi_channel_metaind,      &sxi_chaninfocfm},
    {SXI_GLOBAL_METADATA_IND,      &sxi_gdata_metaind,        NULL},
    {SXI_LA_METADATA_IND,          &sxi_lmetaind,             &sxi_chaninfocfm},
    {SXI_SEEK_IND,                 &sxi_seekind,              NULL},
#if SXM_USE_WBMD
    {SXI_MREF_IND,                 &sxi_mrefind,              &sxi_mrefcfm},
    {SXI_LAMREF_IND,               &sxi_lamrefind,            &sxi_lamrefcfm},
#endif
    {SXI_IR_PLAYBACK_INFO_IND,     &sxi_replay_ind,           NULL},
    {SXI_IR_PLAYBACK_METADATA_IND, &sxi_replay_meta_ind,      NULL},
    {SXI_IR_RECORD_INFO_IND,       &sxi_record_info,          NULL},
    {SXI_IR_RECORD_METADATA_IND,   &sxi_record_meta_ind,      NULL},
    {SXI_BULLETIN_STATUS_IND,      &sxi_bulletin_status_ind,  NULL},
    {SXI_FLASH_IND,                &sxi_flash_ind,            NULL},
    {SXI_CONTENT_BUFFERED_IND,     &sxi_content_buffered_ind, NULL},
    {SXI_AUDIO_REQUEST_IND,        &sxi_audio_next,           &sxi_voidcfm},
    {SXI_DATA_SERVICE_STATUS_IND,  &sxi_data_statusind,       NULL},
    {SXI_FWU_ERASE_IND,            &sxi_fw_erase_ind,         &sxi_fw_erase_cfm},
    {SXI_FA_IND,                   &sxi_fa_ind,               NULL},
    {SXI_FA_PKG_IND,               &sxi_pkg_ind,              NULL},
    {SXI_MEM_MON_IND,              &sxi_mem_monitor,          NULL},
    {SXI_DEBUG_MODULE_IND,         &sxi_debug_ind,            &sxi_voidcfm}
};

/*******************************************************************************/
/* SXI INDICATION HANDLER FUNCTION POINTER ARRAY                               */
/*******************************************************************************/

/*******************************************************************************
*
* Function    :  sxi_link_layer_callback
*
* Description : This callback receives the link messages from Link Layer.
*               Only link loss message is meaningful here.
*
* Parameters  : type - message type
*               payload - message payload
*               size - size of the payload
*               user - pointer to the user defined data, message queue
*
* Returns     : void -       not used
*
*******************************************************************************/
static int sxi_link_layer_callback(int type, const byte * payload, uint size, void * user)
{
    MSG_QUEUE_STRUCT * queue = (MSG_QUEUE_STRUCT *)user;
    int rc = SXM_E_OK;

    if (LNK_UART_LINK_LOSS_OPCODE == x2(payload, SXI_OPCODE_MSB_OFFSET)) {
        rc = sxm_queue_put(queue, payload, (uint)type, size, MSG_PRIO_NORMAL);
    }
    return rc;
}

/*******************************************************************************
*
* Function    :  sxi_sxi_layer_callback
*
* Description : This callback receives the sxi messages from Link Layer.
*               Separate callback is used to make less message type checks.
*
* Parameters  : type - message type
*               payload - message payload
*               size - size of the payload
*               user - pointer to the user defined data, message queue
*
* Returns     : void -       not used
*
*******************************************************************************/
static int sxi_sxi_layer_callback(int type, const byte * payload, uint size, void * user)
{
    int rc = sxm_queue_put((MSG_QUEUE_STRUCT *)user, payload, (uint)type, size, MSG_PRIO_NORMAL);
    if (rc == SXM_E_RESOURCE) {
        ++sxiStat.queue_overflow;
    }
    return rc;
}

/*******************************************************************************
*
* Function    : sxi_release
*
* Description : This function stops global metadata collecting, terminates the 
*               link layer and destroys the message queue and mutexes used by
*               sxi thread
*
* Parameters  : None
*
* Returns     : SXM_E_OK if successful or result of sxm_link_term() if it has failed.
*
*******************************************************************************/
static int sxi_release(void)
{
    int rc = SXM_E_OK;

    if (0 != radio) {
        sxm_link_unsubscribe_all(radio);
        radio = 0;
    }

    /* stop collecting the Global Metadata from the SXM Module */
    sxm_sxi_global_stop();

    /* terminate the link layer */
    rc = sxm_link_term();

    /* destroy the message queue */
    sxm_queue_destroy(&mq);

    /* need to be sure that none of threads is waiting on the semaphore */
    LOCK(mutex);

    /* SXI thread semaphore no loner needed */
    sxm_sem_destroy(&semvar);

    UNLOCK(mutex);

    /* finished stopping the service */
    status.service = SXM_SERVICE_STOPPED;
    status.substate = SXM_SUBS_UNKNOWN;

    return rc;
}

/*******************************************************************************
*
* Function    : sxi_link_establish_err
*
* Description : This function waits reports an error in establish SXI link
*
*
* Parameters  : error_code -        Error code that cause the link not be established
*
*
* Returns     : None 
*
*******************************************************************************/

static void sxi_link_establish_error(SXMSem_t *init_var, int error_code) {

    /* inform the layer that started the SXI layer that communication with SXM Module failed */
    (*sxi_callback)(SXM_SXI_CALLBACK_ERROR, error_code);

    /* Due to failure to communicate with SXM Module SXI layer is going to stop */
    status.service = SXM_SERVICE_STOPPING;

    /* since the link could not be established, the subscription is unknown */
    status.substate = SXM_SUBS_UNKNOWN;

    /* done with SXI message communication */
    UNLOCK(mutex);

    /* tell there was an error in establishing communication with driver */
    sxm_sem_post(init_var);

    return;
}


/*******************************************************************************
*
* Function    : sxi_mod_cfg
*
* Description : This function transmit the module configuration command to
*               power up the SXM Module. 
*
* Parameters  : mod_cfg_tid - Module Configuration Transaction identifier 
*
* Returns     : none
*
*******************************************************************************/

static void sxi_mod_cfg(int mod_cfg_tid) {
    SXMSdkConfig config;
    byte extended_ctl;
    SXMResultCode rc;
    sxm_sdk_get_config(&config);

    extended_ctl = SXI_MOD_CFG_EXTENDED_CTL_CONTENT_BUFFERED_IND_ENABLED;
    if (config.I2SControl == SXM_SDK_I2S_MASTER) {
        extended_ctl |= SXI_MOD_CFG_EXTENDED_CTL_I2S_MASTER;
    }
#if SXM_USE_WBMD
    if (MRefDisabled == FALSE) {
        extended_ctl |= SXI_MOD_CFG_EXTENDED_CTL_MREF_IND_ENABLED;
    }
#endif
    if (!IS_IN_RANGE(config.ConfirmationWaitTime, SXI_MOD_CFG_CFM_WAIT_200MS, SXI_MOD_CFG_CFM_WAIT_4000MS)) {
        ERROR_API("Unsupported value %u for ConfirmationWaitTime, default is using",
            (uint)config.ConfirmationWaitTime);
        config.ConfirmationWaitTime = SXI_MOD_CFG_CFM_WAIT_400MS;
    }

    /* Power up the SXM Module by sending the SXI Module Configuration Command */
    rc = sxi_command(SXI_CFG,                            /* Module Configuration Command */
            mod_cfg_tid,                            /* Transaction ID */
            SXI_MOD_CFG_FADE_ENABLED,               /* Audio Fade */
            SXI_MOD_CFG_CAT_16_LEN,                 /* Category Label Length */
            SXI_MOD_CFG_CHN_16_LEN,                 /* Channel Label Length */
            SXI_MOD_CFG_META_16_LEN,                /* Metadata Label Length */
            SXI_MOD_CFG_04_IND,                     /* Max pending Indications without confirmation */
            config.ConfirmationWaitTime,            /* confirmation waiting time for indication message set to 400ms */
            SXI_MOD_CFG_IR_ENABLED,                 /* Instant Replay Enabled */
            SXI_MOD_CFG_DELETE_ON_TUNE,             /* Advanced IR Enabled - enable ir delete on tune for smart favorites */
            SXI_MOD_CFG_LABEL_NEW_TRACK,            /* New track indicated by PAD changes */
            SXI_MOD_CFG_RECORD_DISABLED,            /* Recording disabled */
            extended_ctl,                           /* ExtendedControl */
            0);                                     /* PrioritySmartFavCont */
    /* Collect statistics */
    if (rc == SXM_E_OK) {
        ++sxiStat.cmd_count;
    }
    else {
        ++sxiStat.cmd_error_count;
    }
    return;
}

/*******************************************************************************
*
* Function    :  sxi_thread
*
* Description : SXM Module SXI Messaging Processing Thread
*
* Parameters  : ptr     - the pointer to the initialization semaphore which is used 
*                         to indicate the SXM Module has completed the power up sequence. The first SXI 
*                         message is Module Configuration Command(SXI_CFG). Once the SXM Module 
*                         response with Module Configuration Indication message then the 
*                         SXM Module is powered up. 
*
* Returns     :
*
*******************************************************************************/

static void sxi_thread(ptr sv) {
    SXMSem_t *init_var = (SXMSem_t *)sv;
    ushort op = 0x0000;
    uint i;
    int rc;
    SXMTimeSpec stimer;
    SXMQueueMsg msg = {0, 0, NULL};
#ifndef SXM_DEBUG_PRODUCTION
    SXMSxeVerNum sxe_ver = {0, 0, 0, 0, 0, 0};
#endif

    /********************************************************************/
    /* STEP 1: SXI THREAD INITIALIZATION                                */
    /********************************************************************/
    /* lock out any other caller from transmitting SXI commands to the SXM module 
    until init is complete */
    LOCK(mutex);

    /* starting the sxi service */
    sxm_module_pwr_status = SXI_PWR_MODE_DOWN;
    expected_response = 0;
    expected_indication = 0;
   
    /* initialize the semaphore used to communicate with the SXI thread to start the 
    transmission of SXI command to SXM module.the semaphore is locked */
    sxm_sem_init(&semvar, 0);

#ifndef SXM_DEBUG_PRODUCTION
    sxm_sdk_get_version(&sxe_ver);
    ENTER_API("SXe version %u.%u.%u, Date %u/%u/%u",
        sxe_ver.major_ver, sxe_ver.minor_ver, sxe_ver.inc_ver,
        sxe_ver.month, sxe_ver.day, sxe_ver.year);
    ENTER_API("SXe FP: %s", sxm_sdk_get_fingerprint());
#endif

    /********************************************************************/
    /* STEP 1: SXM MODULE INITIALIZATION                                */
    /********************************************************************/
    /************************************************/
    /* TRANSMIT SXI MODULE CONFIGURATION COMMAND    */
    /************************************************/
    if (SXM_E_LINK_ESTABLISHED == sxm_link_link_establish_status()) {
        sxi_mod_cfg(tid++);
    } else {
        /* If there was a problem to establish the link then inform the client and exit */
        sxi_link_establish_error(init_var, SXM_E_PIPE);
        /* Stop the further execution */
        msg.msgType = SXI_STOP_MSG_TYPE;
    }

    /************************************************/
    /* WAIT FOR RESPONSE TO SXI MODULE COFIGURATION */
    /* COMMAND FROM SXM MODULE                      */
    /************************************************/
    /* Initialize the retry count to receive a response from the SXM Module
    and wait for a response, or a timeout */
    i = 0;

    /* Start from expecting the response first */
    expected_response = SXI_MODULE_CFG_RESP;

    while (SXI_STOP_MSG_TYPE != msg.msgType) {
        BOOL bDoRetry = FALSE;
        byte* data = NULL;
        int nc = 0;

        rc = sxm_queue_get_ms(&mq, &msg, SXI_ADJUST_TIMEOUT(SXI_COMMAND_RESP_DEFAULT_TIMEOUT));
        /* YES - Get SXI messages from the X65 Radio Driver for processing.
         * As soon as the ModuleCfgCmd already sent in accordance with the SXi spec
         * the Host should wait for either response or indication up-to 200ms.
         * Thus, the reading timeout can be 200ms, but in order to adapt for
         * low-performance systems the number has been chosen as +25%
         */
        /************************/
        /* CHECK RESPONSE       */
        /************************/
        /* Is there an SXI message returned by X65 Radio Driver ? */
        if (rc == SXM_E_TIMEOUT) {
            /************************/
            /* FAILURE NO RESPONSE  */
            /************************/
            /* FAILURE:  NO RESPONSE to SXI Module Configuration Command. Next Retry */

            /* Is there more retries available ?
             * Per SXi Implementation guide:
             * If a Command produces no Response after the original transmission
             * plus 3 retries (i.e., 4 wait timeouts), the Host must assume the
             * communication link has failed or some other system instability has
             * occurred, and reset the Module restarting the power-up sequence.
             */
            bDoRetry = TRUE;
        } 
        else if (rc != SXM_E_OK) {
            /**************************/
            /* FAILURE IO ERROR       */
            /**************************/
            /* YES -- IO error */
            /* FAILURE -- Close SXI communication with the X65 Radio Driver */
            sxi_link_establish_error(init_var,SXM_E_PIPE);
            /* Stop the further execution */
            msg.msgType = SXI_STOP_MSG_TYPE;
        } 
        else 
        {
            if (LNK_MSG_PAYLOAD_TYPE == msg.msgType) {
                /*******************************/
                /* We have got a link message  */
                /*******************************/
                /* initialize the message data */
                data = (byte *)sxm_queue_msg_data(&msg);

                if (NULL == data) {
                    WARN_PKT("NULL data pointer has been got from queue.");
                    continue;
                }

                /* get the opcode */
                op = (ushort)x2(data, SXI_OPCODE_MSB_OFFSET);

                if (LNK_UART_LINK_LOSS_OPCODE == op) {
                    /* It is link loss opcode */
                    sxi_link_establish_error(init_var, SXM_E_RESET);

                    /* Stop the further execution */
                    msg.msgType = SXI_STOP_MSG_TYPE;
                }
            }
            else if (SXI_CONTROL_PAYLOAD_TYPE == msg.msgType) {
                /**************************/
                /* SUCCESS GOT RESPONSE   */
                /**************************/
                /* SUCCESS: GOT an SXI message from SXM Module */
                /* initialize the message data */
                data = (byte *)sxm_queue_msg_data(&msg);
                nc = (int)msg.msgSize;

                if (NULL == data) {
                    WARN_PKT("NULL data pointer has been got from queue.");
                    continue;
                }

                /* get the opcode */
                op = (ushort)x2(data, SXI_OPCODE_MSB_OFFSET);

                /* DEGBUGGING -- report SXI message opcode and transaction ID */
                DEBUG_PKT("(config-rx %04x, tid %d)", op, data[SXI_TRANSACTION_ID_OFFSET]);
                DUMPB_PKT(data, (uint)nc);

                /***************************/
                /* CHECK EXPECTATION       */
                /***************************/
                if ((expected_response != op) && (expected_indication != op)) {
                    WARN_PKT("Unexpected message received.");
                }
                /***************************/
                /* CHECK RESPONSE          */
                /***************************/
                /* Is it the SXI Module Configuration Response ? */
                else if (SXI_MODULE_CFG_RESP == op) {
                    /* count the response */
                    ++sxiStat.resp_count;
                    /* Is the status code set to RECIEVED ? */
                    if (data[SXI_RESP_STATUS_CODE_OFFSET] != SC_MSG_RECEIVED) {
                        /* Try to do a retry for the original command */
                        WARN_PKT("Unexpected response status code, %d",
                            data[SXI_RESP_STATUS_CODE_OFFSET]);
                        bDoRetry = TRUE;
                    }
                    else {
                        /******************************/
                        /* SUCCESS -                  */
                        /* GOOD MOD CONFIG RESPONSE   */
                        /******************************/
                        /* RECIEVED SXI Module Configuration Response,
                         * need to get INDICATION next */
                        expected_response = 0;
                        expected_indication = SXI_MODULE_CFG_IND;
                        DEBUG_PKT("Start waiting for indication %02x", expected_indication);
                    }
                }
                /***************************/
                /* CHECK INDICATION        */
                /***************************/
                /* Is it the SXI Module Configuration Indication ? */
                else if (SXI_MODULE_CFG_IND == op) {
				    /* Confirm the reception of the indication first */
				    const ushort opcode_cfm = (ushort)((op & 0x7FFF) | 0x4000);
				    const byte ind_tid = data[SXI_IND_TRANSACTION_ID_OFFSET];
                    /* count the indication and how the confirmation was sent */
                    ++sxiStat.ind_count;
                    /* Count the confirmation statistics */
                    if (sxi_command(opcode_cfm, "b", ind_tid) == SXM_E_OK) {
                        ++sxiStat.cfm_count;
                    }
                    else {
                        ++sxiStat.cfm_error_count;
                    }

                    /* Is the status code set to NOMINAL or SUCCESSFUL ? */
                    if (data[SXI_IND_STATUS_CODE_OFFSET] == IC_NOMINAL) {
                    
                        /******************************/
                        /* SUCCESS -                  */
                        /* GOOD MOD CONFIG INDICATION */
                        /******************************/
                        /* process SXI Module Configuration Indication Message */
                        sxi_configured(data, nc);

                        /*****************************/
                        /* SUCCESS: CORRECT RESPONSE */
                        /* TO MODULE CONFIGURATION   */
                        /*****************************/
                        /* SUCCESS RECIEVED SXI Module Configuration Indication */
                        status.service = SXM_SERVICE_OK;

                        /* SXM module is powered up */
                        sxm_module_pwr_status = SXI_PWR_MODE_UP;

                        sxm_queue_msg_release(&msg);
                        break;
                    }

                    /******************************/
                    /* FAILURE  -                 */
                    /* BAD MOD CONFIG INDICATION  */
                    /******************************/
                    /* If this point is reached the retry is needed */
                    bDoRetry = TRUE;
                    if (i >= SXI_COMMAND_RETRY_COUNT) {
                        /* No More retries */
                        /* process SXI Module Configuration Indication Message */
                        sxi_configured(data, nc);
                    }
                }
            }

            sxm_queue_msg_release(&msg);
        }

        /*****************************/
        /* FAILURE  -                */
        /* RETRY IS NEEDED           */
        /*****************************/            
        if (bDoRetry == TRUE) {
            /* Is there more retries available ? */
            if (++i > SXI_COMMAND_RETRY_COUNT) {
                /* NO MORE RETRIES. SXM Module did not response to the Module Configuration Command */
                /* FAILURE -- Close SXI communication with the X65 Radio Driver */
                sxi_link_establish_error(init_var, SXM_E_TIMEOUT);

                /* Stop the further execution */
                msg.msgType = SXI_STOP_MSG_TYPE;
            } 
            else {
                /**************************/
                /* FAILURE: LETS RETRY    */
                /**************************/
                /* Since the command will be sent again, response shall be the first */
                expected_response = SXI_MODULE_CFG_RESP;
                expected_indication = 0;
                /* count retries for statistics */
                ++sxiStat.cmd_retries_count;
                /* RETRY: RETRANSMIT SXI Module Configuration Command to SXM Module */
                sxi_mod_cfg(tid - 1);
            }
        }
    }


    /********************************************************************/
    /* STEP 2: RECEIVING AND PROCESSING SXI MODULE MESSAGES             */
    /********************************************************************/
    /************************************************/
    /* SXM MODULE IS POWER UP SCUCCESSFULLY         */
    /* WAIT FOR OTHER SXM COMMANDS TO MODULE        */
    /************************************************/
    /* SXM Module successfully processed SXI Module Configuration Command and forward to 
    SXM Module Indication to higher thread. So SXM Module is powered up and able to receive additional
    SXI commands */
    /* now with initialization */
    if (SXI_STOP_MSG_TYPE != msg.msgType)
    {
        SXMSxiDsiCallbackStruct *pDsiCb;

        /* Make sure there is no any expected message */
        expected_response = 0;
        expected_indication = 0;

        sxm_sem_post(init_var);

        /* now able to receive additional messages */
        UNLOCK(mutex);

        /************************************************/
        /* AT THIS MOMENT SOME OF DATA SERVICE ALREADY  */
        /* REGISTERED, THUS, LET THEM START             */
        /************************************************/
        LOCK(dsi_callback_mutex);
        if (dsi_callback_max > (int)ARRAY_SIZE(dsi_callback)) {
            dsi_callback_max = (int)ARRAY_SIZE(dsi_callback);
        }
        for (pDsiCb = &dsi_callback[0]; pDsiCb < &dsi_callback[dsi_callback_max]; ++pDsiCb) {
            if (pDsiCb->cb != NULL) {
                const int dsi = (int)(pDsiCb - &dsi_callback[0]);
                DEBUG_PKT("Issuing callback type %d to DSI %d listener",
                    SXM_CALLBACK_CONN_READY, dsi);
                pDsiCb->cb(SXM_CALLBACK_CONN_READY, dsi, pDsiCb->arg);
            }
        }
        dsi_callback_max = 0; /* not needed since this line */
        UNLOCK(dsi_callback_mutex);
    }

    /************************************************/
    /* SXM THREAD RUNNING AND RECEIVING SXM         */
    /* MESSAGES FROM SXM MODULE VIA RADIO DRIVER    */
    /************************************************/
    
    while (SXI_STOP_MSG_TYPE != msg.msgType)
    {
        uint sxi_timeout;
        uint check_expectation = 0;
        /* Is there a response or indication expected from SDAR module ? */
        if ((expected_response == 0) && (expected_indication == 0)) {
            /* NOT expecting a response or indication */
            sxi_timeout = SXM_COMMAND_READ_TIMEOUT_DEFAULT;
        }
        else {
            /* YES expecting a response or indication based on expected timeout */
            sxi_timeout = squeuetimeout;
        }

        DEBUG_PKT("Message timeout is %d", sxi_timeout);
        rc = sxm_queue_get_ms(&mq, &msg, sxi_timeout);

        /* Was a SXI message received from SXM Module ? */
        /* Was SXI layer expecting a SXI message ? */
        if (SXM_E_OK == rc)
        {
            if(LNK_MSG_PAYLOAD_TYPE == msg.msgType) 
            {
                /*******************************/
                /* We have got a link message  */
                /*******************************/
                /* initialize the message data */
                byte * data = (byte *)sxm_queue_msg_data(&msg);

                if (NULL == data) {
                    WARN_PKT("NULL data pointer has been got from queue.");
                    sxm_queue_msg_release(&msg);
                    continue;
                }

                /* get the opcode */
                op = (ushort)x2(data, SXI_OPCODE_MSB_OFFSET);

                if (LNK_UART_LINK_LOSS_OPCODE == op) {
                    /* It is link loss opcode */
                    sxm_queue_msg_release(&msg);
                    break;
                }
            }
            else if (SXI_CONTROL_PAYLOAD_TYPE == msg.msgType)
            {
                /**************************/
                /* YES MESSAGE RECEIVED   */
                /**************************/
                /* initialize the message data */
                byte * data = (byte *)sxm_queue_msg_data(&msg);
                const int nc = (int)msg.msgSize;

                if (NULL == data) {
                    WARN_PKT("NULL data pointer has been got from queue.");
                    sxm_queue_msg_release(&msg);
                    continue;
                }

                /* SXI message was received from SXM Module, get the opcode */
                op = (ushort)x2(data, SXI_OPCODE_MSB_OFFSET);

                DEBUG_PKT("(Recv %04x, tid %d; expected = [%04x:%04x])",
                          op, data[SXI_RESP_TRANSACTION_ID_OFFSET],
                          expected_response, expected_indication);
                DUMPB_PKT(data, (uint)nc);

                /************************************************/
                /* PROCESSING SXI RESPONSE or SXI INDICATION    */
                /* RECEIVED FROM SXM MODULE                     */
                /************************************************/
                /* Is the SXI message from SXM Module a SXI response ? */
                if ((op & SXI_OPCODE_MSG_TYPE_MASK) == SXI_OPCODE_RESPONSE) {

                    /************************************************/
                    /* GOT A SXI RESPONSE                           */
                    /************************************************/
                    /* count the response */
                    ++sxiStat.resp_count;

                    /* YES it is SXI response message */
                    /* Is the status code in the SXI response message set to SUCCESSFUL ? */
                    if  ((data[SXI_RESP_STATUS_CODE_OFFSET] != SC_MSG_RECEIVED) && 
                            (data[SXI_RESP_STATUS_CODE_OFFSET] != SC_MSG_COMPLETE)) {

                        /**************************/
                        /* FAILURE - SXI RESPONSE */
                        /* STATUS CODE FAIL       */
                        /**************************/
                        /* FAILURE -- previous transmitted SXI command was NOT process
                           successfully by SXM Module */
                        WARN_PKT("Rx Error %d", data[SXI_RESP_STATUS_CODE_OFFSET]);
                    }
                    /* QUESTION 1: Does the received response opcode is the expected opcode 
                    for the previous transmitted SXI command ? */
                    /* QUESTION 2: Does the transaction number from the received response matches 
                    the transaction number transmitted in the previous SXI command ? */
                    else if ((expected_response == op) && (etid == data[SXI_RESP_TRANSACTION_ID_OFFSET]))
                    {
                        /*******************************/
                        /* SUCCESS - GOT EXPECTED      */
                        /* RESPONSE AND TRANSACTION ID */
                        /*******************************/
                        /* YES - opcode matches */
                        /* YES - transaction number matches */
                        expected_response = 0;
                        etid = 0;

                        /* reset the retry command transmission timer */
                        sxi_cmd_retry = 0U;
                        /* expected response received need to check if that is all or not */
                        check_expectation = 1U;
                    }
                }
                /* processing SXI indications */
                else {
                    const ushort opcode_cfm = (ushort)((op & 0x7FFF) | 0x4000);
                    const byte ind_tid = data[SXI_IND_TRANSACTION_ID_OFFSET];
                    const IndHandler *pmin = &h[0],
                            *pmax = &h[ARRAY_SIZE(h) - 1],
                            *pmid, *pfound = NULL;
                    SXMResultCode cfmSentRc;

                    /************************************************/
                    /* GOT A SXI INDICATION                         */
                    /************************************************/
                    /* count the indication */
                    ++sxiStat.ind_count;

                    /* Search the SXI indication handing table for the correct callback function 
                    that processes the SXI indication assuming the handles table table is asc sorted */
                    while ((pmin <= pmax) && !pfound)
                    {
                        pmid = pmin + (pmax - pmin) / 2;
                        if (pmid->opcode == op)
                        {
                            pfound = pmid;
                        }
                        else if (op < pmid->opcode) pmax = pmid - 1;
                        else pmin = pmid + 1;
                    }
                    if (pfound != NULL)
                    {
                        /**************************/
                        /* SUCCESS - PROCESS SXI  */
                        /* INDICATION             */
                        /**************************/
                        /* YES - SXI indication opcode match - call the callback function to process 
                        the SXI indication from the SXM Module */
                        (pfound->h)(data, nc);
                        /* Does indication have specific confirmation sender ? */
                        if (pfound->cfm != NULL)
                        {
                            cfmSentRc = (pfound->cfm)(opcode_cfm, ind_tid, data, nc);
                        }
                        else
                        {
                            DEBUG_PKT("(generic cfm, op=%04X, ind_tid=%u, b=%p, pl=%u)",
                                (uint)opcode_cfm, (uint)ind_tid, data, nc);

                            /* Use default routine for this */
                            cfmSentRc = sxi_command(opcode_cfm, "b", ind_tid);
                        }
                    }
                    else
                    {
                        /* Count unknown indication */
                        ++sxiStat.ind_unknown_count;

                        /* NOT FOUND - SXI indication handler missing for received indication */
                        ERROR_PKT("Unhandled Incoming message %04x", op);

                        /* Products are expected to effectively ignore unknown messages, but because 
                           the tuner module will resend Indication message until they are confirmed by the Host, 
                           then the Host must send a confirmation message for the unknown indication messages */
                        cfmSentRc = sxi_command(opcode_cfm, "b", ind_tid);
                    }

                    /* Count confirmations if they really happened, INVAL means
                     * no confirmation was expected
                     */
                    if (cfmSentRc != SXM_E_INVAL) {
                        /* Count which were sent */
                        if (cfmSentRc == SXM_E_OK) {
                            ++sxiStat.cfm_count;
                        }
                        else {
                            /* Count failures */
                            ++sxiStat.cfm_error_count;
                        }
                    }

                    /* QUESTION 1: Was the higher thread waiting for a SXI indication from the SXM Module ? */
                    /* QUESTION 2: Does the opcode of the received indication matches the expected opcode ? */
                    if (expected_indication == op) {
                        expected_indication = 0;
                        /* expectation has changed need to check if that is all or not */
                        check_expectation = 1U;
                    }
                }
            }

            sxm_queue_msg_release(&msg);
        }  
        else if (SXM_E_TIMEOUT != rc) 
        {
            /**************************/
            /* FAILURE IO ERROR       */
            /**************************/
            /* YES -- IO error */
            break;
        }

        /************************************************/
        /* CHECKING IF THE EXPECTED SXI RESPONSE or     */
        /* SXI INDICATION WAS RECEIVED FROM SXM MODULE  */
        /************************************************/
        /* QUESTION 1: Is higher thread still waiting for a SXI response or SXI indication from the SXM Module ? */
        /**************************/
        /* MESSAGE RECEIVED       */
        /* BUT NOT THE EXPECTED   */
        /**************************/
        /* waiting for an SXI indication or SXI response, but did not get the expected one 
        from SXM Module, increment the unexpected counter */
            
        /*************************/
        /* SXI RESPONSE EXPECTED */
        /**************************/
        /* QUESTION 1: Is the higher thread expecting a SXI response to previous transmitted command
        from the SXM module ? */
        if  (0 != expected_response) {
            /* The SXM module will give higher priority to SXI response than SXI Indication, 
            so SXM Module will transmit a SXI response before transmitting a SXI indication.
            But there may be one SXI indication from SXM Module in between SXI command/SXI response
            pair due to the fact that SXI layer was transmitting the SXI command at the same time
            the SXM Module was transmitting the SXI indication. */
            /* for safety margin lets it give a few more indications between the pair */
            uint diff;

            sxm_clock_gettime(SXM_PAL_CLOCK_MONO, &stimer);
            diff = (uint)sxm_time_get_absolute_time_diff(&stimer, &etimer);
            if  (diff >= stimeout) {
                    
                /* QUESTION 2: Is there additional retries ? */
                if (sxi_cmd_retry >= SXI_COMMAND_RETRY_COUNT) {

                    /*************************/
                    /* RETRY NO: TIMEOUT     */
                    /*************************/

                    /* reset the retry command transmission timer */
                    sxi_cmd_retry = 0U;

                    /* no more retries of previous commands */
                    expected_response = 0;
                    expected_indication = 0;
                    timeout = 1U;
                    /* count the timeouts */
                    ++sxiStat.cmd_timeouts;
                    squeuetimeout = sindtimeout = stimeout = 0;
                    sxm_sem_post(&semvar);

                    /* In accordance with SXi processing recommendation after 
                    * failed retries the module communication should be reset */
                    (*sxi_callback)(SXM_SXI_CALLBACK_CMD_TIMEOUT, SXM_E_TIMEOUT);

                    /**************************/
                    /* RETRY YES: TX COMMAND  */
                    /**************************/ 
                    /* no response was received to previous transmitted SXI command, 
                    lets re-transmit the command */
                }
                else {
                    SXMResultCode cmdSendRc;
                    /* lets do it a retry */
                    sxi_cmd_retry++;

                    etimer = stimer;

                    /* count retries for statistics */
                    ++sxiStat.cmd_retries_count;

                    /* re-transmit the command */
                    DEBUG_API(": attempt #%d, resending Op %04x, tid %d", sxi_cmd_retry,
                              x2(locked_command, SXI_OPCODE_MSB_OFFSET),
                              locked_command[SXI_TRANSACTION_ID_OFFSET]);
                    cmdSendRc = sxi_send_command(SXI_CONTROL_PAYLOAD_TYPE, locked_command, locked_command_size);
                    if (cmdSendRc != SXM_E_OK) {
                        /* count the failure */
                        ++sxiStat.cmd_error_count;

                        /*************************/
                        /* TX FAILURE            */
                        /*************************/
                        expected_response = 0;
                        expected_indication = 0;
                        timeout = 1U;
                        /* count the timeouts */
                        ++sxiStat.cmd_timeouts;
                        squeuetimeout = sindtimeout = stimeout = 0;
                        sxm_sem_post(&semvar);
                    } 
                    else {
                        /* count the command */
                        ++sxiStat.cmd_count;
                        /* Restore original timeout */
                        squeuetimeout = stimeout;
                    }
                }
            }
            else {
                DEBUG_PKT("[%d]: waiting for another trigger spent %d ms from %d ms required",
                    __LINE__, (int)diff, (int)sindtimeout);
                squeuetimeout = (stimeout > diff) ? (stimeout - diff) : 0;
            }
        }
        else if (0 != expected_indication) {
            if (0 != check_expectation) {
                /* Response has just been received. Now wait for the indication */
                squeuetimeout = sindtimeout;
                sxm_clock_gettime(SXM_PAL_CLOCK_MONO, &etimer);
            }
            else {
                /***************************/
                /* SXI INDICATION EXPECTED */
                /***************************/
                uint diff;

                sxm_clock_gettime(SXM_PAL_CLOCK_MONO, &stimer);
                diff = (uint)sxm_time_get_absolute_time_diff(&stimer, &etimer);

                if  (diff >= sindtimeout) {

                    /********************************/
                    /* FAILURE - DID NOT RECIEVE    */
                    /* THE EXPECTED SXI INDICATION  */
                    /********************************/
                    expected_response = 0;
                    expected_indication = 0;
                    DEBUG_API("(post timeout %04x)", op);

                    timeout = 1U;
                    /* count the timeouts */
                    ++sxiStat.cmd_timeouts;
                    squeuetimeout = sindtimeout = stimeout = 0;
                    sxm_sem_post(&semvar);
                }
                else {
                    DEBUG_PKT("[%d]: waiting for another trigger spent %d ms from %d ms required",
                        __LINE__, (int)diff, (int)sindtimeout);
                    squeuetimeout = (sindtimeout > diff) ? (sindtimeout - diff) : 0;
                }
            }
        }
        else if (0 != check_expectation) {
            /**************************/
            /* SUCCESS - We have got  */
            /* everything we expected */
            /**************************/
            squeuetimeout = sindtimeout = stimeout = 0;
            DEBUG_API("(post semvar %04x)", op);
            sxm_sem_post(&semvar);
        }
    }


    /********************************************************************/
    /* STEP 3: CLOSING SXI THREAD                                       */
    /********************************************************************/

    /* Service status is checked under write_lock. So, change it under the same lock as well */
    LOCK(write_mutex);
    /* service is now stopping */
    status.service = SXM_SERVICE_STOPPING;
    status.substate = SXM_SUBS_UNKNOWN;
    UNLOCK(write_mutex);

    /* Is SXI Layer still running ? */
    if  (SXI_STOP_MSG_TYPE != msg.msgType) {

        /************************************/
        /*  EXIT DUE TO FAILURE - IO ERROR  */
        /************************************/
        /* YES - SXI layer still running.
        since it is out of the while loop for processing 
        SXI messages from SXM Module, then there is ERROR */
        (*sxi_callback)(SXM_SXI_CALLBACK_ERROR, SXM_E_RESET);

        /* was the higher layer expecting an response or indication ? */
        if  ((0 != expected_response) || (0 != expected_indication)) {
            timeout = 1;
            /* count the timeouts */
            ++sxiStat.cmd_timeouts;
            sindtimeout = stimeout = squeuetimeout = 0;
            expected_response = 0; 
            expected_indication = 0;
            sxm_sem_post(&semvar);
        }
    }

    /* release associated resources */
    sxi_release();

    /* exit the SXI thread */
    return;
}


/*******************************************************************************
*
* Function    :  sxi_init
*
* Description : Initialize the SXI static data 
*
* Parameters  : none
*
* Returns     : none
*
*******************************************************************************/

static void sxi_init(void) {

    /***************************************/
    /*  CHANNEL SELECT CONFIGURATION DATA  */
    /***************************************/
    /* set the channel configuration data to default values */
    /* Feature Control - (deprecated) */
    chan_select_cfg.FeatureControl = 0;
    
    /* Playpoint - (where track begins when playing) */ 
    chan_select_cfg.PlayPoint = SXI_ADV_IR_PLAY_AT_LIVE;
    
    /* PlaySeconds - (number of seconds to scan) */
    chan_select_cfg.PlaySeconds = PLAY_SEC_DEFAULT; 

    /* ChannelScanInclude - (group of channel to include in scan) */
    chan_select_cfg.ChannelScanInclude = (SXI_SMT_FAV_INCLUDE | SXI_INC_LIST_INCLUDE);

    /* ChannelScanExclude - (group of channel to exclude from scan) */   
    chan_select_cfg.ChannelScanExclude = SXI_EXC_LIST_EXCLUDE;


    /***************************************/
    /*  SMART FAVORITE LIST                */
    /***************************************/
    smart_fav_list.SidCount = 0;
    memset(smart_fav_list.SidList,0,sizeof(smart_fav_list.SidList));

    /**************************************/
    /*  AUDIO MUTE STATUS                 */
    /**************************************/
    mute_status = SXI_MUTE_AUDIO;

    /* Wipe out statistics */
    memset(&sxiStat, 0, sizeof(sxiStat));

    return;
}

/***************************************************************************//**
* Performs required actions rights after the SXi is stared
* \param[in] startParam initial start param if needed. \p NULL means no actions
*                       needed during the start
* \return SXM_E_OK for successful, else failure code
*
*******************************************************************************/
static int sxi_prerequisites(const SXiStartParam *startParam) {
    int rc;
    switch (0) { default: {
        rc = sxm_sxi_volume(startParam->volume);
        if (rc != SXM_E_OK) {
            ERROR_PKT("Failed to set volume %d, rc=%d", (int)startParam->volume, rc);
            break;
        }
        rc = sxm_sxi_tone(startParam->bass, startParam->treble);
        if (rc != SXM_E_OK) {
            ERROR_PKT("Failed to set bass %d and treble %d, rc=%d",
                (int)startParam->bass, (int)startParam->treble, rc);
            break;
        }
        rc = sxm_sxi_equalizer((INT8*)&startParam->equ[0]);
        if (rc != SXM_E_OK) {
            ERROR_PKT("Failed to set equalizer, rc=%d", rc);
            break;
        }
        rc = sxm_sxi_tune(SXI_USE_SID_TO_TUNE, startParam->sid, 0,
                          startParam->overrides, SXI_I2S_PATH_ENABLED);
        if (rc != SXM_E_OK) {
            ERROR_PKT("Failed to perform initial tune to sid=%d, overrides=%d",
                startParam->sid, startParam->overrides);
            break;
        }
        rc = sxm_sxi_mute(startParam->mute);
        if (rc != SXM_E_OK) {
            ERROR_PKT("Failed to (un)mute by value %d, rc=%d",
                (int)startParam->mute, rc);
        }
    }}
    return rc;
}

/***************************************************************************//**
* This function starts the SXI thread
* \param[in] callback the callback to report events from the SXI layer.
*                     the callback function will be invoked with two parameters
*                     which are the callback type (first parameter) and the
*                     callback parameter (second parameter).This parameters
*                     report status of the SXI layer.
* \param[in] startParam initial start param if needed. \p NULL means no actions
*                       needed during the start
* \param[in] debugLevel level of debugging
*
* \return SXM_E_OK for successful, else failure code
*
*******************************************************************************/

int sxm_sxi_start(void (*callback)(int, int), const SXiStartParam *startParam, int debugLevel) {

    SXMSem_t init_var;
    int rc;
    SXMStatus sxmstatus;
    BOOL bStopRequired = FALSE;
    SXMSdkConfig config;

    /* save the debugging level information */
    sxm_sxi_debug_level = (uint)debugLevel;

    ENTER_START_API(debugLevel,
                    "(callback: %p, debugLevel: %d)",
                    callback, debugLevel);

     /* It is mandatory two other services or modules are started before SXI layer.
         1. SDK must be started 
         2. Link layer must be started */
    /* lets check if the SDK has been started */
    if((sxm_sdk_status(&sxmstatus) != SXM_E_OK) || (sxmstatus.service !=  SXM_SERVICE_OK)) {
        ERROR_API("SDK not started");
        LEAVE_START_API(debugLevel, "%s",
                        sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    /* callback function pointer verification */
    if (callback == NULL) {
        ERROR_API("NULL callback");
        LEAVE_START_API(debugLevel, "%s",
                        sxm_sdk_format_result(SXM_E_FAULT));
        return SXM_E_FAULT;
    }

    /* Is the SXI layer started or in the progress starting ? */
    if  (status.service != SXM_SERVICE_STOPPED) {
        /* NO - SXI layer previously started, cannot restart */
        ERROR_API("Inappropriate state: %d)", status.service);
        LEAVE_START_API(debugLevel, "%s",
                        sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    /* Request the config */
    rc = sxm_sdk_get_config(&config);
    if (rc != SXM_E_OK) {
        ERROR_API("Failed to read config");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
        return rc;
    }

    /* Initialized globals */
    rc = sxm_sxi_global_start(FALSE);
    if (rc != SXM_E_OK) {
        /* error in initializing the global */
        return rc;
    }

#if SXM_USE_WBMD
    MRefDisabled = (startParam != NULL) ? startParam->disableMRefs : FALSE;
#endif

    /* If the caller doesn't want to make an initial tune, just load what
     * we've got from the persistent storage and continue.
     */
    if (startParam != NULL && startParam->sid == 0) {
        startParam = NULL;
    }

    if (startParam == NULL) {
        /* get the extended Metadata parameters from the flash media (SXI Cfile) */ 
        rc = sxm_sxi_global_start(TRUE);
        if (rc != SXM_E_OK) {
            /* error in opening the Cfile with the extended metadata */
            return rc;
        }
    }

    sxm_link_set_debug(debugLevel);

    rc = sxm_link_init(sxm_sdk_get_device_path(),
        ((config.flags & SXM_SDK_CONFIG_UART_SPEED) ? config.UARTBaudRate : SXM_LNK_BAUD_INDEX));
    if (rc != SXM_E_OK) {
        ERROR_API("Link init failed (rc=%d)", rc);

        sxm_sxi_global_stop();

        LEAVE_START_API(debugLevel, "%s",
                        sxm_sdk_format_result(rc));
        return rc;
    }

    /* initialize the sxi data (channel configuration settings) */
    sxi_init();

    /* initialize SXI layer parameters like the callback function pointer (cb) 
    and change SXI state to ACTIVE */
    sxi_callback = callback;

    /* SXM Module initialization or power up semaphore. Need to wait
    for SXM Module to complete power up or start up sequence */
    sxm_sem_init(&init_var, 0);

    if (SXM_E_OK == rc) {
        rc = sxm_queue_create(&mq, SXI_MSG_QUEUE_SIZE, &qmutex,
                              SXM_QUEUE_RESERVE_ADAPTIVE, SXI_QUEUE_NAME,
                              &sxm_sxi_debug_level);
        if (SXM_E_OK != rc) {
            ERROR_API("Queue creation failed (rc=%d)", rc);
            rc = SXM_E_RESOURCE;
        }
    }

    if (SXM_E_OK == rc) {
        rc = sxm_link_subscribe(LNK_MSG_PAYLOAD_TYPE, &radio, sxi_link_layer_callback, &mq);
        if ((rc != SXM_E_OK) || (0 == radio)) {
            ERROR_API("Link MSG subscribe failed (rc=%d)", rc);
            rc = SXM_E_PIPE;
        }
        else {
            rc = sxm_link_subscribe(SXI_CONTROL_PAYLOAD_TYPE, &radio, sxi_sxi_layer_callback, &mq);
            if (rc != SXM_E_OK) {
                ERROR_API("Link CONTROL subscribe failed (rc=%d)", rc);
                rc = SXM_E_PIPE;
            }
        }
    }

    if (SXM_E_OK == rc) {
        /* create the SXI thread */
        rc = sxm_result_from_pal_result(sxm_thread_create(&pid, &gThreadAttrs, &sxi_thread, &init_var));
        if (SXM_E_OK == rc) {
            /* waiting to complete the SXM Module start up sequence */
            sxm_sem_wait(&init_var);

            /* Was the service stopped before it was started by the abort 
            API ? */
            if (status.service != SXM_SERVICE_OK) {
                ERROR_API("Init failed");
                /* need to reset SXe due to failure to establish 
                 * SXM link with SXM Module */
                rc = SXM_E_RESET;
            }
            /* At this point we can do the tune if the callers asked about
             * that by providing corresponding parameter
             */
            else if (startParam != NULL) {
                rc = sxi_prerequisites(startParam);
                if (rc != SXM_E_OK) {
                    ERROR_API("Failed to meet prerequisites, rc=%d", rc);
                }
                else {
                    /* get the extended Metadata parameters from
                    * the flash media (SXI Cfile)
                    */
                    rc = sxm_sxi_global_start(TRUE);
                    if (rc != SXM_E_OK) {
                        ERROR_API("Failed to init global storage, rc=%d", rc);
                    }
                }
                /* At this point SXI is up-and-running, thus, in case of an error
                 * the SXi shutdown procedure shall be done prior the function
                 * exit
                 */
                if (rc != SXM_E_OK) {
                    bStopRequired = TRUE;
                }
            }
            else {
                DEBUG_API("All set, continue");
            }
        }
    }

    if (rc != SXM_E_OK) {
        if (bStopRequired == TRUE) {
            /* do the abort as requested */
            sxm_sxi_stop();
        }
        else if (rc == SXM_E_RESET) {
            /* wait for the SXI thread to finish */
            sxm_thread_join(pid);
        }
        else {
            /* release associated resources */
            sxi_release();
        }
    }

    sxm_sem_destroy(&init_var);

    LEAVE_START_API(debugLevel, "%s",
                    sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_sxi_status
*
* Description : This function reports the status of the SXI Thread.
*
*
* Parameters  : None
*
*
* Returns     : sxi_state :     whether SXI thread is running or not (1 for running)
*
*******************************************************************************/

int sxm_sxi_status(SXMStatus *ret) {

    /* ret parameter verification */
    if (ret == NULL) {
        return SXM_E_FAULT;
    }
    
    /* copy over the status of the sxi thread */
    *ret = status;

    /* report back if the audio thread is running or not */
    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    :  sxm_sxi_stop
*
* Description : This function stops the SXI Thread 
*
*
* Parameters  : None
*
*
* Returns     : rc  -       0 for successful, else failure code
*
*******************************************************************************/

int sxm_sxi_stop(void) {

    int rc = SXM_E_OK;
    int st = 0;
    uint debugLevel;

    ENTER_API("");

    st = status.service;
    /* Is the SXI layer in the RUNNING state ? */
    if  (st != SXM_SERVICE_OK) {
        if (st == SXM_SERVICE_STOPPING) {
            /* NO - SXI layer is stopping, wait for the SXI thread to finish and exit */
            sxm_thread_join(pid);
            LEAVE_API("%s", sxm_sdk_format_result(SXM_E_OK));
            return SXM_E_OK;
        } else {
            /* NO - SXI layer has been previously stopped, do not restop */
            ERROR_API("Inappropriate state: %d)", st);
            LEAVE_API("%s", sxm_sdk_format_result(SXM_E_STATE));
            return SXM_E_STATE;
        }
    }

    debugLevel = DEBUG_VAR;

    /* Is the SXM Module powered up ? */
    /* Is the connection open to the radio driver ? */
    if((sxm_module_pwr_status == SXI_PWR_MODE_UP) && (radio != 0)) {
        
        /* power down the SDAR module */
        /* initialize with the expected SXI response to the command */
        sxi_external_init(SXI_PWR_MODE_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

        /* Stop activity timer to prevent inappropriate connection loss detection */
        sxm_link_loss_detection_enable(FALSE);

        /* transmit the command and wait for the Power Mode Indication  */
        sindtimeout = SXI_PWR_MODE_IND_DOWN_TIMEOUT;

        /* transmit the command and wait for the power mode indication */
        sxi_external_execW(sxi_prepare(SXI_PWRMODE,++tid,SXI_PWR_MODE_DOWN),SXI_PWR_MODE_IND);
        
    }

    /* stop the SXI thread from receiving data from the SXM Module */
    sxm_queue_put(&mq, NULL, SXI_STOP_MSG_TYPE, 0, MSG_PRIO_HIGH);

    /* wait for the SXI thread to finish */
    sxm_thread_join(pid);

    LEAVE_START_API(debugLevel, "%s",
                    sxm_sdk_format_result(rc));

    /* successfully stopped the SXI thread and it is no longer running */
    return rc;
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_abort
*
* Description : This function stops the SXI thread with minumum delays 
*
*
* Parameters  : None
*
*
* Returns     : rc  -       0 for successful, else failure code
*
*******************************************************************************/

int sxm_sxi_abort(void) {

    int rc = SXM_E_OK;
    int st = 0;
    uint debugLevel;

    ENTER_API("");

    st = status.service;
    /* Is the SXI layer running? */
    if  (st != SXM_SERVICE_OK) {
        /* NO - SXI layer previously stop */
        if (st == SXM_SERVICE_STOPPING) {
            /* NO - SXI layer is stopping, wait for the SXI thread to finish and exit */
            sxm_thread_join(pid);
            LEAVE_API("%s", sxm_sdk_format_result(SXM_E_OK));
            return SXM_E_OK;
        } else {
            ERROR_API("Inappropriate state: %d)", st);
            LEAVE_API("%s", sxm_sdk_format_result(SXM_E_STATE));
            return SXM_E_STATE;
        }
    }

    debugLevel = DEBUG_VAR;

    /* stop the SXI thread from receiving data from the SXM Module */
    sxm_queue_put(&mq, NULL, SXI_STOP_MSG_TYPE, 0, MSG_PRIO_HIGH);

    /* wait for the SXI thread to finish */
    sxm_thread_join(pid);

    LEAVE_START_API(debugLevel, "%s",
                    sxm_sdk_format_result(rc));

    /* successfully stopped the SXI thread and it is no longer running */
    return rc;
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_set_dsi_callback
*
* Description : This function stores a callback DSI function pointer. When a DSI 
*               SXI command is received, then the SXI thread calls the callback 
*               function which will process the DSI SXI command. 
*
*
* Parameters  : DSI -           data service identifier 
*               cb -            callback function.
*               arg -           callback function argument
*
*
* Returns     : rc -           SXM_E_OK for successful, else failure code
*
*******************************************************************************/

int sxm_sxi_set_dsi_callback(int dsi, void (*cb)(int, int, void*), void *arg) {
    SXMResultCode rc;
    /* DSI parameter verification */
    if ((dsi < SXI_DSI_MIN_NUM) || (dsi > SXI_DSI_MAX_NUM)) {
        rc = SXM_E_INVAL;
    }
    else {
        SXMSxiDsiCallbackStruct *pDsiCb = &dsi_callback[dsi];
        LOCK(dsi_callback_mutex);
        pDsiCb->cb = cb;
        pDsiCb->arg = arg;
        if (dsi_callback_max < dsi) {
            dsi_callback_max = dsi;
        }
        /* If at this moment the SXi is up and running the service
         * has the connection to proceed
         */
        if ((cb != NULL) && (status.service == SXM_SERVICE_OK)) {
            cb(SXM_CALLBACK_CONN_READY, dsi, arg);
        }
        UNLOCK(dsi_callback_mutex);
        rc = SXM_E_OK;
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_sxi_power
*
* Description : The Host sends the Power Mode Command to power down the
*               Module with the required persistent parameter settings.
*               A normal power down (PowerMode=0) stores current values of 
*               persistent parameters to NVM.  A factory default power down 
*               (PowerMode=1) clears all persistent parameters to their factory 
*               default values.
*
*
* Parameters  : Powermode -         Selecting the SXM Module power down mode. 
*                                   A normal power down (PowerMode=0) stores current
*                                   values of persistent parameters to NVM.  A factory 
*                                   default power down (PowerMode=1) clears all persistent
*                                   parameters to their factory default values.
*
*
* Returns     : rc  -           0 for successful, else failure code
*
*******************************************************************************/

int sxm_sxi_power(int PowerMode) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    /* PowerMode parameter verification */
    if((PowerMode < SXI_PWR_MODE_MIN_NUM) || (PowerMode > SXI_PWR_MODE_MAX_NUM))
        return SXM_E_INVAL;

    /* save the requested powered down mode */
    sxm_module_requested_pwr_status = PowerMode;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_PWR_MODE_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* Is it just enter or exit the low power mode ? */
    if((PowerMode == SXI_PWR_ENTER_LOW_POWER) || (PowerMode == SXI_PWR_EXIT_LOW_POWER)) {
        /* Stop/Start activity timer  */
        sxm_link_loss_detection_enable((PowerMode == SXI_PWR_ENTER_LOW_POWER) ? FALSE : TRUE);

        /* transmit the command and wait for the Power Mode Indication  */
        sindtimeout = 0;

        /* JUST ENTERING AND EXITING LOW POWER MODE - No need to wait for indication */
        /* transmit the command and do NOT wait for the Power Mode Indication  */
        return sxi_external_exec(sxi_prepare(SXI_PWRMODE,++tid,PowerMode));
    }
    else {
        /* Stop activity timer to prevent inappropriate connection loss detection */
        sxm_link_loss_detection_enable(FALSE);

        /* transmit the command and wait for the Power Mode Indication  */
        sindtimeout = (PowerMode == SXI_PWR_FACTORY_DEFAULT) ?
            SXI_PWR_MODE_IND_FACTORY_TIMEOUT : SXI_PWR_MODE_IND_DOWN_TIMEOUT;

        return sxi_external_execW(sxi_prepare(SXI_PWRMODE,++tid,PowerMode),SXI_PWR_MODE_IND);
    }
}

/*******************************************************************************
*
* Function    :  sxm_sxi_chan_attrib_cfg
*
* Description : The Host calls the sxm_sxi_chan_attrib_cfg to set and 
*               clear Host configurable channel attribute flags.
*
*
* Parameters  : AttributeChangeType -   channel attribute to apply (SXI_ATTRIBUTE_APPLY_SKIP,
*                                       SXI_ATTRIBUTE_APPLY_LOCK, SXI_ATTRIBUTE_SCAN_EXCLUDE)
*               sdiv -                  A fixed 384 bit field that represents each SID, 
*                                       setting the bit applies the attribute.
*
*
* Returns     : rc  -                   0 for successful, else failure code
*
*******************************************************************************/

int sxm_sxi_chan_attrib_cfg(int AttributeChangeType, uint *sidv) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* AttributeChangeType parameter verification */
    if((AttributeChangeType < SXI_ATTRIBUTE_CHANGE_MIN_NUM) ||(AttributeChangeType > SXI_ATTRIBUTE_CHANGE_MAX_NUM))
        return SXM_E_INVAL;

    /* sidv parameter verification */
    if(sidv == NULL)
        return SXM_E_FAULT;
    
    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_CHAN_ATTRIB_CFG_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* SIDV size is 12 * 4 bytes = 48 bytes which present a bit field of 384 bits */
    vector_size = 12;
    
    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_CHATTR, ++tid, AttributeChangeType, sidv));
}

/*******************************************************************************
*
* Function    :  sxm_sxi_chan_attrib_list
*
* Description :The Host calls Channel Attribute List Command to set and clear
*              Host configurable channel attributes when an ordered list is appropriate.
*
*
* Parameters  : AttributeChangeType -   channel attribute.
*               count -                 number of SIDs in the list.
*               sids -                  a pointer to the list of SIDs.
*
*
* Returns     : rc  -                   0 for successful, else failure code
*
*******************************************************************************/

int sxm_sxi_chan_attrib_list(int AttributeChangeType, int count, const ushort *sids) {

    int rc; 
    int i; 
    
    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    /* Attribute Type parameter verification */
    if(((AttributeChangeType < SXI_ATTRIBUTE_APPLY_MIN_NUM) ||
        (AttributeChangeType > SXI_ATTRIBUTE_APPLY_MAX_NUM)) ||
        ((AttributeChangeType >= SXI_ATTRIBUTE_APPLY_RESERVED03) && 
        (AttributeChangeType <= SXI_ATTRIBUTE_APPLY_RESERVED31)) ||
        ((AttributeChangeType >= SXI_ATTRIBUTE_APPLY_RESERVED33) && 
        (AttributeChangeType <= SXI_ATTRIBUTE_APPLY_RESERVED63)))
        return SXM_E_INVAL;

    /* count parameter verification */
    if((count < 0)|| (count > SXI_SP_MAX_SID))
        return SXM_E_INVAL;

    /* sids parameter verification */
    if((count != 0) && (sids == NULL))
        return SXM_E_FAULT;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_CHAN_ATTRIB_LIST_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* transmit the command */
    rc =  sxi_external_exec(sxi_prepare(SXI_CHATTRLIST, ++tid, AttributeChangeType, count, sids));

    if((rc == SXM_E_OK) && (AttributeChangeType == SXI_ATTRIBUTE_APPLY_SMART_FAVORITE)) {
        /* lets save the smart favorite list */
        smart_fav_list.SidCount = count;
       for(i = 0; i < count; i++)
           smart_fav_list.SidList[i]= *(sids + i);
     }

    return rc; 
}

/*******************************************************************************
*
* Function    :  sxm_sxi_time
*
* Description :The Host calls Time Configure Command to
*              configure the SXM Module's processing of time.
*
*
* Parameters  : TimeZone -  selection of the local time zone and associated SXM Module 
*                           applied UTC to local time adjustments.
*               DSTObs -    selection of the DST correction option specifying if the 
*                           SXM Module should automatically correct the local time for DST 
*
*
* Returns     : rc  -       0 for successful, else failure code
*
*******************************************************************************/

int sxm_sxi_time(int TimeZone, int DSTObs) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* TimeZone parameter verification */
    if((TimeZone > SXI_TIME_ZONE_MAX_NUM) && (TimeZone != SXI_UTC_TIME_ZONE))
        return SXM_E_INVAL;

    /* DSTObs parameter verification */
    if(DSTObs > SXI_DST_OBS_MAX_NUM)
        return SXM_E_INVAL;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_TIME_CFG_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_TIME, ++tid, TimeZone, DSTObs));
}

/*******************************************************************************
*
* Function    :  sxm_sxi_package
*
* Description : The Host sends the Package Command to query, 
*               select or validate the subscription package in a Module that has
*               multiple factory activation packages.
*
*
* Parameters  : Option       -  Command option indicating the Factory Activation Package 
*                               action to be performed.
*               PkgIndex     -  Index of the selected package.
*
*
* Returns     : rc  -           0 for successful, else failure code
*
*******************************************************************************/

int sxm_sxi_package(int Option, int PkgIndex) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* Option parameter verification */
    if(Option > SXI_FA_OPTION_MAX_NUM)
        return SXM_E_INVAL;

    /* Package Index parameter verification */
    if(PkgIndex > SXI_FA_PKGINDEX_MAX_NUM)
        return SXM_E_INVAL;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_FA_PKG_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_PKG, ++tid, Option, PkgIndex));
}

/*******************************************************************************
*
* Function    :  sxm_sxi_chan_select_cfg
*
* Description : The Host sends the Channel Select Configuration Command to the SXM Module to 
*               specify how the Module should handle channel selection and scanning. 
*
*
* Parameters  : FeatureControl  -       This parameter is depreciated and thus ignored by the SXM Module
*               PlayPoint   -           Controls where a track begins playing for channel selection and channel scan.
*               PlaySeconds -           Number of seconds to play a scan item before going to the next.
*               ChannelScanInclude -    Channel groups to be included in Scan.
*               ChannelScanExclude -    Channel groups to be excluded from Scan.
*
*
* Returns     : rc  -                   0 for successful, else failure code
*
*******************************************************************************/

int sxm_sxi_chan_select_cfg(int FeatureControl, int PlayPoint, int PlaySeconds, int ChannelScanInclude, int ChannelScanExclude) {

    int rc; 
    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* PlayPoint parameter verification */
    if((PlayPoint < SXI_PLAYPOINT_MIN_NUM) || (PlayPoint > SXI_PLAYPOINT_MAX_NUM))
        return SXM_E_INVAL;

    /* PlaySeconds parameter verification */
    if((PlaySeconds < PLAY_SEC_MIN) || (PlaySeconds > PLAY_SEC_MAX))
        return SXM_E_INVAL;
    
    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_CHAN_SELECT_CFG_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* transmit the command */
    rc =  sxi_external_exec(sxi_prepare(SXI_CHSELECT, ++tid, FeatureControl, PlayPoint, PlaySeconds,
                    ChannelScanInclude, ChannelScanExclude));

    /* was the command successfully transmitted ? */
    if(rc == SXM_E_OK) {
        /* YES -- save the channel configuration information for later use */
        chan_select_cfg.FeatureControl = FeatureControl;
        chan_select_cfg.PlayPoint = PlayPoint;
        chan_select_cfg.PlaySeconds = PlaySeconds; 
        chan_select_cfg.ChannelScanInclude = ChannelScanInclude;
        chan_select_cfg.ChannelScanExclude = ChannelScanExclude;
   }
    
    return rc; 
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_status_mon
*
* Description : The Host sends the Status Monitor Command to enable or disable
*               the monitoring of Host specified status items. By default, all status
*               monitors are disabled. 
*
*
* Parameters  : MonitorChangeType -     Type of change to be made to the list of status monitors (ENABLE,DISABLE..) 
*               StatusListCnt -         Count of the number of status monitor items specified in StatusMonitorItem field.
*               StatusMonitorItem -     A list of status monitor IDs which are to be enabled or disabled 
*                                       based on the value of the MonitorChangeType field. 
*
* Returns     : rc  -                   0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_status_mon(int MonitorChangeType, int StatusListCnt, byte *StatusMonitorItem) {
    int rc;

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* MonitorChangeType parameter verification */
    if((MonitorChangeType < SXI_MONITOR_CHANGE_TYPE_MIN_NUM) ||
       (MonitorChangeType > SXI_MONITOR_CHANGE_TYPE_MAX_NUM))
    {
        return SXM_E_INVAL;
    }

    /* Is it disable all Monitor ? */
    if (MonitorChangeType == SXI_MONITOR_ALL_DISABLED) {

        /* For ALL DISABLED, StatusListCnt parameter should be zero */
            StatusListCnt = 0;
    }
    else {

        /* StatusListCnt parameter verification */
        if ((StatusListCnt < SXI_STATUS_LIST_CNT_MIN_NUM) || (StatusListCnt > SXI_STATUS_LIST_CNT_MAX_NUM))
            return SXM_E_INVAL;

        /* StatusMonitorItem verification */
        if (StatusMonitorItem == NULL)
            return SXM_E_FAULT;
    }

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_STATUS_MON_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* transmit the command */
    rc = sxi_external_exec(sxi_prepare(SXI_SMON, ++tid, MonitorChangeType,
                                       StatusListCnt, StatusMonitorItem));

    /* invalidate SXe SXi storage for disabled items */
    if ((rc == SXM_E_OK) && (MonitorChangeType == SXI_MONITOR_DISABLED)) {
        sxm_sxi_update_smon_invalidate(StatusListCnt, StatusMonitorItem);
    }
    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_sxi_feature_mon
*
* Description : The Host sends the Feature Monitor Command to control 
*               the operation of selected monitors. 
*
*
* Parameters  : MonitorOperation -      Scope of operation to be allowed for the list of monitors 
*                                       specified in the FeatureMonitorID field.(LIMITED, FULL)
*               FeatureListCnt -        Count of the number of monitors specified in FeatureMonitorID field. 
*               FeatureMonitorID -      A list of monitor IDs which are to be enabled or disabled based
*                                       on the value of the MonitorOperation field.
*
*
* Returns     : rc  -                   0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_feature_mon(int MonitorOperation, int FeatureListCnt, byte *FeatureMonitorID) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* MonitorOperation parameter verification */
    if(MonitorOperation > SXI_MONITOR_OP_MAX_NUM)
        return SXM_E_INVAL; 

        /* FeatureMonitorID parameter verification */
    if((MonitorOperation != SXI_MONITOR_OP_LIMIT_ALL) && (FeatureMonitorID == NULL))
        return SXM_E_FAULT;

    /* FeatureListCnt parameter verification */
    if((FeatureListCnt < 0) || (FeatureListCnt > SXI_MONITOR_FEATURE_LIST_MAX_NUM))
        return SXM_E_INVAL; 

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_FEATURE_MON_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_FMON, ++tid, MonitorOperation, FeatureListCnt, 
                    FeatureMonitorID));
}

/*******************************************************************************
*
* Function    :  sxm_sxi_ping
*
* Description : The Host sends the Ping Command to check the status of 
*               the SXi control message layer to message layer path.
*
* Parameters  : NONE
*
*
* Returns     : rc  - 0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_ping(void) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_PING_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_PING, ++tid));
}

/*******************************************************************************
*
* Function    :  sxm_sxi_chan_browse
*
* Description : The Host sends the Channel Browse Command to request
*               information from the Module about a specific channel, without tuning 
*               to the channel.
*
*
* Parameters  : BrowseType -    Indicates the type of channel browse 
*                               that is to be made (by SID, By Channel number, ..).
*               ChanIDorSID -   Channel Identifier (ChanID) or Service ID (SID) 
*                               depending on BrowseType.
*               CatID -         Category Identifier.
*               Overrides -     Overrides channel browsing limits defined by channel attribute filters.
*
*
* Returns     :rc  -            0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_chan_browse(int BrowseType, int ChanIDorSID, int CatID, int Overrides) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* BrowseType parameter verification */
    if((BrowseType < SXI_BROWSE_TYPE_MIN_NUM) || (BrowseType > SXI_BROWSE_TYPE_MAX_NUM))
        return SXM_E_INVAL;

     /* ChanIDorSID parameter verification */
     if((BrowseType == SXI_BROWSE_FIRST_CHAN_NEXT_CAT) || (BrowseType == SXI_BROWSE_FIRST_CHAN_PREV_CAT)) {

       /* ChanIDorSID is reserved, default to zero */
       ChanIDorSID = 0;
     }
     else {
        /* ChanIDorSID parameter verification 1 */
        if(ChanIDorSID < SXI_CHANIDORSID_MIN_NUM)
            return SXM_E_INVAL;
        /* ChanIDorSID parameter verification 2 -- Absolute SID selection -  MAX SID */
        if((BrowseType == SXI_BROWSE_BY_SID) && (ChanIDorSID > SXI_SP_MAX_SID))
           return SXM_E_INVAL;
        /* ChanIDorSID parameter verification 3 - MAX CHANID */
        if (ChanIDorSID > SXI_SP_MAX_CHANID)
           return SXM_E_INVAL;
    }

     /* CATID parameter verification */
     if((BrowseType == SXI_BROWSE_BY_SID) || (BrowseType == SXI_BROWSE_BY_CHANID)){

         /* CATID is reserved */
         CatID = 0;
     }
     else {
         /* CATID parameter verification for category browse types (next cat, prev cat,..etc) */
         if((CatID < SXI_CATID_MIN_NUM) || ((CatID != SXI_CATID_ALL_NUM) && (CatID > SXI_CATID_MAX_NUM)))
             return SXM_E_INVAL;
     }

    /* override parameter verification */
    if(Overrides & ~SXI_OVERRIDE_MASK)
        return SXM_E_INVAL;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_CHAN_BROWSE_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* indication wait timeout */
    sindtimeout = SXI_CHAN_BROWSE_IND_TIMEOUT;

    /* transmit the command and wait for the channel browse indication */
    return sxi_external_execW(sxi_prepare(SXI_CHBROWSE, ++tid, BrowseType, ChanIDorSID, CatID, Overrides),
            SXI_CHAN_BROWSE_IND);
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_usercat_cfg
*
* Description : The Host sends the User Category Configure Command to
*               define the channels to be assigned to a Host defined custom User Category.
*
*
* Parameters  : CatID -         ID number of the User Category to be added or updated or deleted.
*               CategoryName -  Name of the category, provided as a null-terminated string of characters.
*               SID -           A 384-bit bitfield defining Service Identifiers to be included 
*                               in custom User Category.
*
*
* Returns     : rc  -           0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_usercat_cfg(int CatID , char *CategoryName, uint *SIDV) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* CATID parameter verification */
    if((CatID < SXI_USER_CATID_MIN_NUM) || (CatID > SXI_USER_CATID_MAX_NUM))
        return SXM_E_INVAL; 

    /* CategoryName parameter verification */
    if(CategoryName == NULL)
        return SXM_E_FAULT;

    /* SIDV parameter verification */
    if(SIDV == NULL)
        return SXM_E_FAULT;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_USER_CAT_CFG_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* SIDV size is 12 * 4 bytes = 48 bytes which present a bit field of 384 bits */
    vector_size = 12;

    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_USERCAT, ++tid, CatID, CategoryName, SIDV));
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_tune
*
* Description :The Host sends the Channel Select Command to request the Module to
*               tune to a specified channel. 
*
*
* Parameters  : SelectionType -Indicates the type of channel selection that is to be made.
*               ChanIDorSID -  Channel Identifier (ChanID) or Service ID (SID).
*               CatID -        Category Identifier.
*               Overrides -    Overrides channel selection limits defined by channel attribute filters.
*               Routing -      Specifies the audio routing path for the selected channel to be the 
*                              I2S Audio Path, a Recorded Channel path or both.
*
*
* Returns     : rc  -           0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_tune(int SelectionType, int ChanIDorSID, int CatID, int Overrides, int Routing) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* SelectionType parameter verification */
    if((SelectionType < SXI_SELECTIONTYPE_MIN_NUM) || (SelectionType > SXI_SELECTIONTYPE_MAX_NUM))
        return SXM_E_INVAL;

    /* ChanIDorSID parameter verification 1 -- Absolute SID selection -  MAX TUNE MIX */
    if((SelectionType == SXI_USE_SID_TO_TUNE) && 
        ((ChanIDorSID < SXI_CHANIDORSID_MIN_NUM) ||
         ((ChanIDorSID > SXI_SP_MAX_SID) && (ChanIDorSID < SXI_SP_MIN_TUNEMIXID)) ||
         (ChanIDorSID > SXI_SP_MAX_TUNEMIXID)))
       return SXM_E_INVAL;
    /* ChanIDorSID parameter verification 2 -Absolute Channel selection - MAX TUNE MIX */
    if((SelectionType == SXI_USE_CHAN_TO_TUNE) && 
            ((ChanIDorSID < SXI_CHANIDORSID_MIN_NUM) ||
             ((ChanIDorSID > SXI_SP_MAX_CHANID) && (ChanIDorSID < SXI_SP_MIN_TUNEMIXID)) ||
             (ChanIDorSID > SXI_SP_MAX_TUNEMIXID)))
       return SXM_E_INVAL;
    /* ChanIDorSID parameter verification 3 - Category Up and Down selection -  MAX CHANID*/
    if(((SelectionType == SXI_CAT_UP_TUNE) || (SelectionType == SXI_CAT_DWN_TUNE)) && 
            ((ChanIDorSID < SXI_CHANIDORSID_MIN_NUM) || (ChanIDorSID > SXI_SP_MAX_CHANID)))
       return SXM_E_INVAL;
    /* ChanIDorSID parameter verification 4 - Bulletin Event or Flash Event */
    if(((SelectionType == SXI_PLAY_BULLETIN) || (SelectionType == SXI_FLASH_EVENT)) && 
            ((ChanIDorSID < SXI_CHANIDORSID_MIN_NUM) || (ChanIDorSID > SXI_CHANIDORSID_MAX_NUM)))
        return SXM_E_INVAL;

    /* CATID parameter verification */
    if((SelectionType == SXI_CAT_UP_TUNE) || 
       (SelectionType == SXI_CAT_DWN_TUNE) || 
       (SelectionType == SXI_SCAN_CHAN_IN_CATID)) {

         if((CatID < SXI_CATID_MIN_NUM) || ((CatID != SXI_CATID_ALL_NUM) && (CatID > SXI_CATID_MAX_NUM)))
             return SXM_E_INVAL;
     }

    /* Overrides parameter verification */
     if(Overrides & ~SXI_OVERRIDE_MASK)
         return SXM_E_INVAL;

    /* Routing parameter verification */
     if(Routing & ~SXI_ROUTING_MASK)
         return SXM_E_INVAL;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_CHAN_SELECT_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* Is the SelectionType set  to content scan criteria or set music only content criteria ? */
    if((SelectionType != SXI_SCAN_CONTENT_CRITERIA_REPORT) && 
        (SelectionType != SXI_SCAN_MUSIC_ONLY_CRITERIA))
    {
        /* for these selection type there is no channel indication transmitted 
        hence do not wait for channel indication */
        /* initialize the tuned channel information */
        sxm_sxi_tune_init();
    }

    /* transmit the command and wait for the channel selection response */
    return sxi_external_exec(sxi_prepare(SXI_TUNE, ++tid, SelectionType, 
        ChanIDorSID, CatID, Overrides, Routing));
}

/*******************************************************************************
*
* Function    :  sxm_sxi_extmon
*
* Description : The Host sends the Extended Metadata Monitor Command to 
*               initiate or terminate reporting of extended metadata. 
*
*
* Parameters  : MonitorSelection -  Indications which Extended Metadata Monitor 
*                                   is being controlled by this command.
*               MonitorChangeType - Type of change to be made to this 
*                                   Extended Metadata Monitor (ENABLE or DISABLE)
*               ExtMetadataCnt -    Number of values in the following EMI list.
*               EMI -               A list of Extended Metadata Identifiers for 
*                                   each extended metadata value to be monitored.  
*
*
* Returns     : rc  -               0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_extmon(int MonitorSelection, int MonitorChangeType, int ExtMetadataCnt, ushort *EMI) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* MonitorChangeType parameter verification */
    if((MonitorChangeType < SXI_MONITOR_CHANGE_TYPE_MIN_NUM) || (MonitorChangeType > SXI_MONITOR_CHANGE_TYPE_MAX_NUM))
        return SXM_E_INVAL; 

    /* For MonChangeType=1 (Enabled) and For MonChangeType=0 (Disable), other fields need validation. */
    if((MonitorChangeType == SXI_MONITOR_ENABLED) || (MonitorChangeType == SXI_MONITOR_DISABLED)) {

        /* MonitorSelection parameter verification */
        if((MonitorSelection < SXI_EXT_MONITOR_SELECTION_MIN_NUM) || (MonitorSelection > SXI_EXT_MONITOR_SELECTION_MAX_NUM))
            return SXM_E_INVAL; 

        /* ExtMetadataCnt parameter verification 1 */
        if((ExtMetadataCnt < SXI_EXT_METADATACNT_MIN_NUM) || (ExtMetadataCnt > SXI_EXT_METADATACNT_MAX_NUM))
            return SXM_E_INVAL; 

        /* ExtMetadataCnt parameter verification 2 */
        if((MonitorSelection != SXI_EXT_GLOBAL_MON) && (ExtMetadataCnt > SXI_EXT_METADATACNT_TMI_CMI_MAX_NUM))
            return SXM_E_INVAL; 

        /* EMI parameter verification */
        if(EMI == NULL)
            return SXM_E_FAULT;
    } 
    /* For MonChangeType=2 (DisableAll), other fields are ignored. */
    else 
        /* for MonChangeType=2 (DISABLEALL), then ExtMetadataCnt must be zero */
        ExtMetadataCnt = 0;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_EXT_METADATA_MON_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_EXTMON, ++tid, MonitorSelection,
                    MonitorChangeType, ExtMetadataCnt, EMI));
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_seekmon
*
* Description : The Host sends the Seek Monitor Command to initiate or terminate a
*               Seek Monitor.
*
*
* Parameters  : SeekMonID -     Indicates which Seek Monitor is being controlled by this command.
*               MonChangeType - Type of change to be made to this Seek Monitor (ENABLE or DISABLE).
*               MonTMI -        Track Metadata Identifier for the Extended Track Metadata to be monitored.
*               MonValueCnt -   Number of values in the list parameter MonValue[].
*               MonValueLen -   Number of bytes in each entry in MonValue[]. Valid values are 1, 2, and 4,
*                               Indicating values in each MonValue[] entry are UINT8, UINT16, or UINT32, respectively.
*               MonValue -      A list of MonValueCnt values, each MonValueLen bytes in length, to be monitored.
*               ReportTMICnt -  Number of values in the following list parameter ReportTMI[].
*               ReportTMI -     Track Metadata Identifier for each extended metadata value to be reported.
*
*
* Returns     : rc  -            0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_seekmon(int SeekMonID, int MonChangeType, int MonTMI, int MonValueCnt, int MonValueLen,
            ptr MonValue, int ReportTMICnt, ushort *ReportTMI, int SeekControl) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* MonChangeType parameter verification */
    if((MonChangeType < SXI_MONITOR_CHANGE_TYPE_MIN_NUM) || (MonChangeType > SXI_MONITOR_CHANGE_TYPE_MAX_NUM))
        return SXM_E_INVAL; 

    /* SeekMonID parameter verification */
    if(MonChangeType != SXI_MONITOR_ALL_DISABLED)
        /* For MonChangeType=2 (Disable All), all other fields in the command are ignored. */
        /* SeekMonID check For MonChangeType=0 (Disable) MonChangeType=1 (Enable) */
        if((SeekMonID < SXI_SEEK_MONITOR_MIN_NUM) || (SeekMonID > SXI_SEEK_MONITOR_MAX_NUM))
            return SXM_E_INVAL;

     /* For MonChangeType=0 (Disable), only the SeekMonID field is used. All other are ignored. */
     /* For MonChangeType=2 (Disable All), all other fields in the command are ignored. */
    if(MonChangeType == SXI_MONITOR_ENABLED) {

        /* MonValueCnt parameter verification */
        if((MonValueCnt < SXI_SEEK_MONVALUECNT_MIN_NUM) || (MonValueCnt > SXI_SEEK_MONVALUECNT_MAX_NUM))
            return SXM_E_INVAL;
        
        /* MonValueLen parameter verification */
        if((MonValueLen != SXI_SEEK_MON_VALUE_UINT8) &&
           (MonValueLen != SXI_SEEK_MON_VALUE_UINT16) && 
           (MonValueLen != SXI_SEEK_MON_VALUE_UINT32))
            return SXM_E_INVAL;

        /* MonValue parameter verification */
        if(MonValue == NULL)
            return SXM_E_FAULT;
        
        /* ReportTMICnt parameter verification */
        if((ReportTMICnt < SXI_SEEK_REPORTTMICNT_MIN_NUM) || (ReportTMICnt > SXI_SEEK_REPORTTMICNT_MAX_NUM))
            return SXM_E_INVAL;
        
        /* ReportTMI parameter verification */
        if((ReportTMICnt > SXI_SEEK_REPORTTMICNT_MIN_NUM) && (ReportTMI == NULL))
            return SXM_E_FAULT;

    }
    else {
        /* for MonChangeType set to DISABLE or DISABLEALL, then MonValueCnt must be zero */
        MonValueCnt = 0;

        /* default the MonValueLen */
        MonValueLen = SXI_SEEK_MON_VALUE_UINT8;

        /* default the ReportTMICnt */
        ReportTMICnt = 0;
    }

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_SEEK_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

     /* MonValueLen :  Number of bytes in each entry in MonValue[].
     Valid values are 1, 2, and 4, indicating values in each MonValue[] 
     entry are UINT8, UINT16, or UINT32, respectively.*/

     /* Is it MonValue[] data type of UINT8 or 8 bits ?*/
    if (MonValueLen == SXI_SEEK_MON_VALUE_UINT8)
        /* transmit the command with MonValue datatype of 8 bits */
        return sxi_external_exec(sxi_prepare(SXI_SEEK_B, ++tid, SeekMonID, MonChangeType, MonTMI,
                    MonValueCnt, MonValueLen, MonValue, ReportTMICnt, ReportTMI,SeekControl));

    /* Is it MonValue[] data type of UINT16 or 16 bits ?*/
    if (MonValueLen == SXI_SEEK_MON_VALUE_UINT16)
        /* transmit the command with MonValue datatype of 16 bits */
        return sxi_external_exec(sxi_prepare(SXI_SEEK_S, ++tid, SeekMonID, MonChangeType, MonTMI,
                    MonValueCnt, MonValueLen, MonValue, ReportTMICnt, ReportTMI,SeekControl));

    /* Is it MonValue[] data type of UINT32 or 32 bits ? */
    if (MonValueLen == SXI_SEEK_MON_VALUE_UINT32)
                /* transmit the command with MonValue datatype of 32 bits */
        return sxi_external_exec(sxi_prepare(SXI_SEEK_I, ++tid, SeekMonID, MonChangeType, MonTMI,
                    MonValueCnt, MonValueLen, MonValue, ReportTMICnt, ReportTMI,SeekControl));

    // Error fallback
    return SXM_E_FAULT;
}

/*******************************************************************************
*
* Function    :  sxm_sxi_volume
*
* Description : The Host sends the Audio Volume Command to configure the Module 
*               audio port volume (gain) level.
*
*
* Parameters  : VolumeAdj -     Configures the Module audio port volume gain adjustment.
*
*
* Returns     : rc  -           0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_volume(INT8 VolumeAdj) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* VolumeAdj parameter verification */
    if((VolumeAdj < SXI_VOLUMEADJ_MIN_NUM) || (VolumeAdj > SXI_VOLUMEADJ_MAX_NUM))
        return SXM_E_INVAL; 

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_AUDIO_VOL_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);
    
    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_VOLUME, ++tid, VolumeAdj));
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_mute
*
* Description : The Host sends the Audio Mute Command to mute or unmute the
*               Module audio port. 
*
*
* Parameters  : Mute :      Mute/unmute the audio routed to the audio port. 
*
*
* Returns     : rc  -       0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_mute(int Mute) {

    int rc; 

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* Mute parameter verification */
    if((Mute < SXI_MUTE_MIN_NUM) || (Mute > SXI_MUTE_MAX_NUM))
        return SXM_E_INVAL;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_AUDIO_MUTE_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);
    
    /* transmit the command */
    rc = sxi_external_exec(sxi_prepare(SXI_MUTE, ++tid, Mute));

   /* Was the mute command transmitted successfully ? */
   if (rc == SXM_E_OK) {
        mute_status = Mute;
   }

   return rc;
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_tone
*
* Description : The Host sends the Audio Tonal Command to configure the audio 
*               tonal (bass/treble) controls for the Module audio port.  
*
*
* Parameters  : Bass -      Amplitude adjustment to be applied to low 
*                           frequencies of the audio port.
*               Treble -    Amplitude adjustment to be applied to high 
*                           frequencies of the audio port.
*
*
* Returns     :rc  -        0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_tone(INT8 Bass, INT8 Treble) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* Bass parameter verification */
    if((Bass < SXI_BASS_MIN_NUM) || (Bass > SXI_BASS_MAX_NUM))
        return SXM_E_INVAL;

    /* Treble parameter verification */
    if((Treble < SXI_TREBLE_MIN_NUM) || (Treble > SXI_TREBLE_MAX_NUM))
        return SXM_E_INVAL;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_AUDIO_TONAL_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_TONE, ++tid, Bass, Treble));
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_equalizer
*
* Description : The Host sends the Audio Equalizer Command to
*               control the Module audio band equalization for the Module audio port. 
*
*
* Parameters  : BandGain -  Amplitude adjustment to be applied to the 
*                           corresponding frequency band of the audio signal 
*                           for the audio routed to the audio output. 
*
*
* Returns     :rc  -        0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_equalizer(INT8 *BandGain) {

    int i;

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* BandGain parameter pointer verification */
     if(BandGain == NULL)
         return SXM_E_FAULT;

     /* BandGain parameter value verification */
     for(i = 0; i < SXI_BAND_GAIN_SIZE; i++) {
        if((BandGain[i] < SXI_BAND_GAIN_MIN_NUM) || (BandGain[i] > SXI_BAND_GAIN_MAX_NUM))
            return SXM_E_INVAL;
    }

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_AUDIO_EQ_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* For SiriusXM C65 based Modules, the BandGain parameter values correspond to 
    bands with the following 10 frequencies: 32 Hz, 64 Hz, 128 Hz, 256 Hz, 512 Hz,
    1 kHz, 2 kHz, 4 kHz, 8 kHz, and 16 kHz. */
    vector_size = SXI_BAND_GAIN_SIZE;

    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_EQ, ++tid, BandGain));
    
}


/*******************************************************************************
*
* Function    :  sxm_sxi_ir_playback_control
*
* Description : The Host sends the IR Playback Control Command to the Module to 
*               indicate how the Module should handle the playback audio stream. 
*
*
* Parameters  : Control -       Audio stream control.The valid values are Live, Play,
*                               Pause, Next, Previous, JumpToStart....
*               TimeOffset -    When the command is to jump by a specified time offset this field 
*                               provides the time offset in seconds to be applied from the 
*                               current playback point.
*               PlaybackID -    When the command is to jump to a specific stored content entry 
*                               this field provides the playback ID of the desired track, assigned
*                               by the Module 
*
*
* Returns     :rc  -            0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_ir_playback_control(int Control, int TimeOffset, int PlaybackID) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* Control parameter verification */
    if((Control < SXI_PLAYBACKCONTROL_MIN_NUM) || (Control > SXI_PLAYBACKCONTROL_MAX_NUM))
        return SXM_E_INVAL; 

    /* TimeOffset parameter verification */
    if((TimeOffset < SXI_TIMEOFFSET_MIN_NUM) || (TimeOffset > SXI_TIMEOFFSET_MAX_NUM))
        return SXM_E_INVAL; 

    /* PlaybackID parameter verification */
    if((PlaybackID < SXI_PLAYBACKID_MIN_NUM) || (PlaybackID > SXI_PLAYBACKID_MAX_NUM))
        return SXM_E_INVAL; 

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_IR_PLAYBACK_CONTROL_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);
    
    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_IRPLAY, ++tid, Control, TimeOffset, PlaybackID));
    
}


/*******************************************************************************
*
* Function    :  sxm_sxi_bulletin_mon
*
* Description : The Host sends the Bulletin Monitor Command to initiate or terminate 
*               buffering and monitoring of the desired bulletin in a dedicated IR buffer.
*
*
* Parameters  : BulletinType -         The type of bulletin to be monitored (Traffic/Weather Now)
*               BulletinParamCnt -     Number of parameters in the BulletinParam1List 
*               BulletinParamlList  -  Provides an ordered list of parameters used by the 
*                                      Module to initiate the bulletin monitor,
*
*
* Returns     :rc  -            0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_bulletin_mon(int BulletinType, int BulletinParamCnt, ushort *BulletinParamlList) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* Control parameter verification */
    if((BulletinType < SXI_BULLETINTYPE_MIN_NUM) || (BulletinType > SXI_BULLETINTYPE_MAX_NUM))
        return SXM_E_INVAL; 

    /* BulletinType parameter verification */
    if((BulletinParamCnt < SXI_BULLETINPARAMCNT_MIN_NUM) || (BulletinParamCnt > SXI_BULLETINPARAMCNT_MAX_NUM))
        return SXM_E_INVAL; 

    /* BulletinParamlList parameter verification */
    if((BulletinParamCnt != 0) && (BulletinParamlList == NULL))
        return SXM_E_FAULT; 

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_BULLETIN_MON_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);
    
    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_BULLETIN_MON, ++tid, BulletinType, BulletinParamCnt, BulletinParamlList));
    
}


/*******************************************************************************
*
* Function    :  sxm_sxi_tonegen
*
* Description : The Host sends the Tone Generation Command to enable and control
*               the frequency of the generated tone. The resulting audio tone replaces
*               the Module channel audio routed to the audio port.
*
*
* Parameters  : ToneFreqControl -       Sets the tone frequency in 100 Hz steps
*               AudioToneOptions -      Bitfield of options applied to the Module tone generator.
*               ToneVolumeAdj -         Configures the Module Tone generator volume gain adjustment.
*
*
* Returns     : rc  -                   0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_tonegen(int ToneFreqControl, int AudioToneOptions, int ToneVolumeAdj) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* ToneFreqControl parameter verification */
    if((ToneFreqControl < SXI_TONEFREQCONTROL_MIN_NUM) || (ToneFreqControl > SXI_TONEFREQCONTROL_MAX_NUM))
        return SXM_E_INVAL; 

    /* AudioToneOptions parameter verification 1 */
    if(AudioToneOptions & ~SXI_AUDIO_TONE_OPTION_MASK)
        return SXM_E_INVAL; 

    /* AudioToneOptions parameter verification 2 */
    if((AudioToneOptions & SXI_AUDIO_TONE_ALERT_MASK) > SXI_AUDIO_TONE_ALERT_MAX_NUM)
        return SXM_E_INVAL; 

    /* ToneVolumeAdj parameter verification */
    if((ToneVolumeAdj < SXI_TONEVOLUEADJ_MIN_NUM) || (ToneVolumeAdj > SXI_TONEVOLUEADJ_MAX_NUM))
        return SXM_E_INVAL; 

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_TONE_GEN_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_TONEGEN, ++tid, ToneFreqControl, AudioToneOptions, ToneVolumeAdj));
}

/*******************************************************************************
*
* Function    :  sxm_sxi_fwup_prog
*
* Description : The Host sends the Firmware Update Program Command to cause the
*               Module to prepare to use the new firmware that has been programmed 
*               into its nonvolatile program memory. 
*
*
* Parameters  : None
*
*
* Returns     :rc  - 0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_fwup_prog(void) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_FWU_PROG_RESP, SXI_FWU_PROG_RESP_TIMEOUT);

    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_FW_UP_PROG, ++tid));
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_fwup_configure
*
* Description : The Host sends the Firmware Update Configure Command to transfer 
*               the configuration details of the pending firmware update to the Module. 
*               This message also causes the Module to erase the nonvolatile memory area 
*               where the new firmware will be stored. 
*
*
* Parameters  : BytesInPacket -     The number of data bytes contained in each 
*                                   Firmware Update Packet Command.
*               NumPackets -        Total number of packets to be transferred.
*
*
* Returns     : rc  -               0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_fwup_configure(int BytesInPacket, int NumPackets) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;
    
    /* BytesInPacket parameter verification */
     if((BytesInPacket != SXI_FWU_BYTES_IN_PACKET_64) && (BytesInPacket != SXI_FWU_BYTES_IN_PACKET_256))
         return SXM_E_INVAL;

    update_packet_size = BytesInPacket;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_FWU_CFG_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* indication wait timeout */
    sindtimeout = SXI_FWU_ERASE_IND_TIMEOUT;

    /* transmit the command */
    return sxi_external_execW(sxi_prepare(SXI_FW_UP_CFG, ++tid, BytesInPacket, NumPackets),SXI_FWU_ERASE_IND);
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_fwup_packet
*
* Description : The overall firmware file is broken into pieces and sent from 
*               the Host to the Module.  The Host sends the 
*               Firmware Update Packet Command containing one of those ordered 
*               pieces to the Module. 
*
*
* Parameters  : PacketID -       Sequence number of the current packet. 
*               PacketData -     Binary data.
*
*
* Returns     :rc  -            0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_fwup_packet(ushort PacketID, byte *PacketData) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* PacketData verification */
    if(PacketData == NULL)
        return SXM_E_FAULT;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_FWU_PKG_RESP, SXI_FWU_PKG_RESP_TIMEOUT);
    
    vector_size = update_packet_size;

    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_FW_UP_PKT, ++tid, PacketID, PacketData));

}

/*******************************************************************************
*
* Function    :  sxm_sxi_monitor_dsi
*
* Description : The Host uses this message to provide the Module with the information
*               needed to monitor a data service. The Host must use one of these messages
*               to establish a monitor for each data service (e.g., channel graphics, stock ticker,
*               sports teams, electronic program guide, traffic, weather, etc.) required by the Host. 
*
*
* Parameters  : UpdateType -    Type of update being made to the data service monitor
*                               (START HALT, HALT ALL)
*               DSI -           Data Service Identifier associated with this data service by SiriusXM.
*
*
* Returns     : rc  -           0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_monitor_dsi(int UpdateType, int DSI) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* UpdateType parameter verification */
    if((UpdateType < SXI_UPDATETYPE_MIN_NUM) || (UpdateType > SXI_UPDATETYPE_MAX_NUM))
        return SXM_E_INVAL; 
    
    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_DATA_SERVICE_MON_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

   /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_DMON, ++tid, UpdateType, DSI));
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_filter_dsi
*
* Description : The Host may optionally use this message to impose filtering of 
*               data packets for a specified monitored data service. If the Host
*               sends the Data Service Filter Command for a given monitored DSI, 
*               the Module will subsequently send only those data packets for the
*               DSI with DMI values that match one of the values provided in the 
*               Data Service Filter Command.  
*
*
* Parameters  : UpdateType -        Type of update being made to the data service filter. 
*                                   valid values are START FILTER, HALT ALL FILTER...
*               DSI -               Data Service Identifier associated with this data service by SiriusXM.
*               DMICnt -            Number of Data Multiplex Indices in the following list.
*               DMI -               A list of Data Multiplex Indices for the indicated DSI for which data 
*                                   packets should be passed from the Module to Host.
*
*
* Returns     : rc  -               0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_filter_dsi(int UpdateType, int DSI, unsigned char DMICnt, ushort *DMI) {

    /* Is the SXI service started ? */
    if (status.service != SXM_SERVICE_OK)
        return SXM_E_STATE;

    /* UpdateType parameter verification */
    if ((UpdateType < SXI_FILTER_UPDATETYPE_MIN_NUM) || (UpdateType > SXI_FILTER_UPDATETYPE_MAX_NUM))
        return SXM_E_INVAL;

    /* DMICnt is ignore if UpdateType is set to Halt */
    if (UpdateType == SXI_FILTER_DMI_HALT)
        DMICnt = 0;
    else {
        /* DMICnt parameter verification */
        if (DMICnt > SXI_FILTER_DMICNT_MAX_NUM)
            return SXM_E_INVAL;

        /* DMI parameter verification */
        if (DMI == NULL)
            return SXM_E_FAULT;
    }

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_DATA_SERVICE_FILTER_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);
    
      /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_DFILTER, ++tid, UpdateType, DSI, DMICnt, DMI));
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_playback_audio_packet 
*
* Description : The Playback Audio Packet message provides one fragment of a packet
*               of playback audio data. The Host sends the PlaybackAudioPacket in
*               response to the AudioRequestInd from the Module.  The Module 
*               will resend the AudioRequestInd if the PlaybackAudioPacket is not 
*               received within 200 ms of sending the AudioRequestInd.
*
*
* Parameters  : ReadByteIndex -  The index to the next byte of audio provided by the Host.
*                                The Host sends the portion of playback audio requested
*                                by the Module in the parameter with the same name in the
*                                AudioRequestInd message.  The Host reports the index of
*                                the provided packet in this parameter. The Module will
*                                ignore PlaybackAudioPacket messages whose ReadByteIndex
*                                parameter value does not match the value of the ReadByteIndex
*                                parameter in the associated AudioRequestInd .
*               AudioEncoderType -  Audio encoder used to encode audio content.
*                                   Valid value is USAC
*               AudioBitRate -      Bit Rate used when encoding audio content.
*               PlaybackStatus -    Host playback status parameter
*               NumDataBytes -      Number of 8-bit bytes in the AudioData included in this message.
*               AudioData -         Encoded audio data.
*
*
* Returns     : rc  -               0 for successful, else failure code.
*
*
*******************************************************************************/
int sxm_sxi_playback_audio_packet(uint ReadByteIndex,
                                  byte AudioEncoderType,
                                  byte AudioBitRate,
                                  byte PlaybackStatus,
                                  ushort NumDataBytes,
                                  const byte *AudioData) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    if (FALSE == sxm_sxi_verify_audio_packet_params(AudioBitRate, AudioEncoderType))
    {
        return SXM_E_INVAL;
    }

    /* NumDataBytes parameter verification */
    if(!IS_IN_RANGE(NumDataBytes, SXI_AUDIO_DATA_MIN_NUM, SXI_AUDIO_DATA_MAX_NUM))
        return SXM_E_INVAL;

    /* AudioData parameter verification */
    if (AudioData == NULL)
         return SXM_E_FAULT;

    /* transmit the command */
    return sxi_external_execNoResp(SXI_AUDIO_PLAYBACK, ++tid,
                ReadByteIndex, AudioEncoderType, AudioBitRate,
                PlaybackStatus, NumDataBytes, AudioData);
}

/*******************************************************************************
*
* Function    :  sxm_sxi_ip_device_auth
*
* Description : The Host sends the IP Device Authentication Command to request
*               a cryptographic signature of a Challenge Request parameter
*               (provided to the Host via an IP message) in order to authenticate
*               the Host for SiriusXM applications involving IP connectivity.
*               The IP Device Authentication Command delivers the Challenge Request
*               parameter to the Module. The Module returns the signed Challenge
*               Response via the IP Device Authentication Indication. 
*
*
* Parameters  : ChallengeRequest -  It is a 64-bit value (8 bytes)
*
* Returns     : SXM_E_OK           Success 
*               SXM_E_STATE	       Service is not running
*               SXM_E_FAULT	       Null Parameter
*               SXM_E_UNSUPPORTED  The feature is not supported by the Radio Module
*               SXM_E_PIPE         Not able to communicate with Radio Module
*               SXM_E_TIMEOUT	   A timeout occurred while waiting for the SXI
*                                  response from the Radio Module
*
*******************************************************************************/
int sxm_sxi_ip_device_auth(byte ChallengeRequest[SXI_IP_AUTH_DEVICE_CHALLENGE_REQUEST_LEN]) {
    int rc;
    if (!ChallengeRequest) {
        rc = SXM_E_FAULT;
    }
    else {
        SXMRadio radioInfo;
        rc = sxm_sxi_extract_radio(&radioInfo);
        if (rc == SXM_E_OK) {
            if (radioInfo.cap & SXM_MODULE_CAP_IP_AUTH) {
                /* initialize with the expected SXI response to the command */
                sxi_external_init(SXI_IP_DEVICE_AUTH_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

                /* 64bit value */
                vector_size = SXI_IP_AUTH_DEVICE_CHALLENGE_REQUEST_LEN;

                /* transmit the command */
                rc = sxi_external_exec(sxi_prepare(SXI_IPDEVAUTH, ++tid, ChallengeRequest));
            }
            else {
                rc = SXM_E_UNSUPPORTED;
            }
        }
    }
    
    return rc;
}


/*******************************************************************************
*
* Function    :  sxm_sxi_auth_state
*
* Description : The Host sends the Authorization State Command to request a signed
*               Authorization State for SiriusXM applications involving IP
*               connectivity. The Module returns the signed Authorization State
*               (AuthStatePellet) via the Authorization State Indication.
*
* Parameters  : Nothing
*
* Returns     : SXM_E_OK           Success 
*               SXM_E_STATE	       Service is not running
*               SXM_E_UNSUPPORTED  The feature is not supported by the Radio Module
*               SXM_E_PIPE         Not able to communicate with Radio Module
*               SXM_E_TIMEOUT	   A timeout occurred while waiting for the SXI
*                                  response from the Radio Module
*
*******************************************************************************/
int sxm_sxi_auth_state(void) {

    SXMRadio radioInfo;
    int rc = sxm_sxi_extract_radio(&radioInfo);
    if (rc == SXM_E_OK) {
        if (radioInfo.cap & SXM_MODULE_CAP_IP_AUTH) {
            /* initialize with the expected SXI response to the command */
            sxi_external_init(SXI_AUTH_STATE_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

            /* transmit the command */
            rc = sxi_external_exec(sxi_prepare(SXI_AUTHSTATE, ++tid));
        }
        else {
            rc = SXM_E_UNSUPPORTED;
        }
    }
    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_sxi_debug
*
* Description : This message sets debugging parameters for use by the Module. 
*               Typically this message would be sent by the SXi Development Tools and
                not by an operational host.
*
*
* Parameters  : DebugEnable -       Controls which debug facilities are enabled.
*               CharacterSet -      Selects the character set to be used for text strings.
*               KeepaliveDisable:   Determines whether or not the Module will send Link Keepalive 
*                                   messages in the absence of other SXi messages.
*
*
* Returns     : rc  - 0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_debug(int DebugEnable, int CharacterSet, int KeepaliveDisable) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_DEBUG_ENABLE_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);
    
   /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_ENG_DEBUG, ++tid, DebugEnable, CharacterSet, KeepaliveDisable));
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_debug_reset
*
* Description :The Host sends the Module Reset Command as a software means to 
*              clear or initialize a Module memory or subcomponent.
*
*
* Parameters  : ResetSelection -    Specifies what is to be reset by the Module
*                                   Valid values are HSDP, Clear Track Metadata,
*                                   Clear Channel Metadata,...,etc
*
*
* Returns     : rc  -               0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_debug_reset(int ResetSelection) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_MODULE_RESET_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

       /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_ENG_RESET, ++tid, ResetSelection));
       
}

/*******************************************************************************
*
* Function    :  sxm_sxi_debug_monitor
*
* Description : This message allows the Host to read the data at the 
*               specified address(es) within the Module. Only contiguous data items 
*               of the same type (e.g., memory-mapped 8-bit, DAP 16-bit, etc.) can be 
*               read using the same message. 
*
* Parameters  : MemoryMonitorID -   ID assigned to this memory monitor request by the sender to identify it.
*               Region -            Identifies what address region is being accessed (Tuner, EEPROM, CDEC,..) 
*               Address -           Beginning address of memory to read.
*               NumReads -          Number of sequential data items to be read starting at Address
*               DataType -          Type of data items to be read (8 bits, 16 bits,...)
*               ReadInterval -      Time between subsequent reading and reporting of the data by the Module.
*
*
* Returns     : rc  -               0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_debug_monitor(int MemoryMonitorID, int Region , int Address, int NumReads, int DataType, int ReadInterval) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* Is region valid? */
    if (!IS_IN_RANGE(Region, SXM_MEMMON_REGION_MIN, SXM_MEMMON_REGION_MAX))
        return SXM_E_INVAL;

    /* Is data type valid? */
    if (!IS_IN_RANGE(DataType, SXI_MEMMON_DATATYPE_MIN, SXI_MEMMON_DATATYPE_MAX))
        return SXM_E_INVAL;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_MEM_MON_SETUP_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);
 
    /* transmit the command */
    if (MemoryMonitorID == SXI_MEMMON_ONETIMEREAD_ID)  {
        /* indication wait timeout */
        sindtimeout = SXI_MEM_MON_ONETIMEREAD_IND_TIMEOUT;

        return sxi_external_execW(sxi_prepare(SXI_ENG_MONITOR, ++tid, MemoryMonitorID, Region,
                        Address, NumReads, DataType, ReadInterval), SXI_MEM_MON_IND);
    }
    else
        return sxi_external_exec(sxi_prepare(SXI_ENG_MONITOR, ++tid, MemoryMonitorID, Region,
                        Address, NumReads, DataType, ReadInterval));
}

/*******************************************************************************
*
* Function    :  sxm_sxi_debug_unmonitor
*
* Description : This message allows the Host to delete an active memory monitoring 
*               previously set up using the Memory Monitor Setup Message. 
*
*
* Parameters  : MemoryMonitorID -   ID of the memory monitor to be deleted
*
*
* Returns     : rc  -               0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_debug_unmonitor(int MemoryMonitorID) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_DELETE_MEM_MON_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);
    
    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_ENG_UNMONITOR, ++tid, MemoryMonitorID));
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_debug_write
*
* Description : This message allows the Host to write the supplied data beginning at
*               the specified address within the Module. 
*
*
* Parameters  : Region -            Identifies what address region is being accessed (Tuner, EEPROM, CDEC,..) 
*               Address -           Beginning address of memory to write.
*               NumWrites -         Number of data items to be written.
*               DataType -          Type of data items to be write (8 bits, 16 bits,...)
*               Data -              Values of the data to be written to the specified addresses
*
*
* Returns     : rc  -               0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_debug_write(int Region, int Address, int NumWrites, int DataType, ptr Data) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* range check on region */
    if((Region < SXM_MEMWRITE_REGION_MIN) || (Region > SXM_MEMWRITE_REGION_MAX) || 
        (Region == SXI_MEMWRITE_REGION_RESERVED0))
        return SXM_E_INVAL;

    /* range check, data type supported is 8 bits, 16 bits, and 32 bits */
    if  ((DataType < SXI_MEMWRITE_DATATYPE_MIN) || (DataType > SXI_MEMWRITE_DATATYPE_MAX))
        return SXM_E_INVAL;

    /* range check on NumWrites */
    if((NumWrites < 1) || (NumWrites > SXI_SP_MAX_MEMORY_WRITES))
        return SXM_E_INVAL;

    /* Is the Data pointer NULL ? */
    if(Data == NULL)
        return SXM_E_FAULT;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_MEM_WRITE_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);

    /* Is it 8 bits data type ? */
    if  (DataType == SXI_MEMWRITE_DATATYPE_UNIT8)
        /* YES 8 bits -  transmit the command */
        return sxi_external_exec(sxi_prepare(SXI_ENG_WRITE_B, ++tid, Region, Address, NumWrites, DataType, Data));

    /* Is it 16 bits data type ? */
    if  (DataType == SXI_MEMWRITE_DATATYPE_UNIT16)
        /* YES 16 bits -  transmit the command */
        return sxi_external_exec(sxi_prepare(SXI_ENG_WRITE_S, ++tid, Region, Address, NumWrites, DataType, Data));

    /* default 32 bits - transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_ENG_WRITE_I, ++tid, Region, Address, NumWrites, DataType, Data));
    
}

/*******************************************************************************
*
* Function    :  sxm_sxi_debug_tunnel
*   
* Description : This message is reserved for use by the Host to augment the 
*               available SXi messages with their own messages. The developer 
*               can define a set of proprietary, product-specific messages under 
*               the umbrella of this message, allowing the Host to expand SXi for use 
*               on other interfaces. 
*
*
* Parameters  : NumMsgBytes -   Number of 8-bit bytes contained in Message.
*               Message -       A proprietary message defined by the developer using SXi.
*
*
* Returns     : rc  - 0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_debug_tunnel(int NumMsgBytes, byte *Message) {

    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* The SXI messaging protocol allows message size up to 65535. In SXe, 
    limiting the size to the command buffer size */
    if((NumMsgBytes < 0) || (NumMsgBytes >= SXI_CMD_BUFFER_SIZE))
        return SXM_E_INVAL;

    /* Is there a message pointer ? */
    if(Message == NULL)
        return SXM_E_FAULT;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_TUNNEL_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);
    
    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_ENG_TUNNEL, ++tid, NumMsgBytes, Message));
}

/*******************************************************************************
*
* Function    :  sxm_sxi_debug_activate
*
* Description : The Host sends the Factory Activation Command to put the Module
*               in the Factory Activation Mode. The ability to activate units during 
*               manufacturing requires the Host to provide an ASCII model string with a
*               maximum length of 60 characters.
*
*
* Parameters  : Delay -         Number of milliseconds to delay between attempts (50 ms typical).
*               RetryCnt -      Number of retries for the request (200 typical).
*               Model_String -  ASCII model description of the unit to be activated. (60 characters maximum).
*
*
* Returns     : rc  -           0 for successful, else failure code.
*
*******************************************************************************/

int sxm_sxi_debug_activate(int Delay, int RetryCnt, const char *Model_String) {

    size_t model_string_size;
    
    /* Is the SXI service started ? */
    if( status.service != SXM_SERVICE_OK )
        return SXM_E_STATE;

    /* Delay parameter verification */
    if((Delay < SXI_FA_DELAY_MIN_NUM) || (Delay > SXI_FA_DELAY_MAX_NUM))
        return SXM_E_INVAL;

    /* RetryCnt parameter verification */
    if((RetryCnt < SXI_FA_ACT_RETRYCNT_MIN_NUM) || (RetryCnt > SXI_FA_ACT_RETRYCNT_MAX_NUM))
        return SXM_E_INVAL;

     /* Model_String parameter verification */
     if(Model_String == NULL)
         return SXM_E_FAULT;

    /* determine size of string */
     model_string_size = strlen(Model_String);

    /* Model String verification */
    if((model_string_size < SXI_FA_ACT_MODEL_STRING_MIN_NUM) || (model_string_size > SXI_FA_ACT_MODEL_STRING_MAX_NUM))
        return SXM_E_INVAL;

    /* initialize with the expected SXI response to the command */
    sxi_external_init(SXI_FA_RESP, SXI_COMMAND_RESP_DEFAULT_TIMEOUT);
    
    /* transmit the command */
    return sxi_external_exec(sxi_prepare(SXI_ENG_ACTIVATE, ++tid, Delay, RetryCnt, Model_String));
    
} 

/*******************************************************************************
*
* Function    : sxm_sxi_get_chan_select_cfg 
*
* Description : Not an SXI command to the Module. This function is get the last
*               channel selection setting transmitted to the SXM Module
*
* Parameters  : ret - last channel selection configuration transmitted to SXM module
*
* Returns     :
*             : SXM_E_OK    on success
*             : SXM_E_STATE if service is not running
*
*******************************************************************************/

int sxm_sxi_get_chan_select_cfg(ChanSelectCfg *ret)
{
    int rc; 

    /* Is it a valid input pointer ? */
    if(ret == NULL) {
        rc = SXM_E_FAULT;
    }
    /* Is the SXI service started ? */
    else if (status.service != SXM_SERVICE_OK) {
        /* for robustness only, lets default the values just in case 
        the return code is not checked */
        /* Feature Control - (deprecated) */
        ret->FeatureControl = 0;
        
        /* Playpoint - (where track begins when playing) */ 
        ret->PlayPoint = SXI_ADV_IR_PLAY_AT_LIVE;
        
        /* PlaySeconds - (number of seconds to scan) */
        ret->PlaySeconds = PLAY_SEC_DEFAULT; 
        
        /* ChannelScanInclude - (group of channel to include in scan) */
        ret->ChannelScanInclude = (SXI_SMT_FAV_INCLUDE | SXI_INC_LIST_INCLUDE);
        
        /* ChannelScanExclude - (group of channel to exclude from scan) */
        ret->ChannelScanExclude =  SXI_EXC_LIST_EXCLUDE;

        /* SXI is not running */
        rc = SXM_E_STATE;
        
    } else {
    
        /* Feature Control - (deprecated) */
        ret->FeatureControl = chan_select_cfg.FeatureControl;
        
        /* Playpoint - (where track begins when playing) */ 
        ret->PlayPoint = chan_select_cfg.PlayPoint;
        
        /* PlaySeconds - (number of seconds to scan) */
        ret->PlaySeconds = chan_select_cfg.PlaySeconds; 
        
        /* ChannelScanInclude - (group of channel to include in scan) */
        ret->ChannelScanInclude = chan_select_cfg.ChannelScanInclude;
        
        /* ChannelScanExclude - (group of channel to exclude from scan) */
        ret->ChannelScanExclude = chan_select_cfg.ChannelScanExclude;

        rc = SXM_E_OK;
    }

    return rc;
    
}


/*******************************************************************************
*
* Function    : sxm_sxi_get_smart_favorite_list
*
* Description : Not an SXI command to the Module. This gets the smart favorite list
*
* Parameters  : ret - smart favorite list
*
* Returns     :
*             : SXM_E_OK    on success
*             : SXM_E_FAULT if input pointer is NULL
*             : SXM_E_STATE if service is not running
*
*******************************************************************************/

int sxm_sxi_get_smart_favorite_list(SmartFavList *ret)
{
    int rc; 
    int i; 

    /* Is it a vaild input pointer ? */
    if(ret == NULL) {
        
        rc = SXM_E_FAULT;
        
    }
    /* Is the SXI service started ? */
    else if (status.service != SXM_SERVICE_OK) {
        
        /* for robustness  only, lets default the number of smart favorites set to 
        zero */
        ret->SidCount = 0;
        
       /* SXI is not running */
       rc = SXM_E_STATE;
            
   } else {
   
       /* return the number of smart favorites */
       ret->SidCount = smart_fav_list.SidCount;
       for(i = 0; i < smart_fav_list.SidCount; i++)
           ret->SidList[i] = smart_fav_list.SidList[i];

       rc = SXM_E_OK;
    }

   return rc;

}

/*******************************************************************************
*
* Function    : sxm_sxi_is_sid_in_smart_favorite_list
*
* Description : Not an SXI command to the Module. This determine if a sid is in the 
*               smart favorite list/ 
*
* Parameters  : sid - the sid to search
*
* Returns     :
*             : SXM_E_OK    if sid found in smart favorite list
*             : SXM_E_INVAL if sid not found in smart favorite list
*             : SXM_E_STATE if service is not running
*
*******************************************************************************/

int sxm_sxi_is_sid_in_smart_favorite_list(ushort sid)
{
    int rc; 
    int i; 

    /* Is the SXI running ? */
    if (status.service != SXM_SERVICE_OK) {
        
       /* SXI is not running */
       rc = SXM_E_STATE;
            
   } else {

        /* default rc to not found */
        rc = SXM_E_INVAL; 
        
        /* check if the given sid is in the smart favorite list */
        for(i = 0; i < smart_fav_list.SidCount; i++) {
            
            /* search for the sid in the smart favorite list */
            if(smart_fav_list.SidList[i] == sid) {
                /*found the sid in the list */
                rc = SXM_E_OK;
                break;
            }
        }
    }

    return rc; 

}


/*******************************************************************************
*
* Function    : sxm_sxi_get_mute_status
*
* Description : Not an SXI command to the Module. This function reports the last 
*               mute status transmitted to Module 
*
* Parameters  : mute_status - mute status. Is audio muted or unmuted ? 
*
* Returns     :
*             : SXM_E_OK    mute status is returned
*             : SXM_E_FAULT if input pointer is NULL
*             : SXM_E_STATE if service is not running
*
*******************************************************************************/

int sxm_sxi_get_mute_status(int *mute_status_request)
{
    int rc; 


    /* Is it a valid input pointer ? */
    if(mute_status_request == NULL) {
        
        rc = SXM_E_FAULT;
        
    }
    /* Is the SXI running ? */
    else if (status.service != SXM_SERVICE_OK) {

        /* for robustness, default mute status */
        *mute_status_request = SXI_MUTE_AUDIO;
        
       /* SXI is not running */
       rc = SXM_E_STATE;
            
   } else {

         /* return the current mute status */
        *mute_status_request = mute_status;

        rc = SXM_E_OK;
    }

    return rc; 

}

/*******************************************************************************
*
* Function    : sxm_sxi_i2s_set_frame_len
*
* Description : Updates the sample rate
*
* Parameters  : len - new frame len (SXM_SXI_I2S_FRAME_32BIT,
*                                    SXM_SXI_I2S_FRAME_24BIT,
*                                    SXM_SXI_I2S_FRAME_16BIT) 
*
* Returns     :
*             : SXM_E_OK    mute status is returned
*             : SXM_E_INVAL invalid value provided
*             : SXM_E_ERROR the operation has failed on low-level
*             : SXM_E_STATE if service is not running
*
*******************************************************************************/

int sxm_sxi_i2s_set_frame_len(int len)
{
    int rc;

    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        SXMEngMemory mem;

        // Read current memory value
        rc = sxm_sxi_debug_monitor(SXI_MEMMON_ONETIMEREAD_ID,
                                   SXI_MEMMON_REGION_DIRECT,
                                   SXM_SXI_I2SS_PARAMETERS_REGISTER_ADDR,
                                   1, SXI_MEMMON_DATATYPE_UNIT8, 0);
        if (((rc = sxm_sxi_extract_eng_memory(&mem)) == SXM_E_OK) &&
            (SXI_MEMMON_ONETIMEREAD_ID == mem.mid) && (1 == mem.count))
        {
            if ((mem.data.b[0] & (byte)SXM_SXI_I2SS_FRAME_LEN_MASK) != len)
            {
                mem.data.b[0] = (byte)((mem.data.b[0] & ~SXM_SXI_I2SS_FRAME_LEN_MASK) | (byte)len);

                // Write new value
                rc = sxm_sxi_debug_write(SXI_MEMWRITE_REGION_DIRECT,
                                         SXM_SXI_I2SS_PARAMETERS_REGISTER_ADDR,
                                         1, SXI_MEMWRITE_DATATYPE_UNIT8,
                                         &mem.data.b[0]);
                if (rc == SXM_E_OK)
                {
                    rc = sxm_sxi_debug_monitor(SXI_MEMMON_ONETIMEREAD_ID,
                                               SXI_MEMMON_REGION_DIRECT,
                                               SXM_SXI_I2SS_PARAMETERS_REGISTER_ADDR,
                                               1, SXI_MEMMON_DATATYPE_UNIT8, 0);
                    rc = sxm_sxi_extract_eng_memory(&mem);
                    if (rc == SXM_E_OK)
                    {
                        // We're interested in only our bits, thus ignore others
                        // during the validation check
                        if (!((SXI_MEMMON_ONETIMEREAD_ID == mem.mid) &&
                            (1 == mem.count) &&
                            ((mem.data.b[0] & SXM_SXI_I2SS_FRAME_LEN_MASK) == (byte)len)))
                        {
                            rc = SXM_E_ERROR;
                        }
                    }
                }
            }
        }
        else
        {
            rc = SXM_E_ERROR;
        }
    }
    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_set_debug (ENGINEERING ONLY)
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

int sxm_sxi_set_debug(int debugLevel)
{
    int rc;

    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        sxm_sxi_debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel = %d", debugLevel);
        sxm_link_set_debug(debugLevel);
        rc = SXM_E_OK;
    }

    return rc;
}

/*******************************************************************************
*
* Function    : sxm_sxi_get_debug (ENGINEERING ONLY)
*
* Description : Used to get the debugging level for the SXI thread.
*
* Parameters  : pDebugLevel - returned debugging level
*
* Returns     : SXM_E_OK    on success
*             : SXM_E_STATE if service is not running
*             : SXM_E_FAULT if pDebugLevel is NULL
*
*******************************************************************************/
int sxm_sxi_get_debug(int *pDebugLevel)
{
    int rc;

    ENTER_API("(pDebugLevel: %p)", pDebugLevel);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == pDebugLevel)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        *pDebugLevel = (int)sxm_sxi_debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("(): %d", rc);
    return rc;
}


/***************************************************************************//**
 * This function extract SXM SXi communication statistics
 *
 * \param[out] pRet place holder for the current data in case of success
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_FAULT NULL Parameter
 * \retval SXM_E_STATE The service is not running
 *******************************************************************************/
int sxm_sxi_extract_stat(SXMSXiStats *pRet) {
    SXMResultCode rc;
    ENTER_API("(ret: %p)", pRet);
    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else if (pRet == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        *pRet = sxiStat;
        rc = SXM_E_OK;
    }
    LEAVE_API("(): %d", rc);
    return rc;
}

#endif /* !SXM_USE_GEN8 */

