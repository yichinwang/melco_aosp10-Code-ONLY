/* **********************************************************************
 *                                                                      *
 *            SXM_V2V_PROTOCOL.C                                        *
 *            =====================                                     *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Implementation of the bitstream decoder for V2V                   *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>
          
#if SXM_USE_V2V

#define DEBUG_TAG "v2v"

#include "sxm_v2v_internal.h"

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API uint v2v_packets = 0;  //The number of complete Access Units received
SXESDK_API uint v2v_bytes = 0;    //The number of bytes received via Access Units
#endif //#ifdef SXM_DEBUG_PKT_METRICS

/* **********************************************************************
 *                                                                      *
 *            Collection Layer                                          *
 *            ================                                          *
 *                                                                      *
 ************************************************************************/

/*!
 * Resets the structure that holds a collected bundle set and frees
 * any memory that it may have allocated.
 * @warning You must have a lock on the v2v_service_mutex when calling this function
 * @warning service must be non-null when calling this function
 */
static void resetCollected(void) {
    bundle_t *pBun, *pBunEnd; //for traversing the bundle array
    bundle_t *pBundleArray = v2v_service->collectedSet.bundles;

    //Reset it first
    v2v_service->collectedSet.bundles = NULL;
    v2v_service->currentExtraction.handle = 0; //cancel any extraction that may have been occuring

    //free the memory it used (if any)
    if (pBundleArray != NULL) {
        pBunEnd = pBundleArray + v2v_service->collectedSet.bundle_count;
        for (pBun = pBundleArray; pBun < pBunEnd; pBun++) {
            sxe_free(pBun->bundle);
        }
        sxe_free(pBundleArray);
    }
}

/*!
 * Resets the structure that tracks a bundle set under collection and
 * frees any memory that it may have allocated.
 * @warning You must have a lock on the v2v_service_mutex when calling this function
 * @warning service must be non-null when calling this function
 */
static void resetCollecting(void) {
    bundleInfo_t *pBunInfo, *pBunInfoEnd;
    bundleAU_t *pAU, *pAUEnd;
    bundleInfo_t *pBunInfoArray = v2v_service->collectorInfo.bundleInfoArray;

    //reset it first
    v2v_service->collectorInfo.bundleInfoArray = NULL;

    //free the memory it used (if any)
    if (pBunInfoArray != NULL) {
        pBunInfoEnd = pBunInfoArray + v2v_service->collectorInfo.bundlesExpected;
        for (pBunInfo = pBunInfoArray; pBunInfo < pBunInfoEnd; pBunInfo++) {
            if (pBunInfo->auArray != NULL) {
                pAUEnd = pBunInfo->auArray + pBunInfo->auCount;
                for (pAU = pBunInfo->auArray; pAU < pAUEnd; pAU++) {
                    sxe_free(pAU->auPayload);
                }
                sxe_free(pBunInfo->auArray);
            }
        }
        sxe_free(pBunInfoArray);
    }
}

/*!
 * Calculates the progress of receiving the currently under collection bundle
 * set. It would be nice if we could calculate the percentage of bytes received,
 * but we don't know the total number of bytes until we're done receiving the
 * entire set. So, we calculate the percentage of the set received based on the
 * number of bundles and partial bundles received. But again, we don't know how
 * many AU's a bundle is supposed to have until we receive one AU for that
 * bundle. We also don't know how many bytes a bundle is going to be until we
 * have received all of the AUs. So to calculate what % of a bundle has been
 * received we just use the number of AUs received and the number of AUs that
 * bundle needs. This is only accurate if all bundles are the same size and all
 * of the AUs are the same size, but its the best estimate we have.
 *
 * This function only updates the @a prog->percentDone value and the contents
 * of the @a prog->mapArray (if its non-NULL).
 *
 * @param[out] prog the progress info structure to update
 * @warning You must have a lock on the v2v_service_mutex when calling this function
 * @warning service must be non-null when calling this function
 */

