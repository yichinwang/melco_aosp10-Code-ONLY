/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_wxtab.c
 * \author Leslie French, Ilya Talantsev
 * \date 6/25/2015
 *
 * Implementation of the SXM SDK for Tabular Weather
 *
 ******************************************************************************/

#define DEBUG_TAG "wxtab"

#include "sxm_wxtab_internal.h"

/** Status indicates if the service is running, and if
 * the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for WxTab.
 */
static WxTabService *service = NULL;

/** A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/** Forward declaration
 */
static int wxtab_save_data(SXMIOStat *pStat, void *pArg);

/***************************************************************************//**
 *
 * This function calls the defined callback function for the function
 * sxm_wxtab_start.
 *
 * The module-level callback is described in the "Error Detection and Reporting"
 * section of the SX-9845-0340 Introduction Design Guide. 
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional, not used here.
 *
 ******************************************************************************/
static void sxm_wxtab_report_up(int type, int param, ptr dsuser) {
    CALLB_API("type: %d, param: %d, dsuser: %p", type, param, dsuser);

    service->callback(type, param);
}

/***************************************************************************//**
 *
 * The start routine starts the Tabular Weather (WxTab) service
 *
 * First it checks to see if the service has already started. If not then it
 * initializes information about the WxTab service, then starts the WxTab
 * protocol decoder and low level functions.
 * 
 * \param[in] callback      A callback function defined by the OEM developer
 *                          to be called when the service needs to report some
 *                          information after a successful start.
 * \param[in] debugLevel    the debug level for the wxtab module, see 
 *                          "Debugging" section in SX-9845-0339 Core Design Guide
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_STATE      Service is already running, or SDK framework has not
 *                          been initialized, or Link has not been established.
 * \retval SXM_E_PIPE       Failed due to Low Level Interface Pipe error.
 * \retval SXM_E_FAULT      Service pointer is NULL.
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval SXM_E_THREAD     Thread creation failed.
 * \retval SXM_E_NO_DB      Failed because tfile does not exist.
 * \retval SXM_E_BAD_DB     Failed because tfile is corrupt.
 *
 ******************************************************************************/
