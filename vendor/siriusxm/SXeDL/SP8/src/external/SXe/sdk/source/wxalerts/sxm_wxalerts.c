/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_wxalerts.c
 * \author Leslie French, Alexander Pylchagin
 * \date 8/20/2013
 *
 * Implementation of the SXM SDK for Weather and Security Alerts
 *
 ******************************************************************************/

#define DEBUG_TAG "wxalerts"

#include "sxm_wxalerts_internal.h"

/** Status indicates if the service is running, and if
 * the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for WxAlerts.
 */
static WxaService *service = NULL;

/** A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/*****************************************************************************
 *
 * Function predefinitions
 *
 *****************************************************************************/
static SXMResultCode sxm_wxalerts_stop_unsafe(void);

/***************************************************************************//**
 * This function calls the defined callback function for the
 * function sxm_wxalerts_start.
 * The module-level callback is described in the "Error Detection and Reporting"
 * section of the SX-9845-0340 Introduction Design Guide. 
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional, not used here.
 *
 ******************************************************************************/
static void sxm_wxa_report_up(int type, int param, ptr dsuser)
{
    UNUSED_VAR(dsuser);

    CALLB_API("type: %d, param: %d, dsuser: %p", type, param, dsuser);

    service->callback(type, param);
}

/***************************************************************************//**
 *
 * The start routine starts the Weather and Security (W/S) Alerts service
 *
 * First it checks to see if the service has already started. If not then it
 * initializes information about the WxAlerts service, then starts the WxAlerts
 * protocol decoder and low level functions. When successful WxAlerts data
 * collection will start.
 * 
 * \param[in] callback      A callback function defined by the OEM developer
 *                          to be called when the service needs to report some
 *                          information after a successful start.
 * \param[in] debugLevel    Set the service debug level. This should be set
 *                          to 0 for release code.
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_STATE      Service is already running, or SDK framework has not
 *                          been initialized.
 *                          or Link has not been established.
 * \retval SXM_E_PIPE       Failed due to Low Level Interface Pipe error.
 * \retval SXM_E_FAULT      Service pointer is NULL.
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval SXM_E_NO_DB      Failed because tfile does not exist.
 * \retval SXM_E_BAD_DB     Failed because tfile is corrupt.
 *
 ******************************************************************************/