static void calcProgress(sxmV2VProgress_t *prog) {
    uint bundlesRcvdx100; //tracks bundles received to 0.01 bundles (100 = 1 bundle)
    uint bunCount;
    uint auCnt;
    uint ausRcvd;    //tracks the number of AUs received for a particular bundle
    UINT32 rxMask;
    UINT32 rxMaskValue; //the value to OR into the rxMask when creating rxMask
    sxmV2VProgressMap_t *pProg; //for traversing the MapArray
    bundleInfo_t *pBunInfo, *pBunInfoEnd; //for traversing through the bundles of the set
    bundleAU_t *pAU, *pAUEnd;       //for traversing through the AUs of a bundle
    sxmV2VProgressMap_t *pMapArray = prog->mapArray; //a local pointer to the MapArray

    bunCount = v2v_service->collectorInfo.bundlesExpected;
    pBunInfo = v2v_service->collectorInfo.bundleInfoArray;

    if (pBunInfo == NULL) {
        prog->percentDone = 0; //0% done if no bundle collector array
        return;
    }

    bundlesRcvdx100 = 0;
    pBunInfoEnd = pBunInfo + bunCount;
    for (pProg = pMapArray; pBunInfo < pBunInfoEnd; pBunInfo++, pProg++) {
        if (pBunInfo->auArray == NULL) {
            if (pMapArray) pProg->expectedAUCount = 0; //unknown AU count
        } else {
            rxMask = 0; //reset the mask of received AUs
            ausRcvd = 0; //reset the count of received AUs
            auCnt = pBunInfo->auCount; //get the auCnt for this bundle

            //calc the bit that should be set so that au #0 ends up at bit 0 after we're don
            rxMaskValue = (auCnt < 32) ? (1U << auCnt) : (1U << 31);

            //Calculate which AU's have been received
            pAUEnd = pBunInfo->auArray + auCnt; //calc the ending of the loop
            for (pAU = pBunInfo->auArray; pAU < pAUEnd; pAU++) {
                rxMask >>= 1;
                if (pAU->auPayload != NULL) {
                    ausRcvd++;
                    rxMask |= rxMaskValue;
                }
            }

            //We don't want this to be 100 until we are really done (no rounding up allowed)
            //Since this is integer math that truncates, we should be good
            bundlesRcvdx100 += 100 * ausRcvd / auCnt;

            //If array exists, fill in the progress map for this bundle
            if (pMapArray) {
                pProg->expectedAUCount = auCnt;
                pProg->receivedAUCount = ausRcvd;
                pProg->receivedAUMask = rxMask;
            }
        }
    }

    //We don't want this to be 100 until we are really done (no rounding up allowed)
    //Since this is integer math that truncates, we should be good
    prog->percentDone = (bundlesRcvdx100 / bunCount);
}

/*!
 * Checks if the bundle set that is under collection is now completely received.
 * If it has, it creates the "collected" bundle set and resets the collection info
 * in preparation for the next bundle set.
 * @return true if the set is complete and has been put into the "collected" set
 * @warning You must have a lock on the v2v_service_mutex when calling this function
 * @warning service must be non-null when calling this function
 */
