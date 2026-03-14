/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_sportslogo.c
 * \author Eugene Lopatukhin
 * \date 6/8/2016
 *
 * Implementation of the SXM SDK for Sports Team and League Date Service
 *
 * \author David Franklin
 * \date 3/17/2020
 *
 * Additions for Sports Team and League High Quality Image Data Service
 *
 ********************************************************************************/
#include <sxm_build.h>
#if SXM_USE_HQ_SPORTSLOGO
#   include "sxm_hqsportslogo_internal.h"
#else
#   include "sxm_sportslogo_internal.h"
#endif
#include <sxm_pal.h>
#if SXM_USE_SPORTSLOGO

/** Status indicates if the service is running, and if
    the service is Subscribed. **/
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for SportsLogo. **/
static SportsLogoService *service = NULL;

/** A mutex used to ensure serial execution of the Service commands. **/
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;


/***************************************************************************//**
 * This function calls the defined callback function for the
 * function sxm_sportslogo_start.
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional, not used here.
 *
 ******************************************************************************/
static void sxm_sportslogo_report_up(int type, int param, ptr dsuser) {

    CALLB_API("(type: %d, param: %d, dsuser: %p)", type, param, dsuser);

    UNUSED_VAR(dsuser);

    if (service->callback) {
        service->callback(type, param);
    }
}

/************************************************************************
 *                                                                      *
 *            Module-Level operations                                   *
 *            =======================                                   *
 *                                                                      *
 *    start                                                             *
 *    status                                                            *
 *    stop                                                              *
 *                                                                      *
 ************************************************************************/
/***************************************************************************//**
 *
 * The start routine starts the sports logo service.
 *
 * For the service to start successfully, the service must be currently inactive,
 * the SXM SDK must have been started, and the baseline database files must
 * be present and must pass all validation checks. The Engine-cycle file
 * (cycle file for short) may or may not be present at the time the service
 * is started.  The cycle file retains the OTA database which may be rebuilt
 * from the broadcast if it is not available (or corrupted) when the service 
 * s started.  After a successful return from the start() function, the service
 * is actively receiving the broadcast protocol messages, but it is not until
 * the application invokes the request() function that the OTA database is updated.
 * A valid callback argument (non-NULL) must be specified or the service will not
 * start and an error will be returned.  Note that this callback is for reporting service
 * level status, and as such, is unrelated to the notification callback which is
 * registered by the sxm_sportslogo_request routine.
 *
 * \param[in] callback      A routine that will receive BCAT service event indications.
 * \param[in] debugLevel    The debug level for the BCAT service.
 *
 * \retval SXM_E_OK                Service is available.
 * \retval SXM_E_STATE           Service is already running or SDK is not started.
 * \retval SXM_E_NOMEM         Memory could not be allocated for the service.
 * \retval SXM_E_NO_DB          BCAT database does not exist.
 * \retval SXM_E_BAD_DB         BCAT database is corrupt.
 * \retval SXM_E_PIPE               Failed due to Low Level Interface Pipe error or failed to create cycle file.
 * \retval SXM_E_FAULT            NULL callback argument.
 * \retval SXM_E_THREAD         Thread creation failed. 
 * \retval SXM_E_RESOURCE     Internal messaging queue creation failure. 
 * \retval SXM_E_INVAL             Invalid parameter.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_sportslogo_start(void(*callback)(int, int), int debugLevel) {

    int rc;
    SXMStatus sdk_status;
    SXMStatus link_status;

    int state;

    /* serialize this API */
    LOCK(apimutex);
    ENTER_START_API(debugLevel, "(callback: %p, debugLevel: %d)", callback, debugLevel);

    do {
        /* service can only be started from stopped or error state */
        state = status.service;
        if  ( (state != SXM_SERVICE_STOPPED) ) {
            ERROR_API("not startable (state=%d)", state);
            rc = SXM_E_STATE;
            break;
        }

        /* the SDK must be OK, otherwise return "state" error */
        sxm_sdk_status(&sdk_status);
        if (sdk_status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }

        /* the SXi Link must be OK, otherwise return "state" error */
        sxm_sxi_status(&link_status);
        if (link_status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }

        /* callback must not be NULL */
        if (callback == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        /* allocate and zero the service structure */
        if ((service = (SportsLogoService *)sxe_calloc(1, sizeof(SportsLogoService))) == NULL) {
            rc = SXM_E_NOMEM;
            break;
        }
        /* set the debug level */
        service->ds.debug_level = (uint)debugLevel;

        service->ds.status = &status;
        service->ds.substate_mutex = &apimutex;
        service->callback = callback;

        sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR);

        /* create sportslogo object */
        service->ds.maxau = SXM_SPORTSLOGO_AU;
        service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        service->ds.report = sxm_sportslogo_report_up;
        service->ds.complete = sxm_sportslogo_complete_au;
        service->ds.carsize = SPORTSLOGO_CARID_BITLEN;
        service->ds.dsis[0].dsi = SXM_SPORTSLOGO_DSI;
        BITSALL(service->ds.dsis[0].filter);
        strncpy(service->ds.service, SXM_SPORTSLOGO_SERVICE_NAME, sizeof(service->ds.service) - 1U);

        // if protocol starts,..start the lli
        rc = sxm_sportslogo_protocol_start(service);
        if (rc != SXM_E_OK) {
            ERROR_API("protocol start failed (rc=%d)", rc);
            sxm_mutex_destroy(&service->service_mutex);
            sxe_free(service);
            service = NULL;
            break;
        }
        rc = sxm_sportslogo_lli_start(service);
        if (rc != SXM_E_OK) {
            sxm_sportslogo_protocol_stop(service);
            sxm_mutex_destroy(&service->service_mutex);
            ERROR_API("LLI start failed (rc=%d)", rc);
            sxe_free(service);
            service = NULL;
            status.service = SXM_SERVICE_STOPPED;
            break;
        } 
    } while (0);

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Gets the service status
 * 
 * This function passes the current state and subscription status of the service 
 * to the OEM developer.
 * First validate the provided pointer. If it is good then populate it with the
 * current status information. Possible values are shown in sxm_common.h
 * 
 * \param[out] ret   SXMStatus pointer - provided by the developer. This structure is filled
 *                   with the service system level and substate level states.
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_sportslogo_status(SXMStatus *ret) {
    INT32 rc;

    if (ret != NULL) {
        /* fill the caller-supplied memory with the current status */
        LOCK(apimutex);
        *ret = status;
        UNLOCK(apimutex);
        rc = SXM_E_OK;
    }
    else {
        rc = SXM_E_FAULT;
    }
    return rc;
}

