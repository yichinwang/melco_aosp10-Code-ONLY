/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * 
 * \file sxm_wxalerts_sdk.c
 * \author Leslie French, Alexander Pylchagin
 * \date 8/20/2013
 *
 * Weather And Security Alerts Low-level interface
 *
 ******************************************************************************/

#define DEBUG_TAG "wxalerts"

#include "sxm_wxalerts_internal.h"

/** A pointer to the service structure for WxAlerts.
 */
static WxaService *service = NULL;

/***************************************************************************//**
 * This function starts the Low Level Interface (LLI) portion
 * of the SXM WxAlerts service.
 *
 * \param[in]  s  Pointer to the WxAlerts Service information.
 *
 * \retval  SXM_E_OK        LLI started successfully.
 * \retval  SXM_E_PIPE      Invalid service handle.
 * \retval  SXM_E_NOMEM     Memory could not be allocated.
 * \retval  SXM_E_THREAD    Failed due to error starting the pix thread.
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_lli_start(WxaService *s)
{
    SXMResultCode rc;

    service = s;

    service->rfd.rfd_options.callbacks.init = &sxm_wxa_update_start;
    service->rfd.rfd_options.callbacks.process = &sxm_wxa_update_process;
    service->rfd.rfd_options.callbacks.apply = &sxm_wxa_update_apply;
    service->rfd.rfd_options.nslots = SXM_WXALERTS_RFD_MAX_COLLECTION;

    rc = (SXMResultCode)sxm_lli_start(&service->ds, &service->lli, &service->rfd.rfd_options, NULL);
    if (rc != SXM_E_OK) {
        service = NULL;
    }
    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * This function stops the WxAlerts low level interface
 *
 * \retval  SXM_E_OK    LLI started successfully.
 * \retval  SXM_E_BUSY  Service is running, cannot be stopped.
 *
 ******************************************************************************/
SXMResultCode sxm_wxa_lli_stop(void)
{
    SXMResultCode rc = SXM_E_OK;

    DEBUG_LLI("");
    if (service != NULL) {

        rc = (SXMResultCode)sxm_lli_stop(service->lli);

        if (rc == SXM_E_OK) {
            service = NULL;
        }
    }
    return rc;
}
