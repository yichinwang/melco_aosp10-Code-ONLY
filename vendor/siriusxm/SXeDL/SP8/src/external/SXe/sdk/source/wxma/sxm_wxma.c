/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_wxma.c
 * \author Leslie French
 * \date 8/20/2013
 *
 * Implementation of the SXM SDK for Marine Graphical Weather
 *
 ******************************************************************************/

#define DEBUG_TAG "wxma"

#include "sxm_wxma_internal.h"

/** Status indicates if the service is running, and if
 * the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for WxMaService. */
static WxMaService *service = NULL;

/** A mutex used to ensure serial execution of the Service commands. */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/** Forward declaration */
static int wxma_save_data(SXMIOStat *pStat, void *pArg);

static const ushort tierdsi[SXM_WXMA_NUM_OF_TIERS] =
{
    WXMA_DSI_MARINE_01,
    WXMA_DSI_MARINE_02,
    WXMA_DSI_MARINE_03,
    WXMA_DSI_AVIATE_01,
    WXMA_DSI_AVIATE_02,
    WXMA_DSI_AVIATE_03
};

/*******************************************************************************
 *
 * Function    :  validate_mbr
 *
 * Description :  Ensure mbr region is reasonable.
 *
 * Parameters  :
 *          1  :  mbr = region to be validated
 *
 * Returns     :  SXM_E_INVAL = Region is invalid
 *             :  SXM_E_OK = Region is reasonable
 *
 * Note        :
 *
 ********************************************************************************/

static int validate_mbr(SXMMBR *mbr)
{
    if  (mbr->ll.lon >= mbr->ur.lon ||
         mbr->ll.lat >= mbr->ur.lat)
    {
        return SXM_E_INVAL;
    }
#if SXM_USE_FIX
    if  (mbr->ll.lon < -sxm_fix_int(WXMA_MIN_LON_FIX) ||
         mbr->ll.lat < WXMA_MIN_LAT_FIX ||
         mbr->ur.lon > WXMA_MAX_LON_FIX ||
         mbr->ur.lat > sxm_fix_int(WXMA_MAX_LAT_FIX))
    {
        return SXM_E_INVAL;
    }
#else
    if  (mbr->ll.lon < WXMA_MIN_LON || mbr->ll.lat < WXMA_MIN_LAT ||
         mbr->ur.lon > WXMA_MAX_LON || mbr->ur.lat > WXMA_MAX_LAT)
    {
        return SXM_E_INVAL;
    }
#endif
    return SXM_E_OK;
}


/***************************************************************************//**
 *
 * The function sxm_wxma_report_up calls the defined callback function for the
 * function sxm_wxma_start. The application will be notified of module-level event
 * indications, such as subscription status of weather service.\n\n
 * The module-level callback is described in the "Error Detection and Reporting"
 * section of the SX-9845-0340 Introduction Design Guide.
 * There is a specific callback type which can be used for this service:
 * \ref SXM_CALLBACK_TIER. This callback reports status of one of tiers listed in
 * \ref SxmWxmaTier enumeration.
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional, not used here.
 *
 ********************************************************************************/