static BOOL checkDone(void) {
    uint bunCount;
    bundleInfo_t *pBunInfo, *pBunInfoEnd; //for traversing through the bundles of the set
    bundleAU_t *pAU, *pAUEnd;       //for traversing through the AUs of a bundle
    size_t totalSize;
    bundle_t *pBundleArray;
    bundle_t *pBun, *pBun2, *pBunEnd; //for traversing the bundle array
    byte *pBunData;
    byte *pData;
    bundleInfo_t *pBunInfoArray;

    ENTER_PKT("()");

    pBunInfoArray = v2v_service->collectorInfo.bundleInfoArray;

    //if the array is NULL we're not done receiving (not even started)
    if (pBunInfoArray == NULL) {
        LEAVE_PKT("(NOT DONE)");
        return FALSE;
    }

    //pBunInfoArray is non-NULL, so bundlesExpected is valid
    bunCount = v2v_service->collectorInfo.bundlesExpected;

    //Traverse all bundle info elements.
    pBunInfoEnd = pBunInfoArray + bunCount;
    for (pBunInfo = pBunInfoArray; pBunInfo < pBunInfoEnd; pBunInfo++) {

        //If a bundle info doesn't have any AU's we're not done receiving the set
        if (pBunInfo->auArray == NULL) {
            LEAVE_PKT("(NOT DONE)");
            return FALSE;
        }

        //If any AU is missing, we are not done receiving the set
        pAUEnd = pBunInfo->auArray + pBunInfo->auCount;
        for (pAU = pBunInfo->auArray; pAU < pAUEnd; pAU++) {
            if (pAU->auPayload == NULL) {
                LEAVE_PKT("(NOT DONE)");
                return FALSE;
            }
        }
    }

    //If we get here without returning, all bundles have all of their AU's.
    //Therefore, we have a completely received Bundle Set.
    //Create a collected bundle set and reset the collector for the next bundle set

    //Allocate memory for the collected bundle set
    pBundleArray = (bundle_t *) sxe_calloc(bunCount, sizeof(bundle_t));
    if (pBundleArray == NULL) {
        DEBUG_PKT(": calloc failed for array of %d timBundle_t", bunCount);
        LEAVE_PKT("(DONE, but ENOMEM for pBundleArray)");
        return FALSE;
    }

    //Go through each bundle info element and copy the data to the corresponding bundle
    pBunEnd = pBundleArray + bunCount;
    for (pBunInfo = pBunInfoArray, pBun = pBundleArray;
            pBunInfo < pBunInfoEnd && pBun < pBunEnd; pBunInfo++, pBun++) {

        //Calculate memory needed for this bundle's data
        totalSize = 0;
        pAU = pBunInfo->auArray;
        pAUEnd = pAU + pBunInfo->auCount;
        while (pAU < pAUEnd) {
            totalSize += pAU->auSize;
            pAU++;
        }

        //Allocate memory for this bundles data
        pBunData = (byte *) sxe_malloc(totalSize);
        if (pBunData == NULL) {
            //free any allocated bundles up until the one that failed
            for (pBun2 = pBundleArray; pBun2 < pBun; pBun2++) {
                sxe_free(pBun2->bundle);
            }
            sxe_free(pBundleArray);
            DEBUG_PKT(": malloc failed for bundle of %d bytes", totalSize);
            LEAVE_PKT("(DONE, but ENOMEM for pBunData)");
            return FALSE;
        }

        //Concatenate the AU's into a single bundle data
        pData = pBunData;
        for (pAU = pBunInfo->auArray; pAU < pAUEnd; pAU++) {
            memcpy(pData, pAU->auPayload, pAU->auSize);
            pData += pAU->auSize;
        }

        pBun->bundle_size = totalSize;
        pBun->bundle = pBunData;
    }

    //Reset the Collected storage and apply the newly received;
    resetCollected();

    v2v_service->collectedSet.bundle_count = bunCount;
    v2v_service->collectedSeqNumber =
            v2v_service->collectorInfo.bundleSetSequenceNumber;
    v2v_service->collectedSet.bundles = pBundleArray;

    resetCollecting();

    LEAVE_PKT("(DONE)");
    return TRUE;
}

/*!
 * Checks if the just-received AU can be added to the already started collection.
 * Do not call this function if the collection isn't already started.
 *
 * @param seqNum the sequence number of the bundle set
 * @param bunIndex the bundle index to which this AU belongs
 * @param bunCount how many bundles are in this bundle set
 * @param auCount the number of AU's the bunIndex bundle will get
 * @return TRUE if this AU is consistent with the already started collection
 * @warning You must have a lock on the v2v_service_mutex when calling this function
 * @warning service must be non-null when calling this function
 */
static BOOL isMatch(uint seqNum, uint bunIndex, uint bunCount, uint auCount) {
    collectorInfo_t *cInfo = &(v2v_service->collectorInfo);

    //seqNum must match
    if (cInfo->bundleSetSequenceNumber != seqNum) {
        return FALSE;
    }

    //bundle count must match
    if (cInfo->bundlesExpected != bunCount) {
        return FALSE;
    }

    //if we haven't received an AU for this bundle before, then we don't know what auCount should be
    if (cInfo->bundleInfoArray[bunIndex].auArray == NULL) {
        return TRUE;
    }

    //check AU count
    return (cInfo->bundleInfoArray[bunIndex].auCount == auCount);
}

/*!
 * Starts a new collection and copies the data from the just
 * received AU into it.
 *
 * @param seqNum the sequence number of the bundle set
 * @param bunIndex the bundle index to which this AU belongs
 * @param bunCount how many bundles are in this bundle set
 * @param auIndex the index of the AU to which payload belongs
 * @param auCount the number of AU's the bunIndex bundle will get
 * @param bytesRcvd how many bytes are in the payload
 * @param[in] payload a pointer to the payload bytes
 * @return TRUE if the bundle set has been completely received
 * @warning You must have a lock on the v2v_service_mutex when calling this function
 * @warning service must be non-null when calling this function
 */
