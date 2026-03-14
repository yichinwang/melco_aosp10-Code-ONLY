/************************************************************************
 *                                                                      *
 *            SXM_CUDS8_SDK.C                                           *
 *            ================                                          *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Cuds Interface when using the SDK for low-level I/O               *
 *                                                                      *
 ************************************************************************//** 
* \file sxm_cuds8_sdk.c
* \author SXM
* \date 04/17/2019
*
* Implementation of CUDS LLI
*
************************************************************************/
#include "sxm_build.h"

#define DEBUG_TAG "cuds"

#include "sxm_cuds8_internal.h"

static CudsService *service = NULL;

/***************************************************************************//**
 * Initialize CUDS LLI service.
 *
 * \param[in] pService pointer to the high level CUDS service structure
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_NOMEM Failed to allocate memory
 * \retval SXM_E_PIPE Failed open corresponded device
 * \retval SXM_E_THREAD Failed to create monitor thread
 * \retval SXM_E_RESOURCE Failed to initialize internal resources
 *
 ********************************************************************************/
INT32 sxm_cuds8_lli_start(CudsService *pService)
{
    int rc;

    service = pService;

    service->rfd.nslots = SXM_CUDS_RFD_MAX_COLLECTION;
    rc = sxm_lli_start(&service->ds, &service->lli, &service->rfd, NULL);
    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Stop CUDS LLI service.
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_BUSY   Service still running, could not be stopped
 * \retval SXM_E_FAULT  Error occurred 
 *
 ********************************************************************************/
INT32 sxm_cuds8_lli_stop(void)
{

    int rc;

    if (NULL == service)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        rc = sxm_lli_stop(service->lli);
    }

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Start CUDS RFD service.
 *
 * \param[in] rfd       pointer to RFD metadata
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_FAULT  Invalid pointer provided as input parameter
 * \retval SXM_E_BUSY   Service still running, could not be stopped
 * \retval SXM_E_NOENT  if RFD failed to start (e.g. RFD slot file issue)
 * \retval SXM_E_PIPE   Failed to initialize slot(s)
 * \retval SXM_E_NOMEM  if not enough memory to start RFD processing
 *
 ********************************************************************************/
INT32 sxm_cuds8_lli_rfd_start(SXMRfdMetadata *rfd)
 {

    int rc;

    if (NULL == service)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        rc = sxm_lli_rfd_start(service->lli, rfd);
    }

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Get the current status of the CUDS RFD service.
 *
 * \param[in] id        RFD collection slot to check
 * \param[out] rfd      pointer to RFD metadata structure where data will be copied
 *
 * \retval SXM_E_OK     Success
 * \retval SXM_E_FAULT  Invalid pointer provided as input parameter
 * \retval SXM_E_NOENT  Slot is not used
 *
 ********************************************************************************/
INT32 sxm_cuds8_lli_rfd_status(INT32 id, SXMRfdMetadata *rfd)
{
    int rc;

    if (NULL == service)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        rc = sxm_lli_rfd_status(service->lli, id, rfd);
    }

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * Add a CUDS RFD packet to a file being assembled.
 *
 * \param[in] packet    pointer to RFD collection packet to add
 * \param[out] pl       packet length
 *
 * \retval SXM_E_OK         Success
 * \retval SXM_E_FAULT      Invalid pointer provided as input parameter
 * \retval SXM_E_NOENT      Slot is not used
 * \retval SXM_E_ERROR      Cannot send packet for collection
 * \retval SXM_E_RESOURCE   Collection queue is full
 *
 ********************************************************************************/
INT32 sxm_cuds8_lli_rfd_add(byte *packet, int pl) {

    int rc;

    if (NULL == service)
    {
        rc = SXM_E_FAULT;
    }
    else
    {
        DEBUG_LLI("Adding RFD packet");
        rc = sxm_lli_rfd_add(service->lli, packet, pl);
        if (rc != SXM_E_OK)
        {
            ERROR_LLI("Failed to add RFD packet (%s)",
                      sxm_sdk_format_result(rc));
        }
    }

    return rc;
}


/*****************************************************************************//**
 *
 * This function removes selected RFD slot
 *
 * \param[in] id Data Service slot number [0 to SXM_CUDS_RFD_MAX_COLLECTION-1]
 *
 * \retval SXM_E_OK    Slot removed
 * \retval SXM_E_STATE Service is not started
 * \retval SXM_E_NOENT Selected RFD slot is not found
 *
********************************************************************************/
INT32 sxm_cuds8_lli_rfd_remove(int id)
{
    int rc;

    if (NULL == service) {
        rc = SXM_E_STATE;
    }
    else {
        rc = sxm_lli_rfd_remove(service->lli, id);
    }

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*****************************************************************************//**
 *
 * This function sends a message to the protocol thread.
 *
 * \param[in] pService  pointer to the CUDS service structure
 * \param[in] pData     pointer to the message data
 * \param[in] msgSize   size of the message (in bytes) pointed to by pData
 * \param[in] msgType   the type of message being sent (CUDS_REMOVE_UPDATE, FCADS_REMOVE_UPDATE)
 *
 * \retval SXM_E_OK         Slot removed
 * \retval SXM_E_STATE      Service is not started
 * \retval SXM_E_RESOURCE   Failed to place the message to the queue
 *
********************************************************************************/
INT32 sxm_cuds8_lli_send(CudsService *pService, void *pData, uint msgSize, CUDS_MSG_TYPE msgType)
{
    int rc;
    /* make sure the LLI is ready to accept the message */
    if ((service != NULL) && (pService != NULL)) {
        rc = sxm_lli_send_event(service->lli, pData, msgType, msgSize);
        if (rc != SXM_E_OK) {
            ERROR_LLI("Failed to send message, pData=%p, msgSize=%u, msgType=%d (%s)",
                      pData, msgSize, msgType, sxm_sdk_format_result(rc));
        }
    }
    else {
        rc = SXM_E_STATE;
    }
    return rc;
}
