/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_ir.c
 * \author Eugene Lopatukhin
 * \date 10/5/2013
 *
 * Implementation file for instant replay service
 ******************************************************************************/

#include "sxm_build.h"

#if (!SXM_USE_GEN8)

#include "sxm_sxi.h"
#include "sxm_ir_defs.h"
#include "sxm_ir_incl.h"
#include "sxm_ir_list_incl.h"
#include <util/sxm_callback_incl.h>
#include <util/sxm_noname_internal.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_audio_util_internal.h>
#include "sxm_audio.h"
#include <audio/sxm_audio_mode_tracker_incl.h>
#include <audio/sxm_audio_internal.h>
#include <tandwnow/sxm_twn_incl.h>
#include <tunescan/sxm_ts_incl.h>
#include <channelscan/sxm_cs_incl.h>
#include "sxm_sf_defs.h"
#include <sportsflash/sxm_sf_incl.h>
#include <sxi/sxm_sxi_internal.h>
#if SXM_USE_WBMD_IR
#include "wbmd/sxm_wbmd_cut_internal.h"
#include "wbmd/sxm_wbmd_pg_internal.h"
#include "wbmd/sxm_wbmd_seg_internal.h"
#include "wbmd/sxm_wbmd_internal.h"
#endif

/* IR service state operational state */
typedef enum {
    IR_IN_IDLE_MODE,            /**< inactive */
    IR_IN_LIVE_MODE,            /**< live audio playback */
    IR_IN_IR_MODE,              /**< buffered audio playback */
} IR_OP_STATE;

/* Instant Replay service structure */
typedef struct
{
    /* operational state of instant replay service */
    IR_OP_STATE state;

    /* ir list data */
    IR_LIST_STRUCT  irList;

    /* playback mode */
    BOOL buffered;

    /* sid of current channel */
    ushort sid;

    /* pid of track the last IrPlaybackMetadataInd is received for */
    uint pid;

    /* mutex for internal data access */
    SXMMutex_t dataMutex;

    /* application callback control */
    BOOL appCallbackEnabled;

    /* application callback function */
    void(*appCallback)(int, int);

} IR_SERVICE_STRUCT;


/* private data */
static IR_SERVICE_STRUCT service;

#define IS_IR_IN_LIVE_STATE() (service.state == IR_IN_LIVE_MODE)
#define IS_IR_IN_IR_STATE() (service.state == IR_IN_IR_MODE)
#define IS_IR_ACTIVE() (service.state != IR_IN_IDLE_MODE)

#define CHANGE_SERVICE_STATE(newState) (service.state = newState)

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
#if SXM_USE_WBMD_IR
    IR_OP_JUMP_TO_MREF,
    IR_OP_JUMP_TO_MREF_RESUME,
#endif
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
static IR_REQ_STATUS sxm_ir_process_jump_to_playback_id_req(UINT16 playbackId);
static IR_REQ_STATUS sxm_ir_process_jump_to_time_offset_req(INT16 timeOffset);
static IR_REQ_STATUS sxm_ir_process_jump_next_resume_req(void);
static IR_REQ_STATUS sxm_ir_process_jump_prev_resume_req(void);
static IR_REQ_STATUS sxm_ir_process_jump_to_start_resume_req(void);
static IR_REQ_STATUS sxm_ir_process_jump_to_playback_id_resume_req(UINT16 playbackId);
static IR_REQ_STATUS sxm_ir_process_jump_to_time_offset_resume_req(INT16 timeOffset);
#if SXM_USE_WBMD_IR
static IR_REQ_STATUS sxm_ir_process_jump_to_mref_req(UINT32 mref);
static IR_REQ_STATUS sxm_ir_process_jump_to_mref_resume_req(UINT32 mref);
#endif

/* operational requests processed internally under context of hla audio thread */
static void sxm_ir_process_live_req_int(void);
static void sxm_ir_process_play_req_int(void);
static void sxm_ir_process_pause_req_int(void);
static void sxm_ir_process_next_req_int(void);
static void sxm_ir_process_prev_req_int(void);
static void sxm_ir_process_jump_to_start_req_int(void);
static void sxm_ir_process_jump_to_playback_id_req_int(UINT16 playbackId);
static void sxm_ir_process_jump_to_time_offset_req_int(INT16 timeOffset);
static void sxm_ir_process_jump_next_resume_req_int(void);
static void sxm_ir_process_jump_prev_resume_req_int(void);
static void sxm_ir_process_jump_to_start_resume_req_int(void);
static void sxm_ir_process_jump_to_playback_id_resume_req_int(UINT16 playbackId);
static void sxm_ir_process_jump_to_time_offset_resume_req_int(INT16 timeOffset);
#if SXM_USE_WBMD_IR
static void sxm_ir_process_jump_to_mref_req_int(UINT32 mref);
static void sxm_ir_process_jump_to_mref_resume_req_int(UINT32 mref);
#endif

static void sxm_ir_process_generic_req_int(IR_CALLBACK_DETAIL successDetail, int controlCmd, INT16 timeOffset, UINT16 playbackId);

