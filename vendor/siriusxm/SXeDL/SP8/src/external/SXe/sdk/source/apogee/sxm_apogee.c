/**********************************************************************//**
 * \file sxm_apogee.c
 * \author Leslie French, David Franklin
 * \date 8/20/2013
 *
 * Implementation of the SXM SDK for Apogee Traffic.
 *
 ************************************************************************/

#define DEBUG_TAG "apogee"

#include "sxm_apogee_internal.h"

static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};
static ApogeeService *service = NULL;
static void (*apogee_callback)(int, int);

static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/*******************************************************************************
 *
 * This function frees memory allocated by the Apogee service.
 *
 * The memory pools and the service mutex are deleted. Pointers are set to NULL.
 *
 * \param  svc  A pointer to the ApogeeService.
 *
 ********************************************************************************/
static void ServiceFree(ApogeeService *svc) {
    int result;

    if (svc) {
        if (svc->linearHeap) {
            sxm_mempool_delete(svc->linearHeap);
        }
        if (svc->auHeap) {
            sxm_mempool_delete(svc->auHeap);
        }

        if ((result = sxm_mutex_destroy(&svc->colMutex)) != 0) {
            DEBUG_API("(%08x) destroy colMutex error: result=%d", svc, result);
        }
        sxe_free(svc);
    }
    service = NULL;
    status.service = SXM_SERVICE_STOPPED;
    status.substate = SXM_SUBS_UNKNOWN;
}

/*******************************************************************************
 *
 * This function initializes the service memory for the Apogee service.
 *
 * First memory is allocated for the Service. Then memory within the
 * Service is initialized.
 *
 * \return ret  A pointer to the service memory or NULL if there was a failure.
 *
 ********************************************************************************/
static ApogeeService *ServiceCreate(void) {
    ApogeeService* ret;
    int result;
    uint i;

    ret = (ApogeeService*)sxe_malloc(sizeof(ApogeeService));
    if (ret == NULL) {
        ERROR_API("Failed to allocate ApogeeService");
        return NULL;
    }

    memset(ret, 0, sizeof(ApogeeService));
    ret->ds.status = &status;
    ret->ds.substate_mutex = &apimutex;

    switch (0) { default: {
        ret->linearHeap = sxm_mempool_new(APOGEE_LINEAR_HEAP_BLOCK_SIZE,
                                          APOGEE_LINEAR_HEAP_BLOCKS,
                                          &ret->ds.debug_level);
        if (ret->linearHeap == NULL) {
            ERROR_API("Failed to allocate linearHeap");
            break;
        }

        ret->auHeap = sxm_mempool_new(APOGEE_AU_HEAP_BLOCK_SIZE,
                                      APOGEE_AU_HEAP_BLOCKS,
                                      &ret->ds.debug_level);
        if (ret->auHeap == NULL) {
            ERROR_API("Failed to allocate auHeap");
            break;
        }

        result = sxm_mutex_init(&ret->colMutex, SXM_MUTEX_TYPE_REGULAR);
        if (result != SXM_EPAL_OK) {
            ERROR_API("Failed to init colMutex (result=%d)", result);
            break;
        }

        ret->ciTrackingRoot = ret->ciTrackingBuffer;
        for (i = 0; i < ARRAY_SIZE(ret->ciTrackingBuffer)-1; i++)
            ret->ciTrackingBuffer[i].link = &ret->ciTrackingBuffer[i+1];

        ret->transRoot = ret->transBuffer;
        for (i = 0; i < ARRAY_SIZE(ret->transBuffer)-1; i++)
            ret->transBuffer[i].link = &ret->transBuffer[i+1];

        ret->auPacketRoot = ret->auPacketBuffer;
        for (i = 0; i < ARRAY_SIZE(ret->auPacketBuffer)-1; i++)
            ret->auPacketBuffer[i].link = &ret->auPacketBuffer[i+1];

        ret->auGatherFreeRoot = ret->auGatherBuffer;
        for (i = 0; i < ARRAY_SIZE(ret->auGatherBuffer)-1; i++)
            ret->auGatherBuffer[i].link = &ret->auGatherBuffer[i+1];

        return ret;
    }};

    ServiceFree(ret);
    return NULL;
}

/*******************************************************************************
 *
 * Call the defined callback function for the function sxm_apogee_start. 
 *
 * Since Apogee has multiple DSI's, they must all be checked. If all are 
 * Subscribed then the Service is Subscribed, otherwise report the service as 
 * Unsubscribed.
 *
 * \param[in] type      An item passed to the callback function.
 * \param[in] param     An item passed to the callback function.
 * \param[in] dsuser    Optional, not used here.
 *
 ********************************************************************************/
static void sxm_apogee_report_up(int type, int param, ptr dsuser) {

    CALLB_API("type: %d, param: %d, dsuser: %p", type, param, dsuser);

    if (type == SXM_CALLBACK_SUBS)
    {
        if (param != SXM_SUBS_FULL)
        {
            param = SXM_SUBS_NONE;
        }
    }

    apogee_callback(type, param);

    return;
}

/************************************************************************
 *
 *            Module-Level operations
 *            =======================
 *
 *    start
 *    status
 *    stop
 *
 ************************************************************************/

