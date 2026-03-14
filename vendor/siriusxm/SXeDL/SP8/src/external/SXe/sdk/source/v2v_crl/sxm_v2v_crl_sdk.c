/************************************************************************
 *                                                                      *
 *            SXM_V2V_CRL_SDK.C                                         *
 *            =================                                         *
 *                                                                      *
 *            Copyright 2015 Sirius XM Radio, Inc.                      *
 *            All Rights Reserved.                                      *
 *            Licensed Materials - Property of Sirius XM Radio, Inc.    *
 *                                                                      *
 *                                                                      *
 *                                                                      *
 ************************************************************************//**
 * \file sxm_v2v_crl_sdk.c
 * \author David Hayes (Adapted from SOTA code by Leslie French)
 * \date August 31, 2015
 *
 * Uses the SOTA data service to receive the current V2V Certificate
 * Revocation List (CRL)
 ************************************************************************/

#include <sxm_build.h>

#if SXM_USE_V2V

#define DEBUG_TAG "v2v_ctrl"

#include "sxm_v2v_crl_internal.h"
#include "sxm_common.h"

static V2VCRLService *service = NULL;

int sxm_v2v_crl_lli_start(V2VCRLService *fds) {
    int rc;

    service = fds;

    service->rfd_options.nslots = SXM_RFD_MAX_COLLECTION;
    rc = sxm_lli_start(&service->ds, &service->lli, &service->rfd_options, NULL);

    CALLR_LLI("%s", sxm_sdk_format_result(rc));
    return rc;
}


int sxm_v2v_crl_lli_rfd_start(SXMRfdMetadata *rfd) {
    int slotIndex;
    SXMRfdMetadata meta;

    if (service == NULL) {
        return SXM_E_STATE;
    }
    else if (rfd == NULL) {
        return SXM_E_FAULT;
    }
    CALLR_LLI("()");
    
    //Clean up any pending RFD fragment collections that aren't associated with the new one
    //The V2V CRL service only collects the most recent CRL.
    for (slotIndex = 0; slotIndex < (int)service->rfd_options.nslots; slotIndex++) {
        if (SXM_E_OK == sxm_lli_rfd_status(service->lli, slotIndex, &meta)) {
            if (!strequ(meta.name, rfd->name)) {
                //file name isn't the same, delete it
                sxm_lli_rfd_remove(service->lli, slotIndex);
            }
        }
    }

    return sxm_lli_rfd_start(service->lli, rfd);
}

int sxm_v2v_crl_lli_rfd_add(byte *packet, int pl) {
    if (service == NULL) {
        return SXM_E_STATE;
    }
    else if (packet == NULL) {
        return SXM_E_FAULT;
    }
    DEBUG_LLI("Adding RFD packet");
    return sxm_lli_rfd_add(service->lli, packet, pl);
}

int sxm_v2v_crl_lli_rfd_permil_complete(int* permilComplete) {
    int slotIndex;
    int newValue, bestValue;

    if (service == NULL) {
        return SXM_E_STATE;
    }
    else if (permilComplete == NULL) {
        return SXM_E_FAULT;
    }

    bestValue = -1;
    if (service->collecting) {
        for(slotIndex = 0; slotIndex < (int)service->rfd_options.nslots; slotIndex++) {
            if (SXM_E_OK == sxm_lli_rfd_permil_complete(service->lli, slotIndex, &newValue)
                && newValue > bestValue) {
                    bestValue = newValue;
            }
        }
    }
    *permilComplete = bestValue;
    return SXM_E_OK;
}


SXM_FILE *sxm_v2v_crl_lli_rfd_open(SXMRfdMetadata *rfd, int frag) {
    if (!service)
        return NULL;
    return sxm_lli_rfd_open(service->lli, rfd, frag);
}


#endif


