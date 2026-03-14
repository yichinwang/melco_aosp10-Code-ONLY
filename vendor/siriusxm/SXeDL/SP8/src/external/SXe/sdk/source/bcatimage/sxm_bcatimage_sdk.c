/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_bcatimage_sdk.c
 * \author Eugene Lopatukhin
 * \date 4/8/2016
 *
 * Implementation of the SXM SDK for Integrated Category Background Image Service
 *
 ********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_BCATIMAGE

#define DEBUG_TAG "bcatimage"
#include "sxm_bcatimage_internal.h"

static BCatImageService *service = NULL;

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
int sxm_bcatimage_lli_start(BCatImageService *ids) {
    int rc;
    service = ids;

        ids->rfdStatus.rfd_options.callbacks.init = &sxm_bcatimage_update_start;
        ids->rfdStatus.rfd_options.callbacks.process = &sxm_bcatimage_update_process;
        ids->rfdStatus.rfd_options.callbacks.apply = &sxm_bcatimage_update_apply;
        ids->rfdStatus.rfd_options.nslots = SXM_BCATIMAGE_RFD_MAX_COLLECTION;
    rc = sxm_lli_start(&service->ds, &service->lli, &ids->rfdStatus.rfd_options, NULL);

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 * This function stops the Low Level Interface (LLI) portion of the service.
 *
 * \retval  SXM_E_OK    LLI started successfully.
 * \retval  SXM_E_BUSY  Service is running, cannot be stopped.
 *
 ********************************************************************************/
int sxm_bcatimage_lli_stop() {
    DEBUG_LLI("");
    return sxm_lli_stop(service->lli);
}
#endif
