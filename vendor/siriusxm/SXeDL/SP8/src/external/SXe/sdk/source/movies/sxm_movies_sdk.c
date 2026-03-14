/************************************************************************
 *                                                                      *
 *            SXM_MOVIES_SDK.C                                          *
 *            ================                                          *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Movie Times Data Service Low-level interface                      *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "movies"

#include "sxm_movies_internal.h"

static MovieService *service = NULL;

/*******************************************************************************
 *
 * Function    :  sxm_movies_lli_start
 *
 * Description :  Start monitoring dsi(s) required for the 
 *                SXM Movie Times service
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
int sxm_movies_lli_start( MovieService *ids )
{
    int rc;

    service = ids;

        service->rfd.rfd_options.callbacks.init = &sxm_movies_update_start;
        service->rfd.rfd_options.callbacks.process = &sxm_movies_update_process;
        service->rfd.rfd_options.callbacks.apply = &sxm_movies_update_apply;
        service->rfd.rfd_options.nslots = SXM_MOVIES_RFD_MAX_COLLECTION;
    rc = sxm_lli_start(&service->ds, &service->lli, &service->rfd.rfd_options, NULL);

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_movies_lli_stop
 *
 * Description :  Stop monitoring dsi(s) required for the
 *                SXM Movie Times service
 *
 * Parameters  :  none
 *
 * Returns     :  SXM_E_FAULT = Invalid internal handle
 *             :  SXM_E_BUSY = Invalid thread specified
 *             :  SXM_E_THREAD = os thread creation failure
 *             :  SXN_E_NOENT = Internal thread not found (eq to SXM_E_ERROR)
 *             :  SXM_E_OK = monitoring stopped
 *             :  SXM_E_STATE = service not started
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_movies_lli_stop()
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

/*****************************************************************************//**
 *
 * This function starts collection of RFD data for the SXM Movie Times service
 *
 * \param[in] rfd Pointer to RFD file meta data.
 *
 * \retval SXM_E_OK    RFD started successfully
 * \retval SXM_E_FAULT NULL pointer parameter
 * \retval SXM_E_STATE Service is not started
 * \retval SXM_E_NOENT Selected RFD not found
 *
 ********************************************************************************/
int sxm_movies_lli_rfd_start( SXMRfdMetadata *rfd ) 
{
    int rc;

    if (NULL == service) {
        rc = SXM_E_STATE;
    }
    else if (NULL == rfd) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = sxm_lli_rfd_start(service->lli, rfd);
    }

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*****************************************************************************//**
 *
 * This function returns RFD subsystem status
 *
 * \param[in] id  Data Service slot number [0 to SXM_RFD_MAX_COLLECTION-1]
 * \param[in] rfd Pointer to RFD file meta data
 *
 * \retval SXM_E_OK    RFD metadata is retrieved
 * \retval SXM_E_FAULT NULL pointer parameter
 * \retval SXM_E_STATE Service is not started
 * \retval SXM_E_NOENT Selected RFD slot is not found
 *
 ********************************************************************************/
int sxm_movies_lli_rfd_status(int id, SXMRfdMetadata *rfd)
{
    int rc;

    if (NULL == service) {
        rc = SXM_E_STATE;
    }
    else {
        rc = sxm_lli_rfd_status(service->lli, id, rfd);
    }

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*****************************************************************************//**
 *
 * This function removes selected RFD slot
 *
 * \param[in] id Data Service slot number [0 to SXM_RFD_MAX_COLLECTION-1]
 *
 * \retval SXM_E_OK    Slot removed
 * \retval SXM_E_STATE Service is not started
 * \retval SXM_E_NOENT Selected RFD slot is not found
 *
 ********************************************************************************/
int sxm_movies_lli_rfd_remove(int id)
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

/*******************************************************************************
*
* Adds data to an RFD
*
* \param[in] packet Pointer to the data packet to add to the RFD.
* \param[in] pl     Starting place in the packet for the data to add.
*
* \retval SXM_E_OK       Data added successfully
* \retval SXM_E_STATE    Service is not started
* \retval SXM_E_FAULT    NULL pointer parameter
* \retval SXM_E_ERROR    Cannot send packet for collection
* \retval SXM_E_RESOURCE Collection queue is full
*
********************************************************************************/
int sxm_movies_lli_rfd_add( byte *packet, int pl )
{
    int rc;

    if (NULL == service) {
        rc = SXM_E_STATE;
    }
    else if (NULL == packet) {
        rc = SXM_E_FAULT;
    }
    else {
        DEBUG_LLI("Adding RFD packet");
        rc = sxm_lli_rfd_add(service->lli, packet, pl);
        if (rc != SXM_E_OK) {
            ERROR_LLI("Failed to add RFD packet (rc=%d)", rc);
        }
    }

    return rc;
}
