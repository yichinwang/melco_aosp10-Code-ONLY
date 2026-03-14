/************************************************************************
 *                                                                      *
 *            SXM_GFUEL.C                                               *
 *            ===========                                               *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *               Implementation of the SXM SDK for Fuel/CanFuel Prices  *
 *                                                                      *
 ************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_gfuel.c
 * \author Leslie French, Phillip Arnao
 * \date 8/20/2013
 *
 * Implementation of the SXM SDK for Fuel/CanFuel Price
 *
 ******************************************************************************/

#include "sxm_gfuel_internal.h"

/***************************************************************************//**
 * This function destroys the service object
 *
 ******************************************************************************/
static void gfuel_service_destroy(FuelService *service) {
    sxm_mutex_destroy(&service->grid.service_mutex);
    sxm_mutex_destroy(&service->rw);
    sxm_grid_heap_free(&service->grid);
    sxe_free(service);
}

/********************************************************************//**
 * Start the fuel like data service in accordance with provided arguments
 * \param[out]  ppService    service instance in case of success
 * \param[in]   pCallback    service level callback
 * \param[in]   ds           initialized data service structure
 * \param[in]   aux          aux fuel creation data
 * \param[in]   callbacks    RFD callbacks
 *
 * \retval  SXM_E_OK      service has been started successfully
 * \retval  SXM_E_STATE   service already started
 * \retval  SXM_E_FAULT   NULL pointer argument
 * \retval  SXM_E_NOMEM   memory allocation failure
 * \retval  SXM_E_THREAD  thread creation failure
 * \retval  SXM_E_PIPE    no radio device or cycle file
 * \retval  SXM_E_NO_DB   fuel database missing
 * \retval  SXM_E_RESOURCE system error
 * \retval  SXM_E_BAD_DB  fuel database corrupt
 *
 ************************************************************************/
int sxm_gfuel_start(FuelService **ppService, void(*pCallback)(int, int),
                    SXMDataService *ds, SXMFuelServiceAux *aux) {

    int rc = SXM_E_OK;
    FuelService *service = NULL;

    switch (0) { default: {

        SXMStatus sxm_status;

        if (NULL == ppService) {
            ERROR_API("NULL ppService");
            rc = SXM_E_FAULT;
            break;
        }

        /* service must currently be 'stopped', otherwise return "state" error */
        if (ds->status->service != SXM_SERVICE_STOPPED) {
            ERROR_API("Already started");
            rc = SXM_E_STATE;
            break;
        }

        /* the SDK must be OK, otherwise return "state" error */
        sxm_sdk_status(&sxm_status);
        if (sxm_status.service != SXM_SERVICE_OK) {
            ERROR_API("SDK not started");
            rc = SXM_E_STATE;
            break;
        }

        /* the SXi Link must be OK, otherwise return "state" error */
        sxm_sxi_status(&sxm_status);
        if (sxm_status.service != SXM_SERVICE_OK) {
            ERROR_API("SXI (Link) not started");
            rc = SXM_E_STATE;
            break;
        }

        /* must have a non-NULL callback */
        if (NULL == pCallback) {
            ERROR_API("NULL callback");
            rc = SXM_E_FAULT;
            break;
        }

        /* create the service structure */
        service = (FuelService *)sxe_calloc(1, sizeof(FuelService));
        if (NULL == service) {
            rc = SXM_E_NOMEM;
            ERROR_API("No memory to create service structure of size %u bytes",
                sizeof(FuelService));
            break;
        }

        rc = sxm_mutex_init(&service->grid.service_mutex, SXM_MUTEX_TYPE_RECURSIVE);
        if (SXM_EPAL_OK != rc) {
            ERROR_API("sxm_mutex_init failed (%d)", rc);
            rc = SXM_E_RESOURCE;
            break;
        }

        sxm_mutex_init(&service->rw, SXM_MUTEX_TYPE_REGULAR);

        rc = sxm_grid_heap_alloc(&service->grid, ARRAY_SIZE(service->stations.ids));
        if (rc != SXM_E_OK) {
            ERROR_API("Failed to allocate heap");
            break;
        }

        /* initialize the fuel service object */
        service->grid.ds = *ds;
        service->aux = *aux;
        service->grid.callback = pCallback;
        service->grid.sections_update = (byte)~FUEL_UPDATE_ALL;

        /* In order to be nice with several callback pass
           populate itself */
        service->grid.ds.dsuser = service;

        /* start the fuel database
           if the return values is < 0 this is an error code,
           otherwise, it is the current version of the file. */
        rc = sxm_grid_database_start(&service->grid, service->aux.tfile_schema);
        if (rc != SXM_E_OK) {
            ERROR_API("Failed to start database");
            break;
        }

        /* initialize update engine and register for states DB */
        rc = sxm_gfuel_update_init(service);
        if (rc != SXM_E_OK) {
            ERROR_API("Failed to initialize the Updater");
            break;
        }
        /* start the protocol engine */
        rc = sxm_gfuel_protocol_start(service);
        if (rc != SXM_E_OK) {
            ERROR_API("Failed to access cycle file");
            break;
        }
        service->rfd_options.callbacks.init = &sxm_gfuel_update_start;
        service->rfd_options.callbacks.process = &sxm_gfuel_update_process;
        service->rfd_options.callbacks.apply = &sxm_gfuel_update_apply;
        service->rfd_options.nslots = SXM_FUEL_RFD_MAX_COLLECTION;
        service->grid.ds.pArg = service;
        service->grid.ds.rfd_done = &sxm_gfuel_rfd_done;
        service->grid.ds.queue_callback = &sxm_gfuel_msg_hander;

        /* start the low level interface */
        rc = sxm_grid_lli_start(&service->grid, &service->rfd_options);
        if (rc != SXM_E_OK) {
            ERROR_API("Failed to start LLI");
            break;
        }

        *ppService = service;
        rc = SXM_E_OK;
    }}

    if ((rc != SXM_E_OK) && (NULL != service)) {
        /* service is stopped */
        ds->status->service = SXM_SERVICE_STOPPED;
        ds->status->substate = SXM_SUBS_UNKNOWN;
        sxm_gfuel_protocol_stop(service);
        sxm_gfuel_update_uninit(service);
        sxm_gfuel_database_stop(service);
        gfuel_service_destroy(service);
        service = NULL;
    }

    return rc;
}

