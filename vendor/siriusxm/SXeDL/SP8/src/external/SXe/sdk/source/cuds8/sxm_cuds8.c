/************************************************************************
*                                                                      *
*            SXM_CUDS8.C                                               *
*            ===========                                               *
*                                                                      *
*           Copyright 2013 Sirius XM Radio, Inc.                       *
*                  All Rights Reserved.                                *
*    Licensed Materials - Property of Sirius XM Radio, Inc.            *
*                                                                      *
*    Implementation of the SXM SDK for Code Update Service (CUDS)      *
*                                                                      *
************************************************************************//**
* \file sxm_cuds8.c
* \author SXM
* \date 01/26/2017
*
* Implementation of CUDS module
*
************************************************************************/

#define DEBUG_TAG "cuds"

#include "sxm_cuds8_internal.h"
#include "sxm_audio8.h"
#include "sxm_fcads8.h"

/** A pointer to the service structure for CUDS.*/
static CudsService *service = NULL;

/** Status indicates if the service is running, and if
*  the service is Subscribed.
*/
static SXMStatus status = { SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN };

/** A mutex used to ensure serial execution of the Service commands. */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/******************************/
/*  CALLBACK FUNCTION         */
/******************************/
/* a function pointer passed into the CUDS thread by an audio level
thread. The CUDS thread uses the function pointer to report back
status or error conditions to the audio thread */
static void(*audio_callback)(INT32, INT32) = NULL;

/*****************************************************************************//**
 * This function calls the defined callback function for the function
 * sxm_cuds_start (below).
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional parameter, not used here
 *
 ********************************************************************************/
static void sxm_cuds8_report_up(INT32 type, INT32 param, ptr dsuser)
{
    CALLB_API("(type: %d, param: %d, dsuser: %p)", type, param, dsuser);

    service->callback(type, param);

    return;
}

/*********************************************************************//**
 *
 * This function allows the audio thread to register a callback with the
 * CUDS service
 *
 *
 * \param[in] callback   audio callback function to register
 *
 * \retval  SXM_E_OK     audio callback is register
 *
 ************************************************************************/
INT32 sxm_cuds8_register_audio_callback(void(*callback)(INT32, INT32)) {

    audio_callback = callback;
    return SXM_E_OK;
}

/*********************************************************************//**
 *
 * This function invokes the audio callback to notify audio thread of
 * CUDS events.
 *
 *
 * \param[in] cuds_event_param       audio callback function to register
 *
 * \retval  SXM_E_OK     invoking of the callback was successful
 * \retval  SXM_E_FAULT  audio callback pointer is NULL
 *
 ************************************************************************/
