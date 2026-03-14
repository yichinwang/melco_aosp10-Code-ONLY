/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_tm8.c
 * \author David Franklin
 * \date 9/14/2018
 *
 * Implementation file for tune mix service
 ******************************************************************************/
#include "sxm_build.h"

#if (SXM_USE_GEN8)

#include "sxm_sxi8.h"
#include "sxm_tm8_defs.h"
#include "sxm_tm8_incl.h"
#include <instantreplay8/sxm_ir8_incl.h>
#include <util/sxm_callback_incl.h>
#include <util/sxm_noname_internal.h>
#include <util/sxm_common_internal.h>
#include "sxm_audio8.h"
#include "wbmd/sxm_wbmd_cut_internal.h"
#include "util/sxm_audio_util_internal.h"
#include "util/sxm_retrofit.h"
#include <channelscan8/sxm_cs8_incl.h>
#include "audio8/sxm_audio8_advisory_incl.h"

#define MIN_MUSIC_CHAN_FOR_TM       (2)

 /* tune mix channel numbers */
typedef enum {
    TM_CH_1_ID = SXI_SP_MIN_TUNEMIXID,
    TM_CH_MIN_ID = TM_CH_1_ID,
    TM_CH_MAX_ID = TM_CH_1_ID,
} TM_CHANNEL_NUM;

/* TM service state operational state */
typedef enum {
    TM_NOT_IN_TUNE_MIX_MODE,            /**< inactive */
    TM_CH_TUNE_IN_PROGRESS,             /**< tuning to a tm channel, transitional state */
    TM_PLAY_MODE,                       /**< service active, in playing tuned tm channel content */
    TM_SUSPENDED_CH_UNAVAILABLE_MODE,   /**< formally active, but tm channel became un-available */
} TM_OP_STATE;

/* TM channel consists of number of SIDs in the TM channel,
   and list of SIDs for the TM channel */
typedef struct tmChanDefInfoStruct {
    INT32 sidCount;
    UINT16 sidList[TM_MAX_SID_COUNT_PER_TUNEMIX_CH];
} TM_CHAN_DEF_INFO_STRUCT;

/* Actual TM channel definition sent to module, this consists of all SIDs in the
   TM_CHAN_DEF_INFO_STRUCT that are valid for TM use */
typedef struct {
    BOOL chDefined;
    INT32 sidCount;
    UINT16 sidList[TM_MAX_SID_COUNT_PER_TUNEMIX_CH];
} TM_CHAN_STRUCT;

typedef struct {
    BOOL callbackNeeded;
    int curDebounceCount;
    TM_CALLBACK_TYPE type;
    TM_CALLBACK_DETAIL successDetail;
    TM_CALLBACK_DETAIL failureDetail;
} TM_OP_REQ_CALLBACK_INFO;

/* Tune Mix service structure */
typedef struct {
    /* operational state of tune mix service */
    TM_OP_STATE state;

    /* previous operational state of tune mix service */
    TM_OP_STATE prevState;

    /* tune mix channel information */
    SMART_FAV_LIST sfList;

    TM_CHAN_STRUCT tmChannel;

    UINT16 tmChannelStatus;
    SXMModuleTuneMixContentDispatch tmContent;

    /* keep track of Channel Table version, if it changes then TM will need to
       revalidate all TM channel definitions */
    UINT16 verChannelTable;

    /* Now playing dispatch data */
    SXMModuleNowPlayingDispatch lastNowPlayingDispatch;

    /* protection from multiple tread simultaneous access */
    SXMMutex_t dataMutex;

    /* controls if application callbacks are turned on */
    BOOL appCallbackEnabled;

    TM_OP_REQ_CALLBACK_INFO opReqCallbackInfo;

    /* notification callback registered by application */
    void(*appCallback)(int, int);

} TM_SERVICE_STRUCT;

/* private data */
/* tm service */
static TM_SERVICE_STRUCT service;

/* mechanism for stale state timeout */
static UINT8 nowPlayingDispatchCount = 0;

/* check if tm is currently handling request */
#define IS_TM_CUR_PROCESSING_REQ_STATE() (service.state == TM_CH_TUNE_IN_PROGRESS)

/* tm steady states */
#define IS_TM_IN_PLAY_ON() (service.state == TM_PLAY_MODE)

/* check if sf is active */
#define IS_TM_CURRENTLY_ON() \
    (IS_TM_IN_PLAY_ON() || (service.state == TM_CH_TUNE_IN_PROGRESS && service.prevState == TM_PLAY_MODE))

#define CHANGE_SERVICE_STATE(newState) ((service.prevState = service.state), (service.state = newState)); \
                                        nowPlayingDispatchCount = 0

