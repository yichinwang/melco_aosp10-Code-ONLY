/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************//**
 * \file sxm_gz8.c
 * \author David Franklin
 * \date 6/4/2018
 *
 * Implementation file for game zone service in Gen8.
 ******************************************************************************/

#include "sxm_build.h"

#if (SXM_USE_GEN8)

#include "sxm_sxi8.h"
#include "sxm_gz8_defs.h"
#include "sxm_gz8_incl.h"
#include <util/sxm_callback_incl.h>
#include "sxm_audio8.h"
#include <util/sxm_common_internal.h>
#include <audio8/sxm_hla_audio8_incl.h>
#include <util/sxm_noname_internal.h>
#include <util/sxm_retrofit.h>
#include "sxm_wbmd.h"

/* indexes for saving Home and Visitor team IDs */
#define SXM_AWAY_TEAM_IDX       0
#define SXM_HOME_TEAM_IDX       1

/* entry for active game */
typedef struct gameEntryStruct {
    /* game data */
    UINT32 pid;
    UINT16 sid;
    SXMPadMeta gameData;
    struct gameEntryStruct *pNext;
} GAME_ENTRY_STRUCT;

/* Entry for league list */
typedef struct {
    SXMLeague league;
    uint activeGameCount;
    GAME_ENTRY_STRUCT *pGame;
} LEAGUE_ENTRY_STRUCT;

typedef struct {
    UINT16 teamsCount;
    UINT32 *pTeams;
} TEAMS_INFO_STRUCT;

