/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
*
* \file sxm_pts.c
* \author Gromazin Oleg
* \date 01/10/2018
*
* Implementation of the SXM SDK for Product Transmission Service.
*
******************************************************************************/

#include <sxm_build.h>
#if SXM_USE_FISHMAP

#define DEBUG_TAG ((NULL != service) ? service->ds.service : "pts")

#include "sxm_pts_internal.h"
#include "sxm_pts_fix.h"

/* Array with pointers for all services based on PTS protocol */
static PTSService *pts_services[PTS_MAX_SERVICES_COUNT] = { NULL };

/* API mutexes for all services based on PTS protocol */
static SXMMutex_t apimutexes[PTS_MAX_SERVICES_COUNT] = {
#define SXM_STATIC_INIT_VALUE SXM_PAL_MUTEX_INITIALIZER
#define SXM_STATIC_INIT_COUNT PTS_MAX_SERVICES_COUNT
#include "util/sxm_static_init.h"
};

#define PTS_ALIGN(x) ALIGN_INT64(x)

/** Forward declaration */
static int pts_save_data(SXMIOStat *pStat, void *pArg);

/***************************************************************************//**
*
* This function calls the defined callback function for the function sxm_pts_start.
* The module-level callback is described in the "Error Detection and Reporting" section
* of the SX-9845-0340 Introduction Design Guide.
*
* \param[in] type      Item passed to the callback function.
* \param[in] param     Item passed to the callback function.
* \param[in] dsuser    Optional, not used here.
*
********************************************************************************/
static void sxm_pts_report_up(int type, int param, ptr dsuser)
{
    PTSService *service = (PTSService*)dsuser;

    CALLB_API("type: %d, param: %d, dsuser: %p", type, param, dsuser);

    service->callback(type, param);

    return;
}

/***************************************************************************//**
*
* Start the PTS service
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
*
* \param[in] isCFileUsed   If this flag is FALSE, then service doesn't
*                          use CFile and so doesn't save received broadcast 
*                          data over the service restarts. If flag is TRUE, 
*                          then service uses CFile and saves data over power cycles
*
* \param[in] callback   A callback function defined by the OEM developer
*                       to be called when the service needs to report some
*                       information after a successful start.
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
int sxm_pts_start(PTSDescription *serviceDesc,
                  BOOL isCFileUsed,
                  void(*callback)(int, int),
                  int debugLevel)
{
    int rc = SXM_E_OK;
    int serv_dsi;
    UINT8 i;
    SXMStatus sxe_status;
    PTSService *service = NULL;

    LOCK(apimutexes[serviceDesc->id]);

    service = pts_services[serviceDesc->id];

    ENTER_START_API(debugLevel,
                    "serviceDesc: %p, callback: %p, debugLevel: 0x%x",
                    serviceDesc, callback, debugLevel);

    if ((service != NULL) && (service->status.service != SXM_SERVICE_STOPPED))
    {
        ERROR_API("Already started");
        UNLOCK(apimutexes[serviceDesc->id]);
        LEAVE_START_API(debugLevel, "%s",
                        sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    if (callback == NULL)
    {
        ERROR_API("NULL callback");
        UNLOCK(apimutexes[serviceDesc->id]);
        LEAVE_START_API(debugLevel, "%s",
                        sxm_sdk_format_result(SXM_E_FAULT));
        return SXM_E_FAULT;
    }

    // the SDK must be OK, otherwise return "state" error
    sxm_sdk_status(&sxe_status);
    if (sxe_status.service != SXM_SERVICE_OK)
    {
        ERROR_API("SDK not started");
        UNLOCK(apimutexes[serviceDesc->id]);
        LEAVE_START_API(debugLevel, "%s",
                        sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    // the SXi Link must be OK, otherwise return "state" error
    sxm_sxi_status(&sxe_status);
    if (sxe_status.service != SXM_SERVICE_OK)
    {
        ERROR_API("SXI (link) not started");
        UNLOCK(apimutexes[serviceDesc->id]);
        LEAVE_START_API(debugLevel, "%s",
                        sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    if (serviceDesc->id >= PTS_MAX_SERVICES_COUNT) {
        ERROR_API("Invalid Service ID (%d) > max (%u)",
                  serviceDesc->id, PTS_MAX_SERVICES_COUNT - 1);
        UNLOCK(apimutexes[serviceDesc->id]);
        LEAVE_START_API(debugLevel, "%s",
                        sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    service = (PTSService*)sxe_calloc(1, sizeof(PTSService));
    if (service == NULL)
    {
        ERROR_PAL("PTSService allocation failed");
        UNLOCK(apimutexes[serviceDesc->id]);
        LEAVE_START_API(debugLevel, "%s",
                        sxm_sdk_format_result(SXM_E_NOMEM));
        return SXM_E_NOMEM;
    }

    service->description = serviceDesc;
    pts_services[serviceDesc->id] = service;

    service->ds.debug_level = (uint)debugLevel;

    rc = sxm_result_from_pal_result(sxm_mutex_init(&service->service_mutex,
                                                   SXM_MUTEX_TYPE_REGULAR));
    if (rc != SXM_E_OK)
    {
        ERROR_PAL("Mutex init failed (%s)", sxm_sdk_format_result(rc));
        sxe_free(service);
        pts_services[serviceDesc->id] = NULL;
        UNLOCK(apimutexes[serviceDesc->id]);
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
        return rc;
    }

    service->status = (SXMStatus) { SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN };
    service->ds.status = &service->status;
    service->ds.substate_mutex = &apimutexes[serviceDesc->id];
    service->callback = callback;

    //  create the wxma service object
    service->ds.maxau = MAX(serviceDesc->pts_service_max_size_uau,
                            serviceDesc->pts_service_max_size_dau);
    service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
    service->ds.report = &sxm_pts_report_up;
    service->ds.complete = &sxm_pts_complete_au;
    service->ds.iom.pFunc = &pts_save_data;
    service->ds.iom.pArg = (ptr)service;
    service->ds.dsuser = (ptr)service;
    service->ds.queue_callback = &sxm_pts_queue_callback;
    service->cycle_use = isCFileUsed;
    serv_dsi = 0;
    for (i = 0; i < SXM_LLI_DATA_SERVICE_DSI_COUNT; i++) {
        if (serviceDesc->pts_service_dsi[i] != 0) {
            service->ds.dsis[serv_dsi].dsi = serviceDesc->pts_service_dsi[i];
            BITSALL(service->ds.dsis[serv_dsi].filter);
            serv_dsi++;
        }
    }
    strcpy(service->ds.service, serviceDesc->pts_service_name);

    //validate and open data files
    rc = sxm_pts_protocol_start(service);
    if (rc != SXM_E_OK)
    {
        ERROR_API("Protocol start failed (%s)", sxm_sdk_format_result(rc));
        sxm_mutex_destroy(&service->service_mutex);
        sxe_free(service);
        pts_services[serviceDesc->id] = NULL;
        UNLOCK(apimutexes[serviceDesc->id]);
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
        return rc;
    }

    //start decoding service
    rc = sxm_pts_lli_start(service);
    if (rc != SXM_E_OK)
    {
        ERROR_LLI("LLI start failed (%s)", sxm_sdk_format_result(rc));
        sxm_pts_protocol_stop(service);
        sxm_mutex_destroy(&service->service_mutex);
        sxe_free(service);
        pts_services[serviceDesc->id] = NULL;
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutexes[serviceDesc->id]);
    return rc;
}

/***************************************************************************//**
*
* This function removes the engine-cycle files.
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
*
* \retval SXM_E_OK     Request accepted.
* \retval SXM_E_STATE  Service is active.
* \retval SXM_E_NOENT  Cycle file does not exist
*
* \note  If the service is inactive, the cycle files is removed if it exists.
*
********************************************************************************/
int sxm_pts_cfile_clean(PTSDescription *serviceDesc) {
    int rc = SXM_E_OK;
    PTSService *service;

    LOCK(apimutexes[serviceDesc->id]);

    service = pts_services[serviceDesc->id];

    ENTER_API("serviceDesc: %p", serviceDesc);

    // service must be inactive, otherwise return "state" error
    if ((service != NULL) && (service->status.service != SXM_SERVICE_STOPPED)) {
        rc = SXM_E_STATE;
    }
    else {
        char name[SXE_FILE_PATH_MAX_SIZE];
        int local_rc;

        sxm_sprintf(name, "%s_pu", serviceDesc->pts_cfile_name);
        local_rc = sxm_file_remove('T', serviceDesc->pts_service_name, name);
        if (local_rc == -1) {
            rc = SXM_E_NOENT;
        }
        else {
            rc = SXM_E_OK;
        }

        sxm_sprintf(name, "%s_pu_n", serviceDesc->pts_cfile_name);
        local_rc = sxm_file_remove('T', serviceDesc->pts_service_name, name);
        if ((local_rc == -1) || (rc == SXM_E_NOENT)) {
            rc = SXM_E_NOENT;
        }
        else {
            rc = SXM_E_OK;
        }

        sxm_sprintf(name, "%s_pd", serviceDesc->pts_cfile_name);
        local_rc = sxm_file_remove('T', serviceDesc->pts_service_name, name);
        if ((local_rc == -1) || (rc == SXM_E_NOENT)) {
            rc = SXM_E_NOENT;
        }
        else {
            rc = SXM_E_OK;
        }

        sxm_sprintf(name, "%s_pd_n", serviceDesc->pts_cfile_name);
        local_rc = sxm_file_remove('T', serviceDesc->pts_service_name, name);
        if ((local_rc == -1) || (rc == SXM_E_NOENT)) {
            rc = SXM_E_NOENT;
        }
        else {
            rc = SXM_E_OK;
        }

    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutexes[serviceDesc->id]);
    return rc;
}