int sxm_wxalerts_start(void (*callback)(int, int), int debugLevel)
{
    SXMResultCode rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_START_API(debugLevel,
                    "callback: %p, debugLevel: %d",
                    callback, debugLevel);
    if (callback)
    {
        SXMStatus sxe_status;
        // the SDK must be OK, otherwise return "state" error
        sxm_sdk_status(&sxe_status);
        if (sxe_status.service != SXM_SERVICE_OK)
        {
            rc = SXM_E_STATE;
        }
        else
        {
            sxm_sxi_status(&sxe_status);
            if (sxe_status.service != SXM_SERVICE_OK)
            {
                rc = SXM_E_STATE;
            }
        }
    }
    else
    {
        rc = SXM_E_FAULT;
    }

    if (rc != SXM_E_OK)
    {
        ERROR_API("SDK/link is not ready to start the service");
    }
    else if (status.service != SXM_SERVICE_STOPPED)
    {
        ERROR_API("already_started");
        rc = SXM_E_STATE;
    }
    else
    {
        service = (WxaService*)sxe_calloc(1U, sizeof(WxaService));
        if (!service)
        {
            ERROR_PAL("WxaService allocation failed");
            rc = SXM_E_NOMEM;
        }
        else
        {
            service->ds.debug_level = (uint)debugLevel;

            DEBUG_API("\nWxaService             = %d\n"
                        "WxaUpdate              = %d\n"
                        "WxaDynamicData         = %d\n"
                        "WxaAUHeader            = %d\n"
                        "WxaMsgElem             = %d\n"
                        "WxaMsg                 = %d\n"
                        "WxaProtocolMsg         = %d\n"
                        "WxaLocationTableIdx    = %d\n"
                        "WxaLocationTableHeader = %d\n"
                        "SXMWXAlertLocation     = %d\n"
                        "SXMWXAlertType         = %d\n"
                        "SXMWXAlertObject       = %d\n",
                        sizeof(WxaService),
                        sizeof(WxaUpdate),
                        sizeof(WxaDynamicData),
                        sizeof(WxaAUHeader),
                        sizeof(WxaMsgElem),
                        sizeof(WxaMsg),
                        sizeof(WxaProtocolMsg),
                        sizeof(WxaLocationTableIdx),
                        sizeof(WxaLocationTableHeader),
                        sizeof(SXMWXAlertLocation),
                        sizeof(SXMWXAlertType),
                        sizeof(SXMWXAlertObject));

            service->ds.status = &status;
            service->ds.substate_mutex = &apimutex;
            service->callback = callback;

            // create the WxAlerts service object
            service->ds.maxau = WXA_AU_SIZE_MAX;
            service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
            service->ds.report = sxm_wxa_report_up;
            service->ds.complete = sxm_wxa_complete_au;
            service->ds.rfd_done = sxm_wxa_rfd_done;
            service->ds.queue_callback = sxm_wxa_msg_hander;
            service->ds.carsize = WXA_CARID_BITLEN;
            service->ds.dsis[0].dsi = WXA_DSI;
            BITSALL(service->ds.dsis[0].filter);
            strncpy(service->ds.service, WXA_SERVICE_NAME,
                    sizeof(service->ds.service) - 1);

            // Start up the DB
            if ((rc = sxm_wxa_db_start(service)) == SXM_E_OK)
            {
                // Start up the protocol
                if ((rc = sxm_wxa_protocol_start(service)) == SXM_E_OK)
                {
                    // Start up the LLI
                    if ((rc = sxm_wxa_lli_start(service)) != SXM_E_OK)
                    {
                        ERROR_API("Failed to start lli");
                    }
                }
                else
                {
                    ERROR_API("Failed to start protocol");
                }
            }
            else
            {
                ERROR_API("Failed to load DB");
            }

            if (rc != SXM_E_OK)
            {
                (void) sxm_wxalerts_stop_unsafe();
            }
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result((int)rc));
    UNLOCK(apimutex);
    return (int)rc;
}

/***************************************************************************//**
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
int sxm_wxalerts_status(SXMStatus *ret)
{
    SXMResultCode rc;

    if (ret)
    {
        LOCK(apimutex);
        *ret = status;
        UNLOCK(apimutex);
        rc = SXM_E_OK;
    }
    else
    {
        rc = SXM_E_FAULT;
    }
    return (int)rc;
}

/***************************************************************************//**
 * This function stops the WxAlerts service and release all allocated resources.
 *
 * \note This function does the stop in not thread-safe manner and shall be
 *       use by service's internals.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
 *
 ******************************************************************************/
static SXMResultCode sxm_wxalerts_stop_unsafe(void)
{
    SXMResultCode rc, llirc;
    const uint debugLevel = DEBUG_VAR;
    const int status_service = status.service;

    UNUSED_VAR(debugLevel);

    ENTER_API("");
    status.service = SXM_SERVICE_STOPPING;
    UNLOCK(apimutex);
    rc = llirc = sxm_wxa_lli_stop();
    LOCK(apimutex);
    //  if this is BUSY we can't stop the service here
    if (rc != SXM_E_BUSY) {
        WxaService *objToRemove = service;
        sxm_wxa_protocol_stop(objToRemove);
        sxm_wxa_db_stop(objToRemove);

        service = NULL;
        sxe_free(objToRemove);

        // service is stopped
        status.service = SXM_SERVICE_STOPPED;
        status.substate = SXM_SUBS_UNKNOWN;
        rc = SXM_E_OK;
    }
    else {
        status.service = status_service;
    }

    LEAVE_START_API(debugLevel, "%s, lli=%s",
        sxm_sdk_format_result((int)rc), sxm_sdk_format_result(llirc));
    return rc;
}

/***************************************************************************//**
 * This function stops the WxAlerts service and release all allocated resources.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
 * \retval SXM_E_STATE  Service is not started.
 *
 ******************************************************************************/
int sxm_wxalerts_stop(void)
{
    SXMResultCode rc;
    LOCK(apimutex);
    if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        rc = sxm_wxalerts_stop_unsafe();
    }
    UNLOCK(apimutex);
    return (int)rc;
}