INT32 sxm_cuds_invoke_audio_callback(INT32 type, INT32 param) {

    INT32 rc;

    if (audio_callback != NULL) {
        (*audio_callback)(type, param);
        rc = SXM_E_OK;
    }
    else {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/***********************************************************************************
* This function is used to forward messages to the CUDS update thread
* for processing.
*
* \param[in]    pData      Pointer to message data.
* \param[in]    msgSize    Size of message in bytes.
* \param[in]    msgType    Type of message.
*
* \retval       TRUE       Message was sent to the service->
* \retval       FALSE      Message failed to be sent to the service->
*
***********************************************************************************/
BOOL sxm_cuds_send_message(ptr pData, UINT32 msgSize, UINT32 msgType)
{
    BOOL rc = FALSE;

    /* if service is not running ignore it */
    if (service != NULL) {
        if (sxm_queue_put(&service->cuds_msgQueue, pData, msgType, msgSize, MSG_PRIO_NORMAL) == SXM_E_OK) {
            rc = TRUE;
        }
    }
    return rc;
}
/***************************************************************************//**
 *
 * Start the Reset Timer if needed.
 *
 * This function is called when the reset timer needs to be started. It is
 * needed after a successful update or when the first part of a coupled
 * update is successful but the second part fails. If the audio service is
 * not running then this is update does not need the timer.
 *
 * \param[in]            tEvent The reset timer related event to execute.
 *
 ******************************************************************************/
void sxm_cuds8_start_reset_timer(SXM_CUDS_EVENT tEvent)
{
    INT32 rc;
    SXMStatus audioStatus;

    rc = sxm_audio_status(&audioStatus);
    if ((rc == SXM_E_OK) && (audioStatus.service == SXM_SERVICE_OK))
    {
        sxm_cuds_invoke_audio_callback(tEvent, 0);
    }
}

/*********************************************************************//**
 *
 * This function handles the CUDS timer expiration.
 *
 *
 * \param[in]            pArg (not used)
 *
 * \retval  SXM_E_OK     Request to send event data is successful.
 * \retval  SXM_E_STATE  Service data not available
 *
 ************************************************************************/
void sxm_cuds8_protocol_cuds_timeout(ptr pArg) {
    INT32 rc;
    UNUSED_VAR(pArg);

    /* delete the timer, no longer needed */
    sxm_timers_delete_timer(service->protocol_timer_handle[CUDS_TARGET_LIST]);
    service->protocol_timer_handle[CUDS_TARGET_LIST] = 0;
    /* remove any CUDS files and stop any partial collections */
    rc = sxm_cuds8_lli_send(service, NULL, 0, CUDS_REMOVE_UPDATE);
    if (rc != SXM_E_OK)
    {
        ERROR_LLI("Asynchrounous notify with service not started (%s)",
                  sxm_sdk_format_result(rc));
        rc = SXM_E_STATE;
    }
    CALLB_API("%s", sxm_sdk_format_result(rc));
    return;
}

/*********************************************************************//**
 *
 * This function handles the FCADS timer expiration.
 *
 *
 * \param[in]            pArg (not used)
 *
 * \retval  SXM_E_OK     Request to send event data is successful.
 * \retval  SXM_E_STATE  Service data not available
 *
 ************************************************************************/
void sxm_cuds8_protocol_fcads_timeout(ptr pArg) {
    INT32 rc;
    UNUSED_VAR(pArg);

    /* delete the timer, no longer needed */
    sxm_timers_delete_timer(service->protocol_timer_handle[FCADS_TARGET_LIST]);
    service->protocol_timer_handle[FCADS_TARGET_LIST] = 0;
    /* remove any FCADS files and stop any partial collections */
    rc = sxm_cuds8_lli_send(service, NULL, 0, FCADS_REMOVE_UPDATE);
    if (rc != SXM_E_OK)
    {
        ERROR_LLI("Asynchrounous notify with service not started (%s)",
                  sxm_sdk_format_result(rc));
        rc = SXM_E_STATE;
    }
    CALLB_API("%s", sxm_sdk_format_result(rc));
    return;
}

/*****************************************************************************//**
 * This function starts the SXM Code Update (CUDS) service.
 *
 * First it checks to see if the service has already started. If not, it then
 * initializes information about the CUDS service, then starts the SXM CUDS
 * protocol decoder and low level functions. When successful, CUDS data collection
 * will start.
 *
 * \param[in] callback    A callback function defined by the application to be
 *                        called when the service needs to report some information
 *                        after a successful start.
 * \param[in] debugLevel  Set the service debug level. This should be set to 0
 *                        for release code.
 *
 * \retval SXM_E_OK       Start completed successfully.
 * \retval SXM_E_STATE    Service is already running, or SDK/SXI not started.
 * \retval SXM_E_FAULT    NULL callback argument
 * \retval SXM_E_NOMEM    Memory could not be allocated for the service.
 * \retval SXM_E_PIPE     Failed due to Low Level Interface Pipe error.
 * \retval SXM_E_THREAD   Failed due to error starting the update thread.
 *
 ********************************************************************************/
INT32 sxm_cuds8_start(void(*callback)(INT32, INT32), INT32 debugLevel)
{
    INT32 rc = SXM_E_OK;
    SXMStatus sxe_status;
    SXMRadio radioInfo;
    BOOL service_mutex_initialized = FALSE;

    LOCK(apimutex);
    ENTER_START_API(debugLevel,
        "callback: %p, debugLevel: %d",
        callback, debugLevel);

    do
    {
        CudsCarouselID carid;
        CudsCarouselID carCount;

        /* must have a non-NULL callback argument */
        if (callback == NULL)
        {
            ERROR_API("NULL callback");
            rc = SXM_E_FAULT;
            break;
        }

        /* the SDK must be OK, otherwise return 'state' error */
        sxm_sdk_status(&sxe_status);
        if (sxe_status.service != SXM_SERVICE_OK)
        {
            ERROR_API("SDK not started");
            rc = SXM_E_STATE;
            break;
        }

        /* the SXI must be OK, otherwise return 'state' error */
        sxm_sxi_status(&sxe_status);
        if (sxe_status.service != SXM_SERVICE_OK)
        {
            ERROR_API("SXi not started");
            rc = SXM_E_STATE;
            break;
        }

        /* before starting, verify service not already running */
        if ((status.service != SXM_SERVICE_STOPPED))
        {
            ERROR_API("Already started");
            rc = SXM_E_STATE;
            break;
        }

        /* extract the radio info */
        rc = sxm_sxi_extract_radio(&radioInfo);
        if (rc != SXM_E_OK)
        {
            ERROR_API("Failed to get radio info (%s)",
                      sxm_sdk_format_result(rc));
            break;
        }

        /* create the CUDS service object */
        service = (CudsService *)sxe_calloc(1, sizeof(CudsService));
        if (service == NULL)
        {
            ERROR_PAL("Failed to allocate service structure");
            rc = SXM_E_NOMEM;
            break;
        }

        /* initialize the service mutex */
        rc = sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR);
        if (rc != SXM_EPAL_OK)
        {
            ERROR_PAL("Failed to initialize service mutex (%d)", rc);
            rc = SXM_E_RESOURCE;
            break;
        }

        /* service mutex is initialized */
        service_mutex_initialized = TRUE;

        /* initialize the CUDS service object members */
        service->ds.debug_level = (uint)debugLevel;

        /* init service members */
        service->ds.status = &status;
        service->ds.substate_mutex = &apimutex;
        service->callback = callback;

        service->ds.maxau = CUDS_AU_MAX_SIZE;
        service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        service->ds.report = sxm_cuds8_report_up;
        service->ds.complete_ex = sxm_cuds8_complete_au;

        service->ds.carsize = CUDS_CARID_BITLEN;
        service->ds.collected = sxm_cuds8_update_start;

        service->ds.dsis[0].dsi = CUDS_DSI;
        BITSALL(service->ds.dsis[0].filter);
        strcpy(service->ds.service, CUDS_SERVICE_NAME);

        service->ds.queue_callback = &sxm_cuds8_msg_handler;

        /* initialize the default AU Action List signatures and targeted flag */
        for (carCount = 0, carid = CUDS_CAROUSEL_FIRST; carCount < CUDS_CAROUSELS; carCount++, carid++)
        {
            service->signature[carCount] = CUDS_DEFAULT_AU_SIGNATURE;
        }

        /* fill in the selector parameters */
        service->selectors.vars[CUDS_FIELD_MTYPE] = radioInfo.moduleId;

        service->selectors.vars[CUDS_FIELD_COP] =
            (UINT32)((radioInfo.COPFWVersionA << 16) |
                     (radioInfo.COPFWVersionB << 8) |
                     (radioInfo.COPFWVersionC << 0));

        service->selectors.vars[CUDS_FIELD_CAP] = radioInfo.CAPFWVersion;

        service->selectors.vars[CUDS_FIELD_PAS] =
            (UINT32)((radioInfo.productionData[10] << 8) |
                     (radioInfo.productionData[11] << 0));

        service->selectors.vars[CUDS_FIELD_CMDOM] =
            (UINT32)((radioInfo.productionData[13] << 16) |
                     (radioInfo.productionData[14] << 8) |
                     (radioInfo.productionData[15] << 0));

        /* init rest of service infrastructure */
        rc = sxm_cuds8_update_init(service);
        if (rc != SXM_E_OK)
        {
            ERROR_API("Update init failed (%s)",
                      sxm_sdk_format_result(rc));
            break;
        }

        /* start the protocol layer */
        rc = sxm_cuds8_protocol_start(service);
        if (rc != SXM_E_OK)
        {
            ERROR_API("Protocol start failed (%s)",
                      sxm_sdk_format_result(rc));
            sxm_cuds8_update_uninit();
            service_mutex_initialized = FALSE;
            break;
        }

        /* start the LLI layer */
        rc = sxm_cuds8_lli_start(service);
        if (rc != SXM_E_OK)
        {
            ERROR_LLI("LLI start failed (%s)",
                      sxm_sdk_format_result(rc));
            sxm_cuds8_protocol_stop();
            sxm_cuds8_update_uninit();
            /* uninit function destroys mutexes */
            service_mutex_initialized = FALSE;
            break;
        }
    } while (FALSE);

    /* handle startup error */
    if (rc != SXM_E_OK)
    {
        /* service structure */
        if (service != NULL)
        {
            if (service_mutex_initialized == TRUE)
                sxm_mutex_destroy(&service->service_mutex);
            sxe_free(service);
            service = NULL;
        }

        /* service status */
        status.service = SXM_SERVICE_STOPPED;
        status.substate = SXM_SUBS_UNKNOWN;
    }

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);

    return rc;
}

