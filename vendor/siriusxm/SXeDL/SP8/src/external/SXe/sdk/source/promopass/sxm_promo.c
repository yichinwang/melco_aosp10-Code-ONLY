/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_promo.c
 * \author David Franklin
 * \date 10/10/2016
 *
 * Implementation of the SiriusXM SDK for the Promo Pass service. This includes all
 * API's needed to implement using SXe.
 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_PROMO

#define DEBUG_TAG "promo"

#include "sxm_promo_internal.h"

 /*
  * Status indicates if the WBMD service is running, and if the service is Subscribed.
  */
static SXMStatus status = { SXM_SERVICE_STOPPED, SXM_SUBS_UNKNOWN };
/*
 * A pointer to the service structure for Wide Band Metadata.
 */
static promoService *service = NULL;

/*
 * A mutex used to ensure serial execution of the Service commands.
 */
static SXMMutex_t apimutex = SXM_PAL_MUTEX_INITIALIZER;

/* for test only! */
#if _DEBUG
extern void sxm_promo_test_create_list(void);
#endif

/*******************************************************************************//**
 * This function calls the defined callback function for the function sxm_promo_start.
 * The module-level callback is described in the "Error Detection and Reporting" section
 * of the SX-9845-0340 Introduction Design Guide.
 *
 * \param[in] type      Item passed to the callback function.
 * \param[in] param     Item passed to the callback function.
 * \param[in] dsuser    Optional, not used here.
 *
 ********************************************************************************/
static void sxm_promo_report_up(int type, int param, ptr dsuser) {
    CALLB_API("(type: %d, param: %d, dsuser: %p)", type, param, dsuser);

    UNUSED_VAR(dsuser);

    service->callback(type, param);
}