/***************************************************************************//**
 * Sets up the collection area.
 *
 * \param[in] mbr a pointer to a Map Rectangle over \b which data are collected
 * \param[in] notification a pointer to the notification callback routine
 * \param[in] userctx a user context value supplied on the callback.
 * \param[out] handle a pointer to a \b ptr variable used to contain the
 *                    returned handle
 *
 * \retval SXM_E_OK      Request has been created
 * \retval SXM_E_BUSY    Maximum requests active
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_INVAL   Invalid parameter
 * \retval SXM_E_STATE   Service in wrong state
 *
 ******************************************************************************/
int sxm_wxalerts_request(const SXMMBR *mbr,
                         SXMWXAlertsNotification notification,
                         ptr userctx, ptr *handle)
{
    SXMResultCode rc;

    LOCK(apimutex);

    ENTER_API("mbr: %p, notification: %p, userctx: %p, handle:%p",
              mbr, notification, userctx, handle);

    if (!mbr || !notification || !handle)
    {
        rc = SXM_E_FAULT;
    }
    else if (!sxm_mbr_valid_eq(mbr))
    {
        rc = SXM_E_INVAL;
    }
    else if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else if (service->collection.state > WXA_COLLECTION_STATE_IDLE)
    {
        rc = SXM_E_BUSY;
    }
    else
    {
        DEBUG_REQ("[%f, %f|%f, %f]",
            WXA_POLY_TO_FLOAT(mbr->ll.lon), WXA_POLY_TO_FLOAT(mbr->ll.lat),
            WXA_POLY_TO_FLOAT(mbr->ur.lon), WXA_POLY_TO_FLOAT(mbr->ur.lat));

        sxm_wxa_protocol_request(service, mbr, notification, userctx);
        *handle = &service->collection;
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result((int)rc));
    UNLOCK(apimutex);
    return (int)rc;
}

/***************************************************************************//**
 * Modifies the collection area.
 *
 * \param[in] handle the handle for the original collection request
 * \param[in] mbr the new MBR for the collection
 *
 * \retval SXM_E_OK      Request has been modified
 * \retval SXM_E_BUSY    Collection request is being extracted
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_INVAL   Invalid parameter(s)
 * \retval SXM_E_STATE   Service in wrong state
 * \retval SMX_E_NOMEM - There is no memory to modify the request
 *
 ******************************************************************************/
int sxm_wxalerts_modify(ptr handle, const SXMMBR *mbr)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("handle: %p, mbr: %p", handle, mbr);

    if (!handle || !mbr)
    {
        rc = SXM_E_FAULT;
    }
    else if (!sxm_mbr_valid_eq(mbr))
    {
        rc = SXM_E_INVAL;
    }
    else if (status.service != SXM_SERVICE_OK)
    {
        rc = SXM_E_STATE;
    }
    else if ((handle != &service->collection) ||
             (service->collection.state == WXA_COLLECTION_STATE_IDLE))
    {
        rc = SXM_E_INVAL;
    }
    else if (service->collection.state > WXA_COLLECTION_STATE_ACTIVE)
    {
        rc = SXM_E_BUSY;
    }
    else
    {
        DEBUG_REQ("[%f, %f|%f, %f]",
            WXA_POLY_TO_FLOAT(mbr->ll.lon), WXA_POLY_TO_FLOAT(mbr->ll.lat),
            WXA_POLY_TO_FLOAT(mbr->ur.lon), WXA_POLY_TO_FLOAT(mbr->ur.lat));

        rc = sxm_wxa_protocol_modify(service, mbr);
    }

    LEAVE_API("%s", sxm_sdk_format_result((int)rc));
    UNLOCK(apimutex);
    return (int)rc;
}

/***************************************************************************//**
 * Removes a collection MBR, and all the data associated with it
 *
 * \param[in] handle the handle for the original request
 *
 * \retval SXM_E_OK      Request has been removed
 * \retval SXM_E_BUSY    Collection request is being extracted
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_INVAL   Invalid parameter(s)
 * \retval SXM_E_STATE   Service in wrong state
 *
 ******************************************************************************/
