/************************************************************************
 *                                                                      *
 *            SXM_EV.C                                                  *
 *            ========                                                  *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *                          Implementation of the SXM SDK for Ev Prices *
 *                                                                      *
 ************************************************************************/
/*********************************************************************//**
 * \file sxm_ev.c
 * \author Tim Oconnell & Phillip Arnao
 * \date 8/20/2013
 *
 * Implementation of the SXM SDK for Electric Vehicle Charging
 *
 ************************************************************************/

#define DEBUG_TAG "ev"

#include "sxm_ev_internal.h"

/** Status indicates if the service is running, and if
 *  the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A mutex used to ensure serial execution of the Service commands. */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/** A pointer to the service structure for Ev Service. */
static EvService *service = NULL;

/* Forward declarations */
static int ev_save_data(SXMIOStat *pStat, void *pArg);

/***************************************************************************//**
 * This function destroys the service object
 *
 ******************************************************************************/
static void ev_service_destroy(EvService **pService) {
    sxm_mutex_destroy(&(*pService)->grid.service_mutex);
    sxm_grid_heap_free(&(*pService)->grid);
    sxe_free((*pService));
    (*pService) = NULL;
}

/***************************************************************************//**
 * This function creates the service object
 *
 ******************************************************************************/
static int ev_service_create(EvService **ppService) {
    SXMResultCode rc;
    EvService *pService;

    pService = (EvService *)sxe_calloc(1, sizeof(EvService));
    if (pService == NULL) {
        rc = SXM_E_NOMEM;
    }
    else {
        rc = sxm_grid_heap_alloc(&pService->grid, ARRAY_SIZE(pService->stations.ids));
        if (rc != SXM_E_OK) {
            sxe_free(pService);
            pService = NULL;
        }
    }

    *ppService = pService;

    return rc;
}

/*********************************************************************//**
 * The sxm_ev_start function synchronously starts the ev data 
 * service. The function will verify the service has not been previously started
 * If the service has not been previously started then initialization will continue
 * will loading the ev service database, start the ev protocol decoder
 * and low level functions. When successful, the ev availability data collection will start.
 * The Callback supplied by the application will be notified with the subscription
 * status for the service. 
 *
 * \param[in]   pCallback    function that will receive ev service module status 
 *                           and ev service subscription level indications
 *
 * \param[in]   debugLevel   the debug level for the ev module, see "Debugging" 
 *                           section in SX-9845-0339 Core Design Guide.
 *
 * \retval  SXM_E_OK      service has been started successfully
 * \retval  SXM_E_STATE   service already started
 * \retval  SXM_E_FAULT   NULL pointer argument
 * \retval  SXM_E_NOMEM   memory allocation failure
 * \retval  SXM_E_THREAD  thread creation failure
 * \retval  SXM_E_PIPE    no radio device or cycle file
 * \retval  SXM_E_NO_DB   Ev database missing
 * \retval  SXM_E_BAD_DB  Ev database corrupt
 * \retval  SXM_E_NO_STATES No States DB
 * \retval  SXM_E_BAD_STATES The States DB file exists but it's cannot be used
 *
 ************************************************************************/
