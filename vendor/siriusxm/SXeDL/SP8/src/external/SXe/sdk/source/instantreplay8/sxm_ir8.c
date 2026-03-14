/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_ir8.c                                                                                                                                 
 * \author David Franklin
 * \date 11/22/2017
 *
 * Implementation file for Gen 8 instant replay service
 ******************************************************************************/

#include "sxm_build.h"

#if (SXM_USE_GEN8) 

#include "sxm_sxi8.h"
#include "sxm_ir8_defs.h"
#include "sxm_ir8_incl.h"
#include <util/sxm_callback_incl.h>
#include <util/sxm_audio_util_internal.h>
#include <audio8/sxm_audio8_internal.h>
#include "sxm_audio8.h"
#include <audio8/sxm_audio8_mode_tracker_incl.h>
#include <sxi8/sxm_sxi8_internal.h>
#include <wbmd/sxm_wbmd_cut_internal.h>
#include <hostplayback8/sxm_hap8_internal.h>
#include <util/sxm_retrofit.h>

/* IR service state operational state */
typedef enum {
    IR_IN_IDLE_MODE,            /**< inactive */
    IR_IN_LIVE_MODE,            /**< live audio playback */
    IR_IN_IR_MODE,              /**< buffered audio playback */
} IR_OP_STATE;

typedef struct {
    BOOL callbackNeeded;
    int curDebounceCount;
    IR_CALLBACK_TYPE type;
    IR_CALLBACK_DETAIL successDetail;
    IR_CALLBACK_DETAIL failureDetail;
} IR_OP_REQ_CALLBACK_INFO;

/* Instant Replay service structure */
typedef struct
{
    /* operational state of instant replay service */
    IR_OP_STATE state;

    /* mutex for internal data access */
    SXMMutex_t dataMutex;

    /* Now playing dispatch data */
    SXMModuleNowPlayingDispatch lastNowPlayingDispatch;
    /* last SID tuned */
    UINT16 lastSID;

    /* Keep track of all Sequential content for the IR channel */
    SXMModuleSequentialContentDispatch irLastContent;
    /* application callback control */
    BOOL appCallbackEnabled;

    IR_OP_REQ_CALLBACK_INFO opReqCallbackInfo;

    /* application callback function */
    void(*appCallback)(int, int);

} IR_SERVICE_STRUCT;

/* private data */
static IR_SERVICE_STRUCT service;

#define IS_IR_IN_LIVE_STATE() (service.state == IR_IN_LIVE_MODE)
#define IS_IR_IN_IR_STATE() (service.state == IR_IN_IR_MODE)
#define IS_IR_ACTIVE() (service.state != IR_IN_IDLE_MODE)

#define CHANGE_SERVICE_STATE(newState) { \
    service.state = newState; \
    if (IS_IR_IN_LIVE_STATE()) { \
        DATA_LOCK(); \
        memset(&service.lastNowPlayingDispatch, 0, sizeof(service.lastNowPlayingDispatch)); \
        DATA_UNLOCK(); \
    } \
}

/* IR service message types */
typedef enum {
    IR_OP_LIVE,
    IR_OP_PLAY,
    IR_OP_PAUSE,
    IR_OP_NEXT,
    IR_OP_PREV,
    IR_OP_JUMP_TO_START,
    IR_OP_JUMP_TO_PLAYBACK_ID,
    IR_OP_JUMP_TO_TIME_OFFSET,
    IR_OP_JUMP_NEXT_RESUME,
    IR_OP_JUMP_PREV_RESUME,
    IR_OP_JUMP_TO_START_RESUME,
    IR_OP_JUMP_TO_PLAYBACK_ID_RESUME,
    IR_OP_JUMP_TO_TIME_OFFSET_RESUME,
    IR_OP_JUMP_TO_MREF_RESUME,
} IR_MSG_TYPE;