/*********************************************************************//**
 *
 * The sxm_gfuel_stop routine synchronously terminates the fuel prices
 * service. As part of the termination process, the function will clean
 * up memory, terminate any extraction currently in progress, shut down
 * the LLI and RFD threads, stop the protocol engine, close the fuel
 * database and finally destroying the service object.
 *
 * An unrecoverable SXe service event has occurred when calling the
 * sxm_fuel_stop function when either the return status code of
 * SXM_E_STATE, SXM_E_FAULT or SXM_E_BUSY is returned with that
 * status.service being SXM_SERVICE_OK. In this event, the application
 * developer shall reset the SXe system so that the service(s) and the
 * supporting framework can be reinitialized to a pristine condition.
 *
 * \param[in] ppService service instance
 * \param[in] apimutex corresponding API mutex
 *
 * \retval  SXM_E_OK     service stopped successfully
 * \retval  SXM_E_BUSY   Attempt to stop the service from its own callback
 * \retval  SXM_E_STATE  service not started
 * \retval  SXM_E_FAULT  NULL parameter, e.g. service structure is NULL.
 * \retval  SXM_E_PIPE   The service is now stopped, but there was a failure
 *                       in writing to the service's cycle file.
 *
 ************************************************************************/
int sxm_gfuel_stop(FuelService **ppService, SXMMutex_t *apimutex)
{
    int rc;
    FuelService *service = (ppService) ? *ppService : NULL;

    if (NULL == ppService) {
        ERROR_API("NULL ppService");
        rc = SXM_E_FAULT;
    }
    else if ((NULL == (*ppService)) ||
             (service->grid.ds.status->service != SXM_SERVICE_OK)) {
        rc = SXM_E_STATE;
        ERROR_API("Attempting to stop inactive service");
    }
    else {
        SXMStatus *status = service->grid.ds.status;
        status->service = SXM_SERVICE_STOPPING;

        UNLOCK(*apimutex);
        rc = sxm_grid_lli_stop(&service->grid);
        LOCK(*apimutex);
        if (rc != SXM_E_OK) {
            status->service = SXM_SERVICE_OK;
            ERROR_API("lli could not be stopped");
        }
        else {
            rc = sxm_gfuel_protocol_stop(service);
            sxm_gfuel_update_uninit(service);
            sxm_gfuel_database_stop(service);
            sxm_grid_delete_request(&service->grid);
            gfuel_service_destroy(service);
            service = NULL;
            *ppService = NULL;

            /* service is stopped */
            status->service = SXM_SERVICE_STOPPED;
            status->substate = SXM_SUBS_UNKNOWN;
        }
    }
    return rc;
}

