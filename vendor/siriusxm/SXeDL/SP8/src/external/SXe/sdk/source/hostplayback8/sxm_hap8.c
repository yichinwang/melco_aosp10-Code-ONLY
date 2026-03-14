/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_hap8.c
 * \author SXM
 * \date 10/20/2017
 *
 * Implementation of Host Audio Playback (Alert Playback) service for GEN8
 *
 ******************************************************************************/

#include "sxm_build.h"

#if (SXM_USE_GEN8)

#define DEBUG_TAG "hap8"

#include <hostplayback8/sxm_hap8_internal.h>
#include <audio8/sxm_hla_audio8_incl.h>
#include <audio8/sxm_audio8_mode_tracker_incl.h>
#include <util/sxm_noname_internal.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_callback_incl.h>
#include <sxi8/sxm_sxi8_internal.h>
#include <sxm_stdtrace.h>
#include <channelscan8/sxm_cs8_incl.h>

/** Maximum number of Host-defined Alerts */
#define HAP_NUM_HOST_ALERT_IDS_MAX (HAP_HOST_ALERT_ID_LAST - HAP_HOST_ALERT_ID_FIRST + 1)
#define HAP_NUM_HOST_ALERT_AD_IDS_MAX (HAP_HOST_ALERT_AD_ID_LAST - HAP_HOST_ALERT_AD_ID_FIRST + 1)
#define HAP_NUM_HOST_ALERT_IDS_TOTAL (HAP_NUM_HOST_ALERT_IDS_MAX + HAP_NUM_HOST_ALERT_AD_IDS_MAX)
/** HAP service operational state */
typedef enum
{
    /* Steady states */
    HAP_STATE_IDLE = 0,
    HAP_STATE_PLAYBACK,
    HAP_STATE_PAUSE,

    /* Navigation transitional states */
    HAP_STATE_PLAYBACK_START_IN_PROGRESS,
    
} HAP_OP_STATE;

/** Host Audio Playback service message types */
typedef enum
{
    HAP_OP_PLAY,
    HAP_OP_ABORT,
    HAP_OP_PAUSE,
    HAP_OP_RESUME,

    /* AD operattions */
    HAP_OP_AD_SCHEDULE,
    HAP_OP_AD_CANCEL
    
} HAP_MSG_TYPE;

/** Host Audio Playback Ad schedule status */
typedef enum
{
    HAP_AD_PLAY_IDLE,
    HAP_AD_PLAY_SCHEDULE,
    
} HAP_AD_PLAY_STATE;


/** Host Audio Playback Ad imminent  status */
typedef enum
{
    HAP_AD_PLAY_NOT_IMMINENT,
    HAP_AD_PLAY_IMMINENT,
    
} HAP_AD_IMMINENT_STATUS;


/** Host-defined Alert properties for alerts */
typedef struct
{
    /**
     * Flag indicating force loading by \ref sxm_hap_load_audio_data().
     * FALSE if not loaded or loaded as a result of \ref sxm_hap_start_playback().
     */
    BOOL forceLoaded;

    /** Host - defined Alert ID corresponding to the loaded audio segment */
    HAP_ALERT_ID alertId;

    /** Number of input audio clips loaded as one segment */
    byte numAudioDataEntries;

    /** Array of loaded audio clips' CRCs */
    ushort *pAudioDataEntryCrc; 
     
} HAP_LOADED_AUDIO_PROPERTIES;


/** Host-defined Alert properties for Ads */
typedef struct
{

   /* a flag to determine if the audio ad data was loaded to 
   module and it is valid for the current schedule ads to be played */
   BOOL loaded;

   /* A global ID provided by the higher layer to identify the 
        Ad corresponding to this Alert. */
   UINT32 adId;

   /* adjustment to the base audio volume set by the Host. The 
        volume adjustment will apply as long as the corresponding Alert is 
        playing. The range of values is -20 thru 20 */
   INT8 volAdj; 
     
} HAP_LOADED_AUDIO_AD_PROPERTIES;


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
     * set by \ref sxm_hap_set_internal_callback()
     */
    SXM_HAP_REPORT_CALLBACK internalCallback;

    /** Application callback function */
    void(*appCallback)(int, int);

    /* Operational state of the service */
    HAP_OP_STATE state;

    /* AD ONLY - HAP Ad play state (is it schedule or cancel) */
    HAP_AD_PLAY_STATE adPlayState;

    /** Host-defined Alerts cache  for alerts */
    HAP_LOADED_AUDIO_PROPERTIES loadedAudioProps[HAP_NUM_HOST_ALERT_IDS_MAX];

    /** AD ONLY - Host-defined Alerts cache  for ads */
    HAP_LOADED_AUDIO_AD_PROPERTIES loadedAudioAdProps[HAP_NUM_HOST_ALERT_AD_IDS_MAX];
    
    /** Alert ID currently being played */
    HAP_ALERT_ID currentPlaybackAlertId;

    /** Volume Adjustment applied for every Alert Playback */
    INT8 volumeAdjustment;

    /** Playback progress value in percent */
    byte playbackProgress;

    /* mechanism for stale state timeout */
    UINT8 nowPlayingDispatchCount;

    /* AD ONLY - the retune parameter */
    HAP_RETUNE_TYPE retune;

    /* AD ONLY - cancel AD on channel change */
    BOOL cancelAdOnChnChange;

    /* AD ONLY tune sid */
    UINT16 tuneSid;

    /* TODO : After phase 1 development may combine adModPendStatus  with adPlayState */
    /* AD ONLY - HAP Ad play state (is it schedule or cancel) */
    HAP_AD_PLAY_STATE adModPendStatus;

    /*AD ONLY ---  Indicate whether an AD is imminent */
    HAP_AD_IMMINENT_STATUS adImminentStatus;

    /* Now playing dispatch data */
    SXMModuleNowPlayingDispatch lastNowPlayingDispatch;

    /* AD ONLY --- error response from module when scheduling or canceling an ad */
    SXMModuleAdControlErrorResponse adControlErrorResponse;

    /* AD ONLY --- error alert packet error response */
    SXMModuleAlertPacketErrrorResponse alertPacketErrorResponse;

} HAP_SERVICE_STRUCT;

/* Helper macros for sending messages to the service
   1. HAP_SEND(msg, var) to send a service specific message with data from 'var'
   2. HAP_SEND(msg) to send a service specific message with no data
*/
#define HAP_SEND(...) sxm_hap_send_message( \
    HLA_MSG_ARG_TYPE(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_PTR(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_SIZE(__VA_ARGS__))

static HAP_SERVICE_STRUCT service;

#ifdef SXM_HAP8_DEBUG
#define HAP_DBG_LOG sxm_file_log
#define HAP_ERR_LOG PLOG_PKT
#else
#define HAP_DBG_LOG(...)
#define HAP_ERR_LOG(...)
#endif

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

#define HAP_AUDIO_ENTRY_BY_ID(_alertId) \
    (&service.loadedAudioProps[(_alertId) - HAP_HOST_ALERT_ID_FIRST])

#define HAP_IS_HOST_ALERT_ID(_alertId) \
    IS_IN_RANGE(_alertId, HAP_HOST_ALERT_ID_FIRST, HAP_HOST_ALERT_ID_LAST)

#define HAP_IS_MODULE_ALERT_ID(_alertId) \
    IS_IN_RANGE(_alertId, HAP_MODULE_ALERT_ID_FIRST, HAP_MODULE_ALERT_ID_LAST)


/******************************************************************************/
/*                 external functons                                          */
/******************************************************************************/

extern UINT16 get_last_tune_sid(void);


/***************************************************************************//**
 *
 * This function sends a HAP-specific message.
 *
 * \param[in] msgType message type
 * \param[in] msgData pointer to message data
 * \param[in] msgSize message data size in bytes
 *
 * \retval TRUE if successful, FALSE otherwise
 *
 ******************************************************************************/
static BOOL sxm_hap_send_message(HAP_MSG_TYPE msgType, const void *msgData, uint msgSize)
{
    return sxm_hla_audio_send_any_message(HLA_HAP_SPECIFIC, msgType, msgData, msgSize, FALSE);
}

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
 * This function releases loaded audio data entry.
 *
 ******************************************************************************/
static void release_loaded_audio_entry(HAP_LOADED_AUDIO_PROPERTIES *pEntry)
{
    if (0 != pEntry->numAudioDataEntries)
    {
        if (NULL != pEntry->pAudioDataEntryCrc)
        {
            sxe_free(pEntry->pAudioDataEntryCrc);
            pEntry->pAudioDataEntryCrc = NULL;
        }

        /* Mark the entry as empty */
        pEntry->forceLoaded = FALSE;
        pEntry->numAudioDataEntries = 0;
    }

    return;
}

/***************************************************************************//**
 *
 * This function performs release the audio ad entry 
 *
 * \return SXe error code
 * \retval SXM_E_OK      Success
 * \retval SXM_E_TIMEOUT SXi command sending failed
 * \retval SXM_E_PIPE    Radio device I/O error
 *
 ******************************************************************************/
static void release_loaded_ad_audio_entry(void)
{
    UINT8 ad_i;
    
    /* release the ad's slot */
    for(ad_i = 0; ad_i < HAP_NUM_HOST_ALERT_AD_IDS_MAX; ad_i++)
    {
        /* clear the slots */
        service.loadedAudioAdProps[ad_i].loaded = FALSE;
    }
    
    /* No Ads scheduled  */
    service.cancelAdOnChnChange = FALSE;
    service.tuneSid = SXM_ARCH_NUM_SIDS;
    service.adPlayState = HAP_AD_PLAY_IDLE;
}

/***************************************************************************//**
 *
 * This function verifies audio properties validity
 * (i.e. encoder, bitrate and data size).
 *
 * \param[in] pAudioData pointer to input audio data
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_INVAL  Invalid audio properties
 *
 ******************************************************************************/
static int verify_audio_data_entry(const HAP_AUDIO_DATA *pAudioData)
{
    int rc = SXM_E_OK;

    if ((NULL == pAudioData->pData) ||
        (pAudioData->numDataBytes < SXI8_ALERT_NUM_OF_BYTES_MIN) ||
        (FALSE == sxm_sxi_verify_audio_packet_params(pAudioData->bitrate,
                                                     (byte) pAudioData->encoderType)))
    {
        rc = SXM_E_INVAL;
    }

    return rc;
}

/***************************************************************************//**
 *
 * This function verifies input audio properties validity
 * (i.e. encoder, bitrate and data size) as well as checks that
 * all audio data entries have the same audio properties.
 *
 * \param[in] pAudioData array of audio data entries
 * \param[in] numAudioDataEntries number of elements in pAudioData array
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_FAULT  NULL pInputData parameter
 * \retval SXM_E_INVAL  Invalid audio properties
 *
 ******************************************************************************/
static int verify_input_audio_data(const HAP_AUDIO_DATA *pInputData,
                                   byte numAudioDataEntries)
{
    int rc = SXM_E_OK;

    if (NULL == pInputData)
    {
        rc = SXM_E_FAULT;
    }
    else if (0 == numAudioDataEntries)
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        byte inputAudioIdx = 0;
        uint numAudioBytesTotal = pInputData[0].numDataBytes;

        rc = verify_audio_data_entry(&pInputData[0]);
        if (SXM_E_OK == rc)
        {
            /* Check if all entries are valid and have the same bitrate,
                otherwise they shall not be loaded as one audio segment. */
            for (inputAudioIdx = 1;
                 inputAudioIdx < numAudioDataEntries;
                 ++inputAudioIdx)
            {
                if ((pInputData[inputAudioIdx].bitrate ==
                     pInputData[inputAudioIdx - 1].bitrate)
                    &&
                    (pInputData[inputAudioIdx].encoderType ==
                     pInputData[inputAudioIdx - 1].encoderType))
                {
                    rc = verify_audio_data_entry(&pInputData[inputAudioIdx]);
                    if (SXM_E_OK != rc)
                    {
                        break;
                    }

                    numAudioBytesTotal += pInputData[inputAudioIdx].numDataBytes;
                }
                else
                {
                    rc = SXM_E_INVAL;
                    break;
                }
            }

            if (numAudioBytesTotal > SXI8_ALERT_NUM_OF_BYTES_MAX)
            {
                rc = SXM_E_INVAL;
            }
        }
    }

    return rc;
}

