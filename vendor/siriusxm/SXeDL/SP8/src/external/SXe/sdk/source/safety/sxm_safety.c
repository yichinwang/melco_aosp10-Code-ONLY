/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * 
 * \file sxm_safety.c
 * \author Leslie French, Sergey Kotov
 * \date 8/20/2013
 *
 * Implementation of the SXM SDK for Safety Cameras
 *
 ******************************************************************************/
#include <sxm_build.h>
#if SXM_USE_SAFETY

#define DEBUG_TAG "safety"

#include "sxm_safety_internal.h"

SIZE_GE_STATIC_ASSERT(SAFETY_DESCRIPTION_LEN_MAX, SAFETY_DESC_FILED_SIZE);
SIZE_GE_STATIC_ASSERT(SAFETY_NUM_SUB_LOCATIONS_MAX, SAFETY_SUBLOC_COUNT_MAX);

/** Status indicates if the service is running,
 * and if the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for Safety Cameras service*/
static SafetyService *service = NULL;

/** A mutex used to ensure serial execution of the Service commands */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/******************************************************************************
 *                                                                            *
 *            Internal Functions                                              *
 *            ==================                                              *
 *                                                                            *
 ******************************************************************************/

/***************************************************************************//**
 *
 * This function calls the defined callback function for the
 * function sxm_safety_start.
 * The module-level callback is described in the "Error Detection and Reporting"
 * section of the SX-9845-0340 Introduction Design Guide.
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional, not used here.
 *
 ******************************************************************************/
static void sxm_safety_report_up(int type, int param, ptr dsuser)
{
    UNUSED_VAR(dsuser);

    CALLB_API("(type: %d, param: %d)", type, param);

    service->callback(type, param);
}

/***************************************************************************//**
 *
 * This function validates collection request handle
 *
 * \param[in] requestHandle the collection handle for the request
 *
 * \return boolean value indicating handle validity
 * \retval 1 if handle is valid
 * \retval 0 if handle is invalid
 *
 ******************************************************************************/
static int sxm_safety_validate_request_handle(ptr requestHandle)
{
    return (requestHandle == (ptr)&service->collection) ? 1 : 0;
}

/******************************************************************************
 *                                                                            *
 *            Application Interface                                           *
 *            =====================                                           *
 *                                                                            *
 ******************************************************************************/

/***************************************************************************//**
 *
 * The start routine starts the Safety service
 *
 * First it checks to see if the service has already started. If not then it
 * initializes information about the Safety service, then starts the Safety
 * protocol decoder and low level functions.
 *
 * \param[in] callback a routine that will receive Safety
 *                     module-level event indications
 * \param[in] debugLevel the debug level for the Safety module
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Already started
 * \retval SXM_E_NOMEM Memory allocation failed
 * \retval SXM_E_NO_DB Database file not found
 * \retval SXM_E_BAD_DB Database file corrupted
 * \retval SXM_E_FAULT NULL callback parameter
 * \retval SXM_E_PIPE No radio device
 * \retval SXM_E_THREAD Thread creation Failed
 * \retval SXM_E_ERROR General error
 *
 ******************************************************************************/
