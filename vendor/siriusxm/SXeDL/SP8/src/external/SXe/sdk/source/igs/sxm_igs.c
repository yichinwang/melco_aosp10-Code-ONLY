/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_igs.c
 * \author Leslie French
 * \date 12/16/2013
 *
 * Implementation of the SXM SDK for IGS
 *
 ********************************************************************************/

#define DEBUG_TAG "igs"

#include "sxm_igs_internal.h"

/** Status indicates if the service is running, and if
 * the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for IGS.
 */
static IgService *service = NULL;

/** A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/** Forward declaration
 */
static int igs_save_data(SXMIOStat *pStat, void *pArg);

/***************************************************************************//**
 * This function calls the defined callback function for the
 * function sxm_igs_start.
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional, not used here
 *
 ******************************************************************************/
static void sxm_igs_report_up(int type, int param, ptr dsuser) {

    UNUSED_VAR(dsuser);

    CALLB_API("type: %d, param: %d, dsuser: %p", type, param, dsuser);

    if (service->callback)
        service->callback(type, param);

    return;
}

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
/***************************************************************************//**
 *
 * The start routine starts the channel graphics service.
 *
 * For the service to start successfully, the service must be currently inactive,
 * the SXM SDK must have been started, and the baseline database files must
 * be present and must pass all validation checks.  The Engine-cycle file
 * (cycle file for short) may or may not be present at the time the service
 * is started.  The cycle file retains the OTA database which may be rebuilt
 * from the broadcast if it is not available (or corrupted) when the service 
 * s started.  After a successful return from the start() function, the service
 * is actively receiving the broadcast protocol messages, but it is not until
 * the application invokes the request() function that the OTA database is updated.
 * A valid callback argument (non-NULL) must be specified or the service will not
 * start and an error will be returned.  Note that this callback is for reporting service
 * level status, and as such, is unrelated to the notification callback which is
 * registered by the sxm_ig_request routine.
 *
 * \param[in] callback      A routine that will receive IGS service event indications.
 * \param[in] debugLevel    The debug level for the IGS service.
 *
 * \retval SXM_E_OK         Service is available.
 * \retval SXM_E_STATE      Service is already running or SDK is not started.
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval SXM_E_NO_DB      IGS database does not exist.
 * \retval SXM_E_BAD_DB     IGS database is corrupt.
 * \retval SXM_E_PIPE       Failed due to Low Level Interface Pipe error or failed to create cycle file.
 * \retval SXM_E_FAULT      NULL callback argument.
 * \retval SXM_E_RESOURCE   Resource unavailable. For example, A queue creation or 
 *                          mutex initialization failure. Possible causes: service structure 
 *                          not initialized correctly, queue size is 0, 
 *                          not able to initialize the mutex/semaphore
 *
 ********************************************************************************/