static void sxm_wxma_report_up(int type, int param, ptr dsuser)
{
    UNUSED_VAR(dsuser);

    CALLB_API("(type: %d, param: %d, dsuser: %p)", type, param, dsuser);

    if (type == SXM_CALLBACK_SUBS)
    {
        ushort i;
        /* checking for changes in subscription status */
        for (i = 0; i < SXM_LLI_DATA_SERVICE_DSI_COUNT; i++)
        {
            ushort j;

            if (service->ds.dsis[i].substate != SXM_SUBS_UNKNOWN)
            {
                for (j = 0; j < sizeof(tierdsi) / sizeof(tierdsi[0]); j++)
                {
                    if (service->ds.dsis[i].dsi == tierdsi[j])
                    {
                        /* checking stored status of tier */
                        switch (service->tier_status.status[j])
                        {
                            case SXM_WXMA_TIER_UNKNOWN:
                            {
                                if (service->ds.dsis[i].substate == SXM_SUBS_FULL)
                                {
                                    service->tier_status.status[j] = SXM_WXMA_TIER_ENABLED;
                                    service->callback(SXM_CALLBACK_TIER,
                                        WXMA_TIER_PARAM((SxmWxmaTier)j,
                                            SXM_WXMA_TIER_ENABLED));
                                }
                                else
                                {
                                    service->tier_status.status[j] = SXM_WXMA_TIER_DISABLED;
                                    service->callback(SXM_CALLBACK_TIER,
                                        WXMA_TIER_PARAM((SxmWxmaTier)j,
                                            SXM_WXMA_TIER_DISABLED));
                                }
                            }
                            break;

                            case SXM_WXMA_TIER_ENABLED:
                            {
                                if (service->ds.dsis[i].substate != SXM_SUBS_FULL)
                                {
                                    service->tier_status.status[j] = SXM_WXMA_TIER_DISABLED;
                                    service->callback(SXM_CALLBACK_TIER,
                                        WXMA_TIER_PARAM((SxmWxmaTier)j,
                                            SXM_WXMA_TIER_DISABLED));
                                }
                            }
                            break;

                            case SXM_WXMA_TIER_DISABLED:
                            {
                                if (service->ds.dsis[i].substate == SXM_SUBS_FULL)
                                {
                                    service->tier_status.status[j] = SXM_WXMA_TIER_ENABLED;
                                    service->callback(SXM_CALLBACK_TIER,
                                        WXMA_TIER_PARAM((SxmWxmaTier)j,
                                            SXM_WXMA_TIER_ENABLED));
                                }
                            }
                            break;

                            default:
                                break;
                        }

                        break;
                    }
                }
            }
        }
    }

    service->callback(type, param);

    return;
}

/***************************************************************************//**
 *
 * Start the Marine/Aviation graphical weather data service
 *
 * \param[in] callback   A callback function defined by the OEM developer
 *                       to be called when the service needs to report some
 *                       information after a successful start.
 * \param[in] type       Aviation (SXM_WXMA_AVIATION) or marine (SXM_WXMA_MARINE)
 *                       weather data service
 * \param[in] debugLevel Set the service debug level. This should be set
 *                       to 0 for release code.
 *
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_STATE      Service is already running, or SDK framework has not
 *                          been initialized.
 *                          or Link has not been established.
 * \retval SXM_E_PIPE       Failed due to Low Level Interface Pipe error.
 * \retval SXM_E_FAULT      Invalid callback.
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval SXM_E_THREAD     os thread creation failure
 *
 ******************************************************************************/
