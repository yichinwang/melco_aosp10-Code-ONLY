/* **********************************************************************
 *                                                                      *
 *            SXM_V2V.C                                                 *
 *            ===========                                               *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Implementation of the SXM SDK for V2V-based data updates          *
 *                                                                      *
 ************************************************************************//**
 * \file sxm_v2v.c
 * \author unknown
 * \date unknown
 *
 * Implementation of V2V module
 ************************************************************************/
 
#include <sxm_build.h>
     
#if SXM_USE_V2V

#define DEBUG_TAG "v2v"

#include "sxm_v2v_internal.h"

SXMStatus v2v_status = { SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN };
V2VService *v2v_service = NULL;
SXMMutex_t v2v_service_mutex = SXM_PAL_MUTEX_INITIALIZER;

/***********************************************************************//**
 *
 * A function called by the data service to report stuff. Currently only
 * type=SXM_CALLBACK_ERROR (where param is the error code) and 
 * type=SXM_CALLBACK_SUBS (where param is the subscription status)
 * is expected on this callback.
 *
 * \param[in] type a callback type (one of the defined SXM_CALLBACK_* values)
 * \param[in] param the meaining of param depends on the value of type
 * \param[in] dsuser optional, not used here
 *
 ************************************************************************/
static void sxm_v2v_report_up(int type, int param, ptr dsuser) {
    sxmDataServiceStatusCallback_t callback = NULL;
    UNUSED_VAR(dsuser);

    //service might become null if sxm_v2v_stop is called from another thread.
    //But don't want to execute call back with mutex locked, so get snapshot
    //of call back and call it. Down side is that call back could be called
    //after sxm_v2v_stop is called (but only immediately after)

    sxm_mutex_lock(&v2v_service_mutex);
    if ((SXM_SERVICE_OK == v2v_status.service) && v2v_service) {
        CALLB_API("(type=%d, param=%d)", type, param);
        callback = v2v_service->update_status;
    }
    sxm_mutex_unlock(&v2v_service_mutex);

    if (callback) {
        callback(type, param);
    }
}

/* **********************************************************************
 *                                                                      *
 *            Module-Level operations                                   *
 *            =======================                                   *
 *                                                                      *
 *    start                                                             *
 *    status                                                            *
 *    stop                                                              *
 *                                                                      *
 ************************************************************************/


/***********************************************************************//**
 *
 * \brief Starts the V2V data service
 *
 * \param[in] updateStatus a call back function called whenever the status
 *            of the service changes
 * \param[in] debugMask a value whose bits specify which debug statements
 *            should be logged
 * 
 * \return SXM_E_OK for success, another error code for failure
 *
 ************************************************************************/