int sxm_igs_start(void(*callback)(int, int), int debugLevel) {
    int rc;
    SXMStatus sdk_status;

    // serialize this API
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

    service = (IgService*)sxe_calloc(1, sizeof(IgService));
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

        if (sxm_mutex_init(&service->request_mutex, SXM_MUTEX_TYPE_RECURSIVE) != SXM_EPAL_OK) {
            sxm_mutex_destroy(&service->service_mutex);
            ERROR_API("Failed to init request mutex");
            rc = SXM_E_RESOURCE;
            break;
        }

        // set the debug level
        service->ds.debug_level = (uint)debugLevel;

        service->ds.status = &status;
        service->ds.substate_mutex = &apimutex;
        service->callback = callback;

        //  create the igs object
        service->ds.maxau = 32768; // max logo size is 32,000
        service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        service->ds.report = &sxm_igs_report_up;
        service->ds.complete = &sxm_igs_complete_au;
        service->ds.iom.pFunc = &igs_save_data;
        service->ds.iom.tQuota = sizeof(IgsSave);
        service->ds.dsis[0].dsi = 311;
        BITSALL(service->ds.dsis[0].filter);
        service->crm = (ushort)(-1);
        service->dsrmb = (ushort)(-1);
        service->dsrmo = (ushort)(-1);
        service->srmb = (ushort)(-1);
        service->srmo = (ushort)(-1);
        service->sections_update = IGS_UPDATE_NONE;
        service->group = SXM_IGS_DEVGROUP;
        strcpy(service->ds.service, "igs");

        // if protocol starts,..start the lli
        rc = sxm_igs_protocol_start(service);
        if (rc != SXM_E_OK) {
            sxm_mutex_destroy(&service->request_mutex);
            sxm_mutex_destroy(&service->service_mutex);
            ERROR_API("protocol start failed (rc=%d)", rc);
            break;
        }

        rc = sxm_igs_lli_start(service);
        if (rc != SXM_E_OK) {
            sxm_igs_protocol_stop();
            sxm_mutex_destroy(&service->request_mutex);
            sxm_mutex_destroy(&service->service_mutex);
            ERROR_API("lli start failed (rc=%d)", rc);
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

/***************************************************************************//**
 *
 * This function returns status.
 *
 * Pass the current status of the service to the OEM developer. First validate
 * the provided pointer. If it is good then populate it with the
 * current status information. Possible values are shown in sxm_common.h
 *
 * \param[out] pStatus   SXMStatus pointer - provided by the developer.
 *                       This structure is filled with the service system level
 *                       and substate level states when the return status value is
 *                       SXM_E_OK.
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
int sxm_igs_status(SXMStatus *pStatus) {
    int rc;

    if (pStatus != NULL) {
        /* fill the caller-supplied memory with the current status */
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

/***************************************************************************//**
 *
 * This function stops the IGS service.
 *
 * This function stops the IGS service and release all allocated resources. The
 * cycle file cached service data is optionally committed to memory at this time 
 * based on the value of auto_save_on_stop. The routine will block
 * if there is an extraction currently in progress, and will fail if it is called
 * from within a notification callback routine.
 * An unrecoverable SXe service event has occurred when calling the sxm_igs_stop
 * function when either the return status code of SXM_E_STATE or SXM_E_BUSY is
 * returned with that status.service being SXM_SERVICE_OK. In this event, the
 * application developer shall reset the SXe system so that the service(s) and
 * the supporting framework can be reinitialized to a pristine condition.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
 * \retval SXM_E_STATE  Service is not started.
 *
 ********************************************************************************/
int sxm_igs_stop(void) {
    int rc;
    uint debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);
    ENTER_API("");

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        // set service state to 'stopping'
        status.service = SXM_SERVICE_STOPPING;

        UNLOCK(apimutex);
        rc = sxm_igs_lli_stop();
        LOCK(apimutex);
        if (rc == SXM_E_OK)
        {
            sxm_igs_protocol_stop();

            sxm_mutex_destroy(&service->request_mutex);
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

/************************************************************************
 *                                                                        *
 *            Requests                                                    *
 *            ========                                                    *
 *                                                                        *
 ************************************************************************/

/***************************************************************************//**
 *
 * Rregister/unregister notification callback.
 *
 * The user callback function will be invoked by the collection thread
 * on any change in the OTA IGS database, if change notification is requested for
 * that particular Service ID (SID) or Category ID (CID). A change notification
 * is requested by setting the SID and/or CID masks in the SXMIgsRequest
 * structure pointed to by the _request_ argument. A NULL _request_ argument
 * indicates that all changes are to be reported.
 * The first parameter to the callback function is the _class_ argument, which
 * may be SXM_IMAGE_CHANNEL, or SXM_IMAGE_CATEGORY. Second parameter
 * to the callback is the image type, which may be SXM_IGS_BACKGROUND(for channel
 * background or category) or SXM_IGS_PRIMARY(for channel logo).
 * For SXM_IMAGE_CHANNEL callbacks, the third paramater is a Service ID.
 * For SXM_IMAGE_CATEGORY callbacks, the second paramter is a Category ID.
 * The user callback function executes in collection context, and must be fast.
 * The callback function will typically ignore any uninteresting callbacks,
 * and record the interesting ones for deferred processing when back in
 *.application context.
 * If the callback function pointer argument is NON-NULL, the callback
 * function is registered. If the callback function pointer argument is
 * NULL, the callback is unregistered.
 *
 * \param[in] request   Pointer to the request filter (may be NULL).
 * \param[in] callback  The notification routine pointer (may be NULL).
 *
 * \retval SXM_E_OK      Request is accepted.
 * \retval SXM_E_STATE   Service in wrong state.
 *
 ********************************************************************************/
int sxm_igs_request(SXMIgsRequest *request, void (*callback)(int sxm_class, int type, int id)) {

    int rc = SXM_E_OK;

    LOCK(apimutex);

    // check service state
    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("service unavailable");
        UNLOCK(apimutex);
        return SXM_E_STATE;
    }

    LOCK(service->request_mutex);
    ENTER_API("request: %p, callback: %p", request, callback);

    if (callback) {
        DEBUG_API("registering callback handler");
        service->request_callback = callback;
        service->request = request;
    } else {
        service->request_callback = NULL;
        service->request = NULL;
        DEBUG_API("unregistering callback handler");
    }

    UNLOCK(service->request_mutex);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function processes Graphic Image Requests.
 *
 * Individual IGS images are returned in the SXMIgsImage service object.
 * The image class argument may be specified as SXM_IMAGE_CATEGORY or
 * SXM_IMAGE_CHANNEL. If SXM_IMAGE_CATEGORY is specified,.the id argument
 * is treated as a Category ID. If SXM_IMAGE_CHANNEL is specified, the id
 * argument is treated as a Service ID. The SXM_IMAGE_CHANNEL class is further
 * qualified by an image type, one of SXM_IGS_PRIMARY (which is a primary logo
 * image), and SXM_IMAGE_SECONDARY (which is a secondary logo image), and
 * SXM_IGS_BACKGROUND (which is a channel background image). Also note that the
 * SXM_IGS_BACKGROUND type is implied for the SXM_IMAGE_CATEGORY class.
 * Secondary logo images are NOT currently supported by this API, and will
 * return SXM_E_NOENT for secondary image requests for valid Service IDs.
 *
 * \param[in] sxm_class     Image class.
 * \param[in] type          Image type.
 * \param[in] id            Image ID.
 * \param[out] image        Pointer to SXMIgsImage object.
 *
 * \retval SXM_E_OK         SXMIgsImage contains image and image meta-data.
 * \retval SXM_E_STATE      Service is not active.
 * \retval SXM_E_FAULT      NULL parameter.
 * \retval SXM_E_INVAL      Image class or type is invalid.
 * \retval SXM_E_NOENT      Image entry does not exist.
 *
 * \note  This function locks the graphics database. It must not be
 *        invoked in request callback context, otherwise the application will
 *        deadlock.
 *
 ********************************************************************************/
int sxm_igs_get_graphic(SXMIgsImageClass sxm_class, SXMIgsImageType type, int id, SXMIgsImage *image) {

    int err;

    LOCK(apimutex);
    ENTER_API("sxm_class: %d, type: %d, id: %d, image: %p",
              sxm_class, type, id, image);

    if (status.service != SXM_SERVICE_OK)
    {
        ERROR_API("service unavailable (state=%d)", status.service);
        err = SXM_E_STATE;
    }
    else if (image != NULL)
    {
        err = sxm_igs_protocol_get_image(sxm_class, type, id, image, FALSE);
    }
    else
    {
        err = SXM_E_FAULT;
    }

    LEAVE_API("%s", sxm_sdk_format_result(err));
    UNLOCK(apimutex);
    return err;
}

/***************************************************************************//**
 *
 * This function processes Graphic Image Requests by reference ID.
 *
 * This allows to get image with requested reference ID passed by SXMIgsImageId.
 * Valid reference ID value for background image from 0 to 63, for logo from
 * 0 to 383. Reference ID for default image is 0. This function can be used
 * to get default image (logo or background) with reference ID = 0.
 *
 * \param[in] image_id     Pointer to a SXMIgsImageId with input reference
 *                         ID(valid value for background image from 0 to 63, for logo
 *                         from 0 to 383) and with input image spec to specify background
 *                         or logo image is referenced this ID.
 * \param[out] image    Pointer to SXMIgsImage Record which is filled in by the call
 *                         with the image and meta data of image except id(SID for channel
 *                         class, CID for category class) , id will be invalid.
 *
 * \retval SXM_E_OK        SXMIgsImage contains image and image meta-data.
 * \retval SXM_E_STATE     Service is not active.
 * \retval SXM_E_FAULT     NULL parameter.
 * \retval SXM_E_INVAL     Reference ID is invalid.
 * \retval SXM_E_NOENT     Image entry does not exist.
 *
 * \note  This function locks the graphics database. It must not be
 *        invoked in request callback context, otherwise the application will
 *        deadlock.
 *
 ********************************************************************************/
int sxm_igs_get_graphic_by_ref(const SXMIgsImageId *image_id, SXMIgsImage *image)
{
    int err ;

    LOCK(apimutex);

    // trace
    ENTER_API("image_id: %p, image: %p", image_id, image);

    // check service state
    if (status.service != SXM_SERVICE_OK)
    {
        ERROR_API("Service unavailable");
        err = SXM_E_STATE;
    }
    else
    {
        if (image && image_id)
        {
            err = sxm_igs_protocol_get_image_by_ref(image_id, image);
        }
        else
        {
            err = SXM_E_FAULT;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(err));

    UNLOCK(apimutex);
    return err;
}

/***************************************************************************//**
 *
 * This function processes meta data of image requests.
 *
 * Only meta data of image are returned in the SXMIgsImage service object.
 * SXMIgsImage will contain everything image data except the image itself.
 *
 * \param[in] sxm_class    Image class.
 * \param[in] type         Image type.
 * \param[in] id           Image ID.
 * \param[out] image       A pointer to a SXMIgsImage Record which is filled in by
 *                         the call with meta data of image except the image itself.
 *
 * \retval SXM_E_OK         SXMIgsImage contains image and image meta-data.
 * \retval SXM_E_STATE      Service is not active.
 * \retval SXM_E_FAULT      NULL parameter.
 * \retval SXM_E_INVAL      Image class or type is invalid.
 * \retval SXM_E_NOENT      Image entry does not exist.
 *
 * \note  This function locks the graphics database. It must not be
 *        invoked in request callback context, otherwise the application will
 *        deadlock.
 *
 ********************************************************************************/
int sxm_igs_get_graphic_meta(SXMIgsImageClass sxm_class,
                             SXMIgsImageType type, int id,
                             SXMIgsImage *image)
{
    int err;

    LOCK(apimutex);

    // trace
    ENTER_API("sxm_class: %d, type: %d, id: %d, image: %p",
              sxm_class, type, id, image);

    // check service state 
    if (status.service != SXM_SERVICE_OK)
    {
        ERROR_API("Service unavailable");
        err = SXM_E_STATE;
    }
    else if (image != NULL)
    {
        err = sxm_igs_protocol_get_image(sxm_class, type, id, image, TRUE);
    }
    else
    {
        err = SXM_E_FAULT;
    }

    LEAVE_API("%s", sxm_sdk_format_result(err));

    UNLOCK(apimutex);
    return err;
}

/***************************************************************************//**
 * The routine flushes any cached igs service data required to be persisted over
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
static int igs_save_data(SXMIOStat *pStat, void *pArg) {
    int rc;

    UNUSED_VAR(pArg);
    LOCK(apimutex);
    ENTER_LLI("pStat: %p, pArg: %p", pStat, pArg);

    // check service state 
    if (status.service != SXM_SERVICE_OK)
    {
        ERROR_API("Service unavailable");
        rc = SXM_E_STATE;
    }
    else
    {
        LOCK(service->service_mutex);
        rc = sxm_igs_commit(pStat);
        UNLOCK(service->service_mutex);
    }

    LEAVE_LLI("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/************************************************************************
 *                                                                      *
 *            Engineering Layer                                         *
 *            =================                                         *
 *                                                                      *
 ************************************************************************/
/***************************************************************************//**
 *
 * This function can be used to aid in debugging by setting the desired debug level
 * for the service. This will enable Trace information.
 *
 * \param[in] debugLevel    Level of debugging desired.
 *
 * \retval SXM_E_OK         The debug level has been changed.
 * \retval SXM_E_STATE      Service is not running.
 *
 * \note  A simple approach is to set the debug bit mask to all
 *        ones (0xffffffff) which turns on all the debugging levels.
 *
 ********************************************************************************/
int sxm_igs_set_debug(int debugLevel)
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
 * \retval SXM_E_OK         Debug Level found.
 * \retval SXM_E_STATE      Service is not running.
 * \retval SXM_E_FAULT      Caller-provided pointer is NULL.
 *
 ********************************************************************************/
int sxm_igs_get_debug(int *pDebugLevel)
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

/***************************************************************************//**
 *
 * This function deletes the engine-cycle file.
 *
 * The engine-cycle file can be deleted if the service is not active.
 * Deleting the cycle file removes the OTA database image references.
 * The actual image content will be removed (the JPEG and PNG files) the next
 * time the service is started, such that all subsequent image content
 * extractions occur against the baselines until a non-NULL request is
 * registered using sxm_igs_request().
 *
 * \retval SXM_E_OK     Debug Level found.
 * \retval SXM_E_STATE  Service is running.
 * \retval SXM_E_NOENT  Cycle file does not exist.
 *
 ********************************************************************************/
int sxm_igs_cfile_clean(void) {

    int rc;
    int state;

    LOCK(apimutex);
    // trace
    ENTER_API("");
    state = status.service;

    if (state != SXM_SERVICE_STOPPED) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    } else {
        rc = sxm_file_remove('T', IGS_SERVICE_NAME, IGS_CFILE_NAME);
        if (rc == -1) {
            rc = SXM_E_NOENT;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * The function allos to get current version of igs database.
 *
 * \param[in] pVer      The returned DB version pointer.
 *
 * \retval SXM_E_OK       DB version is retrieved and populated into pVer.
 * \retval SXM_E_FAULT    NULL parameter
 * \retval SXM_E_STATE    Service in wrong state
 *
 ************************************************************************/
int sxm_igs_get_version(uint *pVer) {

    int ret = SXM_E_OK;

    // serialize this API
    LOCK(apimutex);

    // trace
    ENTER_API("pVer: %p", pVer);

    // Return pointer shall not be NULL
    if (!pVer)
    {
        ret = SXM_E_FAULT;
        DEBUG_API("NULL parameter");
    }
    // service must active, otherwise return "state" error
    else if ( status.service != SXM_SERVICE_OK )
    {
        ret = SXM_E_STATE;
        DEBUG_API("Service not started");
    }
    else
    {
        // return database version
        *pVer = service->db_version;
        DEBUG_API("version=%d", *pVer);
    }

    LEAVE_API("%s", sxm_sdk_format_result(ret));
    UNLOCK(apimutex);
    return ret;
}