/* Helper macros for sending messages to the service
   1. TM_SEND(msg, var) to send a service specific message with data from 'var'
   2. TM_SEND(msg) to send a service specific message with no data
*/
#define TM_SEND(...) sxm_tm_send_message( \
    HLA_MSG_ARG_TYPE(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_PTR(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_SIZE(__VA_ARGS__))

#define TM_SEND_RET(...) (EXPAND(TM_SEND(__VA_ARGS__)) ? TM_REQ_SUCCESS : TM_REQ_FAIL_PROBLEM_QUEUEING_REQUEST)

static BOOL sxm_tm_send_message(TM_MSG_TYPE msgType, const void *msgData, uint msgSize);

/* private functions */
static void sxm_tm_process_channel_define_req_int(const TM_CHAN_DEF_INFO_STRUCT *);
static void sxm_tm_process_channel_undefine_req_int(void);
static void sxm_tm_process_channel_select_req_int(void);

static void sxm_tm_req_app_callback(uint status);

/* operation requests */
static TM_REQ_STATUS sxm_tm_process_live_req(void);
static TM_REQ_STATUS sxm_tm_process_play_req(void);
static TM_REQ_STATUS sxm_tm_process_pause_req(void);
static TM_REQ_STATUS sxm_tm_process_next_req(void);
static TM_REQ_STATUS sxm_tm_process_prev_req(void);
static TM_REQ_STATUS sxm_tm_process_jump_to_start_req(void);
static TM_REQ_STATUS sxm_tm_process_jump_to_time_offset_req(INT16 timeOffset);
static TM_REQ_STATUS sxm_tm_process_jump_next_resume_req(void);
static TM_REQ_STATUS sxm_tm_process_jump_prev_resume_req(void);
static TM_REQ_STATUS sxm_tm_process_jump_to_start_resume_req(void);
static TM_REQ_STATUS sxm_tm_process_jump_to_time_offset_resume_req(INT16 timeOffset);

/* internal processing hla audio thread context */

static void sxm_tm_process_live_req_int(void);
static void sxm_tm_process_play_req_int(void);
static void sxm_tm_process_pause_req_int(void);
static void sxm_tm_process_next_req_int(void);
static void sxm_tm_process_prev_req_int(void);
static void sxm_tm_process_jump_to_start_req_int(void);
static void sxm_tm_process_jump_to_time_offset_req_int(INT16 timeOffset);
static void sxm_tm_process_jump_next_resume_req_int(void);
static void sxm_tm_process_jump_prev_resume_req_int(void);
static void sxm_tm_process_jump_to_start_resume_req_int(void);
static void sxm_tm_process_jump_to_time_offset_resume_req_int(INT16 timeOffset);
static void sxm_tm_process_generic_wbmd_req_int(TM_CALLBACK_DETAIL successDetail,
                                                TM_CALLBACK_DETAIL failureDetail,
                                                int controlCmd,
                                                INT16 timeOffset);
static void sxm_tm_process_generic_wbmd_req_resume_int(TM_CALLBACK_DETAIL successDetail,
                                                       TM_CALLBACK_DETAIL failureDetail,
                                                       int controlCmd,
                                                       INT16 timeOffset);

static TM_DEFINE_RESULT sxm_tm_is_subscribed_and_avail_ch(int sid, BOOL bUnr);
static void sxm_tm_process_channel_invalid_req_int(const TM_CHAN_DEF_INFO_STRUCT * pChanDefInfo);

/* Private macros */
#define DATA_LOCK() sxm_mutex_lock(&service.dataMutex)
#define DATA_UNLOCK() sxm_mutex_unlock(&service.dataMutex)

#define ARG_TYPE(...) EXPAND(GET_ARG_1(__VA_ARGS__))
#define ARG_DETAIL(...) EXPAND(GET_ARG_2(__VA_ARGS__,TM_DETAIL_NONE))
#define ARG_SID(...) EXPAND(GET_ARG_3(__VA_ARGS__,0,0))

#define NOTIFY_APP(t,d,s) sxm_tm_req_app_callback(SET_TM_CALLBACK_STATUS_SID_CH(t,d,s))
#define NOTIFY(...) EXPAND(NOTIFY_APP(ARG_TYPE(__VA_ARGS__),ARG_DETAIL(__VA_ARGS__),ARG_SID(__VA_ARGS__)))


static void get_sf_list(SMART_FAV_LIST *pSfList) {
    DATA_LOCK();
    *pSfList = service.sfList;
    DATA_UNLOCK();
}

static BOOL is_tm_channel_defined(void) {
    BOOL rc = FALSE;
    DATA_LOCK();
    if (service.tmChannel.chDefined) {
        rc = TRUE;
    }
    DATA_UNLOCK();
    return rc;
}

static void set_tm_channel_defined(BOOL val) {
    DATA_LOCK();
    service.tmChannel.chDefined = val;
    DATA_UNLOCK();
}

/*******************************************************************************
*
* \brief This function handles setting up success callback after now playing dispatch is received.
*
********************************************************************************/
static void sxm_tm_set_up_delayed_callback(TM_CALLBACK_TYPE type, TM_CALLBACK_DETAIL successDetail, TM_CALLBACK_DETAIL failureDetail) {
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
static void sxm_tm_perform_op_success_callback_if_needed(const SXMModuleNowPlayingDispatch *pDispatch) {
    UINT32 nowPlayingState, nowPlayingService;
    BOOL doOpSuccessCallback = FALSE;

    if (service.opReqCallbackInfo.callbackNeeded) {
            nowPlayingState = GET_NOW_PLAYING_STATE(pDispatch->serviceState);
            nowPlayingService  = GET_NOW_PLAYING_SERVICE(pDispatch->serviceState);

            /* check expected operation outcome against what is reported by module */
            switch (service.opReqCallbackInfo.successDetail) {
                case TM_LIVE_SUCCESS:
                    if ((nowPlayingService == TUNEMIX_PLAYING) && (nowPlayingState == PLAYING_FROM_STORED_AUDIO)) {
                        doOpSuccessCallback = TRUE;
                    }
                    break;
                case TM_PLAY_SUCCESS:
                case TM_JUMP_NEXT_RESUME_SUCCESS:
                case TM_JUMP_PREV_RESUME_SUCCESS:
                case TM_JUMP_TO_START_RESUME_SUCCESS:
                case TM_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS:
                    if ((nowPlayingService == TUNEMIX_PLAYING) && (nowPlayingState == PLAYING_FROM_STORED_AUDIO)) {
                        doOpSuccessCallback = TRUE;
                    }
                    break;
                case TM_PAUSE_SUCCESS:
                case TM_NEXT_SUCCESS:
                case TM_PREV_SUCCESS:
                case TM_JUMP_TO_START_SUCCESS:
                case TM_JUMP_TO_TIME_OFFSET_SUCCESS:
                    if ((nowPlayingService == TUNEMIX_PLAYING) && (nowPlayingState == PAUSED )) {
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
                    NOTIFY(TM_OPERATION_FAIL, service.opReqCallbackInfo.failureDetail);   
                    service.opReqCallbackInfo.callbackNeeded = FALSE;
                }
            }
    }
}

/*******************************************************************************//**
*
* \brief Get list of tm sids corresponding to sf list.
*
*  This function provides list of tm sids if tm channel previously was defined
*
* \param[in] sfSidCnt  count of sids in sf list
* \param[in] pSfSidList   sf sid list
* \param[out] pTmSidCount   count of sids in tm list
* \param[in] pSfSidList   tm sid list
*
*******************************************************************************/
SXESDK_INTERNAL_API void sxm_tm_get_sid_list_for_sf_list(UINT16 sfSidCnt, UINT16 *pSfSidList, UINT16 *pTmSidCount, UINT16 *pTmSidList) {
    int i, x;
    TM_DEFINE_RESULT sidValid;
    BOOL bUnr;

    SERVICE_LOCK_SHARED();

    do {

        /* start with empty tm sid list  */
        *(pTmSidCount) = 0;
        memset(pTmSidList, 0, (sizeof(UINT16) * TM_MAX_SID_COUNT_PER_TUNEMIX_CH));


        if (!IS_SERVICE_RUNNING_OK()) {
            break;
        }

        if (is_tm_channel_defined() == FALSE) {
            break;
        } 

        if (sxm_audio_get_overrides_internal(NULL, NULL, NULL, NULL, &bUnr) != SXM_E_OK) {
            break;
        }

        DATA_LOCK();
        /* go throgh all tm channel sids */
        for (i = 0; i < service.tmChannel.sidCount; i++) {
            /* got throgh all new sf sids */
            for (x = 0; x < sfSidCnt; x++) {
                if (service.tmChannel.sidList[i] == pSfSidList[x]) {
                    break;
                }
            }
            if (x == service.sfList.count) {
                continue;
            }

            /* get sid info to tm sid which is also in sf*/
            sidValid = sxm_tm_is_subscribed_and_avail_ch(service.tmChannel.sidList[i], bUnr);

            /* SID subscribed and available */
            if (sidValid == TM_SID_VALID) {

                pTmSidList[(*pTmSidCount)++] = service.tmChannel.sidList[i];
            }
        }
        DATA_UNLOCK();

    } while (FALSE);
    SERVICE_UNLOCK();

    return;
}





/*******************************************************************************//**
 *
 * \brief This function starts Tune Mix service.
 *
 * \param[in]  callback     pointer to callback function which will get called when
 *                          application needs to be notified by the service.
 *
 * \retval  SXM_E_OK        successful start
 * \retval  SXM_E_NOMEM     Insufficient memory for the thread
 *
 * \note  A part of HLA initialization procedure executed under exclusive lock.
 * Must be free of other HLA locks.
 ********************************************************************************/
int sxm_tm_start(void(*callback)(int, int)) {
    int rc = SXM_E_NOMEM;
    INT32 result;
    SXM_WBMD_VER ver;

    /* initialize service memory */
    memset(&service, 0, sizeof(TM_SERVICE_STRUCT));

    /* create data protection mutex (recursive) */
    if (sxm_mutex_init(&service.dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == 0) {

        service.appCallback = callback;
        DATA_LOCK();
        service.appCallbackEnabled = TRUE;
        DATA_UNLOCK();
        service.tmChannel.chDefined = FALSE;
        service.state = TM_NOT_IN_TUNE_MIX_MODE;
        service.prevState = TM_NOT_IN_TUNE_MIX_MODE;
        service.tmChannelStatus = 0;
        memset(&service.lastNowPlayingDispatch, 0, sizeof(service.lastNowPlayingDispatch));
        service.opReqCallbackInfo.callbackNeeded = FALSE;

        rc = SXM_E_OK;
    }
    /* initialize and read current Channel Table version. If the version changes then all TM
       channels need to be revalidated as some channel attributes may have changed */
    service.verChannelTable = 0;
    result = sxm_wbmd_ver_extract(&ver);
    if (result == SXM_E_OK) {
        service.verChannelTable = ver.chVer;
    }
    return rc;
}

/*******************************************************************************\\**
 *
 * \brief  This function stops Tune Mix service and frees up its resources.
 *
 * This is a part of HLA termination procedure executed under exclusive lock.
 * Must be free of other HLA locks.
 *
 ********************************************************************************/
void sxm_tm_stop(void) {

    /* by the time we get here WBMD already stopped, associated TM Cut Info already deleted
       clear local list of TM Mrefs only */
    memset(&service.tmContent, 0, sizeof(SXMModuleTuneMixContentDispatch));
    DATA_LOCK();
    service.appCallbackEnabled = FALSE;
    DATA_UNLOCK();

    /* free up mutex */
    sxm_mutex_destroy(&service.dataMutex);
}

/*******************************************************************************\\**
 *
 * \brief  This function reports if Tune Mix is in play mode
 *
 * This is used by other HLA modules to determine the tunemix play status
 *
 * \retval TRUE - Tunemix in play mode
  * \retval FALSE - Tunemix not in play mode

 ********************************************************************************/
BOOL sxm_tm_in_play_on(void) {
    BOOL tm_in_play_on;

    if (IS_TM_IN_PLAY_ON()) {
        tm_in_play_on = TRUE;
    } else {
        tm_in_play_on = FALSE;
    }

    return tm_in_play_on;
}

/*******************************************************************************//**
 *
 * \brief Enables/disables application level callbacks
 *
 * The routine provides ability to turn on/off application level callbacks. The
 * service will continue to run even if application callbacks are disabled. This
 * is used to save CPU cycles where application may be in mode where callbacks for
 * a particular service are not needed. Internally to the service it will eliminate
 * additional context switches associated with performing callback.
 *
 * \param[in] enable  TRUE list change callbacks are enabled and FALSE otherwise
 *
 * \retval SXM_E_OK - Service is running, operation completed.
 * \retval SXM_E_STATE - Service not running, operation failed.
 *
 ********************************************************************************/
INT32 sxm_tm_application_callback_enable(BOOL enable) {
    INT32 rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        DATA_LOCK();
        service.appCallbackEnabled = enable;
        DATA_UNLOCK();
    } else {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();
    return rc;
}

/*******************************************************************************//**
 *
 * \brief Defines and adds tune mix channel
 *
 * The routine defines Tune Mix (TM) channel. After Tune Mix channel is defined
 * it becomes selectable.
 *
 * \param[in]  sidCount    number of entries in array of SID's
 * \param[in]  sidList     pointer to array of SID's
 * \param[out] remSidCnt   pointer to count of how many entries removed from SID list
 * \param[out] remSidList  pointer to array of SID's which were remove from list
 *
 * \retval TM_REQ_SUCCESS
 * request was accepted by TM service
 * \retval TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM
 * request rejected by TM service due to bad parameters
 * \retval TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * request rejected by TM service due to service not running ok
 * \retval TM_REQ_FAIL_PROBLEM_QUEUEING_REQUEST
 * request rejected by TM service due to internal service problem queuing
 * the request
 * \retval TM_REQ_FAIL_NOT_ENOUGH_QUALIFIED_MUSIC_CHANNELS
 * request rejected by TM service due to not enough qualified  music channels
 * present in request list
 * \retval TM_REQ_FAIL_NOT_SUPPORTED
 * invalid request
 *
 * \note
 * Application needs to wait for a callback where final outcome of this
 * operation is reported.
 *
 ********************************************************************************/
TM_REQ_STATUS sxm_tm_channel_define(INT32 sidCount, UINT16 *sidList, INT32 *remSidCnt, UINT16 *remSidList) {

    int i, x;
    TM_REQ_STATUS rc = TM_REQ_SUCCESS;
    TM_CHAN_DEF_INFO_STRUCT chanDefInfo;
    TM_DEFINE_RESULT sidValid;
    BOOL bUnr;

    SERVICE_LOCK_SHARED();
    do {
        if (!IS_SERVICE_RUNNING_OK()) {
            rc = TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
            break;
        }
        if ((sidList == NULL) || (remSidCnt == NULL) || (remSidList == NULL) ||
            !IS_IN_RANGE(sidCount, TM_MIN_SID_COUNT_PER_TUNEMIX_CH, TM_MAX_SID_COUNT_PER_TUNEMIX_CH)) {
            rc = TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
            break;
        }
        if (sxm_audio_get_overrides_internal(NULL, NULL, NULL, NULL, &bUnr) != SXM_E_OK) {  
            rc = TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
            break;
        }

        ////////////////////////
        DATA_LOCK();
        chanDefInfo.sidCount = 0;
        /* make sure unused SIDs are set to 0 so they will be ignored by module */
        memset(chanDefInfo.sidList, 0, (sizeof(UINT16) * TM_MAX_SID_COUNT_PER_TUNEMIX_CH));
        memset(&service.tmChannel, 0, sizeof(TM_CHAN_STRUCT));
        /* nothing removed */
        (*remSidCnt) = 0;

        service.tmChannel.sidCount = sidCount;
        /* save all SIDs in list, even if they are not currently valid, they may be valid later */
        memcpy(&service.tmChannel.sidList, sidList, sizeof(UINT16) * (UINT32)sidCount);

        /* get current Smart Favorites list, TM SIDs must be Smart Favorites */
        sxm_audio_get_smart_fav_sid_list(&service.sfList);

        /* if all input is OK then lets validate the SID list */
        for (i = 0; i < sidCount; i++) {

            for (x = 0; x < service.sfList.count; x++) {
                if (sidList[i] == service.sfList.sidList[x]) {
                    break;
                }
            }
            if (x == service.sfList.count) {
                continue;
            }

            sidValid = sxm_tm_is_subscribed_and_avail_ch(sidList[i], bUnr);
            /* SID subscribed and available */
            if (sidValid == TM_SID_VALID) {
                chanDefInfo.sidList[chanDefInfo.sidCount++] = sidList[i];
            }
            /* SID not subscribed or not available and Unrestricted Override set, skip */
            else if (sidValid == TM_SID_INVALID) {
                remSidList[(*remSidCnt)++] = sidList[i];
            }
            /* SID is Mature and Unrestricted Override is not set then do not create TM channel */
            else if (sidValid == TM_CH_INVALID_MAT) {
                chanDefInfo.sidCount = 0;
                sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_MATURE), sidList[i]);
                break;
            }
            /* SID is Locked and Unrestricted Override is not set then do not create TM channel */
            else if (sidValid == TM_CH_INVALID_LOCK) {
                chanDefInfo.sidCount = 0;
                sxm_audio_advisory_notify(sxm_get_advisory_msg_from_tune_not_ok(CHAN_LOCKED), sidList[i]);
                break;
            }
            /* should never get here, but just in case we do something bad happened, do not define TM channel */
            else {
                chanDefInfo.sidCount = 0;
                break;
            }
        }
        DATA_UNLOCK();
        ////////////////////////

        /* after validating list, if there are enough valid SIDs then proceed with definition request */
        if (chanDefInfo.sidCount >= MIN_MUSIC_CHAN_FOR_TM) {
            /* issue request to do tune mix channel definition */
            if (!TM_SEND(TM_CHANNEL_DEFINE, chanDefInfo)) {
                rc = TM_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
            }
        }
        /* if there are not enough valid SIDs send message anyway to make sure module is up to date and
           to make sure user is informed something changed */
        else {
            if (!TM_SEND(TM_CHANNEL_INVALID, chanDefInfo)) {
                rc = TM_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
            } else {
                rc = TM_REQ_FAIL_NOT_ENOUGH_QUALIFIED_MUSIC_CHANNELS;
            }
        }

    } while (FALSE);
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Checks if sid is a qualified music channel
 *
 * The routine is a helper function which checks the sid supplied and if it
 * corresponds to qualified music channel it returns a TRUE and FALSE otherwise.
 * This information comes over the air and is persisted. On the first start of
 * SXe there may be a window where this information is not available yet and
 * FALSE may be returned even though it is possible for the channel to be
 * a qualified music channel.
 *
 * \param[in] sid  sid being checked
 *
 * \retval TRUE   if sid is a qualified music channel
 * \retval FALSE  otherwise
 *
 ********************************************************************************/
BOOL sxm_tm_is_qualified_music_ch(int sid) {

    BOOL rc = FALSE;
    SXM_WBMD_CHANNEL_ENTRY ch;

    if ((sxm_wbmd_ch_entry_extract_sid((UINT16)sid, &ch)) == SXM_E_OK) {
        if (ISBITSET(ch.valid, SXM_CH_CONTENT_TYPE_VALID)) {
            if ((ch.chnConType == SID_IDATA_MUSIC_PID) || (ch.chnConType == SID_IDATA_MUSIC_LABEL)) {
                rc = TRUE;
            }
        }
    }

    return rc;
}

/*******************************************************************************
 *
 * \brief This function check if sid is a subscribed and available.
 *
 * \param[in] sid       sid being checked
 *
 * \retval TRUE         sid is a subscribed and availabe
 * \retval FALSE        sid is not both subscribed and available
 *
 ********************************************************************************/
static TM_DEFINE_RESULT sxm_tm_is_subscribed_and_avail_ch(int sid, BOOL bUnr) {
    byte attr;
    UINT8 result;
    TM_DEFINE_RESULT rc = TM_SID_VALID;
    SXM_WBMD_CHANNEL_ENTRY ch;

    /* if SID not valid then skip */
    if (sxm_wbmd_ch_entry_extract_sid((UINT16)sid, &ch) != SXM_E_OK) {
        rc = TM_SID_INVALID;
    }
    /* if not a qualified music channel then skip */
    else if (!sxm_tm_is_qualified_music_ch(sid)) {
        rc = TM_SID_INVALID;
    }
    /* if we cannot get channel attributes then skip */
    else if (sxm_wbmd_ch_extract_channel_attributes((UINT16)sid, &attr) == SXM_E_OK) {
        /* check any user configured overrides */
        result = sxm_audio_check_overrides_internal(attr);
        /* check UNSUBSCRIBED first as it has higher priority */
        if (result != TM_SID_VALID) {
            if ((result & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) && ((result & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR) == 0)) {
                rc = TM_SID_INVALID;
            }
            /* next check for Channel Unavailable */
            else if (result & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE) {
                rc = TM_SID_INVALID;
            }
            /* special handling in TM for LOCKED and MATURE, LOCK is higher priority so chekc it first */
            else if (result & SXI_CHAN_ATTRIBUTE_MATURE) {
                if (bUnr) {
                    rc = TM_SID_INVALID;
                } else {
                    rc = TM_CH_INVALID_MAT;
                }
            } else if (result & SXI_CHAN_ATTRIBUTE_LOCKED) {
                if (bUnr) {
                    rc = TM_SID_INVALID;
                } else {
                    rc = TM_CH_INVALID_LOCK;
                }
            }
        }
    } else {
        rc = TM_SID_INVALID;
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Check tune mix channel entries.
 *
 * The routine is called when some update is made to the channel table or channel
 * attributes. Each channel entry is validated against the updated lists. If any
 * channel can be added or deleted due to a change in the lists then the TM channel
 * is updated with the new list.
 *
 ********************************************************************************/
void sxm_tm_update_ch_def(void) {
    INT32 remCount;
    UINT16 remList[TM_MAX_SID_COUNT_PER_TUNEMIX_CH];
    TM_CHAN_STRUCT newChannel;

    if (IS_SERVICE_RUNNING_OK()) {
        DATA_LOCK();
        memcpy(&newChannel, &service.tmChannel, sizeof(TM_CHAN_STRUCT));
        DATA_UNLOCK();
        sxm_tm_channel_define(newChannel.sidCount, newChannel.sidList, &remCount, remList);
    }
}

/*******************************************************************************//**
 *
 * \brief Removes tune mix channel
 *
 * The routine removes TM channel. After Tune Mix channel is undefined it can
 * no longer be selected.
 *
 * \retval TM_REQ_SUCCESS
 * request was accepted by TM service
 * \retval TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM
 * request rejected by TM service due to bad parameters
 * \retval TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * request rejected by TM service due to service not running ok
 * \retval TM_REQ_FAIL_PROBLEM_QUEUEING_REQUEST
 * request rejected by TM service due internal service problem queueing the requst
 * \retval TM_REQ_FAIL_NOT_SUPPORTED
 * invalid request
 *
 * \note
 * Application needs to wait for a callback where final outcome of this operation
 * is reported.
 *
 ********************************************************************************/
TM_REQ_STATUS sxm_tm_channel_undefine(void) {

    TM_REQ_STATUS rc = TM_REQ_SUCCESS;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* issue request to do tune mix channel removal */
        if (!TM_SEND(TM_CHANNEL_UNDEFINE)) {
            rc = TM_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
        }
    } else {
        rc = TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Selects tune mix channel
 *
 * The routine tunes requested TM channel. Tune Mix channel has to be defined
 * before it can be tuned.
 *
 * \retval TM_REQ_SUCCESS
 * request was accepted by TM service
 * \retval TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM
 * request rejected by TM service due to bad parameters
 * \retval TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * request rejected by TM service due to service not running ok
 * \retval TM_REQ_FAIL_PROBLEM_QUEUEING_REQUEST
 * request rejected by TM service due internal service problem queueing the requst
 * \retval TM_REQ_FAIL_NOT_SUPPORTED
 * invalid request
 *
 * \note
 * Application needs to wait for a callback where final outcome of this operation
 * is reported.
 *
 ********************************************************************************/
TM_REQ_STATUS sxm_tm_channel_tune(void) {
    TM_REQ_STATUS rc = TM_REQ_SUCCESS;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* issue request to do tune mix channel select */
        if (!TM_SEND(TM_CHANNEL_SELECT)) {
            rc = TM_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
        }
    } else {
        rc = TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts a list of tracks for the current tune mix channel
 *
 * The routine searches the list of cut mrefs available for the tune mix channel.
 * If the given mref is exposed then the cut, program and segment (when available)
 * are added to a list returned in user-provided memory.
 *
 * \param[in] pEntry        Pointer to user-provided memory for the list
 * \param[in] getCount      Number of items the user expects to get
 * \param[out] actCount     Pointer to user-provided memory where actual number
 *                          of items found is saved
 *
 * \retval SXM_E_OK         List extracted
 * \retval SXM_E_STATE      Service not running or TuneMix not playing
 * \retval SXM_E_STATE      Invalid arguments
 *
 ********************************************************************************/
int sxm_tm_extract_ir_list(IR_STORED_TRACK_INFO_STRUCT *pEntry, UINT32 getCount, UINT32 *actCount) {
    UINT32 count;
    UINT32 maxCount;
    int rc = SXM_E_OK;
    INT32 result;
    UINT32 cutMref;
    UINT32 segMref;
    UINT32 pgmMref;
    SXMModuleTuneMixContentDispatch *content;

    do {

        /* make sure arguments are good */
        if ((pEntry == NULL) || (actCount == NULL)) {
            rc = SXM_E_FAULT;
            break;
        }
        if (getCount == 0) {
            rc = SXM_E_INVAL;
            break;
        }

        *actCount = 0;

        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() && IS_TM_CURRENTLY_ON()) {
            content = &service.tmContent;
            /* make sure we do not exceed the number of available content items to check */
            if (getCount > content->numCuts) {
                maxCount = content->numCuts;
            } else {
                maxCount = getCount;
            }
            for (count = 0; count < maxCount; count++) {
                /* initialize memory before writing, in case not all fields are valid */
                memset(&pEntry[*actCount].wbmdCutInfo, 0, sizeof(SXM_WBMD_CUT));
                memset(&pEntry[*actCount].wbmdProgInfo, 0, sizeof(SXM_WBMD_PROGRAM));
                memset(&pEntry[*actCount].wbmdSegInfo, 0, sizeof(SXM_WBMD_SEGMENT));
                pEntry[*actCount].chNum = content->tmCutInfo[count].sid;
                cutMref = BUILD_MREF(content->tmCutInfo[count].sid,
                                     SXM_CUT_MREF_TYPE,
                                     content->tmCutInfo[count].cutData & (MREF_HOUR_MASK | MREF_TRANSITION_ID_MASK));
                result = sxm_wbmd_cut_extract(cutMref, &pEntry[*actCount].wbmdCutInfo);
                if (result == SXM_E_OK) {
                    sxm_wbmd_get_assoc_info_by_mref(cutMref, &pgmMref, &segMref);
                    /* process only if MRef is valid */
                    if (pgmMref != 0) {
                        sxm_wbmd_pg_for_mref_extract(pgmMref, &pEntry[*actCount].wbmdProgInfo);
                    }
                    /* process only if MRef is valid */
                    if (segMref != 0) {
                        sxm_wbmd_seg_for_mref_extract(segMref, &pEntry[*actCount].wbmdSegInfo);
                    }
                    /* add legacy fields for those that are interested */
                    if (sxm_retrofit_extract_track_id_status_for_mref(pEntry[*actCount].wbmdCutInfo.mRef, &pEntry[*actCount].ris) != SXM_E_OK) {
                        memset(&pEntry[*actCount].ris, 0, sizeof(pEntry[*actCount].ris));
                    }
                    if (sxm_retrofit_extract_pad_for_mref(pEntry[*actCount].wbmdCutInfo.mRef, &pEntry[*actCount].rp) != SXM_E_OK) {
                        memset(&pEntry[*actCount].rp, 0, sizeof(pEntry[*actCount].rp));
                    }
                    /* in SXi8 system duration is not known*/
                    memset(&pEntry[*actCount].rd, 0, sizeof(pEntry[*actCount].rd));

                    *actCount = *actCount + 1;
                }
            }
        } else {
            rc = SXM_E_STATE;
        }
        SERVICE_UNLOCK();

    } while (0);

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Populates supplied data structure with current playing channel contents
 *
 * The routine provides channel information of what is stored in modules IR
 * buffer for currently playing TM channel.
 *
 * \param[out] pTmChannelInfo  pointer to the channel structure which will
 *                             be populated
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service not started or running OK
 * \retval SXM_E_NOENT  data not available
 * \retval SXM_E_FAULT  null argument
 *
 ********************************************************************************/
int sxm_tm_extract_cur_tm_channel(TM_CUR_CHANNEL_INFO_STRUCT *pTmChannelInfo) {

    int rc = SXM_E_OK;
    VALID_BIT_POSITION_STRUCT validBitInfo;
    SXMModuleNowPlayingDispatch nowPlayingDispatch;


    SERVICE_LOCK_SHARED();
    do {
        /* make sure valid pointer */
        if (pTmChannelInfo == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        if (!IS_SERVICE_RUNNING_OK() || !IS_TM_CURRENTLY_ON()) {
            rc = SXM_E_STATE;
            break;
        }

        if ((rc = sxm_sxi8_now_playing_dispatch_extract(&nowPlayingDispatch)) != SXM_E_OK) {
            break;
        }


        DATA_LOCK();
        rc = sxm_retrofit_extract_ch_for_sid(nowPlayingDispatch.sid, &pTmChannelInfo->irChannelObj.channel);
        if (rc != SXM_E_OK) {
            DATA_UNLOCK();
            break;
        }

        validBitInfo.logoBit = TM_LOGO;
        validBitInfo.backgroundBit = TM_BACKGROUND;

        /* get image and program data */
        sxm_audio_util_extract_image_and_program_data(pTmChannelInfo->irChannelObj.channel.id,
                                                      0,
                                                      NULL,
                                                      pTmChannelInfo->irChannelObj.background,
                                                      pTmChannelInfo->irChannelObj.logo,
                                                      &pTmChannelInfo->valid,
                                                      &validBitInfo);

        DATA_UNLOCK();
    } while (FALSE);
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Provides current list entry count
 *
 * The routine provides current count of entries stored in instant replay
 * buffer for TM channel.
 *
 * \return number of entries currently in module instant replay buffer for
 * currently tuned TM channel.
 *
 ********************************************************************************/
uint sxm_tm_get_list_entry_count(void) {

    uint curNumOfEntries = 0;

    /* make sure have a list is being managed */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK() && IS_TM_CURRENTLY_ON()) {
        DATA_LOCK();
        curNumOfEntries = service.tmContent.numCuts;
        DATA_UNLOCK();
    }
    SERVICE_UNLOCK();

    return curNumOfEntries;
}

/*******************************************************************************//**
 *
 * \brief  TM service command processing done here.
 *
 * \param[in] msgType       command to perform
 * \param[in] msgData       message data needed to perform the command
 * \param[in] msgSize       message data size in bytes
 *
 * \note            Executed in the context of HLA service thread, all private data
 *                  are valid and HLA is running for sure. No extra checks
 *                  needed here and in the callees.
 *
 ********************************************************************************/
void sxm_tm_process(uint msgType, const void * msgData, uint msgSize) {

    switch (msgType) {
        case TM_CHANNEL_DEFINE:
            if (NULL != msgData && sizeof(TM_CHAN_DEF_INFO_STRUCT) == msgSize) {
                sxm_tm_process_channel_define_req_int((const TM_CHAN_DEF_INFO_STRUCT *)msgData);
            }
            break;
        case TM_CHANNEL_UNDEFINE:
            sxm_tm_process_channel_undefine_req_int();
            break;
        case TM_CHANNEL_SELECT:
            sxm_tm_process_channel_select_req_int();
            break;
        case TM_OP_LIVE:
            sxm_tm_process_live_req_int();
            break;
        case TM_OP_PLAY:
            sxm_tm_process_play_req_int();
            break;
        case TM_OP_PAUSE:
            sxm_tm_process_pause_req_int();
            break;
        case TM_OP_NEXT:
            sxm_tm_process_next_req_int();
            break;
        case TM_OP_PREV:
            sxm_tm_process_prev_req_int();
            break;
        case TM_OP_JUMP_TO_START:
            sxm_tm_process_jump_to_start_req_int();
            break;
        case TM_OP_JUMP_TO_TIME_OFFSET:
            if (NULL != msgData && sizeof(INT16) == msgSize) {
                sxm_tm_process_jump_to_time_offset_req_int(*(INT16 *)msgData);
            }
            break;
        case TM_OP_JUMP_NEXT_RESUME:
            sxm_tm_process_jump_next_resume_req_int();
            break;
        case TM_OP_JUMP_PREV_RESUME:
            sxm_tm_process_jump_prev_resume_req_int();
            break;
        case TM_OP_JUMP_TO_START_RESUME:
            sxm_tm_process_jump_to_start_resume_req_int();
            break;
        case TM_OP_JUMP_TO_TIME_OFFSET_RESUME:
            if (NULL != msgData && sizeof(INT16) == msgSize) {
                sxm_tm_process_jump_to_time_offset_resume_req_int(*(INT16 *)msgData);
            }
            break;
        case TM_CHANNEL_INVALID:
            if (NULL != msgData && sizeof(TM_CHAN_DEF_INFO_STRUCT) == msgSize) {
                sxm_tm_process_channel_invalid_req_int((const TM_CHAN_DEF_INFO_STRUCT *)msgData);
            }
            break;
        default:
            break;
    }
}

/*******************************************************************************
 *
 * \brief This function defines a tune mix channel.
 *
 * \param[in] pData     pointer to the TM channel to define and a list of SID's.
 *
 ********************************************************************************/
static void sxm_tm_process_channel_define_req_int(const TM_CHAN_DEF_INFO_STRUCT * pChanDefInfo) {
    INT32 rc;
    SMART_FAV_LIST sfList;

    get_sf_list(&sfList);

    rc = sxm_audio_pgm_smart_fav(sfList.count,
                                 sfList.sidList,
                                 (UINT16)pChanDefInfo->sidCount,
                                 (UINT16 *)pChanDefInfo->sidList, sfList.tuneStartEnableOption);
    if (rc == SXM_E_OK) {
        /* mark channel as defined */
        set_tm_channel_defined(TRUE);
        NOTIFY(TM_OPERATION_SUCCESS, TM_CH_DEFINE_SUCCESS);
    } else {
        NOTIFY(TM_OPERATION_FAIL, TM_CH_DEFINE_FAIL);
    }
}

/*******************************************************************************
 *
 * \brief This function undefines a tune mix channel.
 *
 * \param[in] chNum     TM channel to undefine.
 *
 ********************************************************************************/
static void sxm_tm_process_channel_undefine_req_int(void) {
    INT32 rc;
    SMART_FAV_LIST smartFavList;
    UINT8 option = 0;
 
    DATA_LOCK();

    if (service.tmChannel.chDefined == TRUE) {
        /* mark channel as undefined */
        service.tmChannel.chDefined = FALSE;
        service.tmChannel.sidCount = 0;
        memset(service.tmChannel.sidList, 0, (sizeof(UINT16) * TM_MAX_SID_COUNT_PER_TUNEMIX_CH));
        /* update module, sending Smart Favorites list with no TM bits set will effectively undefine
           any existing TM channel in the module */
        sxm_audio_get_smart_fav_sid_list(&smartFavList);

        /* Is the tune start opiton enabled  ? */
        if(smartFavList.tuneStartEnableOption) {
            /* enable the tune start option */
            ENABLE_TUNESTART(option);
        } else {
            /* disable the tune start option */
            DISABLE_TUNESTART(option);
        }

        rc = sxm_sxi8_smart_favorite_configure_dispatch(smartFavList.sidList,option);
        if (rc == SXM_E_OK) {
            NOTIFY(TM_OPERATION_SUCCESS, TM_CH_UNDEFINE_SUCCESS);

            /* did tm channel get undefined while tm active ?*/
            if (IS_TM_CURRENTLY_ON()) {
                CHANGE_SERVICE_STATE(TM_SUSPENDED_CH_UNAVAILABLE_MODE);
                NOTIFY(TM_MODE_SUSPENDED_CH_UNAVAILABLE);
            }
        } else {
            NOTIFY(TM_OPERATION_FAIL, TM_CH_UNDEFINE_FAIL);
        }
    }

    DATA_UNLOCK();
}

/*******************************************************************************
 *
 * \brief This function defines an invalid tune mix channel.
 *
 * \param[in] pData     pointer to the TM channel to define and a list of SID's.
 *
 ********************************************************************************/
static void sxm_tm_process_channel_invalid_req_int(const TM_CHAN_DEF_INFO_STRUCT * pChanDefInfo) {
    INT32 rc;
    SMART_FAV_LIST sfList;

    get_sf_list(&sfList);

    /* mark channel as defined */
    set_tm_channel_defined(FALSE);
    rc = sxm_audio_pgm_smart_fav(sfList.count,
                                 sfList.sidList,
                                 (UINT16)pChanDefInfo->sidCount,
                                 (UINT16 *)pChanDefInfo->sidList,
                                 sfList.tuneStartEnableOption);
    if (rc == SXM_E_OK) {

        /* did tm channel get undefined while tm active ?*/
        if (IS_TM_CURRENTLY_ON()) {
            CHANGE_SERVICE_STATE(TM_SUSPENDED_CH_UNAVAILABLE_MODE);
            NOTIFY(TM_MODE_SUSPENDED_CH_UNAVAILABLE);
        }

    } else {
        NOTIFY(TM_OPERATION_FAIL, TM_CH_DEFINE_FAIL);
    }
}

/*******************************************************************************
 *
 * \brief This function selects a tune mix channel.
 *
 ********************************************************************************/
static void sxm_tm_process_channel_select_req_int(void) {
    INT32 result;
    SXMModuleAudioSelectErrorResponse error;

    /* are in the middle of processing request */
    if (!IS_TM_CUR_PROCESSING_REQ_STATE()) {

        /* perform selection  */
        result = sxm_sxi8_audio_select_dispatch(SXI8_BEGIN_TUNE_MIX_PLAYBACK, 0, 0, 0, 0, 0, 0, 0, 0);
        switch (result) {
            case SXM_E_OK:
                CHANGE_SERVICE_STATE(TM_CH_TUNE_IN_PROGRESS);
                break;
            case SXM_E_TIMEOUT:
                /* problem performing selection (assume sxi msg did not make it) */
                NOTIFY(TM_OPERATION_FAIL, TM_FAIL_SXI_TIMEOUT);
                break;
            case SXM_E_ERROR:
                /* audio select failed, return appropriate error */
                sxm_sxi8_audio_select_error_response_extract(&error);
                switch (error.errorCode) {
                    case TM_CHAN_COMP_CHAN_LOW:
                    case CANT_DISCONTINUE_CUR_AUDIO_SERVICE:
                        NOTIFY(TM_OPERATION_FAIL, TM_INVALID_TUNE_MIX_CHANNEL);
                        break;
                    case TM_NOT_ACTIVE_OR_OVERLAYED:
                        CHANGE_SERVICE_STATE(TM_SUSPENDED_CH_UNAVAILABLE_MODE);
                        NOTIFY(TM_MODE_SUSPENDED_CH_UNAVAILABLE);
                        break;
                    case REQUESTED_SID_MREF_NOT_EXPOSED:
                        NOTIFY(TM_MODE_SUSPENDED_CH_UNAVAILABLE);
                        break;
                    case IC_CHAN_UNAVAIL:
                    case IC_CHAN_UNSUB:
                    case IC_CHAN_LOCKED:
                    case IC_CHAN_MATURE:
                        CHANGE_SERVICE_STATE(TM_SUSPENDED_CH_UNAVAILABLE_MODE);
                        NOTIFY(TM_MODE_SUSPENDED_CH_UNAVAILABLE);
                        break;
                    case TM_CHANNEL_CURRENTLY_PLAYING:
                        NOTIFY(TM_OPERATION_SUCCESS, TM_CHANNEL_SELECT_SUCCESS);
                        break;
                    default:
                        break;
                }
                break;
            default:
                /* unknown failure */
                NOTIFY(TM_OPERATION_FAIL, TM_DETAIL_NONE);
                break;
        }
    }

}

/*******************************************************************************
 *
 * \brief This function handles failures when reading a Now Playing dispatch.
 *
 * The Now Playing dispatch is sent every second. It contains information on the
 * state of what is playing. TM uses this dispatch to determine the success or
 * failure of certain commands like selecting a TM channel, play, pause, etc. If
 * a command appeared to fail then this function will determine whether to keep
 * waiting for the next dispatch or accept that the command failed.
 *
 * \param[in] newState     Current TM operational state.
 * \param[in] failDetail   Failure code for the current TM operation.
 *
 * \retval SXM_E_TIMEOUT        Channel failed to tune.
 * \retval SXM_E_UPDATING       Channel tuning still in progress.
 *
 ********************************************************************************/
static INT32 sxm_tm_handle_now_playing_debounce(TM_OP_STATE newState, TM_CALLBACK_DETAIL failDetail) {
    INT32 rc = SXM_E_UPDATING;

    nowPlayingDispatchCount++;
    if (nowPlayingDispatchCount == NOW_PLAYING_DISPATCH_COUNT_FOR_FAIL) {
        CHANGE_SERVICE_STATE(newState);
        NOTIFY(TM_OPERATION_FAIL, failDetail, 0);
        rc = SXM_E_TIMEOUT;
    }
    return rc;
}

/*******************************************************************************
 *
 * \brief This function determines success or failure of TM commands.
 *
 * The Now Playing dispatch is sent every second. It contains information on the
 * state of what is playing. TM uses this dispatch to determine the success or
 * failure of certain commands like selecting a TM channel, play, pause, etc. If
 * the Now Playing dispatch indicates the expected new state as the result of the
 * given command then the function will notify the user of the success. If
 * a command appeared to fail then this function will call the debounce function
 * above to determine if the command failed.
 *
 * \param[in] dispatchState     Current TM Now Playing state and service.
 * \param[in] serviceState      Expected TM Now Playing service.
 * \param[in] playingState      Expected TM Now Playing state.
 * \param[in] newSucessState    Expected new TM state upon command success.
 * \param[in] newFailState      Expected new TM state upon command fail.
 * \param[in] successDetail     Callback detail for success.
 * \param[in] failDetail        Callback detail for failure.
 *
 * \retval SXM_E_OK             Channel tuned.
 * \retval SXM_E_TIMEOUT        Channel failed to tune.
 * \retval SXM_E_UPDATING       Channel tuning still in progress.
 *
 ********************************************************************************/
static INT32 sxm_tm_handle_operation_in_progress(UINT8 dispatchState,
                                                 TM_OP_STATE serviceState,
                                                 INT32 playingState,
                                                 TM_OP_STATE newSucessState,
                                                 TM_OP_STATE newFailState,
                                                 TM_CALLBACK_DETAIL successDetail,
                                                 TM_CALLBACK_DETAIL failDetail) {
    INT32 rc;

    if ((GET_NOW_PLAYING_SERVICE(dispatchState) == serviceState) &&
        (GET_NOW_PLAYING_STATE(dispatchState) == playingState)) {
        CHANGE_SERVICE_STATE(newSucessState);
        NOTIFY(TM_OPERATION_SUCCESS, successDetail);
        rc = SXM_E_OK;
    } else {
        rc = sxm_tm_handle_now_playing_debounce(newFailState, failDetail);
    }
    return rc;
}


/*******************************************************************************
 *
 * \brief This function restart the tunemix channel that was previous playing
 *
 * This function is called by other HLA modules to return back to playing a tune mix channel
 *
 *
 *
 ********************************************************************************/
void sxm_tm_restart_channel_tune(void) {

    /* reselect the tune mix channel */
    sxm_tm_process_channel_select_req_int();
}

/*******************************************************************************
 *
 * \brief This function processes a Now Playing dispatch.
 *
 * The function determines which TM state is current and takes appropriate
 * action based on that state. If TM is playing and the dispatch has new Cut
 * or Progress data then notify the user. If TM is trying to tune a channel
 * then determine if it was successful or not.
 *
 * \param[in] pDispatch     Now Playing dispatch data.
 *
 ********************************************************************************/
void sxm_tm_process_now_playing_dispatch(const SXMModuleNowPlayingDispatch *pDispatch) {
    BOOL bChangedProgress = FALSE;
    BOOL bChangedMetadata = FALSE;
    INT32 rc;

    sxm_tm_perform_op_success_callback_if_needed(pDispatch);

    switch (service.state) {
        case TM_NOT_IN_TUNE_MIX_MODE:
            /* mode transition between hla modes handling*/
            if (GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) == TUNEMIX_PLAYING) {
                if ((GET_NOW_PLAYING_STATE(pDispatch->serviceState) == PLAYING_FROM_STORED_AUDIO) ||
                    (GET_NOW_PLAYING_STATE(pDispatch->serviceState) == PAUSED)) {

                    CHANGE_SERVICE_STATE(TM_PLAY_MODE);

                    /* did progress information change */
                    if (sxm_audio_util_did_playback_progress_info_change(
                        (const SXMModuleNowPlayingDispatch *)&service.lastNowPlayingDispatch,
                        pDispatch)) {
                        bChangedProgress = TRUE;
                    }
                    /* did metadata information change */
                    if (sxm_audio_util_did_playback_metadata_change(
                        (const SXMModuleNowPlayingDispatch *)&service.lastNowPlayingDispatch,
                        pDispatch)) {
                        bChangedMetadata = TRUE;
                    }

                    if (bChangedMetadata) {
                        NOTIFY(TM_PLAYBACK_METADATA);
                    }
                    if (bChangedProgress) {
                        NOTIFY(TM_PLAYBACK_INFO);
                    }

                    DATA_LOCK();
                    service.lastNowPlayingDispatch = *pDispatch;
                    DATA_UNLOCK();
                }
            }
            break;
        case TM_SUSPENDED_CH_UNAVAILABLE_MODE:
            break;
        case TM_PLAY_MODE:
            if (GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) != TUNEMIX_PLAYING) {
                CHANGE_SERVICE_STATE(TM_NOT_IN_TUNE_MIX_MODE);
            } else {
                /* did progress information change */
                if (sxm_audio_util_did_playback_progress_info_change(
                    (const SXMModuleNowPlayingDispatch *)&service.lastNowPlayingDispatch,
                    pDispatch)) {
                    bChangedProgress = TRUE;
                }



                /* did metadata information change */
                if (sxm_audio_util_did_playback_metadata_change(
                    (const SXMModuleNowPlayingDispatch *)&service.lastNowPlayingDispatch,
                    pDispatch)) {
                    bChangedMetadata = TRUE;
                }
                if (bChangedMetadata) {
                    NOTIFY(TM_PLAYBACK_METADATA);
                }
                if (bChangedProgress) {
                    NOTIFY(TM_PLAYBACK_INFO);
                }
                DATA_LOCK();
                service.lastNowPlayingDispatch = *pDispatch;
                DATA_UNLOCK();
            }
            break;
        case TM_CH_TUNE_IN_PROGRESS:
            /* check to see if operation worked */
            rc = sxm_tm_handle_operation_in_progress(pDispatch->serviceState,
                                                     TUNEMIX_PLAYING,
                                                     PLAYING_FROM_STORED_AUDIO,
                                                     TM_PLAY_MODE, service.prevState,
                                                     TM_CHANNEL_SELECT_SUCCESS,
                                                     TM_CHANNEL_SELECT_FAIL);
            /* if operation worked then there is new metadata available */
            if (rc == SXM_E_OK) {

                /* abort the channel scan if it is running */
                sxm_cs_internal_abort_req();

                /* when changing TM channels, indicate to user that the old list was "flushed" and report the current
                   number of items in the new list */
                NOTIFY(TM_IR_LIST_FLUSHED);
                NOTIFY(TM_LIST_NEW_ENTRY_ADDED, service.tmContent.numCuts);
                NOTIFY(TM_PLAYBACK_METADATA);
            }

            DATA_LOCK();
            service.lastNowPlayingDispatch = *pDispatch;
            DATA_UNLOCK();

            break;

        default:
            break;
    }
}

/*******************************************************************************
 *
 * \brief This function handles the TM Process Summary Dispatch from the module.
 *
 * \param[in] pDispatch     Pointer to the dispatch payload
 *
 ********************************************************************************/
void sxm_tm_process_summary_status_dispatch(const SXMModuleSystemStatusDispatch *pDispatch) {
    UINT16 changes;
    DATA_LOCK();
    /* if nothing changed for TM since the last status dispatch then there is nothing to do */
    if (pDispatch->tuneMixStatus != service.tmChannelStatus) {
        changes = pDispatch->tuneMixStatus ^ service.tmChannelStatus;
        /* see if Playable bit changed */
        if (ISBITSET(changes, TUNE_MIX_PLAYABLE_BIT)) {
            if (!ISBITSET(pDispatch->tuneMixStatus, TUNE_MIX_PLAYABLE_BIT) && (is_tm_channel_defined())) {
                NOTIFY(TM_MODE_SUSPENDED_CH_UNAVAILABLE);
            }
        }
        service.tmChannelStatus = pDispatch->tuneMixStatus;
    }
    DATA_UNLOCK();
}


/*******************************************************************************//**
 *
 * \brief Extracts current TM playback metadata information
 *
 * The routine provides metadata information of what is currently playing from
 * IR buffer of TM channel.
 *
 * \param[out] pMetaInfo  pointer to metadata information structure which will
 *                        get populated
 *
 * \retval SXM_E_OK     metadata info provided
 * \retval SXM_E_STATE  service not running OK
 * \retval SXM_E_NOENT  data not available
 * \retval SXM_E_FAULT  bad function parameter
 *
 ********************************************************************************/
int sxm_tm_extract_cur_playback_meta_info(TM_CUR_PLAYBACK_META_INFO_STRUCT *pMetaInfo) {

    int rc = SXM_E_OK;
    VALID_BIT_POSITION_STRUCT validBitInfo;
    SXM_NOW_PLAYING_TYPE nowPlaying;

    SERVICE_LOCK_SHARED();
    do {
        /* make sure valid pointer */
        if (pMetaInfo == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        /* make sure service is running */
        if (!IS_SERVICE_RUNNING_OK() || !IS_TM_CURRENTLY_ON()) {
            rc = SXM_E_STATE;
            break;
        }

        NOW_PLAYING_READ(nowPlaying);

        sxm_retrofit_extract_ch_for_sid((ushort)nowPlaying.sid, &pMetaInfo->c);

        sxm_wbmd_cut_extract(nowPlaying.mRef[SXM_CUT_MREF_TYPE], pMetaInfo->pWbmdCutInfo);
        sxm_wbmd_pg_for_mref_extract(nowPlaying.mRef[SXM_PGM_MREF_TYPE], pMetaInfo->pWbmdProgInfo);
        sxm_wbmd_seg_for_mref_extract(nowPlaying.mRef[SXM_SEG_MREF_TYPE], pMetaInfo->pWbmdSegInfo);

        sxm_retrofit_extract_track_id_status_for_mref(nowPlaying.mRef[SXM_CUT_MREF_TYPE], &pMetaInfo->is);
        sxm_retrofit_convert_cut_to_legacy_pad(pMetaInfo->pWbmdCutInfo, &pMetaInfo->p);


        /* get additional image data */
        if (pMetaInfo->pPix != NULL) {
            validBitInfo.pixBit = TM_PIX;
        }
        if (pMetaInfo->pLogo != NULL) {
            validBitInfo.logoBit = TM_LOGO;
        }
        if (pMetaInfo->pBackground != NULL) {
            validBitInfo.backgroundBit = TM_BACKGROUND;
        }

        /* get image and program data */
        sxm_audio_util_extract_image_and_program_data(pMetaInfo->c.id,
                                                      pMetaInfo->p.pid,
                                                      pMetaInfo->pPix,
                                                      pMetaInfo->pBackground,
                                                      pMetaInfo->pLogo,
                                                      &pMetaInfo->valid,
                                                      &validBitInfo);

    } while (FALSE);
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts current ir playback progress information
 *
 * The routine provides playback progress information of what is currently
 * playing from IR buffer for TM channel.
 *
 * \param[out] pProgInfo  pointer to progress information structure which will
 *                        get populated
 *
 * \retval SXM_E_OK     metadata info provided
 * \retval SXM_E_STATE  service not running OK
 * \retval SXM_E_NOENT  data not available
 * \retval SXM_E_FAULT  bad function parameter
 *
 ********************************************************************************/
int sxm_tm_extract_cur_playback_progress_info(TM_CUR_PLAYBACK_PROGRESS_INFO_STRUCT * pProgInfo) {

    int rc = SXM_E_OK;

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
        if (!IS_TM_IN_PLAY_ON()) {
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

/*******************************************************************************
 *
 * \brief This function informs application that IR service has something to report.
 *
 * \param[in] status        callback status info
 *
 ********************************************************************************/
static void sxm_tm_req_app_callback(uint status) {
    BOOL appCallbackEnabled;
    DATA_LOCK();
    appCallbackEnabled = service.appCallbackEnabled;
    DATA_UNLOCK();

    /* if callbacks enabled pass on to callback service */
    if (appCallbackEnabled) {
        sxm_callback_req(service.appCallback, SXM_AUDIO_CALLBACK_TUNE_MIX, status);
    }
}

/*******************************************************************************//**
 *
 * \brief Requests ir operation to be performed
 *
 * The routine provides ability for application to control TM operation related
 * to IR playback functionality through a set of operation requests.
 *
 * \param[in] reqType     type of operation to be performed
 * \param[in] timeOffset  offset in time when applicable for operation requested
 *                        (otherwise ignored)
 * \param[in] mref        track mref when applicable for operation
 *                        requested (otherwise ignored)
 *
 * \retval TM_REQ_SUCCESS
 * request was accepted by TM service
 * \retval TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * service not running ok
 * \retval TM_REQ_FAIL_PROBLEM_QUEUEING_REQUEST
 * request rejected by TM service due internal service problem queueing the
 * request
 * \retval TM_REQ_FAIL_NOT_SUPPORTED
 * invalid request
 *
 ********************************************************************************/
TM_REQ_STATUS sxm_tm_issue_op_req_wbmd(TM_REQ_TYPE reqType, INT16 timeOffset, UINT32 mref) {

    TM_REQ_STATUS reqStatus;
    UNUSED_VAR(mref);

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {

        switch (reqType) {
            case TM_LIVE:
                reqStatus = sxm_tm_process_live_req();
                break;
            case TM_PLAY:
                reqStatus = sxm_tm_process_play_req();
                break;
            case TM_PAUSE:
                reqStatus = sxm_tm_process_pause_req();
                break;
            case TM_NEXT:
                reqStatus = sxm_tm_process_next_req();
                break;
            case TM_PREV:
                reqStatus = sxm_tm_process_prev_req();
                break;
            case TM_JUMP_TO_START:
                reqStatus = sxm_tm_process_jump_to_start_req();
                break;
            case TM_JUMP_TO_TIME_OFFSET:
                reqStatus = sxm_tm_process_jump_to_time_offset_req(timeOffset);
                break;
            case TM_JUMP_NEXT_RESUME:
                reqStatus = sxm_tm_process_jump_next_resume_req();
                break;
            case TM_JUMP_PREV_RESUME:
                reqStatus = sxm_tm_process_jump_prev_resume_req();
                break;
            case TM_JUMP_TO_START_RESUME:
                reqStatus = sxm_tm_process_jump_to_start_resume_req();
                break;
            case TM_JUMP_TO_TIME_OFFSET_RESUME:
                reqStatus = sxm_tm_process_jump_to_time_offset_resume_req(timeOffset);
                break;
            default:
                reqStatus = TM_REQ_FAIL_NOT_SUPPORTED;
                break;
        }
    } else {
        reqStatus = TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return reqStatus;
}

/*******************************************************************************
 *
 * \brief This function handles live request.
 *
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_live_req(void) {
    return TM_SEND_RET(TM_OP_LIVE);
}

/*******************************************************************************
 *
 * \brief This function handles play request.
 *
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_play_req(void) {
    return TM_SEND_RET(TM_OP_PLAY);
}

/*******************************************************************************
 *
 * \brief This function handles pause request.
 *
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_pause_req(void) {
    return TM_SEND_RET(TM_OP_PAUSE);
}

/*******************************************************************************
 *
 * \brief This function handles next track request.
 *
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_next_req(void) {
    return TM_SEND_RET(TM_OP_NEXT);
}

/*******************************************************************************
 *
 * \brief This function handles previous track request.
 *
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_prev_req(void) {
    return TM_SEND_RET(TM_OP_PREV);
}

/*******************************************************************************
 *
 * \brief This function handles jump to start request.
 *
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_to_start_req(void) {
    return TM_SEND_RET(TM_OP_JUMP_TO_START);
}

/*******************************************************************************
 *
 * \brief This function handles jump to time offset request.
 *
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_to_time_offset_req(INT16 timeOffset) {
    return TM_SEND_RET(TM_OP_JUMP_TO_TIME_OFFSET, timeOffset);
}

/*******************************************************************************
 *
 * \brief This function handles jump to next resume request.
 *
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_next_resume_req(void) {
    return TM_SEND_RET(TM_OP_JUMP_NEXT_RESUME);
}

/*******************************************************************************
 *
 * \brief This function handles jump to previous resume request.
 *
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_prev_resume_req(void) {
    return TM_SEND_RET(TM_OP_JUMP_PREV_RESUME);
}

/*******************************************************************************
 *
 * \brief This function handles jump to start resume request.
 *
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_to_start_resume_req(void) {
    return TM_SEND_RET(TM_OP_JUMP_TO_START_RESUME);
}

/*******************************************************************************
 *
 * \brief This function handles jump to time offset resume request.
 *
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_to_time_offset_resume_req(INT16 timeOffset) {
    return TM_SEND_RET(TM_OP_JUMP_TO_TIME_OFFSET_RESUME, timeOffset);
}

/*******************************************************************************
 *
 * \brief This function handles internal live processing under context of tm thread.
 *
 ********************************************************************************/
static void sxm_tm_process_live_req_int(void) {
    sxm_tm_process_generic_wbmd_req_resume_int(TM_LIVE_SUCCESS,
                                               TM_LIVE_FAIL,
                                               SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET,
                                               SXM_IR_BUFFER_LIVE);

}

/*******************************************************************************
 *
 * \brief This function handles internal play processing under context of hla audio thread.
 *
 ********************************************************************************/
static void sxm_tm_process_play_req_int(void) {
    sxm_tm_process_generic_wbmd_req_int(TM_PLAY_SUCCESS, TM_PLAY_FAIL, SXI8_PLAYBACK_CONTROL_PLAY, 0);
}

/*******************************************************************************
 *
 * \brief This function handles internal pause processing under context of hla audio thread.
 *
 ********************************************************************************/
static void sxm_tm_process_pause_req_int(void) {
    sxm_tm_process_generic_wbmd_req_int(TM_PAUSE_SUCCESS, TM_PAUSE_FAIL, SXI8_PLAYBACK_CONTROL_PAUSE, 0);
}

/*******************************************************************************
 *
 * \brief This function handles internal next processing under context of hla audio thread.
 *
 ********************************************************************************/
static void sxm_tm_process_next_req_int(void) {
    sxm_tm_process_generic_wbmd_req_int(TM_NEXT_SUCCESS, TM_NEXT_FAIL, SXI8_PLAYBACK_CONTROL_JUMP_TO_NEXT_TRACK, 0);
}

/*******************************************************************************
 *
 * \brief This function handles internal prev processing under context of hla audio thread.
 *
 ********************************************************************************/
static void sxm_tm_process_prev_req_int(void) {
    sxm_tm_process_generic_wbmd_req_int(TM_PREV_SUCCESS, TM_PREV_FAIL, SXI8_PLAYBACK_CONTROL_JUMP_TO_PREV_TRACK, 0);
}

/*******************************************************************************
 *
 * \brief This function handles internal jump to start processing under context of hla audio thread.
 *
 ********************************************************************************/
static void sxm_tm_process_jump_to_start_req_int(void) {
    sxm_tm_process_generic_wbmd_req_int(TM_JUMP_TO_START_SUCCESS,
                                        TM_JUMP_TO_START_FAIL,
                                        SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET,
                                        SXM_IR_BUFFER_START);
}

/*******************************************************************************
 *
 * \brief This function handles internal jump to time offset processing under context of hla audio thread.
 *
 ********************************************************************************/
static void sxm_tm_process_jump_to_time_offset_req_int(INT16 timeOffset) {
    sxm_tm_process_generic_wbmd_req_int(TM_JUMP_TO_TIME_OFFSET_SUCCESS,
                                        TM_JUMP_TO_TIME_OFFSET_FAIL,
                                        SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET,
                                        timeOffset);
}

/*******************************************************************************
 *
 * \brief This function handles internal jump to next resume processing under context of hla audio thread.
 *
 ********************************************************************************/
static void sxm_tm_process_jump_next_resume_req_int(void) {
    sxm_tm_process_generic_wbmd_req_resume_int(TM_JUMP_NEXT_RESUME_SUCCESS,
                                               TM_JUMP_NEXT_RESUME_FAIL,
                                               SXI8_PLAYBACK_CONTROL_JUMP_TO_NEXT_TRACK,
                                               0);
}

/*******************************************************************************
 *
 * \brief This function handles internal jump to prev resume processing under context of hla audio thread.
 *
 ********************************************************************************/
static void sxm_tm_process_jump_prev_resume_req_int(void) {
    sxm_tm_process_generic_wbmd_req_resume_int(TM_JUMP_PREV_RESUME_SUCCESS,
                                               TM_JUMP_PREV_RESUME_FAIL,
                                               SXI8_PLAYBACK_CONTROL_JUMP_TO_PREV_TRACK,
                                               0);
}

/*******************************************************************************
 *
 * \brief This function handles internal jump to start resume processing under context of hla audio thread.
 *
 ********************************************************************************/
static void sxm_tm_process_jump_to_start_resume_req_int(void) {
    sxm_tm_process_generic_wbmd_req_resume_int(TM_JUMP_TO_START_RESUME_SUCCESS,
                                               TM_JUMP_TO_START_RESUME_FAIL,
                                               SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET,
                                               SXM_IR_BUFFER_START);
}

/*******************************************************************************
 *
 * \brief This function handles internal jump to time offset processing under context of hla audio thread.
 *
 ********************************************************************************/
static void sxm_tm_process_jump_to_time_offset_resume_req_int(INT16 timeOffset) {
    sxm_tm_process_generic_wbmd_req_resume_int(TM_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS,
                                               TM_JUMP_TO_TIME_OFFSET_RESUME_FAIL,
                                               SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET,
                                               timeOffset);
}

/*******************************************************************************
 *
 * \brief This generic tune mix wbmd navigation function.
 *
 * \param[in] successDetail     notification detail value for success case
 * \param[in] failureDetail     notification detail value for failure case
 * \param[in] controlCmd        sxi command to perform operation
 * \param[in] timeOffset        time in seconds jumping to
 *
 * \note     Successful callback occurs after command response is received.
 *
********************************************************************************/
static void sxm_tm_process_generic_wbmd_req_int(TM_CALLBACK_DETAIL successDetail,
                                                TM_CALLBACK_DETAIL failureDetail,
                                                int controlCmd,
                                                INT16 timeOffset) {

    INT32 rc;
    SXMModulePlaybackControlErrorResponse error;

    do {
        if (IS_TM_CUR_PROCESSING_REQ_STATE()) {
            NOTIFY(TM_OPERATION_FAIL, TM_BUSY_PROCESSING_PREV_REQ);
            break;
        }

        if (!IS_TM_IN_PLAY_ON()) {
            NOTIFY(TM_OPERATION_FAIL, TM_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
            break;
        }

        /* perform selection  */
        rc = sxm_sxi8_playback_control_dispatch((UINT8)controlCmd, timeOffset);

        switch (rc) {
            case SXM_E_OK:
                /* no now playing dispatches sent by module when tune mix is paused */
                if ((controlCmd == SXI8_PLAYBACK_CONTROL_PAUSE) ||
                    (GET_NOW_PLAYING_SERVICE(service.lastNowPlayingDispatch.serviceState) == TUNEMIX_PLAYING) && (GET_NOW_PLAYING_STATE(service.lastNowPlayingDispatch.serviceState) == PAUSED)) {
                    NOTIFY(TM_OPERATION_SUCCESS, successDetail);
                } else {
                        sxm_tm_set_up_delayed_callback(TM_OPERATION_SUCCESS, successDetail, failureDetail);
                }
                break;
            case SXM_E_TIMEOUT:
                /* problem performing selection (assume sxi msg did not make it) */
                NOTIFY(TM_OPERATION_FAIL, TM_FAIL_SXI_TIMEOUT);
                break;
            case SXM_E_ERROR:
                /* playback control failed, return appropriate error */
                sxm_sxi8_playback_control_error_response_extract(&error);
                switch (error.errorCode) {
                    /* failure due to ignored command then there is no problem */
                    case AUDIO_PLAYBACK_IS_PAUSE:
                    case AUDIO_PLAYBACK_IN_PROGRESS:
                    case AUDIO_ALREADY_PLAYED_FROM_START:
                        NOTIFY(TM_OPERATION_SUCCESS, successDetail);
                        break;
                    case AUDIO_ALREADY_PLAYED_FROM_LIVE:
                    case JUMP_TO_TIME_OFFSET_0_IGNORED:
                        /* no now playing dispatches sent by module when tune mix is paused */
                        if (controlCmd == SXI8_PLAYBACK_CONTROL_PAUSE) {
                            NOTIFY(TM_OPERATION_SUCCESS, successDetail);
                        } else {
                            sxm_tm_set_up_delayed_callback(TM_OPERATION_SUCCESS, successDetail, failureDetail);
                        }
                        break;
                        /* failure due to bad command then report error */
                    case CTRL_OUT_OF_RANGE:
                    case CTRL_INVALID_FOR_CUR_AUDIO_SERVICE:
                    default:
                        NOTIFY(TM_OPERATION_FAIL, failureDetail);
                        break;
                }
                break;
        }
    } while (FALSE);
}

/*******************************************************************************
 *
 * \brief This generic tune mix wbmd navigation and resume play function.
 *
 * \param[in] successDetail     notification detail value for success case
 * \param[in] failureDetail     notification detail value for failure case
 * \param[in] controlCmd        sxi command to perform operation
 * \param[in] timeOffset        time in seconds jumping to
 *
 * \note     Successful callback occurs after command response is received.
 *
 ********************************************************************************/
static void sxm_tm_process_generic_wbmd_req_resume_int(TM_CALLBACK_DETAIL successDetail,
                                                       TM_CALLBACK_DETAIL failureDetail,
                                                       int controlCmd,
                                                       INT16 timeOffset) {

    INT32 rc;
    SXMModulePlaybackControlErrorResponse error;

    do {
        if (IS_TM_CUR_PROCESSING_REQ_STATE()) {
            NOTIFY(TM_OPERATION_FAIL, TM_BUSY_PROCESSING_PREV_REQ);
            break;
        }

        if (!IS_TM_IN_PLAY_ON()) {
            NOTIFY(TM_OPERATION_FAIL, TM_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
            break;
        }

        /* perform selection  */
        rc = sxm_sxi8_playback_control_dispatch((UINT8)controlCmd, timeOffset);

        if (rc == SXM_E_OK) {
            /* first part of command a success, now start play */
            rc = sxm_sxi8_playback_control_dispatch(SXI8_PLAYBACK_CONTROL_PLAY, 0);
            if (rc == SXM_E_OK) {
                sxm_tm_set_up_delayed_callback(TM_OPERATION_SUCCESS, successDetail, failureDetail);
            }
        }
        if (rc != SXM_E_OK) {
            /* problem performing selection (assume sxi msg did not make it) */
            if (rc == SXM_E_TIMEOUT) {
                NOTIFY(TM_OPERATION_FAIL, IR_FAIL_SXI_TIMEOUT);
            } else {
                /* playback control failed, return appropriate error */
                sxm_sxi8_playback_control_error_response_extract(&error);
                switch (error.errorCode) {
                    /* failure due to ignored command then there is no problem */
                    case AUDIO_PLAYBACK_IS_PAUSE:
                    case AUDIO_PLAYBACK_IN_PROGRESS:
                    case AUDIO_ALREADY_PLAYED_FROM_START:
                    case AUDIO_ALREADY_PLAYED_FROM_LIVE:
                    case JUMP_TO_TIME_OFFSET_0_IGNORED:
                        sxm_tm_set_up_delayed_callback(TM_OPERATION_SUCCESS, successDetail, failureDetail);
                        break;
                        /* failure due to bad command then report error */
                    case CTRL_OUT_OF_RANGE:
                    case CTRL_INVALID_FOR_CUR_AUDIO_SERVICE:
                    default:
                        NOTIFY(TM_OPERATION_FAIL, failureDetail);
                        break;
                }
            }
        }
    } while (FALSE);
}

/*******************************************************************************
 *
 * \brief Search for TM Cut in the Content Dispatch (list of TM cuts).
 *
 * \param[in] list              Pointer to the TM channel list to search
 * \param[in] item              TM Cut to search for
 *
 * \retval TRUE     Cut found in the list.
 * \retval FALSE    Cut not found in the list.
 *
 ********************************************************************************/
static BOOL sxm_tm_search_content(const SXMModuleTuneMixContentDispatch *list, const TmCutInfo *item) {
    BOOL bIsItemFound = FALSE;
    UINT8 count;

    for (count = 0; count < list->numCuts; count++) {
        if (memcmp(&list->tmCutInfo[count], item, sizeof(TmCutInfo)) == 0) {
            bIsItemFound = TRUE;
            break;
        }
    }
    return bIsItemFound;
}

/*******************************************************************************
 *
 * \brief Process a TM Content Dispatch.
 *
 * This function validates the dispatch data. Then it compares the dispatch data
 * to previous data. If new content is found or old content has been removed then
 * the user is notified by callback. The data is then sent to the WBMD service to
 * save the needed content as stored in the TM buffer.
 *
 * \param[in] pDispatch          Pointer to the dispatch message
 *
 ********************************************************************************/
void sxm_tm_process_content_dispatch(const SXMModuleTuneMixContentDispatch *pDispatch) {
    void *msgData;
    UINT8 count;
    UINT8 newCount = 0;
    BOOL bFound;
    BOOL bAdded = FALSE;
    BOOL bRemoved = FALSE;

    do {

        /* step 1: compare new list to previous to find added items */
        for (count = 0; count < pDispatch->numCuts; count++) {
            if (ISBITSET(pDispatch->tmCutInfo[count].cutData, MREF_VALID_BIT)) {
                newCount++;
                bFound = sxm_tm_search_content(&service.tmContent, &pDispatch->tmCutInfo[count]);
                /* item not in list, must be new, report this to WBMD service */
                if (bFound == FALSE) {
                    msgData = (void *)&(pDispatch->tmCutInfo[count]);
                    sxm_wbmd_send_message(msgData, sizeof(TmCutInfo), WBMD_TM_ADD_CONTENT_MSG);
                    bAdded = TRUE;
                }
            }
        }
        /* if any new items were found for the current TM channel then notify app */
        if (bAdded == TRUE) {
            NOTIFY(TM_LIST_NEW_ENTRY_ADDED, newCount);
        }
        /* step 2: compare previous list to new to find deleted items */
        for (count = 0; count < service.tmContent.numCuts; count++) {
            if (ISBITSET(service.tmContent.tmCutInfo[count].cutData, MREF_VALID_BIT)) {
                bFound = sxm_tm_search_content(pDispatch, &service.tmContent.tmCutInfo[count]);
                if (bFound == FALSE) {
                    msgData = (void *)&service.tmContent.tmCutInfo[count];
                    sxm_wbmd_send_message(msgData, sizeof(TmCutInfo), WBMD_TM_REMOVE_CONTENT_MSG);
                    bRemoved = TRUE;
                }
            }
        }
        /* if any old items were removed for the current TM channel then notify app */
        if (bRemoved == TRUE) {
            NOTIFY(TM_LIST_ONE_OR_MORE_OLD_ENTRY_REMOVED, pDispatch->numCuts);
        }
        service.tmContent = *pDispatch;
    } while (FALSE);
}

/*******************************************************************************//**
 *
 * \brief Sets overrides for tune mix channel
 *
 * The routine sets up overrides for a tune mix channel. Overrides
 * are used in channel selection sequence for tune mix channel.
 *
 * \param[in] skp         skipped channel override value
 * \param[in] lck         locked channel override value
 * \param[in] mat         mature channel override value
 * \param[in] uns         unsubscribed channel override value
 * \param[in] unr         play unrestricted channel override value
 *
 * \retval TM_REQ_SUCCESS
 * success â€“ overrides set
 * \retval TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM
 * invalid parameter
 * \retval TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * service is not running correctly
 *
 ********************************************************************************/
TM_REQ_STATUS sxm_tm_set_overrides(BOOL skp, BOOL lck, BOOL mat, BOOL uns, BOOL unr) {
    INT32 result;
    TM_REQ_STATUS rc = TM_REQ_SUCCESS;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        result = sxm_audio_set_overrides(skp, lck, mat, uns, unr);
        if (result != SXM_E_OK) {
            rc = TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }

    } else {
        rc = TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();
    return rc;
}


/*******************************************************************************//**
 *
 * \brief Gets overrides for tune mix channel
 *
 * The routine retrieves overrides for a tune mix channel. Overrides
 * are used in channel selection sequence for tune mix channel.
 *
 * \param[out] pSkp        pointer to skipped channel override value
 * \param[out] pLck        pointer to locked channel override value
 * \param[out] pMat        pointer to mature channel override value
 * \param[out] pUns        pointer to unsubscribed channel override value
 * \param[out] pUnr        pointer to play unrestricted channel value
 *
 * \retval TM_REQ_SUCCESS
 * success â€“ overrides set
 * \retval TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM
 * invalid parameter
 * \retval TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * service is not running correctly
 *
 ********************************************************************************/
TM_REQ_STATUS sxm_tm_get_overrides(BOOL *pSkp, BOOL *pLck, BOOL *pMat, BOOL *pUns, BOOL *pUnr) {

    TM_REQ_STATUS rc = TM_REQ_SUCCESS;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if ((pSkp != NULL) &&
            (pLck != NULL) &&
            (pMat != NULL) &&
            (pUns != NULL) &&
            (pUnr != NULL)) {

            sxm_audio_get_overrides(pSkp, pLck, pMat, pUns, pUnr);

        } else {
            rc = TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }
    } else {
        rc = TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Gets list of qualified music channels which can be used for tune mix channel definition
 *
 * \param[out] pMusicChannels  pointer to qualified music channels structure
 *                             which will get populated
 *
 * \retval TM_REQ_SUCCESS
 * success
 * \retval TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM
 * invalid parameter
 * \retval TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * service is not running correctly
 *
 ********************************************************************************/
TM_REQ_STATUS sxm_tm_get_qual_music_ch_list(TM_QUALIFIED_MUSIC_CHAN_INFO_STRUCT *pMusicChannels) {

    TM_REQ_STATUS rc = TM_REQ_SUCCESS;
    ushort i;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if (pMusicChannels != NULL) {

            pMusicChannels->sidCount = 0;

            /* go through sid list and only pick music channels */
            for (i = 0; i < SXI_SP_MAX_SID_CNT; i++) {
                if (sxm_tm_is_qualified_music_ch(i)) {
                    pMusicChannels->sidList[pMusicChannels->sidCount] = i;
                    pMusicChannels->sidCount++;
                }
            }
        } else {
            rc = TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }
    } else {
        rc = TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************
*
* \brief Check the Channel Table version and notify the TM service if it has.
*
* \param[in] ver        pointer to the Version of Versions table.
*
********************************************************************************/
void sxm_tm_notify_version(SXM_WBMD_VER *ver) {
    if (service.verChannelTable != ver->chVer) {
        sxm_hla_audio_send_hla_message(HLA_ATTR_CHANGED, NULL, 0);
    }                            
}

/*******************************************************************************
*
* \brief Sends a TM service-specific message
*
* \param[in] msgType        message type
* \param[in] msgData        pointer to message data
* \param[in] msgSize        message data size in bytes
*
* \retval  TRUE             Message sent successfully.
* \retval  FALSE            Message not sent successfully.
*
********************************************************************************/
static BOOL sxm_tm_send_message(TM_MSG_TYPE msgType, const void *msgData, uint msgSize) {
    return sxm_hla_audio_send_any_message(HLA_TM_SPECIFIC, msgType, msgData, msgSize, FALSE);
}

#endif /* !SXM_USE_GEN8 */