int sxm_v2v_start(sxmDataServiceStatusCallback_t updateStatus, int debugMask) {
    int returnCode;
    SXMStatus sdk_status;

    sxm_sdk_status(&sdk_status);
    if (sdk_status.service != SXM_SERVICE_OK)
    {
        return SXM_E_STATE;
    }

    ENTER_API("(debug mask=0x%08x)", debugMask);
    sxm_mutex_lock(&v2v_service_mutex);

    if (SXM_SERVICE_STOPPED != v2v_status.service) 
    {
        returnCode = SXM_E_STATE;
    }

    else if (updateStatus == NULL) 
    {
        returnCode = SXM_E_FAULT;
    }
    else 
    {
        v2v_service = (V2VService *) sxe_calloc(1, sizeof(V2VService));
        if (v2v_service == NULL) {
            returnCode = SXM_E_NOMEM;
        }
        else
        {
            v2v_service->ds.debug_level = (uint)debugMask;

            //  create the v2v service object
            v2v_service->ds.status = &v2v_status;
            v2v_service->ds.substate_mutex = &v2v_service_mutex;
            v2v_service->ds.maxau = 5120;
            v2v_service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
            v2v_service->ds.report = sxm_v2v_report_up;
            v2v_service->ds.complete = sxm_v2v_complete_au;
            v2v_service->ds.dsis[0].dsi = 705; //Set the desired Data Stream Identifier to the V2V DSI
            BITSALL(v2v_service->ds.dsis[0].filter); //Don't filter out any Data Multiplex Index values (V2V Protocol allows for 3 DMIs)
            strcpy(v2v_service->ds.service, "v2v");   //Set the service name

            v2v_service->update_status = updateStatus;

            // v2v_service->notify_received = NULL; //Already NULL b/c calloc cleared the memory
            // v2v_service->update_progress = NULL; //Already NULL b/c calloc cleared the memory
            // v2v_service->collectorInfo.bundleInfoArray = NULL;  //Already NULL b/c calloc cleared the memory
            // v2v_service->collectedSet.bundles = NULL;  //Already NULL b/c calloc cleared the memory
            // v2v_service->notifyCollected = FALSE;  //Already FALSE because calloc cleared the memory

            v2v_service->nextExtractHandle = 1; //0 has special meaning (no extraction in progress)
            // v2v_service->currentExtraction.handle = 0; //Already 0 because calloc cleared the memory

            // start the service (also initializes service->lli)
            returnCode = sxm_v2v_protocol_start();
        }

    }
    LEAVE_API("(return code=%s)", sxm_sdk_format_result(returnCode));
    sxm_mutex_unlock(&v2v_service_mutex);

    return returnCode;
}

/***********************************************************************//**
 *
 * \brief Gets the status of the V2V data service
 *
 * \param[out] ret the current status of the V2V service
 * 
 * \return SXM_E_OK for success, SXM_E_FAULT if ret is NULL
 * 
 ************************************************************************/
int sxm_v2v_status(SXMStatus *ret) {
    if (!ret) {
        return SXM_E_FAULT;
    }
    sxm_mutex_lock(&v2v_service_mutex);
    *ret = v2v_status;
    sxm_mutex_unlock(&v2v_service_mutex);
    return SXM_E_OK;
}

/***********************************************************************//**
 *
 * \brief Stops the V2V data service
 *
 * \return SXM_E_OK for success, another error code for failure
 * 
 ************************************************************************/
int sxm_v2v_stop(void) {
    int returnCode;
    V2VService *p;

    ENTER_API("()");

    sxm_mutex_lock(&v2v_service_mutex);
    if (SXM_SERVICE_OK != v2v_status.service) {
        returnCode = SXM_E_STATE; //can only stop when running
    }

    else if (v2v_service == NULL) {
        returnCode = SXM_E_STATE; // shouldn't happen with a running service
    }
    else
    {
        returnCode = sxm_v2v_protocol_stop();
        if (returnCode == SXM_E_OK) {
            //Set service to null, then free it (safe order of operations)
            if (v2v_service != NULL) {
                p = v2v_service;
                v2v_service = NULL;
                sxe_free(p);
            }
            v2v_status.service = SXM_SERVICE_STOPPED;
            v2v_status.substate = SXM_SUBS_UNKNOWN;
        }
    }
    sxm_mutex_unlock(&v2v_service_mutex);
    LEAVE_API("(return code=%s)", sxm_sdk_format_result(returnCode)); 
    return returnCode;
}

/* **********************************************************************
 *                                                                      *
 *            Requests                                                  *
 *            ========                                                  *
 *                                                                      *
 ************************************************************************/

/***********************************************************************//**
 *
 * \brief Registers call backs to start receiving notifications of bundle set reception
 *
 * \param[in] progressUpdate a call back function called to update progress
 *            as the bundle set is received
 * \param[in] bundleSetReceived a call back function called when a bundle
 *            set is completed
 * 
 * \return SXM_E_OK for success, SXM_E_STATE if service not started,
 *         another error code for failure
 * 
 ************************************************************************/
