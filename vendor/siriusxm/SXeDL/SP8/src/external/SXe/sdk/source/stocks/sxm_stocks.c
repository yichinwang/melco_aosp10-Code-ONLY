/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * 
 * \file sxm_stocks.c
 * \author Leslie French, Alexander Pylchagin
 * \date 8/20/2013
 *
 * Implementation of the SXM SDK Stocks Service (XMAppID)
 *
 ******************************************************************************/

#define DEBUG_TAG "stocks"

#include "sxm_sdk.h"
#include "sxm_stocks_internal.h"

/** Status indicates if the service is running, and if
 * the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for WxAlerts.
 */
static StocksService *service = NULL;

/** A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;


/************************************************************************
 *                                                                      *
 *            Function Predefinitions                                   *
 *            =======================                                   *
 *                                                                      *
 ************************************************************************/
static SXMResultCode sxm_stocks_stop_unsafe(void);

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
static void sxm_stocks_report_up(int type, int param, ptr dsuser)
{
    UNUSED_VAR(dsuser);

    CALLB_API("type: %d, param: %d, dsuser: %p", type, param, dsuser);

    /* Per Imp_Stock_015 */
    if ((type == SXM_CALLBACK_SUBS) && (param != SXM_SUBS_FULL)) {
        status.substate = param = SXM_SUBS_NONE;
    }

    service->callback(type, param);
}

/***************************************************************************//**
 *
 * Starts the Stocks Ticker data service
 *
 * First it checks to see if the service has already started. If not then it
 * initializes information about the WxAlerts service, then starts the WxAlerts
 * protocol decoder and low level functions. When successful WxAlerts data
 * collection will start.
 *
 * In addition to standard module callback type, this service provides specific
 * one called \ref SXM_CALLBACK_STOCKS type which is called from within the SDK 
 * whenever either a stock symbol tables set or stocks data provider information
 * is changed.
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
 * \retval SXM_E_FAULT      NULL parameter(s).
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval SXM_E_NO_DB      The stocks database file is absent.
 * \retval SXM_E_BAD_DB     The stocks database file is corrupted or unsupported.
 *
 ******************************************************************************/
