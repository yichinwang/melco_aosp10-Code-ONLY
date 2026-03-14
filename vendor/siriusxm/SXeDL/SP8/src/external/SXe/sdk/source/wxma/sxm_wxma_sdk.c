/************************************************************************
 *                                                                      *
 *            SXM_WXMA_SDK.C                                            *
 *            ==============                                            *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Marine and Aviation Graphical Weather Low-level interface         *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "wxma"

#include "sxm_wxma_internal.h"

static WxMaService *service = NULL;

/*******************************************************************************
 *
 * Function    :  sxm_wxma_lli_start
 *
 * Description :  Start monitoring dsi(s) required for the
 *             :  marine graphical weather service
 *
 * Parameters  :
 *          1  :  ids = pointer to information about the data service
 *
 * Returns     :  SXM_E_NOMEM =  Memory Allocation Failed
 *             :  SXM_E_PIPE = radio access error
 *             :  SXM_E_THREAD = os thread creation failure
 *             :  SXM_E_OK = monitoring started
 *
 * Note        :
 *
 ********************************************************************************/

int sxm_wxma_lli_start(WxMaService *ids)
{
    service = ids;

    DEBUG_LLI("");
    return sxm_lli_start(&service->ds, &service->lli, NULL, NULL);
}


/*******************************************************************************
 *
 * Function    :  sxm_wxma_lli_stop
 *
 * Description :  Stop monitoring dsi(s) required for the
 *             :  marine graphical weather service
 *
 * Parameters  :  none
 *
 * Returns     :  SXM_E_FAULT = Invalid internal handle
 *             :  SXM_E_BUSY = Invalid thread specified
 *             :  SXM_E_THREAD = os thread creation failure
 *             :  SXM_E_NOENT = Internal thread not found
 *             :  SXM_E_OK = monitoring stopped
 *
 * Note        :
 *
 ********************************************************************************/

int sxm_wxma_lli_stop(void)
{
    DEBUG_LLI("");
    return sxm_lli_stop(service->lli);
}