int sxm_v2v_request_bundle_set(
        sxmV2VBundleSetProgressCallback_t progressUpdate,
        sxmV2VBundleSetReceivedCallback_t bundleSetReceived) {

    int rc;

    ENTER_API("()");
    sxm_mutex_lock(&v2v_service_mutex);

    if (SXM_SERVICE_OK != v2v_status.service) {
        rc = SXM_E_STATE; //call only valid in the OK state
    }

    else if (v2v_service == NULL) {
        rc = SXM_E_STATE; //shouldn't happen in the OK state, if it's null, its a bug
    }

    else
    {
        v2v_service->update_progress = progressUpdate;
        v2v_service->notify_received = bundleSetReceived;
        rc = SXM_E_OK;
    }
    LEAVE_API("(return code=%s)", sxm_sdk_format_result(rc));
    sxm_mutex_unlock(&v2v_service_mutex);
    return rc;
}

/***********************************************************************//**
 *
 * \brief De-registers the request call backs
 *
 * \return SXM_E_OK for success, SXM_E_STATE if service not started,
 *         another error code for failure
 * 
 ************************************************************************/
int sxm_v2v_remove_bundle_set(void) {
    int rc;

    ENTER_API("()");
    sxm_mutex_lock(&v2v_service_mutex);
    if (SXM_SERVICE_OK != v2v_status.service) 
    {
        rc = SXM_E_STATE; //call only valid in the OK state
    }

    else if (v2v_service == NULL) 
    {
        rc = SXM_E_STATE; //shouldn't happen in the OK state, if it's null, it's a bug
    }

    else
    {
        v2v_service->update_progress = NULL;
        v2v_service->notify_received = NULL;
        rc = SXM_E_OK;
    }
    sxm_mutex_unlock(&v2v_service_mutex);
    LEAVE_API("(return code=%s)", sxm_sdk_format_result(rc));
    return rc;
}

/* **********************************************************************
 *                                                                      *
 *            Extraction                                                *
 *            ==========                                                *
 *                                                                      *
 ************************************************************************/

/***********************************************************************//**
 *
 * \brief Begins an extraction of a recently received bundle set
 *
 * \param[in]  bundleSetID the id of the bundle set that you wish
 *     to extract (this value should be taken from the
 *     sxmV2VBundleSetReceivedCallback
 * \param[out] handle a handle to be used to get the data and end
 *     the extraction
 * \param[out] bundleCount the number of bundles in this bundle
 *     set
 * \param[out] maxBundleSize the size of the largest bundle (in
 *     bytes). Useful for allocating memory for the extraction.
 *
 * \return SXM_E_OK for success, SXM_E_BUSY if there are no more
 *     extraction handles available (try ending other extractions),
 *     SXM_E_NOENT if the @a bundleSetID is no longer available
 *     (usually because it was replaced by a newer version),
 *     another error code for other failures
 *
 * @see sxm_v2v_extract_next_bundle
 * @see sxm_v2v_end_bundle_set
 * 
 ************************************************************************/