/***************************************************************************//**
 *
 * This function checks if specified audio data is already loaded to the Module
 * and returns appropriate host-defined Alert ID or HAP_ALERT_ID_INVALID if no
 * corresponding audio entry found.
 *
 * \param[in] pAudioData input audio data array
 * \param[in] numAudioDataEntries number of elements in pAudioData array
 *
 *\return Valid Host-defined Alert ID if successful, HAP_ALERT_ID_INVALID otherwise.
 *
 ******************************************************************************/
static HAP_ALERT_ID find_loaded_audio_entry(const HAP_AUDIO_DATA *pInputData,
                                            byte numAudioDataEntries)
{
    byte audioEntryIdx;
    HAP_LOADED_AUDIO_PROPERTIES *pAudioProps;
    HAP_ALERT_ID retAudioId = HAP_ALERT_ID_INVALID;

    for (audioEntryIdx = 0;
         audioEntryIdx < HAP_NUM_HOST_ALERT_IDS_MAX;
         ++audioEntryIdx)
    {
        pAudioProps = &service.loadedAudioProps[audioEntryIdx];

        if (numAudioDataEntries == pAudioProps->numAudioDataEntries)
        {
            byte inputAudioIdx;

            for (inputAudioIdx = 0;
                 inputAudioIdx < numAudioDataEntries;
                 ++inputAudioIdx)
            {
                ushort inputCrc = sxm_crc16_calculate(pInputData[inputAudioIdx].pData,
                                                pInputData[inputAudioIdx].numDataBytes);
                if (inputCrc != pAudioProps->pAudioDataEntryCrc[inputAudioIdx])
                {
                    break;
                }
            }

            if (inputAudioIdx == numAudioDataEntries)
            {
                /* Match found */
                retAudioId = pAudioProps->alertId;
                break;
            }
        }
    }

    return retAudioId;
}

/***************************************************************************//**
 *
 * This function checks if there is an available audio entry to use
 * (empty entry or entry with forceLoaded flag equal to FALSE)
 * and provides the caller with the appropriate audio entry if available.
 *
 * \param[in] numAudioDataEntries number of audio data in the audio entry
 * \param[out] pRc SXe return code:
 *                 SXM_E_OK       Success
 *                 SXM_E_NOMEM    Memory allocation failed
 *                 SXM_E_RESOURCE There is no available audio entry
 *
 * \return Pointer to the valid audio entry if available, NULL otherwise.
 *
 ******************************************************************************/
static HAP_LOADED_AUDIO_PROPERTIES * get_available_audio_entry(byte numAudioDataEntries, int *pRc)
{
    byte entryIdx;
    int rc = SXM_E_OK;
    int eligibleEntryIdx = -1;
    HAP_LOADED_AUDIO_PROPERTIES *pRet = NULL;

    for (entryIdx = 0; entryIdx < HAP_NUM_HOST_ALERT_IDS_MAX; ++entryIdx)
    {
        if (0 == service.loadedAudioProps[entryIdx].numAudioDataEntries)
        {
            eligibleEntryIdx = entryIdx;
            break;
        }

        if (FALSE == service.loadedAudioProps[entryIdx].forceLoaded)
        {
            eligibleEntryIdx = entryIdx;
            break;
        }
    }

    if (eligibleEntryIdx >= 0)
    {
        pRet = &service.loadedAudioProps[eligibleEntryIdx];

        release_loaded_audio_entry(pRet);

        /* Allocate CRCs array */
        pRet->pAudioDataEntryCrc =
            sxe_calloc(numAudioDataEntries, sizeof(ushort));
        if (NULL != pRet->pAudioDataEntryCrc)
        {
            pRet->numAudioDataEntries = numAudioDataEntries;
            pRet->alertId =
                (HAP_ALERT_ID)(eligibleEntryIdx + HAP_HOST_ALERT_ID_FIRST);
        }
        else
        {
            pRet = NULL;
            rc = SXM_E_NOMEM;
        }
    }
    else
    {
        rc = SXM_E_RESOURCE;
    }

    if (NULL != pRc)
    {
        *pRc = rc;
    }

    return pRet;
}

/***************************************************************************//**
 *
 * This function loads audio data clips to the radio module.
 *
 * \param[in] pAudioData array of audio data entries
 * \param[in] numAudioDataEntries number of elements in pAudioData array
 * \param[in] forceLoad flag indicating force loading by HAP API
 * \param[out] pAudioId pointer to HAP_ALERT_ID populated with the Host-defined
 *                      Alert ID corresponding to the loaded audio segment.
 *
 * \retval SXM_E_OK         Success
 * \retval SXM_E_NOMEM      Memory allocation failed
 * \retval SXM_E_RESOURCE   All Alert IDs are occupied
 * \retval SXM_E_INVAL      Invalid parameter
 * \retval SXM_E_FAULT      NULL parameter
 * \retval SXM_E_ERROR      SXi message error
 * \retval SXM_E_TIMEOUT    SXi message timeout
 *
 ******************************************************************************/
static int sxm_hap_load_audio_data_internal(const HAP_AUDIO_DATA *pInputData,
                                            byte numAudioDataEntries,
                                            BOOL forceLoad,
                                            HAP_ALERT_ID *pAlertId)
{
    int rc;
    HAP_LOADED_AUDIO_PROPERTIES *pAudioEntry;

    /* Check if there is an available audio entry to use
       (empty entry or entry with forceLoaded flag equal to FALSE) */
    pAudioEntry = get_available_audio_entry(numAudioDataEntries, &rc);
    if (NULL != pAudioEntry)
    {
        byte *pDataToSend;
        byte packetId = 0;
        uint dataOffset = 0;
        byte inputAudioIdx = 0;
        uint numBytesToSend = 0;
        byte status = SXI8_ALERT_FIRST_PACKET_BIT_MASK;
        byte tmpAudioBuf[SXI_SP_MAX_AUDIO_PACKET_BYTES];
        byte encoder = (byte)(((byte) pInputData[0].encoderType) << SXI8_ALERT_ENCODER_SHIFT);

        *pAlertId = pAudioEntry->alertId;

        pAudioEntry->forceLoaded = forceLoad;

        /* Update alert audio entry with input data CRC */
        for (inputAudioIdx = 0;
             inputAudioIdx < numAudioDataEntries;
             ++inputAudioIdx)
        {
            pAudioEntry->pAudioDataEntryCrc[inputAudioIdx] =
                sxm_crc16_calculate(pInputData[inputAudioIdx].pData,
                            pInputData[inputAudioIdx].numDataBytes);
        }

        /* Download audio data to the module as one alert */
        inputAudioIdx = 0;
        while (0 == (status & SXI8_ALERT_LAST_PACKET_BIT_MASK))
        {
            numBytesToSend =
                pInputData[inputAudioIdx].numDataBytes - dataOffset;

            HAP_DBG_LOG("Loading Input[%u], offset: %u, size: %u, remaining size: %u",
                        inputAudioIdx, dataOffset,
                        MIN(numBytesToSend, SXI_SP_MAX_AUDIO_PACKET_BYTES),
                        numBytesToSend);

            /* Check if this is NOT the last packet of the current audio input data */
            if (numBytesToSend > SXI_SP_MAX_AUDIO_PACKET_BYTES)
            {
                pDataToSend = &pInputData[inputAudioIdx].pData[dataOffset];
                /* Move current audio data pointer */
                numBytesToSend = SXI_SP_MAX_AUDIO_PACKET_BYTES;
                dataOffset += SXI_SP_MAX_AUDIO_PACKET_BYTES;
            }
            /* Check if this is the LAST packet to send */
            else if (inputAudioIdx == (numAudioDataEntries - 1))
            {
                HAP_DBG_LOG("LAST PACKET");

                pDataToSend = &pInputData[inputAudioIdx].pData[dataOffset];
                status |= SXI8_ALERT_LAST_PACKET_BIT_MASK;
            }
            /* Check if the last packet of the current audio input data is aligned */
            else if (numBytesToSend == SXI_SP_MAX_AUDIO_PACKET_BYTES)
            {
                pDataToSend = &pInputData[inputAudioIdx].pData[dataOffset];

                /* Move to the next input audio data */
                dataOffset = 0;
                ++inputAudioIdx;
            }
            else
            {
                /* Here we need to combine data
                   from the current and next input audio data */

                /* Copy last bytes from the current audio data */
                memcpy(&tmpAudioBuf[0],
                    &pInputData[inputAudioIdx].pData[dataOffset],
                    numBytesToSend);

                HAP_DBG_LOG("Copy Data to tmpBuf[0] from input[%u], offset: %u, size: %u",
                            inputAudioIdx, dataOffset, numBytesToSend);

                /* Move to the next input audio data */
                ++inputAudioIdx;

                while (numBytesToSend < SXI_SP_MAX_AUDIO_PACKET_BYTES)
                {
                    /* Calculate remaining buffer size */
                    dataOffset =
                        SXI_SP_MAX_AUDIO_PACKET_BYTES - numBytesToSend;

                    /* Check if this is NOT the last packet of the current input audio data
                       (input audio data size is more than the buffer remaining size) */
                    if (pInputData[inputAudioIdx].numDataBytes > dataOffset)
                    {
                        memcpy(&tmpAudioBuf[numBytesToSend],
                            &pInputData[inputAudioIdx].pData[0],
                            dataOffset);

                        HAP_DBG_LOG("Copy Data to tmpBuf[%u] from input[%u], size: %u",
                                    numBytesToSend, inputAudioIdx, dataOffset);

                        numBytesToSend += dataOffset;

                        break;
                    }
                    else
                    {
                        memcpy(&tmpAudioBuf[numBytesToSend],
                            &pInputData[inputAudioIdx].pData[0],
                            pInputData[inputAudioIdx].numDataBytes);

                        HAP_DBG_LOG("Copy Data to tmpBuf[%u] from input[%u], size: %u ",
                                    numBytesToSend, inputAudioIdx,
                                    pInputData[inputAudioIdx].numDataBytes);

                        numBytesToSend += pInputData[inputAudioIdx].numDataBytes;

                        if (inputAudioIdx == (numAudioDataEntries - 1))
                        {
                            HAP_DBG_LOG("LAST PACKET");

                            status |= SXI8_ALERT_LAST_PACKET_BIT_MASK;
                            break;
                        }

                        ++inputAudioIdx;
                    }
                }

                /* Send combined data */
                pDataToSend = &tmpAudioBuf[0];
            }

            HAP_DBG_LOG("Alert Packet: alertId: %d, status: %u, encoder: %u,"
                        " packetId: %u, bitrate: %u, numBytesToSend: %u",
                        pAudioEntry->alertId, status, encoder, packetId,
                        pInputData[0].bitrate, numBytesToSend);

            /* Send the packet */
            rc = sxm_sxi8_alert_packet_dispatch(pAudioEntry->alertId,
                    status | encoder, packetId, 
                    (UINT16)numBytesToSend, pDataToSend, 0);
            if (SXM_E_OK != rc)
            {
                HAP_ERR_LOG("Alert Packet failed (%s): alertId: %d, status: %u, "
                            "encoder: %u, packetId: %u, numBytesToSend: %u",
                            sxm_sdk_format_result(rc), pAudioEntry->alertId,
                            status, encoder, packetId, numBytesToSend);

                release_loaded_audio_entry(pAudioEntry);
                *pAlertId = HAP_ALERT_ID_INVALID;
                break;
            }

            ++packetId;
            status &= (byte)~SXI8_ALERT_FIRST_PACKET_BIT_MASK;
        }
    }

    return rc;
}

