/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_pix_sdk.c
 * \author Leslie French, David Franklin
 * \date 8/20/2013
 *
 * Implementation of the SXM Pix Low-level interface for Album Art (SXM Pix). 
 *
 ********************************************************************************/

#include "sxm_pix_internal.h"

static PixService *gService = NULL;
static SXMMutex_t gservice_mutex = SXM_PAL_MUTEX_INITIALIZER;

/*******************************************************************************
 * This function starts the Low Level Interface (LLI) portion of the SXM Pix service.
 *
 * \param[in]  service  Pointer to the Pix Service information.
 *
 * \retval  SXM_E_OK        LLI started successfully.
 * \retval  SXM_E_PIPE      Invalid service handle.
 * \retval  SXM_E_NOMEM     Memory could not be allocated.
 * \retval  SXM_E_THREAD    Failed due to error starting the pix thread.
 *
 ********************************************************************************/
int sxm_pix_lli_start(PixService *service) {
    int rc;

    rc = sxm_lli_start(&service->ds, &service->lli, NULL, NULL);
    if (rc == SXM_E_OK) {
        LOCK(gservice_mutex);
        gService = service;
        UNLOCK(gservice_mutex);
    }
    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 * This function stops the Low Level Interface (LLI) portion of the SXM Pix service.
 *
 * \retval  SXM_E_OK    LLI stopped successfully.
 * \retval  SXM_E_BUSY  Service is running, cannot be stopped.
 * \retval  SXM_E_STATE The service is not running
 *
 ********************************************************************************/
int sxm_pix_lli_stop(void) {
    int rc;
    PixService *service;

    LOCK(gservice_mutex);
    service = gService;
    gService = NULL; /* Since here no one should use the LLI */
    UNLOCK(gservice_mutex);

    if (service != NULL) {
        rc = sxm_lli_stop(service->lli);
        if (rc != SXM_E_OK) {
            LOCK(gservice_mutex);
            gService = service; /* restore */
            UNLOCK(gservice_mutex);
        }
    }
    else {
        rc = SXM_E_STATE;
    }

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***********************************************************************************
* This function is used to forward messages  for processing.
*
* \param[in]    pData      Pointer to message data.
* \param[in]    msgSize    Size of message in bytes.
* \param[in]    msgType    Type of message.
*
*
***********************************************************************************/
void sxm_pix_send_message(void *pData, uint msgSize, PIX_MSG_TYPE msgType) {
    LOCK(gservice_mutex);
    /* make sure the LLI is ready to accept the message */
    if (gService != NULL) {
        int rc;
        rc = sxm_lli_send_event(gService->lli, pData, msgType, msgSize);
        if (rc != SXM_E_OK) {
            PixService * service = gService;    /* log macro uses 'service' symbol indirectly */
            ERROR_LLI("Failed to send message, "
                  "pData=%p, msgSize=%u, msgType=%d (%s)",
                  pData, msgSize, msgType, sxm_sdk_format_result(rc));
        }
    }
    UNLOCK(gservice_mutex);
    return;
}
