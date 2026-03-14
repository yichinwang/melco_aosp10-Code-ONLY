/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * 
 * \file sxm_epg_sdk.c
 * \author Leslie French, Sergey Kotov
 * \date 8/20/2013
 *
 * EPG interface when using the SDK for low-level I/O
 *
 ******************************************************************************/
#include "sxm_build.h"

#if SXM_USE_EPG

#define DEBUG_TAG "epg"

#include "sxm_epg_internal.h"

static EpgService *service = NULL;

int sxm_epg_lli_start(EpgService *pService)
{
    int rc;

    if (NULL != service)
    {
        // Already started
        rc = SXM_E_STATE;
    }
    else
    {
        rc = sxm_lli_start(&pService->ds, &pService->lli, NULL, NULL);
        if (SXM_E_OK == rc)
        {
            service = pService;
        }
    }

    CALLR_LLI("pService: %p (%s)", pService, sxm_sdk_format_result(rc));

    return rc;
}

int sxm_epg_lli_stop(void)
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

    return rc;
}

#endif /* SXM_USE_EPG */