SXESDK_API int sxm_wxtab_start(void (*callback)(int, int), int debugLevel) {
    int rc = SXM_E_OK;
    SXMStatus sxe_status;
    BOOL smutex = FALSE;
    BOOL cmutex = FALSE;
    BOOL pmutex = FALSE;

    // serialize this API
    LOCK(apimutex);

    ENTER_START_API(debugLevel,
                    "callback: %p, debugLevel: %d",
                    callback, debugLevel);

    if (status.service != SXM_SERVICE_STOPPED)
    {
        ERROR_API("Already started");
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    if (NULL == callback)
    {
        ERROR_API("NULL callback");
        UNLOCK(apimutex);
        return SXM_E_FAULT;
    }

    // the SDK must be OK, otherwise return "state" error
    sxm_sdk_status(&sxe_status);
    if (sxe_status.service != SXM_SERVICE_OK)
    {
        ERROR_API("SDK not started");
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }
    else
    {
        // the SXi Link must be OK, otherwise return "state" error
        sxm_sxi_status(&sxe_status);
        if (sxe_status.service != SXM_SERVICE_OK)
        {
            ERROR_API("SXI (link) not started");
            UNLOCK(apimutex);
            return SXM_E_STATE;
        }
    }

    do
    {
        service = (WxTabService*)sxe_calloc(1, sizeof(WxTabService));
        if (!service)
        {
            rc = SXM_E_NOMEM;
            break;
        }

        service->ds.debug_level = (uint)debugLevel;

        DEBUG_API("\nWxTabService\t = %d\n"
            "WxTabCycle\t = %d\n"
            "WxTabExtraction\t = %d\n"
            "WxTabUpdate\t = %d\n"
            "WxTabDbState\t = %d\n"
            "WxTabRFD\t = %d\n",
            sizeof(WxTabService),
            sizeof(WxTabCycle),
            sizeof(WxTabExtraction),
            sizeof(WxTabDbState),
            sizeof(WxTabRFD));

        service->ds.status = &status;
        service->ds.substate_mutex = &apimutex;
        service->callback = callback;

        //  create and init the service object
        service->ds.maxau = WXTAB_AU_SIZE_MAX;
        service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        service->ds.report = &sxm_wxtab_report_up;
        service->ds.complete = &sxm_wxtab_complete_au;
        service->ds.carsize = WXTAB_CARID_BITLEN;
        service->ds.collected = NULL;
        service->ds.rfd_done = sxm_wxtab_rfd_done;
        service->ds.iom.pFunc = &wxtab_save_data;
        service->ds.queue_callback = sxm_wxtab_msg_hander;
        service->ds.iom.tQuota = sizeof(WxTabCycle);
        service->ds.dsis[0].dsi = WXTAB_DSI;
        BITSALL(service->ds.dsis[0].filter);
        strncpy(service->ds.service, WXTAB_SERVICE_NAME,
            sizeof(service->ds.service) - 1);

        rc = sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR);
        if (rc != SXM_EPAL_OK)
        {
            ERROR_API("Failed to init service mutex");
            rc = SXM_E_ERROR;
            break;
        }
        smutex = TRUE;

        rc = sxm_mutex_init(&service->coll.mutex, SXM_MUTEX_TYPE_REGULAR);
        if (rc != SXM_EPAL_OK)
        {
            ERROR_API("Failed to init coll mutex");
            rc = SXM_E_ERROR;
            break;
        }
        cmutex = TRUE;

        rc = sxm_mutex_init(&service->poicoll.mutex, SXM_MUTEX_TYPE_REGULAR);
        if (rc != SXM_EPAL_OK)
        {
            ERROR_API("Failed to init poicoll mutex");
            rc = SXM_E_ERROR;
            break;
        }
        pmutex = TRUE;

        sxm_wxtab_update_init(service);

        // Start up the DB
        if ((rc = sxm_wxtab_db_start(service)) != SXM_E_OK)
        {
            ERROR_API("Failed to load DB");
            break;
        }

        if ((rc = sxm_wxtab_protocol_start(service)) != SXM_E_OK)
        {
            ERROR_API("Failed to start protocol");
            break;
        }

        if ((rc = sxm_wxtab_lli_start(service)) != SXM_E_OK)
        {
            ERROR_API("Failed to start LLI");
            break;
        }

        rc = sxm_lli_timer(service->lli, sxm_wxtab_timer_callback,
            WXTAB_COLLECTION_EXPIRATION_CHECK_PERIOD);

    } while (FALSE);

    if (rc != SXM_E_OK)
    {
        if (service)
        {
            if (sxm_wxtab_lli_stop() == SXM_E_OK)
            {
                sxm_wxtab_update_uninit();
                sxm_wxtab_protocol_stop(service);
                (void)sxm_wxtab_db_stop(service);

                if (cmutex)
                {
                    sxm_mutex_destroy(&service->coll.mutex);
                }

                if (pmutex)
                {
                    sxm_mutex_destroy(&service->poicoll.mutex);
                }

                if (smutex)
                {
                    sxm_mutex_destroy(&service->service_mutex);
                }

                status.service = SXM_SERVICE_STOPPED;
                status.substate = SXM_SUBS_UNKNOWN;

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
SXESDK_API int sxm_wxtab_cfile_clean(void) {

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
        rc = sxm_file_remove('T', WXTAB_SERVICE_NAME, WXTAB_SERVICE_CFILE_NAME);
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
 * \param[out] ret   SXMStatus pointer - provided by the developer.
 *                   This structure is filled with the service system level
 *                   and substate level states.
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ******************************************************************************/
SXESDK_API int sxm_wxtab_status(SXMStatus *ret)
{
    int rc;

    /* if the service is running and DEBUG features enabled
       then report this function is running */
    if (service)
    {
        CALLR_API("");
    }

    if (ret != NULL)
    {
        /* fill the caller-supplied memory with the current status */
        LOCK(apimutex);
        *ret = status;
        UNLOCK(apimutex);
        rc = SXM_E_OK;
    }
    else
    {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/***************************************************************************//**
 *
 * This function stops the Tabular Weather service.
 *
 * This function stops the Tabular Weather service and release all allocated
 * resources. The cycle file cached service data is optionally committed to
 * memory at this time based on the value of auto_save_on_stop. The routine
 * will block if there is an extraction currently in progress, and will fail
 * if it is called from within a notification callback routine.
 *
 * An unrecoverable SXe service event has occurred when calling the sxm_wxtab_stop
 * function when either the return status code of SXM_E_STATE or SXM_E_BUSY is
 * returned with that status.service being SXM_SERVICE_OK. In this event, the
 * application developer shall reset the SXe system so that the service(s) and
 * the supporting framework can be reinitialized to a pristine condition.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
 * \retval SXM_E_STATE  Service is not started.
 * \retval SXM_E_FAULT  Service structure is NULL.
 *
 ******************************************************************************/
SXESDK_API int sxm_wxtab_stop(void)
{
    int rc;
    uint debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);
    ENTER_API("");

    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    } else {

        //  if this is BUSY we can't stop the service here
        status.service = SXM_SERVICE_STOPPING;
        UNLOCK(apimutex);
        rc = sxm_wxtab_lli_stop();
        LOCK(apimutex);
        if (rc == SXM_E_OK)
        {
            if (service->ext)
            {
                sxm_wxtab_user_end(service);
            }

            if (service->coll.state == WXTAB_COLLECTION_STATE_ACTIVE)
            {
                sxm_wxtab_user_remove(service);
            }

            if (service->locext)
            {
                sxm_wxtab_user_locations_end(&service->locext);
            }

            if (service->poiext)
            {
                sxm_wxtab_user_poi_end(service);
            }

            sxm_wxtab_update_uninit();
            sxm_wxtab_protocol_stop(service);
            (void)sxm_wxtab_db_stop(service);

            sxm_mutex_destroy(&service->service_mutex);
            sxm_mutex_destroy(&service->coll.mutex);
            sxm_mutex_destroy(&service->poicoll.mutex);

            sxe_free(service);
            service = NULL;

            // service is stopped
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;
        }
        else
        {
            status.service = SXM_SERVICE_OK;
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Creates request for weather and ski conditions for region
 * 
 * The WxTab service supports only a single request at a time. The SDK
 * implementation limits the data returned from the request to a most four
 * states in area of interest, no matter how large area is specified in the 
 * request. WxTab collection requests operate over a Map Bounding
 * Rectangle(MBR). The extraction requests return a list of weather stations
 * or ski resorts sorted by distance from a location. The initial location value
 * may be specified on the collection request. If no point is specified,
 * extractions will proceed from the center point of the supplied MBR.
 *
 * \param[in] mbr a pointer to a Map Rectangle over \b which data are collected.
 * \param[in] location returned locations list will be sorted by
 *                          distance from this point to weather station
 *                          or ski resort.
 * \param[in] notification a pointer to the notification callback routine.
 * \param[in] usercx a user context value supplied on the callback.
 * \param[out] handle a pointer to a \b ptr variable used to contain the
 *                    returned handle.
 *
 * \retval SXM_E_OK      %Request has been created
 * \retval SXM_E_BUSY    Collection request already active
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_INVAL   Invalid parameter (e.g. lon, lat out of range)
 * \retval SXM_E_STATE   Service in wrong state
 * \retval SXM_E_BAD_DB  WxTab baseline database corrupt
 * 
 ******************************************************************************/
SXESDK_API int sxm_wxtab_request(const SXMMBR *mbr, const SXMPoint *location,
    void (*notification)(ptr, ptr), ptr usercx, ptr *handle)
{
    int rc;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("mbr: %p, location: %p, notification: %p, usercx: %p, handle: %p",
        mbr, location, notification, usercx, handle);

    if (service->coll.state) {
        rc = SXM_E_BUSY;
    } else if ((mbr == NULL) || (notification == NULL) || (handle == NULL)) {
        rc = SXM_E_FAULT;
    } else if (!sxm_mbr_valid(mbr)) {
        rc = SXM_E_INVAL;
    } else if (location && !sxm_point_valid(location)) {
        rc = SXM_E_INVAL;
    } else {
        if (location) {
            memcpy(&service->coll.center, location,
                sizeof(service->coll.center));
        } else {
            // center point is MBR center
            service->coll.center.lon =
                (mbr->ll.lon + mbr->ur.lon) / 2;
            service->coll.center.lat =
                (mbr->ll.lat + mbr->ur.lat) / 2;
        }

        memcpy(&service->coll.mbr, mbr, sizeof(service->coll.mbr));
        service->coll.notification = notification;
        service->coll.usercx = usercx;

        rc = sxm_wxtab_user_request(&service->coll);
        *handle = &service->coll;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/***************************************************************************//**
 *
 * Modifies region and center point for created request
 *
 * If a new location value is not supplied, the old value is retained (it does
 * not reset to the center of the new MBR). If a new mbr is not supplied, the
 * old MBR will be used. This is to support the most usual case of modifying a
 * request, when a vehicle has moved sufficiently far from its previous
 * position that a new collection is warranted, but the vehicle position is
 * still close to the point of the last extraction. As the application moves
 * the extraction (location) point, it should check to see that the new point
 * lies within the collection area, and update the area as the point approaches,
 * or crosses, the boundary of the area.
 *
 * \param[in] handle handle of request in collecting state.
 * \param[in] mbr new rectangular area of interest or NULL.
 * \param[in] location new center point for request or NULL.
 *
 * \retval SXM_E_OK      Operation successful
 * \retval SXM_E_BUSY    Collection request is not in active state or
 *                       POI extraction is in progress
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_INVAL   Invalid parameter (e.g. lon, lat out of range)
 * \retval SXM_E_STATE   Service in wrong state
 * \retval SXM_E_BAD_DB  WxTab baseline database corrupt
 *
 ******************************************************************************/
SXESDK_API int sxm_wxtab_modify(ptr handle, const SXMMBR *mbr, const SXMPoint *location)
{
    int rc;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("handle: %p, mbr: %p, location: %p", handle, mbr, location);

    if  (handle != &service->coll) {
        rc = SXM_E_INVAL;
    } else if ((!mbr) && (!location)) {
        rc = SXM_E_FAULT;
    } else if  (service->coll.state != WXTAB_COLLECTION_STATE_ACTIVE) {
        rc = SXM_E_BUSY;
    } else if (mbr && !sxm_mbr_valid(mbr)) {
        rc = SXM_E_INVAL;
    } else if ((location) && (!sxm_point_valid(location))) {
        rc = SXM_E_INVAL;
    } else if (service->poiext && ISBITSET(service->poiext->attr, WXTAB_POI_EXT_COLL_LOCS)) {
        rc = SXM_E_BUSY;
    } else {
        rc = sxm_wxtab_user_modify((WxTabCollection*)handle, mbr , location);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/***************************************************************************//**
 *
 * Removes a collection MBR, and all the data associated with it
 *
 * \param[in] handle the handle for the original request.
 *
 * \retval SXM_E_OK      %Request has been removed
 * \retval SXM_E_BUSY    Collection request is being extracted or 
 *                          POI extraction is in progress
 * \retval SXM_E_INVAL   Invalid parameter(s)
 * \retval SXM_E_STATE   Service in wrong state
 *
 ******************************************************************************/
SXESDK_API int sxm_wxtab_remove(ptr handle)
{
    int rc;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("handle: %p", handle);

    if  (handle != &service->coll) {
        rc = SXM_E_INVAL;
    } else if (service->coll.state != WXTAB_COLLECTION_STATE_ACTIVE) {
        rc = SXM_E_BUSY;
    } else if (service->poiext && ISBITSET(service->poiext->attr, WXTAB_POI_EXT_COLL_LOCS)) {
        rc = SXM_E_BUSY;
    } else {
        rc = sxm_wxtab_user_remove(service);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/**********************************************************************//**
 *
 * Starts an extraction.
 *
 * \param[in] handle the handle for the collection request.
 * \param[in] type defines type of data to be extracted - for ski conditions
 *                \ref SXM_WXTAB_EXTRACT_SKI or for weather conditions/forecasts
 *                \ref SXM_WXTAB_EXTRACT_WEATHER
 * \param[in] location pointer to a new center point value or NULL.
 *
 * \retval SXM_E_OK     %Extraction has been started
 * \retval SXM_E_BUSY   %Request is being extracted
 * \retval SXM_E_INVAL  Wrong parameter
 * \retval SXM_E_NOENT  There are no objects to be extracted for this request
 * \retval SXM_E_NOMEM  Not enough memory to start the extraction
 * \retval SXM_E_STATE  Service in wrong state
 *
 ************************************************************************/
SXESDK_API int sxm_wxtab_begin(ptr handle, int type, const SXMPoint *location)
{
    int rc;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("handle: %p, type: %d, location: %p", handle, type, location);

    if (handle != &service->coll) {
        rc = SXM_E_INVAL;
    } else if (service->coll.state != WXTAB_COLLECTION_STATE_ACTIVE) {
        rc = SXM_E_BUSY;
    } else if ((type != SXM_WXTAB_EXTRACT_WEATHER) &&
        (type != SXM_WXTAB_EXTRACT_SKI)) {
        rc = SXM_E_INVAL;
    } else if ((location) && (!sxm_mbr_inside(&service->coll.real_mbr, location))) {
        rc = SXM_E_INVAL;
    } else {
        rc = sxm_wxtab_user_begin(type, (WxTabCollection*)handle, location);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/**********************************************************************//**
 *
 * Weather conditions are extracted by this routine.
 *
 * Individual weather reporting locations and weather conditions and 
 * forecasts are returned in distance-sorted order from the current
 * location point
 *
 * \param[in] handle the handle for the collection request.
 * \param[in] time_mask the bitfield of flags defining the forecast
 *                          types to be extracted according to 
 *                          SXMWxTabForecastTypes enumeration
 * \param[out] out a pointer to a SXMWXTabWeatherObject record which
 *                     is filled in by the call
 *
 * \retval SXM_E_OK     Operation is successful
 * \retval SXM_E_BUSY   %Request not in weather extraction state
 * \retval SXM_E_FAULT  NULL parameter
 * \retval SXM_E_INVAL  Wrong parameter
 * \retval SXM_E_NOENT  End of list
 * \retval SXM_E_STATE  Service in wrong state
 *
 ************************************************************************/
SXESDK_API int sxm_wxtab_extract_weather(ptr handle, uint time_mask,
    SXMWXTabWeatherObject *out)
{
    int rc;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("handle: %p, time_mask: 0x%x, out: %p", handle, time_mask, out);

    if  (!out) {
        rc = SXM_E_FAULT;
    } else if (handle != &service->coll) {
        rc = SXM_E_INVAL;
    } else if (service->coll.state != WXTAB_COLLECTION_STATE_EXTRACT_WEATHER) {
        rc = SXM_E_BUSY;
    } else {
        rc = sxm_wxtab_user_extract_weather((WxTabCollection *)handle,
            time_mask, out);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/**********************************************************************//**
 *
 * Ski conditions are extracted by this routine.
 *
 * Individual ski area locations and ski conditions are returned in
 * distance-sorted order from the current location point
 *
 * \param[in] handle the handle for the collection request.
 * \param[out] out a pointer to a SXMWXTabSkiObject record which
 *                     is filled in by the call
 *
 * \retval SXM_E_OK     Operation is successful
 * \retval SXM_E_BUSY   %Request not in weather extraction state
 * \retval SXM_E_FAULT  NULL parameter
 * \retval SXM_E_INVAL  Wrong parameter
 * \retval SXM_E_NOENT  End of list
 * \retval SXM_E_STATE  Service in wrong state
 *
 ************************************************************************/
SXESDK_API int sxm_wxtab_extract_ski(ptr handle, SXMWXTabSkiObject *out)
{
    int rc;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("handle: %p, out: %p", handle, out);

    if  (!out) {
        rc = SXM_E_FAULT;
    } else if (handle != &service->coll) {
        rc = SXM_E_INVAL;
    } else if (service->coll.state != WXTAB_COLLECTION_STATE_EXTRACT_SKI) {
        rc = SXM_E_BUSY;
    } else {
        rc = sxm_wxtab_user_extract_ski((WxTabCollection *)handle, out);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/**********************************************************************//**
 *
 * Completes extraction process
 *
 * This routine terminates the extraction, and unlocks the data for 
 * update
 *
 * \param[in] handle the handle for the collection request.
 *
 * \retval SXM_E_OK     Operation is successful
 * \retval SXM_E_BUSY   %Request not in extraction state
 * \retval SXM_E_INVAL  Wrong parameter
 * \retval SXM_E_STATE  Service in wrong state
 *
 ************************************************************************/
SXESDK_API int sxm_wxtab_end(ptr handle)
{
    int rc;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("handle: %p", handle);

    if (handle != &service->coll) {
        rc = SXM_E_INVAL;
    } else if (service->coll.state <= WXTAB_COLLECTION_STATE_ACTIVE) {
        rc = SXM_E_BUSY;
    } else {
        sxm_wxtab_user_end(service);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * This function returns distance from the sort point to the closest edge 
 * of the MBR.
 * 
 * The closest routine allow the application to adjust the collection MBR as 
 * described in section "When to Modify?" of SX-9845-0340 Introduction Design
 * Guide.
 *
 * \note      The returned value is in the current units (miles or kilometers) 
 *                as set by the global SDK "units" option.
 *
 * \param[in] pSort       the point from which to measure the distance.
 * \param[out] pDist      the distance from the sort point to the closest edge of
 *                          the MBR.
 *
 * \retval SXM_E_OK       Distance calculated successfully.
 * \retval SXM_E_FAULT    NULL parameter.
 * \retval SXM_E_INVAL    sort point lies outside MBR
 *
 ********************************************************************************/
SXESDK_API int sxm_wxtab_point_closest(const SXMPoint *pSort, SXMFLOAT *pDist) {

    int rc = SXM_E_OK;
    SXMFLOAT dist;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("pSort: %p, pDist: %p", pSort, pDist);

    if  (pSort == NULL || pDist == NULL)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        dist = sxm_mbr_closest(&service->coll.mbr, pSort);
        if (sxm_is_negative(dist))
            rc = SXM_E_INVAL;
        else
            *pDist = dist;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function returns distance from the sort point to the furthest edge 
 * of the MBR.
 *
 * The furthest routines allow the application to adjust the collection MBR 
 * as described in section "When to Modify?" of SX-9845-0340 Introduction
 * Design Guide
 *
 * \note The returned value is in the current units (miles or kilometers) 
 *               as set by the global SDK "units" option.
 *
 * \param[in] pSort      the point from which to measure the distance.
 * \param[out] pDist     the distance from the sort point to the furthest edge of
 *                           the MBR.
 *
 * \retval SXM_E_OK      Distance calculated successfully.
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_INVAL   sort point lies outside MBR
 *
 ********************************************************************************/
SXESDK_API int sxm_wxtab_point_furthest(const SXMPoint *pSort, SXMFLOAT *pDist) {

    int rc = SXM_E_OK;
    SXMFLOAT dist;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("pSort: %p, pDist: %p", pSort, pDist);

    if  (pSort == NULL || pDist == NULL)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        dist = sxm_mbr_furthest(&service->coll.mbr, pSort);
        if (sxm_is_negative(dist))
            rc = SXM_E_INVAL;
        else
            *pDist = dist;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function returns actual request MBR.
 *
 * During request creation or modification the service can reduce collection
 * area based taking into account provided MBR and center point. As result
 * the actual area there data are being collected can be different than application
 * knows. This function allows application to get this real MBR and find out 
 * actual collection area.
 *
 * \param[in] handle      the collection handle created previously.
 * \param[out] pMbr       the actual collection MBR.
 *
 * \retval SXM_E_OK       Success.
 * \retval SXM_E_FAULT    NULL parameter(s).
 * \retval SXM_E_INVAL    Invalid request handle
 * \retval SXM_E_STATE    Service is in wrong state
 *
 ********************************************************************************/
SXESDK_API int sxm_wxtab_get_mbr(ptr handle, SXMMBR *pMbr) {

    int rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("(handle=%p, pMbr=%p)", handle, pMbr);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service is not started");
        rc = SXM_E_STATE;
    }
    else if ((handle == NULL) || (pMbr == NULL)) {
        ERROR_API("NULL parameter");
        rc = SXM_E_FAULT;
    }
    else if (handle != &service->coll) {
        ERROR_API("Invalid extraction handle");
        rc = SXM_E_INVAL;
    }
    else {
        *pMbr = service->coll.real_mbr;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * The debug interface allows the application to change the logging level on the 
 * WxTab service once it has been initialized.
 *
 * \param[in]           debugLevel  Level of debugging desired.
 *
 * \retval SXM_E_OK     set debug successful
 * \retval SXM_E_STATE  if service is not running
 *
 ********************************************************************************/
SXESDK_API int sxm_wxtab_set_debug(int debugLevel)
{
    int rc;

    LOCK(apimutex);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        service->ds.debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel=0x%x", debugLevel);
        rc = SXM_E_OK;
    }

    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * This function is used to get the debug level for the service.
 *
 * \param[out]          pDebugLevel returned debug level.
 *
 * \retval SXM_E_OK     on success
 * \retval SXM_E_STATE  if service is not running
 * \retval SXM_E_FAULT  if pDebugLevel is NULL
 *
 ********************************************************************************/
int sxm_wxtab_get_debug(int *pDebugLevel)
{
    int rc;

    LOCK(apimutex);

    if (SXM_SERVICE_OK != status.service)
    {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("pDebugLevel: %p", pDebugLevel);

    if (NULL == pDebugLevel)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        *pDebugLevel = (int)service->ds.debug_level;
        DEBUG_API("debugLevel: 0x%x", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/**********************************************************************//**
 *
 * This function returns current version of WxTab database.
 *
 * \note The version will only change once an RFD-based file update 
 *       has been completely and successfully applied.
 *
 * \param[out] pVer        a pointer to the returned DB version.
 *
 * \retval SXM_E_OK        DB version is retrieved and populated into pVer
 * \retval SXM_E_FAULT     NULL parameter
 * \retval SXM_E_STATE     Service in wrong state
 *
 ************************************************************************/
SXESDK_API int sxm_wxtab_get_version(uint *pVer)
{
    int ret = SXM_E_OK;

    // serialize this API
    LOCK(apimutex);

    // trace
    ENTER_API("pVer: %p", pVer);

    // Return pointer shall not be NULL
    if (!pVer)
    {
        ret = SXM_E_FAULT;
        ERROR_API("NULL parameter");
    }
    // service must active, otherwise return "state" error
    else if ( status.service != SXM_SERVICE_OK )
    {
        ret = SXM_E_STATE;
        ERROR_API("Service not started");
    }
    else
    {
        LOCK(service->db.db_mutex);
        *pVer = service->db.ro.version;
        UNLOCK(service->db.db_mutex);

        DEBUG_API("version: %u", *pVer);
    }

    LEAVE_API("%s", sxm_sdk_format_result(ret));
    UNLOCK(apimutex);

    return ret;
}

/**********************************************************************//**
 *
 * The sxm_wxtab_locations_begin function initializes the extraction of
 * weather reporting locations or ski areas that are located in the 
 * tabular weather's database.
 *
 * The sxm_wxtab_locations_begin, sxm_wxtab_locations_extract and
 * sxm_wxtab_locations_end is a quick method for extracting weather
 * reporting stations to populate an application's implementation of a
 * textual pick list by state and then by weather station. The pick
 * list can be used by the application to populate favorite weather
 * reporting stations or preferred points of interest.
 *
 * \note Prerequisites for this function: service should be started
 *      and in \ref SXM_SERVICE_OK state; there should be no any other 
 *      locations extractions started.
 *
 * \param[in] type  Type of locations to be extracted: 
 *                      \ref SXM_WXTAB_EXTRACT_WEATHER for weather
 *                      reporting locations.
 *                      \ref SXM_WXTAB_EXTRACT_SKI for ski areas
 * \param[in] state A state ID containing required locations or 0 for full
 *                      locations list.
 *
 * \retval SXM_E_OK     Operation successful.
 * \retval SXM_E_NOENT  No locations of certain type for this state.
 * \retval SXM_E_NOMEM  Not enough memory to proceed.
 * \retval SXM_E_STATE  Service in incorrect state.
 * \retval SXM_E_BUSY   Locations request already in progress.
 * \retval SXM_E_INVAL  Incorrect parameter.
 *
 ************************************************************************/
SXESDK_API int sxm_wxtab_locations_begin(int type, int state)
{
    int rc = SXM_E_OK;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("type: %d, state: %d", type, state);

    if (service->locext) {
        rc = SXM_E_BUSY;
    } else if (((type != SXM_WXTAB_EXTRACT_WEATHER) &&
        (type != SXM_WXTAB_EXTRACT_SKI)) || (state < 0) || 
        (state > SXM_STATES_INDEX_MAX)) {
        rc = SXM_E_INVAL;
    } else {
        rc = sxm_wxtab_user_locations_begin(&service->locext, type, state);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/**********************************************************************//**
 *
 * The sxm_wxtab_locations_extract function extracts a weather reporting
 * location or ski area location one location at a time.
 *
 * To retrieve all the locations ready for extraction, the application
 * is to continue to call the extract function until SXM_E_NOENT is
 * returned (end of list is reached). Before using the
 * sxm_wxtab_locations_extract function, the application will need to call
 * the sxm_wxtab_locations_begin function and then end with the
 * sxm_wxtab_locations_end function to free up resources.
 *
 * \param[out]  out     A pointer to a structure to be filled
 *                          by location information.
 *
 * \retval SXM_E_OK     Operation successful.
 * \retval SXM_E_FAULT  Pointer is NULL.
 * \retval SXM_E_NOENT  End of list.
 * \retval SXM_E_STATE  Service in incorrect state.
 * \retval SXM_E_BUSY   Location extraction not started.
 * \retval SXM_E_BAD_DB Cannot read database.
 *
 ************************************************************************/
SXESDK_API int sxm_wxtab_locations_extract(SXMWxTabLocation *out)
{
    int rc = SXM_E_OK;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("out: %p", out);

    if (!service->locext) {
        rc = SXM_E_BUSY;
    } else if (!out) {
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_wxtab_user_locations_extract(service->locext, out);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/**********************************************************************//**
 *
 *
 * The sxm_wxtab_locations_end function completes extraction of weather
 * reporting locations or ski areas and deallocates resources.
 *
 * This function is used in combination with the sxm_wxtab_locations_begin,
 * sxm_wxtab_locations_extract and sxm_wxtab_locations_end as a quick
 * method for extracting weather reporting stations.
 *
 * \retval SXM_E_OK     Operation successful.
 * \retval SXM_E_STATE  Service in incorrect state.
 * \retval SXM_E_BUSY   Location extraction not started.
 *
 ************************************************************************/
SXESDK_API int sxm_wxtab_locations_end(void)
{
    int rc = SXM_E_OK;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("");

    if (!service->locext) {
        rc = SXM_E_BUSY;
    } else {
        sxm_wxtab_user_locations_end(&(service->locext));
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/***************************************************************************//**
 * The routine flushes any cached wxtab service data required to be persisted over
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
static int wxtab_save_data(SXMIOStat *pStat, void *pArg)
{
    int rc;
    UNUSED_VAR(pArg);
    LOCK(apimutex);
    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else {
        ENTER_LLI("pStat: %p, pArg: %p", pStat, pArg);

        LOCK(service->service_mutex);
        rc = sxm_wxtab_cfile_commit(&service->cfile, NULL);
        UNLOCK(service->service_mutex);

        LEAVE_LLI("%s", sxm_sdk_format_result(rc));
    }
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * This function is used to set or clear the Preferred Points of Interests (PPOIs)
 *
 * This function also sets a notification callback \p notification. The callback is
 * called when the dynamic data has changed. The 1st argument to the callback is
 * a \p usercx (a caller specific data) provided by the caller, the second argument
 * to the callback is a bitwise-or of all the \ref PPOISpec::ppoi_user_flag 
 * values of all the PPOIs that changed.
 *
 * \note In order to clean up current PPOI list this function can be called with
 * \p count == 0: values of \p specs, \p notification and \p usercx will 
 * be ignored.
 *
 * \param[in]  count number of elements in the \p specs.
 * \param[in]  specs array of points of interests, see \ref SXMWxTabLocation::id field.
 * \param[in]  notification notification callback.
 * \param[in]  usercx user data passed to each callback call
 *
 * \retval SXM_E_OK     on success
 * \retval SXM_E_STATE  if service is not running
 * \retval SXM_E_FAULT  if \p ids is \p NULL while \p count is greater than 0
 * \retval SXM_E_INVAL  if \p count is more than \ref SXM_WXTAB_PPOI_MAX
 * \retval SXM_E_BUSY   POI extraction in progress.
 *
 ********************************************************************************/
int sxm_wxtab_set_ppoi_list(uint count, const PPOISpec * specs,
    void (*notification)(ptr, uint), ptr usercx)
{
    int rc;

    LOCK(apimutex);

    ENTER_API("count: %u, specs: %p, notification: %p, usercx: %p",
        count, specs, notification, usercx);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (service->poiext)
    {
        rc = SXM_E_BUSY;
    }
    else if ((count > 0) && !specs)
    {
        rc = SXM_E_FAULT;
    }
    else if (count > SXM_WXTAB_PPOI_MAX) 
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        rc = sxm_wxtab_user_set_ppoi_list(count, specs, notification, usercx);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * This function begins an POI extraction.
 *
 * \note Calls to sxm_wxtab_request, sxm_wxtab_modify and sxm_wxtab_set_ppoi_list
 *       will return SXM_E_BUSY until sxm_wxtab_poi_end is called.
 *
 * \param[in] mbr        POI extraction MBR.
 * \param[in] filter     condition for extracted entry. The filter mask is defined
 *                       by SXM_LOCATION_IS_IN_PPOIS, SXM_LOCATION_IS_IN_COLLECTION, 
 *                       SXM_LOCATION_IS_IN_EXTRACTION and SXM_LOCATION_ALL. 
 *                       8 LSB are reserved for own application flags which will be used
 *                       for PPOI filtrations.
 * \param[in] type       a type of locations to be extracted: ski or weather
 *
 * \retval SXM_E_OK      POI extraction has been started.
 * \retval SXM_E_BUSY    POI extraction in progress.
 * \retval SXM_E_INVAL   invalid MBR provided or type is incorrect
 * \retval SXM_E_NOENT   there are no locations inside the MBR
 * \retval SXM_E_STATE   service is not started
 *
 ********************************************************************************/
int sxm_wxtab_poi_begin(const SXMMBR *mbr, ushort filter, int type)
{
    int rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("mbr: %p, filter: %x, type: %d", mbr, filter, type);

    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else if (service->poiext)
    {
        rc = SXM_E_BUSY;
    }
    else if (mbr && !sxm_mbr_valid(mbr)) 
    {
        rc = SXM_E_INVAL;
    }
    else if ((type != SXM_WXTAB_EXTRACT_SKI) && (type != SXM_WXTAB_EXTRACT_WEATHER))
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        rc = sxm_wxtab_user_poi_begin(mbr, filter, type);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * This function extracts the next location weather conditions from the POI
 * extracted MBR in accordance with POI filter
 *
 * \param[in] time_mask the bitfield of flags defining the forecast
 *                          types to be extracted according to 
 *                          SXMWxTabForecastTypes enumeration
 * \param[out] out a pointer to a SXMWXTabWeatherObject record which
 *                     is filled in by the call
 *
 * \retval SXM_E_OK      data has been extracted.
 * \retval SXM_E_STATE   Service in wrong state
 * \retval SXM_E_BUSY    POI extraction in wrong state
 * \retval SXM_E_FAULT   NULL parameter. 
 * \retval SXM_E_NOENT   There are no more entries. All entries have been extracted.
 *
 ********************************************************************************/
int sxm_wxtab_poi_extract_weather(uint time_mask, SXMWXTabWeatherObject *out)
{
    int rc;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("time_mask: 0x%x, out: %p", time_mask, out);

    if  (!out) {
        rc = SXM_E_FAULT;
    } else if (service->poicoll.state != WXTAB_COLLECTION_STATE_EXTRACT_WEATHER) {
        rc = SXM_E_BUSY;
    } else {
        rc = sxm_wxtab_user_poi_extract_weather(service->poiext,
            time_mask, out);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * This function extracts the next location ski conditions from the POI
 * extracted MBR in accordance with POI filter
 *
 * \param[out] out a pointer to a SXMWXTabSkiObject record which
 *                     is filled in by the call
 *
 * \retval SXM_E_OK      data has been extracted.
 * \retval SXM_E_STATE   Service in wrong state
 * \retval SXM_E_BUSY    POI extraction in wrong state
 * \retval SXM_E_FAULT   NULL parameter. 
 * \retval SXM_E_NOENT   There are no more entries. All entries have been extracted.
 *
 ********************************************************************************/
int sxm_wxtab_poi_extract_ski(SXMWXTabSkiObject *out)
{
    int rc;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("out: %p", out);

    if  (!out) {
        rc = SXM_E_FAULT;
    } else if (service->poicoll.state != WXTAB_COLLECTION_STATE_EXTRACT_SKI) {
        rc = SXM_E_BUSY;
    } else {
        rc = sxm_wxtab_user_poi_extract_ski(service->poiext, out);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * This function terminates the POI extraction and allows calls to 
 * sxm_wxtab_request, sxm_wxtab_modify and sxm_wxtab_set_ppoi_list to proceed 
 * without returning SXM_E_BUSY.
 *
 * \retval SXM_E_OK    Extraction ended successfully.
 * \retval SXM_E_STATE Service is not started 
 * \retval SXM_E_BUSY  POI extraction not in progress
 *
 ********************************************************************************/
int sxm_wxtab_poi_end(void)
{
    int rc;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("");

    if (service->poicoll.state <= WXTAB_COLLECTION_STATE_ACTIVE) {
        rc = SXM_E_BUSY;
    } else {
        sxm_wxtab_user_poi_end(service);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}