int sxm_v2v_begin_bundle_set(uint bundleSetID, uint *handle,
        int *bundleCount, size_t *maxBundleSize) {
    bundle_t *pBun, *pBunEnd; //for traversing bundle array
    int hndl;
    int count;
    size_t maxSize;
    int rc;

    ENTER_API("()");
    sxm_mutex_lock(&v2v_service_mutex);
    if ((SXM_SERVICE_OK != v2v_status.service) || (v2v_service == NULL)) {
        rc =SXM_E_STATE; //call only valid in the OK state
    }

    else if ((handle == NULL) || (bundleCount == NULL) || (maxBundleSize == NULL)) {
        rc = SXM_E_FAULT; //v2v_service == NULL shouldn't happen in the OK state, if it's null, it's a bug
    }


    //Check if any extraction handles are available.
    //For now, We only support 1 extraction at a time
    else if (v2v_service->currentExtraction.handle != 0) {
        rc = SXM_E_BUSY; //no extraction handles available
    }

    //Check if we still have the bundleSetID (we only keep 1 for now)
    else if (v2v_service->collectedSet.bundles == NULL || v2v_service->collectedSeqNumber != bundleSetID) {
        rc = SXM_E_NOENT; //the requested bundle set ID isn't available
    }

    else
    {
        //set the returned handle value
        hndl = (int)v2v_service->nextExtractHandle;

        //inc the next handle
        v2v_service->nextExtractHandle++;
        if (v2v_service->nextExtractHandle == 0) {
            v2v_service->nextExtractHandle = 1; //0 is not a valid handle, set to 1
        }

        //set the returned count value
        count = (int)v2v_service->collectedSet.bundle_count;

        //calculate the returned max bundle size
        pBunEnd = v2v_service->collectedSet.bundles + count;
        maxSize = 0;
        for(pBun = v2v_service->collectedSet.bundles; pBun < pBunEnd; pBun++) {
            maxSize = MAX(maxSize, pBun->bundle_size);
        }

        //Initialize the extraction
        v2v_service->currentExtraction.nextBundleIndex = 0U;
        v2v_service->currentExtraction.handle = (uint)hndl;

        //set the returned values
        *handle = (uint)hndl;
        *bundleCount = count;
        *maxBundleSize = maxSize;
        rc = SXM_E_OK;
    }
    sxm_mutex_unlock(&v2v_service_mutex);
    LEAVE_API("(return code=%s)", sxm_sdk_format_result(rc));
    return rc;
}

/***********************************************************************//**
 *
 * \brief Copies the next bundle of the extraction into @a destination
 *
 * \param[in]  handle identifies the extraction from which the bundle
 *     should be copied
 * \param[in]  maxBytes the maximum number of bytes to copy (usually
 *     the size of the allocated memory for @a destination)
 * \param[out] destination a pointer to where the bundle should
 *     be copied
 * \param[out] bundleSize the number of bytes in this bundle
 * 
 * \return SXM_E_OK for success,
 *     SXM_E_NOENT if there are no more bundles in this set,
 *     SXM_E_FAULT destination or bundleSize is NULL
 *     SXM_E_ERROR if the bundle set is no longer available (usually because a new set was received),
 *     SXM_E_STATE if the service is stopped,
 *     SXM_E_INVAL if the handle is not a valid handle value,
 *     another error code for other failures
 * 
 * \see sxm_v2v_begin_bundle_set
 * \see sxm_v2v_end_bundle_set
 * 
 ************************************************************************/
int sxm_v2v_extract_next_bundle(uint handle, size_t maxBytes,
        byte *destination, size_t *bundleSize) {
    size_t size = 0;
    size_t copyCount;
    uint index;
    int rc;

    ENTER_API("()");

    sxm_mutex_lock(&v2v_service_mutex);
    if ((SXM_SERVICE_OK != v2v_status.service) || (v2v_service == NULL))
    {
        rc = SXM_E_STATE; //call only valid in the OK state
    }

    else if ((destination == NULL) || (bundleSize == NULL))
    {
        rc = SXM_E_FAULT; //v2v_service shouldn't be NULL in the OK state, if it's null, it's a bug
    }

    else if (handle == 0) 
    {
        rc =  SXM_E_INVAL;
    }
    //Check if the extraction is still valid
    else if (v2v_service->currentExtraction.handle != handle) 
    {
        rc =  SXM_E_ERROR; //handle was "closed", probably b/c new bundle set came in
    }
    else 
    {
        index = v2v_service->currentExtraction.nextBundleIndex;

        if (index >= v2v_service->collectedSet.bundle_count) {
            rc =  SXM_E_NOENT; //we reached the end of the bundle set
        }
        else {

            v2v_service->currentExtraction.nextBundleIndex++;
            size = (v2v_service->collectedSet.bundles + index)->bundle_size;

            copyCount = MIN(maxBytes, size);
            memcpy(destination, (v2v_service->collectedSet.bundles + index)->bundle, copyCount);

            //set returned value
            *bundleSize = size;
            rc = SXM_E_OK;
        }
    }
    sxm_mutex_unlock(&v2v_service_mutex);
    LEAVE_API("(return code=%s, bundleSize=%d)", sxm_sdk_format_result(rc), rc == SXM_E_OK ? (int)size : -1);
    return rc;
}

