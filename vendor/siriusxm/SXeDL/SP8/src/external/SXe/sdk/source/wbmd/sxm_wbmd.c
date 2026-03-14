/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_wbmd.c
 * \author Victor Abreu, David Franklin, Eugene Lopatukhin
 * \date 10/24/2015
 *
 * Implementation of the SiriusXM SDK for Wide Band Metadata (SXM WideBandMetadata). This includes all
 * API's needed to implement WideBandMetadata using SXe.
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_WBMD

#define DEBUG_TAG "wbmd"
#include "sxm_wbmd_internal.h"
#include "sxm_wbmd_cat_internal.h"
#include "sxm_wbmd_ch_internal.h"
#include "sxm_wbmd_pg_internal.h"
#include "sxm_wbmd_seg_internal.h"
#include "sxm_wbmd_cut_internal.h"
#include "sxm_wbmd_ver_internal.h"
#include "sxm_wbmd_evt_internal.h"
#include "sxm_wbmd_act_internal.h"
#include "sxm_wbmd_flashpad_internal.h"

/*
 * Status indicates if the WBMD service is running, and if the service is Subscribed.
 */
static SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN};
/*
 * A pointer to the service structure for Wide Band Metadata.
 */
static wbmdService *service = NULL;

/*
 * A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;


/** Sub-services registration structure */
typedef struct {
    /** Defines start function */
    INT32(*fStart)(SXMWBMDServiceCallback, int);
    /** Defines stop function */
    void(*fStop)(void);
    /** Defines request function */
    INT32(*fRequest)(SXMWBMDRequestCallback, UINT8);
    /** Defines set-debug function */
    INT32(*fSetDebug)(INT32);
    /** Defines notify-current function */
    void(*fNotifyCurrent)(void);
} SXMWbmdSubService;
 
/** Subservices registration table. The order of this service defines the order
 * of the function calls, for instance, the service will be started in the
 * declared order and stopped in the reversed one */
static const SXMWbmdSubService gSubServices[] = {
    /* VER */
    {&sxm_wbmd_ver_start,     &sxm_wbmd_ver_stop,          &sxm_wbmd_ver_request,
     &sxm_wbmd_ver_set_debug, &sxm_wbmd_ver_notify_current},
    /* CAT */
    {&sxm_wbmd_cat_start,     &sxm_wbmd_cat_stop,          &sxm_wbmd_cat_request,
     &sxm_wbmd_cat_set_debug, &sxm_wbmd_cat_notify_current},
    /* CH */
    {&sxm_wbmd_ch_start,      &sxm_wbmd_ch_stop,           &sxm_wbmd_ch_request,
     &sxm_wbmd_ch_set_debug,  &sxm_wbmd_ch_notify_current},
    /* CUT */
    {&sxm_wbmd_cut_start,     &sxm_wbmd_cut_stop,          &sxm_wbmd_cut_request,
     &sxm_wbmd_cut_set_debug, NULL},
    /* PG */
    {&sxm_wbmd_pg_start,      &sxm_wbmd_pg_stop,           &sxm_wbmd_pg_request,
     &sxm_wbmd_pg_set_debug,  NULL},
    /* SEG */
    {&sxm_wbmd_seg_start,     &sxm_wbmd_seg_stop,          &sxm_wbmd_seg_request,
     &sxm_wbmd_seg_set_debug, NULL},
    /* EVT */
    {&sxm_wbmd_evt_start,     &sxm_wbmd_evt_stop,          &sxm_wbmd_evt_request,
     &sxm_wbmd_evt_set_debug, NULL},
    /* ACTION */
    {&sxm_wbmd_act_start,     &sxm_wbmd_act_stop,          &sxm_wbmd_act_request,
     &sxm_wbmd_act_set_debug, NULL},
     /* FLASHPAD */
    {&sxm_wbmd_flashpad_start,&sxm_wbmd_flashpad_stop,     &sxm_wbmd_flashpad_request,
     &sxm_wbmd_flashpad_set_debug, NULL}
};         

/*******************************************************************************//**
 * This function calls the defined callback function for the function sxm_wbmd_start.
 * The module-level callback is described in the "Error Detection and Reporting" section 
 * of the SX-9845-0340 Introduction Design Guide. 
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional, not used here.
 *
 ********************************************************************************/
static void sxm_wbmd_report_up(int type, int param, ptr dsuser) {

    UNUSED_VAR(dsuser);

    CALLB_API("type: %d, param: %d, dsuser: %p", type, param, dsuser);

    service->callback(type, param);

    return;
}

