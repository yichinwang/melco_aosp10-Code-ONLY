/************************************************************************
 *                                                                      *
 *            SXM_WXAGW_SDK.C                                           *
 *            =================                                         *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Automotive Graphical Weather Low-level interface                  *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "wxagw"

#include "sxm_wxagw_internal.h"

static WxAgwService *service = NULL;

/*******************************************************************************
 *
 * Function    :  sxm_wxagw_lli_start
 *
 * Description :  Start monitoring dsi(s) required for the 
 *             :  automotive graphical weather service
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

int sxm_wxagw_lli_start(WxAgwService *ids)
{    
    service = ids;

    //start decoding the service
    DEBUG_LLI("");
    return sxm_lli_start(&service->ds, &service->lli, NULL, NULL);
}

/*******************************************************************************
 *
 * Function    :  sxm_wxagw_lli_stop
 *
 * Description :  Stop monitoring dsi(s) required for the
 *             :  automotive graphical weather service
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

int sxm_wxagw_lli_stop(void)
{
    //stop decoding the service
    DEBUG_LLI("");
    return sxm_lli_stop(service->lli);
}
