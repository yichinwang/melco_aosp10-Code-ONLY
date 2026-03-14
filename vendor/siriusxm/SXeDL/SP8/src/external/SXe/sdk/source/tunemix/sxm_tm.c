    /******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_tm.c
 * \author Eugene Lopatukhin
 * \date 4/18/2013
 *
 * Implementation file for tune mix service
 ******************************************************************************/

#include "sxm_build.h"

#if (!SXM_USE_GEN8)

#include "sxm_sxi.h"
#include "sxm_tm_incl.h"
#include <instantreplay/sxm_ir_incl.h>
#include <util/sxm_callback_incl.h>
#include <util/sxm_noname_internal.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_timers_incl.h>
#include <util/sxm_audio_util_internal.h>
#include "sxm_audio.h"
#include <audio/sxm_audio_mode_tracker_incl.h>
#include <audio/sxm_audio_internal.h>

#if SXM_USE_WBMD_IR
#include "wbmd/sxm_wbmd_cut_internal.h"
#include "wbmd/sxm_wbmd_seg_internal.h"
#include "wbmd/sxm_wbmd_pg_internal.h"
#endif


#define MIN_MUSIC_CHAN_FOR_TM       (2)


/* tune mix channel numbers */
typedef enum {
    TM_CH_1_ID = SXI_SP_MIN_TUNEMIXID,
    TM_CH_2_ID,
    TM_CH_3_ID,
    TM_CH_4_ID,
    TM_CH_5_ID,
    TM_CH_6_ID,
    TM_CH_7_ID,
    TM_CH_8_ID,
    TM_CH_9_ID,
    TM_CH_10_ID,
    TM_CH_MIN_ID = TM_CH_1_ID,
    TM_CH_MAX_ID = TM_CH_10_ID,
} TM_CHANNEL_NUM;

/* TM service state operational state */
typedef enum {
    TM_NOT_IN_TUNE_MIX_MODE,            /**< inactive */
    TM_CH_TUNE_IN_PROGRESS,             /**< tuning to a tm channel, transitional state */
    TM_PLAY_MODE,                       /**< service active, in playing tuned tm channel content */
    TM_SUSPENDED_CH_UNAVAILABLE_MODE,   /**< formally active, but tm channel became un-available */
} TM_OP_STATE;

/* TM service message types */
typedef enum {
    TM_CHANNEL_DEFINE,
    TM_CHANNEL_UNDEFINE,
    TM_CHANNEL_SELECT,
    TM_OP_LIVE,
    TM_OP_PLAY,
    TM_OP_PAUSE,
    TM_OP_NEXT,
    TM_OP_PREV,
    TM_OP_JUMP_TO_START,
    TM_OP_JUMP_TO_PLAYBACK_ID,
    TM_OP_JUMP_TO_TIME_OFFSET,
    TM_OP_JUMP_NEXT_RESUME,
    TM_OP_JUMP_PREV_RESUME,
    TM_OP_JUMP_TO_START_RESUME,
    TM_OP_JUMP_TO_PLAYBACK_ID_RESUME,
    TM_OP_JUMP_TO_TIME_OFFSET_RESUME,
#if SXM_USE_WBMD_IR
    TM_OP_JUMP_TO_MREF,
    TM_OP_JUMP_TO_MREF_RESUME,
#endif
} TM_MSG_TYPE;

typedef struct tmChanDefInfoStruct {
    UINT16 chNum;
    INT32 sidCount;
    UINT16 sidList[TM_MAX_SID_COUNT_PER_TUNEMIX_CH];
} TM_CHAN_DEF_INFO_STRUCT;

/* Tune Mix service structure */
typedef struct
{
    /* operational state of tune mix service */
    TM_OP_STATE state;

    /* previous operational state of tune mix service */
    TM_OP_STATE prevState;

    /* tune mix channle information */
    BOOL chDefined[TM_MAX_TUNE_MIX_CH_COUNT];

    /* overrides for tune mix channels  -- should be of type (u)int to allow atomic read/write
       use volatile keyword to turn off compiler optimizations on it */
    volatile uint tm_ch_overrides[TM_MAX_TUNE_MIX_CH_COUNT];

    /* currently tuning tm channel, valid only in TM_CH_TUNE_IN_PROGRESS state */
    UINT16 curTuningTmId;

    /* currently tuned tm channel */
    UINT16 curTunedTmChSecondaryId;

    /* tm ir list data */
    IR_LIST_STRUCT  irList;

    /* sid of channel the last IrPlaybackMetadataInd is received for */
    ushort sid;

    /* pid of track the last IrPlaybackMetadataInd is received for */
    uint pid;

    /* protection from multiple tread simultaneous access */
    SXMMutex_t dataMutex;

    /* controls if application callbacks are turned on */
    BOOL appCallbackEnabled;

    /* notification callback registered by application */
    void(*appCallback)(int, int);

} TM_SERVICE_STRUCT;


/* private data */
/* tm service */
static TM_SERVICE_STRUCT service;

/* check if tm is currently handling request */
#define IS_TM_CUR_PROCESSING_REQ_STATE() (service.state == TM_CH_TUNE_IN_PROGRESS)

/* tm steady states */
#define IS_TM_IN_PLAY_ON() (service.state == TM_PLAY_MODE)

/* check if sf is active */
#define IS_TM_CURRENTLY_ON() \
    (IS_TM_IN_PLAY_ON() || (service.state == TM_CH_TUNE_IN_PROGRESS && service.prevState == TM_PLAY_MODE))

#define CHANGE_SERVICE_STATE(newState) ((service.prevState = service.state), (service.state = newState))

/* mapping of tune mix channels to tune mix id's */
static int tm_ch_to_id_map[] = 
{
    TM_CH_1_ID, TM_CH_2_ID, TM_CH_3_ID, TM_CH_4_ID, TM_CH_5_ID,
    TM_CH_6_ID, TM_CH_7_ID, TM_CH_8_ID, TM_CH_9_ID, TM_CH_10_ID
};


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
static void sxm_tm_process_channel_undefine_req_int(UINT8 chNum);
static void sxm_tm_process_channel_select_req_int(UINT8 chNum);

static void sxm_tm_req_app_callback(uint status);

/* operation requests */
static TM_REQ_STATUS sxm_tm_process_live_req(void);
static TM_REQ_STATUS sxm_tm_process_play_req(void);
static TM_REQ_STATUS sxm_tm_process_pause_req(void);
static TM_REQ_STATUS sxm_tm_process_next_req(void);
static TM_REQ_STATUS sxm_tm_process_prev_req(void);
static TM_REQ_STATUS sxm_tm_process_jump_to_start_req(void);
static TM_REQ_STATUS sxm_tm_process_jump_to_playback_id_req(UINT16 playbackId);
static TM_REQ_STATUS sxm_tm_process_jump_to_time_offset_req(INT16 timeOffset);
static TM_REQ_STATUS sxm_tm_process_jump_next_resume_req(void);
static TM_REQ_STATUS sxm_tm_process_jump_prev_resume_req(void);
static TM_REQ_STATUS sxm_tm_process_jump_to_start_resume_req(void);
static TM_REQ_STATUS sxm_tm_process_jump_to_playback_id_resume_req(UINT16 playbackId);
static TM_REQ_STATUS sxm_tm_process_jump_to_time_offset_resume_req(INT16 timeOffset);

#if SXM_USE_WBMD_IR
static TM_REQ_STATUS sxm_tm_process_jump_to_mref_req(UINT32 mref);
static TM_REQ_STATUS sxm_tm_process_jump_to_mref_resume_req(UINT32 mref);
#endif

