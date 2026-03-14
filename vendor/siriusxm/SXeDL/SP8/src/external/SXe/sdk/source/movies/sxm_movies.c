/************************************************************************
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 ********************************************************************//**
 * \file sxm_movies.c
 * \author Frank Falcone
 * \date 8/26/2013
 *
 * Implementation of the SXM SDK for Movie Times Data Service            *
 ************************************************************************/

#define DEBUG_TAG "movies"

#include "sxm_movies_internal.h"

// Ensure api structure meets minimum requirements for data service.
SIZE_GE_STATIC_ASSERT(SXM_MOVIES_ACTOR_NAMES_SIZE_MAX, MOVIES_MIN_ACTOR_NAMES_SIZE);
SIZE_GE_STATIC_ASSERT(SXM_MOVIES_SYSNOPSIS_SIZE_MAX, MOVIES_MIN_SYSNOPSIS_SIZE);

/** Status indicates if the service is running, and if
 *  the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for Movies.*/
static MovieService *service = NULL;

/** A mutex used to ensure serial execution of the Service commands. */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/** Forward declaration */
static int movies_save_data(SXMIOStat *pStat, void *pArg);

/*****************************************************************************//**
 * This function calls the defined callback function for the function
 * sxm_movies_start (below).
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional parameter, not used here
 *
 ********************************************************************************/
static void sxm_movies_report_up( int type, int param, ptr dsuser )
{
    CALLB_API("type: %d, param: %d, dsuser: %p", type, param, dsuser);

    //  now would be a good time to check the timestamp
    if (type == SXM_CALLBACK_SUBS)
    {
        sxm_movies_check_timestamp();
    }
    service->callback(type, param);
}

/*****************************************************************************//**
 *
 * This function removes any existing collection requests
 *
 ********************************************************************************/
static void sxm_movies_delete_request( void )
{
    LOCK(service->grid.mutex);

    if (service->grid.ext.state != SXM_GRID_EXT_STATE_IDLE)
    {
        memset(&service->grid.ext, 0, sizeof(SXMStateGridExtraction));
    }

    UNLOCK(service->grid.mutex);
}

/***************************************************************************//**
 * This function destroys the movies service object
 *
 ******************************************************************************/
static void sxm_movies_service_destroy( void )
{
    sxm_stategrid_heap_free(&service->grid);
    sxe_free(service);
    service = NULL;

    return;
}

/***************************************************************************//**
 * This function creates the movies service object
 *
 ******************************************************************************/
static int sxm_movies_service_create( void )
{
    int rc;

    if ((service = (MovieService *)sxe_calloc(1, sizeof(MovieService))) == NULL)
    {
        rc = SXM_E_NOMEM;
       ERROR_API("No memory to create service structure of size %u bytes",
                 sizeof(MovieService));
    }
    else
    {
        rc = sxm_stategrid_heap_alloc(&service->grid, ARRAY_SIZE(service->records));
        if (rc != SXM_E_OK)
        {
            sxe_free(service);
            service = NULL;
        }
    }

    return rc;
}

/*****************************************************************************//**
 * This function starts the SXM Movies Times service.
 *
 * First it checks to see if the service has already started. If not, it then initializes
 * information about the Movies service, then starts the SXM Movies protocol decoder
 * and low level functions. When successful, Movies data collection will start.
 *
 * \param[in] callback    A callback function defined by the OEM developer to be called when
 *                        the service needs to report some information after a successful start.
 * \param[in] debugLevel  Set the service debug level. This should be set to 0 for release code.
 *
 * \retval SXM_E_OK       Start completed successfully.
 * \retval SXM_E_STATE    Service is already running.
 * \retval SXM_E_FAULT    NULL callback argument
 * \retval SXM_E_NOMEM    Memory could not be allocated for the service.
 * \retval SXM_E_NO_DB    Failed because tfile does not exist.
 * \retval SXM_E_BAD_DB   Failed because tfile is corrupt.
 * \retval SXM_E_PIPE     Failed due to Low Level Interface Pipe error.
 * \retval SXM_E_THREAD   Failed due to error starting the pix thread.
 * \retval  SXM_E_NO_STATES No States DB
 * \retval  SXM_E_BAD_STATES The States DB file exists but it's cannot be used
 *
 ********************************************************************************/