int sxm_wxma_start(void (*callback)(int, int), int type, int debugLevel)
{
    int rc = SXM_E_OK;
    SXMStatus sxe_status;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_STOPPED)
    {
        ERROR_API("already started");
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    if  (!callback)
    {
        UNLOCK(apimutex);
        return SXM_E_FAULT;
    }

    // the SDK must be OK, otherwise return "state" error
    sxm_sdk_status(&sxe_status);
    if (sxe_status.service != SXM_SERVICE_OK)
    {
        ERROR_API("SDK not started.");
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    // the SXi Link must be OK, otherwise return "state" error
    sxm_sxi_status(&sxe_status);
    if (sxe_status.service != SXM_SERVICE_OK)
    {
        ERROR_API("SXI (link) not started.");
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    if ((service = (WxMaService*)sxe_calloc(1, sizeof(WxMaService))) == NULL)
    {
        ERROR_API("Insufficient memory.");
        UNLOCK(apimutex);
        return SXM_E_NOMEM;
    }

    service->ds.debug_level = (uint)debugLevel;

    ENTER_API("(callback=%p, type=%d, debugLevel=0x%x)",
        callback, type, debugLevel);

    service->graphwx.debug_level = (uint)debugLevel;

    rc = sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR);
    if (rc != SXM_EPAL_OK)
    {
        sxe_free(service);
        service = NULL;
    }
    else
    {
        service->ds.status = &status;
        service->ds.substate_mutex = &apimutex;
        service->callback = callback;

        //  create the wxma service object
        service->ds.maxau = WXMA_MAX_AU;
        service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        service->ds.report = &sxm_wxma_report_up;
        service->ds.complete = &sxm_wxma_complete_au;
        service->ds.iom.pFunc = &wxma_save_data;

        service->graphwx.config.max_product = WXMA_MAX_PROD_ID;
        service->graphwx.config.link_count = WXMA_CFILE_LINK_COUNT;
        service->graphwx.config.data_buf_size = WXMA_CFILE_DATA_SIZE;
        service->graphwx.config.schema_version = WXMA_SCHEMA_VERSION;

        service->ds.iom.tQuota = (size_t)sxm_graphwx_cfile_size(&service->graphwx);
        service->ds.queue_callback = &sxm_wxma_queue_callback;
        if  (type == SXM_WXMA_MARINE)
        {
            service->ds.dsis[0].dsi = WXMA_DSI_MARINE_01;
            BITSALL(service->ds.dsis[0].filter);
            service->ds.dsis[1].dsi = WXMA_DSI_MARINE_02;
            BITSALL(service->ds.dsis[1].filter);
            service->ds.dsis[2].dsi = WXMA_DSI_MARINE_03;
            BITSALL(service->ds.dsis[2].filter);
        }
        else if (type == SXM_WXMA_AVIATION)
        {
            service->ds.dsis[0].dsi = WXMA_DSI_AVIATE_01;
            BITSALL(service->ds.dsis[0].filter);
            service->ds.dsis[1].dsi = WXMA_DSI_AVIATE_02;
            BITSALL(service->ds.dsis[1].filter);
            service->ds.dsis[2].dsi = WXMA_DSI_AVIATE_03;
            BITSALL(service->ds.dsis[2].filter);
        }
        else     // both, for testing
        {
            service->ds.dsis[0].dsi = WXMA_DSI_AVIATE_01;
            BITSALL(service->ds.dsis[0].filter);
            service->ds.dsis[1].dsi = WXMA_DSI_AVIATE_02;
            BITSALL(service->ds.dsis[1].filter);
            service->ds.dsis[2].dsi = WXMA_DSI_AVIATE_03;
            BITSALL(service->ds.dsis[2].filter);
            service->ds.dsis[3].dsi = WXMA_DSI_MARINE_01;
            BITSALL(service->ds.dsis[3].filter);
            service->ds.dsis[4].dsi = WXMA_DSI_MARINE_02;
            BITSALL(service->ds.dsis[4].filter);
            service->ds.dsis[5].dsi = WXMA_DSI_MARINE_03;
            BITSALL(service->ds.dsis[5].filter);

        }
        strcpy(service->ds.service, WXMA_SERVICE_NAME);

        //validate and open data files
        if  ((rc = sxm_wxma_protocol_start(service)) != SXM_E_OK)
        {
            ERROR_API("Protocol start failed (rc=%d)", rc);
            sxm_mutex_destroy(&service->service_mutex);
            sxe_free(service);
            service = NULL;
        }
        //start decoding service
        else if ((rc = sxm_wxma_lli_start(service)) != SXM_E_OK)
        {
            sxm_wxma_protocol_stop();
            sxm_mutex_destroy(&service->service_mutex);
            sxe_free(service);
            service = NULL;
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
SXESDK_API int sxm_wxma_cfile_clean(void) {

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
        rc = sxm_file_remove('T', WXMA_SERVICE_NAME, GRAPHWX_CFILE_NAME);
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
 * This function passes the current state and subscription status of the service
 * to the OEM developer.
 *
 * First validate the provided pointer. If it is good then populate it with the
 * current status information. Possible values are shown in sxm_common.h
 *
 * \param[out] pStatus SXMStatus pointer - provided by the developer.
 *                     This structure is filled with the service system level
 *                     and substate level states.
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 * \note The status routine copies the module status and the current
 *       subscription level to the caller supplied SXMStatus structure.
 *       If the return value is SXM_E_OK, the module status and subscription
 *       state may be interrogated in the caller's local copy of the SXMStatus
 *       structure.
 ******************************************************************************/
int sxm_wxma_status(SXMStatus *pStatus)
{
    int rc = SXM_E_FAULT;

    if (pStatus)
    {
        LOCK(apimutex);
        *pStatus = status;
        UNLOCK(apimutex);
        rc = SXM_E_OK;
    }

    return rc;
}

/***************************************************************************//**
 * This function stops the Marine/Aviation graphical  service
 * and release resources.
 *
 * The stop routine terminates the service. An unrecoverable SXe service
 * event has occurred when calling the sxm_wxma_stop function when either
 * the return status code of SXM_E_STATE or SXM_E_FAULT is returned with that
 * status.service being SXM_SERVICE_OK. In this event, the application
 * developer shall reset the SXe system so that the service(s) and the
 * supporting framework can be reinitialized to a pristine condition.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_STATE  Service is not started.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
 *
 * \note Calling sxm_wxma_stop() causes received weather products to be stored
 *       in NVM using the weather service cfile. This allows persistent storage
 *       of weather products over vehicle power cycles. This gives the potential
 *       for reduced latency of data availability. When the graphical weather
 *       data service is subsequently started and a weather product request
 *       is made, valid, previously stored weather products will be sent to the
 *       application immediately.
 *
 ******************************************************************************/
int sxm_wxma_stop(void)
{
    int rc, i;
    uint debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);
    ENTER_API("");

    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        status.service = SXM_SERVICE_STOPPING;
        UNLOCK(apimutex);
        rc = sxm_wxma_lli_stop();
        LOCK(apimutex);
        if (rc == SXM_E_OK)
        {
            sxm_wxma_protocol_stop();

            //free memory associated with requests, in case the application
            //developer did not use the _remove API for active requests
            for  (i = 0; i < WXMA_MAX_REQUESTS; i++)
            {
                if  (service->req[i] != NULL)
                {
                    sxe_free(service->req[i]);
                }
            }

            sxm_mutex_destroy(&service->service_mutex);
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
 * Request one or more weather products
 *
 * \param[in] mbr A pointer to a Map Rectangle SXMMBR over which data are collected.
 * \param[in] bits Pointer to product set bit map SXMWxmaPset.
 * \param[in] callback A pointer to the notification callback routine.
 * \param[in] cx A user context value supplied on the callback.
 * \param[out] res A pointer to a ptr variable used to contain
 *                 the returned handle.
 *
 * \retval SXM_E_OK      Request has been created
 * \retval SXM_E_BUSY    Maximum requests active
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_INVAL   Invalid parameter
 * \retval SXM_E_STATE   Service in wrong state
 * \retval SMX_E_NOMEM   There is no memory to make a request
 *
 * \note The Graphical Weather services support multiple collection requests
 *       at a time. A collection request operates over a Map Bounding Rectangle
 *       (MBR), and a list (bitmap) of Products. Because some Products are
 *       delivered quite slowly, the SXe module collects all Products no matter
 *       whether or not they lie within a current collection area.
 *       This allows the module to respond quickly to new requests, rather
 *       than waiting for that data to arrive.
 *       The bit settings in the bits variable are not checked against the
 *       current list of known products. This allows the application to request
 *       products that are added to the service after the library has been
 *       delivered. It also allows the application to set all the bits in bits
 *       and thereby receive any and all products for which it is currently
 *       authorized.
 *
 ******************************************************************************/
int sxm_wxma_request(SXMMBR *mbr, SXMWxmaPset *bits,
                     void (*callback)(ptr, uint), ptr cx,  ptr *res)
{
    WXMARequest *ret;
    int i, rc = SXM_E_OK;

    LOCK(apimutex);

    ENTER_API("(mbr=%p, bits=%p, callback=%p, cx=%p, res=%p)",
        mbr, bits, callback, cx, res);

    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else if (!mbr || !bits || !callback || !res)
    {
        rc = SXM_E_FAULT;
    }
    else if (validate_mbr(mbr) != SXM_E_OK)
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        LOCK(service->service_mutex);        

        for (i = 0; i < WXMA_MAX_REQUESTS; i++)
        {
            if (service->req[i] == NULL)
            {
                break;
            }
        }

        if (i == WXMA_MAX_REQUESTS)
        {
            rc = SXM_E_BUSY;
        }
        else
        {
            ret = (WXMARequest *)sxe_calloc(1, sizeof(WXMARequest));
            if (!ret)
            {
                rc = SXM_E_NOMEM;
            }
            else
            {
                memcpy(&ret->mbr, mbr, sizeof(SXMMBR));
                memcpy(&ret->pset, bits, sizeof(SXMWxmaPset));
                ret->callback = callback;
                ret->cx = cx;
                ret->initial = 1;
                *res = ret;
                service->req[i] = ret;

                //Send event to force evaluation of request against 
                //previously received weather products
                sxm_lli_send_event(service->lli, NULL, WXMA_SEND_PRODUCT_EVENT, 0);
            }
        }

        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Update the collection MBR and/or product set of a previous product request.
 *
 * \param[in] res Resource handle from original request.
 * \param[in] mbr The new MBR SXMMBR for the collection, or NULL.
 * \param[in] bits The new product set bit SXMWxmaPset for collection, or NULL.
 *
 * \retval SXM_E_OK      Request has been modified
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_INVAL   Invalid parameter(s)
 * \retval SXM_E_STATE   Service in wrong state
 * \retval SXM_E_BUSY    Request is using and and can not be modify
 *
 * \note If either mbr or bits are NULL, the old values are retained.
 *       For bits, the new values completely replace the old collection values,
 *       this is not an ‘OR’ operation to merge new data.
 *
 ******************************************************************************/
int sxm_wxma_modify(ptr res, SXMMBR *mbr, SXMWxmaPset *bits)
{
    WXMARequest *req = (WXMARequest *)res;
    int i, rc = SXM_E_INVAL;

    LOCK(apimutex);

    ENTER_API("(res=%p, mbr=%p, bits=%p)", res, mbr, bits);

    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else if (!res)
    {
        rc = SXM_E_FAULT;
    }
    else if (mbr && validate_mbr(mbr) != SXM_E_OK)
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        LOCK(service->service_mutex);

        for  (i = 0; i < WXMA_MAX_REQUESTS; i++)
        {
            if  (service->req[i] == req)
            {
                if ((service->req[i]->flags & (uint)(WXMA_REQUEST_FLAG_IN_USE)) != 0) {
                    rc = SXM_E_BUSY;
                    break;
                }
                if  (mbr)
                {
                    memcpy(&req->mbr, mbr, sizeof(SXMMBR));
                }
                if  (bits)
                {
                    memcpy(&req->pset, bits, sizeof(SXMWxmaPset));
                }
                req->initial = 1;

                //Send event to force evaluation of request against 
                //previously received weather products
                sxm_lli_send_event(service->lli, NULL, WXMA_SEND_PRODUCT_EVENT, 0);

                rc = SXM_E_OK;
                break;
            }
        }

        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Removes a previous weather product request.
 *
 * The remove routine will remove a collection request.
 * Any data associated with that request are still retained as part of the
 * overall ‘collect everything’ strategy.
 * Once the request has been removed, the handle should not be used
 * on any subsequent calls.
 *
 * \param[in] res The resource handle from original request.
 *
 * \retval SXM_E_OK      Request has been removed
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_INVAL   Invalid handle
 * \retval SXM_E_STATE   Service in wrong state
 * \retval SXM_E_BUSY    Request is using and can not be remove
 *
 ******************************************************************************/
int sxm_wxma_remove(ptr res)
{
    WXMARequest *req = (WXMARequest *)res;
    int i, rc = SXM_E_INVAL;

    LOCK(apimutex);

    ENTER_API("(res=%p)", res);

    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else if (!res)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        LOCK(service->service_mutex);

        for  (i = 0; i < WXMA_MAX_REQUESTS; i++)
        {
            if  (service->req[i] == req)
            {
                if ((service->req[i]->flags & (uint)(WXMA_REQUEST_FLAG_IN_USE)) != 0) {
                    rc = SXM_E_BUSY;
                    break;
                }
                service->req[i] = NULL;
                sxe_free(req);

                rc = SXM_E_OK;
                break;
            }
        }

        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Checks whenever provided Product ID belongs to any of active requests
 *
 * \param[in] pid  Product ID to be checked
 *
 * \retval SXM_E_OK     Product is requested
 * \retval SXM_E_NOENT  Product is not requested
 *
 ******************************************************************************/
static int check_request(uint pid) {

    int i, request_found = 0;
    uint pset_index, pset_mask;
    pset_index = pid >> 5;
    pset_mask = (1U << (pid & 31U));

    for (i = 0; i < WXMA_MAX_REQUESTS; i++)
    {
        if (service->req[i] != NULL)
        {
            if (service->req[i]->pset.pset[pset_index] & pset_mask)
            {
                request_found = 1;
                break;
            }
        }
    }

    if (!request_found)
    {
        return SXM_E_NOENT;
    }
    else {
        return SXM_E_OK;
    }
}

/***************************************************************************//**
 * Requests the compressed tile for a received weather product.
 *
 * \param[in] code Notification code for a product (received in
 *                 data service callback).
 * \param[out] data A pointer to a SXMWxmaProduct Record which is filled in
 *                  by the call
 *
 * \retval SXM_E_OK     Weather product extracted
 * \retval SXM_E_NOENT  Weather product was not requested by
 *                      a call to sxm_wxma_request() or product not found or
 *                      product has not been received yet
 * \retval SXM_E_FAULT  NULL parameter
 * \retval SXM_E_INVAL  Invalid Product ID
 * \retval SXM_E_STATE  Service in wrong state
 *
 * \note Unlike other SDK modules Graphical Weather does not need a begin/end
 *       pair around an extraction since there is no iteration over the
 *       collection request. Individual Product objects are returned directly
 *       from their identification code reported in the notification routine.
 *
 ******************************************************************************/
int sxm_wxma_extract_product(uint code, SXMWxmaProduct *data)
{
    int rc;
    uint pid = (code >> 16);

    LOCK(apimutex);

    ENTER_API("(code=%u, data=%p)", code, data);

    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else if (!data)
    {
        rc = SXM_E_FAULT;
    }
    else if (pid == 0 || pid >= 512)
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        rc = check_request(pid);
        if (rc == SXM_E_OK)
        {
            rc = sxm_wxma_protocol_extract(code, data);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}


/***************************************************************************//**
 * Requests the header of compressed tile for a received weather product.
 *
 * \param[in] code Notification code for a product (received in
 *                 data service callback).
 * \param[out] header A pointer to a SXMWxmaProductHeader Record which is filled in
 *                  by the call
 *
 * \retval SXM_E_OK     Weather product header extracted
 * \retval SXM_E_NOENT  Weather product was not requested by
 *                      a call to sxm_wxma_request() or product not found or
 *                      product has not been received yet
 * \retval SXM_E_FAULT  NULL parameter
 * \retval SXM_E_INVAL  Invalid Product ID
 * \retval SXM_E_STATE  Service in wrong state
 *
 * \note Unlike other SDK modules Graphical Weather does not need a begin/end
 *       pair around an extraction since there is no iteration over the
 *       collection request. Individual Product objects are returned directly
 *       from their identification code reported in the notification routine.
 *
 ******************************************************************************/
int sxm_wxma_get_header(uint code, SXMWxmaProductHeader *header) {
    int rc;
    uint pid = (code >> 16);

    LOCK(apimutex);

    ENTER_API("(code=%u, header=%p)", code, header);

    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else if (!header)
    {
        rc = SXM_E_FAULT;
    }
    else if (pid == 0 || pid >= WXMA_MAX_PROD_ID)
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        rc = check_request(pid);
        if (rc == SXM_E_OK)
        {
            rc = sxm_wxma_protocol_extract_separate(code, header, NULL);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Requests the header of compressed tile for a received weather product.
 *
 * \param[in] index A pointer with information for identification of tiled data for extract.
 * \param[out] out A pointer to a buffer which is filled in by the call
 *
 * \retval SXM_E_OK     Weather product header extracted
 * \retval SXM_E_NOENT  Weather product was not requested by
 *                      a call to sxm_wxma_request() or product not found or
 *                      product has not been received yet
 * \retval SXM_E_FAULT  NULL parameter
 * \retval SXM_E_INVAL  Invalid Product ID
 * \retval SXM_E_STATE  Service in wrong state
 *
 * \note Unlike other SDK modules Graphical Weather does not need a begin/end
 *       pair around an extraction since there is no iteration over the
 *       collection request. Individual Product objects are returned directly
 *       from their identification code reported in the notification routine.
 *
 ******************************************************************************/
int sxm_wxma_extract_data(SXMWxmaExtractIndex *index, byte *out) {
    int rc;
    uint pid;

    LOCK(apimutex);

    ENTER_API("(index=%p, out=%p)", index, out);

    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else if (!index || !out)
    {
        rc = SXM_E_FAULT;
    }
    else {
        pid = (index->code >> 16);

        if (pid == 0 || pid >= WXMA_MAX_PROD_ID)
        {
            rc = SXM_E_INVAL;
        }
        else
        {
            rc = check_request(pid);
            if (rc == SXM_E_OK)
            {
                SXMWxmaProductHeader header;
                rc = sxm_wxma_protocol_extract_separate(index->code, &header, NULL);
                if (rc == SXM_E_OK) {
                    if (header.header.issue == index->issue) {
                        rc = sxm_wxma_protocol_extract_separate(index->code, &header, out);
                    }
                    else {
                        rc = SXM_E_NOENT;
                    }
                }
            }
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Requests the status of all tiers.
 *
 * \param[out] tier_status A pointer to a result structure.
 *
 * \retval SXM_E_OK     Tier status extracted
 * \retval SXM_E_STATE  Service in wrong state
 * \retval SXM_E_FAULT  tier_status is NULL
 *
 ******************************************************************************/
int sxm_wxma_get_tiers_status(SXMWxmaTierStatus *tier_status) {
    int rc = SXM_E_OK;
    LOCK(apimutex);

    ENTER_API("()");

    if (tier_status == NULL) 
    {
        rc = SXM_E_FAULT;
    }
    else if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else 
    {
        *tier_status = service->tier_status;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}


/***************************************************************************//**
 * This function change the debug level.
 *
 * This function can be used to aid in debugging by setting the desired
 * debug level for the service. This will enable Trace information.
 *
 * \param[in] debugLevel    Level of debugging desired.
 *
 * \retval SXM_E_OK     The debug level has been changed.
 * \retval SXM_E_STATE  Service is not running.
 *
 * \note The debug interface allows the application to change the logging level
 *       on the wxma module once it has been initialized. The new value
 *       is echoed at the TRACE level, but only after it has been set.
 *
 ******************************************************************************/
int sxm_wxma_set_debug(int debugLevel)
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

/***************************************************************************//**
 * This function reports the debug level for the service.
 *
 * \param[out] pDebugLevel  Caller-provided pointer for the returned debug level.
 *
 * \retval SXM_E_OK     Debug Level found.
 * \retval SXM_E_STATE  Service is not running.
 * \retval SXM_E_FAULT  Caller-provided pointer is NULL.
 *
 ******************************************************************************/
int sxm_wxma_get_debug(int *pDebugLevel)
{
    int rc;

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
        *pDebugLevel = (int)service->ds.debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * The routine flushes any cached wxma service data required to be persisted over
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
static int wxma_save_data(SXMIOStat *pStat, void *pArg)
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
        rc = sxm_cfile_secure_all(service->graphwx.cycle, 
                                  service->graphwx.root, pStat);
        UNLOCK(service->service_mutex);
    }

    LEAVE_LLI("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}
