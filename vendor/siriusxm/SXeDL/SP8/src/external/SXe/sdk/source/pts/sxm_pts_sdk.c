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
#include <sxm_build.h>

#if SXM_USE_FISHMAP
#define DEBUG_TAG "pts"

#include "sxm_pts_internal.h"

/*******************************************************************************
 *
 * Function    :  sxm_pts_lli_start
 *
 * Description :  Start monitoring dsi(s) required for the
 *             :  pts service
 *
 * Parameters  :
 *          1  :  service = Specific instance of pts cervice
 *
 * Returns     :  SXM_E_NOMEM =  Memory Allocation Failed
 *             :  SXM_E_PIPE = radio access error
 *             :  SXM_E_THREAD = os thread creation failure
 *             :  SXM_E_OK = monitoring started
 *
 * Note        :
 *
 ********************************************************************************/

int sxm_pts_lli_start(PTSService *service)
{
    DEBUG_LLI("");
    return sxm_lli_start(&service->ds, &service->lli, NULL, NULL);
}


/*******************************************************************************
 *
 * Function    :  sxm_pts_lli_stop
 *
 * Description :  Stop monitoring dsi(s) required for the
 *             :  pts service
 *
 * Parameters  :  
 *          1  :  service = Specific instance of pts cervice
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

int sxm_pts_lli_stop(PTSService *service)
{
    DEBUG_LLI("");
    return sxm_lli_stop(service->lli);
}

#endif
