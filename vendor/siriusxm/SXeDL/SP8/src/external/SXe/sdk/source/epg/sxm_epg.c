/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_epg.c
 * \author Leslie French, Sergey Kotov
 * \date 8/20/2013
 *
 * Implementation of the SXM SDK for Electronic Program Guide
 *
 ******************************************************************************/
#include "sxm_build.h"
#if SXM_USE_EPG

#define DEBUG_TAG "epg"

#include "sxm_epg_internal.h"

/** Status indicates if the service is running,
 * and if the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for EPG */
static EpgService *service = NULL;

/** A mutex used to ensure serial execution of the Service commands */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/* Forward declarations */
static int epg_save_data(SXMIOStat *pStat, void *pArg);

/******************************************************************************
 *                                                                            *
 *            Internal functions                                              *
 *            ==================                                              *
 *                                                                            *
 ******************************************************************************/

/***************************************************************************//**
 *
 * This function calls the defined callback function for the
 * function sxm_epg_start.
 * The module-level callback is described in the "Error Detection and Reporting"
 * section of the SX-9845-0340 Introduction Design Guide.
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional, not used here.
 *
 ******************************************************************************/
static void sxm_epg_report_up(int type, int param, ptr dsuser)
{
    CALLB_API("type: %d, param: %d, dsuser: %p", type, param, dsuser);

    service->callback(type, param);
}

/***************************************************************************//**
 *
 * The function allocates internal data pools used for data collecting
 *
 * \param[in] numDays number of days to receive (from 1 to EPG_NUM_DAYS_MAX)
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_NOMEM Memory allocation failed
 *
 ******************************************************************************/
static int sxm_epg_alloc_segments_pools(byte numDays)
{
    /* Allocate grid segments pool */
    service->numgGridSegmentsMax = (byte)(numDays * 2);
    service->gridSegmentPool =
        (EpgGridSegment*)sxe_calloc(service->numgGridSegmentsMax, sizeof(EpgGridSegment));
    if (NULL == service->gridSegmentPool)
    {
        service->numgGridSegmentsMax = 0;

        ERROR_API("Failed to allocate gridSegmentPool");
        return SXM_E_NOMEM;
    }

    /* Allocate string tables pool
       Number of string tables is calculated as follows
       (please refer to the "SX-9845-0318 EPG Design Guide" for details):
       numStringTables = 1 + (arithmetic progression from 1 to numDays)
       For example:
        Maximum number of string tables: 1 + (1 + 2 + ... + 8) = 37
        Number of string tables for 1 day: 1 + 1 = 2 */
    service->numStringTablesMax = (byte)(1 + ((1 + numDays) * numDays) / 2);
    service->stringTablePool =
        (EpgStringTable*)sxe_calloc(service->numStringTablesMax, sizeof(EpgStringTable));
    if (NULL == service->stringTablePool)
    {
        sxe_free(service->gridSegmentPool);
        service->gridSegmentPool = NULL;

        service->numgGridSegmentsMax = 0;
        service->numStringTablesMax = 0;

        ERROR_API("Failed to allocate stringTablePool");
        return SXM_E_NOMEM;
    }

    return SXM_E_OK;
}

/***************************************************************************//**
 *
 * The function releases all allocated resources used for internal data pools
 *
 ******************************************************************************/
static void sxm_epg_delete_segments_pools(void)
{
    if (NULL != service->gridSegmentPool)
    {
        sxe_free(service->gridSegmentPool);
        service->gridSegmentPool = NULL;

        service->numgGridSegmentsMax = 0;
    }

    if (NULL != service->stringTablePool)
    {
        sxe_free(service->stringTablePool);
        service->stringTablePool = NULL;

        service->numStringTablesMax = 0;
    }
}

/******************************************************************************
 *                                                                            *
 *            Application Interface                                           *
 *            =====================                                           *
 *                                                                            *
 ******************************************************************************/

/***************************************************************************//**
 *
 * The start routine starts the EPG service
 *
 * \param[in] numDays number of days to receive (from 1 to EPG_NUM_DAYS_MAX)
 *                    Note: all EPG data extraction API calls should be used
 *                    with a day number which does not exceed number of days
 *                    specified by this parameter.
 * \param[in] callback a routine that will receive EPG module-level
 *                     event indications
 * \param[in] debugLevel the debug level for the EPG module
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Already started
 * \retval SXM_E_INVAL numDays parameter is out of range
 * \retval SXM_E_FAULT NULL callback parameter
 * \retval SXM_E_NOMEM Memory allocation failed
 * \retval SXM_E_PIPE No radio device
 * \retval SXM_E_ERROR General error
 * \retval SXM_E_THREAD Thread creation failed
 *
 ******************************************************************************/
