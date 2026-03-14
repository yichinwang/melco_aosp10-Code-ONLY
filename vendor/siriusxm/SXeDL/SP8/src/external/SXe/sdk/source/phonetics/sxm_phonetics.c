/************************************************************************
*                                                                      *
*            SXM_PHONETICS.C                                           *
*            ===============                                           *
*                                                                      *
*            Copyright 2013 Sirius XM Radio, Inc.                      *
*                 All Rights Reserved.                                 *
*         Licensed Materials - Property of Sirius XM Radio, Inc.       *
*                                                                      *
*         Implementation of the SXM SDK for Phonetics                  *
*                                                                      *
************************************************************************/
/***************************************************************************//**
*
* \file sxm_phonetics.c
* \author Leslie French
* \date 12/16/2013
*
* Implementation of the SXM SDK for Phonetics
*
********************************************************************************/

#define DEBUG_TAG "phonetics"

#include "sxm_sdk.h"
#define PHN_SCODES_TABLE
#include "sxm_phonetics_internal.h"

/** Status indicates if the service is running, and if
* the service is Subscribed.
*/
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for Phonetics.
*/
static PhoneticsService *service = NULL;

/** A mutex used to ensure serial execution of the Service commands.
*/
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/** Table capacities.*/
static ushort caps[PHN_ACTIVE_TABLE_COUNT] = { CHANNELS, CATEGORIES, TRAFFIC, TEAMS, LEAGUES};

/***************************************************************************//**
* This function calls the defined callback function for the
* function sxm_phn_start.
*
* \param[in] type      Item passed to the callback function.
* \param[in] param     Item passed to the callback function.
* \param[in] dsuser    Optional, not used here.
*
******************************************************************************/
static void sxm_phn_report_up(int type, int param, ptr dsuser) {
    UNUSED_VAR(dsuser);

    CALLB_API("(type: %d, param: %d, dsuser: %p)", type, param, dsuser);
    service->callback(type, param);

    return;
}

/***************************************************************************//**
* This private function creates the service structure
*
* \param[in] ppService pointer to the service pointer
*
* \retval SXM_E_OK          Service structure created successfully.
* \retval SXM_E_NOMEM       Memory allocation failure
* \retval SXM_E_FAULT       NULL pointer argument
* \retval SXM_E_RESOURCE    Failed to create mutex resource
*
******************************************************************************/
static int sxm_phn_service_create(PhoneticsService **ppService)
{
    int rc = SXM_E_NOMEM;
    int i,j;
    PhoneticsService *pService = NULL;

    // allocate a zero filled service structure
    if (ppService)
    {
        pService = (PhoneticsService *)sxe_calloc(1, sizeof(**ppService));
    }
    else
    {
        ERROR_API("NULL ppService");
        rc = SXM_E_FAULT;
    }

    // initialize if instance created successfully
    while (pService != NULL)
    {
        // create the service mutex
        rc = sxm_mutex_init(&pService->service_mutex, SXM_MUTEX_TYPE_REGULAR);
        if (rc == SXM_EPAL_OK)
        {
            // create the table mutexes
            for (i = 0; i < PHN_ACTIVE_TABLE_COUNT; i++)
            {
                rc = sxm_mutex_init(&pService->table_mutex[i], SXM_MUTEX_TYPE_REGULAR);
                if (rc != SXM_EPAL_OK)
                {
                    // destroy the service mutex
                    sxm_mutex_destroy(&pService->service_mutex);

                    // destroy any table mutexes
                    for (j = 0; j < i; j++)
                        sxm_mutex_destroy(&pService->table_mutex[j]);

                    ERROR_API("Failed to create table mutexes. Error while "
                              "create %d mutex (rc: %d)", i, rc);
                    break;
                }
            }

            // return code
            if (rc == 0)
                rc = SXM_E_OK;
            else
                rc = SXM_E_RESOURCE;
        }
        else
        {
            // service mutex creation failed
            ERROR_API("Failed to create service mutex (rc: %d)", rc);
            rc = SXM_E_RESOURCE;
        }

        // initialize service specific data if no errors up to this point
        if (rc == SXM_E_OK)
        {
            pService->ds.maxau = PHN_AU_SIZE_MAX;
            pService->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
            pService->ds.report = sxm_phn_report_up;
            pService->ds.complete = sxm_phn_complete_au;

            pService->ds.dsis[0].dsi = PHN_DSI_0;
            BITSALL(pService->ds.dsis[0].filter);
#if (SXM_USE_WBMD != 0)
            pService->ds.dsis[1].dsi = PHN_DSI_1;
            BITSALL(pService->ds.dsis[1].filter);
#endif
            strcpy(pService->ds.service, "phonetics");

            // assign it
            *ppService = pService;
        }
        else
        {
            // failed, free up the service struct
            sxe_free(pService);
            *ppService = NULL;
        }

        // done
        break;
    }

    // return
    return rc;
}

/***************************************************************************//**
*
* This private function destroys the service structure
*
* \param[in] ppService pointer to the service pointer
^
******************************************************************************/
static void sxm_phn_service_destroy(PhoneticsService **ppService)
{
    // destroy the service structure
    if ((NULL != ppService) && (*ppService != NULL))
    {
        PhoneticsService *pService = *ppService;
        int i;

        // the service mutex
        sxm_mutex_destroy(&pService->service_mutex);

        // the table mutexes
        for (i = 0; i < PHN_ACTIVE_TABLE_COUNT; i++)
        {
            sxm_mutex_destroy(&pService->table_mutex[i]);
        }

        // now the service structure itself
        sxe_free(pService);

        *ppService = NULL;
    }

    return;
}