static BOOL start(uint seqNum, uint bunIndex, uint bunCount, uint auIndex,
        uint auCount, uint bytesRcvd, byte *payload) {

    bundleInfo_t *bunInfoArray;
    bundleAU_t *auArray;
    byte *auPayloadCopy;
    collectorInfo_t *cInfo;

    //allocate cleared memory for the array of bundle collector information structures
    bunInfoArray = (bundleInfo_t *) sxe_calloc(bunCount, sizeof(bundleInfo_t));
    if (bunInfoArray == NULL) {
        DEBUG_PKT(": malloc failed for array of %d bundleInfo_t");
        return FALSE;
    }

    //allocate cleared memory for an array of au's for the just received bunIndex
    auArray = (bundleAU_t *) sxe_calloc(auCount, sizeof(bundleAU_t));
    if (auArray == NULL) {
        DEBUG_PKT(": malloc failed for array of bundleAU_t");
        sxe_free(bunInfoArray);
        return FALSE;
    }

    //allocate memory for a copy of the payload and copy it
    auPayloadCopy = (byte *) sxe_malloc(bytesRcvd);
    if (auPayloadCopy == NULL) {
        DEBUG_PKT(": malloc failed for AU payload copy");
        sxe_free(bunInfoArray);
        sxe_free(auArray);
        return FALSE;
    }

    //copy the payload
    memcpy(auPayloadCopy, payload, bytesRcvd);

    //Set values for the AU just received
    auArray[auIndex].auSize = bytesRcvd;
    auArray[auIndex].auPayload = auPayloadCopy;

    //Set the values for bundle to which this AU belongs
    bunInfoArray[bunIndex].auCount = auCount;
    bunInfoArray[bunIndex].auArray = auArray;

    //Initialize collect structure
    cInfo = &(v2v_service->collectorInfo);
    cInfo->bundleInfoArray = bunInfoArray;
    cInfo->bundleSetSequenceNumber = seqNum;
    cInfo->bundlesExpected = bunCount;
    return checkDone();
}

/*!
 * Copies the data from a received access unit and adds it to an already
 * started collection. It is assumed that the access unit belongs
 * to this collection (i.e. seqNum, auCount and bunCount of new
 * AU are consistent with the expected values for this collection)
 *
 * @param bunIndex the bundle index to which this AU belongs
 * @param auIndex the index of the AU to which the payload belongs
 * @param auCount the number of AU's the bunIndex bundle will get
 * @param bytesRcvd how many bytes are in the payload of the au
 * @param[in] payload a pointer to the payload bytes
 * @return TRUE if the bundle set has been completely received
 * @warning You must have a lock on the v2v_service_mutex when calling this function
 * @warning service must be non-null when calling this function
 */
static BOOL add(uint bunIndex, uint auIndex, uint auCount, uint bytesRcvd,
        byte* payload) {
    byte *payloadCopy;
    bundleInfo_t *bunInfo;
    bundleAU_t *auArray;

    ENTER_PKT("()");

    bunInfo = &(v2v_service->collectorInfo.bundleInfoArray[bunIndex]);

    //allocate memory for a copy of the payload
    payloadCopy = (byte *) sxe_malloc(bytesRcvd);
    if (payloadCopy == NULL) {
        DEBUG_PKT(": malloc failed for AU payload copy");
        LEAVE_PKT("()");
        return FALSE;
    }

    //copy the payload
    memcpy(payloadCopy, payload, bytesRcvd);

    //get the AU array
    auArray = bunInfo->auArray;

    //if AU array doesn't exist, create it
    if (auArray == NULL) {
        //this is the first AU received for this bundle
        auArray = (bundleAU_t *) sxe_calloc(auCount, sizeof(bundleAU_t));
        if (auArray == NULL) {
            DEBUG_PKT(": malloc failed for array of bundleAU_t");
            sxe_free(payloadCopy);
            LEAVE_PKT("()");
            return FALSE;
        }
    }

    //Set values for the AU just received
    auArray[auIndex].auPayload = payloadCopy;
    auArray[auIndex].auSize = bytesRcvd;

    bunInfo->auCount = auCount;
    bunInfo->auArray = auArray; //if auArray was already set, this just re-sets it to the same value
    LEAVE_PKT("()");
    return checkDone();
}

/*!
 * Handle a Fast File Update access unit.
 * It is assumed that the access unit passed the CRC and has
 * a valid Protocol Version Number.
 *
 * @param[in] pkt a bit buffer of the @a fp pointing
 *     to the 1st bit after the Carousel ID
 * @param[in] fp the access unit
 */