/************************************************************************
 *                                                                      *
 *            Support Routines                                          *
 *            ================                                          *
 *                                                                      *
 ************************************************************************/
/*********************************************************************//**
 *
 * The sxm_gfuel_string_type routine returns the name of a Fuel Type
 * (e.g. 'Diesel').  The string is returned in the appropriate language
 * as set in the \ref SXMSdkConfig::lang option, see the function sxm_sdk_set_config.
 *
 * \param[in]  service service instance
 * \param[out] pBuffer  pointer to caller's buffer to be populated with
 *                      the text fuel type string. The text fuel type size is defined
 *                      as 24 Baudot Symbols including the END symbol. The size
 *                      of the character string should be set to 25.
 * \param[in] type      fuel type, valid range is 0 to 16.
 *
 * \return  pointer to type string or NULL on error
 *
 ************************************************************************/
const char *sxm_gfuel_string_type(FuelService *service,
                                  char *pBuffer, int type) {
    const char *ret = NULL;

    if ((NULL == service) ||
        (service->grid.ds.status->service != SXM_SERVICE_OK)) {
        ERROR_API("Service not started");
    }
    else if ((type < 0) || (type >= SXM_FUEL_MAX_TYPE)) {
        ERROR_API("Unsupported fuel type: %d", type);
    }
    else if (NULL == pBuffer) {
        ERROR_API("Null pBuffer");
    }
    else {
        SXMSdkConfig config;
        if (sxm_sdk_get_config(&config) == SXM_E_OK) {
            if (config.lang == SXM_SDK_LANG_SPANISH) {
                ret = sxm_gfuel_user_string_type(service, pBuffer, 1, type);
            }
            else if (config.lang == SXM_SDK_LANG_FRENCH) {
                ret = sxm_gfuel_user_string_type(service, pBuffer, 2, type);
            }
            else {
                ret = sxm_gfuel_user_string_type(service, pBuffer, 0, type);
            }
        }
    }
    return ret;
}

/*********************************************************************//**
 *
 * Retrieves the fuel types which are known by the service.
 * Fuel types are returned in the appropriate language
 * as set in the \ref SXMSdkConfig::lang option, see the function sxm_sdk_set_config.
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
 * \retval  SXM_E_OK    Success
 * \retval  SXE_E_FAULT NULL pointer parameter
 * \retval  SXE_E_INVAL Invalid parameter
 * \retval  SXM_E_STATE Service in wrong state
 *
 ************************************************************************/
int sxm_gfuel_get_types_list(FuelService *service,
                             SXMFuelTypes *pDescs,
                             size_t size, size_t *count) {
    int rc = SXM_E_OK;

    if ((NULL == service) ||
        (service->grid.ds.status->service != SXM_SERVICE_OK)) {
        rc = SXM_E_STATE;
        ERROR_API("Service is not started");
    }
    else if ((NULL == count) || ((NULL == pDescs) && (0 < size))) {
        rc = SXM_E_FAULT;
        ERROR_API("NULL argument (count: %p, pDescs: %p)", count, pDescs);
    }
    else if ((NULL != pDescs) && (0 == size)) {
        rc = SXM_E_INVAL;
        ERROR_API("Zero return array size");
    }
    else {
        SXMSdkConfig config;
        if (sxm_sdk_get_config(&config) == SXM_E_OK) {
            FuelTypeEnum lang;
            switch (config.lang) {
                case SXM_SDK_LANG_SPANISH: {
                    lang = FUEL_TYPE_LANG_SPANISH;
                }
                break;
                case SXM_SDK_LANG_FRENCH: {
                    lang = FUEL_TYPE_LANG_FRENCH;
                }
                break;
                case SXM_SDK_LANG_ENGLISH:
                default: {
                    lang = FUEL_TYPE_LANG_ENGLISH;
                }
                break;
            }
            rc = sxm_gfuel_user_get_types_list(service, pDescs, size, count, lang);
        }
    }

    return rc;
}

/*********************************************************************//**
 *
 * Retrieves the all brands which are known by the service.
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
 * \retval  SXE_E_FAULT NULL pointer parameter
 * \retval  SXE_E_INVAL Invalid parameter
 * \retval  SXM_E_STATE Service in wrong state
 * \retval  SXM_E_NOMEM Memory allocation failure
 ************************************************************************/