int sxm_wxalerts_remove(ptr handle)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("handle: %p", handle);

    if (!handle)
    {
        rc = SXM_E_FAULT;
    }
    else if (status.service != SXM_SERVICE_OK)
    {
        ERROR_API("service unavailable");
        rc = SXM_E_STATE;
    }
    else if ((handle != &service->collection) ||
             (service->collection.state == WXA_COLLECTION_STATE_IDLE))
    {
        ERROR_API("The request handle is invalid");
        rc = SXM_E_INVAL;
    }
    else if (service->collection.state > WXA_COLLECTION_STATE_ACTIVE)
    {
        rc = SXM_E_BUSY;
    }
    else
    {
        sxm_wxa_protocol_remove(service);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result((int)rc));
    UNLOCK(apimutex);
    return (int)rc;
}

/**********************************************************************//**
 * This function reports the current database (baseline file) version.
 *
 * \param[out] pVer  A place holder for the DB version.
 *
 * \retval SXM_E_OK     DB version is retrieved and populated into pVer.
 * \retval SXM_E_FAULT  NULL pointer passed in.
 * \retval SXM_E_STATE  The service has not been started.
 *
 ************************************************************************/
int sxm_wxalerts_get_version(uint *pVer)
{
    SXMResultCode ret = SXM_E_OK;

    // serialize this API
    LOCK(apimutex);

    // trace
    ENTER_API("pVer: %p", pVer);

    // Return pointer shall not be NULL
    if (NULL == pVer)
    {
        ret = SXM_E_FAULT;
        ERROR_API("NULL parameter");
    }
    // service must active, otherwise return "state" error
    else if (status.service != SXM_SERVICE_OK)
    {
        ret = SXM_E_STATE;
        ERROR_API("Service not started");
    }
    else
    {
        WXA_DB_LOCK(&service->db);
        *pVer = (uint)sxm_wxa_db_get_version(&service->db.stable);
        WXA_DB_UNLOCK(&service->db);
        DEBUG_API("version: %u", *pVer);
    }

    LEAVE_API("%s", sxm_sdk_format_result((int)ret));
    UNLOCK(apimutex);
    return (int)ret;
}

/**********************************************************************//**
 * Starts messages extraction.
 *
 * \param[out] handle the handle for the collection request.
 *
 * \retval SXM_E_OK     Extraction has been started
 * \retval SXM_E_BUSY   Request is being extracted
 * \retval SXM_E_STATE  Service in wrong state
 * \retval SXM_E_FAULT  NULL parameter
 * \retval SXM_E_INVAL  Invalid handle
 *
 ************************************************************************/
int sxm_wxalerts_begin(ptr handle)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("handle: %p", handle);

    if (!handle)
    {
        rc = SXM_E_FAULT;
    }
    else if (status.service != SXM_SERVICE_OK)
    {
        ERROR_API("service unavailable");
        rc = SXM_E_STATE;
    }
    else if ((handle != &service->collection) ||
             (service->collection.state == WXA_COLLECTION_STATE_IDLE))
    {
        ERROR_API("The request handle is invalid");
        rc = SXM_E_INVAL;
    }
    else if (service->collection.state > WXA_COLLECTION_STATE_ACTIVE)
    {
        rc = SXM_E_BUSY;
    }
    else
    {
        sxm_wxa_protocol_begin(service);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result((int)rc));
    UNLOCK(apimutex);
    return (int)rc;
}

/**********************************************************************//**
 * Terminates messages extraction.
 *
 * \param[out] handle the handle for the collection request.
 *
 * \retval SXM_E_OK     Extraction end success
 * \retval SXM_E_STATE  Service in wrong state OR the extraction has
 *                      not been started yet
 * \retval SXM_E_FAULT  NULL parameter
 * \retval SXM_E_INVAL  Invalid handle
 *
 ************************************************************************/
int sxm_wxalerts_end(ptr handle)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("handle: %p", handle);

    if (!handle)
    {
        rc = SXM_E_FAULT;
    }
    else if (status.service != SXM_SERVICE_OK)
    {
        ERROR_API("service unavailable");
        rc = SXM_E_STATE;
    }
    else if ((handle != &service->collection) ||
             (service->collection.state == WXA_COLLECTION_STATE_IDLE))
    {
        rc = SXM_E_INVAL;
    }
    else if (service->collection.state < WXA_COLLECTION_STATE_EXTRACTING)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        sxm_wxa_protocol_end(service);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result((int)rc));
    UNLOCK(apimutex);
    return (int)rc;
}

