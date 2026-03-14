/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_promo_sdk.c
 * \author David Franklin
 * \date 10/11/2016
 *
 * Implementation of the SXM Promo Pass Low-level interface.
 *
 ********************************************************************************/

#define DEBUG_TAG "promo"

#include "sxm_promo_internal.h"

static promoService *service = NULL;

/*******************************************************************************
 * This function starts the Low Level Interface (LLI) portion of the service.
 *
 * \param[in]  ids  Pointer to the Service information.
 *
 * \retval  SXM_E_OK        LLI started successfully.
 * \retval  SXM_E_PIPE      Invalid service handle.
 * \retval  SXM_E_NOMEM     Memory could not be allocated.
 * \retval  SXM_E_THREAD    Failed due to error starting the pix thread.
 *
 ********************************************************************************/
int sxm_promo_lli_start(promoService *ids) {
    service = ids;

    DEBUG_LLI("");
    return sxm_lli_start(&service->ds, &service->lli, NULL, NULL);
}

/*******************************************************************************
 * This function stops the Low Level Interface (LLI) portion of the service.
 *
 * \retval  SXM_E_OK    LLI started successfully.
 * \retval  SXM_E_BUSY  Service is running, cannot be stopped.
 *
 ********************************************************************************/
int sxm_promo_lli_stop() {
    DEBUG_LLI("");
    return sxm_lli_stop(service->lli);
}