int sxm_movies_start( void (*callback)(int, int), int debugLevel )
{
    int rc = SXM_E_OK;
    SXMStatus sdk_status;
    SXMStatus link_status = {SXM_SERVICE_OK, SXM_SUBS_FULL};

    // serialize this API
    LOCK(apimutex);
    ENTER_START_API(debugLevel,
                    "callback: %p, debugLevel: %d",
                    callback, debugLevel);

    sxm_sdk_status(&sdk_status);
    sxm_sxi_status(&link_status);

    if  ( (status.service != SXM_SERVICE_STOPPED) )
    {
        ERROR_API("Already started");
        rc = SXM_E_STATE;
    }
    else if (sdk_status.service != SXM_SERVICE_OK)
    {
        ERROR_API("SDK not started");
        rc = SXM_E_STATE;
    }
    else if (link_status.service != SXM_SERVICE_OK)
    {
        ERROR_API("SXI (link) not started");
        rc = SXM_E_STATE;
    }
    else if  (callback == NULL)
        rc = SXM_E_FAULT;
    else if ((rc = sxm_movies_service_create()) != SXM_E_OK)
    {
        DEBUG_API(": failed to create service structure");
    }
    else
    {
        service->ds.debug_level = (uint)debugLevel;

        service->ds.status = &status;
        service->ds.substate_mutex = &apimutex;
        service->callback = callback;

        sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR);
        sxm_mutex_init(&service->PFavorites.mutex, SXM_MUTEX_TYPE_REGULAR);
        sxm_mutex_init(&service->grid.dbmutex, SXM_MUTEX_TYPE_REGULAR);

        //  create the movies service object
        service->ds.maxau = MOVIES_RFD_AU;
        service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        service->ds.report = &sxm_movies_report_up;
        service->ds.complete = &sxm_movies_complete_au;
        service->ds.rfd_done = &sxm_movies_rfd_done;
        service->ds.queue_callback  = &sxm_movies_msg_hander;
        service->ds.carsize = 3;
        service->ds.iom.pFunc = &movies_save_data;
        service->ds.iom.tQuota = sizeof(MoviesSave);
        service->sections_update = MOVIES_CFILE_UPDATE_NONE;

        // Carousel IDs 0,1,2 and 3 come in on DSI 610
        service->ds.dsis[0].dsi = MOVIES_DSI;
        BITSALL(service->ds.dsis[0].filter);
        strncpy(&service->ds.service[0], MOVIES_SERVICE_NAME,
                sizeof(service->ds.service) - 1);
        service->grid.ext.state = SXM_GRID_EXT_STATE_IDLE;
        sxm_mutex_init(&service->grid.mutex, SXM_MUTEX_TYPE_REGULAR);

        rc = sxm_movies_database_start(service, &service->db_version);

        if  (rc != SXM_E_OK)
        {
            sxm_mutex_destroy(&service->grid.mutex);
            sxm_mutex_destroy(&service->grid.dbmutex);
            sxm_mutex_destroy(&service->service_mutex);
            sxm_mutex_destroy(&service->PFavorites.mutex);
            sxm_movies_service_destroy();
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;

            if (rc == SXM_E_NOENT) {
                ERROR_API("No database file");
                rc = SXM_E_NO_DB;
            }
            else if (rc == SXM_E_CORRUPT || rc == SXM_E_PIPE) {
                ERROR_API("Bad database file");
                rc = SXM_E_BAD_DB;
            }
        }
        else
        {
            sxm_movies_update_init(service);

            rc = sxm_movies_protocol_start(service);
            if (rc != SXM_E_OK)
            {
                ERROR_API("Protocol start failed (rc=%d)", rc);
                sxm_movies_update_uninit();
                sxm_movies_database_stop();
                sxm_mutex_destroy(&service->grid.mutex);
                sxm_mutex_destroy(&service->grid.dbmutex);
                sxm_mutex_destroy(&service->service_mutex);
                sxm_mutex_destroy(&service->PFavorites.mutex);
                sxm_movies_service_destroy();
                status.service = SXM_SERVICE_STOPPED;
                status.substate = SXM_SUBS_UNKNOWN;
            }
            else
            {
                rc = sxm_movies_lli_start(service);
                if (rc != SXM_E_OK)
                {
                    ERROR_API("Failed to start LLI (rc=%d)", rc);
                    sxm_movies_update_uninit();
                    sxm_movies_protocol_stop();
                    sxm_movies_database_stop();
                    sxm_mutex_destroy(&service->grid.mutex);
                    sxm_mutex_destroy(&service->grid.dbmutex);
                    sxm_mutex_destroy(&service->service_mutex);
                    sxm_mutex_destroy(&service->PFavorites.mutex);
                    sxm_movies_service_destroy();
                    status.service = SXM_SERVICE_STOPPED;
                    status.substate = SXM_SUBS_UNKNOWN;
                }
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
SXESDK_API int sxm_movies_cfile_clean(void) {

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
        rc = sxm_file_remove('T', MOVIES_SERVICE_NAME, MOVIES_CFILE_NAME);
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

/*****************************************************************************//**
 * This function passes the current state and subscription status of the service 
 * to the OEM developer.
 *
 * First validate the provided pointer. If it is good then populate it with the
 * current status information. Possible values are shown in sxm_common.h.
 *
 * \param[out] ret       SXMStatus pointer provided by the developer. This structure
 *                       is filled with the service system level and substate level states.
 *
 * \retval SXM_E_OK      Operation completed successfully.
 * \retval SXM_E_FAULT   Null argument.
 *
 ********************************************************************************/
int sxm_movies_status( SXMStatus *ret )
{
    int rc;

    if (ret != NULL)
    {
        /* fill the caller-supplied memory with the current status */
        LOCK(apimutex);
        *ret = status;
        UNLOCK(apimutex);
        rc = SXM_E_OK;
    }
    else
        rc = SXM_E_FAULT;

    return rc;
}

/*****************************************************************************//**
 * This function stops the SXM Movies service and clean up memory.
 *
 * The routine will terminate any extraction currently in progress, and will fail 
 * if it is called from within a notification callback routine.
 *
 * \retval SXM_E_OK       Service stopped successfully.
 * \retval SXM_E_FAULT    Internal Null Reference encountered.
 * \retval SXM_E_BUSY     Thread cannot stop itself.
 * \retval SXM_E_STATE    Service is already stopped.
 *
 ********************************************************************************/
int sxm_movies_stop( void )
{
    int rc;
    uint debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    // serialize this API
    LOCK(apimutex);

    ENTER_API("");

    if  ( (status.service != SXM_SERVICE_OK) )
    {
        ERROR_API("Not started");
        rc = SXM_E_STATE;  //  already stopped
    }
    else
    {
        // set service state to 'stopping'
        status.service = SXM_SERVICE_STOPPING;
        UNLOCK(apimutex);
        rc = sxm_movies_lli_stop();
        LOCK(apimutex);

        if (rc == SXM_E_OK)
        {
            sxm_movies_update_uninit();
            sxm_movies_protocol_stop();
            sxm_movies_database_stop();
            sxm_movies_delete_request();
            sxm_mutex_destroy(&service->grid.mutex);
            sxm_mutex_destroy(&service->grid.dbmutex);
            sxm_mutex_destroy(&service->service_mutex);
            sxm_mutex_destroy(&service->PFavorites.mutex);
            sxm_movies_service_destroy();

            // service is stopped
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;

        } else {

            status.service = SXM_SERVICE_OK;
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}


/*****************************************************************************//**
 * This function sets up an Movies request.
 *
 * \note The Movies service supports only a single request at a time.
 * The SDK implementation limits the data returned from the request to at most four
 * states around the vehicle, no matter how large an area is specified in the request.
 * Movies Times collection requests operate over a Map Bounding Rectangle (MBR).
 * The extraction requests return a list of Movie Theater Locations sorted by distance 
 * from a Point. The initial Point value may be specified on the collection request.
 * If no point is specified, extractions will proceed from the center point of the supplied MBR.
 * The Movie Times Service limits the number of locations in its list to no more than 256 locations.
 * This limit provides bounds on the memory and CPU used by the service.
 * If the requested area (mbr) contains more than 256 locations, the area is progressively 
 * reduced until it contains 256 or fewer locations. As the application moves the extraction 
 * (center) point, it should check to see that the new point lies within the collection area, 
 * and update the area as the point approaches, or crosses, the boundary of the area
 *
 * \param[in] mbr            pointer to the request bounding rectange.
 * \param[in] location       a point structure for the center of the request.
 * \param[in] notification   a callback function for when the request is updated.
 * \param[in] usercx         the extraction's usercx.
 * \param[out] handle        a handle to the extraction request.
 *
 * \retval SXM_E_OK          Callback set up correctly.
 * \retval SXM_E_STATE       Service is not started
 * \retval SXM_E_BUSY        Maximum Number of Requests are active.
 * \retval SXM_E_FAULT       ext, handle or notification is NULL
 * \retval SXM_E_INVAL       parameter is invalid.
 *
 ********************************************************************************/
int sxm_movies_request( SXMMBR *mbr, SXMPoint *location,
                        void (*notification)(ptr, ptr),
                        ptr usercx, ptr *handle )
{
    int rc = SXM_E_OK;

    // serialize this API
    LOCK(apimutex);

    ENTER_API("");

    if ( (status.service != SXM_SERVICE_OK) )
        rc = SXM_E_STATE;
    else
    {
        if ((service->grid.ext.state != SXM_GRID_EXT_STATE_IDLE) ||
            (service->PoiExtract.mask_src_origin != SXM_POI_EXT_INACTIVE))
            rc = SXM_E_BUSY;
        else if (mbr == NULL || handle == NULL || notification == NULL)
            rc = SXM_E_FAULT;
        else if (!sxm_mbr_valid(mbr))
            rc = SXM_E_INVAL;
        else
        {
            memcpy(&service->grid.ext.mbr, mbr, sizeof(SXMMBR));

            // The location is optional; if the user didn't specify, we just
            // use the center of the mbr as the location.
            if  (location)
            {
                if (sxm_point_valid(location) && sxm_mbr_inside(mbr, location))
                    memcpy(&service->grid.ext.center, location, sizeof(SXMPoint));
                else
                    rc = SXM_E_INVAL;
            }
            else
            {
                service->grid.ext.center.lon = (mbr->ll.lon + mbr->ur.lon)/2;
                service->grid.ext.center.lat = (mbr->ll.lat + mbr->ur.lat)/2;
            }

            if (rc == SXM_E_OK)
            {
                service->grid.ext.notification = notification;
                service->grid.ext.usercx = usercx;
                if ((rc = sxm_movies_user_request(&service->grid.ext)) == SXM_E_OK)
                {
                    *handle = &service->grid.ext;
                }
            }
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * This function modifies an existing Movies request.
 *
 * The modify routine will update the collection MBR and optionally the sort point.
 *
 * \note If a new location value is not supplied, the old value is retained 
 * (it does not reset to the center of the new MBR). If a new mbr is not supplied, 
 * the old MBR will be used.
 *
 * \param[in] handle      a handle to the extraction request.
 * \param[in] mbr         pointer to the request bounding rectange.
 * \param[in] location    a point structure for the center of the request.
 *
 * \retval SXM_E_OK       request modified.
 * \retval SXM_E_BUSY     There is no existing request.
 * \retval SXM_E_FAULT    NULL argument for one or more of ext, 
 *                        handle, mbr or location.
 * \retval SXM_E_INVAL    parameter is invalid. e.g. lon, lat out of range,
 *                        the location point is not within the mbr
 * \retval SXM_E_STATE    service is not started.
 *
 ********************************************************************************/
int sxm_movies_modify( ptr handle, const SXMMBR *mbr, const SXMPoint *location )
{
    int rc;
    // serialize this API
    LOCK(apimutex);

    ENTER_API(":handle=%p, mbr=%p, location=%p", handle, mbr, location);

    if ( (status.service != SXM_SERVICE_OK) )
        rc = SXM_E_STATE;
    else
    {
        const SXMMBR *pMBR = (mbr)?mbr:&service->grid.ext.mbr;
        const SXMPoint *pLOC = (location)?location:&service->grid.ext.center;

        if  (handle == NULL || (mbr==NULL && location==NULL))
            rc = SXM_E_FAULT;
        else if (handle != &service->grid.ext)
            rc = SXM_E_INVAL;
        else if ((service->grid.ext.state != SXM_GRID_EXT_STATE_ACTIVE) ||
                 (service->PoiExtract.mask_src_origin != SXM_POI_EXT_INACTIVE))
            rc = SXM_E_BUSY;
        else if (mbr && !sxm_mbr_valid(mbr))
            rc = SXM_E_INVAL;
        else if (location && !sxm_point_valid(location))
            rc = SXM_E_INVAL;
        else if (!sxm_mbr_inside(pMBR, pLOC))
            rc = SXM_E_INVAL;
        else
        {
            rc = sxm_movies_user_modify(mbr, location);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}


/*****************************************************************************//**
 * This function removes an existing Movies request.
 *
 * The remove routine will remove a collection MBR, and all the data associated with it.
 * Once the request has been removed, the handle should not be used on any subsequent calls.
 *
 * \param[in] handle     a handle to the extraction request.
 *
 * \retval SXM_E_OK      request removed.
 * \retval SXM_E_STATE   Service is not started.
 * \retval SXM_E_BUSY    There is no existing request.
 * \retval SXM_E_FAULT   ext or handle is NULL.
 * \retval SXM_E_INVAL   Invalid parameter, e.g. request has already been deleted
 *
 ********************************************************************************/
int sxm_movies_remove( ptr handle )
{
    int rc = SXM_E_OK;

    // serialize this API
    LOCK(apimutex);

    ENTER_API(":handle=%p", handle);

    if ( (status.service != SXM_SERVICE_OK) )
        rc = SXM_E_STATE;
    else if (handle == NULL)
        rc = SXM_E_FAULT;
    else if ((handle != &service->grid.ext) || 
        (service->grid.ext.state == SXM_GRID_EXT_STATE_IDLE)) {
        rc = SXM_E_INVAL;
    }
    else if ((service->grid.ext.state != SXM_GRID_EXT_STATE_ACTIVE) ||
             (service->PoiExtract.mask_src_origin != SXM_POI_EXT_INACTIVE)) {
        rc = SXM_E_BUSY;
    }
    else if (sxm_lli_on_thread(service->lli) ||
        (service->grid.ext.flags & SXM_SDK_FLAG_INUSE)) {
        rc = SXM_E_BUSY;
    }
    else
        sxm_movies_delete_request();

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * This function begins an Movie extraction and may also optionally changes 
 * the sorting center point.
 *
 * \param[in] handle       a handle to the extraction request.
 * \param[in] location     a point structure for the center of the request.
 *
 * \retval SXM_E_OK        extraction setup sucessfully.
 * \retval SXM_E_STATE     service is not started
 * \retval SXM_E_BUSY      request has already been made.
 * \retval SXM_E_FAULT     ext or handle is NULL
 * \retval SXM_E_INVAL     invalid parameter, e.g. location value not within
 *                         current mbr or the request has already been deleted.
 *
 ********************************************************************************/
int sxm_movies_begin( ptr handle, SXMPoint *location )
{
    int rc = SXM_E_OK;

    // serialize this API
    LOCK(apimutex);

    ENTER_API("");

    if ( (status.service != SXM_SERVICE_OK) )
        rc = SXM_E_STATE;
    else
    {
        if  (handle == NULL)
            rc = SXM_E_FAULT;
        else if (handle != &service->grid.ext)
            rc = SXM_E_INVAL;
        else if  (service->grid.ext.state != SXM_GRID_EXT_STATE_ACTIVE)
            rc = SXM_E_BUSY;
        //  the extraction center must lie within the MBR being collected
        else if  (location && !sxm_mbr_inside(&service->grid.ext.mbr, location))
            rc = SXM_E_INVAL;
        else
        {
            sxm_movies_user_begin(location);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * This function extracts an individual theater location in distance-sorted order 
 * from the current center point.
 *
 * \param[in] handle       a handle to the extraction request.
 * \param[out] out         a pointer to an SXM Theater Location that will be
 *                         populated with movie times data.
 *
 * \retval SXM_E_OK        extraction ended sucessfully.
 * \retval SXM_E_STATE     extraction is not already in progress.
 * \retval SXM_E_FAULT     ext, handle or out is NULL.
 * \retval SXM_E_INVAL     request has already been deleted
 * \retval SXM_E_NOENT     no entry found.
 *
 ********************************************************************************/
int sxm_movies_extract_theater( ptr handle, SXMMovieTheater *out )
{
    int rc = SXM_E_OK;

    // serialize this API
    LOCK(apimutex);

    ENTER_API("");

    if ( (status.service != SXM_SERVICE_OK) )
        rc = SXM_E_STATE;
    else
    {
        if  (out == NULL || handle == NULL) 
            rc = SXM_E_FAULT;
        else if (handle != &service->grid.ext)
            rc = SXM_E_INVAL;
        else if  (service->grid.ext.state != SXM_GRID_EXT_STATE_EXTRACTING)
            rc = SXM_E_STATE;
        else
        {
            rc = sxm_movies_user_extract(out);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * This function terminates the extraction and unlocks the data for update.
 *
 * \param[in] handle       a handle to the extraction request.
 *
 * \retval SXM_E_OK        extraction ended sucessfully.
 * \retval SXM_E_STATE     service is not started.
 * \retval SXM_E_FAULT     ext or handle is NULL.
 * \retval SXM_E_INVAL     invalid parameter, request has been deleted
 *
 ********************************************************************************/
int sxm_movies_end( ptr handle )
{
    int rc = SXM_E_OK;

    // serialize this API
    LOCK(apimutex);

    ENTER_API("");

    if ( (status.service != SXM_SERVICE_OK) )
        rc = SXM_E_STATE;
    else if  (handle == NULL)
        rc = SXM_E_FAULT;
    else if (handle != &service->grid.ext)
        rc = SXM_E_INVAL;
    else if  (service->grid.ext.state != SXM_GRID_EXT_STATE_EXTRACTING)
        rc = SXM_E_STATE;
    else
    {
        service->grid.ext.state = SXM_GRID_EXT_STATE_ACTIVE;
        sxm_movies_user_end();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}


/*****************************************************************************//**
 * This function returns the movie description information of a specified language and mvid.
 *
 * \note If a requested language other than English is not available for items in the 
 * SXMMovieObject object, English will be substituted automatically.
 *
 * \param[in] mvid        movie ID to extract.
 * \param[out] out        a pointer to an SXM Movie Object that will be
 *                        populated with movie details.
 *
 * \retval SXM_E_OK       extraction ended successfully.
 * \retval SXM_E_STATE    service is not started.
 * \retval SXM_E_NOENT    no entry available
 * \retval SXM_E_INVAL    invalid lang parameter specified.
 * \retval SXM_E_FAULT    ext or handle is invalid; or the request
 *                        has already been deleted.
 *
 ********************************************************************************/
int sxm_movies_get_movie( byte mvid, SXMMovieObject *out ) 
{
    int rc = SXM_E_OK;

    // serialize this API
    LOCK(apimutex);

    ENTER_API("");

    if ( (status.service != SXM_SERVICE_OK) )
        rc = SXM_E_STATE;
    else if  (out == NULL)
        rc = SXM_E_FAULT;
    else
    {
        SXMSdkConfig config;
        rc = sxm_sdk_get_config(&config);
        if (rc == SXM_E_OK)
        {
            SXMMovieLang lang;
            switch ( config.lang )
            {
                case SXM_SDK_LANG_ENGLISH: lang = SXM_MOVIES_LANG_ENGLISH; break;
                case SXM_SDK_LANG_SPANISH: lang = SXM_MOVIES_LANG_SPANISH; break;
                case SXM_SDK_LANG_FRENCH: lang = SXM_MOVIES_LANG_FRENCH; break;
                default:  
                    rc = SXM_E_INVAL; 
                    lang = SXM_MOVIES_LANG_ENGLISH; 
                    break;
            }
            if (rc == SXM_E_OK)
            {
                rc = sxm_movies_user_get_movie(mvid, lang, out);
            }
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}


/*****************************************************************************//**
 * This function returns the current version number of the T-File.
 *
 * \note The version will only change once an RFD-based file update has been
 * completely and successfully applied.
 *
 * \param[out] pVer        a pointer to the returned DB version
 *
 * \retval SXM_E_OK        DB version is retrieved and populated into pVer
 * \retval SXM_E_FAULT     NULL parameter
 * \retval SXM_E_STATE     service in wrong state
 *
 ********************************************************************************/
int sxm_movies_get_version( uint *pVer )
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
        // return database version
        *pVer = service->db_version;
        DEBUG_API("version=%d", *pVer);
    }

    LEAVE_API("%s", sxm_sdk_format_result(ret));
    UNLOCK(apimutex);
    return ret;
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
 * \retval SXM_E_STATE     service in wrong state
 *
 ********************************************************************************/
SXESDK_API int sxm_movies_get_mbr(ptr handle, SXMMBR *pMbr) {

    int rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("handle: %p, pMbr: %p", handle, pMbr);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (!handle || !pMbr) {
        ERROR_API("NULL parameter");
        rc = SXM_E_FAULT;
    }
    else if (handle != &service->grid.ext || 
        service->grid.ext.state == SXM_GRID_EXT_STATE_IDLE) {
        ERROR_API("Invalid extraction");
        rc = SXM_E_INVAL;
    }
    else {
        *pMbr = service->grid.ext.mbr;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}


/*****************************************************************************//**
 * The debug interface allows the application to change the logging level on 
 * the movie module once it has been initialized.
 *
 * \param[in] debugLevel     Level of debugging desired.
 *
 * \retval SXM_E_OK          if service is running
 * \retval SXM_E_STATE       if service is not running
 *
 ********************************************************************************/
int sxm_movies_set_debug( int debugLevel )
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
        DEBUG_API("debugLevel=%d", debugLevel);
        rc = SXM_E_OK;
    }

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * This function is used to get the debug level for the service.
 *
 * \param[out] pDebugLevel   returned debug level
 *
 * \retval SXM_E_OK          on success
 * \retval SXM_E_STATE       if service is not running
 * \retval SXM_E_FAULT       if pDebugLevel is NULL
 *
 ********************************************************************************/
int sxm_movies_get_debug( int *pDebugLevel )
{
    int rc;

    LOCK(apimutex);
    ENTER_API("pDebugLevel: %p", pDebugLevel);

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
        *pDebugLevel = (int)service->ds.debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function is used to set or clear the Preferred Points of Interests (PPOIs)
 *
 * This function also sets a notification callback \p pNotify. The callback is
 * called when the dynamic data has changed for 1 or more PPOIs. The 1st argument 
 * to the callback is a regurgitation of the \p pUsercx, the second argument to the
 * callback is a bitwise-or of all the \ref SXMMoviePPOISpec::ppoi_user_flag values
 * of all the PPOIs that changed.
 *
 * \note In order to clean up current PPOI list this function can be called with
 *       \p specCnt == 0: values of \p specs, \p pNotify and \p pUsercx will be ignored.
 *
 * \param[in]  specCnt number of elements in the \p specs.
 * \param[in]  specs array of points of interests, see \ref SXMMovieTheater::thid field.
 * \param[in]  notification notification callback.
 * \param[in]  usercx user data passed to each callback call
 *
 * \retval SXM_E_OK     on success
 * \retval SXM_E_STATE  if service is not running
 * \retval SXM_E_FAULT  if \p ids is \p NULL while \p specCnt is greater than 0 
 * \retval SXM_E_INVAL  if \p specCnt is more than \ref SXM_MOVIES_PPOI_MAX
 * \retval SXM_E_BUSY   POI or request extraction in progress.
 *
 ********************************************************************************/
int sxm_movies_set_ppoi_list( const uint specCnt, const SXMMoviePPOISpec *specs,
                              void (*notification)(ptr, byte), ptr usercx )
{
    int rc;
    LOCK(apimutex);
    ENTER_API("specCnt: %u, specs: %p, notification: %p, usercx: %p",
              specCnt, specs, notification, usercx);

    if (SXM_SERVICE_OK != status.service)
    {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if ((service->grid.ext.state == SXM_GRID_EXT_STATE_EXTRACTING) ||
             (service->PoiExtract.mask_src_origin != SXM_POI_EXT_INACTIVE))
    {
        ERROR_API("Extraction is in progress");
        rc = SXM_E_BUSY;
    }
    else if ((specCnt > 0) && !specs)
    {
        ERROR_API("NULL specs");
        rc = SXM_E_FAULT;
    }
    else if (specCnt > SXM_MOVIES_PPOI_MAX)
    {
        ERROR_API("Invalid specCnt: %u > %u", specCnt, SXM_MOVIES_PPOI_MAX);
        rc = SXM_E_INVAL;
    }
    else
    {
        rc = sxm_movies_user_ppoi_modify(specs, specCnt, notification, usercx);
        if (rc == SXM_E_OK)
        {
            if (specCnt == 0)
            {
                service->PFavorites.notification = NULL;
                service->PFavorites.usercx = NULL;
                service->PFavorites.active = FALSE;
            }
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function begins an POI Theater extraction.
 *
 * \note Calls to sxm_movies_request, sxm_movies_modify and sxm_movies_set_ppoi_list
 *       will return SXM_E_BUSY until sxm_movies_poi_end is called.
 *
 * \param[in] mbr        POI extraction MBR.
 * \param[in] filterMask condition for extracted entry. The filter mask is defined
 *                       by SXM_LOCATION_IS_IN_PPOIS, SXM_LOCATION_IS_IN_COLLECTION, 
 *                       SXM_LOCATION_IS_IN_EXTRACTION and SXM_LOCATION_ALL. 
 *                       8 LSB are reserved for own application flags which will be used
 *                       for PPOI filtrations.
 *
 * \retval SXM_E_OK      POI extraction has been started.
 * \retval SXM_E_BUSY    POI extraction in progress.
 * \retval SXM_E_INVAL   invalid MBR provided
 * \retval SXM_E_NOENT   there is no station inside the MBR
 * \retval SXM_E_STATE   service is not started
 *
 ********************************************************************************/
int sxm_movies_poi_begin( const SXMMBR *mbr, ushort filterMask ) 
{
    int rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("mbr: %p, filterMask: %x", mbr, filterMask);

    if (status.service != SXM_SERVICE_OK)
    {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (service->PoiExtract.mask_src_origin != SXM_POI_EXT_INACTIVE)
    {
        ERROR_API("Extraction is in progress");
        rc = SXM_E_BUSY;
    }
    else if (mbr && !sxm_mbr_valid(mbr)) 
    {
        ERROR_API("Invalid MBR");
        rc = SXM_E_INVAL;
    }
    else
    {
        const ushort service_mask = MOVIES_SERVICE_MASK & filterMask;
        rc = sxm_movies_user_poi_begin(mbr, service_mask);
        if (rc == SXM_E_OK)
        {
            service->PoiExtract.service_filter = service_mask;
            service->PoiExtract.ppoi_filter = MOVIES_PPOI_MASK & filterMask;
            service->PoiExtract.state_index_extract = 1;
            service->PoiExtract.thid_index_extract = 1;
            service->PoiExtract.grid_buff_poi.region = -1;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function terminates the POI extraction and allows calls to 
 * sxm_movies_request, sxm_movies_modify and sxm_movies_set_ppoi_list to proceed 
 * without returning SXM_E_BUSY.
 *
 * \retval SXM_E_OK Extraction ended successfully.
 * \retval SXM_E_STATE Service is not started or POI extraction not in progress
 *
 ********************************************************************************/
int sxm_movies_poi_end( void )
{
    int rc;

    LOCK(apimutex);
    ENTER_API("");

    if ((status.service != SXM_SERVICE_OK) ||
        (service->PoiExtract.mask_src_origin == SXM_POI_EXT_INACTIVE))
    {
        ERROR_API("Not started or extraction is not active");
        rc = SXM_E_STATE;
    }
    else
    {
        if (service->PoiExtract.grid_buff_poi.dbentry)
        {
            sxe_free(service->PoiExtract.grid_buff_poi.dbentry);
        }
        memset(&service->PoiExtract, 0, sizeof(service->PoiExtract));
        service->PoiExtract.mask_src = SXM_POI_EXT_INACTIVE;
        service->PoiExtract.mask_src_origin = SXM_POI_EXT_INACTIVE;
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function extracts the next individual location from the POI
 * extracted MBR in accordance with POI filter
 *
 * \param[out] pLocation a pointer to an SXM Theater Location that will be
 *                       filled up with movie data, see \ref SXMMovieTheater
 *
 * \retval SXM_E_OK      data has been extracted.
 * \retval SXM_E_STATE   Service in wrong state or POI extraction has not been activated
 * \retval SXM_E_FAULT   NULL parameter. 
 * \retval SXM_E_NOENT   There are no more entries. All entries have been extracted.
 * \retval SXM_E_BAD_DB  Cannot access database.
 *
 ********************************************************************************/
int sxm_movies_poi_extract_theater( SXMMovieTheater *pLocation )
{
    int rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("pLocation: %p", pLocation);

    if (status.service != SXM_SERVICE_OK)
    {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (pLocation == NULL)
    {
        ERROR_API("NULL pLocation");
        rc = SXM_E_FAULT;
    }
    else if (service->PoiExtract.mask_src_origin == SXM_POI_EXT_INACTIVE)
    {
        ERROR_API("Extraction inactive");
        rc = SXM_E_STATE;
    }
    else
    {
        rc = sxm_movies_user_poi_extract(pLocation);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * The routine flushes any cached movies service data required to be persisted over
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
static int movies_save_data(SXMIOStat *pStat, void *pArg)
{
    int rc;
    UNUSED_VAR(pArg);
    LOCK(apimutex);
    ENTER_LLI("pStat: %p, pArg: %p", pStat, pArg);

    // check service state 
    if (status.service != SXM_SERVICE_OK)
    {
        ERROR_LLI("service unavailable");
        rc = SXM_E_STATE;
    }
    else
    {
        LOCK(service->service_mutex);
        rc = sxm_movies_commit(pStat);
        UNLOCK(service->service_mutex);
    }

    LEAVE_LLI("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}
