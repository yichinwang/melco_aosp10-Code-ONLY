/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_gd.c
 * \author Ilya Talantsev
 * \date 4/18/2016
 *
 * Implementation of the SXM SDK for Generic Data
 *
 ******************************************************************************/

#define DEBUG_TAG "gendata"

#include "sxm_build.h"
#include "sxm_gd_internal.h"

/** Status indicates if the service is running, and if
 * the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for Generic %Data.
 */
static GDService *service = NULL;

/** A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

//Local prototypes

static void gd_report_up(int type, int param, ptr dsuser);
static void gd_complete_au(byte *data, int pl, ptr dsuser);
static void gd_push(GDRequest *request, int pl, byte *data);
static int gd_pop(GDRequest *request, byte *data, int bufsize);

/***************************************************************************//**
 *
 * The start routine starts the Generic %Data service
 *
 * First it checks to see if the service has already started. If not then it
 * initializes information about the Generic %Data service.
 *
 * \note It is prohibited to call any service API functions within the 
 *           callback routine.
 * 
 * \param[in] callback      A callback function defined by the OEM developer
 *                          to be called when the service needs to report some
 *                          information after a successful start.
 * \param[in] debugLevel    the debug level for the Generic %Data module, see 
 *                          "Debugging" section in SX-9845-0339 Core Design Guide
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_STATE      Service is already running, or SDK framework has not
 *                              been initialized, or Link has not been established.
 * \retval SXM_E_FAULT      Service pointer is NULL.
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 *
 ******************************************************************************/
