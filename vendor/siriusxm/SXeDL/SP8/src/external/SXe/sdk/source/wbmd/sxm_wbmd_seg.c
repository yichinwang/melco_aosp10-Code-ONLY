/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 * \file sxm_wbmd_seg.c
 * \author Victor Abreu, David Franklin, Eugene Lopatukhin
 * \date 03/07/2016
 *
 * Implementation of the segment Table for the WideBandMetadata Service.
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_WBMD
#define DEBUG_TAG "wbmd_seg"
#include "sxm_wbmd_seg_internal.h"
 
/*
 * A pointer to the service structure.
 */
static SEG_SERVICE_TYPE *service;

/*
 * A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/*
 * Forward declarations
 */
static INT32 wbmd_seg_save_data(SXMIOStat *pStat, void *pArg);

/*******************************************************************************//**
 *
 * \brief Starts the SXM WBMD subservice
 *
 * First it checks to see if the service has already started. If not then it
 * initializes information about the service, then starts the  SXM protocol
 * decoder and low level functions. When successful data collection will start.
 * 
 * \param[in] callback      A callback function defined by the OEM developer to be called
 *                          when the service needs to report some information after a successful start.
 * \param[in] debugLevel    Set the service debug level. This should be set to 0 for release code.
 *
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_FAULT      Service pointer is NULL.
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval SXM_E_THREAD     Mutex could not be initialized for the service.
 * \retval SXM_E_RESOURCE   Resource unavailable.
 *
 ********************************************************************************/