/*****************************************************************************//**
 *
 * This function starts the Apogee Traffic service.
 *
 * \param[in] callback      This is a pointer to a routine that will handle apogee
 *                          module-level event indications.
 * \param[in] debugLevel    This sets the debug level for the Apogee module.
 *
 * \retval SXM_E_OK         Service start is successful.
 * \retval SXM_E_STATE      One of: already started; sdk not started; link not started.
 * \retval SXM_E_FAULT      NULL parameter passed to the function.
 * \retval SXM_E_NOMEM      Memory Allocation Failed.
 * \retval SXM_E_THREAD     Thread creation Failed.
 * \retval SXM_E_PIPE       No radio device was found.
 * \retval SXM_E_NO_LOCS    No Apogee Locations baseline database was found.
 * \retval SXM_E_BAD_LOCS   The Apogee Locations baseline database is corrupt.
 *
 ********************************************************************************/
int sxm_apogee_start(void (*callback)(int, int), int debugLevel) {
    int rc = SXM_E_STATE;
    uint ix;
    SXMStatus sxe_status;
    SXMDataService *ds = NULL;

    // serialize this API
    LOCK(apimutex);
    ENTER_START_API(debugLevel,
                    "callback: %p, debugLevel: %d",
                    callback, debugLevel);

    if (status.service != SXM_SERVICE_STOPPED) {
        ERROR_API("Already started");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_STATE));
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    if (NULL == callback) {
        ERROR_API("NULL callback parameter");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_FAULT));
        UNLOCK(apimutex);
        return SXM_E_FAULT;
    }

    // the SDK must be OK, otherwise return "state" error
    sxm_sdk_status(&sxe_status);
    if (sxe_status.service != SXM_SERVICE_OK) {
        ERROR_API("SDK is not started");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_STATE));
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }
    else {
        sxm_sxi_status(&sxe_status);
        if (sxe_status.service != SXM_SERVICE_OK) {
            ERROR_API("SXi is not started");
            LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_STATE));
            UNLOCK(apimutex);
            return SXM_E_STATE;
        }
    }

    service = ServiceCreate();
    if (NULL == service) {
        ERROR_API("Service creation failed");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_NOMEM));
        UNLOCK(apimutex);
        return SXM_E_NOMEM;
    }

    //  initialize the components

    switch (0) { default: {
        service->ds.debug_level = (uint)debugLevel;

        // Mark the single resource in use to lock out future start calls.
        apogee_callback = callback;

        // populate the common(generic to the lli) data service structure
        ds = &service->ds;
        ds->maxau = MULTI_AU_PACKET_SIZE;
        ds->minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        ds->report = sxm_apogee_report_up;
        ds->complete = sxm_apogee_protocol_complete_au;
        ds->carsize = APOGEE_PROTOCOL_CARID_BITLEN;
        ds->collected = sxm_apogee_update_start;
        ds->rfd_done =  sxm_apogee_rfd_done;
        ds->queue_callback = sxm_apogee_msg_hander;
        ds->pArg = service;

        // This is the name of the folder the locations db is in.
        strncpy(ds->service, APOGEE_SERVICE_NAME, sizeof(ds->service));

        // Build the dsi, dmi structure.
        ds->dsis[0].dsi = APOGEE_DSI_490;
        ds->dsis[0].substate = SXM_SUBS_UNKNOWN;
        for (ix = 0; ix < APOGEE_DSI_490_DATA_DMI_COUNT; ix++)
            ds->dsis[0].dmi.dmis[ix] = (ushort)(APOGEE_DSI_490_DATA_DMI_START + ix);

        // Special case the RFD: turn on the filter.
        for (ix = 0; ix < APOGEE_DSI_490_RFD_DMI_COUNT; ix++)
            ds->dsis[0].dmi.dmis[APOGEE_DSI_490_DATA_DMI_COUNT+ix] = (ushort)(APOGEE_DSI_490_RFD_DMI_START + ix);

        ds->dsis[0].dmi.dmic = APOGEE_DSI_490_DATA_DMI_COUNT + APOGEE_DSI_490_RFD_DMI_COUNT;

        ds->dsis[1].dsi = APOGEE_DSI_491;
        for (ix = 0; ix < APOGEE_DSI_491_DATA_DMI_COUNT; ix++)
            ds->dsis[1].dmi.dmis[ix] = (ushort)(APOGEE_DSI_491_DATA_DMI_START + ix);

        ds->dsis[1].dmi.dmic = APOGEE_DSI_491_DATA_DMI_COUNT;
        ds->dsis[1].substate = SXM_SUBS_UNKNOWN;

        // tell the request processor about the service

        SXM_APOGEE_DEBUG_START(service);

        sxm_apogee_extraction_start(service);
        sxm_apogee_protocol_start(service);
        sxm_apogee_request_start(service);

        // Load the locations db
        rc = sxm_apogee_locations_start(service);
        if (rc != SXM_E_OK) {
            sxm_apogee_extraction_stop();
            sxm_apogee_protocol_stop();
            sxm_apogee_request_stop();
            ERROR_API("Failed to start locations DB (%s)", sxm_sdk_format_result(rc));
            break;
        }

        sxm_apogee_update_init(service);

#if (SXM_USE_APOGEE_FULL == 1)
        // Load the patterns db
        rc = sxm_apogee_patterns_start(service);
        if (rc != SXM_E_OK) {
            sxm_apogee_extraction_stop();
            sxm_apogee_protocol_stop();
            sxm_apogee_request_stop();
            sxm_apogee_update_uninit(service);
            sxm_apogee_locations_stop();
            ERROR_API("Failed to start patterns DB (%s)", sxm_sdk_format_result(rc));
            break;
        }
#endif

        // Start the lli
        rc = sxm_apogee_lli_start(service);
        if (rc != SXM_E_OK) {
            sxm_apogee_extraction_stop();
            sxm_apogee_protocol_stop();
            sxm_apogee_request_stop();
            sxm_apogee_locations_stop();
            sxm_apogee_update_uninit(service);
#if (SXM_USE_APOGEE_FULL == 1)
            sxm_apogee_patterns_stop();
#endif
            ERROR_API("Failed to start LLI (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Enable rfd dmi
        sxm_lli_update(service->lliHandle, APOGEE_DSI_490, APOGEE_DSI_490_RFD_DMI_COUNT, &ds->dsis[0].dmi.dmis[APOGEE_DSI_490_DATA_DMI_COUNT]);

        // sync RFD to set colletion state
        sxm_apogee_protocol_rfd_sync(service);

        // start was successful
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_OK));
        UNLOCK(apimutex);
        return SXM_E_OK;
    }};

    // We failed, clean up
    ServiceFree(service);

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * This function reports the current Apogee service status.
 *
 * \param[out] ret      A pointer to the SXMStatus object that is populated with the 
 *                      current status information.
 *
 * \retval SXM_E_OK     The status fields were populated successfully.
 * \retval SXM_E_FAULT  A NULL parameter ret was passed into the function.
 *
 * \note    Traffic relies on two DSI's for data. Make sure both DSI's are
 *          subscribed, otherwise the service must report a substate of Unsubscribed.
 *
 ********************************************************************************/
