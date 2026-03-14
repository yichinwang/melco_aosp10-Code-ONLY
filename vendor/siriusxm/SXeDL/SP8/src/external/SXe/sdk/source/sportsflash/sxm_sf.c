/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_sf.c
 * \author Eugene Lopatukhin
 * \date 5/09/2014
 *
 * Implementation file for Sports Flash service
 ******************************************************************************/

#include "sxm_build.h"


#if (!SXM_USE_GEN8)


#include "sxm_sdk.h"
#include "sxm_sxi.h"
#include <sxm_epg.h>
#include "sxm_sf_incl.h"
#include <util/sxm_timers_incl.h>
#include <util/sxm_callback_incl.h>
#include "sxm_audio.h"
#include <util/sxm_noname_internal.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_audio_util_internal.h>
#include <audio/sxm_audio_mode_tracker_incl.h>
#include <audio/sxm_hla_audio_incl.h>
#include <audio/sxm_audio_internal.h>
#include <sxi/sxm_sxi_internal.h>


#define SF_PLAYBACK_TIMER_INTERVAL  (5 * 60)
#define HOME_TEAM_BIT               (1<<31)


/* SF service message types */
typedef enum {
    SF_SERVICE_CONFIG,
    SF_PLAY_FLASH_EVENT,
    SF_REMAIN_ON_FLASH_EVENT_CHANNEL,
    SF_ABORT_FLASH_EVENT,
    SF_EVENT_PLAY_TIMER_EXPIRED,
    SF_OP_LIVE,
    SF_OP_PLAY,
    SF_OP_PAUSE,
    SF_OP_NEXT,
    SF_OP_PREV,
    SF_OP_JUMP_TO_START,
    SF_OP_JUMP_TO_TIME_OFFSET,
    SF_OP_JUMP_NEXT_RESUME,
    SF_OP_JUMP_PREV_RESUME,
    SF_OP_JUMP_TO_START_RESUME,
    SF_OP_JUMP_TO_TIME_OFFSET_RESUME,
    SF_LEAGUE_TABLES_OTA_UPDATE,
    SF_TEAM_TABLES_OTA_UPDATE,
} SF_MSG_TYPE;

/* SF service state operational state */
typedef enum {
    SF_SERVICE_NOT_CONFIGURED,                  /**< not configured and inactive */
    SF_IN_IDLE_MODE,                            /**< inactive */
    SF_PLAY_FLASH_EVENT_OP_IN_PROGRESS,         /**< starting flash event playback, transitional state */
    SF_PLAY_MODE,                               /**< service active, in playing a flash event */
    SF_SUSPENDED_CH_UNAVAILABLE_MODE,           /**< formally active, but sports flash channel became un-available */
} SF_OP_STATE;

/* Entry for sports flash event */
typedef struct sportsFlashEntryStruct {
    SXMFlashStatus flashEventData;
    struct sportsFlashEntryStruct *pNext, *pPrev;
} SPORTS_FLASH_EVENT_ENTRY_STRUCT;

/* Sports Flash event list */
typedef struct {
    uint eventCount;
    SPORTS_FLASH_EVENT_ENTRY_STRUCT *pEventList;
} SPORTS_FLASH_EVENT_LIST_INFO_STRUCT;

/* entry for active game */
typedef struct gameEntryStructSf {
    /* game data */
    UINT32 pid;
    UINT16 sid;
    UINT16 chanID;
    UINT8 sportsTeamBroadcastBias;
    UINT8 sportsLeagueBroadcastId;
    uint sportsTeamBroadcastIds[SXI_SPORT_TEAM_BROADCAST_ID_MAX];
    struct gameEntryStructSf *pNext;
} SF_GAME_ENTRY_STRUCT;

typedef struct {
    UINT16 teamsCount;
    UINT32 *pTeams;
} SPORTS_FLASH_TEAMS_INFO_STRUCT;

/* Sports Flash service structure */
typedef struct
{
    /* operational state of sports flash service */
    SF_OP_STATE state;

    /* previous operational state of sports flash service */
    SF_OP_STATE prevState;

    /* the last flash event id requested to play, valid only during starting request */
    UINT16 flashEventId;

    /* playback timer handle */
    uint playbackTimerHandle;

    /* sports flash events */
    SPORTS_FLASH_EVENT_LIST_INFO_STRUCT eventInfo;

    /* games list */
    SF_GAME_ENTRY_STRUCT *pGames;

    /* Teams list */
    SPORTS_FLASH_TEAMS_INFO_STRUCT teamInfo;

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

} SF_SERVICE_STRUCT;

typedef struct sfConfigureInfoStruct {
    uint sidCount;
    UINT16 sidList[MAX_SPORTS_FLASH_CH_MONITOR_CNT];
} SF_CONFIG_INFO_STRUCT;


/* private data */

/* sf service attributes */
static SF_SERVICE_STRUCT service;

/* check if sf has been configured */
#define IS_SF_CONFIGURED() ((service.state != SF_SERVICE_NOT_CONFIGURED))

/* check if sf is playing a flash event */
#define IS_SF_IN_PLAYING_STATE() (service.state == SF_PLAY_MODE)

/* check if sf is active */
#define IS_SF_MODE_CURRENTLY_ON() \
    (IS_SF_IN_PLAYING_STATE() || (service.state == SF_PLAY_FLASH_EVENT_OP_IN_PROGRESS && service.prevState == SF_PLAY_MODE))

/* check if sf is currently handling request */
#define IS_SF_CUR_PROCESSING_REQ_STATE() (service.state == SF_PLAY_FLASH_EVENT_OP_IN_PROGRESS)

#define CHANGE_SERVICE_STATE(newState) ((service.prevState = service.state), (service.state = newState))