/* Private macros */
#define DATA_LOCK() sxm_mutex_lock(&service.dataMutex)
#define DATA_UNLOCK() sxm_mutex_unlock(&service.dataMutex)

#define ARG_TYPE(...) EXPAND(GET_ARG_1(__VA_ARGS__))
#define ARG_DETAIL(...) EXPAND(GET_ARG_2(__VA_ARGS__,IR_DETAIL_NONE))

#define NOTIFY_APP(t,d) sxm_ir_req_app_callback(SET_IR_CALLBACK_STATUS(t,d))
#define NOTIFY(...) EXPAND(NOTIFY_APP(ARG_TYPE(__VA_ARGS__),ARG_DETAIL(__VA_ARGS__)))

/*******************************************************************************
 *
 * Function    :  sxm_ir_start
 *
 * Description :  This function starts Instant Replay service.
 *
 * Parameters  :
 *          1  :  callback = pointer to callback function which will get called when application
 *             :             need to be notified by the service (must not be NULL).
 *
 * Returns     :  SXM_E_OK on successful start error code otherwise
 *
 * Note        :  A part of HLA initialization procedure
 *             :  Executed under exclusive lock. Must be free of other HLA locks.
 ********************************************************************************/
int sxm_ir_start(void(*callback)(int, int)) {

    int rc = SXM_E_NOMEM;

    /* initialize service memory */
    memset(&service, 0, sizeof(service));

    /* create data protection mutex (recursive) */
    if (sxm_mutex_init(&service.dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == SXM_EPAL_OK) {

        service.appCallback = callback;
        service.appCallbackEnabled = TRUE;
        service.state = IR_IN_LIVE_MODE;
        rc = SXM_E_OK;
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_stop
 *
 * Description :  This function stops Instant Replay service and frees up its resources.
 *
 * Parameters  :  None.
 *
 * Returns     :  None.
 *
 * Note        :  A part of HLA termination procedure
 *             :  Executed under exclusive lock. Must be free of other HLA locks.
 ********************************************************************************/
void sxm_ir_stop(void) {

    sxm_ir_list_flush(&service.irList, &service.dataMutex);

    /* free up mutex */
    sxm_mutex_destroy(&service.dataMutex);

    /* inform app service is stopped */
    NOTIFY(IR_SERVICE_STOPPED);
    service.appCallbackEnabled = FALSE;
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
        service.appCallbackEnabled = enable;
    }
    SERVICE_UNLOCK();
}

/*******************************************************************************//**
 *
 * \brief Populates supplied data structure with list contents
 * 
 * The routine provides current councontent of ir buffer. One entry, whole list
 * or partial consecutive pieces of the list can be retrieved.
 *
 * \param[out] pEntry        pointer to the array of IR_STORED_TRACK_INFO_STRUCT
 *                           where list data will be copied to
 * \param[in]  startEntry    specifies starting point for getting list entries.
 *                           Can be used for efficiency if partial list needed.
 * \param[in]  playbackId    used to get data from any location on the list.
 *                           Allows ability to retrieve arbitrary chunks of
 *                           list by multiple calls. This field is ignored if
 *                           getting First or Last list entry.
 * \param[in]  getDirection  used in conjunction with playbackId to specify which
 *                           direction relative to entry corresponding to playbackId.
 *                           This field is ignored if getting First or Last list entry
 * \param[in]  getCount      maximum number of entries which can be copied
 * \param[out] actCount      actual number of entries copied.
 * 
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_NOENT  %Data Not available
 * \retval SXM_E_INVAL  Invalid parameter
 *
 * \note
 * This is a wrapper for sxm_ir_list_get_list_entries which follows SDK naming
 * convention.
 *
 ********************************************************************************/
int sxm_ir_extract_ir_list(IR_STORED_TRACK_INFO_STRUCT *pEntry, IR_LIST_ENTRY_SPECIFIER_LOCATION startEntry, UINT16 playbackId,
        IR_LIST_SPECIFIER_DIRECTION getDirection, uint getCount, uint *actCount) {

    int rc = SXM_E_STATE;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        rc = sxm_ir_list_get_list_entries(&service.irList, &service.dataMutex, pEntry, startEntry, playbackId, getDirection, getCount, actCount);
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Populates supplied data structure with current replay channel contents
 * 
 * The routine provides channel information of what is stored in modules IR buffer.
 *
 * \param[out] pIrChannelInfo  pointer to the channel inofstructure which will
 *                             be populated
 * 
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  Service is not started
 *
 ********************************************************************************/
int sxm_ir_extract_ir_channel(IR_CUR_CHANNEL_INFO_STRUCT *pIrChannelInfo) {

    int rc = SXM_E_OK;

    /* make sure valid pointer */
    if (pIrChannelInfo != NULL) {
        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() && IS_IR_ACTIVE()) {

            ushort sid;

            DATA_LOCK();
            sid = service.sid;
            DATA_UNLOCK();

            sxm_audio_extract_channel_internal(sid, &pIrChannelInfo->irChannelObj);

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
 * The routine provides current count of entries stored in instant replay buffer.
 *
 * \return list entry count
 *
 ********************************************************************************/
uint sxm_ir_get_list_entry_count(void) {

    uint curNumOfEntries = 0;

    /* make sure have a list is being managed */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        DATA_LOCK();
        curNumOfEntries = service.irList.curNumOfEntries;
        DATA_UNLOCK();
    }
    SERVICE_UNLOCK();

    return curNumOfEntries;
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process
 *
 * Description :  IR service processing done here.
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
        case IR_OP_JUMP_TO_PLAYBACK_ID:
            if (NULL != msgData && sizeof(UINT16) == msgSize) {
                sxm_ir_process_jump_to_playback_id_req_int(*(UINT16 *)msgData);
            }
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
        case IR_OP_JUMP_TO_PLAYBACK_ID_RESUME:
            if (NULL != msgData && sizeof(UINT16) == msgSize) {
                sxm_ir_process_jump_to_playback_id_resume_req_int(*(UINT16 *)msgData);
            }
            break;
        case IR_OP_JUMP_TO_TIME_OFFSET_RESUME:
            if (NULL != msgData && sizeof(INT16) == msgSize) {
                sxm_ir_process_jump_to_time_offset_resume_req_int(*(INT16 *)msgData);
            }
            break;
#if SXM_USE_WBMD_IR
        case IR_OP_JUMP_TO_MREF:
            if (NULL != msgData && sizeof(UINT32) == msgSize) {
                sxm_ir_process_jump_to_mref_req_int(*(UINT32 *)msgData);
            }
            break;
        case IR_OP_JUMP_TO_MREF_RESUME:
            if (NULL != msgData && sizeof(UINT32) == msgSize) {
                sxm_ir_process_jump_to_mref_resume_req_int(*(UINT32 *)msgData);
            }
            break;
#endif
        default:
            break;
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_list_flush_and_notify
 *
 * Description :  Flushes the list of tracks and notifies application about it.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Executed in HLA threrad context. The service is running for sure.
 ********************************************************************************/
static void sxm_ir_list_flush_and_notify(void)
{
    if (service.irList.curNumOfEntries) {
        sxm_ir_list_flush(&service.irList, &service.dataMutex);
        NOTIFY(IR_CH_CHANGE_LIST_FLUSHED);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_channel_select_ind
 *
 * Description :  This function processing of channel select indication sxi message.
 *
 * Parameters  :
 *          1  :  ind = pointer to parsed indication
 * Returns     :
 *
 * Note        :  Executed in HLA threrad context. The service is running for sure.
 ********************************************************************************/
void sxm_ir_process_channel_select_ind(const AudioTune * ind) {

    switch (ind->code) {
        case IC_NOMINAL:
            if (IS_IR_ACTIVE() && service.sid != ind->sid) {
                sxm_ir_list_flush_and_notify();
            }
            DATA_LOCK();
            service.sid = ind->sid;
            service.pid = ind->p.pid;
            DATA_UNLOCK();
            break;
        case IC_TUNEMIX_NOMINAL:
            DATA_LOCK();
            service.sid = 0;
            service.pid = 0;
            DATA_UNLOCK();
            sxm_ir_list_flush_and_notify();
            CHANGE_SERVICE_STATE(IR_IN_IDLE_MODE);
            break;
        case IC_SCAN_NOMINAL:
        case IC_BULLETIN_NOMINAL:
        case IC_FLASH_EVENT_NOMINAL:
            DATA_LOCK();
            service.pid = 0;
            DATA_UNLOCK();
            CHANGE_SERVICE_STATE(IR_IN_IDLE_MODE);
            break;
        default:
            break;
    }

    /* force switching to live mode when no HLA service is active and the module is not going to send IrPlaybackInfoInd */
    if (!service.buffered && sxm_audio_mode_tracker_is_active_mode(AUDIO_MODE_INDETERMINATE)) {
        CHANGE_SERVICE_STATE(IR_IN_LIVE_MODE);
        sxm_audio_mode_tracker_set_active_mode(AUDIO_MODE_LIVE_AUDIO_ACTIVE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_ir_record_info_ind
 *
 * Description :  This function is used to process IrRecordInfoInd message.
 *
 * Parameters  :
 *          1  :  ind = pointer to parsed indication (must not be null)
 * Returns     :
 *             :
 *
 * Note        : no need to lock anything since processing is serialized
 ********************************************************************************/
void sxm_ir_process_ir_record_info_ind(const IRRecordInfoInd * ind) {

    IR_STORED_TRACK_INFO_STRUCT trackInfo;
    uint entriesRemovedCount = 0;

    if (ind->code == IC_NOMINAL) {

        /* make sure recording is active */
        if (ind->ri.state == SXI_IR_RECORDING_ACTIVE) {

            /* go through the list starting with oldest, deleting entries until get to the matching id  */
            while (sxm_ir_list_get_oldest_list_entry(&service.irList, &service.dataMutex, &trackInfo) == SXM_E_OK) {

                if (ind->ri.oldest_id <= ind->ri.newest_id) {
                    if (ind->ri.oldest_id <= trackInfo.ris.id && trackInfo.ris.id <= ind->ri.newest_id) {
                        break;
                    }
                } else {
                    /* newest id rollover case */
                    if (ind->ri.oldest_id <= trackInfo.ris.id || trackInfo.ris.id <= ind->ri.newest_id) {
                        break;
                    }
                }

                if (sxm_ir_list_remove_oldest_list_entry(&service.irList, &service.dataMutex) == SXM_E_OK) {
                    entriesRemovedCount++;
                }
            }

            /* inform application newest entry updated */
            if (sxm_ir_list_update_newest_entry_duration(&service.irList, &service.dataMutex, ind->ri.newest_id, ind->ri.newest_dur)) {
                NOTIFY(IR_LIST_NEW_ENTRY_UPDATED);
            }

            /* inform application oldest entry updated */
            if (sxm_ir_list_update_oldest_entry_duration(&service.irList, &service.dataMutex, ind->ri.oldest_dur)) {
                NOTIFY(IR_LIST_OLDEST_ENTRY_UPDATED);
            }

            /* inform application if entries removed */
            if (entriesRemovedCount > 0) {
                /* generate one callback even if more then one entry removed */
                NOTIFY(IR_LIST_ONE_OR_MORE_OLD_ENTRY_REMOVED, service.irList.curNumOfEntries);
            }
        }
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_ir_record_metadata_ind
 *
 * Description :  This function is used to process IrRecordMetadataInd message.
 *
 * Parameters  :
 *          1  :  ind = pointer to parsed indication (must not be null)
 * Returns     :
 *
 * Note        : no need to lock anything since processing is serialized
 ********************************************************************************/
void sxm_ir_process_ir_record_metadata_ind(const IRRecordMetadataInd * ind) {

    IR_STORED_TRACK_INFO_STRUCT irTrackInfoNew;
    IR_STORED_TRACK_INFO_STRUCT irTrackInfoNewestOnList;

    if (ind->code == IC_NOMINAL) {

        /* get parsed data from indication */
        if (ind->cb.id != 0) {

            irTrackInfoNew.ris = ind->is;
            irTrackInfoNew.rd = ind->d;
            irTrackInfoNew.rp = ind->p;

            /* carry channel number with each track */
            irTrackInfoNew.chNum = ind->cb.id;

#if SXM_USE_WBMD_IR
            irTrackInfoNew.wbmdCutInfo.valid = 0;
            irTrackInfoNew.wbmdProgInfo.valid = 0;
            irTrackInfoNew.wbmdSegInfo.valid = 0;
#endif

            if (sxm_ir_list_get_newest_list_entry(&service.irList, &service.dataMutex, &irTrackInfoNewestOnList) == SXM_E_OK) {

                /* check if this indication is for new channel */
                if (irTrackInfoNewestOnList.chNum != ind->cb.id) {

                    /* new channel */
                    sxm_ir_list_flush_and_notify();
                    if (sxm_ir_list_add_newest_list_entry(&service.irList, &service.dataMutex, &irTrackInfoNew) == SXM_E_OK) {
                        NOTIFY(IR_LIST_NEW_ENTRY_ADDED, service.irList.curNumOfEntries);
                    }

                } else {

                    /* determine if update to existing entry or adding a new one */
                    if (irTrackInfoNew.ris.id == irTrackInfoNewestOnList.ris.id) {
                        if (sxm_ir_list_update_newest_list_entry(&service.irList, &service.dataMutex, &irTrackInfoNew) == SXM_E_OK) {
                            NOTIFY(IR_LIST_NEW_ENTRY_UPDATED);
                        }
                    } else {
                        /* existing entry may be being updated when stuff falling off buffer. Only add when beginning stored */
                        if (((irTrackInfoNew.ris.status & SXI_IR_BEGINNING_STORED) && !(irTrackInfoNew.ris.status & SXI_IR_ENDING_STORED)) ||
                            ((irTrackInfoNew.ris.status & SXI_IR_BEGINNING_STORED) && (irTrackInfoNew.ris.status & SXI_IR_ENDING_STORED) &&
                            !sxm_ir_list_is_entry_on_list(&service.irList, &service.dataMutex, irTrackInfoNew.ris.id))) {

                            if (sxm_ir_list_add_newest_list_entry(&service.irList, &service.dataMutex, &irTrackInfoNew) == SXM_E_OK) {
                                NOTIFY(IR_LIST_NEW_ENTRY_ADDED, service.irList.curNumOfEntries);
                            }
                        }
                    }
                }
            } else {
                /* list is empty start new one */
                sxm_ir_list_add_newest_list_entry(&service.irList, &service.dataMutex, &irTrackInfoNew);

                NOTIFY(IR_LIST_NEW_ENTRY_ADDED, service.irList.curNumOfEntries);
            }
        }
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_ir_playback_info_ind
 *
 * Description :  This function is used to process IrPlaybackInfoInd message.
 *
 * Parameters  :
 *          1  :  ind = pointer to parsed indication (must not be null)
 * Returns     :
 *
 * Note        : no need to lock anything since processing is serialized
 ********************************************************************************/
void sxm_ir_process_ir_playback_info_ind(const IRPlaybackInfoInd * ind) {

    CURRENT_AUDIO_MODE audioMode;
    CURRENT_AUDIO_MODE newAudioMode;
    IR_OP_STATE newState;

    /* NOTE: Module is always right! Service state will always reflect state reported by module! */
    /* IC_NOMINAL is shared between IR and TS modes so some special handling is added to address corner cases */

    /* In case of buffered playback the module sends the indications with PlaybackState != 0 continuously
       but when transitioning to live, it sends the indication with PlaybackState == 0 only once.
       In order not to miss it, we have to monitor these values in the whole stream of indications
       because it can happen while another HLA service is active, Channel Scan for example */
    service.buffered = (SXI_STREAM_INACTIVE != ind->r.state) ? TRUE : FALSE;

    if (IC_NOMINAL != ind->code) {
        return;
    }

    if (!sxm_audio_mode_tracker_get_active_mode(&audioMode)) {
        return;
    }

    switch (audioMode) {
        case AUDIO_MODE_INDETERMINATE:
        case AUDIO_MODE_LIVE_AUDIO_ACTIVE:
        case AUDIO_MODE_IR_ACTIVE:
            /* ir responsibility, will process it */
            break;
        default:
            /* another hla service is active, ignore the indication */
            return;
    }

    if (service.buffered) {
        newState = IR_IN_IR_MODE;
        newAudioMode = AUDIO_MODE_IR_ACTIVE;
    } else {
        newState = IR_IN_LIVE_MODE;
        newAudioMode = AUDIO_MODE_LIVE_AUDIO_ACTIVE;
    }

    if (service.state != newState) {
        CHANGE_SERVICE_STATE(newState);
    }

    if (audioMode != newAudioMode) {
        sxm_audio_mode_tracker_set_active_mode(newAudioMode);
    }

    if (service.buffered) {
        /* inform application that new ir playback progress info is available */
        NOTIFY(IR_PLAYBACK_INFO);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_ir_playback_metadata_ind
 *
 * Description :  This function is used to process IrPlaybackMetadataInd message.
 *
 * Parameters  :
 *          1  :  inf = pointer to parsed indication (must not be null)
 * Returns     :
 *
 * Note        : no need to lock anything since processing is serialized
 ********************************************************************************/
void sxm_ir_process_ir_playback_metadata_ind(const IRPlaybackMetadataInd * ind) {

    if ((ind->code == IC_NOMINAL) && IS_IR_IN_IR_STATE()) {
        DATA_LOCK();
        service.sid = ind->sid;
        service.pid = ind->p.pid;
        DATA_UNLOCK();
        /* inform application that new ir playback metadata is available */
        NOTIFY(IR_PLAYBACK_METADATA);
    }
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
int sxm_ir_extract_cur_playback_meta_info(IR_CUR_PLAYBACK_META_INFO_STRUCT * pMetaInfo) {

    int rc = SXM_E_OK;
    VALID_BIT_POSITION_STRUCT validBitInfo;

    /* make sure valid pointer */
    if (pMetaInfo != NULL) {
        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() && IS_IR_IN_IR_STATE()) {

            ushort sid;
            uint pid;

            DATA_LOCK();
            sid = service.sid;
            pid = service.pid;
            DATA_UNLOCK();

            rc = HLA_AUDIO_IMPL(extract_ir_cur_play_info, sid, pid, pMetaInfo);
            if (rc == SXM_E_OK) {

                validBitInfo.pixBit = IR_PIX;
                validBitInfo.logoBit = IR_LOGO;
                validBitInfo.backgroundBit = IR_BACKGROUND;
                validBitInfo.programBit = IR_PROGRAM;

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
 * playing from IR buffer.
 *
 * \param[out] pProgInfo  pointer to progress information structure which will
 *                        get populated
 * 
 * \retval SXM_E_OK     Metadata info provided
 * \retval SXM_E_STATE  Service is not running
 * \retval SXM_E_NOENT  Data Not available
 * \retval SXM_E_FAULT  Bad function parameter
 * \retval SXM_E_STATE  %Request not appropriated for internal processing
 *                      states taking place inside the service.
 *
 ********************************************************************************/
int sxm_ir_extract_cur_playback_progress_info(IR_CUR_PLAYBACK_PROGRESS_INFO_STRUCT *pProgInfo) {

    int rc;

    /* make sure valid pointer */
    if (pProgInfo != NULL) {
        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() && IS_IR_IN_IR_STATE()) {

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

/*******************************************************************************//**
 *
 * \brief Extracts current ir buffer information
 *
 * \param[out] pBufferInfo  pointer to ir buffer information structure which
 *                          will get populated
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  Service is not running
 * \retval SXM_E_FAULT  Bad function parameter
 *
 ********************************************************************************/
SXESDK_API int sxm_ir_extract_cur_ir_buffer_info(SXMReplayInfo *pBufferInfo) {

    int rc;

    /* make sure valid pointer */
    if (pBufferInfo != NULL) {
        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK()) {
            /* get current ir buffer info */
            rc = sxm_sxi_extract_ir_buffer_info(pBufferInfo);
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
 * Function    :  sxm_ir_req_app_callback
 *
 * Description :  This function informs application that IR service has something to report.
 *
 * Parameters  :
 * 		   1  :  status = callback status info
 *
 * Returns     :
 *
 * Note 	      :
 ********************************************************************************/
static void sxm_ir_req_app_callback(uint status) {

    /* if callbacks enabled pass on to callback service */
    if (service.appCallbackEnabled) {
        sxm_callback_req(service.appCallback, SXM_AUDIO_CALLBACK_INSTANT_REPLAY, status);
    }
}

#if SXM_USE_WBMD_IR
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
 * \param[in] playbackId  track playback id when applicable for operation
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

IR_REQ_STATUS sxm_ir_issue_op_req_wbmd(IR_REQ_TYPE reqType, INT16 timeOffset, UINT16 playbackId, UINT32 mref) {
    IR_REQ_STATUS reqStatus;
    ushort sid;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if ((sxm_sxi_extract_tune_sid(&sid) == SXM_E_OK) && (sid != 0)) {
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
                case IR_JUMP_TO_PLAYBACK_ID:
                    reqStatus = sxm_ir_process_jump_to_playback_id_req(playbackId);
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
                case IR_JUMP_TO_PLAYBACK_ID_RESUME:
                    reqStatus = sxm_ir_process_jump_to_playback_id_resume_req(playbackId);
                    break;
                case IR_JUMP_TO_TIME_OFFSET_RESUME:
                    reqStatus = sxm_ir_process_jump_to_time_offset_resume_req(timeOffset);
                    break;
                case IR_JUMP_TO_MREF:
                    reqStatus = sxm_ir_process_jump_to_mref_req(mref);
                    break;
                case IR_JUMP_TO_MREF_RESUME:
                    reqStatus = sxm_ir_process_jump_to_mref_resume_req(mref);
                    break;
                default:
                    reqStatus = IR_REQ_FAIL_NOT_SUPPORTED;
                    break;
            }
        } else {
            reqStatus = IR_REQ_FAIL_CUR_CH_INVALID_FOR_REQ;
        }
    } else {
        reqStatus = IR_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return reqStatus;
}
#endif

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
 * \param[in] playbackId  track playback id when applicable for operation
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

IR_REQ_STATUS sxm_ir_issue_op_req(IR_REQ_TYPE reqType, INT16 timeOffset, UINT16 playbackId) {

    IR_REQ_STATUS reqStatus;
    ushort sid;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if ((sxm_sxi_extract_tune_sid(&sid) == SXM_E_OK) && (sid != 0)) {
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
                case IR_JUMP_TO_PLAYBACK_ID:
                    reqStatus = sxm_ir_process_jump_to_playback_id_req(playbackId);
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
                case IR_JUMP_TO_PLAYBACK_ID_RESUME:
                    reqStatus = sxm_ir_process_jump_to_playback_id_resume_req(playbackId);
                    break;
                case IR_JUMP_TO_TIME_OFFSET_RESUME:
                    reqStatus = sxm_ir_process_jump_to_time_offset_resume_req(timeOffset);
                    break;
                default:
                    reqStatus = IR_REQ_FAIL_NOT_SUPPORTED;
                    break;
            }
        } else {
            reqStatus = IR_REQ_FAIL_CUR_CH_INVALID_FOR_REQ;
        }
    } else {
        reqStatus = IR_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return reqStatus;
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_live_req
 *
 * Description :  This function handles live request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_live_req(void) {
    return IR_SEND_RET(IR_OP_LIVE);
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_play_req
 *
 * Description :  This function handles play request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_play_req(void) {
    return IR_SEND_RET(IR_OP_PLAY);
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_pause_req
 *
 * Description :  This function handles pause request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_pause_req(void) {
    return IR_SEND_RET(IR_OP_PAUSE);
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_next_req
 *
 * Description :  This function handles next track request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_next_req(void) {
    return IR_SEND_RET(IR_OP_NEXT);
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_prev_req
 *
 * Description :  This function handles previous track request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_prev_req(void) {
    return IR_SEND_RET(IR_OP_PREV);
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_start_req
 *
 * Description :  This function handles jump to start request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_to_start_req(void) {
    return IR_SEND_RET(IR_OP_JUMP_TO_START);
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_playback_id_req
 *
 * Description :  This function handles jump to playback id request.
 *
 * Parameters  :
 *          1  :  playbackId = playback id of track jumping to
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_to_playback_id_req(UINT16 playbackId) {
    return IR_SEND_RET(IR_OP_JUMP_TO_PLAYBACK_ID, playbackId);
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_time_offset_req
 *
 * Description :  This function handles jump to time offset request.
 *
 * Parameters  :
 *          1  :  timeOffset = time offset where navigating to
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_to_time_offset_req(INT16 timeOffset) {
    return IR_SEND_RET(IR_OP_JUMP_TO_TIME_OFFSET, timeOffset);
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_next_resume_req
 *
 * Description :  This function handles jump to next resume request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_next_resume_req(void) {
    return IR_SEND_RET(IR_OP_JUMP_NEXT_RESUME);
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_prev_resume_req
 *
 * Description :  This function handles jump to previous resume request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_prev_resume_req(void) {
    return IR_SEND_RET(IR_OP_JUMP_PREV_RESUME);
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_start_resume_req
 *
 * Description :  This function handles jump to start resume request.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_to_start_resume_req(void) {
    return IR_SEND_RET(IR_OP_JUMP_TO_START_RESUME);
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_playback_id_resume_req
 *
 * Description :  This function handles jump to playback id resume request.
 *
 * Parameters  :
 *          1  :  playbackId = playback id of track jumping to
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_to_playback_id_resume_req(UINT16 playbackId) {
    return IR_SEND_RET(IR_OP_JUMP_TO_PLAYBACK_ID_RESUME, playbackId);
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_time_offset_resume_req
 *
 * Description :  This function handles jump to time offset resume request.
 *
 * Parameters  :
 *          1  :  timeOffset = time offset where navigating to
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_to_time_offset_resume_req(INT16 timeOffset) {
    return IR_SEND_RET(IR_OP_JUMP_TO_TIME_OFFSET_RESUME, timeOffset);
}

#if SXM_USE_WBMD_IR
/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_mref_req
 *
 * Description :  This function handles jump to mref request.
 *
 * Parameters  :
 *          1  :  mref = mref of track jumping to
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_to_mref_req(UINT32 mref) {
    return IR_SEND_RET(IR_OP_JUMP_TO_MREF, mref);
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_mref_resume_req
 *
 * Description :  This function handles jump to mref request.
 *
 * Parameters  :
 *          1  :  mref = mref of track jumping to
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static IR_REQ_STATUS sxm_ir_process_jump_to_mref_resume_req(UINT32 mref) {
    return IR_SEND_RET(IR_OP_JUMP_TO_MREF_RESUME, mref);
}
#endif


/*******************************************************************************
 *
 * Function    :  sxm_ir_process_live_req_int
 *
 * Description :  This function handles internal live processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_live_req_int(void) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_generic_req_int(IR_LIVE_SUCCESS, SXI_LIVE, 0, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_play_req_int
 *
 * Description :  This function handles internal play processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_play_req_int(void) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_generic_req_int(IR_PLAY_SUCCESS, SXI_PLAY, 0, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_pause_req_int
 *
 * Description :  This function handles internal pause processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_pause_req_int(void) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_generic_req_int(IR_PAUSE_SUCCESS, SXI_PAUSE, 0, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_next_req_int
 *
 * Description :  This function handles internal next processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_next_req_int(void) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_generic_req_int(IR_NEXT_SUCCESS, SXI_NEXT, 0, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_prev_req_int
 *
 * Description :  This function handles internal prev processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_prev_req_int(void) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_generic_req_int(IR_PREV_SUCCESS, SXI_PREVIOUS, 0, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_start_req_int
 *
 * Description :  This function handles internal jump to start processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_jump_to_start_req_int(void) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_generic_req_int(IR_JUMP_TO_START_SUCCESS, SXI_JUMP_TO_START, 0, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_playback_id_req_int
 *
 * Description :  This function handles internal jump to playback id processing under context of hla audio thread.
 *
 * Parameters  :
 *          1  :  playbackId = playback id of track jumping to
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_jump_to_playback_id_req_int(UINT16 playbackId) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_generic_req_int(IR_JUMP_TO_PLAYBACK_ID_SUCCESS, SXI_JUMP_TO_PLAYBACKID, 0, playbackId);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_time_offset_req_int
 *
 * Description :  This function handles internal jump to time offset processing under context of hla audio thread.
 *
 * Parameters  :
 *          1  :  timeOffset = time offset where navigating to
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_jump_to_time_offset_req_int(INT16 timeOffset) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_generic_req_int(IR_JUMP_TO_TIME_OFFSET_SUCCESS, SXI_JUMP_TO_TIMEOFFSET, timeOffset, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_next_resume_req_int
 *
 * Description :  This function handles internal jump to next resume processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_jump_next_resume_req_int(void) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_generic_req_int(IR_JUMP_NEXT_RESUME_SUCCESS, SXI_NEXT_RESUME, 0, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_prev_resume_req_int
 *
 * Description :  This function handles internal jump to prev resume processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_jump_prev_resume_req_int(void) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_generic_req_int(IR_JUMP_PREV_RESUME_SUCCESS, SXI_PREVIOUS_RESUME, 0, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_start_resume_req_int
 *
 * Description :  This function handles internal jump to start resume processing under context of hla audio thread.
 *
 * Parameters  :
 *             :
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_jump_to_start_resume_req_int(void) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_generic_req_int(IR_JUMP_TO_START_RESUME_SUCCESS, SXI_JUMP_TO_START_RESUME, 0, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_playback_id_resume_req_int
 *
 * Description :  This function handles internal jump to playback id resume processing under context of hla audio thread.
 *
 * Parameters  :
 *          1  :  pData = pointer to playback id of track jumping to
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_jump_to_playback_id_resume_req_int(UINT16 playbackId) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_generic_req_int(IR_JUMP_TO_PLAYBACK_ID_RESUME_SUCCESS, SXI_JUMP_TO_PLAYBACKID_RESUME, 0, playbackId);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_time_offset_resume_req_int
 *
 * Description :  This function handles internal jump to time offset processing under context of hla audio thread.
 *
 * Parameters  :
 *          1  :  timeOffset = pointer to time offset where navigating to
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_jump_to_time_offset_resume_req_int(INT16 timeOffset) {

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        sxm_ir_process_generic_req_int(IR_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS, SXI_JUMP_TO_TIMEOFFSET_RESUME, timeOffset, 0);
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

#if SXM_USE_WBMD_IR
/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_mref_req_int
 *
 * Description :  This function handles internal jump to mref processing under context of hla audio thread.
 *
 * Parameters  :
 *          1  :  pData = pointer to mref of track jumping to
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_jump_to_mref_req_int(UINT32 mref) {
    UINT16 playbackId;

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        MREF_TYPE_SPECIFIER type = SXM_GET_MREF_TYPE(mref);
        UINT32 cutMref = 0;

        if (type == SXM_CUT_MREF_TYPE) {
            cutMref = mref;
        }
        else {
            sxm_wbmd_find_compound_start(type, mref, &cutMref);
        }

        if ((cutMref != 0U) &&
            (sxm_ir_list_get_playbackid_for_mref(&service.irList, &service.dataMutex, cutMref, &playbackId))) {
            sxm_ir_process_generic_req_int(IR_JUMP_TO_MREF_SUCCESS, SXI_JUMP_TO_PLAYBACKID, 0, playbackId);
        } else {
            /* issue application callback with fail status */
            NOTIFY(IR_OPERATION_FAIL, IR_JUMP_TO_MREF_FAIL);
        }
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_jump_to_mref_resume_req_int
 *
 * Description :  This function handles internal jump to mref resume processing under context of hla audio thread.
 *
 * Parameters  :
 *          1  :  pData = pointer to mref of track jumping to
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_ir_process_jump_to_mref_resume_req_int(UINT32 mref) {
    UINT16 playbackId;

    /* make sure request is valid for mode the module is in */
    if (IS_IR_ACTIVE()) {
        MREF_TYPE_SPECIFIER type = SXM_GET_MREF_TYPE(mref);
        UINT32 cutMref = 0;

        if (type == SXM_CUT_MREF_TYPE) {
            cutMref = mref;
        }
        else {
            sxm_wbmd_find_compound_start(type, mref, &cutMref);
        }

        if ((cutMref != 0U) &&
            (sxm_ir_list_get_playbackid_for_mref(&service.irList, &service.dataMutex, cutMref, &playbackId))) {
            sxm_ir_process_generic_req_int(IR_JUMP_TO_MREF_RESUME_SUCCESS, SXI_JUMP_TO_PLAYBACKID_RESUME, 0, playbackId);
        } else {
            /* issue application callback with fail status */
            NOTIFY(IR_OPERATION_FAIL, IR_JUMP_TO_MREF_RESUME_FAIL);
        }
    } else {
        /* issue application callback with fail status */
        NOTIFY(IR_OPERATION_FAIL, IR_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_wbmd_update
 *
 * Description :  This function handles internal wbmd mref update.
 *
 * Parameters  :
 *          1  :  mRef = Updated metadata reference..
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_ir_process_wbmd_update(const UINT32 *mRef) {
    IR_STORED_TRACK_INFO_STRUCT irTrackInfoNew;
    UINT32 assocPGmRef = 0;
    UINT32 assocSGmRef = 0;
    BOOL updateNeeded = FALSE;
    UINT16 sid = SXM_GET_MREF_WSID(*mRef);

    if (IS_IR_ACTIVE()) {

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
#endif

/*******************************************************************************
 *
 * Function    :  sxm_ir_process_generic_req_int
 *
 * Description :  This generic tune scan navigation function.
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
static void sxm_ir_process_generic_req_int(IR_CALLBACK_DETAIL successDetail, int controlCmd, INT16 timeOffset, UINT16 playbackId) {

    if (sxm_sxi_ir_playback_control(controlCmd, timeOffset, playbackId) != SXM_E_OK) {

        /* problem performing selection (assume sxi msg did not make it) */
        NOTIFY(IR_OPERATION_FAIL, IR_FAIL_SXI_TIMEOUT);
        return;
    }

    /* req went out ok
       module is always right !!!
       since it has accepted the request, it will process it as appropriate
       report success */
    NOTIFY(IR_OPERATION_SUCCESS, successDetail);
}

/*******************************************************************************
*
* Function    :  sxm_ir_send_message
*
* Description :  Sends a service-specific message
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  Returns TRUE if successful and FALSE otherwise.
*                Assumes the service is running.
********************************************************************************/
static BOOL sxm_ir_send_message(IR_MSG_TYPE msgType, const void *msgData, uint msgSize)
{
    return sxm_hla_audio_send_any_message(HLA_IR_SPECIFIC, msgType, msgData, msgSize, FALSE);
}

#endif /* !SXM_USE_GEN8 */