int sxm_apogee_status(SXMStatus *ret) {
    int rc = SXM_E_FAULT;

    if (ret) {
        LOCK(apimutex);
        *ret = status;
        UNLOCK(apimutex);
        if (ret->substate != SXM_SUBS_FULL && ret->substate != SXM_SUBS_UNKNOWN) {
            ret->substate = SXM_SUBS_NONE;
        }
        rc = SXM_E_OK;
    }

    return rc;
}

/*****************************************************************************//**
 *
 * This function stops the Apogee service.
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_STATE  Service is not running
 * \retval SXM_E_FAULT  NULL pointer to service handle encountered.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback
 * \retval SXM_E_NOENT  reference to service structure not found
 *
 ********************************************************************************/
int sxm_apogee_stop(void) {
    int rc;
    uint debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    // serialize this API
    LOCK(apimutex);
    ENTER_API("");

    // service must currently be 'ok', otherwise return "busy" error
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_STATE));
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    status.service = SXM_SERVICE_STOPPING;
    UNLOCK(apimutex);
    rc = sxm_apogee_lli_stop(service);
    LOCK(apimutex);
    if (rc != SXM_E_OK) {

        status.service = SXM_SERVICE_OK;

        ERROR_API("LLI stop failed (%s)", sxm_sdk_format_result(rc));
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutex);
        return rc;
    }

    // dump a lot of debug information, when building a debug version of code
    if (service->linearHeap){
        SXM_APOGEE_MEMPOOL_TRACE(service->linearHeap, 1);
    }
    if (service->auHeap){
        SXM_APOGEE_MEMPOOL_TRACE(service->auHeap, 1);
    }
    SXM_APOGEE_CI_TRACKING_CHECK();
    SXM_APOGEE_TRANS_LIST_CHECK();
    SXM_APOGEE_AU_PACKET_CHECK();
    SXM_APOGEE_AU_GATHER_CHECK();

    SXM_APOGEE_DEBUG_STOP();

    sxm_apogee_extraction_stop();
    sxm_apogee_protocol_stop();
    sxm_apogee_request_stop();
    sxm_apogee_locations_stop();
    sxm_apogee_update_uninit(service);
#if (SXM_USE_APOGEE_FULL == 1)
    sxm_apogee_patterns_stop();
#endif

    ServiceFree(service);

    // service is stopped
    status.service = SXM_SERVICE_STOPPED;
    status.substate = SXM_SUBS_UNKNOWN;

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/************************************************************************
 *
 *            Collection Layer
 *            ================
 *
 ************************************************************************/

/*****************************************************************************//**
 *
 * This function submits an Apogee request and starts collecting its data.
 *
 * \param[in] req           A pointer to a request structure containing the
 *                          list of BSAs to be collected.
 * \param[in] types         One of more of the SXM_APOGEE_REQ values.
 * \param[in] notification  A pointer to the notification callback routine.
 * \param[in] callbackData  Application data which will be passed during
 *                          each callback execution.
 * \param[out] handle       A reference for the collection request, if it
 *                          is created.
 *
 * \retval SXM_E_OK        The request has been created.
 * \retval SXM_E_BAD_LOCS  The Apogee Locations baseline database is corrupt.
 * \retval SXM_E_BUSY      The maximum number of requests are already active.
 * \retval SXM_E_NOMEM     Insufficient memory was allocated to complete the request.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_INVAL     A request parameter is invalid.
 * \retval SXM_E_STATE     The Apogee Service is in a state that cannot accept a request.
 *
 ********************************************************************************/
