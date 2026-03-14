/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_pix.c
 * \author Leslie French, David Franklin
 * \date 8/20/2013
 *
 * Implementation of the SiriusXM SDK for Album Art (SXM Pix). This includes all
 * API's needed to implement Pix using SXe.
 ********************************************************************************/

#include "sxm_pix_internal.h"

#if SXM_USE_PIX
/* certain Compile Time options must be selected for Pix to work. Let's validate them here */
#if !(SXM_PIX_RT_A) && !(SXM_PIX_RT_B) && !(SXM_PIX_RT_C)
#error A Pix Real Time Option must be defined.
#endif

#if !(SXM_PIX_CD_A) && !(SXM_PIX_CD_B)
#error A Pix Channel Default Option must be defined.
#endif

#if !(SXM_PIX_SD_A) && !(SXM_PIX_SD_B)
#error A Pix Service Default Option must be defined.
#endif

/*
 * Status indicates if the Pix service is running, and if the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};
/*
 * A pointer to the service structure for Pix.
 */
static PixService *service = NULL;

/*
 * A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/*******************************************************************************//**
 * This function calls the defined callback function for the function sxm_pix_start.
 * The module-level callback is described in the “Error Detection and Reporting” section 
 * of the SX-9845-0340 Introduction Design Guide. 
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional, not used here.
 *
 ********************************************************************************/
static void sxm_pix_report_up(int type, int param, ptr dsuser) {

    UNUSED_VAR(dsuser);

    CALLB_API("type: %d, param: %d, dsuser: %p", type, param, dsuser);

    service->callback(type, param);
}

/*******************************************************************************//**
 *
 * \brief Starts the SXM PIX service
 *
 * First it checks to see if the service has already started. If not then it
 * initializes information about the PIX service, then starts the  SXM PIX protocol
 * decoder and low level functions. When successful pix data collection will start.
 * 
 * \param[in] callback      A callback function defined by the OEM developer to be called
 *                          when the service needs to report some information after a successful start.
 * \param[in] debugLevel    Set the service debug level. This should be set to 0 for release code.
 *
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_STATE      Service is already running, or SDK framework has not been initialized,
 *                          or Link has not been established.
 * \retval SXM_E_PIPE       Failed due to Low Level Interface Pipe error.
 * \retval SXM_E_FAULT      Service pointer is NULL.
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval SXM_E_THREAD     Failed due to error starting the pix thread.
 * \retval SXM_E_RESOURCE   Internal messaging queue creation failure. Possible causes:
 *                          service structure not initialized correctly, queue size is 0,
                            not able to initialize the semaphore.
 * \retval SXM_E_NO_DB      Failed because tfile does not exist.
 * \retval SXM_E_BAD_DB     Failed because tfile is corrupt.
 *
 ********************************************************************************/