/**********************************************************************//**
 *
 * \brief Reports the current version of the service database of assignment table
 *
 * This function reports the current version of the Sports Logo service database for assignemnt table
 *
 * \param[out] id               Sports league identifier
 * \param[out] pVersion     A place holder for the Sports Logo DB version of assignment table.
 *
 * \retval SXM_E_OK       Version was provided.
 * \retval SXM_E_STATE  The service has not been started.
 * \retval SXM_E_INVAL   Invalid League ID 
 * \retval SXM_E_FAULT  NULL pointer passed in.
 * \retval SXM_E_NOENT  No valid Version was found.
 *
 ************************************************************************/
#if SXM_USE_HQ_SPORTSLOGO
SXESDK_API INT32 sxm_sportslogo_get_version(SPORTS_LOGO_LEAGUE_ID id, uint *pVersion) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("");

    do {
        if (pVersion == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }

        if (id >= SXM_SPORTS_HQ_LOGO_LEAGUE_COUNT_MAX) {
            rc = SXM_E_INVAL;
            break;
        }

        if (id < SXM_HQ_CFB) {
            *pVersion = sportsLogoCurAssignmentTabVer(id);
        }
        else {
            *pVersion = sportsLogoCurAssignmentTabVerNCAA(id - SXM_SPORTS_MAX_LEAGUES_STD);
        }

        if (*pVersion == SXM_SPORTSLOGO_ASSIGN_TABLE_VER_INVAL) {
            ERROR_API("No valid Version");
            rc = SXM_E_NOENT;
            break;
        }
        DEBUG_API("Assignment table version=%d", *pVersion);
        break;
    } while(0);


    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc; 
}
#else
SXESDK_API INT32 sxm_sportslogo_get_version(SPORTS_LOGO_LEAGUE_ID id, uint *pVersion) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("");

    do {
        if (pVersion == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }

        if (id >= SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX) {
            rc = SXM_E_INVAL;
            break;
        }

        *pVersion = sportsLogoCurAssignmentTabVer(id);

        if (*pVersion == SXM_SPORTSLOGO_ASSIGN_TABLE_VER_INVAL) {
            ERROR_API("No valid Version");
            rc = SXM_E_NOENT;
            break;
        }
        DEBUG_API("Assignment table version=%d", *pVersion);
        break;
    } while(0);


    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc; 
}
#endif

