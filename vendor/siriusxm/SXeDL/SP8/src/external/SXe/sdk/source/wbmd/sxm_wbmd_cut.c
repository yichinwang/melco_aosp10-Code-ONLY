/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 * \file sxm_wbmd_cut.c
 * \author Victor Abreu, David Franklin, Eugene Lopatukhin
 * \date 11/13/2015
 *
 * Implementation of the Cut Table for the WideBandMetadata Service.
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_WBMD
#define DEBUG_TAG "wbmd_cut"
#include "sxm_wbmd_cut_internal.h"

#if SXM_USE_WBMD_EXT_IP
#include "sxm_wbmd_util_internal.h"
#endif


/*
 * A pointer to the service structure.
 */
static CUT_SERVICE_TYPE *service;

/*
 * A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/* a function pointer passed into the WBMD thread by an audio level
thread. The WBMD thread uses the function pointer to report back
status conditions to the audio thread */
static void(*hla_audio_callback)(int, int) = NULL;

/*
 * Forward declarations
 */
static INT32 wbmd_cut_save_data(SXMIOStat *pStat, void *pArg);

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
INT32 sxm_wbmd_cut_start(SXMWBMDServiceCallback callback, int debugLevel) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_START_API(debugLevel, "callback: %p, debugLevel: %d", callback, debugLevel);

    if (callback ==  NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        service = (CUT_SERVICE_TYPE *)sxe_calloc(1, sizeof(CUT_SERVICE_TYPE));
        if (service == NULL) {
            ERROR_API("CUT_SERVICE_TYPE allocation failed");
            rc = SXM_E_NOMEM;
        }
        else {
            service->ds.debug_level = (uint)debugLevel;
            service->ds.callback = callback;

            rc = sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR);
            if (rc != SXM_EPAL_OK) {
                rc = SXM_E_THREAD;
                ERROR_API("Service mutex creation failed");
                sxe_free(service);
                service = NULL;
            }
            else {
                /* I/O Manager reg info */
                service->ds.iom.pFunc = &wbmd_cut_save_data;
                service->ds.iom.pArg = service;
                service->ds.iom.tQuota = sizeof(WbmdCutCycleData);
                service->ds.iom.psTag = DEBUG_TAG;

                /* register the auto-save callback */
                rc = sxm_iomanager_reg(&service->ds.iom);
                if (rc != SXM_E_OK) {
                    ERROR_API("I/O Manager registration failed (%s)",
                        sxm_sdk_format_result(rc));
                    sxm_mutex_destroy(&(service->service_mutex));
                    sxe_free(service);
                    service = NULL;
                }
                else {
                    /* internal startup items are handled here */
                    rc = sxm_wbmd_cut_protocol_start(service);
                    if (rc != SXM_E_OK) {
                        ERROR_API("Protocol start failed (%s)",
                            sxm_sdk_format_result(rc));
                        sxm_iomanager_unreg(&service->ds.iom);
                        sxm_mutex_destroy(&(service->service_mutex));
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
 ********************************************************************************/
void sxm_wbmd_cut_stop(void) {
    CUT_SERVICE_TYPE *pSvc;
    uint debugLevel;

    LOCK(apimutex);
    ENTER_API("");

    pSvc = service;
    debugLevel = DEBUG_VAR;

    /* service is no longer running */
    service = NULL;

    if (pSvc != NULL)
    {
        /* unreg auto save callback */
        sxm_iomanager_unreg(&pSvc->ds.iom);

        /* stop the cut protocol from processing AU */
        sxm_wbmd_cut_protocol_stop(pSvc);

        /* done with the mutex */
        sxm_mutex_destroy(&(pSvc->service_mutex));

        /* free service memory */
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
 * This function sets up a callback function for the service. 
 * No user interaction is required once the service has started. The callback is 
 * defined by the developer.
 *
 * \param[in] callback      The OEM Developer provided callback function for this service.
 * \param[in] filter        filter to control the number of WBMD callbacks.
 *
 * \retval SXM_E_OK     Callback set up correctly.
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
INT32 sxm_wbmd_cut_request(SXMWBMDRequestCallback request, UINT8 filter) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("request: %p, filter: %d", request, (int)filter);

    if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else {
        service->ds.request = request;
        service->ds.filter = filter;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the audio thread to register a callback with the 
 *  WBMD cut service when there is cut notification 
 *
 *
 * \param[in] callback   audio callback function to register 
 *
 * \retval  SXM_E_OK     audio callback is register
 * \retval  SXM_E_FAULT  audio callback pointer is NULL
 *
************************************************************************/
INT32 sxm_wbmd_cut_register_hla_audio_callback(void (*callback)(int, int)) {

    INT32 rc; 

    if(callback != NULL) {
        
        hla_audio_callback = callback;
        rc = SXM_E_OK;
    }
    else {
        
        rc = SXM_E_FAULT;
    }

    return rc; 
}

/*********************************************************************//**
 *
 * This function invokes the audio callback to notify audio thread of 
 * WBMD cut events 
 *
 *
 * \param[in]  type      
 *
 * \retval  SXM_E_OK     invoking of the callback was successful
 * \retval  SXM_E_FAULT  audio callback pointer is NULL
 *
************************************************************************/
INT32 sxm_wbmd_cut_invoke_hla_audio_callback(int type, int param) {

    INT32 rc;

    if(hla_audio_callback != NULL) {
        
        (*hla_audio_callback)(type, param);
        rc = SXM_E_OK;
        
    } else {
    
        rc = SXM_E_FAULT;
    }

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts desired data.
 * 
 * This function extracts Cut data. The OEM Developer supplies a pointer to memory where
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
SXESDK_API INT32 sxm_wbmd_cut_extract(UINT32 mRef, SXM_WBMD_CUT *ret) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("mRef: %u, ret: %p", mRef, ret);

    if (ret == NULL) {
        rc = SXM_E_FAULT;
    }
    else if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else if (SXM_GET_MREF_TYPE(mRef) != SXM_CUT_MREF_TYPE) {
        rc = SXM_E_INVAL;
    }
    else {
        rc = sxm_wbmd_cut_extract_data_cache(mRef, ret);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts desired Notification message based on MRef lookup.
 * 
 * This function extracts Cut Notifications. The OEM Developer supplies a pointer to memory where
 * the Notification will be written and selects the Notification to extract.
 *
 * \param[in] mRef      Indicates the MRef to extract a Notification for.
 * \param[in] type      Indicates the Notification type to extract, SXM_TRIGGER_CACHE or SXM_ARM_CACHE.
 * \param[out] ret      Provided by the OEM developer as free space to copy the selected data into.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service has not been initialized properly.
 * \retval SXM_E_NOENT  No data could be found for the given entry. 
 * \retval SXM_E_INVAL  Invalid type (must be SXM_TRIGGER_CACHE or SXM_ARM_CACHE) or requested MRef
 *                      is not a Cut Type.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_cut_notification_extract(UINT32 mRef, CACHE_TYPE_SPECIFIER type, SXM_WBMD_MREF_NOTIFICATION *ret) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("mRef: %u, type: %d ret: %p", mRef, type, ret);

    if (ret == NULL) {
        rc = SXM_E_FAULT;
    }
    else if (type >= (SXM_NON_ACTION_CACHE_TYPE_MAX)) {
        rc = SXM_E_INVAL;
    }
    else if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else if (SXM_GET_MREF_TYPE(mRef) != SXM_CUT_MREF_TYPE) {
        rc = SXM_E_INVAL;
    }
    else {
        rc = sxm_wbmd_protocol_ext_not_cache(SXM_GET_MREF_WSID(mRef), SXM_CUT_MREF_TYPE, type, ret);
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
 * \brief Extracts desired Notification message based on SID lookup.
 * 
 * This function extracts Cut Notifications. The OEM Developer supplies a pointer to memory where
 * the Notification will be written and selects the Notification to extract.
 *
 * \param[in] sid       Indicates the label entry slot number (WSID) being requested.
 * \param[in] type      Indicates the Notification type to extract, SXM_TRIGGER_CACHE or SXM_ARM_CACHE.
 * \param[out] ret      Provided by the OEM developer as free space to copy the selected data into.
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service has not been initialized properly.
 * \retval SXM_E_NOENT  No data could be found for the given entry or the entry is reserved. 
 * \retval SXM_E_INVAL  Invalid type (must be SXM_TRIGGER_CACHE or SXM_ARM_CACHE) or requested sid
 *                      is out of range.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_cut_not_extract_by_sid(UINT16 sid, CACHE_TYPE_SPECIFIER type, SXM_WBMD_MREF_NOTIFICATION *ret) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("sid: %d, type: %d, ret: %p", (int)sid, type, ret);

    if (ret == NULL) {
        rc = SXM_E_FAULT;
    }
    else if (type >= (SXM_NON_ACTION_CACHE_TYPE_MAX)) {
        rc = SXM_E_INVAL;
    }
    else if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else if (sid > SXI_SP_MAX_SID) {
        rc = SXM_E_INVAL;
    }
    else if (IS_WBSID_EXCLUDED_SID0_RESERVED(sid)) { 
        rc = SXM_E_NOENT;
    }
    else {
        rc = sxm_wbmd_protocol_ext_not_cache(sid, SXM_CUT_MREF_TYPE, type, ret);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts cut list for specific sid.
 * 
 * This function extracts cut list for specific sid.
 *
 * \param[in]  sid      Sid for which data extracted.
 * \param[in]  count    How many entries can be extracted (how much room in user memory). 
 * \param[out] actCount How many actually extracted. 
 * \param[out] ret      Where data is populated. 
 *
 * \retval SXM_E_OK         Data found.
 * \retval SXM_E_FAULT      User-provided memory is NULL.
 * \retval SXM_E_STATE      Service has not been initialized properly.
 * \retval SXM_E_NOENT      No data could be found for the given list. 
 * \retval SXM_E_INVAL      Invalid value for sid. 
 * \retval  SXM_E_RESOURCE  The value for count is too small to hold all entries.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_cut_list_extract(UINT16 sid, UINT16 count, UINT16 *pActCount, SXM_WBMD_CUT *ret) {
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
        rc = sxm_wbmd_cut_protocol_extract_list(sid, count, pActCount, ret);
        if (*pActCount == 0) {
            rc = SXM_E_NOENT;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts count for desired sid.
 * 
 * This function extracts count for specific sid.
 *
 * \param[in]  sid      Sid for which cut count extracted.
 * \param[in]  pCount   pointer to cut count which will be populated. 
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service has not been initialized properly.
 * \retval SXM_E_NOENT  No data could be found for the given list. 
 * \retval SXM_E_INVAL  Invalid value for sid. 
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_cut_count_for_list_extract(UINT16 sid, UINT16 *pCount) {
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
        rc = sxm_wbmd_extract_cut_list_count(sid, pCount);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 *
 * \brief Extracts extended cut list for extended cut list for a specific playtime or eSid or all
 * 
 * This function extracts extended cut table 
 *
 *\ param[in]  extExtractType   Extract new entries or all the entries
 * \param[in]  playTime      the sample time of metadata as given by uplink 
 * \param[in]  eSid     the extended SID for the IP channels
 * \param[in]  count    How many entries can be extracted (how much room in user memory). 
 * \param[out] actCount How many actually extracted. 
 * \param[out] ret      Where data is populated. 
 *
 * \retval SXM_E_OK         Data found.
 * \retval SXM_E_FAULT      User-provided memory is NULL.
 * \retval SXM_E_STATE      Service has not been initialized properly.
 * \retval SXM_E_NOENT      No data could be found for the given list. 
 * \retval SXM_E_INVAL      Invalid value for sid. 
 * \retval  SXM_E_RESOURCE  The value for count is too small to hold all entries.
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
SXESDK_API INT32 sxm_wbmd_ext_cut_list_extract(SXM_EXT_EXTRACT_FILTER extExtractFilter, UINT32 playTime, UINT16 eSid, UINT16 count, UINT16 *pActCount, SXM_WBMD_EXT_CUT *ret) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("extExtractFilter %d, playTime: %d, eSid: %d, count: %d, pActCount: %p, ret: %p",
               (int) extExtractFilter, playTime, eSid, (int)count, pActCount, ret);

    if ((pActCount == NULL) || (ret == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if ((service == NULL) || (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_TABLES_ONLY)) {
        rc = SXM_E_STATE;
    }

    else if (count == 0) {
        rc = SXM_E_INVAL;
    }

    else if (((extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_ESID) ||
              (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_ESID_AND_PLAYTIME) || 
              (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID) ||
              (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID_AND_PLAYTIME)) &&
              ((eSid < SXM_ARCH_NUM_EXT_SAT_SIDS) || (eSid >= SXM_ARCH_NUM_EXT_IP_SIDS))) {
        rc = SXM_E_INVAL;
    }
    
    else {
        rc = sxm_wbmd_util_ext_list_extract(SXM_WBMD_EXT_CUT_CACHE,extExtractFilter, playTime, eSid, count, pActCount, ret);
        if (*pActCount == 0) {
            rc = SXM_E_NOENT;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}
#endif

/*****************************************************************************//**
 *
 * \brief Extracts extended cut list count for extended cut list for a specific playtime or eSid or all
 * 
 * This function extracts extended cut table count
 *
  *\ param[in]  extExtractType   Extract new entries or all the entries
 * \param[in]  playTime      the sample time of metadata as given by uplink 
 * \param[in]  eSid     the extended SID for the IP channels
 * \param[in]  pCount   pointer to cut count which will be populated. 
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_FAULT  User-provided memory is NULL.
 * \retval SXM_E_STATE  Service has not been initialized properly.
 * \retval SXM_E_NOENT  No data could be found for the given list. 
 * \retval SXM_E_INVAL  Invalid value for sid. 
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
SXESDK_API INT32 sxm_wbmd_ext_cut_count_for_list_extract(SXM_EXT_EXTRACT_FILTER extExtractFilter, UINT32 playTime, UINT16 eSid, UINT16 *pCount) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_API("extExtractFilter %d, playTime: %d, eSid: %d, pCount: %p", 
        (int) extExtractFilter, playTime, eSid, pCount);

    if (pCount == NULL) {
        rc = SXM_E_FAULT;
    }

    else if ((service == NULL) ||(sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_TABLES_ONLY)) {
        rc = SXM_E_STATE;
    }
    else if (((extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_ESID) ||
              (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_ESID_AND_PLAYTIME) || 
              (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID) ||
              (extExtractFilter == SXM_WBMD_EXT_EXTRACT_FILTER_NEW_ESID_AND_PLAYTIME)) &&
              ((eSid < SXM_ARCH_NUM_EXT_SAT_SIDS) || (eSid >= SXM_ARCH_NUM_EXT_IP_SIDS))) {
        rc = SXM_E_INVAL;
    }
    else {
        sxm_wbmd_util_ext_list_count(SXM_WBMD_EXT_CUT_CACHE,extExtractFilter, playTime, eSid, pCount);

        if (*pCount == 0) {
            rc = SXM_E_NOENT;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}
#endif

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
 INT32 sxm_wbmd_cut_set_debug(INT32 debugLevel) {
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
INT32 sxm_wbmd_cut_get_debug(INT32 *pDebugLevel)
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
 * The routine flushes any cached cut service data required to be persisted over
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
static INT32 wbmd_cut_save_data(SXMIOStat *pStat, void *pArg)
{
    INT32 rc = SXM_E_STATE;
    CUT_SERVICE_TYPE *pService = (CUT_SERVICE_TYPE*)pArg;

    ENTER_API("pStat: %p, pArg: %p", pStat, pArg);

    /* service state check */
    if (pService != NULL) {
        LOCK(pService->service_mutex);
        rc = sxm_wbmd_cut_cfile_commit(pService, pStat);
        UNLOCK(pService->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

#endif