/*******************************************************************************//**
 *
 * \brief Starts the SXM Promo Pass service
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
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_promo_start(void(*callback)(int, int), int debugLevel) {
    INT32 rc = SXM_E_OK;
    SXMStatus sxe_status;
    SXMStatus wbmd_status;

    LOCK(apimutex);
    ENTER_START_API(debugLevel, "(callback: %p, debugLevel: %d)", callback, debugLevel);

    do {
        if (callback == NULL) {
            rc = SXM_E_FAULT;
            break;
        }
        /* the SDK must be OK, otherwise return "state" error */
        sxm_sdk_status(&sxe_status);
        if (sxe_status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
        sxm_sxi_status(&sxe_status);
        if (sxe_status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }

        /* design decision for now is that the channel-category logo data services
        and background category image data service is part of the WBMD feature set.
        Therefore, WBMD complier switch controls whether these data services
        are enabled or disabled. */
#if (SXM_USE_WBMD  == 0)
        rc = SXM_E_STATE;
        break;
#else
        /* the WBMD must be OK, otherwise return "state" error */
        sxm_wbmd_status(&wbmd_status);
        if (wbmd_status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            break;
        }
#endif

        /* before starting, verify service not already running and there is sufficient memory */
        if (status.service != SXM_SERVICE_STOPPED) {
            ERROR_API("service already_started");
            rc = SXM_E_STATE;
            break;
        }
        if ((service = (promoService *)sxe_calloc(1, sizeof(promoService))) == NULL) {
            ERROR_API("Out Of Memory");
            rc = SXM_E_NOMEM;
            break;
        }
        /* initialize the debug level */
        service->ds.debug_level = (uint)debugLevel;

        /* initialize service and create the wbmd service object */
        service->ds.status = &status;
        service->ds.substate_mutex = &apimutex;
        service->callback = callback;
        service->ds.queue_callback = &sxm_promo_msg_handler;
        service->ds.maxau = SXM_PROMO_IMAGE_AU;
        service->ds.minau = CRC_BYTELEN + 1; /* CRC + PVN + CARID */
        service->ds.report = sxm_promo_report_up;
        service->ds.complete = sxm_promo_complete_au;
        service->ds.dsis[0].dsi = SXM_PROMO_DSI;
        BITSALL(service->ds.dsis[0].filter);
        strncpy(service->ds.service, "promo", sizeof(service->ds.service) - 1);

        rc = sxm_mutex_init(&service->service_mutex, SXM_MUTEX_TYPE_REGULAR);
        if (rc != SXM_EPAL_OK) {
            ERROR_API("Failed to init the mutex (errno=%d)", errno);
            sxe_free(service);
            service = NULL;
            rc = SXM_E_THREAD;
            break;
        }

        /* start the  service protocol, if this is successful then start the
           low level interface as well, if either procedure fails then the appropriate
           error code will be returned */
        rc = sxm_promo_protocol_start(service);
        if (rc != SXM_E_OK) {
            sxm_promo_protocol_stop(service);
            sxm_mutex_destroy(&service->service_mutex);
            ERROR_API("Protocol start failed (rc=%d)", rc);
            sxe_free(service);
            service = NULL;
            break;
        }

        rc = sxm_promo_lli_start(service);
        if (rc != SXM_E_OK) {
            ERROR_API("LLI start failed (rc=%d)", rc);
            sxm_promo_protocol_stop(service);
            sxm_mutex_destroy(&service->service_mutex);
            sxe_free(service);
            service = NULL;
            break;
        }
    } while (0);

    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*****************************************************************************//**
 *
 * \brief Gets the Promo Pass service status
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
SXESDK_API INT32 sxm_promo_status(SXMStatus *ret) {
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

/*****************************************************************************//**
 *
 * \brief returns the Promo Pass service status
 *

 * \retval SXM_SERVICE_OK       service is running
 * \retval SXM_SERVICE_STOPPED  service is stopped
 * \retval SXM_SERVICE_STOPPING service is stopping
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_promo_service_status(void) {

    return status.service;
}

/*****************************************************************************//**
 *
 * \brief Stops the Promo Pass service
 *
 * This function stops the service and cleans up memory.
 *
 * \retval SXM_E_OK     Service stopped successfully.
 * \retval SXM_E_BUSY   Attempt to stop the service from its own callback thread.
 * \retval SXM_E_STATE  Service already stopped.
 * \retval SXM_E_FAULT  NULL pointer for service encountered.
 *
 ********************************************************************************/
SXESDK_API INT32 sxm_promo_stop(void) {
    INT32 rc;
    uint debugLevel = DEBUG_VAR;
    BOOL unlockNeededFlag = TRUE;

    UNUSED_VAR(debugLevel);

    LOCK(apimutex);
    ENTER_API("");

    do {
        /* if service already stopped then there is nothing to do */
        if (status.service != SXM_SERVICE_OK) {
            rc = SXM_E_STATE;
            ERROR_API("service not running (rc=%d)", rc);
            break;
        }
        /* stop the service protocol and low level interface and free memory */
        status.service = SXM_SERVICE_STOPPING;

        UNLOCK(apimutex);
        rc = sxm_promo_lli_stop();
        if (rc != SXM_E_OK) {
            ERROR_API("protocol stop failed (rc=%d)", rc);
            status.service = SXM_SERVICE_OK;
            unlockNeededFlag = FALSE;
            break;
        }
        rc = sxm_promo_protocol_stop(service);
        if (rc != SXM_E_OK) {
            ERROR_API("protocol stop failed (rc=%d)", rc);
            unlockNeededFlag = FALSE;
            break;
        }
        LOCK(apimutex);
        sxm_mutex_destroy(&(service->service_mutex));
        sxe_free(service);
        service = NULL;

        // service is stopped
        status.service = SXM_SERVICE_STOPPED;
        status.substate = SXM_SUBS_UNKNOWN;

    } while (0);


    LEAVE_START_API(debugLevel, "%s", sxm_sdk_format_result(rc));
    if (unlockNeededFlag) {
        UNLOCK(apimutex);
    }
    return rc;
}

/*********************************************************************//**
 *
 * The function sets up the PromoPass request
 *
 * \note    If the request is executed, then the user will be notified any time
 *          a valid PromoPack is received. This may be good to know in the
 *          event a Cut containing a PromoKey is received and triggered before
 *          the associated PromoPack is received. In this instance it would then
 *          be possible to extract the PromoPack data after it is received.
 *
 * \param[in] pUsercx     user context value supplied on the callback,
 *                        e.g. text string indicating "ev"
 *
 * \retval SXM_E_OK     Request has been created.
 * \retval SXM_E_FAULT  NULL parameter
 * \retval SXM_E_STATE  service not started
 *
 ************************************************************************/
SXESDK_API INT32 sxm_promo_request(void(*callback)(UINT16, void *), ptr usercx) {
    int rc;

    LOCK(apimutex);
    ENTER_API("(callback: %p, usercx: %p)", callback, usercx);

    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else if (callback == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        service->request = callback;
        service->usercx = usercx;
        rc = SXM_E_OK;
    }

    LEAVE_API("%s", sxm_sdk_format_result(rc));
    UNLOCK(apimutex);
    return rc;
}

/*********************************************************************//**
 *
 * This function allows the application to extract the Promo Pack data
 * for the given Promo Key.
 *
 *
 * \param[in] promoKey   the code associated with the audio content that
 *                       is advertising promoted content as part of the PromoPass service.
 * \param[in] ret        Pointer to user provided memory to store Promo Pack data in.
 *
 * \retval SXM_E_OK      Promo Pack data returned successfully.
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NOENT     No Promo Pack has a matching promoKey.
 *
************************************************************************/
SXESDK_API INT32 sxm_promo_extract(UINT16 promoKey, SXMPromoPack *ret) {
    INT32 rc;

    /* Is the service started ? */
    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    /* Is return pointer a valid pointer ? */
    else if (ret == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = sxm_promo_protocol_extract(promoKey, ret);
    }

    return rc;

}

/*********************************************************************//**
 *
 * This function allows the application to extract the image size for a Promo Pack
 * image.
 *
 *
 * \param[in] promoKey   the code associated with the audio content that
 *                       is advertising promoted content as part of the PromoPass service.
 * \param[in] imageSize  Pointer to user provided memory to store iamge size in.
 *
 * \retval SXM_E_OK      Image size returned successfully.
 * \retval SXM_E_FAULT   NULL pointer for output parameter encountered
 * \retval SXM_E_STATE   Service data not available
 * \retval SXM_NOENT     No Promo Pack has a matching promoKey.
 *
 * \note If there is no image then imageSize is set to 0.
 *
************************************************************************/
SXESDK_API INT32 sxm_promo_extract_image_length(UINT16 promoKey, UINT16 *imageSize) {
    INT32 rc;

    /* Is the service started ? */
    if (status.service != SXM_SERVICE_OK) {
        rc = SXM_E_STATE;
    }
    else if (imageSize == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = sxm_promo_protocol_extract_il(promoKey, imageSize);
    }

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
  * logging level on the module once it has been initialized.
  *
  *
  * \param[in]           debugLevel  Level of debugging desired.
  *
  * \retval SXM_E_OK     set debug successful
  * \retval SXM_E_STATE  if service is not running
  *
  ************************************************************************/
SXESDK_API INT32 sxm_promo_set_debug(int debugLevel)
{
    INT32 rc = SXM_E_OK;

    /* serialize this API */
    LOCK(apimutex);

    if (SXM_SERVICE_OK != status.service)
    {
        rc = SXM_E_STATE;
    }
    else
    {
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
SXESDK_API INT32 sxm_promo_get_debug(INT32 *pDebugLevel)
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

#if _DEBUG_SXM 
/*****************************************************************************
 *
 * Test function
 *
 ********************************************************************************/
void sxm_promo_test(void) {
#define buffsize 17
#define imageBuffsize 6625
    byte buff[buffsize] = { 0x10, 0x00, 0x00, 0x10, 0x07, 0x8c, 0x19, 0x03, 0x80, 0x07, 0xFF, 0xF8, 0x02, 0x00, 0x00, 0x00, 0x00 };
    byte imageBuff[imageBuffsize] = { 0x11, 0x00, 0x01, 255, 216, 255, 219, 0, 67, 0, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 4, 5, 5, 5, 5, 5, 5, 6, 5, 5, 6, 5,
                        5, 6, 7, 6, 6, 6, 6, 6, 6, 7, 8, 7, 8, 8, 8, 7, 8, 9, 9, 10, 10, 9, 9, 11, 12, 13, 12, 11, 14, 16, 16, 14,
                        20, 21, 20, 27, 27, 36, 255, 196, 0, 115, 0, 0, 2, 2, 3, 1, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, 3, 7, 1,
                        2, 6, 5, 9, 8, 16, 0, 0, 4, 4, 3, 4, 5, 4, 12, 9, 6, 14, 3, 1, 0, 0, 0, 1, 2, 3, 4, 5, 17, 18, 6, 19,
                        33, 7, 49, 97, 240, 34, 65, 81, 145, 161, 8, 20, 84, 113, 21, 22, 50, 82, 129, 148, 163, 177, 180, 193, 210, 211, 35, 66, 68, 85, 101, 114,
                        118, 147, 212, 24, 36, 51, 67, 209, 213, 38, 54, 69, 83, 98, 100, 116, 117, 131, 146, 164, 179, 225, 241, 55, 86, 99, 37, 255, 192, 0, 17, 8,
                        0, 170, 0, 170, 3, 0, 34, 0, 1, 17, 0, 2, 17, 0, 255, 218, 0, 12, 3, 0, 0, 1, 0, 2, 0, 0, 63, 0, 252, 85, 154, 190,
                        29, 192, 205, 95, 14, 225, 29, 1, 65, 215, 132, 242, 219, 247, 169, 238, 18, 102, 175, 135, 112, 51, 87, 195, 184, 71, 64, 80, 0, 203, 111, 222,
                        167, 184, 73, 154, 190, 29, 192, 205, 95, 14, 225, 29, 1, 64, 3, 45, 191, 122, 158, 225, 38, 106, 248, 119, 3, 53, 124, 59, 132, 116, 5, 0,
                        12, 182, 253, 234, 123, 132, 153, 171, 225, 220, 12, 213, 240, 238, 17, 208, 20, 0, 50, 219, 247, 169, 238, 18, 102, 175, 135, 112, 51, 87, 195, 184,
                        71, 64, 80, 0, 203, 111, 222, 167, 184, 73, 154, 190, 29, 192, 205, 95, 14, 225, 29, 1, 64, 3, 45, 191, 122, 158, 225, 38, 106, 248, 119, 3,
                        53, 124, 59, 132, 116, 5, 0, 12, 182, 253, 234, 123, 132, 153, 171, 225, 220, 12, 213, 240, 238, 17, 208, 20, 0, 50, 219, 247, 169, 238, 18, 102,
                        175, 135, 112, 51, 87, 195, 184, 71, 64, 80, 0, 203, 111, 222, 167, 184,
                        73, 154, 190, 29, 195, 91, 215, 219, 220, 53, 160, 205, 162, 142, 219, 255,
                        0, 248, 155, 44, 253, 166, 133, 250, 12, 112, 168, 246, 204, 132, 167, 11,
                        192, 90, 68, 95, 255, 0, 122, 31, 119, 251, 36, 88, 154, 208, 90, 24,
                        183, 157, 1, 111, 58, 11, 206, 130, 218, 184, 47, 104, 45, 12, 91, 206,
                        128, 183, 157, 1, 64, 92, 23, 180, 22, 134, 45, 231, 64, 91, 206, 128,
                        160, 46, 11, 218, 11, 67, 22, 243, 160, 45, 231, 64, 80, 23, 5, 237,
                        5, 161, 139, 121, 208, 22, 243, 160, 40, 11, 130, 246, 130, 208, 197, 188,
                        232, 11, 121, 208, 20, 5, 193, 123, 65, 104, 98, 222, 116, 5, 188, 232,
                        10, 2, 224, 189, 160, 180, 49, 111, 58, 2, 222, 116, 5, 1, 112, 94,
                        208, 90, 24, 183, 157, 1, 111, 58, 2, 128, 184, 47, 104, 45, 12, 91,
                        206, 128, 183, 157, 1, 64, 92, 23, 180, 22, 134, 45, 231, 64, 90, 40,
                        221, 191, 151, 248, 27, 44, 253, 166, 133, 250, 12, 112, 169, 54, 202, 117,
                        195, 16, 31, 239, 232, 127, 162, 69, 134, 108, 225, 224, 11, 56, 120, 7,
                        44, 230, 160, 179, 154, 139, 212, 138, 130, 211, 187, 157, 2, 118, 112, 240,
                        5, 156, 60, 3, 150, 115, 80, 89, 205, 70, 123, 129, 119, 58, 4, 236,
                        225, 224, 11, 56, 120, 7, 44, 230, 160, 179, 154, 131, 184, 23, 115, 160,
                        78, 206, 30, 0, 179, 135, 128, 114, 206, 106, 11, 57, 168, 59, 129, 119,
                        58, 4, 236, 225, 224, 11, 56, 120, 7, 44, 230, 160, 179, 154, 131, 184,
                        23, 115, 160, 78, 206, 30, 0, 179, 135, 128, 114, 206, 106, 11, 57, 168,
                        59, 129, 119, 58, 4, 236, 225, 224, 11, 56, 120, 7, 44, 230, 160, 179,
                        154, 131, 184, 23, 115, 160, 78, 206, 30, 0, 179, 135, 128, 114, 206, 106,
                        11, 57, 168, 59, 129, 119, 58, 4, 236, 225, 224, 11, 56, 120, 7, 44,
                        230, 160, 179, 154, 131, 184, 23, 115, 160, 78, 206, 30, 0, 179, 135, 128,
                        114, 206, 106, 11, 57, 168, 59, 129, 119, 58, 4, 236, 225, 224, 50, 72,
                        211, 119, 128, 110, 206, 106, 51, 103, 52, 20, 95, 148, 15, 248, 155, 44,
                        253, 166, 133, 250, 12, 112, 169, 246, 196, 117, 195, 48, 37, 250, 118, 31,
                        232, 145, 97, 203, 57, 161, 2, 206, 104, 65, 236, 178, 236, 240, 6, 89,
                        118, 120, 11, 230, 209, 100, 230, 243, 64, 141, 156, 208, 129, 103, 52, 32,
                        246, 89, 118, 120, 3, 44, 187, 60, 1, 104, 51, 121, 160, 70, 206, 104,
                        64, 179, 154, 16, 123, 44, 187, 60, 1, 150, 93, 158, 0, 180, 25, 188,
                        208, 35, 103, 52, 32, 89, 205, 8, 61, 150, 93, 158, 0, 203, 46, 207,
                        0, 90, 12, 222, 104, 17, 179, 154, 16, 44, 230, 132, 30, 203, 46, 207,
                        0, 101, 151, 103, 128, 45, 6, 111, 52, 8, 217, 205, 8, 22, 115, 66,
                        15, 101, 151, 103, 128, 50, 203, 179, 192, 22, 131, 55, 154, 4, 108, 230,
                        132, 11, 57, 161, 7, 178, 203, 179, 192, 25, 101, 217, 224, 11, 65, 155,
                        205, 2, 54, 115, 66, 5, 156, 208, 131, 217, 101, 217, 224, 12, 178, 236,
                        240, 5, 160, 205, 230, 129, 27, 57, 161, 2, 206, 104, 65, 236, 178, 236,
                        240, 6, 89, 118, 120, 2, 208, 102, 243, 64, 141, 156, 208, 129, 103, 52,
                        32, 246, 89, 118, 120, 3, 44, 187, 60, 1, 104, 51, 121, 160, 70, 206,
                        104, 67, 36, 142, 119, 7, 114, 203, 179, 192, 100, 155, 208, 180, 20, 79,
                        148, 25, 83, 6, 75, 63, 105, 225, 126, 131, 28, 42, 221, 173, 174, 236,
                        55, 4, 95, 166, 216, 234, 255, 0, 85, 138, 12, 216, 61, 220, 53, 134,
                        102, 152, 174, 115, 5, 34, 148, 52, 135, 35, 35, 20, 170, 27, 138, 203,
                        97, 166, 154, 77, 238, 188, 242, 201, 39, 99, 109, 164, 181, 58, 118, 17,
                        16, 243, 20, 73, 77, 8, 232, 85, 221, 184, 133, 253, 179, 117, 150, 15,
                        217, 214, 208, 118, 128, 130, 36, 204, 143, 39, 14, 202, 92, 161, 85, 167,
                        92, 38, 205, 197, 163, 137, 58, 234, 85, 255, 0, 8, 133, 229, 24, 233,
                        176, 201, 154, 41, 152, 163, 74, 16, 95, 233, 43, 112, 178, 97, 139, 53,
                        194, 35, 173, 132, 147, 81, 254, 170, 72, 80, 179, 57, 107, 242, 153, 132,
                        116, 178, 37, 76, 42, 34, 93, 24, 252, 35, 166, 195, 164, 235, 70, 228,
                        51, 134, 218, 242, 214, 84, 185, 53, 45, 14, 129, 27, 7, 232, 217, 206,
                        17, 132, 147, 224, 204, 17, 130, 225, 37, 80, 113, 184, 231, 31, 198, 66,
                        77, 34, 34, 223, 108, 149, 17, 8, 205, 196, 166, 208, 151, 169, 123, 105,
                        36, 168, 144, 186, 105, 66, 121, 70, 70, 116, 28, 113, 236, 182, 33, 237,
                        162, 150, 207, 165, 179, 152, 40, 231, 147, 97, 196, 71, 166, 29, 198, 153,
                        134, 38, 225, 138, 34, 48, 150, 205, 234, 81, 173, 130, 50, 77, 137, 87,
                        72, 212, 146, 211, 90, 66, 196, 115, 74, 65, 223, 165, 169, 51, 245, 165,
                        26, 26, 184, 21, 119, 9, 156, 134, 113, 42, 34, 70, 181, 50, 42, 118,
                        26, 183, 39, 184, 84, 118, 2, 206, 106, 63, 100, 197, 236, 59, 101, 114,
                        8, 137, 76, 159, 16, 227, 57, 180, 52, 234, 115, 84, 64, 182, 236, 108,
                        28, 1, 196, 45, 38, 72, 50, 101, 146, 134, 91, 69, 211, 50, 73, 18,
                        220, 223, 160, 175, 113, 46, 198, 224, 240, 222, 44, 194, 208, 77, 199, 76,
                        241, 6, 31, 196, 19, 21, 193, 154, 37, 254, 100, 83, 166, 220, 110, 25,
                        216, 140, 148, 165, 46, 100, 42, 228, 34, 228, 57, 209, 42, 37, 68, 101,
                        184, 106, 137, 164, 42, 244, 34, 81, 104, 102, 85, 77, 43, 78, 193, 178,
                        160, 162, 16, 69, 238, 79, 82, 45, 15, 117, 116, 31, 158, 44, 5, 156,
                        212, 94, 56, 179, 101, 145, 109, 206, 96, 37, 56, 55, 13, 99, 103, 94,
                        92, 157, 248, 248, 150, 39, 69, 47, 76, 69, 141, 197, 54, 193, 56, 201,
                        52, 253, 185, 101, 121, 36, 234, 117, 169, 150, 148, 28, 228, 22, 204, 113,
                        105, 47, 206, 166, 120, 106, 112, 204, 162, 6, 119, 5, 45, 152, 45, 165,
                        66, 162, 36, 148, 244, 99, 16, 142, 53, 8, 133, 186, 89, 206, 220, 234,
                        80, 70, 138, 160, 148, 100, 85, 208, 76, 152, 232, 83, 110, 251, 208, 157,
                        61, 201, 154, 73, 94, 170, 8, 78, 30, 33, 43, 178, 197, 31, 18, 46,
                        143, 204, 43, 27, 1, 103, 53, 23, 238, 51, 217, 87, 154, 68, 201, 101,
                        216, 67, 13, 227, 213, 76, 38, 7, 50, 90, 216, 157, 148, 185, 55, 177,
                        4, 219, 42, 172, 54, 75, 244, 232, 95, 211, 169, 150, 148, 160, 172, 222,
                        193, 88, 162, 30, 125, 15, 133, 222, 145, 198, 183, 63, 138, 75, 106, 102,
                        92, 121, 25, 235, 75, 173, 184, 234, 41, 71, 50, 245, 67, 106, 63, 116,
                        90, 36, 108, 204, 100, 51, 201, 184, 150, 148, 232, 103, 105, 153, 17, 145,
                        23, 93, 59, 6, 28, 101, 230, 142, 211, 66, 143, 113, 17, 145, 105, 83,
                        220, 91, 135, 29, 103, 53, 5, 156, 212, 119, 143, 108, 239, 26, 195, 205,
                        160, 228, 46, 225, 137, 170, 102, 241, 208, 170, 138, 135, 131, 75, 109, 56,
                        234, 225, 155, 94, 82, 222, 252, 27, 138, 66, 27, 74, 168, 70, 165, 169,
                        36, 67, 216, 152, 236, 123, 104, 210, 168, 71, 35, 99, 112, 164, 114, 97,
                        153, 108, 220, 112, 225, 222, 132, 140, 113, 13, 164, 170, 106, 54, 97, 221,
                        83, 148, 73, 111, 181, 39, 65, 183, 157, 66, 149, 11, 57, 173, 119, 116,
                        136, 107, 149, 17, 254, 105, 205, 55, 233, 184, 85, 118, 115, 80, 89, 205,
                        71, 233, 157, 154, 108, 131, 7, 109, 11, 15, 166, 98, 214, 34, 159, 194,
                        204, 225, 150, 80, 243, 24, 36, 34, 92, 180, 176, 253, 46, 66, 155, 185,
                        187, 212, 203, 173, 244, 218, 51, 234, 170, 119, 144, 245, 240, 191, 147, 114,
                        162, 33, 102, 207, 226, 201, 156, 198, 82, 168, 73, 164, 92, 52, 33, 65,
                        162, 18, 199, 160, 161, 78, 210, 140, 82, 226, 82, 100, 72, 123, 221, 54,
                        90, 81, 5, 168, 89, 83, 72, 68, 26, 210, 171, 137, 72, 50, 42, 91,
                        243, 6, 19, 7, 16, 162, 73, 166, 211, 74, 138, 181, 187, 66, 31, 147,
                        236, 230, 160, 176, 126, 166, 192, 251, 21, 193, 216, 229, 56, 130, 42, 89,
                        136, 177, 39, 177, 178, 153, 242, 165, 112, 177, 25, 82, 223, 231, 77, 181,
                        8, 203, 202, 137, 36, 229, 116, 80, 181, 173, 68, 217, 123, 194, 35, 235,
                        29, 156, 171, 201, 143, 15, 101, 70, 183, 52, 196, 19, 151, 226, 243, 221,
                        200, 40, 53, 194, 48, 150, 97, 141, 106, 243, 108, 212, 169, 165, 155, 142,
                        155, 100, 70, 179, 162, 17, 93, 16, 84, 33, 161, 205, 161, 19, 82, 50,
                        89, 25, 117, 90, 54, 76, 4, 73, 145, 82, 202, 30, 238, 150, 131, 241,
                        53, 163, 54, 29, 43, 77, 60, 7, 236, 153, 31, 147, 28, 3, 81, 241,
                        232, 196, 88, 130, 45, 232, 95, 57, 82, 37, 141, 203, 178, 97, 31, 118,
                        25, 41, 74, 179, 162, 141, 212, 174, 213, 145, 153, 167, 41, 148, 154, 74,
                        219, 174, 161, 145, 10, 235, 106, 187, 45, 134, 217, 219, 112, 41, 132, 56,
                        72, 217, 60, 234, 33, 200, 100, 76, 166, 44, 159, 178, 50, 231, 203, 45,
                        195, 37, 57, 10, 104, 109, 214, 137, 130, 82, 210, 172, 186, 208, 150, 154,
                        110, 27, 38, 105, 10, 181, 147, 104, 169, 153, 238, 210, 133, 184, 106, 112,
                        79, 161, 6, 181, 80, 136, 186, 170, 63, 61, 89, 212, 84, 221, 219, 216,
                        91, 136, 190, 162, 29, 92, 255, 0, 5, 79, 48, 228, 179, 15, 205, 227,
                        219, 133, 92, 191, 18, 64, 38, 46, 9, 248, 71, 252, 225, 189, 80, 149,
                        228, 58, 162, 73, 18, 30, 38, 212, 149, 90, 85, 42, 110, 61, 5, 227,
                        135, 48, 76, 167, 9, 99, 165, 96, 156, 79, 15, 45, 158, 201, 177, 236,
                        141, 44, 202, 39, 41, 135, 203, 82, 22, 102, 167, 27, 84, 49, 168, 214,
                        108, 45, 74, 43, 106, 133, 86, 164, 202, 136, 232, 116, 27, 203, 229, 81,
                        49, 219, 60, 218, 118, 206, 102, 52, 126, 101, 179, 136, 213, 205, 101, 75,
                        50, 212, 153, 97, 110, 58, 100, 217, 117, 33, 68, 151, 58, 37, 161, 37,
                        234, 16, 137, 115, 18, 189, 25, 100, 89, 100, 105, 169, 246, 161, 93, 26,
                        151, 101, 166, 36, 68, 41, 216, 171, 189, 221, 12, 136, 139, 169, 73, 42,
                        211, 225, 45, 195, 243, 5, 156, 212, 102, 207, 80, 106, 136, 186, 132, 101,
                        174, 169, 45, 61, 201, 238, 240, 24, 93, 141, 34, 229, 153, 37, 37, 214,
                        122, 16, 167, 252, 161, 105, 237, 42, 87, 79, 254, 209, 9, 244, 8, 241,
                        80, 237, 81, 85, 195, 208, 101, 250, 101, 143, 163, 68, 143, 50, 110, 131,
                        207, 129, 51, 63, 193, 102, 80, 253, 117, 254, 193, 250, 43, 250, 95, 39,
                        104, 146, 99, 116, 22, 209, 205, 81, 100, 95, 230, 148, 226, 13, 53, 225,
                        69, 160, 126, 80, 117, 248, 231, 209, 99, 145, 81, 42, 79, 97, 185, 95,
                        87, 80, 253, 31, 176, 184, 226, 196, 114, 108, 111, 178, 169, 180, 89, 182,
                        172, 83, 45, 243, 217, 51, 235, 58, 217, 51, 128, 108, 170, 69, 166, 242,
                        74, 26, 118, 157, 105, 109, 116, 22, 196, 107, 228, 174, 153, 54, 187, 73,
                        214, 220, 234, 210, 221, 12, 133, 187, 6, 213, 189, 11, 209, 118, 82, 219,
                        34, 46, 59, 133, 233, 56, 138, 98, 31, 110, 187, 49, 152, 68, 17, 123,
                        23, 29, 132, 161, 91, 128, 115, 76, 172, 215, 25, 137, 105, 9, 79, 85,
                        111, 90, 8, 191, 88, 133, 39, 40, 115, 31, 73, 246, 211, 58, 107, 14,
                        201, 90, 155, 226, 9, 100, 214, 119, 22, 252, 44, 84, 91, 80, 168, 138,
                        150, 198, 61, 85, 170, 247, 84, 142, 131, 140, 60, 202, 144, 164, 29, 75,
                        67, 34, 208, 120, 216, 139, 27, 156, 70, 1, 150, 225, 57, 244, 60, 226,
                        91, 180, 93, 159, 78, 211, 5, 47, 140, 105, 52, 111, 205, 24, 116, 146,
                        242, 31, 136, 35, 170, 84, 210, 80, 146, 73, 18, 106, 106, 109, 165, 167,
                        172, 87, 241, 88, 251, 29, 68, 98, 168, 92, 105, 236, 226, 207, 16, 66,
                        54, 195, 77, 68, 249, 188, 59, 105, 202, 101, 163, 107, 45, 76, 161, 178,
                        105, 72, 90, 13, 68, 226, 84, 154, 46, 167, 80, 155, 77, 196, 27, 103,
                        150, 131, 161, 181, 150, 117, 34, 212, 171, 82, 160, 105, 199, 97, 210, 225,
                        94, 178, 209, 194, 89, 83, 168, 232, 69, 245, 15, 160, 79, 109, 2, 95,
                        27, 50, 146, 225, 45, 161, 108, 250, 113, 42, 143, 158, 155, 104, 133, 102,
                        54, 10, 95, 137, 101, 43, 91, 171, 200, 167, 156, 193, 155, 132, 138, 43,
                        69, 92, 218, 77, 37, 67, 81, 17, 15, 26, 125, 179, 12, 37, 134, 113,
                        166, 207, 49, 38, 29, 151, 195, 73, 156, 94, 50, 134, 132, 136, 130, 134,
                        77, 144, 111, 34, 42, 6, 60, 201, 109, 178, 102, 100, 211, 136, 83, 127,
                        137, 209, 82, 127, 23, 65, 65, 194, 121, 82, 109, 1, 166, 27, 109, 236,
                        57, 132, 98, 31, 66, 72, 179, 201, 201, 148, 41, 25, 210, 149, 200, 105,
                        227, 65, 122, 136, 247, 104, 56, 89, 182, 217, 54, 133, 58, 196, 152, 127,
                        18, 199, 61, 42, 113, 120, 106, 98, 168, 232, 9, 83, 108, 56, 196, 165,
                        15, 41, 135, 33, 212, 167, 16, 135, 51, 157, 89, 182, 225, 149, 234, 114,
                        164, 90, 21, 8, 66, 136, 24, 210, 173, 141, 41, 37, 105, 145, 151, 81,
                        233, 74, 80, 74, 184, 216, 45, 46, 113, 7, 169, 83, 77, 212, 31, 188,
                        104, 209, 109, 66, 5, 54, 35, 255, 0, 142, 99, 151, 75, 74, 148, 41,
                        244, 25, 10, 95, 105, 59, 86, 142, 78, 209, 97, 246, 113, 7, 47, 149,
                        162, 88, 222, 37, 194, 112, 241, 143, 184, 135, 149, 22, 167, 159, 142, 130,
                        152, 85, 155, 84, 150, 144, 132, 157, 168, 161, 164, 235, 168, 165, 15, 111,
                        120, 240, 231, 236, 98, 34, 149, 97, 79, 61, 106, 66, 244, 155, 47, 46,
                        59, 205, 252, 221, 232, 198, 163, 77, 116, 243, 139, 175, 37, 182, 73, 45,
                        105, 111, 80, 224, 167, 120, 178, 121, 60, 197, 167, 141, 159, 98, 94, 220,
                        221, 83, 73, 100, 207, 205, 218, 205, 76, 6, 124, 179, 32, 154, 69, 170,
                        81, 185, 97, 228, 166, 226, 190, 189, 130, 102, 101, 145, 85, 85, 236, 158,
                        141, 29, 191, 173, 212, 34, 122, 101, 10, 73, 73, 33, 228, 234, 225, 87,
                        245, 122, 199, 209, 92, 64, 76, 167, 31, 224, 52, 26, 16, 87, 193, 99,
                        50, 34, 180, 181, 50, 134, 128, 21, 60, 234, 67, 52, 115, 202, 43, 13,
                        76, 27, 149, 198, 28, 181, 18, 232, 23, 215, 20, 80, 203, 243, 52, 183,
                        13, 1, 30, 203, 183, 60, 73, 202, 35, 75, 139, 66, 45, 51, 173, 76,
                        168, 67, 243, 196, 243, 109, 91, 64, 158, 205, 48, 228, 239, 38, 65, 44,
                        152, 225, 120, 216, 200, 152, 63, 51, 102, 33, 76, 188, 152, 246, 82, 196,
                        75, 17, 77, 190, 234, 239, 105, 109, 149, 182, 149, 190, 189, 195, 168, 141,
                        242, 146, 218, 92, 87, 153, 249, 172, 179, 11, 203, 124, 218, 33, 151, 93,
                        38, 142, 58, 32, 162, 82, 215, 245, 11, 205, 119, 240, 109, 171, 241, 141,
                        190, 157, 52, 35, 33, 134, 229, 243, 6, 203, 72, 115, 59, 218, 82, 61,
                        68, 161, 149, 204, 37, 235, 223, 16, 146, 181, 196, 171, 254, 82, 42, 15,
                        210, 248, 138, 124, 88, 103, 104, 112, 14, 59, 135, 103, 179, 56, 40, 236,
                        28, 212, 59, 209, 82, 105, 75, 243, 55, 32, 220, 110, 108, 226, 219, 39,
                        154, 134, 77, 249, 110, 149, 125, 206, 164, 104, 35, 180, 200, 105, 2, 137,
                        94, 47, 86, 34, 141, 192, 27, 73, 158, 203, 230, 5, 30, 131, 152, 194,
                        40, 209, 50, 102, 6, 52, 137, 73, 75, 110, 202, 167, 16, 164, 252, 17,
                        116, 12, 141, 182, 86, 130, 232, 232, 90, 15, 201, 238, 237, 203, 105, 14,
                        207, 225, 177, 26, 27, 195, 208, 209, 12, 203, 125, 142, 122, 9, 182, 98,
                        149, 47, 139, 135, 243, 131, 137, 73, 188, 133, 188, 107, 75, 168, 89, 157,
                        139, 109, 73, 52, 145, 153, 15, 106, 51, 202, 43, 104, 46, 67, 196, 183,
                        45, 144, 96, 233, 44, 92, 95, 73, 216, 230, 26, 136, 138, 127, 54, 219,
                        73, 235, 30, 50, 109, 110, 39, 241, 77, 219, 233, 77, 195, 95, 98, 227,
                        202, 218, 67, 170, 182, 145, 117, 83, 225, 33, 146, 153, 192, 29, 127, 156,
                        34, 149, 245, 119, 80, 88, 59, 8, 194, 24, 166, 3, 28, 98, 121, 148,
                        84, 82, 88, 150, 74, 98, 38, 82, 88, 236, 148, 18, 88, 152, 204, 147,
                        16, 106, 82, 27, 69, 169, 73, 53, 12, 175, 195, 220, 146, 35, 74, 150,
                        150, 202, 154, 139, 243, 104, 242, 249, 134, 44, 192, 152, 138, 91, 133, 102,
                        13, 166, 61, 230, 95, 135, 70, 74, 209, 107, 206, 194, 61, 108, 84, 185,
                        110, 39, 250, 60, 227, 66, 161, 214, 101, 67, 73, 244, 79, 65, 248, 182,
                        93, 183, 173, 161, 201, 229, 109, 74, 165, 242, 220, 38, 219, 109, 52, 178,
                        243, 133, 177, 26, 236, 82, 223, 112, 205, 110, 197, 56, 181, 196, 209, 111,
                        184, 242, 141, 229, 169, 69, 210, 89, 238, 166, 131, 158, 193, 59, 90, 199,
                        184, 10, 93, 23, 45, 150, 156, 162, 106, 196, 124, 123, 209, 238, 251, 46,
                        212, 67, 234, 68, 84, 73, 127, 57, 83, 75, 101, 230, 206, 143, 47, 240,
                        139, 35, 252, 125, 74, 130, 71, 96, 102, 46, 57, 156, 108, 81, 73, 182,
                        133, 66, 252, 94, 2, 54, 163, 229, 205, 182, 76, 147, 196, 105, 85, 124,
                        71, 233, 207, 38, 31, 56, 44, 27, 137, 202, 37, 133, 195, 60, 222, 44,
                        125, 10, 105, 101, 106, 210, 166, 229, 176, 201, 82, 84, 159, 197, 82, 84,
                        70, 147, 79, 85, 40, 60, 189, 156, 76, 30, 127, 202, 39, 106, 112, 202,
                        53, 218, 134, 35, 80, 125, 35, 50, 52, 195, 69, 75, 210, 202, 76, 183,
                        126, 13, 39, 68, 246, 22, 225, 72, 203, 118, 245, 142, 229, 14, 78, 30,
                        128, 145, 224, 200, 119, 39, 179, 47, 100, 99, 82, 80, 209, 185, 74, 139,
                        84, 51, 80, 171, 117, 8, 40, 146, 180, 214, 134, 146, 107, 234, 53, 106,
                        57, 57, 14, 211, 241, 102, 31, 197, 248, 139, 28, 66, 194, 72, 215, 57,
                        196, 121, 254, 112, 195, 173, 68, 42, 1, 4, 250, 216, 112, 242, 80, 151,
                        146, 226, 104, 108, 166, 149, 89, 232, 48, 112, 49, 170, 83, 202, 54, 76,
                        179, 17, 195, 134, 158, 3, 98, 142, 130, 74, 89, 66, 93, 79, 224, 212,
                        84, 167, 96, 253, 59, 181, 8, 247, 89, 219, 254, 200, 97, 72, 215, 98,
                        202, 22, 218, 40, 200, 146, 111, 76, 98, 155, 114, 132, 90, 116, 144, 146,
                        74, 187, 72, 168, 31, 242, 163, 136, 243, 108, 13, 135, 93, 36, 95, 254,
                        21, 194, 166, 222, 7, 47, 139, 208, 169, 234, 161, 16, 252, 159, 60, 218,
                        150, 46, 196, 56, 211, 13, 227, 105, 132, 36, 137, 169, 150, 23, 75, 101,
                        6, 204, 43, 81, 9, 132, 94, 83, 238, 68, 39, 61, 181, 60, 165, 159,
                        73, 195, 46, 138, 147, 165, 4, 216, 235, 108, 152, 231, 29, 192, 75, 37,
                        211, 24, 121, 12, 3, 114, 153, 196, 52, 214, 25, 233, 107, 15, 181, 16,
                        152, 152, 68, 169, 45, 29, 95, 121, 212, 80, 174, 173, 45, 222, 68, 52,
                        76, 36, 98, 13, 133, 229, 153, 27, 122, 117, 105, 168, 220, 226, 224, 214,
                        79, 35, 48, 168, 190, 237, 196, 66, 243, 196, 48, 241, 172, 57, 228, 227,
                        32, 121, 10, 246, 199, 6, 137, 113, 197, 55, 253, 115, 13, 155, 176, 157,
                        21, 245, 150, 89, 52, 178, 63, 212, 62, 193, 210, 65, 60, 201, 237, 55,
                        111, 113, 232, 52, 251, 29, 15, 131, 158, 106, 34, 148, 183, 61, 48, 164,
                        147, 175, 86, 244, 40, 133, 3, 131, 54, 168, 80, 120, 170, 123, 142, 241,
                        194, 230, 83, 252, 67, 15, 37, 203, 144, 52, 211, 13, 34, 9, 49, 166,
                        74, 108, 201, 196, 183, 98, 33, 144, 150, 180, 74, 146, 86, 165, 42, 115,
                        75, 140, 135, 79, 31, 27, 49, 193, 91, 23, 157, 205, 38, 239, 59, 237,
                        203, 108, 115, 19, 113, 40, 87, 69, 230, 165, 43, 252, 43, 142, 26, 127,
                        20, 178, 86, 165, 211, 171, 61, 180, 141, 86, 149, 160, 201, 181, 33, 85,
                        52, 146, 75, 78, 179, 93, 234, 167, 2, 27, 33, 77, 172, 141, 104, 82,
                        109, 35, 175, 169, 36, 139, 19, 81, 249, 230, 195, 246, 82, 8, 147, 189,
                        48, 108, 102, 23, 101, 26, 34, 160, 244, 166, 172, 41, 200, 23, 9, 4,
                        102, 100, 73, 61, 11, 169, 35, 138, 67, 177, 205, 173, 111, 121, 204, 65,
                        58, 230, 243, 75, 148, 211, 168, 139, 77, 196, 48, 179, 125, 229, 26, 221,
                        113, 197, 173, 91, 205, 75, 85, 116, 42, 117, 25, 22, 226, 166, 225, 85,
                        237, 237, 219, 176, 92, 185, 54, 26, 76, 241, 68, 42, 250, 169, 79, 49,
                        142, 42, 10, 95, 107, 77, 219, 135, 224, 78, 244, 40, 138, 110, 194, 52,
                        255, 0, 102, 137, 15, 37, 174, 30, 3, 186, 193, 44, 121, 172, 205, 19,
                        165, 58, 236, 58, 100, 182, 197, 161, 198, 150, 109, 45, 47, 162, 166, 209,
                        161, 72, 50, 50, 52, 210, 186, 112, 45, 195, 151, 75, 92, 8, 116, 176,
                        203, 201, 147, 188, 210, 52, 56, 135, 200, 149, 77, 58, 37, 66, 167, 128,
                        189, 50, 106, 86, 211, 126, 159, 0, 176, 252, 226, 134, 71, 217, 245, 110,
                        26, 76, 96, 162, 102, 37, 29, 136, 93, 52, 161, 49, 179, 7, 92, 181,
                        199, 86, 183, 150, 168, 135, 12, 212, 162, 53, 84, 213, 67, 223, 83, 245,
                        104, 67, 199, 67, 61, 84, 29, 123, 166, 78, 189, 46, 131, 50, 47, 54,
                        135, 109, 39, 103, 81, 153, 23, 103, 192, 48, 152, 164, 251, 38, 113, 39,
                        14, 78, 91, 208, 105, 9, 181, 52, 179, 162, 147, 221, 77, 8, 50, 211,
                        102, 68, 68, 73, 220, 90, 124, 27, 136, 42, 235, 201, 51, 247, 91, 204,
                        120, 205, 73, 227, 214, 146, 82, 32, 98, 212, 154, 21, 12, 152, 85, 62,
                        97, 132, 193, 61, 152, 77, 100, 185, 152, 122, 19, 121, 103, 127, 170, 218,
                        87, 192, 119, 232, 143, 142, 91, 141, 25, 19, 76, 180, 84, 185, 42, 60,
                        197, 159, 168, 202, 148, 208, 48, 252, 67, 75, 126, 9, 195, 34, 205, 106,
                        32, 173, 63, 198, 182, 213, 17, 149, 123, 3, 8, 37, 22, 150, 150, 238,
                        160, 178, 150, 138, 104, 179, 234, 228, 135, 8, 153, 92, 93, 214, 121, 172,
                        69, 214, 221, 76, 149, 86, 210, 210, 180, 166, 234, 232, 51, 230, 142, 37,
                        121, 38, 210, 210, 231, 69, 54, 26, 12, 149, 83, 220, 86, 208, 88, 165,
                        22, 126, 120, 133, 212, 244, 131, 82, 55, 255, 0, 250, 145, 143, 26, 37,
                        42, 84, 212, 162, 105, 209, 55, 153, 85, 127, 86, 210, 223, 240, 6, 155,
                        184, 207, 84, 17, 104, 22, 113, 105, 34, 42, 43, 174, 159, 0, 231, 21,
                        47, 136, 106, 210, 113, 135, 145, 113, 153, 38, 230, 148, 154, 240, 42, 151,
                        204, 26, 57, 84, 99, 118, 95, 9, 18, 139, 204, 137, 53, 101, 69, 83,
                        166, 226, 211, 192, 119, 142, 196, 19, 145, 80, 139, 61, 114, 124, 225, 73,
                        224, 171, 82, 68, 101, 234, 2, 166, 206, 20, 99, 108, 81, 25, 70, 148,
                        159, 250, 87, 80, 204, 143, 179, 74, 9, 8, 220, 161, 81, 178, 221, 243,
                        8, 140, 219, 45, 238, 117, 145, 22, 131, 129, 56, 7, 210, 164, 182, 112,
                        239, 18, 212, 93, 20, 155, 74, 37, 31, 86, 133, 65, 35, 146, 184, 198,
                        147, 123, 144, 145, 45, 160, 186, 212, 202, 137, 37, 225, 160, 238, 29, 141,
                        123, 206, 146, 182, 73, 171, 188, 222, 211, 91, 151, 116, 83, 125, 104, 155,
                        123, 68, 136, 143, 91, 36, 225, 196, 69, 19, 151, 238, 77, 9, 41, 73,
                        123, 212, 150, 243, 47, 88, 218, 231, 40, 93, 4, 250, 134, 42, 215, 191,
                        63, 168, 87, 167, 45, 137, 182, 190, 109, 17, 109, 43, 92, 149, 82, 159,
                        242, 210, 148, 11, 166, 5, 231, 107, 148, 195, 174, 17, 123, 198, 212, 170,
                        105, 167, 185, 33, 96, 64, 77, 127, 164, 96, 204, 242, 201, 106, 201, 42,
                        232, 77, 251, 202, 112, 234, 225, 160, 145, 17, 12, 203, 152, 115, 36, 173,
                        73, 173, 75, 161, 105, 83, 86, 226, 211, 176, 180, 46, 194, 26, 157, 251,
                        178, 202, 186, 80, 9, 83, 122, 30, 102, 157, 122, 118, 10, 224, 229, 145,
                        125, 80, 177, 58, 83, 250, 133, 253, 144, 167, 152, 62, 165, 169, 180, 176,
                        233, 184, 157, 232, 38, 212, 106, 47, 90, 72, 170, 93, 194, 200, 151, 71,
                        186, 109, 196, 45, 197, 168, 214, 228, 65, 168, 245, 63, 120, 146, 34, 46,
                        4, 69, 66, 8, 66, 61, 151, 55, 141, 126, 180, 204, 37, 252, 232, 254,
                        193, 18, 137, 125, 34, 176, 186, 36, 38, 75, 136, 232, 81, 126, 235, 79,
                        81, 10, 253, 200, 7, 208, 180, 180, 166, 30, 74, 215, 238, 80, 109, 40,
                        148, 125, 90, 38, 149, 238, 32, 187, 208, 17, 12, 166, 231, 97, 222, 109,
                        38, 116, 35, 91, 74, 65, 87, 179, 82, 34, 22, 36, 123, 217, 147, 105,
                        115, 245, 63, 193, 91, 215, 216, 163, 26, 207, 162, 141, 216, 86, 8, 181,
                        178, 33, 10, 42, 234, 93, 18, 58, 104, 22, 52, 171, 163, 209, 222, 93,
                        193, 164, 173, 36, 74, 162, 189, 206, 133, 220, 67, 130, 128, 145, 191, 49,
                        243, 172, 133, 52, 75, 134, 103, 51, 45, 71, 69, 174, 186, 90, 217, 82,
                        149, 245, 233, 184, 135, 75, 136, 22, 115, 236, 55, 37, 140, 55, 31, 83,
                        242, 8, 54, 229, 74, 105, 199, 156, 116, 155, 133, 108, 250, 4, 217, 56,
                        103, 106, 73, 84, 85, 11, 168, 233, 212, 66, 87, 98, 109, 142, 128, 152,
                        52, 68, 218, 159, 73, 37, 226, 78, 132, 117, 34, 35, 221, 195, 230, 32,
                        169, 44, 144, 228, 234, 24, 191, 161, 137, 108, 215, 111, 81, 25, 151, 103,
                        194, 18, 113, 154, 154, 85, 111, 185, 221, 195, 168, 200, 58, 212, 65, 37,
                        38, 146, 61, 15, 67, 249, 210, 43, 101, 181, 195, 192, 104, 150, 248, 15,
                        81, 198, 189, 91, 136, 104, 134, 183, 127, 96, 162, 188, 160, 17, 110, 14,
                        150, 254, 211, 66, 253, 6, 56, 87, 59, 81, 114, 236, 61, 6, 95, 166,
                        25, 250, 52, 72, 244, 208, 208, 244, 154, 65, 228, 101, 246, 42, 164, 4,
                        53, 195, 192, 56, 219, 95, 49, 117, 15, 208, 169, 107, 135, 128, 235, 150,
                        253, 58, 198, 74, 183, 54, 239, 90, 74, 130, 118, 200, 144, 245, 229, 215,
                        95, 17, 178, 91, 210, 148, 240, 12, 161, 174, 30, 28, 3, 104, 100, 187,
                        2, 75, 138, 19, 146, 141, 84, 162, 205, 37, 216, 67, 36, 146, 37, 161,
                        73, 169, 153, 31, 89, 232, 50, 134, 183, 105, 212, 93, 65, 132, 181, 195,
                        192, 50, 134, 11, 176, 40, 184, 158, 35, 55, 168, 150, 71, 66, 247, 52,
                        208, 248, 137, 115, 84, 162, 165, 58, 203, 192, 200, 9, 107, 135, 128, 148,
                        155, 230, 130, 116, 178, 158, 192, 177, 197, 31, 104, 201, 184, 162, 52, 157,
                        19, 165, 119, 113, 16, 154, 140, 220, 39, 41, 169, 83, 192, 77, 151, 205,
                        1, 151, 205, 4, 132, 209, 23, 81, 13, 60, 224, 251, 70, 153, 171, 173,
                        104, 91, 168, 49, 126, 250, 33, 36, 103, 234, 18, 101, 243, 64, 101, 243,
                        65, 156, 164, 246, 16, 60, 224, 251, 68, 45, 21, 157, 46, 177, 41, 170,
                        244, 154, 79, 118, 225, 156, 190, 104, 12, 190, 104, 49, 146, 93, 132, 12,
                        250, 8, 91, 44, 178, 161, 110, 168, 143, 162, 74, 53, 22, 134, 97, 172,
                        190, 104, 35, 54, 184, 120, 13, 20, 193, 13, 211, 19, 74, 112, 9, 170,
                        213, 45, 42, 61, 232, 220, 20, 138, 59, 210, 73, 234, 35, 175, 212, 61,
                        5, 53, 195, 192, 42, 182, 180, 255, 0, 192, 93, 76, 17, 117, 110, 12,
                        162, 40, 247, 84, 121, 174, 21, 198, 209, 23, 184, 100, 138, 159, 7, 254,
                        130, 106, 61, 94, 95, 190, 43, 126, 1, 233, 45, 20, 9, 56, 222, 148,
                        250, 130, 110, 50, 31, 106, 35, 143, 96, 240, 22, 215, 204, 53, 67, 91,
                        135, 164, 182, 248, 120, 1, 182, 244, 33, 249, 243, 202, 29, 54, 224, 201,
                        103, 237, 60, 41, 127, 208, 199, 14, 43, 104, 206, 93, 33, 132, 47, 210,
                        172, 253, 30, 32, 122, 8, 108, 58, 219, 127, 80, 16, 144, 226, 19, 187,
                        224, 31, 162, 155, 65, 104, 58, 103, 93, 230, 131, 8, 107, 128, 109, 13,
                        122, 185, 33, 186, 17, 160, 109, 9, 231, 224, 14, 161, 37, 167, 192, 60,
                        229, 186, 33, 75, 92, 11, 113, 9, 201, 174, 1, 132, 32, 188, 8, 78,
                        72, 32, 202, 80, 20, 83, 188, 252, 1, 82, 108, 109, 97, 6, 173, 5,
                        162, 82, 72, 143, 48, 45, 96, 44, 12, 218, 11, 65, 64, 94, 22, 176,
                        22, 6, 109, 5, 160, 160, 47, 11, 88, 11, 3, 54, 140, 90, 64, 160,
                        47, 11, 88, 67, 83, 71, 168, 53, 66, 26, 29, 1, 66, 1, 44, 38,
                        166, 203, 176, 130, 139, 111, 230, 30, 145, 208, 46, 178, 32, 186, 210, 65,
                        132, 44, 121, 11, 108, 34, 182, 199, 178, 180, 144, 69, 105, 9, 56, 146,
                        15, 180, 230, 239, 131, 168, 120, 206, 54, 84, 220, 6, 155, 208, 180, 13,
                        184, 159, 152, 13, 39, 66, 31, 157, 188, 163, 18, 69, 130, 165, 127, 181,
                        48, 159, 64, 143, 28, 182, 62, 85, 100, 144, 165, 250, 77, 175, 251, 15,
                        137, 80, 97, 196, 30, 239, 128, 121, 136, 95, 52, 12, 161, 124, 208, 126,
                        131, 66, 169, 216, 58, 247, 16, 61, 100, 40, 54, 133, 110, 255, 0, 192,
                        242, 80, 190, 104, 25, 67, 156, 252, 1, 180, 44, 190, 96, 130, 219, 30,
                        178, 87, 66, 248, 8, 73, 152, 60, 196, 187, 243, 13, 201, 208, 193, 56,
                        92, 2, 198, 200, 244, 175, 5, 193, 2, 116, 108, 78, 13, 137, 194, 26,
                        101, 112, 14, 220, 11, 130, 119, 130, 241, 155, 253, 64, 202, 224, 28, 184,
                        23, 4, 239, 5, 224, 191, 212, 49, 148, 28, 188, 98, 240, 150, 96, 208,
                        221, 231, 224, 24, 204, 46, 3, 57, 92, 3, 153, 159, 80, 140, 220, 9,
                        155, 191, 80, 136, 221, 17, 155, 164, 36, 75, 60, 60, 3, 134, 224, 133,
                        78, 5, 77, 209, 1, 186, 33, 55, 72, 78, 150, 67, 11, 80, 73, 106,
                        24, 55, 57, 248, 2, 170, 95, 212, 23, 91, 132, 27, 105, 170, 80, 104,
                        179, 249, 134, 91, 61, 8, 44, 181, 252, 221, 131, 45, 175, 66, 31, 158,
                        60, 162, 206, 184, 46, 89, 251, 83, 9, 244, 8, 241, 202, 99, 228, 219,
                        36, 133, 255, 0, 121, 53, 255, 0, 97, 241, 2, 92, 245, 6, 80, 178,
                        249, 133, 150, 88, 98, 70, 91, 160, 126, 94, 35, 239, 6, 197, 134, 164,
                        165, 249, 23, 203, 191, 247, 131, 5, 229, 21, 130, 203, 252, 151, 138, 62,
                        43, 1, 252, 120, 221, 88, 254, 72, 123, 161, 102, 127, 186, 99, 239, 197,
                        118, 135, 62, 177, 57, 58, 59, 255, 0, 107, 178, 98, 252, 143, 229, 158,
                        251, 99, 111, 107, 210, 143, 68, 249, 103, 190, 216, 148, 188, 163, 176, 81,
                        127, 146, 241, 87, 197, 32, 63, 143, 16, 30, 58, 146, 159, 228, 211, 47,
                        221, 49, 247, 227, 129, 39, 126, 161, 185, 58, 59, 191, 107, 242, 143, 68,
                        249, 103, 190, 216, 207, 176, 50, 159, 68, 249, 87, 190, 216, 220, 188, 164,
                        112, 87, 230, 188, 85, 241, 72, 15, 227, 196, 126, 221, 228, 222, 141, 49,
                        253, 211, 31, 124, 56, 114, 116, 110, 78, 253, 67, 182, 246, 10, 85, 232,
                        191, 42, 239, 219, 25, 246, 10, 87, 232, 191, 42, 239, 219, 27, 255, 0,
                        41, 44, 19, 249, 175, 21, 252, 82, 3, 251, 192, 107, 237, 218, 77, 232,
                        211, 31, 221, 51, 247, 195, 138, 39, 70, 249, 131, 178, 246, 14, 87, 232,
                        223, 42, 239, 219, 25, 246, 18, 89, 232, 223, 42, 239, 219, 25, 47, 41,
                        60, 17, 249, 171, 21, 252, 82, 95, 253, 224, 52, 246, 233, 39, 244, 105,
                        135, 238, 153, 251, 225, 198, 102, 122, 134, 185, 191, 80, 237, 189, 133, 150,
                        122, 55, 202, 187, 246, 198, 61, 132, 150, 122, 55, 202, 187, 246, 198, 127,
                        148, 158, 8, 252, 213, 138, 254, 41, 47, 254, 240, 7, 183, 73, 63, 163,
                        76, 63, 116, 207, 223, 14, 24, 221, 245, 13, 13, 209, 221, 251, 7, 43,
                        244, 95, 149, 119, 237, 140, 123, 3, 42, 244, 95, 149, 123, 237, 141, 63,
                        148, 150, 9, 252, 215, 138, 254, 41, 1, 253, 224, 54, 44, 107, 38, 47,
                        201, 166, 63, 186, 103, 239, 135, 0, 110, 253, 66, 51, 116, 88, 94, 192,
                        74, 125, 19, 229, 158, 251, 99, 30, 215, 229, 30, 137, 242, 207, 125, 177,
                        161, 249, 71, 224, 159, 205, 120, 171, 226, 144, 31, 199, 137, 11, 28, 73,
                        75, 242, 105, 151, 238, 152, 251, 241, 92, 155, 162, 19, 116, 89, 126, 215,
                        100, 254, 135, 242, 207, 125, 177, 175, 181, 185, 47, 161, 252, 179, 255, 0,
                        120, 52, 254, 81, 184, 43, 243, 94, 41, 248, 164, 7, 241, 226, 66, 199,
                        114, 66, 252, 150, 103, 251, 166, 62, 252, 86, 6, 232, 132, 221, 245, 117,
                        11, 79, 218, 204, 147, 208, 190, 93, 255, 0, 188, 24, 246, 175, 34, 244,
                        31, 151, 136, 251, 193, 25, 249, 69, 96, 191, 205, 152, 167, 226, 176, 31,
                        199, 137, 147, 143, 228, 101, 249, 44, 211, 247, 76, 125, 248, 169, 22, 231,
                        204, 54, 109, 125, 18, 22, 191, 181, 89, 15, 160, 127, 212, 68, 125, 224,
                        117, 153, 36, 161, 134, 210, 210, 37, 176, 118, 166, 180, 189, 164, 186, 173,
                        78, 186, 173, 194, 82, 143, 225, 61, 55, 10, 191, 106, 155, 84, 195, 248,
                        231, 15, 193, 202, 101, 80, 115, 136, 120, 136, 121, 203, 17, 170, 84, 107,
                        48, 205, 181, 148, 220, 52, 75, 38, 148, 155, 49, 46, 170, 234, 186, 154,
                        21, 164, 84, 33, 207, 98, 172, 85, 45, 157, 203, 89, 131, 131, 98, 49,
                        183, 27, 141, 67, 198, 111, 54, 210, 81, 98, 90, 117, 20, 43, 29, 81,
                        214, 170, 46, 170, 0, 255, 217, 0, 0, 0, 0, 0, 0 };

    INT32 usermem;
    ptr dsuser = &usermem;
    INT32 crc;

    sxm_promo_test_create_list();

    crc = sxm_crc32_calculate(buff, buffsize - 4);
    buff[buffsize - 4] = (crc & 0xFF000000) >> 24;
    buff[buffsize - 3] = (crc & 0xFF0000) >> 16;
    buff[buffsize - 2] = (crc & 0xFF00) >> 8;
    buff[buffsize - 1] = (crc & 0xFF);
    sxm_promo_complete_au(buff, buffsize, dsuser);

    crc = sxm_crc32_calculate(imageBuff, imageBuffsize - 4);
    imageBuff[imageBuffsize - 4] = (crc & 0xFF000000) >> 24;
    imageBuff[imageBuffsize - 3] = (crc & 0xFF0000) >> 16;
    imageBuff[imageBuffsize - 2] = (crc & 0xFF00) >> 8;
    imageBuff[imageBuffsize - 1] = (crc & 0xFF);
    sxm_promo_complete_au(imageBuff, imageBuffsize, dsuser);

}
#endif

#endif
