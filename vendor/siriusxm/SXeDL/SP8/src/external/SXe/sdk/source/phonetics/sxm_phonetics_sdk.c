/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_phonetics_sdk.c
 *
 * Implementation of the SXM SDK Low Level Interface for Phonetics Low-level
 * interface
 *
 ********************************************************************************/

#define DEBUG_TAG "phonetics"

#include "sxm_phonetics_internal.h"

static PhoneticsService *gService = NULL;
static SXMMutex_t gservice_mutex = SXM_PAL_MUTEX_INITIALIZER;

int sxm_phn_lli_start(PhoneticsService *service) {
    int rc;
    rc = sxm_lli_start(&service->ds, &service->lli, NULL, NULL);
    if (rc == SXM_E_OK) {
        LOCK(gservice_mutex);
        gService = service;
        UNLOCK(gservice_mutex);
    }
    return rc;
}

int sxm_phn_lli_stop(void) {
    int rc;
    PhoneticsService *service;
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
    return rc;
}

int sxm_phn_lli_send(void *pData, uint msgSize, PHN_MSG_TYPE msgType) {
    int rc;
    LOCK(gservice_mutex);
    /* make sure the LLI is ready to accept the message */
    if ((gService != NULL)) {
        rc = sxm_lli_send_event(gService->lli, pData, msgType, msgSize);
        if (rc != SXM_E_OK) {
            PhoneticsService * service = gService;    /* log macro uses 'service' symbol indirectly */
            ERROR_LLI("Failed to send message (%s) (pData: %p, msgSize: %u, msgType: %d)",
                      sxm_sdk_format_result(rc), pData, msgSize, msgType);
        }
    }
    else {
        rc = SXM_E_STATE;
    }
    UNLOCK(gservice_mutex);
    return rc;
}
