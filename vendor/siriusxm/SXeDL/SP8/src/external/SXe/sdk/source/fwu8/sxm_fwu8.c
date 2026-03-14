/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_fwu8.c
 * \author SXM
 * \date 06/07/2017
 *
 * Implementation for processing of Gen8 Firmware Update
 *
 ******************************************************************************/
#include <sxm_build.h>

#if (SXM_USE_FWU8)

 /** Debugging related definitions */
#define DEBUG_VAR ((fwu8_service) ? fwu8_service->debug_level : (uint)(-1))
#ifdef DEBUG_TAG
#undef DEBUG_TAG
#endif
#define DEBUG_TAG   "fwu8"

#define IS_SERVICE_RUNNING_OK() (status.service == SXM_SERVICE_OK)
#define IS_SERVICE_STOPPED() (status.service == SXM_SERVICE_STOPPED)
#define IS_SERVICE_UPDATED() (status.substate == SXM_E_OK)

#define ENTER_STOP_API(_dbgVar, _fmt, ...) SXMLOGF_ENTER_START(_dbgVar, SXM_DBG_AREA_API, _fmt, ##__VA_ARGS__)
#define LEAVE_STOP_API(_dbgVar, _fmt, ...) SXMLOGF_LEAVE_START(_dbgVar, SXM_DBG_AREA_API, _fmt, ##__VA_ARGS__)


/* define percent complete values */
#define PROGRESS_1_PERCENT              10U
#define PROGRESS_100_PERCENT            1000U

#include <stdio.h>
#include <sxm_stdtrace.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_noname_internal.h>
#include <sxi8/sxm_sxi8_internal.h>
#include <sxm_hap8.h>
#include <hostplayback8/sxm_hap8_internal.h>
#include "sxm_fwu8_internal.h"
#include "smcu8/sxm_smcu8_internal.h"

/** Macros for endianness-independent FWU image data reading */
#define FWU8_PACK_UINT32(b3, b2, b1, b0) \
    (UINT32)(((b3) << 24) | ((b2) << 16) | ((b1) << 8) | (b0))

#define FWU8_PACK_UINT16(b1, b0) \
    (UINT16)(((b1) << 8) | (b0))

#define FWU8_READ_UINT32(buf, pos) \
    (FWU8_PACK_UINT32(buf[pos + 3], buf[pos + 2], buf[pos + 1], buf[pos]))

#define FWU8_READ_UINT16(buf, pos) \
    (FWU8_PACK_UINT16(buf[pos + 1], buf[pos]))

#define FWU8_READ_IMAGE_TYPE(buf, pos) ((Fwu8ImageType)(buf[pos]))

/** Status indicates whether the fwu service is running or not, updates applied or not */
static SXMStatus status = { SXM_SERVICE_STOPPED, SXM_E_INVAL };

/** A pointer to the service structure for Firmware Update service */
static Fwu8Service *fwu8_service;

/** semaphore used to signal Stop API when the thread is complete **/
//static SXMSem_t fwuSem;

/** A mutex used to ensure an operation completes without interruption */
static SXMMutex_t apiMutex = SXM_PAL_MUTEX_INITIALIZER;

/** A mutex used to ensure data protection */
static SXMMutex_t dataMutex = SXM_PAL_MUTEX_INITIALIZER;

/** Error Response from FWU Start Dispatch */
static SXMModuleFwuStartErrorResponse fwu8_start_error = { FWU8_NO_ERROR_REPORTED, "" };

/** Error Response from FWU Packet Dispatch */
static SXMModuleFwuPacketErrorResponse fwu8_packet_error = { FWU8_NO_ERROR_REPORTED, 0, "" };

/** Update thread ID */
static SXMThread_t fwu8_threadId;

/** FWU8 thread attributes */
static const SXMThreadAttrs_t gThreadAttrs = { FWU8_THREAD_NAME, 0U, 0U };

#define FWU8_DATA_LOCK() LOCK(dataMutex)
#define FWU8_DATA_UNLOCK() UNLOCK(dataMutex)
#define FWU8_START_UPDATE(_rc)  {    _rc = sxm_fwu8_start_dispatch(&fwu8_start, &fwu8_start_error, idx);\
    if (SXM_E_OK != _rc) {\
        fwu8_service->callback(SXM_CALLBACK_FWU_RESULT, _rc);\
    }}
#define FWU8_SEND_STATUS_TO_CALLBACK(_rc) status.substate = _rc;\
                    FWU8_DATA_UNLOCK();\
                    fwu8_service->callback(SXM_CALLBACK_FWU_RESULT, _rc);\
                    FWU8_DATA_LOCK()

/******************************************************************************
 *                                                                            *
 *            External functions                                              *
 *            ==================                                              *
 *                                                                            *
 ******************************************************************************/

 /***********************************************************************************
  * This function is used to forward messages to the FWU8 Service for processing.
  *
  * \param[in]    pData      Pointer to message data.
  * \param[in]    msgSize    Size of message in bytes.
  * \param[in]    msgType    Type of message.
  *
  * \retval SXM_E_OK operation successful
  * \retval SXM_E_STATE service not active
  * \retval SXM_E_ERROR queue is broken
  * \retval SXM_E_NOMEM cannot allocate memory for message data
  * \retval SXM_E_INVAL invalid queue or message type
  * \retval SXM_E_RESOURCE queue was full and message was not placed on the queue
  *
  * \note         This function is invoked by the SXI8 messaging framework to
  *               deliver the FW Update Status Dispatch.
  *
 ***********************************************************************************/
INT32 sxm_fwu8_send_message(void *pData, UINT32 msgSize, Fwu8ServiceEventType msgType)
{

    INT32 rc;

    FWU8_DATA_LOCK();
    /* if fwu8 service is not running, this is state error */
    if (!IS_SERVICE_RUNNING_OK())
    {
        DEBUG_PKT("error, service not running.");
        rc = SXM_E_STATE;
    }

    /* if not status message, invalid */
    else if (msgType != FWU8_MSG_STATUS)
    {
        DEBUG_PKT("error, invalid message type (%u)", msgType);
        rc = SXM_E_INVAL;
    }

    /* report status */
    else
    {
        rc = sxm_queue_put(&fwu8_service->msgQueue, pData, msgType, msgSize,
            MSG_PRIO_NORMAL);
        if (rc != SXM_E_OK)
        {
            DEBUG_PKT("Failed to put FWU Status Dispatch (rc=%d)", rc);
        }
    }
    FWU8_DATA_UNLOCK();
    return rc;
}

/******************************************************************************
 *                                                                            *
 *            Internal functions                                              *
 *            ==================                                              *
 *                                                                            *
 ******************************************************************************/

/***************************************************************************//**
 *
 * Host Audio Playback operation callback.
 *
 * \param[in] type \ref HAP_OPERATION_TYPE value
 * \param[in] result \ref HAP_OPERATION_RESULT value
 *
 ******************************************************************************/
