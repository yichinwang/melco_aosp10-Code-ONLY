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


#if (SXM_USE_GEN8)

#define SF_DEBUG_ON                 (0)

#include "sxm_sxi8.h"
#include "sxm_sf8_defs.h"
#include "sxm_sf8_incl.h"
#include <util/sxm_callback_incl.h>
#include "sxm_audio8.h"
#include <util/sxm_retrofit.h>
#include <util/sxm_noname_internal.h>                                       
#include <util/sxm_common_internal.h>
#include <util/sxm_audio_util_internal.h>
#include <sxm_audio8_mode_tracker_defs.h>
#include <audio8/sxm_hla_audio8_incl.h>
#include <util/sxm_timers_incl.h>
#include <sxi8/sxm_sxi8_internal.h>
#include "sxm_gmd.h"
#include "sxm_wbmd.h"
#include <wbmd/sxm_wbmd_seg_internal.h>
#include <wbmd/sxm_wbmd_pg_internal.h>
#include <channelscan8/sxm_cs8_incl.h>


#define SF_PLAYBACK_TIMER_INTERVAL      (5 * 60)
#define HOME_TEAM_BIT                   (1<<31)
#define PID_TOGGLE_BIT_MASK             (0x80000000u)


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
    SF_CHAN_UNAVAILABLE
} SF_MSG_TYPE;

/* SF service state operational state */
typedef enum {
    SF_SERVICE_NOT_CONFIGURED,                  /**< not configured and inactive */
    SF_IN_IDLE_MODE,                            /**< inactive */
    SF_PLAY_FLASH_EVENT_OP_IN_PROGRESS,         /**< starting flash event playback, transitional state */
    SF_STOP_FLASH_EVENT_OP_IN_PROGRESS,         /**< stopping flash event playback, transitional state */
    SF_ABORT_FLASH_EVENT_OP_IN_PROGRESS,        /**< aborting flash event playback, transitional state */
    SF_PLAY_MODE,                               /**< service active, in playing a flash event */
    SF_PAUSE_MODE,                              /**< service active, in paused a flash event */
    /* navigation transitional states */
    SF_PLAYBACK_TIMER_EXPIRED_CHANNEL_TUNE_IN_PROGRESS,
    SF_LIVE_OP_IN_PROGRESS,
    SF_PLAY_OP_IN_PROGRESS,
    SF_PAUSE_OP_IN_PROGRESS,
    SF_NEXT_OP_IN_PROGRESS,
    SF_PREV_OP_IN_PROGRESS,
    SF_JUMP_TO_START_OP_IN_PROGRESS,
    SF_JUMP_TO_TIME_OFFSET_OP_IN_PROGRESS,
    SF_JUMP_NEXT_RESUME_OP_IN_PROGRESS,
    SF_JUMP_PREV_RESUME_OP_IN_PROGRESS,
    SF_JUMP_TO_START_RESUME_OP_IN_PROGRESS,
    SF_JUMP_TO_TIME_OFFSET_RESUME_OP_IN_PROGRESS,

    /* active sports flash channel became un-available */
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

/* entry for active game list */
typedef struct gameEntryStructSf {
    UINT32 pid;
    SXM_WBMD_PROGRAM gameInfo;
    struct gameEntryStructSf *pNext;
} SF_GAME_ENTRY_STRUCT;

typedef struct {
    UINT16 teamsCount;
    UINT32 *pTeams;
} SPORTS_FLASH_TEAMS_INFO_STRUCT;

/* Sports Flash service structure */
typedef struct {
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

    /* protection from multiple tread simultaneous access */
    SXMMutex_t dataMutex;

    /* Now playing dispatch data */
    SXMModuleNowPlayingDispatch lastNowPlayingDispatch;

    /* controls if application callbacks are turned on */
    BOOL appCallbackEnabled;

    /* notification callback registered by application */
    void(*appCallback)(int, int);

} SF_SERVICE_STRUCT;

typedef struct sfConfigureInfoStruct {
    UINT16 sidList[MAX_SPORTS_FLASH_CH_MONITOR_CNT];
} SF_CONFIG_INFO_STRUCT;

/* private data */

/* sf service attributes */
static SF_SERVICE_STRUCT service;

/* mechanism for stale now playing dispatch messages */
static UINT8 nowPlayingDispatchCount = 0;

/* wbmd event table */
static SXM_WBMD_ALL_EVT wbmdEventTable;

/* check if sf has been configured */
#define IS_SF_CONFIGURED() ((service.state != SF_SERVICE_NOT_CONFIGURED))

/* check if sf is playing a flash event */
#define IS_SF_IN_PLAYING_STATE() (service.state == SF_PLAY_MODE || service.state == SF_PAUSE_MODE)

/* check if sf is active */
#define IS_SF_MODE_CURRENTLY_ON() ((service.state != SF_SERVICE_NOT_CONFIGURED) && \
                                   (service.state != SF_IN_IDLE_MODE) && \
                                  !((service.state == SF_PLAY_OP_IN_PROGRESS) && (service.prevState == SF_IN_IDLE_MODE)))

/* check if sf is currently handling request */
#define IS_SF_CUR_PROCESSING_REQ_STATE() \
    ((service.state == SF_PLAY_FLASH_EVENT_OP_IN_PROGRESS) || \
    (service.state == SF_STOP_FLASH_EVENT_OP_IN_PROGRESS) || \
    (service.state == SF_ABORT_FLASH_EVENT_OP_IN_PROGRESS) || \
    (service.state == SF_LIVE_OP_IN_PROGRESS) || \
    (service.state == SF_PLAY_OP_IN_PROGRESS) || \
    (service.state == SF_PAUSE_OP_IN_PROGRESS) || \
    (service.state == SF_NEXT_OP_IN_PROGRESS) || \
    (service.state == SF_PREV_OP_IN_PROGRESS) || \
    (service.state == SF_JUMP_TO_START_OP_IN_PROGRESS) || \
    (service.state == SF_JUMP_TO_TIME_OFFSET_OP_IN_PROGRESS) || \
    (service.state == SF_JUMP_NEXT_RESUME_OP_IN_PROGRESS) || \
    (service.state == SF_JUMP_PREV_RESUME_OP_IN_PROGRESS) || \
    (service.state == SF_JUMP_TO_START_RESUME_OP_IN_PROGRESS) || \
    (service.state == SF_JUMP_TO_TIME_OFFSET_RESUME_OP_IN_PROGRESS))


#define CHANGE_SERVICE_STATE(newState) {service.prevState = service.state; \
                                        service.state = newState; \
                                        nowPlayingDispatchCount = 0; \
                                        if (service.state == SF_IN_IDLE_MODE) { \
                                            memset(&service.lastNowPlayingDispatch, 0, sizeof(service.lastNowPlayingDispatch)); \
                                            sxm_sf_stop_sf_duration_timer(); \
                                        } \
                                        debug_show_new_sf_state();}




#define SF_SEND(_t, _d, _s) sxm_sf_send_message(_t, (const void *)_d, _s)
#define SF_SEND_RET(_t, _d, _s) (SF_SEND(_t, _d, _s) ? SF_REQ_SUCCESS : SF_REQ_FAIL_PROBLEM_QUEUEING_REQUEST)  
static BOOL sxm_sf_send_message(SF_MSG_TYPE msgType, const void *msgData, uint msgSize);

/* private functions */
static void sxm_sf_free_games_list(void);
static void sxm_sf_add_game_to_list(SXM_WBMD_PROGRAM *pWbmdProgramEntry, UINT32 pid);
static BOOL sxm_sf_is_game_entry_on_the_list(UINT16 sid, UINT32 *pid);
static BOOL sxm_sf_are_teams_in_confugured_team_list(UINT16 team1, UINT16 team2, UINT8 league);
static BOOL sxm_sf_remove_game_from_list(UINT16 sid);

/* sxi indications needed by sports flash implementation */
static void sxm_sf_process_ota_league_tables_update(void);
static void sxm_sf_process_ota_team_tables_update(void);
static void sxm_sf_process_channel_unavailabe(UINT16 sid);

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
static void sxm_sf_process_sports_flash_term_req_generic_int(SF_CALLBACK_DETAIL failDetail, SF_OP_STATE newState, int cmd);
static void sxm_sf_process_sports_flash_op_req_generic_int(SF_CALLBACK_DETAIL failDetail, SF_CALLBACK_DETAIL successDetail, SF_OP_STATE newState, int cmd, INT16 timeOffset);
static void sxm_sf_process_sports_flash_op_req_generic_resume_int(SF_CALLBACK_DETAIL failDetail, SF_CALLBACK_DETAIL successDetail, SF_OP_STATE newState, int cmd, INT16 timeOffset);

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
static void sxm_sf_event_list_delete(void);
static void sxm_sf_team_list_delete(void);

/* timer functions */
static void sxm_sf_start_sf_duration_timer(void);
void sxm_sf_stop_sf_duration_timer(void);
static void sxm_sf_delete_sf_duration_timer(void);
static void sxm_sf_duration_timer_expired(void*);

/* application callback handling */
static void sxm_sf_req_app_callback(uint status);

