/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_gmd_protocol.c
 * \author David Franklin
 * \date 6/30/2016
 *
 * Implementation of the SiriusXM SDK for Global Metadata tables.
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_GMD

#define DEBUG_TAG "gmd"

#include "sxm_gmd_internal.h"

#if (SXM_USE_GEN8)
#include <sxi8/sxm_sxi8_internal.h>
#include "sxm_sf8_defs.h"
#include <sportsflash8/sxm_sf8_incl.h>
#include <gamezone8/sxm_gz8_incl.h>
#else
#include <sxi/sxm_sxi_internal.h>
#include <tandwnow/sxm_twn_incl.h>
#include "sxm_sf_defs.h"
#include <sportsflash/sxm_sf_incl.h>
#include <gamezone/sxm_gz_incl.h>
#endif

/* Special debug macros */
#define SXM_GMD_LOG_AU_PACKET(_carId, _auSize) \
    DEBUG_PKT("Incoming AU (CARID: %u, Size: %u)", (_carId), (uint)(_auSize))

#define SXM_GMD_LOG_DEFINITION_DATA_COMPLETE(_tid, _tdver) \
    EVENT_PKT("PROCESSED Table Definition (TID: %u, TDVER: %u)", (_tid), (_tdver))

#define SXM_GMD_LOG_TABLE_ENTRY_AU(_auct, _autot, _tid) \
    DEBUG_PKT("Table Entry AU %u/%u (TID: %u)", (_auct), (_autot), (_tid))

#define SXM_GMD_LOG_TABLE_ENTRY_DATA_COMPLETE(_tid, _tdver, _tabver) \
    EVENT_PKT("PROCESSED Table Entry (TID: %d, TDVER: %u, TABVER: %u)", \
              (_tid), (_tdver), (_tabver))

static gmdService *service = NULL;

/** GMD thread attributes */
static const SXMThreadAttrs_t gThreadAttrs = { SXM_GMD_THREAD_NAME, 0U, 0U };

/* current version for each Global table, from Version Table which is part of WBMD service */
static UINT16 nextCityVer = 0xFFFF;
static UINT16 nextTeamVer = 0xFFFF;
static UINT16 nextLeagueVer = 0xFFFF;

static void sxm_gmd_handle_table_def(SXMBitBuff *pkt);
static void sxm_gmd_handle_table_entry(SXMBitBuff *pkt);
static INT32 sxm_gmd_cfile_open(void);
static void sxm_gmd_tab_instance_init(void);
static BOOL sxm_gmd_traffic_table_parse(SXMBitBuff *pkt, gmdTrafficStruct *pData);
static BOOL sxm_gmd_team_table_parse(SXMBitBuff *pkt, gmdTeamStruct *pData);
static BOOL sxm_gmd_league_table_parse(SXMBitBuff *pkt, gmdLeagueStruct *pData);
static BOOL sxm_gmd_preset_table_parse(SXMBitBuff *pkt, gmdPresetStruct *pData);
static void sxm_gmd_msg_thread(void *pData);
static void *sxm_gmd_get_current_table(gmdTIDs type);
static void sxm_gmd_get_current_version(gmdTIDs type, INT32 *version);

/* This mutex protects the persistent data stored in cycle file. 
 * The write operations are always protected. Read operations are only protected if
 * there is a risk of concurrent execution from different threads */
#define DATA_LOCK() sxm_mutex_lock(&(service->service_mutex))
#define DATA_UNLOCK() sxm_mutex_unlock(&(service->service_mutex))

/***********************************************************************************
 * This function determines which slot is current (if any).
 * First the current slot is determined, if any. Then the table versions are checked
 * and the current flag is adjusted as needed. If the current slot changes then a
 * TRUE is returned to indicate a change.
 *
 * \param[in]   ver             Version that Version Table indicates is current.
 * \param[in]   pHdr0           Pointer to slot 0 for given type.
 * \param[in]   pHdr1           Pointer to slot 1 for given type.
 *
 * \retval isChanged            TRUE = Current Table changed, FALSE = Current Table same.
 *
 ***********************************************************************************/
static BOOL sxm_gmd_set_current(UINT16 ver, SXMgmdHeader *pHdr0, SXMgmdHeader *pHdr1) {
    UINT16 currSlot = 0xFFFF;
    BOOL isChanged = FALSE;

    if (service->blockUpdate == (UINT16)0) {
        /* determine which slot is current */
        if ((pHdr0->fValid == TRUE) && (pHdr0->fCurrent == TRUE)) {
            currSlot = 0;
        } else if ((pHdr1->fValid == TRUE) && (pHdr1->fCurrent == TRUE)) {
            currSlot = 1;
        }
        /* if neither slot matches the new version then do not attempt to change the current
           slot or we will end up with no current data to show */
        if ((ver == pHdr0->version) || (ver == pHdr1->version)) {

            /* update current slot if necessary */
            if (pHdr0->fValid == TRUE) {
                if ((ver != pHdr0->version) &&
                    (pHdr0->fCurrent == TRUE)) {
                    pHdr0->fCurrent = FALSE;
                } else if ((ver == pHdr0->version) &&
                    (pHdr0->fCurrent == FALSE)) {
                    pHdr0->fCurrent = TRUE;
                    pHdr1->fCurrent = FALSE;
                }
            }
            if (pHdr1->fValid == TRUE) {
                if ((ver != pHdr1->version) &&
                    (pHdr1->fCurrent == TRUE)) {
                    pHdr1->fCurrent = FALSE;
                } else if ((ver == pHdr1->version) &&
                    (pHdr1->fCurrent == FALSE)) {
                    pHdr1->fCurrent = TRUE;
                    pHdr0->fCurrent = FALSE;
                }
            }

            /* if slot changed from 0 to 1 return TRUE */
            if (currSlot == 0) {
                if ((pHdr1->fValid == TRUE) && (pHdr1->fCurrent == TRUE)) {
                    isChanged = TRUE;
                }
            }
            /* if slot changed from 1 to 0 return TRUE */
            else if (currSlot == 1) {
                if ((pHdr0->fValid == TRUE) && (pHdr0->fCurrent == TRUE)) {
                    isChanged = TRUE;
                }
            }
            /* if slot changed from undefined to 0 or 1 return TRUE */
            else {
                if (((pHdr1->fValid == TRUE) && (pHdr1->fCurrent == TRUE)) ||
                    ((pHdr0->fValid == TRUE) && (pHdr0->fCurrent == TRUE))) {
                    isChanged = TRUE;
                }
            }
        }
    }
    return isChanged;
}

/***********************************************************************************
 * This function determines which CFile slot to store data.
 * Determine which type of Global Metadata is being handled then determine which
 * of 2 slots to use to store that data.
 *
 * \param  type    The type of Global Metadata.
 * \param  version The version of Metadata being operated on.
 *
 * \retval Pointer to the slot used to store data.
 *
 ***********************************************************************************/
static void *sxm_gmd_get_slot(gmdTIDs type, UINT16 version) {
    void *pResult = NULL;
    SXMgmdHeader *pHeader0;
    void *pSlot0;
    void *pSlot1;
    INT32 verCurrent;

    switch (type) {
        case GMD_CITY_TABLE_ID:
            pHeader0 = &service->pCycleCityData->slot0.header;
            pSlot0 = &service->pCycleCityData->slot0;
            pSlot1 = &service->pCycleCityData->slot1;
            break;
        case GMD_TEAM_TABLE_ID:
            pHeader0 = &service->pCycleTeamData->slot0.header;
            pSlot0 = &service->pCycleTeamData->slot0;
            pSlot1 = &service->pCycleTeamData->slot1;
            break;
        case GMD_LEAGUE_TABLE_ID:
            pHeader0 = &service->pCycleLeagueData->slot0.header;
            pSlot0 = &service->pCycleLeagueData->slot0;
            pSlot1 = &service->pCycleLeagueData->slot1;
            break;
        case GMD_PRESET_TABLE_ID:
            pHeader0 = &service->pCyclePresetData->slot0.header;
            pSlot0 = &service->pCyclePresetData->slot0;
            pSlot1 = &service->pCyclePresetData->slot1;
            break;
        default:
            pHeader0 = NULL;
            pSlot0 = NULL;
            pSlot1 = NULL;
            break;
    }
    sxm_gmd_get_current_version(type, &verCurrent);

    if ((pSlot0 == NULL) || (pSlot1 == NULL)) {
        ERROR_PKT("NULL slot pointer");
    } else {
        /* If received version doesn't match the CURRENT version then try to find inactive slot.
         * Otherwise, this version is already saved. */
        if (verCurrent != version) {
            pResult = (pHeader0->fCurrent == FALSE) ? pSlot0 : pSlot1;
        }
    }

    return pResult;
}

/***********************************************************************************
 * This function checks to see if the table being received is already saved.
 * This function first determines which type of Global Metadata is being handled.
 * Then it sets pointers to the correct portion of memory where Global Metadata is
 * saved. It then checks saved version numbers against the received version. If the
 * received version does not match then this table is not saved.
 *
 * \param  type    The type of Global Metadata.
 * \param  version The version of Metadata being operated on.
 *
 * \retval TRUE     The data being received is already saved in memory.
 * \retval TRUE     The data being received is not saved in memory.
 *
 ***********************************************************************************/
static BOOL sxm_gmd_is_table_saved(gmdTIDs type, UINT16 version) {
    BOOL rc = FALSE;
    SXMgmdHeader *pHeader0;
    SXMgmdHeader *pHeader1;

    switch (type) {
        case GMD_CITY_TABLE_ID:
            pHeader0 = &service->pCycleCityData->slot0.header;
            pHeader1 = &service->pCycleCityData->slot1.header;
            break;
        case GMD_TEAM_TABLE_ID:
            pHeader0 = &service->pCycleTeamData->slot0.header;
            pHeader1 = &service->pCycleTeamData->slot1.header;
            break;
        case GMD_LEAGUE_TABLE_ID:
            pHeader0 = &service->pCycleLeagueData->slot0.header;
            pHeader1 = &service->pCycleLeagueData->slot1.header;
            break;
        case GMD_PRESET_TABLE_ID:
            pHeader0 = &service->pCyclePresetData->slot0.header;
            pHeader1 = &service->pCyclePresetData->slot1.header;
            break;
        default:
            pHeader0 = NULL;
            pHeader1 = NULL;
            break;
    }
    if ((pHeader0 != NULL) && (pHeader1 != NULL)) {
        /* see if the version is already stored */
        if (((pHeader0->version == version) && (pHeader0->fValid == TRUE)) ||
            ((pHeader1->version == version) && (pHeader1->fValid == TRUE))) {
            rc = TRUE;
        }
    }
    return rc;
}

/***********************************************************************************
 * This function validates the Table ID (TID) being received.
 * This function checks the TID received and determines if the value is known.
 *
 * \param[in]   tid            The type of Global Metadata being processed.
 *
 * \retval      TRUE            The value is good. The message can be processed.
 * \retval      FALSE           The value is unknown. The message cannot be processed.
 *
 ***********************************************************************************/
static BOOL sxm_gmd_is_tid_valid(gmdTIDs tid) {
    BOOL rc;

    switch (tid) {
        case GMD_CITY_TABLE_ID:
        case GMD_TEAM_TABLE_ID:
        case GMD_LEAGUE_TABLE_ID:
        case GMD_PRESET_TABLE_ID:
            rc = TRUE;
            break;
        default:
            rc = FALSE;
            break;
    }
    return rc;
}

/***********************************************************************************
 * This function validates the Table Definition being received.
 * This function first determines which type of Global Metadata is being handled.
 * Then it checks the Table Definition Version received against the stored Table
 * Definition Version. The Versions must match to decode a message properly.
 *
 * \param[in]   type            The type of Global Metadata being processed.
 * \param[in]   tdver           The Table Definition Version being received.
 *
 * \retval      TRUE            The versions match. This message can be decoded.
 * \retval      FALSE           The versions do not match. This message cannot be decoded.
 *
 ***********************************************************************************/
static BOOL sxm_gmd_check_td_ver(gmdTIDs type, UINT8 tdver) {
    UINT16 fileVer;

    switch (type) {
        case GMD_CITY_TABLE_ID:
            fileVer = gmdCityTabDefVer;
            break;
        case GMD_TEAM_TABLE_ID:
            fileVer = gmdTeamTabDefVer;
            break;
        case GMD_LEAGUE_TABLE_ID:
            fileVer = gmdLeagueTabDefVer;
            break;
        case GMD_PRESET_TABLE_ID:
            fileVer = gmdPresetTabDefVer;
            break;
        default:
            fileVer = 0U;
            break;
    }

    if (fileVer != tdver) {
        WARN_PKT("Table Definition Version (%u) != "
            "Table Entry Definition Version (%u), tid: %d",
            fileVer, tdver, type);
        return FALSE;
    }

    return TRUE;
}