/* Helper macros for sending messages to the service
   1. IR_SEND(msg, var) to send a service specific message with data from 'var'
   2. IR_SEND(msg) to send a service specific message with no data
*/
#define IR_SEND(...) sxm_ir_send_message( \
    HLA_MSG_ARG_TYPE(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_PTR(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_SIZE(__VA_ARGS__))

#define IR_SEND_RET(...) (EXPAND(IR_SEND(__VA_ARGS__)) ? IR_REQ_SUCCESS : IR_REQ_FAIL_PROBLEM_QUEUEING_REQUEST)

static BOOL sxm_ir_send_message(IR_MSG_TYPE msgType, const void *msgData, uint msgSize);

/* private functions */
static void sxm_ir_req_app_callback(uint status);

/* operation requests */
static IR_REQ_STATUS sxm_ir_process_live_req(void);
static IR_REQ_STATUS sxm_ir_process_play_req(void);
static IR_REQ_STATUS sxm_ir_process_pause_req(void);
static IR_REQ_STATUS sxm_ir_process_next_req(void);
static IR_REQ_STATUS sxm_ir_process_prev_req(void);
static IR_REQ_STATUS sxm_ir_process_jump_to_start_req(void);
static IR_REQ_STATUS sxm_ir_process_jump_to_time_offset_req(INT16 timeOffset);
static IR_REQ_STATUS sxm_ir_process_jump_next_resume_req(void);
static IR_REQ_STATUS sxm_ir_process_jump_prev_resume_req(void);
static IR_REQ_STATUS sxm_ir_process_jump_to_start_resume_req(void);
static IR_REQ_STATUS sxm_ir_process_jump_to_time_offset_resume_req(INT16 timeOffset);
static IR_REQ_STATUS sxm_ir_process_jump_to_mref_resume_req(UINT32 mref);

/* operational requests processed internally under context of hla audio thread */
static void sxm_ir_process_live_req_int(void);
static void sxm_ir_process_play_req_int(void);
static void sxm_ir_process_pause_req_int(void);
static void sxm_ir_process_next_req_int(void);
static void sxm_ir_process_prev_req_int(void);
static void sxm_ir_process_jump_to_start_req_int(void);
static void sxm_ir_process_jump_to_time_offset_req_int(INT16 timeOffset);
static void sxm_ir_process_jump_next_resume_req_int(void);
static void sxm_ir_process_jump_prev_resume_req_int(void);
static void sxm_ir_process_jump_to_start_resume_req_int(void);
static void sxm_ir_process_jump_to_time_offset_resume_req_int(INT16 timeOffset);
static void sxm_ir_process_jump_to_mref_resume_req_int(UINT32 mref);
static INT32 sxm_ir_process_control_req_int(IR_CALLBACK_DETAIL successDetail, 
                                           IR_CALLBACK_DETAIL failDetail, 
                                           int controlCmd, 
                                           INT16 timeOffset);
static void sxm_ir_process_control_req_resume_int(IR_CALLBACK_DETAIL successDetail, 
                                                  IR_CALLBACK_DETAIL failDetail, 
                                                  int controlCmd, 
                                                  INT16 timeOffset);

/* Private macros */
#define ARG_TYPE(...) EXPAND(GET_ARG_1(__VA_ARGS__))
#define ARG_DETAIL(...) EXPAND(GET_ARG_2(__VA_ARGS__,IR_DETAIL_NONE))

#define NOTIFY_APP(t,d) sxm_ir_req_app_callback(SET_IR_CALLBACK_STATUS(t,d))
#define NOTIFY(...) EXPAND(NOTIFY_APP(ARG_TYPE(__VA_ARGS__),ARG_DETAIL(__VA_ARGS__)))

#define FLUSH_IR_LIST() (service.irLastContent.numCuts = 0)
#define FLUSH_IR_LIST_AND_NOTIFY() {FLUSH_IR_LIST(); NOTIFY(IR_CH_CHANGE_LIST_FLUSHED);}

#define DATA_LOCK() sxm_mutex_lock(&(service.dataMutex))
#define DATA_UNLOCK() sxm_mutex_unlock(&(service.dataMutex))


/*******************************************************************************
*
* \brief This function handles setting up success callback after now playing dispatch is received.
*
********************************************************************************/
static void sxm_ir_set_up_delayed_callback(IR_CALLBACK_TYPE type, IR_CALLBACK_DETAIL successDetail, IR_CALLBACK_DETAIL failureDetail) {
    service.opReqCallbackInfo.callbackNeeded = TRUE;
    service.opReqCallbackInfo.curDebounceCount = 0;
    service.opReqCallbackInfo.type = type;
    service.opReqCallbackInfo.successDetail = successDetail;
    service.opReqCallbackInfo.failureDetail = failureDetail;
}

/*******************************************************************************
*
* \brief This function handles operation success callback.
*
********************************************************************************/
static void sxm_ir_perform_op_success_callback_if_needed(const SXMModuleNowPlayingDispatch *pDispatch) {
    UINT32 nowPlayingState, nowPlayingService;
    BOOL doOpSuccessCallback = FALSE;

    if (service.opReqCallbackInfo.callbackNeeded) {
        nowPlayingState = GET_NOW_PLAYING_STATE(pDispatch->serviceState);
        nowPlayingService = GET_NOW_PLAYING_SERVICE(pDispatch->serviceState);

        /* check expected operation outcome against what is reported by module */
        switch (service.opReqCallbackInfo.successDetail) {
            case IR_LIVE_SUCCESS:
                if ((nowPlayingService == SEQUENTIAL_PLAYING) && (nowPlayingState == PLAYING_FROM_LIVE_POINT)) {
                    doOpSuccessCallback = TRUE;
                }
                break;
            case IR_PLAY_SUCCESS:
            case IR_JUMP_NEXT_RESUME_SUCCESS:
            case IR_JUMP_PREV_RESUME_SUCCESS:
            case IR_JUMP_TO_START_RESUME_SUCCESS:
            case IR_JUMP_TO_PLAYBACK_ID_RESUME_SUCCESS:
            case IR_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS:
            case IR_JUMP_TO_MREF_RESUME_SUCCESS:
                if ((nowPlayingService == SEQUENTIAL_PLAYING) && (nowPlayingState == PLAYING_FROM_STORED_AUDIO)) {
                    doOpSuccessCallback = TRUE;
                }
                break;
            case IR_PAUSE_SUCCESS:
            case IR_NEXT_SUCCESS:
            case IR_PREV_SUCCESS:
            case IR_JUMP_TO_START_SUCCESS:
            case IR_JUMP_TO_PLAYBACK_ID_SUCCESS:
            case IR_JUMP_TO_TIME_OFFSET_SUCCESS:
                if ((nowPlayingService == SEQUENTIAL_PLAYING) && (nowPlayingState == PAUSED)) {
                    doOpSuccessCallback = TRUE;
                }
                break;
            default:
                break;
        }

        if (doOpSuccessCallback) {
            NOTIFY(service.opReqCallbackInfo.type, service.opReqCallbackInfo.successDetail);
            service.opReqCallbackInfo.callbackNeeded = FALSE;
        } else {
            if (service.opReqCallbackInfo.curDebounceCount++ == NOW_PLAYING_DISPATCH_COUNT_FOR_FAIL) {
                NOTIFY(IR_OPERATION_FAIL, service.opReqCallbackInfo.failureDetail);
                service.opReqCallbackInfo.callbackNeeded = FALSE;
            }
        }
    }
}
static void get_last_now_playing_dispatch(SXMModuleNowPlayingDispatch *pLastNowPlayingDispatch) {
    DATA_LOCK();
    *pLastNowPlayingDispatch = service.lastNowPlayingDispatch;
    DATA_UNLOCK();
}

/*******************************************************************************
 *
 * This function starts Instant Replay service.
 *
 * \param[in]  callback     Pointer to callback function which will get called when application
 *                          need to be notified by the service (must not be NULL).
 *
 * \retval  SXM_E_OK        Successful start.
 * \retval  SXM_E_NOMEM     Not enough memory to start the service. 
 *
 * \note       A part of HLA initialization procedure
 *             Executed under exclusive lock. Must be free of other HLA locks.
 *              
 ********************************************************************************/
int sxm_ir_start(void(*callback)(int, int)) {
    int rc = SXM_E_NOMEM;

    /* initialize service memory */
    memset(&service, 0, sizeof(IR_SERVICE_STRUCT));

    /* create data protection mutex (recursive) */
    if (sxm_mutex_init(&service.dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == SXM_EPAL_OK) {
        service.appCallback = callback;
        service.state = IR_IN_LIVE_MODE;
        service.opReqCallbackInfo.callbackNeeded = FALSE;
        DATA_LOCK();
        service.appCallbackEnabled = TRUE;
        memset(&service.lastNowPlayingDispatch, 0, sizeof(service.lastNowPlayingDispatch));
        DATA_UNLOCK();
        service.lastSID = 0;
        FLUSH_IR_LIST();
        rc = SXM_E_OK;
    }

    return rc;
}

/*******************************************************************************
 *
 * This function stops Instant Replay service and frees up its resources.
 *
 * If IR is running then the system is forced to go to Live mode. The application
 * is informed and resources freed.
 *
 * \note        A part of HLA termination procedure
 *              Executed under exclusive lock. Must be free of other HLA locks.
 *
 ********************************************************************************/
void sxm_ir_stop(void) {
    DATA_LOCK();
    service.appCallbackEnabled = FALSE;
    DATA_UNLOCK();

    /* free up mutex */
    sxm_mutex_destroy(&service.dataMutex);
    FLUSH_IR_LIST();

    CHANGE_SERVICE_STATE(IR_IN_IDLE_MODE);
}

/*******************************************************************************//**
 *
 * \brief Enables/disables application level callbacks
 * 
 * Provides ability to turn on/off application level callbacks. The service will
 * continue to run even if application callbacks are disabled. This is used to
 * save CPU cycles where application may be in mode where callbacks for a
 * particular service are not needed. Internally to the service it will eliminate
 * additional context switches associated with performing callback.
 *
 * \param[in] enable  TRUE list change callbacks are enabled and FALSE otherwise
 *
 ********************************************************************************/
void sxm_ir_application_callback_enable(BOOL enable) {

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        DATA_LOCK();
        service.appCallbackEnabled = enable;
        DATA_UNLOCK();
    }
    SERVICE_UNLOCK();
}

/*******************************************************************************
 *
 * This function handles incoming Replay requests.
 *
 * \param[in] msgType       Requested operation to perform.
 * \param[in] msgData       Contains additional data needed by some requests.
 * \param[in] msgSize       Number of bytes in msgData
 *
 * \note          Executed in the context of HLA service thread, all private data
 *                are valid and HLA is running for sure. No extra checks
 *                needed here and in the callers.
 ********************************************************************************/
void sxm_ir_process(uint msgType, const void * msgData, uint msgSize) {

    switch(msgType) {
        case IR_OP_LIVE:
            sxm_ir_process_live_req_int();
            break;
        case IR_OP_PLAY:
            sxm_ir_process_play_req_int();
            break;
        case IR_OP_PAUSE:
            sxm_ir_process_pause_req_int();
            break;
        case IR_OP_NEXT:
            sxm_ir_process_next_req_int();
            break;
        case IR_OP_PREV:
            sxm_ir_process_prev_req_int();
            break;
        case IR_OP_JUMP_TO_START:
            sxm_ir_process_jump_to_start_req_int();
            break;
        case IR_OP_JUMP_TO_TIME_OFFSET:
            if (NULL != msgData && sizeof(INT16) == msgSize) {
                sxm_ir_process_jump_to_time_offset_req_int(*(INT16 *)msgData);
            }
            break;
        case IR_OP_JUMP_NEXT_RESUME:
            sxm_ir_process_jump_next_resume_req_int();
            break;
        case IR_OP_JUMP_PREV_RESUME:
            sxm_ir_process_jump_prev_resume_req_int();
            break;
        case IR_OP_JUMP_TO_START_RESUME:
            sxm_ir_process_jump_to_start_resume_req_int();
            break;
        case IR_OP_JUMP_TO_TIME_OFFSET_RESUME:
            if (NULL != msgData && sizeof(INT16) == msgSize) {
                sxm_ir_process_jump_to_time_offset_resume_req_int(*(INT16 *)msgData);
            }
            break;
        case IR_OP_JUMP_TO_MREF_RESUME:
            if (NULL != msgData && sizeof(UINT32) == msgSize) {
                sxm_ir_process_jump_to_mref_resume_req_int(*(UINT32 *)msgData);
            }
            break;
        default:
            break;
    }
}

/*******************************************************************************//**
 *
 * \brief Read Now Playing Data and save Progress Information if needed.
 * 
 * The routine determines if the current state is IR playback. If it is then the 
 * Progress Information is saved and the application is notified of the update.
 *
 * \param[out] pDispatch  pointer to metadata information structure which will
 *                        get populated
 * 
 ********************************************************************************/
void sxm_ir_process_now_playing_dispatch(const SXMModuleNowPlayingDispatch *pDispatch) {
    BOOL bChangedProgress = FALSE;
    BOOL bChangedMetadata = FALSE;
    CURRENT_AUDIO_MODE curMode;
    SXMModuleNowPlayingDispatch lastNowPlayingDispatch;

    /* if SID changed then flush content list */
    if (service.lastSID != pDispatch->sid) {
        /* SID 0 special case, no need to flush */
        if (service.lastSID != 0) {
            FLUSH_IR_LIST_AND_NOTIFY();
        }
        service.lastSID = pDispatch->sid;
    }
    sxm_audio_mode_tracker_get_active_mode(&curMode);
    
    sxm_ir_perform_op_success_callback_if_needed(pDispatch);

    /* make sure IR subservice is in right mode */
    switch (curMode) {
    case AUDIO_MODE_IR_ACTIVE:
        /* is ir mode currently on? */
        if (IS_IR_IN_IR_STATE()) {
            
            get_last_now_playing_dispatch(&lastNowPlayingDispatch);

            /* did progress information change */
            if (sxm_audio_util_did_playback_progress_info_change((const SXMModuleNowPlayingDispatch *)&lastNowPlayingDispatch, pDispatch)) {
                bChangedProgress = TRUE;
            }

            /* did metadata information change */
            if (sxm_audio_util_did_playback_metadata_change((const SXMModuleNowPlayingDispatch *)&lastNowPlayingDispatch, pDispatch)) {
                bChangedMetadata = TRUE;
            }
        } else {
            /* initially entering ir mode */
            CHANGE_SERVICE_STATE(IR_IN_IR_MODE);

            /* when entered ir always have new playback progress and metadata information */
            bChangedProgress = TRUE;
            bChangedMetadata = TRUE;
        }
        
        DATA_LOCK();
        /* make copy of new now playing dispatch */
        service.lastNowPlayingDispatch = *pDispatch;
        DATA_UNLOCK();

        /* do callbacks if needed */
        if (bChangedProgress) {
            NOTIFY(IR_PLAYBACK_INFO);
        }

        if (bChangedMetadata) {
            NOTIFY(IR_PLAYBACK_METADATA);
        }
        break;
    case AUDIO_MODE_LIVE_AUDIO_ACTIVE:
        CHANGE_SERVICE_STATE(IR_IN_LIVE_MODE);
        break;
    default:
        CHANGE_SERVICE_STATE(IR_IN_IDLE_MODE);
    }
}

/*******************************************************************************//**
 *
 * \brief Provides playback progress information.
 * 
 * This function will take the latest playback progress data from the module and provide
 * it to the calling function by populating a user-provided data structure. 
 *
 * \param[out] pProgInfo  pointer to playback progress information structure which will
 *                        get populated
 * \param[in] pDispatch   pointer to playback progress information data used to populate the 
 *                        user-provided return data structure.
 * 
 * \retval SXM_E_OK     Information provided
 * 
 ********************************************************************************/
INT32 sxm_audio_update_playback_progress_info(IR_CUR_PLAYBACK_PROGRESS_INFO_STRUCT *pProgInfo, 
                                              const SXMModuleNowPlayingDispatch *pDispatch) {
    INT32 rc = SXM_E_OK;

    memset(pProgInfo, 0, sizeof(IR_CUR_PLAYBACK_PROGRESS_INFO_STRUCT));

    pProgInfo->r.duration = pDispatch->durationOfTrack;
    pProgInfo->r.state = sxm_retrofit_get_playback_state_from_service_state(pDispatch->serviceState);
    pProgInfo->r.timeb = pDispatch->timeBefore;
    pProgInfo->r.timer = pDispatch->timeRemaining;
    pProgInfo->r.tracks = pDispatch->tracksRemaining;
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts current IR Progress Information metadata information.
 * 
 * \param[out] pProgInfo  pointer to metadata information structure which will
 *                        get populated
 * 
 * \retval SXM_E_OK     Information provided
 * \retval SXM_E_FAULT  Invalid pointer passed to function
 * \retval SXM_E_NOENT  Valid data not available
 * \retval SXM_E_STATE  Extraction not appropriate for the current internal state
 *                      or Service not running
 * 
 ********************************************************************************/
INT32 sxm_ir_extract_cur_playback_progress_info(IR_CUR_PLAYBACK_PROGRESS_INFO_STRUCT *pProgInfo) {
    INT32 rc = SXM_E_OK;

    do {
        SERVICE_LOCK_SHARED();
        if (!IS_SERVICE_RUNNING_OK()) {
            rc = SXM_E_STATE;
            SERVICE_UNLOCK();
            break;
        }
        SERVICE_UNLOCK();

        if (pProgInfo == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        if (!IS_IR_IN_IR_STATE()) {
            rc = SXM_E_STATE;
            break;
        }
        
        /* updating progress info is not atomic, so don't try to read if it is being updated */
        DATA_LOCK();
        sxm_audio_update_playback_progress_info(pProgInfo, (const SXMModuleNowPlayingDispatch *)&service.lastNowPlayingDispatch);
        DATA_UNLOCK();
    } while (FALSE);
    return rc;
}



/*******************************************************************************//**
 *
 * \brief Extracts count of navigable entries for the IR buffer.
 * 
 * \retval numEntries   Number of valid Tracks stored in IR buffer, 0 if no valid tracks
 * 
 ********************************************************************************/
UINT16 sxm_ir_get_list_entry_count(void) {
    UINT16 numEntries = 0;
    INT32 rc;
    SXMModuleSequentialContentDispatch dispatch;

    do {
        SERVICE_LOCK_SHARED();
        if (!IS_SERVICE_RUNNING_OK()) {
            rc = SXM_E_STATE;
            SERVICE_UNLOCK();
            break;
        }
        SERVICE_UNLOCK();
        rc = sxm_sxi8_sequential_content_dispatch_extract(&dispatch);
        if (rc == SXM_E_OK) {
            sxm_wbmd_cut_count_for_list_extract(dispatch.sid, &numEntries);
        }
    } while (FALSE);
    return numEntries;
}

/*******************************************************************************//**
 *
 * \brief Extracts a list of navigable entries in the IR buffer from oldest to newest.
 * 
 * \param[out] pEntry     Pointer to user defined memory where the list is stored
 * \param[in] maxCount    Maximum number of entries allowed
 * \param[out] actCount   Actual number of entries found
 *
 * \retval SXM_E_OK     Information provided
 * \retval SXM_E_INVAL  Undefined user-provided pointer
 * \retval SXM_E_NOENT  Valid data not available
 * \retval SXM_E_ERROR  No valid SID could be found
 * \retval  SXM_E_RESOURCE  The user count is too small to hold all entries.
 * 
 ********************************************************************************/
INT32 sxm_ir_extract_ir_list(IR_STORED_TRACK_INFO_STRUCT *pEntry, UINT16 maxCount, UINT16 *actCount) {
    INT32 rc = SXM_E_OK;
    UINT32 cutMref = 0;
    UINT32 pgmMref = 0;
    UINT32 segMref = 0;
    UINT16 sid;
    UINT16 i;
    SXMModuleSequentialContentDispatch dispatch;
    UINT16 channelWBMD;
    SXM_WBMD_CUT cutData;

    SERVICE_LOCK_SHARED();
    do {
        if (!IS_SERVICE_RUNNING_OK()) {
            rc = SXM_E_STATE;
            break;
        }
        if ((pEntry == NULL) || (actCount == NULL) || (maxCount == 0)) {
            rc = SXM_E_INVAL;
            break;
        }
        rc = sxm_wbmd_extract_now_playing_sid_internal(&sid);
        if (rc != SXM_E_OK) {
            rc = SXM_E_ERROR;
            break;
        }

        DATA_LOCK();
        dispatch = service.irLastContent;
        DATA_UNLOCK();

        *actCount = 0;
        for (i = 0; ((i < dispatch.numCuts) && (*actCount < maxCount)) ; i++) {
            memset(&pEntry[*actCount], 0, sizeof(IR_STORED_TRACK_INFO_STRUCT));
            /* for each entry extract data needed to fill return struct */
            rc = sxm_wbmd_ch_entry_extract_channel_value(dispatch.sid, &channelWBMD);
            if (rc == SXM_E_OK) {
                pEntry[*actCount].chNum = channelWBMD;

                cutMref = BUILD_MREF(dispatch.sid, SXM_CUT_MREF_TYPE, dispatch.cutInfo[i]);
                rc = sxm_wbmd_cut_extract(cutMref, &cutData);
                if (rc == SXM_E_OK) {

                    if (cutData.nav != 0) {

                        pEntry[*actCount].wbmdCutInfo = cutData;

                        sxm_wbmd_get_assoc_info_by_mref(cutMref, &pgmMref, &segMref);
                        if (pgmMref != 0) {
                            sxm_wbmd_pg_for_mref_extract(pgmMref, &pEntry[*actCount].wbmdProgInfo);
                        } else {
                            memset(&pEntry[*actCount].wbmdProgInfo, 0, sizeof(SXM_WBMD_PROGRAM));
                        }
                        if (segMref != 0) {
                            sxm_wbmd_seg_for_mref_extract(segMref, &pEntry[*actCount].wbmdSegInfo);
                        } else {
                            memset(&pEntry[*actCount].wbmdSegInfo, 0, sizeof(SXM_WBMD_SEGMENT));
                        }

                        if (sxm_retrofit_extract_track_id_status_for_mref(pEntry[*actCount].wbmdCutInfo.mRef, &pEntry[*actCount].ris) != SXM_E_OK) {
                            memset(&pEntry[*actCount].ris, 0, sizeof(pEntry[*actCount].ris));
                        }
                        if (sxm_retrofit_extract_pad_for_mref(pEntry[*actCount].wbmdCutInfo.mRef, &pEntry[*actCount].rp) != SXM_E_OK) {
                            memset(&pEntry[*actCount].rp, 0, sizeof(pEntry[*actCount].rp));
                        }
                        /* in SXi8 system duration is not known*/
                        memset(&pEntry[*actCount].rd, 0, sizeof(SXMTrackDur));
                        (*actCount)++;
                    }
                }
            }
        }

        if (*actCount == 0) {
            rc = SXM_E_NOENT;
            break;
        }
    } while (FALSE);
    SERVICE_UNLOCK();

   return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts legacy format channel data for the IR channel.
 * 
 * \param[out] pChannel     Pointer to user defined memory where the channel is stored
 *
 * \retval SXM_E_OK     Information provided
 * \retval SXM_E_INVAL  Undefined user-provided pointer
 * \retval SXM_E_NOENT  Valid data not available
 * \retval SXM_E_STATE  Service not started
 * 
 ********************************************************************************/
INT32 sxm_ir_extract_ir_channel(SXMChannel *pChannel) {
    INT32 rc = SXM_E_OK;
    UINT16 sid;

    do {
        SERVICE_LOCK_SHARED();
        if (!IS_SERVICE_RUNNING_OK()) {
            rc = SXM_E_STATE;
            SERVICE_UNLOCK();
            break;
        }
        SERVICE_UNLOCK();

        if (pChannel == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        /* current channel is the IR channel */
        rc = sxm_wbmd_extract_now_playing_sid_internal(&sid);
        if (rc != SXM_E_OK) {
            rc = SXM_E_NOENT;
            break;
        }
        rc = sxm_retrofit_extract_ch_for_sid(sid, pChannel);
    } while (FALSE);
    return rc;
}


/*******************************************************************************//**
 *
 * \brief Extracts current ir playback metadata information
 * 
 * The routine provides metadata information of what is currently playing from
 * IR buffer.
 *
 * \param[out] pMetaInfo  pointer to metadata information structure which will
 *                        get populated
 * 
 * \retval SXM_E_OK     Metadata info provided
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_NOENT  Data Not available
 * \retval SXM_E_FAULT  Bad function parameter
 * 
 ********************************************************************************/
INT32 sxm_ir_extract_cur_playback_meta_info(IR_CUR_PLAYBACK_META_INFO_STRUCT * pMetaInfo) {
    int rc = SXM_E_OK;
    VALID_BIT_POSITION_STRUCT validBitInfo;
    UINT32 assocPGmRef = 0;
    UINT32 assocSGmRef = 0;
    UINT32 wbmdCutMref;
    SXMModuleNowPlayingDispatch lastNowPlayingDispatch;

    /* make sure valid pointer */
    if (pMetaInfo != NULL) {
        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() && IS_IR_IN_IR_STATE()) {
            

            get_last_now_playing_dispatch(&lastNowPlayingDispatch);

            /* build wbmd mref from BIC mref reported by module */
            wbmdCutMref = BUILD_MREF(lastNowPlayingDispatch.sid, SXM_CUT_MREF_TYPE, lastNowPlayingDispatch.cutMref);

            if (((rc = sxm_retrofit_extract_track_id_status_for_mref(wbmdCutMref, &pMetaInfo->is)) == SXM_E_OK) &&
                ((rc = sxm_retrofit_extract_pad_for_mref(wbmdCutMref, &pMetaInfo->p)) == SXM_E_OK) &&
                ((rc = sxm_retrofit_extract_ch_for_mref(wbmdCutMref, &pMetaInfo->c)) == SXM_E_OK)) {
            
                validBitInfo.pixBit = IR_PIX;
                validBitInfo.logoBit = IR_LOGO;
                validBitInfo.backgroundBit = IR_BACKGROUND;

                /* get image and program data */
                sxm_audio_util_extract_image_and_program_data(pMetaInfo->c.id,
                    pMetaInfo->p.pid,
#if SXM_USE_PIX 
                    pMetaInfo->pPix,
#else 
                    NULL,
#endif
                    pMetaInfo->pBackground,
                    pMetaInfo->pLogo,
                    &pMetaInfo->valid,
                    &validBitInfo);
                                          
                                            
                /* get program/segment associations if needed */
                if (pMetaInfo->pWbmdSegInfo || pMetaInfo->pWbmdProgInfo) {
                    sxm_wbmd_get_assoc_info_by_mref(wbmdCutMref, &assocPGmRef, &assocSGmRef);
                }

                if (pMetaInfo->pWbmdCutInfo) {
                    sxm_wbmd_cut_extract(wbmdCutMref, pMetaInfo->pWbmdCutInfo);
                }
                if (pMetaInfo->pWbmdSegInfo) {
                    sxm_wbmd_seg_for_mref_extract(assocSGmRef, pMetaInfo->pWbmdSegInfo);
                }
                if (pMetaInfo->pWbmdProgInfo) {
                    sxm_wbmd_pg_for_mref_extract(assocPGmRef, pMetaInfo->pWbmdProgInfo);
                }
            } 
        } else {
            rc = SXM_E_STATE;
        }
        SERVICE_UNLOCK();
    } else {
        rc = SXM_E_FAULT;
    }

    return rc;
}


/*******************************************************************************
 *
 * This function informs application that IR service has something to report.
 *
 * \param[in] status    Callback status information to pass to application.
 *
 ********************************************************************************/
static void sxm_ir_req_app_callback(uint status) {
    BOOL appCallbackEnabled;
    DATA_LOCK();
    appCallbackEnabled = service.appCallbackEnabled;
    DATA_UNLOCK();

    /* if callbacks enabled pass on to callback service */
    if (appCallbackEnabled) {
        sxm_callback_req(service.appCallback, SXM_AUDIO_CALLBACK_INSTANT_REPLAY, status);
    }
}

/*******************************************************************************//**
 *
 * \brief Requests IR operation to be performed
 * 
 * The routine provides ability for application to control IR playback
 * functionality through a set of operation requests.
 *
 * \param[in] reqType     type of operation to be performed
 * \param[in] timeOffset  offset in time when applicable for operation
 *                        requested (otherwise ignored)
 * \param[in] mref        track mref when applicable for operation
 *                        requested (otherwise ignored)
 * 
 * \retval IR_REQ_SUCCESS                           %Request was accepted by IR service
 * \retval IR_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM  %Request contains invalid 
 *                                                  or out of range parameter
 * \retval IR_REQ_FAIL_SERVICE_NOT_RUNNING_OK       %Request rejected by IR service
 *                                                  due to service not running ok
 * \retval IR_REQ_FAIL_PROBLEM_QUEUEING_REQUEST     %Request rejected by IR service
 *                                                  due internal service problem
 *                                                  queueing the request
 * \retval IR_REQ_FAIL_CUR_CH_INVALID_FOR_REQ       %Request rejected by IR service
 *                                                  due to tuned channel not supporting
 *                                                  IR functionality
 * \retval IR_REQ_FAIL_NOT_SUPPORTED                Invalid request
 *
 ********************************************************************************/

IR_REQ_STATUS sxm_ir_issue_op_req_wbmd(IR_REQ_TYPE reqType, INT16 timeOffset, UINT32 mref) {
    IR_REQ_STATUS reqStatus;
    UINT16 sid;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if ((sxm_audio_extract_sid(&sid) == SXM_E_OK) && (sid != 0)) {
            switch (reqType) {
            case IR_LIVE:
                reqStatus = sxm_ir_process_live_req();
                break;
            case IR_PLAY:
                reqStatus = sxm_ir_process_play_req();
                break;
            case IR_PAUSE:
                reqStatus = sxm_ir_process_pause_req();
                break;
            case IR_NEXT:
                reqStatus = sxm_ir_process_next_req();
                break;
            case IR_PREV:
                reqStatus = sxm_ir_process_prev_req();
                break;
            case IR_JUMP_TO_START:
                reqStatus = sxm_ir_process_jump_to_start_req();
                break;
            case IR_JUMP_TO_TIME_OFFSET:
                reqStatus = sxm_ir_process_jump_to_time_offset_req(timeOffset);
                break;
            case IR_JUMP_NEXT_RESUME:
                reqStatus = sxm_ir_process_jump_next_resume_req();
                break;
            case IR_JUMP_PREV_RESUME:
                reqStatus = sxm_ir_process_jump_prev_resume_req();
                break;
            case IR_JUMP_TO_START_RESUME:
                reqStatus = sxm_ir_process_jump_to_start_resume_req();
                break;
            case IR_JUMP_TO_TIME_OFFSET_RESUME:
                reqStatus = sxm_ir_process_jump_to_time_offset_resume_req(timeOffset);
                break;
            case IR_JUMP_TO_MREF_RESUME:
                reqStatus = sxm_ir_process_jump_to_mref_resume_req(mref);
                break;
            default:
                reqStatus = IR_REQ_FAIL_NOT_SUPPORTED;
                break;
            }
        }
        else {
            reqStatus = IR_REQ_FAIL_CUR_CH_INVALID_FOR_REQ;
        }
    }
    else {
        reqStatus = IR_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return reqStatus;
}

/*******************************************************************************
 *
 * This function handles the return to live audio request.
 *
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_live_req(void) {
    return IR_SEND_RET(IR_OP_LIVE);
}

/*******************************************************************************
 *
 * This function handles play audio request.
 *
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_play_req(void) {
    return IR_SEND_RET(IR_OP_PLAY);
}

/*******************************************************************************
 *
 * This function handles the pause audio request.
 *
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_pause_req(void) {
    return IR_SEND_RET(IR_OP_PAUSE);
}

/*******************************************************************************
 *
 * This function handles the go to next track and pause request.
 *
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_next_req(void) {
    return IR_SEND_RET(IR_OP_NEXT);
}

/*******************************************************************************
 *
 * This function handles the go to previous track and pause request.
 *
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_prev_req(void) {
    return IR_SEND_RET(IR_OP_PREV);
}

/*******************************************************************************
 *
 * This function handles the jump to start of replay buffer and pause request.
 *
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_to_start_req(void) {
    return IR_SEND_RET(IR_OP_JUMP_TO_START);
}

/*******************************************************************************
 *
 * This function handles the jump to time offset (in seconds) and pause request.
 *
 * \param[in] timeOffset    Time offset in seconds to jump to from current location.
 *
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_to_time_offset_req(INT16 timeOffset) {
    return IR_SEND_RET(IR_OP_JUMP_TO_TIME_OFFSET, timeOffset);
}

/*******************************************************************************
 *
 * This function handles the jump to next track and resume play request.
 *
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_next_resume_req(void) {
    return IR_SEND_RET(IR_OP_JUMP_NEXT_RESUME);
}

/*******************************************************************************
 *
 * This function handles the jump to previous track and resume play request.
 *
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_prev_resume_req(void) {
    return IR_SEND_RET(IR_OP_JUMP_PREV_RESUME);
}

/*******************************************************************************
 *
 * This function handles the jump to start of buffer and resume play request.
 *
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_to_start_resume_req(void) {
    return IR_SEND_RET(IR_OP_JUMP_TO_START_RESUME);
}

/*******************************************************************************
 *
 * This function handles jump to time offset resume request.
 *
 * \param[in] timeOffset    Time offset in seconds to jump to from current location.
 *
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_to_time_offset_resume_req(INT16 timeOffset) {
    return IR_SEND_RET(IR_OP_JUMP_TO_TIME_OFFSET_RESUME, timeOffset);
}

/*******************************************************************************
 *
 * This function handles the jump to mref and resume play request.
 *
 * \param[in] mref    Mref of track in the buffer to go to and play.
 *
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_to_mref_resume_req(UINT32 mref) {
    return IR_SEND_RET(IR_OP_JUMP_TO_MREF_RESUME, mref);
}

/*******************************************************************************
 *
 * This function executes the jump to live audio command.
 *
 * First check the current audio mode. If the system is in IR Active mode then
 * this command is valid, so call the request function to execute the command.
 *
 * \note        Jump to live is simulated by performing a jump to time offset with the 
 *              offset set to a very high positive number to insure a jump is past the
 *              end of the buffer, causing a jump to live.
 *
 ********************************************************************************/
static void sxm_ir_process_live_req_int(void) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        /* go to Live, perform a Jump To Time Offset with a sufficiently high time value
           to force module to Live, then send Play command to resume audio play */
        sxm_ir_process_control_req_resume_int(IR_LIVE_SUCCESS, 
                                              IR_LIVE_FAIL, 
                                              SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET, 
                                              SXM_IR_BUFFER_LIVE);
    }
    else {
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * This function executes the play command.
 *
 * First check the current audio mode. If the system is in IR Active mode then
 * this command is valid, so call the request function to execute the command.
 *
 ********************************************************************************/
static void sxm_ir_process_play_req_int(void) {
    /* make sure request is valid for mode the module is in */
    if (IS_IR_IN_IR_STATE()) {
        sxm_ir_process_control_req_int(IR_PLAY_SUCCESS, IR_PLAY_FAIL, SXI8_PLAYBACK_CONTROL_PLAY, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * This function executes the pause command.
 *
 * First check the current audio mode. If the system is in IR Active mode then
 * this command is valid, so call the request function to execute the command.
 *
 ********************************************************************************/
static void sxm_ir_process_pause_req_int(void) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_control_req_int(IR_PAUSE_SUCCESS, IR_PAUSE_FAIL, SXI8_PLAYBACK_CONTROL_PAUSE, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * This function executes the go to next track and pause command.
 *
 * First check the current audio mode. If the system is in IR Active mode then
 * this command is valid, so call the request function to execute the command.
 *
 ********************************************************************************/
static void sxm_ir_process_next_req_int(void) {
    /* make sure request is valid for mode the module is in */
    if (IS_IR_IN_IR_STATE()) {
        sxm_ir_process_control_req_int(IR_NEXT_SUCCESS, IR_NEXT_FAIL, SXI8_PLAYBACK_CONTROL_JUMP_TO_NEXT_TRACK, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * This function executes the jump to previous track and pause command.
 *
 * First make sure the IR service is running. If so call the request function 
 * to execute the command.
 *
 ********************************************************************************/
static void sxm_ir_process_prev_req_int(void) {

    /* make sure IR service is started */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_control_req_int(IR_PREV_SUCCESS, IR_PREV_FAIL, SXI8_PLAYBACK_CONTROL_JUMP_TO_PREV_TRACK, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * This function executes the jump to start of the buffer and pause command.
 *
 * First make sure the IR service is running. If so call the request function to 
 * execute the command.
 *
 * \note        Jump to start is simulated by performing a jump to time offset with the 
 *              offset set to a very high negative number to insure a jump to the start 
 *              of the buffer.
 *
********************************************************************************/
static void sxm_ir_process_jump_to_start_req_int(void) {

    /* make sure IR service is running */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_control_req_int(IR_JUMP_TO_START_SUCCESS, 
                                       IR_JUMP_TO_START_FAIL, 
                                       SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET, 
                                       SXM_IR_BUFFER_START);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * This function executes the jump to time offset and pause command.
 *
 * First check the current audio mode. If the system is in IR Active mode or Live
 * mode and the time offset is less than 0 (cannot go forward in Live mode) then
 * this command is valid, so call the request function to execute the command.
 *
 * \param[in] timeOffset        Time offset in seconds to jump to from current location.
 *
 ********************************************************************************/
static void sxm_ir_process_jump_to_time_offset_req_int(INT16 timeOffset) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_IN_IR_STATE() || (IS_IR_IN_LIVE_STATE() && (timeOffset < 0))) {
        sxm_ir_process_control_req_int(IR_JUMP_TO_TIME_OFFSET_SUCCESS, 
                                       IR_JUMP_TO_TIME_OFFSET_FAIL, 
                                       SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET, 
                                       timeOffset);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * This function executes the jump to the next track and resume play command.
 *
 * First check the current audio mode. If the system is in IR Active mode then
 * this command is valid, so call the request function to execute the command.
 *
 ********************************************************************************/
static void sxm_ir_process_jump_next_resume_req_int(void) {
    /* make sure request is valid for mode the module is in */
    if (IS_IR_IN_IR_STATE()) {
        sxm_ir_process_control_req_resume_int(IR_JUMP_NEXT_RESUME_SUCCESS, 
                                              IR_JUMP_NEXT_RESUME_FAIL, 
                                              SXI8_PLAYBACK_CONTROL_JUMP_TO_NEXT_TRACK, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * This function executes the jump to the previous track and resume play command.
 *
 * First make sure the IR service is running. If so then call the request function to 
 * execute the command.
 *
 ********************************************************************************/
static void sxm_ir_process_jump_prev_resume_req_int(void) {

    /* make sure IR service is started */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_control_req_resume_int(IR_JUMP_PREV_RESUME_SUCCESS, 
                                              IR_JUMP_PREV_RESUME_FAIL, 
                                              SXI8_PLAYBACK_CONTROL_JUMP_TO_PREV_TRACK, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * This function executes the jump to the start of the buffer and resume play command.
 *
 ********************************************************************************/
static void sxm_ir_process_jump_to_start_resume_req_int(void) {

    sxm_ir_process_control_req_resume_int(IR_JUMP_TO_START_RESUME_SUCCESS, 
                                          IR_JUMP_TO_START_RESUME_FAIL,
                                          SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET, 
                                          SXM_IR_BUFFER_START);
}

/*******************************************************************************
 *
 * This function executes the jump to the time offset from the play point and resume play command.
 *
 * First check the current audio mode. If the system is in IR Active mode or Live
 * mode and the time offset is less than 0 (cannot go forward in Live mode) then
 * this command is valid, so call the request function to execute the command.
 *
 * \param[in] timeOffset        Time offset in seconds to jump to from current location.
 *
 ********************************************************************************/
static void sxm_ir_process_jump_to_time_offset_resume_req_int(INT16 timeOffset) {

    /* make sure request is valid for mode the module is in */
   if (IS_IR_IN_IR_STATE() || (IS_IR_IN_LIVE_STATE() && (timeOffset < 0))) {
        sxm_ir_process_control_req_resume_int(IR_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS, 
                                              IR_JUMP_TO_TIME_OFFSET_RESUME_FAIL,
                                              SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET, 
                                              timeOffset);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * This function executes the jump to the selected Mref and resume play command.
 *
 * First check the current audio mode. If the system is in IR Active mode then
 * this command is valid, so call the request function to execute the command.
 *
 * \param[in] mref              Mref of track in the buffer to go to and play.
 *
 ********************************************************************************/
static void sxm_ir_process_jump_to_mref_resume_req_int(UINT32 mref) {
    UINT16 sid = SXM_GET_MREF_WSID(mref);
    UINT32 cutMref;
    INT32 rc;
    SXMModulePlaybackControlErrorResponse error;

    do {
        /* make sure request is valid for mode the module is in */
        if (!IS_IR_ACTIVE()) {
           /* issue application callback with fail status */
            NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
            break;
        }
        /* jump to Mref is processed in a unique manner. First Pause then send
           Audio Select Dispatch. This will resume audio at the selected MRef */
        rc = sxm_sxi8_playback_control_dispatch(SXI8_PLAYBACK_CONTROL_PAUSE, 0);
        /* check for message failure */
        if (rc == SXM_E_TIMEOUT) {
            NOTIFY(IR_OPERATION_FAIL, IR_FAIL_SXI_TIMEOUT);
            break;
        }
        /* if the error is because we are already paused then continue */
        if (rc != SXM_E_OK) {
            sxm_sxi8_playback_control_error_response_extract(&error);
            if (error.errorCode != AUDIO_PLAYBACK_IS_PAUSE) {
                /* issue application callback with fail status */
                NOTIFY(IR_OPERATION_FAIL, IR_JUMP_TO_MREF_RESUME_FAIL);
                break;
            }
        }
        /* check to see if the desired MRef is in the cache, if so then use the Cut Mref 
           returned to navigate, this is because the Cut MRef is the only MRef type stored 
           by the module */
        if (!sxm_wbmd_protocol_extract_ir_mref(sid, mref, &cutMref)) {
            NOTIFY(IR_OPERATION_FAIL, IR_JUMP_TO_MREF_RESUME_FAIL);
            break;
        }

        /* go to start of selected MRef and play, provide Sequence portion of Mref to Module as that is all
           it requires */
        rc = sxm_sxi8_audio_select_dispatch(SXI8_BEGIN_SEQUENTIAL_PLAYBACK, sid, 
                                            sxm_hap_get_audio_dispatch_extcmd(), 0, 0, 0, 0, PUT_SEQ(mref), 0);
        if (rc != SXM_E_OK) {
            NOTIFY(IR_OPERATION_FAIL, IR_JUMP_TO_MREF_RESUME_FAIL);
            break;
        }
        /* if all went well then notify success */
        sxm_ir_set_up_delayed_callback(IR_OPERATION_SUCCESS, IR_JUMP_TO_MREF_RESUME_SUCCESS, IR_DETAIL_NONE);

    } while (FALSE);
}

/*******************************************************************************
 *
 * This function handles various Playback Dispatch requests.
 *
 * The Playback Dispatch is sent to the module with the desired command. If 
 * the Dispatch was successful then the application is notified of the success.
 * If the Dispatch failed for some reason then the application is notified of the
 * failure. If a timeout occured while sending the Dispatch then the application 
 * is notified of the timeout.
 * 
 * \param[in] successDetail     Value to send to application if command succeeded
 * \param[in] failDetail        Value to send to application if command failed
 * \param[in] controlCmd        sxi command to perform 
 * \param[in] timeOffset        Time offset in seconds if needed by the command
 *
 * \retval SXM_E_OK             dispatch completed with success
 * \retval SXM_E_TIMEOUT        no response from module
 * \retval SXM_E_ERROR          dispatch failed
 *
 ********************************************************************************/
static INT32 sxm_ir_process_control_req_int(IR_CALLBACK_DETAIL successDetail, 
                                           IR_CALLBACK_DETAIL failDetail, 
                                           int controlCmd, 
                                           INT16 timeOffset) {
    INT32 rc;
    SXMModulePlaybackControlErrorResponse error;

    rc = sxm_sxi8_playback_control_dispatch((UINT8)controlCmd, timeOffset);

    if (rc == SXM_E_OK) {
        /* no now playing dispatches sent by module when ir is paused */
        if (controlCmd == SXI8_PLAYBACK_CONTROL_PAUSE) {
            NOTIFY(IR_OPERATION_SUCCESS, successDetail);
        } else {
            sxm_ir_set_up_delayed_callback(IR_OPERATION_SUCCESS, successDetail, failDetail);
        }
    }
    /* problem performing selection (assume sxi msg did not make it) */
    else if (rc == SXM_E_TIMEOUT) {
        NOTIFY(IR_OPERATION_FAIL, IR_FAIL_SXI_TIMEOUT);
    }
    /* error operation failed */
    else {
        /* playback control failed, return appropriate error */
        sxm_sxi8_playback_control_error_response_extract(&error);
        switch (error.errorCode) {
            /* failure due to ignored command then there is no problem */
        case AUDIO_PLAYBACK_IS_PAUSE:
        case AUDIO_PLAYBACK_IN_PROGRESS:
        case AUDIO_ALREADY_PLAYED_FROM_START:
        case AUDIO_ALREADY_PLAYED_FROM_LIVE:
        case JUMP_TO_TIME_OFFSET_0_IGNORED:
            /* no now playing dispatches sent by module when ir is paused */
            if (controlCmd == SXI8_PLAYBACK_CONTROL_PAUSE) {
                NOTIFY(IR_OPERATION_SUCCESS, successDetail);
            } else {
                sxm_ir_set_up_delayed_callback(IR_OPERATION_SUCCESS, successDetail, failDetail);
            }
            break;
            /* failure due to bad command then report error */
        case CTRL_OUT_OF_RANGE:
        case CTRL_INVALID_FOR_CUR_AUDIO_SERVICE:
        default:
            NOTIFY(IR_OPERATION_FAIL, failDetail);
            break;
        }
    }
    return rc;
}

/*******************************************************************************
 *
 * This function handles various Playback Dispatch requests with the resume play option.
 *
 * The Playback Dispatch is sent to the module with the desired command. If 
 * the Dispatch was successful then a Playback Control Dispatch to resume play is sent. 
 * If both of these operations are successful the application is notified of the success 
 * If either Dispatch failed for some reason then the application is notified of the
 * failure. If a timeout occured while sending either Dispatch then the application 
 * is notified of the timeout.
 * 
 * \param[in] successDetail     Value to send to application if command succeeded
 * \param[in] failDetail        Value to send to application if command failed
 * \param[in] controlCmd        sxi command to perform 
 * \param[in] timeOffset        Time offset in seconds if needed by the command
 *
 ********************************************************************************/
static void sxm_ir_process_control_req_resume_int(IR_CALLBACK_DETAIL successDetail,
                                                  IR_CALLBACK_DETAIL failDetail,
                                                  int controlCmd,
                                                  INT16 timeOffset) {
    INT32 rc;
    SXMModulePlaybackControlErrorResponse error;
    BOOL doResumeProcessing = FALSE;

    rc = sxm_sxi8_playback_control_dispatch((UINT8)controlCmd, timeOffset);

    switch (rc) {
        case SXM_E_OK:
            /* first part of command a success, now start play */
            rc = sxm_sxi8_playback_control_dispatch(SXI8_PLAYBACK_CONTROL_PLAY, 0);
            doResumeProcessing = TRUE;
            break;
        case SXM_E_TIMEOUT:
            NOTIFY(IR_OPERATION_FAIL, IR_FAIL_SXI_TIMEOUT);
            break;
        case SXM_E_ERROR:
            /* playback control failed, return appropriate error */
            sxm_sxi8_playback_control_error_response_extract(&error);
            switch (error.errorCode) {
                /* failure due to ignored command then there is no problem */
                case AUDIO_PLAYBACK_IS_PAUSE:
                case AUDIO_PLAYBACK_IN_PROGRESS:
                case AUDIO_ALREADY_PLAYED_FROM_START:
                case AUDIO_ALREADY_PLAYED_FROM_LIVE:
                case JUMP_TO_TIME_OFFSET_0_IGNORED:
                    /* first part of command a success, now start play */
                    rc = sxm_sxi8_playback_control_dispatch(SXI8_PLAYBACK_CONTROL_PLAY, 0);
                    doResumeProcessing = TRUE;
                    break;
                    /* failure due to bad command then report error */
                case CTRL_OUT_OF_RANGE:
                case CTRL_INVALID_FOR_CUR_AUDIO_SERVICE:
                default:
                    NOTIFY(IR_OPERATION_FAIL, failDetail);
                    break;
            }
            break;
        default:
            NOTIFY(IR_OPERATION_FAIL, failDetail);
            break;
    }
    /* first command was good need to resume playback */
    if (doResumeProcessing) {
        switch (rc) {
            case SXM_E_OK:
                /* resume success */
                sxm_ir_set_up_delayed_callback(IR_OPERATION_SUCCESS, successDetail, IR_DETAIL_NONE);
                break;
            case SXM_E_TIMEOUT:
                NOTIFY(IR_OPERATION_FAIL, IR_FAIL_SXI_TIMEOUT);
                break;
            case SXM_E_ERROR:
                /* resume failed, return appropriate error */
                sxm_sxi8_playback_control_error_response_extract(&error);
                switch (error.errorCode) {
                    /* failure due to ignored command then there is no problem */
                    case AUDIO_PLAYBACK_IS_PAUSE:
                    case AUDIO_PLAYBACK_IN_PROGRESS:
                    case AUDIO_ALREADY_PLAYED_FROM_START:
                    case AUDIO_ALREADY_PLAYED_FROM_LIVE:
                    case JUMP_TO_TIME_OFFSET_0_IGNORED:
                        sxm_ir_set_up_delayed_callback(IR_OPERATION_SUCCESS, successDetail, IR_DETAIL_NONE);
                        break;
                        /* failure due to bad command then report error */
                    case CTRL_OUT_OF_RANGE:
                    case CTRL_INVALID_FOR_CUR_AUDIO_SERVICE:
                    default:
                        NOTIFY(IR_OPERATION_FAIL, failDetail);
                        break;
                }
                break;
            default:
                NOTIFY(IR_OPERATION_FAIL, failDetail);
                break;
        }
    }
}

/*******************************************************************************
 *
 * Search the selected list for the given item.
 *
 * \param[in] list  Pointer to the list of Cut MRefs to search.
 * \param[in] item  Pointer to the Cut MRef to search the list for.
 *
 * \retval TRUE    Item found.
 * \retval FALSE   Item not found.
 *
 ********************************************************************************/
static BOOL sxm_ir_search_content(const SXMModuleSequentialContentDispatch *list, const UINT16 *item) {
    BOOL rc = FALSE;
    UINT8 count;

    for (count = 0; count < list->numCuts; count++) {
        if (list->cutInfo[count] == *item) {
            rc = TRUE;
            break;
        }
    }
    return rc;
}

/*******************************************************************************
 *
 * Save the Sequential Content Dispatch data in the selected list entry.
 *
 * \param[in] entry     Location in list of saved Dispatches to save current Dispatch.
 * \param[in] pDispatch Pointer to the data to save.
 *
 ********************************************************************************/
static void sxm_ir_save_content(const SXMModuleSequentialContentDispatch *pDispatch) {
    DATA_LOCK();
    /* if there is some valid data then save it */
    if (pDispatch->numCuts > 0) {
        service.irLastContent = *pDispatch;
    }
    /* if the list size is 0 then flush data */
    else {
        FLUSH_IR_LIST_AND_NOTIFY();
    }
    DATA_UNLOCK();
}

/*******************************************************************************
 *
 * Check the Sequetial Content Dispatch.
 *
 * When a new Dispatch is received for the current tuned SID then compare it
 * to the previous Dispatch for the SID. If there are any additions or 
 * subtractions then generate a callback to notify the user. Save the new
 * Dispatch when done.
 *
 * \param[in] pDispatch  Pointer to the Sequential Content Dispatch.
 *
 ********************************************************************************/
void sxm_ir_process_seq_content_dispatch(const SXMModuleSequentialContentDispatch *pDispatch) {
    UINT16 sid;
    UINT8 count;
    UINT8 newCount = 0;
    UINT8 delCount = 0;
    BOOL bFound;


    /* if this is the current tuned channel then we have to report additions and subtractions from the list */
    if (sxm_wbmd_extract_now_playing_sid_internal(&sid) == SXM_E_OK) {
        if (sid == pDispatch->sid) {
            /* step 1: compare new list to previous to find added items */
            for (count = 0; count < pDispatch->numCuts; count++) {
                if (ISBITSET(pDispatch->cutInfo[count], MREF_VALID_BIT)) {
                    bFound = sxm_ir_search_content(&service.irLastContent, &pDispatch->cutInfo[count]);
                    /* item not in list, must be new, report this to WBMD service */
                    if (bFound == FALSE) {
                        newCount++;
                    }
                }
            }
            /* step 2: compare previous list to new to find deleted items */
            for (count = 0; count < service.irLastContent.numCuts; count++) {
                if (ISBITSET(service.irLastContent.cutInfo[count], MREF_VALID_BIT)) {
                    bFound = sxm_ir_search_content(pDispatch, &service.irLastContent.cutInfo[count]);
                    if (bFound == FALSE) {
                        delCount++;
                    }
                }
            }
            /* update service info to new ir list */
            sxm_ir_save_content(pDispatch);

            /* if any new items were found then notify app, include total number of entries to comply with Gen7 code */
            if (newCount > 0) {
                NOTIFY(IR_LIST_NEW_ENTRY_ADDED, pDispatch->numCuts);
            }

            /* if any old items were removed then notify app */
            if (delCount > 0) {
                NOTIFY(IR_LIST_ONE_OR_MORE_OLD_ENTRY_REMOVED, delCount);
            }
        }
    }
}

/*******************************************************************************
*
* This function sends a request for a Playback Control message to the IR thread.
*
* \param[in] msgType       message type
* \param[in] msgData       pointer to message data
* \param[in] msgSize       message data size in bytes
*
* \retval TRUE              Message sent.
* \retval FALSE             Message failed to send.
*
********************************************************************************/
static BOOL sxm_ir_send_message(IR_MSG_TYPE msgType, const void *msgData, uint msgSize)
{
    return sxm_hla_audio_send_any_message(HLA_IR_SPECIFIC, msgType, msgData, msgSize, FALSE);
}


#endif /* SXM_USE_GEN8 */



