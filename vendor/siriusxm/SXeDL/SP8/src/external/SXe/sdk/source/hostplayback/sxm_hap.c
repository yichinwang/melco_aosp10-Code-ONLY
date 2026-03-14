/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_hap.c
 * \author Sergey Kotov
 * \date 10/20/2015
 *
 * Implementation of Host Audio Playback service
 *
 ******************************************************************************/

#include "sxm_build.h"

#if (!SXM_USE_GEN8)

#include "sxm_sxi.h"
#include <audio/sxm_hla_audio_incl.h>
#include <audio/sxm_audio_mode_tracker_incl.h>
#include <util/sxm_noname_internal.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_callback_incl.h>
#include <hostplayback/sxm_hap_internal.h>
#include <sxi/sxm_sxi_internal.h>


/** HAP service operational state */
typedef enum
{
    /* Steady states */
    HAP_STATE_IDLE = 0,
    HAP_STATE_PLAYBACK,
    HAP_STATE_PAUSE,

    /* Navigation transitional states */
    HAP_STATE_PLAYBACK_START_IN_PROGRESS,
    HAP_STATE_PLAYBACK_ABORT_IN_PROGRESS,
    HAP_STATE_PLAYBACK_PAUSE_IN_PROGRESS,
    HAP_STATE_PLAYBACK_RESUME_IN_PROGRESS,
    HAP_STATE_PLAYBACK_NORMAL_COMPLETION,
    HAP_STATE_PLAYBACK_ERROR_ABORTING,

} HAP_OP_STATE;

/** Host Audio Playback service message types */
typedef enum
{
    HAP_OP_PLAY,
    HAP_OP_ABORT,
    HAP_OP_PAUSE,
    HAP_OP_RESUME,

} HAP_MSG_TYPE;

/** Host Audio Playback service structure */
typedef struct
{

    UINT32 debugLevel;

    /** Mutex for internal data access */
    SXMMutex_t dataMutex;

    /** Application callback reporting function */
    SXM_HAP_REPORT_CALLBACK reportAppCallback;

    /**
     * Optional callback function
     * set by sxm_hap_set_internal_callback()
     */
    SXM_HAP_REPORT_CALLBACK internalCallback;

    /** Application callback function */
    void(*appCallback)(int, int);

    /* Operational state of the service */
    HAP_OP_STATE state;
    /* Playback result to report on playback completion */
    HAP_OPERATION_RESULT result;

    /** Audio data entries */
    HAP_AUDIO_DATA *audioData;
    byte numAudioDataEntries;

    /** Total size of audio data to play */
    uint numAudioBytesTotal;
    /** Current audio fragment index */
    byte currentEntryIdx;
    /**
     * Number of bytes sent at the beginning
     * of the current audio entry playback.
     */
    uint dataIndexOffset;
    /** Total size of sent audio data */
    uint numAudioBytesSent;

} HAP_SERVICE_STRUCT;

static HAP_SERVICE_STRUCT service;