/**********************************************************************//**
 * Extracts Alert message.
 *
 * \param[out] handle the handle for the collection request.
 * \param[out] msg a pointer to a WxAlesrt structure to be filled up
 *                 by the service.
 *
 * \retval SXM_E_OK      Data has been extracted
 * \retval SXM_E_STATE  Service in wrong state OR
 *                      the extracting has not been started
 * \retval SXM_E_NOENT  End of list
 * \retval SXM_E_FAULT  NULL parameter
 * \retval SXM_E_INVAL  Invalid argument
 *
 ************************************************************************/
int sxm_wxalerts_extract(ptr handle, SXMWXAlertObject *msg)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("handle: %p, msg: %p", handle, msg);

    if (!handle || !msg )
    {
        rc = SXM_E_FAULT;
    }
    else if (status.service != SXM_SERVICE_OK)
    {
        ERROR_API("service unavailable");
        rc = SXM_E_STATE;
    }
    else if ((handle != &service->collection) ||
             (service->collection.state == WXA_COLLECTION_STATE_IDLE))
    {
        rc = SXM_E_INVAL;
    }
    else if (service->collection.state < WXA_COLLECTION_STATE_EXTRACTING)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        rc = sxm_wxa_protocol_extract(service, msg);
    }

    LEAVE_API("%s", sxm_sdk_format_result((int)rc));
    UNLOCK(apimutex);
    return (int)rc;
}

/**********************************************************************//**
 * Extracts alert type information
 *
 * \param[in] code Alert Type code for which caller wishes to get data.
 *                 \note The caller should pass the field
 *                       \ref SXMWXAlertObject::alerts which has been
 *                       extracted before.
 * \param[in] lang Language code which the caller wishes to use for
 *                 the Alert Type description. The value is provided
 *                 via SXMWXAlertObject::language.
 * \param[out] out a pointer to a W/S Alert Type structure
 *                 to be filled up by the service
 *
 * \retval SXM_E_OK     Data has been extracted
 * \retval SXM_E_STATE  Service in wrong state OR
 *                      the extracting has not been started
 * \retval SXM_E_NOENT  The Alert Type data cannot be provided based
 *                      on both values: code and language
 * \retval SXM_E_FAULT  NULL parameter
 * \retval SXM_E_INVAL  Invalid argument
 *
 ************************************************************************/
int sxm_wxalerts_extract_alert_type(uint code, SXMWXAlertsLang lang,
                                    SXMWXAlertType *out)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("code:0x%x, lang: %d, out: %p", code, (int)lang, out);

    if (!out)
    {
        rc = SXM_E_FAULT;
    }
    else if (status.service != SXM_SERVICE_OK)
    {
        ERROR_API("service unavailable");
        rc = SXM_E_STATE;
    }
    else
    {
        WxaDBRowClass0 db_out;
        memset(out, 0, sizeof(*out));
        memset(&db_out, 0, sizeof(db_out));

        WXA_DB_LOCK(&service->db);

        rc = sxm_wxa_db_query_cls0(&service->db,
                                   &service->db.stable,
                                   WXA_ALERT_TYPE_TABLE(code),
                                   (byte)lang,
                                   WXA_ALERT_TYPE_CODE(code),
                                   &db_out,
                                   NULL);
        if (rc == SXM_E_OK)
        {
            out->code = db_out.acode;
            strncpy(out->extref, db_out.extref, sizeof(out->extref) - 1);
            strncpy(out->text, db_out.atext, sizeof(out->text) - 1);
            out->priority = db_out.apriority;
        }

        WXA_DB_UNLOCK(&service->db);
    }

    LEAVE_API("%s", sxm_sdk_format_result((int)rc));
    UNLOCK(apimutex);
    return (int)rc;
}