/* Helper macros for sending messages to the service
   1. SF_SEND(msg, var) to send a service specific message with data from 'var'
   2. SF_SEND(msg) to send a service specific message with no data
*/
#define SF_SEND(...) sxm_sf_send_message( \
    HLA_MSG_ARG_TYPE(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_PTR(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_SIZE(__VA_ARGS__))

#define SF_SEND_RET(...) (EXPAND(SF_SEND(__VA_ARGS__)) ? SF_REQ_SUCCESS : SF_REQ_FAIL_PROBLEM_QUEUEING_REQUEST)

static BOOL sxm_sf_send_message(SF_MSG_TYPE msgType, const void *msgData, uint msgSize);

/* private functions */
static void sxm_sf_free_games_list(SF_GAME_ENTRY_STRUCT *pGames);
static void sxm_sf_update_active_game_list(const SXMPad *pPad, UINT16 sid, UINT16 cid);
static void sxm_sf_add_game_to_list(const SXMPad *pPad, UINT16 sid, UINT16 cid);
static BOOL sxm_sf_remove_game_from_list(UINT16 sid);
static BOOL sxm_sf_is_sid_on_list(UINT16 sid, UINT8 *pSportsLeagueBroadcastId, UINT32 *pPid);
static BOOL sxm_sf_are_teams_in_list(const uint *pTeams);

/* sxi indications needed by sports flash implementation */
static void sxm_sf_process_ota_league_tables_update(void);
static void sxm_sf_process_ota_team_tables_update(void);

/* internal processing hla audio thread context */
static void sxm_sf_process_service_config_req_int(const SF_CONFIG_INFO_STRUCT *);
static void sxm_sf_process_play_flash_event_req_int(UINT16 flashEventId);
static void sxm_sf_process_abort_flash_event_req_int(void);
static void sxm_sf_process_remain_on_flash_event_channel_req_int(void);
static void sxm_sf_process_play_req_int(void);
static void sxm_sf_process_pause_req_int(void);
static void sxm_sf_process_next_req_int(void);
static void sxm_sf_process_prev_req_int(void);
static void sxm_sf_process_jump_to_start_req_int(void);
static void sxm_sf_process_jump_to_time_offset_req_int(INT16 timeOffset);
static void sxm_sf_process_jump_next_resume_req_int(void);
static void sxm_sf_process_jump_prev_resume_req_int(void);
static void sxm_sf_process_jump_to_start_resume_req_int(void);
static void sxm_sf_process_jump_to_time_offset_resume_req_int(INT16 timeOffset);
static void sxm_sf_process_sports_flash_term_req_generic_int(SF_CALLBACK_DETAIL successDetail, int cmd);
static void sxm_sf_process_sports_flash_op_req_generic_int(SF_CALLBACK_DETAIL successDetail, int cmd, INT16 timeOffset);

/* processing under application call context (very fast/non blocking) */
static SF_REQ_STATUS sxm_sf_process_play_flash_event_req(UINT16 flashEventId);
static SF_REQ_STATUS sxm_sf_process_abort_flash_event_req(void);
static SF_REQ_STATUS sxm_sf_process_remain_on_channel_flash_event_req(void);
static SF_REQ_STATUS sxm_sf_process_live_req(void);
static SF_REQ_STATUS sxm_sf_process_play_req(void);
static SF_REQ_STATUS sxm_sf_process_pause_req(void);
static SF_REQ_STATUS sxm_sf_process_next_req(void);
static SF_REQ_STATUS sxm_sf_process_prev_req(void);
static SF_REQ_STATUS sxm_sf_process_jump_to_start_req(void);
static SF_REQ_STATUS sxm_sf_process_jump_to_time_offset_req(INT16 timeOffset);
static SF_REQ_STATUS sxm_sf_process_jump_next_resume_req(void);
static SF_REQ_STATUS sxm_sf_process_jump_prev_resume_req(void);
static SF_REQ_STATUS sxm_sf_process_jump_to_start_resume_req(void);
static SF_REQ_STATUS sxm_sf_process_jump_to_time_offset_resume_req(INT16 timeOffset);

/* sports flash event list management */
static BOOL sxm_sf_list_event_add(const SXMFlashStatus *pEventData);
static BOOL sxm_sf_list_event_remove(UINT16 eventId);
static BOOL sxm_sf_list_mark_event_played(UINT16 eventId);
static BOOL sxm_sf_is_event_on_list(UINT16 eventId, SXMFlashStatus *pEvent);
static void sxm_sf_list_delete(void);

/* timer functions */
static void sxm_sf_start_sf_duration_timer(void);
static void sxm_sf_stop_sf_duration_timer(void);
static void sxm_sf_delete_sf_duration_timer(void);

static void sxm_sf_duration_timer_expired(void*);

/* application callback handling */
static void sxm_sf_req_app_callback(uint status);

/* Private macros */
#define DATA_LOCK() sxm_mutex_lock(&service.dataMutex)
#define DATA_UNLOCK() sxm_mutex_unlock(&service.dataMutex)

#define ARG_TYPE(...) EXPAND(GET_ARG_1(__VA_ARGS__))
#define ARG_DETAIL(...) EXPAND(GET_ARG_2(__VA_ARGS__,SF_DETAIL_NONE))
#define ARG_VALUE(...) EXPAND(GET_ARG_3(__VA_ARGS__,0,0))

#define NOTIFY_APP(t,d,v) sxm_sf_req_app_callback(SET_SF_CALLBACK_STATUS_VALUE(t,d,v))
#define NOTIFY(...) EXPAND(NOTIFY_APP(ARG_TYPE(__VA_ARGS__),ARG_DETAIL(__VA_ARGS__),ARG_VALUE(__VA_ARGS__)))

/*******************************************************************************
 *
 * Function    :  sxm_sf_start
 *
 * Description :  This function starts Sports Flash service.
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
int sxm_sf_start(void(*callback)(int, int)) {

    int rc = SXM_E_NOMEM;

    /* initialize service memory */
    memset(&service, 0, sizeof(service));

    /* create data protection mutex (recursive) */
    do {
        if (sxm_mutex_init(&service.dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == SXM_EPAL_OK) {
            if (sxm_timers_create_timer(SF_PLAYBACK_TIMER_INTERVAL, &service.playbackTimerHandle, ONESHOT, sxm_sf_duration_timer_expired, NULL)) {

                service.appCallback = callback;
                service.appCallbackEnabled = TRUE;
                service.state = SF_SERVICE_NOT_CONFIGURED;
                service.prevState = SF_SERVICE_NOT_CONFIGURED;
                rc = SXM_E_OK;
                break;
            }
            sxm_mutex_destroy(&service.dataMutex);
        }
    } while(FALSE);

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_stop
 *
 * Description :  This function stops Sports Flash service and frees up its resources.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  A part of HLA termination procedure.
 *             :  Executed under exclusive lock. Must be free of other HLA locks.
 ********************************************************************************/
void sxm_sf_stop(void) {

    /* free up games list */
    sxm_sf_free_games_list(service.pGames);

    /* delete sports flash event list */
    sxm_sf_list_delete();

    /* delete teams list */
    if (service.teamInfo.pTeams != NULL) {
        sxe_free(service.teamInfo.pTeams);
    }

    /* stop timer which may be running */
    sxm_sf_stop_sf_duration_timer();

    /* delete duration timer */
    sxm_sf_delete_sf_duration_timer();

    /* free up mutex */
    sxm_mutex_destroy(&service.dataMutex);

    /* inform app service is stopped */
    NOTIFY(SF_SERVICE_STOPPED);
    service.appCallbackEnabled = FALSE;
}

/*******************************************************************************//**
 *
 * \brief Configures sports flash
 * 
 * The routine configures SF service operation for a specified list of sids.
 * Service must be configured before it can be used.
 *
 * \param[in] sidCount  number of entries in array of SID's
 * \param[in] sidList   pointer to array of SID's
 * 
 * \retval SF_REQ_SUCCESS Configuration request was good
 * \retval SF_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM Parameter out of range
 * \retval SF_REQ_FAIL_SERVICE_NOT_RUNNING_OK Service is not running correctly
 * \retval SF_REQ_FAIL_SERVICE_NOT_CONFIGURED
 * \retval SF_REQ_FAIL_PROBLEM_QUEUEING_REQUEST Was unable to process request
 *                                              due to a queueing issue.
 * \retval SF_REQ_FAIL_NOT_SUPPORTED
 *
 ********************************************************************************/
SF_REQ_STATUS sxm_sf_configure(uint sidCount, const UINT16 *sidList) {

    UINT16 i;
    SF_REQ_STATUS rc = SF_REQ_SUCCESS;
    SF_CONFIG_INFO_STRUCT configInfo;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* allow empty sid list to remove sids from config */
        if ((sidCount == 0) ||
            ((sidList != NULL) && (sidCount <= MAX_SPORTS_FLASH_CH_MONITOR_CNT) && (sidCount > 0))) {

                configInfo.sidCount = sidCount;
                for (i = 0; i < sidCount; i++) {
                    configInfo.sidList[i] = sidList[i];
                }

                /* issue request to do sports flash configuration */
                if (!SF_SEND(SF_SERVICE_CONFIG, configInfo)) {
                    rc = SF_REQ_FAIL_PROBLEM_QUEUEING_REQUEST;
                }
        } else {
            rc = SF_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM;
        }
    } else {
        rc = SF_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Configures the service to handle games info for specific teams.
 *
 * \param[in] teamsCount  number of entries in teams array.
 * \param[in] pTeamsList  pointer to array of teams.
 *
 * \retval SXM_E_OK     Teams list successfully saved.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_NOMEM  No memory available for allocation.
 *
 * \note   To reset service to monitor all available teams pTeamsList
 *         pointer should be passed as NULL.
 *
 ********************************************************************************/
int sxm_sf_teams_configure(UINT16 teamsCount, const UINT32 *pTeamsList)
{
    int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        DATA_LOCK();
        if (service.teamInfo.pTeams != NULL) {
            sxe_free(service.teamInfo.pTeams);
        }
        if (pTeamsList != NULL) {
            if ((service.teamInfo.pTeams = (UINT32*)sxe_malloc(sizeof(service.teamInfo.pTeams[0]) * teamsCount)) != NULL) {
                memcpy(service.teamInfo.pTeams, pTeamsList, teamsCount * sizeof(UINT32));
                service.teamInfo.teamsCount = teamsCount;
            } else {
                service.teamInfo.teamsCount = 0;
                rc = SXM_E_NOMEM;
            }
        } else {
            // Reset to monitor all teams
            service.teamInfo.pTeams = NULL;
            service.teamInfo.teamsCount = 0;
        }
        DATA_UNLOCK();
    } else {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_are_teams_in_list
 *
 * Description :  Checks if playing teams are included in provided teams list.
 *
 * Parameters  :
 *          1  :  pTeams = pointer to teams checked for.
 *
 * Returns     :  TRUE on success and FALSE otherwise
 *
 * Note        :  DATA_LOCK should be applied outside of this function
 ********************************************************************************/
static BOOL sxm_sf_are_teams_in_list(const uint *pTeams) {
    int i;
    BOOL result = FALSE;

    if (service.teamInfo.pTeams != NULL) {
        for (i = 0; i < service.teamInfo.teamsCount; i++) {
            if ((pTeams[0] == service.teamInfo.pTeams[i]) ||
                (pTeams[1] == service.teamInfo.pTeams[i])) {
                result = TRUE;
                break;
            }
        }
    } else {
        // Service  was not configured yet. Monitoring all teams.
        result = TRUE;
    }

    return result;
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_play_flash_event_req_int
 *
 * Description :  This function handles request of starting Sports Flash event playback.
 *
 *          1  :  pData = pointer to id of flash event trying to play
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  Successful callback occurs only after indication is received and it is good.
 ********************************************************************************/
static void sxm_sf_process_play_flash_event_req_int(UINT16 flashEventId) {

    if (!sxm_sf_is_event_on_list(flashEventId, NULL)) {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_FLASH_EVENT_INVALID_FLASH_EVENT_ID);
        return;
    }

    if (IS_SF_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_BUSY_PROCESSING_PREV_REQ);
        return;
    }

    if (sxm_sxi_tune(SXI_FLASH_EVENT, flashEventId, 0, 0, SXI_I2S_PATH_ENABLED) != SXM_E_OK) {

        /* problem performing selection (assume sxi msg did not make it) */
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_FAIL_SXI_TIMEOUT);
        return;
    }

    /* request ok update state */
    service.flashEventId = flashEventId;
    CHANGE_SERVICE_STATE(SF_PLAY_FLASH_EVENT_OP_IN_PROGRESS);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_remain_on_flash_event_channel_req_int
 *
 * Description :  This function handles request of remaining on Sports Flash event channel.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_remain_on_flash_event_channel_req_int(void) {

    sxm_sf_process_sports_flash_term_req_generic_int(SF_FLASH_EVENT_REMAIN_ON_CHANNEL_SUCCESS, SXI_REMAIN_ON_FLASH_EVENT_CHANNEL);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_abort_flash_event_req_int
 *
 * Description :  This function handles request to abort Sports Flash event playback.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_abort_flash_event_req_int(void) {

    sxm_sf_process_sports_flash_term_req_generic_int(SF_FLASH_EVENT_PLAYBACK_ABORT_SUCCESS, SXI_ABORT_FLASH_EVENT);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_sports_flash_term_req_generic_int
 *
 * Description :  This generic sports flash mode termination function.
 *
 * Parameters  :
 *          1  :  successDetail = notification detail value for success case
 *          2  :  chanSelCmd = sxi command to perform operation
 * Returns     :
 *
 * Note        :  Successful callback occurs after command response is received.
 ********************************************************************************/
static void sxm_sf_process_sports_flash_term_req_generic_int(SF_CALLBACK_DETAIL successDetail, int cmd) {

    if (IS_SF_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_BUSY_PROCESSING_PREV_REQ);
        return;
    }

    if (!IS_SF_IN_PLAYING_STATE()) {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
        return;
    }

    if (sxm_sxi_tune(cmd, 0, 0, 0, SXI_I2S_PATH_ENABLED) != SXM_E_OK) {

        /* problem performing selection (assume sxi msg did not make it) */
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_FAIL_SXI_TIMEOUT);
        return;

    }

    /* req went out ok
       module is always right !!!
       since it has accepted the request, it will process it as appropriate
       report success */
    NOTIFY(SF_OPERATION_REQ_SUCCESS, successDetail);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_live_req_int
 *
 * Description :  This function goes to "live" play point.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_live_req_int(void) {

    sxm_sf_process_sports_flash_op_req_generic_int(SF_LIVE_SUCCESS, SXI_LIVE, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_play_req_int
 *
 * Description :  This function starts playing Sports Flash event when it is paused.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_play_req_int(void) {

    sxm_sf_process_sports_flash_op_req_generic_int(SF_PLAY_SUCCESS, SXI_PLAY, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_pause_req_int
 *
 * Description :  This function paused Sports Flash event when it is playing.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_pause_req_int(void) {

    sxm_sf_process_sports_flash_op_req_generic_int(SF_PAUSE_SUCCESS, SXI_PAUSE, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_next_req_int
 *
 * Description :  This function got to next track of Sports Flash Event.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_next_req_int(void) {

    sxm_sf_process_sports_flash_op_req_generic_int(SF_NEXT_SUCCESS, SXI_NEXT, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_prev_req_int
 *
 * Description :  This function got to prev track of Sports Flash event.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_prev_req_int(void) {

    sxm_sf_process_sports_flash_op_req_generic_int(SF_PREV_SUCCESS, SXI_PREVIOUS, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_jump_to_start_req_int
 *
 * Description :  This function jumps to start of Sports Flash event.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_jump_to_start_req_int(void) {

    sxm_sf_process_sports_flash_op_req_generic_int(SF_JUMP_TO_START_SUCCESS, SXI_JUMP_TO_START, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_jump_to_time_offset_req_int
 *
 * Description :  This function jumps to time offset of Sports Flash event.
 *
 * Parameters  :
 *          1  :  pData = pointer to time offset where navigating to
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_jump_to_time_offset_req_int(INT16 timeOffset) {

    sxm_sf_process_sports_flash_op_req_generic_int(SF_JUMP_TO_TIME_OFFSET_SUCCESS, SXI_JUMP_TO_TIMEOFFSET, timeOffset);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_jump_next_resume_req_int
 *
 * Description :  This function jumps to next track of Sports Flash event and resumes playback.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_jump_next_resume_req_int(void) {

    sxm_sf_process_sports_flash_op_req_generic_int(SF_JUMP_NEXT_RESUME_SUCCESS, SXI_NEXT_RESUME, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_jump_prev_resume_req_int
 *
 * Description :  This function jumps to prev track of Sports Flash event and resumes playback.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_jump_prev_resume_req_int(void) {

    sxm_sf_process_sports_flash_op_req_generic_int(SF_JUMP_PREV_RESUME_SUCCESS, SXI_PREVIOUS_RESUME, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_jump_to_start_resume_req_int
 *
 * Description :  This function jumps to start of Sports Flash event and resumes playback.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_jump_to_start_resume_req_int(void) {

    sxm_sf_process_sports_flash_op_req_generic_int(SF_JUMP_TO_START_RESUME_SUCCESS, SXI_JUMP_TO_START_RESUME, 0);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_jump_to_time_offset_resume_req_int
 *
 * Description :  This function jumps to time offset of Sports Flash event and resumes playback.
 *
 * Parameters  :
 *          1  :  pData = pointer to time offset where navigating to
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_jump_to_time_offset_resume_req_int(INT16 timeOffset) {

    sxm_sf_process_sports_flash_op_req_generic_int(SF_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS, SXI_JUMP_TO_TIMEOFFSET_RESUME, timeOffset);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_sports_flash_op_req_generic_int
 *
 * Description :  This generic sports flash operation function.
 *
 * Parameters  :
 *          1  :  successDetail = notification detail value for success case
 *          2  :  controlCmd = sxi command to perform operation
 *          3  :  timeOffset = time offset for applicable commands
 * Returns     :
 *
 * Note        :  Successful callback occurs after command response is received.
 ********************************************************************************/
static void sxm_sf_process_sports_flash_op_req_generic_int(SF_CALLBACK_DETAIL successDetail, int cmd, INT16 timeOffset) {

    if (IS_SF_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_BUSY_PROCESSING_PREV_REQ);
        return;
    }

    if (!IS_SF_IN_PLAYING_STATE()) {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE);
        return;
    }

    if (sxm_sxi_ir_playback_control(cmd, timeOffset, 0) != SXM_E_OK) {

        /* problem performing selection (assume sxi msg did not make it) */
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_FAIL_SXI_TIMEOUT);
        return;
    }

    /* req went out ok
       module is always right !!!
       since it has accepted the request, it will process it as appropriate
       report success */
    NOTIFY(SF_OPERATION_REQ_SUCCESS, successDetail);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process
 *
 * Description :  SF service processing done here.
 *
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
void sxm_sf_process(uint msgType, const void * msgData, uint msgSize) {

    switch(msgType) {
        case SF_SERVICE_CONFIG:
            if (NULL != msgData && sizeof(SF_CONFIG_INFO_STRUCT) == msgSize) {
                sxm_sf_process_service_config_req_int((const SF_CONFIG_INFO_STRUCT *)msgData);
            }
            break;
        case SF_PLAY_FLASH_EVENT:
            if (NULL != msgData && sizeof(UINT16) == msgSize) {
                sxm_sf_process_play_flash_event_req_int(*(UINT16 *)msgData);
            }
            break;
        case SF_REMAIN_ON_FLASH_EVENT_CHANNEL:
            sxm_sf_process_remain_on_flash_event_channel_req_int();
            break;
        case SF_ABORT_FLASH_EVENT:
            sxm_sf_process_abort_flash_event_req_int();
            break;
        case SF_OP_LIVE:
            sxm_sf_process_live_req_int();
            break;
        case SF_OP_PLAY:
            sxm_sf_process_play_req_int();
            break;
        case SF_OP_PAUSE:
            sxm_sf_process_pause_req_int();
            break;
        case SF_OP_NEXT:
            sxm_sf_process_next_req_int();
            break;
        case SF_OP_PREV:
            sxm_sf_process_prev_req_int();
            break;
        case SF_OP_JUMP_TO_START:
            sxm_sf_process_jump_to_start_req_int();
            break;
        case SF_OP_JUMP_TO_TIME_OFFSET:
            if (NULL != msgData && sizeof(INT16) == msgSize) {
                sxm_sf_process_jump_to_time_offset_req_int(*(INT16 *)msgData);
            }
            break;
        case SF_OP_JUMP_NEXT_RESUME:
            sxm_sf_process_jump_next_resume_req_int();
            break;
        case SF_OP_JUMP_PREV_RESUME:
            sxm_sf_process_jump_prev_resume_req_int();
            break;
        case SF_OP_JUMP_TO_START_RESUME:
            sxm_sf_process_jump_to_start_resume_req_int();
            break;
        case SF_OP_JUMP_TO_TIME_OFFSET_RESUME:
            if (NULL != msgData && sizeof(INT16) == msgSize) {
                sxm_sf_process_jump_to_time_offset_resume_req_int(*(INT16 *)msgData);
            }
            break;
        case SF_LEAGUE_TABLES_OTA_UPDATE:
            sxm_sf_process_ota_league_tables_update();
            break;
        case SF_TEAM_TABLES_OTA_UPDATE:
            sxm_sf_process_ota_team_tables_update();
            break;
        default:
            break;
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_service_config_req_int
 *
 * Description :  This function handles Sports Flash configuration.
 *
 * Parameters  :
 *          1  :  pData = pointer to configuration information
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_service_config_req_int(const SF_CONFIG_INFO_STRUCT * pConfigInfo) {

    /* make sure not in a middle of processing previous request */
    if (!IS_SF_CUR_PROCESSING_REQ_STATE()) {

        /* configure sf operation */
        if (sxm_sxi_chan_attrib_list(SXI_ATTRIBUTE_APPLY_SPORTS_FLASH,
            (int)pConfigInfo->sidCount,
            pConfigInfo->sidList) == SXM_E_OK) {

            /* sf configuration was successful */
            if (!IS_SF_CONFIGURED())
                CHANGE_SERVICE_STATE(SF_IN_IDLE_MODE);

            NOTIFY(SF_SERVICE_CONFIG_SUCCESS);

        } else {
            NOTIFY(SF_SERVICE_CONFIG_FAIL, SF_FAIL_SXI_TIMEOUT);
        }
    } else {
        NOTIFY(SF_SERVICE_CONFIG_FAIL, SF_BUSY_PROCESSING_PREV_REQ);
    }
}

/*******************************************************************************//**
 *
 * \brief Requests operation by be performed by sports flash service
 * 
 * The routine provides ability for application to control SF playback
 * functionality through a set of operation requests.
 *
 * \param[in] reqType       type of supported request.
 * \param[in] flashEventId  id of flash event to play for starting playback
 * \param[in] timeOffset    time offset for time navigation command
 * 
 * \retval SF_REQ_SUCCESS
 * request was accepted by SF service
 * \retval SF_REQ_FAIL_INVAL_OR_OUT_OF_RANGE_PARAM
 * request rejected by SF service due to bad parameters
 * \retval SF_REQ_FAIL_SERVICE_NOT_RUNNING_OK
 * request rejected by SF service due to service not running OK
 * \retval SF_REQ_FAIL_SERVICE_NOT_CONFIGURED
 * request rejected by SF service due to service not being configured
 * \retval SF_REQ_FAIL_PROBLEM_QEUING_REQUEST
 * request rejected by SF service due internal service problem queueing the request
 * \retval SF_REQ_FAIL_NOT_SUPPORTED
 * invalid request
 *
 ********************************************************************************/
SF_REQ_STATUS sxm_sf_issue_op_req(SF_REQ_TYPE reqType, UINT16 flashEventId, INT16 timeOffset) {

    SF_REQ_STATUS reqStatus;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* make sure service is configured */
        if (IS_SF_CONFIGURED()) {
            switch (reqType) {
                case SF_SPORTS_FLASH_EVENT_PLAYBACK_START:
                    reqStatus = sxm_sf_process_play_flash_event_req(flashEventId);
                    break;
                case SF_SPORTS_FLASH_EVENT_PLAYBACK_ABORT:
                    reqStatus = sxm_sf_process_abort_flash_event_req();
                    break;
                case SF_SPORTS_FLASH_EVENT_REMAIN_ON_CHANNEL:
                    reqStatus = sxm_sf_process_remain_on_channel_flash_event_req();
                    break;
                case SF_LIVE:
                     reqStatus = sxm_sf_process_live_req();
                     break;
                case SF_PLAY:
                    reqStatus = sxm_sf_process_play_req();
                    break;
                case SF_PAUSE:
                    reqStatus = sxm_sf_process_pause_req();
                    break;
                case SF_NEXT:
                    reqStatus = sxm_sf_process_next_req();
                    break;
                case SF_PREV:
                    reqStatus = sxm_sf_process_prev_req();
                    break;
                case SF_JUMP_TO_START:
                    reqStatus = sxm_sf_process_jump_to_start_req();
                    break;
                case SF_JUMP_TO_TIME_OFFSET:
                    reqStatus = sxm_sf_process_jump_to_time_offset_req(timeOffset);
                    break;
                case SF_JUMP_NEXT_RESUME:
                    reqStatus = sxm_sf_process_jump_next_resume_req();
                    break;
                case SF_JUMP_PREV_RESUME:
                    reqStatus = sxm_sf_process_jump_prev_resume_req();
                    break;
                case SF_JUMP_TO_START_RESUME:
                    reqStatus = sxm_sf_process_jump_to_start_resume_req();
                    break;
                case SF_JUMP_TO_TIME_OFFSET_RESUME:
                    reqStatus = sxm_sf_process_jump_to_time_offset_resume_req(timeOffset);
                    break;
                default:
                    reqStatus = SF_REQ_FAIL_NOT_SUPPORTED;
                    break;
            }
        } else {
            reqStatus = SF_REQ_FAIL_SERVICE_NOT_CONFIGURED;
        }
    } else {
        reqStatus = SF_REQ_FAIL_SERVICE_NOT_RUNNING_OK;
    }
    SERVICE_UNLOCK();

    return reqStatus;
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_play_flash_event_req
 *
 * Description : This function handles sports flash event playback start request. 
 *             : It is a non blocking call and callback will be used to notify application 
 *             : if it was successful.
 * 
 *          1  :  flashEventId = id of flash event to play.
 *
 * Parameters  :
 *
 * Returns     :  SF_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static SF_REQ_STATUS sxm_sf_process_play_flash_event_req(UINT16 flashEventId) {
    return SF_SEND_RET(SF_PLAY_FLASH_EVENT, flashEventId);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_remain_on_channel_flash_event_req
 *
 * Description : This function handles sports flash remaining on the same channel request. 
 *             : It is a non blocking call and callback will be used to notify application 
 *             : if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  SF_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static SF_REQ_STATUS sxm_sf_process_remain_on_channel_flash_event_req(void) {
    return SF_SEND_RET(SF_REMAIN_ON_FLASH_EVENT_CHANNEL);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_abort_flash_event_req
 *
 * Description : This function handles sports flash playback aborting. It is a
 *             : non blocking call and callback will be used to notify application 
 *             : if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  SF_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static SF_REQ_STATUS sxm_sf_process_abort_flash_event_req(void) {
    return SF_SEND_RET(SF_ABORT_FLASH_EVENT);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_live_req
 *
 * Description : This function handles sports flash going to live. It is a
 *             : non blocking call and callback will be used to notify application 
 *             : if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  SF_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static SF_REQ_STATUS sxm_sf_process_live_req(void) {
    return SF_SEND_RET(SF_OP_LIVE);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_play_req
 *
 * Description : This function handles resuming sports flash playback if it was paused. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  SF_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static SF_REQ_STATUS sxm_sf_process_play_req(void) {
    return SF_SEND_RET(SF_OP_PLAY);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_pause_req
 *
 * Description : This function handles pausing sports flash playback. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  SF_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static SF_REQ_STATUS sxm_sf_process_pause_req(void) {
    return SF_SEND_RET(SF_OP_PAUSE);
}
/*******************************************************************************
 *
 * Function    :  sxm_sf_process_next_req
 *
 * Description : This function handles next track transition. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  SF_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static SF_REQ_STATUS sxm_sf_process_next_req(void) {
    return SF_SEND_RET(SF_OP_NEXT);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_prev_req
 *
 * Description : This function handles prev track transition. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  SF_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static SF_REQ_STATUS sxm_sf_process_prev_req(void) {
    return SF_SEND_RET(SF_OP_PREV);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_jump_to_start_req
 *
 * Description : This function handles jumping to start of buffer. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  SF_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static SF_REQ_STATUS sxm_sf_process_jump_to_start_req(void) {
    return SF_SEND_RET(SF_OP_JUMP_TO_START);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_jump_to_time_offset_req
 *
 * Description : This function handles time navigation. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  SF_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static SF_REQ_STATUS sxm_sf_process_jump_to_time_offset_req(INT16 timeOffset) {
    return SF_SEND_RET(SF_OP_JUMP_TO_TIME_OFFSET, timeOffset);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_jump_next_resume_req
 *
 * Description : This function handles jumping to next track and resuming playback. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  SF_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static SF_REQ_STATUS sxm_sf_process_jump_next_resume_req(void) {
    return SF_SEND_RET(SF_OP_JUMP_NEXT_RESUME);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_jump_prev_resume_req
 *
 * Description : This function handles jumping to previous track and resuming playback. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  SF_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static SF_REQ_STATUS sxm_sf_process_jump_prev_resume_req(void) {
    return SF_SEND_RET(SF_OP_JUMP_PREV_RESUME);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_jump_to_start_resume_req
 *
 * Description : This function handles jumping to start of buffer and resuming playback. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  SF_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static SF_REQ_STATUS sxm_sf_process_jump_to_start_resume_req(void) {
    return SF_SEND_RET(SF_OP_JUMP_TO_START_RESUME);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_jump_to_time_offset_resume_req
 *
 * Description : This function handles jumping time offset and resuming playback. It is a non blocking
 *             : call and callback will be used to notify application if it was successful.
 *
 * Parameters  :
 *
 * Returns     :  SF_REQ_SUCCESS on success and error code otherwise.
 *
 * Note        :
 ********************************************************************************/
static SF_REQ_STATUS sxm_sf_process_jump_to_time_offset_resume_req(INT16 timeOffset) {
    return SF_SEND_RET(SF_OP_JUMP_TO_TIME_OFFSET_RESUME, timeOffset);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_channel_select_ind
 *
 * Description :  This function processing of channel select indication sxi message.
 *
 * Parameters  :
 *          1  :  pData = pointer to message structure
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_sf_process_channel_select_ind(const AudioTune * ind) {

    switch (service.state) {
        case SF_SERVICE_NOT_CONFIGURED:
        case SF_IN_IDLE_MODE:
            break;
        case SF_PLAY_FLASH_EVENT_OP_IN_PROGRESS:
            switch (ind->code) {
                case IC_FLASH_EVENT_NOMINAL:
                    if (ind->secid == service.flashEventId) {
                        DATA_LOCK();
                        service.sid = ind->sid;
                        service.pid = ind->p.pid;
                        DATA_UNLOCK();
                        CHANGE_SERVICE_STATE(SF_PLAY_MODE);
                        NOTIFY(SF_OPERATION_REQ_SUCCESS, SF_FLASH_EVENT_PLAYBACK_START_SUCCESS);
                        sxm_audio_mode_tracker_set_active_mode(AUDIO_MODE_SF_ACTIVE);

                        /* According to SXi Implementation Guide section 9.3.9.1 Staying on the SportsFlash Channel:
                           Each time the Host initiates play of a SportsFlash event, it must start a 5-minute timer. */
                        sxm_sf_start_sf_duration_timer();
                    }
                    break;
                case IC_FLASH_EVENT_UNAVAIL:
                    if (ind->secid == service.flashEventId) {
                        /* Going to previous state because the request could be sent from another SF playback */
                        SF_OP_STATE prev = service.prevState;
                        CHANGE_SERVICE_STATE(prev);
                        NOTIFY(SF_OPERATION_REQ_FAIL, SF_FLASH_EVENT_PLAYBACK_START_FAIL);
                    }
                    break;
                default:
                    break;
            }
            break;
        case SF_PLAY_MODE:
        case SF_SUSPENDED_CH_UNAVAILABLE_MODE:
            switch (ind->code) {
                case IC_NOMINAL:
                case IC_TUNEMIX_NOMINAL:
                case IC_SCAN_NOMINAL:
                case IC_BULLETIN_NOMINAL:
                    DATA_LOCK();
                    service.sid = 0;
                    service.pid = 0;
                    DATA_UNLOCK();
                    CHANGE_SERVICE_STATE(SF_IN_IDLE_MODE);
                    NOTIFY(SF_SPORTS_FLASH_PLAYBACK_MODE_EXITED);
                    sxm_sf_stop_sf_duration_timer();
                    sxm_audio_mode_tracker_drop_active_mode(AUDIO_MODE_SF_ACTIVE);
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
 * Function    :  sxm_sf_process_channel_info_ind
 *
 * Description :  This function processing of channel info indication sxi message.
 *
 * Parameters  :
 *          1  :  pData = pointer to message structure
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_sf_process_chan_info_ind(const ChanInfoInd * ind) {

    if (ind->code == IC_DELETE) {
        sxm_sf_remove_game_from_list(ind->sid);
    }
}
/*******************************************************************************
 *
 * Function    :  sxm_sf_process_metada_ind
 *
 * Description :  This function is used to process MetadataInd message.
 *
 * Parameters  :
 *          1  :  pData = pointer to message data.
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_sf_process_metada_ind(const MetadataInd * ind) {

    sxm_sf_update_active_game_list(&ind->p, ind->sid, ind->id);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_update_active_game_list
 *
 * Description :  This function updates active game list based on metadata information.
 *
 * Parameters  :
 *          1  :  pPad = pointer to structure which is contains pad information.
 *          2  :  sid = service identifier for pad data
 *          3  :  cid = channel identifier for pad data
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_update_active_game_list(const SXMPad *pPad, UINT16 sid, UINT16 cid) {

    UINT8 sportsLeagueBroadcastId;
    UINT32 pid;
    SXMLeague league;

    /* check if sports league and team was received */
    if (ISBITSET(pPad->m.valid, SPORTS_LEAGUE_VALID_BIT) && ISBITSET(pPad->m.valid, SPORTS_TEAM_VALID_BIT)) {

        /* make sure league supoprts sports flash */
        if ((sxm_sxi_global_league_id_valid(pPad->m.leaguebroadcastid) == SXM_E_OK) &&
            (sxm_sxi_global_league(pPad->m.leaguebroadcastid, &league) == SXM_E_OK) && (league.sfe)) {

            /* Check there is no active game on the channel */
            if (sxm_sf_is_sid_on_list(sid, &sportsLeagueBroadcastId, &pid)) {

                /* There is an active game, check it is not the same:*/
                if (((pPad->pid & ~SXI_PID_TOGGLE_BIT_MASK) != (pid & ~SXI_PID_TOGGLE_BIT_MASK))) {
                    /* New game started, remove old one */
                    sxm_sf_remove_game_from_list(sid);
                } else {
                    /* Already in list. Do nothing. */
                    return;
                }
            }

            /* now can add new entry */
            sxm_sf_add_game_to_list(pPad, sid, cid);
        }
    } else {
        /* game ended remove it from league list */
        sxm_sf_remove_game_from_list(sid);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_add_game_to_list
 *
 * Description :  This function adds new game to the active game list.
 *
 * Parameters  :
 *          1  :  pPad = pointer to metadata information for the game being added.
 *          2  :  sid =  service identifier
 *          3  :  cid =  channel identifier
 *
 * Returns     :   None
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_add_game_to_list(const SXMPad *pPad, UINT16 sid, UINT16 cid) {

    SF_GAME_ENTRY_STRUCT *pNewGameEntry, *pCurGameEntry;

    /* allocate new entry */
    pNewGameEntry = (SF_GAME_ENTRY_STRUCT *)sxe_malloc(sizeof(SF_GAME_ENTRY_STRUCT));

    if (pNewGameEntry != NULL) {

        DATA_LOCK();

        /* populate new entry */
        pNewGameEntry->pid = (UINT32)pPad->pid;
        pNewGameEntry->sid = sid;
        pNewGameEntry->chanID = cid;

        pNewGameEntry->sportsTeamBroadcastBias = pPad->m.teambroadcastbias;
        pNewGameEntry->sportsLeagueBroadcastId = pPad->m.leaguebroadcastid;
        pNewGameEntry->pNext = NULL;
        memcpy(pNewGameEntry->sportsTeamBroadcastIds, pPad->m.teambroadcastid, sizeof(pPad->m.teambroadcastid));

        /* connect to the list */
        if (service.pGames == NULL) {
            service.pGames = pNewGameEntry;
        } else {
            pCurGameEntry = service.pGames;
            /* advance to the last entry */
            while (pCurGameEntry->pNext != NULL) {
                pCurGameEntry = pCurGameEntry->pNext;
            }
            /* hook up new entry */
            pCurGameEntry->pNext = pNewGameEntry;
        }

        if (sxm_sf_are_teams_in_list(pPad->m.teambroadcastid) == TRUE) {
            /* inform application */
            NOTIFY(SF_ENTRY_ADDED, (int)(pPad->m.leaguebroadcastid), sid);
        }

        DATA_UNLOCK();
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_remove_game_from_list
 *
 * Description :  This function removes game from active game list.
 *
 * Parameters  :
 *          1  :  sid = service identifier for game being removed from the list.
 *
 * Returns     :  TRUE on success and FALSE otherwise
 *
 * Note        :
 ********************************************************************************/
static BOOL sxm_sf_remove_game_from_list(UINT16 sid) {

    BOOL found = FALSE;
    SF_GAME_ENTRY_STRUCT *pPrev = NULL, *pEntry;

    DATA_LOCK();
    for (pEntry = service.pGames; pEntry != NULL; pEntry = pEntry->pNext) {
        if (pEntry->sid == sid) {
            found = TRUE;
            break;
        }
        pPrev = pEntry;
    }

    if (found == TRUE) {
        /* Entry found. Check it is not the first one. */
        if (pPrev != NULL) {
            pPrev->pNext = pEntry->pNext;
        } else {
            service.pGames = pEntry->pNext;
        }

        if (sxm_sf_are_teams_in_list(pEntry->sportsTeamBroadcastIds) == TRUE) {
            /* inform application */
            NOTIFY(SF_ENTRY_REMOVED, (int)pEntry->sportsLeagueBroadcastId, pEntry->sid);
        }
        sxe_free(pEntry);
    }
    DATA_UNLOCK();

    return found;
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_is_sid_on_list
 *
 * Description :  This function determines if there is active game for specified sid.
 *
 * Parameters  :
 *          1  :  sid = service identifier for active game
 *          2  :  pSportsLeagueBroadcastId = pointer to sports league which gets
 *                populated if active game is found for specified sid.
 *          3  :  pPid = pointer to game PID if active game is found.
 *
 * Returns     :   TRUE on success and FALSE otherwise
 *
 * Note        :
 ********************************************************************************/
static BOOL sxm_sf_is_sid_on_list(UINT16 sid, UINT8 *pSportsLeagueBroadcastId, UINT32 *pPid) {

    BOOL rc = FALSE;
    SF_GAME_ENTRY_STRUCT *pEntry;

    DATA_LOCK();
    for (pEntry = service.pGames; pEntry != NULL; pEntry = pEntry->pNext) {
        if (pEntry->sid == sid) {
            *pSportsLeagueBroadcastId = pEntry->sportsLeagueBroadcastId;
            *pPid = pEntry->pid;
            rc = TRUE;
            break;
        }
    }
    DATA_UNLOCK();

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_ir_playback_info_ind
 *
 * Description :  This function processing of playback info indication sxi message.
 *
 * Parameters  :
 *          1  :  pData = pointer to message structure
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void sxm_sf_process_ir_playback_info_ind(const IRPlaybackInfoInd * ind) {

    if (IC_FLASH_EVENT_NOMINAL == ind->code) {

        /* inform application that new ir playback progress info is available */
        NOTIFY(SF_PLAYBACK_INFO);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_ir_playback_metadata_ind
 *
 * Description :  This function processing of playback metadata indication sxi message.
 *
 * Parameters  :
 *          1  :  pData = pointer to message structure
 * Returns     :
 *
 * Note        :  
 ********************************************************************************/
void sxm_sf_process_ir_playback_metadata_ind(const IRPlaybackMetadataInd * ind) {

    if (ind->code == IC_FLASH_EVENT_NOMINAL) {
        DATA_LOCK();
        service.sid = ind->sid;
        service.pid = ind->p.pid;
        DATA_UNLOCK();
        /* inform application that new ir playback metadata is available */
        NOTIFY(SF_PLAYBACK_METADATA);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_flash_ind
 *
 * Description :  This function processing of flash event indication sxi message.
 *
 * Parameters  :
 *          1  :  pData = pointer to message structure
 * Returns     :
 *
 * Note        :  
 ********************************************************************************/
void sxm_sf_process_flash_ind(const FlashInd * ind) {

    if ((ind->code == IC_NOMINAL) && (ind->fs.type == SXI_SPORTS_FLASH)) {

        switch(ind->fs.status) {
            case SXI_FLASH_EVENT_ALERT:
                if (sxm_sf_list_event_add(&ind->fs)) {
                    NOTIFY(SF_SPORTS_FLASH_EVENT_ADDED, SF_DETAIL_NONE, ind->fs.eventid);
                }
                break;
            case SXI_FLASH_EVENT_EXPIRY:
                if (sxm_sf_list_event_remove(ind->fs.eventid)) {
                    NOTIFY(SF_SPORTS_FLASH_EVENT_REMOVED, SF_DETAIL_NONE, ind->fs.eventid);
                }
                break;
            case SXI_FLASH_EVENT_PLAYED:
                if (sxm_sf_list_mark_event_played(ind->fs.eventid)) {
                    NOTIFY(SF_SPORTS_FLASH_EVENT_PLAYED, SF_DETAIL_NONE, ind->fs.eventid);
                }
                break;
            default:
                break;
        }
    }
}

/*******************************************************************************//**
 *
 * \brief Provides count of events on the list
 *
 * \param[in] eventType  type of events for which count is being requested
 *
 * \return number of events
 *
 ********************************************************************************/
uint sxm_sf_list_get_event_count(SF_EVENT_EXTRACT_QUALIFIER eventType) {
    uint count = 0;
    byte eventStatus = SXI_FLASH_EVENT_ALERT;
    BOOL lookForAllEvents = FALSE;
    SPORTS_FLASH_EVENT_ENTRY_STRUCT *pCurFlashEventEntry;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {

        switch (eventType) {
            case FLASH_EVENT_NEW:
                eventStatus = SXI_FLASH_EVENT_ALERT; 
                break;
            case FLASH_EVENT_PLAYED:
                eventStatus = SXI_FLASH_EVENT_PLAYED; 
                break;
            case FLASH_EVENT_ALL:
                lookForAllEvents = TRUE;
            default:
                break;
        }

        /* check if need total event count for all events*/
        if (lookForAllEvents) {
            DATA_LOCK();
            count = service.eventInfo.eventCount;
            DATA_UNLOCK();
        } else {
            DATA_LOCK();
            /* point to the beginning of the event list */
            pCurFlashEventEntry = service.eventInfo.pEventList;
            while (pCurFlashEventEntry != NULL) {
                if (pCurFlashEventEntry->flashEventData.status == eventStatus) {
                    count++;
                }
                pCurFlashEventEntry = pCurFlashEventEntry->pNext;
            }
            DATA_UNLOCK();
        }
    }
    SERVICE_UNLOCK();

    return count;
}

/*******************************************************************************//**
 *
 * \brief Cleans event list by deleteing eventId and previous entries corresponding to the same game.
 *
 * \param[in] eventId  id of event being removed
 *
 * \return number of events removed
 *
 ********************************************************************************/
int sxm_sf_list_remove_specified_and_older_for_same_game(UINT16 eventId) {
    int count = 0;
    SXMFlashStatus event;
    UINT16 eventidToRemove;
    SPORTS_FLASH_EVENT_ENTRY_STRUCT *pCurFlashEventEntry;

    /* check if reference event is on the list before proceeding */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if (sxm_sf_is_event_on_list(eventId, &event)) {

            DATA_LOCK();

            pCurFlashEventEntry = service.eventInfo.pEventList;
            while (pCurFlashEventEntry != NULL) {

                if ((pCurFlashEventEntry->flashEventData.pid & (~HOME_TEAM_BIT)) == (event.pid & (~HOME_TEAM_BIT))) {

                    /* this event id will be removed */
                    eventidToRemove = pCurFlashEventEntry->flashEventData.eventid;

                    /* advance to next entry */
                    pCurFlashEventEntry = pCurFlashEventEntry->pNext;

                    if (sxm_sf_list_event_remove(eventidToRemove)) {
                        NOTIFY(SF_SPORTS_FLASH_EVENT_REMOVED, SF_DETAIL_NONE, eventidToRemove);
                        count++;
                    }

                    /* chekc if event requested was removed. If yes we are done removing */
                    if (eventidToRemove == eventId) {
                        break;
                    }

                } else {
                    /* advance to next entry */
                    pCurFlashEventEntry = pCurFlashEventEntry->pNext;
                }
            }

            DATA_UNLOCK();
        }
    }
    SERVICE_UNLOCK();

    return count;
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_list_event_add
 *
 * Description :  This function adds event to the list.
 *
 * Parameters  :
 *          1  :  pEventData = event being added
 *
 * Returns     :  TRUE on operation success and FALSE otherwise
 *
 * Note        :   
 ********************************************************************************/
static BOOL sxm_sf_list_event_add(const SXMFlashStatus *pEventData) {
    BOOL rc = FALSE;
    SPORTS_FLASH_EVENT_ENTRY_STRUCT *pNewFlashEventEntry, *pCurFlashEventEntry;

    if (pEventData != NULL) {
        /* allocate new entry */
        pNewFlashEventEntry = (SPORTS_FLASH_EVENT_ENTRY_STRUCT *)sxe_malloc(sizeof(SPORTS_FLASH_EVENT_ENTRY_STRUCT));
        if (pNewFlashEventEntry != NULL) {
            /* extract flash event data from indication */
            if (HLA_AUDIO_IMPL(extract_flash_ind, pEventData, &pNewFlashEventEntry->flashEventData) == SXM_E_OK)
            {
                DATA_LOCK();
                pNewFlashEventEntry->pNext = NULL;

                /* add to list */
                if (service.eventInfo.pEventList == NULL) {
                    service.eventInfo.pEventList = pNewFlashEventEntry;
                    pNewFlashEventEntry->pPrev = NULL;
                } else {
                    pCurFlashEventEntry = service.eventInfo.pEventList;
                    /* advance to last entry */
                    while(pCurFlashEventEntry->pNext != NULL) {
                        pCurFlashEventEntry = pCurFlashEventEntry->pNext;
                    }

                    /* hook up new entry */
                    pCurFlashEventEntry->pNext = pNewFlashEventEntry;
                    pNewFlashEventEntry->pPrev = pCurFlashEventEntry;
                }

                service.eventInfo.eventCount++;
                DATA_UNLOCK();
                rc = TRUE;
            }
        }
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_list_event_remove
 *
 * Description :  This function removes event to the list with specific event id.
 *
 * Parameters  :
 *          1  :  eventId = event being removed
 *
 * Returns     :  TRUE on operation success and FALSE otherwise
 *
 * Note        :  
 ********************************************************************************/
static BOOL sxm_sf_list_event_remove(UINT16 eventId) {
    BOOL rc = FALSE;
    SPORTS_FLASH_EVENT_ENTRY_STRUCT *pCurFlashEventEntry;

    DATA_LOCK();
    pCurFlashEventEntry = service.eventInfo.pEventList;
    while (pCurFlashEventEntry != NULL) {
        if (pCurFlashEventEntry->flashEventData.eventid == eventId) {
            /* is first entry being removed */
            if (pCurFlashEventEntry->pPrev == NULL) {
                service.eventInfo.pEventList = pCurFlashEventEntry->pNext;
                if (pCurFlashEventEntry->pNext != NULL) {
                    pCurFlashEventEntry->pNext->pPrev = NULL;
                }
            } else {
                /* removing from middle/end of the list */
                pCurFlashEventEntry->pPrev->pNext = pCurFlashEventEntry->pNext;
                if (pCurFlashEventEntry->pNext != NULL) {
                    pCurFlashEventEntry->pNext->pPrev = pCurFlashEventEntry->pPrev;
                }
            }

            /* one less entry */
            service.eventInfo.eventCount--;

            /* free entry memory */
            sxe_free(pCurFlashEventEntry);
            rc = TRUE;
            break;
        } else {
            pCurFlashEventEntry = pCurFlashEventEntry->pNext;
        }
    }
    DATA_UNLOCK();

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_list_mark_event_played
 *
 * Description :  This function marks event as played if it is on the list and eventId matches.
 *
 * Parameters  :
 *          1  :  eventId = event being marked as played
 *
 * Returns     :  TRUE on operation success and FALSE otherwise
 *
 * Note        :  
 ********************************************************************************/
static BOOL sxm_sf_list_mark_event_played(UINT16 eventId) {
    BOOL rc = FALSE;
    SPORTS_FLASH_EVENT_ENTRY_STRUCT *pCurFlashEventEntry;

    DATA_LOCK();
    pCurFlashEventEntry = service.eventInfo.pEventList;
    while (pCurFlashEventEntry != NULL) {
        if (pCurFlashEventEntry->flashEventData.eventid == eventId) {
           pCurFlashEventEntry->flashEventData.status = SXI_FLASH_EVENT_PLAYED;
           rc = TRUE;
           break;
        } else {
            pCurFlashEventEntry = pCurFlashEventEntry->pNext;
        }
    }
    DATA_UNLOCK();

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_is_event_on_list
 *
 * Description :  This function check if event is on the list.
 *
 * Parameters  :
 *          1  :  eventId = id of event looking for
 *          2  :  pEvent = if event is found and this pointer is not NULL event data will get copied here.
 *
 * Returns     :  TRUE on operation success and FALSE otherwise
 *
 * Note        :  
 ********************************************************************************/
static BOOL sxm_sf_is_event_on_list(UINT16 eventId, SXMFlashStatus *pEvent) {
    BOOL rc = FALSE;
    SPORTS_FLASH_EVENT_ENTRY_STRUCT *pCurFlashEventEntry;

    DATA_LOCK();
    pCurFlashEventEntry = service.eventInfo.pEventList;
    while (pCurFlashEventEntry != NULL) {
        if (pCurFlashEventEntry->flashEventData.eventid == eventId) {
            if (pEvent != NULL) {
                *pEvent = pCurFlashEventEntry->flashEventData;
            }
            rc = TRUE;
            break;
        } else {
            pCurFlashEventEntry = pCurFlashEventEntry->pNext;
        }
    }
    DATA_UNLOCK();

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_list_delete
 *
 * Description :  This function deletes flash event list.
 *
 * Parameters  :
 *
 * Returns     :  
 *
 * Note        :  
 ********************************************************************************/
static void sxm_sf_list_delete(void) {
    SPORTS_FLASH_EVENT_ENTRY_STRUCT *pCurFlashEventEntry;

    DATA_LOCK();
    while (service.eventInfo.pEventList != NULL) {
        pCurFlashEventEntry = service.eventInfo.pEventList;
        service.eventInfo.pEventList = pCurFlashEventEntry->pNext;
        sxe_free(pCurFlashEventEntry);
    }
    service.eventInfo.eventCount = 0;
    DATA_UNLOCK();
}

/*******************************************************************************//**
 *
 * \brief Supplies current event list
 * 
 * The routine provides current sports flash event list.
 *
 * \param[out] pInfo      destination where events are copied
 * \param[in]  maxCount   maximum number of events which can be copied.
 * \param[out] actCount   actual number of events copied.
 * \param[in]  eventType  type of events trying to extract.
 * 
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service is not started
 * \retval SXM_E_INVAL Invalid parameter
 *
 ********************************************************************************/
int sxm_sf_extract_event_list(SXMFlashStatus *pInfo, uint maxCount, uint *actCount, SF_EVENT_EXTRACT_QUALIFIER eventType) {
    int rc = SXM_E_OK;
    SPORTS_FLASH_EVENT_ENTRY_STRUCT *pCurFlashEventEntry;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if ((pInfo != NULL) && (maxCount != 0) && (actCount != NULL)) {
            DATA_LOCK();
            /* point to the beginning of the event list */
            pCurFlashEventEntry = service.eventInfo.pEventList;

            /* reset how many actually retrieved */
            (*actCount) = 0;

            /* loop through the list copying data */
            while ((pCurFlashEventEntry != NULL) && (*actCount < maxCount)) {

                BOOL copyEvent = FALSE;
                switch (eventType) {
                    case FLASH_EVENT_NEW:
                        if (pCurFlashEventEntry->flashEventData.status == SXI_FLASH_EVENT_ALERT) {
                            copyEvent = TRUE;
                        }
                        break;
                    case FLASH_EVENT_PLAYED:
                        if (pCurFlashEventEntry->flashEventData.status == SXI_FLASH_EVENT_PLAYED) {
                            copyEvent = TRUE;
                        }
                        break;
                    case FLASH_EVENT_ALL:
                    default:
                        copyEvent = TRUE;
                        break;
                }

                if (copyEvent) {
                    /* copy data */
                    memcpy((pInfo + (*actCount)), pCurFlashEventEntry, sizeof(SXMFlashStatus));
                    /* advance entries retrieved count */
                    (*actCount)++;
                }

                /* advance to next entry on internal list */
                pCurFlashEventEntry = pCurFlashEventEntry->pNext;
            }
            DATA_UNLOCK();
        } else {
            rc = SXM_E_INVAL;
        }
    } else {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function begins a SF extraction.
 *
 * \retval      SXM_E_OK - extractions done.
 * \retval      SXM_E_STATE - needed service not running.
 *
 ********************************************************************************/
int sxm_sf_begin(void) {
    int rc = SXM_E_STATE;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        rc = sxm_sxi_global_table_begin();
    }
    SERVICE_UNLOCK();

    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function ends a SF extraction.
 *
 * \retval      SXM_E_OK - extractions done.
 * \retval      SXM_E_STATE - needed service not running.
 *
 ********************************************************************************/
int sxm_sf_end(void) {
    int rc = SXM_E_STATE;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        rc = sxm_sxi_global_table_end();
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Extracts game count for for specified league
 * 
 * The routine provides current game count for league id supplied.
 *
 * \param[in]  leagueId    league identifier
 * \param[out] pGameCount  pointer to the array game count which will be populated
 * 
 * \retval SXM_E_OK     League data copied
 * \retval SXM_E_BUSY   No data copied; service not running ok
 * \retval SXM_E_INVAL  No data copied; bad function parameters
 * \retval SXM_E_NOENT  No data copied; sports league list has not been decoded
 *                      yet over the air
 *
 ********************************************************************************/
int sxm_sf_extract_game_count(INT32 leagueId, uint *pGameCount) {

    int rc = SXM_E_OK;
    SF_GAME_ENTRY_STRUCT *pCurEntry;
    uint league_count;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {

        /* make sure have sports league list available */
        if ((sxm_sxi_global_league_count(&league_count) == SXM_E_OK) && (league_count != 0)) {

            /* validate arguments */
            if (pGameCount != NULL) {

                if ((sxm_sxi_global_league_id_valid(leagueId) == SXM_E_OK)) {
                    SXMLeague league;

                    /* start count of how many entries are actually retrieved */
                    *pGameCount = 0;

                    if ((sxm_sxi_global_league(leagueId, &league) == SXM_E_OK) && (league.sfe)) {

                        DATA_LOCK();

                        /* loop through the list copying data */
                        for (pCurEntry = service.pGames; pCurEntry != NULL; pCurEntry = pCurEntry->pNext) {

                            if ((pCurEntry->sportsLeagueBroadcastId == leagueId) &&
                                (sxm_sf_are_teams_in_list(pCurEntry->sportsTeamBroadcastIds) == TRUE)) {
                                (*pGameCount)++;
                            }
                        }

                        DATA_UNLOCK();
                    }
                } else {
                    rc = SXM_E_INVAL;
                }
            } else {
                rc = SXM_E_FAULT;
            }
        } else {
            rc = SXM_E_NOENT;
        }
    } else {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Populates supplied list with actual league information
 * 
 * It skips leagues not allowed for sports flash.
 *
 * \param[out] pInfo     pointer to the array of LEAGUE_INFO_STRUCT where list
 *                       data will be copied to.
 * \param[in]  maxCount  maximum number of entries which can be copied
 * \param[out] actCount  actual number of entries copied.
 *
 * \retval SXM_E_OK     League data copied
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_INVAL  No data copied bad function parameters
 * \retval SXM_E_NOENT  No data copied sports league list has not been decoded
 *                      yet over the air
 *
 * \note
 * If operation successful SXM_E_OK and actCount populated with number of
 * entries retrieved. Otherwise error code.
 *
 * \note
 * Important! pGame pointer in  LEAGUE_ENTRY_STRUCT will be set to NULL. This
 * is internal pointer which is not being exposed. Game list will be retrieved
 * by a call to sxm_ir_mngr_extract_game_list function.
 *
 ********************************************************************************/
int sxm_sf_extract_league_list(SF_LEAGUE_INFO_STRUCT *pInfo, uint maxCount, uint *actCount) {

    int rc = SXM_E_OK;
    uint checkCount;
    uint league_count;

    /* validate args */
    if ((pInfo != NULL) && (maxCount != 0) && (actCount != NULL)) {

        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK()) {

            /* make sure have sports league list available */
            if ((sxm_sxi_global_league_count(&league_count) == SXM_E_OK) && (league_count != 0)) {

                DATA_LOCK();

                /* copy entry data */
                for (*actCount = checkCount = 0; (checkCount < league_count) && (*actCount < maxCount); checkCount++) {
                    /* skip leagues not enabled for sports flash */
                    if ((sxm_sxi_global_league((int)checkCount, &((pInfo + (*actCount))->league)) == SXM_E_OK) && ((pInfo + (*actCount))->league.sfe) &&
                        (sxm_sf_extract_game_count((int)checkCount, &((pInfo + (*actCount))->activeGameCount)) == SXM_E_OK)) {
                        /* advance to next */
                        (*actCount)++;
                    }
                }

                DATA_UNLOCK();

            } else {
                rc = SXM_E_NOENT;
            }

        } else {
            rc = SXM_E_STATE;
        }
        SERVICE_UNLOCK();

    } else {
        rc = SXM_E_INVAL;
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Populates supplied list with actual game information for specified league
 * 
 * This list applies to sports flash feature.
 *
 * \param[in]  leagueId  league identifier.
 * \param[out] pInfo     pointer to the array of GAME_INFO_STRUCT where list
 *                       data will be copied to
 * \param[in]  maxCount  maximum number of entries which can be copied
 * \param[out] actCount  actual number of entries copied
 *
 * \retval SXM_E_OK     League data copied
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_INVAL  No data copied bad function parameters
 * \retval SXM_E_NOENT  No data copied sports league list has not been decoded
 *                      yet over the air
 *
 * \note
 * If operation successful SXM_E_OK and actCount populated with number of entries
 * retrieved. Otherwise error code is returned.
 *
 * \note
 * Important! pNext pointer in  GAME_ENTRY_STRUCT will be set to NULL. This is
 * internal pointer which is not being exposed.
 *
 ********************************************************************************/
int sxm_sf_extract_game_list(INT32 leagueId, SF_GAME_INFO_STRUCT *pInfo, uint maxCount, uint *actCount) {

    int rc = SXM_E_OK;
    SF_GAME_ENTRY_STRUCT *pCurEntry;
    uint league_count;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {

        /* make sure have sports league list available */
        if ((sxm_sxi_global_league_count(&league_count) == SXM_E_OK) && (league_count != 0)) {

            /* validate arguments */
            if ((pInfo != NULL) && (maxCount != 0) && (actCount != NULL) &&
                (sxm_sxi_global_league_id_valid(leagueId) == SXM_E_OK)) {
                SXMLeague league;

                /* start count of how many entries are actually retrieved */
                *actCount = 0;

                if ((sxm_sxi_global_league(leagueId, &league) == SXM_E_OK) && (league.sfe)) {
                    DATA_LOCK();

                    /* loop through the list copying data */
                    for (pCurEntry = service.pGames; (pCurEntry != NULL) && (*actCount < maxCount); pCurEntry = pCurEntry->pNext) {

                        if ((pCurEntry->sportsLeagueBroadcastId == leagueId) &&
                            (sxm_sf_are_teams_in_list(pCurEntry->sportsTeamBroadcastIds) == TRUE)) {
                            /* get game data */
                            (pInfo + (*actCount))->chanID = pCurEntry->chanID;
                            (pInfo + (*actCount))->sid = pCurEntry->sid;
                            (pInfo + (*actCount))->sportsTeamBroadcastBias = pCurEntry->sportsTeamBroadcastBias;

                            memcpy((pInfo + (*actCount))->sportsTeamBroadcastIds, pCurEntry->sportsTeamBroadcastIds,
                                sizeof(pCurEntry->sportsTeamBroadcastIds));

                            /* advance entries retrieved count */
                            (*actCount)++;
                        }
                    }

                    DATA_UNLOCK();
                }
            } else {
                rc = SXM_E_INVAL;
            }
        } else {
            rc = SXM_E_NOENT;
        }
    } else {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;
}



/*******************************************************************************//**
 *
 * \brief Populates supplied structure with team info
 * 
 * The routine provides team information.
 *
 * \param[in]  sportsTeamBroadcastId  team broadcast id
 * \param[out] pTeamInfo              pointer to team information structure
 *                                    which will get populated
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_INVAL  No data copied; bad function parameters
 * \retval SXM_E_NOENT  No data copied; sports league list has not been decoded
 *                      yet over the air
 *
 ********************************************************************************/
int sxm_sf_extract_team_info(uint sportsTeamBroadcastId, SXMTeam *pTeamInfo) {
    int rc;
    uint league_count;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* make sure have sports league list available */
        if ((sxm_sxi_global_league_count(&league_count) == SXM_E_OK) && (league_count != 0)) {

            if (pTeamInfo != NULL) {
                rc = sxm_sxi_global_team(GET_TEAM_ID_SF(sportsTeamBroadcastId), GET_LEAGUE_ID_SF(sportsTeamBroadcastId), pTeamInfo);
            } else {
                rc = SXM_E_FAULT;
            }

        } else {
            rc = SXM_E_NOENT;
        }

    } else {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;

}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_display_advisory_ind
 *
 * Description :  This function processing of display advisory indication sxi message.
 *
 * Parameters  :
  *          1  :  pData = pointer to message structure
 * Returns     :
 *
 * Note        :  
 ********************************************************************************/
void sxm_sf_process_display_advisory_ind(const SXMDisplay * ind) {

    switch(service.state) {
        case SF_SERVICE_NOT_CONFIGURED:
        case SF_IN_IDLE_MODE:
            break;
        case SF_PLAY_FLASH_EVENT_OP_IN_PROGRESS:
            if ((ind->code == IC_CHAN_UNAVAIL) || (ind->code == IC_CHAN_UNSUB)) {
                /* While requesting for a flash event playback from another flash event playback,
                   the display advisory is to be related to the previous playback */
                if (service.prevState == SF_PLAY_MODE) {
                    service.prevState = SF_SUSPENDED_CH_UNAVAILABLE_MODE;
                    NOTIFY(SF_MODE_SUSPENDED_CH_UNAVAILABLE);
                    sxm_sf_stop_sf_duration_timer();
                }
            }
            break;
        case SF_PLAY_MODE:
            if (ind->code == IC_CHAN_UNAVAIL || ind->code == IC_CHAN_UNSUB) {
                CHANGE_SERVICE_STATE(SF_SUSPENDED_CH_UNAVAILABLE_MODE);
                NOTIFY(SF_MODE_SUSPENDED_CH_UNAVAILABLE);
                sxm_sf_stop_sf_duration_timer();
            }
            break;
        default:
            break;
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_ota_league_tables_update
 *
 * Description :  This function handles the processing of ota sports league tables update.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  
 ********************************************************************************/
static void sxm_sf_process_ota_league_tables_update(void) {

    NOTIFY(SF_SPORTS_LEAGUE_TABLES_OTA_UPDATE);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_ota_team_tables_update
 *
 * Description :  This function handles the processing of ota sports team tables update.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :  
 ********************************************************************************/
static void sxm_sf_process_ota_team_tables_update(void) {

    NOTIFY(SF_SPORTS_TEAM_TABLES_OTA_UPDATE);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_application_callback_enable
 *
 * Description :  This function starts playback duration timer.
 *
 * Parameters  :
 *
 * Returns     :
 *             :
 * Note        :
 ********************************************************************************/
static void sxm_sf_start_sf_duration_timer(void) {
    sxm_timers_start_timer(service.playbackTimerHandle);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_stop_sf_duration_timer
 *
 * Description :  This function stops playback duration timer.
 *
 * Parameters  :
 *
 * Returns     :
 *             :
 * Note        :
 ********************************************************************************/
static void sxm_sf_stop_sf_duration_timer(void) {
    sxm_timers_stop_timer(service.playbackTimerHandle);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_delete_sf_duration_timer
 *
 * Description :  This function deletes playback duration timer.
 *
 * Parameters  :
 *
 * Returns     :
 *             :
 * Note        :
 ********************************************************************************/
static void sxm_sf_delete_sf_duration_timer(void) {
    sxm_timers_delete_timer(service.playbackTimerHandle);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_application_callback_enable
 *
 * Description :  This function handles expiry of playback duration timer.
 *
 * Parameters  :
 *
 * Returns     :
 *             :
 * Note        :
 ********************************************************************************/
static void sxm_sf_duration_timer_expired(void *pArg) {
    UNUSED_VAR(pArg);

    /* Remain on the flash event channel on user behalf */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        SF_SEND(SF_REMAIN_ON_FLASH_EVENT_CHANNEL);
        sxm_timers_stop_timer(service.playbackTimerHandle);
    }
    SERVICE_UNLOCK();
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
void sxm_sf_application_callback_enable(BOOL enable) {

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        service.appCallbackEnabled = enable;
    }
    SERVICE_UNLOCK();
}

/*******************************************************************************
 *
 * Function    :  smx_sf_notify_sports_league_tables_update_ota
 *
 * Description :  This function is used to notify SF service that sports league tables updates
 *                were received over the air.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void smx_sf_notify_sports_league_tables_update_ota(void) {

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        SF_SEND(SF_LEAGUE_TABLES_OTA_UPDATE);
    }
    SERVICE_UNLOCK();
}

/*******************************************************************************
 *
 * Function    :  smx_sf_notify_sports_team_tables_update_ota
 *
 * Description :  This function is used to notify SF service that sports team tables updates
 *                were received over the air.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void smx_sf_notify_sports_team_tables_update_ota(void) {

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        SF_SEND(SF_TEAM_TABLES_OTA_UPDATE);
    }
    SERVICE_UNLOCK();
}

/*******************************************************************************//**
 *
 * \brief Extracts current sf playback metadata information
 *
 * \param[out] pMetaInfo  pointer to metadata information structure which will
 *                        get populated
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_FAULT  NULL argument provided
 * \retval SXM_E_NOENT  No entry
 *
 ********************************************************************************/
int sxm_sf_extract_cur_playback_meta_info(SF_CUR_PLAYBACK_META_INFO_STRUCT *pMetaInfo) {

    int rc = SXM_E_OK;
    VALID_BIT_POSITION_STRUCT validBitInfo;

    /* make sure valid pointer */
    if (pMetaInfo != NULL) {

        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() && IS_SF_MODE_CURRENTLY_ON()) {

            ushort sid;
            uint pid;

            DATA_LOCK();
            sid = service.sid;
            pid = service.pid;
            DATA_UNLOCK();

            rc = HLA_AUDIO_IMPL(extract_sf_cur_play_info, sid, pid, pMetaInfo);
            if (rc == SXM_E_OK) {

                validBitInfo.pixBit = SF_PIX;
                validBitInfo.logoBit = SF_LOGO;
                validBitInfo.backgroundBit = SF_BACKGROUND;
                validBitInfo.programBit = SF_PROGRAM;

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
 * \brief Extracts current sf playback progress information
 * 
 * The routine provides playback progress information for currently playing
 * SF track.
 *
 * \param[out] pProgInfo  pointer to progress information structure which will
 *                        get populated
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_FAULT  NULL argument provided
 * \retval SXM_E_NOENT  No Entry
 *
 ********************************************************************************/
int sxm_sf_extract_cur_playback_progress_info(SF_CUR_PLAYBACK_PROGRESS_INFO_STRUCT * pProgInfo) {

    int rc;

    /* make sure valid pointer */
    if (pProgInfo != NULL) {

        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() && IS_SF_MODE_CURRENTLY_ON()) {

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
 * Function    :  sxm_sp_req_app_callback
 *
 * Description :  This function informs application that some SF change took place.
 *
 * Parameters  :
 *          1  :  changeType = type of operation change in Sports Flash service
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_req_app_callback(uint status) {

    /* if callbacks enabled pass on to callback service */
    if (service.appCallbackEnabled) {
        sxm_callback_req(service.appCallback, SXM_AUDIO_CALLBACK_SPORTS_FLASH, status);
    }
}

/*******************************************************************************//**
 *
 * \brief Provides count of sports league
 * 
 * The routine provides global sports league count.
 *
 * \param[out] pCount  pointer to where count will be populated
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_FAULT  NULL argument provided
 *
 ********************************************************************************/
int sxm_sf_extract_sports_league_count(uint *pCount) {

    int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
         if (pCount != NULL) {
             *pCount = 0;
              sxm_sxi_global_league_count(pCount);
         } else {
            rc = SXM_E_FAULT;
         }
    } else {
        rc = SXM_E_STATE;
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Provides count of sports teams
 * 
 * The routine provides sports team count for specific league. The league must
 * support sports flash otherwise the count is 0.
 *
 * \param[out] pCount    pointer to where count will be populated
 * \param[in]  leagueId  league for which team count is populated
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_FAULT  NULL pointer argument provided
 * \retval SXM_E_INVAL  Invalid argument provided
 *
 ********************************************************************************/
int sxm_sf_extract_sports_team_count(uint *pCount, int leagueId) {

    int rc = SXM_E_OK;
    SXMTeam team;
    SXMLeague league;
    int i;
    int globalTeamCount;

    SERVICE_LOCK_SHARED();

    if (!IS_SERVICE_RUNNING_OK()) {
        rc = SXM_E_STATE;
    }
    /* validate parameters */
    else if (pCount == NULL) {
        rc = SXM_E_FAULT;
    }
    else if (leagueId > MAX_LEAGUE_ID) {
        rc = SXM_E_INVAL;
    }
    else {
        /* start count of how many entries are actually retrieved */
        *pCount = 0;

        /* get league and make sure it supports sports flash */
        if ((sxm_sxi_global_league(leagueId, &league) == SXM_E_OK) && (league.sfe)) {

            /* get team count */
            if (sxm_sxi_global_team_count(&globalTeamCount) == SXM_E_OK) {

                /* figure out league team count by going through all the teams and checking if it belongs to league */
                for (i = 0; i < globalTeamCount; i++) {
                    /* get team info */
                    if (sxm_sxi_global_team_ix(i, &team) == SXM_E_OK) {
                        /* check if team belongs to league requested */
                        if (sxm_is_team_in_league_and_tier_good_for_sf(&team, &league)) {
                            /* advance team count */
                            (*pCount)++;
                        }
                    }
                }
            }
        }
    }

    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Populates list of leagues which are enabled for sports flash
 * 
 * The routine provides sports league information for leagues supported by
 * sports flash.
 *
 * \param[out] pLeagueInfo  pointer to the array of SXMLeague structures which
 *                          will get populated
 * \param[in]  maxCount     maximum number of entries which can be copied
 * \param[out] actCount     actual number of entries copied.
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_FAULT  NULL pointer parameter
 * \retval SXM_E_INVAL  Invalid argument
 *
 ********************************************************************************/
int sxm_sf_extract_sports_league_info(SXMLeague *pLeagueInfo, uint maxCount, uint *actCount) {

    int rc = SXM_E_OK;
    SXMLeague league;
    uint i;

    SERVICE_LOCK_SHARED();

    if (!IS_SERVICE_RUNNING_OK()) {
        rc = SXM_E_STATE;
    }
    /* validate parameters */
    else if ((pLeagueInfo == NULL) || (actCount == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if (maxCount == 0) {
        rc = SXM_E_INVAL;
    }
    else {
        /* start count of how many entries are actually retrieved */
        *actCount = 0;

        /* populate league info going trough the league list */
        for (i = 0; i < maxCount; i++) {
            /* get league info */
            if (sxm_sxi_global_league_ix((int)i, &league) == SXM_E_OK) {
                /* check if can use for sports flash */
                if (league.sfe) {
                    /* populate league info */
                    memcpy(&pLeagueInfo[*actCount], &league, sizeof(SXMLeague));

                    /* advance league count */
                    (*actCount)++;
                }
            }
            else {
                break;
            }
        }
    }

    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Populates supplied pointer with list of teams in a league
 * 
 * The routine provides sports team information for teams supported by sports flash.
 *
 * \param[out] pTeamInfo  pointer to the array of SXMTeam structures which will
 *                        get populated
 * \param[in]  leagueId   league that teams requested live in
 * \param[in]  maxCount   maximum number of entries which can be copied
 * \param[out] actCount   actual number of entries copied.
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_FAULT  NULL pointer argument provided
 * \retval SXM_E_FAULT  Invalid argument provided
 *
 ********************************************************************************/
int sxm_sf_extract_sports_team_info(SXMTeam *pTeamInfo, int leagueId, uint maxCount, uint *actCount) {

    int rc = SXM_E_OK;
    int globalTeamCount;
    SXMTeam team;
    SXMLeague league;
    int i;

    SERVICE_LOCK_SHARED();
    if (!IS_SERVICE_RUNNING_OK()) {
        rc = SXM_E_STATE;
    }
    /* validate parameters */
    else if ((pTeamInfo == NULL) || (actCount == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if ((maxCount == 0) || (leagueId > MAX_LEAGUE_ID)) {
        rc = SXM_E_INVAL;
    }
    else {
        /* start count of how many entries are actually retrieved */
        *actCount = 0;

        /* get league and make sure it supports sports flash */
        if ((sxm_sxi_global_league(leagueId, &league) == SXM_E_OK) && (league.sfe)) {

            /* get team count */
            if (sxm_sxi_global_team_count(&globalTeamCount) == SXM_E_OK) {

                /* populate team info going trough the team list with teams belonging to the league */
                for (i = 0; (i < globalTeamCount) && (*actCount < maxCount); i++) {

                    /* get team info */
                    if (sxm_sxi_global_team_ix(i, &team) == SXM_E_OK) {
                        /* check if team belongs to league requested */
                        if (sxm_is_team_in_league_and_tier_good_for_sf(&team, &league)) {

                            /* populate team info */
                            memcpy(&pTeamInfo[*actCount], &team, sizeof(SXMTeam));

                            /* advance team count */
                            (*actCount)++;
                        }
                    }
                    else {
                        break;
                    }
                }
            }
        }
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_free_games_list
 *
 * Description :  This function frees sports games list memory.
 *
 * Parameters  :
 *          1  :  pGames = pointer to start of games array.
 *
 * Returns     :
 *             :
 * Note        :
 ********************************************************************************/
static void sxm_sf_free_games_list(SF_GAME_ENTRY_STRUCT *pGames) {
    SF_GAME_ENTRY_STRUCT *pNext = pGames;

    while (pNext != NULL) {
        pNext = pGames->pNext;
        sxe_free(pGames);
        pGames = pNext;
    }
}

/*******************************************************************************
*
* Function    :  sxm_sf_send_message
*
* Description :  Sends a service-specific message
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  Returns TRUE if successful and FALSE otherwise
********************************************************************************/
static BOOL sxm_sf_send_message(SF_MSG_TYPE msgType, const void *msgData, uint msgSize)
{
    return sxm_hla_audio_send_any_message(HLA_SF_SPECIFIC, msgType, msgData, msgSize, FALSE);
}

#endif /* !SXM_USE_GEN8 */