/*****************************************************************************//**
 *
 * \brief Stops the Sports Logo service
 * 
 * This function stops the Sports Logo service and cleans up memory.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
 * \retval SXM_E_STATE  Service already stopped.
 * \retval SXM_E_FAULT  NULL pointer for service encountered.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_sportslogo_stop(void) {
    INT32 rc;
    uint debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);
    ENTER_API("");

    do {
        /* if service already stopped then there is nothing to do */
        if  (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            ERROR_API("service not running (rc=%d)", rc);
            break;
        }
        /* stop the service protocol and low level interface and free memory */
        status.service = SXM_SERVICE_STOPPING;
        UNLOCK(apimutex);
        rc = sxm_sportslogo_lli_stop();
        LOCK(apimutex);
        if (rc != SXM_E_OK) {
            ERROR_API("LLI stop failed (rc=%d)", rc);
            status.service = SXM_SERVICE_OK;
            break;
        }
        rc = sxm_sportslogo_protocol_stop(service);
        if (rc != SXM_E_OK) {
            ERROR_API("Protocol stop failed (rc=%d)", rc);
            break;
        }
        sxm_mutex_destroy(&(service->service_mutex));
        sxe_free(service);
        service = NULL;

        // service is stopped
        status.service = SXM_SERVICE_STOPPED;
        status.substate = SXM_SUBS_UNKNOWN;
    } while (0);

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Sets up a service request
 * 
 * This function sets up a callback function for the service. 
 * No user interaction is required once the service has started. The callback is 
 * defined by the developer.
 *
 * \param[in] request    The OEM Developer provided callback function for this service.
 * \param[in] usercx     Provided by the OEM developer pointer to user data
 *
 * \retval SXM_E_OK     Callback set up correctly.
 * \retval SXM_E_STATE  Service is not running.
 * \retval SXM_E_FAULT  Invalid filter.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_sportslogo_request(SXMSportsLogoRequestCallback request, ptr usercx) {
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("(request: %p, usercx: %p)", request, usercx);

    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else if (request == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        service->usercx = usercx;
        service->request = request;
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts a logo
 * 
 * This function handles finding a SXM Sports League logo.
 *
 * \param[in] leagueId  League identifier for league logo requested.
 * \param[in] bType     Background for which logo is requested.
 * \param[out] ret      Provided by the OEM developer as free space to copy the selected logo into.
 *
 * \retval SXM_E_OK     Logo found.
 * \retval SXM_E_FAULT  User-provided SXIImage memory is NULL.
 * \retval SXM_E_INVAL  Invalid leagueId provided.
 * \retval SXM_E_NOENT  No image could be found
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_sportslogo_extract_league_logo(SPORTS_LOGO_LEAGUE_ID leagueId, SPORTS_LOGO_BTYPE bType, SXMSportsLogoImage *ret) {
#if SXM_USE_HQ_SPORTSLOGO
    SPORTS_LOGO_LEAGUE_ID maxID = SXM_SPORTS_HQ_LOGO_LEAGUE_COUNT_MAX;
#else
    SPORTS_LOGO_LEAGUE_ID maxID = SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX;
#endif

    INT32 rc = SXM_E_OK;

    ENTER_API("");
    LOCK(apimutex);

    do {
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        if (leagueId >= maxID) {
            rc = SXM_E_INVAL;
            break;
        }
        if (bType >= SXM_SPORTS_LOGO_TYPE_MAX) {
            rc = SXM_E_INVAL;
            break;
        }

        rc = sxm_sportslogo_protocol_extract_logo(leagueId, 0, bType, ret);

    } while (0);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts a logo
 * 
 * This function handles finding a SXM Sports League logo.
 *
 * \param[in] leagueId  League identifier for league logo requested.
 * \param[in] teamId    Team identifier for team logo requested.
 * \param[in] bType     Background for which logo is requested.
 * \param[out] ret      Provided by the OEM developer as free space to copy the selected logo into.
 *
 * \retval SXM_E_OK     Logo found.
 * \retval SXM_E_FAULT  User-provided SXIImage memory is NULL.
 * \retval SXM_E_INVAL  Invalid leagueId provided.
 * \retval SXM_E_NOENT  No image could be found
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
#if SXM_USE_HQ_SPORTSLOGO
SXESDK_API INT32 sxm_sportslogo_extract_league_team_logo(SPORTS_LOGO_LEAGUE_ID leagueId, UINT16 teamId, SPORTS_LOGO_BTYPE bType, SXMSportsLogoImage *ret) {
    INT32 rc = SXM_E_OK;

    ENTER_API("");
    LOCK(apimutex);

    do {
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        if (leagueId >= SXM_SPORTS_HQ_LOGO_LEAGUE_COUNT_MAX) {
            rc = SXM_E_INVAL;
            break;
        }

        UINT16 teamMaxID = SXM_SPORTS_LOGO_TEAM_ID_MIN;
        switch (leagueId) {
        case SXM_NFL:
            teamMaxID = NFL_TEAM_ID_MAX;
            break;
        case SXM_MLB:
            teamMaxID = MLB_TEAM_ID_MAX;
            break;
        case SXM_NBA:
            teamMaxID = NBA_TEAM_ID_MAX;
            break;
        case SXM_NHL:
            teamMaxID = NHL_TEAM_ID_MAX;
            break;
        case SXM_HQ_CFB:
            teamMaxID = CFB_TEAM_ID_MAX;
            break;
        case SXM_HQ_CBK:
            teamMaxID = CBK_TEAM_ID_MAX;
            break;
        case SXM_HQ_WCBK:
            teamMaxID = WCBK_TEAM_ID_MAX;
            break;
        }
        if (!IS_IN_RANGE(teamId, SXM_SPORTS_LOGO_TEAM_ID_MIN, teamMaxID)) {
            rc = SXM_E_INVAL;
            break;
        }
        if (bType >= SXM_SPORTS_LOGO_TYPE_MAX) {
            rc = SXM_E_INVAL;
            break;
        }

        rc = sxm_sportslogo_protocol_extract_logo(leagueId, teamId, bType, ret);

    } while (FALSE);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

#else
SXESDK_API INT32 sxm_sportslogo_extract_league_team_logo(SPORTS_LOGO_LEAGUE_ID leagueId, UINT8 teamId, SPORTS_LOGO_BTYPE bType, SXMSportsLogoImage *ret) {
    INT32 rc = SXM_E_OK;

    ENTER_API("");
    LOCK(apimutex);

    do {
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        if (leagueId >= SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX) {
            rc = SXM_E_INVAL;
            break;
        }

        if (!IS_IN_RANGE(teamId, SXM_SPORTS_LOGO_TEAM_ID_MIN, SXM_SPORTS_LOGO_TEAM_ID_MAX)) {
            rc = SXM_E_INVAL;
            break;
        }
        if (bType >= SXM_SPORTS_LOGO_TYPE_MAX) {
            rc = SXM_E_INVAL;
            break;
        }

        rc = sxm_sportslogo_protocol_extract_logo(leagueId, teamId, bType, ret);

    } while (0);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}
#endif

/*****************************************************************************//**
 *
 * \brief Extracts a logo given its ID and version
 *
 * This function handles finding a SXM Sports League logo.
 *
 * \param[in]  leagueId League identifier for logo requested.
 * \param[in]  logoId   Logo identifier for image requested.
 * \param[in]  logoVer  Version of logo image requested.
 * \param[in]  bType    Background type (LIGHT or DARK)
 * \param[out] ret      Provided by the OEM developer as free space to copy the selected logo into.
 *
 * \retval SXM_E_OK     Logo found.
 * \retval SXM_E_FAULT  User-provided SXIImage memory is NULL.
 * \retval SXM_E_INVAL  Invalid leagueId provided.
 * \retval SXM_E_NOENT  No logo image for provided ID and version exists
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
#if SXM_USE_HQ_SPORTSLOGO
SXESDK_API INT32 sxm_sportslogo_extract_logo_by_id(SPORTS_LOGO_LEAGUE_ID leagueId, UINT16 logoId, UINT8 logoVer,
    SPORTS_LOGO_BTYPE bType, SXMSportsLogoImage *ret) {
    
    INT32 rc;

    ENTER_API("");
    LOCK(apimutex);

    do {
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        if (leagueId >= SXM_SPORTS_HQ_LOGO_LEAGUE_COUNT_MAX) {
            rc = SXM_E_INVAL;
            break;
        }

        UINT16 logoMaxID = SXM_SPORTSLOGO_ID_MIN;
        switch (leagueId) {
        case SXM_NFL:
            logoMaxID = NFL_LOGO_ID_MAX;
            break;
        case SXM_MLB:
            logoMaxID = MLB_LOGO_ID_MAX;
            break;
        case SXM_NBA:
            logoMaxID = NBA_LOGO_ID_MAX;
            break;
        case SXM_NHL:
            logoMaxID = NHL_LOGO_ID_MAX;
            break;
        case SXM_HQ_CFB:
            logoMaxID = CFB_LOGO_ID_MAX;
            break;
        case SXM_HQ_CBK:
            logoMaxID = CBK_LOGO_ID_MAX;
            break;
        case SXM_HQ_WCBK:
            logoMaxID = WCBK_LOGO_ID_MAX;
            break;
        }
        if (!IS_IN_RANGE(logoId, SXM_SPORTSLOGO_ID_MIN, logoMaxID)) {
            rc = SXM_E_INVAL;
            break;
        }

        if (bType >= SXM_SPORTS_LOGO_TYPE_MAX) {
            rc = SXM_E_INVAL;
            break;
        }

        rc = sxm_sportslogo_protocol_extract_logo_by_id(leagueId, logoId, logoVer, bType, ret);

    } while (FALSE);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

#else
SXESDK_API INT32 sxm_sportslogo_extract_logo_by_id(SPORTS_LOGO_LEAGUE_ID leagueId, UINT8 logoId, UINT8 logoVer,
    SPORTS_LOGO_BTYPE bType, SXMSportsLogoImage *ret) {
    
    INT32 rc;

    ENTER_API("");
    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else if (ret == NULL) {
        rc = SXM_E_FAULT;
    }
    else if (leagueId >= SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX) {
        rc = SXM_E_INVAL;
    }
    else if (logoId >= SXM_SPORTSLOGO_ID_SIZE_MAX) {
        rc = SXM_E_INVAL;
    }
    else if (bType >= SXM_SPORTS_LOGO_TYPE_MAX) {
        rc = SXM_E_INVAL;
    }
    else {
        rc = sxm_sportslogo_protocol_extract_logo_by_id(leagueId, logoId, logoVer, bType, ret);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}
#endif

/*****************************************************************************//**
 *
 * \brief Extracts assignment table (for development only)
 * 
 * This function handles extraction of assignment tables.
 *
 * \param[out] ret      Provided by the OEM developer as free space to copy the assignment table into.
 *
 * \retval SXM_E_OK     Logo found.
 * \retval SXM_E_FAULT  User-provided SXIImage memory is NULL.
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
INT32 sxm_sportslogo_extract_assignment_table(SXMSportsLogoAssignmentTable *ret) {

    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("");

    do {
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        if (ret == NULL) {
            rc = SXM_E_FAULT;
            break;
        }

        sxm_sportslogo_protocol_extract_assignment_table(ret);

    } while (0);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/************************************************************************
 *                                                                      *
 *            Engineering Layer                                         *
 *            =================                                         *
 *                                                                      *
 ************************************************************************/

/*********************************************************************//**
 *
 * This function allows the application to change the 
 * logging level on the sportslogo module once it has been initialized.
 *
 *
 * \param[in]           debugLevel  Level of debugging desired.
 *
 * \retval SXM_E_OK     set debug successful
 * \retval SXM_E_STATE  if service is not running
 *
 ************************************************************************/
SXESDK_API INT32 sxm_sportslogo_set_debug(int debugLevel)
{
    INT32 rc = SXM_E_OK;

    // serialize this API
    LOCK(apimutex);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        service->ds.debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel=%d", debugLevel);
        rc = SXM_E_OK;
    }

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * 
 * \brief Gets debugging level
 * 
 * This function reports the debug level for the service, if it has been set.
 *
 * \param[out] pDebugLevel  Caller-provided pointer for the returned debug level.
 *
 * \retval SXM_E_OK     Debug Level found.
 * \retval SXM_E_STATE  Service is not running.
 * \retval SXM_E_FAULT  Caller-provided pointer is NULL.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_sportslogo_get_debug(INT32 *pDebugLevel)
{
    INT32 rc;
    LOCK(apimutex);

    ENTER_API("(pDebugLevel: %p)", pDebugLevel);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == pDebugLevel)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        *pDebugLevel = (INT32)service->ds.debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}
#endif
