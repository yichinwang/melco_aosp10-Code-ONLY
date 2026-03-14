/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_wbmd_evt.c
 * \author Victor Abreu
 * \date 3/23/2016
 *
 * Implementation of the SiriusXM SDK for Wide Band Metadata Version tables. 
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_WBMD
#define DEBUG_TAG "wbmd_ver"
#include "sxm_wbmd_ver_internal.h"

/*
 * A pointer to the service structure.
 */
static WbmdVerServiceType *service;
/*
 * A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/*
 * Forward declarations
 */
static INT32 wbmd_ver_save_data(SXMIOStat *pStat, void *pArg);

/*******************************************************************************//**
 *
 * \brief Starts the SXM WBMD version subservice
 *
 * First it checks to see if the subservice has already started. If not then it
 * initializes information about the WBMD version subservice.
 * 
 * \param[in] callback      A callback function defined by the OEM developer to be called
 *                          when the service needs to report some information after a successful start.
 * \param[in] debugLevel    Set the service debug level. This should be set to 0 for release code.
 *
 * \retval SXM_E_OK         Start completed successfully.
 * \retval SXM_E_STATE      Service is already running
 * \retval SXM_E_FAULT      Service pointer is NULL.
 * \retval SXM_E_NOMEM      Memory could not be allocated for the service.
 * \retval SXM_E_RESOURCE   Resource unavailable.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ver_start(SXMWBMDServiceCallback callback, int debugLevel) {

    BOOL mutexInitialized = FALSE;
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    ENTER_START_API(debugLevel, "callback: %p, debugLevel: %d", callback, debugLevel);

    /* service needs to be in stopped state to start it */
    if (service != NULL) {
        ERROR_API("Service already started");
        rc = SXM_E_STATE;
    }
    else {
        /* allocate memory for WBMD category table service */
        service = (WbmdVerServiceType *)sxe_calloc(1, sizeof(WbmdVerServiceType));
        if (service == NULL) {
            ERROR_API("Failed to allocate WbmdVerServiceType");
            rc = SXM_E_NOMEM;
        }
        /* service mutex is used when accessing shared critical area
        between processing AU and high level APIs */
        else if (sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR) != SXM_EPAL_OK) {
            ERROR_API("Failed to init mutex");
            rc = SXM_E_RESOURCE;
        }
        else {
            mutexInitialized = TRUE;

            /* set the debug level */
            service->ds.debug_level = (uint)debugLevel;

            /* save the callback */
            service->ds.callback = callback;

            /* I/O Manager reg info */
            service->ds.iom.pFunc = &wbmd_ver_save_data;
            service->ds.iom.pArg = service;
            service->ds.iom.tQuota = sizeof(WbmdVerCycleData);
            service->ds.iom.psTag = DEBUG_TAG;

            /* register the auto-save callback */
            rc = sxm_iomanager_reg(&service->ds.iom);
            if (rc == SXM_E_OK) {
                /* internal startup items are handled here */
                rc = sxm_wbmd_ver_protocol_start(service);
                if (rc != SXM_E_OK) {
                    ERROR_API("Protocol start failed (rc=%d)", rc);
                    sxm_iomanager_unreg(&service->ds.iom);
                }
            }
            else {
                ERROR_API("IO Manager registration failed (rc=%d)", rc);
            }
        }
    }

    /* Is there a failure ? */
    /* Is the service partially started ? */
    if (rc != SXM_E_OK){
        /* was the service memory allocated ? */
        if (service != NULL) {
            /* was the service mutex  initialized ? */
            if (mutexInitialized == TRUE) {
                sxm_mutex_destroy(&service->service_mutex);
            }
            sxe_free(service);
            service = NULL;
        }
        ERROR_API("WBMD version fail to start (rc=%d)", rc);
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 * Stops the WBMD version subservice
 * 
 * This function stops the SXM WBMD service and cleans up memory.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 *
 ********************************************************************************/
void sxm_wbmd_ver_stop(void) {
    WbmdVerServiceType *pSvc;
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
        sxm_wbmd_ver_protocol_stop(pSvc);

        /* done with the mutex */
        sxm_mutex_destroy(&pSvc->service_mutex);
        /* release the memory */
        sxe_free(pSvc);
    }

    LEAVE_START_API(debugLevel, "");
    UNLOCK(apimutex);

    return;
}


/*****************************************************************************//**
 * Sets up a service request
 * 
 * This function sets up a callback function for the service. 
 * No user interaction is required once the service has started. The callback is 
 * defined by the developer.
 *
 * \param[in] callback      The OEM Developer provided callback function for this service.
 * \param[in] filter        filter to reduce the number of callbacks
 *
 * \retval SXM_E_OK     Callback set up correctly.
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ver_request(SXMWBMDRequestCallback request, UINT8 filter) {
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("request: %p, filter: %d", request, (int)filter);

    if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else {
        sxm_wbmd_ver_protocol_request(request, filter);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * Notifies the listener via the request callback if it has been set
 ********************************************************************************/