/* Game Zone service structure */
typedef struct
{
    /* Games list */
    GAME_ENTRY_STRUCT *pGames;

    /* Teams list */
    TEAMS_INFO_STRUCT teamInfo;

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
static BOOL sxm_gz_remove_game_from_list(UINT16 sid);
static void sxm_gz_process_sports_league_table_update(void);
static void sxm_gz_process_sports_team_table_update(void);
static void sxm_gz_add_game_to_list(UINT16 sid, UINT32 pid);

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
 * This function starts Game Zone service.
 *
 * \param[in] callback  Pointer to callback function which will get called when application
 *                      need to be notified by the service.
 *
 * \retval  SXM_E_OK    on successful start error code otherwise
 * \retval  SXM_E_NOMEM No memory available to start the service
 *
 * \note                A part of HLA initialization procedure
 *                      Executed under exclusive lock. Must be free of other HLA locks.
 *
 ********************************************************************************/
int sxm_gz_start(void(*callback)(int, int)) {

    int rc = SXM_E_NOMEM;

    /* initialize service memory */
    memset(&service, 0, sizeof(service));
    if (sxm_mutex_init(&service.dataMutex, SXM_MUTEX_TYPE_RECURSIVE) == 0) {

        service.appCallback = callback;
        DATA_LOCK();
        service.appCallbackEnabled = TRUE;
        DATA_UNLOCK();
        rc = SXM_E_OK;
    }

    return rc;
}

/*******************************************************************************
 *
 * This function stops Game Zone service and frees up its resources.
 *
 * \note                A part of HLA initialization procedure
 *                      Executed under exclusive lock. Must be free of other HLA locks.
 *
 ********************************************************************************/
void sxm_gz_stop(void) {

    /* free up teams list */
    if (service.teamInfo.pTeams != NULL) {
        sxe_free(service.teamInfo.pTeams);
    }

    /* free up games list */
    sxm_gz_free_games_list(service.pGames);

    DATA_LOCK();
    service.appCallbackEnabled = FALSE;
    DATA_UNLOCK();
    /* free up mutex */
    sxm_mutex_destroy(&service.dataMutex);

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
        DATA_LOCK();
        service.appCallbackEnabled = enable;
        DATA_UNLOCK();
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
        if (service.teamInfo.pTeams != NULL) {
            sxe_free(service.teamInfo.pTeams);
        }
        if (pTeamsList != NULL) {
            if ((service.teamInfo.pTeams = (UINT32*)sxe_malloc(sizeof(UINT32) * teamsCount)) != NULL) {
                memcpy(service.teamInfo.pTeams, pTeamsList, teamsCount * sizeof(UINT32));
                service.teamInfo.teamsCount = teamsCount;
            } else {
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
 * This function frees sports game list memory.
 *
 * \param[out]  pGames  Pointer to start of games array.
 *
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
 * GZ service processing done here.
 *
 * \param[in] msgType   Type of message (GZ_LEAGUE_TABLE_OTA_UPDATE or GZ_TEAM_TABLE_OTA_UPDATE
 * \param[in] msgData   Message data (not used)
 * \param[in] msgSize   Message data size (not used)
 *

 * \note          Executed in the context of HLA service thread, all private data
 *                are valid and HLA is running for sure. No extra checks
 *                needed here and in the callees.
 *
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
* This function check if game is on active game list.
*
* \param[in]  sid   sid for the game
* \param[out] pPid  Pointer to program identifier which gets populated if game is found
*
* \retval TRUE      game is on the list
* \retval FALSE     game is not on the list
*
********************************************************************************/
static BOOL sxm_gz_is_game_entry_on_the_list(UINT16 sid, UINT32 *pPid) {
    BOOL entryFound = FALSE;
    GAME_ENTRY_STRUCT *pGameList = service.pGames;

    while (pGameList) {

        if (pGameList->sid == sid) {
            *pPid = pGameList->pid;
            entryFound = TRUE;
            break;
        }

        pGameList = pGameList->pNext;
    }
    return entryFound;
}


/*******************************************************************************//**
 *
 * \brief Check for active games that include teams in the GZ list.
 *
 * \param[in]  cutNotificationType    Trigger type from module.
 * \param[in]  wbmdCutMref            Trigger Mref from module.
 *
 ********************************************************************************/
void sxm_gz_process_wbmd_cut_notificaton(UINT32 cutNotificationType, UINT32 wbmdCutMref) {
    SXMPad pad;
    SXM_WBMD_CUT cut;
    SXMLeague league;
    UINT32 pid = 0;
    UINT16 sid;

    /* only act on trigger messages */
    if (cutNotificationType == SXM_WBMD_TYPE_CUT_TRIGGER_SENT) {
        if (sxm_wbmd_cut_extract(wbmdCutMref, &cut) == SXM_E_OK) {
            if ((cut.valid & SXM_WBMD_CUT_PID_VALID) != 0) {
                
                /* get lagacy pad data */
                memset(&pad, 0, sizeof(pad));
                sxm_retrofit_convert_cut_to_legacy_pad(&cut, &pad);

                sid = SXM_GET_MREF_WSID(cut.mRef);

                /* is it sports pid for gz enabled league. If yes then it is needed */
                if (ISBITSET(pad.m.valid, SPORTS_LEAGUE_VALID_BIT) && ISBITSET(pad.m.valid, SPORTS_TEAM_VALID_BIT)) {
                    if (sxm_gmd_league_extract(pad.m.leaguebroadcastid, &league) == SXM_E_OK) {
                        /* check if program is on active game list */
                        if (sxm_gz_is_game_entry_on_the_list(sid, &pid)) {

                            /* There is an active game, check it is not the same:*/
                            if (((cut.pid & ~PID_TOGGLE_BIT_MASK) != (pid & ~PID_TOGGLE_BIT_MASK))) {
                                /* New game started, remove old one */
                                sxm_gz_remove_game_from_list(sid);
                                /* add program for the active game to the list */
                                sxm_gz_add_game_to_list(sid, cut.pid);
                            }
                        }
                        else {
                            /* add program for the active game to the list */
                            sxm_gz_add_game_to_list(sid, cut.pid);
                        }
                    }
                }
                else {
                    /* game ended remove it from league list */
                    sxm_gz_remove_game_from_list(sid);
                }
            }
        }
    }
}

/*******************************************************************************
*
* Checks if playing teams are included in provided teams list.
*
* \param[in]  team1     First playing team to search for in the team list
* \param[in]  team2     Second playing team to search for in the team list
* \param[in]  league    Sports League for team1 and team2
*
* \retval  TRUE         One or both teams and league found in the configured team list
* \retval  FALSE        Either the league or both teams not found
* 
********************************************************************************/
static BOOL sxm_gz_are_teams_in_confugured_team_list(UINT16 team1, UINT16 team2, UINT8 league) {
    int i;
    BOOL result = FALSE;
    UINT16 configTeam;
    UINT8 configLeague;

    if (service.teamInfo.pTeams != NULL) {
        for (i = 0; i < service.teamInfo.teamsCount; i++) {

            configTeam = GET_TEAM_ID(service.teamInfo.pTeams[i]);
            configLeague = GET_LEAGUE_ID(service.teamInfo.pTeams[i]);

            if ((league == configLeague) &&
                ((team1 == configTeam) || (team2 == configTeam))) {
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
 * This function adds new game to the active game list.
 *
 * \param[in] sid   sid value.
 * \param[in] pid   Program ID containing game-type information
 *
 ********************************************************************************/
static void sxm_gz_add_game_to_list(UINT16 sid, UINT32 pid) {

    GAME_ENTRY_STRUCT *pNewGameEntry, *pCurGameEntry;
    SXMPad pad;

    memset(&pad, 0, sizeof(pad));
    if (sxm_retrofit_extract_pad_for_sid(sid, &pad) == SXM_E_OK) {

        /* allocate new entry */
        pNewGameEntry = (GAME_ENTRY_STRUCT *)sxe_malloc(sizeof(GAME_ENTRY_STRUCT));

        if (pNewGameEntry != NULL) {
            DATA_LOCK();

            /* populate new entry */
            pNewGameEntry->pid = pid;
            pNewGameEntry->sid = sid;
            pNewGameEntry->pNext = NULL;

            memcpy(&pNewGameEntry->gameData, &pad.m, sizeof(pad.m));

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

            if (sxm_gz_are_teams_in_confugured_team_list((UINT16)pNewGameEntry->gameData.teambroadcastid[SXM_HOME_TEAM_IDX],
                                                         (UINT16)pNewGameEntry->gameData.teambroadcastid[SXM_AWAY_TEAM_IDX],
                                                         pNewGameEntry->gameData.leaguebroadcastid) == TRUE) {
                /* inform application */
                NOTIFY(GZ_ENTRY_ADDED, pNewGameEntry->gameData.leaguebroadcastid);
            }

            DATA_UNLOCK();
        }
    }
}

/*******************************************************************************
 *
 * This function removes a game from the active game list based on SID.
 *
 * The list of games is searched for a game on the desired SID. If found then that
 * game is removed from the list. If either team playing in the selected game is
 * in a user-selected GZ team then a notification is sent to the user.
 *
 * \param[in]  sid      Service identifier for game being removed from the list.
 *
 * \retval  TRUE        Game found for the given sid.
 * \retval  FALSE       Game not found for the given sid.
 *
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

        if (sxm_gz_are_teams_in_confugured_team_list((UINT16)pEntry->gameData.teambroadcastid[SXM_HOME_TEAM_IDX], 
                                                     (UINT16)pEntry->gameData.teambroadcastid[SXM_AWAY_TEAM_IDX], 
                                                     pEntry->gameData.leaguebroadcastid) == TRUE) {
            /* inform application */
            NOTIFY(GZ_ENTRY_REMOVED, (int)pEntry->gameData.leaguebroadcastid);
        }
        sxe_free(pEntry);
    }
    DATA_UNLOCK();

    return found;
}

/*******************************************************************************
 *
 * Notify the user when there is a sports league table update.
 *
 ********************************************************************************/
static void sxm_gz_process_sports_league_table_update(void) {

    NOTIFY(GZ_SPORTS_LEAGUE_INFO_UPDATE_OTA);
}

/*******************************************************************************
 *
 * Notify the user when there is a sports team table update.
 *
 ********************************************************************************/
static void sxm_gz_process_sports_team_table_update(void) {

    NOTIFY(GZ_SPORTS_TEAM_INFO_UPDATE_OTA);
}

/*******************************************************************************
 *
 * This function informs application that GZ change occured.
 *
 * \param[in]  status   Data to pass from the calling function to the user.
 *
 ********************************************************************************/
static void sxm_gz_req_app_callback(uint status) {
    BOOL appCallbackEnabled;
    DATA_LOCK();
    appCallbackEnabled = service.appCallbackEnabled;
    DATA_UNLOCK();

    /* if callbacks enabled pass on to callback service */
    if (appCallbackEnabled) {
        sxm_callback_req(service.appCallback, SXM_AUDIO_CALLBACK_GAME_ZONE, status);
    }
}

/*******************************************************************************
 *
 * Begin a GZ extraction.
 *
 * \retval  SXM_E_OK        extractions may begin.
 * \retval  SXM_E_STATE     needed service not running.
 *
 ********************************************************************************/
int sxm_gz_begin(void) {
    int rc = SXM_E_STATE;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        rc = sxm_gmd_table_begin();
    }
    SERVICE_UNLOCK();

    return rc;
}

/*******************************************************************************
 *
 * End a GZ extraction.
 *
 * \retval  SXM_E_OK        Extractions done.
 * \retval  SXM_E_STATE     Service not running.
 *
 ********************************************************************************/
int sxm_gz_end(void) {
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
            if ((sxm_gmd_league_count_extract(pLeagueCount) != SXM_E_OK) || (*pLeagueCount == 0)) {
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
 * \retval SXM_E_FAULT  No data copied; bad pointer provided for pCount
 * \retval SXM_E_NOENT  No entries found in the GZ list for the selected league
 * \retval SXM_E_INVAL  Invalid value provided for leagueId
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
            if ((sxm_gmd_league_count_extract(&league_count) == SXM_E_OK) && (league_count != 0)) {

                if (sxm_gmd_league_id_valid(leagueId) == SXM_E_OK) {

                    /* start count of how many entries are actually retrieved */
                    *pCount = 0;

                    /* get league */
                    if (sxm_gmd_league_extract(leagueId, &league) == SXM_E_OK) {

                        /* get team count */
                        if (sxm_gmd_team_count_extract(&globalTeamCount) == SXM_E_OK) {

                            /* figure out league team count by going through all the teams and checking if it belongs to league */
                            for (i = 0; i < globalTeamCount; i++) {
                                /* get team info */
                                if (sxm_gmd_team_ix_extract(i, &team) == SXM_E_OK) {
                                    /* check if team belongs to league requested */
                                    if (sxm_gmd_team_in_league(&team, leagueId) == SXM_E_OK) {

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
 * \retval SXM_E_INVAL  Value of maxCount is set to 0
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
                    if ((rc = sxm_gmd_league_ix_extract((int)i, &league)) == SXM_E_OK) {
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
 * \retval SXM_E_INVAL  Invalid leagueID
 * \retval SXM_E_NOENT  No Team information found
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
            if ((maxCount > 0) && (sxm_gmd_league_id_valid(leagueId) == SXM_E_OK)) {
 
                /* start count of how many entries are actually retrieved */
                *actCount = 0;

                /* get team count */
                if ((rc = sxm_gmd_team_count_extract(&globalTeamCount)) == SXM_E_OK) {

                    /* populate team info going trough the team list with teams belonging to the league */
                    for (i = 0; (i < globalTeamCount) && (*actCount < maxCount); i++) {

                        /* get team info */
                        if ((rc = sxm_gmd_team_ix_extract(i, &team)) == SXM_E_OK) {
                            /* check if team belongs to league requested */
                            if (sxm_gmd_team_in_league(&team, leagueId) == SXM_E_OK) {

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
                    if ((sxm_gmd_league_ix_extract((int)i, &pInfo[*actCount].league) == SXM_E_OK) &&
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
 * \retval SXM_E_INVAL  No data copied; bad function parameters
 * \retval SXM_E_NOENT  No data copied; sports league list has not been decoded
 *                      yet over the air
 *
 ********************************************************************************/
int sxm_gz_extract_team_info(uint sportsTeamBroadcastId, SXMTeam *pTeamInfo) {

    int rc;
    uint league_count;

    SERVICE_LOCK_SHARED();
    if (IS_SERVICE_RUNNING_OK()) {
        /* make sure have sports league list available */
        if ((sxm_gmd_league_count_extract(&league_count) == SXM_E_OK) && (league_count != 0)) {

            if (pTeamInfo != NULL) {
                rc = sxm_gmd_team_extract(GET_TEAM_ID(sportsTeamBroadcastId), GET_LEAGUE_ID(sportsTeamBroadcastId), pTeamInfo);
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

                    if (sxm_gmd_league_extract(leagueId, &league) == SXM_E_OK) {

                        DATA_LOCK();

                        /* loop through the list copying data */
                        for (pCurEntry = service.pGames; pCurEntry != NULL; pCurEntry = pCurEntry->pNext) {

                            if ((pCurEntry->gameData.leaguebroadcastid == leagueId) &&
                                (sxm_gz_are_teams_in_confugured_team_list((UINT16)pCurEntry->gameData.teambroadcastid[SXM_HOME_TEAM_IDX], 
                                                                          (UINT16)pCurEntry->gameData.teambroadcastid[SXM_AWAY_TEAM_IDX], 
                                                                          pCurEntry->gameData.leaguebroadcastid) == TRUE)) {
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
    UINT32 broadcastID;
    GAME_ENTRY_STRUCT *pCurEntry;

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

                if (sxm_gmd_league_extract(leagueId, &league) == SXM_E_OK) {
                    DATA_LOCK();

                    /* loop through the list copying data */
                    for (pCurEntry = service.pGames; 
                        (pCurEntry != NULL) && (*actCount < maxCount); 
                        pCurEntry = pCurEntry->pNext) {

                        if ((pCurEntry->gameData.leaguebroadcastid == leagueId) &&
                            (sxm_gz_are_teams_in_confugured_team_list((UINT16)pCurEntry->gameData.teambroadcastid[SXM_HOME_TEAM_IDX], 
                                                                      (UINT16)pCurEntry->gameData.teambroadcastid[SXM_AWAY_TEAM_IDX], 
                                                                      pCurEntry->gameData.leaguebroadcastid) == TRUE)) {
                            /* get game data */
                            (pInfo + *actCount)->sid = pCurEntry->sid;
                            sxm_wbmd_ch_entry_extract_channel_value(pCurEntry->sid, &(pInfo + *actCount)->chanID);
                            (pInfo + *actCount)->sportsTeamBroadcastBias = pCurEntry->gameData.teambroadcastbias;
                            broadcastID = (UINT32)((UINT32)(pCurEntry->gameData.leaguebroadcastid << SPORTS_LEAGUE_ID_SHIFT) |
                                                   pCurEntry->gameData.teambroadcastid[SXM_HOME_TEAM_IDX]);
                            (pInfo + *actCount)->sportsTeamBroadcastIds[SXM_HOME_TEAM_IDX] = broadcastID;
                            broadcastID = (UINT32)((UINT32)(pCurEntry->gameData.leaguebroadcastid << SPORTS_LEAGUE_ID_SHIFT) |
                                                   pCurEntry->gameData.teambroadcastid[SXM_AWAY_TEAM_IDX]);
                            (pInfo + *actCount)->sportsTeamBroadcastIds[SXM_AWAY_TEAM_IDX] = broadcastID;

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

/*******************************************************************************
 *
 * Notify GZ service that sports league table update was received over the air.
 *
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
 * Notify GZ service that sports team table update was received over the air.
 *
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
* Sends a service-specific message
*
* \param[in] msgType    The message type to be sent
* \param[in] msgData    Pointer to message data
* \param[in] msgSize    Message data size in bytes
*
* \retval  TRUE         Message sent
* \retval  FALSE        Message failed to send
*
********************************************************************************/
static BOOL sxm_gz_send_message(GZ_MSG_TYPE msgType, const void *msgData, uint msgSize)
{
    return sxm_hla_audio_send_any_message(HLA_GZ_SPECIFIC, msgType, msgData, msgSize, FALSE);
}

#endif /* SXM_USE_GEN8 */