/*****************************************************************************//**
 * This function passes the current state and subscription status of the service
 * to the OEM developer.
 *
 * First validate the provided pointer. If it is good then populate it with the
 * current status information. Possible values are shown in sxm_common.h.
 *
 * \param[out] ret       SXMStatus pointer provided by the developer. This structure
 *                       is filled with the service system level and substate level states.
 *
 * \retval SXM_E_OK      Operation completed successfully.
 * \retval SXM_E_FAULT   Null argument.
 *
 ********************************************************************************/
INT32 sxm_cuds8_status(SXMStatus *ret)
{
    INT32 rc;

    if (ret != NULL)
    {
        /* return the current status */
        LOCK(apimutex);
        *ret = status;
        UNLOCK(apimutex);
        rc = SXM_E_OK;
    }
    else
    {
        rc = SXM_E_FAULT;
    }

    return rc;
}

/***********************************************************************//**
 *
 * \brief Stops CUDS service
 *
 * \retval SXM_E_OK      service stopped successfully
 * \retval SXM_E_STATE   service is already stopped
 * \retval SXM_E_BUSY    service cannot be stopped from its own thread
 *
 ************************************************************************/
INT32 sxm_cuds8_stop(void)
{
    INT32 rc;

    /* serialize the service APIs */
    LOCK(apimutex);
    ENTER_API("");

    do {
        if ((status.service != SXM_SERVICE_OK))
        {
            /*  already stopped */
            ERROR_API("CUDS service not started");
            rc = SXM_E_STATE;
            break;
        }
        /* Prevent the thread from stopping and killing itself */
        if (SXM_EPAL_OK == sxm_thread_isme(service->cuds_threadId)) {
            ERROR_API("API call from the service thread");
            rc = SXM_E_BUSY;
            break;
        }

        /* if we are in the middle of a FWU or FCADS then we must stop it */
        sxm_fwu_stop();
        sxm_cuds_fcads_stop();

        /* stop the service protocol and low level interface and free memory */
        status.service = SXM_SERVICE_STOPPING;

        /* delete the protocol timers */
        sxm_timers_delete_timer(service->protocol_timer_handle[CUDS_TARGET_LIST]);
        sxm_timers_delete_timer(service->protocol_timer_handle[FCADS_TARGET_LIST]);

        UNLOCK(apimutex);
        rc = sxm_cuds8_lli_stop();
        LOCK(apimutex);
        if (rc != SXM_E_OK) {
            ERROR_LLI("LLI stop failed (%s)", sxm_sdk_format_result(rc));
            status.service = SXM_SERVICE_OK;
            break;
        }
        rc = sxm_cuds8_update_uninit();
        if (rc != SXM_E_OK) {
            ERROR_API("Update stop failed (%s)", sxm_sdk_format_result(rc));
            status.service = SXM_SERVICE_OK;
            break;
        }
        sxm_cuds8_protocol_stop();
        /* service is stopped */
        status.service = SXM_SERVICE_STOPPED;
        status.substate = SXM_SUBS_UNKNOWN;
    } while (FALSE);
    LEAVE_API("%s", sxm_sdk_format_result(rc));
    sxe_free(service);
    service = NULL;
    UNLOCK(apimutex);

    return rc;
}

