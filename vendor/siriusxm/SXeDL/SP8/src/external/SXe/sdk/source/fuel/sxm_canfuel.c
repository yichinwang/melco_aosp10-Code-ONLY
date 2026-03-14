/************************************************************************
 *                                                                      *
 *            SXM_CANFUEL.C                                             *
 *            =============                                             *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *                     Implementation of the SXM SDK for CanFuel Prices *
 *                                                                      *
 ************************************************************************/
/*********************************************************************//**
 * 
 * \file sxm_canfuel.c
 * \author Leslie French & Phillip Arnao
 * \date 8/20/2013
 *
 * Implementation of the SXM SDK Canadian Fuel Service
 *
 ***********************************************************************/

#include <sxm_build.h>

#if SXM_USE_CANFUEL

#define DEBUG_TAG "canfuel"

#include <sxm_canfuel.h>
#include "sxm_gfuel_internal.h"

/** Status indicates if the service is running, and if
 * the service is Subscribed.
 */
static SXMStatus status = { SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN };

/** A pointer to the service structure for Canadian Fuel Service.
 */
static FuelService *service = NULL;

/** A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/** Forward declaration
*/
static int canfuel_save_data(SXMIOStat *pStat, void *pArg);

/** Fuel DSI */
#define CANFUEL_DSI (601)

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API uint canfuel_packets = 0;
SXESDK_API uint canfuel_bytes = 0;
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
/********************************************************************//**
 *
 * The sxm_canfuel_start function synchronously starts the Canadian Fuel prices data 
 * service. The function will verify the service has not been previously started
 * If the service has not been previously started then initialization will continue
 * will loading the Canadian Fuel service database, start the Canadian Fuel protocol decoder
 * and low level functions. When successful, the Canadian Fuel price data collection will start.
 * The Callback supplied by the application will be notified with the subscription
 * status for the service. 
 *
 * The module-level callback is described in the "Error Detection and Reporting" 
 * section of the SX-9845-0340 Introduction Design Guide is invoked with two 
 * parameters – type and param – where type is one of several SDK Callback (event) 
 * types defined in sxm_sdk.h, and param is a context (type) sensitive parameter, 
 * such as an SXE error code.
 *
 * \param[in]   pCallback    function that will receive Canadian Fuel service module status 
 *                           and Canadian Fuel service subscription level indications
 *
 * \param[in]   debugLevel   the debug level for the fuel module, see "Debugging" 
 *                           section in SX-9845-0339 Core Design Guide.
 *
 * \retval  SXM_E_OK      service has been started successfully
 * \retval  SXM_E_STATE   service already started
 * \retval  SXM_E_FAULT   NULL pointer argument
 * \retval  SXM_E_NOMEM   memory allocation failure
 * \retval  SXM_E_THREAD  thread creation failure
 * \retval  SXM_E_PIPE    no radio device or cycle file
 * \retval  SXM_E_NO_DB   fuel database missing
 * \retval  SXM_E_BAD_DB  fuel database corrupt
 * \retval  SXM_E_NO_STATES No States DB
 * \retval  SXM_E_BAD_STATES The States DB file exists but it's cannot be used
 *
 ************************************************************************/