static void ffu_au_received(SXMBitBuff *pkt, SXMPacket *fp) {
    uint bunIndex;
    uint bunCount;
    uint seqNum;
    uint fieldSize;
    uint auCount = 1;
    uint auIndex = 0;
    int bytesRcvd;
    byte *payload;
    BOOL isDone;
    sxmV2VProgress_t progress;
    sxmV2VProgress_t progress100;
    collectorInfo_t *cInfo;
    sxmV2VBundleSetReceivedCallback_t notify_received;
    sxmV2VBundleSetProgressCallback_t update_progress;

    ENTER_PKT("()");

    //Read the packet header
    NEXT(bunIndex, 8); // read the bundle index
    NEXT(bunCount, 8) + 1; // read and calculate the bundle count
    NEXT(seqNum, 4);  //read the sequence number

    //check if there is an access unit count and access unit index
    //if not, there is only 1 access unit for this bundle and this is it
    if (FLAG()) {
        NEXT(fieldSize, 4) + 1;
        NEXT(auCount, fieldSize) + 1;
        NEXT(auIndex, fieldSize);
    }

    //get a pointer to the next byte boundary in the packet
    payload = ALIGN();

    //calculate the number of bytes this AU is delivering for the bundle
    // = (# of bytes in the AU) - (diff between start of payload and start of packet) - (size of crc at end of packet)
    bytesRcvd = (int)(fp->pl - (uint)(payload - fp->packet) - 4);

    DEBUG_PKT(": seqNum=%02u, bundle %02u of %02u, au %02u of %02u, %d bytes",
            seqNum, bunIndex + 1, bunCount, auIndex + 1, auCount, bytesRcvd);

    //we have to check for errors, even with CRCs garbage can get through (this is wireless, people!)
    if (pkt->err || payload == NULL || bytesRcvd <= 0) {
        DEBUG_PKT(": ERROR - bitBuff erro, null payload, or bad byte count");
        return;
    }

    //We have to check for errors. Even with CRCs, garbage can get through (this is wireless, people!)
    if ((bunIndex >= bunCount) || (auIndex >= auCount)) {
        //ignore packet invalid bunIndex/bunCount combination
        DEBUG_PKT(
                ": bunIndex (%u) too large for bunCount (%u) OR auIndex (%u) too large for auCount (%u)",
                bunIndex, bunCount, auIndex, auCount);
        return;
    }

    sxm_mutex_lock(&v2v_service_mutex);

    if (SXM_SERVICE_OK != v2v_status.service) {
        sxm_mutex_unlock(&v2v_service_mutex);
        return; //call only valid in the OK state
    }

    if (v2v_service == NULL) {
        sxm_mutex_unlock(&v2v_service_mutex);
        return; //shouldn't happen in the OK state, if it's null, it's a bug
    }

    cInfo = &(v2v_service->collectorInfo);

    isDone = FALSE;
    if (cInfo->bundleInfoArray == NULL) {
        //We aren't collecting anything yet, check if we already have this seqNum received
        //TODO: if the collected data's seqNum is very old it should be ignored (it could have rolled over)
        //      protocol spec says "Any bundle data that has not been refreshed with a new SEQ value in 45 minutes shall be deleted"
        if (v2v_service->collectedSet.bundles == NULL
                || (seqNum != v2v_service->collectedSeqNumber)) {
            DEBUG_PKT(": start new collection");
            isDone = start(seqNum, bunIndex, bunCount, auIndex, auCount,
                    (uint)bytesRcvd, payload);
        }
    } else if (isMatch(seqNum, bunIndex, bunCount, auCount)) {
        //We are collecting and this AU is a new part of the bundle set we are collecting, add it
        DEBUG_PKT(": add to collection");
        isDone = add(bunIndex, auIndex, auCount, (uint)bytesRcvd, payload);
    } else {
        //We were collecting, but a new set started, toss the old and start the new
        DEBUG_PKT(": mismatch, trash old, start new");
        resetCollecting();
        isDone = start(seqNum, bunIndex, bunCount, auIndex, auCount, (uint)bytesRcvd,
                payload);
    }

    //snapshot progress before unlocking the mutex
    progress.seqNum = seqNum;
    progress.bundleCount = bunCount;
    progress.mostRecentBunIndex = bunIndex;
    progress.mostRecentAUIndex = auIndex;
    progress.mapArray = (sxmV2VProgressMap_t *) sxe_calloc(bunCount, sizeof(sxmV2VProgressMap_t)); //its ok if no memory for mapArray, we just won't provide one
    calcProgress(&progress);

    //snapshot these elements before unlocking the mutex
    notify_received = v2v_service->notify_received;
    update_progress = v2v_service->update_progress;

    sxm_mutex_unlock(&v2v_service_mutex);

    //Call registered call backs if needed
    if (isDone && notify_received) {
        notify_received((int)seqNum);
        if (update_progress) {
            //we always sent a 100% progress after notify received (so progress UI can be independent)
            progress100.percentDone = 100;
            progress100.seqNum = seqNum;
            progress100.bundleCount = bunCount;
            progress100.mostRecentBunIndex = bunIndex;
            progress100.mostRecentAUIndex = auIndex;
            progress100.mapArray = NULL;
            update_progress(&progress100);
        }
    }
    if (update_progress) {
        update_progress(&progress);
    }
    sxe_free(progress.mapArray);
    LEAVE_PKT("()");
}