/***********************************************************************************
 * This function initializes memory used to store the Global Metadata message.
 * This function first determines which type of Global Metadata is being handled.
 * Then it searches for a valid slot to store the data. Each type of Global Metadata
 * has 2 slots for storage. If there is no slot available then the memory cannot be
 * initialized. If a slot is available then memory is set to 0.
 *
 * \param[in]   type            The type of Global Metadata being processed.
 * \param[in]   tabver          The Table Version being received.
 *
 * \retval      SXM_E_OK        Memory found and initialized.
 * \retval      SXM_E_ERROR     Memory failed to initialize.
 *
 ***********************************************************************************/
static INT32 sxm_gmd_init_storage(gmdTIDs type, UINT16 tabver) {
    INT32 rc = SXM_E_OK;

    DATA_LOCK();

    switch (type) {
        case GMD_CITY_TABLE_ID:
            service->gmdAUTraffic.pCycleData = (gmdTrafficStruct *)sxm_gmd_get_slot(GMD_CITY_TABLE_ID, tabver);
            if (service->gmdAUTraffic.pCycleData == NULL) {
                ERROR_PKT("Unable to find memory for gmdTrafficStruct");
                rc = SXM_E_ERROR;
            } else {
                memset(service->gmdAUTraffic.pCycleData, 0, sizeof(gmdTrafficStruct));
                service->gmdAUTraffic.auCur = 0;
                service->gmdAUTraffic.lbCount = 0;
            }
            break;
        case GMD_TEAM_TABLE_ID:
            service->gmdAUTeam.pCycleData = (gmdTeamStruct *)sxm_gmd_get_slot(GMD_TEAM_TABLE_ID, tabver);
            if (service->gmdAUTeam.pCycleData == NULL) {
                ERROR_PKT("Unable to find memory for gmdTeamStruct");
                rc = SXM_E_ERROR;
            } else {
                memset(service->gmdAUTeam.pCycleData, 0, sizeof(gmdTeamStruct));
                service->gmdAUTeam.auCur = 0;
                service->gmdAUTeam.lbCount = 0;
            }
            break;
        case GMD_LEAGUE_TABLE_ID:
            service->gmdAULeague.pCycleData = (gmdLeagueStruct *)sxm_gmd_get_slot(GMD_LEAGUE_TABLE_ID, tabver);
            if (service->gmdAULeague.pCycleData == NULL) {
                ERROR_PKT("Unable to find memory for gmdLeagueStruct");
                rc = SXM_E_ERROR;
            } else {
                memset(service->gmdAULeague.pCycleData, 0, sizeof(gmdLeagueStruct));
                service->gmdAULeague.auCur = 0;
                service->gmdAULeague.lbCount = 0;
            }
            break;
        case GMD_PRESET_TABLE_ID:
            service->gmdAUPreset.pCycleData = (gmdPresetStruct *)sxm_gmd_get_slot(GMD_PRESET_TABLE_ID, tabver);
            if (service->gmdAUPreset.pCycleData == NULL) {
                ERROR_PKT("Unable to find memory for gmdPresetStruct");
                rc = SXM_E_ERROR;
            } else {
                memset(service->gmdAUPreset.pCycleData, 0, sizeof(gmdPresetStruct));
                service->gmdAUPreset.auCur = 0;
                service->gmdAUPreset.lbCount = 0;
            }
            break;
    }

    DATA_UNLOCK();

    return rc;
}

/***********************************************************************************
 * This function determines if an AU in a multi-AU message has been missed.
 * This function first determines which type of Global Metadata is being handled.
 * Then it checks the number of AUs received against the AU number in the message
 * header. If the numbers match then everything is good, if not then at least 1 AU
 * has been missed and the message is bad.
 *
 * \param[in]   type            The type of Global Metadata being processed.
 * \param[in]   auct            The AU count for this message.
 *
 * \retval      TRUE            The AU count is good.
 * \retval      FALSE           At least 1 AU has been missed.
 *
 ***********************************************************************************/
static BOOL sxm_gmd_is_AU_missed(gmdTIDs type, UINT16 auct) {
    BOOL rc = FALSE;

    switch (type) {
        case GMD_CITY_TABLE_ID:
            if (service->gmdAUTraffic.auCur != auct) {
                rc = TRUE;
            }
            break;
        case GMD_TEAM_TABLE_ID:
            if (service->gmdAUTeam.auCur != auct) {
                rc = TRUE;
            }
            break;
        case GMD_LEAGUE_TABLE_ID:
            if (service->gmdAULeague.auCur != auct) {
                rc = TRUE;
            }
            break;
        case GMD_PRESET_TABLE_ID:
            if (service->gmdAUPreset.auCur != auct) {
                rc = TRUE;
            }
            break;
    }
    return rc;
}

/***********************************************************************************
 * This function calls the correct function to process a Global Metadata Table Entry.
 * This function first determines which type of Global Metadata is being handled.
 * Then it calls the correct function to process the data for the given Table Entry.
 *
 * \param[in]   pkt             Pointer to a buffer containing the AU received.
 * \param[in]   type            The type of Global Metadata being processed.
 *
 * \retval      TRUE            Success
 * \retval      FALSE           Failure
 ***********************************************************************************/
static BOOL sxm_gmd_parse_entry_au(SXMBitBuff *pkt, gmdTIDs type) {
    BOOL rc;
    switch (type) {
        case GMD_CITY_TABLE_ID:
            rc = sxm_gmd_traffic_table_parse(pkt, service->gmdAUTraffic.pCycleData);
            break;
        case GMD_TEAM_TABLE_ID:
            rc = sxm_gmd_team_table_parse(pkt, service->gmdAUTeam.pCycleData);
            break;
        case GMD_LEAGUE_TABLE_ID:
            rc = sxm_gmd_league_table_parse(pkt, service->gmdAULeague.pCycleData);
            break;
        case GMD_PRESET_TABLE_ID:
            rc = sxm_gmd_preset_table_parse(pkt, service->gmdAUPreset.pCycleData);
            break;
        default:
            rc = FALSE;
            break;
    }
    return rc;
}

/***********************************************************************************
 * This function increments the count of AUs received for a message.
 * This function first determines which type of Global Metadata is being handled.
 * Then it increments the AU counter for the given message.
 *
 * \param[in]   type            The type of Global Metadata being processed.
 *
 ***********************************************************************************/
static void sxm_gmd_increment_au_count(UINT16 type) {
    switch (type) {
        case GMD_CITY_TABLE_ID:
            service->gmdAUTraffic.auCur = (UINT16)(service->gmdAUTraffic.auCur + 1);
            break;
        case GMD_TEAM_TABLE_ID:
            service->gmdAUTeam.auCur = (UINT16)(service->gmdAUTeam.auCur + 1);
            break;
        case GMD_LEAGUE_TABLE_ID:
            service->gmdAULeague.auCur = (UINT16)(service->gmdAULeague.auCur + 1);
            break;
        case GMD_PRESET_TABLE_ID:
            service->gmdAUPreset.auCur = (UINT16)(service->gmdAUPreset.auCur + 1);
            break;
    }

    return;
}

/***********************************************************************************
 * This function determines if a Global Metadata message has been received completely.
 * This function first determines which type of Global Metadata is being handled.
 * Then it checks the number of AUs received against the expected number of AUs. If
 * the numbers match then the message is complete.
 *
 * \param[in]   type            The type of Global Metadata being processed.
 * \param[in]   autot           The total number of AUs expected for this message.
 * \param[in]   entct           The total number of entries expected for this message
 *
 * \retval      TRUE            The message is complete, all data received.
 * \retval      FALSE           Not all AUs have been received.
 *
 ***********************************************************************************/
static BOOL sxm_gmd_is_msg_complete(gmdTIDs type, UINT8 autot, UINT16 entct) {
    BOOL rc = FALSE;

    switch (type) {
        case GMD_CITY_TABLE_ID:
            if ((service->gmdAUTraffic.auCur == autot) && (service->gmdAUTraffic.lbCount == entct)) {
                rc = TRUE;
            }
            break;
        case GMD_TEAM_TABLE_ID:
            if ((service->gmdAUTeam.auCur == autot) && (service->gmdAUTeam.lbCount == entct)) {
                rc = TRUE;
            }
            break;
        case GMD_LEAGUE_TABLE_ID:
            if ((service->gmdAULeague.auCur == autot) && (service->gmdAULeague.lbCount == entct)) {
                rc = TRUE;
            }
            break;
        case GMD_PRESET_TABLE_ID:
            if ((service->gmdAUPreset.auCur == autot) && (service->gmdAUPreset.lbCount == entct)) {
                rc = TRUE;
            }
            break;
    }
    return rc;
}

/***********************************************************************************
 * This function notifies other services of table changes.
 * This function checks flags to determine if any Global Metadata channels have
 * changed. If a given table has changed then the appropriate services are notified.
 *
 * \param[in]   new_city_table        If TRUE then the City (Traffic) Table has changed.
 * \param[in]   new_team_table        If TRUE then the Sports Team Table has changed.
 * \param[in]   new_league_table      If TRUE then the Sports League Table has changed.
 *
 ***********************************************************************************/
static void sxm_gmd_notify_services(BOOL new_city_table, BOOL new_team_table,
    BOOL new_league_table, BOOL new_preset_table) {

    /* new city table */
    if (new_city_table == TRUE) {

#if (!SXM_USE_GEN8)
        /* notify twn service that traffic and weather tables have been updated over the air */
        sxm_twn_notify_traffic_and_weather_update_ota();
#endif
        /* inform the AUDIO thread that the GMD data service is started */
        sxm_gmd_invoke_audio_callback(GMD_EVENT_SPORT_TRAFFIC_NEW_VER);
    }

    /* new team table ? */
    if (new_team_table == TRUE) {
#if (!SXM_USE_GEN8)
        /* notify gz service that sports tables have been updated over the air */
        smx_gz_notify_sports_team_tables_update_ota();
#endif
        /* notify sf service that sports tables have been updated over the air */
        smx_sf_notify_sports_team_tables_update_ota();

        /* notify gz service that sports tables have been updated over the air */
        smx_gz_notify_sports_team_tables_update_ota();

        /* inform the AUDIO thread that the GMD data service is started */
        sxm_gmd_invoke_audio_callback(GMD_EVENT_SPORT_TEAM_NEW_VER);
    }

    /* new league table */
    if (new_league_table == TRUE) {
#if (!SXM_USE_GEN8)

        /* notify gz service that sports tables have been updated over the air */
        smx_gz_notify_sports_league_tables_update_ota();
#endif
        /* notify sf service that sports tables have been updated over the air */
        smx_sf_notify_sports_league_tables_update_ota();

        /* notify gz service that sports tables have been updated over the air */
        smx_gz_notify_sports_league_tables_update_ota();

        /* inform the AUDIO thread that the GMD data service is started */
        sxm_gmd_invoke_audio_callback(GMD_EVENT_SPORT_LEAGUE_NEW_VER);
    }

    /* new preset table */
    if (new_preset_table == TRUE) {
        /* inform the AUDIO thread that the GMD data service is started */
        sxm_gmd_invoke_audio_callback(GMD_EVENT_PRESET_NEW_VER);
    }

    return;
}

/***********************************************************************************
 * This function saves a TDS table entry.
 * This function first determines the type of Global Metadata being processed.
 * Then it checks the number of entries processed to make sure they
 * match the expected number of entries. If so then the memory is marked as valid
 * and a bit is set to indicate the data should be saved to the CFile.
 *
 * \param[in]   type            Indicates the type of Global Metadata.
 * \param[in]   entct           The total number of entries expected for this message.
 *
 ***********************************************************************************/