int sxm_stocks_start(void (*callback)(int, int),
                     int debugLevel)
{
    SXMResultCode rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_START_API(debugLevel, "callback: %p, debugLevel: %d", callback, debugLevel);

    if (callback) {
        SXMStatus sxe_status;

        // the SDK must be OK, otherwise return "state" error
        sxm_sdk_status(&sxe_status);
        if (sxe_status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
        }
        else {
            sxm_sxi_status(&sxe_status);
            if (sxe_status.service != SXM_SERVICE_OK) {
                rc = SXM_E_STATE;
            }
        }
    }
    else {
        rc = SXM_E_FAULT;
    }

    if (rc != SXM_E_OK) {
        // do nothing
    }
    else if (status.service != SXM_SERVICE_STOPPED) {
        ERROR_API("Already started");
        rc = SXM_E_STATE;
    }
    else {
        service = (StocksService*)sxe_calloc(1, sizeof(StocksService));
        if (NULL == service) {
            ERROR_API("StocksService allocation failed");
            rc = SXM_E_NOMEM;
        }
        else {
            service->ds.debug_level = (uint)debugLevel;

            DEBUG_API("\n"
                "\tStocksService = %d\n"
                "\tStocksDB = %d\n"
                "\tStocksCollection = %d\n"
                "\tStocksRequest = %d\n"
                "\tStocksDBRoot = %d\n"
                "\tStocksDBGroup = %d\n"
                "\n",
                sizeof(StocksService),
                sizeof(StocksDB),
                sizeof(StocksCollection),
                sizeof(StocksRequest),
                sizeof(StocksDBRoot),
                sizeof(StocksDBGroup));

            service->ds.status = &status;
            service->ds.substate_mutex = &apimutex;
            service->callback = callback;

            sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR);

            // create the SXM-stocks service object
            // maxau = 0 passes up the raw link-level packets and
            // does not try re-assembly
            service->ds.maxau = 0;
            service->ds.minau = XMAPP_HDR_BYTELEN + XMAPP_CRC_BYTELEN;
            service->ds.report = sxm_stocks_report_up;
            service->ds.complete = sxm_stocks_complete_au;

            service->ds.dsis[0].dsi = 500;
            BITSALL(service->ds.dsis[0].filter);
            strcpy(service->ds.service, STOCKS_SERVICE_NAME);

            // if protocol starts,..start the lli
            rc = sxm_stocks_protocol_start(service);
            if (rc == SXM_E_OK) {
                SXMTimerOptions timer_opt = { sxm_stocks_protocol_timer, STOCKS_REQUEST_PRICES_CHECK_PERIOD };
                rc = sxm_lli_start(&service->ds, &service->lli, NULL, &timer_opt);
            }

            if (rc != SXM_E_OK) {
                (void) sxm_stocks_stop_unsafe();
            }
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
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
 * \retval SXM_E_FAULT  NULL parameter
 *
 ******************************************************************************/
int sxm_stocks_status(SXMStatus *ret)
{
    SXMResultCode rc;
    if (ret) {
        LOCK(apimutex);
        *ret = status;
        UNLOCK(apimutex);
        rc = SXM_E_OK;
    }
    else {
        rc = SXM_E_FAULT;
    }
    return rc;
}

/***************************************************************************//**
 * This function stops the Stocks service and release all allocated resources.
 *
 * \note This function does the stop in not thread-safe manner and shall be
 *       use by service's internals.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
 *
 ******************************************************************************/
static SXMResultCode sxm_stocks_stop_unsafe(void)
{
    SXMResultCode rc, llirc;
    const uint debugLevel = DEBUG_VAR;
    const int status_service = status.service;

    UNUSED_VAR(debugLevel);

    ENTER_API("");
    status.service = SXM_SERVICE_STOPPING;
    UNLOCK(apimutex);
    llirc = rc = sxm_lli_stop(service->lli);
    LOCK(apimutex);
    /* if this is BUSY we can't stop the service here */
    if (rc != SXM_E_BUSY) {
        StocksService *objToRemove = service;
        sxm_stocks_protocol_stop();
        sxm_mutex_destroy(&objToRemove->service_mutex);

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

    LEAVE_START_API(debugLevel, "%s, llirc=%s",
        sxm_sdk_format_result(rc), sxm_sdk_format_result(llirc));
    return rc;
}

/***************************************************************************//**
 * This function stops the Stocks service and release all allocated resources.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
 * \retval SXM_E_STATE  Service is not started.
 *
 ******************************************************************************/
int sxm_stocks_stop(void)
{
    SXMResultCode rc;
    LOCK(apimutex);
    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else {
        rc = sxm_stocks_stop_unsafe();
    }
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * The request routine submits a request and starts collecting price data.
 *
 * The function creates request for the set of provided stocks indexes which \b all
 * shall be valid (known) by the service.
 *
 * \param[in] ids a pointer to a array of stocks indexes which
 *                application is interested in.
 * \param[in] count number of indexes addressed by the \a ids array and
 *                  shall be greater than 0.
 * \param[in] notification a pointer to the notification callback routine
 * \param[in] ctx application data which will be passed during
 *                each callback execution.
 * \param[out] handle collection handler in case of success
 *
 * \retval SXM_E_OK      Request has been created
 * \retval SXM_E_BUSY    Maximum requests active.
 * \retval SXM_E_FAULT   NULL parameter or number of indexes addressed by 
 *                       \a ids passed via \a count is 0.
 * \retval SXM_E_INVAL   Invalid parameter (some of indexes are unknown)
 * \retval SXM_E_STATE   Service in wrong state
 * \retval SMX_E_NOMEM   There is no memory to make a request
 *
 ******************************************************************************/
int sxm_stocks_request(ushort* ids, ushort count,
                       void (*notification)(ptr, ushort, ptr),
                       ptr ctx, ptr *handle)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("ids: %p, count: %u, notification: %p, ctx: %p, handle: %p",
              ids, (int)count, notification, ctx, handle);

    if (!notification || !ids || !count || !handle) {
        rc = SXM_E_FAULT;
    }
    else if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else {
        rc = sxm_stocks_protocol_request(ids, count, notification, ctx, handle);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Modifies set of symbols by new one for the request
 *
 * The modify routine can be used to change the set of stocks indexed which
 * are being collected and extracted of an active request. The function does
 * validity check for indexes passed to the function and the modification request
 * will be failed if at least one index is unknown by the service at time
 * of function call.
 *
 * \param[in] handle request handle to modify
 * \param[in] ids a pointer to a array of stocks indexes which
 *                application is interested in.
 * \param[in] count number of indexes addressed by the ids array.
 *
 * \retval SXM_E_OK      Request has been modified
 * \retval SXM_E_BUSY    Request currently extracting.
 * \retval SXM_E_FAULT   NULL parameter or number of indexes addressed by 
 *                       \a ids passed via \a count is 0.
 * \retval SXM_E_INVAL   Invalid parameter (some of indexes are unknown or
 *                       handle is not what the \ref sxm_stocks_request provided)
 * \retval SXM_E_STATE   Service in wrong state
 * \retval SMX_E_NOMEM   There is no memory to make a request modification
 *
 ******************************************************************************/
int sxm_stocks_modify(ptr handle, ushort* ids, ushort count)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("handle: %p, ids: %p, count: %u)", handle, ids, (int)count);

    if (!ids || !count || !handle) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = (status.service != SXM_SERVICE_OK) ?
            SXM_E_STATE : sxm_stocks_protocol_modify(handle, ids, count);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Removes request
 *
 * The remove routine deletes a request.
 *
 * \param[in] handle request handle to remove
 *
 * \retval SXM_E_OK      Request has been removed
 * \retval SXM_E_BUSY    Request currently extracting.
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_INVAL   Invalid request handle provided
 * \retval SXM_E_STATE   Service in wrong state
 *
 ******************************************************************************/
int sxm_stocks_remove(ptr handle)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("handle: %p", handle);

    if (!handle) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = (status.service != SXM_SERVICE_OK) ?
                SXM_E_STATE : sxm_stocks_protocol_remove(handle);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Starts prices extraction
 *
 * The Begin routine starts an extraction. During extraction the service may
 * change the prices content with corresponding notifications to the application,
 * to let the application get the latest data during extraction.
 *
 * \param[in] handle a valid request handle
 *
 * \retval SXM_E_OK      Extraction has been started
 * \retval SXM_E_BUSY    Request currently extracting.
 * \retval SXM_E_FAULT   NULL parameter
 * \retval SXM_E_INVAL   Invalid request handle provided
 * \retval SXM_E_STATE   Service in wrong state
 *
 ******************************************************************************/
int sxm_stocks_begin(ptr handle)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("handle: %p", handle);

    if (!handle) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = (status.service != SXM_SERVICE_OK) ?
                SXM_E_STATE : sxm_stocks_protocol_begin(handle);

    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Extracts price for certain index
 *
 * All prices are extracted into SXMStockObject by call to the following 
 * function. A single call to this function allows extracting price only
 * for one stocks quote. The application shall call this function as many
 * times as many indexes application wishes to be updated with current prices.
 *
 * \param[in] handle request handle
 * \param[in] index index of the stocks symbol to fetch the price data for.
 * \param[out] out a pointer to the SXMStockObject which is filled in
 *                 by the service.
 *
 * \retval SXM_E_OK    The price has been extracted
 * \retval SMX_E_NOENT There is no price for the index due to absence of the index
 *                     within the collection
 * \retval SXM_E_STATE The service in a wrong state OR
 *                     the extraction is not activated.
 * \retval SXM_E_FAULT NULL parameter
 * \retval SXM_E_INVAL Invalid request handle
 *
 ******************************************************************************/
int sxm_stocks_extract(ptr handle, ushort index, SXMStockObject *out)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("handle: %p, index: %u, out: %p", handle, index, out);

    if (!handle || !out) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = (status.service != SXM_SERVICE_OK) ?
                SXM_E_STATE : sxm_stocks_protocol_extract(handle, index, out);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Ends active extraction
 *
 * The end routine terminates the extraction
 *
 * \param[in] handle a valid request handle
 *
 * \retval SXM_E_OK    Extraction has been ended
 * \retval SXM_E_STATE The service in a wrong state OR
 *                     the extraction is not activated.
 * \retval SXM_E_FAULT NULL parameter
 * \retval SXM_E_INVAL Invalid request handle
 *
 ******************************************************************************/
int sxm_stocks_end(ptr handle)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("handle: %p", handle);

    if (!handle) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = (status.service != SXM_SERVICE_OK) ?
                SXM_E_STATE : sxm_stocks_protocol_end(handle);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Maps Stock symbol name to the index
 *
 * In addition to the way of getting the full / filtered set of stocks symbols
 * the service provides method for mapping symbol name to the index.
 *
 * \sa sxm_stocks_get_symbol sxm_stocks_get_symbols
 *
 * \param[in] name null-terminated string which stock index the application
 *                 is willing to find out.
 * \param[out] index pointer to the variable which will have stock index in
 *                   case of success.
 *
 * \retval SXM_E_OK     Index found and provided.
 * \retval SXM_E_STATE  Service in wrong state.
 * \retval SXM_E_FAULT  NULL parameter.
 * \retval SXM_E_INVAL  Invalid argument (e.g. name is empty)
 * \retval SXM_E_NOENT  The passed name is unknown as stock symbol
 *
 ******************************************************************************/
int sxm_stocks_get_index(const char* name, ushort *index)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("name: %s, index: %p", name ? name : "(null)", index);

    if (!name || !index) {
        rc = SXM_E_FAULT;
    }
    else if (name[0] == '\0') {
        // As far as empty string has no sense as stock
        // symbol name.
        rc = SXM_E_INVAL;
    }
    else {
        rc = (status.service != SXM_SERVICE_OK) ?
                    SXM_E_STATE : sxm_stocks_protocol_get_index(name, index);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Maps Stock index to symbol name
 *
 * In addition to the way of getting the full / filtered set of stocks symbols
 * the service provides method for an index mapping symbol name.
 *
 * \sa sxm_stocks_get_index sxm_stocks_get_symbols
 *
 * \param[in] index stock symbol index to map
 * \param[out] out a pointer to the char buffer which is filled in by
 *                 the SDK in case of success
 * \param[in] size size of the out buffer
 *
 * \retval SXM_E_OK     Symbol name found and provided.
 * \retval SXM_E_STATE  Service in wrong state.
 * \retval SXM_E_FAULT  NULL parameter.
 * \retval SXM_E_NOENT  The passed value is unknown as stock index
 *
 ******************************************************************************/
int sxm_stocks_get_symbol(ushort index, char* out, uint size)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("index: %u, out: %p, size: %u", index, out, size);

    if (!out || !size) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = (status.service != SXM_SERVICE_OK) ?
                SXM_E_STATE : sxm_stocks_protocol_get_symbol(index, out, size);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Provides Stocks Ticker data provider information as null terminated string
 *
 * The application may need to show the information about the stocks ticker data
 * provide. For this purpose the following API is used. In case if the service
 * already received this information it provides null-terminated string.
 * Please note that even if output buffer is smaller than real data, the service
 * will cut the text received from the broadcast and make null-terminated string
 * of requested size
 *
 * \param[out] out a pointer to the char buffer which is filled in
 *                 by the SDK in case of success
 * \param[in] size size of the \a out buffer
 *
 * \retval SXM_E_OK     Success.
 * \retval SXM_E_STATE  Service in wrong state.
 * \retval SXM_E_FAULT  NULL parameter.
 * \retval SXM_E_NOENT The provider data has not been received yet. 
 *
 ******************************************************************************/
int sxm_stocks_get_provider_info(char* out, uint size)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("out: %p, size: %u", out, size);

    if (!out || !size) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = (status.service != SXM_SERVICE_OK) ?
                SXM_E_STATE : sxm_stocks_protocol_get_provider_info(out, size);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Provides full set of known symbols by the service
 *
 * During a request preparation the application will need to provide the
 * user interface element to choose or enter the list of stocks symbols
 * which the user is interested in. On the one hand application should
 * ask user about her or his preferences showing string representation of the
 * symbols and on the other hand, the service and application itself is easier
 * to operate with indexes instead of raw names. In order to fill up the list
 * of available symbols the application can use the following API.
 *
 * Due to a huge amount of symbols which can be reported via the callback
 * application will need to take into account the following aspects:
 * - The sxm_stocks_get_symbols routince is desingned to call symbol_callback()
 *   from the caller context (thread);
 * - Due to amount of stock symbols this process can be pretty long depending
 *   on current symbols set known by the service;
 * - The amount of stocks symbols available at Feb, 2014 are 16114 indexes and
 *   to keep this amount of data as solid block of memory then the application
 *   needs to allocate ~110 KB of memory. However, this just an estimations and
 *   to learn the real memory size required to keep stock symbols set it is
 *   recommended to do double symbols request: first one to fetch all symbols
 *   with their length to calculate required memory block size and the second one -
 *   to fill up allocated memory block by stock symbols together with their indexes. 
 *
 * \param[in] prefix null terminated string provides ability for the application
 *                   to fetch only symbols started with that prefix. In case
 *                   if NULL or empty string is passed the service provides 
 *                   whole list of stock symbols.
 * \param[in] callback a pointer to the callback routine which is called
 *                     for each symbol name
 * \param[in] ctx application data which will be passed during each callback
 *                execution.
 *
 * \retval SXM_E_OK Fetching finished with success
 * \retval SXM_E_STATE Invalid service state
 * \retval SXM_E_FAULT NULL parameter 
 *
 ******************************************************************************/
int sxm_stocks_get_symbols(const char *prefix,
                           BOOL (*callback)(ushort, const char *, byte, ptr),
                           ptr ctx)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("prefix: %s, callback: %p, ctx: %p)",
            prefix ? prefix : "(null)", callback, ctx);

    if (!callback) {
        rc = SXM_E_FAULT;
    }
    else if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else {
        sxm_stocks_protocol_get_symbols(prefix, callback, ctx);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * Returns artificial version of the stock symbol tables set
 *
 * The service is designed to help the application make the decision about
 * symbol tables re-fetch necessity based on unique number (version) which is
 * changed every time when symbol tables are updated. The following method
 * allows application to get this value. Please, note that if this method
 * returns value 0 it means that the tables have never been updated before and
 * the service has only baseline database stocks symbols; all other values
 * belong to updated tables set.
 *
 * \sa sxm_stocks_get_symbols
 *
 * \param[out] version pointer to the variable which will have stock
 *                     symbol tables set version.
 *
 * \retval SXM_E_OK     Success.
 * \retval SXM_E_STATE  Service in wrong state.
 * \retval SXM_E_FAULT  NULL parameter.
 *
 ******************************************************************************/
int sxm_stocks_get_symbols_version(uint *version)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("version: %p", version);

    if (!version) {
        rc = SXM_E_FAULT;
    }
    else if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else {
        rc = sxm_stocks_protocol_get_symbols_version(version);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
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
int sxm_stocks_set_debug(int debugLevel) {
    SXMResultCode rc;

    LOCK(apimutex);

    if (SXM_SERVICE_OK != status.service) {
        rc = SXM_E_STATE;
    }
    else {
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
 * \retval SXM_E_FAULT  NULL parameter.
 *
 ******************************************************************************/
int sxm_stocks_get_debug(int *pDebugLevel)
{
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("pDebugLevel: %p", pDebugLevel);

    if (SXM_SERVICE_OK != status.service) {
        rc = SXM_E_STATE;
    }
    else if (NULL == pDebugLevel) {
        rc = SXM_E_FAULT;
    }
    else {
        *pDebugLevel = (int)service->ds.debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}