/***********************************************************************//**
 *
 * \brief Sets debugging level
 *
 * \param[in] debugLevel  debug level to set
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service is not running
 *
 ************************************************************************/
INT32 sxm_cuds8_set_debug(INT32 debugLevel)
{
    INT32 rc;

    /* serialize the service APIs */
    LOCK(apimutex);

    /* the service must be running */
    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else
    {
        /* set the debug level */
        service->ds.debug_level = (uint)debugLevel;
        DEBUG_API("debugLevel=%d", debugLevel);
        rc = SXM_E_OK;
    }

    UNLOCK(apimutex);
    return rc;
}

/***********************************************************************//**
 *
 * \brief Gets debugging level
 *
 * \param[out] pDebugLevel  current debug level
 *
 * \retval SXM_E_OK     success
 * \retval SXM_E_STATE  service is not running
 * \retval SXM_E_FAULT  pointer to debug level is NULL
 *
 ************************************************************************/
INT32 sxm_cuds8_get_debug(INT32 *pDebugLevel)
{
    INT32 rc;

    /* serialize the service APIs */
    LOCK(apimutex);
    ENTER_API("(pDebugLevel: %p)", pDebugLevel);

    /* service must be running */
    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    /* check for NULL pointer */
    else if (NULL == pDebugLevel)
    {
        rc = SXM_E_FAULT;
    }
    /* fetch the current debug level */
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