static void sxm_gmd_save_table_entry(UINT16 type, WbmdAuHeader *auHdr) {
    BOOL new_city_table = FALSE;
    BOOL new_team_table = FALSE;
    BOOL new_league_table = FALSE;
    BOOL new_preset_table = FALSE;

    switch (type) {
        case GMD_CITY_TABLE_ID:
            if (auHdr->entct == service->gmdAUTraffic.lbCount) {
                DATA_LOCK();
                service->gmdAUTraffic.pCycleData->header.fValid = TRUE;
                service->gmdAUTraffic.pCycleData->header.version = auHdr->tabver;
                service->gmdAUTraffic.pCycleData->header.entcnt = auHdr->entct;
                new_city_table = sxm_gmd_set_current(nextCityVer,
                    &service->pCycleCityData->slot0.header,
                    &service->pCycleCityData->slot1.header);
                service->pTrafficCurr = (gmdTrafficStruct *)sxm_gmd_get_current_table(GMD_CITY_TABLE_ID);
                SXM_GMD_SAVE_CITY_ENTRY_TABLE;
                DATA_UNLOCK();
                DEBUG_PKT("Traffic City Table received");
            }
            break;
        case GMD_TEAM_TABLE_ID:
            if (auHdr->entct == service->gmdAUTeam.lbCount) {
                DATA_LOCK();
                service->gmdAUTeam.pCycleData->header.fValid = TRUE;
                service->gmdAUTeam.pCycleData->header.version = auHdr->tabver;
                service->gmdAUTeam.pCycleData->header.entcnt = auHdr->entct;
                new_team_table = sxm_gmd_set_current(nextTeamVer,
                    &service->pCycleTeamData->slot0.header,
                    &service->pCycleTeamData->slot1.header);
                SXM_GMD_SAVE_TEAM_ENTRY_TABLE;
                service->pTeamCurr = (gmdTeamStruct *)sxm_gmd_get_current_table(GMD_TEAM_TABLE_ID);
                DATA_UNLOCK();
                DEBUG_PKT("Sports Team Table received");
            }
            break;
        case GMD_LEAGUE_TABLE_ID:
            if (auHdr->entct == service->gmdAULeague.lbCount) {
                DATA_LOCK();
                service->gmdAULeague.pCycleData->header.fValid = TRUE;
                service->gmdAULeague.pCycleData->header.version = auHdr->tabver;
                service->gmdAULeague.pCycleData->header.entcnt = auHdr->entct;
                new_league_table = sxm_gmd_set_current(nextLeagueVer,
                    &service->pCycleLeagueData->slot0.header,
                    &service->pCycleLeagueData->slot1.header);
                SXM_GMD_SAVE_LEAGUE_ENTRY_TABLE;
                service->pLeagueCurr = (gmdLeagueStruct *)sxm_gmd_get_current_table(GMD_LEAGUE_TABLE_ID);
                DATA_UNLOCK();
                DEBUG_PKT("Sports League Table received");
            }
            break;
        case GMD_PRESET_TABLE_ID:
            if (auHdr->entct == service->gmdAUPreset.lbCount) {
                DATA_LOCK();
                service->gmdAUPreset.pCycleData->header.fValid = TRUE;
                service->gmdAUPreset.pCycleData->header.version = auHdr->tabver;
                service->gmdAUPreset.pCycleData->header.entcnt = auHdr->entct;
                /* preset does not have entry in Version Table, so force new version to Current
                   unless update is blocked by extractions */
                if (service->blockUpdate == (UINT16)0) {
                    new_preset_table = sxm_gmd_set_current(auHdr->tabver,
                        &service->pCyclePresetData->slot0.header,
                        &service->pCyclePresetData->slot1.header);
                    SXM_GMD_SAVE_PRESET_ENTRY_TABLE;
                    service->pPresetCurr = (gmdPresetStruct *)sxm_gmd_get_current_table(GMD_PRESET_TABLE_ID);
                }
                /* if Preset update blocked then save data and set flag to indicate we must do this later */
                else {
                    service->savePreset.update = TRUE;
                    service->savePreset.version = auHdr->tabver;
                }
                DATA_UNLOCK();
                DEBUG_PKT("Preset Table received");
            }
            break;
    }
    /* when done updating tables, notify other services that use them if they changed */
    sxm_gmd_notify_services(new_city_table, new_team_table, new_league_table, new_preset_table);

    return;
}

/***********************************************************************************
 * This function starts the decoding of a new packet of data.
 * Start reading the Header, getting the Protocol Version Number
 * (PVN) and Carousel ID (CARID). Based on the Carousel ID it then
 * determines how to handle the data (Table Definition or Table Entry).
 *
 * \param  buff    Pointer to raw received data.
 * \param  pl      Indicates number of bytes in the packet.
 * \param  dsuser  Optional, not used here
 *
 ***********************************************************************************/
void sxm_gmd_complete_au(byte *buff, INT32 pl, ptr dsuser) {
    UNUSED_VAR(dsuser);
    if ((service != NULL) && (service->going != 0)) {
        UINT32 pvn;
        uint crc;
        SXMBitBuff apkt;
        SXMBitBuff *pkt = &apkt;

        sxm_bitbuff_setup(pkt, buff, (uint)(pl - CRC_BYTELEN));

        /* get the PVN and validate the version number, if it is invalid then exit */
        NEXT(pvn, SXM_GMD_PVN_SIZE);
        if (pvn != SXM_GMD_PVN) {
            ERROR_PKT("Wrong PVN: %u", pvn);
        }
        /* validate the checksum for the AU, if invalid then this AU is bad, exit */
        else if (sxm_crc32_check(buff, (uint)pl, &crc) == 0) {
            WARN_PKT("CRC check failed. AU CRC: 0x%x", crc);
        } else {
            gmdCarIDs carid;
            /* get the Carousel ID, validate then select the correct function to process the
            remainder of the AU based on the ID */
            NEXT_TO(gmdCarIDs, carid, SXM_WBMD_CARID_SIZE);
            switch (carid) {
                case SXM_GMD_CAROUSEL_TABLE_DEF:
                    sxm_gmd_handle_table_def(pkt);
                    break;
                case SXM_GMD_CAROUSEL_TABLE_ENTRY:
                    sxm_gmd_handle_table_entry(pkt);
                    break;
                default:
                    ERROR_PKT("Unsupported CARID %d", (int)carid);
                    break;
            }
            SXM_GMD_LOG_AU_PACKET(carid, pl);
        }
    }
    return;
}

/***********************************************************************************
 * This function decodes TDS table definition packets.
 *
 * \param[in]   pkt             Pointer to packet data.
 *
 ***********************************************************************************/
static void sxm_gmd_handle_table_def(SXMBitBuff *pkt) {
    gmdTIDs tid;
    int rc = SXM_E_OK;
    static WbmdDefTable tempTableDef;

    NEXT_TO(gmdTIDs, tid, SXM_GMD_TID_SIZE);

    DEBUG_PKT("GMD Definiton Table id: %d ", tid);

    switch (tid) {
        case GMD_CITY_TABLE_ID:
        {
            /* Reading into temporary storage first to handle possible protocol error */
            memset(&tempTableDef, 0, sizeof(tempTableDef));
            tempTableDef.tdver = (UINT8)gmdCityTabDefVer;

            rc = sxm_wbmd_util_table_def_au(pkt, &tempTableDef);
            if (SXM_E_OK != rc) {
                ERROR_PKT("City Table Definition processing failed (rc=%d)", rc);
                break;
            }
            /* Is it a new  definition table ? */
            if (gmdCityTabDefVer != tempTableDef.tdver) {
                DATA_LOCK();
                *service->cityDef = tempTableDef;
                /* update the version number */
                gmdCityTabDefVer = service->cityDef->tdver;
                /* need to update C file */
                BITSET(service->gmdCycleSectionUpdate, GMD_SECTION_CITY_TAB_DEF_OFFSET);
                DATA_UNLOCK();
                DEBUG_PKT("City Table Def Update bit set");
                SXM_GMD_LOG_DEFINITION_DATA_COMPLETE(tid, tempTableDef.tdver);
            }
            break;
        }

        case GMD_TEAM_TABLE_ID:
        {
            /* Reading into temporary storage first to handle possible protocol error */
            memset(&tempTableDef, 0, sizeof(tempTableDef));
            tempTableDef.tdver = (UINT8)gmdTeamTabDefVer;

            rc = sxm_wbmd_util_table_def_au(pkt, &tempTableDef);
            if (SXM_E_OK != rc) {
                ERROR_PKT("Team Table Definition processing failed (rc=%d)", rc);
                break;
            }
            /* Is it a new  definition table ? */
            if (gmdTeamTabDefVer != tempTableDef.tdver) {
                DATA_LOCK();
                *service->teamDef = tempTableDef;
                /* update the version number */
                gmdTeamTabDefVer = service->teamDef->tdver;
                /* need to update C file */
                BITSET(service->gmdCycleSectionUpdate, GMD_SECTION_TEAM_TAB_DEF_OFFSET);
                DATA_UNLOCK();
                DEBUG_PKT("Team Table Def Update bit set");
                SXM_GMD_LOG_DEFINITION_DATA_COMPLETE(tid, tempTableDef.tdver);
            }
            break;
        }

        case GMD_LEAGUE_TABLE_ID:
        {
            /* Reading into temporary storage first to handle possible protocol error */
            memset(&tempTableDef, 0, sizeof(tempTableDef));
            tempTableDef.tdver = (UINT8)gmdLeagueTabDefVer;

            rc = sxm_wbmd_util_table_def_au(pkt, &tempTableDef);
            if (SXM_E_OK != rc) {
                ERROR_PKT("League Table Definition processing failed (rc=%d)", rc);
                break;
            }
            /* Is it a new  definition table ? */
            if (gmdLeagueTabDefVer != tempTableDef.tdver) {
                DATA_LOCK();
                *service->leagueDef = tempTableDef;
                /* update the version number */
                gmdLeagueTabDefVer = service->leagueDef->tdver;
                /* need to update C file */
                BITSET(service->gmdCycleSectionUpdate, GMD_SECTION_LEAGUE_TAB_DEF_OFFSET);
                DATA_UNLOCK();
                DEBUG_PKT("League Table Def Update bit set");
                SXM_GMD_LOG_DEFINITION_DATA_COMPLETE(tid, tempTableDef.tdver);
            }
            break;
        }
        case GMD_PRESET_TABLE_ID:
        {
            /* Reading into temporary storage first to handle possible protocol error */
            memset(&tempTableDef, 0, sizeof(tempTableDef));
            tempTableDef.tdver = (UINT8)gmdPresetTabDefVer;

            rc = sxm_wbmd_util_table_def_au(pkt, &tempTableDef);
            if (SXM_E_OK != rc) {
                ERROR_PKT("Preset Table Definition processing failed (rc=%d)", rc);
                break;
            }
            /* Is it a new  definition table ? */
            if (gmdPresetTabDefVer != tempTableDef.tdver) {
                DATA_LOCK();
                *service->presetDef = tempTableDef;
                /* update the version number */
                gmdPresetTabDefVer = service->presetDef->tdver;
                /* need to update C file */
                BITSET(service->gmdCycleSectionUpdate, GMD_SECTION_PRESET_TAB_DEF_OFFSET);
                DATA_UNLOCK();
                DEBUG_PKT("Preset Table Def Update bit set");
                SXM_GMD_LOG_DEFINITION_DATA_COMPLETE(tid, tempTableDef.tdver);
            }
            break;
        }
        default:
        {
            DEBUG_PKT("Unsupported TID: %d", (int)tid);
            break;
        }
    }
    return;
}

/***********************************************************************************
 * This function decodes TDS table entry packets.
 * This functions first reads and validates the AU header values. Then if this is
 * a new valid message, it determines the type of Global Metadata (Traffic City,
 * Sports Team, Sports League, Preset) and decodes the AU. If all AUs for the message
 * are received correctly, then the message is saved as valid to the CFile.
 *
 * \param[in]   pkt             Pointer to packet data.
 *
 ***********************************************************************************/
static void sxm_gmd_handle_table_entry(SXMBitBuff *pkt) {
    INT32 rc = SXM_E_OK;

    switch (0) {
        default:
        {
            gmdTIDs tid;
            WbmdAuHeader auHdr;
            BOOL fResult;

            /* service not running, stop */
            if (service == NULL) {
                ERROR_PKT("Service memory undefined");
                rc = SXM_E_FAULT;
                break;
            }

            memset(&auHdr, 0, sizeof(auHdr));

            /* Table ID indicates which message type is being read */
            NEXT_TO(gmdTIDs, tid, SXM_GMD_TID_SIZE);
            if (pkt->err != 0) {
                ERROR_PKT("Failed to read TID");
                break;
            }

            fResult = sxm_gmd_is_tid_valid(tid);
            if (fResult == FALSE) {
                DEBUG_PKT("Unsupported TID: %d", tid);
                rc = SXM_E_ERROR;
                break;
            }

            /* TDVER indicates the version of the TDS Definition Table being used */
            NEXT_TO(UINT8, auHdr.tdver, SXM_GMD_TDVER_SIZE);
            if (pkt->err != 0) {
                ERROR_PKT("Failed to read TDVER");
                break;
            }

            fResult = sxm_gmd_check_td_ver(tid, auHdr.tdver);
            if (fResult == FALSE) {
                break;
            }

            if (!FLAG()) {
                /* Table Data is atomic operation. So the entct, ctsize, autot, and auct
                field must be present, if not then there is an error do not process AU */
                ERROR_PKT("Missing expected Table Entry AU Header parameters,"
                    " tid: %d, tdver: %u", tid, auHdr.tdver);
                rc = SXM_E_ERROR;
                break;
            }

            /* parse au header parameters */
            rc = sxm_wbmd_util_parse_au_param(pkt, &auHdr);
            if (SXM_E_OK != rc) {
                ERROR_PKT("Unable to parse AU header, tid: %d tdver: %u (rc=%d)",
                    tid, auHdr.tdver, rc);
                break;
            }

            /* if table being read is already saved then done */
            fResult = sxm_gmd_is_table_saved(tid, auHdr.tabver);
            if (fResult == TRUE) {
                DEBUG_PKT("Table already saved, tid: %d, tdver: %u, tabver: %u",
                    tid, auHdr.tdver, auHdr.tabver);
                rc = SXM_E_OK;
                break;
            }

            /* if this is the first AU then initialize some parameters */
            if (auHdr.auct == 0) {
                rc = sxm_gmd_init_storage(tid, auHdr.tabver);
                if (rc != SXM_E_OK) {
                    ERROR_PKT("Table init failed, tid: %d, tdver: %u, tabver: %u",
                        tid, auHdr.tdver, auHdr.tabver);
                    rc = SXM_E_ERROR;
                    break;
                }
            }

            /* make sure we did not miss an AU, if we did then error, stop processing */
            fResult = sxm_gmd_is_AU_missed(tid, auHdr.auct);
            if (fResult == TRUE) {
                DEBUG_PKT("Unexpected AU #%u for tid %d, tdver: %u, tabver: %u",
                    auHdr.auct, tid, auHdr.tdver, auHdr.tabver);
                rc = SXM_E_ERROR;
                break;
            }

            /* AU looks good, process it */
            SXM_GMD_LOG_TABLE_ENTRY_AU(auHdr.auct, auHdr.autot, tid);

            fResult = sxm_gmd_parse_entry_au(pkt, tid);
            if (fResult == FALSE) {
                ERROR_PKT("Failed to parse AU %u/%u, tid %d, tdver: %u, tabver: %u",
                    auHdr.auct, auHdr.autot, tid, auHdr.tdver, auHdr.tabver);
                rc = SXM_E_ERROR;
                break;
            }
            /* increment the AU count */
            sxm_gmd_increment_au_count(tid);

            DEBUG_PKT("SAVED AU %u/%u, tid: %d, tdver: %u, tabver: %u",
                auHdr.auct, auHdr.autot, tid, auHdr.tdver, auHdr.tabver);

            /* if AU count equals AUTOT then done */
            fResult = sxm_gmd_is_msg_complete(tid, auHdr.autot, auHdr.entct);

            /* if done then save entry */
            if (fResult == TRUE) {
                sxm_gmd_save_table_entry(tid, &auHdr);
                SXM_GMD_LOG_TABLE_ENTRY_DATA_COMPLETE(tid, auHdr.tdver, auHdr.tabver);
            }
        }
    }

    return;
}

