/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_gz.c
 * \author Eugene Lopatukhin
 * \date 11/20/2013
 *
 * Implementation file for game zone service
 ******************************************************************************/
#include "sxm_build.h"

#if (!SXM_USE_GEN8)

#include "sxm_sxi.h"
#include "sxm_gz_defs.h"
#include "sxm_gz_incl.h"
#include <util/sxm_callback_incl.h>
#include "sxm_audio.h"
#include <util/sxm_noname_internal.h>
#include <util/sxm_common_internal.h>
#include <audio/sxm_hla_audio_incl.h>


/* entry for active game */
typedef struct gameEntryStruct {
    /* game data */
    UINT32 pid;
    UINT16 sid;
    UINT16 chanID;
    UINT8 sportsTeamBroadcastBias;
    UINT8 sportsLeagueBroadcastId;
    uint sportsTeamBroadcastIds[SXI_SPORT_TEAM_BROADCAST_ID_MAX];
    struct gameEntryStruct *pNext;
} GAME_ENTRY_STRUCT;

/* Entry for league list */
typedef struct {
    SXMLeague league;
    uint activeGameCount;
    GAME_ENTRY_STRUCT *pGame;
} LEAGUE_ENTRY_STRUCT;

/* Game Zone service structure */
typedef struct
{
    /* Games list */
    GAME_ENTRY_STRUCT *pGames;

    /* Teams list */
    UINT32 *pTeams;

    /* Teams count */
    UINT16 teamsCount;

    /* protection from multiple tread simultaneous data access */
    SXMMutex_t dataMutex;

    /* controls if application callbacks are turned on */
    BOOL appCallbackEnabled;

    /* notification callback registered by application */
    void(*appCallback)(int, int);

} GZ_SERVICE_STRUCT;


/* private data */

/* gz service attributes */
static GZ_SERVICE_STRUCT service;


/* GZ service message types */
typedef enum {
    /* internal requests */
    GZ_LEAGUE_TABLE_OTA_UPDATE,
    GZ_TEAM_TABLE_OTA_UPDATE,
} GZ_MSG_TYPE;

/* Helper macros for sending messages to the service
   1. GZ_SEND(msg, var) to send a service specific message with data from 'var'
   2. GZ_SEND(msg) to send a service specific message with no data
*/
#define GZ_SEND(...) sxm_gz_send_message( \
    HLA_MSG_ARG_TYPE(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_PTR(__VA_ARGS__), \
    HLA_MSG_ARG_DATA_SIZE(__VA_ARGS__))

static BOOL sxm_gz_send_message(GZ_MSG_TYPE msgType, const void *msgData, uint msgSize);

/* private functions */
static void sxm_gz_free_games_list(GAME_ENTRY_STRUCT *pGames);
static void sxm_gz_update_active_game_list(const SXMPad *pPad, UINT16 sid, UINT16 cid);
static void sxm_gz_add_game_to_list(const SXMPad *pPad, UINT16 sid, UINT16 cid);
static BOOL sxm_gz_remove_game_from_list(UINT16 sid);
static BOOL sxm_gz_are_teams_in_list(const uint *pTeams);
static void sxm_gz_process_sports_league_table_update(void);
static void sxm_gz_process_sports_team_table_update(void);

static BOOL sxm_gz_is_sid_on_list(UINT16 sid, UINT8 *pSportsLeagueBroadcastId, UINT32 *pPid);

static void sxm_gz_req_app_callback(uint status);

/* Private macros */
#define DATA_LOCK() sxm_mutex_lock(&service.dataMutex)
#define DATA_UNLOCK() sxm_mutex_unlock(&service.dataMutex)

#define ARG_TYPE(...) EXPAND(GET_ARG_1(__VA_ARGS__))
#define ARG_LEAGUE(...) EXPAND(GET_ARG_2(__VA_ARGS__,0))

#define NOTIFY_APP(t,l) sxm_gz_req_app_callback(SET_GZ_CALLBACK_STATUS(t,l))
#define NOTIFY(...) EXPAND(NOTIFY_APP(ARG_TYPE(__VA_ARGS__),ARG_LEAGUE(__VA_ARGS__)))

