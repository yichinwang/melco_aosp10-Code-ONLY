/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_bcatimage.c
 * \author Eugene Lopatukhin
 * \date 4/8/2016
 *
 * Implementation of the SXM SDK for Integrated Category Background Image Service
 *
 ********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_BCATIMAGE

#define DEBUG_TAG "bcatimage"
#include "sxm_bcatimage_internal.h"

/** Status indicates if the service is running, and if
    the service is Subscribed. **/
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};

/** A pointer to the service structure for BCatImage. **/
static BCatImageService *service = NULL;

/** A mutex used to ensure serial execution of the Service commands. **/
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/***************************************************************************//**
 * This function calls the defined callback function for the
 * function sxm_bcatimage_start.
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional, not used here.
 *
 ******************************************************************************/
static void sxm_bcatimage_report_up(int type, int param, ptr dsuser) {

    UNUSED_VAR(dsuser);

    CALLB_API("type: %d, param: %d, dsuser: %p", type, param, dsuser);

    if (NULL != service->callback) {
        service->callback(type, param);
    }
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
 * The start routine starts the background category image service.
 *
 * For the service to start successfully, the service must be currently inactive,
 * the SXM SDK must have been started, and the baseline database files must
 * be present and must pass all validation checks. The Engine-cycle file
 * (cycle file for short) may or may not be present at the time the service
 * is started.  The cycle file retains the OTA database which may be rebuilt
 * from the broadcast if it is not available (or corrupted) when the service 
 * s started.  After a successful return from the start() function, the service
 * is actively receiving the broadcast protocol messages, but it is not until
 * the application invokes the request() function that the OTA database is updated.
 * A valid callback argument (non-NULL) must be specified or the service will not
 * start and an error will be returned.  Note that this callback is for reporting service
 * level status, and as such, is unrelated to the notification callback which is
 * registered by the sxm_bcatimage_request routine.
 *
 * \param[in] callback      A routine that will receive BCAT service event indications.
 * \param[in] debugLevel    The debug level for the BCAT service.
 *
 * \retval SXM_E_OK         Service is available.
 * \retval SXM_E_STATE      Service is already running or SDK is not started.
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval SXM_E_NO_DB      BCAT database does not exist.
 * \retval SXM_E_BAD_DB     BCAT database is corrupt.
 * \retval SXM_E_PIPE       Failed due to Low Level Interface Pipe error or failed to create cycle file.
 * \retval SXM_E_FAULT      NULL callback argument.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_bcatimage_start(void(*callback)(int, int), int debugLevel) {

    int rc;

    SXMStatus sdk_status;
    SXMStatus link_status;

    int state;

    /* serialize this API */
    LOCK(apimutex);

    ENTER_START_API(debugLevel,
                    "(callback: %p, debugLevel: %d)",
                    callback, debugLevel);

    do {
        /* service can only be started from stopped or error state */
        state = status.service;
        if  ( (state != SXM_SERVICE_STOPPED) ) {
            ERROR_API("not startable (state: %d)", state);
            rc = SXM_E_STATE;
            break;
        }

        /* the SDK must be OK, otherwise return "state" error */
        sxm_sdk_status(&sdk_status);
        if (sdk_status.service != SXM_SERVICE_OK) {
            ERROR_API("SDK not started");
            rc = SXM_E_STATE;
            break;
        }

        /* the SXi Link must be OK, otherwise return "state" error */
        sxm_sxi_status(&link_status);
        if (link_status.service != SXM_SERVICE_OK) {
            ERROR_API("SXi not started");
            rc = SXM_E_STATE;
            break;
        }

        /* callback must not be NULL */
        if (callback == NULL) {
            ERROR_API("NUL callback");
            rc = SXM_E_FAULT;
            break;
        }

        /* allocate and zero the service structure */
        service = (BCatImageService *)sxe_calloc(1, sizeof(BCatImageService));
        if (service == NULL) {
            rc = SXM_E_NOMEM;
            break;
        }
        /* set the debug level */
        service->ds.debug_level = (uint)debugLevel;

        service->ds.status = &status;
        service->ds.substate_mutex = &apimutex;
        service->callback = callback;

        sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR);

        /* create category image object */
        service->ds.maxau = SXM_BCATIMAGE_AU;
        service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        service->ds.report = sxm_bcatimage_report_up;
        service->ds.complete = sxm_bcatimage_complete_au;
        service->ds.rfd_done = sxm_bcatimage_rfd_done;
        service->ds.queue_callback = sxm_bcatimage_msg_hander;
        service->ds.carsize = BCATIMAGE_CARID_BITLEN;
        service->ds.dsis[0].dsi = SXM_BCATIMAGE_DSI;
        BITSALL(service->ds.dsis[0].filter);
        strncpy(service->ds.service, SXM_BCATIMAGE_SERVICE_NAME, sizeof(SXM_BCATIMAGE_SERVICE_NAME));

        // if protocol starts,..start the lli
        rc = sxm_bcatimage_protocol_start(service);
        if (rc != SXM_E_OK) {
            ERROR_API("Protocol start failed (%s)", sxm_sdk_format_result(rc));
            sxm_mutex_destroy(&service->service_mutex);
            sxe_free(service);
            service = NULL;
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;
            break;
        }

        rc = sxm_bcatimage_lli_start(service);
        if (rc != SXM_E_OK) {
            sxm_bcatimage_protocol_stop(service);
            sxm_mutex_destroy(&service->service_mutex);
            ERROR_API("LLI start failed (%s)", sxm_sdk_format_result(rc));
            sxe_free(service);
            service = NULL;
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;
            break;
        }
    } while (0);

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
SXESDK_API INT32 sxm_bcatimage_status(SXMStatus *ret) {
    INT32 rc;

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
 * This function reports the current version of the Background Category Image service database.
 *
 * \param[out] verSpecifier Specifies which version type is requested.
 * \param[out] pVersion     A place holder for the Background Category Image DB version.
 *
 * \retval SXM_E_OK     Version was provided.
 * \retval SXM_E_FAULT  NULL pointer passed in.
 * \retval SXM_E_STATE  The service has not been started.
 * \retval SXM_E_NOENT  No valid Version was found.
 *
 ************************************************************************/
SXESDK_API INT32 sxm_bcatimage_get_version(BCAT_VERSION_TYPE_SPECIFIER verSpecifier, uint *pVersion) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("(verSpecifier: %d, pVersion: %p)", verSpecifier, pVersion);

    if (pVersion == NULL) {
        ERROR_API("NULL pVersion");
        rc = SXM_E_FAULT;
    }
    else if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    /* get appropriate version */
    else switch (verSpecifier) {
        case ASSIGNMENT_TABLE_VERSION:
            *pVersion = bCatImageCurAssignmentTabVer;
            if (*pVersion == SXM_BCATIMAGE_ASSIGN_TABLE_VER_INVAL) {
                ERROR_API("No valid Version");
                rc = SXM_E_NOENT;
            }
            else {
                DEBUG_API("Assignment table version=%d", *pVersion);
            }
            break;

        case IMAGE_FILE_VERSION:
            *pVersion = bCatImageUpdateFileVer;
            DEBUG_API("Update file version=%d", *pVersion);
            break;

        default:
            ERROR_API("Invalid verSpecifier: %d", verSpecifier);
            rc = SXM_E_INVAL;
            break;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Stops the Background Category Image service
 * 
 * This function stops the Background Category Image service and cleans up memory.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
 * \retval SXM_E_STATE  Service already stopped.
 * \retval SXM_E_FAULT  NULL pointer for service encountered.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_bcatimage_stop(void) {
    INT32 rc;
    uint debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);
    ENTER_API("");

    do {
        /* if service already stopped then there is nothing to do */
        if  (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            ERROR_API("Service not running");
            break;
        }
        /* stop the service protocol and low level interface and free memory */
        status.service = SXM_SERVICE_STOPPING;
        UNLOCK(apimutex);
        rc = sxm_bcatimage_lli_stop();
        LOCK(apimutex);
        if (rc != SXM_E_OK) {
            ERROR_API("LLI stop failed (%s)", sxm_sdk_format_result(rc));
            status.service = SXM_SERVICE_OK;
            break;
        }
        rc = sxm_bcatimage_protocol_stop(service);
        if (rc != SXM_E_OK) {
            ERROR_API("Protocol stop failed (%s)", sxm_sdk_format_result(rc));
            break;
        }
        sxm_mutex_destroy(&(service->service_mutex));
        sxe_free(service);
        service = NULL;

        // service is stopped
        status.service = SXM_SERVICE_STOPPED;
        status.substate = SXM_SUBS_UNKNOWN;
    } while (0);

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Sets up a service request
 * 
 * This function sets up a callback function for the service. 
 * No user interaction is required once the service has started. The callback is 
 * defined by the developer.
 *
 * \param[in] request    The OEM Developer provided callback function for this service.
 * \param[in] usercx     Provided by the OEM developer pointer to user data
 *
 * \retval SXM_E_OK     Callback set up correctly.
 * \retval SXM_E_STATE  Service is not running.
 * \retval SXM_E_INVAL  Invalid filter.
 * \retval SXM_E_FAULT  Invalid filter.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_bcatimage_request(SXMBCatImageRequestCallback request, ptr usercx) {
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("(request: %p, usercx: %p)", request, usercx);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if(request == NULL) {
        ERROR_API("NULL request");
        rc = SXM_E_FAULT;
    }
    else {
        service->usercx = usercx;
        service->request = request;
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts a image
 * 
 * This function handles finding a SXM Background Category Image for the requested catID.
 *
 * \param[in] catId Category Id for which background category image requested.
 * \param[out] ret  Provided by the OEM developer as free space to copy the selected image into.
 *
 * \retval SXM_E_OK     Image found.
 * \retval SXM_E_FAULT  User-provided SXIImage memory is NULL.
 * \retval SXM_E_INVAL  Invalid CatId provided.
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_bcatimage_extract_image(UINT8 catId, SXMBcatImage *ret) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("(catId: %u, ret: %p)", catId, ret);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    }
    else if (ret == NULL) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    }
    else if (catId > SXM_BCATIMAGE_MAX_CAT_NUM) {
        ERROR_API("Invalid catId: %u", catId);
        rc = SXM_E_INVAL;
    }
    else {
        rc = sxm_bcatimage_protocol_extract_image(catId, ret);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts a default category image
 * 
 * This function handles finding a SXM default Background Category Image 
 *
 * \param[out] ret  Provided by the OEM developer as free space to copy the selected image into.
 *
 * \retval SXM_E_OK     Image found.
 * \retval SXM_E_FAULT  User-provided SXIImage memory is NULL.
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_bcatimage_extract_default_image(SXMBcatImage *ret) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("( ret: %p)", ret);

    if (status.service != SXM_SERVICE_OK) {
        ERROR_API("Not started");
        rc = SXM_E_STATE;
    } else if (ret == NULL) {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_bcatimage_protocol_extract_default_image(ret);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts a image based on ID and Version.
 *
 * This routine is called to extract a image with requested id and version into the user-provided SXE
 * Image memory. Memory will be searched for an requested image id and version.
 * If the image is found then it is copied into the user-provided memory. If no image is found API
 * will return SXM_E_NOENT. Valid id value for background image from 0 to 64, valid version value
 * from 0 to 255. This function can be used to get default image with id = 0.
 *
 * \param[in] id        Requested image id.
 * \param[in] version   Image version for which background category image requested.
 * \param[out] ret      Provided by the OEM developer as free space to copy the selected image into.
 *
 * \retval SXM_E_OK         Image found.
 * \retval SXM_E_FAULT      User-provided SXIImage memory is NULL.
 * \retval SXM_E_INVAL      Invalid input provided.
 * \retval SXM_E_STATE      Service is not running.
 * \retval SXM_E_NOENT      No image found.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_bcatimage_extract_image_by_id(UINT8 id, UINT8 version, SXMBcatImage *ret) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("(id: %u, version: %u, ret: %p)", id, version, ret);

    if (status.service != SXM_SERVICE_OK)
    {
        ERROR_API("Service unavailable");
        rc = SXM_E_STATE;
    }
    else if (ret == NULL)
    {
        ERROR_API("NULL ret");
        rc = SXM_E_FAULT;
    }
    else if (id > SXM_BCATIMAGE_IMAGE_ID_MAX_VAL)
    {
        ERROR_API("The requested image id is invalid");
        rc = SXM_E_INVAL;
    }
    else if (version > SXM_BCATIMAGE_FILE_VER_MAX_VAL)
    {
        ERROR_API("The requested image version is invalid");
        rc = SXM_E_INVAL;
    }
    else
    {
        rc = sxm_bcatimage_protocol_extract_image_by_id(id, version, ret);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts assignment table (for development only)
 * 
 * This function handles extraction of assignment tables.
 *
 * \param[out] ret      Provided by the OEM developer as free space to copy the assignment table into.
 *
 * \retval SXM_E_OK     image found.
 * \retval SXM_E_FAULT  User-provided SXIImage memory is NULL.
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_bcatimage_extract_assignment_table(SXMBcatImageAssignmentTable *ret) {

    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("(ret: %p)", ret);

    do {
        if (status.service != SXM_SERVICE_OK) {
            ERROR_API("Not started");
            rc = SXM_E_STATE;
            break;
        }
        if (ret == NULL) {
            ERROR_API("NULL ret");
            rc = SXM_E_FAULT;
            break;
        }

        sxm_bcatimage_protocol_extract_assignment_table(ret);

    } while (0);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/************************************************************************
 *                                                                      *
 *            Engineering Layer                                         *
 *            =================                                         *
 *                                                                      *
 ************************************************************************/

/*********************************************************************//**
 *
 * This function allows the application to change the 
 * logging level on the bcatimage module once it has been initialized.
 *
 *
 * \param[in]           debugLevel  Level of debugging desired.
 *
 * \retval SXM_E_OK     set debug successful
 * \retval SXM_E_STATE  if service is not running
 *
 ************************************************************************/
SXESDK_API INT32 sxm_bcatimage_set_debug(int debugLevel)
{
    INT32 rc = SXM_E_OK;

    // serialize this API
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
SXESDK_API INT32 sxm_bcatimage_get_debug(INT32 *pDebugLevel)
{
    INT32 rc;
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
        *pDebugLevel = (INT32)service->ds.debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}
#endif
