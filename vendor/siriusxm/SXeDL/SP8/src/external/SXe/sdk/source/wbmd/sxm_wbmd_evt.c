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
 * Implementation of the SiriusXM SDK for Wide Band Metadata Event tables. 
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_WBMD
#define  DEBUG_TAG "wbmd_evt"
#include "sxm_wbmd_evt_internal.h"

/*
 * A pointer to the service structure.
 */
static WbmdEvtServiceType *service;
/*
 * A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/*
 * Forward declarations
 */
static INT32 wbmd_evt_save_data(SXMIOStat *pStat, void *pArg);

/*******************************************************************************//**
 *
 * \brief Starts the SXM WBMD event subservice
 *
 * First it checks to see if the subservice has already started. If not then it
 * initializes information about the WBMD event subservice.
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
INT32 sxm_wbmd_evt_start(SXMWBMDServiceCallback callback, int debugLevel) {

    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_START_API(debugLevel, "callback: %p, debugLevel: %d", callback, debugLevel);

    /* service needs to be in stopped state to start it */
    if (service != NULL) {
        ERROR_API("Service already started");
        rc = SXM_E_STATE;
    }
    else {
        BOOL mutexInitialized = FALSE;
        WbmdEvtServiceType *evt;
        /* allocate memory for WBMD category table service */
        evt = (WbmdEvtServiceType *)sxe_calloc(1, sizeof(WbmdEvtServiceType));
        if (evt == NULL) {
            ERROR_API("WbmdEvtServiceType allocation failed");
            rc = SXM_E_NOMEM;
        }
        /* service mutex is used when accessing shared critical area
        between processing AU and high level APIs */
        else if (sxm_mutex_init(&evt->service_mutex, SXM_MUTEX_TYPE_REGULAR) != SXM_EPAL_OK) {
            ERROR_API("Service mutex init failed");
            rc = SXM_E_RESOURCE;
        }
        else {

            mutexInitialized = TRUE;
            /* set the debug level */
            evt->ds.debug_level = (uint)debugLevel;

            /* save the callback */
            evt->ds.callback = callback;

            /* I/O Manager reg info */
            evt->ds.iom.pFunc = &wbmd_evt_save_data;
            evt->ds.iom.pArg = evt;
            evt->ds.iom.tQuota = sizeof(WbmdEvtCycleData);
            evt->ds.iom.psTag = DEBUG_TAG;

            /* register the auto-save callback */
            rc = sxm_iomanager_reg(&evt->ds.iom);
            if (rc == SXM_E_OK) {
                /* internal startup items are handled here */
                rc = sxm_wbmd_evt_protocol_start(evt);
                if (rc == SXM_E_OK) {
                    service = evt;
                    evt = NULL;
                }
                else
                {
                    ERROR_API("Protocol start failed (rc=%d)", rc);
                    sxm_iomanager_unreg(&evt->ds.iom);
                }
            }
            else {
                ERROR_API("IO Manager registration failed (rc=%d)", rc);
            }
        }
        /* Is there a failure ? */
        /* Is the service partially started ? */
        if (rc != SXM_E_OK) {
            /* was the service memory allocated ? */
            if (evt != NULL) {
                /* was the service mutex  initialized ? */
                if (mutexInitialized == TRUE) {
                    sxm_mutex_destroy(&evt->service_mutex);
                }

                sxe_free(evt);
            }

            ERROR_API("WBMD Evt fail to start (rc=%d)", rc);
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * Stops the WBMD event subservice
 * 
 * This function stops the SXM WBMD Evt service and cleans up memory.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 ********************************************************************************/
void sxm_wbmd_evt_stop(void) {
    WbmdEvtServiceType *pSvc;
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
        sxm_wbmd_evt_protocol_stop(pSvc);

        /* done with the mutex */
        sxm_mutex_destroy(&pSvc->service_mutex);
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
 * \param[in] filter        filter to control the number of WBMD callbacks
 *
 * \retval SXM_E_OK     Callback set up correctly.
 * \retval SXM_E_STATE  Service is not running.
 *
 ********************************************************************************/
INT32 sxm_wbmd_evt_request(SXMWBMDRequestCallback request, UINT8 filter) {
    SXMResultCode rc;

    LOCK(apimutex);
    ENTER_API("request: %p, filter: 0x%x", request, (int)filter);

    if (service == NULL) {
        rc = SXM_E_STATE;
    }
    else {
        sxm_wbmd_evt_protocol_request(request, filter);
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * Gets the WBMD super event object for a given event ID
 * 
 * This function gets the event object for a given event ID
 * 
 * \param[out] ret      event object
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_STATE  Service not running.
 * \retval SXM_E_INVAL  Parameter out of range.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/

SXESDK_API INT32 sxm_wbmd_evt_extract(UINT16 evtId, SXM_WBMD_EVT *ret) {

    SXMResultCode rc;

    LOCK(apimutex);

    ENTER_API("eventId: %u, ret: %p", (uint)evtId, ret);

    /* safety/robustness initialization */
    if (ret != NULL) {
        ret->valid = 0;
    }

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
    /* super category ID range check */
    else if (evtId > WBMD_EVT_ID_MAX_SIZE) {
        /* event is out of range */
        rc = SXM_E_INVAL;
    }
    else {
        UINT16 i;

        /* protect shared memory */
        LOCK(service->service_mutex);

        rc = SXM_E_NOENT;
        for (i = 0; i < service->wbmdEvtTab.evtNum; ++i) {
            if (ISBITSET(service->wbmdEvtTab.evt[i].valid, SXM_WBMD_EVT_MREF_VALID) &&
                (service->wbmdEvtTab.evt[i].evtId == evtId))
            {
                *ret = service->wbmdEvtTab.evt[i];
                rc = SXM_E_OK;
                break;
            }
        }

        /* protect shared memory */
        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * Gets all the events 
 * 
 * This function passes all the events
 * 
 * \param[out] ret      all events object
 *
 * \retval SXM_E_OK     Operation completed successfully.
 * \retval SXM_E_FAULT  NULL parameter passed to the function.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_evt_all_extract(SXM_WBMD_ALL_EVT *ret){
      
    SXMResultCode rc;

    LOCK(apimutex);

    ENTER_API("ret: %p",ret);

    /* safety/robustness initialization */
    if (ret != NULL) {
        ret->evtNum = 0;
    }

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

        /* protect shared memory */
        LOCK(service->service_mutex);

        if (service->wbmdEvtTab.evtNum > 0) {
            /* get all the events */
            ret->evtNum = service->wbmdEvtTab.evtNum;
            memcpy(&ret->evt[0], &service->wbmdEvtTab.evt[0], sizeof(ret->evt[0]) * service->wbmdEvtTab.evtNum);
            rc = SXM_E_OK;
        }
        else {
            /* no event table */
            rc = SXM_E_NOENT;
        }

        /* protect shared memory */
        UNLOCK(service->service_mutex);
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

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
INT32 sxm_wbmd_evt_set_debug(INT32 debugLevel) {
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
INT32 sxm_wbmd_evt_get_debug(INT32 *pDebugLevel)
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
        DEBUG_API("debugLevel: %d", *pDebugLevel);
        rc = SXM_E_OK;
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
static INT32 wbmd_evt_save_data(SXMIOStat *pStat, void *pArg)
{
    INT32 rc = SXM_E_STATE;
    WbmdEvtServiceType *pService = (WbmdEvtServiceType *)pArg;

    ENTER_DBF("pStat: %p, pArg: %p", pStat, pArg);

    /* service state check */
    if (pService != NULL) {
        LOCK(pService->service_mutex);
        rc = sxm_wbmd_evt_cfile_commit(pService, pStat);
        UNLOCK(pService->service_mutex);
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));
    return rc;
}
#endif
