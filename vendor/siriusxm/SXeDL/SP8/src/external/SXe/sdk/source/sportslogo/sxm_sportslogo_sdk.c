/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_sportslogo_sdk.c
 * \author Eugene Lopatukhin
 * \date 6/8/2016
 *
 * Implementation of the SXM SDK for Sports Logo Service
 *
 ********************************************************************************/

#include <sxm_build.h>

#if SXM_USE_SPORTSLOGO

#if SXM_USE_HQ_SPORTSLOGO
#   include "sxm_hqsportslogo_internal.h"
#else
#   include "sxm_sportslogo_internal.h"
#endif

static SportsLogoService *service = NULL;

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
int sxm_sportslogo_lli_start(SportsLogoService *ids) {
    int rc;
    service = ids;

    rc = sxm_lli_start(&service->ds, &service->lli, NULL, NULL);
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
int sxm_sportslogo_lli_stop() {
    DEBUG_LLI("");
    return sxm_lli_stop(service->lli);
}

#endif
