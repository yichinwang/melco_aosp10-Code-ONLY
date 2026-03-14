/************************************************************************
 *
 *            SXM_APOGEE_SDK.C
 *            ================
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    Apogee Interface when using the SDK for low-level I/O
 *
 ************************************************************************/

#define DEBUG_TAG "apogee"

#include "sxm_apogee_internal.h"

static ApogeeService *service = NULL;

/*******************************************************************************
 *
 * Function    :  sxm_apogee_lli_start
 *
 * Description :  This function provides an interface to start the low level I/O.
 *
 * Parameters  :
 *          1  :  s - Pointer to the Apogee service memory.
 *
 * Returns     :  SXM_E_NOMEM =  Memory Allocation Failed
 *             :  SXM_E_PIPE = radio access error
 *             :  SXM_E_THREAD = os thread creation failure
 *             :  SXM_E_OK = monitoring started
 *
 * Note        :  Data in the service memory provides information such as the needed
 *             :  DSI's for the service.
 *
 ********************************************************************************/
int sxm_apogee_lli_start(ApogeeService* s) {
    int rc;

    service = s;

    s->rfd.rfd_options.nslots = SXM_APOGEE_RFD_MAX_COLLECTION;
    rc = sxm_lli_start(&service->ds, &service->lliHandle, &s->rfd.rfd_options, NULL);

    CALLR_LLI("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_lli_stop
 *
 * Description :  This function provides an interface to stop the low level I/O.
 *
 * Parameters  :
 *          1  :  s - Pointer to the Apogee service memory.
 *
 * Returns     :  SXM_E_OK = success
 *             :  SXM_E_INVAL = failed
 *
 * Note        :
 *
 ********************************************************************************/
int sxm_apogee_lli_stop(ApogeeService* s) {
    return sxm_lli_stop(s->lliHandle);
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_lli_set_filter
 *
 * Description :  This function sets DMI filters for the Apogee service.
 *
 * Parameters  :
 *          1  :  s - Pointer to the Apogee service memory.
 *          2  :  dsi - The DSI to add the filter for.
 *          3  :  dmi - The DMI to add.
 *          4  :  enable - Enable or disable the filter.
 *
 * Returns     :  SXM_E_OK = success
 *             :  SXM_E_INVAL = failed
 *
 * Note        :
 *
 ********************************************************************************/
int sxm_apogee_lli_set_filter(ApogeeService* s, int dsi, int dmi, int enable){

    if (enable)
        return sxm_lli_request(s->lliHandle, dsi, dmi);
    else
        return sxm_lli_remove(s->lliHandle, dsi, dmi);
}

/*****************************************************************************//**
 *
 * This function starts collection of RFD data for the SXM Apogee Traffic service
 *
 * \param[in] rfd Pointer to RFD file meta data.
 *
 * \retval SXM_E_OK    RFD started successfully
 * \retval SXM_E_FAULT NULL pointer parameter
 * \retval SXM_E_STATE Service is not started
 * \retval SXM_E_NOENT Selected RFD not found
 *
 ********************************************************************************/
int sxm_apogee_lli_rfd_start( SXMRfdMetadata *rfd ) 
{
    int rc;

    if (NULL == service) {
        rc = SXM_E_STATE;
    }
    else if (rfd == NULL) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = sxm_lli_rfd_start(service->lliHandle, rfd);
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
int sxm_apogee_lli_rfd_status(int id, SXMRfdMetadata *rfd)
{
    int rc;

    if (NULL == service) {
        rc = SXM_E_STATE;
    }
    else if (NULL == rfd) {
        rc = SXM_E_FAULT;
    }
    else {
        rc = sxm_lli_rfd_status(service->lliHandle, id, rfd);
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
int sxm_apogee_lli_rfd_remove(int id)
{
    int rc;

    if (NULL == service) {
        rc = SXM_E_STATE;
    }
    else {
        rc = sxm_lli_rfd_remove(service->lliHandle, id);
    }

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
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
int sxm_apogee_lli_rfd_add( byte *packet, int pl ) 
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
        rc = sxm_lli_rfd_add(service->lliHandle, packet, pl);
        if (rc != SXM_E_OK) {
            ERROR_LLI("Failed to add RFD packet (%s)", sxm_sdk_format_result(rc));
        }
    }

    return rc;
}
