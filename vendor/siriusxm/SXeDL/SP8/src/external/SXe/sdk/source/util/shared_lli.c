/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
*
* \file shared_lli.c
* \author(s) Leslie French
* \date 8/20/2013
* \brief Implementation of the common Low-level-interface API
*    for components using the SDK directly
*
* \details Core implementation of RFD.
* 
* The SMS and SDK lli store the structures needed for
* rfd differently.  These functions do all the work.
*
* The individual lli get the common structures then call these functions.
*
* \note This implementation supports any number of parallel collections per service
*
*******************************************************************************/

#define DEBUG_TAG "shared_lli"

#include <sxm_build.h>
#include <sxm_sdk.h>
#include <util/sxm_common_internal.h>
#include <util/lli.h>

/*****************************************************************************//**
 * Initializes a service's RFD data structure.
 * 
 * \param[in,out] rfds the service's RFD data structure to be initialized
 * \param[in] ds    the service's data service structure from which some
 *                  initialization data is read
 * \param[in] callbacks callbacks for RFD 
 *
 * \retval SXM_E_OK         On success
 * \retval SXM_E_NOENT      If RFD failed to start (e.g. RFD slot file issue)
 * \retval SXM_E_ERROR      Failed to initialize service update 
 * \retval SXM_E_RESOURCE   Collection queue is full
 * \retval SXM_E_NOMEM      Not enough memory to initialize service update
 *
 ********************************************************************************/
int sxm_lli_core_rfd_init(SXMRfdService* rfds, const SXMDataService* ds,
    const SXMRfdOptions *options) {
    int rc = SXM_E_OK;

    if (sxm_rfd_init() != SXM_E_OK)
    {
        return SXM_E_NOENT;
    }

    strcpy(rfds->service, ds->service);
    rfds->carsize = ds->carsize;
    rfds->collected = ds->collected;
    rfds->rfd_done = ds->rfd_done;
    rfds->pArg = ds->pArg;

    if (options != NULL) {
        rfds->options = *options;
        if (rfds->options.nslots == 0) {
            rfds->options.nslots = SXM_RFD_MAX_COLLECTION;
        }
    }
    else {
        rfds->options.nslots = SXM_RFD_MAX_COLLECTION;
    }

    rfds->slots = (SXMRfdServiceSlot*)sxe_calloc(1,
        sizeof(SXMRfdServiceSlot) * rfds->options.nslots + ds->maxau);
    if (rfds->slots == NULL) {
        return SXM_E_NOMEM;
    }

    rfds->packet = (byte*)(rfds->slots + rfds->options.nslots);

    (void)sxm_rfd_find_all(rfds);

    rc = sxm_result_from_pal_result(sxm_sem_init(&rfds->semvar, 1));
    if (rc != SXM_E_OK) {
        sxe_free(rfds->slots);
        return SXM_E_ERROR;
    }

    rc = sxm_result_from_pal_result(sxm_sem_init(&rfds->procsemvar, 1));
    if (rc != SXM_E_OK) {
        (void)sxm_sem_destroy(&rfds->semvar);
        sxe_free(rfds->slots);
        return SXM_E_ERROR;
    }

    rfds->going = 1;

    return SXM_E_OK;
}

/*****************************************************************************//**
 * Opens RFD segment for reading providing file handle
 *
 * \param[in] rfds a pointer the service's RFD data structure
 * \param[in] meta a pointer to RFD file meta data.
 * \param[in] frag RFD file fragment.
 *
 * \return file handle to the RFD file or \c NULL in case of error
 *
 ********************************************************************************/
SXM_FILE *sxm_lli_core_rfd_open(SXMRfdService* rfds, SXMRfdMetadata* meta, int frag) {
    char name[32];
    uint i;

    for (i = 0; i < rfds->options.nslots; i++)
    {
        if (rfds->slots[i].fid == meta->fragment[frag].id)
        {
            sxm_sprintf(name, "block%02d", rfds->slots[i].slot);
            return sxm_file_open('T', SXM_RFD_SERVICE_NAME, name, "rb");
        }
    }
    return NULL;
}