/***************************************************************************//**
* This function passes the current state and subscription status of the service
* to the OEM developer.
*
* First validate the provided pointer. If it is good then populate it with the
* current status information. Possible values are shown in sxm_common.h
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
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
int sxm_pts_status(PTSDescription *serviceDesc, SXMStatus *pStatus)
{
    int rc = SXM_E_FAULT;
    PTSService *service;

    LOCK(apimutexes[serviceDesc->id]);

    service = pts_services[serviceDesc->id];

    if (pStatus)
    {
        if (service != NULL)
            *pStatus = service->status;
        else
            *pStatus = (SXMStatus) { SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN };
        rc = SXM_E_OK;
    }

    UNLOCK(apimutexes[serviceDesc->id]);
    return rc;
}

/***************************************************************************//**
* This function stops the PTS service and release resources.
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
*
* The stop routine terminates the service. An unrecoverable SXe service
* event has occurred when calling the sxm_pts_stop function when either
* the return status code of SXM_E_STATE or SXM_E_FAULT is returned with that
* status.service being SXM_SERVICE_OK. In this event, the application
* developer shall reset the SXe system so that the service(s) and the
* supporting framework can be reinitialized to a pristine condition.
*
* \retval SXM_E_OK     Service stopped successfully.
* \retval SXM_E_STATE  Service is not started.
* \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
*
* \note Calling sxm_pts_stop() causes received pts products to be stored
*       in NVM using the pts service cfiles. This allows persistent storage
*       of pts products over vehicle power cycles. This gives the potential
*       for reduced latency of data availability. When the ptsdata service
*       is subsequently started and a pts product request
*       is made, valid, previously stored pts products will be sent to the
*       application immediately.
*
******************************************************************************/
int sxm_pts_stop(PTSDescription *serviceDesc)
{
    PTSService *service;
    int rc;
    uint debugLevel;

    LOCK(apimutexes[serviceDesc->id]);

    service = pts_services[serviceDesc->id];
    debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    ENTER_API("serviceDesc: %p", serviceDesc);

    if (service == NULL) {
        rc = SXM_E_STATE;
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
        UNLOCK(apimutexes[serviceDesc->id]);
        return rc;
    }

    if (service->status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        service->status.service = SXM_SERVICE_STOPPING;
        UNLOCK(apimutexes[serviceDesc->id]);
        rc = sxm_pts_lli_stop(service);
        LOCK(apimutexes[serviceDesc->id]);
        if (rc == SXM_E_OK)
        {
            byte i;
            sxm_pts_protocol_stop(service);

            sxm_mutex_destroy(&service->service_mutex);

            for (i = 0; i < PTS_MAX_REQUESTS; i++)
            {
                if (service->requests[i] != NULL)
                {
                    sxe_free(service->requests[i]);
                    service->requests[i] = NULL;
                }
            }

            sxe_free(service);

            service = NULL;
            pts_services[serviceDesc->id] = NULL;

            // service is stopped
        }
        else
        {
            service->status.service = SXM_SERVICE_OK;
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutexes[serviceDesc->id]);
    return rc;
}

/***************************************************************************//**
* This function change the debug level.
*
* This function can be used to aid in debugging by setting the desired
* debug level for the service. This will enable Trace information.
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
*
* \param[in] debugLevel    Level of debugging desired.
*
* \retval SXM_E_OK     The debug level has been changed.
* \retval SXM_E_STATE  Service is not running.
*
* \note The debug interface allows the application to change the logging level
*       on the pts module once it has been initialized. The new value
*       is echoed at the TRACE level, but only after it has been set.
*
******************************************************************************/
int sxm_pts_set_debug(PTSDescription *serviceDesc, int debugLevel)
{
    int rc;
    PTSService *service;

    LOCK(apimutexes[serviceDesc->id]);

    service = pts_services[serviceDesc->id];

    if ((service == NULL) || (SXM_SERVICE_OK != service->status.service))
    {
        rc = SXM_E_STATE;
    }
    else
    {
        service->ds.debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel=%d", debugLevel);
        rc = SXM_E_OK;
    }

    UNLOCK(apimutexes[serviceDesc->id]);
    return rc;
}

/***************************************************************************//**
* This function reports the debug level for the service.
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
*
* \param[out] pDebugLevel  Caller-provided pointer for the returned debug level.
*
* \retval SXM_E_OK     Debug Level found.
* \retval SXM_E_STATE  Service is not running.
* \retval SXM_E_FAULT  Caller-provided pointer is NULL.
*
******************************************************************************/
int sxm_pts_get_debug(PTSDescription *serviceDesc, int *pDebugLevel)
{
    int rc;
    int serviceNum = serviceDesc->id;
    PTSService *service;

    LOCK(apimutexes[serviceNum]);

    service = pts_services[serviceNum];

    ENTER_API("serviceDesc: %p, pDebugLevel: %p", serviceDesc, pDebugLevel);

    if ((service == NULL) || (SXM_SERVICE_OK != service->status.service))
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

    UNLOCK(apimutexes[serviceNum]);
    return rc;
}

/***************************************************************************//**
* The routine flushes any cached pts service data required to be persisted over
* power-cycles to the persisted file system such as non-volatile memory (NVM).
*
* \param[in,out] pStat the I/O statistics to update
* \param[in] pArg the callback argument (in this case - pts service object)
*
* \retval  SXM_E_OK     Data has been written to file system successfully.
* \retval  SXM_E_STATE  Service data not available
* \retval  SXM_E_PIPE   Error writing service data to file system
* \retval  SXM_E_FAULT  pArg is NULL
*
********************************************************************************/
static int pts_save_data(SXMIOStat *pStat, void *pArg)
{
    int rc;
    PTSService *service = (PTSService*)pArg;

    ENTER_LLI("pStat: %p, pArg: %p", pStat, pArg);

    if (service == NULL) {
        ERROR_LLI("invalid call pts_save_data");
        rc = SXM_E_FAULT;
        LEAVE_LLI("%s", sxm_sdk_format_result(rc));
        return rc;
    }
    LOCK(apimutexes[service->description->id]);

    // check service state 
    if (service->status.service != SXM_SERVICE_OK)
    {
        ERROR_LLI("service unavailable");
        rc = SXM_E_STATE;
    }
    else
    {
        rc = SXM_E_OK;
        LOCK(service->service_mutex);
        if (pts_cfile_save(service,
                           service->cycles.cycle_pu,
                           service->cycles.croot_pu,
                           &service->data_buffer_pu,
                           pStat) < 0) {
            rc = SXM_E_PIPE;
        }

        if (pts_cfile_save(service,
                           service->cycles.cycle_pu_n,
                           service->cycles.croot_pu_n,
                           &service->data_buffer_pu_n,
                           pStat) < 0) {
            rc = SXM_E_PIPE;
        }

        if (pts_cfile_save(service,
                           service->cycles.cycle_pd,
                           service->cycles.croot_pd,
                           &service->data_buffer_pd,
                           pStat) < 0) {
            rc = SXM_E_PIPE;
        }

        if (pts_cfile_save(service,
                           service->cycles.cycle_pd_n,
                           service->cycles.croot_pd_n,
                           &service->data_buffer_pd_n,
                           pStat) < 0) {
            rc = SXM_E_PIPE;
        }
        UNLOCK(service->service_mutex);
    }

    LEAVE_LLI("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutexes[service->description->id]);
    return rc;
}

/***************************************************************************//**
* The routine Ensure mbr region is valid.
*
* \param[in] mbr Pointer to the MBR object to be validated
*
* \retval SXM_E_OK      MBR is valid
* \retval SXM_E_INVAL   MBR is invalid
*
********************************************************************************/
static int validate_mbr(SXMMBR *mbr)
{
    if (mbr->ll.lon >= mbr->ur.lon ||
        mbr->ll.lat >= mbr->ur.lat)
    {
        return SXM_E_INVAL;
    }
    return SXM_E_OK;
}

/***************************************************************************//**
* Request one or more pts products
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
*
* \param[in] mbr A pointer to a Map Rectangle SXMMBR over which data are collected.
* \param[in] bits Pointer to product set bit map SXMPTSPset.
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
* \note The PTS services support multiple collection requests
*       at a time. A collection request operates over a Map Bounding Rectangle
*       (MBR), and a list (bitmap) of Products.
*       The bit settings in the bits variable are not checked against the
*       current list of known products. This allows the application to request
*       products that are added to the service after the library has been
*       delivered. It also allows the application to set all the bits in bits
*       and thereby receive any and all products for which it is currently
*       authorized.
*
******************************************************************************/

int sxm_pts_request(PTSDescription *serviceDesc,
                    SXMMBR *mbr,
                    SXMPTSPset *bits,
                    void(*callback)(ptr, UINT16, ptr),
                    ptr cx,
                    ptr *res)
{
    int serviceNum = serviceDesc->id;
    PTSRequest *ret;
    int i, rc = SXM_E_OK;
    PTSService *service;

    LOCK(apimutexes[serviceNum]);

    service = pts_services[serviceNum];

    ENTER_API("serviceDesc: %p, mbr: %p, bits: %p, callback: %p, cx: %p, res: %p",
              serviceDesc, mbr, bits, callback, cx, res);

    if ((service == NULL) || (SXM_SERVICE_OK != service->status.service))
    {
        rc = SXM_E_STATE;
    }
    else if ((mbr == NULL) || (bits == NULL) || (callback == NULL) || (res == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if (validate_mbr(mbr) != SXM_E_OK)
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        LOCK(service->service_mutex);

        for (i = 0; i < PTS_MAX_REQUESTS; i++)
        {
            if (service->requests[i] == NULL)
            {
                break;
            }
        }

        if (i == PTS_MAX_REQUESTS)
        {
            rc = SXM_E_BUSY;
        }
        else
        {
            ret = (PTSRequest *)sxe_calloc(1, sizeof(PTSRequest));
            if (!ret)
            {
                rc = SXM_E_NOMEM;
            }
            else
            {
                UINT32 prod;
                memcpy(&ret->mbr, mbr, sizeof(SXMMBR));
                memcpy(&ret->pset, bits, sizeof(SXMPTSPset));
                ret->callback = callback;
                ret->cx = cx;
                ret->initial = 1;
                *res = ret;
                service->requests[i] = ret;
                for (prod = 0; prod < PTS_NUM_PRODUCT_IDS; prod++) {
                    if (BITP(ret->pset.pset, prod)) {
                        service->product_request_map[prod]++;
                    }
                }
                //Send event to force evaluation of request against 
                //previously received fishmap products
                sxm_lli_send_event(service->lli, &service, PTS_SEND_PRODUCT_EVENT, sizeof(ptr));
            }
        }
        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutexes[serviceNum]);
    return rc;
}

/***************************************************************************//**
* Update the collection MBR and/or product set of a previous product request.
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
*
* \param[in] res Resource handle from original request.
* \param[in] mbr The new MBR SXMMBR for the collection, or NULL.
* \param[in] bits The new product set bit SXMPTSPset for collection, or NULL.
*
* \retval SXM_E_OK      Request has been modified
* \retval SXM_E_FAULT   NULL parameter
* \retval SXM_E_INVAL   Invalid parameter(s)
* \retval SXM_E_STATE   Service in wrong state
* \retval SXM_E_BUSY    Request is using and can not be modify
*
* \note If either mbr or bits are NULL, the old values are retained.
*       For bits, the new values completely replace the old collection values,
*       this is not an 'OR' operation to merge new data. Products which was
*       removed from request didn't will removed immediately,
*       but only if no memory for new product
*
******************************************************************************/
int sxm_pts_modify(PTSDescription *serviceDesc, ptr res, SXMMBR *mbr, SXMPTSPset *bits)
{
    PTSRequest *req = (PTSRequest *)res;
    int i, rc = SXM_E_INVAL;
    PTSService *service;

    LOCK(apimutexes[serviceDesc->id]);

    service = pts_services[serviceDesc->id];

    ENTER_API("serviceDesc: %p, res: %p, mbr: %p, bits: %p",
              serviceDesc, res, mbr, bits);

    if ((service == NULL) || (service->status.service != SXM_SERVICE_OK))
    {
        rc = SXM_E_STATE;
    }
    else if (!res)
    {
        rc = SXM_E_FAULT;
    }
    else if ((mbr != NULL) && (validate_mbr(mbr) != SXM_E_OK))
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        LOCK(service->service_mutex);

        for (i = 0; i < PTS_MAX_REQUESTS; i++)
        {
            if (service->requests[i] == req)
            {
                if ((service->requests[i]->flags & (uint)(PTS_REQUEST_FLAG_IN_USE)) != 0) {
                    rc = SXM_E_BUSY;
                    break;
                }

                if (mbr)
                {
                    memcpy(&req->mbr, mbr, sizeof(SXMMBR));
                }

                if (bits)
                {
                    UINT32 prod;
                    for (prod = 0; prod <  PTS_NUM_PRODUCT_IDS; prod++) {
                        if (BITP(req->pset.pset, prod)) {
                            service->product_request_map[prod]--;
                        }
                        if (BITP(bits->pset, prod)) {
                            service->product_request_map[prod]++;
                        }
                    }
                    memcpy(&req->pset, bits, sizeof(SXMPTSPset));
                }
                req->initial = 1;

                //Send event to force evaluation of request against 
                //previously received fishmap products
                sxm_lli_send_event(service->lli, &service, PTS_SEND_PRODUCT_EVENT, sizeof(ptr));

                rc = SXM_E_OK;
                break;
            }
        }

        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutexes[serviceDesc->id]);
    return rc;
}

/***************************************************************************//**
* Removes a previous pts product request.
*
* The remove routine will remove a collection request. Products which was
* removed from request didn't will removed immediately,
* but only if no memory for new product.
* Once the request has been removed, the handle should not be used
* on any subsequent calls.
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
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
int sxm_pts_remove(PTSDescription *serviceDesc, ptr res)
{
    PTSRequest *req = (PTSRequest *)res;
    int i, rc = SXM_E_INVAL;
    PTSService *service;

    LOCK(apimutexes[serviceDesc->id]);

    service = pts_services[serviceDesc->id];

    ENTER_API("serviceDesc: %p, res: %p", serviceDesc, res);

    if ((service == NULL) || (service->status.service != SXM_SERVICE_OK))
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

        for (i = 0; i < PTS_MAX_REQUESTS; i++)
        {
            if (service->requests[i] == req)
            {
                UINT32 prod;
                if ((service->requests[i]->flags & (uint)(PTS_REQUEST_FLAG_IN_USE)) != 0) {
                    rc = SXM_E_BUSY;
                    break;
                }

                for (prod = 0; prod <  PTS_NUM_PRODUCT_IDS; prod++) {
                    if (BITP(req->pset.pset, prod)) {
                        service->product_request_map[prod]--;
                    }
                }
                service->requests[i] = NULL;
                sxe_free(req);

                rc = SXM_E_OK;
                break;
            }
        }

        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));

    UNLOCK(apimutexes[serviceDesc->id]);
    return rc;
}

/***************************************************************************//**
* Request of retransmission time callback(time of getting AU with aucnt = autot - 1
* for requested product
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
*
* \param[in] retransmit_callback callback which call when service get AU with aucnt = autot - 1.
* \param[in] cbd Pointer to user data which put in callback.
*
* \retval SXM_E_OK      Request has been created
* \retval SXM_E_FAULT   NULL parameter
* \retval SXM_E_STATE   Service in wrong state
*
******************************************************************************/
int sxm_pts_request_retransmission_time(PTSDescription *serviceDesc,
                                        void(*retransmit_callback)(int, SXMTime, void*),
                                        void *cbd) {
    int serviceNum = serviceDesc->id;
    int rc = SXM_E_OK;
    PTSService *service;

    LOCK(apimutexes[serviceNum]);

    service = pts_services[serviceNum];

    ENTER_API("serviceDesc: %p, retransmit_callback: %p, cbd: %p",
              serviceDesc, retransmit_callback, cbd);

    if ((service == NULL) || (SXM_SERVICE_OK != service->status.service))
    {
        rc = SXM_E_STATE;
    }
    else
    {
        LOCK(service->service_mutex);
        service->retransmit_callback = retransmit_callback;
        service->ret_clb_data = cbd;
        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutexes[serviceNum]);
    return rc;
}

/***************************************************************************//**
* Extract of retransmission time callback(time of getting AU with aucnt = autot - 1
* for requested product
*
* \param[in] serviceDesc            Dedcription of a specific PTS service.
*
* \param[in] productID              product ID.
* \param[out] retransmitStartTime   time of AU with aucnt=0
*
* \retval SXM_E_OK      Request has been created
* \retval SXM_E_FAULT   NULL parameter
* \retval SXM_E_STATE   Service in wrong state
*
******************************************************************************/
int sxm_pts_extract_retransmission_time(PTSDescription *serviceDesc,
                                        UINT16 productID,
                                        SXMTime *retransmitStartTime) {
    int serviceNum = serviceDesc->id;
    int rc = SXM_E_OK;
    PTSService *service;

    LOCK(apimutexes[serviceNum]);

    service = pts_services[serviceNum];

    ENTER_API("serviceDesc: %p, productID: %D, retransmitStartTime: %p",
              serviceDesc, productID, retransmitStartTime);

    if ((service == NULL) || (SXM_SERVICE_OK != service->status.service))
    {
        rc = SXM_E_STATE;
    }
    else if (retransmitStartTime == NULL) {
        rc = SXM_E_FAULT;
    }
    else
    {
        SXMTime_t time;

        LOCK(service->service_mutex);
        time = service->productRetransmitStartTimes[productID];
        UNLOCK(service->service_mutex);
        
        if (time != 0) {
            sxm_time_decode(time, retransmitStartTime);
        }
        else {
            memset(retransmitStartTime, 0, sizeof(SXMTime));
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutexes[serviceNum]);
    return rc;
}

/***************************************************************************//**
* Extract information about update(product id and count of update data block).
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
*
* \param[in] product_id    Product id
*
* \param[in] request       Pointer to request
*
* \param[out] info Info about current update/
*
* \retval SXM_E_OK      Request has been removed
* \retval SXM_E_FAULT   NULL parameter
* \retval SXM_E_INVAL   Invalid cookie
*
******************************************************************************/
int sxm_pts_extract_information(PTSDescription *serviceDesc,
                                UINT16 product_id,
                                ptr request,
                                SXMPTSInformationOfExtract *info) {
    UINT32 i;
    int rc = SXM_E_OK;

    PTSService *service;

    LOCK(apimutexes[serviceDesc->id]);

    service = pts_services[serviceDesc->id];

    ENTER_API("serviceDesc: %p, product_id: %d, request: %p, info: %p",
              serviceDesc, product_id, request, info);

    if ((info == NULL) || (request == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if ((service == NULL) || (SXM_SERVICE_OK != service->status.service))
    {
        rc = SXM_E_STATE;
    }
    else {
        UINT16 product_index;

        LOCK(service->service_mutex);

        info->extractCount = 0;
        info->productId = product_id;

        if (!BITP(service->product_index_map->productIdMap.pset, product_id)) {
            rc = SXM_E_INVAL;
        }
        else {
            PTSRequest *req = (PTSRequest*)request;

            product_index = service->product_index_map->productIdIndexes[product_id];

            if ((service->references_pd[product_index].link_to_description != SXM_PTS_LINK_INVAL) &&
                (service->references_pu[product_index].link_to_update != SXM_PTS_LINK_INVAL)) {
                info->productType = service->references_pd[product_index].type;
                for (i = 0; i < service->references_pu[product_index].autot; i++) {
                    PTSPUPayloadLink link;
                    if (sxm_fragged_buffer_read_shift(service->data_buffer_pu.buffer,
                        service->references_pu[product_index].link_to_update,
                        (UINT32)sizeof(PTSPUPayloadLink) * i,
                        (UINT32)sizeof(PTSPUPayloadLink),
                        (byte *)&link) == sizeof(PTSPUPayloadLink)) {
                        if (sxm_mbr_intersects(&link.mbr, &req->mbr)) {
                            info->extractCount++;
                        }
                    }
                }
                info->productType = service->references_pd[product_index].type;
            }
        }
        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutexes[serviceDesc->id]);
    return rc;
}

static UINT32 pts_contour_au_extract_size(PTSPUPayloadLink *link) {

    UINT32 size = MAX((UINT32)(link->points_count * sizeof(SXMPoint)) +
                        (UINT32)(link->contour_count * sizeof(SXMPTSContour)) +
                        (UINT32)sizeof(SXMPTSContourData),
                      link->data_size) + 70U;

    size = (UINT32)((size + sizeof(size_t) - 1) / sizeof(size_t)) * (UINT32)sizeof(size_t);

    return size;
}

static UINT32 pts_recommendation_au_extract_size(PTSPUPayloadLink *link) {

    UINT32 size = MAX((UINT32)(link->points_count * sizeof(SXMPoint)) +
                        (UINT32)(link->contour_count * sizeof(SXMPTSPolygon)) +
                        (UINT32)sizeof(SXMPTSRecommendationData),
                      link->data_size) + 70U;

    size = (UINT32)((size + sizeof(size_t) - 1) / sizeof(size_t)) * (UINT32)sizeof(size_t);

    return size;
}

/***************************************************************************//**
* Initialize and extract headers of update blocks.
*
* \param[in] serviceDesc   Description of a specific PTS service.
* \param[in] product_id    Product id
* \param[in] request       Pointer to request
* \param[in/out] headers   Headers update blocks(mbr, dates, signatures) with
*                          information about size of extracted data.
* \param[in] headers_count Count of extracted headers
*                          (usually this count returned sxm_pts_extract_information method).
*
* \retval SXM_E_OK      Request has been removed
* \retval SXM_E_FAULT   NULL parameter
* \retval SXM_E_INVAL   Invalid cookie
*
******************************************************************************/
int sxm_pts_extract_header(PTSDescription *serviceDesc,
                           UINT16 product_id,
                           ptr request,
                           SXMPTSExtractHeader *headers,
                           uint headers_count) {
    UINT16 i;
    int rc = SXM_E_OK;
    PTSService *service;
    PTSRequest *req = (PTSRequest*)request;
    UINT16 product_index;

    LOCK(apimutexes[serviceDesc->id]);

    service = pts_services[serviceDesc->id];

    ENTER_API("serviceDesc: %p, product_id: %d, request: %p, headers: %p, headers_count: %d",
              serviceDesc, product_id, request, headers, headers_count);

    if ((headers == NULL) || (request == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if ((service == NULL) || (SXM_SERVICE_OK != service->status.service))
    {
        rc = SXM_E_STATE;
    }
    else 
    {
        LOCK(service->service_mutex);
        if (!BITP(service->product_index_map->productIdMap.pset, product_id)) {
            rc = SXM_E_INVAL;
        }
        else
        {
            product_index = service->product_index_map->productIdIndexes[product_id];
            if ((service->references_pd[product_index].link_to_description != SXM_PTS_LINK_INVAL) &&
                (service->references_pu[product_index].link_to_update != SXM_PTS_LINK_INVAL))
            {
                PTSProductUpdateReference* psau = &service->references_pu[product_index];
                UINT32 cur_header = 0;
                for (i = 0; i < service->references_pu[product_index].autot; i++) {
                    PTSPUPayloadLink link;
                    if (sxm_fragged_buffer_read_shift(service->data_buffer_pu.buffer,
                            service->references_pu[product_index].link_to_update,
                            (UINT32)sizeof(PTSPUPayloadLink) * i,
                            (UINT32)sizeof(PTSPUPayloadLink),
                            (byte *)&link) == sizeof(PTSPUPayloadLink))
                    {
                        if (sxm_mbr_intersects(&link.mbr, &req->mbr)) {
                            if (cur_header >= headers_count) {
                                cur_header = headers_count + 1;
                                rc = SXM_E_SIZE; // NOT ALL EXTRACT
                                break;
                            }

                            headers[cur_header].productId = product_id;
                            headers[cur_header].index = i;
                            headers[cur_header].mbr = link.mbr;
                            headers[cur_header].signature = psau->update_signature;
                            headers[cur_header].providerDates = link.provider_dates == 0 ? FALSE : TRUE;
                                headers[cur_header].productType = service->references_pd[product_index].type;

                            if (headers->providerDates) {
                                pts_time_convert(link.dates.issue_date_time, &headers[cur_header].issueTime);
                                pts_time_convert(link.dates.end_date_time, &headers[cur_header].endTime);
                                pts_time_convert(link.dates.start_date_time, &headers[cur_header].startTime);
                            }

                            if (service->references_pd[product_index].type == SXM_PTS_CONTOUR_LINE) {
                                headers[cur_header].size = pts_contour_au_extract_size(&link);
                            }
                            else {
                                headers[cur_header].size = pts_recommendation_au_extract_size(&link);
                            }

                            headers[cur_header].dBuf.dataB = NULL;
                            headers[cur_header].error = SXM_E_OK;
                            headers[cur_header].uid = link.uid;
                            cur_header++;
                        }
                    }
                }
            }
            else {
                rc = SXM_E_INVAL;
            }
        }
        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutexes[serviceDesc->id]);
    return rc;
}

/***************************************************************************//**
* Extract list of known products by type
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
*
* \param[in] type          Type product
*
* \param[out] products     Extracted list
*
* \retval SXM_E_OK      Request has been removed
* \retval SXM_E_FAULT   NULL parameter
*
******************************************************************************/
int sxm_pts_get_products(PTSDescription *serviceDesc,
                         SXMPTSProductType type,
                         SXMPTSPset *products) {
    int i = 0;
    int rc = SXM_E_OK;
    PTSService *service;

    LOCK(apimutexes[serviceDesc->id]);

    service = pts_services[serviceDesc->id];

    ENTER_API("serviceDesc: %p, type: %d, products: %p",
              serviceDesc, type, products);

    if (products == NULL) {
        rc = SXM_E_FAULT;
    }
    else if ((service == NULL) || (SXM_SERVICE_OK != service->status.service))
    {
        rc = SXM_E_STATE;
    }
    else {
        UINT16 product_index;
        LOCK(service->service_mutex);
        memset(products, 0, sizeof(SXMPTSPset));
        for (i = 0; i < PTS_NUM_PRODUCT_IDS; i++) {
            if (!BITP(service->product_index_map->productIdMap.pset, i)) {
                continue;
            }
            product_index = service->product_index_map->productIdIndexes[i];
            if ((service->references_pd[product_index].link_to_description != SXM_PTS_LINK_INVAL) &&
                (service->references_pd[product_index].type == type)) {
                BITS(products->pset, i);
            }
        }

        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutexes[serviceDesc->id]);
    return rc;
}

/***************************************************************************//**
* Extract contour product description
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
*
* \param[in] product ids   Bit array with products to extract.
*
* \param[out] out_desc     Extracted description
*
* \param[out] extract_count     Count of success extracted product
*
* \retval SXM_E_OK      Request has been removed
* \retval SXM_E_FAULT   NULL parameter
* \retval SXM_E_INVAL   Invalid cookie
* \retval SXM_PTS_PRODUCT_ABSENT Exctract absent product
*
******************************************************************************/
int sxm_pts_get_contour_products_descriptions(PTSDescription *serviceDesc,
                                              SXMPTSPset *product_ids,
                                              SXMPTSProductContourDescription *out_desc,
                                              uint *extract_count) {
    int rc = SXM_E_OK;
    UINT32 i;
    PTSService *service;

    LOCK(apimutexes[serviceDesc->id]);

    service = pts_services[serviceDesc->id];

    ENTER_API("serviceDesc: %p, product_ids: %p, out_desc: %p, extract_count: %p",
              serviceDesc, product_ids, out_desc, extract_count);

    if ((out_desc == NULL) || (product_ids == NULL) || (extract_count == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if ((service == NULL) || (SXM_SERVICE_OK != service->status.service))
    {
        rc = SXM_E_STATE;
    }
    else {
        UINT16 product_index;

        LOCK(service->service_mutex);

        *extract_count = 0;

        for (i = 0; i < PTS_NUM_PRODUCT_IDS; i++) {
            PTSProductContourDescription pd;

            if (!BITP(product_ids->pset, i)) {
                continue;
            }

            if (!BITP(service->product_index_map->productIdMap.pset, i)) {
                continue;
            }

            product_index = service->product_index_map->productIdIndexes[i];

            if (service->references_pd[product_index].link_to_description == SXM_PTS_LINK_INVAL) {
                continue;
            }

            if (service->references_pd[product_index].type != SXM_PTS_CONTOUR_LINE) {
                continue;
            }

            if (sxm_fragged_buffer_read(service->data_buffer_pd.buffer,
                                        service->references_pd[product_index].link_to_description,
                                        sizeof(PTSProductContourDescription),
                                        (byte*)&pd) == sizeof(PTSProductContourDescription))
            {
                UINT32 shift = (UINT32)sizeof(PTSProductContourDescription);

                if (sxm_fragged_buffer_read_shift(service->data_buffer_pd.buffer,
                                                  service->references_pd[product_index].link_to_description,
                                                  shift,
                                                  pd.payload.product_name_length,
                                                  (byte*)out_desc->productName) != pd.payload.product_name_length) {
                    continue;
                }

                shift += pd.payload.product_name_length;

                if (sxm_fragged_buffer_read_shift(service->data_buffer_pd.buffer,
                                                  service->references_pd[product_index].link_to_description,
                                                  shift,
                                                  pd.payload.product_text_length,
                                                  (byte*)out_desc->productText) != pd.payload.product_text_length) {
                    continue;
                }

                shift += pd.payload.product_text_length;

                if (sxm_fragged_buffer_read_shift(service->data_buffer_pd.buffer,
                                                  service->references_pd[product_index].link_to_description,
                                                  shift,
                                                  pd.payload.value_unit_name_length,
                                                  (byte*)out_desc->valueUnitName) != pd.payload.value_unit_name_length) {
                    continue;
                }

                out_desc->productId = (UINT16)i;
                out_desc->productType = pd.header.product_type;
                out_desc->signature = pd.header.signature;
                out_desc->valueMin = pd.payload.value_min;
                out_desc->valueMax = pd.payload.value_max;
                out_desc++;
                *extract_count += 1;
            }
        }

        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutexes[serviceDesc->id]);
    return rc;
}

/***************************************************************************//**
* Extract recommendation product description
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
*
* \param[in] product ids   Bit array with products to extract.
*
* \param[out] out_desc     Extracted description
*
* \param[out] extract_count     Count of success extracted product
*
* \retval SXM_E_OK      Request has been removed
* \retval SXM_E_FAULT   NULL parameter
* \retval SXM_E_INVAL   Invalid cookie
* \retval SXM_PTS_PRODUCT_ABSENT Exctract absent product
*
******************************************************************************/
int sxm_pts_get_recommendation_products_descriptions(PTSDescription *serviceDesc,
                                                     SXMPTSPset *product_ids,
                                                     SXMPTSProductRecommendationDescription *out_desc,
                                                     uint *extract_count) {
    PTSService *service;
    UINT16 i = 0;
    int rc = SXM_E_OK;

    if (serviceDesc == NULL) {
        return SXM_E_FAULT;
    }

    LOCK(apimutexes[serviceDesc->id]);

    service = pts_services[serviceDesc->id];

    ENTER_API("serviceDesc: %p, product_ids: %p, out_desc: %p, extract_count: %p",
              serviceDesc, product_ids, out_desc, extract_count);

    if ((out_desc == NULL) || (product_ids == NULL) || (extract_count == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if ((service == NULL) || (SXM_SERVICE_OK != service->status.service))
    {
        rc = SXM_E_STATE;
    }
    else {
        UINT16 product_index;
        LOCK(service->service_mutex);
        *extract_count = 0;

        for (i = 0; i < serviceDesc->pts_max_product_count; i++) {
            PTSProductRecommendationDescription pd;

            if (!BITP(product_ids->pset, i)) {
                continue;
            }

            if (!BITP(service->product_index_map->productIdMap.pset, i)) {
                continue;
            }

            product_index = service->product_index_map->productIdIndexes[i];

            if (service->references_pd[product_index].link_to_description == SXM_PTS_LINK_INVAL) {
                continue;
            }

            if (service->references_pd[product_index].type != SXM_PTS_RECOMMENDATION_AREAS) {
                continue;
            }

            if (sxm_fragged_buffer_read(service->data_buffer_pd.buffer,
                                        service->references_pd[product_index].link_to_description,
                                        (UINT32)sizeof(PTSProductRecommendationDescription),
                                        (byte*)&pd) == sizeof(PTSProductRecommendationDescription))
            {
                UINT32 shift = (UINT32)sizeof(PTSProductRecommendationDescription);

                if (sxm_fragged_buffer_read_shift(service->data_buffer_pd.buffer,
                                                  service->references_pd[product_index].link_to_description, shift,
                                                  pd.payload.product_name_length,
                                                  (byte*)out_desc->productName) != pd.payload.product_name_length) {
                    continue;
                }

                shift += pd.payload.product_name_length;

                if (sxm_fragged_buffer_read_shift(service->data_buffer_pd.buffer,
                                                  service->references_pd[product_index].link_to_description,
                                                  shift,
                                                  pd.payload.product_text_length,
                                                  (byte*)out_desc->productText) != pd.payload.product_text_length) {
                    continue;
                }

                out_desc->productId = i;
                out_desc->productType = pd.header.product_type;
                out_desc->signature = pd.header.signature;
                out_desc->numRecommendations = (UINT16)(pd.payload.num_recommendations + 1);
                out_desc++;
                *extract_count += 1;
            }
        }
        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutexes[serviceDesc->id]);
    return rc;
}

/***************************************************************************//**
* Extract recommendation product description content
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
*
* \param[in/out] descriptions     Extracted description
*
* \param[in] descriptions_count     Count of success extracted product
*
* \retval SXM_E_OK      Request has been removed
* \retval SXM_E_FAULT   NULL parameter
* \retval SXM_E_INVAL   Invalid descriptions_count
* \retval SXM_E_STATE   Service not start
*
******************************************************************************/
int sxm_pts_get_recommendation_products_descriptions_content(PTSDescription *serviceDesc,
                                                             SXMPTSProductRecommendationDescription *descriptions,
                                                             uint descriptions_count) {
    PTSService *service;
    uint i, q;
    int rc = SXM_E_OK;

    LOCK(apimutexes[serviceDesc->id]);

    service = pts_services[serviceDesc->id];

    ENTER_API("serviceDesc: %p, descriptions: %p, descriptions_count: %d",
              serviceDesc, descriptions, descriptions_count);

    if (descriptions == NULL) {
        rc = SXM_E_FAULT;
    }
    else if (descriptions_count == 0) {
        rc = SXM_E_INVAL;
    }
    else if ((service == NULL) || (SXM_SERVICE_OK != service->status.service))
    {
        rc = SXM_E_STATE;
    }
    else {
        UINT16 product_index;
        LOCK(service->service_mutex);

        for (i = 0; i < descriptions_count; i++) {
            PTSProductRecommendationDescription pd;

            if (descriptions[i].productType != SXM_PTS_RECOMMENDATION_AREAS) {
                descriptions[i].error = SXM_E_INVAL;
                continue;
            }

            if (descriptions[i].recommendations == NULL) {
                descriptions[i].error = SXM_E_FAULT;
                continue;
            }

            if (!BITP(service->product_index_map->productIdMap.pset, descriptions[i].productId)) {
                descriptions[i].error = SXM_E_INVAL;
                continue;
            }
            product_index = service->product_index_map->productIdIndexes[descriptions[i].productId];

            if ((service->references_pd[product_index].link_to_description == SXM_PTS_LINK_INVAL) ||
                (service->references_pd[product_index].description_signature != descriptions[i].signature)) {
                descriptions[i].error = SXM_E_INVAL;
                continue;
            }

            if (sxm_fragged_buffer_read(service->data_buffer_pd.buffer,
                                       service->references_pd[product_index].link_to_description,
                                       (UINT32)sizeof(PTSProductRecommendationDescription),
                                       (byte*)&pd) == sizeof(PTSProductRecommendationDescription))
            {
                int desc_rc;
                UINT32 shift = (UINT32)sizeof(PTSProductRecommendationDescription);

                shift += pd.payload.product_name_length;
                shift += pd.payload.product_text_length;
                desc_rc = SXM_E_OK;

                for (q = 0; q < (uint)(pd.payload.num_recommendations + 1); q++) {
                    PTSRecommendationBlockHdr hdr;

                    if (sxm_fragged_buffer_read_shift(service->data_buffer_pd.buffer,
                                                      service->references_pd[product_index].link_to_description, shift,
                                                      (UINT32)sizeof(PTSRecommendationBlockHdr),
                                                      (byte*)&hdr) != sizeof(PTSRecommendationBlockHdr)) {
                        desc_rc = SXM_E_ERROR;
                        break;
                    }

                    shift = shift + (UINT32)sizeof(PTSRecommendationBlockHdr);

                    if (sxm_fragged_buffer_read_shift(service->data_buffer_pd.buffer,
                                                      service->references_pd[product_index].link_to_description,
                                                      shift,
                                                      hdr.recommendation_name_length,
                                                      (byte*)descriptions[i].recommendations[q].recommendationName) != hdr.recommendation_name_length) {
                        desc_rc = SXM_E_ERROR;
                        break;
                    }

                    shift += hdr.recommendation_name_length;

                    if (sxm_fragged_buffer_read_shift(service->data_buffer_pd.buffer,
                                                      service->references_pd[product_index].link_to_description,
                                                      shift,
                                                      hdr.recommendation_text_length,
                                                      (byte*)descriptions[i].recommendations[q].recommendationText) != hdr.recommendation_text_length) {
                        desc_rc = SXM_E_ERROR;
                        break;
                    }
                    shift += hdr.recommendation_text_length;
                }
                descriptions[i].error = desc_rc;
            }
        }
        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutexes[serviceDesc->id]);
    return rc;
}

static int skip_pu_header(SXMBitBuff *pkt) {

    UINT32 trash;

    NEXT_TO(UINT8, trash, 4);
    NEXT_TO(UINT8, trash, 4);
    NEXT_TO(UINT16, trash, 16);
    NEXT_TO(UINT32, trash, 32);
    NEXT_TO(UINT32, trash, 32);
    NEXT_TO(UINT16, trash, 10);
    NEXT_TO(UINT16, trash, 10);
    NEXT_TO(UINT8, trash, 1);

    if (trash == 1) {
        NEXT_TO(UINT32, trash, 32);
        NEXT_TO(UINT32, trash, 32);
        NEXT_TO(UINT32, trash, 32);
    }
    return SXM_E_OK;
}

static int extract_contour_pu_payload(PTSService* service,
                                      SXMBitBuff *pkt,
                                      PTSProductContourDescription *prod_desc,
                                      PTSPUPayloadLink *link,
                                      byte* out) {

    SXMPTSContourData* out_data = (SXMPTSContourData*)(void*)out;
    INT32 bb_nw_lat, bb_nw_lon, bb_se_lat, bb_se_lon;
    UINT8 points_int_line_bits, delta_lat_bits, delta_lon_bits;
    int bb_lat_size, bb_lng_size, bb_size_lat, bb_size_lat_clog, bb_size_lon, bb_size_lon_clog;
    int clv_size;
    SXMPTSContour* contour;
    byte* data_ptr;
    UINT16 num_lines, line;

    out_data->contoursCount = link->contour_count;

    skip_pu_header(pkt);

    bb_lat_size = sxm_fix_clog2_fix(180) - (prod_desc->payload.lat_lon_granularity - 3);
    bb_lng_size = sxm_fix_clog2_fix(360) - (prod_desc->payload.lat_lon_granularity - 3);

    NEXT_TO(INT32, bb_nw_lat, bb_lat_size);
    bb_nw_lat = TO_SIGN(INT32, bb_nw_lat, bb_lat_size);
    NEXT_TO(INT32, bb_nw_lon, bb_lng_size);
    bb_nw_lon = TO_SIGN(INT32, bb_nw_lon, bb_lng_size);
    NEXT_TO(INT32, bb_se_lat, bb_lat_size);
    bb_se_lat = TO_SIGN(INT32, bb_se_lat, bb_lat_size);
    NEXT_TO(INT32, bb_se_lon, bb_lng_size);
    bb_se_lon = TO_SIGN(INT32, bb_se_lon, bb_lng_size);

    bb_size_lat = bb_nw_lat - bb_se_lat + 1;
    bb_size_lat_clog = sxm_fix_clog2_fix(bb_size_lat);
    bb_size_lon = bb_se_lon - bb_nw_lon + 1;
    bb_size_lon_clog = sxm_fix_clog2_fix(bb_size_lon);

    clv_size = sxm_fix_clog2_fix((long long int)prod_desc->payload.value_max -
                                 (long long int)prod_desc->payload.value_min + 1) -
                                 prod_desc->payload.value_granularity;
    if (clv_size < 0) {
        return SXM_E_INVAL;
    }

    NEXT_TO_ADD(UINT8, points_int_line_bits, 5, 1);
    NEXT_TO_ADD(UINT8, delta_lat_bits, 5, 1);
    NEXT_TO_ADD(UINT8, delta_lon_bits, 5, 1);
    NEXT_TO_ADD(UINT16, num_lines, 16, 1);
    out_data->contours = (SXMPTSContour*)(void*)(out + sizeof(SXMPTSContourData));
    out_data->contours = (SXMPTSContour*)PTS_ALIGN(out_data->contours);
    contour = out_data->contours;

    data_ptr = (byte*)out_data->contours + sizeof(SXMPTSContour) * link->contour_count;
    data_ptr = PTS_ALIGN(data_ptr);

    for (line = 0; line < num_lines; line++) {
        unsigned int pos;
        UINT32 contour_line_value, anchor_lat, anchor_lon, num_points_in_tec_line;
        SXMPoint *point;
        INT32 cur_lat, cur_lon;

        NEXT_TO(UINT32, contour_line_value, clv_size);
        contour->value = sxm_fix_granularity_apply((SXM_INT64)contour_line_value,
                                                   prod_desc->payload.value_granularity);
#if SXM_USE_FIX
        contour->value += sxm_fix_int(prod_desc->payload.value_min);
#else
        contour->value += (SXMFLOAT)prod_desc->payload.value_min;
#endif
        NEXT_TO(UINT32, anchor_lat, bb_size_lat_clog);
        NEXT_TO(UINT32, anchor_lon, bb_size_lon_clog);
        NEXT_TO_ADD(UINT32, num_points_in_tec_line, points_int_line_bits, 1);
        contour->numPoints = num_points_in_tec_line + 1;// Anchor point it is point too.
        point = (SXMPoint*)(void*)data_ptr;
        contour->points = point;
        cur_lat = bb_nw_lat - (INT32)anchor_lat;
        cur_lon = bb_nw_lon + (INT32)anchor_lon;
        point->lat = sxm_fix_granularity_apply((SXM_INT64)cur_lat,
                                               prod_desc->payload.lat_lon_granularity - 3);
        point->lon = sxm_fix_granularity_apply((SXM_INT64)cur_lon,
                                               prod_desc->payload.lat_lon_granularity - 3);
        point++;
        data_ptr = (byte*)point;
        for (pos = 0; pos < num_points_in_tec_line; pos++) {
            INT32 delta_lat, delta_lon;
            NEXT_TO(INT32, delta_lat, delta_lat_bits);
            delta_lat = TO_SIGN(INT32, delta_lat, delta_lat_bits);
            NEXT_TO(INT32, delta_lon, delta_lon_bits);
            delta_lon = TO_SIGN(INT32, delta_lon, delta_lon_bits);
            cur_lat += delta_lat;
            cur_lon += delta_lon;
            point->lat = sxm_fix_granularity_apply((SXM_INT64)cur_lat,
                                                   prod_desc->payload.lat_lon_granularity - 3);
            point->lon = sxm_fix_granularity_apply((SXM_INT64)cur_lon,
                                                   prod_desc->payload.lat_lon_granularity - 3);
            point++;
            data_ptr = (byte*)point;
        }
        contour++;
    }
    return SXM_E_OK;
}

static int extract_recommendation_pu_payload(PTSService* service,
                                             SXMBitBuff *pkt,
                                             PTSProductRecommendationDescription *prod_desc,
                                             PTSPUPayloadLink *link,
                                             byte* out) {

    SXMPTSRecommendationData* out_data = (SXMPTSRecommendationData*)(void*)out;
    INT32 bb_nw_lat, bb_nw_lon, bb_se_lat, bb_se_lon;
    UINT8 points_int_line_bits, delta_lat_bits, delta_lon_bits;
    int bb_lat_size, bb_lng_size, bb_size_lat, bb_size_lat_clog, bb_size_lon, bb_size_lon_clog;
    int rec_size;
    SXMPTSPolygon* recommendation;
    byte* data_ptr;
    UINT16 num_poly, poly;

    out_data->recommendationsCount = link->contour_count;

    skip_pu_header(pkt);

    bb_lat_size = sxm_fix_clog2_fix(180) - (prod_desc->payload.lat_lon_granularity - 3);
    bb_lng_size = sxm_fix_clog2_fix(360) - (prod_desc->payload.lat_lon_granularity - 3);

    NEXT_TO(INT32, bb_nw_lat, bb_lat_size);
    bb_nw_lat = TO_SIGN(INT32, bb_nw_lat, bb_lat_size);
    NEXT_TO(INT32, bb_nw_lon, bb_lng_size);
    bb_nw_lon = TO_SIGN(INT32, bb_nw_lon, bb_lng_size);
    NEXT_TO(INT32, bb_se_lat, bb_lat_size);
    bb_se_lat = TO_SIGN(INT32, bb_se_lat, bb_lat_size);
    NEXT_TO(INT32, bb_se_lon, bb_lng_size);
    bb_se_lon = TO_SIGN(INT32, bb_se_lon, bb_lng_size);

    bb_size_lat = bb_nw_lat - bb_se_lat + 1;
    bb_size_lat_clog = sxm_fix_clog2_fix(bb_size_lat);
    bb_size_lon = bb_se_lon - bb_nw_lon + 1;
    bb_size_lon_clog = sxm_fix_clog2_fix(bb_size_lon);

    rec_size = sxm_fix_clog2_fix(prod_desc->payload.num_recommendations+1);

    NEXT_TO_ADD(UINT8, points_int_line_bits, 5, 1);
    NEXT_TO_ADD(UINT8, delta_lat_bits, 5, 1);
    NEXT_TO_ADD(UINT8, delta_lon_bits, 5, 1);
    NEXT_TO_ADD(UINT16, num_poly, 16, 1);
    out_data->recommendations = (SXMPTSPolygon*)(out + sizeof(SXMPTSRecommendationData));
    out_data->recommendations = (SXMPTSPolygon*)PTS_ALIGN(out_data->recommendations);
    recommendation = out_data->recommendations;

    data_ptr = (byte*)out_data->recommendations + sizeof(SXMPTSContour) * link->contour_count;
    data_ptr = PTS_ALIGN(data_ptr);
    for (poly = 0; poly < num_poly; poly++) {
        unsigned int pos;
        UINT8 recommendation_value;
        UINT32 anchor_lat, anchor_lon, num_points_in_tec_poly;
        SXMPoint *point;
        INT32 cur_lat, cur_lon;
        NEXT_TO(UINT8, recommendation_value, rec_size);
        NEXT_TO(UINT32, anchor_lat, bb_size_lat_clog);
        NEXT_TO(UINT32, anchor_lon, bb_size_lon_clog);
        NEXT_TO_ADD(UINT32, num_points_in_tec_poly, points_int_line_bits, 2);

        recommendation->numPoints = num_points_in_tec_poly + 1U; //Anchor point is it point too
        recommendation->recommendation = recommendation_value;
        point = (SXMPoint*)(void*)data_ptr;
        recommendation->points = point;
        cur_lat = bb_nw_lat - (INT32)anchor_lat;
        cur_lon = bb_nw_lon + (INT32)anchor_lon;
        point->lat = sxm_fix_granularity_apply((SXM_INT64)cur_lat,
                                               prod_desc->payload.lat_lon_granularity - 3);
        point->lon = sxm_fix_granularity_apply((SXM_INT64)cur_lon,
                                               prod_desc->payload.lat_lon_granularity - 3);
        point++;
        data_ptr = (byte*)point;
        for (pos = 0; pos < num_points_in_tec_poly; pos++) {
            INT32 delta_lat, delta_lon;
            NEXT_TO(INT32, delta_lat, delta_lat_bits);
            delta_lat = TO_SIGN(INT32, delta_lat, delta_lat_bits);
            NEXT_TO(INT32, delta_lon, delta_lon_bits);
            delta_lon = TO_SIGN(INT32, delta_lon, delta_lon_bits);
            cur_lat += delta_lat;
            cur_lon += delta_lon;
            point->lat = sxm_fix_granularity_apply((SXM_INT64)cur_lat,
                                                   prod_desc->payload.lat_lon_granularity - 3);
            point->lon = sxm_fix_granularity_apply((SXM_INT64)cur_lon,
                                                   prod_desc->payload.lat_lon_granularity - 3);
            point++;
            data_ptr = (byte*)point;
        }
        recommendation++;
    }

    return SXM_E_OK;
}

/***************************************************************************//**
* Decode and extract contour update data.
*
* \param[in] serviceDesc   Dedcription of a specific PTS service.
*
* \param[in/out] headers   Headers with initialized buffers for extracted data
*
* \param[in] header_count  Count of headers
*
* \retval SXM_E_OK                     Request has been removed
* \retval SXM_E_FAULT                  NULL parameter
* \retval SXM_E_INVAL                  header_count invalid
* \retval SXM_E_STATE                  service not started
*
******************************************************************************/
int sxm_pts_extract_data(PTSDescription *serviceDesc,
                         SXMPTSExtractHeader* headers,
                         uint header_count) {
    unsigned int i;
    PTSService *service;
    int rc = SXM_E_OK;

    LOCK(apimutexes[serviceDesc->id]);

    service = pts_services[serviceDesc->id];

    ENTER_API("serviceDesc: %p, headers: %p, header_count: %d",
              serviceDesc, headers, header_count);

    if (headers == NULL) {
        rc = SXM_E_FAULT;
    }
    else if (header_count == 0) {
        rc = SXM_E_INVAL;
    }
    else if ((service == NULL) || (SXM_SERVICE_OK != service->status.service))
    {
        rc = SXM_E_STATE;
    }
    else {
        UINT16 product_index;
        LOCK(service->service_mutex);
        for (i = 0; i < header_count; i++) {
            if (headers[i].dBuf.dataB == NULL) {
                headers[i].error = SXM_E_FAULT;
            }
            else {
                if (!BITP(service->product_index_map->productIdMap.pset, headers[i].productId)) {
                    headers[i].error = SXM_E_FAULT;
                }
                else {
                    product_index = service->product_index_map->productIdIndexes[headers[i].productId];
                    if (headers[i].productType == SXM_PTS_CONTOUR_LINE) {
                        PTSProductUpdateReference *prod_ref = &service->references_pu[product_index];
                        PTSProductContourDescription prod_desc;
                        if ((prod_ref->link_to_update != SXM_PTS_LINK_INVAL) &&
                            (prod_ref->update_signature == headers[i].signature)) {
                            if (headers[i].index < prod_ref->autot) {
                                PTSPUPayloadLink link;
                                byte *data;
                                sxm_fragged_buffer_read_shift(service->data_buffer_pu.buffer,
                                                              prod_ref->link_to_update,
                                                              (UINT32)sizeof(PTSPUPayloadLink) * headers[i].index,
                                                              (UINT32)sizeof(PTSPUPayloadLink),
                                                              (byte *)&link);

                                data = headers[i].dBuf.dataB + headers[i].size - link.data_size;

                                if (sxm_fragged_buffer_read_shift(service->data_buffer_pu.buffer,
                                                                  prod_ref->link_to_update,
                                                                  (UINT32)link.payload_shift,
                                                                  link.data_size, data) == (INT32)link.data_size)
                                {
                                    SXMBitBuff pkt;

                                    sxm_fragged_buffer_read(service->data_buffer_pd.buffer,
                                                            service->references_pd[product_index].link_to_description,
                                                            (UINT32)sizeof(PTSProductContourDescription),
                                                            (byte*)&prod_desc);
                                    sxm_bitbuff_setup(&pkt, data, link.data_size);
                                    rc = extract_contour_pu_payload(service, &pkt, &prod_desc, &link, headers[i].dBuf.dataB);
                                    headers[i].error = rc;
                                }
                                else {
                                    headers[i].error = SXM_E_ERROR;
                                }
                            }
                            else {
                                headers[i].error = SXM_E_INVAL;
                            }
                        }
                        else {
                            headers[i].error = SXM_E_UPDATING;
                        }
                    }
                    else if (headers[i].productType == SXM_PTS_RECOMMENDATION_AREAS) {
                        PTSProductUpdateReference *prod_ref = &service->references_pu[product_index];
                        PTSProductRecommendationDescription prod_desc;
                        if ((prod_ref->link_to_update != SXM_PTS_LINK_INVAL) &&
                            (prod_ref->update_signature == headers[i].signature)) {
                            if (headers[i].index < prod_ref->autot) {
                                PTSPUPayloadLink link;
                                byte *data;
                                sxm_fragged_buffer_read_shift(service->data_buffer_pu.buffer,
                                                              prod_ref->link_to_update,
                                                              (UINT32)(sizeof(PTSPUPayloadLink)*headers[i].index),
                                                              sizeof(PTSPUPayloadLink),
                                                              (byte*)&link);

                                data = headers[i].dBuf.dataB + headers[i].size - link.data_size;
                                if (sxm_fragged_buffer_read_shift(service->data_buffer_pu.buffer,
                                                                  prod_ref->link_to_update,
                                                                  (UINT32)link.payload_shift,
                                                                  link.data_size, data) == (INT32)link.data_size)
                                {
                                    SXMBitBuff pkt;

                                    sxm_fragged_buffer_read(service->data_buffer_pd.buffer,
                                            service->references_pd[product_index].link_to_description,
                                            (UINT32)sizeof(PTSProductRecommendationDescription), (byte*)&prod_desc);
                                    sxm_bitbuff_setup(&pkt, data, link.data_size);
                                    rc = extract_recommendation_pu_payload(service, &pkt, &prod_desc, &link, headers[i].dBuf.dataB);
                                }
                                else {
                                    headers[i].error = SXM_E_ERROR;
                                }
                            }
                            else {
                                headers[i].error = SXM_E_INVAL;
                            }
                        }
                        else {
                            headers[i].error = SXM_E_UPDATING;
                        }
                    }
                }
            }
        }
        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutexes[serviceDesc->id]);
    return rc;
}

#endif /* #if SXM_USE_FISHMAP */
