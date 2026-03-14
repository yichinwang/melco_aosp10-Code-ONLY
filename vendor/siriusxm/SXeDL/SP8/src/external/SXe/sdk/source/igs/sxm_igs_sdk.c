/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
*
*   $Workfile:      sxm_igs_sdk.c $
*   $Author(s):     Leslie French $
*   $Creation Date: 12/16/2013 $
*
*   DESCRIPTION
*
*
*	Image Graphics Low-Level interface

********************************************************************************/

#define DEBUG_TAG "igs"

#include "sxm_igs_internal.h"

static IgService *service = NULL;

/*******************************************************************************
 *
 * Function    :  igs_lli_start
 *
 * Description :  Starts the channel graphics low level interface
 *
 * Parameters  :
 *          1  :  ids = pointer to IgService object
 *
 * Return      :  SXM_E_OK = success
 *             :  SXM_E_INVAL = failed
 *
 ********************************************************************************/
int sxm_igs_lli_start(IgService *ids) {

    int err;
    service = ids;

    err = sxm_lli_start(&service->ds, &service->lli, NULL, NULL);

    CALLR_LLI("%s", sxm_sdk_format_result(err));
    return err;
}

/*******************************************************************************
 *
 * Function    :  igs_lli_stop
 *
 * Description :  Stops the channel graphics low level interface
 *
 * Parameters  :
 *          1  :  NONE
 *
 * Return      :  SXM_E_OK = success
 *             :  SXM_E_INVAL = failed
 *
 ********************************************************************************/
int sxm_igs_lli_stop(void) {

    int err;

    err =  sxm_lli_stop(service->lli);

    CALLR_LLI("%s", sxm_sdk_format_result(err));
    return err;
}
