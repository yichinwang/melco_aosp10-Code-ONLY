/************************************************************************
 *                                                                      *
 *            SXM_V2V_CRL_PROTOCOL.C                                    *
 *            ======================                                    *
 *                                                                      *
 *            Copyright 2015 Sirius XM Radio, Inc.                      *
 *            All Rights Reserved.                                      *
 *            Licensed Materials - Property of Sirius XM Radio, Inc.    *
 *                                                                      *
 *                                                                      *
 *                                                                      *
 ************************************************************************//**
 * \file sxm_v2v_crl_protocol.c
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

static V2VCRLService *service = NULL;



/***************************************************************************//**
 * Handle an AU that contains the meta data for and RFD-delivered file.
 *
 * \param[in] pkt The bit buffer used to decode the packet (already decoded up to the CID)
 * \param[in] fp The packet itself
 *
  ********************************************************************************/
static void v2v_crl_meta(SXMBitBuff *pkt, SXMPacket *fp) {
    SXMRfdMetadata rfd;
    
    if  (service->meta_first == 1 && service->meta_crc == fp->crc) {
        DEBUG_PKT(": duplicate");
        return;
    }

    //Parse the bit buffer into rfd
    if  (sxm_rfd_parse(pkt, &rfd) != 0) {
        DEBUG_PKT(": rfd parse error");
        return;
    }

    DEBUG_PKT(": Starting to collect %s", rfd.name);
    if (sxm_v2v_crl_lli_rfd_start(&rfd) == SXM_E_OK) {
        service->meta_crc = fp->crc;
        service->meta_first = 1;
        service->collecting = 1;
        DEBUG_PKT(": collection started");
    } else {
        DEBUG_PKT(": Failed to start RFD");
    }
}

/***************************************************************************//**
 * Handle an AU.
 *
 * This function is called by the lli monitor thread when a complete AU has been
 * received.
 *
 * \param[in] pkt The bit buffer used to decode the packet
 * \param[in] packet A pointer to the 1st byte of the AU
 * \param[in] pl The length of the AU in bytes (including the CRC)
 * \param[in] dsuser Optional, not used here
 *
  ********************************************************************************/
void sxm_v2v_crl_complete_au(byte *packet, int pl, ptr dsuser) {
    SXMBitBuff bit_buff;
    SXMBitBuff *pkt = &bit_buff;
    SXMPacket fp;
    int pvn, cid;

    UNUSED_VAR(dsuser);

    ENTER_PKT("(packet=%p, packet_length=%d)", packet, pl);

    sxm_bitbuff_setup(pkt, packet, (uint)(pl-4));  //-4 to prevent decoding CRC


    fp.packet = packet;
    fp.pl = (uint)pl;

    if  (sxm_crc32_check(packet, (uint)pl, &fp.crc) == 0) {
        WARN_PKT("CRC check failed. AU CRC: 0x%X", fp.crc);
        LEAVE_PKT("");
        return;
    }

    if ((NEXT_TO(int, pvn, 4)) != 1) {
        LEAVE_PKT("(wrong protocol version number %d, expected 1)", pvn);
        return;
    }

    NEXT_TO(int, cid, 3); //decode carousel ID

    if (cid == 0) {
        //metadata about the file being transmitted via RFD
        v2v_crl_meta(pkt, &fp);
    } else if (cid == 1) {
        //A new block of RFD data
        if  (service->collecting) {
            DEBUG_PKT("adding to RFD");
            sxm_v2v_crl_lli_rfd_add(packet, pl);
        }
    } else {
        //Unexpected carousel ID
        ERROR_PKT("Unsupported Carousel ID: %d", cid);
    }
    LEAVE_PKT("(Cid = %d [%s])", cid, (cid==0) ? "RFD META DATA" : ((cid==1) ? "RFD DATA BLOCK" : "UNKNOWN CAROUSEL ID"));
}


void sxm_v2v_crl_protocol_start(V2VCRLService *ims) {
    service = ims;
}

void sxm_v2v_crl_protocol_stop() {
    service = NULL;
}

/*******************************************************************************
* This is the Service Message handler.
* This function runs once the message has come to via the service's monitor
* queue. Possible messages include:
*
* #V2V_CRL_RFD_DONE - this indicates an RFD collection has taken place and all
* related data have been released.
*
* \param[in] msgType message type
* \param[in] msgSize message size
* \param[in] pData   Pointer to message data.
*
********************************************************************************/
void sxm_v2v_crl_msg_hander(uint msgType, uint msgSize, void *pData) {
    UNUSED_VAR(msgSize);
    UNUSED_VAR(pData);

    if (msgType == V2V_CRL_RFD_DONE) {
        /* Move back to idle state */
        service->collecting = 0;
    }
    else {
        DEBUG_API("Unknown message %u", msgType);
    }
}

#endif

