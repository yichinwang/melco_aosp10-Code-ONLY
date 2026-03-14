/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_gmd_lli.c
 * \author David Franklin
 * \date 6/30/2016
 *
 * Implementation of the SXM SDK Low Level Interface for Global Metadata Service
 *
 ********************************************************************************/

#define DEBUG_TAG "gmd"

#include "sxm_gmd_internal.h"

#if SXM_USE_GMD

static gmdService *service = NULL;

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
int sxm_gmd_lli_start(gmdService *ids) {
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
int sxm_gmd_lli_stop() {
    DEBUG_LLI("");
    return sxm_lli_stop(service->lli);
}
#endif