int sxm_epg_start(byte numDays,
                  EPG_EVENT_CALLBACK callback,
                  int debugLevel)
{
    int rc;
    SXMStatus sdk_status;
    SXMStatus lli_status = {SXM_SERVICE_OK, SXM_SUBS_FULL};

    LOCK(apimutex);

    ENTER_START_API(debugLevel,
                    "numDays: %u, callback: %p, debugLevel: %d",
                    numDays, callback, debugLevel);

    sxm_sdk_status(&sdk_status);
    sxm_sxi_status(&lli_status);

    if (status.service != SXM_SERVICE_STOPPED)
    {
        ERROR_API("Already started");
        rc = SXM_E_STATE;
    }
    else if ((sdk_status.service != SXM_SERVICE_OK) ||
             (lli_status.service != SXM_SERVICE_OK))
    {
        ERROR_API("SDK or link are not initialized");
        rc = SXM_E_STATE;
    }
    else if ((numDays == 0) ||
             (numDays > EPG_NUM_DAYS_TOTAL_MAX))
    {
        ERROR_API("Invalid numDays: %u", numDays);
        rc = SXM_E_INVAL;
    }
    else if (callback == NULL)
    {
        ERROR_API("Callback is not specified");
        rc = SXM_E_FAULT;
    }
    else
    {
        service = (EpgService *)sxe_calloc(1, sizeof(EpgService));
        if (service == NULL)
        {
            ERROR_API("Failed to allocate service object");
            rc = SXM_E_NOMEM;
        }
        else
        {
            int mutexInitialized = 0;

            /* Init the EPG service object */
            service->ds.debug_level = (uint)debugLevel;
            service->ds.status = &status;
            service->ds.substate_mutex = &apimutex;
            service->ds.maxau = EPG_AU_SIZE_MAX;
            service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
            service->ds.report = &sxm_epg_report_up;
            service->ds.complete = &sxm_epg_complete_au;
            service->ds.iom.pFunc = &epg_save_data;
            service->ds.iom.tQuota = sizeof(EpgCycleData);
            service->ds.dsis[0].dsi = EPG_DSI;
            BITSALL(service->ds.dsis[0].filter);
            strcpy(service->ds.service, EPG_SERVICE_NAME);
            service->callback = callback;
            service->numSegmentsToRecieve = numDays;

            if (SXM_EPAL_OK != sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR))
            {
                ERROR_API("Failed to init service mutex");
                rc = SXM_E_ERROR;
            }
            else
            {
                ++mutexInitialized;
                if (SXM_EPAL_OK != sxm_mutex_init(&service->cfile_mutex, SXM_MUTEX_TYPE_REGULAR))
                {
                    ERROR_API("Failed to init cfile mutex");
                    rc = SXM_E_ERROR;
                }
                else
                {
                    ++mutexInitialized;
                    rc = sxm_epg_alloc_segments_pools(numDays);
                    if (rc == SXM_E_OK)
                    {
                        rc = sxm_epg_protocol_start(service);
                        if (rc == SXM_E_OK)
                        {
                            rc = sxm_epg_lli_start(service);
                        }
                    }
                }
            }

            if (rc != SXM_E_OK)
            {
                ERROR_API("Failed to start service");

                /* Cleanup */
                sxm_epg_lli_stop();
                sxm_epg_protocol_stop();
                sxm_epg_delete_segments_pools();

                if (mutexInitialized == 2)
                {
                    sxm_mutex_destroy(&service->cfile_mutex);
                }

                if (mutexInitialized != 0)
                {
                    sxm_mutex_destroy(&service->service_mutex);
                }

                sxe_free(service);
                service = NULL;
            }
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function removes the engine-cycle file.
 *
 * \retval SXM_E_OK     Request accepted.
 * \retval SXM_E_STATE  Service is active.
 * \retval SXM_E_NOENT  Cycle file does not exist
 *
 * \note  If the service is inactive, the cycle file is removed if it exists.
 *
 ********************************************************************************/
SXESDK_API int sxm_epg_cfile_clean(void) {

    int rc = SXM_E_OK;

    // trace
    ENTER_API("");

    // serialize this API
    LOCK(apimutex);

    // service must be inactive, otherwise return "state" error
    if (status.service != SXM_SERVICE_STOPPED) {
        rc = SXM_E_STATE;
    }
    else {
        // remove the cycle file
        rc = sxm_file_remove('T', EPG_SERVICE_NAME, EPG_CYCLE_FILE_NAME);
        if (rc == -1) {
            rc = SXM_E_NOENT;
        }
        else {
            rc = SXM_E_OK;
        }
    }
    UNLOCK(apimutex);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 *
 * This function passes the current state and subscription status of the service
 * to the OEM developer.
 *
 * First validate the provided pointer. If it is good then populate it with the
 * current status information. Possible values are shown in sxm_common.h
 *
 * \param[out] pStatus pointer to the status structure
 *
 * \return SXe error code
 * \retval SXM_E_OK the status structure SXMStatus
 *                  has been successfully updated
 * \retval SXM_E_FAULT NULL pStatus parameter
 *
 ******************************************************************************/
int sxm_epg_status(SXMStatus *pStatus)
{
    int rc;

    if (NULL != pStatus)
    {
        LOCK(apimutex);
        *pStatus = status;
        UNLOCK(apimutex);
        rc = SXM_E_OK;
    }
    else
    {
        ERROR_API("pStatus = NULL");
        rc = SXM_E_FAULT;
    }

    return rc;
}

/***************************************************************************//**
 *
 * This function stops the EPG service and releases all allocated resources.
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_BUSY Attempt to stop the service from its own callback
 *
 ******************************************************************************/
int sxm_epg_stop(void)
{
    int rc;
    uint debugLevel = 0;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);
    ENTER_API("");

    if (SXM_SERVICE_OK != status.service)
    {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else
    {
        debugLevel = DEBUG_VAR;

        status.service = SXM_SERVICE_STOPPING;
        UNLOCK(apimutex);
        rc = sxm_epg_lli_stop();
        LOCK(apimutex);
        if (SXM_E_OK == rc)
        {
            sxm_epg_protocol_stop();
            sxm_epg_delete_segments_pools();
            sxm_mutex_destroy(&service->cfile_mutex);
            sxm_mutex_destroy(&service->service_mutex);

            sxe_free(service);
            service = NULL;

            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;
        }
        else
        {
            ERROR_API("LLI stop failed");
            status.service = SXM_SERVICE_OK;
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function establishes the callback routine which shall be called
 * whenever one of the EPG day schedules is updated
 *
 * \param[in] callback callback function called on EPG schedule update
 *                     (can be NULL to disable update notification)
 * \param[in] usercx a pointer to a data provided by caller
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 *
 ******************************************************************************/
int sxm_epg_request(EPG_DAY_UPDATE_CALLBACK callback, ptr usercx)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("callback: %p, usercx: %p", callback, usercx);

    if (SXM_SERVICE_OK != status.service)
    {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else
    {
        service->request_callback = callback;
        service->pUpdateArg = usercx;
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Starts an extraction
 *
 * \param[in] day day number which schedule is required for.
 *                Valid values: from 0 to numDays-1,
 *                where numDays is the maximum number of days
 *                specified in the sxm_epg_start().
 * \param[in] sid channel's Service ID which schedule is required for.
 *                Valid values: from 1 to SXM_ARCH_NUM_SIDS.
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_INVAL Invalid parameter (out of range)
 * \retval SXM_E_BUSY Extraction is currently in progress
 * \retval SXM_E_NOENT There is no program entry corresponding
 *                     to desired parameters or the schedule is incomplete
 *
 ******************************************************************************/
int sxm_epg_begin(byte day, ushort sid)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("day: %u, sid: %u", day, sid);

    if (SXM_SERVICE_OK != status.service)
    {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (day >= service->numSegmentsToRecieve)
    {
        ERROR_API("Invalid day: %u", day);
        rc = SXM_E_INVAL;
    }
    else if ((sid == 0) || (sid >= SXM_ARCH_NUM_SIDS))
    {
        ERROR_API("Invalid sid: %u", sid);
        rc = SXM_E_INVAL;
    }
    else
    {
        rc = sxm_epg_protocol_begin(day, sid);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Extracts a single program
 *
 * \param[out] pRet a pointer to a SXMEPGProgram structure
 *                  which is filled in by the call
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 *                     or sxm_epg_begin() has not been called
 * \retval SXM_E_FAULT NULL pRet parameter
 * \retval SXM_E_NOENT There are no more Program entries
 *                     (extraction is completed)
 *
 ******************************************************************************/
int sxm_epg_extract_program(SXMEPGProgram *pRet)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("pRet: %p", pRet);

    if (SXM_SERVICE_OK != status.service)
    {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (pRet == NULL)
    {
        ERROR_API("pRet = NULL");
        rc = SXM_E_FAULT;
    }
    else
    {
        rc = sxm_epg_protocol_extract_program(pRet);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Terminates the extraction
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 *                     or there is no active extraction
 *                     (no prior call of sxm_epg_begin)
 *
 ******************************************************************************/
int sxm_epg_end(void)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("");

    if (SXM_SERVICE_OK != status.service)
    {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else
    {
        rc = sxm_epg_protocol_end();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Extracts a program with specified time
 * between program start time and program end time inclusive
 *
 * \param[in] day day number which schedule is required for (0 for today).
 *                Valid values: from 0 to numDays-1,
 *                where numDays is the maximum number of days
 *                specified in the sxm_epg_start().
 * \param[in] sid channel's Service ID which schedule is required for
 * \param[in] time number of seconds from the beginning of the specified day
 * \param[out] pRet a pointer to a SXMEPGProgram structure
 *                  which is filled in by the call
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_FAULT NULL pRet argument
 * \retval SXM_E_INVAL Invalid argument (out of range)
 * \retval SXM_E_BUSY Extraction is currently in progress
 * \retval SXM_E_NOENT There is no program entry corresponding
 *                     to desired parameters or schedule is incomplete
 *
 ******************************************************************************/
int sxm_epg_get_program(byte day,
                        ushort sid,
                        uint time,
                        SXMEPGProgram *pRet)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("day: %u, sid: %u, time: %u, pRet: %p",
              day, sid, time, pRet);

    if (SXM_SERVICE_OK != status.service)
    {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (day >= service->numSegmentsToRecieve)
    {
        ERROR_API("Invalid day: %u", day);
        rc = SXM_E_INVAL;
    }
    else if ((sid == 0) || (sid >= SXM_ARCH_NUM_SIDS))
    {
        ERROR_API("Invalid sid: %u", sid);
        rc = SXM_E_INVAL;
    }
    else if (time >= SECONDS_IN_DAY)
    {
        ERROR_API("Invalid time: %u", time);
        rc = SXM_E_INVAL;
    }
    else if (pRet == NULL)
    {
        ERROR_API("pRet = NULL");
        rc = SXM_E_FAULT;
    }
    else
    {
        rc = sxm_epg_protocol_get_program(day, sid, time, pRet);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function can be used to aid in debugging
 * by setting the desired debug level for the service.
 * This will enable Trace information.
 *
 * \param[in] debugLevel the debug level for the module
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 *
 ******************************************************************************/
int sxm_epg_set_debug(int debugLevel)
{
    int rc;

    LOCK(apimutex);

    if (SXM_SERVICE_OK != status.service)
    {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else
    {
        service->ds.debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel: %d", debugLevel);
        rc = SXM_E_OK;
    }

    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function reports the debug level for the service.
 *
 * \param[out] pDebugLevel returned debug level for the module
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_FAULT NULL pDebugLevel parameter
 *
 ******************************************************************************/
int sxm_epg_get_debug(int *pDebugLevel)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("pDebugLevel: %p", pDebugLevel);

    if (SXM_SERVICE_OK != status.service)
    {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (NULL == pDebugLevel)
    {
        ERROR_API("pDebugLevel = NULL");
        rc = SXM_E_FAULT;
    }
    else
    {
        *pDebugLevel = (int)service->ds.debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * The routine flushes any cached epg service data required to be persisted over
 * power-cycles to the persisted file system such as non-volatile memory (NVM). 
 *
 * \param[in,out] pStat the I/O statistics to update
 * \param[in] pArg the callback argument
 *
 * \retval  SXM_E_OK     Data has been written to file system successfully.
 * \retval  SXM_E_STATE  Service data not available
 * \retval  SXM_E_PIPE   Error writing service data to file system
 *
 ********************************************************************************/
static int epg_save_data(SXMIOStat *pStat, void *pArg)
{
    int rc;
    UNUSED_VAR(pArg);
    LOCK(apimutex);
    ENTER_LLI("pStat: %p, pArg: %p", pStat, pArg);

    if (status.service != SXM_SERVICE_OK)
    {
        ERROR_LLI("Not started");
        rc = SXM_E_STATE;
    }
    else
    {
        LOCK(service->service_mutex);
        rc = sxm_epg_commit(service, pStat);
        UNLOCK(service->service_mutex);
    }

    LEAVE_LLI("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

#endif /* SXM_USE_EPG */