/* Helper macros for sending messages to the service
   1. HAP_SEND(msg, var) to send a service specific message with data from 'var'
   2. HAP_SEND(msg) to send a service specific message with no data
*/
#define HAP_SEND(...) sxm_hap_send_message( \
    HLA_MSG_ARG_TYPE(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_PTR(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_SIZE(__VA_ARGS__))

static BOOL sxm_hap_send_message(HAP_MSG_TYPE msgType, const void *msgData, uint msgSize);

/******************************************************************************/
/*                 Internal implementation                                    */
/******************************************************************************/

/* Private macros */

#undef DEBUG_VAR
#define DEBUG_VAR (service.debugLevel)

#define DATA_LOCK() sxm_mutex_lock(&service.dataMutex)
#define DATA_UNLOCK() sxm_mutex_unlock(&service.dataMutex)

#define SXE_ERROR_TO_HAP_RESULT(rc) \
((SXM_E_TIMEOUT == (rc)) ? HAP_RESULT_FAIL_SXI_TIMEOUT : HAP_RESULT_FAIL_GENERAL)

#define HAP_ENCODE_STATUS(op_type, op_result) ((((op_type) << 8) | (op_result)))

/***************************************************************************//**
 *
 * Bogus function used when application callback is disabled.
 *
 * \param[in] type HAP Operation Type
 * \param[in] result HAP Operation Result
 *
 ******************************************************************************/
static void sxm_hap_report_app_dummy(HAP_OPERATION_TYPE type,
                                     HAP_OPERATION_RESULT result)
{
    UNUSED_VAR(type);
    UNUSED_VAR(result);

    return;
}

/***************************************************************************//**
 *
 * This function informs application that HAP service has something to report.
 *
 * \param[in] type HAP Operation Type
 * \param[in] result HAP Operation Result
 *
 ******************************************************************************/
static void sxm_hap_report_app_callback(HAP_OPERATION_TYPE type,
                                        HAP_OPERATION_RESULT result)
{
    sxm_callback_req(service.appCallback,
                     SXM_AUDIO_CALLBACK_HOST_AUDIO_PLAYBACK,
                     HAP_ENCODE_STATUS(type, result));

    return;
}

/***************************************************************************//**
 *
 * This function informs SXe internals that HAP service has something to report.
 *
 * \param[in] type HAP Operation Type
 * \param[in] result HAP Operation Result
 *
 ******************************************************************************/
static void sxm_hap_report_internal_callback(HAP_OPERATION_TYPE type,
                                             HAP_OPERATION_RESULT result)
{
    if (NULL != service.internalCallback) {
        service.internalCallback(type, result);
    }

    return;
}

/***************************************************************************//**
 *
 * This function informs both SXe internals and application
 * that HAP service has something to report.
 *
 * \param[in] type HAP Operation Type
 * \param[in] result HAP Operation Result
 *
 ******************************************************************************/
static void sxm_hap_report_all_callback(HAP_OPERATION_TYPE type,
                                        HAP_OPERATION_RESULT result)
{
    sxm_hap_report_internal_callback(type, result);

    service.reportAppCallback(type, result);

    return;
}

/***************************************************************************//**
 *
 * This function releases audio data entries and deletes audio data if required.
 *
 ******************************************************************************/
static void sxm_hap_release_audio_data(void)
{
    if (NULL != service.audioData)
    {
        byte audioDataIdx;

        for (audioDataIdx = 0;
             audioDataIdx < service.numAudioDataEntries;
             audioDataIdx++)
        {
            /* Delete audio data if required */
            if (service.audioData[audioDataIdx].deepCopy &&
                NULL != service.audioData[audioDataIdx].pData)
            {
                sxe_free(service.audioData[audioDataIdx].pData);
            }

            service.audioData[audioDataIdx].pData = NULL;
        }

        sxe_free(service.audioData);
        service.audioData = NULL;
    }

    service.numAudioDataEntries = 0;

    return;
}

/***************************************************************************//**
 *
 * This function adds audio data entries to the service. The functions makes
 * copy of data which deepCopy flag is TRUE for.
 *
 * \param[in] pAudioData array of audio data entries
 * \param[in] numAudioDataEntries number of elements in pAudioData array
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_INVAL  Invalid parameter
 * \retval SXM_E_NOMEM  Memory allocation failed
 *
 ******************************************************************************/
static int sxm_hap_add_audio_data(const HAP_AUDIO_DATA *inputData,
                                  byte numAudioDataEntries)
{
    int rc = SXM_E_OK;

    service.audioData =
        (HAP_AUDIO_DATA*)sxe_calloc(numAudioDataEntries, sizeof(HAP_AUDIO_DATA));
    if (NULL == service.audioData)
    {
        rc = SXM_E_NOMEM;
    }
    else
    {
        const HAP_AUDIO_DATA *pInputDataEntry;
        HAP_AUDIO_DATA *pNewDataEntry;

        service.numAudioDataEntries = 0;

        while (service.numAudioDataEntries < numAudioDataEntries)
        {
            pInputDataEntry = &inputData[service.numAudioDataEntries];

            if ((NULL == pInputDataEntry->pData) ||
                (0 == pInputDataEntry->numDataBytes) ||
                (FALSE == sxm_sxi_verify_audio_packet_params(pInputDataEntry->bitrate,
                                                             pInputDataEntry->encoderType)))
            {
                rc = SXM_E_INVAL;
                break;
            }

            pNewDataEntry = &service.audioData[service.numAudioDataEntries];

            /* Set or copy playback data */

            *pNewDataEntry = *pInputDataEntry;

            if (TRUE == pInputDataEntry->deepCopy)
            {
                /* Allocate data buffer */
                pNewDataEntry->pData =
                    (byte*)sxe_malloc(pInputDataEntry->numDataBytes);
                if (NULL == pNewDataEntry->pData)
                {
                    rc = SXM_E_NOMEM;
                    break;
                }

                /* Copy data */
                memcpy(pNewDataEntry->pData,
                       pInputDataEntry->pData,
                       pInputDataEntry->numDataBytes);
            }

            service.numAudioDataEntries++;
        }

        if (SXM_E_OK != rc)
        {
            sxm_hap_release_audio_data();
        }
    }

    return rc;
}

/***************************************************************************//**
 *
 * This function performs actual playback abort and releases audio data entries.
 *
 * \return SXe error code
 * \retval SXM_E_OK      Success
 * \retval SXM_E_TIMEOUT SXi command sending failed
 * \retval SXM_E_PIPE    Radio device I/O error
 *
 ******************************************************************************/
static int sxm_hap_do_abort(void)
{
    int rc = sxm_sxi_tune(SXI_ABORT_HOST_PLAYBACK, 0, 0, 0, 0);
    if (SXM_E_OK != rc)
    {
        sxm_hap_report_all_callback(HAP_OP_PLAYBACK_ABORT,
                                    SXE_ERROR_TO_HAP_RESULT(rc));
    }

    sxm_hap_release_audio_data();

    return rc;
}

/***************************************************************************//**
 *
 * This function performs playback abort,
 * sets state HAP_STATE_PLAYBACK_ERROR_ABORTING and saves result
 * wich shall be reported on playback completion handled in
 * sxm_hap_process_chan_select_ind().
 *
 * \param[in] result operation result to report on playback completion
 *
 ******************************************************************************/
static void sxm_hap_handle_playback_error(HAP_OPERATION_RESULT result)
{
    int rc = sxm_hap_do_abort();
    if (SXM_E_OK == rc)
    {
        /* Set appropriate state and save result.
           HAP_OP_PLAYBACK_PROGRESS with saved result shall be reported
           on playback completion */
        DATA_LOCK();
        service.state = HAP_STATE_PLAYBACK_ERROR_ABORTING;
        service.result = result;
        DATA_UNLOCK();
    }
    else
    {
        /* If failed to abort, report immediately */
        sxm_hap_report_all_callback(HAP_OP_PLAYBACK_PROGRESS, result);
    }

    return;
}

/***************************************************************************//**
 *
 * HAP playback start request (HLA_HAP_OP_PLAY) handler called in HLA thread.
 *
 ******************************************************************************/
static void sxm_hap_start_playback_handler(void)
{
    CURRENT_AUDIO_MODE activeMode = AUDIO_MODE_INDETERMINATE;

    /* Check if scan is in progress */
    sxm_audio_mode_tracker_get_active_mode(&activeMode);

    if ((AUDIO_MODE_CS_ACTIVE == activeMode) ||
        (AUDIO_MODE_TS_ACTIVE == activeMode))
    {
        /* Internal early callback for HAP_OP_PLAYBACK_START
           is called in sxm_hap_start_playback(),
           so call HAP_OP_PLAYBACK_PROGRESS with error here. */
        sxm_hap_report_internal_callback(HAP_OP_PLAYBACK_PROGRESS,
                                         HAP_RESULT_FAIL_NOT_ALLOWED);

        service.reportAppCallback(HAP_OP_PLAYBACK_START,
                                  HAP_RESULT_FAIL_NOT_ALLOWED);
    }
    else
    {
        int rc = sxm_sxi_tune(SXI_START_HOST_PLAYBACK, 0, 0, 0, 0);
        if (SXM_E_OK != rc)
        {
            sxm_hap_release_audio_data();

            DATA_LOCK();
            service.state = HAP_STATE_IDLE;
            DATA_UNLOCK();

            /* Internal early callback for HAP_OP_PLAYBACK_START
               is called in sxm_hap_start_playback(),
               so call HAP_OP_PLAYBACK_PROGRESS with error here. */
            sxm_hap_report_internal_callback(HAP_OP_PLAYBACK_PROGRESS,
                                             SXE_ERROR_TO_HAP_RESULT(rc));

            service.reportAppCallback(HAP_OP_PLAYBACK_START,
                                      SXE_ERROR_TO_HAP_RESULT(rc));
        }
        else
        {
            byte audioDataIdx = 0;
            HAP_AUDIO_DATA *pAudioData;

            DATA_LOCK();

            /* Calculate total number of audio data bytes */
            service.numAudioBytesTotal = 0;
            while (audioDataIdx < service.numAudioDataEntries)
            {
                pAudioData = &service.audioData[audioDataIdx++];

                service.numAudioBytesTotal += pAudioData->numDataBytes;
            }

            /* Reset playback indexes */
            service.currentEntryIdx = 0;
            service.dataIndexOffset = 0;
            service.numAudioBytesSent = 0;

            service.state = HAP_STATE_PLAYBACK;

            DATA_UNLOCK();

            service.reportAppCallback(HAP_OP_PLAYBACK_START, HAP_RESULT_SUCCESS);
        }
    }

    return;
}

/***************************************************************************//**
 *
 * HAP playback abort request (HLA_HAP_OP_ABORT) handler called in HLA thread.
 *
 ******************************************************************************/
static void sxm_hap_abort_playback_handler(void)
{
    sxm_hap_do_abort();
    return;
}

/***************************************************************************//**
 *
 * HAP playback pause request (HLA_HAP_OP_PAUSE) handler called in HLA thread.
 *
 ******************************************************************************/
static void sxm_hap_pause_playback_handler(void)
{
    DATA_LOCK();
    service.state = HAP_STATE_PAUSE;
    DATA_UNLOCK();

    sxm_hap_report_all_callback(HAP_OP_PLAYBACK_PAUSE, HAP_RESULT_SUCCESS);

    return;
}

/***************************************************************************//**
 *
 * HAP playback resume request (HLA_HAP_OP_RESUME) handler called in HLA thread.
 *
 ******************************************************************************/
static void sxm_hap_resume_playback_handler(void)
{
    DATA_LOCK();
    service.state = HAP_STATE_PLAYBACK;
    DATA_UNLOCK();

    sxm_hap_report_all_callback(HAP_OP_PLAYBACK_RESUME, HAP_RESULT_SUCCESS);

    return;
}

/***************************************************************************//**
 *
 * AudioRequestInd message handler called in HLA thread.
 *
 * \param[in] pData pointer to message structure
 *
 ******************************************************************************/
void sxm_hap_process_audio_request_ind(const AudioRequestInd * ind)
{
    HAP_AUDIO_DATA *pCurrentAudioData;
    uint currentDataIndex;
    uint numBytesToSend;
    byte playbackStatus = 0;
    int rc;

    DATA_LOCK();

    if (HAP_STATE_PLAYBACK != service.state)
    {
        DATA_UNLOCK();
        return;
    }

    if (ind->rbi >= service.numAudioBytesTotal)
    {
        DATA_UNLOCK();
        sxm_hap_handle_playback_error(HAP_RESULT_FAIL_GENERAL);
        return;
    }

    /* Update playback indexes */

    pCurrentAudioData = &service.audioData[service.currentEntryIdx];

    service.numAudioBytesSent = ind->rbi;

    /* Calculate offset from the beginning
       of the current audio entry data. */
    currentDataIndex = ind->rbi - service.dataIndexOffset;

    if (currentDataIndex == pCurrentAudioData->numDataBytes)
    {
        /* The last packet of the current audio entry was previously sent. */

        /* Update current data entry beginning offset */
        service.dataIndexOffset += pCurrentAudioData->numDataBytes;
        pCurrentAudioData = &service.audioData[++service.currentEntryIdx];
        currentDataIndex = 0;
    }

    numBytesToSend = pCurrentAudioData->numDataBytes - currentDataIndex;

    if (numBytesToSend <= SXI_SP_MAX_AUDIO_PACKET_BYTES)
    {
        /* Check if the current audio entry is the last one */
        if (service.currentEntryIdx == (service.numAudioDataEntries - 1))
        {
            /* This is the last packet to send */
            playbackStatus = SXI_AUDIO_PLAYBACK_STATUS_LAST_MASK;

            service.state = HAP_STATE_PLAYBACK_NORMAL_COMPLETION;
        }
    }
    else
    {
        /* Send maximum allowed amount of audio data */
        numBytesToSend = SXI_SP_MAX_AUDIO_PACKET_BYTES;
    }

    DATA_UNLOCK();

    rc = sxm_sxi_playback_audio_packet(ind->rbi,
                                       pCurrentAudioData->encoderType,
                                       pCurrentAudioData->bitrate,
                                       playbackStatus,
                                       (ushort)numBytesToSend,
                                       pCurrentAudioData->pData + currentDataIndex);
    if (SXM_E_OK == rc)
    {
        sxm_hap_report_all_callback(HAP_OP_PLAYBACK_PROGRESS, HAP_RESULT_SUCCESS);
    }
    else
    {
        sxm_hap_handle_playback_error(SXE_ERROR_TO_HAP_RESULT(rc));
    }

    return;
}

/***************************************************************************//**
 *
 * ChanSelectInd message handler called in HLA thread.
 *
 * \param[in] pData pointer to message structure
 *
 ******************************************************************************/
void sxm_hap_process_chan_select_ind(const AudioTune * ind)
{
    /* ChanSelect indication means playback completion by default */
    HAP_OPERATION_TYPE operationTypeToReport = HAP_OP_PLAYBACK_COMPLETE;
    HAP_OPERATION_RESULT operationResultToReport = HAP_RESULT_SUCCESS;
    BOOL isStateAppropriate = TRUE;

    UNUSED_VAR(ind);

    DATA_LOCK();

    switch (service.state) {

        case HAP_STATE_PLAYBACK_NORMAL_COMPLETION:
        {
            /* Playback completion */
            sxm_hap_release_audio_data();
        }
        break;

        case HAP_STATE_PLAYBACK_ABORT_IN_PROGRESS: {
            operationTypeToReport = HAP_OP_PLAYBACK_ABORT;
            operationResultToReport = HAP_RESULT_SUCCESS;
        }
        break;

        case HAP_STATE_PLAYBACK_ERROR_ABORTING: {
            operationTypeToReport = HAP_OP_PLAYBACK_PROGRESS;
            operationResultToReport = service.result;
        }
        break;

        default:
        {
            isStateAppropriate = FALSE;
            DATA_UNLOCK();
        }
        break;
    }

    /* If indication is received in inappropriate state, ignore it. */
    if (TRUE == isStateAppropriate)
    {
        /* Update progress */
        service.numAudioBytesSent = service.numAudioBytesTotal;

        /* Update state */
        service.state = HAP_STATE_IDLE;

        DATA_UNLOCK();

        /* Notify the application */
        sxm_hap_report_all_callback(operationTypeToReport, operationResultToReport);
    }

    return;
}

/******************************************************************************/
/*                 Internal API                                               */
/******************************************************************************/

/***************************************************************************//**
 *
 * The start routine starts the Host Audio Playback service
 *
 * \param[in] callback a routine which will get called when application
 *                     need to be notified by the service
 *
 * \return SXe error code
 * \retval SXM_E_OK     Success
 * \retval SXM_E_ERROR  General error
 *
 * \note A part of HLA initialization procedure
 *       Executed under exclusive lock. Must be free of other HLA locks.
 *
 ******************************************************************************/
int sxm_hap_start(void(*callback)(int, int), int debugLevel)
{
    int rc = SXM_E_ERROR;

    /* initialize service memory */
    memset(&service, 0, sizeof(service));

    service.debugLevel = debugLevel;

    /* create data protection mutex (recursive) */
    if (sxm_mutex_init(&service.dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == SXM_EPAL_OK) {
        service.appCallback = callback;
        service.reportAppCallback = sxm_hap_report_app_callback;
        service.state = HAP_STATE_IDLE;
        rc = SXM_E_OK;
    }

    return rc;
}

/***************************************************************************//**
 *
 * The stop routine stops the Host Audio Playback service
 *
 * \note A part of HLA termination procedure
 *       Executed under exclusive lock. Must be free of other HLA locks.
 *
 ******************************************************************************/
void sxm_hap_stop(void)
{
    DATA_LOCK();
    service.state = HAP_STATE_IDLE;
    DATA_UNLOCK();

    /* Inform app service is stopped */
    sxm_hap_report_all_callback(HAP_OP_SERVICE_STOP, HAP_RESULT_SUCCESS);

    sxm_mutex_destroy(&service.dataMutex);

    return;
}

/***************************************************************************//**
 *
 * The routine sets additional callback to use internally by SXe.
 *
 * \param[in] callback a routine which will get called when application
 *                     need to be notified by the service. Can be NULL
 *                     to disable additional callback.
 *
 * \return SXe error code
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  service is not started
 *
 ******************************************************************************/
int sxm_hap_set_internal_callback(SXM_HAP_REPORT_CALLBACK callback)
{
    int rc = SXM_E_STATE;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        service.internalCallback = callback;
        rc = SXM_E_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/***************************************************************************//**
 *
 * HAP service events handler called in HLA thread
 *
 * \param[in] msgType type of message
 * \param[in] msgData message data
 * \param[in] msgSize message data size
 *
 * \note Executed in the context of HLA service thread, all private data
 *       are valid and HLA is running for sure. No extra checks
 *       needed here and in the callees.
 ******************************************************************************/
void sxm_hap_process(uint msgType, const void * msgData, uint msgSize)
{
    UNUSED_VAR(msgData);
    UNUSED_VAR(msgSize);

    switch(msgType) {
        case HAP_OP_PLAY:
            sxm_hap_start_playback_handler();
            break;
        case HAP_OP_ABORT:
            sxm_hap_abort_playback_handler();
            break;
        case HAP_OP_PAUSE:
            sxm_hap_pause_playback_handler();
            break;
        case HAP_OP_RESUME:
            sxm_hap_resume_playback_handler();
            break;
        default:
            break;
    }

    return;
}

/******************************************************************************/
/*                Host Audio Playback Service High Level API                  */
/******************************************************************************/

/***************************************************************************//**
 *
 * \brief Enables/disables application level callbacks
 *
 * Provides ability to turn on/off application level callbacks.
 * The service will continue to run even if application callbacks are disabled.
 * This is used to save CPU cycles where application may be in mode where
 * callbacks for a particular service are not needed.
 * Internally to the service it will eliminate additional context switches
 * associated with performing callback.
 *
 * \param[in] enable  TRUE list change callbacks are enabled and FALSE otherwise
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  HAP service is not started
 *
 ******************************************************************************/
int sxm_hap_application_callback_enable(BOOL enable)
{
    int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    ENTER_API("enable: %s", enable ? "TRUE" : "FALSE");
    if (IS_SERVICE_RUNNING_OK())
    {
        service.reportAppCallback =
            enable ? sxm_hap_report_app_callback : sxm_hap_report_app_dummy;
    }
    else
    {
        rc = SXM_E_STATE;
    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    SERVICE_UNLOCK();

    return rc;
}

/***************************************************************************//**
 *
 * \brief Playback start request
 *
 * \param[in] pAudioData array of audio data entries
 * \param[in] numAudioDataEntries number of elements in pAudioData array
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  HAP service is not started
 * \retval SXM_E_BUSY   Service is in inappropriate state
 *                      (playing, paused or stopping)
 * \retval SXM_E_INVAL  Invalid parameter
 * \retval SXM_E_FAULT  NULL parameter
 * \retval SXM_E_ERROR  General error
 * \retval SXM_E_NOMEM  Memory allocation failed
 *
 ******************************************************************************/
int sxm_hap_start_playback(const HAP_AUDIO_DATA *pAudioData, byte numAudioDataEntries)
{
    int rc;

    ENTER_API("pAudioData: %p, numAudioDataEntries: %u",
              pAudioData, numAudioDataEntries);

    if (NULL != pAudioData)
    {
        if (numAudioDataEntries > 0)
        {
            SERVICE_LOCK_SHARED();
            if (IS_SERVICE_RUNNING_OK())
            {
                DATA_LOCK();
                if (HAP_STATE_IDLE == service.state)
                {
                    rc = sxm_hap_add_audio_data(pAudioData, numAudioDataEntries);
                    if (SXM_E_OK == rc)
                    {
                        if (TRUE == HAP_SEND(HAP_OP_PLAY))
                        {
                            service.state = HAP_STATE_PLAYBACK_START_IN_PROGRESS;

                            /* Early report internal callback
                               for the case if SXi is extensivly used by another module (i.e. FWU),
                               so it should be postponed as soon as possible
                               to let Host Playback start without delays. */
                            sxm_hap_report_internal_callback(HAP_OP_PLAYBACK_START, HAP_RESULT_SUCCESS);
                        }
                        else
                        {
                            sxm_hap_release_audio_data();
                            rc = SXM_E_ERROR;
                        }
                    }
                }
                else
                {
                    rc = SXM_E_BUSY;
                }
                DATA_UNLOCK();
            }
            else
            {
                rc = SXM_E_STATE;
            }
            SERVICE_UNLOCK();
        }
        else
        {
            rc = SXM_E_INVAL;
        }
    }
    else
    {
        rc = SXM_E_FAULT;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    return rc;
}

/***************************************************************************//**
 *
 * \brief Playback abort request
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  HAP service is not started
 * \retval SXM_E_ERROR  General error
 *
 ******************************************************************************/
int sxm_hap_abort_playback(void)
{
    int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    ENTER_API("");
    if (IS_SERVICE_RUNNING_OK())
    {
        DATA_LOCK();
        if ((HAP_STATE_PAUSE == service.state) ||
            (HAP_STATE_PLAYBACK == service.state) ||
            (HAP_STATE_PLAYBACK_NORMAL_COMPLETION == service.state))
        {
            if (TRUE == HAP_SEND(HAP_OP_ABORT))
            {
                service.state = HAP_STATE_PLAYBACK_ABORT_IN_PROGRESS;
            }
            else
            {
                rc = SXM_E_ERROR;
            }
        }
        else
        {
            rc = SXM_E_STATE;
        }
        DATA_UNLOCK();
    }
    else
    {
        rc  = SXM_E_STATE;
    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    SERVICE_UNLOCK();

    return rc;
}

/***************************************************************************//**
 *
 * \brief Playback pause request
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  HAP service is not started
 * \retval SXM_E_BUSY   Playback cannot be paused
 *                      because all audio data is sent to the module
 * \retval SXM_E_ERROR  General error
 *
 ******************************************************************************/
int sxm_hap_pause_playback(void)
{
    int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    ENTER_API("");
    if (IS_SERVICE_RUNNING_OK())
    {
        DATA_LOCK();
        if (HAP_STATE_PLAYBACK == service.state)
        {
            /* Playback cannot be paused if all data packets are sent already */
            if (SXI_SP_MAX_AUDIO_PACKET_BYTES < (service.numAudioBytesTotal - service.numAudioBytesSent))
            {
                if (TRUE == HAP_SEND(HAP_OP_PAUSE))
                {
                    service.state = HAP_STATE_PLAYBACK_PAUSE_IN_PROGRESS;
                }
                else
                {
                    rc = SXM_E_ERROR;
                }
            }
            else
            {
                rc = SXM_E_BUSY;
            }
        }
        else
        {
            rc = SXM_E_STATE;
        }
        DATA_UNLOCK();
    }
    else
    {
        rc = SXM_E_STATE;
    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    SERVICE_UNLOCK();

    return rc;
}

/***************************************************************************//**
 *
 * \brief Playback resume request
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  HAP service is not started
 * \retval SXM_E_ERROR  General error
 *
 ******************************************************************************/
int sxm_hap_resume_playback(void)
{
    int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    ENTER_API("");
    if (IS_SERVICE_RUNNING_OK())
    {
        DATA_LOCK();
        if (HAP_STATE_PAUSE == service.state)
        {
            if (TRUE == HAP_SEND(HAP_OP_RESUME))
            {
                service.state = HAP_STATE_PLAYBACK_RESUME_IN_PROGRESS;
            }
            else
            {
                rc = SXM_E_ERROR;
            }
        }
        else
        {
            rc = SXM_E_STATE;
        }
        DATA_UNLOCK();
    }
    else
    {
        rc = SXM_E_STATE;
    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    SERVICE_UNLOCK();

    return rc;
}

/***************************************************************************//**
 *
 * This function returns TRUE if HAP service is running
 *
 * \return Boolean
 * \retval TRUE     Service is running
 * \retval FALSE    Service is not running
 *
 ******************************************************************************/
BOOL sxm_hap_is_playback_in_progress(void)
{
    BOOL ret = FALSE;

    SERVICE_LOCK_SHARED();
    ENTER_API("");
    if (IS_SERVICE_RUNNING_OK())
    {
        DATA_LOCK();
        if (HAP_STATE_IDLE != service.state)
        {
            ret = TRUE;
        }
        DATA_UNLOCK();
    }
    LEAVE_API("%s", ret ? "TRUE" : "FALSE");
    SERVICE_UNLOCK();

    return ret;
}

/***************************************************************************//**
 *
 * \brief Extracts current HAP playback progress information
 *
 * \param[out] pInfo pointer to playback information structure
 *                   which will get populated
 *
 * \retval SXM_E_OK     Playback info extracted
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_FAULT  NULL parameter
 *
 ******************************************************************************/
int sxm_hap_extract_playback_info(HAP_PLAYBACK_INFO_STRUCT *pInfo)
{
    int rc = SXM_E_OK;

    ENTER_API("pInfo: %p", pInfo);

    if (NULL != pInfo)
    {
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK())
        {
            DATA_LOCK();
            if (HAP_STATE_IDLE != service.state)
            {
                HAP_AUDIO_DATA *pAudioData = &service.audioData[service.currentEntryIdx];

                if (HAP_STATE_PAUSE == service.state)
                {
                    pInfo->playbackStatus = HAP_PLAYBACK_PAUSED;
                }
                else
                {
                    pInfo->playbackStatus = HAP_PLAYBACK_PLAYING;
                }

                pInfo->currentFragmentIndex = service.currentEntryIdx;

                pInfo->currentProgress =
                    (byte)(((service.numAudioBytesSent - service.dataIndexOffset) * 100U)
                        / pAudioData->numDataBytes);

                pInfo->overallProgress = (byte)((service.numAudioBytesSent * 100)
                                                    / service.numAudioBytesTotal);
            }
            else
            {
                pInfo->playbackStatus = HAP_PLAYBACK_STOPPED;
                pInfo->currentFragmentIndex = 0;
                pInfo->currentProgress = 0;
                pInfo->overallProgress = 0;
            }
            DATA_UNLOCK();
        }
        else
        {
            rc = SXM_E_STATE;
        }
        SERVICE_UNLOCK();
    }
    else
    {
        rc = SXM_E_FAULT;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
*
* Function    :  sxm_hap_send_message
*
* Description :  Sends a HAP-specific message
*
* Description :  Sends a service-specific message
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  Returns TRUE if successful and FALSE otherwise
********************************************************************************/
static BOOL sxm_hap_send_message(HAP_MSG_TYPE msgType, const void *msgData, uint msgSize)
{
    return sxm_hla_audio_send_any_message(HLA_HAP_SPECIFIC, msgType, msgData, msgSize, FALSE);
}

#endif /* !SXM_USE_GEN8 */
