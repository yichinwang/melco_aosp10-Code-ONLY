/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * 
 * \file sxm_platform.c
 * \author Tim O'Connell
 * \date 11/26/2013
 * \brief  Prevents name collisions on build environment level:
 *
 * \details Prevents name collisions  by adding a thin shim around certain
 * platform calls. Without these, we'd need to, for example, include Windows.h
 * in various headers / files, which would result in naming collisions with things
 * like SetServiceState, DMI, etc.
 *
 ************************************************************************/
#include <sxm_build.h>

#ifndef SDKFILES_STANDALONE_BUILD

#include <sxm_common.h>
#include <util/sxm_platform_internal.h>

/** Function does convertion from the PAL error codes into the SXe own
 * for using convinience
 * \param[in] code the error code in \ref SXMPALResultCode
 * \return corresponding SXe result code
 */
SXMResultCode sxm_result_from_pal_result(SXMPALResultCode code) {
    SXMResultCode rc;
    switch (code) {
        case SXM_EPAL_OK:
            rc = SXM_E_OK;
            break;
        case SXM_EPAL_FAULT:
            rc = SXM_E_FAULT;
            break;
        case SXM_EPAL_RESOURCE:
            rc = SXM_E_RESOURCE;
            break;
        case SXM_EPAL_NOMEM:
            rc = SXM_E_NOMEM;
            break;
        case SXM_EPAL_TIMEOUT:
            rc = SXM_E_TIMEOUT;
            break;
        case SXM_EPAL_UNSUPPORTED:
            rc = SXM_E_UNSUPPORTED;
            break;
        default:
            rc = SXM_E_ERROR;
            break; 
    }
    return rc;
}

#endif /* SDKFILES_STANDALONE_BUILD */