/***********************************************************************************
 * This function parses data from TDS table entry packets for Traffic city names
 * and saves it.
 *
 * \param[in]   pkt             Pointer to packet data.
 * \param[in]   pData           Pointer to the area to save data.
 *
 * \retval      TRUE            Success
 * \retval      FALSE           Failure
 ***********************************************************************************/
static BOOL sxm_gmd_traffic_table_parse(SXMBitBuff *pkt, gmdTrafficStruct *pData) {
    UINT16 *count = &service->gmdAUTraffic.lbCount;
    INT32 rc = SXM_E_OK;
    UINT32 size = (UINT32)(pkt->e - pkt->b);
    UINT16 labelCount;

    while ((size >= SXM_GMD_AU_MIN_SIZE) && (rc == SXM_E_OK)) {
        for (labelCount = 0; (labelCount < service->cityDef->lbno); labelCount++) {
            switch (service->cityDef->label[labelCount].lbid) {
                /****************************/
                /* MI-: City MID            */
                /****************************/
                case GMD_CITY_MID_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(&pData->gmdTraffic[*count].id,
                            sizeof(char), 0,
                            &service->cityDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CITY MID Field");
                        }
                    } else {
                        ERROR_PKT("Missing CITY MID Field");
                        rc = SXM_E_ERROR;
                    }
                    break;
                    /****************************/
                    /* MI-: City Abbr           */
                    /****************************/
                case GMD_CITY_ABBR_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(pData->gmdTraffic[*count].abbr,
                            sizeof(char),
                            GMD_TRAFFIC_WEATHER_ABBREVIATION_MAX,
                            &service->cityDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CITY ABBREVIATION Field");
                        }
                    }
                    break;
                    /****************************/
                    /* MI-: City Name           */
                    /****************************/
                case GMD_CITY_NAME_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(pData->gmdTraffic[*count].full,
                            sizeof(char),
                            GMD_TRAFFIC_WEATHER_NAME_MAX,
                            &service->cityDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid CITY FULL NAME Field");
                        }
                    }
                    break;
                    /************************************/
                    /* MI-Unknown for this code version */
                    /************************************/
                default:
                    /* not known entry need to skip */
                    rc = SKIP_TDS(&(service->cityDef->label[labelCount]));
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Error while skipping unknown Label ID: %u (%s)",
                            service->cityDef->label[labelCount].lbid,
                            sxm_sdk_format_result(rc));
                        break;
                    }
                    DEBUG_PKT("Skipped unknown Label ID %u",
                        service->cityDef->label[labelCount].lbid);
                    break;
            }
            if ((pkt->err != 0) || (rc != SXM_E_OK)) {
                rc = SXM_E_ERROR;
                break;
            }
        }

        if (rc == SXM_E_ERROR) {
            ERROR_PKT("Cities Table parsing error, label[%u] mi: %u",
                labelCount, service->cityDef->label[labelCount].lbid);
            break;
        }

        *count = (UINT16)(*count + 1);
        size = (UINT32)(pkt->e - pkt->b);
    }

    return ((rc == SXM_E_OK) && (*count > 0)) ? TRUE : FALSE;
}

/***********************************************************************************
 * This function parses data from TDS table entry packets for Sports Team names
 * and saves it.
 *
 * \param[in]   pkt             Pointer to packet data.
 * \param[in]   pData           Pointer to the area to save data.
 *
 * \retval      TRUE            Success
 * \retval      FALSE           Failure
 ***********************************************************************************/
static BOOL sxm_gmd_team_table_parse(SXMBitBuff *pkt, gmdTeamStruct *pData) {
    UINT16 *count = &service->gmdAUTeam.lbCount;
    INT32 rc = SXM_E_OK;
    UINT32 size = (UINT32)(pkt->e - pkt->b);
    UINT16 labelCount;
    UINT32 tierCnt, leagueCnt;

    while ((size >= SXM_GMD_AU_MIN_SIZE) && (rc == SXM_E_OK)) {
        tierCnt = MAX_TIER_PER_TEAM + 1;
        leagueCnt = MAX_LEAGUE_PER_TEAM + 1;
        for (labelCount = 0; (labelCount < service->teamDef->lbno); labelCount++) {
            switch (service->teamDef->label[labelCount].lbid) {
                /****************************/
                /* MI-: Team ID             */
                /****************************/
                case GMD_TEAM_ID_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(&pData->gmdTeam[*count].id,
                            sizeof(UINT16), 0,
                            &service->teamDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Team ID Field");
                        }
                    } else {
                        ERROR_PKT("Missing Mandatory ID Field");
                        rc = SXM_E_ERROR;
                    }
                    break;
                    /****************************/
                    /* MI-: Team Abbr           */
                    /****************************/
                case GMD_TEAM_ABBR_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(pData->gmdTeam[*count].sn,
                            sizeof(char),
                            GMD_TEAM_ABBREVIATION_MAX,
                            &service->teamDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Team Abbreviation Field");
                        }
                    }
                    break;
                    /****************************/
                    /* MI-: Team Name           */
                    /****************************/
                case GMD_TEAM_NAME_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(pData->gmdTeam[*count].ln,
                            sizeof(char),
                            GMD_TEAM_NAME_MAX,
                            &service->teamDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Team Full Name Field");
                        }
                    }
                    break;
                    /****************************/
                    /* MI-: Team Nickname       */
                    /****************************/
                case GMD_TEAM_NICKNAME_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(pData->gmdTeam[*count].mn,
                            sizeof(char),
                            GMD_TEAM_NICKNAME_MAX,
                            &service->teamDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Team Nick Name Field");
                        }
                    }
                    break;
                    /****************************/
                    /* MI-: Team League         */
                    /****************************/
                case GMD_TEAM_LEAGUE_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS_ARRAY(pData->gmdTeam[*count].sports,
                            sizeof(char),
                            MAX_LEAGUE_PER_TEAM,
                            &service->teamDef->label[labelCount],
                            &leagueCnt);
                        if ((rc != SXM_E_OK) || ((tierCnt <= MAX_TIER_PER_TEAM) && (leagueCnt != tierCnt))) {
                            ERROR_PKT("Invalid Team League Field");
                            rc = SXM_E_ERROR;
                        }
                    } else {
                        ERROR_PKT("Missing Mandatory ID Field");
                        rc = SXM_E_ERROR;
                    }
                    break;
                    /****************************/
                    /* MI-: Team Tier           */
                    /****************************/
                case GMD_TEAM_TIER_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS_ARRAY(pData->gmdTeam[*count].tiers,
                            sizeof(char),
                            MAX_TIER_PER_TEAM,
                            &service->teamDef->label[labelCount],
                            &tierCnt);
                        if ((rc != SXM_E_OK) || ((leagueCnt <= MAX_LEAGUE_PER_TEAM) && (leagueCnt != tierCnt))) {
                            ERROR_PKT("Invalid Team Tier Field");
                            rc = SXM_E_ERROR;
                        } else {
                            /* cnt is a member of type SXMTeam defined as a char,
                            since this is existing legacy item it was decided to leave it
                            as a char, hence the need to read the cnt into a local variable
                            then typecast to the correct type */
                            pData->gmdTeam[*count].cnt = (char)tierCnt;
                        }
                    } else {
                        ERROR_PKT("Missing Mandatory ID Field");
                        rc = SXM_E_ERROR;
                    }
                    break;
                    /************************************/
                    /* MI-Unknown for this code version */
                    /************************************/
                default:
                    /* not known entry need to skip */
                    rc = SKIP_TDS(&(service->teamDef->label[labelCount]));
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Error while skipping unknown Label ID: %u (%s)",
                            service->teamDef->label[labelCount].lbid,
                            sxm_sdk_format_result(rc));
                        break;
                    }
                    DEBUG_PKT("Skipped unknown Label ID %u",
                        service->teamDef->label[labelCount].lbid);
                    break;
            }

            if ((pkt->err != 0) || (rc != SXM_E_OK)) {
                rc = SXM_E_ERROR;
                break;
            }
        }

        if (rc == SXM_E_ERROR) {
            ERROR_PKT("Teams Table parsing error, label[%u] mi: %u",
                labelCount, service->teamDef->label[labelCount].lbid);
            break;
        }

        *count = (UINT16)(*count + 1);
        size = (UINT32)(pkt->e - pkt->b);
    }
    return ((rc == SXM_E_OK) && (*count > 0)) ? TRUE : FALSE;
}

/***********************************************************************************
 * This function parses data from TDS table entry packets for Sports League names
 * and saves it.
 *
 * \param[in]   pkt             Pointer to packet data.
 * \param[in]   pData           Pointer to the area to save data.
 *
 * \retval      TRUE            Success
 * \retval      FALSE           Failure
 ***********************************************************************************/
static BOOL sxm_gmd_league_table_parse(SXMBitBuff *pkt, gmdLeagueStruct *pData) {
    UINT16 *count = &service->gmdAULeague.lbCount;
    INT32 rc = SXM_E_OK;
    UINT32 size = (UINT32)(pkt->e - pkt->b);
    UINT16 labelCount;

    while ((size >= SXM_GMD_AU_MIN_SIZE) && (rc == SXM_E_OK)) {
        for (labelCount = 0; (labelCount < service->leagueDef->lbno); labelCount++) {
            switch (service->leagueDef->label[labelCount].lbid) {
                /****************************/
                /* MI-: League ID           */
                /****************************/
                case GMD_LEAGUE_ID_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(&pData->gmdLeague[*count].id,
                            sizeof(char), 0,
                            &service->leagueDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid League ID Field");
                        }
                    } else {
                        ERROR_PKT("Missing Mandatory ID Field");
                        rc = SXM_E_ERROR;
                    }
                    break;
                    /****************************/
                    /* MI-: Sports Short Name   */
                    /****************************/
                case GMD_LEAGUE_SNAME_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(pData->gmdLeague[*count].sn,
                            sizeof(char),
                            GMD_LEAGUE_SHORT_NAME_MAX,
                            &service->leagueDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid League Short Name Field");
                        }
                    }
                    break;
                    /****************************/
                    /* MI-: Sports Long Name    */
                    /****************************/
                case GMD_LEAGUE_LNAME_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(pData->gmdLeague[*count].ln,
                            sizeof(char),
                            GMD_LEAGUE_LONG_NAME_MAX,
                            &service->leagueDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid League Long Name Field");
                        }
                    }
                    break;
                    /****************************/
                    /* MI-: Sports Type         */
                    /****************************/
                case GMD_LEAGUE_TYPE_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(pData->gmdLeague[*count].lt,
                            sizeof(char),
                            GMD_LEAGUE_TYPE_MAX,
                            &service->leagueDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid League Type Field");
                        }
                    }
                    break;
                    /****************************/
                    /* MI-: Sports Flash        */
                    /****************************/
                case GMD_LEAGUE_SF_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(&pData->gmdLeague[*count].sfe,
                            sizeof(char), 0,
                            &service->leagueDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Sports Flash Field");
                        }
                    } else {
                        ERROR_PKT("Missing Mandatory Sports Flash Field");
                        rc = SXM_E_ERROR;
                    }
                    break;
                    /****************************/
                    /* MI-: League Tier         */
                    /****************************/
                case GMD_LEAGUE_TIER_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(&pData->gmdLeague[*count].sft,
                            sizeof(char), 0,
                            &service->leagueDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Sports Tier Field");
                        }
                    } else {
                        ERROR_PKT("Missing Mandatory Sports Flash Field");
                        rc = SXM_E_ERROR;
                    }
                    break;
                    /************************************/
                    /* MI-Unknown for this code version */
                    /************************************/
                default:
                    /* not known entry need to skip */
                    rc = SKIP_TDS(&(service->leagueDef->label[labelCount]));
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Error while skipping unknown Label ID: %u (%s)",
                            service->leagueDef->label[labelCount].lbid,
                            sxm_sdk_format_result(rc));
                        break;
                    }
                    DEBUG_PKT("Skipped unknown Label ID %u",
                        service->leagueDef->label[labelCount].lbid);
                    break;
            }

            if ((pkt->err != 0) || (rc != SXM_E_OK)) {
                rc = SXM_E_ERROR;
                break;
            }
        }

        if (rc == SXM_E_ERROR) {
            ERROR_PKT("Leagues Table parsing error, label[%u] mi: %u",
                labelCount, service->leagueDef->label[labelCount].lbid);
            break;
        }

        *count = (UINT16)(*count + 1);
        size = (UINT32)(pkt->e - pkt->b);
    }
    return ((rc == SXM_E_OK) && (*count > 0)) ? TRUE : FALSE;
}