/*******************************************************************************//**
 * Starts the SXM WBMD service
 *
 * First it checks to see if the service has already started. If not then it
 * initializes information about the WBMD service, then starts the SXM WBMD protocol
 * decoder and low level functions. When successful wide band metadata collection will start.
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
 * \retval SXM_E_THREAD     Failed due to error starting the wbmd thread.
 * \retval SXM_E_RESOURCE   Resource unavailable. For example, A queue creation or 
 *                          mutex initialization failure. Possible causes: service structure 
 *                          not initialized correctly, queue size is 0, 
 *                          not able to initialize the mutex/semaphore
 * \retval SXM_E_UNSUPPORTED the WBMD Mode is not supported
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_start(SXMWBMDServiceCallback callback , int debugLevel) {

    INT32 rc = SXM_E_OK;
    wbmdService *wbms = NULL;
    UINT8 curDsi = 0;
#if SXM_USE_WBMD_EXT_IP
	SXMSdkConfig config;
#endif

    LOCK(apimutex);
    ENTER_START_API(debugLevel, "callback: %p, debugLevel: %d", callback, debugLevel);

    if (callback != NULL) {
        SXMStatus sxe_status;

        /* the SDK must be OK, otherwise return "state" error */
        (void) sxm_sdk_status(&sxe_status);
        if (sxe_status.service != SXM_SERVICE_OK) {
            ERROR_API("SDK is not started");
            rc = SXM_E_STATE;
        }
        else {
            (void) sxm_sxi_status(&sxe_status);
            if (sxe_status.service != SXM_SERVICE_OK) {
                ERROR_API("SXi is not started");
                rc = SXM_E_STATE;
            }
 
#if !SXM_USE_GEN8
            else {
                /* Extract the radio info with along with capabilities mask
                                * and check that the modules reports mref supported and only
                                * in positive case continue WBMD start
                                 */
                SXMRadio radio;
                rc = sxm_sxi_extract_radio(&radio);
                if (rc == SXM_E_OK) {
                    if ((radio.cap & SXM_MODULE_CAP_MREF_MODE) != SXM_MODULE_CAP_MREF_MODE) {
                        ERROR_API("MRefs are not supported");
                        rc = SXM_E_UNSUPPORTED;
                    }
                }
                else {
                    ERROR_API("Failed to extract radio info, rc=%s", sxm_sdk_format_result(rc));
                }
            }
#endif
        }
    }
    else {
        ERROR_API("NULL callback");
        rc = SXM_E_FAULT;
    }

    if (rc != SXM_E_OK) {
        /* Nothing */
    }
    /* before starting, verify service not already running and there is sufficient memory */
    else if (status.service != SXM_SERVICE_STOPPED) {
        ERROR_API("Service already started");
        rc = SXM_E_STATE;
    }
    else if ((wbms = (wbmdService *)sxe_calloc(1, sizeof(wbmdService))) == NULL) {
        ERROR_API("wbmdService allocation failed");
        rc = SXM_E_NOMEM;
    }
    else {

        /* initialize the debug level */
        wbms->ds.debug_level = (uint)debugLevel;
        wbmd_util_set_debug((uint)debugLevel);

        /* initialize service and create the wbmd service object */
        wbms->ds.status = &status;
        wbms->ds.substate_mutex = &apimutex;
        wbms->callback = callback;
        wbms->ds.maxau = WBMD_AU_SIZE_MAX;
        wbms->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        wbms->ds.report = &sxm_wbmd_report_up;
        wbms->ds.complete_ex = &sxm_wbmd_complete_au;
        
        wbms->ds.dsis[curDsi].dsi = SXM_WBMD_DSI2;
        BITSALL(wbms->ds.dsis[curDsi++].filter);

#if SXM_USE_WIDEBAND
        wbms->ds.dsis[curDsi].dsi = SXM_WBMD_DSI11;
        BITSALL(wbms->ds.dsis[curDsi++].filter);
#endif

#if SXM_USE_WBMD_EXT_IP
    
        /* Do we need to enable the reception of the WBMD Extended table */
        if (sxm_sdk_get_config(&config) == SXM_E_OK) {
            if (config.SatIpWbmdTableControl == SXM_SDK_DECODE_SAT_AND_IP_TABLES) {
                wbms->ds.dsis[curDsi].dsi = SXM_WBMD_DSI540;
                BITSALL(wbms->ds.dsis[curDsi++].filter);
            }
        } else {
            ERROR_API("Failed to extract sdk config info, rc=%s", sxm_sdk_format_result(rc));
        }
#endif

        strncpy(&wbms->ds.service[0], SXM_WBMD_SERVICE_NAME, sizeof(wbms->ds.service) - 1);

        rc = sxm_mutex_init(&wbms->service_mutex, SXM_MUTEX_TYPE_REGULAR);
        /* In case of success the sxm_mutex_init returns 0 */
        if (rc == 0) {
            /* start the wbmd service protocol, if this is successful then start the
             * low level interface as well, if either procedure fails then the appropriate
             * error code will be returned
             */
            rc = sxm_wbmd_protocol_start(wbms);
            if (rc == SXM_E_OK) {
                int idx;

                /* main wbmd service started ok now start all the subservices */
                for (idx = 0; idx < (int)ARRAY_SIZE(gSubServices); ++idx) {
                    rc = gSubServices[idx].fStart(callback, debugLevel);
                    if (rc != SXM_E_OK) {
                        ERROR_API("Failed gSubServices[%d].fStart() (rc = %d)", idx, rc);
                        break;
                    }
                }
                if (rc == SXM_E_OK) {
                    /* the last step is the LLI start. This should be done
                     * at this point to make sure that remaining parts of
                     * the all associated subservices are ready to accept
                     * messages and requests
                     */
                    rc = sxm_lli_start(&wbms->ds, &wbms->lli, NULL, NULL);
                    if (rc != SXM_E_OK) {
                        ERROR_API("LLI start failed (rc=%d)", rc);
                    }
                }
                if (rc != SXM_E_OK) {
                    /* Stop all data service in opposite order as many of them
                     * are started at this moment
                     */
                    while (idx-- > 0) {
                        (void)gSubServices[idx].fStop();
                    }
                    /* stop the protocol since it's up and running */
                    sxm_wbmd_protocol_stop();
                }
            }
            else {
                ERROR_API("sxm_wbmd_protocol_start failed (rc=%d)", rc);
            }
            if (rc != SXM_E_OK) {
                sxm_mutex_destroy(&(wbms->service_mutex));
            }
        }
        else {
            ERROR_API("Failed to init the mutex (errno=%d)", errno);
            rc = SXM_E_THREAD;
        }

        if (rc != SXM_E_OK)  {
            /* free service memory */
            sxe_free(wbms);
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;
        }
        else {
            /* Populate the pointer */
            service = wbms;
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/***************************************************************************//**
 *
 * This function removes the engine-cycle file.
 *
 * \retval SXM_E_OK     Request accepted.
 * \retval SXM_E_STATE  Service is active.
 *
 * \note  If the service is inactive, the cycle file is removed if it exists.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_cfile_clean(void) {

    INT32 rc = SXM_E_OK;

    // trace
    ENTER_API("");

    // serialize this API
    LOCK(apimutex);

    // service must be inactive, otherwise return "state" error
    if (status.service != SXM_SERVICE_STOPPED) {
        rc = SXM_E_STATE;
    }
    else {
        int rcLocal;
        // remove the cycle file
        rcLocal = sxm_file_remove('T', SXM_WBMD_SERVICE_NAME, WBMD_CAT_CYCLE_FILE_NAME) +
            sxm_file_remove('T', SXM_WBMD_SERVICE_NAME, WBMD_CH_CYCLE_FILE_NAME) +
            sxm_file_remove('T', SXM_WBMD_SERVICE_NAME, WBMD_CUT_CYCLE_FILE_NAME) +
            sxm_file_remove('T', SXM_WBMD_SERVICE_NAME, WBMD_EVT_CYCLE_FILE_NAME) +
            sxm_file_remove('T', SXM_WBMD_SERVICE_NAME, WBMD_PG_CYCLE_FILE_NAME) +
            sxm_file_remove('T', SXM_WBMD_SERVICE_NAME, WBMD_SEG_CYCLE_FILE_NAME) +
            sxm_file_remove('T', SXM_WBMD_SERVICE_NAME, WBMD_VER_CYCLE_FILE_NAME) +
            sxm_file_remove('T', SXM_WBMD_SERVICE_NAME, WBMD_FLASHPAD_CYCLE_FILE_NAME) +
            sxm_file_remove('T', SXM_WBMD_SERVICE_NAME, WBMD_ACT_CYCLE_FILE_NAME);

        if (rcLocal == -9) {
            rc = SXM_E_NOENT;
        }
    }
    UNLOCK(apimutex);

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*****************************************************************************//**
 * Gets the service status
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
SXESDK_API INT32 sxm_wbmd_status(SXMStatus *ret) {
    SXMResultCode rc;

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

/*****************************************************************************//**
 * Stops the WBMD service
 * 
 * This function stops the SXM WBMD service and cleans up memory.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
 * \retval SXM_E_STATE  Service already stopped.
 * \retval SXM_E_FAULT  NULL pointer for service encountered.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_stop(void) {

    INT32 rc;
    uint debugLevel = DEBUG_VAR;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);
    ENTER_API("");

    /* if service already stopped then there is nothing to do */
    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else {
        /* stop the service protocol and low level interface and free memory */
        status.service = SXM_SERVICE_STOPPING;
        UNLOCK(apimutex);
        rc = sxm_lli_stop(service->lli);
        LOCK(apimutex);
        if (rc == SXM_E_OK) {
            int idx = (int)ARRAY_SIZE(gSubServices);
            /* Stop sub-services */
            while (idx-- > 0) {
                (void)gSubServices[idx].fStop();
            }
            sxm_wbmd_protocol_stop();
            sxm_mutex_destroy(&(service->service_mutex));
            sxe_free(service);
            service = NULL;

            /* service is stopped */
            status.service = SXM_SERVICE_STOPPED;
            status.substate = SXM_SUBS_UNKNOWN;
        }
        else {
            status.service = SXM_SERVICE_OK;
        }
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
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
 * \retval SXM_E_INVAL  Invalid filter.
 * \retval SXM_E_FAULT  Invalid filter.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_wbmd_request(SXMWBMDRequestCallback request, UINT8 filter) {

    INT32 rc;

    LOCK(apimutex);
    ENTER_API("request: %p, filter: %d", request, (int)filter);

    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else if (request == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        int idx;
        rc = SXM_E_OK;

        /* set up subservices' requests */
        for (idx = 0; idx < (int)ARRAY_SIZE(gSubServices); ++idx) {
            rc = gSubServices[idx].fRequest(request, filter);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to set request to %d (rc=%d)", idx, rc);
                break;
            }
        }

        /* Do the notification only in case if the service has never
         * had the request callback
         */
        if ((service->request == NULL) && (rc == SXM_E_OK)) {
            /* send message to stimulate notification via the registered callback
             * by each subservice if it has something to notify about
             */
            rc = sxm_wbmd_send_message(NULL, 0U, WBMD_NOTIFY_CURRENT_DATA);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to send WBMD_NOTIFY_CURRENT_DATA(%d) event (rc=%d)",
                    WBMD_NOTIFY_CURRENT_DATA, rc);
            }
        }
        if (rc != SXM_E_OK) {
            /* rollback each request which was set prior the failed one*/
            while (idx-- > 0) {
                (void)gSubServices[idx].fRequest(service->request, service->filter);
            }
        }
        else {
            service->filter = filter;
            service->request = request;
        }
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 * Stimulates each subservice to notify the listener via registered request
 * callback notification if it has something to notify about
 * \note this function shall be called from the WBDM thread's context
 ********************************************************************************/
void sxm_wbmd_notify_current(void) {
    size_t idx; 
    for (idx = 0; idx < ARRAY_SIZE(gSubServices); ++idx) {
        if (gSubServices[idx].fNotifyCurrent != NULL) {
            gSubServices[idx].fNotifyCurrent();
        }
    }
    return;
}

/*****************************************************************************//**
 *
 * \brief Set the duration time for SXe to keep the extended cache entry
 * 
 * This function sets the duration for the extended cache 
 *
 *\ param[in]  extCacheEntryDurationTime   duration time to keep the enxtended cache entry
 *
 * \retval SXM_E_OK     Data found.
 * \retval SXM_E_STATE  Service has not been initialized properly or ext tables are not enabled..
 * \retval SXM_E_INVAL  Invalid value for sid. 
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
SXESDK_API INT32 sxm_wbmd_ext_cache_time_set(UINT16 extCacheEntryDurationTime) {
    INT32 rc = SXM_E_OK;

    LOCK(apimutex);
    
    ENTER_API("extCacheEntryDurationTime %d", (int) extCacheEntryDurationTime);

     if ((service == NULL) || (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_TABLES_ONLY)) {
        rc = SXM_E_STATE;
    }

    else if ((extCacheEntryDurationTime < SXM_EXT_CACHE_MIN_DURATION_TO_KEEP) ||
             (extCacheEntryDurationTime > SXM_EXT_CACHE_MAX_DURATION_TO_KEEP)) {
        rc = SXM_E_INVAL;
    }
    
    else {
        EXT_CACHE_LOCK();
        service->extCacheEntryDurationTime = (SXMTime_t) extCacheEntryDurationTime;
        EXT_CACHE_UNLOCK();
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    
    UNLOCK(apimutex);

    return rc;
}
#endif

/*****************************************************************************//**
 * 
 * 
 * This function to obtain the WBMD extended table control. It determines whether the tables are 
 * enable or disabled 
 *
 * \param[in] none
 *
 * \retval SatIPWbmdTableControl - SXM_SDK_DECODE_SAT_TABLES_ONLY or 
  *                                                 SXM_SDK_DECODE_SAT_AND_IP_TABLES
 *
 ********************************************************************************/
#if SXM_USE_WBMD_EXT_IP
SXESDK_INTERNAL_API SXMSdkSatIpDecodeControl sxm_wbmd_get_ext_control(void) {
    SXMSdkConfig config;
    if (sxm_sdk_get_config(&config) == SXM_E_OK) {
        return config.SatIpWbmdTableControl;
    } else {
        return SXM_SDK_DECODE_SAT_TABLES_ONLY;
    }
}
#endif

/*****************************************************************************//**
 * 
 * 
 * This function to obtain the WBMD receiver class control. 
 *
 * \param[in] none
 *
 * \retval SXMSdkReceiverClassControl - SXM_SDK_RECEIVER_CLASS_A or 
  *                                     SXM_SDK_RECEIVER_CLASS_B
 *
 ********************************************************************************/
SXESDK_INTERNAL_API SXMSdkReceiverClassControl sxm_wbmd_get_receiver_class_control(void) {
SXMSdkConfig config;
    if (sxm_sdk_get_config(&config) == SXM_E_OK) {
        return config.ReceiverClassControl;
    } else {
        return SXM_SDK_RECEIVER_CLASS_A;
    }
}

/*****************************************************************************//**
 * 
 * 
 * This function to obtain returns the max sid per mode. The mode is SAT or SAT + IP.
 *
 *
 * \param[in] none
 *
 * \retval maximum sid value
 *
 ********************************************************************************/
SXESDK_INTERNAL_API UINT16 sxm_wbmd_get_max_sid(void) {
    UINT16 max_sid = SXI_SP_MAX_SID;
#if SXM_USE_WBMD_EXT_IP
    if (sxm_wbmd_get_ext_control() == SXM_SDK_DECODE_SAT_AND_IP_TABLES) {
        max_sid = SXI_SP_MAX_EXT_IP_SIDS;
    } else {
        max_sid = SXI_SP_MAX_SID;
    }
#endif     
    return max_sid;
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
SXESDK_API INT32 sxm_wbmd_set_debug(INT32 debugLevel)
{
    SXMResultCode rc;

    LOCK(apimutex);

    if (SXM_SERVICE_OK != status.service) {
        rc = SXM_E_STATE;
    }
    else {
        int idx;
        rc = SXM_E_OK;
        /* set-debug to subservices */
        for (idx = 0; idx < (int)ARRAY_SIZE(gSubServices); ++idx) {
            rc = (SXMResultCode)gSubServices[idx].fSetDebug(debugLevel);
            if (rc != SXM_E_OK) {
                ERROR_API("Failed to set-debug to %d (rc=%d)", idx, rc);
                break;
            }
        }
        if (rc != SXM_E_OK) {
            /* set debug level back to prior value */
            while (idx-- > 0) {
                (void)gSubServices[idx].fSetDebug((INT32)service->ds.debug_level);
            }
        }
        else {
            service->ds.debug_level = (uint)debugLevel;
            wbmd_util_set_debug((uint)debugLevel);
        }

        DEBUG_API("debugLevel=%d", debugLevel);
        rc = SXM_E_OK;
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
SXESDK_API INT32 sxm_wbmd_get_debug(INT32 *pDebugLevel)
{
    INT32 rc;

    LOCK(apimutex);

    ENTER_API("pDebugLevel: %p", pDebugLevel);

    if (SXM_SERVICE_OK != status.service) {
        rc = SXM_E_STATE;
    }
    else if (NULL == pDebugLevel) {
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

/********************************************************************************/

#endif