/***********************************************************************//**
 *
 * \brief End the extraction of a bundle set
 *
 * \param handle the handle of the extraction being ended
 * 
 * \return SXM_E_OK for success,
 *     SXM_E_INVAL if invalid handle,
 *     SXM_E_STATE if service is stopped
 * 
 * \see sxm_v2v_begin_bundle_set
 * \see sxm_v2v_extract_next_bundle
 * 
 ************************************************************************/
int sxm_v2v_end_bundle_set(uint handle) {
    int rc;

    ENTER_API("()");
    sxm_mutex_lock(&v2v_service_mutex);
    if (SXM_SERVICE_OK != v2v_status.service) 
    {
        rc = SXM_E_STATE; //call only valid in the OK state
    }
    else if (v2v_service == NULL) 
    {
        rc = SXM_E_STATE; //shouldn't happen in the OK state, if it's null, it's a bug
    }
    else if (handle == 0 || v2v_service->currentExtraction.handle != handle) 
    {
        rc = SXM_E_INVAL; //handle no longer available
    }
    else 
    {
        v2v_service->currentExtraction.handle = 0; //0 means no extraction happening
        rc = SXM_E_OK;
    }
    sxm_mutex_unlock(&v2v_service_mutex);
    LEAVE_API("(return code=%s)", sxm_sdk_format_result(rc));
    return rc;
}


/* **********************************************************************
 *                                                                      *
 *            Engineering Layer                                         *
 *            =================                                         *
 *                                                                      *
 ************************************************************************/

/***********************************************************************//**
 *
 * \brief Sets debugging level
 * 
 * \param[in] debugMask  debug level to set
 * 
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service is not running
 *
 ************************************************************************/
int sxm_v2v_set_debug(int debugMask)
{
    int rc;

    sxm_mutex_lock(&v2v_service_mutex);
    if (SXM_SERVICE_OK != v2v_status.service)
    {
        rc = SXM_E_STATE;
    }
    else if (v2v_service == NULL) 
    {
        rc = SXM_E_STATE;//shouldn't happen in the OK state, if it's null, it's a bug
    }
    else
    {
        v2v_service->ds.debug_level = (uint)debugMask;
        DEBUG_API("debugMask=0x%08x", debugMask);
        rc = SXM_E_OK;
    }
    sxm_mutex_unlock(&v2v_service_mutex);

    return rc;
}

/***********************************************************************//**
 *
 * \brief Gets debugging level
 * 
 * \param[out] pDebugMask  current debug level
 * 
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service is not running
 * \retval SXM_E_FAULT  null argument provided
 *
 ************************************************************************/
int sxm_v2v_get_debug(int *pDebugMask)
{
    int rc;

    ENTER_API("(pDebugLevel: %p)", pDebugMask);

    sxm_mutex_lock(&v2v_service_mutex);
    if ((SXM_SERVICE_OK != v2v_status.service) || (v2v_service == NULL))
    {
        rc = SXM_E_STATE;
    }
    else if (NULL == pDebugMask) 
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        *pDebugMask = (int)v2v_service->ds.debug_level;
        DEBUG_API("debug mask: 0x%08x", *pDebugMask);
        rc = SXM_E_OK;
    }
    sxm_mutex_unlock(&v2v_service_mutex);
    LEAVE_API("(): %s", sxm_sdk_format_result(rc));
    return rc;
}

#endif