/***********************************************************************************
 * This function parses data from TDS table entry packets for Preset names
 * and saves it.
 *
 * \param[in]   pkt             Pointer to packet data.
 * \param[in]   pData           Pointer to the area to save data.
 *
 * \retval      TRUE            Success
 * \retval      FALSE           Failure
 ***********************************************************************************/
static BOOL sxm_gmd_preset_table_parse(SXMBitBuff *pkt, gmdPresetStruct *pData) {
    UINT16 *count = &service->gmdAUPreset.lbCount;
    INT32 rc = SXM_E_OK;
    UINT32 size = (UINT32)(pkt->e - pkt->b);
    UINT16 labelCount;

    while ((size >= SXM_GMD_AU_MIN_SIZE) && (rc == SXM_E_OK)) {
        for (labelCount = 0; (labelCount < service->presetDef->lbno); labelCount++) {
            switch (service->presetDef->label[labelCount].lbid) {
                /****************************/
                /* MI-: Preset Order        */
                /****************************/
                case GMD_PRESET_ORDER_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(&pData->gmdPreset[*count].order,
                            sizeof(char), 0,
                            &service->presetDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Preset Order Field");
                        }
                    } else {
                        ERROR_PKT("Missing Mandatory Preset Order Field");
                        rc = SXM_E_ERROR;
                    }
                    break;
                    /****************************/
                    /* MI-: Preset ID           */
                    /****************************/
                case GMD_PRESET_ID_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(&pData->gmdPreset[*count].id,
                            sizeof(char), 0,
                            &service->presetDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Preset ID Field");
                        }
                    } else {
                        ERROR_PKT("Missing Mandatory Preset ID Field");
                        rc = SXM_E_ERROR;
                    }
                    break;
                    /**********************************/
                    /* MI-: Internal Sequence Number  */
                    /**********************************/
                case GMD_PRESET_SEQ_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(&pData->gmdPreset[*count].seq,
                            sizeof(char), 0,
                            &service->presetDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Sequence Number Field");
                        }
                    } else {
                        ERROR_PKT("Missing Mandatory Sequence Number Field");
                        rc = SXM_E_ERROR;
                    }
                    break;
                    /****************************/
                    /* MI-: Preset Short        */
                    /****************************/
                case GMD_PRESET_SHORT_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(pData->gmdPreset[*count].sn,
                            sizeof(char),
                            GMD_FEATURED_FAVORITES_BANK_TITLE_SHORT_MAX,
                            &service->presetDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Short Name Field");
                        }
                    }
                    break;
                    /****************************/
                    /* MI-: Preset Long         */
                    /****************************/
                case GMD_PRESET_LONG_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(pData->gmdPreset[*count].mn,
                            sizeof(char),
                            GMD_FEATURED_FAVORITES_BANK_TITLE_LONG_MAX,
                            &service->presetDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Long Name Field");
                            break;
                        }
                    }
                    break;
                    /****************************/
                    /* MI-: Verbose             */
                    /****************************/
                case GMD_PRESET_VERBOSE_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(pData->gmdPreset[*count].ln,
                            sizeof(char),
                            GMD_FEATURED_FAVORITES_BANK_TITLE_VERBOSE_MAX,
                            &service->presetDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Verbose Field");
                            break;
                        }
                    }
                    break;
                    /****************************/
                    /* MI-: Description         */
                    /****************************/
                case GMD_PRESET_DESCRIPTION_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(pData->gmdPreset[*count].en,
                            sizeof(char),
                            GMD_FEATURED_FAVORITES_BANK_DESCRIPTION_MAX,
                            &service->presetDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            DEBUG_PKT("Invalid Description Field");
                            break;
                        }
                    }
                    break;
                    /**********************************/
                    /* MI-: Purpose                   */
                    /**********************************/
                case GMD_PRESET_PURPOSE_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS(&pData->gmdPreset[*count].purpose,
                            sizeof(char), 0,
                            &service->presetDef->label[labelCount]);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Purpose Field");
                        }
                    } else {
                        ERROR_PKT("Missing Mandatory Purpose Field");
                        rc = SXM_E_ERROR;
                    }
                    break;
                    /**********************************/
                    /* MI-: Array 1                   */
                    /**********************************/
                case GMD_PRESET_ARRAY1_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS_ARRAY(pData->gmdPreset[*count].bank1,
                            sizeof(UINT16),
                            GMD_FEATURED_FAVORITES_BANK_ARRANGEMENT_MAX,
                            &service->presetDef->label[labelCount],
                            (UINT32 *)&pData->gmdPreset[*count].bc1);
                        if ((rc != SXM_E_OK) ||(pData->gmdPreset[*count].bc1 == 0) ) {
                            ERROR_PKT("Invalid Array 1 Field");
                            rc = SXM_E_ERROR;
                        }
                    } else {
                        ERROR_PKT("Missing Mandatory Array 1 Field");
                        rc = SXM_E_ERROR;
                    }
                    break;
                    /**********************************/
                    /* MI-: Array 2                   */
                    /**********************************/
                case GMD_PRESET_ARRAY2_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS_ARRAY(pData->gmdPreset[*count].bank2,
                            sizeof(UINT16),
                            GMD_FEATURED_FAVORITES_BANK_ARRANGEMENT_MAX,
                            &service->presetDef->label[labelCount],
                            (UINT32 *)&pData->gmdPreset[*count].bc2);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Array 1 Field");
                        }
                    }
                    break;
                    /**********************************/
                    /* MI-: Array 3                   */
                    /**********************************/
                case GMD_PRESET_ARRAY3_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS_ARRAY(pData->gmdPreset[*count].bank3,
                            sizeof(UINT16),
                            GMD_FEATURED_FAVORITES_BANK_ARRANGEMENT_MAX,
                            &service->presetDef->label[labelCount],
                            (UINT32 *)&pData->gmdPreset[*count].bc3);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Array 3 Field");
                        }
                    }
                    break;
                    /**********************************/
                    /* MI-: Array 4                   */
                    /**********************************/
                case GMD_PRESET_ARRAY4_MI:
                    if (FLAG()) {
                        rc = NEXT_TDS_ARRAY(pData->gmdPreset[*count].bank4,
                            sizeof(UINT16),
                            GMD_FEATURED_FAVORITES_BANK_ARRANGEMENT_MAX,
                            &service->presetDef->label[labelCount],
                            (UINT32 *)&pData->gmdPreset[*count].bc4);
                        if (rc != SXM_E_OK) {
                            ERROR_PKT("Invalid Array 4 Field");
                        }
                    }
                    break;

                    /*******************************************************/
                    /* MI-: DST (constant sent in different msg)           */
                    /*******************************************************/
                case GMD_PRESET_DST_MI:
                    break;

                    /************************************/
                    /* MI-Unknown for this code version */
                    /************************************/
                default:
                    /* not known entry need to skip */
                    rc = SKIP_TDS(&(service->presetDef->label[labelCount]));
                    if (rc != SXM_E_OK) {
                        ERROR_PKT("Error while skipping unknown Label ID: %u (%s)",
                            service->presetDef->label[labelCount].lbid,
                            sxm_sdk_format_result(rc));
                        break;
                    }
                    DEBUG_PKT("Skipped unknown Label ID %u",
                        service->presetDef->label[labelCount].lbid);
                    break;
            }

            if ((pkt->err != 0) || (rc != SXM_E_OK)) {
                rc = SXM_E_ERROR;
                break;
            }
        }

        if (rc == SXM_E_ERROR) {
            ERROR_PKT("Presets Table parsing error, label[%u] mi: %u",
                labelCount, service->presetDef->label[labelCount].lbid);
            break;
        }

        *count = (UINT16)(*count + 1);
        size = (UINT32)(pkt->e - pkt->b);
    }
    return ((rc == SXM_E_OK) && (*count > 0)) ? TRUE : FALSE;
}

/***********************************************************************************
 * This function sets a pointer to the current table for the selected Global Metadata.
 *
 * \param[in]   type            The type of Metadata table to check. GMD_CITY_TABLE_ID,
 *                                                                   GMD_TEAM_TABLE_ID,
 *                                                                   GMD_LEAGUE_TABLE_ID,
 *                                                                   GMD_PRESET_TABLE_ID
 *
 * \retval Pointer to the current table.
 *
 ***********************************************************************************/
static void *sxm_gmd_get_current_table(gmdTIDs type) {
    void *res = NULL;
    SXMgmdHeader *pHeader0;
    SXMgmdHeader *pHeader1;
    void *pSlot0;
    void *pSlot1;

    switch (type) {
        case GMD_CITY_TABLE_ID:
            pHeader0 = &service->pCycleCityData->slot0.header;
            pHeader1 = &service->pCycleCityData->slot1.header;
            pSlot0 = &service->pCycleCityData->slot0;
            pSlot1 = &service->pCycleCityData->slot1;
            break;
        case GMD_TEAM_TABLE_ID:
            pHeader0 = &service->pCycleTeamData->slot0.header;
            pHeader1 = &service->pCycleTeamData->slot1.header;
            pSlot0 = &service->pCycleTeamData->slot0;
            pSlot1 = &service->pCycleTeamData->slot1;
            break;
        case GMD_LEAGUE_TABLE_ID:
            pHeader0 = &service->pCycleLeagueData->slot0.header;
            pHeader1 = &service->pCycleLeagueData->slot1.header;
            pSlot0 = &service->pCycleLeagueData->slot0;
            pSlot1 = &service->pCycleLeagueData->slot1;
            break;
        case GMD_PRESET_TABLE_ID:
            pHeader0 = &service->pCyclePresetData->slot0.header;
            pHeader1 = &service->pCyclePresetData->slot1.header;
            pSlot0 = &service->pCyclePresetData->slot0;
            pSlot1 = &service->pCyclePresetData->slot1;
            break;
        default:
            pHeader0 = NULL;
            pHeader1 = NULL;
            pSlot0 = NULL;
            pSlot1 = NULL;
            break;
    }
    if ((pSlot0 == NULL) || (pSlot1 == NULL)) {
        ERROR_PKT(" NULL slot pointer");
    } else if ((pHeader0->fCurrent == TRUE) && (pHeader1->fCurrent == FALSE)) {
        res = pSlot0;
    }
    /* received version is not the CURRENT, then save as the NEXT version */
    else if ((pHeader0->fCurrent == FALSE) && (pHeader1->fCurrent == TRUE)) {
        res = pSlot1;
    }
    return res;
}

/***********************************************************************************
 * This function returns the current version number for the selected GMD table.
 *
 * \param[in]   version     a caller-provided pointer to extract the version number
 *
 * Note: If there is no valid current version or some parameter is invalid then
 * the caller-provided memory is set to -1 to indicate no valid version exists.
 *
 ***********************************************************************************/
static void sxm_gmd_get_current_version(gmdTIDs type, INT32 *version) {
    SXMgmdHeader *pHeader0 = NULL;
    SXMgmdHeader *pHeader1 = NULL;

    switch (type) {
        case GMD_CITY_TABLE_ID:
            pHeader0 = &service->pCycleCityData->slot0.header;
            pHeader1 = &service->pCycleCityData->slot1.header;
            break;
        case GMD_TEAM_TABLE_ID:
            pHeader0 = &service->pCycleTeamData->slot0.header;
            pHeader1 = &service->pCycleTeamData->slot1.header;
            break;
        case GMD_LEAGUE_TABLE_ID:
            pHeader0 = &service->pCycleLeagueData->slot0.header;
            pHeader1 = &service->pCycleLeagueData->slot1.header;
            break;
        case GMD_PRESET_TABLE_ID:
            pHeader0 = &service->pCyclePresetData->slot0.header;
            pHeader1 = &service->pCyclePresetData->slot1.header;
            break;
    }
    /* something went wrong, set return value to -1 to indicate invalid version */
    if ((pHeader0 == NULL) || (pHeader1 == NULL)) {
        *version = -1;
    } else if ((pHeader0->fCurrent == TRUE) && (pHeader0->fValid == TRUE)) {
        *version = pHeader0->version;
    } else if ((pHeader1->fCurrent == TRUE) && (pHeader1->fValid == TRUE)) {
        *version = pHeader1->version;
    }
    /* no valid version found set return value to -1 */
    else {
        *version = -1;
    }

    return;
}