static void sxm_sf_handle_operation_in_progress(UINT8 dispatchState, SF_OP_STATE serviceState, int playingState, SF_OP_STATE newSucessState, SF_OP_STATE newFailState, SF_CALLBACK_DETAIL successDetail, SF_CALLBACK_DETAIL failDetail);
static void sxm_sf_handle_now_playing_debounce(SF_OP_STATE newState, SF_CALLBACK_DETAIL failDetail);
static void debug_show_new_sf_state(void);

/* Private macros */
#define DATA_LOCK() sxm_mutex_lock(&service.dataMutex)
#define DATA_UNLOCK() sxm_mutex_unlock(&service.dataMutex)

#define NOTIFY(_t, _d, _v) sxm_sf_req_app_callback(SET_SF_CALLBACK_STATUS_VALUE(_t, _d, _v))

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
                memset(&service.lastNowPlayingDispatch, 0, sizeof(service.lastNowPlayingDispatch));
                memset(&wbmdEventTable, 0, sizeof(wbmdEventTable));
                rc = SXM_E_OK;
                break;
            }
            sxm_mutex_destroy(&service.dataMutex);
        }
    } while (FALSE);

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

    /* free up active games list */
    sxm_sf_free_games_list();

    /* delete sports flash event list */
    sxm_sf_event_list_delete();

    /* delete teams list */
    sxm_sf_team_list_delete();

    /* stop timer which may be running */
    sxm_sf_stop_sf_duration_timer();

    /* delete duration timer */
    sxm_sf_delete_sf_duration_timer();

    /* free up mutex */
    sxm_mutex_destroy(&service.dataMutex);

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
            ((sidList != NULL) && (sidCount <= MAX_SPORTS_FLASH_CH_MONITOR_CNT))) {

            /* zero out list before populating */
            memset(&configInfo, 0, sizeof(configInfo));

            for (i = 0; i < sidCount; i++) {
                configInfo.sidList[i] = sidList[i];
            }

            /* issue request to do sports flash configuration */
            if (!SF_SEND(SF_SERVICE_CONFIG, &configInfo, sizeof(configInfo))) {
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
int sxm_sf_teams_configure(UINT16 teamsCount, const UINT32 *pTeamsList) {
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
* Function    :  sxm_sf_are_teams_in_confugured_team_list
*
* Description :  Checks if playing teams are included in provided teams list.
*
* Parameters  :
*          1  :  team1 = team 1
*          2  :  team2 = team 2
*          3  :  league = league for team1 and team2
*
* Returns     :  TRUE on success and FALSE otherwise
*
* Note        :
********************************************************************************/
static BOOL sxm_sf_are_teams_in_confugured_team_list(UINT16 team1, UINT16 team2, UINT8 league) {
    int i;
    BOOL result = FALSE;
    UINT16 configTeam;
    UINT8 configLeague;

    if (service.teamInfo.pTeams != NULL) {
        for (i = 0; i < service.teamInfo.teamsCount; i++) {

            configTeam = GET_TEAM_ID_SF(service.teamInfo.pTeams[i]);
            configLeague = GET_LEAGUE_ID_SF(service.teamInfo.pTeams[i]);

            if ((league == configLeague) &&
                ((team1 == configTeam) || (team2 == configTeam))) {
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
    SXMFlashStatus sfEvent;
    UINT8 attrib;

    if (!sxm_sf_is_event_on_list(flashEventId, &sfEvent)) {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_FLASH_EVENT_INVALID_FLASH_EVENT_ID, 0);
        return;
    }

    /* if sid is locke or mature and overrides are not set do not allow sf playback to start */
    if (sxm_wbmd_ch_extract_channel_attributes(sfEvent.sid, &attrib) == SXM_E_OK) {
        /* just look at locked/mature bits and ignore others */
        attrib &= (SXI_CHAN_ATTRIBUTE_LOCKED | SXI_CHAN_ATTRIBUTE_MATURE);
        if (sxm_audio_check_overrides(attrib) != 0) {
            NOTIFY(SF_OPERATION_REQ_FAIL, SF_FLASH_EVENT_FOR_LOCKED_OR_MATURE_CHANNEL, 0);
            return;
        }
    } else {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_FLASH_EVENT_FOR_LOCKED_OR_MATURE_CHANNEL, 0);
        return;
    }
         
    if (IS_SF_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_BUSY_PROCESSING_PREV_REQ, 0);
        return;
    }


    /* start sf playback */
    switch (sxm_sxi8_audio_select_dispatch(SXI8_BEGIN_SPORT_FLASH_PLAYBACK, 0, 0, 0, flashEventId, 0, 0, 0, 0)) {
        case SXM_E_OK:
            /* request ok update state */
            service.flashEventId = flashEventId;
            CHANGE_SERVICE_STATE(SF_PLAY_FLASH_EVENT_OP_IN_PROGRESS);
            break;
        case SXM_E_TIMEOUT:
            /* problem performing selection (assume sxi msg did not make it) */
            NOTIFY(SF_OPERATION_REQ_FAIL, SF_FAIL_SXI_TIMEOUT, 0);
            break;
        case SXM_E_ERROR:
        default:
            NOTIFY(SF_OPERATION_REQ_FAIL, SF_FLASH_EVENT_PLAYBACK_START_FAIL, 0);
            break;
    }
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
    sxm_sf_process_sports_flash_term_req_generic_int(SF_FLASH_EVENT_REMAIN_ON_CHANNEL_FAIL, SF_STOP_FLASH_EVENT_OP_IN_PROGRESS, SXI8_DISCONTINUE_SPORT_FLASH_PLAYBACK);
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
    sxm_sf_process_sports_flash_term_req_generic_int(SF_FLASH_EVENT_PLAYBACK_ABORT_FAIL,
                                                     SF_ABORT_FLASH_EVENT_OP_IN_PROGRESS,
                                                     SXI8_DISCONTINUE_CUR_AUDIO_SEVICE);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_sports_flash_term_req_generic_int
 *
 * Description :  This generic sports flash mode termination function.
 *
 * Parameters  :
 *          1  :  failDetail = notification detail value for fail case
 *          2  :  newState = new state if command makes it across
 *          3  :  cmd = sxi command to perform operation
 * Returns     :
 *
 ********************************************************************************/
static void sxm_sf_process_sports_flash_term_req_generic_int(SF_CALLBACK_DETAIL failDetail, SF_OP_STATE newState, int cmd) {

    if (IS_SF_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_BUSY_PROCESSING_PREV_REQ, 0);
        return;
    }

    if (!IS_SF_IN_PLAYING_STATE()) {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE, 0);
        return;
    }

    /* stop sf playback but remain on same channel */
    switch (sxm_sxi8_audio_select_dispatch((UINT8)cmd, 0, 0, 0, 0, 0, 0, 0, 0)) {
        case SXM_E_OK:
            /* request ok update state */
            CHANGE_SERVICE_STATE(newState);
            break;
        case SXM_E_TIMEOUT:
            /* problem performing selection (assume sxi msg did not make it) */
            NOTIFY(SF_OPERATION_REQ_FAIL, SF_FAIL_SXI_TIMEOUT, 0);
            break;
        case SXM_E_ERROR:
        default:
            NOTIFY(SF_OPERATION_REQ_FAIL, failDetail, 0);
            break;
    }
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

    /* discontinue sports flash playback and go to the live point and resume */
    switch (sxm_sxi8_audio_select_dispatch(SXI8_DISCONTINUE_SPORT_FLASH_PLAYBACK, 0, 0, 0, 0, 0, 0, 0, 0)) {
        case SXM_E_OK:
            sxm_sf_process_sports_flash_op_req_generic_resume_int(SF_LIVE_FAIL,
                                                                  SF_LIVE_SUCCESS,
                                                                  SF_LIVE_OP_IN_PROGRESS,
                                                                  SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET,
                                                                  SXI8_PLAYBACK_CONTROL_TIME_OFFSET_MAX);
            break;
        case SXM_E_TIMEOUT:
            /* problem performing selection (assume sxi msg did not make it) */
            NOTIFY(SF_OPERATION_REQ_FAIL, SF_FAIL_SXI_TIMEOUT, 0);
            break;
        case SXM_E_ERROR:
        default:
            NOTIFY(SF_OPERATION_REQ_FAIL, SF_LIVE_FAIL, 0);
            break;
    }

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
    sxm_sf_process_sports_flash_op_req_generic_int(SF_PLAY_FAIL, SF_PLAY_SUCCESS, SF_PLAY_OP_IN_PROGRESS,
                                                   SXI8_PLAYBACK_CONTROL_PLAY,
                                                   0);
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
    sxm_sf_process_sports_flash_op_req_generic_int(SF_PAUSE_FAIL, SF_PAUSE_SUCCESS,
                                                   SF_PAUSE_OP_IN_PROGRESS,
                                                   SXI8_PLAYBACK_CONTROL_PAUSE,
                                                   0);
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
    sxm_sf_process_sports_flash_op_req_generic_int(SF_NEXT_FAIL, SF_NEXT_SUCCESS,
                                                   SF_NEXT_OP_IN_PROGRESS,
                                                   SXI8_PLAYBACK_CONTROL_JUMP_TO_NEXT_TRACK,
                                                   0);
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
    sxm_sf_process_sports_flash_op_req_generic_int(SF_PREV_FAIL, SF_PREV_SUCCESS,
                                                   SF_PREV_OP_IN_PROGRESS,
                                                   SXI8_PLAYBACK_CONTROL_JUMP_TO_PREV_TRACK,
                                                   0);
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
    sxm_sf_process_sports_flash_op_req_generic_int(SF_JUMP_TO_START_FAIL, SF_JUMP_TO_START_SUCCESS,
                                                   SF_JUMP_TO_START_OP_IN_PROGRESS,
                                                   SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET,
                                                   SXI8_PLAYBACK_CONTROL_TIME_OFFSET_MIN);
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
    sxm_sf_process_sports_flash_op_req_generic_int(SF_JUMP_TO_TIME_OFFSET_FAIL, SF_JUMP_TO_TIME_OFFSET_SUCCESS,
                                                   SF_JUMP_TO_TIME_OFFSET_OP_IN_PROGRESS,
                                                   SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET,
                                                   timeOffset);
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
    sxm_sf_process_sports_flash_op_req_generic_resume_int(SF_JUMP_NEXT_RESUME_FAIL,
                                                          SF_JUMP_NEXT_RESUME_SUCCESS,
                                                          SF_JUMP_NEXT_RESUME_OP_IN_PROGRESS,
                                                          SXI8_PLAYBACK_CONTROL_JUMP_TO_NEXT_TRACK,
                                                          0);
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
    sxm_sf_process_sports_flash_op_req_generic_resume_int(SF_JUMP_PREV_RESUME_FAIL,
                                                          SF_JUMP_PREV_RESUME_SUCCESS,
                                                          SF_JUMP_PREV_RESUME_OP_IN_PROGRESS,
                                                          SXI8_PLAYBACK_CONTROL_JUMP_TO_PREV_TRACK,
                                                          0);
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
    sxm_sf_process_sports_flash_op_req_generic_resume_int(SF_JUMP_TO_START_RESUME_FAIL,
                                                          SF_JUMP_TO_START_RESUME_SUCCESS,
                                                          SF_JUMP_TO_START_RESUME_OP_IN_PROGRESS,
                                                          SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET,
                                                          SXI8_PLAYBACK_CONTROL_TIME_OFFSET_MIN);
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
    sxm_sf_process_sports_flash_op_req_generic_resume_int(SF_JUMP_TO_TIME_OFFSET_RESUME_FAIL,
                                                          SF_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS,
                                                          SF_JUMP_TO_TIME_OFFSET_RESUME_OP_IN_PROGRESS,
                                                          SXI8_PLAYBACK_CONTROL_JUMP_TO_TIME_OFFSET,
                                                          timeOffset);
}

/*******************************************************************************
 *
 * Function    :  sxm_sf_process_sports_flash_op_req_generic_int
 *
 * Description :  This generic sports flash operation function.
 *
 * Parameters  :
 *          1  :  failDetail = notification detail value for fail case
 *          2  :  successDetail = notification detail value for success case
 *          3  :  newState = new operational state
 *          4  :  controlCmd = sxi command to perform operation
 *          5  :  timeOffset = time offset for applicable commands
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_process_sports_flash_op_req_generic_int(SF_CALLBACK_DETAIL failDetail, SF_CALLBACK_DETAIL successDetail, SF_OP_STATE newState, int cmd, INT16 timeOffset) {
    SXMModulePlaybackControlErrorResponse errorResponse;

    if (IS_SF_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_BUSY_PROCESSING_PREV_REQ, 0);
        return;
    }

    if (!IS_SF_IN_PLAYING_STATE()) {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE, 0);
        return;
    }

    /* send playback control command */
    switch (sxm_sxi8_playback_control_dispatch((UINT8)cmd, timeOffset)) {
        case SXM_E_OK:
            /* request ok update state */
            CHANGE_SERVICE_STATE(newState);
            break;
        case SXM_E_TIMEOUT:
            /* problem performing selection (assume sxi msg did not make it) */
            NOTIFY(SF_OPERATION_REQ_FAIL, SF_FAIL_SXI_TIMEOUT, 0);
            break;
        case SXM_E_ERROR:
            /* some errors get ignored to make behavior identical to legacy gen 7.5 chipset */
            if (sxm_sxi8_playback_control_error_response_extract(&errorResponse) == SXM_E_OK) {
                switch (errorResponse.errorCode) {
                    case AUDIO_PLAYBACK_IS_PAUSE:
                    case AUDIO_PLAYBACK_IN_PROGRESS:
                    case AUDIO_ALREADY_PLAYED_FROM_START:
                    case AUDIO_ALREADY_PLAYED_FROM_LIVE:
                    case JUMP_TO_TIME_OFFSET_0_IGNORED:
                        NOTIFY(SF_OPERATION_REQ_SUCCESS, successDetail, 0);
                        break;
                    default:
                        NOTIFY(SF_OPERATION_REQ_FAIL, failDetail, 0);
                        break;
                }
            } else {
                NOTIFY(SF_OPERATION_REQ_FAIL, failDetail, 0);
            }
            break;
        default:
            NOTIFY(SF_OPERATION_REQ_FAIL, failDetail, 0);
            break;
    }
}

/*******************************************************************************
*
* Function    :  sxm_sf_process_sports_flash_op_req_generic_resume_int
*
* Description :  This generic sports flash operation function.
*
* Parameters  :
*          1  :  failDetail = notification detail value for fail case
*          2  :  successDetail = notification detail value for success case
*          3  :  newState = new operational state
*          4  :  controlCmd = sxi command to perform operation
*          5  :  timeOffset = time offset for applicable commands
* Returns     :
*
* Note        :
********************************************************************************/
static void sxm_sf_process_sports_flash_op_req_generic_resume_int(SF_CALLBACK_DETAIL failDetail, SF_CALLBACK_DETAIL successDetail, SF_OP_STATE newState, int cmd, INT16 timeOffset) {
    SXMModulePlaybackControlErrorResponse errorResponse;

    if (IS_SF_CUR_PROCESSING_REQ_STATE()) {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_BUSY_PROCESSING_PREV_REQ, 0);
        return;
    }

    if (!IS_SF_IN_PLAYING_STATE()) {
        NOTIFY(SF_OPERATION_REQ_FAIL, SF_REQ_INVAL_FOR_CUR_MODULE_ACTIVE_MODE, 0);
        return;
    }

    /* send playback control command */
    switch (sxm_sxi8_playback_control_dispatch((UINT8)cmd, timeOffset)) {
        case SXM_E_OK:
            switch (sxm_sxi8_playback_control_dispatch(SXI8_PLAYBACK_CONTROL_PLAY, 0)) {
                case SXM_E_OK:
                    /* request ok update state */
                    CHANGE_SERVICE_STATE(newState);
                    break;
                case SXM_E_TIMEOUT:
                    /* problem performing selection (assume sxi msg did not make it) */
                    NOTIFY(SF_OPERATION_REQ_FAIL, SF_FAIL_SXI_TIMEOUT, 0);
                    break;
                case SXM_E_ERROR:
                default:
                    NOTIFY(SF_OPERATION_REQ_FAIL, failDetail, 0);
                    break;
            }
            break;
        case SXM_E_TIMEOUT:
            /* problem performing selection (assume sxi msg did not make it) */
            NOTIFY(SF_OPERATION_REQ_FAIL, SF_FAIL_SXI_TIMEOUT, 0);
            break;
        case SXM_E_ERROR:
            /* some errors get ignored to make behavior identical to legacy gen 7.5 chipset */
            if (sxm_sxi8_playback_control_error_response_extract(&errorResponse) == SXM_E_OK) {
                switch (errorResponse.errorCode) {
                    case AUDIO_PLAYBACK_IN_PROGRESS:
                    case AUDIO_ALREADY_PLAYED_FROM_START:
                    case AUDIO_ALREADY_PLAYED_FROM_LIVE:
                    case JUMP_TO_TIME_OFFSET_0_IGNORED:
                        NOTIFY(SF_OPERATION_REQ_SUCCESS, successDetail, 0);
                        break;
                    default:
                        NOTIFY(SF_OPERATION_REQ_FAIL, failDetail, 0);
                        break;
                }
            } else {
                NOTIFY(SF_OPERATION_REQ_FAIL, failDetail, 0);
            }
        default:
            NOTIFY(SF_OPERATION_REQ_FAIL, failDetail, 0);
            break;
    }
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
 *                needed here and in the callers.
 ********************************************************************************/
void sxm_sf_process(uint msgType, const void * msgData, uint msgSize) {

    switch (msgType) {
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
        case SF_CHAN_UNAVAILABLE:
            sxm_sf_process_channel_unavailabe(*(UINT16 *)msgData);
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
    SXMModuleSportsFlashConfigureErrorResponse errResponse;
    BOOL bIsConfigSuccess = FALSE;

    /* make sure not in a middle of processing previous request */
    if (!IS_SF_CUR_PROCESSING_REQ_STATE()) {
        /* configure sf operation */
        switch (sxm_sxi8_sportsflash_configure_dispatch((UINT16 *)pConfigInfo->sidList)) {
            case SXM_E_OK:
                /* sf configuration was successful */
                if (!IS_SF_CONFIGURED()) {
                    CHANGE_SERVICE_STATE(SF_IN_IDLE_MODE);
                }

                NOTIFY(SF_SERVICE_CONFIG_SUCCESS, SF_CONFIG_SUCCESS, 0);
                bIsConfigSuccess = TRUE;
                break;
            case SXM_E_TIMEOUT:
                NOTIFY(SF_SERVICE_CONFIG_FAIL, SF_FAIL_SXI_TIMEOUT, 0);
                break;
            case SXM_E_ERROR:
                /* get sports flash error response */
                if (sxm_sxi8_sports_flash_configure_error_response_extract(&errResponse) == SXM_E_OK) {
                    switch (errResponse.errorCode) {
                        case SFLSH_CFG_ONE_OR_MORE_SID_OUTSIDE_RANGE:
                            NOTIFY(SF_SERVICE_CONFIG_SUCCESS, SF_CONFIG_SUCCESS_ONE_OR_MORE_SID_OUTSIDE_RANGE, 0);
                            bIsConfigSuccess = TRUE;
                            if (!IS_SF_CONFIGURED()) {
                                CHANGE_SERVICE_STATE(SF_IN_IDLE_MODE);
                            }
                            break;
                        case SFLSH_CFG_ONE_OR_MORE_SID_NOT_VALID_SF_SID:
                            NOTIFY(SF_SERVICE_CONFIG_SUCCESS, SF_CONFIG_SUCCESS_ONE_OR_MORE_SID_NOT_VALID_SF_SID, 0);
                            bIsConfigSuccess = TRUE;
                            if (!IS_SF_CONFIGURED()) {
                                CHANGE_SERVICE_STATE(SF_IN_IDLE_MODE);
                            }
                            break;
                        case SFLSH_CFG_SF_ON_PLAING_SID_NOT_IN_SID_LIST:
                            NOTIFY(SF_SERVICE_CONFIG_SUCCESS, SF_CONFIG_SUCCESS_SF_ON_PLAING_SID_NOT_IN_SID_LIST, 0);
                            bIsConfigSuccess = TRUE;
                            break;
                        default:
                            /* assume invalid error is a fail */
                            NOTIFY(SF_SERVICE_CONFIG_FAIL, SF_DETAIL_NONE, 0);
                            break;
                    }
                } else {
                    NOTIFY(SF_SERVICE_CONFIG_FAIL, SF_DETAIL_NONE, 0);
                }
                break;
            default:
                NOTIFY(SF_SERVICE_CONFIG_FAIL, SF_DETAIL_NONE, 0);
                break;
        }
        /* if SF configured successfully then inform WBMD service about SF SIDs.
           Cuts for these SIDs need to be saved in Deep Cache for SF to retrieve later */
        if (bIsConfigSuccess == TRUE) {
            sxm_wbmd_send_message((void *)pConfigInfo->sidList,
                              sizeof(pConfigInfo->sidList), WBMD_SF_UPDATED);
        }
    } else {
        NOTIFY(SF_SERVICE_CONFIG_FAIL, SF_BUSY_PROCESSING_PREV_REQ, 0);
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
    return SF_SEND_RET(SF_PLAY_FLASH_EVENT, &flashEventId, sizeof(flashEventId));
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
    return SF_SEND_RET(SF_REMAIN_ON_FLASH_EVENT_CHANNEL, NULL, 0);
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
    return SF_SEND_RET(SF_ABORT_FLASH_EVENT, NULL, 0);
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
    return SF_SEND_RET(SF_OP_LIVE, NULL, 0);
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
    return SF_SEND_RET(SF_OP_PLAY, NULL, 0);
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
    return SF_SEND_RET(SF_OP_PAUSE, NULL, 0);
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
    return SF_SEND_RET(SF_OP_NEXT, NULL, 0);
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
    return SF_SEND_RET(SF_OP_PREV, NULL, 0);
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
    return SF_SEND_RET(SF_OP_JUMP_TO_START, NULL, 0);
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
    return SF_SEND_RET(SF_OP_JUMP_TO_TIME_OFFSET, &timeOffset, sizeof(timeOffset));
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
    return SF_SEND_RET(SF_OP_JUMP_NEXT_RESUME, NULL, 0);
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
    return SF_SEND_RET(SF_OP_JUMP_PREV_RESUME, NULL, 0);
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
    return SF_SEND_RET(SF_OP_JUMP_TO_START_RESUME, NULL, 0);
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
    return SF_SEND_RET(SF_OP_JUMP_TO_TIME_OFFSET_RESUME, &timeOffset, sizeof(timeOffset));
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
    byte eventStatus = SPORTS_FLASH_EVENT_NEW;
    BOOL lookForAllEvents = FALSE;
    SPORTS_FLASH_EVENT_ENTRY_STRUCT *pCurFlashEventEntry;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {

        switch (eventType) {
            case FLASH_EVENT_NEW:
                eventStatus = SPORTS_FLASH_EVENT_NEW;
                break;
            case FLASH_EVENT_PLAYED:
                eventStatus = SPORTS_FLASH_EVENT_PLAYED;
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
 * \brief Cleans event list by deleting eventId and previous entries corresponding to the same game.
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
    SXM_WBMD_CUT cutData;
    UINT32 pid1, pid2;
    UINT32 wbmdCutMref;

    /* check if reference event is on the list before proceeding */
    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        if (sxm_sf_is_event_on_list(eventId, &event)) {
            /* build wbmd mref from BIC mref reported by module */
            wbmdCutMref = BUILD_MREF(event.sid, SXM_CUT_MREF_TYPE, event.cutMref);

            /* get cut pid information for both events */
            if (sxm_wbmd_cut_extract(wbmdCutMref, &cutData) == SXM_E_OK) {
                pid1 = cutData.pid;

                DATA_LOCK();

                pCurFlashEventEntry = service.eventInfo.pEventList;
                while (pCurFlashEventEntry != NULL) {

                    /* build wbmd mref from BIC mref reported by module */
                    wbmdCutMref = BUILD_MREF(pCurFlashEventEntry->flashEventData.sid, SXM_CUT_MREF_TYPE, pCurFlashEventEntry->flashEventData.cutMref);

                    if (sxm_wbmd_cut_extract(wbmdCutMref, &cutData) != SXM_E_OK) {
                        /* advance to next entry */
                        pCurFlashEventEntry = pCurFlashEventEntry->pNext;
                        continue;
                    }
                    pid2 = cutData.pid;

                    if ((pid1 & (~HOME_TEAM_BIT)) == (pid2 & (~HOME_TEAM_BIT))) {

                        /* this event id will be removed */
                        eventidToRemove = pCurFlashEventEntry->flashEventData.sportsFlashEventId;

                        /* advance to next entry */
                        pCurFlashEventEntry = pCurFlashEventEntry->pNext;

                        if (sxm_sf_list_event_remove(eventidToRemove)) {
                            NOTIFY(SF_SPORTS_FLASH_EVENT_REMOVED, SF_DETAIL_NONE, eventidToRemove);
                            count++;
                        }

                        /* check if event requested was removed. If yes we are done removing */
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
            DATA_LOCK();
            /* copy data */
            memcpy(&pNewFlashEventEntry->flashEventData, pEventData, sizeof(SXMFlashStatus));
            pNewFlashEventEntry->pNext = NULL;

            /* add to list */
            if (service.eventInfo.pEventList == NULL) {
                service.eventInfo.pEventList = pNewFlashEventEntry;
                pNewFlashEventEntry->pPrev = NULL;
            } else {
                pCurFlashEventEntry = service.eventInfo.pEventList;
                /* advance to last entry */
                while (pCurFlashEventEntry->pNext != NULL) {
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
        if (pCurFlashEventEntry->flashEventData.sportsFlashEventId == eventId) {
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
        if (pCurFlashEventEntry->flashEventData.sportsFlashEventId == eventId) {
            pCurFlashEventEntry->flashEventData.status = SPORTS_FLASH_EVENT_PLAYED;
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
        if (pCurFlashEventEntry->flashEventData.sportsFlashEventId == eventId) {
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
 * Function    :  sxm_sf_event_list_delete
 *
 * Description :  This function deletes flash event list.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_sf_event_list_delete(void) {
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


/*******************************************************************************
*
* Function    :  sxm_sf_team_list_delete
*
* Description :  This function deletes team list.
*
* Parameters  :
*
* Returns     :
*
* Note        :
********************************************************************************/
static void sxm_sf_team_list_delete(void) {
    if (service.teamInfo.pTeams != NULL) {
        sxe_free(service.teamInfo.pTeams);
    }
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
                        if (pCurFlashEventEntry->flashEventData.status == SPORTS_FLASH_EVENT_NEW) {
                            copyEvent = TRUE;
                        }
                        break;
                    case FLASH_EVENT_PLAYED:
                        if (pCurFlashEventEntry->flashEventData.status == SPORTS_FLASH_EVENT_PLAYED) {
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
        rc = sxm_gmd_table_begin();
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
        rc = sxm_gmd_table_end();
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
        if ((sxm_gmd_league_count_extract(&league_count) == SXM_E_OK) && (league_count != 0)) {

            /* validate arguments */
            if (pGameCount != NULL) {

                if ((sxm_gmd_league_id_valid(leagueId) == SXM_E_OK)) {
                    SXMLeague league;

                    /* start count of how many entries are actually retrieved */
                    *pGameCount = 0;

                    if ((sxm_gmd_league_extract(leagueId, &league) == SXM_E_OK) && (league.sfe)) {

                        DATA_LOCK();

                        /* loop through the list copying data */
                        for (pCurEntry = service.pGames; pCurEntry != NULL; pCurEntry = pCurEntry->pNext) {

                            if ((pCurEntry->gameInfo.league == leagueId) &&
                                (sxm_sf_are_teams_in_confugured_team_list(pCurEntry->gameInfo.hTeam, pCurEntry->gameInfo.vTeam, pCurEntry->gameInfo.league) == TRUE)) {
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
            if ((sxm_gmd_league_count_extract(&league_count) == SXM_E_OK) && (league_count != 0)) {

                DATA_LOCK();

                /* copy entry data */
                for (*actCount = checkCount = 0; (checkCount < league_count) && (*actCount < maxCount); checkCount++) {
                    /* skip leagues not enabled for sports flash */
                    if ((sxm_gmd_league_extract((int)checkCount, &((pInfo + (*actCount))->league)) == SXM_E_OK) && ((pInfo + (*actCount))->league.sfe) &&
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
        if ((sxm_gmd_league_count_extract(&league_count) == SXM_E_OK) && (league_count != 0)) {

            /* validate arguments */
            if ((pInfo != NULL) && (maxCount != 0) && (actCount != NULL) &&
                (sxm_gmd_league_id_valid(leagueId) == SXM_E_OK)) {
                SXMLeague league;

                /* start count of how many entries are actually retrieved */
                *actCount = 0;

                if ((sxm_gmd_league_extract(leagueId, &league) == SXM_E_OK) && (league.sfe)) {
                    DATA_LOCK();

                    /* loop through the list copying data */
                    for (pCurEntry = service.pGames; (pCurEntry != NULL) && (*actCount < maxCount); pCurEntry = pCurEntry->pNext) {

                        if ((pCurEntry->gameInfo.league == leagueId) &&
                            (sxm_sf_are_teams_in_confugured_team_list(pCurEntry->gameInfo.hTeam, pCurEntry->gameInfo.vTeam, pCurEntry->gameInfo.league) == TRUE)) {
                            /* get game data */
                            memcpy(&(pInfo + (*actCount))->gameInfo, &pCurEntry->gameInfo, sizeof(pCurEntry->gameInfo));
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
        if ((sxm_gmd_league_count_extract(&league_count) == SXM_E_OK) && (league_count != 0)) {

            if (pTeamInfo != NULL) {
                rc = sxm_gmd_team_extract(GET_TEAM_ID_SF(sportsTeamBroadcastId), GET_LEAGUE_ID_SF(sportsTeamBroadcastId), pTeamInfo);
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
    NOTIFY(SF_SPORTS_LEAGUE_TABLES_OTA_UPDATE, SF_DETAIL_NONE, 0);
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
    NOTIFY(SF_SPORTS_TEAM_TABLES_OTA_UPDATE, SF_DETAIL_NONE, 0);
}

/*******************************************************************************
*
* Function    :  sxm_sf_process_channel_unavailabe
*
* Description :  This function handles the processing of sf sid being removed from lineup.
*
* Parameters  :
*
* Returns     :
*
* Note        :
********************************************************************************/
static void sxm_sf_process_channel_unavailabe(UINT16 sid) {

    switch (service.state) {
        default:
            // ignore all states other then when playing sf event
            break;
        case SF_PLAY_FLASH_EVENT_OP_IN_PROGRESS:
            /* While requesting for a flash event playback from another flash event playback,
            the display advisory is to be related to the previous playback */
            if (service.prevState == SF_PLAY_MODE || service.prevState == SF_PAUSE_MODE) {
                service.prevState = SF_SUSPENDED_CH_UNAVAILABLE_MODE;
                NOTIFY(SF_MODE_SUSPENDED_CH_UNAVAILABLE, SF_DETAIL_NONE, 0);
                sxm_sf_stop_sf_duration_timer();
            }
            break;
        case SF_PLAY_MODE:
        case SF_PAUSE_MODE:
            CHANGE_SERVICE_STATE(SF_SUSPENDED_CH_UNAVAILABLE_MODE);
            NOTIFY(SF_MODE_SUSPENDED_CH_UNAVAILABLE, SF_DETAIL_NONE, 0);
            sxm_sf_stop_sf_duration_timer();
            break;
    }

    /* remove sid from active game list */
    sxm_sf_remove_game_from_list(sid);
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
void sxm_sf_stop_sf_duration_timer(void) {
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
        SF_SEND(SF_REMAIN_ON_FLASH_EVENT_CHANNEL, NULL, 0);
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
        SF_SEND(SF_LEAGUE_TABLES_OTA_UPDATE, NULL, 0);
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
        SF_SEND(SF_TEAM_TABLES_OTA_UPDATE, NULL, 0);
    }
    SERVICE_UNLOCK();
}


/*******************************************************************************//**
 *
 * \brief Extracts current sf playback metadata information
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
INT32 sxm_sf_extract_cur_playback_meta_info(SF_CUR_PLAYBACK_META_INFO_STRUCT * pMetaInfo) {
    int rc = SXM_E_OK;
    VALID_BIT_POSITION_STRUCT validBitInfo;
    UINT32 assocPGmRef = 0;
    UINT32 assocSGmRef = 0;
    UINT32 wbmdCutMref;
    /* make sure valid pointer */
    if (pMetaInfo != NULL) {
        /* make sure service is running */
        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK() && IS_SF_MODE_CURRENTLY_ON()) {

            /* build wbmd mref from BIC mref reported by module */
            wbmdCutMref = BUILD_MREF(service.lastNowPlayingDispatch.sid, SXM_CUT_MREF_TYPE, service.lastNowPlayingDispatch.cutMref);

            if (((rc = sxm_retrofit_extract_track_id_status_for_mref(wbmdCutMref, &pMetaInfo->is)) == SXM_E_OK) &&
                ((rc = sxm_retrofit_extract_pad_for_mref(wbmdCutMref, &pMetaInfo->p)) == SXM_E_OK) &&
                ((rc = sxm_retrofit_extract_ch_for_mref(wbmdCutMref, &pMetaInfo->c)) == SXM_E_OK)) {

                validBitInfo.pixBit = SF_PIX;
                validBitInfo.logoBit = SF_LOGO;
                validBitInfo.backgroundBit = SF_BACKGROUND;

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
                    sxm_wbmd_get_seg_info(service.lastNowPlayingDispatch.sid, assocSGmRef, pMetaInfo->pWbmdSegInfo);
                }
                if (pMetaInfo->pWbmdProgInfo) {
                    sxm_wbmd_get_prg_info(service.lastNowPlayingDispatch.sid, assocPGmRef, pMetaInfo->pWbmdProgInfo);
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

/*******************************************************************************//**
 *
 * \brief Extracts current SF Progress Information metadata information.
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
INT32 sxm_sf_extract_cur_playback_progress_info(SF_CUR_PLAYBACK_PROGRESS_INFO_STRUCT *pProgInfo) {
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
        if (!IS_SF_MODE_CURRENTLY_ON()) {
            rc = SXM_E_STATE;
            break;
        }

        /* updating progress info is not atomic, so don't try to read if it is being updated */
        DATA_LOCK();
        sxm_retrofit_update_playback_progress_info(pProgInfo, (const SXMModuleNowPlayingDispatch *)&service.lastNowPlayingDispatch);
        DATA_UNLOCK();
    } while (FALSE);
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
            sxm_gmd_league_count_extract(pCount);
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
 * \retval SXM_E_FAULT  NULL argument provided
 *
 ********************************************************************************/
int sxm_sf_extract_sports_team_count(uint *pCount, int leagueId) {

    int rc = SXM_E_OK;
    SXMTeam team;
    SXMLeague league;
    int i;
    int globalTeamCount;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* validate parameters */
        if ((pCount != NULL)) {
            if (leagueId <= MAX_LEAGUE_ID) {
                /* start count of how many entries are actually retrieved */
                *pCount = 0;

                /* get league and make sure it supports sports flash */
                if ((sxm_gmd_league_extract(leagueId, &league) == SXM_E_OK) && (league.sfe)) {

                    /* get team count */
                    if (sxm_gmd_team_count_extract(&globalTeamCount) == SXM_E_OK) {

                        /* figure out league team count by going through all the teams and checking if it belongs to league */
                        for (i = 0; i < globalTeamCount; i++) {
                            /* get team info */
                            if (sxm_gmd_team_ix_extract(i, &team) == SXM_E_OK) {
                                /* check if team belongs to league requested */
                                if (sxm_gmd_team_in_league_and_tier_good_for_sf(&team, &league) == SXM_E_OK) {

                                    /* advance team count */
                                    (*pCount)++;
                                }
                            }
                        }
                    }
                }

            } else {
                rc = SXM_E_INVAL;
            }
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
 * \retval SXM_E_FAULT  NULL argument provided
 *
 ********************************************************************************/
int sxm_sf_extract_sports_league_info(SXMLeague *pLeagueInfo, uint maxCount, uint *actCount) {

    int rc = SXM_E_OK;
    SXMLeague league;
    uint i;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* validate parameters */
        if ((pLeagueInfo != NULL) && (actCount != NULL)) {
            if (maxCount != 0) {

                /* start count of how many entries are actually retrieved */
                *actCount = 0;

                /* populate league info going trough the league list */
                for (i = 0; i < maxCount; i++) {
                    /* get league info */
                    if (sxm_gmd_league_ix_extract((int)i, &league) == SXM_E_OK) {
                        /* check if can use for sports flash */
                        if (league.sfe) {
                            /* populate league info */
                            memcpy(&pLeagueInfo[*actCount], &league, sizeof(SXMLeague));

                            /* advance league count */
                            (*actCount)++;
                        }
                    } else {
                        break;
                    }
                }
            } else {
                rc = SXM_E_INVAL;
            }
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
 * \retval SXM_E_FAULT  NULL argument provided
 *
 ********************************************************************************/
int sxm_sf_extract_sports_team_info(SXMTeam *pTeamInfo, int leagueId, uint maxCount, uint *actCount) {

    int rc = SXM_E_OK;
    int globalTeamCount;
    SXMTeam team;
    SXMLeague league;
    int i;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* validate parameters */
        if ((pTeamInfo != NULL) && (actCount != NULL)) {

            if ((maxCount != 0) && (leagueId <= MAX_LEAGUE_ID)) {
                /* start count of how many entries are actually retrieved */
                *actCount = 0;

                /* get league and make sure it supports sports flash */
                if ((sxm_gmd_league_ix_extract(leagueId, &league) == SXM_E_OK) && (league.sfe)) {

                    /* get team count */
                    if (sxm_gmd_team_count_extract(&globalTeamCount) == SXM_E_OK) {

                        /* populate team info going trough the team list with teams belonging to the league */
                        for (i = 0; (i < globalTeamCount) && (*actCount < maxCount); i++) {

                            /* get team info */
                            if (sxm_gmd_team_ix_extract(i, &team) == SXM_E_OK) {
                                /* check if team belongs to league requested */
                                if (sxm_gmd_team_in_league_and_tier_good_for_sf(&team, &league) == SXM_E_OK) {

                                    /* populate team info */
                                    memcpy(&pTeamInfo[*actCount], &team, sizeof(SXMTeam));

                                    /* advance team count */
                                    (*actCount)++;
                                }
                            } else {
                                break;
                            }
                        }
                    }
                }
            } else {
                rc = SXM_E_INVAL;
            }
        } else {
            rc = SXM_E_FAULT;
        }
    } else {
        rc = SXM_E_STATE;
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
static void sxm_sf_free_games_list(void) {
    SF_GAME_ENTRY_STRUCT *pNext, *pGames;

    pGames = pNext = service.pGames;

    while (pNext != NULL) {
        pNext = pGames->pNext;
        sxe_free(pGames);
        pGames = pNext;
    }
}

/*******************************************************************************
*
* Function    :  sxm_sf_add_game_to_list
*
* Description :  This function adds new game to the active game list.
*
* Parameters  :
*          1 :  pWbmdProgramEntry =  game information being added
*          2 :  pid = program identifier
*
* Returns     :   None
*
* Note        :
********************************************************************************/
static void sxm_sf_add_game_to_list(SXM_WBMD_PROGRAM *pWbmdProgramEntry, UINT32 pid) {

    SF_GAME_ENTRY_STRUCT *pNewGameEntry, *pCurGameEntry;

    /* allocate new entry */
    pNewGameEntry = (SF_GAME_ENTRY_STRUCT *)sxe_malloc(sizeof(SF_GAME_ENTRY_STRUCT));

    if (pNewGameEntry != NULL) {
        DATA_LOCK();

        /* populate new entry */
        memcpy(&pNewGameEntry->gameInfo, pWbmdProgramEntry, sizeof(SXM_WBMD_PROGRAM));
        pNewGameEntry->pid = pid;
        pNewGameEntry->pNext = NULL;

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

        if (sxm_sf_are_teams_in_confugured_team_list(pNewGameEntry->gameInfo.hTeam, pNewGameEntry->gameInfo.vTeam, pNewGameEntry->gameInfo.league) == TRUE) {
            /* inform application */
            NOTIFY(SF_ENTRY_ADDED, (int)pWbmdProgramEntry->league, SXM_GET_MREF_WSID(pWbmdProgramEntry->mRef));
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
        if (SXM_GET_MREF_WSID(pEntry->gameInfo.mRef) == sid) {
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

        if (sxm_sf_are_teams_in_confugured_team_list(pEntry->gameInfo.hTeam, pEntry->gameInfo.vTeam, pEntry->gameInfo.league) == TRUE) {
            /* inform application */
            NOTIFY(SF_ENTRY_REMOVED, (int)pEntry->gameInfo.league, SXM_GET_MREF_WSID(pEntry->gameInfo.mRef));
        }
        sxe_free(pEntry);
    }
    DATA_UNLOCK();

    return found;
}

/*******************************************************************************
*
* Function    :  sxm_sf_is_game_entry_on_the_list
*
* Description :  This function check if game is on active game list.
*
* Parameters  :
*          1  :  sid = sid for the game
*          2  :  pPid =  pointer to program identifier which gets populated if game is found
*
* Returns     :   TRUE if game is on the list, FALSE otherwise
*
* Note        :
********************************************************************************/
static BOOL sxm_sf_is_game_entry_on_the_list(UINT16 sid, UINT32 *pPid) {
    BOOL entryFound = FALSE;
    SF_GAME_ENTRY_STRUCT *pGameList = service.pGames;

    while (pGameList) {

        if (SXM_GET_MREF_WSID(pGameList->gameInfo.mRef) == sid) {
            *pPid = pGameList->pid;
            entryFound = TRUE;
            break;
        }

        pGameList = pGameList->pNext;
    }
    return entryFound;
}

/*******************************************************************************
*
* Function    :  sxm_sf_process_now_playing_dispatch
*
* Description : This function handles processing now playing dispatches from the module
*
* Parameters  :
*
* Returns     :
*
* Note        :
********************************************************************************/
void sxm_sf_process_now_playing_dispatch(const SXMModuleNowPlayingDispatch *pDispatch) {
    BOOL bChangedProgress = FALSE;
    BOOL bChangedMetadata = FALSE;
    BOOL bReEnteredSfMode = TRUE;
    switch (service.state) {
        case SF_SERVICE_NOT_CONFIGURED:
            break;
        case SF_IN_IDLE_MODE:
            /* mode transition between hla modes handling */
            if (GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) == SPORTSFLASH_PLAYING) {
                if (GET_NOW_PLAYING_STATE(pDispatch->serviceState) == PLAYING_FROM_STORED_AUDIO) {
                    CHANGE_SERVICE_STATE(SF_PLAY_MODE);
                } else if (GET_NOW_PLAYING_STATE(pDispatch->serviceState) == PAUSED) {
                    CHANGE_SERVICE_STATE(SF_PAUSE_MODE);
                } else {
                    bReEnteredSfMode = FALSE;
                }

                if (bReEnteredSfMode) {

                    sxm_sf_start_sf_duration_timer();

                    /* when entered ir always have new playback progress and metadata information */
                    bChangedProgress = TRUE;
                    bChangedMetadata = TRUE;
                    DATA_LOCK();
                    /* make copy of new now playing dispatch */
                    service.lastNowPlayingDispatch = *pDispatch;
                    DATA_UNLOCK();
                }
            }
            break;
        case SF_PLAY_FLASH_EVENT_OP_IN_PROGRESS:
            if ((GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) == SPORTSFLASH_PLAYING) &&
                (GET_NOW_PLAYING_STATE(pDispatch->serviceState) == PLAYING_FROM_STORED_AUDIO)) {

                /* abort the channel scan if it is running */
                sxm_cs_internal_abort_req();

                CHANGE_SERVICE_STATE(SF_PLAY_MODE);

                sxm_sf_start_sf_duration_timer();

                NOTIFY(SF_OPERATION_REQ_SUCCESS, SF_FLASH_EVENT_PLAYBACK_START_SUCCESS, 0);

                /* when entered ir always have new playback progress and metadata information */
                bChangedProgress = TRUE;
                bChangedMetadata = TRUE;
                DATA_LOCK();
                /* make copy of new now playing dispatch */
                service.lastNowPlayingDispatch = *pDispatch;
                DATA_UNLOCK();
            } else {
                sxm_sf_handle_now_playing_debounce(SF_IN_IDLE_MODE, SF_FLASH_EVENT_PLAYBACK_START_FAIL);
            }
            break;
        case SF_STOP_FLASH_EVENT_OP_IN_PROGRESS:
            if ((GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) != SPORTSFLASH_PLAYING) &&
                (GET_NOW_PLAYING_STATE(pDispatch->serviceState) == PLAYING_FROM_STORED_AUDIO)) {

                CHANGE_SERVICE_STATE(SF_IN_IDLE_MODE);

                NOTIFY(SF_OPERATION_REQ_SUCCESS, SF_FLASH_EVENT_REMAIN_ON_CHANNEL_SUCCESS, 0);
                NOTIFY(SF_SPORTS_FLASH_PLAYBACK_MODE_EXITED, SF_DETAIL_NONE, 0);
            } else {
                sxm_sf_handle_now_playing_debounce(service.prevState, SF_FLASH_EVENT_REMAIN_ON_CHANNEL_FAIL);
            }
            break;
        case SF_ABORT_FLASH_EVENT_OP_IN_PROGRESS:
            if ((GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) != SPORTSFLASH_PLAYING) &&
                (GET_NOW_PLAYING_STATE(pDispatch->serviceState) != NO_AUDIO_SELECTED)) {

                CHANGE_SERVICE_STATE(SF_IN_IDLE_MODE);

                NOTIFY(SF_OPERATION_REQ_SUCCESS, SF_FLASH_EVENT_PLAYBACK_ABORT_SUCCESS, 0);
                NOTIFY(SF_SPORTS_FLASH_PLAYBACK_MODE_EXITED, SF_DETAIL_NONE, 0);
            } else {
                sxm_sf_handle_now_playing_debounce(service.prevState, SF_FLASH_EVENT_PLAYBACK_ABORT_FAIL);
            }
            break;
        case SF_PLAY_MODE:
        case SF_PAUSE_MODE:
            /* did audio stop due to sports flash channel becoming unavailable */
            if ((GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) == SPORTSFLASH_PLAYING) &&
                (GET_NOW_PLAYING_STATE(pDispatch->serviceState) == NO_AUDIO_SELECTED)) {

                if (!sxm_audio_util_is_sid_subscribed(pDispatch->sid) && !sxm_audio_util_is_sid_fta(pDispatch->sid)) {
                    CHANGE_SERVICE_STATE(SF_SUSPENDED_CH_UNAVAILABLE_MODE);
                }
            } else if (GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) != SPORTSFLASH_PLAYING) {
                CHANGE_SERVICE_STATE(SF_IN_IDLE_MODE);
                NOTIFY(SF_SPORTS_FLASH_PLAYBACK_MODE_EXITED, SF_DETAIL_NONE, 0);
            } else {
                /* did progress information change */
                if (sxm_audio_util_did_playback_progress_info_change((const SXMModuleNowPlayingDispatch *)&service.lastNowPlayingDispatch, pDispatch)) {
                    bChangedProgress = TRUE;
                }

                /* did metadata information change */
                if (sxm_audio_util_did_playback_metadata_change((const SXMModuleNowPlayingDispatch *)&service.lastNowPlayingDispatch, pDispatch)) {
                    bChangedMetadata = TRUE;
                }

                DATA_LOCK();
                /* make copy of new now playing dispatch */
                service.lastNowPlayingDispatch = *pDispatch;
                DATA_UNLOCK();
            }
            break;
        case SF_PLAYBACK_TIMER_EXPIRED_CHANNEL_TUNE_IN_PROGRESS:
            if (GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) != SPORTSFLASH_PLAYING) {
                CHANGE_SERVICE_STATE(SF_IN_IDLE_MODE);
                NOTIFY(SF_SPORTS_FLASH_PLAYBACK_MODE_EXITED, SF_DETAIL_NONE, 0);
            } else {
                sxm_sf_handle_now_playing_debounce(service.prevState, SF_FLASH_EVENT_PLAYBACK_ABORT_FAIL);
            }
            break;
        case SF_LIVE_OP_IN_PROGRESS:
            if ((GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) == SEQUENTIAL_PLAYING) &&
                ((GET_NOW_PLAYING_STATE(pDispatch->serviceState) == PLAYING_FROM_LIVE_POINT) ||
                (GET_NOW_PLAYING_STATE(pDispatch->serviceState) == PLAYING_FROM_STORED_AUDIO))) {

                CHANGE_SERVICE_STATE(SF_IN_IDLE_MODE);
                NOTIFY(SF_OPERATION_REQ_SUCCESS, SF_LIVE_SUCCESS, 0);

            } else {
                sxm_sf_handle_now_playing_debounce(service.prevState, SF_LIVE_FAIL);
            }
            break;
        case SF_PLAY_OP_IN_PROGRESS:
            sxm_sf_handle_operation_in_progress(pDispatch->serviceState, SPORTSFLASH_PLAYING, PLAYING_FROM_STORED_AUDIO, SF_PLAY_MODE, service.prevState, SF_PLAY_SUCCESS, SF_PLAY_FAIL);
            break;
        case SF_PAUSE_OP_IN_PROGRESS:
            sxm_sf_handle_operation_in_progress(pDispatch->serviceState, SPORTSFLASH_PLAYING, PAUSED, SF_PAUSE_MODE, service.prevState, SF_PAUSE_SUCCESS, SF_PAUSE_FAIL);
            break;
        case SF_NEXT_OP_IN_PROGRESS:
            sxm_sf_handle_operation_in_progress(pDispatch->serviceState, SPORTSFLASH_PLAYING, PAUSED, SF_PAUSE_MODE, service.prevState, SF_NEXT_SUCCESS, SF_NEXT_FAIL);
            break;
        case SF_PREV_OP_IN_PROGRESS:
            sxm_sf_handle_operation_in_progress(pDispatch->serviceState, SPORTSFLASH_PLAYING, PAUSED, SF_PAUSE_MODE, service.prevState, SF_PREV_SUCCESS, SF_PREV_FAIL);
            break;
        case SF_JUMP_TO_START_OP_IN_PROGRESS:
            sxm_sf_handle_operation_in_progress(pDispatch->serviceState, SPORTSFLASH_PLAYING, PAUSED, SF_PAUSE_MODE, service.prevState, SF_JUMP_TO_START_SUCCESS, SF_JUMP_TO_START_FAIL);
            break;
        case SF_JUMP_TO_TIME_OFFSET_OP_IN_PROGRESS:
            sxm_sf_handle_operation_in_progress(pDispatch->serviceState, SPORTSFLASH_PLAYING, PAUSED, SF_PAUSE_MODE, service.prevState, SF_JUMP_TO_TIME_OFFSET_SUCCESS, SF_JUMP_TO_TIME_OFFSET_FAIL);
            break;
        case SF_JUMP_NEXT_RESUME_OP_IN_PROGRESS:
            sxm_sf_handle_operation_in_progress(pDispatch->serviceState, SPORTSFLASH_PLAYING, PLAYING_FROM_STORED_AUDIO, SF_PLAY_MODE, service.prevState, SF_JUMP_NEXT_RESUME_SUCCESS, SF_JUMP_NEXT_RESUME_FAIL);
            break;
        case SF_JUMP_PREV_RESUME_OP_IN_PROGRESS:
            sxm_sf_handle_operation_in_progress(pDispatch->serviceState, SPORTSFLASH_PLAYING, PLAYING_FROM_STORED_AUDIO, SF_PLAY_MODE, service.prevState, SF_JUMP_PREV_RESUME_SUCCESS, SF_JUMP_PREV_RESUME_FAIL);
            break;
        case SF_JUMP_TO_START_RESUME_OP_IN_PROGRESS:
            sxm_sf_handle_operation_in_progress(pDispatch->serviceState, SPORTSFLASH_PLAYING, PLAYING_FROM_STORED_AUDIO, SF_PLAY_MODE, service.prevState, SF_JUMP_TO_START_RESUME_SUCCESS, SF_JUMP_TO_START_RESUME_FAIL);
            break;
        case SF_JUMP_TO_TIME_OFFSET_RESUME_OP_IN_PROGRESS:
            sxm_sf_handle_operation_in_progress(pDispatch->serviceState, SPORTSFLASH_PLAYING, PLAYING_FROM_STORED_AUDIO, SF_PLAY_MODE, service.prevState, SF_JUMP_TO_TIME_OFFSET_RESUME_SUCCESS, SF_JUMP_TO_TIME_OFFSET_RESUME_FAIL);
            break;
        case SF_SUSPENDED_CH_UNAVAILABLE_MODE:
            if (GET_NOW_PLAYING_SERVICE(pDispatch->serviceState) != SPORTSFLASH_PLAYING) {
                CHANGE_SERVICE_STATE(SF_IN_IDLE_MODE);
                NOTIFY(SF_SPORTS_FLASH_PLAYBACK_MODE_EXITED, SF_DETAIL_NONE, 0);
            }
            break;
        default:
            break;
    }

    /* do callbacks if needed */
    if (bChangedProgress) {
        NOTIFY(SF_PLAYBACK_INFO, SF_DETAIL_NONE, 0);
    }

    if (bChangedMetadata) {
        NOTIFY(SF_PLAYBACK_METADATA, SF_DETAIL_NONE, 0);
    }
}

/*******************************************************************************
*
* Function    :  sxm_sf_process_metadata_reference_dispatch
*
* Description : This function handles processing metadata reference dispatches from the module
*
* Parameters  : pDispatch = pointer to metadata reference dispatch from the module
*
* Returns     :
*
* Note        :
********************************************************************************/

/*******************************************************************************//**
 *
 * \brief Seek service wbmd update processing done here.
 *
 * \param[in]  mRef    Pointer to updated metadata reference.
 *
 * \return None.
 ********************************************************************************/
void sxm_sf_process_wbmd_cut_notificaton(UINT32 cutNotificationType, UINT32 wbmdCutMref) {
    SXMPad pad;
    SXM_WBMD_CUT cut;
    SXMLeague league;
    SXM_WBMD_PROGRAM wbmdProgramEntry;
    UINT32 pid;
    UINT32 wbmdPrgMref = 0, wbmdSegMref = 0;

    /* only act on trigger messages */
    if (cutNotificationType == SXM_WBMD_TYPE_CUT_TRIGGER_SENT) {
        if (sxm_wbmd_cut_extract(wbmdCutMref, &cut) == SXM_E_OK) {
                
            /* get legacy pad */
            memset(&pad, 0, sizeof(pad));
            sxm_retrofit_convert_cut_to_legacy_pad(&cut, &pad);

            /* is it sports pid for sfe enabled league. If yes then it is needed */
            if (ISBITSET(pad.m.valid, SPORTS_LEAGUE_VALID_BIT) && ISBITSET(pad.m.valid, SPORTS_TEAM_VALID_BIT)) {
                if ((sxm_gmd_league_extract(pad.m.leaguebroadcastid, &league) == SXM_E_OK) && (league.sfe)) {

                    /* get program mref corresponsing to cut trigger */
                    sxm_wbmd_get_assoc_info_by_mref(wbmdCutMref, &wbmdPrgMref, &wbmdSegMref);

                    if (sxm_wbmd_pg_for_mref_extract(wbmdPrgMref, &wbmdProgramEntry) == SXM_E_OK) {

                        /* check if program is on active game list */
                        if (sxm_sf_is_game_entry_on_the_list(SXM_GET_MREF_WSID(cut.mRef), &pid)) {

                            /* There is an active game, check it is not the same:*/
                            if (((cut.pid & ~PID_TOGGLE_BIT_MASK) != (pid & ~PID_TOGGLE_BIT_MASK))) {
                                /* New game started, remove old one */
                                sxm_sf_remove_game_from_list(SXM_GET_MREF_WSID(cut.mRef));
                                /* add program for the active game to the list */
                                sxm_sf_add_game_to_list(&wbmdProgramEntry, cut.pid);
                            }
                        } else {
                            /* add program for the active game to the list */
                            sxm_sf_add_game_to_list(&wbmdProgramEntry, cut.pid);
                        }
                    }
                }
            } else {
                /* game ended remove it from league list */
                sxm_sf_remove_game_from_list(SXM_GET_MREF_WSID(cut.mRef));
            }
        }
    }
}

static void sxm_sf_handle_operation_in_progress(UINT8 dispatchState,
                                                SF_OP_STATE serviceState,
                                                int playingState,
                                                SF_OP_STATE newSucessState,
                                                SF_OP_STATE newFailState,
                                                SF_CALLBACK_DETAIL successDetail,
                                                SF_CALLBACK_DETAIL failDetail) {

    if ((GET_NOW_PLAYING_SERVICE(dispatchState) == serviceState) &&
        (GET_NOW_PLAYING_STATE(dispatchState) == playingState)) {
        CHANGE_SERVICE_STATE(newSucessState);
        NOTIFY(SF_OPERATION_REQ_SUCCESS, successDetail, 0);
    } else {
        sxm_sf_handle_now_playing_debounce(newFailState, failDetail);
    }
}

static void sxm_sf_handle_now_playing_debounce(SF_OP_STATE newState, SF_CALLBACK_DETAIL failDetail) {
    nowPlayingDispatchCount++;
    if (nowPlayingDispatchCount == NOW_PLAYING_DISPATCH_COUNT_FOR_FAIL) {
        CHANGE_SERVICE_STATE(newState);
        NOTIFY(SF_OPERATION_REQ_FAIL, failDetail, 0);
    }
}

/*******************************************************************************
*
* Function    :  sxm_sf_process_now_playing_dispatch
*
* Description : This function handles processing sf event dispatches from the module
*
* Parameters  :
*
* Returns     :
*
* Note        :
********************************************************************************/
void sxm_sf_process_sportsflash_event_dispatch(const SXMModuleSportsFlashEventDispatch * pDispatch) {
    SXMFlashStatus fs;

    switch (pDispatch->status) {
        case SPORTS_FLASH_EVENT_NEW:
            /* populate with dispatch data. Purposely hide dispatch structure */
            fs.sid = pDispatch->sid;
            fs.cutMref = pDispatch->cutMref;
            fs.status = pDispatch->status;
            fs.sportsFlashEventId = pDispatch->sportsFlashEventId;
            fs.eventData = pDispatch->eventData;

            if (sxm_sf_list_event_add(&fs)) {
                NOTIFY(SF_SPORTS_FLASH_EVENT_ADDED, SF_DETAIL_NONE, pDispatch->sportsFlashEventId);
            }
            break;
        case SPORTS_FLASH_EVENT_EXPIRED:
            if (sxm_sf_list_event_remove(pDispatch->sportsFlashEventId)) {
                NOTIFY(SF_SPORTS_FLASH_EVENT_REMOVED, SF_DETAIL_NONE, pDispatch->sportsFlashEventId);
            }
            break;
        case SPORTS_FLASH_EVENT_PLAYED:
            if (sxm_sf_list_mark_event_played(pDispatch->sportsFlashEventId)) {
                NOTIFY(SF_SPORTS_FLASH_EVENT_PLAYED, SF_DETAIL_NONE, pDispatch->sportsFlashEventId);
            }
            break;
        default:
            break;
    }
}

/*******************************************************************************
*
* Function    :  sxm_sf_audio_extract_now_playing_sid
*
* Description : This function gets sid for currently playing sf event
*
* Parameters  :
*
* Returns     :
*
* Note        :
********************************************************************************/
int sxm_sf_audio_extract_now_playing_sid(UINT16 *pSid) {
    int rc = SXM_E_OK;

    if (((service.state == SF_PLAY_FLASH_EVENT_OP_IN_PROGRESS) && (service.prevState == SF_PLAY_MODE || service.prevState == SF_PAUSE_MODE)) ||
        (service.state == SF_PLAY_MODE) ||
        (service.state == SF_PAUSE_MODE) ||
        (service.state == SF_PAUSE_OP_IN_PROGRESS)) {
        *pSid = service.lastNowPlayingDispatch.sid;
    } else {
        rc = SXM_E_STATE;
    }

    return rc;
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
static BOOL sxm_sf_send_message(SF_MSG_TYPE msgType, const void *msgData, uint msgSize) {
    return sxm_hla_audio_send_any_message(HLA_SF_SPECIFIC, msgType, msgData, msgSize, FALSE);
}

/*******************************************************************************
*
* Function    :  sxm_sf_notify_chan_unavailable
*
* Description :  Notifiy sf service that currently playing sf channel is unavailable
*
* Parameters  :
*
* Returns     :
********************************************************************************/
void sxm_sf_notify_chan_unavailable(UINT16 sid) {
    sxm_sf_send_message(SF_CHAN_UNAVAILABLE, &sid, sizeof(sid));
}

#if (SF_DEBUG_ON)

static char * sxm_sf_state_to_string(SF_OP_STATE state) {
#define CASE_CONST_STR(constant) case constant: return #constant
    switch (state) {
        CASE_CONST_STR(SF_SERVICE_NOT_CONFIGURED);
        CASE_CONST_STR(SF_IN_IDLE_MODE);
        CASE_CONST_STR(SF_PLAY_FLASH_EVENT_OP_IN_PROGRESS);
        CASE_CONST_STR(SF_STOP_FLASH_EVENT_OP_IN_PROGRESS);
        CASE_CONST_STR(SF_ABORT_FLASH_EVENT_OP_IN_PROGRESS);
        CASE_CONST_STR(SF_PLAY_MODE);
        CASE_CONST_STR(SF_PAUSE_MODE);
        CASE_CONST_STR(SF_PLAYBACK_TIMER_EXPIRED_CHANNEL_TUNE_IN_PROGRESS);
        CASE_CONST_STR(SF_LIVE_OP_IN_PROGRESS);
        CASE_CONST_STR(SF_PLAY_OP_IN_PROGRESS);
        CASE_CONST_STR(SF_PAUSE_OP_IN_PROGRESS);
        CASE_CONST_STR(SF_NEXT_OP_IN_PROGRESS);
        CASE_CONST_STR(SF_PREV_OP_IN_PROGRESS);
        CASE_CONST_STR(SF_JUMP_TO_START_OP_IN_PROGRESS);
        CASE_CONST_STR(SF_JUMP_TO_TIME_OFFSET_OP_IN_PROGRESS);
        CASE_CONST_STR(SF_JUMP_NEXT_RESUME_OP_IN_PROGRESS);
        CASE_CONST_STR(SF_JUMP_PREV_RESUME_OP_IN_PROGRESS);
        CASE_CONST_STR(SF_JUMP_TO_START_RESUME_OP_IN_PROGRESS);
        CASE_CONST_STR(SF_JUMP_TO_TIME_OFFSET_RESUME_OP_IN_PROGRESS);
        CASE_CONST_STR(SF_SUSPENDED_CH_UNAVAILABLE_MODE);
        default:return "Unexpected sf state!";
    }
}
#endif

static void debug_show_new_sf_state(void) {
#if SF_DEBUG_ON
    sxm_printf(">>>>>>>>>>>>>>>>> Prev SF state = %s New SF state = %s\n", sxm_sf_state_to_string(service.prevState), sxm_sf_state_to_string(service.state));
#endif
}


#endif /* SXM_USE_GEN8 */