static void fwu_hap_internal_callback(HAP_OPERATION_TYPE type,
                                      HAP_OPERATION_RESULT result)
{
    switch (type) {
        case HAP_OP_PLAYBACK_START:
        /* Fall through */
        case HAP_OP_PLAYBACK_RESUME: {
            if (HAP_RESULT_SUCCESS == result) {
                int rc = sxm_queue_put(&fwu8_service->msgQueue,
                                       NULL, FWU8_MSG_HAP_STARTED,
                                       0, MSG_PRIO_NORMAL_PLUS);
                if (SXM_E_OK != rc) {
                    ERROR_PKT("Failed to put FWU8_MSG_HAP_STARTED");
                }
            }
        }
        break;

        case HAP_OP_PLAYBACK_PROGRESS: {
            if (HAP_RESULT_SUCCESS == result) {
                break;
            }
        }
        /* Fall through */
        case HAP_OP_PLAYBACK_ABORT:
        /* Fall through */
        case HAP_OP_PLAYBACK_PAUSE:
        /* Fall through */
        case HAP_OP_PLAYBACK_COMPLETE:
        /* Fall through */
        case HAP_OP_SERVICE_STOP: {
            int rc = sxm_queue_put(&fwu8_service->msgQueue,
                                   NULL, FWU8_MSG_HAP_STOPPED,
                                   0, MSG_PRIO_HIGH);
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to put FWU8_MSG_HAP_STOPPED");
            }
        }
        break;

        default: {
            ERROR_PKT("Unexpected type: %d", type);
        }
        break;
    }

    return;
}

 /***************************************************************************//**
  *
  * Dummy SXi callback function, does nothing.
  *
  * \param[in] type unused paramater
  * \param[in] param unused paramater
  *
  ******************************************************************************/
static void fwu8_callback_sxi_dummy(int type, int param)
{

    UNUSED_VAR(type);
    UNUSED_VAR(param);

    return;
}

/***************************************************************************//**
*
* Syncs the firmware download packet dispatch with the radio module.
*
* \param[in] packetId last packet ID successfully processed or
*            FWU8_UNDEFINED_PACKETID if none.
* \param[i]  idx index of firmware file to be loaded
*
* \retval SXM_E_OK Success
* \retval SXM_E_PIPE Failed file seek I/O operation on image file
* \retval SXM_E_INVAL packetId invalid
*
******************************************************************************/
static int sxm_fwu8_packet_sync(UINT32 packetId, Fwu8ImageAttributes *attrib)
{
    int rc = SXM_E_OK;

    INT32 skew = 0;
    INT32 seekrc = 0;

    switch (0) {
    default:
    {

        /* validate the packet ID */
        if ((packetId != FWU8_UNDEFINED_PACKETID) &&
            (packetId >= attrib->numPacketsTotal))
        {
            rc = SXM_E_INVAL;
            ERROR_PKT("packet ID (%u) exceeds total count (%u)",
                packetId, attrib->numPacketsTotal);
            break;
        }

        /* reset to start of image file */
        if (packetId == FWU8_UNDEFINED_PACKETID)
        {
            seekrc = sxm_fseek(attrib->pImageFile, 0L, SXM_FILE_SEEK_SET);
            DEBUG_PKT("syncing (reset)");
        }

        /* calculate +- skew if packet Ids are out of sync */
        else if (packetId != attrib->curPacketId)
        {
            skew = (INT32)(packetId - attrib->curPacketId);
            if (skew != 0)
            {
                seekrc = sxm_fseek(attrib->pImageFile,
                    (long)(skew * 1024),
                    SXM_FILE_SEEK_CUR);
                DEBUG_PKT("syncing (skew = %d packets)", skew);
            }
        }

        /* check for error */
        if (seekrc != 0)
        {
            ERROR_PKT("fseek failed (rc = %d)", rc);
            rc = SXM_E_PIPE;
            break;
        }

        /* finally, sync the current packet ID */
        attrib->curPacketId = packetId;
        DEBUG_PKT("resetting packet count to: %u", packetId);

    } /* end default case */

    } /* end switch */

    return rc;
}

/***************************************************************************//**
 *
 * The function closes any files opened by the FWU service.
 *
 * Open image files are closed and pointers to the files are freed. This should
 * be done any time the FWU service is being stopped.
 *
 ******************************************************************************/
static void sxm_fwu8_close_files(void) {
    uint i;

    if (NULL != fwu8_service) {
        /* close any open files and free resources */
        for (i = 0; i < ARRAY_SIZE(fwu8_service->attr); i++)
        {
            if (NULL != fwu8_service->attr[i].pImageFile)
            {
                sxm_fclose(fwu8_service->attr[i].pImageFile);
                fwu8_service->attr[i].pImageFile = NULL;
            }
        }
        if (NULL != fwu8_service->pImageFilePath) {
            sxe_free(fwu8_service->pImageFilePath);
            fwu8_service->pImageFilePath = NULL;
        }
    }
}

/***************************************************************************//**
 *
 * The function releases resources allocated by FWU Service
 *
 * \param[in] mutexInitialized    if TRUE then destroy the queue mutex.
 * \param[in] threadInitialized   if TRUE then stop the thread.
 * 
 ******************************************************************************/
static void sxm_fwu8_cleanup(BOOL mutexInitialized, BOOL threadInitialized)
{
    ENTER_UTL("");

    FWU8_DATA_LOCK();
    status.service = SXM_SERVICE_STOPPING;

    if (NULL != fwu8_service)
    {
        if (TRUE == threadInitialized)
        {
            FWU8_DATA_UNLOCK();
            sxm_queue_put(&fwu8_service->msgQueue, NULL, FWU8_MSG_STOP, 0, MSG_PRIO_NORMAL);
            sxm_thread_join(fwu8_threadId);
            FWU8_DATA_LOCK();
        }

        sxm_hap_set_internal_callback(NULL);

        if (TRUE == fwu8_service->sxiStartedByFwu8)
        {
            FWU8_DATA_UNLOCK();
            sxm_sxi8_stop();
            FWU8_DATA_LOCK();
        }

        sxm_queue_destroy(&fwu8_service->msgQueue);

        if (TRUE == mutexInitialized)
        {
            sxm_mutex_destroy(&fwu8_service->queueMutex);
        }

        sxe_free(fwu8_service);
        fwu8_service = NULL;
    }

    LEAVE_UTL("");

    status.service = SXM_SERVICE_STOPPED;
    FWU8_DATA_UNLOCK();

    return;
}