/* internal processing hla audio thread context */

static void sxm_tm_process_live_req_int(void);
static void sxm_tm_process_play_req_int(void);
static void sxm_tm_process_pause_req_int(void);
static void sxm_tm_process_next_req_int(void);
static void sxm_tm_process_prev_req_int(void);
static void sxm_tm_process_jump_to_start_req_int(void);
static void sxm_tm_process_jump_to_playback_id_req_int(UINT16 playbackId);
static void sxm_tm_process_jump_to_time_offset_req_int(INT16 timeOffset);
static void sxm_tm_process_jump_next_resume_req_int(void);
static void sxm_tm_process_jump_prev_resume_req_int(void);
static void sxm_tm_process_jump_to_start_resume_req_int(void);
static void sxm_tm_process_jump_to_playback_id_resume_req_int(UINT16 playbackId);
static void sxm_tm_process_jump_to_time_offset_resume_req_int(INT16 timeOffset);

#if SXM_USE_WBMD_IR
static void sxm_tm_process_jump_to_mref_req_int(UINT32 mref);
static void sxm_tm_process_jump_to_mref_resume_req_int(UINT32 mref);
static void sxm_tm_process_generic_wbmd_req_int(TM_CALLBACK_DETAIL successDetail, TM_CALLBACK_DETAIL failureDetail, int controlCmd, UINT32 mref);
#endif

static void sxm_tm_process_generic_req_int(TM_CALLBACK_DETAIL successDetail, int controlCmd, INT16 timeOffset, UINT16 playbackId);

static BOOL sxm_tm_is_subscribed_and_avail_ch(int sid);

/* Private macros */
#define DATA_LOCK() sxm_mutex_lock(&service.dataMutex)
#define DATA_UNLOCK() sxm_mutex_unlock(&service.dataMutex)

#define ARG_TYPE(...) EXPAND(GET_ARG_1(__VA_ARGS__))
#define ARG_DETAIL(...) EXPAND(GET_ARG_2(__VA_ARGS__,TM_DETAIL_NONE))
#define ARG_SID(...) EXPAND(GET_ARG_3(__VA_ARGS__,0,0))

#define NOTIFY_APP(t,d,s) sxm_tm_req_app_callback(SET_TM_CALLBACK_STATUS_SID_CH(t,d,s))
#define NOTIFY(...) EXPAND(NOTIFY_APP(ARG_TYPE(__VA_ARGS__),ARG_DETAIL(__VA_ARGS__),ARG_SID(__VA_ARGS__)))

/*******************************************************************************
 *
 * Function    :  sxm_tm_start
 *
 * Description :  This function starts Tune Mix service.
 *
 * Parameters  :
 *          1  :  callback = pointer to callback function which will get called when application
 *             :  need to be notified by the service.
 *
 * Returns     :  SXM_E_OK on successful start error code otherwise
 *
 * Note        :  A part of HLA initialization procedure
 *             :  Executed under exclusive lock. Must be free of other HLA locks.
 ********************************************************************************/