/*****************************************************************************//**
 * Returns status of service's RFD slot
 * 
 * \param[in]  rfds   The service's RFD data structure
 * \param[in]  id     The service's slot number
 * \param[out] meta   Metadata structure pointer where slot metadata have to be
 *                    copied to. Could be NULL if metadata is not needed.
 *
 * \retval SXM_E_OK     If slot is busy
 * \retval SXM_E_NOENT  If slot is not used
 *
 ********************************************************************************/
int sxm_lli_core_rfd_status(SXMRfdService *rfds, uint id, SXMRfdMetadata *meta)
{
    int rc = (((id < rfds->options.nslots) && (rfds->slots[id].fid)) ? SXM_E_OK : SXM_E_NOENT);

    if ((rc == SXM_E_OK) && meta)
        *meta = *sxm_rfd_extract_meta(rfds->slots[id].slot);

    return rc;
}

/*****************************************************************************//**
 * Returns permil complete (like percent complete but from 0 to 1000) for an RFD
 * fragment.
 * 
 * Indicates how many of the needed blocks have been received for an RFD fragment. 
 * Keep in mind that there are error cases which allow the permil complete to
 * go backwards. It can even get up to 1000 and then drop to -1 or 0.
 *
 * A -1 value means that the permil complete is unknown. Data blocks may 
 * or may not have been received (e.g. on a previous power cycle) but we don't 
 * know yet how many.
 * 
 * \param[in]  rfds            The service's RFD data structure
 * \param[in]  slotIndex       The service's slot number [0 to options.nslots-1]
 * \param[out] permilComplete  a value from 0 to 1000 if permil complete is known, 
                               -1 if permil complete is unknown
 *
 * \retval SXM_E_OK     Success, permilComplete now contains a value from -1 to 1000
 * \retval SXM_E_INVAL  If \p slotIndex is not valid
 * \retval SXM_E_FAULT  If \p permilComplete is NULL
 * \retval SXM_E_NOENT  If slot is not in use (empty slot)
 *
 ********************************************************************************/
int sxm_lli_core_rfd_permil_complete(SXMRfdService *rfds, uint slotIndex, int *permilComplete)
{
    
    int rc;
    
    if (slotIndex >= rfds->options.nslots) {
        //slot index exceeds the slot array
        rc = SXM_E_INVAL;
    } else if(permilComplete == NULL) {
        rc = SXM_E_FAULT;
    } else if(rfds->slots[slotIndex].fid == 0) {
        //fragment ID of 0 is invalid, slot isn't in use
        rc = SXM_E_NOENT;
    } else {
        *permilComplete = sxm_rfd_extract_permil_complete(rfds->slots[slotIndex].slot);
        rc = SXM_E_OK;
    }

    return rc;
}

/*****************************************************************************//**
 * This function changes service's RFD slot state from busy to not used
 * 
 * \param[in]  rfds   the service's RFD data structure
 * \param[in]  id     the service's slot number
 *
 * \retval SXM_E_OK     on success
 * \retval SXM_E_INVAL  invalid slot ID
 *
 ********************************************************************************/
int sxm_lli_core_rfd_remove(SXMRfdService *rfds, uint id)
{
    int rc = (id < rfds->options.nslots) ? sxm_rfd_remove(rfds->slots[id].slot) : SXM_E_INVAL;

    if (rc == SXM_E_OK)
        rfds->slots[id].fid = 0;

    return rc;
}

/*****************************************************************************//**
 * Start RFD collection
 *
 * \param[in] rfds a pointer the service's RFD data structure
 * \param[in] ds a pointer to Data Service structure.
 * \param[in] meta a pointer to RFD file meta data.
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_NOENT if RFD failed to start (e.g. RFD slot file issue)
 * \retval SXM_E_PIPE  Failed to initialize slot(s)
 * \retval SXM_E_NOMEM if not enough memory to start RFD processing
 *
 ********************************************************************************/
