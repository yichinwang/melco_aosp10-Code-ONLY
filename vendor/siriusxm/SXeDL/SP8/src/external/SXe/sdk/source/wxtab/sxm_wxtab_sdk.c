/************************************************************************
 *
 *            SXM_WXTAB_SDK.C
 *            =================
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc.
 *                                                 All Rights Reserved.
 *               Licensed Materials - Property of Sirius XM Radio, Inc.
 *
 *    Tabular Weather Low-level interface
 *
 ************************************************************************/

#define DEBUG_TAG "wxtab"

#include "sxm_wxtab_internal.h"

static WxTabService *service = NULL;

/*******************************************************************************
 *
 * Function    :  sxm_wxtab_lli_start
 *
 * Description :  Starts the service low level interface
 *
 * Parameters  :
 *          1  :  s = pointer to WxTabService
 *
 * Return      :  SXM_E_OK = success
 *             :  SXM_E_FAULT = failed
 *
 ********************************************************************************/
int sxm_wxtab_lli_start(WxTabService *s) {
    int rc;

    service = s;

        s->rfd.rfd_options.callbacks.init = &sxm_wxtab_update_start;
        s->rfd.rfd_options.callbacks.process = &sxm_wxtab_update_process;
        s->rfd.rfd_options.callbacks.apply = &sxm_wxtab_update_apply;
        s->rfd.rfd_options.nslots = SXM_WXTAB_RFD_MAX_COLLECTION;
    rc = sxm_lli_start(&service->ds, &service->lli, &s->rfd.rfd_options, NULL);
    if (rc != SXM_E_OK)
    {
        service = NULL;
    }

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_wxtab_lli_stop
 *
 * Description :  Stops the service low level interface
 *
 * Parameters  :
 *          1  :  NONE
 *
 * Return      :  SXM_E_OK = success
 *             :  SXM_E_FAULT = failed
 *
 ********************************************************************************/
int sxm_wxtab_lli_stop(void) {
    int rc = SXM_E_OK;

    if (NULL != service)
    {
        rc = sxm_lli_stop(service->lli);
        if (rc == SXM_E_OK)
        {
            service = NULL;
        }
    }

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}