void sxm_wbmd_ver_notify_current(void) {
    ENTER_API("");
    if (service != NULL) {
        sxm_wbmd_ver_protocol_notify_current();
    }
    LEAVE_API("");
    return;
}

/*****************************************************************************//**
 * Gets the WBMD version object
 * 
 * This function gets the version object
 * 
 * \param[out] ret      version object
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_INVAL  Parameter out of range.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
INT32 sxm_wbmd_ver_extract(SXM_WBMD_VER *ret) {

    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("ret: %p", ret);

    /* Is the service running ? */
    if (service == NULL) {
         /* service not running */
         rc = SXM_E_STATE;
    }
    /* Is the output or return pointer non-NULL */
    else if (ret == NULL) {
         /* no where to put the requested information */
         rc = SXM_E_FAULT;
    }
    else {
        /* get the current uplink version */
        sxm_wbmd_ver_protocol_extract(ret);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * Gets the WBMD extended version object
 * 
 * This function gets the version object
 * 
 * \param[out] ret      version object
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_INVAL  Parameter out of range.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
INT32 sxm_wbmd_ext_ver_extract(SXM_WBMD_EXT_VER *ret) {

    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("ret: %p", ret);

    /* Is the service running ? */
    if ((service == NULL) || (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_TABLES_ONLY)) {
         /* service not running */
         rc = SXM_E_STATE;
    }
    /* Is the output or return pointer non-NULL */
    else if (ret == NULL) {
         /* no where to put the requested information */
         rc = SXM_E_FAULT;
    }
    else {
        /* get the current uplink version */
        sxm_wbmd_ext_ver_protocol_extract(ret);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}
#endif

/*****************************************************************************//**
 * Gets the WBMD active category version object (WBMD PRIVATE INTERNAL FUNCTION)
 * 
 * This function gets the category version object
 * 
 * \param[out] ret      version object
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *\retval SXM_E_NOENT  no version table available 
 *
 ********************************************************************************/
 INT32 sxm_wbmd_ver_cat_ver_extract(UINT16 *pCatVer) {

    SXMResultCode rc;

    /* Is the service running ? */
    if (service == NULL) {
         /* service not running */
         rc = SXM_E_STATE;
    }
    /* Is the output or return pointer non-NULL */
    else if (pCatVer == NULL) {
         /* no where to put the requested information */
         rc = SXM_E_FAULT;
    }
    /* Is the version table available ? */ 
    else if(verTabState(service) != SXM_WBMD_TABLE_STATE_AVAIL) {
        /* no  version table available */
        rc = SXM_E_NOENT; 
    }
    else {
        /* get the current uplink version */
        *pCatVer = service->pWbmdVerTab->ver.catVer;
        rc = SXM_E_OK;
    }

    return rc;
}

/*****************************************************************************//**
 * Gets the WBMD active category member version object (WBMD PRIVATE INTERNAL FUNCTION)
 * 
 * This function gets the category member version object
 * 
 * \param[out] ret      version object
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *\retval SXM_E_NOENT  no version table available 
 *
 ********************************************************************************/
 INT32 sxm_wbmd_ver_cat_mem_ver_extract(UINT16 *pCatMemVer) {

    INT32 rc;

    /* Is the service running ? */
#if SXM_USE_WBMD_EXT_IP
    if ((service == NULL) || (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_AND_IP_TABLES)) {
#else 
    if (service == NULL) {
#endif
         /* service not running */
         rc = SXM_E_STATE;
    }
    /* Is the output or return pointer non-NULL */
    else if (pCatMemVer == NULL) {
         /* no where to put the requested information */
         rc = SXM_E_FAULT;
    }
    /* Is the version table available ? */ 
    else if(verTabState(service) != SXM_WBMD_TABLE_STATE_AVAIL) {
        /* no  version table available */
        rc = SXM_E_NOENT; 
    }
    else {
        /* get the current uplink version */
        *pCatMemVer = service->pWbmdVerTab->ver.catMemVer;
        rc = SXM_E_OK;
    }

    return rc;
}


/*****************************************************************************//**
 * Gets the WBMD active extended category member version object (WBMD PRIVATE INTERNAL FUNCTION)
 * 
 * This function gets the category member version object
 * 
 * \param[out] ret      version object
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_NOENT   The extended version of version table is not availiable 
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 * \retval SXM_E_NOENT  no extended version table available 
 *
 ********************************************************************************/
 #if SXM_USE_WBMD_EXT_IP
 INT32 sxm_wbmd_ext_ver_cat_mem_ver_extract(UINT16 *pCatMemExtVer) {

    SXMResultCode rc;

    /* Is the service running ? */
    if ((service == NULL) || (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_TABLES_ONLY)) {
         /* service not running */
         rc = SXM_E_STATE;
    }
    /* Is the output or return pointer non-NULL */
    else if (pCatMemExtVer == NULL) {
         /* no where to put the requested information */
         rc = SXM_E_FAULT;
    }
    /* Is the normal version table available ? */ 
    else if(verTabState(service) != SXM_WBMD_TABLE_STATE_AVAIL) {
        /* no  normal version table available */
        rc = SXM_E_NOENT; 
    }
    /* Is the extended version table available ? */ 
    else if(extVerTabState(service) != SXM_WBMD_TABLE_STATE_AVAIL) {
        /* no extended version table available */
        rc = SXM_E_NOENT; 
    }
    /* Does  the extended version of version table  IntegratedVersion equal the current 
        normal version of version table ? */
    else if(service->pWbmdExtVerTab->extVer.IntegratedVer !=  verTabVer(service)) {
        /* the integrated version does not match the master of version of version table */
        rc = SXM_E_NOENT;
    }
    else {
        /* get the current uplink version */
        *pCatMemExtVer = service->pWbmdExtVerTab->extVer.extCatMemVer;
        rc = SXM_E_OK;
    }

    return rc;
}
#endif

/*****************************************************************************//**
 * Gets the WBMD active channel version object (WBMD PRIVATE INTERNAL FUNCTION)
 * 
 * This function gets the category member version object
 * 
 * \param[out] ret      version object
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *\retval SXM_E_NOENT  no version table available 
 *
 ********************************************************************************/
 INT32 sxm_wbmd_ver_ch_ver_extract(UINT16 *pChVer) {

    SXMResultCode rc;

    /* Is the service running ? */
    if (service == NULL) {
         /* service not running */
         rc = SXM_E_STATE;
    }
    /* Is the output or return pointer non-NULL */
    else if (pChVer == NULL) {
         /* no where to put the requested information */
         rc = SXM_E_FAULT;
    }
    /* Is the version table available ? */ 
    else if (verTabState(service) != SXM_WBMD_TABLE_STATE_AVAIL) {
        /* no  version table available */
        rc = SXM_E_NOENT; 
    }
    else {
        /* get the current uplink version */
        *pChVer = service->pWbmdVerTab->ver.chVer;
        rc = SXM_E_OK;
    }

    return rc;
}

/*****************************************************************************//**
 * Gets the WBMD active extended channel version object (WBMD PRIVATE INTERNAL FUNCTION)
 * 
 * This function gets the extended channel table version object
 * 
 * \param[out] ret      version object
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 * \retval SXM_E_NOENT  no extended version table available 
 *
 ********************************************************************************/
 #if SXM_USE_WBMD_EXT_IP
 INT32 sxm_wbmd_ver_ext_ch_ver_extract(UINT16 *pExtChVer) {

    SXMResultCode rc;

    /* Is the service running ? */
    if ((service == NULL) || (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_TABLES_ONLY)) {
         /* service not running */
         rc = SXM_E_STATE;
    }
    /* Is the output or return pointer non-NULL */
    else if (pExtChVer == NULL) {
         /* no where to put the requested information */
         rc = SXM_E_FAULT;
    }
    /* Is the normal version table available ? */ 
    else if(verTabState(service) != SXM_WBMD_TABLE_STATE_AVAIL) {
        /* no  normal version table available */
        rc = SXM_E_NOENT; 
    }
    /* Is the extended version table available ? */ 
    else if(extVerTabState(service) != SXM_WBMD_TABLE_STATE_AVAIL) {
        /* no extended version table available */
        rc = SXM_E_NOENT; 
    }
    /* Does  the extended version of version table  IntegratedVersion equal the current 
        normal version of version table ? */
    else if(service->pWbmdExtVerTab->extVer.IntegratedVer != verTabVer(service)) {
        /* the integrated version does not match the master of version of version table */
        rc = SXM_E_NOENT;
    }
    else {
        /* get the current uplink version */
        *pExtChVer = service->pWbmdExtVerTab->extVer.extChVer;
        rc = SXM_E_OK;
    }

    return rc;
}

#endif

/*****************************************************************************//**
 * Sets debugging level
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
INT32 sxm_wbmd_ver_set_debug(INT32 debugLevel) {
    SXMResultCode rc;

    LOCK(apimutex);

    if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else {
        service->ds.debug_level = (uint)debugLevel;
        rc = SXM_E_OK;
        DEBUG_API("debugLevel=%d", debugLevel);
    }

    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * Gets debugging level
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
INT32 sxm_wbmd_ver_get_debug(INT32 *pDebugLevel)
{
    SXMResultCode rc;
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
        rc = SXM_E_OK;
        DEBUG_API("debugLevel: %d", *pDebugLevel);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 * The routine flushes any cached ver service data required to be persisted over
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
static INT32 wbmd_ver_save_data(SXMIOStat *pStat, void *pArg) {
    INT32 rc = SXM_E_STATE;
    WbmdVerServiceType *pService = (WbmdVerServiceType *)pArg;

    ENTER_API("pStat: %p, pArg: %p", pStat, pArg);

    /* service state check */
    if (pService != NULL) {
        LOCK(pService->service_mutex);
        rc = sxm_wbmd_ver_cfile_commit(pService, pStat);
        UNLOCK(pService->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}
#endif
