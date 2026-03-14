
/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*****************************************************************************//**
 * \file sxm_audio8_ca.c
 * $Author(s):     Eugene Lopatukhin/Sergei Morenkov/Victor Abreu $
 * \date 04/7/2017
 *
 * Implementation of the SiriusXM SDK GEN8 audio conditional access API's.
 ********************************************************************************/


#include "sxm_build.h"

#define DEBUG_TAG "audio8"

#if (SXM_USE_GEN8)
#include "sxm_audio8_internal.h"
#include "sxm_audio8.h"
#include "sxm_gmd.h"
#include <gmd/sxm_gmd_internal.h>


/*******************************************************************************//**
*
* \brief Set conditional access container 
*
* \param[in] numBytes  number of bytes of conditinal access container
* \param[in] pData     pointer to conditinal access container
* \param[in] pCaError  pointer to error object which is valid only if SXM_E_ERROR is returned
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not running or sxi8 service not running
* \retval SXM_E_FAULT  null argument provided
* \retval SXM_E_INVAL  parameter is invalid.
* \retval SXM_E_ERROR  returned error for data sent.
*******************************************************************************/
SXESDK_API INT32 sxm_audio_ca_container_set(UINT16 numBytes, UINT8 *pData, SXMAudioCaContainerErrorObject *pCaError) {
    INT32 rc, rc1;
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();


    LOCK(*apimutex);
    ENTER_API("(numBytes: %d pData: %p pCaError: %p)", numBytes, pData, pCaError);

    if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
        rc = SXM_E_STATE;
    } else if (pCaError == NULL) {
        rc = SXM_E_FAULT;
    } else {

        rc = sxm_sxi8_ca_container_dispatch(numBytes, pData);

        switch (rc) {
            case SXM_E_OK:
            default:
                break;
            case SXM_E_ERROR:
                if ((rc1 = sxm_sxi8_ca_container_error_response_extract(pCaError)) != SXM_E_OK) {
                    rc = rc1;
                }
                break;
        }
    }
    LEAVE_API("(): %d", rc);
    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
*
* \brief Get authorization pellet
*
* \param[in] pAuthPellet        pointer to auth pelled object which is valid only if SXM_E_OK is returned
* \param[in] pAuthPelletError   pointer to auth pelled error object which is valid only if SXM_E_ERROR is returned
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not running or sxi8 service not running
* \retval SXM_E_FAULT  null argument provided
* \retval SXM_E_ERROR  error getting pellet
*******************************************************************************/
SXESDK_API INT32 sxm_audio_auth_pellet_get(SXMAudioAuthPelletObject *pAuthPellet, SXMAudioAuthPelletErrorObject *pAuthPelletError) {
    INT32 rc,rc1; 
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();


    LOCK(*apimutex);
    ENTER_API("");

    if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
        rc = SXM_E_STATE;
    } else if ((pAuthPellet == NULL) || (pAuthPelletError == NULL)) {
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_sxi8_authorization_pellet_dispatch();

        switch (rc) {
            case SXM_E_OK:
                if ((rc1 = sxm_sxi8_auth_pellet_response_extract(pAuthPellet)) != SXM_E_OK) {
                    rc =  rc1;
                }
                break;
            case SXM_E_ERROR:
                if ((rc1 = sxm_sxi8_auth_pellet_error_response_extract(pAuthPelletError)) != SXM_E_OK) {
                    rc = rc1;
                }
                break;
            default:
                break;
        }
    }

    LEAVE_API("(): %d", rc);
    UNLOCK(*apimutex);

    return rc;
}

/*******************************************************************************//**
*
* \brief ip device authentication get
*
* \param[in] pChallengeRequest  pointer to challenge request data
* \param[in] pIpDevAuth         pointer to ip dev authenticatin object which is valid only if SXM_E_OK is returned
* \param[in] pIpDevAuthError    pointer to ip dev authentication object which is valid only if SXM_E_ERROR is returned
*
* \retval SXM_E_OK     success
* \retval SXM_E_STATE  audio service is not running or sxi8 service not running
* \retval SXM_E_FAULT  null argument provided
* \retval SXM_E_ERROR  module returned error response.
*******************************************************************************/
SXESDK_API INT32 sxm_audio_ip_device_auth_get(UINT8 pChallengeRequest[SXM_AUDIO_CHALLENGE_REQUEST_LEN], SXMAudioIpDeviceAuthObject *pIpDevAuth, SXMAudioIpDeviceAuthErrorObject *pIpDevAuthError) {
    INT32 rc, rc1;  
    Audio8Service *service = get_audio8_service_object();
    SXMMutex_t *apimutex = get_audio8_service_api_mutex();

    
    LOCK(*apimutex);
    ENTER_API("(pError: %p)", pChallengeRequest);

    if (IS_AUDIO_SERVICE_RUNNING_OK() == FALSE) {
        rc = SXM_E_STATE;
    } else if ((pIpDevAuth == NULL) || (pIpDevAuthError == NULL)) {
        rc = SXM_E_FAULT;
    } else {
        rc = sxm_sxi8_ip_device_authentication_dispatch(pChallengeRequest);

        switch (rc) {
            case SXM_E_OK:
                if ((rc1 = sxm_sxi8_ip_device_auth_response_extract(pIpDevAuth)) != SXM_E_OK) {
                    rc = rc1;
                }
                break;
            case SXM_E_ERROR:
                if ((rc1 = sxm_sxi8_ip_device_auth_error_response_extract(pIpDevAuthError)) != SXM_E_OK) {
                    rc = rc1;
                }
                break;
            default:
                break;
        }
    }

    LEAVE_API("(): %d", rc);
    UNLOCK(*apimutex);

    return rc;
}

#endif /* SXM_USE_GEN8 */