/***********************************************************************************
 * This function returns the current league version number .
 *
 * \param[in]   pVerLeague      a pointer to extract the league version number
 *
 * \retval SXM_E_OK             league version is valid.
 * \retval SXM_E_NOENT          No league version (aka no league table received so far)
 * \retval SXM_E_STATE          Extraction not started.
 *
 ***********************************************************************************/
INT32 sxm_gmd_ver_league_extract(INT32 *pVerLeague) {
    INT32 rc;

    if (service->isTableLocked == TRUE) {
        sxm_gmd_get_current_version(GMD_LEAGUE_TABLE_ID, pVerLeague);
        rc = (*pVerLeague == -1) ? SXM_E_NOENT : SXM_E_OK;
    } else {
        rc = SXM_E_STATE;
    }
    return rc;
}

/***********************************************************************************
 * This function returns the current team version number .
 *
 * \param[in]   pVerTeam      a pointer to extract the team version number
 *
 * \retval SXM_E_OK             team version is valid.
 * \retval SXM_E_NOENT          No team version (aka no team table received so far)
 * \retval SXM_E_STATE          Extraction not started.
 *
 ***********************************************************************************/
INT32 sxm_gmd_ver_team_extract(INT32 *pVerTeam) {
    INT32 rc;

    if (service->isTableLocked == TRUE) {
        sxm_gmd_get_current_version(GMD_TEAM_TABLE_ID, pVerTeam);
        rc = (*pVerTeam == -1) ? SXM_E_NOENT : SXM_E_OK;
    } else {
        rc = SXM_E_STATE;
    }
    return rc;
}

/***********************************************************************************
 * This function returns the current preset version number .
 *
 * \param[in]   pVerPreset      a pointer to extract the preset version number
 *
 * \retval SXM_E_OK             preset version is valid..
 * \retval SXM_E_NOENT          No preset version (aka no preset table received so far)
 * \retval SXM_E_STATE          Extraction not started.
 *
 ***********************************************************************************/
INT32 sxm_gmd_ver_preset_extract(INT32 *pVerPreset) {
    INT32 rc;

    if (service->isTableLocked == TRUE) {
        sxm_gmd_get_current_version(GMD_PRESET_TABLE_ID, pVerPreset);
        rc = (*pVerPreset == -1) ? SXM_E_NOENT : SXM_E_OK;
    } else {
        rc = SXM_E_STATE;
    }
    return rc;
}

/***********************************************************************************
 * This function returns the current traffic version number .
 *
 * \param[in]   pVerTraffic     a pointer to extract the traffic version number
 *
 * \retval SXM_E_OK             traffic version is valid.
 * \retval SXM_E_NOENT          No preset version (aka no preset table received so far)
 * \retval SXM_E_STATE          Extraction not started.
 *
 ***********************************************************************************/
INT32 sxm_gmd_ver_traffic_extract(INT32 *pVerTraffic) {
    INT32 rc;

    if (service->isTableLocked == TRUE) {
        sxm_gmd_get_current_version(GMD_CITY_TABLE_ID, pVerTraffic);
        rc = (*pVerTraffic == -1) ? SXM_E_NOENT : SXM_E_OK;
    } else {
        rc = SXM_E_STATE;
    }
    return rc;
}


/***********************************************************************************
 * This function starts the protocol.
 *
 * \param[in]   gms             Service pointer used to determine current service, layout, etc.
 *
 * \retval SXM_E_OK             Service protocol start completed successfully.
 * \retval SXM_E_THREAD         Failure, failed to create service's working thread
 * \retval SXM_E_NO_DB          Database does not exist.
 * \retval SXM_E_BAD_DB         Database is corrupt.
 *
 ***********************************************************************************/
INT32 sxm_gmd_protocol_start(gmdService *gms) {
    INT32 rc = SXM_E_OK;

    service = gms;
    /* initialize pointers to current tables */
    service->pTrafficCurr = NULL;
    service->pTeamCurr = NULL;
    service->pLeagueCurr = NULL;
    service->pPresetCurr = NULL;

    service->savePreset.update = FALSE;
    service->savePreset.version = 0;
    /* first read the version table from stored file */
    rc = sxm_gmd_cfile_open();
    if (rc == SXM_E_OK) {
        SXM_WBMD_VER verList;
        INT32 verRC;

        service->blockUpdate = (UINT16)0;
        service->isTableLocked = FALSE;

        /* get current table version numbers from Version Table, if available
           Note that Preset does not have an entry in Version Table so it is
           handled separately below */
        verRC = sxm_wbmd_ver_extract(&verList);
        DATA_LOCK();
        if (verRC == SXM_E_OK) {
            /* make sure the version data is valid before using */
            if ((verList.valid & WBMD_VER_CITY_VALID) != 0) {
                nextCityVer = verList.cityVer;
                sxm_gmd_set_current(nextCityVer,
                    &service->pCycleCityData->slot0.header,
                    &service->pCycleCityData->slot1.header);
            }
            if ((verList.valid & WBMD_VER_TEAM_VALID) != 0) {
                nextTeamVer = verList.teamVer;
                sxm_gmd_set_current(nextTeamVer,
                    &service->pCycleTeamData->slot0.header,
                    &service->pCycleTeamData->slot1.header);
            }
            if ((verList.valid & WBMD_VER_LEAGUE_VALID) != 0) {
                nextLeagueVer = verList.leagueVer;
                sxm_gmd_set_current(nextLeagueVer,
                    &service->pCycleLeagueData->slot0.header,
                    &service->pCycleLeagueData->slot1.header);
            }
        }

        service->pTrafficCurr = (gmdTrafficStruct *)sxm_gmd_get_current_table(GMD_CITY_TABLE_ID);
        service->pTeamCurr = (gmdTeamStruct *)sxm_gmd_get_current_table(GMD_TEAM_TABLE_ID);
        service->pLeagueCurr = (gmdLeagueStruct *)sxm_gmd_get_current_table(GMD_LEAGUE_TABLE_ID);
        service->pPresetCurr = (gmdPresetStruct *)sxm_gmd_get_current_table(GMD_PRESET_TABLE_ID);

        DATA_UNLOCK();

        /* start thread to handle version updates from the WBMD Version Table thread */
        service->going = TRUE;
        if (sxm_thread_create(&service->thread, &gThreadAttrs, &sxm_gmd_msg_thread, NULL) != SXM_EPAL_OK) {
            ERROR_PKT("Thread creation failed");
            sxm_cfile_close(service->pCycle, NULL);
            /* if cycle file data pointer is defined then it needs to be freed now */
            if (service->pCycleData != NULL) {
                sxe_free(service->pCycleData);
            }
            service->going = FALSE;
            rc = SXM_E_THREAD;
        }
    }
    return rc;
}

/***********************************************************************************
 * This function stops the protocol.
 * Close the tfile if it is still open. Then clear the pointer
 * to the service related data.
 *
 * \param[in]   ims     Service pointer used to determine current service, layout, etc.
 *
 * \retval SXM_E_OK     Service protocol stop completed successfully.
 * \retval SXM_E_PIPE   Unable to commit C-File.
 *
 ***********************************************************************************/