/***************************************************************************//**
*
* This function determines table version compatiblity during
* in WBMD mode.
*
* \param[in] tid Supported phonetics table ID.
* \param[in] version Phonetics Update table version
*
* \retval SXM_E_OK          Table Versions are in sync
* \retval SXM_E_NOENT       Table Versions are out-of-sync
* \retval SXM_E_INVAL       Table ID is invalid
*
******************************************************************************/
#if (SXM_USE_WBMD != 0)
int sxm_phn_vcheck(SXM_PHN_TABLES tid, uint version)
{
    int rc = SXM_E_OK;

    // in WBMD mode, return 'OK' only if table version is current
    switch (tid)
    {
    case SXM_PHN_ICHANNEL:
        if (!ISBITSET(service->verTable.valid, WBMD_VER_CHN_PHON_VALID) ||
            (version != service->verTable.chPhonVer))
        {
            rc = SXM_E_NOENT;
            WARN_API("WBMD Channel Table version mismatch, version=%u, wbversion=%u",
                version, service->verTable.chPhonVer);
        }
        break;
    case SXM_PHN_ICATEGORY:
        if (!ISBITSET(service->verTable.valid, WBMD_VER_CAT_PHON_VALID) ||
            (version != service->verTable.catPhonVer))
        {
            rc = SXM_E_NOENT;
            WARN_API("WBMD Category Table version mismatch, version=%u, wbversion=%u",
                version, service->verTable.catPhonVer);
        }
        break;
    case SXM_PHN_TRAFFIC:
        if (!ISBITSET(service->verTable.valid, WBMD_VER_CITY_PHON_VALID) ||
            (version != service->verTable.cityPhonVer))
        {
            rc = SXM_E_NOENT;
            WARN_API("WBMD Traffic Table version mismatch, version=%u, wbversion=%u",
                version, service->verTable.cityPhonVer);
        }
        break;
    case SXM_PHN_LEAGUES:
        if (!ISBITSET(service->verTable.valid, WBMD_VER_LEAGUE_PHON_VALID) ||
            (version != service->verTable.leaguePhonVer))
        {
            rc = SXM_E_NOENT;
            WARN_API("WBMD LEAGUES Table version mismatch, version=%u, wbversion=%u",
                version, service->verTable.leaguePhonVer);
        }
        break;
    case SXM_PHN_TEAMS:
        if (!ISBITSET(service->verTable.valid, WBMD_VER_TEAM_PHON_VALID) ||
            (version != service->verTable.teamPhonVer))
        {
            rc = SXM_E_NOENT;
            WARN_API("WBMD TEAMS Table version mismatch, version=%u, wbversion=%u",
                version, service->verTable.teamPhonVer);
        }
        break;
    default:
        // unexpected WBMD table ID,..something is wrong
        WARN_API("Unexpected WBMD Phonetics Table ID: %u", tid);
        rc = SXM_E_INVAL;
        break;
    }

    // done
    return rc;
}
#endif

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
* The start routine starts the phonetics service.
*
* For the service to start successfully, the service must be currently inactive,
* and the database transaction files must be present and pass all validation
* checks.  The Engine-cycle file (cycle file for short) may or may not be present
* at the time the service is started.  The cycle file retains the Phonetics
* Table Defintions which may be rebuilt from the broadcast if it is not available
* (or corrupted) when the service is started.  After a successful return from the
* start() function, the service is actively receiving the broadcast protocol messages
* (table defintions and update tables).
* A valid callback argument (non-NULL) must be specified or the service will not start
* and an error will be returned.  Note that this callback is for reporting service-level status,
* and as such, is unrelated to the notification callback which is registered
* by the sxm_phn_request routine.
* The phonetics service depends on functionality provided by the WBMD module in
* order to determine tables version compatibility.
* If WBMD module is included(SXM_USE_WBMD = 1) but is not running the
* phonetics service starts with SXM_E_OK but it is limited in functionality.
* To make service fully functional application needs to have WBMD service started.
* Please refere to SX-9845-0384 Wideband Metadata Design Guide for details on
* WBMD service startup.
*
* \param[in] pCallback      A routine that will receive Phonetics service event indications.
* \param[in] debugLevel    The debug level for the Phonetics service.
*
* \retval SXM_E_OK         Service is available.
* \retval SXM_E_STATE      Service is already running or SDK is not started.
* \retval SXM_E_NOMEM      Memory could not be allocated for the service.
* \retval SXM_E_THREAD     Thread creation failure.
* \retval SXM_E_NO_DB      Phonetics database does not exist.
* \retval SXM_E_BAD_DB     Phonetics database is corrupt.
* \retval SXM_E_PIPE       Failed due to Low Level Interface Pipe error or failed to create cycle file.
* \retval SXM_E_FAULT      NULL callback argument.
* \retval SXM_E_RESOURCE   Failed to create mutex resource
*
********************************************************************************/
int sxm_phn_start(void (*pCallback)(int, int), int debugLevel) {

    int rc = SXM_E_OK;
    SXMStatus sdk_status;
    SXMStatus link_status;

    LOCK(apimutex);

    ENTER_START_API(debugLevel,
                    "(pCallback: %p, debugLevel: %d)",
                    pCallback, debugLevel);

    // service must currently be 'stopped', otherwise return "state" error
    if ((status.service != SXM_SERVICE_STOPPED))
    {
        rc = SXM_E_STATE;
        WARN_API("Already started");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    // the SDK must be OK, otherwise return "state" error
    sxm_sdk_status(&sdk_status);
    if (sdk_status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
        ERROR_API("SDK not started");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    // the SXi Link must be OK, otherwise return "state" error
    sxm_sxi_status(&link_status);
    if (link_status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
        ERROR_API("SXI (Link) not started");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    // must have a non-NULL callback
    if (pCallback == NULL)
    {
        rc = SXM_E_FAULT;
        ERROR_API("NULL callback argument");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    // create the service structure
    rc = sxm_phn_service_create(&service);
    if (rc != SXM_E_OK)
    {
        ERROR_API("Failed to create service structure (%s)", sxm_sdk_format_result(rc));
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    /* if WBMD mode, get current WBMD version table, if available */
#if (SXM_USE_WBMD != 0)
    if (sxm_wbmd_ver_extract(&service->verTable) != SXM_E_OK)
    {
        service->verTable.valid = 0;
    }
#endif

    // set the debug level
    service->ds.debug_level = (uint)debugLevel;

    // status and callback pointers
    service->ds.status = &status;
    service->ds.substate_mutex = &apimutex;
    service->callback = pCallback;
    service->ds.queue_callback = &sxm_phn_msg_handler;

    // start the protocol
    rc = sxm_phn_protocol_start(service);
    if (rc != SXM_E_OK)
    {
        // destroy the service structure
        sxm_phn_service_destroy(&service);

        // return with error
        ERROR_API("Failed to start protocol (%s)", sxm_sdk_format_result(rc));
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    // start the lli
    rc = sxm_phn_lli_start(service);
    if (rc != SXM_E_OK)
    {
        // protocol stop
        sxm_phn_protocol_stop();

        // destroy the service structure
        sxm_phn_service_destroy(&service);

        // return with error
        ERROR_API("Failed to start LLI (%s)", sxm_sdk_format_result(rc));
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    // return
    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
*
* The status routine returns the module status and the current subscription or error level.
*
* Pass the current status of the service to the OEM developer. First validate
* the provided pointer. If it is good then populate it with the
* current status information. Possible values are shown in sxm_common.h
* The Phonetics service does not use the RFD mechanism for updating the Phonetics
* database, but does receive information through the normal Sirius XM broadcast
* that is applied to the database during the life of the Phonetics Service.
*
* \param[out] pStatus   SXMStatus pointer - provided by the developer.
*                       This structure is filled with the service system level
*                       and substate level states when the return status value is
*                       SXM_E_OK.
*
* \retval SXM_E_OK     Operation completed successfully.
* \retval SXM_E_FAULT  NULL parameter passed to the function.
*
********************************************************************************/
int sxm_phn_status(SXMStatus *pStatus) {

    int rc = SXM_E_OK;

    if (pStatus != NULL) {
        /* fill the caller-supplied memory with the current status */
        LOCK(apimutex);
        *pStatus = status;
        UNLOCK(apimutex);
    }
    else
    {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    }

    return rc;
}

/***************************************************************************//**
*
* This function stops the Phonetics data service.
*
* This function stops the Phonetics service and release all allocated resources. The
* cycle file is also committed to memory at this time. The routine will block
* if there is an extraction currently in progress, and will fail if it is called
* from within a notification callback routine.
* An unrecoverable SXe service event has occurred when calling the sxm_phn_stop
* function when either the return status code of SXM_E_STATE or SXM_E_BUSY is
* returned with that status.service being SXM_SERVICE_OK. In this event, the
* application developer shall reset the SXe system so that the service(s) and
* the supporting framework can be reinitialized to a pristine condition.
*
* \retval SXM_E_OK     Service stopped successfully.
* \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
* \retval SXM_E_STATE  Service is not started.
*
********************************************************************************/
int sxm_phn_stop(void) {

    int rc = SXM_E_OK;
    uint i;
    uint debugLevel = 0;

    // serialize this API
    LOCK(apimutex);

    // trace
    ENTER_API("");

    // service must currently be 'ok', otherwise return "state" error
    if ((status.service != SXM_SERVICE_OK))
    {
        rc = SXM_E_STATE;
        ERROR_API("Attempting to stop inactive service");
        LEAVE_API("%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    // release any active table locks
    for (i = 0; i < PHN_ACTIVE_TABLE_COUNT; i++) {
        if (service->locked[i])
            UNLOCK(service->table_mutex[i]);
    }

    // stop the LLI
    status.service = SXM_SERVICE_STOPPING;
    UNLOCK(apimutex);
    rc = sxm_phn_lli_stop();
    LOCK(apimutex);
    if (rc != SXM_E_OK)
    {
        status.service = SXM_SERVICE_OK;
        ERROR_API("LLI could not be stopped (%s)", sxm_sdk_format_result(rc));
        LEAVE_API("%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    // stop the protocol
    sxm_phn_protocol_stop();

    // destroy the service structure
    sxm_phn_service_destroy(&service);

    // service is stopped
    status.service = SXM_SERVICE_STOPPED;
    status.substate = SXM_SUBS_UNKNOWN;

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/************************************************************************
*                                                                      *
*            User Collection and Extraction Requests                   *
*            =======================================                   *
*                                                                      *
************************************************************************/
/***************************************************************************//**
*
* This function starts extraction.
*
* This routine prepares the SDK for an extraction from the SXM Phonetics database
* specified by tid and locks the table.  It will block idefinitely until any update to
* the specified table is completed.  Extraction requests will be denied unless
* this routine is called beforehand.  Updates to the specified database table
* are prevented during an extraction operation.  A successful call to this routine
* will return the associated table capacity in cap if cap is non-NULL.
* Note that this is the capacity of the table in terms of the maximum number
* of entries, NOT the current number of entries available.
*
* \param[in]  tid      Supported phonetics table ID.
* \param[out] cap      Pointer to table capacity(maximum number of entries).
*
* \retval SXM_E_OK     Begin extraction.
* \retval SXM_E_INVAL  Invalid table ID.
*                      SXM_PHN_CHANNEL, SXM_PHN_CATEGORY - invalid table IDs when WBMD is ON.
*                      SXM_PHN_ICHANNEL, SXM_PHN_ICATEGORY - invalid table IDs when WBMD is OFF.
* \retval SXM_E_STATE  Service is not active.
* \retval SXM_E_BUSY   Extraction in progress.
*
*************************************************************************/
int sxm_phn_begin(SXM_PHN_TABLES tid, size_t *cap) {

    int rc = SXM_E_OK;
    uint index;

    // serialize this API
    LOCK(apimutex);

    // trace
    ENTER_API("(tid: %d, cap: %p)", tid, cap);

    // service must currently be 'ok', otherwise return "state" error
    if ((status.service != SXM_SERVICE_OK))
    {
        rc = SXM_E_STATE;
        ERROR_API("Service not active");
        LEAVE_API("%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    // by table ID
    switch (tid) {
    case SXM_PHN_CURRENT_CHANNEL:
    case SXM_PHN_CURRENT_CATEGORY:
    case SXM_PHN_TRAFFIC:
    case SXM_PHN_TEAMS:
    case SXM_PHN_LEAGUES:
        index = service->indexes[tid];
        if (!service->locked[index])
        {
            LOCK(service->table_mutex[index]);
            service->locked[index] = 1;
            if (cap) *cap = caps[index];
        }
        else
        {
            rc = SXM_E_BUSY;
            ERROR_API("Extraction already active");
        }
        break;

    default:

        rc = SXM_E_INVAL;
        ERROR_API("Invalid table ID %d\n", tid);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
*
* This function ends extraction.
*
* This routine ends the currently active extraction operation the SDK for
* the specified Phonetics Database Table and unlocks the table.  Any updates
* to the associated table may now be applied.  Further extraction requests
* will be denied until sxm_phn_begin() is called.  This function has no effect
* if an extraction is not active.
*
* \param[in]  tid      Supported phonetics table ID.
*
* \retval SXM_E_OK     End extraction.
* \retval SXM_E_INVAL  Invalid table ID.
*                      SXM_PHN_CHANNEL, SXM_PHN_CATEGORY - invalid table IDs when WBMD is ON.
*                      SXM_PHN_ICHANNEL, SXM_PHN_ICATEGORY - invalid table IDs when WBMD is OFF.
* \retval SXM_E_STATE  Service is not active.
*
*************************************************************************/
int sxm_phn_end(SXM_PHN_TABLES tid) {

    int rc = SXM_E_OK;
    uint index;

    // serialize this API
    LOCK(apimutex);

    // trace
    ENTER_API("(tid: %d)", tid);

    // service must be active, otherwise return "state" error
    if  ( (status.service != SXM_SERVICE_OK) )
    {
        rc = SXM_E_STATE;
        ERROR_API("Not started");
        LEAVE_API("%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    // by table ID
    switch (tid) {
        case SXM_PHN_CURRENT_CHANNEL:
        case SXM_PHN_CURRENT_CATEGORY:
        case SXM_PHN_TRAFFIC:
        case SXM_PHN_TEAMS:
        case SXM_PHN_LEAGUES:
            index = service->indexes[tid];

            if (service->locked[index]) {
                UNLOCK(service->table_mutex[index]);
                service->locked[index] = 0;
            }
            break;

    default:
        rc = SXM_E_INVAL;
        ERROR_API("Invalid table ID %d", tid);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
*
* This function extracts string.
*
* Multiple SAMPA encoded strings (up to the entire table capacity) may be
* extracted from the Phonetics database table specified by tid.  The SAMPA
* phonetic guidance strings are returned in an array of PHN service objects -
* SXMPhnObject[] - described above.  Eight SAMPA string variations may be
* available per service object.  A primary and up to 7 alternates. The application
* is responsible for allocating and zeroeing the memory required to populate
* the SAMPA strings in the service object(s) (see the char *sampa member
* in the service object).  The num  argument specifies how many objects to extract,
* while the obj returns the actual number extracted.  This function returns
* SXM_E_RESOURCE error if an extraction is not active - sxm_phn_begin() has not been
* called. If no strings exist for a given ID(s), SXM_E_NOENT is returned.
* If WBMD module is included(SXM_USE_WBMD = 1) but is not running or
* current versions of tables are not compatible with WBMD versions
* this function returns SXM_E_NOENT for TRAFFIC, TEAMS, LEAGUES, ICHANNEL,
* ICATEGORY.
*
* \param[in]  tid      Supported phonetics table ID.
* \param[in]  type     Type(PRIMARY | ALTERNATE | ALL).
* \param[in]  id       Reference ID  (SID | ISID | CATID | ICATID | MKTID | TEAMID | LEAGUEID).
* \param[in]  lid      Secondary object id (LEAGUEID for TEAMS, TYPE for ICATEGORY)
* \param[in]  sz       Max SAMPA string size (includes NULL terminating byte).
* \param[out]  phn     Pointer to SXMPhnObject.
*
* \retval SXM_E_OK        SXMPhoneticsObject is filled in.
* \retval SXM_E_INVAL     Invalid parameter.
*                      SXM_PHN_CHANNEL, SXM_PHN_CATEGORY - invalid table IDs when WBMD is ON.
*                      SXM_PHN_ICHANNEL, SXM_PHN_ICATEGORY - invalid table IDs when WBMD is OFF.
* \retval SXM_E_NOENT     No entry found.
* \retval SXM_E_STATE     Service is inactive.
* \retval SXM_E_RESOURCE  Resource unavailable.
* \retval SXM_E_FAULT     NULL pointer argument.
*
********************************************************************************/
int sxm_phn_extract_strings(SXM_PHN_TABLES tid, byte type, ushort id, ushort lid,
    size_t sz, SXMPhnObject *phn) {

        int rc = SXM_E_OK;
        uint i, j, k;
        uint version;

        char lgl[3]; // league in ASCII

        PhoneticsTable *tbl;

        // serialize this API
        LOCK(apimutex);

        // trace
        ENTER_API("(tid: %d, type: %u, id: %u, lid: %u, sz: %u, phn: %p)",
                  tid, type, id, lid, sz, phn);

        // service must be active, otherwise return "state" error
        if ((status.service != SXM_SERVICE_OK))
        {
            rc = SXM_E_STATE;
            ERROR_API("Not started");
            LEAVE_API("%s", sxm_sdk_format_result(rc));
            UNLOCK(apimutex);
            return rc;
        }

        // validate type param
        switch(type) {

        case SXM_PHN_PRIMARY:
        case SXM_PHN_ALL:
        case SXM_PHN_ALTERNATE:
            break;

        default:

           rc = SXM_E_INVAL;
           ERROR_API("Invalid type %d", type);
           break;
        }

        // no NULL pointer arguments allowed
        if ((NULL != phn) && (rc == SXM_E_OK)) {
            uint index;
            // parse by table ID
            switch (tid) {
            case SXM_PHN_CURRENT_CHANNEL:
            case SXM_PHN_CURRENT_CATEGORY:
            case SXM_PHN_TRAFFIC:
            case SXM_PHN_TEAMS:
            case SXM_PHN_LEAGUES:
                index = service->indexes[tid];
                // table must be locked
                if (0 == service->locked[index]) {
                    ERROR_API("Not locked");
                    rc = SXM_E_RESOURCE;
                    break;
                }
                
                // table version
                version = service->dbroot.version[index];

#if (SXM_USE_WBMD != 0)
                // if WBMD mode, extract only if table version is current
                rc = sxm_phn_vcheck(tid, version);
                if (rc != SXM_E_OK)
                {
                    break;
                }
#endif
                // select the active table
                tbl = service->table[index];

                // league
                if (tid == SXM_PHN_TEAMS) {
                    sxm_snprintf(lgl, sizeof(lgl), "%02d", lid);
                    DEBUG_API("League ID: %s", lgl);
                }

                // locate the table entry
                for (i = 0, rc = SXM_E_NOENT; i < caps[index]; i++) {

                    if ((tbl[i].fields) && (tbl[i].id == id)) {

                        // check league list if TEAMS
                        if ((tid == SXM_PHN_TEAMS)
                            && (strstr(tbl[i].lgl, lgl) == NULL))
                            continue;

                        // check type if ICATEGORY
                        if ((tid == SXM_PHN_ICATEGORY)
                            && (tbl[i].type != (SXM_PHN_ICATEGORY_TYPES)lid))
                            continue;

                        // the tid and id
                        phn->tid = tid;
                        phn->id = id;

                        // primary SAMPA string
                        for (j = 0;
                            (type == SXM_PHN_PRIMARY) || (type == SXM_PHN_ALL);
                            j++) {
                                if (phn->sampa) {
                                    strncat(phn->sampa,
                                        phn_scodes_table[tbl[i].scode[0][j]],
                                        sz - (strlen(phn->sampa) + 1));
                                    if (strcmp(phn_scodes_table[tbl[i].scode[0][j]], "\0")
                                        == 0) {
                                            DEBUG_API("Primary SAMPA string: %s", phn->sampa);
                                            break;
                                    }
                                } else {
                                    rc = SXM_E_FAULT;
                                    LEAVE_API("%s", sxm_sdk_format_result(rc));
                                    UNLOCK(apimutex);
                                    return rc;
                                }
                        }

                        // primary language association
                        if ( (type == SXM_PHN_PRIMARY) || (type == SXM_PHN_ALL) ) {
                            phn->lang = tbl[i].lang[0];
                            DEBUG_API("Primary language association: %d", phn->lang);
                        }

                        // alternate SAMPA strings and language associations
                        for (k = 0; k < 7; k++) {
                            for (j = 0; (type == SXM_PHN_ALTERNATE)
                                || (type == SXM_PHN_ALL); j++) {
                                    if (phn->other[k].sampa) {
                                        strncat(phn->other[k].sampa,
                                            phn_scodes_table[tbl[i].scode[k + 1][j]],
                                            sz - (strlen(phn->other[k].sampa) + 1));
                                        if (strcmp(phn_scodes_table[tbl[i].scode[k + 1][j]],
                                            "\0") == 0) {
                                                DEBUG_API(":alternate SAMPA string: %s",
                                                    phn->other[k].sampa);
                                                phn->other[k].lang = tbl[i].lang[k + 1];
                                                DEBUG_API(":alternate language association: %d",
                                                    phn->other[k].lang);
                                                break;
                                        }
                                    } else {
                                        rc = SXM_E_FAULT;
                                        LEAVE_API("%s", sxm_sdk_format_result(rc));
                                        UNLOCK(apimutex);
                                        return rc;
                                    }
                            }
                        }

                        // league list if TEAMS table
                        if (tid == SXM_PHN_TEAMS) {
                            strncpy(phn->lgl, tbl[i].lgl, sizeof(tbl[i].lgl));
                        }

                        // type if ICATEGORY table
                        if (tid == SXM_PHN_ICATEGORY) {
                            phn->type = tbl[i].type;
                        }

                        // database version
                        phn->version = version;

                        // return
                        rc = SXM_E_OK;
                    }
                }

                break;

            default:

                ERROR_API("Undefined table ID: %d", tid);
                rc = SXM_E_INVAL;
                break;
            }

        } else if (phn == NULL) {

            rc = SXM_E_FAULT;
        }

        LEAVE_API("%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
}

/***************************************************************************//**
*
* This function extracts table.
*
* Multiple SAMPA encoded strings (up to the entire table capacity) may be
* extracted from the Phonetics database table specified by tid.  The SAMPA
* phonetic guidance strings are returned in an array of PHN service objects -
* SXMPhnObject[] - described above.  Eight SAMPA string variations may be
* available per service object.  A primary and up to 7 alternates.
* The application is responsible for allocating and zeroeing the memory required
* to populate the SAMPA strings in the service object(s) (see the char *sampa
* member in the service object).  The num  argument specifies how many objects
* to extract, while the obj returns the actual number extracted.
* This function returns SXM_E_RESOURCE error if an extraction is not active -
* sxm_phn_begin()  has not been called.
* If WBMD module is included(SXM_USE_WBMD = 1) but is not running or
* current versions of tables are not compatible with WBMD versions
* this function returns SXM_E_NOENT for SXM_PHN_TRAFFIC, SXM_PHN_TEAMS, SXM_PHN_LEAGUES, SXM_PHN_ICHANNEL,
* SXM_PHN_ICATEGORY.
*
* \param[in]  tid      Supported phonetics table ID.
* \param[in]  num      Size of the SXMPhnObject array.
* \param[in]  obj      Pointer to number of active SXMPhnObjects retrieved.
* \param[in]  sz       Max SAMPA string size (includes NULL terminating byte).
* \param[out]  phn     Pointer to array of SXMPhnObject.
*
* \retval SXM_E_OK        SXMPhoneticsObject is filled in.
* \retval SXM_E_INVAL     Invalid parameter.
*                      SXM_PHN_CHANNEL, SXM_PHN_CATEGORY - invalid table IDs when WBMD is ON.
*                      SXM_PHN_ICHANNEL, SXM_PHN_ICATEGORY - invalid table IDs when WBMD is OFF.
* \retval SXM_E_STATE     Service is inactive.
* \retval SXM_E_RESOURCE  Resource unavailable.
* \retval SXM_E_FAULT     NULL pointer argument.
*
********************************************************************************/
int sxm_phn_extract_table(SXM_PHN_TABLES tid, size_t num, size_t *obj, size_t sz,
    SXMPhnObject *phn) {

        int rc = SXM_E_OK;
        uint i, j, k;
        PhoneticsTable *tbl;

        // serialize this API
        LOCK(apimutex);

        // trace
        ENTER_API("(tid: %d, num: %u, obj: %p, sz: %u, phn: %p)", tid, num, obj, sz, phn);

        // service must be active, otherwise return "state" error
        if  ( (status.service != SXM_SERVICE_OK) )
        {
            rc = SXM_E_STATE;
            ERROR_API("Not started");
            LEAVE_API("%s", sxm_sdk_format_result(rc));
            UNLOCK(apimutex);
            return rc;
        }

        // no NULL pointer arguments allowed
        if (phn && obj) {
            uint index;
            // parse by table ID
            switch (tid) {
            case SXM_PHN_CURRENT_CHANNEL:
            case SXM_PHN_CURRENT_CATEGORY:
            case SXM_PHN_TRAFFIC:
            case SXM_PHN_TEAMS:
            case SXM_PHN_LEAGUES:
                index = service->indexes[tid];
                // table must be locked
                if (!service->locked[index]) {
                    ERROR_API("Not locked");
                    rc = SXM_E_RESOURCE;
                    break;
                }

#if (SXM_USE_WBMD != 0)
                // if WBMD mode, extract only if table version is current
                rc = sxm_phn_vcheck(tid, service->dbroot.version[index]);
                if (rc != SXM_E_OK)
                {
                    break;
                }
#endif
                // select the active table
                tbl = service->table[index];
                for (i = 0, *obj = 0; i < MIN(num, caps[index]); i++) {
                    // skip invalid (empty) entries
                    if (!(tbl[i].fields))
                        continue;

                    // the tid and id
                    phn[i].tid = tid;
                    phn[i].id = tbl[i].id;

                    // primary SAMPA string
                    for (j = 0;; j++) {
                        if (phn[i].sampa) {
                            if (j == 0) phn[i].sampa[j] = '\0';
                            strncat(phn[i].sampa, phn_scodes_table[tbl[i].scode[0][j]],
                                sz - (strlen(phn[i].sampa) + 1));
                            if (strcmp(phn_scodes_table[tbl[i].scode[0][j]], "\0")
                                == 0) {
                                    DEBUG_API("Primary SAMPA string: %s", phn[i].sampa);
                                    break;
                            }
                        } else {
                            rc = SXM_E_FAULT;
                            LEAVE_API("%s", sxm_sdk_format_result(rc));
                            UNLOCK(apimutex);
                            return rc;
                        }
                            }

                    // primary language association
                    phn[i].lang = tbl[i].lang[0];
                    DEBUG_API("Primary language association: %d", phn[i].lang);

                    // alternate SAMPA strings and language associations
                    for (k = 0; k < 7; k++) {
                        for (j = 0;; j++) {
                            if (phn[i].other[k].sampa) {
                                if (j == 0) phn[i].other[k].sampa[j] = '\0';
                                strncat(phn[i].other[k].sampa,
                                    phn_scodes_table[tbl[i].scode[k + 1][j]],
                                    sz - (strlen(phn[i].other[k].sampa) + 1));
                                if (strcmp(phn_scodes_table[tbl[i].scode[k + 1][j]],
                                    "\0") == 0) {
                                        DEBUG_API("Alternate SAMPA string: %s",
                                            phn[i].other[k].sampa);
                                        phn[i].other[k].lang = tbl[i].lang[k + 1];
                                        DEBUG_API("Alternate language association: %d",
                                            phn[i].other[k].lang);
                                        break;
                                }
                            } else {
                                rc = SXM_E_FAULT;
                                LEAVE_API("%s", sxm_sdk_format_result(rc));
                                UNLOCK(apimutex);
                                return rc;
                            }
                        }
                    }

                    // league list if TEAMS table
                    if (tid == SXM_PHN_TEAMS) {
                        strncpy(phn[i].lgl, tbl[i].lgl, sizeof(tbl[i].lgl));
                    }

                    // type if ICATEGORY table
                    if (tid == SXM_PHN_ICATEGORY)
                    {
                        phn[i].type = tbl[i].type;
                    }

                    // database version
                    phn[i].version = service->dbroot.version[index];

                    // object counter
                    (*obj)++;
                }
                break;

            default:

                ERROR_API("Undefined table ID: %d", tid);
                rc = SXM_E_INVAL;
                break;
            }

        } else {

            rc = SXM_E_FAULT;
        }

        LEAVE_API("%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
}

/************************************************************************
*                                                                      *
*            Requests                                                  *
*            ========                                                  *
*                                                                      *
************************************************************************/
/***************************************************************************//**
*
* This function registers/unregisters notification callback.
*
* The PHN service supports a single active request at a time by registering
* a notification callback.  The callback is invoked when any one of the phonetics
* tables is updated and a new version becomes available.   If the application
* registers multiple callbacks, only the last request registered will be active.
* The parameters to the callback function are the tabli id and version arguments
* The Table ID is one of SXM_PHN_CHANNEL, SXM_PHN_CATEGORY, SXM_PHN_TRAFFIC,
* SXM_PHN_TEAMS, SXM_PHN_LEAGUES, SXM_PHN_ICHANNEL, SXM_PHN_ICATEGORY.
* The version argument is the associated table version.
* If the callback function pointer argument is NON-NULL, the callback
* function is registered.  If the callback function pointer argument is
* NULL, the callback is unregistered.
* If WBMD module is included(SXM_USE_WBMD = 1) phonetics reports table
* update only after version is synchronized with WBMD Version Table.
*
* \param[in]  callback    The notification routine pointer (may be NULL).
*                         The callback provides the tid and version.
*
* \retval SXM_E_OK        Request accepted.
* \retval SXM_E_STATE     Service is not active.
*
* \note  The user callback function will be invoked by the collection thread
* when a new version of any one of the Phonetics Database Tables is available.
*
********************************************************************************/
int sxm_phn_request(void (*callback)(SXM_PHN_TABLES, uint)) {

    int rc = SXM_E_OK;

    // serialize this API
    LOCK(apimutex);

    // trace
    ENTER_API("(callback: %p)", callback);

    // service must be active, otherwise return "state" error
    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
        ERROR_API("Not started");
        LEAVE_API("%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    LOCK(service->service_mutex);

    if (NULL != callback) {
        DEBUG_API("Registering callback handler");
        service->request_callback = callback;
    } else {
        service->request_callback = NULL;
        DEBUG_API("Unregistering callback handler");
    }

    UNLOCK(service->service_mutex);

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
/***************************************************************************//**
*
* This function can be used to aid in debugging by setting the desired debug level
* for the service. This will enable Trace information.
*
* \param[in] debugLevel    Level of debugging desired.
*
* \retval SXM_E_OK         The debug level has been changed.
* \retval SXM_E_STATE      Service is not running.
*
* \note  A simple approach is to set the debug bit mask to all
*        ones (0xffffffff) which turns on all the debugging levels.
*
********************************************************************************/
int sxm_phn_set_debug(int debugLevel)
{
    int rc = SXM_E_OK;

    // serialize this API
    LOCK(apimutex);

    // trace
    ENTER_API("(debugLevel: %d)", debugLevel);

    // service must be active, otherwise return "state" error
    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
        ERROR_API("Not started");
        LEAVE_API("%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    // set the debug level
    service->ds.debug_level = (uint)debugLevel;

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
* This function reports the debug level for the service.
*
* \param[out] pDebugLevel  Caller-provided pointer for the returned debug level.
*
* \retval SXM_E_OK         Debug Level found.
* \retval SXM_E_STATE      Service is not running.
* \retval SXM_E_FAULT      Caller-provided pointer is NULL.
*
********************************************************************************/
int sxm_phn_get_debug(int *pDebugLevel)
{

    int rc = SXM_E_OK;

    // serialize this API
    LOCK(apimutex);

    // trace
    ENTER_API("(pDebugLevel: %p)", pDebugLevel);

    // service must be active, otherwise return "state" error
    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
        ERROR_API("Not started");
        LEAVE_API("%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    if (NULL == pDebugLevel)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        *pDebugLevel = (int)service->ds.debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
*
* This function fetches the current versions of the Phonetics table
* definitions and databases.
*
* The Phonetics database table versions (Table definitions and database tables)
* can be queried if the service is active. The current versions of the table
* defintions are returned as well as the current versions of the database tables.
* Values for Channel and Category(indexes 0 and 1) will be 0 when WBMD is ON.
* Values for IChannel and ICategory(indexes 5 and 6) will be 0 when WBMD is OFF.
*
* \param[out] tables   Pointer to SXMPhnTables.
*
* \retval SXM_E_OK     SXMPhnTables contains current table versions.
* \retval SXM_E_STATE  Service is not active.
* \retval SXM_E_FAULT  Input argument is NULL.
*
********************************************************************************/
int sxm_phn_tables(SXMPhnTables *tables) {

    int rc = SXM_E_OK;
    int i;
    PhoneticsTD *tbld;

    // serialize this API
    LOCK(apimutex);

    // trace
    ENTER_API("(tables: %p)", tables);

    // service must be active, otherwise return "state" error
    if  ( (status.service != SXM_SERVICE_OK) )
    {
        rc = SXM_E_STATE;
        ERROR_API("Not started");
        LEAVE_API("%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    if (tables == NULL) {
        ERROR_API("Null argument");
        rc = SXM_E_FAULT;

    } else {
        uint index;
        memset(tables, 0, sizeof(SXMPhnTables));
        for (i = SXM_PHN_CURRENT_FIRST; i <= SXM_PHN_CURRENT_LAST; i++) {
            index = service->indexes[i];
            tbld = (PhoneticsTD *)sxm_cfile_base_section(service->croot, index);
            tables->td.labels[i]  = tbld->lbno;
            tables->td.version[i] = tbld->tdver;
            tables->td.aumask[i]  = service->updtbl[index].aumask;
            tables->td.autrack[i] = service->updtbl[index].autrack;
            tables->tbl.curver[i] = service->version[index];
            tables->tbl.newver[i] = service->updtbl[index].tabver;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
*
* This function fetches the current versions of the Phonetics tables.
*
* The version information is always valid as this information is populated when 
* the service is started.
* Values for Channel and Category(indexes 0 and 1) will be 0 when WBMD is ON.
* Values for IChannel and ICategory(indexes 5 and 6) will be 0 when WBMD is OFF.
*
* \param[out] PhnVersions  Pointer to an array in the application's memory to
*                          populate five uint  representing the five tables with the 
*                          corresponding versions.
*                          This is the CHANNEL Table Version PhnVersions[0]
*                          This is the CATEGORY Table Version PhnVersions[1]
*                          This is the TRAFFIC Table Version PhnVersions[2]
*                          This is the TEAMS Table Version PhnVersions[3]
*                          This is the LEAGUES TableVersion PhnVersions[4]
*                          This is the ICHANNEL Table Version PhnVersions[5]
*                          This is the ICATEGORY TableVersion PhnVersions[6]
*
* \retval SXM_E_OK     Operation successful, PhnVersions in the application
*                      memory has been populated.
* \retval SXM_E_STATE  Service is not active.
* \retval SXM_E_FAULT  Input argument is NULL.
*
********************************************************************************/
int sxm_phn_get_versions(uint *PhnVersions) {
    int rc = SXM_E_OK;
    int i;

    // serialize this API
    LOCK(apimutex);

    // trace
    ENTER_API("(PhnVersions: %p)", PhnVersions);

    // service must be active, otherwise return "state" error
    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
        ERROR_API("Not started");
        LEAVE_API("%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    if (PhnVersions == NULL) {
        ERROR_API("Null argument");
        rc = SXM_E_FAULT;

    } else {
        memset(PhnVersions, 0, sizeof(*PhnVersions) * SXM_PHN_TABLE_COUNT);
        // Populate the version for the different tables
        for (i = SXM_PHN_CURRENT_FIRST; i <= SXM_PHN_CURRENT_LAST; i++) {
            PhnVersions[i] = service->version[service->indexes[i]];
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;

}
/***************************************************************************//**
*
* This function removes the engine-cycle file.
*
* The Phonetics service can be reset if the service is not active.Resetting
* the service deletes the cycle file and removes the OTA database PHN table
* defintions.
*
* \retval SXM_E_OK     Request accepted.
* \retval SXM_E_STATE  Servoce is active.
* \retval SXM_E_NOENT  Cycle file does not exist.
*
* \note  If the service is inactive, the engine-cycle file is removed if
* it exists.
*
********************************************************************************/
int sxm_phn_cfile_clean(void) {

    int rc = SXM_E_OK;

    // serialize this API
    LOCK(apimutex);

    // trace
    ENTER_API("");

    // service must be inactive, otherwise return "state" error
    if (status.service != SXM_SERVICE_STOPPED)
    {
        rc = SXM_E_STATE;
        ERROR_API("Not started");
        LEAVE_API("%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    // remove the cycle file
    rc = sxm_file_remove('T', PHN_SERVICE_NAME, PHN_CFILE_NAME);
    if (rc == -1)
        rc = SXM_E_NOENT;

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the phonetic data service to collect the version numbers
 * for the phonetic tables. 
 *
 *
 * \param[in]            SXM_WBMD_VER, version numbers  
 *
 * \retval  SXM_E_OK     Request to save data on stop is successful.
 * \retval  SXM_E_STATE  Service data not available
 *
************************************************************************/
#if (SXM_USE_WBMD != 0)
int sxm_phn_notify_version(SXM_WBMD_VER *pVer)
{
    INT32 rc;
    UNUSED_VAR(pVer);

    rc = sxm_phn_lli_send(NULL, 0U, PHN_VERSION_UPDATE);
    if (rc != SXM_E_OK) {
        CALLB_API("Asynchrounous notify with service not started (%s)",
                  sxm_sdk_format_result(rc));
        rc = SXM_E_STATE;
    }
    return rc; 
}
#endif