int sxm_canfuel_start(void (*pCallback)(int, int), int debugLevel) {

    int rc;
    SXMDataService ds;
    SXMFuelServiceAux aux;

    LOCK(apimutex);

    ENTER_START_API(debugLevel,
                    "pCallback: %p, debugLevel: %d",
                    pCallback, debugLevel);

    /* initialize the fuel service object */
    memset(&ds, 0, sizeof(ds));
    ds.debug_level = (uint)debugLevel;
    ds.status = &status;
    ds.substate_mutex = &apimutex;
    ds.maxau = SXM_GRID_AU_SIZE;
    ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
    ds.carsize = 3;
    ds.iom.pFunc = &canfuel_save_data;
    ds.iom.tQuota = sizeof(FuelSave);
    ds.dsis[0].dsi = CANFUEL_DSI;
    BITSALL(ds.dsis[0].filter);
    strncpy(ds.service, CANFUEL_SERVICE_NAME, sizeof(ds.service) - 1);

#ifdef SXM_DEBUG_PKT_METRICS
    aux.bytes = &canfuel_bytes;
    aux.packets = &canfuel_packets;
#endif

    aux.cfile_schema = FUEL_CFILE_SCHEMA_VERSION;
    aux.tfile_schema = FUEL_TFILE_SCHEMA_VERSION;

    /* create the service structure */
    rc = sxm_gfuel_start(&service, pCallback, &ds, &aux);
    if (rc != SXM_E_OK) {
        ERROR_API("Failed to start service (%s)", sxm_sdk_format_result(rc));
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
SXESDK_API int sxm_canfuel_cfile_clean(void) {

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
        rc = sxm_file_remove('T', CANFUEL_SERVICE_NAME, FUEL_CFILE_NAME);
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

/*********************************************************************//**
 *
 * The status routine copies the Canadian fuel service status and the current 
 * subscription level to the caller supplied SXMStatus structure. If the 
 * return value is SXM_E_OK, the module status and subscription state may 
 * be interrogated in the caller’s local copy of the SXMStatus structure.
 *
 * \param[in]   pStatus   pointer to status structure
 *
 * \retval  SXM_E_OK     status query successful
 * \retval  SXM_E_FAULT  null argument
 *
 ************************************************************************/
int sxm_canfuel_status(SXMStatus *pStatus) {
    int rc;

    if (pStatus != NULL) {
        LOCK(apimutex);
        *pStatus = status;
        UNLOCK(apimutex);
        rc = SXM_E_OK;
    }
    else {
        ERROR_API("pStatus = NULL");
        rc = SXM_E_FAULT;
    }

    return rc;
}

/*********************************************************************//**
 *
 * The sxm_canfuel_stop routine synchronously terminates the Canadian fuel prices 
 * service. As part of the termination process, the function will clean 
 * up memory, terminate any extraction currently in progress, shut down 
 * the LLI and RFD threads, stop the protocol engine, close the Canadian fuel 
 * database and finally destroying the service object. 
 *
 * An unrecoverable SXe service event has occurred when calling the 
 * sxm_canfuel_stop function when either the return status code of 
 * SXM_E_STATE, SXM_E_FAULT or SXM_E_BUSY is returned with that 
 * status.service being SXM_SERVICE_OK. In this event, the application 
 * developer shall reset the SXe system so that the service(s) and the 
 * supporting framework can be reinitialized to a pristine condition. 
 *
 * \retval  SXM_E_OK     service stopped successfully
 * \retval  SXM_E_BUSY   Attempt to stop the service from its own callback
 * \retval  SXM_E_STATE  service not started
 * \retval  SXM_E_FAULT  NULL parameter, e.g. service structure is NULL.
 * \retval  SXM_E_PIPE   The service is now stopped, but there was a failure
 *                       in writing to the service's cycle file.
 *
 ************************************************************************/
int sxm_canfuel_stop(void) {
    int rc;
    uint debugLevel;

    LOCK(apimutex);

    ENTER_API("");

    debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    rc = sxm_gfuel_stop(&service, &apimutex);

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/************************************************************************
 *                                                                      *
 *            Collection Layer                                          *
 *            ================                                          *
 *                                                                      *
 *    request                                                           *
 *    modify                                                            *
 *    remove                                                            *
 *                                                                      *
 ************************************************************************/
/*********************************************************************//**
 *
 * The sxm_canfuel_request function sets up the Canadian Fuel request
 *
 * \note The Canadian Fuel service supports only a single request at a time. 
 * The Fuel service supports only a single request at a time.  The 
 * SDK implementation limits the data collected from the request to at 
 * most four 2 degree x 2 degree regions around the vehicle, no matter 
 * how large an area is specified in the request.Fuel collection requests 
 * operate over a Map Bounding Rectangle (MBR), which may encompass up to 
 * four regions. The extraction requests return a list of Fuel stations
 * sorted by distance from application supplied point.  
 * 
 * The Fuel Service limits the number of stations in their 
 * list to no more than 2,048 stations.  This limit provides bounds on 
 * the memory and CPU used by the service.  If the request MBR contains 
 * more than 2,048 stations, the area is progressively reduced until it 
 * contains 2,048 or fewer stations using the provided location point as 
 * the center of the reduced MBR. As the application moves the extraction 
 * (location) point, it should check to see that the new point lies within 
 * the collection area (MBR), and update the area (modify the request) 
 * as the point approaches, or crosses, the boundary of the area using 
 * sxm_fuel_point_closest and sxm_fuel_point_furthest functions. 
 *
 * The FUEL service discards any fuel price data received from the 
 * collection thread if there is no request outstanding or data is outside 
 * the scope of the collection area.  Once a request is submitted, the 
 * regions of interest are determined from the location point specified 
 * for the MBR (or center point if no location was provided), and the 
 * collection is started for those particular target regions. The 
 * user is notified after the request is made, when any new data 
 * arrives within the area specified by the MBR.  The collection 
 * area covers the region encapsulating the MBR, extending the 
 * collection area to 4 regions proximate to the location point.

 *
 * \param[in] pMbr        a pointer to the SXMMBR structure in application 
 *                        memory defining the area over which fuel data 
 *                        is to be collected
 * \param[in] pLocation   NULL, OR a pointer to the SXMPoint structure in 
 *                        application memory defining the sorting point for 
 *                        fuel data collection. OR NULL. If NULL is used then
 *                        the center point of the supplied SXMMBR is used.
 * \param[in] pNotify     function pointer of notification routine
 * \param[in] pUsercx     user context value supplied on the callback, 
 *                        e.g. text string indicating "fuel"
 * \param[out] pHandle    pointer to returned request handle pointer
 *
 * \retval  SXM_E_OK      collection request accepted
 * \retval  SXM_E_BUSY    collection request already active
 * \retval  SXM_E_FAULT   NULL pointer argument
 * \retval  SXM_E_INVAL   invalid MBR or location
 * \retval  SXM_E_STATE   service not started
 *
 ************************************************************************/
int sxm_canfuel_request(const SXMMBR *pMbr, const SXMPoint *pLocation,
                        void (*pNotify)(ptr, ptr), ptr pUsercx, ptr *pHandle) {

    int rc;

    LOCK(apimutex);
    ENTER_API("pMbr: %p, pLocation: %p, "
              "pNotify: %p, pUsercx: %p, pHandle: %p",
              pMbr, pLocation, pNotify, pUsercx, pHandle);

    rc = sxm_grid_request(SXM_2GRID(service),
                          pMbr, pLocation, pNotify, pUsercx,
                          (SXMGridExtraction **)pHandle);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 *
 * The sxm_canfuel_modify routine will update the collection SXMMBR 
 * (MBR- Map Bounding Rectangle) and optionally the sort point.
 *
 * \note  If a new collection point value is not supplied, then the 
 * old value is retained (it does not reset to the center of the new 
 * MBR).  If a new MBR is not supplied, the old MBR is used.  
 * This is to support the most usual case of modifying a request, 
 * when a vehicle has moved sufficiently far from its previous 
 * position that a new collection is warranted, but the vehicle position 
 * is still close to the point of the last extraction.
 *
 * \param[out] pHandle    pointer to returned request handle pointer
 * \param[in] pMbr        a pointer to the SXMMBR structure in application 
 *                        memory defining the area over which fuel data 
 *                        is to be collected. If pMbr is not specified, 
 *                        the original MBR is used.
 * \param[in] pLocation   NULL, OR a pointer to the SXMPoint structure in 
 *                        application memory defining the sorting point for 
 *                        fuel data collection. If NULL is used then
 *                        the center point of the supplied SXMMBR is used.
 *
 * \retval  SXM_E_OK       modify request successful
 * \retval  SXM_E_BUSY     collection request already active
 * \retval  SXM_E_INVAL    invalid parameter
 * \retval  SXM_E_FAULT    NULL pointer argument
 * \retval  SXM_E_STATE    service not started
 *
 *  sxm_canfuel_modify truth table
 *   |pHandle|   pMbr   | pLocation   |                      Description                               |
 *   |:-----:|:--------:|:-----------:|:--------------------------------------------------------------:|
 *   | NULL  |     X    |     X       | SXM_E_FAULT is returned, a valid \c pHandle must be provided.  |
 *   | Valid |   NULL   |    NULL     | SXM_E_FAULT is returned, one of \c pMbr and \c pLocation must be provided|
 *   | Valid | New pMbr |    NULL     | Will use the "new" \c pMbr with the previous pLocation.        |
 *   | Valid |   NULL   |New pLocation| Will use the previous pMbr with the "new" \c pLocation.        |
 *
 ************************************************************************/
int sxm_canfuel_modify(ptr pHandle,
                       const SXMMBR *pMbr,
                       const SXMPoint *pLocation) {
    int rc;

    LOCK(apimutex);
    ENTER_API("pHandle: %p, pMbr: %p, pLocation: %p",
              pHandle, pMbr, pLocation);

    rc = sxm_grid_modify(SXM_2GRID(service),
                         (SXMGridExtraction *)pHandle,
                         pMbr, pLocation);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 *
 * The sxm_canfuel_remove routine will remove a collection MBR, and all the 
 * data associated with it. Once the request has been removed, the handle 
 * should not be used on any subsequent calls.
 *
 * \param[in] pHandle     request handle
 *
 * \retval  SXM_E_OK      collection request removed
 * \retval  SXM_E_BUSY    extraction in progress
 * \retval  SXM_E_FAULT   NULL pointer argument
 * \retval  SXM_E_INVAL   invalid parameter
 * \retval  SXM_E_STATE   service not started
 *
 ************************************************************************/
int sxm_canfuel_remove(ptr pHandle) {
    int rc;

    LOCK(apimutex);
    ENTER_API("pHandle: %p", pHandle);

    rc = sxm_gfuel_remove(service, (SXMGridExtraction*)pHandle);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/************************************************************************
 *                                                                      *
 *            Extraction Layer                                          *
 *            ================                                          *
 *                                                                      *
 *    begin                                                             *
 *    extract                                                           *
 *    end                                                               *
 *                                                                      *
 ************************************************************************/
/*********************************************************************//**
 * The sxm_canfuel_begin routine starts an extraction. The sxm_canfuel_begin will 
 * lock the application's copy of the fuel data for extraction and will 
 * not update the application's copy until the sxm_fuel_end is called. 
 * The sxm_fuel_begin function may also optionally change the sorting 
 * location point. If a location reference point is specified, it must 
 * lie within the current MBR being collected.  If the service is already 
 * active with a previous request then additional calls to begin will 
 * return a 'busy' error.

 *\note The notification routine specified with the collection request 
 * only informs the application that new fuel data is available; it does 
 * not process the data in any way.  The extraction request returns a list 
 * of Fuel Stations sorted by distance from a Point, one at a time one 
 * fuel station record per extraction request.  This allows the application 
 * to extract as many stations as desired and then end the extraction.  The 
 * extraction Point value may be specified on the extraction request.  If no 
 * point is specified, extractions will proceed from the location point of 
 * the current MBR in use. The application will the APIs in the order of 
 * sxm_canfuel_begin, sxm_canfuel_extract_station and sxm_canfuel_end to complete the 
 * fuel data information. 
 *
 * \param[in] pHandle     request handle
 * \param[in] pLocation   NULL, OR a pointer to the SXMPoint structure in 
 *                        application memory defining the sorting point for 
 *                        fuel data collection.
 *
 * \retval  SXM_E_OK      extraction begun
 * \retval  SXM_E_BUSY    extraction already active
 * \retval  SXM_E_FAULT   NULL argument
 * \retval  SXM_E_INVAL   invalid parameter
 * \retval  SXM_E_STATE   service not started
 *
 ************************************************************************/
int sxm_canfuel_begin(ptr pHandle, const SXMPoint *pLocation) {
    int rc;

    LOCK(apimutex);
    ENTER_API("pHandle: %p, pLocation: %p",
              pHandle, pLocation);

    rc = sxm_grid_begin(SXM_2GRID(service), (SXMGridExtraction*)pHandle, pLocation);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 *
 * The sxm_canfuel_extract_station function will retrieve the individual
 * Fuel stations in distance-sorted order from the current location point.
 * Only one station is returned per call.
 *
 * \param[in]  pHandle   request handle
 * \param[in]  pStation  a pointer to the SXMFuelStation structure in the
 *                       application's memory where the fuel station data
 *                       is placed.
 *
 * \retval  SXM_E_OK      fuel station service object extracted
 * \retval  SXM_E_NOENT   end of list
 * \retval  SXM_E_FAULT   NULL pointer argument
 * \retval  SXM_E_INVAL   invalid parameter
 * \retval  SXM_E_STATE   service or extraction not active
 * \retval  SXM_E_PIPE    Failed to access location data within DB
 *
 ************************************************************************/
int sxm_canfuel_extract_station(ptr pHandle, SXMFuelStation *pStation) {
    int rc;

    LOCK(apimutex);
    ENTER_API("pHandle: %p, pStation: %p", pHandle, pStation);

    rc = sxm_grid_extract(SXM_2GRID(service),
                          (SXMGridExtraction *)pHandle,
                          pStation, sizeof(*pStation));

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 *
 * The sxm_fuel_end extraction routine terminates the extraction, and 
 * unlocks the data for update.
 *
 * \param[in]  pHandle request handle
 *
 * \retval  SXM_E_OK       extraction ended
 * \retval  SXM_E_FAULT    NULL argument
 * \retval  SXM_E_INVAL    invalid parameter
 * \retval  SXM_E_STATE    service or extraction not started
 *
 ************************************************************************/
int sxm_canfuel_end(ptr pHandle) {
    int rc;

    LOCK(apimutex);
    ENTER_API("pHandle: %p", pHandle);

    rc = sxm_grid_end(SXM_2GRID(service), (SXMGridExtraction *)pHandle);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/************************************************************************
 *                                                                      *
 *            Support Routines                                          *
 *            ================                                          *
 *                                                                      *
 ************************************************************************/
/********************************************************************//**
 *
 * The sxm_canfuel_get_version gets the current version of Canadian Fuel database.
 *
 * \note The version will only change once an RFD-based file update has been
 * completely and successfully applied. The fuel service will notify the 
 * application through the service notification callback of the updated 
 * service database. The application will decide when to restart the service 
 * and cause the loading of the new database content.  
 *
 * \param[out] pVer        a pointer uint variable in the application's memory 
 *                         to be populated with the DB version.
 *          
 * \retval  SXM_E_OK        DB version is retrieved and populated into pVer
 * \retval  SXM_E_FAULT     NULL parameter
 * \retval  SXM_E_STATE     Service in wrong state
 *
 ************************************************************************/
int sxm_canfuel_get_version(uint *pVer) {
    int rc;

    LOCK(apimutex);
    ENTER_API("pVer: %p", pVer);

    rc = sxm_grid_database_get_version(SXM_2GRID(service), pVer);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * The sxm_canfuel_point_closest and sxm_canfuel_point_furthest routines allow 
 * the application to adjust the collection MBR as described in section 
 * "When to Modify?" of SX-9845-0340 Introduction Design Guide. The distance 
 * from the sort point to the closest edge of the MBR. The units reported 
 * (miles or kilometers) is set by the global SDK "units" option.
 *
 * \param[in]   pSort   a pointer to the SXMPoint structure referencing the 
 *                      point from which to measure the distance.
 * \param[out]  pDist   a pointer to a float value that will contain the distance 
 *                      from the sort point (pSort) to the closest edge of
 *                      the MBR (SXMMBR).
 *
 * \retval  SXM_E_OK      Distance calculated successfully.
 * \retval  SXM_E_FAULT   NULL parameter.
 * \retval  SXM_E_INVAL   sort point lies outside MBR
 *
 ********************************************************************************/
int sxm_canfuel_point_closest(const SXMPoint *pSort, SXMFLOAT *pDist) {
    int rc;

    LOCK(apimutex);
    ENTER_API("pSort: %p, pDist: %p", pSort, pDist);

    rc = sxm_grid_point_closest(SXM_2GRID(service), pSort, pDist);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc; 
}

/*********************************************************************//**
 *
 * The sxm_canfuel_point_closest and sxm_canfuel_point_furthest routines allow 
 * the application to adjust the collection MBR as described in section 
 * "When to Modify?" of SX-9845-0340 Introduction Design Guide. The distance 
 * from the sort point to the closest edge of the MBR. The units reported 
 * (miles or kilometers) is set by the global SDK "units" option.
 *
 * \param[in]   pSort   a pointer to the SXMPoint structure referencing the 
 *                      point from which to measure the distance.
 * \param[out]  pDist   a pointer to a float value that will contain the distance 
 *                      from the sort point (pSort) to the closest edge of
 *                      the MBR (SXMMBR).
 *
 * \retval  SXM_E_OK      Distance calculated successfully.
 * \retval  SXM_E_FAULT   NULL parameter
 * \retval  SXM_E_INVAL   sort point lies outside MBR
 *
 *
 ********************************************************************************/
int sxm_canfuel_point_furthest(const SXMPoint *pSort, SXMFLOAT *pDist) {
    int rc;

    LOCK(apimutex);
    ENTER_API("pSort: %p, pDist: %p", pSort, pDist);

    rc = sxm_grid_point_furthest(SXM_2GRID(service), pSort, pDist);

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
 *
 ********************************************************************************/
int sxm_canfuel_get_mbr(ptr handle, SXMMBR *pMbr) {
    int rc;

    LOCK(apimutex);
    ENTER_API("handle: %p, pMbr: %p", handle, pMbr);

    rc = sxm_grid_get_mbr(SXM_2GRID(service), (SXMGridExtraction*)handle, pMbr);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 *
 * The sxm_canfuel_string_type routine returns the name of a Fuel Type 
 * (e.g. 'Diesel').  The string is returned in the appropriate language 
 * as set in the \ref SXMSdkConfig::lang option, see the function sxm_sdk_set_config.
 *
 * Parameters  :
 * \param[out] pBuffer  pointer to caller's buffer to be populated with 
 *                      the text fuel type string. The text fuel type size is defined
 *                      as 24 Baudot Symbols including the END symbol. The size
 *                      of the character string should be set to 25.
 * \param[in] type      fuel type, valid range is 0 to 16. 
 *
 * \retval  Pointer    pointer to type string or NULL on error
 *
 ************************************************************************/
const char *sxm_canfuel_string_type(char *pBuffer, int type) {
    const char *ret;

    LOCK(apimutex);
    ENTER_API("pBuffer: %p, type: %d", pBuffer, type);

    ret = sxm_gfuel_string_type(service, pBuffer, type);

    LEAVE_API("%s", (ret) ? ret : "NULL");
    UNLOCK(apimutex);
    return ret;
}

/************************************************************************
 *                                                                      *
 *            Engineering Layer                                         *
 *            =================                                         *
 *                                                                      *
 ************************************************************************/
/*********************************************************************//**
 *
 * The function sxm_canfuel_set_debug allows the application to change the 
 * logging level on the fuel module once it has been initialized.
 *
 *
 * \param[in]           debugLevel  Level of debugging desired.
 *
 * \retval SXM_E_OK     set debug successful
 * \retval SXM_E_STATE  if service is not running
 *
 ************************************************************************/
int sxm_canfuel_set_debug(int debugLevel) {
    int rc;
    LOCK(apimutex);

    rc = sxm_grid_set_debug(SXM_2GRID(service), debugLevel);

    CALLR_API("debugLevel: %d: %s",
              debugLevel, sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 *
 * The sxm_canfuel_get_debug function is used to get the debug level for the service.
 *
 * \param[out]          pDebugLevel = returned debug level
 *
 * \retval SXM_E_OK     on success
 * \retval SXM_E_STATE  if service is not running
 * \retval SXM_E_FAULT  if pDebugLevel is NULL
 *
 ************************************************************************/
int sxm_canfuel_get_debug(int *pDebugLevel) {
    int rc;

    LOCK(apimutex);
    ENTER_API("pDebugLevel: %p", pDebugLevel);

    rc = sxm_grid_get_debug(SXM_2GRID(service), pDebugLevel);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * The routine flushes any cached canfuel service data required to be persisted over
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
static int canfuel_save_data(SXMIOStat *pStat, void *pArg) {
    int rc;
    LOCK(apimutex);
    ENTER_LLI("pStat: %p, pArg: %p", pStat, pArg);
    rc = sxm_gfuel_save_data(pStat, SXM_2GRID((FuelService*)pArg));
    LEAVE_LLI("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function begins an POI CanFuel extraction.
 *
 * \note Calls to sxm_canfuel_request, sxm_canfuel_modify and sxm_canfuel_set_ppoi_list
 *       will return SXM_E_BUSY until sxm_canfuel_poi_end is called.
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
 * \retval SXM_E_NOENT   there is no station inside the MBR or for the mask.
 * \retval SXM_E_STATE   service is not started
 *
 ********************************************************************************/
int sxm_canfuel_poi_begin(const SXMMBR *mbr, ushort filterMask) {
    int rc;

    LOCK(apimutex);
    ENTER_API("mbr: %p, filterMask: %x", mbr, filterMask);

    rc = sxm_grid_poi_begin(SXM_2GRID(service), mbr, filterMask);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function terminates the POI extraction and allows calls to sxm_canfuel_request,
 * sxm_canfuel_modify and sxm_canfuel_set_ppoi_list to proceed without returning
 * SXM_E_BUSY.
 *
 * \retval SXM_E_OK Extraction ended successfully.
 * \retval SXM_E_STATE Service is not started or POI extraction not in progress
 *
 ********************************************************************************/
int sxm_canfuel_poi_end(void) {
    int rc;

    LOCK(apimutex);
    ENTER_API("");

    rc = sxm_grid_poi_end(SXM_2GRID(service));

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
 * callback is a bitwise-or of all the \ref PPOISpec::ppoi_user_flag values of all the PPOIs 
 * that changed.
 *
 * \note In order to clean up current PPOI list this function can be called with
 *       \p specCnt == 0: values of \p specs, \p pNotify and \p pUsercx will be ignored.
 *
 * \param[in]  specCnt number of elements in the \p specs.
 * \param[in]  specs array of points of interests, see \ref SXMFuelStation::id field.
 * \param[in]  notification notification callback.
 * \param[in]  usercx user data passed to each callback call
 *
 * \retval SXM_E_OK     on success
 * \retval SXM_E_STATE  if service is not running
 * \retval SXM_E_FAULT  if \p ids is \p NULL while \p specCnt is greater than 0 
 * \retval SXM_E_INVAL  if \p specCnt is more than \ref SXM_PPOI_MAX
 * \retval SXM_E_BUSY   POI or request extraction in progress.
 *
 ********************************************************************************/
int sxm_canfuel_set_ppoi_list(const uint specCnt, const PPOISpec *specs,
                              void (*notification)(ptr, byte), ptr usercx)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("specCnt: %u, specs: %p, notification: %p, usercx: %p",
              specCnt, specs, notification, usercx);

    rc = sxm_gfuel_set_ppoi_list(service,
                                 specCnt, specs, notification, usercx);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function extracts the next individual canfuel station from the POI
 * extracted MBR in accordance with POI filter
 *
 * \param[out] pLocation a pointer to an SXM CanFuel Station that will be
 *                       filled up with canfuel data, see \ref SXMFuelStation
 *
 * \retval SXM_E_OK      data has been extracted.
 * \retval SXM_E_STATE   Service in wrong state or POI extraction has not been activated
 * \retval SXM_E_FAULT   NULL parameter. 
 * \retval SXM_E_NOENT   There are no more entries. All entries have been extracted.
 * \retval SXM_E_INVAL   POI extraction is inactive
 *
 ********************************************************************************/
int sxm_canfuel_poi_extract_station(SXMFuelStation *pStation) {
    int rc;

    LOCK(apimutex);
    ENTER_API("pStation: %p", pStation);

    rc = sxm_gfuel_poi_extract_station(service, pStation);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 * Retrieves the canfuel types which are known by the service.
 *
 * \param[in,out] pDescs  preallocated array of the structure to keep result in case
 *                     of success, can be \p NULL if caller wishes to learn how many
 *                     items the array shall be to accommodate all types.
 * \param[in] size     size of the \p pDescs in elements, ignored if \p pDescs is \p NULL;
 * \param[out] count   obligatory argument to provide caller how many items
 *                     the service contains to populate, this number can be bigger
 *                     then \p size. If \p pDescs is not enough to accommodate all
 *                     types the \p count still will have number of known
 *                     items, but the \p pDescs will be utilized by not more than
 *                     \p size elements.
 *
 * \retval  SXM_E_OK Success
 * \retval  SXE_E_FAULT NULL parameter(s)
 * \retval  SXM_E_STATE Service in wrong state
 *
 ************************************************************************/
int sxm_canfuel_get_types_list(SXMFuelTypes *pDescs, size_t size, size_t *count) {
    int rc;

    LOCK(apimutex);
    ENTER_API("pDescs: %p, size: %u, count: %p", pDescs, size, count);

    rc = sxm_gfuel_get_types_list(service, pDescs, size, count);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 * Retrieves the canfuel brands which are known by the service.
 *
 * \param[in,out] pDescs  preallocated array of the structure to keep result in case
 *                     of success, can be \p NULL if caller wishes to learn how many
 *                     items the array shall be to accommodate all brands.
 * \param[in] size     size of the \p pDescs in elements, ignored if \p pDescs is \p NULL;
 * \param[out] count   obligatory argument to provide caller how many items
 *                     the service contains to populate, this number can be bigger
 *                     then \p size. If \p pDescs is not enough to accommodate all
 *                     brands the \p count still will have number of known
 *                     items, but the \p pDescs will be utilized by not more than
 *                     \p size elements.
 *
 * \retval  SXM_E_OK Success
 * \retval  SXE_E_FAULT NULL parameter(s)
 * \retval  SXM_E_STATE Service in wrong state
 * \retval  SXM_E_NOMEM Memory allocation failure
 ************************************************************************/
int sxm_canfuel_get_brands_list(SXMFuelBrands *pDescs,
                                size_t size, size_t *count)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("pDescs: %p, size: %u, count: %p", pDescs, size, count);

    rc = sxm_gfuel_get_brands_list(service, pDescs, size, count);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}
#endif /* SXM_USE_CANFUEL */