/***************************************************************************//**
 *
 * This function verifies input audio ad id to make sure it is unique 
 * \param[in] adId - the ad identifier
 *
 * \retval TRUE    Ad Id is unique
 * \retval FALSE  Ad Id is not unique
 *
 ******************************************************************************/
BOOL verify_unique_ad_Id(UINT32 adId) 
{

    BOOL adIdUnique = TRUE;
    UINT8 audioAdPropIndex;

    for(audioAdPropIndex = 0; audioAdPropIndex < HAP_NUM_HOST_ALERT_AD_IDS_MAX; audioAdPropIndex++)
    {
        if((service.loadedAudioAdProps[audioAdPropIndex].loaded == TRUE) &&
            (service.loadedAudioAdProps[audioAdPropIndex].adId == adId)) 
        {
            /* the ad Id is not unique */
            adIdUnique = FALSE;
            break;
        }
    }

    return adIdUnique;

}

/***************************************************************************//**
 *
 * This function gets the order for a given ad id 
 * \param[in] adId - the ad identifier
 *
 * \retval order - order for given ad Id
 *
 ******************************************************************************/
UINT8 get_order_from_ad_Id(UINT32 adId) 
{
    UINT8 order;

    for(order = 0; order < HAP_NUM_HOST_ALERT_AD_IDS_MAX; order++)
    {
        if((service.loadedAudioAdProps[order].loaded == TRUE) &&
            (service.loadedAudioAdProps[order].adId == adId)) 
        {
            /* found the order */
            break;
        }
    }

    return order;
}
    
/***************************************************************************//**
 *
 * This function verifies input audio ad properties validity
 * (i.e. encoder, bitrate and data size) 
 
 * \param[in] pAudioData array of audio data entries
 * \param[in] numAudioDataEntries number of elements in pAudioData array
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_FAULT  NULL pInputData parameter
 * \retval SXM_E_INVAL  Invalid audio properties
 *
 ******************************************************************************/
static int verify_input_audio_ad_data(const HAP_AUDIO_AD_DATA *pAudioAdData)
{
    int rc = SXM_E_OK;

    if (NULL == pAudioAdData)
    {
        rc = SXM_E_FAULT;
    }
    /* check there is valid audio data pointer */
    else if(NULL == pAudioAdData->pData) 
    {
        rc = SXM_E_FAULT;
    }
    /* check the data size is within the boundary allowed by the module */
    else if ((pAudioAdData->numDataBytes < SXI8_ALERT_NUM_OF_BYTES_MIN) ||
             (pAudioAdData->numDataBytes > SXI8_ALERT_NUM_OF_BYTES_MAX)) 
    {
        rc = SXM_E_INVAL;
    }
    /* check the order is inside the allowed boundary */
    else if (pAudioAdData->order >= HAP_NUM_HOST_ALERT_AD_IDS_MAX)
    {
        rc = SXM_E_INVAL;
    }

    /* check the volume adjustment is within the boundary allowed by the module */
    else if ((pAudioAdData->volAdj < VOL_ADJ_MIN) ||
             (pAudioAdData->volAdj > VOL_ADJ_MAX)) 
    {
        rc = SXM_E_INVAL;
    }
    /* verify decoder type and other SXi packet parameters */
    else if(FALSE == sxm_sxi_verify_audio_packet_params(pAudioAdData->bitrate,
                                             (byte) pAudioAdData->encoderType))
    {
        rc = SXM_E_INVAL;
    }
    /* verify adId are not reserved value */
    else if((pAudioAdData->adId == 0) ||
            (pAudioAdData->adId == RESERVED_MOD_DEFINED_ADID1) ||
            (pAudioAdData->adId == RESERVED_MOD_DEFINED_ADID2))
    {
        rc = SXM_E_INVAL;
    }
    /* verify the ad Id is unique */
    else if(FALSE == verify_unique_ad_Id(pAudioAdData->adId))
    {
        rc = SXM_E_INVAL;
    }

    return rc;
    
}

/***************************************************************************//**
 *
 * This function loads audio ad data clips to the radio module.
 *
 * \param[in] pAudioData array of audio data entries
 * \param[in] numAudioDataEntries number of elements in pAudioData array
 *
 * \retval SXM_E_OK         Success
 * \retval SXM_E_INVAL      Invalid parameter
 * \retval SXM_E_FAULT      NULL parameter
 * \retval SXM_E_ERROR      SXi message error
 * \retval SXM_E_TIMEOUT    SXi message timeout
 *
 ******************************************************************************/
static int sxm_hap_load_audio_ad_data_internal(const HAP_AUDIO_AD_DATA *pAudioAdData)
{
    int rc = SXM_E_OK;
    byte *pDataToSend;
    uint dataOffset;
    uint numBytesToSend;
    HAP_ALERT_ID alertId;
    byte status;
    byte encoder;
    byte packetId;

    alertId = HAP_HOST_ALERT_AD_ID_FIRST + pAudioAdData->order;
    packetId = 0;
    status = SXI8_ALERT_FIRST_PACKET_BIT_MASK;
    encoder = (byte)(((byte) pAudioAdData->encoderType) << SXI8_ALERT_ENCODER_SHIFT);
    dataOffset = 0;

    /* Download the audio ad clips */
    while ((0 == (status & SXI8_ALERT_LAST_PACKET_BIT_MASK)))
    {
       /* setup the pointer to the next packet to transmit */
       pDataToSend = (byte *) &pAudioAdData->pData[dataOffset];
       
       /* calculate the remaining data to transmit (reusing the numBytesToSend variable) */
        numBytesToSend = pAudioAdData->numDataBytes - dataOffset;
        
         HAP_DBG_LOG("Loading Input[%u], offset: %u, size: %u, remaining size: %u",
                     pAudioAdData.order, dataOffset,
                     MIN(numBytesToSend, SXI_SP_MAX_AUDIO_PACKET_BYTES),
                     numBytesToSend);

        /* Check if this is NOT the last packet of the current audio input data */
        if (numBytesToSend > SXI_SP_MAX_AUDIO_PACKET_BYTES)
        {
            /* NOT the last packet */
            /* Move current audio data pointer */
            numBytesToSend = SXI_SP_MAX_AUDIO_PACKET_BYTES;

            /* next package */
            dataOffset += SXI_SP_MAX_AUDIO_PACKET_BYTES;
        }
        else 
        {
            /* YES last packet */
            HAP_DBG_LOG("LAST PACKET");
            status |= SXI8_ALERT_LAST_PACKET_BIT_MASK;
        }

        /* log the current packet to send */
         HAP_DBG_LOG("Alert Packet: alertId: %d, status: %u, encoder: %u,"
                    " packetId: %u, bitrate: %u, numBytesToSend: %u",
                    alertId, status, encoder, packetId,
                    pAudioAdData->bitrate, numBytesToSend);

        /* Send the packet */
        rc = sxm_sxi8_alert_packet_dispatch(alertId,
                status | encoder, packetId, 
                (UINT16)numBytesToSend, pDataToSend, pAudioAdData->adId);

        if (SXM_E_OK != rc) 
        { 
            /* error in downloading the audio ad data */
            if(SXM_E_ERROR == rc)
            {
                /* get the error code from module */
                 if(SXM_E_OK == sxm_sxi8_alert_packet_error_response_extract(&service.alertPacketErrorResponse))
                 {
                    /* log the SXI error  */
                    HAP_ERR_LOG("Alert Packet SXI Error (%s): alertId: %d, status: %u, "
                    "encoder: %u, tx packetId: %u, numBytesToSend: %u, ErrorCode %d, rx packetId %u, "
                    "ErrorText (%s)",
                    sxm_sdk_format_result(rc), alertId,
                    status, encoder, packetId, numBytesToSend
                    service.alertPacketErrorResponse.errorCode,
                    service.alertPacketErrorResponse.packetId,
                    service.alertPacketErrorResponse.errortext);
                }
            }
            break;
        }
        
        ++packetId;
        status &= (byte)~SXI8_ALERT_FIRST_PACKET_BIT_MASK;
        
    }

    /* Was the audio clip successfully download to the module ? */
    if (SXM_E_OK == rc)
    {

        /*lets save the adId */
        service.loadedAudioAdProps[pAudioAdData->order].adId = pAudioAdData->adId;

        /* lets save the volume adjustment */
        service.loadedAudioAdProps[pAudioAdData->order].volAdj = pAudioAdData->volAdj;

        /* the module is now loaded with the audio ad data */
        service.loadedAudioAdProps[pAudioAdData->order].loaded = TRUE;

        /* successful downloaded audio ad clips */
        HAP_DBG_LOG("Alert Packet Successful: alertId: %d",alertId);

    }
    else
    {
        HAP_ERR_LOG("Alert Packet failed (%s): alertId: %d, status: %u, "
        "encoder: %u, packetId: %u, numBytesToSend: %u",
        sxm_sdk_format_result(rc), alertId,
        status, encoder, packetId, numBytesToSend);
    }

    return rc;
    
}


/***************************************************************************//**
 *
 * This function performs actual playback abort.
 *
 * \return SXe error code
 * \retval SXM_E_OK      Success
 * \retval SXM_E_TIMEOUT SXi command sending failed
 * \retval SXM_E_PIPE    Radio device I/O error
 *
 ******************************************************************************/
static int sxm_hap_do_abort(void)
{
    int rc = sxm_sxi8_audio_select_dispatch(SXI8_DISCONTINUE_CUR_AUDIO_SEVICE,
                                            0, 0, 0, 0, 0, 0, 0, 0);
    if (SXM_E_OK != rc)
    {
        HAP_ERR_LOG("Audio Select (DISCONTINUE) failed (%s)",
                    sxm_sdk_format_result(rc));

        service.reportAppCallback(HAP_OP_PLAYBACK_ABORT,
                                    SXE_ERROR_TO_HAP_RESULT(rc));
    }

    return rc;
}

/***************************************************************************//**
 *
 * HAP playback start request (HLA_HAP_OP_PLAY) handler called in HLA thread.
 *
 ******************************************************************************/