int sxm_tm_start(void(*callback)(int, int)) {

    int rc = SXM_E_NOMEM;

    /* initialize service memory */
    memset(&service, 0, sizeof(service));

    /* create data protection mutex (recursive) */
    if (sxm_mutex_init(&service.dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == SXM_EPAL_OK) {

        service.appCallback = callback;
        service.appCallbackEnabled = TRUE;
        service.state = TM_NOT_IN_TUNE_MIX_MODE;
        service.prevState = TM_NOT_IN_TUNE_MIX_MODE;
        rc = SXM_E_OK;
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_stop
 *
 * Description :  This function stops Tune Mix service and frees up its resources.
 *
 * Parameters  :
 *
 * Returns     :  SXM_E_OK on successful stop and error code otherwise.
 *             :
 *
 * Note        :  A part of HLA termination procedure
 *             :  Executed under exclusive lock. Must be free of other HLA locks.
 ********************************************************************************/
void sxm_tm_stop(void) {

    sxm_ir_list_flush(&service.irList, &service.dataMutex);

    /* free up mutex */
    sxm_mutex_destroy(&service.dataMutex);

    /* inform app service is stopped */
    NOTIFY(TM_SERVICE_STOPPED);
    service.appCallbackEnabled = FALSE;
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
 ********************************************************************************/
void sxm_tm_application_callback_enable(BOOL enable) {

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        service.appCallbackEnabled = enable;
    }
    SERVICE_UNLOCK();
}

/*******************************************************************************//**
 *
 * \brief Defines and adds tune mix channel
 * 
 * The routine defines Tune Mix (TM) channel. After Tune Mix channel is defined
 * it becomes selectable.
 *
 * \param[in]  tmChNumber  tune mix channel number 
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
 ********************************************************************************/
TM_REQ_STATUS sxm_tm_channel_define(UINT8 tmChNumber, INT32 sidCount, UINT16 *sidList, INT32 *remSidCnt, UINT16 *remSidList) {

    int i, version;
    TM_REQ_STATUS rc = TM_REQ_SUCCESS;
    TM_CHAN_DEF_INFO_STRUCT chanDefInfo;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {

        if ((sidList != NULL) && (remSidCnt != NULL) && (remSidList != 0) &&
            IS_IN_RANGE(sidCount, TM_MIN_SID_COUNT_PER_TUNEMIX_CH, TM_MAX_SID_COUNT_PER_TUNEMIX_CH) &&
            IS_IN_RANGE(tmChNumber, TM_MIN_CH_NUM, TM_MAX_CH_NUM)) {

            /* set up channel definition info (internally handled as 0-relative) */
            chanDefInfo.chNum = (UINT16)(tmChNumber - 1);
            chanDefInfo.sidCount = 0;

            /* nothing removed */
            (*remSidCnt) = 0;

            for (i = 0; i < sidCount; i++) {
                if (sxm_tm_is_subscribed_and_avail_ch(sidList[i]) &&
                    sxm_tm_is_qualified_music_ch(sidList[i])) {
                    /* add to valid list */
                    chanDefInfo.sidList[chanDefInfo.sidCount++] = sidList[i];
                } else {
                    /* add to removed list */
                    remSidList[(*remSidCnt)++] = sidList[i];
                }
            }

            if ((HLA_AUDIO_IMPL(extract_chmeta_ver, &version) == SXM_E_OK) && (audio_is_lineup_completed() == TRUE) &&
                (chanDefInfo.sidCount >= MIN_MUSIC_CHAN_FOR_TM)) {
                /* issue request to do tune mix channel definition */
                if (!TM_SEND(TM_CHANNEL_DEFINE, chanDefInfo)) {
                    rc = TM_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
                }
            } else {
                rc = TM_REQ_FAIL_NOT_ENOUGH_QUALIFIED_MUSIC_CHANNELS;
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

    byte cct;
    BOOL rc = FALSE;

    /* get channel content type for this sid  */
    /* Is it a MUSIC content channel ? */
    if ((sxm_sxi_extract_channel_content_type(sid, &cct) == SXM_E_OK) &&  (cct == CH_CONTENT_TYPE_MUSIC_BY_PID)) {
            /* YES -- it is a MUSIC content channel */
            rc = TRUE;
        }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_is_subscribed_and_avail_ch
 *
 * Description :  This function check if sid is a subscribed and available.
 *
 * Parameters  :
 *          1  :  sid = sid being checked
 *
 * Returns     :  TRUE if sid is a subscribed and availabe and FALSE otherwise
 *
 * Note        :
 ********************************************************************************/
static BOOL sxm_tm_is_subscribed_and_avail_ch(int sid) {

    SXMChannel c;
    BOOL rc = FALSE;

    if (sxm_sxi_extract_channel(sid, &c) == SXM_E_OK) {

         if((((c.attr & SXI_CHAN_ATTRIBUTE_NOT_SUBSCRIBED) && (c.attr & SXI_CHAN_ATTRIBUTE_FREE_TO_AIR) == 0))||
            (c.attr & SXI_CHAN_ATTRIBUTE_NOT_AVAILABLE)) {
            rc = FALSE;
         } else {
            rc = TRUE;
         }
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Removes tune mix channel
 * 
 * The routine removes TM channel. After Tune Mix channel is undefined it can
 * no longer be selected.
 *
 * \param[in] tmChNumber  tune mix channel number to undefine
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
TM_REQ_STATUS sxm_tm_channel_undefine(UINT8 tmChNumber) {

    TM_REQ_STATUS rc = TM_REQ_SUCCESS;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if (IS_IN_RANGE(tmChNumber, TM_MIN_CH_NUM, TM_MAX_CH_NUM)) {

            /* make it 0 relative */
            tmChNumber--;

            /* issue request to do tune mix channel removal */
            if (!TM_SEND(TM_CHANNEL_UNDEFINE, tmChNumber)) {
                rc = TM_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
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

/*******************************************************************************//**
 *
 * \brief Selects tune mix channel
 * 
 * The routine tunes requested TM channel. Tune Mix channel has to be defined
 * before it can be tuned.
 *
 * \param[in] tmChNumber  tune mix channel number (1-10)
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
TM_REQ_STATUS sxm_tm_channel_tune(UINT8 tmChNumber) {

    TM_REQ_STATUS rc = TM_REQ_SUCCESS;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if (IS_IN_RANGE(tmChNumber, TM_MIN_CH_NUM, TM_MAX_CH_NUM)) {

            /* make it 0 relative */
            tmChNumber--;

            /* issue request to do tune mix channel select */
            if (!TM_SEND(TM_CHANNEL_SELECT, tmChNumber)) {
                rc = TM_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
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

/*******************************************************************************//**
 *
 * \brief Populates supplied data structure with list contents
 *
 * The routine provides current councontent of ir buffer.
 * One entry, whole list or partial consecutive pieces of the list can be
 * retrieved.
 *
 * \param[out] pEntry        pointer to the array of IR_STORED_TRACK_INFO_STRUCT
 *                           where list data will be copied to
 * \param[in]  startEntry    specifies starting point for getting list entries.
 *                           Can be used for efficiency if partial list needed.
 * \param[in]  playbackId    used to get data from any location on the list.
 *                           Allows ability to retrieve arbitrary chunks of
 *                           list by multiple calls. This field is ignored if
 *                           getting First or Last list entry.
 * \param[in]  getDirection  used in conjunction with playbackId to specify
 *                           which direction relative to entry corresponding to
 *                           playbackId. This field is ignored if getting First or Last
 *                           list entry.
 * \param[in]  getCount      maximum number of entries which can be copied
 * \param[out] actCount      actual number of entries copied.
 * 
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service not started or running OK or the current channel is not a TuneMix channel
 * \retval SXM_E_NOENT  data not available
 * \retval SXM_E_INVAL  invalid parameter
 *
 * \note
 * This is a wrapper for sxm_ir_list_get_list_entries which follows SDK naming
 * convention.
 *
 ********************************************************************************/
int sxm_tm_extract_ir_list(IR_STORED_TRACK_INFO_STRUCT *pEntry, IR_LIST_ENTRY_SPECIFIER_LOCATION startEntry, UINT16 playbackId,
        IR_LIST_SPECIFIER_DIRECTION getDirection, uint getCount, uint *actCount) {

    int rc;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK() && IS_TM_CURRENTLY_ON()) {
        rc =  sxm_ir_list_get_list_entries(&service.irList, &service.dataMutex, pEntry, startEntry,
                                      playbackId, getDirection, getCount, actCount);
    } else {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Populates supplied data structure with current tm channel contents
 * 
 * The routine provides channel information of what is stored in modules IR
 * buffer for currently playing TM channel.
 *
 * \param[out] pTmChannelInfo  pointer to the channel structure which will
 *                             be populated
 * 
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service not started or running OK
 * \retval SXM_E_FAULT  null argument
 *
 ********************************************************************************/
int sxm_tm_extract_cur_tm_channel(TM_CUR_CHANNEL_INFO_STRUCT *pTmChannelInfo) {

    int rc;

    /* make sure valid pointer */
    if (pTmChannelInfo != NULL) {

        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() && IS_TM_CURRENTLY_ON()) {

            ushort sid;

            DATA_LOCK();
            sid = service.sid;
            DATA_UNLOCK();

            rc = sxm_audio_extract_channel_internal(sid, &pTmChannelInfo->irChannelObj);

        } else {
            rc = SXM_E_STATE;
        }
        SERVICE_UNLOCK();

    } else {
        rc = SXM_E_FAULT;
    }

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
        curNumOfEntries = service.irList.curNumOfEntries;
        DATA_UNLOCK();
    }
    SERVICE_UNLOCK();

    return curNumOfEntries;
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process
 *
 * Description :  TM service processing done here.
 *
 * Parameters  :
 *             :  msgType = type of message
 *             :  msgData = message data
 *             :  msgSize = message data size
 *
 * Returns     :
 *
 * Note        :  Executed in the context of HLA service thread, all private data
 *                are valid and HLA is running for sure. No extra checks
 *                needed here and in the callees.
 ********************************************************************************/
void sxm_tm_process(uint msgType, const void * msgData, uint msgSize) {

    switch(msgType) {
        case TM_CHANNEL_DEFINE:
            if (NULL != msgData && sizeof(TM_CHAN_DEF_INFO_STRUCT) == msgSize) {
                sxm_tm_process_channel_define_req_int((const TM_CHAN_DEF_INFO_STRUCT *)msgData);
            }
            break;
        case TM_CHANNEL_UNDEFINE:
            if (NULL != msgData && sizeof(UINT8) == msgSize) {
                sxm_tm_process_channel_undefine_req_int(*(UINT8 *)msgData);
            }
            break;
        case TM_CHANNEL_SELECT:
            if (NULL != msgData && sizeof(UINT8) == msgSize) {
                sxm_tm_process_channel_select_req_int(*(UINT8 *)msgData);
            }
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
        case TM_OP_JUMP_TO_PLAYBACK_ID:
            if (NULL != msgData && sizeof(UINT16) == msgSize) {
                sxm_tm_process_jump_to_playback_id_req_int(*(UINT16 *)msgData);
            }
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
        case TM_OP_JUMP_TO_PLAYBACK_ID_RESUME:
            if (NULL != msgData && sizeof(UINT16) == msgSize) {
                sxm_tm_process_jump_to_playback_id_resume_req_int(*(UINT16 *)msgData);
            }
            break;
        case TM_OP_JUMP_TO_TIME_OFFSET_RESUME:
            if (NULL != msgData && sizeof(INT16) == msgSize) {
                sxm_tm_process_jump_to_time_offset_resume_req_int(*(INT16 *)msgData);
            }
            break;
#if SXM_USE_WBMD_IR
        case TM_OP_JUMP_TO_MREF:
            if (NULL != msgData && sizeof(UINT32) == msgSize) {
                sxm_tm_process_jump_to_mref_req_int(*(UINT32 *)msgData);
            }
            break;
        case TM_OP_JUMP_TO_MREF_RESUME:
            if (NULL != msgData && sizeof(UINT32) == msgSize) {
                sxm_tm_process_jump_to_mref_resume_req_int(*(UINT32 *)msgData);
            }
            break;
#endif
        default:
            break;
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_channel_define_req_int
 *
 * Description :  This function defines tune mix channel
 *
 * Parameters  :
 *          1  :  pData = pointer to info to define tune mix channel.
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_channel_define_req_int(const TM_CHAN_DEF_INFO_STRUCT * pChanDefInfo) {

    if (sxm_sxi_chan_attrib_list((SXI_ATTRIBUTE_APPLY_TUNE_MIX_CH1 + pChanDefInfo->chNum),
            pChanDefInfo->sidCount,
            pChanDefInfo->sidList) == SXM_E_OK) {

        /* mark channel as defined */
        service.chDefined[pChanDefInfo->chNum] = TRUE;

        NOTIFY(TM_OPERATION_SUCCESS, TM_CH_DEFINE_SUCCESS);

    } else {
        NOTIFY(TM_OPERATION_FAIL, TM_CH_DEFINE_FAIL);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_channel_undefine_req_int
 *
 * Description :  This function undefines tune mix channel
 *
 * Parameters  :
 *          1  :  pData = pointer to tune mix channel to undefine
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_channel_undefine_req_int(UINT8 chNum) {

    if (service.chDefined[chNum] == TRUE) {

        if (sxm_sxi_chan_attrib_list((SXI_ATTRIBUTE_APPLY_TUNE_MIX_CH1 + chNum), 0, NULL) == SXM_E_OK) {

            /* mark channel as undefined */
            service.chDefined[chNum] = FALSE;

            NOTIFY(TM_OPERATION_SUCCESS, TM_CH_UNDEFINE_SUCCESS);

        } else {
            NOTIFY(TM_OPERATION_FAIL, TM_FAIL_SXI_TIMEOUT);
        }

    } else {
        NOTIFY(TM_OPERATION_FAIL, TM_INVALID_TUNE_MIX_CHANNEL);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_channel_select_req_int
 *
 * Description :  This function undefines tune mix channel
 *
 * Parameters  :
 *          1  :  pData = pointer to tune mix channel to select
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_channel_select_req_int(UINT8 chNum) {

    /* are in the middle of processing request */
    if (!IS_TM_CUR_PROCESSING_REQ_STATE()) {

        service.curTuningTmId = (UINT16)tm_ch_to_id_map[chNum];

        /* perform selection  */
        if (sxm_sxi_tune(SXI_USE_CHAN_TO_TUNE,
            service.curTuningTmId,
            0,
            (int)service.tm_ch_overrides[chNum],
            SXI_I2S_PATH_ENABLED) == SXM_E_OK) {

            CHANGE_SERVICE_STATE(TM_CH_TUNE_IN_PROGRESS);

        } else {
            /* problem performing selection (assume sxi msg did not make it) */
            NOTIFY(TM_OPERATION_FAIL, TM_FAIL_SXI_TIMEOUT);
        }
    } else {
        /* ignore until finish previous request */
        NOTIFY(TM_OPERATION_FAIL, TM_BUSY_PROCESSING_PREV_REQ);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_list_flush_and_notify
 *
 * Description :  Flushes the list of tracks and notifies application about it.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_list_flush_and_notify(void)
{
    if (service.irList.curNumOfEntries) {
        sxm_ir_list_flush(&service.irList, &service.dataMutex);
        NOTIFY(TM_IR_LIST_FLUSHED);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_channel_select_ind
 *
 * Description :  This function processing of channel select indication sxi message.
 *
 * Parameters  :
 *          1  :  ind = pointer to the parsed indication
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_tm_process_channel_select_ind(const AudioTune * ind) {

    switch (service.state) {
        case TM_NOT_IN_TUNE_MIX_MODE:
            switch (ind->code) {
                case IC_TUNEMIX_NOMINAL:
                    service.curTunedTmChSecondaryId = ind->secid;
                    DATA_LOCK();
                    service.sid = ind->sid;
                    service.pid = ind->p.pid;
                    DATA_UNLOCK();
                    CHANGE_SERVICE_STATE(TM_PLAY_MODE);
                    NOTIFY(TM_OPERATION_SUCCESS, TM_CHANNEL_SELECT_SUCCESS, service.curTunedTmChSecondaryId);
                    sxm_audio_mode_tracker_set_active_mode(AUDIO_MODE_TM_ACTIVE);
                    break;
                default:
                    break;
            }
            break;
        case TM_CH_TUNE_IN_PROGRESS:
            switch (ind->code) {
                case IC_TUNEMIX_NOMINAL:
                    if (ind->secid == service.curTuningTmId) {
                        /* handle case of same tune mix channel being tuned */
                        if (service.curTunedTmChSecondaryId != ind->secid) {
                            sxm_tm_list_flush_and_notify();
                        }
                        service.curTunedTmChSecondaryId = ind->secid;
                        DATA_LOCK();
                        service.sid = ind->sid;
                        service.pid = ind->p.pid;
                        DATA_UNLOCK();
                        CHANGE_SERVICE_STATE(TM_PLAY_MODE);
                        NOTIFY(TM_OPERATION_SUCCESS, TM_CHANNEL_SELECT_SUCCESS, service.curTunedTmChSecondaryId);
                        sxm_audio_mode_tracker_set_active_mode(AUDIO_MODE_TM_ACTIVE);
                    }
                    break;
                default:
                    break;
            }
            break;
        case TM_PLAY_MODE:
        case TM_SUSPENDED_CH_UNAVAILABLE_MODE:
            switch (ind->code) {
                case IC_NOMINAL:
                    CHANGE_SERVICE_STATE(TM_NOT_IN_TUNE_MIX_MODE);
                    service.curTunedTmChSecondaryId = 0;
                    DATA_LOCK();
                    service.sid = 0;
                    service.pid = 0;
                    DATA_UNLOCK();
                    sxm_tm_list_flush_and_notify();
                    sxm_audio_mode_tracker_drop_active_mode(AUDIO_MODE_TM_ACTIVE);
                    break;
                case IC_FLASH_EVENT_NOMINAL:
                case IC_SCAN_NOMINAL:
                case IC_BULLETIN_NOMINAL:
                    CHANGE_SERVICE_STATE(TM_NOT_IN_TUNE_MIX_MODE);
                    sxm_audio_mode_tracker_drop_active_mode(AUDIO_MODE_TM_ACTIVE);
                    break;
                case IC_TUNEMIX_NOMINAL:
                    service.curTunedTmChSecondaryId = ind->secid;
                    DATA_LOCK();
                    service.sid = ind->sid;
                    service.pid = ind->p.pid;
                    DATA_UNLOCK();
                    break;
                default:
                    break;
            }
            break;
        default:
            break;
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_ir_record_info_ind
 *
 * Description :  This function is used to process IrRecordMetadataInd message.
 *
 * Parameters  :
 *          1  :  pData = pointer to message payload
 * Returns     :
 *             :
 *
 * Note        : no need to lock anything since processing is serialized
 ********************************************************************************/
void sxm_tm_process_ir_record_info_ind(const IRRecordInfoInd * ind) {

    IR_STORED_TRACK_INFO_STRUCT trackInfo;
    uint entriesRemovedCount = 0;

    if (ind->code == IC_TUNEMIX_NOMINAL) {

        /* make sure recording is active */
        if (ind->ri.state == SXI_IR_RECORDING_ACTIVE) {

            /* go through the list starting with oldest, deleting entries until get to the matching id  */
            while (sxm_ir_list_get_oldest_list_entry(&service.irList, &service.dataMutex, &trackInfo) == SXM_E_OK) {

                if (ind->ri.oldest_id != trackInfo.ris.id) {

                    if (sxm_ir_list_remove_oldest_list_entry(&service.irList, &service.dataMutex) == SXM_E_OK) {
                        entriesRemovedCount++;
                    }
                } else {
                    break;
                }
            }

            /* inform application newest entry updated */
            if (sxm_ir_list_update_newest_entry_duration(&service.irList, &service.dataMutex, ind->ri.newest_id, ind->ri.newest_dur)) {
                NOTIFY(TM_LIST_NEW_ENTRY_UPDATED);
            }

            /* inform application oldest entry updated */
            if (sxm_ir_list_update_oldest_entry_duration(&service.irList, &service.dataMutex, ind->ri.oldest_dur)) {
                NOTIFY(TM_LIST_OLDEST_ENTRY_UPDATED);
            }

            /* inform application if entries removed */
            if (entriesRemovedCount > 0) {
                /* generate one callback even if more then one entry removed */
                NOTIFY(TM_LIST_ONE_OR_MORE_OLD_ENTRY_REMOVED, service.irList.curNumOfEntries);
            }
        }
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_ir_record_metadata_ind
 *
 * Description :  This function is used to process IrRecordMetadataInd message.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        : no need to lock anything since processing is serialized
 ********************************************************************************/
void sxm_tm_process_ir_record_metadata_ind(const IRRecordMetadataInd * ind) {

    IR_STORED_TRACK_INFO_STRUCT irTrackInfoNew;
    IR_STORED_TRACK_INFO_STRUCT irTrackInfoNewestOnList;

    if (ind->code == IC_TUNEMIX_NOMINAL) {

        /* get parsed data from indication */
        if (ind->cb.id != 0) {

            irTrackInfoNew.ris = ind->is;
            irTrackInfoNew.rd = ind->d;
            irTrackInfoNew.rp = ind->p;

            /* carry channel number with each track (needed for tune mix)*/
            irTrackInfoNew.chNum = ind->cb.id;

#if SXM_USE_WBMD_IR
            irTrackInfoNew.wbmdCutInfo.valid = 0;
            irTrackInfoNew.wbmdProgInfo.valid = 0;
            irTrackInfoNew.wbmdSegInfo.valid = 0;
#endif

            if (sxm_ir_list_get_newest_list_entry(&service.irList, &service.dataMutex, &irTrackInfoNewestOnList) == SXM_E_OK) {

                /* determine if update to existing entry or adding a new one */
                if (irTrackInfoNew.ris.id == irTrackInfoNewestOnList.ris.id) {

                    if (sxm_ir_list_update_newest_list_entry(&service.irList, &service.dataMutex, &irTrackInfoNew) == SXM_E_OK) {
                        NOTIFY(TM_LIST_NEW_ENTRY_UPDATED);
                    }
                } else {
                    /* only if beggining stored or not beginning or end in case land at live point */
                    if ( ((irTrackInfoNew.ris.status & SXI_IR_BEGINNING_STORED) && !(irTrackInfoNew.ris.status & SXI_IR_ENDING_STORED)) ||
                        (!(irTrackInfoNew.ris.status & SXI_IR_BEGINNING_STORED) &&
                            !(irTrackInfoNew.ris.status & SXI_IR_ENDING_STORED) &&
                            (irTrackInfoNew.ris.id == irTrackInfoNewestOnList.ris.id))) {

                        if (sxm_ir_list_add_newest_list_entry(&service.irList, &service.dataMutex, &irTrackInfoNew) == SXM_E_OK) {
                            NOTIFY(TM_LIST_NEW_ENTRY_ADDED, service.irList.curNumOfEntries);
                        }
                    }
                }

            } else {

                /* list is empty start new one */
                sxm_ir_list_add_newest_list_entry(&service.irList, &service.dataMutex, &irTrackInfoNew);
                NOTIFY(TM_LIST_NEW_ENTRY_ADDED, service.irList.curNumOfEntries);
            }
        }
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_ir_playback_info_ind
 *
 * Description :  This function is used to process IrPlaybackInfoInd message.
 *
 * Parameters  :
 *          1  :  pData = pointer to message payload
 * Returns     :
 *
 * Note        : no need to lock anything since processing is serialized
 ********************************************************************************/
void sxm_tm_process_ir_playback_info_ind(const IRPlaybackInfoInd * ind) {

    if (ind->code == IC_TUNEMIX_NOMINAL) {
        /* inform application that new ir playback progress info is available */
        NOTIFY(TM_PLAYBACK_INFO);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_ir_playback_metadata_ind
 *
 * Description :  This function is used to process IrPlaybackMetadataInd message.
 *
 * Parameters  :
 *          1  :  pData = pointer to message payload
 * Returns     :
 *
 * Note        : no need to lock anything since processing is serialized
 ********************************************************************************/
void sxm_tm_process_ir_playback_metadata_ind(const IRPlaybackMetadataInd * ind) {

    if (ind->code == IC_TUNEMIX_NOMINAL) {

        DATA_LOCK();
        service.sid = ind->sid;
        service.pid = ind->p.pid;
        DATA_UNLOCK();

        /* inform application that new ir playback metadata is available */
        NOTIFY(TM_PLAYBACK_METADATA);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_display_advisory_ind
 *
 * Description :  This function is used to process DispAdvisoryInd message.
 *
 * Parameters  :
 *          1  :  pData = pointer to message payload
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_tm_process_display_advisory_ind(const SXMDisplay * ind) {

    TM_OP_STATE prev;

    switch (service.state) {
        case TM_NOT_IN_TUNE_MIX_MODE:
        case TM_SUSPENDED_CH_UNAVAILABLE_MODE:
            break;
        case TM_PLAY_MODE:
            switch (ind->code) {
                case IC_CHAN_UNAVAIL:
                case IC_CHAN_UNSUB:
                case IC_CHAN_LOCKED:
                case IC_CHAN_MATURE:
                    CHANGE_SERVICE_STATE(TM_SUSPENDED_CH_UNAVAILABLE_MODE);
                    NOTIFY(TM_MODE_SUSPENDED_CH_UNAVAILABLE);
                    break;
                default:
                    break;
            }
            break;
        case TM_CH_TUNE_IN_PROGRESS:
            switch (ind->code) {
                case IC_CHAN_UNAVAIL:
                    NOTIFY(TM_OPERATION_FAIL, TM_INVALID_TUNE_MIX_CHANNEL);
                    /* Going to previous state because the request could be sent from another TM playback */
                    prev = service.prevState;
                    CHANGE_SERVICE_STATE(prev);
                    NOTIFY(TM_OPERATION_FAIL, TM_CHANNEL_SELECT_FAIL);
                    break;
                case IC_CHAN_UNSUB:
                case IC_CHAN_LOCKED:
                case IC_CHAN_MATURE:
                    /* Going to previous state because the request could be sent from another TM playback */
                    prev = service.prevState;
                    CHANGE_SERVICE_STATE(prev);
                    NOTIFY(TM_OPERATION_FAIL, TM_CHANNEL_SELECT_FAIL);
                    break;
                default:
                    break;
            }
        default:
            break;
    }
}

/*******************************************************************************//**
 *
 * \brief Extracts current ir playback metadata information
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

    /* make sure valid pointer */
    if (pMetaInfo != NULL) {

        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() && IS_TM_CURRENTLY_ON()) {

            ushort sid;
            uint pid;

            DATA_LOCK();
            sid = service.sid;
            pid = service.pid;
            DATA_UNLOCK();

            rc = HLA_AUDIO_IMPL(extract_tm_cur_play_info, sid, pid, pMetaInfo);
            if (rc == SXM_E_OK) {

                /* get additional image data */
                validBitInfo.pixBit = TM_PIX;
                validBitInfo.logoBit = TM_LOGO;
                validBitInfo.backgroundBit = TM_BACKGROUND;
                validBitInfo.programBit = TM_PROGRAM;

                /* get image and program data */
                sxm_audio_util_extract_image_and_program_data(pMetaInfo->c.id, pMetaInfo->p.pid,
                    HLA_PIX_FIELD(pMetaInfo->pPix), HLA_IGS_FIELD(pMetaInfo->pBackground), HLA_IGS_FIELD(pMetaInfo->pLogo), HLA_EPG_FIELD(pMetaInfo->pProgram),
                    &pMetaInfo->valid, &validBitInfo);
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

    int rc;

    /* make sure valid pointer */
    if (pProgInfo != NULL) {

        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() && IS_TM_CURRENTLY_ON()) {
            /* get current playback progress info */
            rc = sxm_sxi_extract_ir_replay(&pProgInfo->r);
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
 * Function    :  sxm_tm_req_app_callback
 *
 * Description :  This function informs application that IR service has something to report.
 *
 * Parameters  :
 *          1  :  status = callback status info
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_req_app_callback(uint status) {

    /* if callbacks enabled pass on to callback service */
    if (service.appCallbackEnabled) {
        sxm_callback_req(service.appCallback, SXM_AUDIO_CALLBACK_TUNE_MIX, status);
    }
}

#if SXM_USE_WBMD_IR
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
 * \param[in] playbackId  track playback id when applicable for operation
 *                        requested (otherwise ignored)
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
TM_REQ_STATUS sxm_tm_issue_op_req_wbmd(TM_REQ_TYPE reqType, INT16 timeOffset, UINT16 playbackId, UINT32 mref) {

    TM_REQ_STATUS reqStatus;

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
            case TM_JUMP_TO_PLAYBACK_ID:
                reqStatus = sxm_tm_process_jump_to_playback_id_req(playbackId);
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
            case TM_JUMP_TO_PLAYBACK_ID_RESUME:
                reqStatus = sxm_tm_process_jump_to_playback_id_resume_req(playbackId);
                break;
            case TM_JUMP_TO_TIME_OFFSET_RESUME:
                reqStatus = sxm_tm_process_jump_to_time_offset_resume_req(timeOffset);
                break;
            case TM_JUMP_TO_MREF:
                reqStatus = sxm_tm_process_jump_to_mref_req(mref);
                break;
            case TM_JUMP_TO_MREF_RESUME:
                reqStatus = sxm_tm_process_jump_to_mref_resume_req(mref);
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
#endif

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
 * \param[in] playbackId  track playback id when applicable for operation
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

TM_REQ_STATUS sxm_tm_issue_op_req(TM_REQ_TYPE reqType, INT16 timeOffset, UINT16 playbackId) {
    TM_REQ_STATUS reqStatus;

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
            case TM_JUMP_TO_PLAYBACK_ID:
                reqStatus = sxm_tm_process_jump_to_playback_id_req(playbackId);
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
            case TM_JUMP_TO_PLAYBACK_ID_RESUME:
                reqStatus = sxm_tm_process_jump_to_playback_id_resume_req(playbackId);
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
 * Function    :  sxm_tm_process_live_req
 *
 * Description :  This function handles live request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_live_req(void) {
    return TM_SEND_RET(TM_OP_LIVE);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_play_req
 *
 * Description :  This function handles play request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_play_req(void) {
    return TM_SEND_RET(TM_OP_PLAY);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_pause_req
 *
 * Description :  This function handles pause request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_pause_req(void) {
    return TM_SEND_RET(TM_OP_PAUSE);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_next_req
 *
 * Description :  This function handles next track request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_next_req(void) {
    return TM_SEND_RET(TM_OP_NEXT);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_prev_req
 *
 * Description :  This function handles previous track request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_prev_req(void) {
    return TM_SEND_RET(TM_OP_PREV);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_start_req
 *
 * Description :  This function handles jump to start request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_to_start_req(void) {
    return TM_SEND_RET(TM_OP_JUMP_TO_START);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_playback_id_req
 *
 * Description :  This function handles jump to playback id request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_to_playback_id_req(UINT16 playbackId) {
    return TM_SEND_RET(TM_OP_JUMP_TO_PLAYBACK_ID, playbackId);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_time_offset_req
 *
 * Description :  This function handles jump to time offset request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_to_time_offset_req(INT16 timeOffset) {
    return TM_SEND_RET(TM_OP_JUMP_TO_TIME_OFFSET, timeOffset);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_next_resume_req
 *
 * Description :  This function handles jump to next resume request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_next_resume_req(void) {
    return TM_SEND_RET(TM_OP_JUMP_NEXT_RESUME);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_prev_resume_req
 *
 * Description :  This function handles jump to previous resume request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_prev_resume_req(void) {
    return TM_SEND_RET(TM_OP_JUMP_PREV_RESUME);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_start_resume_req
 *
 * Description :  This function handles jump to start resume request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_to_start_resume_req(void) {
    return TM_SEND_RET(TM_OP_JUMP_TO_START_RESUME);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_playback_id_resume_req
 *
 * Description :  This function handles jump to playback id resume request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_to_playback_id_resume_req(UINT16 playbackId) {
    return TM_SEND_RET(TM_OP_JUMP_TO_PLAYBACK_ID_RESUME, playbackId);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_playback_id_resume_req
 *
 * Description :  This function handles jump to time offset resume request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_to_time_offset_resume_req(INT16 timeOffset) {
    return TM_SEND_RET(TM_OP_JUMP_TO_TIME_OFFSET_RESUME, timeOffset);
}

#if SXM_USE_WBMD_IR
/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_mref_req
 *
 * Description :  This function handles jump to mref request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_to_mref_req(UINT32 mref) {
    return TM_SEND_RET(TM_OP_JUMP_TO_MREF, mref);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_mref_resume_req
 *
 * Description :  This function handles jump to mref resume request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static TM_REQ_STATUS sxm_tm_process_jump_to_mref_resume_req(UINT32 mref) {
    return TM_SEND_RET(TM_OP_JUMP_TO_MREF_RESUME, mref);
}
#endif

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_live_req_int
 *
 * Description :  This function handles internal live processing under context of tm thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_live_req_int(void) {
    sxm_tm_process_generic_req_int(TM_LIVE_SUCCESS, SXI_LIVE, 0, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_play_req_int
 *
 * Description :  This function handles internal play processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_play_req_int(void) {
    sxm_tm_process_generic_req_int(TM_PLAY_SUCCESS, SXI_PLAY, 0, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_pause_req_int
 *
 * Description :  This function handles internal pause processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_pause_req_int(void) {
    sxm_tm_process_generic_req_int(TM_PAUSE_SUCCESS, SXI_PAUSE, 0, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_next_req_int
 *
 * Description :  This function handles internal next processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_next_req_int(void) {
    sxm_tm_process_generic_req_int(TM_NEXT_SUCCESS, SXI_NEXT, 0, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_prev_req_int
 *
 * Description :  This function handles internal prev processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_prev_req_int(void) {
    sxm_tm_process_generic_req_int(TM_PREV_SUCCESS, SXI_PREVIOUS, 0, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_start_req_int
 *
 * Description :  This function handles internal jump to start processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_jump_to_start_req_int(void) {
    sxm_tm_process_generic_req_int(TM_JUMP_TO_START_SUCCESS, SXI_JUMP_TO_START, 0, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_playback_id_req_int
 *
 * Description :  This function handles internal jump to playback id processing under context of hla audio thread.
 *
 * Parameters  :
 *          1  :  pData = pointer to playback id of track jumping to
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_jump_to_playback_id_req_int(UINT16 playbackId) {
    sxm_tm_process_generic_req_int(TM_JUMP_TO_PLAYBACK_ID_SUCCESS, SXI_JUMP_TO_PLAYBACKID, 0, playbackId);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_time_offset_req_int
 *
 * Description :  This function handles internal jump to time offset processing under context of hla audio thread.
 *
 * Parameters  :
 *          1  :  pData = pointer to time offset where navigating to
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_jump_to_time_offset_req_int(INT16 timeOffset) {
    sxm_tm_process_generic_req_int(TM_JUMP_TO_TIME_OFFSET_SUCCESS, SXI_JUMP_TO_TIMEOFFSET, timeOffset, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_next_resume_req_int
 *
 * Description :  This function handles internal jump to next resume processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_jump_next_resume_req_int(void) {
    sxm_tm_process_generic_req_int(TM_JUMP_NEXT_RESUME_SUCCESS, SXI_NEXT_RESUME, 0, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_prev_resume_req_int
 *
 * Description :  This function handles internal jump to prev resume processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_jump_prev_resume_req_int(void) {
    sxm_tm_process_generic_req_int(TM_JUMP_PREV_RESUME_SUCCESS, SXI_PREVIOUS_RESUME, 0, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_start_resume_req_int
 *
 * Description :  This function handles internal jump to start resume processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_jump_to_start_resume_req_int(void) {
    sxm_tm_process_generic_req_int(TM_JUMP_TO_START_RESUME_SUCCESS, SXI_JUMP_TO_START_RESUME, 0, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_playback_id_resume_req_int
 *
 * Description :  This function handles internal jump to playback id resume processing under context of hla audio thread.
 *
 * Parameters  :
 *          1  :  pData = pointer to playback id of track jumping to
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_jump_to_playback_id_resume_req_int(UINT16 playbackId) {
    sxm_tm_process_generic_req_int(TM_JUMP_TO_PLAYBACK_ID_RESUME_SUCCESS, SXI_JUMP_TO_PLAYBACKID_RESUME, 0, playbackId);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_time_offset_resume_req_int
 *
 * Description :  This function handles internal jump to time offset processing under context of hla audio thread.
 *
 * Parameters  :
 *          1  :  timeOffset = time offset where navigating to
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_jump_to_time_offset_resume_req_int(INT16 timeOffset) {
    sxm_tm_process_generic_req_int(TM_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS, SXI_JUMP_TO_TIMEOFFSET_RESUME, timeOffset, 0);
}

#if SXM_USE_WBMD_IR

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_mref_req_int
 *
 * Description :  This function handles internal jump to playback id processing under context of hla audio thread.
 *
 * Parameters  :
 *          1  :  pData = pointer to mref of track jumping to
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_jump_to_mref_req_int(UINT32 mref) {
    sxm_tm_process_generic_wbmd_req_int(TM_JUMP_TO_MREF_SUCCESS, TM_JUMP_TO_MREF_FAIL, SXI_JUMP_TO_PLAYBACKID, mref);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_jump_to_mref_resume_req_int
 *
 * Description :  This function handles internal jump to playback id processing under context of hla audio thread.
 *
 * Parameters  :
 *          1  :  pData = pointer to mref of track jumping to
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_tm_process_jump_to_mref_resume_req_int(UINT32 mref) {
    sxm_tm_process_generic_wbmd_req_int(TM_JUMP_TO_MREF_RESUME_SUCCESS, TM_JUMP_TO_MREF_RESUME_FAIL, SXI_JUMP_TO_PLAYBACKID_RESUME, mref);
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_wbmd_update
 *
 * Description :  This function handles internal wbmd mref update.
 *
 * Parameters  :
 *          1  :  mRef = Updated metadata reference.
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_tm_process_wbmd_update(const UINT32 *mRef) {
    IR_STORED_TRACK_INFO_STRUCT irTrackInfoNew;
    UINT32 assocPGmRef = 0;
    UINT32 assocSGmRef = 0;
    BOOL updateNeeded = FALSE;
    UINT16 sid = SXM_GET_MREF_WSID(*mRef);

    if (sxm_audio_mode_tracker_is_active_mode(AUDIO_MODE_TM_ACTIVE)) {

        memset(&irTrackInfoNew, 0, sizeof(IR_STORED_TRACK_INFO_STRUCT));
        if (sxm_ir_list_get_newest_list_entry(&service.irList, &service.dataMutex, &irTrackInfoNew) == SXM_E_OK) {

            if (sxm_sxi_chno_to_sid(irTrackInfoNew.chNum) == sid) {
                sxm_wbmd_get_cut_info(sid, irTrackInfoNew.rp.pid, &irTrackInfoNew.wbmdCutInfo, &assocPGmRef, &assocSGmRef);

                if (irTrackInfoNew.rp.pid == irTrackInfoNew.wbmdCutInfo.pid) {
                    /* if info missing get it */
                    if (irTrackInfoNew.wbmdCutInfo.valid == 0) {
                        updateNeeded = TRUE;
                    }
                    if (irTrackInfoNew.wbmdSegInfo.valid == 0) {
                        sxm_wbmd_get_seg_info(sid, assocSGmRef, &irTrackInfoNew.wbmdSegInfo);
                        updateNeeded = TRUE;
                    }
                    if (irTrackInfoNew.wbmdProgInfo.valid == 0) {
                        sxm_wbmd_get_prg_info(sid, assocPGmRef, &irTrackInfoNew.wbmdProgInfo);
                        updateNeeded = TRUE;
                    }
                    if (updateNeeded) {
                        sxm_ir_list_update_newest_list_entry(&service.irList, &service.dataMutex, &irTrackInfoNew);
                    }
                }
            }
        }
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_generic_wbmd_req_int
 *
 * Description :  This generic tune mix wbmd navigation function.
 *
 * Parameters  :
 *          1  :  successDetail = notification detail value for success case
 *          2  :  failureDetail = notification detail value for failure case
 *          3  :  controlCmd = sxi command to perform operation
 *          4  :  mref = mref of track jumping to
 * Returns     :
 *
 * Note        :  Successful callback occurs after command response is received.
 ********************************************************************************/
static void sxm_tm_process_generic_wbmd_req_int(TM_CALLBACK_DETAIL successDetail, TM_CALLBACK_DETAIL failureDetail, int controlCmd, UINT32 mref) {

    UINT16 playbackId;

    if (IS_TM_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(TM_OPERATION_FAIL, TM_BUSY_PROCESSING_PREV_REQ);
        return;
    }

    if (!IS_TM_IN_PLAY_ON()) {
        NOTIFY(TM_OPERATION_FAIL, TM_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }

    if (!sxm_ir_list_get_playbackid_for_mref(&service.irList, &service.dataMutex, mref, &playbackId)) {
        NOTIFY(TM_OPERATION_FAIL, failureDetail);
    }

    /* perform selection  */
    if (sxm_sxi_ir_playback_control(controlCmd, 0, playbackId) != SXM_E_OK) {

        /* problem performing selection (assume sxi msg did not make it) */
        NOTIFY(TM_OPERATION_FAIL, TM_FAIL_SXI_TIMEOUT);
        return;
    }

    /* req went out ok
       module is always right !!!
       since it has accepted the request, it will process it as appropriate
       report success */
    NOTIFY(TM_OPERATION_SUCCESS, successDetail);
}

#endif

/*******************************************************************************
 *
 * Function    :  sxm_tm_process_generic_req_int
 *
 * Description :  This generic tune mix navigation function.
 *
 * Parameters  :
 *          1  :  successDetail = notification detail value for success case
 *          2  :  controlCmd = sxi command to perform operation
 *          3  :  timeOffset = relative time offset
 *          4  :  playbackId = track playback id
 * Returns     :
 *
 * Note        :  Successful callback occurs after command response is received.
 ********************************************************************************/
static void sxm_tm_process_generic_req_int(TM_CALLBACK_DETAIL successDetail, int controlCmd, INT16 timeOffset, UINT16 playbackId) {

    if (IS_TM_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(TM_OPERATION_FAIL, TM_BUSY_PROCESSING_PREV_REQ);
        return;
    }

    if (!IS_TM_IN_PLAY_ON()) {
        NOTIFY(TM_OPERATION_FAIL, TM_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }

    /* perform selection  */
    if (sxm_sxi_ir_playback_control(controlCmd, timeOffset, playbackId) != SXM_E_OK) {

        /* problem performing selection (assume sxi msg did not make it) */
        NOTIFY(TM_OPERATION_FAIL, TM_FAIL_SXI_TIMEOUT);
        return;
    }

    /* req went out ok
       module is always right !!!
       since it has accepted the request, it will process it as appropriate
       report success */
    NOTIFY(TM_OPERATION_SUCCESS, successDetail);
}

/*******************************************************************************//**
 *
 * \brief Sets overrides for tune mix channel
 * 
 * The routine sets up overrides for a specified tune mix channel. Overrides
 * are used in channel selection sequence for tune mix channel.
 *
 * \param[in] tmChNumber  tune mix channel number
 * \param[in] fta         free to air channel override value
 * \param[in] skp         skipped channel override value
 * \param[in] lck         locked channel override value
 * \param[in] mat         mature channel override value
 * \param[in] uns         unsubscribed channel override value
 * \param[in] unr         play unrestricted channel override value
 * 
 * \retval TM_REQ_SUCCESS
 * success – overrides set
 * \retval TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM
 * invalid parameter
 * \retval TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * service is not running correctly
 *
 ********************************************************************************/
TM_REQ_STATUS sxm_tm_set_overrides(UINT8 tmChNumber, BOOL fta, BOOL skp, BOOL lck, BOOL mat, BOOL uns, BOOL unr) {

    TM_REQ_STATUS rc = TM_REQ_SUCCESS;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if (IS_IN_RANGE(tmChNumber, TM_MIN_CH_NUM, TM_MAX_CH_NUM)) {

            uint overrides = 0;

            /* make 0 relative */
            --tmChNumber;

            /* set overrides */
            if (fta) BITSET(overrides, FTA_BIT);
            if (skp) BITSET(overrides, SKP_BIT);
            if (lck) BITSET(overrides, LCK_BIT);
            if (mat) BITSET(overrides, MAT_BIT);
            if (uns) BITSET(overrides, UNS_BIT);
            if (unr) BITSET(overrides, UNR_BIT);

            /* temporary variable is used to guarantee atomic write to service.overrides and omit using DATA_LOCK for that */
            service.tm_ch_overrides[tmChNumber] = overrides;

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
 * \brief Gets overrides for tune mix channel
 * 
 * The routine retrieves overrides for a specified tune mix channel. Overrides
 * are used in channel selection sequence for tune mix channle. 
 *
 * \param[in]  tmChNumber  tune mix channel number
 * \param[out] pFta        pointer to free to air channel override value
 * \param[out] pSkp        pointer to skipped channel override value
 * \param[out] pLck        pointer to locked channel override value
 * \param[out] pMat        pointer to mature channel override value
 * \param[out] pUns        pointer to unsubscribed channel override value
 * \param[out] pUnr        pointer to play unrestricted channel value
 *
 * \retval TM_REQ_SUCCESS
 * success – overrides set
 * \retval TM_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM
 * invalid parameter
 * \retval TM_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * service is not running correctly
 *
 ********************************************************************************/
TM_REQ_STATUS sxm_tm_get_overrides(UINT8 tmChNumber, BOOL *pFta, BOOL *pSkp, BOOL *pLck, BOOL *pMat, BOOL *pUns, BOOL *pUnr) {

    TM_REQ_STATUS rc = TM_REQ_SUCCESS;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if ((pFta != NULL) &&
            (pSkp != NULL) &&
            (pLck != NULL) &&
            (pMat != NULL) &&
            (pUns != NULL) &&
            (pUnr != NULL) &&
            IS_IN_RANGE(tmChNumber, TM_MIN_CH_NUM, TM_MAX_CH_NUM)) {

            /* temporary variable is used to guarantee atomic read from service.tm_ch_overrides and omit using DATA_LOCK for that */
            uint overrides = service.tm_ch_overrides[--tmChNumber]; /* make 0 relative */

            ISBITSET(overrides, FTA_BIT) ? (*pFta = TRUE) : (*pFta = FALSE);
            ISBITSET(overrides, SKP_BIT) ? (*pSkp = TRUE) : (*pSkp = FALSE);
            ISBITSET(overrides, LCK_BIT) ? (*pLck = TRUE) : (*pLck = FALSE);
            ISBITSET(overrides, MAT_BIT) ? (*pMat = TRUE) : (*pMat = FALSE);
            ISBITSET(overrides, UNS_BIT) ? (*pUns = TRUE) : (*pUns = FALSE);
            ISBITSET(overrides, UNR_BIT) ? (*pUnr = TRUE) : (*pUnr = FALSE);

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

            int version;
            if ((HLA_AUDIO_IMPL(extract_chmeta_ver, &version) == SXM_E_OK) && audio_is_lineup_completed() == TRUE) {
                /* Lineup completed and metadata is available */
                pMusicChannels->sidCount = 0;

                /* go through sid list and only pick music channels */
                for (i = 0; i < SXI_SP_MAX_SID_CNT; i++) {
                    if (sxm_tm_is_qualified_music_ch(i)) {
                        pMusicChannels->sidList[pMusicChannels->sidCount] = i;
                        pMusicChannels->sidCount++;
                    }
                }
            } else {
                rc = TM_REQ_FAIL_NOT_ENOUGH_QUALIFIED_MUSIC_CHANNELS;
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
* Function    :  sxm_tm_send_message
*
* Description :  Sends a service-specific message
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  Returns TRUE if successful and FALSE otherwise
********************************************************************************/
static BOOL sxm_tm_send_message(TM_MSG_TYPE msgType, const void *msgData, uint msgSize)
{
    return sxm_hla_audio_send_any_message(HLA_TM_SPECIFIC, msgType, msgData, msgSize, FALSE);
}

#endif /* !SXM_USE_GEN8 */