int sxm_lli_core_rfd_start(SXMRfdService* rfds, SXMDataService* ds, SXMRfdMetadata* meta)
{
    int f;
    uint i, slot;
    int rc;

    //  check each fragment in the file
    for  (f = 0; f < meta->nfrags; f++) {
        for  (i = 0; i < rfds->options.nslots; i++) 
            if  (rfds->slots[i].fid == meta->fragment[f].id)
                break;

        if (i != rfds->options.nslots) 
            continue;   //  already collecting this one

        rc = sxm_rfd_find_new(meta, ds->service, f, &slot);
        if (rc != SXM_E_OK) {
            return rc;
        }

        for  (i = 0; i < rfds->options.nslots; i++) 
            if  (rfds->slots[i].fid == 0) {
                rfds->slots[i].state = 0;
                rfds->slots[i].slot = slot;
                rfds->slots[i].fid = meta->fragment[f].id;
                break;
            }

        if (i == rfds->options.nslots) {
            PLOG_UPD("%s: No free collection slots", ds->service);
            sxm_rfd_remove(slot);
            return SXM_E_NOENT;
        }
    }

    return SXM_E_OK;
}

/*****************************************************************************//**
 * This function adds data to an RFD.
 *
 * \param[in] rfds a pointer the service's RFD data structure
 * \param[in] packet Pointer to the data packet to add to the RFD.
 * \param[in] pl Data packet length in bytes.
 *
 * \retval SXM_E_OK         Sent packet for collection successfully 
 *                              or packet ignored
 * \retval SXM_E_ERROR      Cannot send packet for collection
 * \retval SXM_E_RESOURCE   Collection queue is full
 *   
 ********************************************************************************/
int sxm_lli_core_rfd_add(SXMRfdService *rfds, byte *packet, int pl)
{
    int rc;

    // trying to lock semaphore, if its locked packet is skipped
    rc = sxm_result_from_pal_result(sxm_sem_trywait(&rfds->semvar));
    if (rc == SXM_E_OK) {
        memcpy(rfds->packet, packet, (size_t)pl);
        rfds->pl = pl;
        rc = sxm_rfd_collect(rfds);
    } else if (rc == SXM_E_TIMEOUT)
        rc = SXM_E_OK;
    else
        rc = SXM_E_ERROR;

    return rc;
}

/*****************************************************************************//**
 * Deinitialize RFD service part
 *
 * \param[in] rfds a pointer the service's RFD data structure
 *
 ********************************************************************************/
void sxm_lli_core_rfd_stop(SXMRfdService *rfds)
{
    if (rfds->going) {
        int rc = sxm_rfd_stop_processing(rfds);

        if (rc == SXM_E_OK) {
            rc = sxm_sem_wait(&rfds->semvar);
            if (rc != SXM_EPAL_OK) {
                PLOG_UPD("%s: failed to wait for semaphore (rc=%d)",
                    rfds->service, rc);
            }

            sxm_rfd_service_stop(rfds);
            rfds->going = 0;
            rc = sxm_sem_destroy(&rfds->semvar);
            if (rc != SXM_EPAL_OK) {
                PLOG_UPD("%s: failed to destroy semaphore (rc=%d)",
                    rfds->service, rc);
            }
            rc = sxm_sem_destroy(&rfds->procsemvar);
            if (rc != SXM_EPAL_OK) {
                PLOG_UPD("%s: failed to destroy processing semaphore (rc=%d)",
                    rfds->service, rc);
            }
        }
        else {
            /* in case if RFD service already stopped, 
               exit without any messages */
            rfds->going = 0;
            (void)sxm_sem_destroy(&rfds->semvar);
            (void)sxm_sem_destroy(&rfds->procsemvar);
        }
        sxe_free(rfds->slots);
    }
}