int sxm_safety_start(SAFETY_EVENT_CALLBACK callback, int debugLevel)
{
    int rc;
    SXMStatus sdk_status;
    SXMStatus link_status = {SXM_SERVICE_OK, SXM_SUBS_FULL};

    LOCK(apimutex);
    ENTER_START_API(debugLevel,
                    "(callback: %p, debugLevel: %d)",
                    callback, debugLevel);

    sxm_sdk_status(&sdk_status);
    sxm_sxi_status(&link_status);

    if (status.service != SXM_SERVICE_STOPPED)
    {
        ERROR_API("Already started");
        rc = SXM_E_STATE;
    }
    else if (sdk_status.service != SXM_SERVICE_OK)
    {
        ERROR_API("SDK not initialized");
        rc = SXM_E_STATE;
    }
    else if (link_status.service != SXM_SERVICE_OK)
    {
        ERROR_API("Link not initialized");
        rc = SXM_E_STATE;
    }
    else if (NULL == callback)
    {
        ERROR_API("Callback is not specified");
        rc = SXM_E_FAULT;
    }
    else if ((service = (SafetyService*)sxe_calloc(1, sizeof(SafetyService))) == NULL)
    {
        ERROR_API("Failed to allocate service object");
        rc = SXM_E_NOMEM;
    }
    else
    {
        int mutexInitialized = 0;

        // Init the safety service object
        service->ds.debug_level = (uint)debugLevel;
        service->ds.status = &status;
        service->ds.substate_mutex = &apimutex;
        service->ds.maxau = SAFETY_AU_SIZE_MAX;
        service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        service->ds.report = sxm_safety_report_up;
        service->ds.complete = sxm_safety_complete_au;
        service->ds.rfd_done = sxm_safety_rfd_done;
        service->ds.queue_callback = sxm_safety_msg_hander;
        service->ds.carsize = SAFETY_CARID_BITLEN;
        service->ds.dsis[0].dsi = SAFETY_DSI;
        BITSALL(service->ds.dsis[0].filter);
        strcpy(service->ds.service, SAFETY_SERVICE_NAME);
        service->callback = callback;

        // Init collection mutex
        if (SXM_EPAL_OK != sxm_mutex_init(&service->collection.mutex, SXM_MUTEX_TYPE_RECURSIVE))
        {
            ERROR_API("sxm_mutex_init() failed");
            rc = SXM_E_ERROR;
        }
        else
        {
            mutexInitialized = 1;
            rc = SXM_E_OK;
        }

        if (SXM_E_OK == rc)
        {
            rc = safety_db_start(service->ds.debug_level, NULL);
            if (SXM_E_OK == rc)
            {
                rc = sxm_safety_update_init(service);
                if (SXM_E_OK == rc)
                {
                    rc = sxm_safety_protocol_start(service);
                    if (SXM_E_OK == rc)
                    {
                        rc = sxm_safety_lli_start(service);
                    }
                }
            }
        }

        if (SXM_E_OK != rc)
        {
            ERROR_API("Failed to start service");

            // Cleanup
            sxm_safety_lli_stop();
            sxm_safety_protocol_stop();
            sxm_safety_update_uninit();
            safety_db_stop();
            if (mutexInitialized)
            {
                sxm_mutex_destroy(&service->collection.mutex);
            }

            sxe_free(service);
            service = NULL;

            // service is stopped
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function passes the current state and subscription status of the service
 * to the OEM developer.
 *
 * First validate the provided pointer. If it is good then populate it with the
 * current status information. Possible values are shown in sxm_common.h
 *
 * \param[out] pStatus pointer to the status structure
 *
 * \return SXe error code
 * \retval SXM_E_OK the status structure SXMStatus
 *                  has been successfully updated
 * \retval SXM_E_FAULT NULL pStatus parameter
 *
 ******************************************************************************/
int sxm_safety_status(SXMStatus *pStatus)
{
    int rc;

    if (NULL != pStatus)
    {
        LOCK(apimutex);
        *pStatus = status;
        UNLOCK(apimutex);
        rc = SXM_E_OK;
    }
    else
    {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/***************************************************************************//**
 *
 * This function stops the Safety Cameras service
 * and releases all allocated resources.
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SSXM_E_STATE Service has not been started
 * \retval SSXM_E_BUSY Attempt to stop the service from its own callback
 *
 ******************************************************************************/
int sxm_safety_stop(void)
{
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
        status.service = SXM_SERVICE_STOPPING;
        UNLOCK(apimutex);
        rc = sxm_safety_lli_stop();
        LOCK(apimutex);
        if (SXM_E_OK == rc)
        {
            sxm_safety_protocol_stop();
            sxm_safety_update_uninit();
            safety_db_stop();

            sxm_mutex_destroy(&service->collection.mutex);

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
 *
 * This function can be used to aid in debugging
 * by setting the desired debug level for the service.
 * This will enable Trace information.
 *
 * \param[in] debugLevel the debug level for the module
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 *
 ******************************************************************************/
int sxm_safety_set_debug(int debugLevel)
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
 *
 * This function reports the debug level for the service.
 *
 * \param[out] pDebugLevel returned debug level for the module
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_FAULT NULL pDebugLevel parameter
 *
 ******************************************************************************/
int sxm_safety_get_debug(int *pDebugLevel)
{
    int rc;

    LOCK(apimutex);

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

    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Creates a collection request
 *
 * \param[in] pMbr a pointer to a Map Rectangle over which data are collected
 * \param[in] pLocation a pointer to a sorting point, or NULL if not required
 * \param[in] notification callback on collection update
 * \param[in] usercx opaque user context for callback
 * \param[out] pRequestHandle a pointer to a variable
 *                            to hold the created request handle
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_ERROR General error
 * \retval SXM_E_FAULT NULL parameter
 * \retval SXM_E_INVAL Invalid parameter (out of range)
 * \retval SXM_E_BUSY Maximum requests active
 *
 ******************************************************************************/
int sxm_safety_request(const SXMMBR *pMbr,
                       const SXMPoint *pLocation,
                       SAFETY_REQUEST_CALLBACK notification,
                       ptr usercx,
                       ptr *pRequestHandle)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("(pMbr: %p, pLocation: %p, notification: %p,"
              " usercx: %p, pRequestHandle: %p)",
              pMbr, pLocation, notification, usercx, pRequestHandle);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == pMbr || NULL == notification || NULL == pRequestHandle)
    {
        rc = SXM_E_FAULT;
    }
    else if (!sxm_mbr_valid(pMbr))
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        rc = sxm_safety_protocol_request(&service->collection,
                                         pMbr, pLocation,
                                         notification,
                                         usercx);
        if (SXM_E_OK == rc)
        {
            *pRequestHandle = &service->collection;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Updates existing collection request
 *
 * \param[in] requestHandle the collection handle for the request
 * \param[in] pMbr the new MBR for the collection,
 *                 or NULL if no modification is required
 * \param[in] pLocation the new location point,
 *                      or NULL if no modification is required
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_ERROR General error
 * \retval SXM_E_FAULT NULL requestHandle parameter;
 *                     Both pMbr and pLocation parameters are NULL
 * \retval SXM_E_INVAL Invalid request handle;
 *                     Invalid parameter (out of range)
 * \retval SXM_E_BUSY Extraction is in progress
 *
 ******************************************************************************/
int sxm_safety_modify(ptr requestHandle,
                      const SXMMBR *pMbr,
                      const SXMPoint *pLocation)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("(requestHandle: %p, pMbr: %p, pLocation: %p)",
              requestHandle, pMbr, pLocation);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == requestHandle || (NULL == pMbr && NULL == pLocation))
    {
        rc = SXM_E_FAULT;
    }
    else if (!sxm_safety_validate_request_handle(requestHandle))
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        rc = sxm_safety_protocol_modify(&service->collection,
                                        pMbr, pLocation);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Removes existing collection request and all the data associated with it
 *
 * \param[in] requestHandle the collection handle to be removed
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_FAULT NULL requestHandle parameter
 * \retval SXM_E_INVAL Invalid request handle
 * \retval SXM_E_BUSY Attempt to remove request from the service callback
 *
 ******************************************************************************/
int sxm_safety_remove(ptr requestHandle)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("(requestHandle: %p)", requestHandle);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == requestHandle)
    {
        rc = SXM_E_FAULT;
    }
    else if (!sxm_safety_validate_request_handle(requestHandle))
    {
        rc = SXM_E_INVAL;
    }
    // Check if called from the Service callback
    else if (sxm_lli_on_thread(service->lli))
    {
        rc = SXM_E_BUSY;
    }
    else
    {
        rc = sxm_safety_protocol_remove_request(&service->collection);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Starts an extraction
 *
 * \param[in] requestHandle the collection handle for the request
 * \param[in] pLocation a pointer to a new location point value,
 *                      or NULL if no modification is required
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_FAULT NULL requestHandle parameter
 * \retval SXM_E_INVAL Invalid request handle;
 *                     pLocation value is out of range
 * \retval SXM_E_BUSY Extraction is currently in progress
 * \retval SXM_E_NOENT There is no location entry
 *                     corresponding to request arguments
 *
 ******************************************************************************/
int sxm_safety_begin(ptr requestHandle,
                     const SXMPoint *pLocation)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("(requestHandle: %p, pLocation: %p)",
              requestHandle, pLocation);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == requestHandle)
    {
        rc = SXM_E_FAULT;
    }
    else if (!sxm_safety_validate_request_handle(requestHandle))
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        rc = sxm_safety_protocol_begin(&service->collection, pLocation);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Extracts cameras locations
 *
 * \param[in] requestHandle the collection handle for the request
 * \param[out] pRet a pointer to a SXMCameraObject structure
 *                  which is filled in by the call
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 *                     or sxm_safety_begin() has not been called
 * \retval SXM_E_ERROR General error
 * \retval SXM_E_FAULT NULL parameter
 * \retval SXM_E_INVAL Invalid request handle
 * \retval SXM_E_NOENT There are no more Location entries
 *                     (extraction is completed)
 *
 ******************************************************************************/
int sxm_safety_extract_camera(ptr requestHandle,
                              SXMCameraObject *pRet)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("(requestHandle: %p, pRet: %p)",
              requestHandle, pRet);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == requestHandle || NULL == pRet)
    {
        rc = SXM_E_FAULT;
    }
    else if (!sxm_safety_validate_request_handle(requestHandle))
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        rc = sxm_safety_protocol_extract(&service->collection, pRet);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Terminates the extraction
 *
 * \param[in] requestHandle the collection handle for the request
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started 
 *                     or there is no active extraction
 *                     (no prior call of sxm_safety_begin)
 * \retval SXM_E_FAULT NULL requestHandle parameter
 * \retval SXM_E_INVAL Invalid request handle
 *
 ******************************************************************************/
int sxm_safety_end(ptr requestHandle)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("(requestHandle: %p)", requestHandle);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == requestHandle)
    {
        rc = SXM_E_FAULT;
    }
    else if (!sxm_safety_validate_request_handle(requestHandle))
    {
        rc = SXM_E_INVAL;
    }
    else
    {
        rc = sxm_safety_protocol_end(&service->collection);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Retrieves the name of an Alert Type
 *
 * \param[in] typeCode Alert Type Code
 * \param[out] description a pointer to a character array
 *             to receive the type description.
 *             Buffer size must not be less than SAFETY_DESCRIPTION_LEN_MAX.
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_FAULT NULL description parameter
 * \retval SXM_E_NOENT There is no description
 *                     corresponding to the typeCode parameter
 *
 ******************************************************************************/
int sxm_safety_get_typestring(byte typeCode,
                              char *description)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("(typeCode: %u, description: %p)",
              typeCode, description);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        rc = safety_db_extract_alert_type(typeCode,
                                          description,
                                          SAFETY_DESCRIPTION_LEN_MAX);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * Retrieves Safety Cameras Locations Database version
 *
 * \param[out] pVersion a pointer to a variable to be populated
 *                      with the current DB version
 *
 * \return SXe error code
 * \retval SXM_E_OK Success
 * \retval SXM_E_STATE Service has not been started
 * \retval SXM_E_FAULT NULL parameter
 *
 ******************************************************************************/
int sxm_safety_get_version(ushort *pVersion)
{
    int rc;

    LOCK(apimutex);
    ENTER_API("(pVersion: %p)", pVersion);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == pVersion)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        rc = safety_db_get_version(pVersion);
        DEBUG_API("version: %u", *pVersion);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

#endif /* SXM_USE_SAFETY */
