/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_cclogo_lli.c
 * \author David Franklin   (Eugene Lopatukhin for HQ)
 * \date 3/22/2016
 *
 * Implementation of the SXM SDK Low Level Interface for Integrated Channel/Category 
 * Logo and HQ Logo Service
 *
 ********************************************************************************/

#include "sxm_build.h"

/* only needed of cclogo or hqcclogo enabled */
#if (SXM_USE_CCLOGO || SXM_USE_HQCCLOGO)



#if SXM_USE_HQCCLOGO
#define DEBUG_TAG "hqcclogo"
#include "sxm_hqcclogo_internal.h"
#define CUR_SERVICE_TYPE            HQCCLogoService
#define CUR_SERVICE_MSG_TYPE        HQCCLOGO_MSG_TYPE
#else
#if SXM_USE_CCLOGO
#define DEBUG_TAG "cclogo"
#include "sxm_cclogo_internal.h"
#define CUR_SERVICE_TYPE            CCLogoService
#define CUR_SERVICE_MSG_TYPE        CCLOGO_MSG_TYPE
#endif

#endif

static CUR_SERVICE_TYPE *gService = NULL;


/*******************************************************************************
 * This function starts the Low Level Interface (LLI) portion of the service.
 *
 * \param[in]  service  Pointer to the Service information.
 *
 * \retval  SXM_E_OK        LLI started successfully.
 * \retval  SXM_E_PIPE      Invalid service handle.
 * \retval  SXM_E_NOMEM     Memory could not be allocated.
 * \retval  SXM_E_THREAD    Failed due to error starting the pix thread.
 *
 ********************************************************************************/
int sxm_cclogo_lli_start(CUR_SERVICE_TYPE *service) {
    int rc;

    rc = sxm_lli_start(&service->ds, &service->lli, NULL, NULL);
    if (rc == SXM_E_OK) {
        gService = service;
    }
    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 * This function stops the Low Level Interface (LLI) portion of the service.
 *
 * \retval  SXM_E_OK    LLI stopped successfully.
 * \retval  SXM_E_BUSY  Service is running, cannot be stopped.
 * \retval  SXM_E_STATE The service is not running
 *
 ********************************************************************************/
int sxm_cclogo_lli_stop(CUR_SERVICE_TYPE *service) {
    int rc;
    gService = NULL; /* Since here no one should use the LLI */

    if (service != NULL) {
        rc = sxm_lli_stop(service->lli);
        if (rc != SXM_E_OK) {
            gService = service; /* restore */
        }
    }
    else {
        rc = SXM_E_STATE;
    }

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 * This function is used to forward messages to the cclogo
 * Service for processing.
 * \param[in]    service    service instance
 * \param[in]    pData      Pointer to message data.
 * \param[in]    msgSize    Size of message in bytes.
 * \param[in]    msgType    Type of message.
 *
 * \retval SXM_E_OK The message has been sent
 * \retval SXM_E_STATE the LLI is not ready to send the message
 *
 ********************************************************************************/
int sxm_cclogo_lli_send(CUR_SERVICE_TYPE *service, void *pData, uint msgSize, CUR_SERVICE_MSG_TYPE msgType) {
    int rc;
    /* make sure the LLI is ready to accept the messages */
    if ((gService != NULL) && (service != NULL)) {
        rc = sxm_lli_send_event(service->lli, pData, msgType, msgSize);
        if (rc != SXM_E_OK) {
            ERROR_LLI("Failed to send message, pData=%p, msgSize=%u, msgType=%d, rc=%d",
                pData, msgSize, msgType, rc);
        }
    }
    else {
        rc = SXM_E_STATE;
    }

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}
#endif