/***************************************************************************//**
 *
 * The function issues the FWU Start Dispatch to the radio module to
 * start the FW Update process.
 *
 * \param[in] pStartResp    FWU Start Response message pointer
 * \param[in] pStartErrResp FWU Start Error Response Pointer
 * \param[in] idx index of firware file being loaded
 *
 * \retval SXM_E_OK       Dispatch Success - FWU Start Response received.
 * \retval SXM_E_ERROR    Dispatch Success - FWU Start Error Response received.
 * \retval SXM_E_TIMEOUT  Dispatch Failed  - time out
 * \retval SXM_E_PIPE     Dispatch Failed  - I/O error to the radio module
 * \retval SXM_E_STATE    Dispatch Failed  - SXi8 service not running
 * \retval SXM_E_FAULT    Dispatch Failed  - NULL pointer argument
 *
 ******************************************************************************/
static int sxm_fwu8_start_dispatch(SXMModuleFwuStartResponse *pStartResp, 
                                   SXMModuleFwuStartErrorResponse *pStartErrResp, uint idx)
{
    int rc;

    ENTER_UTL("(pStartResp:%p) (pStartErrResp:%p)", pStartResp, pStartErrResp);

    /* Send FWU Start Dispatch to Start FW Update Process */
    rc = sxm_sxi8_fwu_start_dispatch(fwu8_service->attr[idx].numImageBytes,
        (UINT8)fwu8_service->control);

    /* FWU Start Dispatch successful */
    if (SXM_E_OK == rc)
    {
        /* extract FWU start response */
        rc = sxm_sxi8_fwu_start_response_extract(pStartResp);
        if (SXM_E_OK == rc)
        {
            /* extraction successful, process result */
            switch (pStartResp->status)
            {

            case FWU_STARTED_OK:
                DEBUG_UTL("FWU Start Dispatch Succeeded: FWU Started");
                break;

            case FWU_IN_PROGRESS_AND_ABORTED_NEW_STARTED_OK:
                DEBUG_UTL("FWU Start Dispatch Succeeded: FWU Restarted");
                break;

            default:
                ERROR_UTL("FWU Start Dispatch: undefined status");
            }
        }
        else
        {
            ERROR_UTL("FWU Start Response Extraction failed:%s", sxm_sdk_format_result(rc));
        }

    }

    /* FWU Start Error Response */
    else if (SXM_E_ERROR == rc)
    {
        /* extract FWU start error response */
        rc = sxm_sxi8_fwu_start_error_response_extract(pStartErrResp);

        /* extraction successful, process result */
        if (SXM_E_OK == rc)
        {
            switch (pStartErrResp->errorCode)
            {
            case TOO_MANY_BYTES_IN_BINARY_LEN:
            case TOO_FEW_BYTES_IN_BINARY_LEN_FWU_IN_PROG_TERM:
            case TOO_MANY_BYTES_IN_BINARY_LEN_FWU_IN_PROG_TERM:
            case TOO_FEW_BYTES_IN_BINARY_LEN:
                rc = SXM_E_INVAL;
                break;
            case FILE_ALREADY_FLASHED_AS_COUPLED:
            case FILE_ALREADY_FLASHED_AS_NON_COUPLED:
            case FILE_ALREADY_FLASHED_AS_COUPLED_FWU_IN_PROG_TERM:
            case FILE_ALREADY_FLASHED_AS_NON_COUPLED_FWU_IN_PROG_TERM:
                ERROR_UTL("FWU Start Dispatch Failed: %s",
                    pStartErrResp->errortext);
                rc = SXM_E_ERROR;
                break;

            default:
                ERROR_UTL("FWU Start Dispatch Failed: "
                    "undefined error (%d)", fwu8_start_error.errorCode);
                rc = SXM_E_ERROR;
            }
        }
        else
        {
            /* FWU Start Dispatch Critical Error */
            ERROR_UTL("FWU Start Dispatch critical failure: %s",
                sxm_sdk_format_result(rc));
        }
    }

    LEAVE_UTL("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 *
 * The function issues the FWU Packet Dispatch to the radio module to
 * deliver the next packet to the FW Update process.
 *
 * \param[in] packetID the packet ID (sequence number)
 * \param[in] pPacket  the pointer to the packet buffer
 * \param[in] idx      index of firmware file being loaded
 *
 * \retval SXM_E_OK       Dispatch Success - FWU Packet Response received.
 * \retval SXM_E_ERROR    Dispatch Success - FWU Packet Error Response received.
 * \retval SXM_E_TIMEOUT  Dispatch Failed  - time out
 * \retval SXM_E_PIPE     Dispatch Failed  - I/O error to the radio module
 * \retval SXM_E_STATE    Dispatch Failed  - SXi8 service not running
 * \retval SXM_E_FAULT    Dispatch Failed  - NULL pointer argument
 *
 ******************************************************************************/
static int sxm_fwu8_packet_dispatch(SXMModuleFwuPacketResponse *pPacketResp,
    SXMModuleFwuPacketErrorResponse *pPacketErrResp, uint idx)
{
    int rc;

    ENTER_UTL("(pPacketResp:%p), (pPacketErrResp:%p)", pPacketResp, pPacketErrResp);

    /* Transmit packet */
    rc = sxm_sxi8_fwu_packet_dispatch(fwu8_service->attr[idx].curPacketId,
        &fwu8_service->packetData[0]);

    /* packet dispatch returns error */
    if (SXM_E_ERROR == rc)
    {
        /* extract error response */
        rc = sxm_sxi8_fwu_packet_error_response_extract(pPacketErrResp);

        /* process error respoonse */
        if (SXM_E_OK == rc)
        {
            switch (pPacketErrResp->errorCode)
            {
                /* FWU has been aborted by the radio module */
            case FWU_ABORTED_INVALID_HDR_START_BYTES:
            case FWU_ABORTED_INVALID_HDR_END_BYTES:
            case FWU_ABORTED_UNKNOWN_BINARY_TYPE:
            case FWU_ABORTED_INVALID_HDR_NUM_OF_BYTES:
            case FWU_ABORTED_HDR_NUM_OF_BYTES_DISPATCH_MISMATCH:
            case FWU_ABORTED_HDR_CHECKSUM_INVALID:
            case FWU_ABORTED_FIRMWARE_CHECKSUM_INVALID:
            case FWU_ABORTED_MISSING_MOD_RESET:
            case FWU_ABORTED_INVALID_BINARY_HEADER_VERSION:
            case FWU_ABORTED_INVALID_BINARY_HEADER_VARIABLE_FIELD:
            case FWU_ABORTED_DIGITAL_SIG_MISSING_FROM_BINARY_HEADER:
            case FWU_ABORTED_INVALID_NUMBER_OF_HEADER_BYTES:
                ERROR_UTL("FWU Packet Dispatch Failed, Code %d: %s",
                    pPacketErrResp->errorCode,
                    pPacketErrResp->errortext);
                rc = SXM_E_INVAL;
                break;

                /* radio module has recevied all packets */
            case PACKET_IGNORED_ALL_PACKETS_RECEIVED:

                rc = SXM_E_OK;
                ERROR_UTL("FWU Packet Dispatch Failed: %s",
                    pPacketErrResp->errortext);
                break;

                /* packet sequencing error - resync */
            case PACKET_IGNORED_PACKET_ID_OUT_OF_SEQ:
            case PACKET_IGNORED_FIRST_PACKET_ID_ERROR:
                /* there was an error so this counts as a retry */
                fwu8_service->fwu8RetryCount = fwu8_service->fwu8RetryCount + (UINT8)1;
                /* if number of retries has been exceeded then stop and report error */
                if (fwu8_service->fwu8RetryCount > SXM_FWU_RETRY_MAX) {
                    rc = SXM_E_ERROR;
                }
                /* if there are still retries available then resync and continue */
                else {
                    rc = sxm_fwu8_packet_sync(pPacketErrResp->packetId, &fwu8_service->attr[idx]);
                }
                ERROR_UTL("FWU Packet Dispatch Failed: %s",
                    pPacketErrResp->errortext);
                break;

                /* module determined it received an unknown command - stop */
            case FWU_NOT_IN_PROGRESS_CMD_INVALID:
                rc = SXM_E_ERROR;
                ERROR_UTL("FWU Invalid Dispatch Failed: %s",
                    pPacketErrResp->errortext);
                break;

            default:
                rc = SXM_E_ERROR;
                ERROR_UTL("FWU Packet Dispatch Failed: "
                    "undefined error (%u) ", fwu8_packet_error.errorCode);
            }

        }
        else
        {
            ERROR_PKT("FWU Packet Error Response Extraction failed (rc = %d)", rc);
        }
    }

    /* FWU Packet Dispatch returns OK */
    else if (SXM_E_OK == rc)
    {
        /* extract packet dispatch response */
        rc = sxm_sxi8_fwu_packet_response_extract(pPacketResp);

        /* process packet dispatch response */
        if (SXM_E_OK == rc)
        {
            DEBUG_PKT("FWU Packet Response: Status:%u, PacketID:%u",
                pPacketResp->status, pPacketResp->packetId);
        }
        else
        {
            DEBUG_PKT("FWU Packet Response Extraction failed (rc = %d)", rc);
        }
    }
    else
    {
        DEBUG_PKT("FWU Packet Dispatch failed (rc = %d)", rc);
    }

    LEAVE_UTL("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 *
 * Start updating a new file.
 *
 * \param[in] idx               index into list of files to update.
 * \param[out] sendNextPacket   pointer that indicates if next packet is to be sent 
 *                              to the module. Initialized here as TRUE.
 * \param[out] packetId         Pointer to current packet ID, initialized here to FWU8_UNDEFINED_PACKETID.
 *
 * \retval SXM_E_OK             Update started.
 * \retval SXM_E_PIPE           File operation failed seeking start of file.
 * \retval SXM_E_ERROR          Failed to send packet to the FWU message queue.
 * \retval other                Some other error that occurred starting the update.
 *
 ******************************************************************************/
static INT32 sxm_fwu_start_next_file(UINT32 idx, BOOL *sendNextPacket, UINT32 *packetId) {
    INT32 rc;
    SXMModuleFwuStartResponse fwu8_start;

    do {
        /* Initialize the progress completion metric */
        fwu8_service->percentageCompleted = 0;  
        /* enable packet sending */
        *sendNextPacket = TRUE; 
        *packetId = FWU8_UNDEFINED_PACKETID;
        /* reset offset to start-of-file */
        fwu8_service->attr[idx].curPacketId = FWU8_START_PACKET_ID; 
        FWU8_DATA_UNLOCK();
        rc = sxm_fseek(fwu8_service->attr[idx].pImageFile, 0, SXM_FILE_SEEK_SET);
        if (rc != 0) {
            FWU8_DATA_LOCK();
            ERROR_API("fseek() failed (rc = %d) on image file: %s",
                rc, fwu8_service->attr[idx].pImageFilePath);
            fwu8_service->attr[idx].rc = SXM_E_PIPE;
            break;
        }
        /* Send FWU Start Dispatch to Start FW Update Process */
        FWU8_START_UPDATE(rc); 
        if (SXM_E_OK != rc) {
            FWU8_DATA_LOCK();
            break;
        }
        /* Resubmit message for next packet sending */
        rc = sxm_queue_put(&fwu8_service->msgQueue,
            NULL, FWU8_MSG_NEXT_PACKET, 0,
            MSG_PRIO_NORMAL);
        FWU8_DATA_LOCK();
        if (SXM_E_OK != rc) {
            ERROR_PKT("Failed to put FWU8_MSG_NEXT_PACKET (rc=%d)", rc);
            rc = SXM_E_ERROR;
            break;
        }
    } while (FALSE);
    return rc;
}

/***************************************************************************//**
 *
 * FWU Service thread function
 *
 * \param[in] pData unused partameter
 *
 ******************************************************************************/
static void sxm_fwu8_thread(void *pData)
{
    int rc = SXM_E_OK;
    uint idx;
    SXMQueueMsg msg;
    BOOL sendNextPacket;
    size_t packet;
    UINT32 percentageCompleted;
    SXMModuleFwuPacketResponse fwu8_packet;
    SXMModuleFwuStartResponse fwu8_start;

    UNUSED_VAR(pData);

    idx = 0;
    FWU8_DATA_LOCK();
    /* Initialize the progress completion metric */
    fwu8_service->percentageCompleted = 0;
    FWU8_DATA_UNLOCK();
    /* report initial progress */
    fwu8_service->callback(SXM_CALLBACK_FWU_PROGRESS,
        (int)fwu8_service->percentageCompleted);
    /* enable packet sending */
    sendNextPacket = TRUE;
    fwu8_packet.packetId = FWU8_UNDEFINED_PACKETID;
    /* Send FWU Start Dispatch to Start FW Update Process */
    FWU8_START_UPDATE(rc);
    /* if there was a failure to start then update the FWU status */
    if (rc != SXM_E_OK) {
        FWU8_DATA_LOCK();
        status.substate = rc;
        FWU8_DATA_UNLOCK();
        sendNextPacket = FALSE;
    }

    /* download the module firmware */
    do
    {
        /* get next message */
        rc = sxm_queue_get(&fwu8_service->msgQueue, &msg,
            FWU8_QUEUE_MESSAGE_TIMEOUT);
        if (SXM_E_OK != rc) {
            ERROR_PKT("Failed to get message from the queue: %d", rc);
            rc = SXM_E_ERROR;
            FWU8_DATA_LOCK();
            /* indicate there was an internal FWU error and update has stopped */
            status.substate = rc;
            /* close any open files before exiting */
            sxm_fwu8_close_files();
            FWU8_DATA_UNLOCK();
            fwu8_service->callback(SXM_CALLBACK_FWU_RESULT, rc);
            break;
        }
        FWU8_DATA_LOCK();

        /* Process message */
        switch (msg.msgType)
        {
        case FWU8_MSG_STOP:
        {
            /* Service no longer running */
            DEBUG_PKT("Received FWU8_MSG_STOP");
            sxm_fwu8_close_files();
        }
        break;

        case FWU8_MSG_NEXT_PACKET:
        {
            /* Do nothing here.
            Next packet will be sent or not
            depending on sendNextPacket flag. */
            DEBUG_PKT("Received FWU8_MSG_NEXT_PACKET");

            /* Check if FWU8 is aborted */
            if (SXM_SERVICE_STOPPING == status.service)
            {
                /* set 'state' return code */
                rc = SXM_E_STATE;
                break;
            }

            /* Check for update to proceed */
            if (FALSE == sendNextPacket)
            {
                break;
            }

            /* Read in next packet from file */
            packet = sxm_fread(fwu8_service->packetData,
                1, sizeof(fwu8_service->packetData),
                fwu8_service->attr[idx].pImageFile);

            /* check for error */
            if (sxm_ferror(fwu8_service->attr[idx].pImageFile))
            {
                ERROR_PKT("Data packet reading failed");
                /* indicate there was an internal FWU error and update has stopped */
                FWU8_SEND_STATUS_TO_CALLBACK(SXM_E_PIPE);
                break;
            }

            /* PAD buffer on last packet if needed  */
            if (packet < sizeof(fwu8_service->packetData))
            {
                memset(&fwu8_service->packetData[packet], FWU8_PAD_BYTE,
                    sizeof(fwu8_service->packetData) - packet);
            }

            /* Packet Dispatch */
            FWU8_DATA_UNLOCK();
            rc = sxm_fwu8_packet_dispatch(&fwu8_packet, &fwu8_packet_error, idx);
            FWU8_DATA_LOCK();
            /* packet dispatch returns OK */
            if (SXM_E_OK == rc)
            {
                /* stay in sync */
                rc = sxm_fwu8_packet_sync(fwu8_packet.packetId, &fwu8_service->attr[idx]);
                if (rc != SXM_E_OK)
                {
                    break;
                }

                /* packet sucessfuly sent, increment packet ID */
                fwu8_service->attr[idx].curPacketId++;

                /* Calculate current progress in tenth percent */
                percentageCompleted = (fwu8_service->attr[idx].curPacketId * PROGRESS_100_PERCENT)
                    / (fwu8_service->attr[idx].numPacketsTotal);

                /* Call callback function every 1% of the progress */
                if (percentageCompleted - fwu8_service->percentageCompleted >= PROGRESS_1_PERCENT)
                {
                    fwu8_service->percentageCompleted = percentageCompleted;

                    /* Depending on the size of the image this value can be 1000,
                    and if it is, we dont want to send progress information
                    for 1000 here since it will be down below after verification. */
                    if (fwu8_service->percentageCompleted < PROGRESS_100_PERCENT)
                    {
                        FWU8_DATA_UNLOCK();
                        fwu8_service->callback(SXM_CALLBACK_FWU_PROGRESS,
                            (int)fwu8_service->percentageCompleted);
                        FWU8_DATA_LOCK();
                    }
                    else {
                        fwu8_packet.status = PACKET_ACCEPTED_NO_MORE_EXPECTED;
                    }
                }
            }
            else if (rc == SXM_E_INVAL) {
                DEBUG_PKT("FWU Packet Dispatch indicates invalid file (rc = %d)", rc);
                fwu8_service->fwuAbort = TRUE;
                sendNextPacket = FALSE;
            }
            else
            {
                /* if update failed then see if there are any retries left */
                if (fwu8_service->fwu8RetryCount < SXM_FWU_RETRY_MAX) {
                    DEBUG_PKT("FWU Packet Dispatch failed (rc = %d)", rc);
                    fwu8_service->fwu8RetryCount = fwu8_service->fwu8RetryCount + (UINT8)1;
                    /* Restart update */
                    rc = sxm_queue_put(&fwu8_service->msgQueue, NULL, FWU8_MSG_RESTART, 0, MSG_PRIO_NORMAL);
                    break;
                }
                else {
                    DEBUG_PKT("FWU Packet Dispatch Retry failed (rc = %d)", rc);
                    fwu8_service->fwuAbort = TRUE;
                    sendNextPacket = FALSE;
                }
            }

            /* Check if all the packets have been sent out */
            if (fwu8_packet.status == PACKET_ACCEPTED_NO_MORE_EXPECTED)
            {
                /* if number of packets sent equals the number expected then all is good 
                   update percent complete and done */
                if (fwu8_service->attr[idx].curPacketId ==
                    fwu8_service->attr[idx].numPacketsTotal)
                {

                    /* Send final progress information */
                    fwu8_service->percentageCompleted = PROGRESS_100_PERCENT;
                    FWU8_DATA_UNLOCK();
                    fwu8_service->callback(SXM_CALLBACK_FWU_PROGRESS,
                        (int)fwu8_service->percentageCompleted);
                    FWU8_DATA_LOCK();
                    sendNextPacket = FALSE;
                }
                /* if number of packets sent does not equal the number expected then 
                   something is wrong, if this was not due to an invalid file being sent
                   then indicate an error has occurred */
                else if (SXM_E_INVAL != rc)
                {
                    DEBUG_PKT("packet count prematurely exhausted");
                    rc = SXM_E_ERROR;
                }
            }
            if (TRUE == sendNextPacket) {
                /* Resubmit message for next packet sending */
                rc = sxm_queue_put(&fwu8_service->msgQueue,
                    NULL, FWU8_MSG_NEXT_PACKET, 0,
                    MSG_PRIO_NORMAL);
                if (SXM_E_OK != rc)
                {
                    ERROR_PKT("Failed to put FWU8_MSG_NEXT_PACKET (rc=%d)", rc);
                    /* indicate there was an internal FWU error and update has stopped */
                    FWU8_SEND_STATUS_TO_CALLBACK(SXM_E_ERROR);
                    break;
                }
            }

            /* Make sure to STOP FWU - it could still be active in the receiver */
            if (fwu8_service->fwuAbort == TRUE)
            {
                /* use local scope 'rc' */
                int rc1 = sxm_sxi8_fwu_start_dispatch(0, 0);
                if (SXM_E_OK == rc1)
                {
                    DEBUG_PKT("unexpected result (rc = %d) for FWU Start Dispath with zero length",
                        rc1);
                }
            }

            if (sendNextPacket == FALSE) {

                /* continue only if update is OK */
                if (SXM_E_OK != rc)
                {
                     /* post update status */
                    status.substate = rc;
                   /* failure, notify calling service and done */
                    FWU8_DATA_UNLOCK();
                    fwu8_service->callback(SXM_CALLBACK_FWU_RESULT, rc);
                    FWU8_DATA_LOCK();
                    break;
                }
            }
        }
        break;

        case FWU8_MSG_HAP_STARTED:
        {
            /* Suspend packets sending */
            DEBUG_PKT("Received FWU8_MSG_HAP_STARTED");
            sendNextPacket = FALSE;
        }
        break;

        case FWU8_MSG_HAP_STOPPED:
        {
            /* Resume packets sending */
            DEBUG_PKT("Received FWU8_MSG_HAP_STOPPED");
            sendNextPacket = TRUE;
        }
        break;

        case FWU8_MSG_STATUS:
        {
            SXMModuleFWUStatusDispatch fwuStatus;

            /* indicate status message received, special handling for this case */
            rc = sxm_sxi8_fwu_status_dispatch_extract(&fwuStatus);
            if (rc == SXM_E_OK) {
                /* log statistics */
                DEBUG_PKT("Received FWU Status msg, Status = %d", fwuStatus.state);
                switch (fwuStatus.state) {
                case FWU_IN_PROGRESS:
                    DEBUG_PKT("Number of bytes received = %d", fwuStatus.numBytesRcvd);
                    DEBUG_PKT("Estimated seconds remaining = %d", fwuStatus.estSecondsRemaining);
                    DEBUG_PKT("Number of Out of Order packets = %d", fwuStatus.numOutOfOrderPackets);
                    rc = SXM_E_BUSY;
                    break;
                case FWU_COMPLETED_SUCESSFULLY:
                    DEBUG_PKT("Number of NVM bytes flashed = %d", fwuStatus.numBytesProcessed);
                    /* notify calling service through provided callback */
                    FWU8_SEND_STATUS_TO_CALLBACK(SXM_E_OK);
                    /* are there more files to update? */
                    idx = idx + 1;
                    if ((idx < ARRAY_SIZE(fwu8_service->attr)) && (NULL != fwu8_service->attr[idx].pImageFile)) {
                        sxm_fwu_start_next_file(idx, &sendNextPacket, &fwu8_packet.packetId);
                    }
                    else {
                        sendNextPacket = FALSE;
                        sxm_fwu8_close_files();
                    }
                    break;
                case FWU_ABORTED_NVM_ERASE_FAILED:
                    DEBUG_PKT("Number of NVM Erase failures = %d", fwuStatus.numNVMEraseFailures);
                    FWU8_SEND_STATUS_TO_CALLBACK(SXM_E_ERROR);
                    break;
                case FWU_ABORTED_NVM_WRITE_FAILED:
                    DEBUG_PKT("Number of NVM Write failures = %d", fwuStatus.numNVMWriteFailures);
                    FWU8_SEND_STATUS_TO_CALLBACK(SXM_E_ERROR);
                    break;
                case FWU_ABORTED_NVM_READ_FAILED:
                    DEBUG_PKT("Number of NVM Read failures = %d", fwuStatus.numNVMReadFailures);
                    FWU8_SEND_STATUS_TO_CALLBACK(SXM_E_ERROR);
                    break;
                case FWU_ABORTED_NVM_READBACK_VER_FAILED:
                    DEBUG_PKT("Number of Readback mismatches = %d", fwuStatus.numReadbackBytesMismatch);
                    FWU8_SEND_STATUS_TO_CALLBACK(SXM_E_ERROR);
                    break;
                case FWU_ABORTED_DIGITAL_SIG_VER_FAILED:
                    DEBUG_PKT("Digital Signature Verification failure");
                    FWU8_SEND_STATUS_TO_CALLBACK(SXM_E_ERROR);
                    break;
                default:
                    DEBUG_PKT("Invalid Status = %d", fwuStatus.state);
                    FWU8_SEND_STATUS_TO_CALLBACK(SXM_E_ERROR);
                    break;
                }
            }
        }
        break;

        case FWU8_MSG_RESTART:
            DEBUG_API("FWU Retry");
            sxm_fwu_start_next_file(idx, &sendNextPacket, &fwu8_packet.packetId);
        break;
        default:
        {
            ERROR_PKT("Unexpected message type: %d", msg.msgType);
            rc = SXM_E_ERROR;
        }
        break;
        }
        /* switch statement ends */
        FWU8_DATA_UNLOCK();
        /* Free message memory */
        sxm_queue_msg_release(&msg);
    } while (msg.msgType != FWU8_MSG_STOP);
    return;
}

/******************************************************************************
 *                                                                            *
 *            Application Interface                                           *
 *            =====================                                           *
 *                                                                            *
 ******************************************************************************/

 /***************************************************************************//**
  *
  * The function starts Firmware update service. The Host has the following
  * options for updating the Module's firmware on any given power cycle:
  *
  *     Only update the COP firmware.
  *     Only update the CAP firmware.
  *     Update the COP and CAP firmware as a non-coupled update.
  *     Update the COP and CAP firmware as a coupled update.
  *
  * \param[in] callback pointer to callback function to be called
  * \param[in] debugLevel the debug level for the Firmware Update module
  * \param[in] pImageFilePath path pointer to the image file(s) to be programmed
  *
  * \retval SXM_E_OK Success
  * \retval SXM_E_BUSY starting an update
  * \retval SXM_E_STATE update already applied
  * \retval SXM_E_NOMEM Memory allocation failed
  * \retval SXM_E_PIPE Failed to open image file
  * \retval SXM_E_CORRUPT Image file CRC verification failed
  * \retval SXM_E_FAULT NULL parameter
  * \retval SXM_E_THREAD Thread creation Failed
  * \retval SXM_E_UNSUPPORTED Image is incompatible with module hardware
  * \retval SXM_E_ERROR General error
  * \retval SXM_E_INVAL invalid ImageFilePath
  *
  * \note   The ImageFilePath may contain two embedded image file paths
  *         (one for the COP firmware, and one for the CAP firmware)
  *         delimited by a '+' or a ';'.  Two file paths delimited with a
  *         single '+' character indicate a coupled COP/CAP Firmware update.
  *         Two file paths delimitted with a single ';' character, specify
  *         a non-coupled COP/CAP firmware update.  The absense of any
  *         delimiter indicates a single COP or CAP firmware update.
  *
  ******************************************************************************/
SXESDK_INTERNAL_API int sxm_fwu_start(FWU_EVENT_CALLBACK pCallback,
    int debugLevel,
    const char *pImageFilePath)
{
    int rc = SXM_E_OK;
    uint idx;

    SXMStatus extStatus = { SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN };
    BOOL mutexInitialized = FALSE;
    BOOL threadInitialized = FALSE;

    ENTER_START_API(debugLevel, "(pCallback: %p, debugLevel: %d, pImageFilePath: %p)",
        pCallback, debugLevel, pImageFilePath);

    LOCK(apiMutex);

    switch (0) {
    default: {

        /* service must be in STOPPED state if starting an update */
        FWU8_DATA_LOCK();
        if (!IS_SERVICE_STOPPED() && (pImageFilePath != NULL))
        {
            FWU8_DATA_UNLOCK();
            ERROR_API("is already started");
            rc = SXM_E_BUSY;
            break;
        }
        FWU8_DATA_UNLOCK();

        /* callback must be specified */
        if (NULL == pCallback)
        {
            ERROR_API("Callback is not specified");
            rc = SXM_E_FAULT;
            break;
        }

        /* The SDK status */
        rc = sxm_sdk_status(&extStatus);
        if (SXM_E_OK != rc)
        {
            ERROR_API("Failed to get SDK status");
            break;
        }

        /* the SDK must be started */
        if (extStatus.service != SXM_SERVICE_OK)
        {
            ERROR_API("SDK is not started");
            rc = SXM_E_STATE;
            break;
        }

        /* Get SXi status */
        rc = sxm_sxi8_status(&extStatus);
        if (SXM_E_OK != rc)
        {
            ERROR_API("Failed to get SXI status");
            break;
        }

        /* service denied if update already applied */
        FWU8_DATA_LOCK();
        if (IS_SERVICE_UPDATED() && (pImageFilePath != NULL) &&
            (SXM_SERVICE_OK == extStatus.service))
        {
            FWU8_DATA_UNLOCK();
            ERROR_API("is already updated this duty cycle");
            rc = SXM_E_STATE;
            break;
        }
        FWU8_DATA_UNLOCK();

        /* Allocate service structure */
        fwu8_service = (Fwu8Service*)sxe_calloc(1, sizeof(Fwu8Service));
        if (NULL == fwu8_service)
        {
            ERROR_API("Fwu8Service memory allocation failed");
            rc = SXM_E_NOMEM;
            break;
        }

        /* Initialize debugging levels */
        fwu8_service->debug_level = (uint)debugLevel;
        /* Save the FWU callback function which will notify the caller
           of status changes in the FWU service. */
        fwu8_service->callback = pCallback;
        /* Intialize FWU Abort Flag */
        fwu8_service->fwuAbort = FALSE;
        /* Initialize FWU Control to 'uncoupled' */
        fwu8_service->control &= (UINT8)(~SXI8_COUPLED_BIT_MASK);
        /* initialize retry attempts tp 0 */
        fwu8_service->fwu8RetryCount = 0;
        /* Initialize ERROR reports */
        fwu8_start_error.errorCode = FWU8_NO_ERROR_REPORTED;
        fwu8_packet_error.errorCode = FWU8_NO_ERROR_REPORTED;

        if (SXM_SERVICE_STOPPED == extStatus.service)
        {
            rc = sxm_sxi8_start(fwu8_callback_sxi_dummy, NULL, debugLevel);
            if (SXM_E_OK != rc)
            {
                ERROR_API("Failed to start SXi8");
                break;
            }
            fwu8_service->sxiStartedByFwu8 = TRUE;
        }
        else if (SXM_SERVICE_OK == extStatus.service)
        {
            fwu8_service->sxiStartedByFwu8 = FALSE;
        }
        else
        {
            ERROR_API("Inappropriate SXI status: %d", extStatus.service);
            rc = SXM_E_STATE;
            break;
        }

        if (NULL == pImageFilePath)
        {
            ERROR_API("File path is not specified");
            rc = SXM_E_FAULT;
            break;
        }
        else
        {
            /* allocate memory for the temporary ImagePath for use with strtok() */
            fwu8_service->pImageFilePath = 
                sxe_malloc(strlen(pImageFilePath) + 1);
            if (NULL == fwu8_service->pImageFilePath)
            {
                ERROR_API("memory allocation failed");
                rc = SXM_E_NOMEM;
                break;
            }

            /* make local copy */
            strcpy(fwu8_service->pImageFilePath, pImageFilePath);
        }

        /* set update type coupled if indicated */
        if (NULL != strpbrk(pImageFilePath, SXM_FWU_FILE_DELIMITER))
        {
            fwu8_service->control |= (UINT8)(SXI8_COUPLED_BIT_MASK);
        }

        /* check image file path(s) */
        fwu8_service->attr[0].pImageFilePath =
            strtok(fwu8_service->pImageFilePath, "+;!");
        if (NULL != fwu8_service->attr[0].pImageFilePath)
        {
            fwu8_service->attr[1].pImageFilePath = strtok(NULL, SXM_FWU_FILE_DELIMITER);
        }
        else
        {
            ERROR_API("invalid image file path %s", pImageFilePath);
            rc = SXM_E_INVAL;
            break;
        }
        
        /* Open firmware image file(s) */
        for (idx = 0; idx < ARRAY_SIZE(fwu8_service->attr); idx++)
        {
            if (NULL != fwu8_service->attr[idx].pImageFilePath)
            {
                /* Read Image File Header size */
                size_t header;

                fwu8_service->attr[idx].pImageFile =
                    sxm_fopen(fwu8_service->attr[idx].pImageFilePath, "rb");
                if (NULL == fwu8_service->attr[idx].pImageFile)
                {
                    ERROR_API("Cannot open image file: %s",
                        fwu8_service->attr[idx].pImageFilePath);
                    rc = SXM_E_PIPE;
                    break;
                }

                /* Read Image File Header */
                header = sxm_fread(fwu8_service->packetData,
                    FWU8_IMAGE_HEADER_SIZE, 1,
                    fwu8_service->attr[idx].pImageFile);
                if (1 != header)
                {
                    ERROR_UTL("Image file header read failed");
                    rc = SXM_E_PIPE;
                    break;
                }
                /* move offset to end-of-file to report file size */
                rc = sxm_fseek(fwu8_service->attr[idx].pImageFile, 0, SXM_FILE_SEEK_END);
                if (rc != 0)
                {
                    ERROR_API("fseek() failed (rc = %d) on image file: %s",
                        rc, fwu8_service->attr[idx].pImageFilePath);
                    fwu8_service->attr[idx].rc = SXM_E_PIPE;
                    continue;
                }

                /* Number of bytes in image file */
                rc = (int)sxm_ftell(fwu8_service->attr[idx].pImageFile);
                if (rc == -1)
                {
                    ERROR_API("ftell() failed (rc = %d) on image file: %s",
                        rc, fwu8_service->attr[idx].pImageFilePath);
                    fwu8_service->attr[idx].rc = SXM_E_PIPE;
                    continue;
                }

                /* set file image size in bytes */
                fwu8_service->attr[idx].numImageBytes = (UINT32)rc;

                /* Calculate the number of packets across the entire image */

                /* Number of packets */
                fwu8_service->attr[idx].numPacketsTotal =
                    (fwu8_service->attr[idx].numImageBytes
                        + FWU8_BYTES_IN_PACKET - 1) / FWU8_BYTES_IN_PACKET;


                /* reset offset to start-of-file */
                fwu8_service->attr[idx].curPacketId = FWU8_START_PACKET_ID;
                rc = sxm_fseek(fwu8_service->attr[idx].pImageFile, 0, SXM_FILE_SEEK_SET);
                if (rc != 0)
                {
                    ERROR_API("fseek() failed (rc = %d) on image file: %s",
                        rc, fwu8_service->attr[idx].pImageFilePath);
                    fwu8_service->attr[idx].rc = SXM_E_PIPE;
                    continue;
                }
            }
        }
        /* if file(s) failed to open correctly then stop */
        if (SXM_E_OK != rc) {
            ERROR_API("Failed to open file(s), error = %d", rc);
            break;
        }
        /* Create thread's queue mutex */
        if (SXM_EPAL_OK != sxm_mutex_init(&fwu8_service->queueMutex, SXM_MUTEX_TYPE_REGULAR))
        {
            ERROR_API("Failed to init the queue mutex");
            rc = SXM_E_ERROR;
            break;
        }
        else
        {
            mutexInitialized = TRUE;
        }

        /* Create thread's message queue */
        rc = sxm_queue_create(&fwu8_service->msgQueue,
            FWU8_MSG_QUEUE_SIZE,
            &fwu8_service->queueMutex,
            SXM_QUEUE_RESERVE_LEGACY,
            FWU8_QUEUE_NAME,
            &fwu8_service->debug_level);
        if (SXM_E_OK != rc)
        {
            ERROR_API("Failed to create the queue");
            break;
        }

        /* Subscribe for HAP notifications */
        sxm_hap_set_internal_callback(fwu_hap_internal_callback);

        /* Create FWU thread */
        rc = sxm_thread_create(&fwu8_threadId, &gThreadAttrs,
            &sxm_fwu8_thread, NULL);
        if (SXM_EPAL_OK != rc)
        {
            ERROR_API("Failed to create the thread");
            rc = SXM_E_THREAD;
            break;
        }
        /* thread created successfully, set flag in case start is aborted, insuring thread stopped */
        threadInitialized = TRUE;

        /* Tell the thread to start sending FWU data */
        rc = sxm_queue_put(&fwu8_service->msgQueue,
            NULL, FWU8_MSG_NEXT_PACKET, 0,
            MSG_PRIO_NORMAL);
        if (SXM_E_OK != rc)
        {
            ERROR_API("Failed to put FWU_MSG_NEXT_PACKET");
            break;
        }
        /* start successful, Update status */
        FWU8_DATA_LOCK();
        status.service = SXM_SERVICE_OK;
        FWU8_DATA_UNLOCK();
    }
    }

    /* Cleanup if required */
    if (((SXM_E_OK != rc) && (SXM_E_BUSY != rc)) || (NULL == pImageFilePath))
    {
        /* make sure any opened files are closed so they can be removed if necessary */
        sxm_fwu8_close_files();
        /* clean up memory allocated */
        sxm_fwu8_cleanup(mutexInitialized, threadInitialized);
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));

    UNLOCK(apiMutex);
    return rc;
}

/***************************************************************************//**
 *
 * The sxm_fwu8_init should be invoked once after initial power up.
 *
 ******************************************************************************/
SXESDK_INTERNAL_API void sxm_fwu8_init(void)
{
    status.substate = SXM_E_NOENT;
}

/***************************************************************************//**
 *
 * The sxm_fwu8_status function checks the status of the FWU service
 *
 * \param[out] pStatus pointer to the status structure
 *
 * \retval SXM_E_OK the status structure SXMStatus
 *                  has been successfully updated
 * \retval SXM_E_FAULT NULL pStatus parameter
 *
 ******************************************************************************/
SXESDK_INTERNAL_API int sxm_fwu_status(SXMStatus *pStatus)
{
    int rc = SXM_E_OK;

    /* guard against NULL pointer argument */
    if (NULL == pStatus)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        /* return status info */
        FWU8_DATA_LOCK();
        *pStatus = status;
        FWU8_DATA_UNLOCK();
    }
    return rc;
}

/***************************************************************************//**
 *
 * The sxm_fwu_stop function stops Firmware Update service.
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  The service is not running
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback
 * \retval SXM_E_ERROR  Failed to stop thread
 *
 ******************************************************************************/
SXESDK_INTERNAL_API int sxm_fwu_stop(void)
{
    int rc = SXM_E_OK;

    LOCK(apiMutex);

    do {
        /* the service must be active */
        FWU8_DATA_LOCK();
        if (SXM_SERVICE_OK != status.service)
        {
            FWU8_DATA_UNLOCK();
            rc = SXM_E_STATE;
        }
        /* Prevent the thread from stopping and killing itself */
        else if (SXM_EPAL_OK == sxm_thread_isme(fwu8_threadId))
        {
            FWU8_DATA_UNLOCK();
            rc = SXM_E_BUSY;
        }
        else
        {
            FWU8_DATA_UNLOCK();
            sxm_fwu8_cleanup(TRUE, TRUE);
        }
    } while (FALSE);

    UNLOCK(apiMutex);
    return rc;
}

/***************************************************************************//**
 *
 * The function sxm_fwu_set_debug allows the application to change the
 * logging level on the fwu module once it has been initialized.
 *
 * \param[in] debugLevel Level of debugging desired
 *
 * \retval SXM_E_OK     set debug successful
 * \retval SXM_E_STATE  if service is not running
 *
 ******************************************************************************/
SXESDK_INTERNAL_API int sxm_fwu_set_debug(int debugLevel)
{

    int rc = SXM_E_OK;

    ENTER_API("(debugLevel: %d)", debugLevel);
    LOCK(apiMutex);

    FWU8_DATA_LOCK();
    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        fwu8_service->debug_level = (uint)debugLevel;
    }
    FWU8_DATA_UNLOCK();

    UNLOCK(apiMutex);
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 *
 * The sxm_fwu_get_debug function is used to get the debug level for the service.
 *
 * \param[out] pDebugLevel returned debug level
 *
 * \retval SXM_E_OK     on success
 * \retval SXM_E_STATE  if service is not running
 * \retval SXM_E_FAULT  if pDebugLevel is NULL
 *
 ******************************************************************************/
SXESDK_INTERNAL_API int sxm_fwu_get_debug(int *pDebugLevel)
{
    int rc = SXM_E_OK;

    ENTER_API("(pDebugLevel: %p)", pDebugLevel);
    LOCK(apiMutex);

    FWU8_DATA_LOCK();
    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == pDebugLevel)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        *pDebugLevel = (int)fwu8_service->debug_level;
        DEBUG_API("(*pDebugLevel: %d)", *pDebugLevel);
    }
    FWU8_DATA_UNLOCK();
    UNLOCK(apiMutex);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

#endif /* SXM_USE_FWU8 */