int sxm_ev_start(void (*pCallback)(int, int), int debugLevel) {
    int rc = SXM_E_OK;
    SXMStatus sdk_status;
    SXMStatus link_status = {SXM_SERVICE_OK, SXM_SUBS_FULL};

    LOCK(apimutex);

    ENTER_START_API(debugLevel,
                    "pCallback: %p, debugLevel: %d",
                    pCallback, debugLevel);

    sxm_sdk_status(&sdk_status);
    sxm_sxi_status(&link_status);

    if (status.service != SXM_SERVICE_STOPPED) {
        ERROR_API("already_started");
        rc =  SXM_E_STATE;
    }
    else if (sdk_status.service != SXM_SERVICE_OK) {
        ERROR_API("SDK not started");
        rc = SXM_E_STATE;
    }
    else if (link_status.service != SXM_SERVICE_OK) {
        ERROR_API("SXI (link) not started");
        rc = SXM_E_STATE;
    }
    else if (!pCallback) {
        rc = SXM_E_FAULT;
    }
    else if ((rc = ev_service_create(&service)) != SXM_E_OK) {
        DEBUG_API("Failed to create service structure");
    }
    else {
        switch (0) { default: {
            service->grid.ds.debug_level = (uint)debugLevel;
            service->grid.ds.status = &status;
            service->grid.ds.substate_mutex = &apimutex;
            service->grid.callback = pCallback;

            rc = sxm_mutex_init(&service->grid.service_mutex, SXM_MUTEX_TYPE_RECURSIVE);
            if (rc != SXM_EPAL_OK) {
                ERROR_API("sxm_mutex_init failed (%d)", rc);
                rc = SXM_E_RESOURCE;
                break;
            }

            //  create the Ev service object
            service->grid.ds.maxau = SXM_GRID_AU_SIZE;
            service->grid.ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
            service->grid.ds.complete = &sxm_ev_complete_au;
            service->grid.ds.rfd_done = &sxm_ev_rfd_done;
            service->grid.ds.queue_callback = &sxm_ev_msg_hander;
            service->grid.ds.carsize = 3;
            service->grid.ds.iom.pFunc = &ev_save_data;
            service->grid.ds.iom.tQuota = sizeof(EvSave);

            // Carousel IDs 0,1,2, and 3 come in on DSI 630
            service->grid.ds.dsis[0].dsi = 630;
            BITSALL(service->grid.ds.dsis[0].filter);

            // Carousel IDs 4,5, and 6 come in on DSI 631
            service->grid.ds.dsis[1].dsi = 631;
            BITSALL(service->grid.ds.dsis[1].filter);
            service->grid.ds.dsuser = service;

            strncpy(service->grid.ds.service, EV_SERVICE_NAME,
                sizeof(service->grid.ds.service) - 1);

            service->grid.sections_update = (byte)~EV_UPDATE_ALL;

            //  start the EV database
            //  if the return values is < 0 this is an error code
            //  otherwise,  it is the current version of the file.
            rc = sxm_ev_database_start(service);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to start database (%s)", sxm_sdk_format_result(rc));
                ev_service_destroy(&service);
            }
            else {
                rc = sxm_ev_update_init(service);
                if (rc != SXM_E_OK) {
                    ERROR_API("Failed to initialize update (%s)", sxm_sdk_format_result(rc));
                    sxm_ev_database_stop(service);
                    ev_service_destroy(&service);
                }
                else {
                    rc = sxm_ev_protocol_start(service);
                    if (rc != SXM_E_OK) {
                         ERROR_API("Failed to access cycle file (%s)", sxm_sdk_format_result(rc));
                         sxm_ev_update_uninit(service);
                         sxm_ev_database_stop(service);
                         ev_service_destroy(&service);
                     }
                     else {
                         service->rfd_options.callbacks.init = &sxm_ev_update_start;
                         service->rfd_options.callbacks.process = &sxm_ev_update_process;
                         service->rfd_options.callbacks.apply = &sxm_ev_update_apply;
                         service->rfd_options.nslots = SXM_EV_RFD_MAX_COLLECTION;
                         rc = sxm_grid_lli_start(&service->grid, &service->rfd_options);
                         if (rc != SXM_E_OK) {
                             ERROR_API("Failed to start LLI (%s)", sxm_sdk_format_result(rc));
                             sxm_ev_protocol_stop(service);
                             sxm_ev_update_uninit(service);
                             sxm_ev_database_stop(service);
                             ev_service_destroy(&service);

                             // service is stopped
                             status.service = SXM_SERVICE_STOPPED;
                             status.substate = SXM_SUBS_UNKNOWN;
                         }
                    }
                }
            }
        }}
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
SXESDK_API int sxm_ev_cfile_clean(void) {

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
        rc = sxm_file_remove('T', EV_SERVICE_NAME, EV_SERVICE_CFILE_NAME);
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
 * The status routine copies the ev service status and the current subscription 
 * level to the caller supplied SXMStatus structure. If the return value is 
 * SXM_E_OK, the module status and subscription state may be interrogated 
 * in the caller's local copy of the SXMStatus structure.
 *
 * In the instance the user has not subscribe to a service then a partial
 * subscribed notification would be received by the service. In the partial 
 * subscribed level the RFD updates would still be received and processed by 
 * the data service. By allowing the service to be enabled even though the user
 * is not subscribed will allow for maintaining the database(s) through the
 * RFD updates received would be applied to the database(s). If the data 
 * service ever becomes subscribed for the service then the corresponding 
 * database(s) would be up-to-date and the service would have the information 
 * to correlate with the price or availability data received in the broadcast.
 * It is therefore recommended that all services that can receive RFD updates 
 * shall be enabled by using the corresponding data service "start" command. 
 *
 * \param[out] pStatus   pointer to status structure
 *
 * \retval SXM_E_OK      status query successful
 * \retval SXM_E_FAULT   null argument
 *
 ************************************************************************/
int sxm_ev_status(SXMStatus *pStatus) {
    SXMResultCode rc;

    if (pStatus) {
        LOCK(apimutex);
        *pStatus = status;
        UNLOCK(apimutex);
        rc = SXM_E_OK;
    }
    else {
        rc = SXM_E_FAULT;
    }
    return rc;
}

/*********************************************************************//**
 *
 * The sxm_ev_stop routine synchronously terminates the ev  
 * service. As part of the termination process, the function will clean 
 * up memory, terminate any extraction currently in progress, shut down 
 * the LLI and RFD threads, stop the protocol engine, close the ev 
 * database and finally destroying the service object. 
 *
 * An unrecoverable SXe service event has occurred when calling the 
 * sxm_ev_stop function when either the return status code of 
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
 *                        in writing to the service's cycle file.
 *
 ************************************************************************/
int sxm_ev_stop(void) {
    int rc;
    uint debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);

    ENTER_API("");

    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else {

        status.service = SXM_SERVICE_STOPPING;
        UNLOCK(apimutex);
        rc = sxm_grid_lli_stop(&service->grid);
        LOCK(apimutex);

        if (rc != SXM_E_OK) {
            status.service = SXM_SERVICE_OK;
            DEBUG_API("LLI could not be stopped");
        }
        else {
            rc = sxm_ev_protocol_stop(service);
            sxm_ev_update_uninit(service);
            sxm_ev_database_stop(service);
            sxm_grid_delete_request(&service->grid);
            ev_service_destroy(&service);

            // service is stopped
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;
        }
    }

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
 * The function sets up the Ev request
 *
 * \note   The ev service supports only a single request at a time. 
 * The ev service supports only a single request at a time.  The 
 * SDK implementation limits the data collected from the request to at 
 * most four 2 degree x 2 degree regions around the vehicle, no matter 
 * how large an area is specified in the request. EV collection requests 
 * operate over a Map Bounding Rectangle (MBR), which may encompass up to 
 * four regions. The extraction requests return a list of ev locations
 * sorted by distance from application supplied point.  
 * 
 * The ev Service limits the number of locations in their 
 * list to no more than 2,048 locations.  This limit provides bounds on 
 * the memory and CPU used by the service.  If the request MBR contains 
 * more than 2,048 locations, the area is progressively reduced until it 
 * contains 2,048 or fewer locations using the provided location point as 
 * the center of the reduced MBR. As the application moves the extraction 
 * (location) point, it should check to see that the new point lies within 
 * the collection area (MBR), and update the area (modify the request) 
 * as the point approaches, or crosses, the boundary of the area using 
 * sxm_ev_point_closest and sxm_ev_point_furthest functions. 
 *
 * The ev service discards any ev availability data received from the 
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
 * \param[in] pMbr        a pointer to the \ref SXMMBR structure in application 
 *                        memory defining the area over which ev data 
 *                        is to be collected
 * \param[in] pLocation   NULL, OR a pointer to the \ref SXMPoint structure in 
 *                        application memory defining the sorting point for 
 *                        ev data collection. If NULL is used then
 *                        the center point of the supplied SXMMBR is used.
 * \param[in] pNotify     function pointer of notification routine
 * \param[in] pUsercx     user context value supplied on the callback, 
 *                        e.g. text string indicating "ev"
 * \param[out] pHandle    pointer to returned request handle pointer
 *
 * \retval SXM_E_OK     %Request has been created.
 * \retval SXM_E_BUSY   Collection request is already active.
 * \retval SXM_E_FAULT  NULL parameter
 * \retval SXM_E_INVAL  Invalid parameter.
 * \retval SXM_E_STATE  service not started
 *
 ************************************************************************/
int sxm_ev_request(const SXMMBR *pMbr, const SXMPoint *pLocation,
                   void (*pNotify)(ptr, ptr), ptr pUsercx, ptr *pHandle) {
    int rc;
    LOCK(apimutex);
    ENTER_API("pMbr: %p, pLocation: %p, pNotify: %p, pUsercx: %p, pHandle: %p",
        pMbr, pLocation, pNotify, pUsercx, pHandle);
    rc = sxm_grid_request(SXM_2GRID(service), pMbr, pLocation,
                          pNotify, pUsercx, (SXMGridExtraction**)pHandle);
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 * The routine will update the collection \ref SXMMBR 
 * (MBR- Map Bounding Rectangle) and optionally the \ref SXMPoint sort point.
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
 * \param[in] pMbr        a pointer to the \ref SXMMBR structure in application 
 *                        memory defining the area over which ev data 
 *                        is to be collected. If pMbr is not specified, 
 *                        the original MBR is used.
 * \param[in] pLocation   NULL, OR a pointer to the SXMPoint structure in 
 *                        applicaton memory defining the sorting point for 
 *                        ev data collection. If NULL is used then
 *                        the center point of the supplied SXMMBR is used.
 *
 * \retval  SXM_E_OK       modify request successful
 * \retval  SXM_E_BUSY     collection request already active
 * \retval  SXM_E_INVAL    invalid parameter
 * \retval  SXM_E_FAULT    NULL pointer argument
 * \retval  SXM_E_STATE    service not started
 *
 *   sxm_ev_modify truth table
 *   |pHandle|   pMbr   | pLocation   |                      Description                               |
 *   |:-----:|:--------:|:-----------:|:--------------------------------------------------------------:|
 *   | NULL  |     X    |     X       | SXM_E_FAULT is returned, a valid "pHandle" must be provided.   |
 *   | Valid |   NULL   |    NULL     | SXM_E_FAULT is returned, must have one valid pMbr or pLocation |
 *   | Valid | New pMbr |    NULL     | Will use the "new" pMbr with the previous pLocation.           |
 *   | Valid |   NULL   |New pLocation| Will use the previous pMbr with the "new" pLocation.           |
 *
 ************************************************************************/
int sxm_ev_modify(ptr pHandle, const SXMMBR *pMbr, const SXMPoint *pLocation) {
    int rc;
    LOCK(apimutex);
    ENTER_API("pHandle: %p, pMbr: %p, pLocation: %p", pHandle, pMbr, pLocation);
    rc = sxm_grid_modify(SXM_2GRID(service), (SXMGridExtraction *)pHandle,
                         pMbr, pLocation);
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 *
 * The sxm_ev_remove routine will remove a collection MBR, and all the 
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
int sxm_ev_remove(ptr pHandle) {
    int rc;
    LOCK(apimutex);
    ENTER_API("pHandle: %p", pHandle);
    rc = sxm_grid_remove(SXM_2GRID(service), (SXMGridExtraction*)pHandle);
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
 * The routine starts an extraction. The sxm_ev_begin will 
 * lock the application's copy of the ev data for extraction and will 
 * not update the application's copy until the sxm_ev_end is called. 
 * The sxm_ev_begin function may also optionally change the sorting 
 * location point. If a location reference point is specified, it must 
 * lie within the current MBR being collected.  If the service is already 
 * active with a previous request then additional calls to begin will 
 * return a 'busy' error.
 * 
 *\note The notification routine specified with the collection request 
 * only informs the application that new ev data is available; it does 
 * not process the data in any way.  The extraction request returns a list 
 * of ev locations sorted by distance from a Point (\ref SXMPoint), one at a time one 
 * ev location record per extraction request.  This allows the application 
 * to extract as many locations as desired and then end the extraction.  The 
 * extraction Point value may be specified on the extraction request.  If no 
 * point is specified, extractions will proceed from the location point of 
 * the current MBR in use. The application shall use the APIs in the order of 
 * \ref sxm_ev_begin, \ref sxm_ev_extract_location and \ref sxm_ev_end to complete the 
 * ev data information. 
 *
 * \param[in] pHandle     request handle
 * \param[in] pLocation   NULL, OR a pointer to the SXMPoint structure in 
 *                        application memory defining the sorting point for 
 *                        ev data collection.
 *
 * \retval  SXM_E_OK      extraction begun
 * \retval  SXM_E_BUSY    extraction already active
 * \retval  SXM_E_FAULT   NULL argument
 * \retval  SXM_E_INVAL   invalid parameter
 * \retval  SXM_E_STATE   service not started
 *
 ************************************************************************/
int sxm_ev_begin(ptr pHandle, const SXMPoint *pLocation)  {
    int rc;
    LOCK(apimutex);
    ENTER_API("pHandle: %p, pLocation: %d", pHandle, pLocation);
    rc = sxm_grid_begin(SXM_2GRID(service), (SXMGridExtraction*)pHandle, pLocation);
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 *
 * The sxm_ev_extract_location function will retrieve the individual 
 * ev locations in distance-sorted order from the current location point
 * in the \ref SXMEVLocation service object. Only one location is returned 
 * per call.
 *
 * \param[in]  pHandle   request handle
 * \param[out]  pLocation a pointer to the \ref SXMEVLocation structure in the 
 *                       application's memory where the Ev location data 
 *                       is placed. 
 *
 * \retval  SXM_E_OK      Ev location service object extracted
 * \retval  SXM_E_NOENT   end of list
 * \retval  SXM_E_FAULT   NULL pointer argument
 * \retval  SXM_E_INVAL   invalid parameter
 * \retval  SXM_E_STATE   service or extraction not active
 * \retval  SXM_E_PIPE    if failed to load station data from the t-file
 ************************************************************************/
int sxm_ev_extract_location(ptr pHandle, SXMEVLocation *pLocation) {
    int rc;
    LOCK(apimutex);
    ENTER_API("pHandle: %p, pLocation: %d", pHandle, pLocation);
    rc = sxm_grid_extract(SXM_2GRID(service),
                          (SXMGridExtraction *)pHandle, pLocation, sizeof(*pLocation));
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 * The extraction routine terminates the extraction, and 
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
int sxm_ev_end(ptr pHandle) {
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
 *            Ancillary Extraction Functions                            *
 *            ==============================                            *
 *                                                                      *
 *    sxm_ev_get_chargerdesc                                            *
 *    sxm_ev_get_chargerdesc_list                                       *
 *    sxm_ev_get_logo                                                   *
 *    sxm_ev_get_version                                                *
 *                                                                      *
 ************************************************************************/

/*********************************************************************//**
 * Retrieves the charger description for a type / version pair
 * The \ref SXMEVLocation structure obtained during extraction will contain an
 * abstract number for logo IDs and for the charger type inside the
 * \ref SXMEVCharger structure.
 * Textual information for a charger type is returned in an
 * \ref SXMEVChargerDesc structure that contains both short and long
 * descriptions for a type. See the EV Charging UIR&R for recommendations
 * as to which description (long/short) is appropriate for a given user
 * interface activity.
 *
 * \param[in] charger_type  the charger type to be retrieved
 * \param[in] version       the CTAUVer version to look up
 * \param[out] pDescription SXMEVChargerDesc struct that will be populated
 *                          with charger description data.
 *
 * \retval  SXE_E_FAULT if our ext or handle is invalid, or if
 *           the request has already been deleted.
 * \retval  SXM_E_STATE Service in wrong state
 * \retval  SXM_E_INVAL Invalid Parameter
 * \retval  SXM_E_OK   Otherwise, No error, Normal Operation
 *
 ************************************************************************/
int sxm_ev_get_chargerdesc(byte charger_type, uint version,
                           SXMEVChargerDesc *pDescription)
{
    int rc;
    LOCK(apimutex);
    ENTER_API("charger_type: %d, version: %d, pDescription %p",
        charger_type, version, pDescription);

    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else if (!pDescription) {
        rc = SXM_E_FAULT;
    }
    // Make sure the charger type is valid before we proceed
    //  charger_type 0..63
    else if (charger_type >= SXM_EV_MAX_TYPE) {
        rc = SXM_E_INVAL;
        DEBUG_API("Invalid parameter (charger type:%d)",
                charger_type);
    }
    else {
        rc = sxm_ev_user_get_chargerdesc(service, charger_type, version, pDescription);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 * Retrieves the charger descriptions which are known by the service.
 * \note This function does no check on duplicates, so, the application
 *       can have some identical items inside the list if the same record
 *       belong to different description collections.
 *
 * \param[in,out] pDescs  preallocated array of the structure to keep result in case
 *                     of success, can be \p NULL if called wishes to learn how many
 *                     items the array shall be to accommodate all descriptions.
 * \param[in] size     size of the \p pDescs in elements, ignored if \p pDescs is \p NULL;
 * \param[out] count   obligatory argument to provide caller how many items
 *                     the service contains to populate, this number can be bigger
 *                     then \p size. If \p pDescs is not enough to accommodate all
 *                     descriptions the \p count still will have number of known
 *                     items, but the \p pDescs will be utilized by not more than
 *                     \p size elements.
 *
 * \retval  SXM_E_OK Success
 * \retval  SXE_E_FAULT NULL pointer parameter
 * \retval  SXE_E_INVAL Invalid parameters
 * \retval  SXM_E_STATE Service in wrong state
 *
 ************************************************************************/
int sxm_ev_get_chargerdesc_list(SXMEVChargerDescFull *pDescs,
                                size_t size, size_t *count) {

    int rc;
    LOCK(apimutex);
    ENTER_API("pDescs: %p, size: %u, count: %p", pDescs, size, count);
    // service must active, otherwise return "state" error
    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else if ((count == NULL) || ((pDescs == NULL) && (size != 0))) {
        rc = SXM_E_FAULT;
    }
    else if ((pDescs != NULL) && (size == 0)) {
        rc = SXM_E_INVAL;
    }
    else {
        rc = sxm_ev_user_get_chargerdesc_list(service, pDescs, size, count);
    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 * The sxm_ev_get_logo routine returns the logo data for a brand
 * (given by a logo ID) and size (e.g.  1 may correspond to the
 * Chargepoint Network, while #SXM_EV_LOGO_MIDRES could be passed
 * for middle resolution). The function is intended for use with
 * the logo field of the \ref SXMEVLocation structure.
 *
 * \param[in]    logo_id the numeric ID of the logo to retrieve
 * \param[in]    logo_type a EV type value (S/M/L) to retrieve
 * \param[out]   pLogo a pointer to the \ref SXMEVLogo struct to be populated
 *               with Logo data.
 *
 * \retval  SXE_E_FAULT NULL parameter argument
 * \retval  SXM_E_STATE Service in wrong state
 * \retval  SXM_E_INVAL Invalid Parameter
 * \retval  SXM_E_NOENT No Entry, End of List
 * \retval  SXM_E_OK    No error, Normal Operation
 *
 ************************************************************************/
int sxm_ev_get_logo(ushort logo_id, byte logo_type, SXMEVLogo *pLogo)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("logo_id: %u, logo_type: %d, pLogo %p",
        logo_id, logo_type, pLogo);
    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else if (!pLogo) {
        rc = SXM_E_FAULT;
    }
    // Per SX-9845-0219 3.3, there are a maximum of 1536 logos, or
    // 512 * 3 variants (small/med/large)
    // logo_id = 0..511; logo_type = 0..2
    else if ((logo_id >= EV_MAX_LOGOS) || (logo_type >= EV_LOGO_COUNT)) {
        rc = SXM_E_INVAL;
        DEBUG_API("Invalid parameter (id: %d, type: %d)",
            logo_id, logo_type);
    }
    else {
        rc =  sxm_ev_user_get_logo(service, logo_id, (EvLogoType)logo_type, pLogo);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 * The current version of the EV database can be retrieved using. The
 * RFD service will update the EV database and cause the version number
 * to change.
 *
 * \param[out] pVer        a pointer to the returned DB version
 *
 * \retval SXM_E_OK        DB version is retrieved and populated into pVer
 * \retval SXM_E_FAULT     NULL parameter
 * \retval SXM_E_STATE     Service in wrong state
 ************************************************************************/
int sxm_ev_get_version(uint *pVer) {
    int rc;
    LOCK(apimutex);
    ENTER_API("pVer: %p", pVer);
    rc = sxm_grid_database_get_version(SXM_2GRID(service), pVer);
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 * This function returns distance from the sort point to the closest edge of the MBR.
 * 
 * The closest routine allow the application to adjust the collection MBR as described
 * in section "When to Modify?" of SX-9845-0340 Introduction Design Guide.
 *
 * \note        The returned value is in the current units (miles or kilometers) 
 *              as set by the global SDK "units" option.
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
int sxm_ev_point_closest(const SXMPoint *pSort, SXMFLOAT *pDist) {
    int rc;

    LOCK(apimutex);
    ENTER_API("pSort: %p, pDist: %p", pSort, pDist);
    rc = sxm_grid_point_closest(SXM_2GRID(service), pSort, pDist);
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc; 
}

/*********************************************************************//**
 * This function returns distance from the sort point to the furthest edge of the MBR.
 *
 * The furthest routines allow the application to adjust the collection MBR as described
 * in section "When to Modify?" of SX-9845-0340 Introduction Design Guide
 *
 * \note The returned value is in the current units (miles or kilometers) 
 *               as set by the global SDK "units" option.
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
 ********************************************************************************/
int sxm_ev_point_furthest(const SXMPoint *pSort, SXMFLOAT *pDist) {
    int rc;
    LOCK(apimutex);
    ENTER_API("pSort: %p, pDist:%p", pSort, pDist);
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
 * \retval SXM_E_STATE    Service is not running
 * \retval SXM_E_FAULT    NULL parameter(s).
 * \retval SXM_E_INVAL    Invalid request handle
 *
 ********************************************************************************/
int sxm_ev_get_mbr(ptr handle, SXMMBR *pMbr) {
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
 * The function allows the application to change the 
 * logging level on the ev module once it has been initialized.
 *
 * \param[in]           debugLevel  Level of debugging desired.
 *
 * \retval SXM_E_OK     set debug successful
 * \retval SXM_E_STATE  if service is not running
 *
 ************************************************************************/
int sxm_ev_set_debug(int debugLevel) {
    int rc;
    LOCK(apimutex);
    ENTER_API("debugLevel: %d", debugLevel);
    rc = sxm_grid_set_debug(SXM_2GRID(service), debugLevel);
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 *
 * This function is used to get the debug level for the service.
 *
 * \param[out]          pDebugLevel returned debug level
 *
 * \retval SXM_E_OK     on success
 * \retval SXM_E_STATE  if service is not running
 * \retval SXM_E_FAULT  if pDebugLevel is NULL
 *
 ************************************************************************/
int sxm_ev_get_debug(int *pDebugLevel) {
    int rc;
    LOCK(apimutex);
    ENTER_API("pDebugLevel: %p", pDebugLevel);
    rc = sxm_grid_get_debug(SXM_2GRID(service), pDebugLevel);
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * The routine flushes any cached ev service data required to be persisted over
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
static int ev_save_data(SXMIOStat *pStat, void *pArg) {
    int rc;
    LOCK(apimutex);
    ENTER_API("pStat: %p, pArg: %p", pStat, pArg);
    rc = sxm_grid_save_data((SXMGridService*)pArg,
                            EV_SECTION_FIRST, EV_SECTIONS_COUNT,
                            EV_UPDATE_ALL, pStat);
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function begins an POI Ev extraction.
 *
 * \note Calls to sxm_ev_request, sxm_ev_modify and sxm_ev_set_ppoi_list
 *       will return SXM_E_BUSY until sxm_ev_poi_end is called.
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
int sxm_ev_poi_begin(const SXMMBR *mbr, ushort filterMask) {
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
 * This function terminates the POI extraction and allows calls to sxm_ev_request,
 * sxm_ev_modify and sxm_ev_set_ppoi_list to proceed without returning
 * SXM_E_BUSY.
 *
 * \retval SXM_E_OK Extraction ended successfully.
 * \retval SXM_E_STATE Service is not started or POI extraction not in progress
 *
 ********************************************************************************/
int sxm_ev_poi_end(void) {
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
 * \param[in]  specs array of points of interests, see \ref SXMParkingLocation::id field.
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
int sxm_ev_set_ppoi_list(const uint specCnt, const PPOISpec *specs,
                              void (*notification)(ptr, byte), ptr usercx)
{
    int rc;
    LOCK(apimutex);
    ENTER_API("specCnt: %u, specs: %p, notification: %p, usercx: %p",
        specCnt, specs, notification, usercx);
    rc = sxm_grid_set_ppoi_list(SXM_2GRID(service),
                                specCnt, specs, notification, usercx);
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function extracts the next individual Ev location from the POI
 * extracted MBR in accordance with POI filter
 *
 * \param[out] pLocation a pointer to an SXM Ev Location that will be
 *                       filled up with Ev data, see \ref SXMEVLocation
 *
 * \retval SXM_E_OK      data has been extracted.
 * \retval SXM_E_STATE   Service in wrong state or POI extraction has not been activated
 * \retval SXM_E_FAULT   NULL parameter. 
 * \retval SXM_E_NOENT   There are no more entries. All entries have been extracted.
 * \retval SXM_E_INVAL   POI extraction is inactive
 *
 ********************************************************************************/
int sxm_ev_poi_extract_location(SXMEVLocation *pLocation)
{
    int rc;
    LOCK(apimutex);
    ENTER_API("pLocation: %p", pLocation);
    rc = sxm_grid_poi_extract_station(SXM_2GRID(service), pLocation);
    // Trick to fulfill the requirement
    if ((rc == SXM_E_OK) && (pLocation->brand[0] == '\0')) {
        strncpy(&pLocation->brand[0], EV_BRAND_TYPE_UNKNOWN,
            sizeof(pLocation->brand) - 1);
        pLocation->brand[sizeof(pLocation->brand) - 1] = '\0';
    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}
