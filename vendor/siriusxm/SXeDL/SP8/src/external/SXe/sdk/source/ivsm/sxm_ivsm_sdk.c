/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_ivsm_sdk.c
 * \author Sergey Kotov
 * \date 8/18/2015
 *
 * IVSM interface when using the SDK for low-level I/O
 *
 ******************************************************************************/

#define DEBUG_TAG "ivsm"

#include "sxm_ivsm_internal.h"

static IvsmService *service = NULL;

static void timeConfigurationCallback(void* pArg)
{
    UNUSED_VAR(pArg);

    /* Reset timer */
    sxm_lli_timer(service->lli, NULL, 0);

    DEBUG_LLI("Time is configured. "
              "Start processing of saved recipe data");

    /* Time is configured.
       Continue saved recipe processing.
       Current IVSM Message will stay unchanged if newStart is FALSE. */
    sxm_ivsm_protocol_process_saved_recipe();
}

SXMResultCode sxm_ivsm_lli_start(IvsmService *pService)
{
    SXMResultCode rc;

    if (NULL != service)
    {
        /* Already started */
        rc = SXM_E_STATE;
    }
    else
    {
        SXMTimerOptions timer_opt = { timeConfigurationCallback, 0 };
        service = pService;
        rc = (SXMResultCode)sxm_lli_start(&pService->ds, &pService->lli, NULL, &timer_opt);
        if (SXM_E_OK != rc)
        {
            service = NULL;
        }
    }

    CALLR_LLI("pService: %p (%s)", pService, sxm_sdk_format_result(rc));

    return rc;
}

SXMResultCode sxm_ivsm_lli_stop(void)
{
    SXMResultCode rc = SXM_E_OK;

    if (NULL != service)
    {
        rc = (SXMResultCode)sxm_lli_stop(service->lli);
        CALLR_LLI("%s", sxm_sdk_format_result(rc));
        if (SXM_E_OK == rc)
        {
            service = NULL;
        }
    }
    else
    {
        CALLR_LLI("%s", sxm_sdk_format_result(rc));
    }

    return rc;
}