/*!
 * Called when an access unit has been received. This function checks the
 * CRC and the Protocol Version Number, then decides which function to call
 * based on the Carousel ID.
 *
 * @param[in] pkt a bit buffer currently pointing to the 1st bit of the packet
 * @param[in] packet points to the data in the access unit
 * @param pl the size of dat in bytes
 */
static void complete(SXMBitBuff *pkt, byte *packet, int pl) {
    SXMPacket fp;
    int pvn, cid;

    ENTER_PKT("()");

    fp.packet = packet;
    fp.pl = (uint)pl;

    if (sxm_crc32_check(packet, (uint)pl, &fp.crc) == 0) {
        WARN_PKT("CRC check failed. AU CRC: 0x%X", fp.crc);
        LEAVE_PKT("");
        return;
    }

    //Check Protocol Version Number
    //Read the PVN from pkt
    if ((NEXT_TO(int, pvn, 4)) != 1) {
        LEAVE_PKT("(wrong pvn %d)", pvn);
        return;
    }

    //Read the Carousel ID from pkt
    NEXT_TO(int, cid, 3);

    //We are only concerned with Carousel ID 2
    //Its the Fast File Update used to deliver Traveler Information Message Bundles
    if (cid == 2) {
        //V2V
        ffu_au_received(pkt, &fp);
    } else {
        //Unexpected Carousel ID
        ERROR_PKT("Unexpected Cid");
    }

    LEAVE_PKT("(Cid = %d)", cid);
}

/*!
 * Called when a lower layer has assembled a complete access unit
 * @param[in] buff a pointer to the data in the access unit
 * @param[in] pl the size of buff in bytes
 * @param[in] dsuser optional, not used here
 */
void sxm_v2v_complete_au(byte *buff, int pl, ptr dsuser) {
    SXMBitBuff pkt;
    UNUSED_VAR(dsuser);
#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    v2v_packets++;
    v2v_bytes += (uint)pl;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    sxm_bitbuff_setup(&pkt, buff, (uint)(pl - 4));
    complete(&pkt, buff, pl);
}

/* **********************************************************************
 *                                                                      *
 *            Protocol                                                  *
 *            ==============                                            *
 *                                                                      *
 ************************************************************************/

/*!
 * Starts V2V protocol decoding.
 * This function must be called with a lock on the service's mutex.
 *
 * @param v2vService the service structure
 * @param v2vMutex the mutex used to access the service
 * @return 0 if no error, a non-zero value if error
 * @warning You must have a lock on the v2v_service_mutex when calling this function
 */
int sxm_v2v_protocol_start() {
    return sxm_v2v_lli_start();
}

/*!
 * Stops V2V protocol decoding.
 * @return 0 if no error, a non-zero value if error
 * @warning You must have a lock on the v2v_service_mutex when calling this function
 */
int sxm_v2v_protocol_stop() {
    int returnCode;

    ENTER_PKT("()");

    returnCode = sxm_v2v_lli_stop();
    if (returnCode == SXM_E_OK) {
        resetCollected();
        resetCollecting();
    }
    //LEAVE_PKT("(return code = %d)", returnCode); //CAN"T CALL THIS, DEBUG LEVEL IS STORED IN service
    return returnCode;
}

#endif