/*******************************************************************************
 *
 * Function    :  sxm_gz_start
 *
 * Description :  This function starts Game Zone service.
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
int sxm_gz_start(void(*callback)(int, int)) {

    int rc = SXM_E_NOMEM;

    /* initialize service memory */
    memset(&service, 0, sizeof(service));

    /* create data protection mutex (recursive) */
    if (sxm_mutex_init(&service.dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == SXM_EPAL_OK) {

        service.appCallback = callback;
        service.appCallbackEnabled = TRUE;
        rc = SXM_E_OK;
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_gz_stop
 *
 * Description :  This function stops Game Zone service and frees up its resources.
 *
 * Parameters  :
 *
 * Returns     :
 *             :
 *
 * Note        :  A part of HLA termination procedure.
 *             :  Executed under exclusive lock. Must be free of other HLA locks.
 ********************************************************************************/
void sxm_gz_stop(void) {

    /* free up teams list */
    if (service.pTeams != NULL) {
        sxe_free(service.pTeams);
    }

    /* free up games list */
    sxm_gz_free_games_list(service.pGames);

    /* free up mutex */
    sxm_mutex_destroy(&service.dataMutex);

    /* inform app service is stopped */
    NOTIFY(GZ_SERVICE_STOPPED);
    service.appCallbackEnabled = FALSE;
}

/*******************************************************************************//**
 *
 * \brief Enables/disables application level callbacks
 *
 * Provides ability to turn on/off application level callbacks. The service will
 * continue to run even if application callbacks are disabled. This is used to
 * save CPU cycles where application may be in mode where callbacks for a particular
 * service are not needed. Internally to the service it will eliminate additional
 * context switches associated with performing callback.
 *
 * \param[in] enable  TRUE service callbacks are enabled and FALSE otherwise
 *
 ********************************************************************************/
void sxm_gz_application_callback_enable(BOOL enable) {

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        service.appCallbackEnabled = enable;
    }
    SERVICE_UNLOCK();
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
int sxm_gz_configure(UINT16 teamsCount, const UINT32 *pTeamsList)
{
    int rc = SXM_E_OK;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        DATA_LOCK();
        if (service.pTeams != NULL) {
            sxe_free(service.pTeams);
        }
        if (pTeamsList != NULL) {
            if ((service.pTeams = (UINT32*)sxe_malloc(sizeof(UINT32) * teamsCount)) != NULL) {
                memcpy(service.pTeams, pTeamsList, teamsCount * sizeof(UINT32));
                service.teamsCount = teamsCount;
            } else {
                rc = SXM_E_NOMEM;
            }
        } else {
            // Reset to monitor all teams
            service.pTeams = NULL;
            service.teamsCount = 0;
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
 * Function    :  sxm_gz_are_teams_in_list
 *
 * Description :  Checks if playing teams are included in provided teams list.
 *
 * Parameters  :
 *          1  :  pTeams = pointer to teams checked for.
 *
 * Returns     :  TRUE on success and FALSE otherwise
 *
 * Note        :
 ********************************************************************************/
static BOOL sxm_gz_are_teams_in_list(const uint *pTeams) {
    int i;
    BOOL result = FALSE;

    if (service.pTeams != NULL) {
        for (i = 0; i < service.teamsCount; i++) {
            if ((pTeams[0] == service.pTeams[i]) ||
                (pTeams[1] == service.pTeams[i])) {
                result = TRUE;
                break;
            }
        }
    } else {
        /* Service  was not configured yet. Monitoring all teams. */
        result = TRUE;
    }

    return result;
}

/*******************************************************************************
 *
 * Function    :  sxm_gz_free_games_list
 *
 * Description :  This function frees sports game list memory.
 *
 * Parameters  :
 *          1  :  pGames = pointer to start of games array.
 *
 * Returns     :
 *             :
 * Note        :
 ********************************************************************************/
static void sxm_gz_free_games_list(GAME_ENTRY_STRUCT *pGames) {
    GAME_ENTRY_STRUCT *pNext = pGames;

    while (pNext != NULL) {
        pNext = pGames->pNext;
        sxe_free(pGames);
        pGames = pNext;
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_gz_process
 *
 * Description :  GZ service processing done here.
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
void sxm_gz_process(uint msgType, const void * msgData, uint msgSize) {

    UNUSED_VAR(msgData);
    UNUSED_VAR(msgSize);

    switch(msgType) {
        case GZ_LEAGUE_TABLE_OTA_UPDATE:
            sxm_gz_process_sports_league_table_update();
            break;
        case GZ_TEAM_TABLE_OTA_UPDATE:
            sxm_gz_process_sports_team_table_update();
            break;
        default:
            break;
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_gz_process_metada_ind
 *
 * Description :  This function is used to process MetadataInd message.
 *
 * Parameters  :
 *          1  :  ind = pointer to parsed indication
 * Returns     :
 *
 * Note        :  Executed in HLA threrad context. The service is running for sure.
 ********************************************************************************/
void sxm_gz_process_metada_ind(const MetadataInd * ind) {

    sxm_gz_update_active_game_list(&ind->p, ind->sid, ind->id);
}

/*******************************************************************************
 *
 * Function    :  sxm_gz_process_chan_info_ind
 *
 * Description :  This function is used to process ChanInfoInd message.
 *
 * Parameters  :
 *          1  :  ind = pointer to parsed indication
 * Returns     :
 *
 * Note        :  Executed in HLA threrad context. The service is running for sure.
 ********************************************************************************/
void sxm_gz_process_chan_info_ind(const ChanInfoInd * ind) {

    if (ind->code == IC_DELETE) {

        // Remove game from list
        sxm_gz_remove_game_from_list(ind->sid);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_gz_update_active_game_list
 *
 * Description :  This function updates active game list based on metadata information.
 *
 * Parameters  :
 *          1  :  pPad = pointer to structure which is contains pad information.
 *          2  :  cid = channel identifier for pad data
 *          3  :  sid = service identifier for pad data
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_gz_update_active_game_list(const SXMPad *pPad, UINT16 sid, UINT16 cid) {

    UINT8 sportsLeagueBroadcastId;
    UINT32 pid;

    /* check if sports league and team was received */
    if (ISBITSET(pPad->m.valid, SPORTS_LEAGUE_VALID_BIT) && ISBITSET(pPad->m.valid, SPORTS_TEAM_VALID_BIT)) {

        /* Check there is no active game on the channel */
        if (sxm_gz_is_sid_on_list(sid, &sportsLeagueBroadcastId, &pid)) {

            // There is an active game, check it is not the same:
            if (((pPad->pid & ~SXI_PID_TOGGLE_BIT_MASK) != (pid & ~SXI_PID_TOGGLE_BIT_MASK))) {

                // New game started, remove old one
                sxm_gz_remove_game_from_list(sid);
            } else {
                /* Already in list. Do nothing. */
                return;
            }
        }

        // Add game to list
        sxm_gz_add_game_to_list(pPad, sid, cid);
    } else {

        /* determine if game just ended.  If it did remove it. */
        if (sxm_gz_is_sid_on_list(sid, &sportsLeagueBroadcastId, &pid)) {

            /* game ended remove it from league list */
            sxm_gz_remove_game_from_list(sid);
        }
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_gz_is_sid_on_list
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
static BOOL sxm_gz_is_sid_on_list(UINT16 sid, UINT8 *pSportsLeagueBroadcastId, UINT32 *pPid) {

    BOOL rc = FALSE;
    GAME_ENTRY_STRUCT *pEntry;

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
 * Function    :  sxm_gz_add_game_to_list
 *
 * Description :  This function adds new game to the active game list.
 *
 * Parameters  :
 *          1  :  pPad = pointer to metadata information for the game being added.
 *          2  :  cid =  channel identifier
 *          3  :  sid =  service identifier
 *
 * Returns     :   None
 *
 * Note        :
 ********************************************************************************/
static void sxm_gz_add_game_to_list(const SXMPad *pPad, UINT16 sid, UINT16 cid) {

    GAME_ENTRY_STRUCT *pNewGameEntry, *pCurGameEntry;

    /* allocate new entry */
    pNewGameEntry = (GAME_ENTRY_STRUCT *)sxe_malloc(sizeof(GAME_ENTRY_STRUCT));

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

        if (sxm_gz_are_teams_in_list(pPad->m.teambroadcastid) == TRUE) {
            /* inform application */
            NOTIFY(GZ_ENTRY_ADDED, pPad->m.leaguebroadcastid);
        }
        DATA_UNLOCK();
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_gz_remove_game_from_list
 *
 * Description :  This function adds new game to the active game list.
 *
 * Parameters  :
 *          1  :  sid = service identifier for game being removed from the list.
 *
 * Returns     :  TRUE if any team of removed game is included to teams list.
 *
 * Note        :
 ********************************************************************************/
static BOOL sxm_gz_remove_game_from_list(UINT16 sid) {

    BOOL found = FALSE;
    GAME_ENTRY_STRUCT *pPrev = NULL, *pEntry;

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

        if (sxm_gz_are_teams_in_list(pEntry->sportsTeamBroadcastIds) == TRUE) {
            /* inform application */
            NOTIFY(GZ_ENTRY_REMOVED, pEntry->sportsLeagueBroadcastId);
        }
        sxe_free(pEntry);
    }
    DATA_UNLOCK();

    return found;
}

/*******************************************************************************
 *
 * Function    :  sxm_gz_process_sports_league_table_update
 *
 * Description :  This function handles sports league table update.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_gz_process_sports_league_table_update(void) {

    NOTIFY(GZ_SPORTS_LEAGUE_INFO_UPDATE_OTA);
}

/*******************************************************************************
 *
 * Function    :  sxm_gz_process_sports_team_table_update
 *
 * Description :  This function handles sports team table update.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_gz_process_sports_team_table_update(void) {

    NOTIFY(GZ_SPORTS_TEAM_INFO_UPDATE_OTA);
}

/*******************************************************************************
 *
 * Function    :  sxm_gz_req_app_callback
 *
 * Description :  This function informs application that GZ change occured.
 *
 * Parameters  :
 *          1  :  listChangeType = type of callback
 *          2  :  sportsLeagueBroadcastId = id for league
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
static void sxm_gz_req_app_callback(uint status) {

    /* if callbacks enabled pass on to callback service */
    if (service.appCallbackEnabled) {
        sxm_callback_req(service.appCallback, SXM_AUDIO_CALLBACK_GAME_ZONE, status);
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_gz_begin
 *
 * Description :  This function begins a GZ extraction.
 *
 * Parameters  :
 *
 * Returns     :    SXM_E_OK - extractions may begin.
 *                  SXM_E_STATE - needed service not running.
 *
 * Note        :
 ********************************************************************************/
int sxm_gz_begin(void) {
    int rc = SXM_E_STATE;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        rc = sxm_sxi_global_table_begin();
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_gz_end
 *
 * Description :  This function ends a GZ extraction.
 *
 * Parameters  :
 *
 * Returns     :    SXM_E_OK - extractions done.
 *                  SXM_E_STATE - needed service not running.
 *
 * Note        :
 ********************************************************************************/
int sxm_gz_end(void) {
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
 * \brief Populates actual league count
 * 
 * Provides current league count information.
 *
 * \param[out] pLeagueCount  pointer to league count which will be populated with actual
 *                           count
 * 
 * \retval SXM_E_OK     League data copied
 * \retval SXM_E_STATE  No data copied; service not running ok
 * \retval SXM_E_FAULT  No data copied; bad function parameters
 * \retval SXM_E_NOENT  No data copied; sports league list has not been decoded
 *                      yet over the air
 *
 ********************************************************************************/
int sxm_gz_extract_league_count(uint *pLeagueCount) {

    int rc = SXM_E_OK;

    /* validate args */
    if (pLeagueCount != NULL) {

        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK()) {
            if ((sxm_sxi_global_league_count(pLeagueCount) != SXM_E_OK) || (*pLeagueCount == 0)) {
                rc = SXM_E_NOENT;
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
 * \brief Populates actual team count for league
 * 
 * Provides current team count information for a specific league.
 *
 * \param[out] pCount    pointer to team count which will be populated with actual
 *                       count
 * \param[in]  leagueId  idetifies league to teams to be retrieved
 * 
 * \retval SXM_E_OK     Team data copied
 * \retval SXM_E_STATE  No data copied; service not running ok
 * \retval SXM_E_FAULT  No data copied; bad function parameters
 *
 ********************************************************************************/
int sxm_gz_extract_team_count(int *pCount,  int leagueId) {
    
    int rc = SXM_E_OK;
    SXMTeam team;
    SXMLeague league;
    int i;
    uint league_count;
    int globalTeamCount;

    /* validate args */
    if (pCount != NULL) {

        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK()) {
            if ((sxm_sxi_global_league_count(&league_count) == SXM_E_OK) && (league_count != 0)) {

                if (sxm_sxi_global_league_id_valid(leagueId) == SXM_E_OK) {

                    /* start count of how many entries are actually retrieved */
                    *pCount = 0;

                    /* get league */
                    if (sxm_sxi_global_league(leagueId, &league) == SXM_E_OK) {

                        /* get team count */
                        if (sxm_sxi_global_team_count(&globalTeamCount) == SXM_E_OK) {

                            /* figure out league team count by going through all the teams and checking if it belongs to league */
                            for (i = 0; i < globalTeamCount; i++) {
                                /* get team info */
                                if (sxm_sxi_global_team_ix(i, &team) == SXM_E_OK) {
                                    /* check if team belongs to league requested */
                                    if (sxm_is_team_in_league(&team, leagueId) ) {

                                        /* advance team count */
                                        (*pCount)++;
                                    }
                                }
                            }
                        }
                    }

                    if (*pCount == 0) {
                        rc  = SXM_E_NOENT;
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

    } else {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Populates league information
 * 
 * Provides league information.
 *
 * \param[out] pLeagueInfo  pointer to the array of SXMLeague where list data
 *                          will be copied to
 * \param[in]  maxCount     maximum number of entries which can be copied
 * \param[out] actCount     actual number of entries copied
 * 
 * \retval SXM_E_OK     League data copied
 * \retval SXM_E_STATE  No data copied; service not running ok
 * \retval SXM_E_FAULT  No data copied; bad function parameters
 * 
 ********************************************************************************/
int sxm_gz_extract_league_info(SXMLeague *pLeagueInfo, uint maxCount, uint *actCount) {

    int rc = SXM_E_OK;
    SXMLeague league;
    uint i;

    if ((pLeagueInfo != NULL) && (actCount != NULL)) {
        if (maxCount > 0) {

            SERVICE_LOCK_SHARED();
            if (IS_SERVICE_RUNNING_OK()) {

                /* start count of how many entries are actually retrieved */
                *actCount = 0;
                /* populate league info going trough the league list */
                for (i = 0; i < maxCount; i++) {
                    /* get league info */
                    if ((rc = sxm_sxi_global_league_ix((int)i, &league)) == SXM_E_OK) {
                        /* populate league info */
                        memcpy(&pLeagueInfo[*actCount], &league, sizeof(SXMLeague));

                        /* advance league count */
                        (*actCount)++;
                    } else {
                        break;
                    }
                }
            } else {
                rc = SXM_E_STATE;
            }
            SERVICE_UNLOCK();

        } else {
            rc = SXM_E_INVAL;
        }
    } else {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Populates league information
 * 
 * Provides league information.
 *
 * \param[out] pTeamInfo  pointer to the array of SXMTeam where list data will
 *                        be copied to
 * \param[in]  leagueId   league id
 * \param[in]  maxCount   maximum number of entries which can be copied
 * \param[out] actCount   actual number of entries copied
 *
 * \retval SXM_E_OK     Team data copied
 * \retval SXM_E_STATE  No data copied; service not running ok
 * \retval SXM_E_FAULT  No data copied; bad function parameters
 *
 ********************************************************************************/
int sxm_gz_extract_team_info_for_league(SXMTeam *pTeamInfo, int leagueId, int maxCount, int *actCount) {

    int rc = SXM_E_OK;
    int globalTeamCount;
    SXMTeam team;
    int i;

    if ((pTeamInfo != NULL) && (actCount != NULL)) {

        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK()) {
            if ((maxCount > 0) && (sxm_sxi_global_league_id_valid(leagueId) == SXM_E_OK)) {
 
                /* start count of how many entries are actually retrieved */
                *actCount = 0;

                /* get team count */
                if ((rc = sxm_sxi_global_team_count(&globalTeamCount)) == SXM_E_OK) {

                    /* populate team info going trough the team list with teams belonging to the league */
                    for (i = 0; (i < globalTeamCount) && (*actCount < maxCount); i++) {

                        /* get team info */
                        if ((rc = sxm_sxi_global_team_ix(i, &team)) == SXM_E_OK) {
                            /* check if team belongs to league requested */
                            if (sxm_is_team_in_league(&team, leagueId)) {

                                /* populate team info */
                                memcpy(&pTeamInfo[*actCount], &team, sizeof(SXMTeam));

                                /* advance team count */
                                (*actCount)++;
                            }
                        } else {
                            break;
                        }
                    }
                    /* if did no find set error code */
                    if (*actCount == 0) {
                        rc = SXM_E_NOENT;
                    }
                }
            } else {
                rc = SXM_E_INVAL;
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
 * \brief Populates supplied list with actual league information
 * 
 * Provides league information.
 *
 * \param[out] pInfo     pointer to the array of LEAGUE_INFO_STRUCT where list
 *                       data will be copied to
 * \param[in]  maxCount  maximum number of entries which can be copied
 * \param[out] actCount  actual number of entries copied.
 *
 * \retval SXM_E_OK     League data copied
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_INVAL  No data copied; bad function parameters
 * \retval SXM_E_NOENT  No data copied; sports league list has not been decoded
 *                      yet over the air.
 *
 * \note
 * If operation successful SXM_E_OK and actCount populated with number of entries
 * retrieved. Otherwise error code is returned.
 * 
 * \note
 * Important! pGame pointer in  LEAGUE_ENTRY_STRUCT will be set to NULL. This is
 * internal pointer which is not being exposed. Game list will be retrieved by a
 * call to sxm_ir_mngr_extract_game_list function.
 *
 ********************************************************************************/
int sxm_gz_extract_league_list(LEAGUE_INFO_STRUCT *pInfo, uint maxCount, uint *actCount) {

    int rc = SXM_E_OK;
    uint i;

    if ((pInfo != NULL) && (actCount != NULL)) {
        if (maxCount > 0) {

            SERVICE_LOCK_SHARED();
            if (IS_SERVICE_RUNNING_OK()) {

                /* start count of how many entries are actually retrieved */
                *actCount = 0;

                /* populate league info going trough the league list */
                for (i = 0; i < maxCount; i++) {
                    /* get league info */
                    if ((sxm_sxi_global_league_ix((int)i, &pInfo[*actCount].league) == SXM_E_OK) &&
                        (sxm_gz_extract_game_count(pInfo[*actCount].league.id, &pInfo[*actCount].activeGameCount) == SXM_E_OK)) {
                            /* advance league count */
                            (*actCount)++;
                    } else {
                        break;
                    }
                }

            } else {
                rc = SXM_E_STATE;
            }
            SERVICE_UNLOCK();

        } else {
            rc = SXM_E_INVAL;
        }
    } else {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Populates supplied structure with team info
 * 
 * Provides team information.
 *
 * \param[in]  sportsTeamBroadcastId  team broadcast id
 * \param[out] pTeamInfo              pointer to team information structure which
 *                                    will get populated
 * 
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_FAULT  NULL pointer argument
 * \retval SXM_E_INVAL  No data copied; bad function parameters
 * \retval SXM_E_NOENT  No data copied; sports league list has not been decoded
 *                      yet over the air
 *
 ********************************************************************************/
int sxm_gz_extract_team_info(uint sportsTeamBroadcastId, SXMTeam *pTeamInfo) {

    int rc;

    if (pTeamInfo != NULL) {

        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK()) {
            rc = sxm_sxi_global_team(GET_TEAM_ID(sportsTeamBroadcastId), GET_LEAGUE_ID(sportsTeamBroadcastId), pTeamInfo);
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
 * \brief Extracts game count for for specified league
 * 
 * Provides current game count for league id supplied.
 *
 * \param[in]  leagueId    league identifier
 * \param[out] pGameCount  pointer to the array game count which will be populated
 * 
 * \retval SXM_E_OK     League data copied
 * \retval SXM_E_STATE  No data copied; service not running ok
 * \retval SXM_E_FAULT  No data copied; bad function parameters
 * \retval SXM_E_NOENT  No data copied; sports league list has not been decoded
 *                      yet over the air
 *
 ********************************************************************************/
int sxm_gz_extract_game_count(INT32 leagueId, uint *pGameCount) {
    int rc = SXM_E_OK;
    uint league_count;
    GAME_ENTRY_STRUCT *pCurEntry;

    /* validate args */
    if (pGameCount != NULL) {

        SERVICE_LOCK_SHARED();
        if (IS_SERVICE_RUNNING_OK()) {

            if ((sxm_sxi_global_league_count(&league_count) == SXM_E_OK) && (league_count != 0)) {
                if (sxm_sxi_global_league_id_valid(leagueId) == SXM_E_OK) {
                    /* start count of how many entries are actually retrieved */
                    *pGameCount = 0;

                    /* loop through the list copying data */
                    DATA_LOCK();
                    for (pCurEntry = service.pGames; pCurEntry != NULL; pCurEntry = pCurEntry->pNext) {
                        if ((pCurEntry->sportsLeagueBroadcastId == leagueId) &&
                            (sxm_gz_are_teams_in_list(pCurEntry->sportsTeamBroadcastIds) == TRUE)) {
                            (*pGameCount)++;
                        }
                    }
                    DATA_UNLOCK();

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

    } else {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/*******************************************************************************//**
 *
 * \brief Populates supplied list with actual game information for specified league
 * 
 * Provides game information.
 *
 * \param[in]  leagueId  league identifier
 * \param[out] pInfo     pointer to the array of GAME_INFO_STRUCT where list data
 *                       will be copied to
 * \param[in]  maxCount  maximum number of entries which can be copied
 * \param[out] actCount  actual number of entries copied.
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  Service is not started
 * \retval SXM_E_INVAL  No data copied; bad function parameters
 * \retval SXM_E_NOENT  No data copied; sports league list has not been decoded
 *                      yet over the air
 *
 * \note
 * If operation successful SXM_E_OK and actCount populated with number of entries
 * retrieved. Otherwise error code is returned.
 * 
 * \note
 * Important! pNext pointer in GAME_ENTRY_STRUCT will be set to NULL. This is
 * internal pointer which is not being exposed.
 *
 ********************************************************************************/
int sxm_gz_extract_game_list(INT32 leagueId, GAME_INFO_STRUCT *pInfo, uint maxCount, uint *actCount) {

    int rc = SXM_E_OK;
    uint league_count;
    GAME_ENTRY_STRUCT *pCurEntry;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {

        if ((sxm_sxi_global_league_count(&league_count) == SXM_E_OK) && (league_count != 0)) {
            /* validate args */
            if ((pInfo != NULL) && (maxCount > 0) && (actCount != NULL) &&
                (sxm_sxi_global_league_id_valid(leagueId) == SXM_E_OK)) {

                /* start count of how many entries are actually retrieved */
                *actCount = 0;

                DATA_LOCK();

                /* loop through the list copying data */
                for (pCurEntry = service.pGames; (pCurEntry != NULL) && (*actCount < maxCount); pCurEntry = pCurEntry->pNext) {

                    if ((pCurEntry->sportsLeagueBroadcastId == leagueId) &&
                        (sxm_gz_are_teams_in_list(pCurEntry->sportsTeamBroadcastIds) == TRUE)) {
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

/*******************************************************************************
 *
 * Function    :  smx_gz_notify_sports_league_tables_update_ota
 *
 * Description :  This function is used to notify GZ service that sports league table update was
 *                received over the air.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void smx_gz_notify_sports_league_tables_update_ota(void) {

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* message is just a signal payload is don't care */
        GZ_SEND(GZ_LEAGUE_TABLE_OTA_UPDATE);
    }
    SERVICE_UNLOCK();
}

/*******************************************************************************
 *
 * Function    :  smx_gz_notify_sports_team_tables_update_ota
 *
 * Description :  This function is used to notify GZ service that sports team table update was
 *                received over the air.
 *
 * Parameters  :
 *
 * Returns     :
 *
 * Note        :
 ********************************************************************************/
void smx_gz_notify_sports_team_tables_update_ota(void) {

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* message is just a signal payload is don't care */
        GZ_SEND(GZ_TEAM_TABLE_OTA_UPDATE);
    }
    SERVICE_UNLOCK();
}

/*******************************************************************************
*
* Function    :  sxm_gz_send_message
*
* Description :  Sends a service-specific message
*
* Parameters  :  msgType       - message type
*                msgData       - pointer to message data
*                msgSize       - message data size in bytes
*
* Returns     :  Returns TRUE if successful and FALSE otherwise
********************************************************************************/
static BOOL sxm_gz_send_message(GZ_MSG_TYPE msgType, const void *msgData, uint msgSize)
{
    return sxm_hla_audio_send_any_message(HLA_GZ_SPECIFIC, msgType, msgData, msgSize, FALSE);
}

#endif /* !SXM_USE_GEN8 */