INT32 sxm_wbmd_seg_start(SXMWBMDServiceCallback callback, int debugLevel) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_START_API(debugLevel, "callback: %p, debugLevel: %d", callback, debugLevel);

    if (callback ==  NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        service = (SEG_SERVICE_TYPE *)sxe_calloc(1, sizeof(SEG_SERVICE_TYPE));
        if (service == NULL) {
            ERROR_API("SEG_SERVICE_TYPE allocation failed");
            rc = SXM_E_NOMEM;
        }
        else {
            service->ds.debug_level = (uint)debugLevel;
            service->ds.callback = callback;

            rc = sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR);
            if (rc != SXM_EPAL_OK) {
                ERROR_API("Service mutex creation failed");
                rc = SXM_E_THREAD;
                sxe_free(service);
                service = NULL;
            }
            else {
                /* I/O Manager reg info */
                service->ds.iom.pFunc = &wbmd_seg_save_data;
                service->ds.iom.pArg = service;
                service->ds.iom.tQuota = sizeof(WbmdSegCycleData);
                service->ds.iom.psTag = DEBUG_TAG;

                /* register the auto-save callback */
                rc = sxm_iomanager_reg(&service->ds.iom);
                if (rc != SXM_E_OK) {
                    ERROR_API("IO Manager registration failed (rc=%d)", rc);
                    sxm_mutex_destroy(&service->service_mutex);
                    sxe_free(service);
                    service = NULL;
                }
                else {
                    /* internal startup items are handled here */
                    rc = sxm_wbmd_seg_protocol_start(service);
                    if (rc != SXM_E_OK) {
                        ERROR_API("Protocol start failed (rc=%d)", rc);
                        sxm_iomanager_unreg(&service->ds.iom);
                        sxm_mutex_destroy(&service->service_mutex);
                        sxe_free(service);
                        service = NULL;
                    }
                }
            }
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Stops the service
 * 
 * This function stops the service and cleans up memory.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 *
 ********************************************************************************/
void sxm_wbmd_seg_stop(void) {
    SEG_SERVICE_TYPE *pSvc;
    uint debugLevel;

    LOCK(apimutex);
    ENTER_API("");

    pSvc = service;
    debugLevel = DEBUG_VAR;

    /* service is no longer running */
    service = NULL;

    if (pSvc != NULL)
    {
        /* un-register the auto-save callback */
        sxm_iomanager_unreg(&pSvc->ds.iom);
        /* stop the event from processing AU */
        sxm_wbmd_seg_protocol_stop(pSvc);
        /* done with the mutex */
        sxm_mutex_destroy(&pSvc->service_mutex);
        sxe_free(pSvc);
    }

    LEAVE_START_API(debugLevel, "");
    UNLOCK(apimutex);

    return;
}

/*****************************************************************************//**
 *
 * \brief Sets up a service request
 * 
 * This function sets up a callback function for the subservice. 
 * This should be called after sxm_wbmd_request().
 *
 * \param[in] callback      The OEM Developer provided callback function for this service.
 *                          This should be the callback specified by the user when calling sxm_wbmd_request().
 * \param[in] requestFilter Provided by the OEM developer to indicate what will trigger a request
 *                          callback. 
 *
 * \retval SXM_E_OK     Callback set up correctly.
 * \retval SXM_E_NOMEM  Invalid or empty callback.
 *
 ********************************************************************************/
INT32 sxm_wbmd_seg_request(SXMWBMDRequestCallback callback, UINT8 requestFilter) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("callback: %p, requestFilter: %d", callback, (int)requestFilter);

    if (callback == NULL) {
        rc = SXM_E_NOMEM;
    }
    else {
        service->ds.request = callback;
        service->ds.filter = requestFilter;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts desired segment data for specific mRef.
 * 
 * This function extracts segment data for specific mRef. The OEM Developer supplies a pointer to memory where
 * the data will be written.
 *
 * \param[in] mRef      Indicates the label entry number being requested.
 * \param[out] ret      Provided by the OEM developer as free space to copy the selected data into.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service has not been initialized properly.
 * \retval SXM_E_NOENT  No data could be found for the given entry. 
 * \retval SXM_E_INVAL  Incorrect MRef Type requested. 
 *
 ********************************************************************************/
INT32 sxm_wbmd_seg_for_mref_extract(UINT32 mRef, SXM_WBMD_SEGMENT *ret) {

    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("mRef: %d, ret: %p", (int)mRef, ret);

    if (ret == NULL) {
        rc = SXM_E_FAULT;
    }
    else if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else if (SXM_GET_MREF_TYPE(mRef) != SXM_SEG_MREF_TYPE) {
        rc = SXM_E_INVAL;
    }
    else {
        rc = sxm_wbmd_extract_seg_data_cache(mRef, ret);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts desired segment data for list of mRef's.
 * 
 * This function extracts segment data for specified list of mRef's. The OEM Developer supplies a pointer to memory where
 * the data will be written. 
 *
 * \param[in]  mRefList  List of mRef's for which segments are being extracted.
 * \param[in]  mRefCount Number of entried in mRefList 
 * \param[out] retList Array of SXM_WBMD_segment entries which will be populated with segments corresponding to mRefList
 * \param[out] mrefFoundFlag Array of flags corresponding to each mRefList entry where TRUE if entry found and FALSE otherwise.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service has not been initialized properly.
 * \retval SXM_E_NOENT  No data could be found for the given list. 
  * \retval SXM_E_INVAL  one of the parameters is not valid. 
 *
 ********************************************************************************/
INT32 sxm_wbmd_seg_for_mref_list_extract(UINT32 *mRefList, UINT32 mRefCount,
                                         SXM_WBMD_SEGMENT *retList, BOOL *mrefFoundFlag) {

    INT32 rc = SXM_E_OK;
    UINT32 i;

    LOCK(apimutex);
    ENTER_API("mRefList: %p, mRefCount: %d, retList: %p, mrefFoundFlag: %p",
              mRefList, (int)mRefCount, retList, mrefFoundFlag);

    if ((mRefList == NULL) || (retList == NULL) || (mrefFoundFlag == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else {
        for (i = 0; i < mRefCount; i++) {
            if (SXM_GET_MREF_TYPE(mRefList[i]) != SXM_SEG_MREF_TYPE) {
                break;
            }
        }
        if (i != mRefCount) {
            rc = SXM_E_INVAL;
        }
        else {
            rc = sxm_wbmd_extract_seg_data_cache_list_for_list_of_mrefs(mRefList, mRefCount, retList, mrefFoundFlag);
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts segment count for desired sid.
 * 
 * This function extracts segment count for specific sid.
 *
 * \param[in]  sid  Sid for which segment cound extracted.
 * \param[in]  pCount pointer to segment count which will be populated. 
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service has not been initialized properly.
 * \retval SXM_E_NOENT  No data could be found for the given list. 
 * \retval SXM_E_INVAL Invalid value for sid. 
 *
 ********************************************************************************/
INT32 sxm_wbmd_seg_count_for_sid_extract(UINT16 sid, UINT16 *pCount) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("sid: %d, pCount: %p", (int)sid, pCount);

    if (pCount == NULL) {
        rc = SXM_E_FAULT;
    }

    else if (service == NULL) {
        rc = SXM_E_STATE;
    }

    else if (sid > SXI_SP_MAX_SID) {
        rc = SXM_E_INVAL;
    }

    else if (IS_WBSID_RESERVED(sid)) {
        rc = SXM_E_NOENT;
    }
    else {
        rc = sxm_wbmd_extract_seg_data_cache_count(sid, pCount);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts segment  list for specific sid.
 * 
 * This function extracts segment list for specific sid.
 *
 * \param[in]  sid      Sid for which segment cound extracted.
 * \param[in]  count    How many segment entries can be extracted (how much room in pProg). 
 * \param[out] actCount How many segment actually extracted. 
 * \param[out] ret      Where segment data is populated. 
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service has not been initialized properly.
 * \retval SXM_E_NOENT  No data could be found for the given list. 
 * \retval SXM_E_INVAL Invalid value for sid. 
 *
 ********************************************************************************/

INT32 sxm_wbmd_seg_list_for_sid_extract(UINT16 sid, UINT16 count, UINT16 *pActCount, SXM_WBMD_SEGMENT *ret) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("sid: %d, count: %d, pActCount: %p, ret: %p",
              (int)sid, (int)count, pActCount, ret);

    if ((pActCount == NULL) || (ret == NULL)) {
        rc = SXM_E_FAULT;
    }

    else if (service == NULL) {
        rc = SXM_E_STATE;
    }

    else if (count == 0) {
        rc = SXM_E_INVAL;
    }

    else if (sid > SXI_SP_MAX_SID) {
        rc = SXM_E_INVAL;
    }
    else if (IS_WBSID_RESERVED(sid)) {
        rc = SXM_E_NOENT;
    }
    else {
        rc = sxm_wbmd_extract_seg_data_cache_list(sid, count, pActCount, ret);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts desired Notification message by MRef.
 * 
 * This function extracts segment Notifications. The OEM Developer supplies a pointer to memory where
 * the Notification will be written and selects the Notification to extract.
 *
 * \param[in] mRef      Indicates the label entry number being requested.
 * \param[in] type      Indicates the Notification type to extract, SXM_TRIGGER_CACHE or SXM_ARM_CACHE.
 * \param[out] ret      Provided by the OEM developer as free space to copy the selected data into.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service has not been initialized properly.
 * \retval SXM_E_NOENT  No data could be found for the given entry. 
 * \retval SXM_E_INVAL  Invalid type (must be SXM_TRIGGER_CACHE or SXM_ARM_CACHE).
 * \retval SXM_E_INVAL  Incorrect MRef Type requested. 
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_seg_notification_extract(UINT32 mRef, CACHE_TYPE_SPECIFIER type, SXM_WBMD_MREF_NOTIFICATION *ret) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("mRef: %d, type: %d, ret: %p", (int)mRef, type, ret);

    if (ret == NULL) {
        rc = SXM_E_FAULT;
    }
    else if (type >= SXM_NON_ACTION_CACHE_TYPE_MAX) {
        rc = SXM_E_INVAL;
    }
    else if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else if (SXM_GET_MREF_TYPE(mRef) != SXM_SEG_MREF_TYPE) {
        rc = SXM_E_INVAL;
    }
    else {
        rc = sxm_wbmd_protocol_ext_not_cache(SXM_GET_MREF_WSID(mRef), SXM_SEG_MREF_TYPE, type, ret);
        if ((rc == SXM_E_OK) && (ret->mRef != mRef)) {
            memset(ret, 0, sizeof(SXM_WBMD_MREF_NOTIFICATION));
            rc = SXM_E_NOENT;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts desired Notification message by SID.
 * 
 * This function extracts segment Notifications. The OEM Developer supplies a pointer to memory where
 * the Notification will be written and selects the Notification to extract.
 *
 * \param[in] sid       Indicates the label entry slot number (WSID) being requested.
 * \param[in] type      Indicates the Notification type to extract, SXM_TRIGGER_CACHE or SXM_ARM_CACHE.
 * \param[out] ret      Provided by the OEM developer as free space to copy the selected data into.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service has not been initialized properly.
 * \retval SXM_E_NOENT  No data could be found for the given entry. 
 * \retval SXM_E_INVAL  Invalid type (must be SXM_TRIGGER_CACHE or SXM_ARM_CACHE).
 * \retval SXM_E_INVAL  sid input is invalid.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_seg_not_extract_by_sid(UINT16 sid, CACHE_TYPE_SPECIFIER type,
                                                 SXM_WBMD_MREF_NOTIFICATION *ret) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("sid: %d, type: %d, ret: %p", (int)sid, type, ret);

    if (ret == NULL) {
        rc = SXM_E_FAULT;
    }
    else if (type >= SXM_NON_ACTION_CACHE_TYPE_MAX) {
        rc = SXM_E_INVAL;
    }
    else if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else if (sid > SXI_SP_MAX_SID) {
        rc = SXM_E_INVAL;
    }
    else if (IS_WBSID_RESERVED(sid)) { 
        rc = SXM_E_NOENT;
    }
    else {
        rc = sxm_wbmd_protocol_ext_not_cache(sid, SXM_SEG_MREF_TYPE, type, ret);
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
INT32 sxm_wbmd_seg_set_debug(INT32 debugLevel) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);

    if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else {
        service->ds.debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel=%d", debugLevel);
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
INT32 sxm_wbmd_seg_get_debug(INT32 *pDebugLevel)
{
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("pDebugLevel: %p", pDebugLevel);

    if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else if (pDebugLevel == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        *pDebugLevel = (INT32)service->ds.debug_level;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * The routine flushes any cached evt service data required to be persisted over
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
static INT32 wbmd_seg_save_data(SXMIOStat *pStat, void *pArg) {
    INT32 rc = SXM_E_STATE;
    SEG_SERVICE_TYPE *pService = (SEG_SERVICE_TYPE*)pArg;

    ENTER_DBF("pStat: %p, pArg: %p", pStat, pArg);

    /* service state check */
    if (pService != NULL)
    {
        LOCK(pService->service_mutex);
        rc = sxm_wbmd_seg_cfile_commit(pService, pStat);
        UNLOCK(pService->service_mutex);
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}
#endif 