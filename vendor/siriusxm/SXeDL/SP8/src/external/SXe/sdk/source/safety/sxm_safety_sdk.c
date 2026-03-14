/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * 
 * \file sxm_safety_sdk.c
 * \author Leslie French, Sergey Kotov
 * \date 8/20/2013
 *
 * Safety Cameras interface when using the SDK for low-level I/O
 *
 ******************************************************************************/
#include <sxm_build.h>
#if SXM_USE_SAFETY

#define DEBUG_TAG "safety"

#include "sxm_safety_internal.h"

static SafetyService *service = NULL;

int sxm_safety_lli_start(SafetyService *pService)
{
    int rc;

    if (NULL != service)
    {
        // Already started
        rc = SXM_E_STATE;
    }
    else
    {
            pService->rfd_options.callbacks.init = &sxm_safety_update_start;
            pService->rfd_options.callbacks.process = &sxm_safety_update_process;
            pService->rfd_options.callbacks.apply = &sxm_safety_update_apply;
            pService->rfd_options.nslots = SXM_SAFETY_RFD_MAX_COLLECTION;
        rc = sxm_lli_start(&pService->ds, &pService->lli, &pService->rfd_options, NULL);
            if (SXM_E_OK == rc)
            {
                service = pService;
            }
    }

    CALLR_LLI("(pService: %p): %s", pService, sxm_sdk_format_result(rc));
    return rc;
}

int sxm_safety_lli_stop(void)
{
    int rc = SXM_E_OK;

    if (NULL != service)
    {
        rc = sxm_lli_stop(service->lli);
        if (SXM_E_OK == rc)
        {
            service = NULL;
        }
    }

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

#endif //SXM_USE_SAFETY