int sxm_pix_start(void (*callback)(int, int), int debugLevel) {
    int rc;
    SXMStatus sdk_status;

    LOCK(apimutex);
    ENTER_START_API(debugLevel,
                    "callback: %p, debugLevel: %d",
                    callback, debugLevel);

    if (status.service != SXM_SERVICE_STOPPED) {
        ERROR_API("not startable (state=%d)", status.service);
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_STATE));
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    // the SDK must be OK, otherwise return "state" error
    sxm_sdk_status(&sdk_status);
    if (sdk_status.service != SXM_SERVICE_OK) {
        ERROR_API("SDK not started");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_STATE));
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    // the SXi Link must be OK, otherwise return "state" error
    sxm_sxi_status(&sdk_status);
    if (sdk_status.service != SXM_SERVICE_OK) {
        ERROR_API("SXi not started");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_STATE));
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    // callback must not be NULL
    if (callback == NULL) {
        ERROR_API("callback is NULL");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_FAULT));
        UNLOCK(apimutex);
        return SXM_E_FAULT;
    }

    service = (PixService*)sxe_calloc(1, sizeof(PixService));
    if (service == NULL) {
        ERROR_API("Failed to allocate memory for service");
        LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(SXM_E_NOMEM));
        UNLOCK(apimutex);
        return SXM_E_NOMEM;
   }

    switch (0) { default: {
        /* create data protection mutex */
        if (sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR) != SXM_EPAL_OK) {
            ERROR_API("Failed to init data mutex");
            rc =  SXM_E_RESOURCE;
            break;
        }

        /* initialize the debug level */
        service->ds.debug_level = (uint)debugLevel;

        /* initialize service and create the pix service object */
        service->ds.status = &status;
        service->ds.substate_mutex = &apimutex;
        service->callback = callback;

        /* initialize personal callback */
        service->ds.queue_callback = &sxm_pix_msg_handler;

        /* default filter action is for callback on all SID/PID images found */
        service->requestFilter = SXM_PIX_REQUEST_FILTER_ALL;

        service->ds.maxau = SXM_PIX_AU_SIZE_MAX;
        service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        service->ds.report = &sxm_pix_report_up;
        service->ds.complete = &sxm_pix_complete_au;
        service->ds.dsis[0].dsi = SXM_PIX_DSI;
        BITSALL(service->ds.dsis[0].filter);
        strncpy(service->ds.service, SXM_PIX_SERVICE_NAME, sizeof(service->ds.service) - 1);

        // if protocol starts,..start the lli
        rc = sxm_pix_protocol_start(service);
        if (rc != SXM_E_OK) {
            sxm_mutex_destroy(&service->service_mutex);
            ERROR_API("Protocol start failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_pix_lli_start(service);
        if (rc != SXM_E_OK) {
            sxm_pix_protocol_stop();
            sxm_mutex_destroy(&service->service_mutex);
            ERROR_API("LLI start failed (%s)", sxm_sdk_format_result(rc));
        }
    }}

    if (rc != SXM_E_OK) {
        if (service != NULL) {
            sxe_free(service);
            service = NULL;
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Gets the service status
 * 
 * This function passes the current state and subscription status of the service 
 * to the OEM developer.
 * First validate the provided pointer. If it is good then populate it with the
 * current status information. Possible values are shown in sxm_common.h
 * 
 * \param[out] ret   SXMStatus pointer - provided by the developer. This structure is filled
 *                   with the service system level and substate level states.
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
int sxm_pix_status(SXMStatus *ret) {
    int rc;

    if (ret != NULL) {
        /* fill the caller-supplied memory with the current status */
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

/**********************************************************************//**
 *
 * \brief Reports the current version of the service database
 *
 * This function reports the current version of the Pix service database.
 *
 * \param[out] pVersion  A place holder for the PIX DB version.
 *
 * \retval SXM_E_OK     Version was provided.
 * \retval SXM_E_FAULT  NULL pointer passed in.
 * \retval SXM_E_STATE  The service has not been started.
 *
 ************************************************************************/
 int sxm_pix_get_version(uint *pVersion) {
    int rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("pVersion: %p", pVersion);

    if (NULL == pVersion) {
        rc = SXM_E_FAULT;
    }
    else
    {
        *pVersion = 0;

        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
        }
        else {
            // return database version
            *pVersion = service->l.h.h.version;
            DEBUG_API("version=%u", *pVersion);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Stops the Pix service
 * 
 * This function stops the SXM PIX service and cleans up memory.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
 * \retval SXM_E_STATE  Service already stopped.
 * \retval SXM_E_FAULT  NULL pointer for service encountered.
 *
 ********************************************************************************/
int sxm_pix_stop(void) {
    int rc;
    uint debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);
    ENTER_API("");

    /* if service already stopped then there is nothing to do */
    if  (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else {
        /* stop the service protocol and low level interface and free memory */
        status.service = SXM_SERVICE_STOPPING;
        UNLOCK(apimutex);
        rc = sxm_pix_lli_stop();
        LOCK(apimutex);
        if (rc == SXM_E_OK)
        {
            sxm_pix_protocol_stop();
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

/*******************************************************************************//**
 * \brief Notify request routine
 * 
 * This function notifies request routine that set up a callback function has
 * completed.
 * 
 * \param[in]    pData      Pointer to message data.
 ********************************************************************************/
static void pix_release_msg(void * pData)
{
    RequestMsg *reqdata = *((RequestMsg **)pData);
    (void)sxm_sem_post(&reqdata->sem);
}

/*****************************************************************************//**
 *
 * \brief Sets up a service request
 * 
 * This function sets up a callback function for the service. 
 * No user interaction is required once the service has started. The callback is 
 * defined by the developer.
 *
 * \param[in] callback      The OEM Developer provided callback function for this service.
 * \param[in] requestFilter Provided by the OEM developer to indicate what will trigger a request
 *                          callback. Possible values are:
 *                          - \ref SXM_PIX_REQUEST_FILTER_ALL - callback for all SID/PIDs.
 *                          - \ref SXM_PIX_REQUEST_FILTER_CURRENT - callback for current channel SID/PIDs only.
 *                          - \ref SXM_PIX_REQUEST_FILTER_CURRENT_AND_SMART_FAV - callback for current channel 
 *                              and Smart Favorite channel SID/PIDs.
 *
 * \retval SXM_E_OK        Callback set up correctly.
 * \retval SXM_E_STATE     Service is not running.
 * \retval SXM_E_INVAL     Invalid filter.
 * \retval SXM_E_RESOURCE  Failed to initialize internal resources.
 * \retval SXM_E_NOMEM     Failed to allocate memory.
 * \retval SXM_E_ERROR     General error.
 *
 ********************************************************************************/
int sxm_pix_request(SXMPixRequestCallback callback, byte requestFilter) {
    SXMResultCode rc = SXM_E_OK;
    RequestMsg msg = {NULL, 0, NULL, SXM_E_ERROR};

    LOCK(apimutex);
    ENTER_API("callback: %p, requestFilter: %d", callback, (int)requestFilter);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (requestFilter > SXM_PIX_REQUEST_FILTER_CURRENT_AND_SMART_FAV) {
        ERROR_API("Invalid requestFilter: %u", requestFilter);
        rc = SXM_E_INVAL;
    }
    else
    {
        if (sxm_lli_on_thread(service->lli)) {
            service->requestFilter = requestFilter;
            service->request = callback;
        }
        else {
            rc = sxm_result_from_pal_result(sxm_sem_init(&msg.sem, 0));
            if (SXM_E_OK != rc)
            {
                msg.sem = NULL;
                ERROR_API("Unable to initialize pix request semaphore (rc=%d)", rc);
            }
            else
            {
                msg.callback = callback;
                msg.requestFilter = requestFilter;
                RequestMsg *pmsg = &msg;
                rc = sxm_lli_send_event_custom(service->lli, &pmsg, PIX_REQUEST, sizeof(pmsg),
                    MSG_PRIO_NORMAL_PLUS, &pix_release_msg);
                if (rc != SXM_E_OK)
                {
                    ERROR_LLI("Failed to send PIX_REQUEST message, rc=%d", rc);
                    (void)sxm_sem_destroy(&msg.sem);
                    msg.sem = NULL;
                }
            }
        }
    }

    UNLOCK(apimutex);

    if (msg.sem != NULL)
    {
        (void)sxm_sem_wait(&msg.sem);
        (void)sxm_sem_destroy(&msg.sem);
        rc = msg.rc;
    }
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts a image
 * 
 * This function handles finding a SXM PIX image for the requested SID/PID.
 * Memory will be searched for an image with a matching SID/PID combination. If the 
 * image is found then it is copied into the user-provided memory. If no image is found, 
 * then the Default Images will be checked for an image for the given SID. If an image is 
 * found then it is copied into the user-provided memory. If there is no matching Default 
 * Image then the Service Default image will be copied into the user-provided memory.
 *
 * \param[in] sid   Indicates the SXM SID being requested.
 * \param[in] pid   Indicates the SXM PID being requested.
 * \param[out] ret  Provided by the OEM developer as free space to copy the selected jpeg image into.
 *
 * \retval SXM_E_OK     Image found.
 * \retval SXM_E_FAULT  User-provided SXIImage memory is NULL.
 * \retval SXM_E_INVAL  Invalid SID provided.
 * \retval SXM_E_NOENT  No image could be found. This indicates a problem with NVM as no tfile or
 *                      default image was found.
 * \retval SXM_E_STATE  Service is not running.
 * \retval SXM_E_NOENT  No image found.
 *
 ********************************************************************************/
int sxm_pix_extract_image(ushort sid, uint pid, SXMPixImage *ret) {
    int rc;

    LOCK(apimutex);
    ENTER_API("sid: %u, pid: %u, ret: %p", sid, pid, ret);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* first make sure the request SID is valid and memory has been provided for the image */
    else if (NULL == ret) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    }
    else if (sid > SXM_PIX_MAX_SID) {
        ERROR_API("Invalid sid: %u", sid);
        rc = SXM_E_INVAL;
    }
    else {
        rc = sxm_pix_protocol_extract(sid, pid, ret);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Sets the selected SID
 *
 * This function informs the service what the current SID is set to.
 * The Pix Set Current SID routine is called to set the current selected SID.It
 * should be called any time the current tuned SID is changed. When \ref SXM_PIX_BUFF_CNT_ENABLED
 * is set and the request filter is set to either \ref SXM_PIX_REQUEST_FILTER_CURRENT or
 * \ref SXM_PIX_REQUEST_FILTER_CURRENT_AND_SMART_FAV then the value set in this function will be
 * used by the request filter to determine when to call the notification routine. If
 * \ref SXM_PIX_BUFF_CNT_ENABLED is not set then the Pix Set Current SID routine is needed for two
 * additional purposes. First, it is used to collect and store images for Instant Replay 
 * playback (UIRR Option BF-A and BF_B). Second, it is used to collect images when user memory 
 * constraints allow for collection of images for the current SID only (UIRR Option RT-C).
 * The function sets the value as the SID to monitor. Images saved for the previous SID will be deleted 
 * as necessary.
 *
 * \param[in] sid   The current tuned SID.
 *
 * \retval SXM_E_OK     SID was saved.
 * \retval SXM_E_INVAL  An invalid SID was passed and cannot be saved.
 * \retval SXM_E_STATE  Service is not running.
 *
 * \note    This is needed for two cases.
 * 1. System has minimal memory and the service needs to know what SID
 *    is tuned so images for that SID will be requested and stored.
 * 2. System is implementing IR (Instant %Replay) and needs to know which
 *    SID to store images for IR use.
 *
 ********************************************************************************/
int sxm_pix_set_current_sid(ushort sid) {

    int rc;

    LOCK(apimutex);
    ENTER_API("sid: %u", sid);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (sid > SXI_SP_MAX_SID) {
        ERROR_API("Invalid sid: %u", sid);
        rc = SXM_E_INVAL;
    }
    else {
        rc = sxm_pix_set_new_sid(sid);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Updates a list of Smart Favorites
 *
 * This function saves a list of Smart Favorites passed from the user into the Pix Smart
 * Favorites list. It should be called any time a new SID is set as a Smart Favorite,
 * such as Replay, TuneScan, etc. When \ref SXM_PIX_BUFF_CNT_ENABLED is set and the request
 * filter is set to \ref SXM_PIX_REQUEST_FILTER_CURRENT_AND_SMART_FAV then the value set in
 * this function will be used by the request filter to determine when to call the notification
 * routine. If \ref SXM_PIX_BUFF_CNT_ENABLED is not set then the Pix %Update Smart Favorite List routine
 * is needed for two additional purposes. First, it is used to collect and store images for playback
 * (UIRR Option BF-A). Second, it is used to collect images when user memory constraints allow for
 * collection of images for Favorites only (UIRR Option RT-B). The function provides a list of SIDs
 * to monitor as a Smart Favorites list.
 *
 * \param[out] favList   Pointer to an array of Smart Favorite SIDs (size 20).
 *
 * \retval SXM_E_OK             List was saved.
 * \retval SXM_E_FAULT          NULL pointer passed to function.
 * \retval SXM_E_STATE          Service is not running.
 * \retval SXM_E_UNSUPPORTED    API is unsupported.
 * \retval SXM_E_NOENT          The SID was NOT found in the list.
 *
 * \note    This is needed for two cases.
 * 1. System has minimal memory and the service needs to know what SID is
 *    tuned so images for that SID will be requested and stored.
 * 2. System is implementing IR (Instant %Replay) and needs to know which
 *    SID to store images for IR use.
 *
 * \note
 * Note that if UIRR Option RT-C is selected at build-time then this function 
 * has no purpose and will just return SXM_NOENT to indicate no entry was accepted.
 *
 ********************************************************************************/
int sxm_pix_update_smart_fav_list(ushort *favList) {
    int rc;

    LOCK(apimutex);
    ENTER_API("favList: %p", favList);

    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else {
#if SXM_PIX_RT_C
        rc = SXM_E_UNSUPPORTED;
#else
        if (favList != NULL) {
            rc = sxm_pix_set_new_smart_fav_list(favList);
        }
        else {
            ERROR_API("NULL favList");
            rc = SXM_E_FAULT;
        }
#endif
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * 
 * \brief Sets debugging level
 * 
 * This function can be used to aid in debugging by setting the desired debug level 
 * for the service. This will enable Trace information.
 *
 * \param[in] debugLevel    Level of debugging desired.
 *
 * \retval SXM_E_OK     The debug level has been changed.
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
int sxm_pix_set_debug(int debugLevel)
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
 * 
 * \brief Gets debugging level
 * 
 * This function reports the debug level for the service, if it has been set.
 *
 * \param[out] pDebugLevel  Caller-provided pointer for the returned debug level.
 *
 * \retval SXM_E_OK     Debug Level found.
 * \retval SXM_E_STATE  Service is not running.
 * \retval SXM_E_FAULT  Caller-provided pointer is NULL.
 *
 ********************************************************************************/
int sxm_pix_get_debug(int *pDebugLevel)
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
#endif