int sxm_apogee_request(SXMApogeeRequest *req, int types,
    void (*notification)(ptr, int, int, int, ptr), ptr callbackData, ptr *handle) {
    int rc;

    LOCK(apimutex);

    ENTER_API("req: %p, types: %d, notification: %p, callbackData: %p, handle: %p",
              req, types, notification, callbackData, handle);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!req || !notification || !handle) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else {
        // DUMPB_API(req, sizeof(SXMApogeeRequest));
        rc = sxm_apogee_request_add(req, types, notification, callbackData, handle);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function will change the area or collection types of an active request.
 *
 * \param[in] handle    A handle for the collection request.
 * \param[in] req -     A pointer to a collection request.
 * \param[in] types -   The set of types to be collected.
 *
 * \retval SXM_E_OK        The request has been modified.
 * \retval SXM_E_BAD_LOCS  The Apogee Locations database is corrupt.
 * \retval SXM_E_BUSY      The request is currently extracting and cannot be changed.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_NOMEM     There is insufficient memory allocated to complete the request.
 * \retval SXM_E_INVAL     An Invalid parameter was passed, (e.g. request handle invalid).
 * \retval SXM_E_STATE     The Apogee Service is in a state that cannot accept a request change.
 *
 ********************************************************************************/
int sxm_apogee_modify(ptr handle, SXMApogeeRequest *req, int types) {
    int rc;

    LOCK(apimutex);

    ENTER_API("handle: %p, req: %p, types: %d", handle, req, types);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!req || !handle) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else {
        // DUMPB_API(req, sizeof(SXMApogeeRequest));
        rc = sxm_apogee_request_modify(handle, req, types);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function deletes a request. 
 *
 * \param[in] handle    A handle for the collection request to delete.
 *
 * \retval SXM_E_OK     The request has been removed.
 * \retval SXM_E_BUSY   The request currently extracting and cannot be deleted.
 * \retval SXM_E_FAULT  A NULL parameter was passed to the function.
 * \retval SXM_E_INVAL  An Invalid parameter was passed (e.g. request handle).
 * \retval SXM_E_STATE  The Apogee Service is in a state that cannot delete a request.
 *
 * \note    Once a request is deleted, the handle for that request must not be used again.
 *
 ********************************************************************************/
int sxm_apogee_remove(ptr handle) {
    int rc;

    LOCK(apimutex);

    ENTER_API("handle: %p", handle);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!handle) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_apogee_request_remove(handle);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/************************************************************************
 *
 *            Extraction Layer
 *            ================
 *
 ************************************************************************/

/*****************************************************************************//**
 *
 * This function starts an extraction of requested Apogee Traffic data.
 *
 * \param[in] handle    A handle for the collection request to extract.
 * \param[in] type      One (only) of the collection types in the request.
 * \param[in] subType   A sub-type of a specific collection type.
 * \param[in] bsaix     An index of elements in the collection request bsaref
 *                      array representing the BSA to be extracted.
 * \param[out] c1       A returned counter depending on the type of data extracted.
 * \param[out] c2       A returned counter depending on the type of data extracted.
 *
 * \retval SXM_E_OK         The extraction has started.
 * \retval SXM_E_BUSY       The request is currently extracting.
 * \retval SXM_E_FAULT      A NULL parameter was passed to the function.
 * \retval SXM_E_NOENT      No Entry was found (e.g. end of list).
 * \retval SXM_E_INVAL      A parameter was passed with an invalid value.
 * \retval SXM_E_STATE      The Apogee Service or the request is in a state that 
 *                          cannot extract data.
 *
 ********************************************************************************/
int sxm_apogee_begin(ptr handle, int type, int subType, int bsaix, int *c1, int *c2) {
    int rc;

    LOCK(apimutex);

    ENTER_API("req: %p, type: %d, subType: %d, bsaix: %d, c1: %p, c2: %p",
              handle, type, subType, bsaix, c1, c2);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid: status=%d", status.service);
        rc = SXM_E_STATE;
    } else if (!handle) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else {
        // Only one bit can be set.
        if ((type != 0) && ((type & (type-1)) != 0)) {
            ERROR_API("Invalid type: %d", type);
            rc = SXM_E_INVAL;
        }
        else {
            rc = sxm_apogee_extraction_begin(handle, type, subType, bsaix, FALSE, c1, c2);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function starts an extraction of requested Apogee Traffic data 
 * (user supplied BSAREF variant).
 *
 * \param[in] handle    A handle for the collection request to extract.
 * \param[in] type      One (only) of the collection types in the request.
 * \param[in] subType   A sub-type of a specific collection type.
 * \param[in] bsaref    The BSA reference representing the BSA to be extracted.
 * \param[out] c1       A returned counter depending on the type of data extracted.
 * \param[out] c2       A returned counter depending on the type of data extracted.
 *
 * \retval SXM_E_OK         The extraction has started.
 * \retval SXM_E_BUSY       The request is currently extracting.
 * \retval SXM_E_FAULT      A NULL parameter was passed to the function.
 * \retval SXM_E_NOENT      No Entry was found (e.g. end of list).
 * \retval SXM_E_INVAL      A parameter was passed with an invalid value.
 * \retval SXM_E_STATE      The Apogee Service or the request is in a state that 
 *                          cannot extract data.
 *
 ********************************************************************************/
int sxm_apogee_begin_bsaref(ptr handle, int type, int subType, int bsaref, int *c1, int *c2) {
    int rc;

    LOCK(apimutex);

    ENTER_API("req: %p, type: %d, subType: %d, bsref: %d, c1: %p, c2: %p",
              handle, type, subType, bsaref, c1, c2);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!handle) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else {
        // Only one bit can be set.
        if (type != 0 && (type & (type-1)) != 0) {
            ERROR_API("Invalid type: %d", type);
            rc = SXM_E_INVAL;
        }
        else {
            rc = sxm_apogee_extraction_begin(handle, type, subType, bsaref, TRUE, c1, c2);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function extracts traffic flow information for linears.
 *
 * \param[in] handle        A handle for the collection request to use.
 * \param[in] lane          The desired lane index to extract.
 * \param[in] linearIndex   The linear index within the BSA to extract.
 * \param[out] out          A pointer to the FlowVector which is filled in
 *                          by the SDK.
 * \param[out] changed      A pointer to a change marker indicating whether 
 *                          or not the extracted data has changed.
 *
 * \retval SXM_E_OK        The extraction was successful.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_NOENT     One of: end of list;
 *                         lane index out of bounds;
 *                         linear index out of bounds.
 * \retval SXM_E_INVAL     A parameter was passed with an incorrect value.
 * \retval SXM_E_STATE     The Apogee Service or the request is in a state that 
 *                         cannot extract data.
 *
 ********************************************************************************/
int sxm_apogee_extract_flow(ptr handle, int lane, int linearIndex,
                            SXMApogeeFlowVector *out, int *changed) {
    int rc;

    LOCK(apimutex);

    ENTER_API("handle: %p, lane: %d, linearIndex: %d, out: %p, changed: %p",
              handle, lane, linearIndex, out, changed);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!handle || !out || !changed) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_apogee_extraction_extract_flow(handle, lane, linearIndex, out, changed);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function extracts traffic flow information for ramp data.
 *
 * \param[in] handle    A handle for the collection request to extract.
 * \param[out] out      A pointer to a RampVector which is filled in by the SDK.
 *
 * \retval SXM_E_OK        The extraction was successful.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_NOENT     The end of the list was encountered before the entry was found.
 * \retval SXM_E_INVAL     A parameter was passed with an incorrect value.
 * \retval SXM_E_STATE     The Apogee Service or the request is in a state that 
 *                         cannot extract data.
 *
 ********************************************************************************/
int sxm_apogee_extract_ramp(ptr handle, SXMApogeeRampVector *out) {
    int rc;

    LOCK(apimutex);

    ENTER_API("handle: %p, out: %p", handle, out);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("service status not valid: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!handle || !out) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_apogee_extraction_extract_ramp(handle, -1, out);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function extracts construction and incident messages.
 *
 * \param[in] handle    A handle for the collection request to extract.
 * \param[out] out      A pointer to a message struct which is filled in by the SDK.
 *
 * \retval SXM_E_OK        The extraction was successful.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_NOENT     The end of the list was encountered before the entry was found.
 * \retval SXM_E_INVAL     A parameter was passed with an incorrect value.
 * \retval SXM_E_STATE     The Apogee Service or the request is in a state that 
 *                         cannot extract data.
 *
 ********************************************************************************/
int sxm_apogee_extract_ci(ptr handle, SXMApogeeCIMessage *out) {
    int rc;

    LOCK(apimutex);

    ENTER_API("handle: %p, out: %p", handle, out);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("service status not valid: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!handle || !out) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_apogee_extraction_extract_ci(handle, out);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function terminates the given extraction.
 *
 * \param[in] handle    A handle for the collection request to end extraction on.
 *
 * \retval SXM_E_OK        The extraction terminated successfully.
 * \retval SXM_E_FAULT     A NULL parameter was passed for the handle.
 * \retval SXM_E_STATE     The Apogee Service or the request is in a state that 
 *                         cannot stop extractions.
 *
 ********************************************************************************/
int sxm_apogee_end(ptr handle) {
    int rc;

    LOCK(apimutex);

    ENTER_API("handle: %p", handle);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!handle) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_apogee_extraction_end(handle);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/************************************************************************
 *
 *            Utility Routines
 *            ================
 *
 ************************************************************************/

/*****************************************************************************//**
 *
 * This function retrieves all available lane types and flow data for a linear.
 *
 * param[in] handle     A handle for the collection request to use.
 * param[out] ltypes    An array of 8 integers showing the lane types in the request.
 *
 * \retval SXM_E_OK        Successful extraction.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_INVAL     A parameter passed contains an incorrect value.
 * \retval SXM_E_NOENT     No Entry was found (e.g. end of list).
 * \retval SXM_E_STATE     The Apogee Service or the request is in a state that 
 *                         cannot perform extractions.
 *
 ********************************************************************************/
int sxm_apogee_get_lanes(ptr handle, int *ltypes) {
    int rc;

    LOCK(apimutex);

    ENTER_API("handle: %p, ltypes: %p", handle, ltypes);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!handle || !ltypes) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_apogee_extraction_get_lanes(handle, ltypes);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function retrieves the time ranges of the Predictive datasets currently-available.
 *
 * \param[in] handle    A handle for the collection request to use.
 * \param[out] timeref  A pointer to an SXMTime_t value that contains the
 *                      time-reference point (seconds since 00:00:00 Jan 1, 1970)
 *                      from which the predictive times are offsets.
 * \param[out] vec      A pointer to an array of 4 integers that is filled in to
 *                      the contain the offsets, in seconds, of the available
 *                      predictive datasets.
 *
 * \retval SXM_E_OK        The extraction was successful.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_NOENT     No entry was found (e.g. end of list reached).
 * \retval SXM_E_INVAL     A parameter was passed with an incorrect value.
 * \retval SXM_E_STATE     The Apogee Service or the request is in a state that 
 *                         cannot perform extractions.
 *
 ********************************************************************************/
int sxm_apogee_get_predictive(ptr handle, SXMTime_t* timeref, int *vec) {
    int rc;

    LOCK(apimutex);

    ENTER_API("handle: %p, timeref: %p, vec: %p", handle, timeref, vec);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!handle || !timeref || !vec) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_apogee_extraction_get_predictive(handle, timeref, vec);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function retrieves the time ranges of the Forecast datasets currently-available.
 *
 * \param[in] handle    A handle for the collection request to use.
 * \param[out] timeref  A pointer to an SXMTime_t value that contains the
 *                      time-reference point (seconds since 00:00:00 Jan 1, 1970)
 *                      from which the forecast times are offsets.
 * \param[out] delta    A pointer to an integer value that is filled in to
 *                      the contain the delta time between offsets, in seconds.
 * \param[out] count    A pointer to an integer value that is filled in to
 *                      the contain the count of available forecast datasets.
 *
 * \retval SXM_E_OK           The extraction was successful.
 * \retval SXM_E_FAULT        A NULL parameter was passed to the function.
 * \retval SXM_E_NOENT        No entry was found (e.g. end of list reached).
 * \retval SXM_E_INVAL        A parameter was passed with an incorrect value.
 * \retval SXM_E_STATE        The Apogee Service or the request is in a state that 
 *                            cannot perform extractions.
 * \retval SXM_E_UNSUPPORTED  API is unsupported.
 *
 * \note
 * Note that if full Apogee featureset is not selected selected at build-time
 * then this function will return SXM_E_UNSUPPORTED.
 *
 ********************************************************************************/
int sxm_apogee_get_forecast(ptr handle, SXMTime_t* timeref, uint* delta, uint* count) {
#if (SXM_USE_APOGEE_FULL == 1)
    int rc;

    LOCK(apimutex);

    ENTER_API("handle: %p, timeref: %p, detlta: %p, count: %p",
              handle, timeref, delta, count);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!handle || !timeref || !delta || !count) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_apogee_extraction_get_forecast(handle, timeref, delta, count);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
#else
    ENTER_API("handle: %p, timeref: %p, detlta: %p, count: %p",
              handle, timeref, delta, count);
    LEAVE_API("%s", sxm_sdk_format_result(SXM_E_UNSUPPORTED));
    return SXM_E_UNSUPPORTED;
#endif
}

/*****************************************************************************//**
 *
 * This function extracts traffic flow information for ramp data in a 
 * forecast/historical dataset.
 *
 * \param[in] handle    A handle for the collection request to extract.
 * \param[in] rampType  A value that indicates the type of ramp data, either an TMC
 *                      or an SXM defined ramp. Values are SXM_APOGEE_RAMP_TMC and
 *                      SXM_APOGEE_RAMP_SXM.
 * \param[out] out      A pointer to a RampVector which is filled in by the SDK.
 *
 * \retval SXM_E_OK           The extraction was successful.
 * \retval SXM_E_FAULT        A NULL parameter was passed to the function.
 * \retval SXM_E_NOENT        The end of the list was encountered before the entry was found.
 * \retval SXM_E_INVAL        A parameter was passed with an incorrect value.
 * \retval SXM_E_STATE        The Apogee Service or the request is in a state that 
 *                            cannot extract data.
 * \retval SXM_E_UNSUPPORTED  API is unsupported.
 *
 * \note
 * Note that if full Apogee featureset is not selected selected at build-time
 * then this function will return SXM_E_UNSUPPORTED.
 *
 ********************************************************************************/
int sxm_apogee_get_stored_rampdata(ptr handle, int rampType, SXMApogeeRampVector *out) {
#if (SXM_USE_APOGEE_FULL == 1)
    int rc;

    LOCK(apimutex);

    ENTER_API("handle: %p, rampType: %d, out: %p", handle, rampType, out);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!handle || !out) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_apogee_extraction_extract_ramp(handle, rampType, out);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
#else
    ENTER_API("handle: %p, rampType: %d, out: %p", handle, rampType, out);
    LEAVE_API("%s", sxm_sdk_format_result(SXM_E_UNSUPPORTED));
    return SXM_E_UNSUPPORTED;
#endif
}

/*****************************************************************************//**
 *
 * This function converts a geographic rectangle to a list of BSAs and stores it
 * in the collection request.
 *
 * \param[in] req   A pointer to a collection request structure.
 * \param[in]  mbr  A pointer to map bounding rectangle for the collection request.
 *
 * \retval SXM_E_OK        The conversion was successful.
 * \retval SXM_E_BAD_LOCS  The Locations database is corrupt.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_NOMEM     There is insufficient memory to perform the function.
 * \retval SXM_E_INVAL     A parameter was passed with an incorrect value.
 * \retval SXM_E_STATE     The Apogee Service is in a state that cannot perform 
 *                         the function.
 *
 ********************************************************************************/
int sxm_apogee_add_bsas(SXMApogeeRequest *req, const SXMMBR *mbr) {
    int rc;

    LOCK(apimutex);

    ENTER_API("req: %p, mbr: %p", req, mbr);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!req || !mbr) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else if (!sxm_mbr_valid(mbr)) {
        ERROR_API("Invalid MBR");
        rc = SXM_E_INVAL;
    } else {
        // DUMPB_API(req, sizeof(SXMApogeeRequest));
        rc = sxm_apogee_locations_add_bsas(req, mbr);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function builds a linears filter for a single BSA reference using
 * the provided MBR.
 *
 * \param[out] filter   A pointer to a filter structure to be filled.
 * \param[in] mbr       The map bounding rectangle for the extraction request.
 * \param[in] bsaref    The BSA reference for this filter.
 *
 * \retval SXM_E_OK        The filter was built successfully.
 * \retval SXM_E_BAD_LOCS  The Locations database is corrupt.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_NOMEM     There is insufficient memory to complete the filter.
 * \retval SXM_E_INVAL     A parameter was passed with an incorrect value.
 * \retval SXM_E_STATE     The Apogee Service is in a state that cannot perform 
 *                         the function.
 *
 ********************************************************************************/
int sxm_apogee_add_linears(SXMApogeeBSAFilter *filter, SXMMBR *mbr, ushort bsaref) {
    int rc;

    LOCK(apimutex);

    ENTER_API("filter: %p, mbr: %p, bsaref: %u", filter, mbr, bsaref);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid for req: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!filter || !mbr) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else if (!sxm_mbr_valid(mbr)) {
        ERROR_API("Invalid MBR");
        rc = SXM_E_INVAL;
    } else {
        rc = sxm_apogee_locations_add_linears(filter, mbr, bsaref);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function builds a ramp filter for a single BSA reference using 
 * the provided MBR.
 *
 * \param[out] filter   A pointer to a filter structure to be filled.
 * \param[in] mbr       The map bounding rectangle for the extraction request.
 * \param[in] bsaref    The BSA reference for this filter.
 * \param[in] type      A value that indicates the type of ramp data, either an TMC
 *                      or an SXM defined ramp. Values are SXM_APOGEE_RAMP_TMC and 
 *                      SXM_APOGEE_RAMP_SXM.
 *
 * \retval SXM_E_OK        The filter was built successfully.
 * \retval SXM_E_BAD_LOCS  The Locations database is corrupt.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_NOMEM     There is insufficient memory to complete the filter.
 * \retval SXM_E_INVAL     A parameter was passed with an incorrect value.
 * \retval SXM_E_STATE     The Apogee Service is in a state that cannot perform 
 *                         the function.
 *
 ********************************************************************************/
int sxm_apogee_add_ramps(SXMApogeeBSAFilter *filter, SXMMBR *mbr, ushort bsaref, int type) {
    int rc;

    LOCK(apimutex);

    ENTER_API("filter: %p, mbr: %p, bsaref: %d, type: %d", filter, mbr, bsaref, type);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid for req: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!filter || !mbr) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else if (!sxm_mbr_valid(mbr)) {
        ERROR_API("Invalid MBR");
        rc = SXM_E_INVAL;
    } else if ((type != SXM_APOGEE_RAMP_TMC) && (type != SXM_APOGEE_RAMP_SXM)) {
        ERROR_API("Invalid type: %d", type);
        rc = SXM_E_INVAL;
    } else {
        rc = sxm_apogee_locations_add_ramps(filter, mbr, bsaref, type);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function builds a linears filter for all the BSAs in the collection request.
 *
 * \param[out] filters  A pointer to a structure containing an array of filters.
 * \param[in] mbr       A map bounding rectangle for the extraction request.
 * \param[in] req       A pointer to a request structure initialized with a BSA list.
 *
 * \retval SXM_E_OK        The filter was built successfully.
 * \retval SXM_E_BAD_LOCS  The Locations database is corrupt.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_NOMEM     There is insufficient memory to complete the filter.
 * \retval SXM_E_INVAL     A parameter was passed with an incorrect value.
 * \retval SXM_E_STATE     The Apogee Service is in a state that cannot perform 
 *                         the function.
 *
 ********************************************************************************/
int sxm_apogee_add_all_linears(SXMApogeeFilter *filters, SXMMBR *mbr,
    SXMApogeeRequest *req) {
    int rc;

    LOCK(apimutex);

    ENTER_API("filters: %p, mbr: %p, req: %p", filters, mbr, req);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid for req: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!filters || !mbr || !req) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else if (!sxm_mbr_valid(mbr)) {
        ERROR_API("Invalid MBR");
        rc = SXM_E_INVAL;
    } else {
        // DUMPB_API(req, sizeof(*req));
        rc = sxm_apogee_locations_add_all_linears(filters, mbr, req);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function builds a ramps filter for all the BSAs in the collection request.
 *
 * \param[out] filters  A pointer to a structure containing an array of filters.
 * \param[in] mbr       A map bounding rectangle for the extraction request.
 * \param[in] req       A pointer to a request structure initialized with a BSA list.
 * \param[in] type      A value that indicates the type of ramp data, either an TMC
 *                      or an SXM defined ramp. Values are SXM_APOGEE_RAMP_TMC and
 *                      SXM_APOGEE_RAMP_SXM.
 *
 * \retval SXM_E_OK        The filter was built successfully.
 * \retval SXM_E_BAD_LOCS  The Locations database is corrupt.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_NOMEM     There is insufficient memory to complete the filter.
 * \retval SXM_E_INVAL     A parameter was passed with an incorrect value.
 * \retval SXM_E_STATE     The Apogee Service is in a state that cannot perform 
 *                         the function.
 *
 ********************************************************************************/
int sxm_apogee_add_all_ramps(SXMApogeeFilter *filters, SXMMBR *mbr,
                             SXMApogeeRequest *req, int type) {
    int rc;

    LOCK(apimutex);

    ENTER_API("filters: %p, mbr: %p, req: %p, type: %d", filters, mbr, req, type);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid for req: %d", status.service);
        rc = SXM_E_STATE;
    } else if (!filters || !mbr || !req) {
        ERROR_API("NULL argument");
        rc = SXM_E_FAULT;
    } else if (!sxm_mbr_valid(mbr)) {
        ERROR_API("Invalid MBR");
        rc = SXM_E_INVAL;
    } else if( (type != SXM_APOGEE_RAMP_TMC) && (type != SXM_APOGEE_RAMP_SXM) ) {
        ERROR_API("Invalid type: %d", type);
        rc = SXM_E_INVAL;
    } else {
        // DUMPB_API(req, sizeof(*req));
        rc = sxm_apogee_locations_add_all_ramps(filters, mbr, req, type);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}

 /*****************************************************************************//**
 *
 * This function returns the current database versions.
 *
 * \param[out] pVerLoc  A pointer to the returned locations DB version.
 * \param[out] pVerRamp A pointer to the returned sxm ramps DB version.
 * \param[out] pVerPtrn A pointer to the returned patterns DB version.
 *
 * \retval SXM_E_OK        The DB version was retrieved and populated into pVer.
 * \retval SXM_E_FAULT     A NULL parameter was passed to the function.
 * \retval SXM_E_STATE     The Apogee service is in a state that cannot return the version.
 * \retval SXM_E_NOENT     No version is available.
 *
 ********************************************************************************/
int sxm_apogee_get_version(uint *pVerLoc, uint *pVerRamp, uint *pVerPtrn)
{
    int ret, rc;

    LOCK(apimutex);
    ENTER_API("pVerLoc: %p, pVerRamp: %p, pVerPtrn: %p",
              pVerLoc, pVerRamp, pVerPtrn);

#if (SXM_USE_APOGEE_FULL == 1)
    if  (!pVerLoc || !pVerRamp || !pVerPtrn)
#else
    if  (!pVerLoc || !pVerRamp)
#endif
    {
        DEBUG_API("NULL argument");
        ret = SXM_E_FAULT;
    }
    else if (status.service != SXM_SERVICE_OK)
    {
        DEBUG_API("Service not started");
        ret = SXM_E_STATE;
    }
    else
    {
        // Locations Database
        ret = sxm_apogee_locations_version(pVerLoc);

        // SXM Ramps Database
        rc = sxm_apogee_sxmramps_version(pVerRamp);
        if (ret == SXM_E_OK) ret = rc;

#if (SXM_USE_APOGEE_FULL == 1)
        // Historical Patterns Database
        rc = sxm_apogee_patterns_version(pVerPtrn);
        if (ret == SXM_E_OK) ret = rc;

        DEBUG_API("Location version: %d, SXM Ramps version: %d, Patterns version: %d",
                  *pVerLoc, *pVerRamp, *pVerPtrn);
#else
        DEBUG_API("Location version: %d, SXM Ramps version: %d", *pVerLoc, *pVerRamp);
#endif
    }

    LEAVE_API("%s", sxm_sdk_format_result(ret));
    UNLOCK(apimutex);
    return ret;
}

/************************************************************************
 *
 *            Engineering Use
 *            ===============
 *
 *    set_debug sets the debug level
 *    set_filter_debug manipulated the DMI filter for testing
 *
 ************************************************************************/

/*****************************************************************************//**
 *
 * This function sets the debug output level.
 *
 * \param[in] debugLevel    The debug level, a 32-bit mask.
 *
 * \retval SXM_E_OK        The debug level was set successfully.
 * \retval SXM_E_STATE     The Apogee service is in a state that cannot set the debug level.
 *
 * \note    If the service has not been started, this function does nothing.
 *          Refer to Section 8 (DEBUGGING), in the User Guide for the SiriusXM
 *          Embedded Software Development Kit (SXe) - Core.  Document number
 *          SX-9880-0058.  A simple approach is to set the debug bit mask to all
 *          ones (0xffffffff) which turns on all the debugging levels.
 *
 ********************************************************************************/
int sxm_apogee_set_debug(int debugLevel)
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
        DEBUG_API("debugLevel: %d", debugLevel);
        rc = SXM_E_OK;
    }

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * This function reports the current debug level.
 *
 * \param[out] pDebugLevel  A pointer to the value for the current debug level.
 *
 * \retval SXM_E_OK      The debug level was saved.
 * \retval SXM_E_STATE   The service is not running.
 * \retval SXM_E_FAULT   The input parameter is NULL.
 *
 ********************************************************************************/
int sxm_apogee_get_debug(int *pDebugLevel)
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
 * This function enables or disables the requested DMI for the requested Apogee DSI.
 *
 * \param[in] dsi       The DSI to filter.
 * \param[in] dmi       The DMI to filter.
 * \param[in] enable    0 to disable the selected DMI; 1 to enable the selected DMI.
 *
 * \retval SXM_E_OK      The DMI was filtered successfully.
 * \retval SXM_E_STATE   The Apogee service is not running.
 * \retval SXM_E_NOENT   The selected DSI/DMI pair is not found.
 *
 ********************************************************************************/
int sxm_apogee_set_filter_debug(int dsi, int dmi, int enable) {
    int rc;

    LOCK(apimutex);

    ENTER_API("dsi: %d, dmi: %d, enable: %d", dsi, dmi, enable);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Service status not valid: %d", status.service);
        rc = SXM_E_STATE;
    } else
        rc = sxm_apogee_lli_set_filter(service, dsi, dmi, enable);

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);
    return rc;
}