INT32 sxm_gmd_protocol_stop(void) {
    INT32 rc = SXM_E_OK;

    /* clear pointers to current tables */
    DATA_LOCK();
    service->pTrafficCurr = NULL;
    service->pTeamCurr = NULL;
    service->pLeagueCurr = NULL;
    service->pPresetCurr = NULL;

    service->blockUpdate = (UINT16)0;
    service->isTableLocked = FALSE;

    service->savePreset.update = FALSE;
    service->savePreset.version = 0;

    DATA_UNLOCK();

    /* send event to make sure the thread is unlocked */
    sxm_gmd_send_message(NULL, 0, GMD_STOP_THREAD);

    /* stop the thread */
    sxm_thread_join(service->thread);

    /* cycle file */
    if (service->pCycle) {
        /* commit this database table */
        rc = sxm_gmd_cfile_commit(NULL);
        if (rc != SXM_E_OK) {
            ERROR_PKT("unable to store C-File.");
        }

        /* done with the cycle file */
        sxm_cfile_close(service->pCycle, NULL);
    }

    /* if cycle file data pointer is defined then it needs to be freed now */
    if (service->pCycleData != NULL) {
        sxe_free(service->pCycleData);
    }
    /* when everything else is done the static pointer service must be set to NULL */
    service = NULL;

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Start GMD Table read and prevent version updates.
 *
 * GMD Table updates must not be allowed while accessing any of the tables. When
 * a service needs to access tables this function is called. A counter that keeps
 * track of how many services are accessing tables is incremented. If this
 * counter is not 0 then a GMD table update is blocked. This makes sure a service
 * will not access information from two different tables due to an update in the
 * middle of the access process.
 *
 ********************************************************************************/
void sxm_gmd_protocol_lock(void) {

    DATA_LOCK();

    service->blockUpdate = (UINT16)(service->blockUpdate + 1);
    service->isTableLocked = TRUE;

    DATA_UNLOCK();

    return;
}

/*****************************************************************************//**
 *
 * \brief Finish GMD Table read and allow version updates.
 *
 * GMD Table updates must not be allowed while accessing any of the tables. When
 * a service is done accessing tables this function is called. A counter that keeps
 * track of how many services are accessing tables is decremented. If that counter
 * reaches 0 then no services are accessing tables and they may be updated if needed.
 *
 ********************************************************************************/
void sxm_gmd_protocol_unlock(void) {
    SXM_WBMD_VER pVer;
    BOOL doUpdate = FALSE;

    DATA_LOCK();

    if (service->blockUpdate > (UINT16)0) {
        service->blockUpdate = (UINT16)(service->blockUpdate - 1);
    }
    if (service->blockUpdate == (UINT16)0) {
        service->isTableLocked = FALSE;
        doUpdate = TRUE;
    }
    DATA_UNLOCK();

    if (doUpdate == TRUE) {
        sxm_wbmd_ver_extract(&pVer);
        sxm_gmd_ver_update(&pVer);
    }

    return;
}

/*****************************************************************************//**
 *
 * \brief Update C-File with Default Tables for Global Metadata.
 *
 * If the GMD C-File is missing any tables at startup then this function will read
 * the needed default tables out of a T-File containing the GMD defaults. The tables
 * will be written to the correct locations and defined as Current to provide a
 * good out-of-box experience. If read successfully the tables will also be marked
 * to be written to the C-File when a C-File save occurs.
 *
 * \retval SXM_E_OK     Load complete.
 * \retval SXM_E_PIPE   Failed to open file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
static int sxm_gmd_load_default_metadata(UINT8 fDefault) {
    SXMTFile *metadef = NULL;
    const void *block = NULL;
    int ret = SXM_E_OK;

    do {
        uint schema, bsize, size, blocks;
        const GMDRootHeader *metaroot;

        metadef = sxm_tfile_open(GMD_DB_FILE_TYPE,
                                 SXM_GMD_SERVICE_NAME,
                                 GMD_TFILE_NAME, "rb",
                                 GMD_FILE_FORMAT,
                                 &schema, &ret);

        if ((ret != SXM_E_OK) || (metadef == NULL)) {
            PLOG_PKT("Failed to open GMD metadata file. rc=%s",
                sxm_sdk_format_result(ret));
            break;
        }

        if (schema != GMD_TFILE_SCHEMA_VERSION) {
            PLOG_PKT("GMD metadata file unsupported "
                "schema version %u", schema);
            ret = SXM_E_BAD_DB;
            break;
        }

        metaroot = (const GMDRootHeader *)sxm_tfile_root(metadef);
        if (metaroot == NULL) {
            ret = SXM_E_BAD_DB;
            ERROR_PKT("Failed to load root block");
            break;
        }

        bsize = sxm_tfile_bsize(metadef);

        DEBUG_API("metadata file version %u, block size %u",
            metaroot->version, bsize);

        if ((fDefault & (1 << GMD_TFILE_SECT_TRAFFIC)) != 0) {
            size = metaroot->meta_map[GMD_TFILE_SECT_TRAFFIC].count * (uint)sizeof(SXMTraffic);
            blocks = (size + bsize - 1) / bsize;
            block = sxm_tfile_alloc_and_read(metadef,
                metaroot->meta_map[GMD_TFILE_SECT_TRAFFIC].idx,
                blocks, NULL, &ret);
            if (NULL == block) {
                ERROR_PKT("Failed to read default traffic data, rc=%d", ret);
                break;
            }
            memcpy(service->pCycleCityData->slot1.gmdTraffic, block, size);
            service->pCycleCityData->slot1.header.version =
                metaroot->meta_map[GMD_TFILE_SECT_TRAFFIC].version;
            service->pCycleCityData->slot1.header.entcnt =
                metaroot->meta_map[GMD_TFILE_SECT_TRAFFIC].count;
            service->pCycleCityData->slot1.header.fValid = TRUE;
            service->pCycleCityData->slot1.header.fCurrent = TRUE;
            SXM_GMD_SAVE_CITY_ENTRY_TABLE;
            DEBUG_PKT("Loaded traffic markets data ver %u, count %u",
                service->pCycleCityData->slot1.header.version,
                service->pCycleCityData->slot1.header.entcnt);

            sxe_free((void*)block);
            block = NULL;
        }

        if ((fDefault & (1 << GMD_TFILE_SECT_LEAGUES)) != 0) {
            size = metaroot->meta_map[GMD_TFILE_SECT_LEAGUES].count * (uint)sizeof(SXMLeague);
            blocks = (size + bsize - 1) / bsize;
            block = sxm_tfile_alloc_and_read(metadef,
                metaroot->meta_map[GMD_TFILE_SECT_LEAGUES].idx,
                blocks, NULL, &ret);
            if (NULL == block) {
                ERROR_PKT("Failed to read default leagues data (rc=%d)", ret);
                break;
            }
            memcpy(service->pCycleLeagueData->slot1.gmdLeague, block, size);
            service->pCycleLeagueData->slot1.header.version =
                metaroot->meta_map[GMD_TFILE_SECT_LEAGUES].version;
            service->pCycleLeagueData->slot1.header.entcnt =
                metaroot->meta_map[GMD_TFILE_SECT_LEAGUES].count;
            service->pCycleLeagueData->slot1.header.fValid = TRUE;
            service->pCycleLeagueData->slot1.header.fCurrent = TRUE;
            SXM_GMD_SAVE_LEAGUE_ENTRY_TABLE;
            DEBUG_API("Loaded leagues data ver %u, count %u",
                service->pCycleLeagueData->slot1.header.version,
                service->pCycleLeagueData->slot1.header.entcnt);

            sxe_free((void*)block);
            block = NULL;
        }

        if ((fDefault & (1 << GMD_TFILE_SECT_TEAMS)) != 0) {
            size = metaroot->meta_map[GMD_TFILE_SECT_TEAMS].count * (uint)sizeof(SXMTeam);
            blocks = (size + bsize - 1) / bsize;
            block = sxm_tfile_alloc_and_read(metadef,
                metaroot->meta_map[GMD_TFILE_SECT_TEAMS].idx,
                blocks, NULL, &ret);
            if (NULL == block) {
                ERROR_PKT("Failed to read default teams data (rc=%d)", ret);
                break;
            }

            memcpy(service->pCycleTeamData->slot1.gmdTeam, block, size);
            service->pCycleTeamData->slot1.header.version =
                metaroot->meta_map[GMD_TFILE_SECT_TEAMS].version;
            service->pCycleTeamData->slot1.header.entcnt =
                metaroot->meta_map[GMD_TFILE_SECT_TEAMS].count;
            service->pCycleTeamData->slot1.header.fValid = TRUE;
            service->pCycleTeamData->slot1.header.fCurrent = TRUE;
            SXM_GMD_SAVE_TEAM_ENTRY_TABLE;
            DEBUG_API("Loaded teams data ver %u, count %u",
                service->pCycleTeamData->slot1.header.version, service->pCycleTeamData->slot1.header.entcnt);
            sxe_free((void*)block);
            block = NULL;
        }

    } while (FALSE);

    if (metadef != NULL) {
        sxm_tfile_close(metadef);
    }

    return ret;
}

/*****************************************************************************//**
 *
 * \brief Internal cfile open.
 *
 * Open the Global Metadata C-File. If the C-File does not exist or is corrupt then
 * create a new C-File with default values.
 *
 * \retval SXM_E_OK     Startup complete.
 * \retval SXM_E_PIPE   Failed to open file.
 * \retval SXM_E_NOMEM  Memory Allocation Failed.
 *
 ********************************************************************************/
static INT32 sxm_gmd_cfile_open(void) {
    INT32 rc = SXM_E_OK;
    SXMCFileValidationResult validationResult = SXM_CFILE_INVALID;

    service->pCycle = sxm_cfile_open_validated(SXM_GMD_SERVICE_NAME,
                            GMD_CYCLE_FILE_NAME, sizeof(gmdCycleData),
                            (ptr*)&service->pCycleData, SXM_GMD_SERVICE_NAME,
                            GMD_CFILE_SCHEMA_VERSION, &validationResult, &rc);
    if (NULL != service->pCycle) {

        if (SXM_CFILE_PARTIALY_VALID == validationResult) {

            /* Reset corrupted sections */

            if (sxm_cfile_check(&service->pCycleData->sFileRoot,
                                GMD_SECTION_CITY_TAB_DEF_OFFSET, FALSE) == 0) {
                rc = sxm_cfile_clear_section(&service->pCycleData->sFileRoot,
                                             GMD_SECTION_CITY_TAB_DEF_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:CITY_TAB_DEF",
                             GMD_SECTION_CITY_TAB_DEF_OFFSET);
                    gmdCityTabDefVer = 0xFFFF;
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:CITY_TAB_DEF",
                              GMD_SECTION_CITY_TAB_DEF_OFFSET);
                }
            }

            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&service->pCycleData->sFileRoot,
                                 GMD_SECTION_TEAM_TAB_DEF_OFFSET, FALSE) == 0)) {

                rc = sxm_cfile_clear_section(&service->pCycleData->sFileRoot,
                                             GMD_SECTION_TEAM_TAB_DEF_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:TEAM_TAB_DEF",
                             GMD_SECTION_TEAM_TAB_DEF_OFFSET);
                    gmdTeamTabDefVer = 0xFFFF;
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:TEAM_TAB_DEF",
                              GMD_SECTION_TEAM_TAB_DEF_OFFSET);
                }
            }

            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&service->pCycleData->sFileRoot,
                                 GMD_SECTION_LEAGUE_TAB_DEF_OFFSET, FALSE) == 0)) {
                rc = sxm_cfile_clear_section(&service->pCycleData->sFileRoot,
                                             GMD_SECTION_LEAGUE_TAB_DEF_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:LEAGUE_TAB_DEF",
                             GMD_SECTION_LEAGUE_TAB_DEF_OFFSET);
                    gmdLeagueTabDefVer = 0xFFFF;
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:LEAGUE_TAB_DEF",
                              GMD_SECTION_LEAGUE_TAB_DEF_OFFSET);
                }
            }

            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&service->pCycleData->sFileRoot,
                                 GMD_SECTION_PRESET_TAB_DEF_OFFSET, FALSE) == 0)) {
                rc = sxm_cfile_clear_section(&service->pCycleData->sFileRoot,
                                             GMD_SECTION_PRESET_TAB_DEF_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:PRESET_TAB_DEF",
                             GMD_SECTION_PRESET_TAB_DEF_OFFSET);
                    gmdPresetTabDefVer = 0xFFFF;
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:PRESET_TAB_DEF",
                              GMD_SECTION_PRESET_TAB_DEF_OFFSET);
                }
            }

            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&service->pCycleData->sFileRoot,
                                 GMD_SECTION_CITY_TAB_ENTRY_OFFSET, FALSE) == 0)) {
                rc = sxm_cfile_clear_section(&service->pCycleData->sFileRoot,
                                             GMD_SECTION_CITY_TAB_ENTRY_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:CITY_TAB_ENTRY",
                             GMD_SECTION_CITY_TAB_ENTRY_OFFSET);
                    service->pCycleCityData = NULL;
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:CITY_TAB_ENTRY",
                              GMD_SECTION_CITY_TAB_ENTRY_OFFSET);
                }
            }

            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&service->pCycleData->sFileRoot,
                                 GMD_SECTION_TEAM_TAB_ENTRY_OFFSET, FALSE) == 0)) {
                rc = sxm_cfile_clear_section(&service->pCycleData->sFileRoot,
                                             GMD_SECTION_TEAM_TAB_ENTRY_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:TEAM_TAB_ENTRY",
                             GMD_SECTION_TEAM_TAB_ENTRY_OFFSET);
                    service->pCycleTeamData = NULL;
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:TEAM_TAB_ENTRY",
                              GMD_SECTION_TEAM_TAB_ENTRY_OFFSET);
                }
            }

            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&service->pCycleData->sFileRoot,
                                 GMD_SECTION_LEAGUE_TAB_ENTRY_OFFSET, FALSE) == 0)) {
                rc = sxm_cfile_clear_section(&service->pCycleData->sFileRoot,
                                             GMD_SECTION_LEAGUE_TAB_ENTRY_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:LEAGUE_TAB_ENTRY",
                             GMD_SECTION_LEAGUE_TAB_ENTRY_OFFSET);
                    service->pCycleLeagueData = NULL;
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:LEAGUE_TAB_ENTRY",
                              GMD_SECTION_LEAGUE_TAB_ENTRY_OFFSET);
                }
            }

            if ((SXM_E_OK == rc) &&
                (sxm_cfile_check(&service->pCycleData->sFileRoot,
                                 GMD_SECTION_PRESET_TAB_ENTRY_OFFSET, FALSE) == 0)) {
                rc = sxm_cfile_clear_section(&service->pCycleData->sFileRoot,
                                        GMD_SECTION_PRESET_TAB_ENTRY_OFFSET);
                if (SXM_E_OK == rc) {
                    WARN_PKT("Cleared CFile section[%u]:PRESET_TAB_ENTRY",
                             GMD_SECTION_PRESET_TAB_ENTRY_OFFSET);
                    service->pCyclePresetData = NULL;
                }
                else {
                    ERROR_PKT("Failed to clear CFile section[%u]:PRESET_TAB_ENTRY",
                             GMD_SECTION_PRESET_TAB_ENTRY_OFFSET);
                }
            }
        }
        else if (SXM_CFILE_FULLY_VALID != validationResult) {
            /* Set the error here to reset the whole file below */
            rc = SXM_E_CORRUPT;
        }

        while (SXM_E_OK != rc) {
            /* Need to reset the whole file */

            memset(service->pCycleData, 0, sizeof(gmdCycleData));
            sxm_cfile_set_format(&service->pCycleData->sFileRoot,
                SXM_GMD_SERVICE_NAME, GMD_CFILE_SCHEMA_VERSION);

            /* Table definition sections */

            rc = sxm_cfile_add_section(&service->pCycleData->sFileRoot,
                                GMD_SECTION_CITY_TAB_DEF_OFFSET,
                                CSIZE(WbmdDefTable, GMD_TABLE_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:CITY_TAB_DEF (%s)",
                    GMD_SECTION_CITY_TAB_DEF_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(&service->pCycleData->sFileRoot,
                                    GMD_SECTION_TEAM_TAB_DEF_OFFSET,
                                    CSIZE(WbmdDefTable, GMD_TABLE_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TEAM_TAB_DEF (%s)",
                    GMD_SECTION_TEAM_TAB_DEF_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(&service->pCycleData->sFileRoot,
                                GMD_SECTION_LEAGUE_TAB_DEF_OFFSET,
                                CSIZE(WbmdDefTable, GMD_TABLE_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:LEAGUE_TAB_DEF (%s)",
                    GMD_SECTION_LEAGUE_TAB_DEF_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(&service->pCycleData->sFileRoot,
                                GMD_SECTION_PRESET_TAB_DEF_OFFSET,
                                CSIZE(WbmdDefTable, GMD_TABLE_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:PRESET_TAB_DEF (%s)",
                    GMD_SECTION_PRESET_TAB_DEF_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* Table entry sections */

            rc = sxm_cfile_add_section(&service->pCycleData->sFileRoot,
                                GMD_SECTION_CITY_TAB_ENTRY_OFFSET,
                                CSIZE(gmdCityVersion, GMD_TABLE_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:CITY_TAB_ENTRY (%s)",
                    GMD_SECTION_CITY_TAB_ENTRY_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(&service->pCycleData->sFileRoot,
                                GMD_SECTION_TEAM_TAB_ENTRY_OFFSET,
                                CSIZE(gmdTeamVersion, GMD_TABLE_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:TEAM_TAB_ENTRY (%s)",
                    GMD_SECTION_TEAM_TAB_ENTRY_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(&service->pCycleData->sFileRoot,
                                GMD_SECTION_LEAGUE_TAB_ENTRY_OFFSET,
                                CSIZE(gmdLeagueVersion, GMD_TABLE_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:LEAGUE_TAB_ENTRY (%s)",
                    GMD_SECTION_LEAGUE_TAB_ENTRY_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_cfile_add_section(&service->pCycleData->sFileRoot,
                                GMD_SECTION_PRESET_TAB_ENTRY_OFFSET,
                                CSIZE(gmdPresetVersion, GMD_TABLE_DEF_NUM));
            if (SXM_E_OK != rc) {
                ERROR_PKT("Failed to add CFile section[%u]:PRESET_TAB_ENTRY (%s)",
                    GMD_SECTION_PRESET_TAB_ENTRY_OFFSET, sxm_sdk_format_result(rc));
                break;
            }

            /* Re-initialize the table parameters */
            gmdCityTabDefVer = 0xFFFF;
            gmdTeamTabDefVer = 0xFFFF;
            gmdLeagueTabDefVer = 0xFFFF;
            gmdPresetTabDefVer = 0xFFFF;
            service->pCycleCityData = NULL;
            service->pCycleTeamData = NULL;
            service->pCycleLeagueData = NULL;
            service->pCyclePresetData = NULL;

            if (SXM_CFILE_NOT_INITIALIZED == validationResult) {
                DEBUG_PKT("Created CFile");
            }
            else {
                WARN_PKT("Reset CFile");
            }
        }

        /* Check if the file was corrupted */
        if ((SXM_E_OK == rc) && (SXM_CFILE_FULLY_VALID != validationResult)) {
            rc = sxm_cfile_secure_all(service->pCycle, &service->pCycleData->sFileRoot, NULL);
            if (SXM_E_OK == rc) {
                DEBUG_PKT("Saved CFile to correct corruption");
            }
            else {
                ERROR_PKT("Failed to save CFile (%s)", sxm_sdk_format_result(rc));
            }
        }

        if (SXM_E_OK == rc) {

            UINT8 fDefault = 0;

            /* Initialize the instances */
            sxm_gmd_tab_instance_init();

            /* if any tables are not defined then use default table */
            if ((service->pCycleCityData == NULL) ||
                ((service->pCycleCityData->slot0.header.fValid != TRUE) &&
                 (service->pCycleCityData->slot1.header.fValid != TRUE))) {
                /* get default Traffic City Table */
                fDefault = fDefault | (1 << GMD_TFILE_SECT_TRAFFIC);
            }

            if ((service->pCycleTeamData == NULL) ||
                ((service->pCycleTeamData->slot0.header.fValid != TRUE) &&
                 (service->pCycleTeamData->slot1.header.fValid != TRUE))) {
                /* get default Sports Team Table */
                fDefault = fDefault | (1 << GMD_TFILE_SECT_TEAMS);
            }

            if ((service->pCycleLeagueData == NULL) ||
                ((service->pCycleLeagueData->slot0.header.fValid != TRUE) &&
                 (service->pCycleLeagueData->slot1.header.fValid != TRUE))) {
                /* get default Sports League Table */
                fDefault = fDefault | (1 << GMD_TFILE_SECT_LEAGUES);
            }

            if (fDefault != 0) {
                /* If any flags set then at least part of the C-File is missing,
                   so try to fill missing sections with default data */
                (void)sxm_gmd_load_default_metadata(fDefault);
            }
        }

        if (SXM_E_OK != rc) {
            /* Cleanup */
            sxe_free(service->pCycleData);
            service->pCycleData = NULL;

            sxm_cfile_close(service->pCycle, NULL);
            service->pCycle = NULL;
        }
    }
    else
    {
        ERROR_PKT("Failed to load CFile (%s)", sxm_sdk_format_result(rc));
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief This function initializes the GMD table instance
 *
 * \param[in] none
 *
 * \retval none
 *
 *********************************************************************************/
static void sxm_gmd_tab_instance_init(void) {

    /* definitions */
    service->cityDef = (WbmdDefTable *)sxm_cfile_base_section(&service->pCycleData->sFileRoot, GMD_SECTION_CITY_TAB_DEF_OFFSET);
    service->teamDef = (WbmdDefTable *)sxm_cfile_base_section(&service->pCycleData->sFileRoot, GMD_SECTION_TEAM_TAB_DEF_OFFSET);
    service->leagueDef = (WbmdDefTable *)sxm_cfile_base_section(&service->pCycleData->sFileRoot, GMD_SECTION_LEAGUE_TAB_DEF_OFFSET);
    service->presetDef = (WbmdDefTable *)sxm_cfile_base_section(&service->pCycleData->sFileRoot, GMD_SECTION_PRESET_TAB_DEF_OFFSET);
    /* entries */
    service->pCycleCityData = (gmdCityVersion *)sxm_cfile_base_section(&service->pCycleData->sFileRoot, GMD_SECTION_CITY_TAB_ENTRY_OFFSET);
    service->pCycleTeamData = (gmdTeamVersion *)sxm_cfile_base_section(&service->pCycleData->sFileRoot, GMD_SECTION_TEAM_TAB_ENTRY_OFFSET);
    service->pCycleLeagueData = (gmdLeagueVersion *)sxm_cfile_base_section(&service->pCycleData->sFileRoot, GMD_SECTION_LEAGUE_TAB_ENTRY_OFFSET);
    service->pCyclePresetData = (gmdPresetVersion *)sxm_cfile_base_section(&service->pCycleData->sFileRoot, GMD_SECTION_PRESET_TAB_ENTRY_OFFSET);

    return;
}

/***************************************************************************//**
 *
 * This private function to commit cycle file sections.
 *
 * \param[out] pStat I/O statistics if requested
 *
 * \retval SXM_E_OK    Data has been written to file system successfully.
 * \retval SXM_E_PIPE  Unable to commit C-File.
 *
 * \note  The requested section is written to disk, the section
 *        values are updated in the root block, and the root block is the
 *        written.
 *
 ******************************************************************************/
int sxm_gmd_cfile_commit(SXMIOStat *pStat) {
    INT32 rc = SXM_E_OK, num;
    const UINT32 sections_update = service->gmdCycleSectionUpdate;
    gmdSectionIDs sec;
    /********************************/
    /* SAVING Assignment TABLE      */
    /********************************/
    for (sec = GMD_SECTION_DEF_OFFSET_FIRST; sec < GMD_SECTION_DEF_OFFSET_LAST; ++sec) {
        /* does the table need saving ? */
        if (ISBITSET(service->gmdCycleSectionUpdate, sec)) {
            /* table need updating */
            num = sxm_cfile_secure(service->pCycle, &service->pCycleData->sFileRoot, sec, pStat);
            if (num <= 0) {
                ERROR_PKT("Unable to store C-File section #%d", (int)sec);
                BITCLR(service->gmdCycleSectionUpdate, sec);
            }
        }
    }

    /***********************************/
    /* SAVING ROOT                     */
    /***********************************/
    /* safety check on the section total counts before saving root */
    if (service->gmdCycleSectionUpdate != 0U) {
        num = sxm_cfile_commit(service->pCycle, &service->pCycleData->sFileRoot, pStat);
        if (num <= 0) {
            ERROR_PKT("CFile commit failed");
            rc = SXM_E_PIPE;
        }
    }

    if (sections_update != service->gmdCycleSectionUpdate) {
        ERROR_PKT("Not all CFile sections are saved");
        rc = SXM_E_PIPE;
    }

    service->gmdCycleSectionUpdate ^= sections_update;

    return rc;
}

/*******************************************************************************
* Switch to new GMD tables if necessary.
* This function checks the Version of Version tables. It then compares valid
* versions from the table against current table versions. If the versions do not
* match and the new version is stored then switch to the table with the new version.
*
* \param[in]        pVer:  Pointer to Version Table data.
*
* \note: If any GMD table is being read then this function is exited without switching.
*
********************************************************************************/
void sxm_gmd_ver_update(SXM_WBMD_VER *pVer) {
    BOOL new_city_table = FALSE;
    BOOL new_team_table = FALSE;
    BOOL new_league_table = FALSE;
    BOOL new_preset_table = FALSE;
    INT32 currVersion;

    /* first check for all GMD tables included in the Version of Versions table */
    if (pVer != NULL) {
        DATA_LOCK();
        /* check Version information to make sure it is valid before using */
        if ((pVer->valid & WBMD_VER_CITY_VALID) != 0) {
            /* check version from table against local version for each table, if they do not match then update the current table */
            sxm_gmd_get_current_version(GMD_CITY_TABLE_ID, &currVersion);
            if (currVersion != pVer->cityVer) {
                nextCityVer = pVer->cityVer;
                /* determine which table is current, if there is a change in current table then set flag to notify user */
                new_city_table = sxm_gmd_set_current(pVer->cityVer,
                    &service->pCycleCityData->slot0.header,
                    &service->pCycleCityData->slot1.header);
                service->pTrafficCurr = (gmdTrafficStruct *)sxm_gmd_get_current_table(GMD_CITY_TABLE_ID);
            }
        }
        if ((pVer->valid & WBMD_VER_TEAM_VALID) != 0) {
            sxm_gmd_get_current_version(GMD_TEAM_TABLE_ID, &currVersion);
            if (currVersion != pVer->teamVer) {
                nextTeamVer = pVer->teamVer;
                /* determine which table is current, if there is a change in current table then set flag to notify user */
                new_team_table = sxm_gmd_set_current(pVer->teamVer,
                    &service->pCycleTeamData->slot0.header,
                    &service->pCycleTeamData->slot1.header);
                service->pTeamCurr = (gmdTeamStruct *)sxm_gmd_get_current_table(GMD_TEAM_TABLE_ID);
            }
        }
        if ((pVer->valid & WBMD_VER_LEAGUE_VALID) != 0) {
            sxm_gmd_get_current_version(GMD_LEAGUE_TABLE_ID, &currVersion);
            if (currVersion != pVer->leagueVer) {
                nextLeagueVer = pVer->leagueVer;
                /* determine which table is current, if there is a change in current table then set flag to notify user */
                new_league_table = sxm_gmd_set_current(pVer->leagueVer,
                    &service->pCycleLeagueData->slot0.header,
                    &service->pCycleLeagueData->slot1.header);
                service->pLeagueCurr = (gmdLeagueStruct *)sxm_gmd_get_current_table(GMD_LEAGUE_TABLE_ID);
            }
        }

        DATA_UNLOCK();
        /* when done, notify other services that rely on Global Metadata if tables have changed */
        sxm_gmd_notify_services(new_city_table, new_team_table, new_league_table, FALSE);
    }
    /* next check for a pending update of the Preset table, this table not part of Version of Versions table,
       but update could still pend if GMD tables are being extracted by a service */
    DATA_LOCK();
    if (service->savePreset.update == TRUE) {
        new_preset_table = sxm_gmd_set_current(service->savePreset.version,
            &service->pCyclePresetData->slot0.header,
            &service->pCyclePresetData->slot1.header);
        service->pPresetCurr = (gmdPresetStruct *)sxm_gmd_get_current_table(GMD_PRESET_TABLE_ID);
        service->savePreset.update = FALSE;
        service->savePreset.version = 0;
        DATA_UNLOCK();
        /* when done, notify other services that rely on Global Metadata if Preset table changed */
        sxm_gmd_notify_services(FALSE, FALSE, FALSE, new_preset_table);
    } else {
        DATA_UNLOCK();
    }

    return;
}

/*******************************************************************************
* This is the Service Message thread.
* This function runs in an infinite loop, waiting for a message from
* the service message queue. Possible messages include:
*
* GMD_VERSION_UPDATE - This indicates a Table version
* update has taken place. The WBMD Version service will notify the GMD
* service of the update. A message will then be passed to this thread to
* update the version number(s) without blocking the WBMD thread.
*
* GMD_STOP_THREAD - This indicates the Service is stopping. This
* message is sent to make sure this thread does not get stuck waiting for
* a message.
*
* \param[out]        pData:  Pointer to message data.
*
********************************************************************************/
static void sxm_gmd_msg_thread(void *pData) {

    SXM_WBMD_VER *pVer;

    UNUSED_VAR(pData);

    while (service->going == TRUE) {
        SXMQueueMsg msg = { 0U, 0U, NULL };
        if (sxm_queue_get(&service->msgQueue, &msg, SXM_GMD_QUEUE_READ_TIMEOUT) == SXM_E_OK) {
            /* process message */
            switch ((GMD_MSG_TYPE)msg.msgType) {
                case GMD_VERSION_UPDATE:
                    pVer = (SXM_WBMD_VER *)sxm_queue_msg_data(&msg);
                    sxm_gmd_ver_update(pVer);
                    break;

                case GMD_STOP_THREAD:
                    /* exit loop */
                    service->going = FALSE;
                    break;

                default:
                    break;
            }
            /* free message memory */
            sxm_queue_msg_release(&msg);
        }
    }
    return;
}

/***********************************************************************************
* This function is used to forward messages to the cclogo
* Service for processing.
*
* \param[in]    pData      Pointer to message data.
* \param[in]    msgSize    Size of message in bytes.
* \param[in]    msgType    Type of message.
*
* \retval       TRUE       Message was sent to the Service.
* \retval       FALSE      Message failed to be sent to the Service.
*
***********************************************************************************/
BOOL sxm_gmd_send_message(void *pData, uint msgSize, GMD_MSG_TYPE msgType) {
    BOOL rc;
    /* if service is not running ignore it */
    if ((service != NULL) &&
        (sxm_queue_put(&service->msgQueue, pData, msgType, msgSize, MSG_PRIO_NORMAL) == SXM_E_OK)) {
        rc = TRUE;
    } else {
        rc = FALSE;
    }
    return rc;
}

#endif