static void sxm_hap_start_playback_handler(void)
{
    int rc = SXM_E_OK;
    CURRENT_AUDIO_MODE activeMode = AUDIO_MODE_INDETERMINATE;

    /* Check if scan is in progress or AD playing is progress  */
    sxm_audio_mode_tracker_get_active_mode(&activeMode);

    if ((AUDIO_MODE_CS_ACTIVE == activeMode) ||
        (AUDIO_MODE_TS_ACTIVE == activeMode) ||
        (AUDIO_MODE_AD_ACTIVE == activeMode))
    {
        DATA_LOCK();
        service.currentPlaybackAlertId = HAP_ALERT_ID_INVALID;
        DATA_UNLOCK();

        service.reportAppCallback(HAP_OP_PLAYBACK_START,
                                  HAP_RESULT_FAIL_NOT_ALLOWED);
    }
    else
    {
        HAP_DBG_LOG("Audio Select (BEGIN_ALERT_PLAYBACK):"
                    " AlertId: %u, volumeAdjustment: %d",
                    service.currentPlaybackAlertId,
                    service.volumeAdjustment);
        
        rc = sxm_sxi8_audio_select_dispatch(SXI8_BEGIN_ALERT_PLAYBACK,0,0,
                                            service.currentPlaybackAlertId,
                                            0, 0, 0, 0, service.volumeAdjustment);
        if (SXM_E_OK != rc)
        {
            HAP_ERR_LOG("Audio Select (BEGIN_ALERT_PLAYBACK) failed (%s)",
                        sxm_sdk_format_result(rc));

            DATA_LOCK();
            service.state = HAP_STATE_IDLE;
            service.currentPlaybackAlertId = HAP_ALERT_ID_INVALID;
            DATA_UNLOCK();

            /* report failure to start to the japplication */
            service.reportAppCallback(HAP_OP_PLAYBACK_START,
                                      SXE_ERROR_TO_HAP_RESULT(rc));
        }
        else
        {
            /* abort the channel scan if it is running */
            sxm_cs_internal_abort_req();

            DATA_LOCK();
            service.nowPlayingDispatchCount = 0;
            service.state = HAP_STATE_PLAYBACK_START_IN_PROGRESS;
            DATA_UNLOCK();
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

    CURRENT_AUDIO_MODE activeMode = AUDIO_MODE_INDETERMINATE;

    /* Check if scan is in progress */
     sxm_audio_mode_tracker_get_active_mode(&activeMode);
    
    if (AUDIO_MODE_ALERT_ACTIVE == activeMode)
    {
        sxm_hap_do_abort();
    }
    else 
    {
        service.reportAppCallback(HAP_OP_PLAYBACK_ABORT,HAP_RESULT_FAIL_NOT_ALLOWED);
    }
     
    return;
}

/***************************************************************************//**
 *
 * HAP playback pause request (HLA_HAP_OP_PAUSE) handler called in HLA thread.
 *
 ******************************************************************************/
static void sxm_hap_pause_playback_handler(void)
{
    int rc;
    HAP_OPERATION_RESULT result = HAP_RESULT_SUCCESS;
    CURRENT_AUDIO_MODE activeMode = AUDIO_MODE_INDETERMINATE;

    /* check we are still in Alert or AD  */
    sxm_audio_mode_tracker_get_active_mode(&activeMode);

    if ((AUDIO_MODE_ALERT_ACTIVE == activeMode) ||
        (AUDIO_MODE_AD_ACTIVE == activeMode))
    {

        rc = sxm_sxi8_playback_control_dispatch(SXI8_PLAYBACK_CONTROL_PAUSE, 0);
        if (SXM_E_OK != rc)
        {
            HAP_ERR_LOG("Playback Control (PAUSE) failed (%s)",
                        sxm_sdk_format_result(rc));

            result = SXE_ERROR_TO_HAP_RESULT(rc);
        }
        else
        {
            DATA_LOCK();
            service.state = HAP_STATE_PAUSE;
            DATA_UNLOCK();
        }
    }
    else 
    {
        result = HAP_RESULT_FAIL_NOT_ALLOWED;
    }

    service.reportAppCallback(HAP_OP_PLAYBACK_PAUSE, result);

    return;
}

/***************************************************************************//**
 *
 * HAP playback resume request (HLA_HAP_OP_RESUME) handler called in HLA thread.
 *
 ******************************************************************************/
static void sxm_hap_resume_playback_handler(void)
{
    int rc;
    HAP_OPERATION_RESULT result = HAP_RESULT_SUCCESS;
    CURRENT_AUDIO_MODE activeMode = AUDIO_MODE_INDETERMINATE;

    /* check we are still in Alert or AD  */
    sxm_audio_mode_tracker_get_active_mode(&activeMode);

    if ((AUDIO_MODE_ALERT_ACTIVE == activeMode) ||
        (AUDIO_MODE_AD_ACTIVE == activeMode))
    {
        rc = sxm_sxi8_playback_control_dispatch(SXI8_PLAYBACK_CONTROL_PLAY, 0);
        if (SXM_E_OK != rc)
        {
            HAP_ERR_LOG("Playback Control (PLAY) failed (%s)",
                        sxm_sdk_format_result(rc));

            result = SXE_ERROR_TO_HAP_RESULT(rc);
        }
        else
        {
            DATA_LOCK();
            service.state = HAP_STATE_PLAYBACK;
            DATA_UNLOCK();
        }
    }
    else
    {
        result = HAP_RESULT_FAIL_NOT_ALLOWED;
    }

    sxm_hap_report_all_callback(HAP_OP_PLAYBACK_RESUME, result);

    return;
}


/***************************************************************************//**
 *
 * HAP playback resume request (HLA_HAP_OP_CANCEL_AD) handler called in HLA thread.
 *
 ******************************************************************************/
static void sxm_hap_schedule_ad_playback_handler(void)
{
    int rc;
    UINT8 ad_i;
    UINT8 adNum = 0;
    UINT8 alertList[HAP_NUM_HOST_ALERT_IDS_TOTAL];
    UINT8 volAdj[HAP_NUM_HOST_ALERT_IDS_TOTAL];
   HAP_OPERATION_RESULT result = HAP_RESULT_FAIL_GENERAL;

    DATA_LOCK();

    /* add the alertPB and volAdj */
    for(ad_i = 0; ad_i < HAP_NUM_HOST_ALERT_AD_IDS_MAX; ad_i++)
    {
        /* Is the slot loaded ? */
        if(TRUE == service.loadedAudioAdProps[ad_i].loaded)
        {
            /* add the alertID into the AlertPb parameter */
            alertList[adNum] = (HAP_HOST_ALERT_AD_ID_FIRST + ad_i);
            volAdj[adNum] = service.loadedAudioAdProps[ad_i].volAdj;
            adNum = adNum + 1;
        }
    }

    /* Is there at least one AD ? */
    if(adNum != 0)
    {
        /* There was at least one AD loaded into the module */
        /* clear the remaining slots for alertPb and volAdj */
        for(ad_i = adNum; ad_i < HAP_NUM_HOST_ALERT_IDS_TOTAL; ad_i++)
        {
            alertList[ad_i] = 0;
            volAdj[ad_i] = 0;
        }

        rc = sxm_sxi8_ad_control_dispatch(SCHEDULE_INSERTION_OF_AD_ALERTS,alertList,volAdj);

        if(SXM_E_OK == rc)
        {
            /* save the current tune sid */
            service.tuneSid = get_last_tune_sid();

            /* Is Ad cancel during channel switch ? */
            if(HAP_AD_RETUNE_CANCEL == service.retune)
            {
                /* need to cancel ad during a retune (channel switch) */
                service.cancelAdOnChnChange = TRUE;
            }
            else 
            {
                /* ad will play also in the next switch channel */
                service.cancelAdOnChnChange = FALSE;
            }
            
            /* ad successfully schedule */
            result = HAP_RESULT_SUCCESS;
            
            /*audio ad are now schedule to be played at the next BIC insertion point */
            service.adPlayState = HAP_AD_PLAY_SCHEDULE;
        }
         /* was error reported back from module ? */
         else if(SXM_E_ERROR == rc)
         {
            /* get the error code from module */
            if(SXM_E_OK == sxm_sxi8_ad_control_error_response_extract(&service.adControlErrorResponse))
            {
            
                /* log the SXI error  */
                HAP_ERR_LOG("Ad Schedule SXI Error (%s) ErrorCode %d, ErrorText (%s)",
                sxm_sdk_format_result(rc), 
                service.adControlErrorResponse.errorCode,
                service.adControlErrorResponse.errortext);


                /* get the result of the operaton */
                result = HAP_RESULT_FAIL_SXI_ERROR;
            }
        }
         /* was it a timeout in sxi8 communication ? */
        else if(SXM_E_TIMEOUT == rc)
        {
            result = HAP_RESULT_FAIL_SXI_TIMEOUT;
        }
        
    }

    DATA_UNLOCK();

    service.reportAppCallback(HAP_OP_PLAYBACK_AD_SCHEDULE,result);

    return;
    
}


/***************************************************************************//**
 *
 * HAP playback resume request (HLA_HAP_OP_CANCEL_AD) handler called in HLA thread.
 *
 ******************************************************************************/
static void sxm_hap_cancel_ad_playback_handler(void)
{
    int rc;
    UINT8 ad_i;
    UINT8 alertList[HAP_NUM_HOST_ALERT_IDS_TOTAL];
    UINT8 volAdj[HAP_NUM_HOST_ALERT_IDS_TOTAL];
    HAP_OPERATION_RESULT result = HAP_RESULT_FAIL_GENERAL;
    
     DATA_LOCK();

     /* clear the remaining slots for alertPb and volAdj */
     for(ad_i = 0; ad_i < HAP_NUM_HOST_ALERT_IDS_TOTAL; ad_i++)
     {
         alertList[ad_i] = 0;
         volAdj[ad_i] = 0;
     }
     
     rc = sxm_sxi8_ad_control_dispatch(CANCEL_ANY_PENDING_ADD_INSERTION,alertList,volAdj);

     /* release the ad's slot */
     release_loaded_ad_audio_entry();

     /* was the cancellation successful ? */
     if(SXM_E_OK == rc) 
     {
         /* successful cancellation */
         result = HAP_RESULT_SUCCESS;
     }
     /* was error reported back from module ? */
     else if(SXM_E_ERROR == rc)
     {
        /* get the error code from module */
        if(SXM_E_OK == sxm_sxi8_ad_control_error_response_extract(&service.adControlErrorResponse))
        {

            /* log the SXI error  */
             HAP_ERR_LOG("Ad Cancel SXI Error (%s) ErrorCode %d, ErrorText (%s)",
             sxm_sdk_format_result(rc), 
             service.adControlErrorResponse.errorCode,
             service.adControlErrorResponse.errortext);

            /* get the result of the operaton */
            result = HAP_RESULT_FAIL_SXI_ERROR;

            /* Was it already cancelled ? */
            if(AD_CONTROL_NO_PENDING_SCHEDULED_ALERTS_TO_CANCEL == result)
            {
                /* It was already cancel in module. Hence host and module was out of sync */
                /* dule. But they are now in sync. So override the result */
               result = HAP_RESULT_SUCCESS;
            }
        }
    }
     /* was it a timeout in sxi8 communication ? */
    else if(SXM_E_TIMEOUT == rc)
    {
        result = HAP_RESULT_FAIL_SXI_TIMEOUT;
    }
    
     DATA_UNLOCK();
     
    service.reportAppCallback(HAP_OP_PLAYBACK_AD_CANCEL, result);
    
    return;
    
}

/***************************************************************************//**
 *
 * sxm_hap_process_ad_start_playback called in HLA thread context when the now playing disptach
 * is receved.
 *
 * \param[in] pDispatch pointer to now playing message
 *
 ******************************************************************************/
static void sxm_hap_process_check_for_ad_alert_start_playback(const SXMModuleNowPlayingDispatch *pDispatch)
{
    UINT8 order;
   HAP_OP_STATE statePrev;

    /*FOR  IDLE state  -- CHECK IF AD STARTED PLAYING */
    /* FOR PLAYBACK IN PROGRESS state - - CHECK IF ALERT STARTED */

    /* did an ad start playing ? */
     if(SEQUENTIAL_AD_ALERT_SEQUENCE == GET_NOW_PLAYING_SERVICE(pDispatch->serviceState))
     {
        HAP_DBG_LOG(
            "\nAD NOW PLAYING (START):\n"
            "============\n"
            "service:              %u\n"
            "State:                %u\n"
            "sid:                  %u\n"
            "cutMref:              %u\n"
            "segMref:              %u\n"
            "prgMref:              %u\n"
            "durationOfTrack:      %u\n"
            "timeFromStartOfTrack: %u\n"
            "tracksRemaining:      %u\n"
            "timeRemaining:        %u\n"
            "timeBefore:           %u\n",
            "adID                  %u\n",
            GET_NOW_PLAYING_SERVICE(pDispatch->serviceState),
            GET_NOW_PLAYING_STATE(pDispatch->serviceState),
            pDispatch->sid,
            pDispatch->cutMref,
            pDispatch->segMref,
            pDispatch->prgMref,
            pDispatch->durationOfTrack,
            pDispatch->timeFromStartOfTrack,
            pDispatch->tracksRemaining,
            pDispatch->timeRemaining,
            pDispatch->timeBefore,
            pDispatch->adId);

        /* save the the now playing dispatch */
        service.lastNowPlayingDispatch = *pDispatch;

        /* get the order from the AdId  */
        order = get_order_from_ad_Id(pDispatch->adId);

        /* Did we find matching order for the given Ad Id ? */
        if(order < HAP_NUM_HOST_ALERT_AD_IDS_MAX) 
        {
            /* save the current alert Id for the given ad */
            service.currentPlaybackAlertId = HAP_HOST_ALERT_AD_ID_FIRST + order; 

            /* save the prevous state */
            statePrev = service.state;
            
            /* now playing back the ad */
            service.state = HAP_STATE_PLAYBACK;

            DATA_UNLOCK();

            /* Was an alert previous started ? */
            if(HAP_STATE_PLAYBACK_START_IN_PROGRESS ==  statePrev)
            {
                /* the alert failed */
                 service.reportAppCallback(HAP_OP_PLAYBACK_START,HAP_RESULT_FAIL_GENERAL);
            }

            service.reportAppCallback(HAP_OP_PLAYBACK_AD_START, HAP_RESULT_SUCCESS);
            
        }
        else
        {
             HAP_ERR_LOG("AdId not found");
             DATA_UNLOCK();
        }
     }
     else if (ALERT_PLAYING == GET_NOW_PLAYING_SERVICE(pDispatch->serviceState))
    {

        /* Were we waiting for confirmation of alert playing ? */
        if(HAP_STATE_PLAYBACK_START_IN_PROGRESS == service.state)
        {

            HAP_DBG_LOG(
                 "\nALERT NOW PLAYING (START):\n"
                 "============\n"
                 "service:              %u\n"
                 "State:                %u\n"
                 "sid:                  %u\n"
                 "cutMref:              %u\n"
                 "segMref:              %u\n"
                 "prgMref:              %u\n"
                 "durationOfTrack:      %u\n"
                 "timeFromStartOfTrack: %u\n"
                 "tracksRemaining:      %u\n"
                 "timeRemaining:        %u\n"
                 "timeBefore:           %u\n",
                 "adID                  %u\n",
                 GET_NOW_PLAYING_SERVICE(pDispatch->serviceState),
                 GET_NOW_PLAYING_STATE(pDispatch->serviceState),
                 pDispatch->sid,
                 pDispatch->cutMref,
                 pDispatch->segMref,
                 pDispatch->prgMref,
                 pDispatch->durationOfTrack,
                 pDispatch->timeFromStartOfTrack,
                 pDispatch->tracksRemaining,
                 pDispatch->timeRemaining,
                 pDispatch->timeBefore,
                 pDispatch->adId);

            /* Now in playback state */
             service.state = HAP_STATE_PLAYBACK;
            
            /* confirmation received that alert was playing */
            DATA_UNLOCK();
            
            service.reportAppCallback(HAP_OP_PLAYBACK_START, HAP_RESULT_SUCCESS);
        }
        else
        {
            DATA_UNLOCK();
        }
    }
     else 
    {
         DATA_UNLOCK();
    }
     
    return;

}

/***************************************************************************//**
 *
 * sxm_hap_process_ad_progress_playback called in HLA thread context when the now playing disptach
 * is receved.
 *
 * \param[in] pDispatch pointer to now playing message
 *
 ******************************************************************************/
static void sxm_hap_process_ad_progress_playback(const SXMModuleNowPlayingDispatch *pDispatch)
{
    UINT8 order;
    UINT32 adIdPrev;

    
    /*  HAP_STATE_PLAYBACK or HAP_STATE_PAUSE state while playing an AD */
    
    HAP_DBG_LOG(
         "\nAD NOW PLAYING (PROGRESS):\n"
         "============\n"
         "service:              %u\n"
         "State:                %u\n"
         "sid:                  %u\n"
         "cutMref:              %u\n"
         "segMref:              %u\n"
         "prgMref:              %u\n"
         "durationOfTrack:      %u\n"
         "timeFromStartOfTrack: %u\n"
         "tracksRemaining:      %u\n"
         "timeRemaining:        %u\n"
         "timeBefore:           %u\n",
         "adID                  %u\n",
         GET_NOW_PLAYING_SERVICE(pDispatch->serviceState),
         GET_NOW_PLAYING_STATE(pDispatch->serviceState),
         pDispatch->sid,
         pDispatch->cutMref,
         pDispatch->segMref,
         pDispatch->prgMref,
         pDispatch->durationOfTrack,
         pDispatch->timeFromStartOfTrack,
         pDispatch->tracksRemaining,
         pDispatch->timeRemaining,
         pDispatch->timeBefore,
         pDispatch->adId);

    /* get the previous ad ID */
    adIdPrev = service.lastNowPlayingDispatch.adId;

    /* save the the now playing dispatch */
    service.lastNowPlayingDispatch = *pDispatch;
    
    /* Is there a new Ad Playing ? */
     if (pDispatch->adId != adIdPrev)
     {
         /* NEW AD IS PLAYING */
         /* playing a NEW ad */
         /* get the order from the AdId  */
         order = get_order_from_ad_Id(pDispatch->adId);
         
         /* Did we find matching order for the given Ad Id ? */
         if(order < HAP_NUM_HOST_ALERT_AD_IDS_MAX) 
         {
             /* save the current alert Id for the given ad */
             service.currentPlaybackAlertId = HAP_HOST_ALERT_AD_ID_FIRST +order; 

             DATA_UNLOCK();

             service.reportAppCallback(HAP_OP_PLAYBACK_AD_START, HAP_RESULT_SUCCESS);
         }
         else
         {
             HAP_ERR_LOG("AdId not found");
             DATA_UNLOCK();
         }    
     }
     else
     {
        /* SAME AD IS PLAYING  */
        /* Alert ID currently being played */
        DATA_UNLOCK();
        service.reportAppCallback(HAP_OP_PLAYBACK_PROGRESS, HAP_RESULT_SUCCESS);
     }

     return;
     
}

/***************************************************************************//**
 *
 * sxm_hap_process_alert_progress_playback called in HLA thread context when the now playing disptach
 * is receved.
 *
 * \param[in] pDispatch pointer to now playing message
 *
 ******************************************************************************/
static void sxm_hap_process_alert_progress_playback(const SXMModuleNowPlayingDispatch *pDispatch)
{

    /*  HAP_STATE_PLAYBACK or HAP_STATE_PAUSE state while playing an ALERT  */
    
    HAP_DBG_LOG(
         "\nALERT NOW PLAYING (PROGRESS):\n"
         "============\n"
         "service:              %u\n"
         "State:                %u\n"
         "sid:                  %u\n"
         "cutMref:              %u\n"
         "segMref:              %u\n"
         "prgMref:              %u\n"
         "durationOfTrack:      %u\n"
         "timeFromStartOfTrack: %u\n"
         "tracksRemaining:      %u\n"
         "timeRemaining:        %u\n"
         "timeBefore:           %u\n",
         "adID                  %u\n",
         GET_NOW_PLAYING_SERVICE(pDispatch->serviceState),
         GET_NOW_PLAYING_STATE(pDispatch->serviceState),
         pDispatch->sid,
         pDispatch->cutMref,
         pDispatch->segMref,
         pDispatch->prgMref,
         pDispatch->durationOfTrack,
         pDispatch->timeFromStartOfTrack,
         pDispatch->tracksRemaining,
         pDispatch->timeRemaining,
         pDispatch->timeBefore,
         pDispatch->adId);

    /* save the the now playing dispatch */
    service.lastNowPlayingDispatch = *pDispatch;

    /* verification it is the same alert ID as before */
    if (pDispatch->sid != service.currentPlaybackAlertId)
    {
        HAP_ERR_LOG("SID (%u) != currentPlaybackAlertId (%d)",
            pDispatch->sid, service.currentPlaybackAlertId);
    }

    DATA_UNLOCK();

   service.reportAppCallback(HAP_OP_PLAYBACK_PROGRESS, HAP_RESULT_SUCCESS);
 
    return;

}


/***************************************************************************//**
 *
 * sxm_hap_process_ad_alert_stop_playback called in HLA thread context when the now playing disptach
 * is receved.
 *
 * \param[in] pDispatch pointer to now playing message
 *
 ******************************************************************************/
static void sxm_hap_process_ad_alert_stop_playback(const SXMModuleNowPlayingDispatch *pDispatch)
{

    HAP_OPERATION_TYPE operationTypeToReport = HAP_OP_PLAYBACK_COMPLETE;
    HAP_OPERATION_RESULT operationResultToReport = HAP_RESULT_SUCCESS;
    BOOL hapCompleted = TRUE;
    UINT8 servicePrev;

   /*  HAP_STATE_PLAYBACK or HAP_STATE_PAUSE state  but NOT Playing ALERT or AD  */

   HAP_DBG_LOG(
    "\nAD/ALERT PLAYING (STOP):\n"
    "============\n"
    "service:              %u\n"
    "State:                %u\n"
    "sid:                  %u\n"
    "cutMref:              %u\n"
    "segMref:              %u\n"
    "prgMref:              %u\n"
    "durationOfTrack:      %u\n"
    "timeFromStartOfTrack: %u\n"
    "tracksRemaining:      %u\n"
    "timeRemaining:        %u\n"
    "timeBefore:           %u\n",
    "adID                  %u\n",
    GET_NOW_PLAYING_SERVICE(pDispatch->serviceState),
    GET_NOW_PLAYING_STATE(pDispatch->serviceState),
    pDispatch->sid,
    pDispatch->cutMref,
    pDispatch->segMref,
    pDispatch->prgMref,
    pDispatch->durationOfTrack,
    pDispatch->timeFromStartOfTrack,
    pDispatch->tracksRemaining,
    pDispatch->timeRemaining,
    pDispatch->timeBefore,
    pDispatch->adId);

    /* get the service previous state */
    servicePrev = GET_NOW_PLAYING_SERVICE(service.lastNowPlayingDispatch.serviceState);
    
    /* save the the now playing dispatch */
    service.lastNowPlayingDispatch = *pDispatch;
    
    switch (service.state) {

        /* waiting to enter the alert state */
        case HAP_STATE_PLAYBACK_START_IN_PROGRESS:

           /* increment the wait count */
           service.nowPlayingDispatchCount++;
        
            /* Can we still wait for mode change ? */
            if(service.nowPlayingDispatchCount == NOW_PLAYING_DISPATCH_COUNT_FOR_FAIL) 
            {
                operationTypeToReport = HAP_OP_PLAYBACK_START;
                operationResultToReport = HAP_RESULT_FAIL_GENERAL;
                hapCompleted = TRUE;           
            }
            break;
  
        /* AD and Alert  state */
        case HAP_STATE_PLAYBACK:
        case HAP_STATE_PAUSE:
            /* Nothing to do */
            break;

        default:
            {
                /* HAP_STATE_IDLE (ad and alert) 
                          HAP_STATE_START_IN_PROGRESS (for alert only)  */
                hapCompleted = FALSE;
                DATA_UNLOCK();
            }
            break;
    }
    
    if (TRUE == hapCompleted)
    {
        /* Update state */
        service.state = HAP_STATE_IDLE;
        
        service.currentPlaybackAlertId = HAP_ALERT_ID_INVALID;

        /* Was an ad playing ? */
        if(SEQUENTIAL_AD_ALERT_SEQUENCE == servicePrev)
        {
            release_loaded_ad_audio_entry();
        }
    
        DATA_UNLOCK();
    
        /* Notify the application */
        service.reportAppCallback(operationTypeToReport,
                                    operationResultToReport);
    }

    return;

}

/******************************************************************************/
/*                 Internal API                                               */
/******************************************************************************/

/***************************************************************************//**
 *
 * SXMModuleNowPlaying Dispatch message handler called in HLA thread context.
 *
 * \param[in] pDispatch pointer to now playing message
 *
 ******************************************************************************/
void sxm_hap_process_now_playing_dispatch(const SXMModuleNowPlayingDispatch *pDispatch)
{

    DATA_LOCK();

    /* Is a Ad schedule to play ? */
    /* Is the option to cancel the Ad on change switch on ? */
    /* jIs it a new channel ? */
    if((HAP_AD_PLAY_SCHEDULE == service.adPlayState) && 
       (TRUE == service.cancelAdOnChnChange) &&
       (service.tuneSid != get_last_tune_sid()) &&
       (SEQUENTIAL_AD_ALERT_SEQUENCE != GET_NOW_PLAYING_SERVICE(pDispatch->serviceState)))
    {
        /* channel switch occurred and cancel on switch is enabled */
        release_loaded_ad_audio_entry();
        
        DATA_UNLOCK();
        service.reportAppCallback(HAP_OP_PLAYBACK_AD_CANCEL, HAP_RESULT_SUCCESS);
        DATA_LOCK();
    }

    /* Is the hap in idle state ? */
    if ((HAP_STATE_IDLE == service.state) || (HAP_STATE_PLAYBACK_START_IN_PROGRESS == service.state))
    {
        /*FOR  IDLE state  -- CHECK IF AD STARTED PLAYING */
        /* FOR PLAYBACK IN PROGRESS state - - CHECK IF ALERT STARTED */
        /* please note the function will do the unlocking of the mutex */
        sxm_hap_process_check_for_ad_alert_start_playback(pDispatch);
    }
    /* Is sequence ad playing ? */
    else if (SEQUENTIAL_AD_ALERT_SEQUENCE == GET_NOW_PLAYING_SERVICE(pDispatch->serviceState))
    {
        
        /* SEQUENCE ADs */
        /*  HAP_STATE_PLAYBACK or HAP_STATE_PAUSE state while playing an AD */
        /* process the ad playing progress */
        /* please note the function will do the unlocking of the mutex */
        sxm_hap_process_ad_progress_playback(pDispatch);
    }
   else if (ALERT_PLAYING == GET_NOW_PLAYING_SERVICE(pDispatch->serviceState))
    {
        /* ALERT */
        /*  HAP_STATE_PLAYBACK or HAP_STATE_PAUSE state while playing an Alert */
        /* process the alert playing */
        sxm_hap_process_alert_progress_playback(pDispatch);
    }
    else 
    {
        /* Service is currently not in SEQUENCE AD or ALERT */
        /*  HAP_STATE_PLAYBACK or HAP_STATE_PAUSE state but not playing ALERT and not playing AD */
        /* it may be time to exit HAP */
        sxm_hap_process_ad_alert_stop_playback(pDispatch);
    }

    return;
}


/*******************************************************************************
*
* Function    :  sxm_hap_process_system_status_dispatch
*
* Description :  Used to process system status dispatch.
*
* Parameters  :  pDispatch  - status dispatch data
*
* Returns     :
********************************************************************************/
void sxm_hap_process_system_status_dispatch(const SXMModuleSystemStatusDispatch *pDispatch) 
{
    HAP_AD_PLAY_STATE prevAdModPendStatus;
    HAP_AD_IMMINENT_STATUS prevAdImminentStatus;
    BOOL adPendReport = FALSE; 
    BOOL adImminentReport = FALSE; 

    DATA_LOCK();

    /* get AD pending and AD Imminent status */
    prevAdModPendStatus = service.adModPendStatus;
    prevAdImminentStatus = service.adImminentStatus;

    /* TODO: Just keeping track of this bit, may have a use for it later */
    /* set the current ad pend status */
    /* IS AD PENDING ? */
    if(NO_AD_INSERTION_SCHEDULE == GET_AD_PENDING_STATUS(pDispatch->summaryStatus))
    {
        /* No ads pending as reported by the module, hence in idle */
        service.adModPendStatus = HAP_AD_PLAY_IDLE;
    }
    else
    {
        /* Ad is schedule as reported by the module */ 
        service.adModPendStatus = HAP_AD_PLAY_SCHEDULE;
    }


    /* IS AD IMMINENT ? */
    if(AD_INSERTION_NOT_IMMINENT == GET_AD_IMMINENT_STATUS(pDispatch->summaryStatus))
    {
        /* No ads pending as reported by the module, hence in idle */
        service.adImminentStatus = HAP_AD_PLAY_NOT_IMMINENT;
    }
    else
    {
        /* Ad is schedule as reported by the module */ 
        service.adImminentStatus = HAP_AD_PLAY_IMMINENT;
    }

    /* PENDING REPORTING */
    /* Is it neccessary to confirm the AD has been schedule ? */
    if((prevAdModPendStatus != service.adModPendStatus) && 
        (service.adModPendStatus == HAP_AD_PLAY_SCHEDULE))
    {
        adPendReport = TRUE;
    }

    /* IMMINENT REPORTING */
    /* Is neccessary to report AD is imminent ? */
    if((prevAdImminentStatus != service.adImminentStatus) && 
        (service.adImminentStatus == HAP_AD_PLAY_IMMINENT))
    {
        adImminentReport = TRUE;
    }

    DATA_UNLOCK();

    /* report AD pending ? */
   if(TRUE == adPendReport)
   {
        service.reportAppCallback(HAP_OP_PLAYBACK_AD_SCHEDULE_CONFIRM,HAP_RESULT_SUCCESS);
   }

     /* report AD Imminent ? */
    if(TRUE == adImminentReport)
    {
         service.reportAppCallback(HAP_OP_PLAYBACK_AD_IMMINENT,HAP_RESULT_SUCCESS);
    }
    
    return;
    
}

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

    service.debugLevel = (UINT32)debugLevel;

    /* create data protection mutex (recursive) */
    if (sxm_mutex_init(&service.dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == SXM_EPAL_OK) {

        service.appCallback = callback;
        service.reportAppCallback = sxm_hap_report_app_callback;
        service.state = HAP_STATE_IDLE;
        service.currentPlaybackAlertId = HAP_ALERT_ID_INVALID;
        service.retune = HAP_AD_RETUNE_DEFAULT;
        service.adModPendStatus = HAP_AD_PLAY_IDLE;
        service.adImminentStatus = HAP_AD_PLAY_IMMINENT;

        /* release the ad's slot */
        release_loaded_ad_audio_entry();
 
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
    byte entryIdx = 0;

    DATA_LOCK();
    service.state = HAP_STATE_IDLE;
    service.currentPlaybackAlertId = HAP_ALERT_ID_INVALID;

    for (entryIdx = 0; entryIdx < HAP_NUM_HOST_ALERT_IDS_MAX; ++entryIdx)
    {
        release_loaded_audio_entry(&service.loadedAudioProps[entryIdx]);
    }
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
        case HAP_OP_AD_SCHEDULE:
            sxm_hap_schedule_ad_playback_handler();
            break;
        case HAP_OP_AD_CANCEL:
            sxm_hap_cancel_ad_playback_handler();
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
 * \param[in] enable  TRUE if list change callbacks are enabled, FALSE otherwise
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  HAP service is not started
 *
 ******************************************************************************/
int sxm_hap_application_callback_enable(BOOL enable)
{
    int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    ENTER_API("(enable: %s)", enable ? "TRUE" : "FALSE");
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
 * \brief Playback start request. The function first loads specified audio data
 * to the Module (if there is an available Alert ID not occupied by means of
 * \ref sxm_hap_load_audio_data()), then starts appropriate Alert ID playback.
 * If specified data is already loaded to the module, it plays audio data
 * already loaded to the Module.
 *
 * \param[in] pAudioData array of audio data entries
 * \param[in] numAudioDataEntries number of elements in pAudioData array
 *
 * \retval SXM_E_OK         Success
 * \retval SXM_E_STATE      HAP service is not started
 * \retval SXM_E_BUSY       Service is in inappropriate state
 *                          (playing, paused or stopping)
 * \retval SXM_E_INVAL      Invalid parameter
 * \retval SXM_E_FAULT      NULL parameter
 * \retval SXM_E_NOMEM      Memory allocation failed
 * \retval SXM_E_RESOURCE   All Alert IDs are occupied
 * \retval SXM_E_TIMEOUT    SXi message timeout
 * \retval SXM_E_ERROR      General error
 *
 ******************************************************************************/
int sxm_hap_start_playback(const HAP_AUDIO_DATA *pAudioData,
                           byte numAudioDataEntries)
{
    int rc;

    SERVICE_LOCK_SHARED();
    ENTER_API("pAudioData: %p, numAudioDataEntries: %u", pAudioData, numAudioDataEntries);
    if (IS_SERVICE_RUNNING_OK())
    {
        DATA_LOCK();
        if ((HAP_STATE_IDLE == service.state) && 
            (HAP_ALERT_ID_INVALID == service.currentPlaybackAlertId))
        {
            rc = verify_input_audio_data(pAudioData, numAudioDataEntries);
            if (SXM_E_OK == rc)
            {
            
                 
                /* Try to find existing loaded audio entry */
                service.currentPlaybackAlertId =
                    find_loaded_audio_entry(pAudioData, numAudioDataEntries);
                if (HAP_ALERT_ID_INVALID == service.currentPlaybackAlertId)
                {

                    /* Report internal early callback
                                 for the case if SXi is extensivly used by another module (i.e. FWU),
                                 so it should be postponed as soon as possible
                                 to let Alert Playback start as soon as possible. */
                      sxm_hap_report_internal_callback(HAP_OP_PLAYBACK_START, HAP_RESULT_SUCCESS);

                    rc = sxm_hap_load_audio_data_internal(pAudioData,
                                            numAudioDataEntries, FALSE,
                                            &service.currentPlaybackAlertId);

                    /* restart the FWU8 downloading (assuming FWU8 was previously downloaded a file) */
                    sxm_hap_report_internal_callback(HAP_OP_PLAYBACK_COMPLETE,SXE_ERROR_TO_HAP_RESULT(rc));
                }


                if (SXM_E_OK == rc)
                {
                    if (FALSE == HAP_SEND(HAP_OP_PLAY))
                    {
                        service.currentPlaybackAlertId = HAP_ALERT_ID_INVALID;
                        rc = SXM_E_ERROR;
                    }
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
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    SERVICE_UNLOCK();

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
    ENTER_API("()");
    if (IS_SERVICE_RUNNING_OK())
    {
        DATA_LOCK();
        if (((HAP_STATE_PAUSE == service.state) ||
            (HAP_STATE_PLAYBACK == service.state)) &&
            (ALERT_PLAYING == GET_NOW_PLAYING_SERVICE(service.lastNowPlayingDispatch.serviceState)))
        {
            if (FALSE  == HAP_SEND(HAP_OP_ABORT))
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
    ENTER_API("()");
    if (IS_SERVICE_RUNNING_OK())
    {
        DATA_LOCK();
        if (HAP_STATE_PLAYBACK == service.state)
        {
            if (FALSE  == HAP_SEND(HAP_OP_PAUSE))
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
    ENTER_API("()");
    if (IS_SERVICE_RUNNING_OK())
    {
        DATA_LOCK();
        if (HAP_STATE_PAUSE == service.state)
        {
            if (FALSE == HAP_SEND(HAP_OP_RESUME))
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
 * This function returns TRUE if playback is running
 *
 * \return Boolean
 * \retval TRUE     Playback is running
 * \retval FALSE    Playback is not running
 *
 ******************************************************************************/
BOOL sxm_hap_is_playback_in_progress(void)
{
    BOOL ret = FALSE;

    SERVICE_LOCK_SHARED();
    ENTER_API("()");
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

    if (NULL != pInfo)
    {
        SERVICE_LOCK_SHARED();
        ENTER_API("(pInfo: %p)", pInfo);
        if (IS_SERVICE_RUNNING_OK())
        {
            DATA_LOCK();
            if (HAP_STATE_IDLE == service.state)
            {
                pInfo->playbackStatus = HAP_PLAYBACK_STOPPED;
            }
            else if (HAP_STATE_PAUSE == service.state)
            {
                pInfo->playbackStatus = HAP_PLAYBACK_PAUSED;
            }
            else
            {
                pInfo->playbackStatus = HAP_PLAYBACK_PLAYING;
            }

            /* for tone playback is the alert Id, for Ad playback is order number */         
            /* Is  ad playing ? */
            if(SEQUENTIAL_AD_ALERT_SEQUENCE == GET_NOW_PLAYING_SERVICE(service.lastNowPlayingDispatch.serviceState))
            {
                /* It is an Ad */
                /* set the current mode to ad playing */
                pInfo->curMode = AUDIO_MODE_AD_ACTIVE;

                /* Ad order number */
                /* reusing the fragment index to provide the order number */
                pInfo->currentFragmentIndex = service.currentPlaybackAlertId - HAP_HOST_ALERT_AD_ID_FIRST;
            }
            else if(ALERT_PLAYING == GET_NOW_PLAYING_SERVICE(service.lastNowPlayingDispatch.serviceState))
            {
                /* It is an alert  */
                 /* set the current mode to ad playing */
                 pInfo->curMode = AUDIO_MODE_ALERT_ACTIVE;

                /* reusing the fragment index to privide the alert ID */
                pInfo->currentFragmentIndex = service.currentPlaybackAlertId;
            } 
            else
            {
                /* It is not an AD and It is not an alert, so just default the parameters */
                /* set the current mode to ad playing */
                pInfo->curMode = AUDIO_MODE_INVALID;
                
                /* reusing the fragment index to privide the alert ID */
                pInfo->currentFragmentIndex = HAP_ALERT_ID_INVALID;
            }

           /* calculate the playback progress */
           if (0 != service.lastNowPlayingDispatch.durationOfTrack)
           {
          
                service.playbackProgress =
                    (byte)((service.lastNowPlayingDispatch.timeFromStartOfTrack * 100) / 
                    service.lastNowPlayingDispatch.durationOfTrack);
            }
            else
            {
                HAP_ERR_LOG("DurationOfTrack = 0");
                DATA_UNLOCK();
            }

            /* current progress was previously when now playing dispatch was received 
                    It is calculated has (timeFromStartOfTrack * 100) / pDispatch->durationOfTrack) */
            pInfo->currentProgress = service.playbackProgress;

            /* the overall progress is used in GEN7 module, keeping the 
                    it here in GEN8 to remain backward compatible , it is default to 
                    current progress */
            pInfo->overallProgress = service.playbackProgress;

            /* AD ONLY PARAMETERS */
            /*SXi8 message specificaton these parameters are only valid for Ad playback */
           /* will document in the audio design guide Not to use these parameters for Tone. Use only for ads */
            /* AD ONLY - sid for channel */
           pInfo->sid = service.lastNowPlayingDispatch.sid;

           /* AD ONLY - duration of currently playing track in seconds */
           pInfo->durationOfTrack = service.lastNowPlayingDispatch.durationOfTrack;

            /* AD ONLY - time that elapsed from the start of the currently
                    playing track  in seconds */
           pInfo->timeFromStartOfTrack = service.lastNowPlayingDispatch.timeFromStartOfTrack;

           /* AD ONLY - Indicates the total number of seconds of stored content 
                     remaining in the audio buffer being played.  */
           pInfo->timeRemaining = service.lastNowPlayingDispatch.timeRemaining;

           /* AD ONLY - Indicates the total number of seconds of stored content in the
                    audio buffer prior to the current play point in seconds */
           pInfo->timeBefore = service.lastNowPlayingDispatch.timeBefore;

           /*AD ONLY  a global Id provided by the host to identify the Ad corresponding 
                    to the ad being played back */
           pInfo->adId = service.lastNowPlayingDispatch.adId;

           DATA_UNLOCK();
           
        }
        else
        {
            rc = SXM_E_STATE;
        }
        LEAVE_API("%s", sxm_sdk_format_result(rc));
        SERVICE_UNLOCK();
    }
    else
    {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/***************************************************************************//**
 *
 * This function loads audio data to the radio module.
 *
 * \param[in] pAudioData input audio data array
 * \param[in] numAudioDataEntries number of elements in pAudioData array
 * \param[out] pRc pointer to SXe return code (optional, can be NULL):
 *                 SXM_E_OK       Success
 *                 SXM_E_STATE    HAP service not started
 *                 SXM_E_FAULT    NULL parameter
 *                 SXM_E_INVAL    Invalid parameter
 *                 SXM_E_NOMEM    Memory allocation failed
 *                 SXM_E_RESOURCE All Alert IDs are occupied
 *                 SXM_E_TIMEOUT  SXi message timeout
 *                 SXM_E_ERROR    General error
 *
 * \return Valid HAP_ALERT_ID value on success, HAP_ALERT_ID_INVALID otherwise
 *
 ******************************************************************************/
HAP_ALERT_ID sxm_hap_load_audio_data(const HAP_AUDIO_DATA *pAudioData,
                                     byte numAudioDataEntries, int *pRc)
{
    int rc =SXM_E_OK;
    HAP_ALERT_ID retAudioId = HAP_ALERT_ID_INVALID;

    SERVICE_LOCK_SHARED();
    ENTER_API("(pAudioData: %p, numAudioDataEntries: %u)", pAudioData, numAudioDataEntries);
    if (IS_SERVICE_RUNNING_OK())
    {
        rc = verify_input_audio_data(pAudioData, numAudioDataEntries);
        if (SXM_E_OK == rc)
        {
            DATA_LOCK();

            /* Try to find existing loaded audio entry */
            retAudioId = find_loaded_audio_entry(pAudioData, numAudioDataEntries);
            if (HAP_ALERT_ID_INVALID == retAudioId)
            {

                /* Report internal early callback
                             for the case if SXi is extensivly used by another module (i.e. FWU),
                             so it should be postponed as soon as possible
                             to let Alert Playback start as soon as possible. */
                sxm_hap_report_internal_callback(HAP_OP_PLAYBACK_START, HAP_RESULT_SUCCESS);

                rc = sxm_hap_load_audio_data_internal(pAudioData,
                            numAudioDataEntries, TRUE, &retAudioId);

                /* restart the FWU8 downloading (assuming FWU8 was previously downloaded a file) */
                sxm_hap_report_internal_callback(HAP_OP_PLAYBACK_COMPLETE,SXE_ERROR_TO_HAP_RESULT(rc));
            }

            DATA_UNLOCK();
        }
    }
    else
    {
        rc = SXM_E_STATE;
    }
    LEAVE_API("%s, retAudioId: %d", sxm_sdk_format_result(rc), retAudioId);
    SERVICE_UNLOCK();

    if (NULL != pRc)
    {
        *pRc = rc;
    }

    return retAudioId;
}


/***************************************************************************//**
 *
 * This function releases loaded audio data entry, so the appropriate Alert ID
 * can be reused to load another audio data.
 *
 * \param[in] alertId Host-defined Alert ID returned by \ref sxm_hap_load_audio_data()
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  HAP service is not started
 * \retval SXM_E_INVAL  Specified Alert ID is not a Host-defined Alert ID
 * \retval SXM_E_BUSY   Specified Alert ID playback is in progress
 *
 ******************************************************************************/
int sxm_hap_release_audio_data(HAP_ALERT_ID alertId)
{
    int rc = SXM_E_OK;

    if (HAP_IS_HOST_ALERT_ID(alertId))
    {
        SERVICE_LOCK_SHARED();
        ENTER_API("(alertId: %d)", alertId);
        if (IS_SERVICE_RUNNING_OK())
        {
            DATA_LOCK();

            if (alertId != service.currentPlaybackAlertId)
            {
                release_loaded_audio_entry(HAP_AUDIO_ENTRY_BY_ID(alertId));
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
        LEAVE_API("%s", sxm_sdk_format_result(rc));
        SERVICE_UNLOCK();
    }
    else
    {
        rc = SXM_E_INVAL;
    }

    return rc;
}

/***************************************************************************//**
 *
 * Playback start request. The function starts playback of the previously loaded
 * audio data by alertId returned by \ref sxm_hap_load_audio_data().
 *
 * \param[in] alertId Host-defined Alert ID returned by \ref sxm_hap_load_audio_data()
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  HAP service is not started
 * \retval SXM_E_BUSY   Service is in inappropriate state
 *                      (playing, paused or stopping)
 * \retval SXM_E_INVAL  Invalid parameter
 * \retval SXM_E_NOMEM  Memory allocation failed
 * \retval SXM_E_NOENT  There is no loaded audio data
 *                      corresponding to specified alertId
 * \retval SXM_E_ERROR  General error
 *
 ******************************************************************************/
int sxm_hap_start_playback_by_id(HAP_ALERT_ID alertId)
{
    int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    ENTER_API("(alertId: %d)", alertId);
    if (IS_SERVICE_RUNNING_OK())
    {
        DATA_LOCK();

        if ((HAP_STATE_IDLE == service.state) && 
            (HAP_ALERT_ID_INVALID == service.currentPlaybackAlertId))
        {
            /* Check if this is Host-defined or Module-defined Alert ID */
            if (HAP_IS_HOST_ALERT_ID(alertId))
            {
                /* Check if audio is loaded */
                if (0 == HAP_AUDIO_ENTRY_BY_ID(alertId)->numAudioDataEntries)
                {
                    rc = SXM_E_NOENT;
                }
            }
            else if (!HAP_IS_MODULE_ALERT_ID(alertId))
            {
                rc = SXM_E_INVAL;
            }
        }
        else
        {
            /* A playing Host-defined Alert can be layered
               by a Module-defined Alert */
            if (!HAP_IS_MODULE_ALERT_ID(alertId) ||
                HAP_IS_MODULE_ALERT_ID(service.currentPlaybackAlertId))
            {
                rc = SXM_E_BUSY;
            }
        }

        if (SXM_E_OK == rc)
        {
            service.currentPlaybackAlertId = alertId;

            if (FALSE == HAP_SEND(HAP_OP_PLAY))
            {
                service.currentPlaybackAlertId = HAP_ALERT_ID_INVALID;
                rc = SXM_E_ERROR;
            }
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
 * The function sets the audio level adjustment applied on every Alert playback start.
 *
 * \param[in] volumeAdjustment volume adjustment value in range -20 thru 20.
 *
 * \note Alert Playback Volume adjustment is 0 by default.
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  HAP service is not started
 * \retval SXM_E_INVAL  volumeAdjustment value is out of range
 *
 ******************************************************************************/
int sxm_hap_set_volume_adjustment(INT8 volumeAdjustment)
{
    int rc = SXM_E_OK;

    if (IS_IN_RANGE(volumeAdjustment, SXI8_VOLUME_ADJ_MIN, SXI8_VOLUME_ADJ_MAX))
    {
        SERVICE_LOCK_SHARED();
        ENTER_API("(volumeAdjustment: %d)", volumeAdjustment);
        if (IS_SERVICE_RUNNING_OK())
        {
            DATA_LOCK();
            service.volumeAdjustment = volumeAdjustment;
            DATA_UNLOCK();
        }
        else
        {
            rc = SXM_E_STATE;
        }
        LEAVE_API("%s", sxm_sdk_format_result(rc));
        SERVICE_UNLOCK();
    }
    else
    {
        rc = SXM_E_INVAL;
    }

    return rc;
}

/***************************************************************************//**
 *
 * This function loads audio data to the radio module.
 *
 * \param[in] pAudioData input audio data array
 * \param[in] numAudioDataEntries number of elements in pAudioData array
 *
 * \retval  SXM_E_OK       Success
 *                 SXM_E_STATE    HAP service not started
 *                 SXM_E_BUSY      HAP service is in inappropriate state 
 *                 SXM_E_INVAL    Invalid parameter
 *                 SXM_E_NOENT   No AD entry
 *                 SXM_E_TIMEOUT  SXi message timeout
 *                 SXM_E_ERROR    General error
 *
 ******************************************************************************/
int sxm_hap_schedule_audio_ad_playback (void)
{
    int rc =SXM_E_OK;
    UINT8 ad_i;
 
    SERVICE_LOCK_SHARED();
    ENTER_API("");
    if (IS_SERVICE_RUNNING_OK())
    {
        DATA_LOCK();
        
        /* FIRST, the schedule can occur only if there is no schedule insertation which is IDLE state */
        if (service.adPlayState == HAP_AD_PLAY_IDLE)
        {

            /* Yes - input parameter is valid */
            /* check there is at least one AD loaded */
            for(ad_i = 0; ad_i < HAP_NUM_HOST_ALERT_AD_IDS_MAX; ad_i++)
            {
                /* Is this ad slot loaded ? */
                if (TRUE == service.loadedAudioAdProps[ad_i].loaded)
                {
                    /* found one AD loaded */
                    break;
                }
            }

            /* Was at least one AD loaded ? */
            if(ad_i < HAP_NUM_HOST_ALERT_AD_IDS_MAX)
            {
                /* YES - there was at least one AD loaded */
                if (FALSE == HAP_SEND(HAP_OP_AD_SCHEDULE))
                {
                    /* error in sending the schedule operation */
                    rc = SXM_E_ERROR;
                }
            }
            else 
            {
                /* there was no AD loaded  */
                rc = SXM_E_NOENT;
            }
        }
        else 
        {
            /* threre is already Ad schedule, , needs to be cancel state */
            rc = SXM_E_BUSY;
        }

        DATA_UNLOCK(); 
        
    }
    else
    {
        /* HAP is not running */
        rc = SXM_E_STATE;
    }
        
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    SERVICE_UNLOCK();

    return rc;
       
}

/***************************************************************************//**
 *
 * This function loads audio data to the radio module.
 *
 * \param[in] pAudioData input audio data array
 * \param[in] numAudioDataEntries number of elements in pAudioData array
 *
 * \retval  SXM_E_OK       Success
 * \retval  SXM_E_STATE    HAP service not started
 * \retval  SXM_E_BUSY      HAP service is in inappropriate state 
 * \retval  SXM_E_FAULT    NULL parameter
 * \retval  SXM_E_INVAL    Invalid parameter
 * \retval  SXM_E_TIMEOUT  SXi message timeout
 * \retval  SXM_E_ERROR    General error
 *
 ******************************************************************************/
int sxm_hap_load_audio_ad_data(const HAP_AUDIO_AD_DATA *pAudioAdData)
{
    int rc =SXM_E_OK;
    
    SERVICE_LOCK_SHARED();
    ENTER_API("(pAudioAdData: %p)", pAudioAdData);
    if (IS_SERVICE_RUNNING_OK())
    {
       DATA_LOCK();
       
        /* FIRST, the AD load  can occur only if there is no schedule insertation which is IDLE state */
        /* SECONDLY, check  the service retune parameter to determine if 
                there is a previous schedule request  that has not been processed  and it is pending */
        if (service.adPlayState == HAP_AD_PLAY_IDLE)
        {
            /* Since AD in idle state, then allow to load Ads to Module */
            /* lets verify the input data */
            rc = verify_input_audio_ad_data(pAudioAdData);

            /* Is the input data correct ?*/
            if (SXM_E_OK == rc)
            {   
                /* Since the input order number is correct (done by the verification function, lets check 
                            if the module slot is avaliable ? */
                if(FALSE == service.loadedAudioAdProps[pAudioAdData->order].loaded)
                {
                    /* if FWU8 is downloading an upgrade, lets temporary stop it so the 
                                   ad can be downloaded */
                    sxm_hap_report_internal_callback(HAP_OP_PLAYBACK_START,HAP_RESULT_SUCCESS);
                  
                    /* correct input data and module slot is avaliable
                                    lets try to load the data to module */
                    rc = sxm_hap_load_audio_ad_data_internal(pAudioAdData);
                 
                    /* restart the FWU8 downloading (assuming FWU8 was previously downloaded a file) */
                    sxm_hap_report_internal_callback(HAP_OP_PLAYBACK_COMPLETE,HAP_RESULT_SUCCESS);
                }
                else 
                {
                    /* the slot has determine by tye order number was previously loaded */
                    rc = SXM_E_INVAL;
                }
            }
        }
        else 
        {
            /* Ad play state is not in the cancel state, so no 
                    ads can be loaded */
           rc = SXM_E_BUSY;
        }
    
        DATA_UNLOCK();
        
    }
    else
    {
        /* HAP is not running  */
        rc = SXM_E_STATE;
    }
    
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    SERVICE_UNLOCK();

    return rc;
    
}

/***************************************************************************//**
 *
 * This function cancels a schedule AD playback
 *
 * \param[in] none
 *
 * \retval  SXM_E_OK         Success
 * \retval  SXM_E_STATE    HAP service not started
 * \retval  SXM_E_ERROR    General error
 *
 ******************************************************************************/
int sxm_hap_cancel_audio_ad_playback(void)
{
    int rc =SXM_E_OK;


    SERVICE_LOCK_SHARED();
    ENTER_API("");
    if (IS_SERVICE_RUNNING_OK())
    {
        /* TODO: Due to requirements in flux, for now 
               forward the cancel operation without checking 
               or verifing the HAP AD Play State */
        if (FALSE == HAP_SEND(HAP_OP_AD_CANCEL))
        {
            rc = SXM_E_ERROR;
        }      
    }
    else 
    {
        /* HAP is not running  */
        rc = SXM_E_STATE;
    }
    
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    SERVICE_UNLOCK();

    return rc;

}


/***************************************************************************//**
 *
 * This function sets the retune parameter for AD scheduling
 *
 * \param[in]  retune parameter 
 *
 *
 * \retval  SXM_E_OK         Success
 * \retval  SXM_E_STATE    HAP service not started
 *
 ******************************************************************************/

int sxm_hap_set_audio_ad_retune(HAP_RETUNE_TYPE retune)
{
    int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    ENTER_API("");
    if (IS_SERVICE_RUNNING_OK())
    {
        DATA_LOCK();
        service.retune = (UINT8) retune;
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
 * This function gets the retune parameter for AD scheduling
 *
 * \param[in]  none
 *
 *
 * \retval  SXM_E_OK         Success
 * \retval  SXM_E_STATE    HAP service not started
 *
 ******************************************************************************/

int sxm_hap_get_audio_ad_retune(HAP_RETUNE_TYPE *pretune)
{
	int rc = SXM_E_OK; 

    SERVICE_LOCK_SHARED();
     ENTER_API("");
     if (IS_SERVICE_RUNNING_OK())
     {
         DATA_LOCK();
         *pretune = service.retune;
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
 * This function gets the retune parameter for AD scheduling
 *
 * \param[in]  none
 *
 *
 * \retval  SXM_E_OK         Success
 * \retval  SXM_E_STATE    HAP service not started
 *
 ******************************************************************************/

UINT8 sxm_hap_get_audio_dispatch_extcmd(void)
{

    UINT8 extCmd = RETUNE_TYPE_DEFAULT; 

    /* boundary check */
    DATA_LOCK();
    if(((UINT8) service.retune) < RETUNE_TYPE_MAX)
    {
        extCmd = ((((UINT8)service.retune)<<EXT_COMMAND_RETUNE_SHIFT) & EXT_COMMAND_RETUNE_MASK);
    }
    DATA_UNLOCK();
    
    return extCmd;
}

#endif /* !SXM_USE_GEN8 */