/**********************************************************************//**
 * Extracts alert location information
 *
 * \param[in] code Alert Location code for which caller wishes to get data.
 *                  \note The caller should pass the field
 *                        \ref SXMWXAlertObject::locations which has been
 *                        extracted before.
 * \param[in] lang Language code which the caller wishes to use for
 *                  the Alert Location description. The value is provided
 *                  via SXMWXAlertObject::language.
 * \param[out] out a pointer to a W/S Alert Location structure
 *                   to be filled up by the service
 *
 * \retval SXM_E_OK     Data has been extracted
 * \retval SXM_E_STATE  Service in wrong state OR
 *                      the extracting has not been started
 * \retval SXM_E_NOENT  The Alert Location data cannot be provided based
 *                      on both values: code and language
 * \retval SXM_E_FAULT  NULL parameter
 * \retval SXM_E_INVAL  Invalid argument
 *
 ************************************************************************/
int sxm_wxalerts_extract_location(uint code, SXMWXAlertsLang lang,
                                  SXMWXAlertLocation *out)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("code: 0x%x, lang: %d, out: %p", code, (int)lang, out);

    if (out == NULL) {
        rc = SXM_E_FAULT;
    }
    else if (status.service != SXM_SERVICE_OK) {
        ERROR_API("service unavailable");
        rc = SXM_E_STATE;
    }
    else {
        WxaDBRowClass1 db_out;
        memset(out, 0, sizeof(*out));
        memset(&db_out, 0, sizeof(db_out));

        WXA_DB_LOCK(&service->db);

        rc = sxm_wxa_db_query_cls1(&service->db,
                                   &service->db.stable,
                                   WXA_ALERT_LOCATION_TABLE(code),
                                   (byte)lang,
                                   WXA_ALERT_LOCATION_STATE(code),
                                   WXA_ALERT_LOCATION_CODE(code),
                                   &db_out,
                                   NULL, NULL);
        if (rc == SXM_E_OK) {
            SXMPoint *psxm_point = &out->points.items[0];
            const SXMFixPoint *pwxa_point;
            const SXMFixPoint *pwxa_pointe;

            out->type = (SXMWXAlertLocationType)WXA_ALERT_LOCATION_TABLE(code);
            out->state = WXA_ALERT_LOCATION_STATE(code);
            out->locid = WXA_ALERT_LOCATION_CODE(code);
            strncpy(&out->extref[0], db_out.extref, sizeof(out->extref) - 1);
            strncpy(&out->exttype[0], db_out.exttype, sizeof(out->exttype) - 1);
            strncpy(&out->text[0], db_out.ltext, sizeof(out->text) - 1);
            if (db_out.points_count > ARRAY_SIZE(out->points.items)) {
                out->points.count = ARRAY_SIZE(out->points.items);
                WARN_EXT("The location's polygon is too detailed. "
                         "It has %u points and shrunk down to %u",
                    (uint)db_out.points_count, (uint)out->points.count);
            }
            else {
                out->points.count = db_out.points_count;
            }
            pwxa_pointe = &db_out.points[out->points.count];

            for (pwxa_point = &db_out.points[0]; pwxa_point < pwxa_pointe;
                 ++psxm_point, ++pwxa_point)
            {
                psxm_point->lat = WXA_DB_TO_FLOAT(pwxa_point->lat);
                psxm_point->lon = WXA_DB_TO_FLOAT(pwxa_point->lon);
            }
        }

        WXA_DB_UNLOCK(&service->db);
    }

    LEAVE_API("%s", sxm_sdk_format_result((int)rc));
    UNLOCK(apimutex);
    return (int)rc;
}

/***************************************************************************//**
 * This function can be used to aid in debugging by setting the desired debug level
 * for the service. This will enable Trace information.
 *
 * \param[in] debugLevel    Level of debugging desired.
 *
 * \retval SXM_E_OK     The debug level has been changed.
 * \retval SXM_E_STATE  Service is not running.
 *
 ******************************************************************************/
int sxm_wxalerts_set_debug(int debugLevel)
{
    SXMResultCode rc;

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
    return (int)rc;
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
int sxm_wxalerts_get_debug(int *pDebugLevel)
{
    SXMResultCode rc;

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

    LEAVE_API("%s", sxm_sdk_format_result((int)rc));
    UNLOCK(apimutex);
    return (int)rc;
}