int sxm_gd_start(void (*callback)(int, int), int debugLevel) {
    int rc = SXM_E_OK;
    SXMStatus sxe_status;

    LOCK(apimutex);
    ENTER_START_API(debugLevel,
                    "(callback: %p, debugLevel: %d)",
                    callback, debugLevel);

    switch (0) {
        default: {

            if (status.service != SXM_SERVICE_STOPPED)
            {
                ERROR_API("Already started");
                rc = SXM_E_STATE;
                break;
            }

            if (NULL == callback)
            {
                ERROR_API("NULL callback");
                rc = SXM_E_FAULT;
                break;
            }

            /* SDK must be OK, otherwise return "state" error */
            sxm_sdk_status(&sxe_status);
            if (sxe_status.service != SXM_SERVICE_OK)
            {
                ERROR_API("SDK not started");
                rc = SXM_E_STATE;
                break;
            }

            /* SXi Link must be OK, otherwise return "state" error */
            sxm_sxi_status(&sxe_status);
            if (sxe_status.service != SXM_SERVICE_OK)
            {
                ERROR_API("SXI (link) not started");
                rc = SXM_E_STATE;
                break;
            }
        }
    } /* switch(0) { default: { */

    if (rc == SXM_E_OK) {
        service = (GDService*)sxe_calloc(1, sizeof(GDService));
        if (NULL != service)
        {
            service->ds.debug_level = (uint)debugLevel;

            service->callback = callback;
            status.substate = SXM_SUBS_FULL;
            status.service = SXM_SERVICE_OK;
            service->callback(SXM_CALLBACK_SUBS, SXM_SUBS_FULL);
        }
        else {
            ERROR_API("Failed to allocate service");
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;
            rc = SXM_E_NOMEM;
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function passes the current state of the service to the OEM developer.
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
int sxm_gd_status(SXMStatus *ret)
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
    {
        ERROR_API("ret = NULL");
        rc = SXM_E_FAULT;
    }

    return rc;
}

/***************************************************************************//**
 *
 * This function stops the Generic %Data service.
 * 
 * This function stops the  Generic %Data service and release all allocated 
 * resources. The routine will block if there is an extraction currently in 
 * progress, and will fail if it is called from within a notification callback routine.
 *
 * An unrecoverable SXe service event has occurred when calling the sxm_gd_stop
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
int sxm_gd_stop(void)
{
    int rc = SXM_E_OK;
    uint debugLevel = 0;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    } else {
        int i;

        ENTER_API("");

        debugLevel = DEBUG_VAR;

        status.service = SXM_SERVICE_STOPPING;

        // removing requests
        for (i = 0; i < GD_REQUESTS_MAX; i++) {
            if (NULL != service->requests[i]) {
                rc = sxm_lli_stop(service->requests[i]->lli);
                if ((rc == SXM_E_OK) || (rc == SXM_E_STATE)) {
                    rc = SXM_E_OK;
                    sxe_free(service->requests[i]);
                    service->requests[i] = NULL;
                }
                else {
                    ERROR_API("LLI Stop failed for %s (rc=%d)",
                              &service->requests[i]->ds.service[0], rc);
                    break;
                }
            }
        }

        if (rc == SXM_E_OK) {
            sxe_free(service);
            service = NULL;

            // service is stopped
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;
        }
        else
        {
            rc = SXM_E_BUSY;
            status.service = SXM_SERVICE_OK;
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/***************************************************************************//**
 *
 * Creates request for particular SXI DSI data
 * 
 * The Generic %Data service supports multiple requests at a time. The SDK
 * implementation limits the number of requests to \ref GD_REQUESTS_MAX.
 * %Request creation means that specified DSI monitor is enabled, but data packets
 * are not available yet. Availability of this DSI is reported through 
 * notification function. If DSI subscription is valid, need to enable required 
 * DMIs using \ref sxm_gd_modify function.
 *
 * \param[in] dtype incoming packets type
 * \param[in] DSI A DSI to be monitored
 * \param[in] notification a pointer to the notification callback routine.
 * \param[in] maxau A max number of bytes in access unit to be handled
 * \param[in] count A max number of access units to be cached
 * \param[in] usercx a user context value supplied on the callback.
 * \param[out] handle a pointer to a \b ptr variable used to contain the
 *                    returned handle.
 *
 * \retval SXM_E_OK      %Request has been created
 * \retval SXM_E_BUSY    This DSI is already requested
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_INVAL   Invalid parameter (e.g. DSI out of range)
 * \retval SXM_E_STATE   Service in wrong state
 * \retval SXM_E_RESOURCE No more requests available
 * 
 ******************************************************************************/
int sxm_gd_request(SXM_GD_DATA_TYPE dtype, int DSI, int maxau, int count,
   SXMGDNotification notification, ptr usercx, ptr *handle)
{
    int rc = SXM_E_OK, empty = -1;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("(DSI: %u, maxau: %u, count: %u, notification: %p, "
        "usercx: %p, handle: %p)", DSI, maxau, count, notification,
        usercx, handle);

    if ((NULL == notification) || (NULL == handle)) {
        ERROR_API("NULL parameter");
        rc = SXM_E_FAULT;
    }
    else if (!IS_IN_RANGE(DSI, GD_DSI_MIN, GD_DSI_MAX)) {
        ERROR_API("Invalid DSI: %d", DSI);
        rc = SXM_E_INVAL;
    }
    else if ((dtype != SXM_GD_RAW_DATA_TYPE) && 
        (dtype != SXM_GD_SDTP_DATA_TYPE) && 
        (dtype != SXM_GD_XMAPP_DATA_TYPE)) {
        ERROR_API("Invalid dtype: %d", dtype);
        rc = SXM_E_INVAL;
    }
    else if (maxau < 0) {
        ERROR_API("Invalid maxau: %d", maxau);
        rc = SXM_E_INVAL;
    }
    else if (count < 0) {
        ERROR_API("Invalid count: %d", count);
        rc = SXM_E_INVAL;
    }
    else {
        int i;
        for (i = (GD_REQUESTS_MAX - 1); i >= 0; i--) {
            if (NULL == service->requests[i]) {
                empty = i;
            }
            else if (service->requests[i]->ds.dsis[0].dsi == DSI) {
                DEBUG_API("Request with DSI %d already created", DSI);
                rc = SXM_E_BUSY;
                break;
            }
        }
    }

    if ((rc == SXM_E_OK) && (empty == -1)) {
        ERROR_API("No vacant slot");
        rc = SXM_E_RESOURCE;
    } else if (rc == SXM_E_OK) {
        // allocating
        GDRequest *new_req = (GDRequest *)sxe_malloc(sizeof(GDRequest) + 
            sizeof(GDData) * ((uint)count) + 
            sizeof(byte) * ((uint)maxau) * ((uint)count));
        if (NULL != new_req) {
            int i;
            byte *bufptr;

            memset(new_req, 0, sizeof(GDRequest));
            new_req->blocks = (GDData *)(new_req + 1);
            bufptr = (byte *)(new_req->blocks + count);
            //assigning buffer space for blocks
            for (i = 0; i < count; i++) {
                new_req->blocks[i].buffer = bufptr;
                bufptr += maxau;
            }

            new_req->blksize = (uint)maxau;
            new_req->size = (uint)count;
            new_req->notification = notification;
            new_req->usercx = usercx;
            new_req->status.service = SXM_SERVICE_STOPPED;
            new_req->status.substate = SXM_SUBS_UNKNOWN;

            new_req->ds.debug_level = service->ds.debug_level;
            new_req->ds.complete = gd_complete_au;
            new_req->ds.dsis[0].dsi = (ushort)DSI;
            if (dtype == SXM_GD_SDTP_DATA_TYPE) {
                new_req->ds.maxau = (uint)maxau;
            }

            new_req->ds.status = &new_req->status;
            new_req->ds.substate_mutex = NULL;  // new_req->status.substate is not used outside of LLI, so no shared access on it
            new_req->ds.report = gd_report_up;
            new_req->ds.dsuser = new_req;
            sxm_snprintf(new_req->ds.service, sizeof(new_req->ds.service),
                "%s:%d", GD_SERVICE_NAME, DSI);

            service->requests[empty] = new_req;

            rc = sxm_lli_start(&new_req->ds, &new_req->lli, NULL, NULL);
            if (rc == SXM_E_OK)
                *handle = service->requests[empty];
            else {
                ERROR_API("LLI Start failed for %s (rc=%d)",
                          &new_req->ds.service[0], rc);
                service->requests[empty] = NULL;
                sxe_free(new_req);
            }
        }
        else {
            ERROR_API("Failed to allocate GDRequest");
            rc = SXM_E_NOMEM;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/***************************************************************************//**
 *
 * Modifies DMI list for created request
 * 
 * If DMI items in the list are not related to particular DSI, these DMI items are
 * silently ignored. It is possible to disable all DMIs using 0 as \a dmic and NULL
 * for a \a dmis
 *
 * \param[in] handle handle of request in collecting state.
 * \param[in] dmic number of DMI items in the list
 * \param[in] dmis a list of DMI items
 *
 * \retval SXM_E_OK      Operation successful
 * \retval SXM_E_BUSY    Collection request is not in active state
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_INVAL   Invalid parameter (e.g. dmic out of range)
 * \retval SXM_E_STATE   Service in wrong state
 *
 ******************************************************************************/
int sxm_gd_modify(ptr handle, int dmic, ushort *dmis)
{
    int rc;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("(handle: %p, dmic: %d, dmis: %p)", handle, dmic, dmis);

    if ((NULL == handle) || ((0 != dmic) && (NULL == dmis))) {
        ERROR_API("NULL parameter");
        rc = SXM_E_FAULT;
    }
    else if (!IS_IN_RANGE(dmic, 0, SXI_SP_MAX_DMI_CNT)) {
        ERROR_API("Invalid dmic: %d", dmic);
        rc = SXM_E_INVAL;
    }
    else
    {
        int i;
        rc = SXM_E_INVAL;
        for (i = 0; i < GD_REQUESTS_MAX; i++) {
            if ((NULL != service->requests[i]) && (service->requests[i] == handle)) {
                if (service->requests[i]->rstatus == GD_REQUEST_READY) {
                    ushort j, k;
                    BOOL found;

                    rc = SXM_E_OK;

                    for (j = 0; j < dmic; j++) {
                        found = FALSE;
                        for (k = 0; k < service->requests[i]->ds.dsis[0].dmi.dmic; k++) {
                            if (service->requests[i]->ds.dsis[0].dmi.dmis[k] == 
                                dmis[j]) {
                                found = TRUE;
                                break;
                            }
                        }

                        if (found == FALSE) {
                            rc = SXM_E_INVAL;
                            break;
                        }
                    }

                    if (rc != SXM_E_OK) {
                        break;
                    }

                    rc = sxm_lli_update(service->requests[i]->lli, 
                        service->requests[i]->ds.dsis[0].dsi, (ushort)dmic, dmis);
                    if (rc == SXM_E_NOENT) {
                        rc = SXM_E_INVAL;
                    }
                }
                else {
                    rc = SXM_E_BUSY;
                }

                break;
            }
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/***************************************************************************//**
 *
 * Returns number and list of DMIs for active request
 * 
 * This function provides list of DMIs for already created request, which is 
 * moved to active state. The active state is determined by the request 
 * notification callback with callback type \ref SXM_CALLBACK_SUBS.
 * If the request DSI subscription is available, this function provides 
 * a full list of DMIs for this DSI. It is also possible to get number of DMIs
 * only if parameter dmis will be set to NULL.
 *
 * \param[in] handle handle of request in collecting or extracting state.
 * \param[in,out] dmic a pointer to number of elements in dmis array or 0,
 *                          number of available DMIs is stored if dmis pointer
 *                          set to NULL
 * \param[out] dmis an array provided by a caller to store available DMIs.
 *
 * \retval SXM_E_OK      Operation successful
 * \retval SXM_E_BUSY    Collection request is not in collecting or extracting state
 * \retval SXM_E_FAULT   NULL pointer parameter
 * \retval SXM_E_INVAL   Invalid parameter
 * \retval SXM_E_STATE   Service in wrong state
 *
 ******************************************************************************/
int sxm_gd_get_dmis(ptr handle, int *dmic, ushort *dmis)
{
    int rc;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("(handle: %p, dmic: %p, dmis: %p)", handle, dmic, dmis);

    // checking input
    if ((NULL == handle) || (NULL == dmic)) {
        ERROR_API("NULL parameter");
        rc = SXM_E_FAULT;
    }
    else if ((NULL == dmis) && (*dmic > 0)) {
        ERROR_API("NULL return array poiniter (count=%d)", *dmic);
        rc = SXM_E_FAULT;
    }
    else if ((NULL != dmis) && (*dmic <= 0)) {
        ERROR_API("Invalid dmic: %d", dmic);
        rc = SXM_E_INVAL;
    }
    else {
        int i;
        rc = SXM_E_INVAL;
        for (i = 0; i < GD_REQUESTS_MAX; i++) {
            if ((NULL != service->requests[i]) && (service->requests[i] == handle)) {
                // found our request, checking state of 
                if ((service->requests[i]->rstatus == GD_REQUEST_READY) || 
                    (service->requests[i]->rstatus == GD_REQUEST_EXTRACTING)) {
                    if (NULL != dmis) {
                        *dmic = MIN(*dmic,
                            service->requests[i]->ds.dsis[0].dmi.dmic);
                        memcpy(dmis, &service->requests[i]->ds.dsis[0].dmi.dmis,
                            MIN(sizeof(ushort) * ((uint)(*dmic)), 
                            sizeof(service->requests[i]->ds.dsis[0].dmi.dmis)));
                    }
                    else {
                        *dmic = service->requests[i]->ds.dsis[0].dmi.dmic;
                    }
                    rc = SXM_E_OK;
                }
                else {
                    rc = SXM_E_BUSY;
                }
                break;
            }
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/***************************************************************************//**
 *
 * Removes a collection request, and all the data associated with it
 *
 * \param[in] handle the handle for the original request.
 *
 * \retval SXM_E_OK      %Request has been removed
 * \retval SXM_E_BUSY    Collection request is being extracted or 
 *                          function is called from the %request callback
 * \retval SXM_E_INVAL   Invalid parameter(s)
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_STATE   Service in wrong state
 *
 ******************************************************************************/
int sxm_gd_remove(ptr handle)
{
    int rc = SXM_E_INVAL, i;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("(handle: %p)", handle);

    if (handle == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        for (i = 0; i < GD_REQUESTS_MAX; i++) {
            if (handle == service->requests[i]) {
                if (service->requests[i]->rstatus == GD_REQUEST_EXTRACTING)
                    rc = SXM_E_BUSY;
                else {
                    rc = sxm_lli_stop(service->requests[i]->lli);
                    // deallocate memory if lli part is stopped
                    if ((rc == SXM_E_OK) || (rc == SXM_E_STATE)) {
                        sxe_free(service->requests[i]);
                        service->requests[i] = NULL;
                        rc = SXM_E_OK;
                    }
                    else {
                        ERROR_API("%s: LLI Stop failed (rc=%d)",
                            &service->requests[i]->ds.service[0], rc);
                    }
                }
                break;
            }
        }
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
 *
 * \retval SXM_E_OK     %Extraction has been started
 * \retval SXM_E_BUSY   %Request is being extracted
 * \retval SXM_E_NOENT  There are no packets to be extracted for this request
 * \retval SXM_E_STATE  Service in wrong state
 *
 ************************************************************************/
int sxm_gd_begin(ptr handle)
{
    int rc = SXM_E_INVAL, i;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("(handle: %p)", handle);

    for(i = 0; i < GD_REQUESTS_MAX; i++) {
        if (handle == service->requests[i]) {
            if (service->requests[i]->rstatus == GD_REQUEST_EXTRACTING) {
                rc = SXM_E_BUSY;
            }
            else if (!service->requests[i]->count) {
                rc = SXM_E_NOENT;
            }
            else {
                service->requests[i]->rstatus = GD_REQUEST_EXTRACTING;
                rc = SXM_E_OK;
            }
            break;
         }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/**********************************************************************//**
 *
 * Access unit payloads are extracted by this routine.
 *
 * Individual access units are returned by this routine starting from
 * the oldest available access unit. This function allows to get size of 
 * the block to be extracted in case if \a out is NULL but set \a size pointer.
 * It is also possible to skip the access unit (move to next
 * without extraction), just need to send \a out and \a size pointers 
 * as NULL. If \a size value is too small to store access unit payload,
 * value of size will be updated to buffer size and \ref SXM_E_RESOURCE error
 * will be returned.
 *
 * \param[in] handle the handle for the collection request.
 * \param[in, out] size a size of the buffer to store data.
 * \param[out] out a pointer to an application buffer where access unit
 *                     payload should be stored.
 *
 * \retval SXM_E_OK     Operation is successful
 * \retval SXM_E_BUSY   %Request not in extraction state
 * \retval SXM_E_FAULT  NULL parameter(s)
 * \retval SXM_E_INVAL  Wrong parameter
 * \retval SXM_E_NOENT  End of list
 * \retval SXM_E_STATE  Service in wrong state
 * \retval SXM_E_RESOURCE %Buffer \a size is too small to store the access unit
 *
 ************************************************************************/
int sxm_gd_extract(ptr handle, int *size, byte *out)
{
    int rc = SXM_E_INVAL, i;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("(handle: %p, size: %p, out: %p)", handle, size, out);

    for (i = 0; i < GD_REQUESTS_MAX; i++) {
        if (handle == service->requests[i]) {
            if (service->requests[i]->rstatus != GD_REQUEST_EXTRACTING) {
                rc = SXM_E_BUSY;
            }
            else if (0 == service->requests[i]->count) {
                rc = SXM_E_NOENT;
            }
            else if ((NULL == size) && (NULL == out)) {
                // just skipping the packet
                (void)gd_pop(service->requests[i], NULL, 0);
                rc = SXM_E_OK;
            }
            else if (NULL == size) {
                ERROR_API("size = NULL");
                rc = SXM_E_FAULT;
            }
            else if (NULL == out) {
                // returning size of the packet
                *size = 
                    service->requests[i]->blocks[service->requests[i]->readidx].pl;
                rc = SXM_E_OK;
            }
            else {
                *size = gd_pop(service->requests[i], out, *size);
                if (*size == -1) {
                    *size = 
                        service->requests[i]->blocks[
                            service->requests[i]->readidx].pl;
                    rc = SXM_E_RESOURCE;
                }
                else {
                    rc = SXM_E_OK;
                }
            }
            break;
         }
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
int sxm_gd_end(ptr handle)
{
    int rc = SXM_E_INVAL, i;

    LOCK(apimutex);

    if (status.service != SXM_SERVICE_OK) {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("(handle: %p)", handle);

    for (i = 0; i < GD_REQUESTS_MAX; i++) {
        if (handle == service->requests[i]) {
            if (service->requests[i]->rstatus != GD_REQUEST_EXTRACTING) {
                rc = SXM_E_BUSY;
            }
            else {
                service->requests[i]->rstatus = GD_REQUEST_READY;
                rc = SXM_E_OK;
            }
            break;
         }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * The debug interface allows the application to change the logging level on the 
 * Generic %Data service once it has been initialized.
 *
 * \param[in]           debugLevel  %Level of debugging desired.
 *
 * \retval SXM_E_OK     set debug successful
 * \retval SXM_E_STATE  if service is not running
 *
 ********************************************************************************/
int sxm_gd_set_debug(int debugLevel)
{
    int rc;

    LOCK(apimutex);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        int i;
        service->ds.debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel: 0x%x", debugLevel);
        for (i = 0; i < GD_REQUESTS_MAX; i++) {
            if (service->requests[i])
                service->requests[i]->ds.debug_level = (uint)debugLevel;
        }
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
int sxm_gd_get_debug(int *pDebugLevel)
{
    int rc;

    LOCK(apimutex);

    if (SXM_SERVICE_OK != status.service)
    {
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    ENTER_API("(pDebugLevel: %p)", pDebugLevel);

    if (NULL == pDebugLevel)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        *pDebugLevel = (int)(service->ds.debug_level);
        DEBUG_API("debugLevel: 0x%x", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutex);

    return rc;
}

static void gd_report_up(int type, int param, ptr dsuser) {
    int i;

    CALLB_API("(type: %d, param: %d, dsuser: %p)", type, param, dsuser);

    // looking for request in our list
    for (i = 0; i < GD_REQUESTS_MAX; i++)
        if ((service->requests[i]) && (service->requests[i] == dsuser)) {
            // found our request
            if ((type == SXM_CALLBACK_SUBS) && 
                ((param == SXM_SUBS_FULL) || (param == SXM_SUBS_PARTIAL)) && 
                (service->requests[i]->rstatus == GD_REQUEST_INITIAL)) {
                // need to change request state to show its operational
                service->requests[i]->rstatus = GD_REQUEST_READY;
            }
            service->requests[i]->notification(service->requests[i], type, param, 0,
                                               service->requests[i]->usercx);
            break;
        }
}

static void gd_complete_au(byte *data, int pl, ptr dsuser)
{
    int i;

    if (status.service != SXM_SERVICE_OK) {
        return;
    }

    ENTER_PKT("(data: %p, pl: %d, dsuser: %p)", data, pl, dsuser);

    for (i = 0; i < GD_REQUESTS_MAX; i++) {
        if ((service->requests[i] == dsuser) &&
            (service->requests[i]->rstatus == GD_REQUEST_READY)) {
            // checking if packet fits requested size
            if ((uint)pl > service->requests[i]->blksize) {
                ERROR_PKT("%s: Overflow, block of size %d is too large (max %u)",
                          &service->requests[i]->ds.service[0],
                          pl, service->requests[i]->blksize);
            }
            else {
                gd_push(service->requests[i], pl, data);
                service->requests[i]->notification(
                    service->requests[i], SXM_CALLBACK_GD_DATA, pl, 
                    (int)(service->requests[i]->count), service->requests[i]->usercx);
            }

            break;
        }
    }

    LEAVE_PKT("");
    return;
}

static void gd_push(GDRequest *request, int pl, byte *data)
{
    ENTER_PKT("(request: %p, pl: %d, data: %p)",
        request, pl, data);

    memcpy(request->blocks[request->writeidx].buffer, data, (size_t)pl);
    request->blocks[request->writeidx].pl = pl;

    DEBUG_PKT("Writing to block %u", request->writeidx);

    request->writeidx++;
    // if write happened at the end of buffer, returning to 0
    if (request->writeidx == request->size)
        request->writeidx = 0;

    DEBUG_PKT("Updating writeidx to %u", request->writeidx);

    // if buffer is full...
    if (request->count == request->size) {
        request->readidx++;
        if (request->readidx == request->size)
            request->readidx = 0;

        DEBUG_PKT("Updating readidx to %u", request->readidx);
    }
    else
        request->count++;

    LEAVE_PKT("");
    return;
}

static int gd_pop(GDRequest *request, byte *data, int bufsize)
{
    int rc = 0;

    ENTER_EXT("(request: %p, data: %p, bufsize: %d)", request, data, bufsize);

    if ((NULL != data) && (bufsize < request->blocks[request->readidx].pl)) {
        ERROR_EXT("%s: Buffer is too small", &request->ds.service[0]);
        rc = -1;
    }
    else {
        if (NULL != data) {
            // if destination buffer exists
            memcpy(data, request->blocks[request->readidx].buffer,
                (size_t)request->blocks[request->readidx].pl);
            rc = request->blocks[request->readidx].pl;
        }

        request->readidx++;
        if (request->readidx == request->size)
            request->readidx = 0;
        request->count--;
    }

    LEAVE_EXT("(%d)", rc);

    return rc;
}