int sxm_gfuel_get_brands_list(FuelService *service,
                              SXMFuelBrands *pDescs,
                              size_t size, size_t *count) {
    int rc = SXM_E_OK;

    if ((NULL == service) ||
        (service->grid.ds.status->service != SXM_SERVICE_OK)) {
        rc = SXM_E_STATE;
        ERROR_API("Service is not started");
    }
    else if ((NULL == count) || ((NULL == pDescs) && (0 < size))) {
        rc = SXM_E_FAULT;
        ERROR_API("NULL argument (count: %p, pDescs: %p)", count, pDescs);
    }
    else if ((NULL != pDescs) && (0 == size)) {
        rc = SXM_E_INVAL;
        ERROR_API("Zero return array size");
    }
    else {
        rc = sxm_gfuel_user_get_brands_list(service, pDescs, size, count);
    }

    return rc;
}

/*****************************************************************************//**
 *
 * This function extracts the next individual fuel station from the POI
 * extracted MBR in accordance with POI filter
 *
 * \param[in]  service   service instance
 * \param[out] pLocation a pointer to an SXM Fuel Station that will be
 *                       filled up with fuel data, see \ref SXMFuelStation
 *
 * \retval SXM_E_OK      data has been extracted.
 * \retval SXM_E_STATE   Service in wrong state or POI extraction has not been activated
 * \retval SXM_E_FAULT   NULL parameter.
 * \retval SXM_E_NOENT   There are no more entries. All entries have been extracted.
 * \retval SXM_E_INVAL   POI extraction is inactive
 *
 ********************************************************************************/
int sxm_gfuel_poi_extract_station(FuelService *service, SXMFuelStation *pStation) {
    int rc;

    rc = sxm_grid_poi_extract_station(SXM_2GRID(service), pStation);
    /* Trick to fulfill the requirement */
    if ((rc == SXM_E_OK) && (pStation->brand[0] == '\0')) {
        strncpy(&pStation->brand[0],
                FUEL_BRAND_TYPE_UNKNOWN,
                sizeof(pStation->brand) - 1);
        pStation->brand[sizeof(pStation->brand) - 1] = '\0';
    }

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
* \p specCnt == 0: values of \p specs, \p pNotify and \p pUsercx will be ignored.
*
* \param[in]  service   service instance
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
int sxm_gfuel_set_ppoi_list(FuelService *service, const uint specCnt, const PPOISpec *specs,
    void(*notification)(ptr, byte), ptr usercx)
{
    int rc;
    if (service) {	
        LOCK(service->grid.service_mutex);
        rc = sxm_grid_set_ppoi_list(SXM_2GRID(service),
            specCnt, specs, notification, usercx);
        if (rc == SXM_E_OK) {
            if (service->fav_data->count == 0) {
                service->price_fav_exp_ts = 0;
            }
        }
        UNLOCK(service->grid.service_mutex);
    } 
    else {
        rc = SXM_E_STATE;
    }
    return rc;
}

/*********************************************************************//**
*
* The sxm_gfuel_remove routine will remove a collection MBR, and all the
* data associated with it. Once the request has been removed, the handle
* should not be used on any subsequent calls.
*
* \param[in] service   service instance
* \param[in] pHandle     request handle
*
* \retval  SXM_E_OK      collection request removed
* \retval  SXM_E_BUSY    extraction in progress
* \retval  SXM_E_FAULT   NULL pointer argument
* \retval  SXM_E_INVAL   invalid parameter
* \retval  SXM_E_STATE   service not started
*
************************************************************************/
int sxm_gfuel_remove(FuelService *service, ptr pHandle) {
    int rc;
    rc = sxm_grid_remove(SXM_2GRID(service), (SXMGridExtraction*)pHandle);
    if (rc == SXM_E_OK) {
        service->price_exp_ts = 0;
    }
    return rc;
}


/***************************************************************************//**
 * The sxm_gfuel_save_data routine flushes any cached service data
 * required to be persisted over power-cycles to the persisted file system 
 * such as non-volatile memory (NVM).
 *
 * \param[in,out] pStat the I/O statistics to update
 * \param[in] pArg the callback argument
 *
 * \retval  SXM_E_OK     Data has been written to file system successfully.
 * \retval  SXM_E_STATE  Service data not available
 * \retval  SXM_E_PIPE   Error writing service data to file system
 *
 ********************************************************************************/
int sxm_gfuel_save_data(SXMIOStat *pStat, void *pArg) {
    return sxm_grid_save_data((SXMGridService *)pArg,
                              FUEL_SECTION_FIRST,
                              FUEL_SECTIONS_COUNT,
                              FUEL_UPDATE_ALL,
                              pStat);
}
