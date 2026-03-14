/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * 
 * \file sxm_safety_protocol.c
 * \author Leslie French, Sergey Kotov
 * \date 8/20/2013
 *
 * Implementation of the bitstream decoder for Safety Cameras
 *
 ******************************************************************************/
#include <sxm_build.h>
#if SXM_USE_SAFETY

#define DEBUG_TAG "safety"

#include "sxm_safety_internal.h"

/* Special debug macros */
#define SXM_SAFETY_LOG_AU_PACKET(_carId, _auSize) \
    DEBUG_PKT("Incoming AU (CARID: %u, Size: %u)", (_carId), (_auSize))

#define SXM_SAFETY_LOG_RFD_DATA_AU(_carId, _size) \
    EVENT_PKT("Added RFD packet (CARID: %u, size: %u)", (_carId), (_size))

#define SXM_SAFETY_LOG_METADATA_AU(_updateCarId, _fileName, _crc) \
    DEBUG_PKT("Received metadata (CARID: %u, FILE: %s, CRC: %u)", (_updateCarId), (_fileName), (_crc))

static SafetyService *service = NULL;

#ifdef SXM_DEBUG_PKT_METRICS
SXESDK_API uint safety_packets = 0;
SXESDK_API uint safety_bytes = 0;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

/************************************************************************
 *                                                                      *
 *            Utility functions                                         *
 *            =================                                         *
 *                                                                      *
 ************************************************************************/

SafetyRfdUpdateType sxm_safety_parse_update_filename(byte carId,
                                                     const char *pFileName,
                                                     ushort *pFromVersion,
                                                     ushort *pToVersion)
{
    byte idx = 0;
    char acBuffer[SAFETY_UPDATE_VER_STR_LEN + 1];
    SafetyRfdUpdateType eRet = SAFETY_RFD_UPDATE_TYPE_INVALID;

    // Verify file name length
    if (strlen(pFileName) != SAFETY_UPDATE_FILE_NAME_LEN)
    {
        ERROR_PKT("Invalid update file length");
        return SAFETY_RFD_UPDATE_TYPE_INVALID;
    }

    // Verify that the first character is 'U'
    if (*pFileName != SAFETY_UPDATE_FILE_START_CHAR)
    {
        ERROR_PKT("Invalid update file name");
        return SAFETY_RFD_UPDATE_TYPE_INVALID;
    }
    pFileName++;

    // Verify that the 2nd character is 'S' or 'L'
    if (*pFileName == SAFETY_UPDATE_FILE_STU_CHAR)
    {
        if (SAFETY_CARID_SHORT_TERM_UPDATE != carId)
        {
            ERROR_PKT("STU file in CarId %u detected", carId);
            return SAFETY_RFD_UPDATE_TYPE_INVALID;
        }

        eRet = SAFETY_RFD_UPDATE_TYPE_STU;
    }
    else if (*pFileName == SAFETY_UPDATE_FILE_LTU_CHAR)
    {
        if (SAFETY_CARID_LONG_TERM_UPDATE != carId)
        {
            ERROR_PKT("LTU file in CarId %u detected", carId);
            return SAFETY_RFD_UPDATE_TYPE_INVALID;
        }

        eRet = SAFETY_RFD_UPDATE_TYPE_LTU;
    }
    else
    {
        ERROR_PKT("Invalid update file name");
        return SAFETY_RFD_UPDATE_TYPE_INVALID;
    }
    pFileName++;

    // Parse the first 5 characters into a number if required
    if (NULL != pFromVersion)
    {
        for (idx = 0; idx < SAFETY_UPDATE_VER_STR_LEN; idx++)
        {
            acBuffer[idx] = pFileName[idx];
        }

        acBuffer[SAFETY_UPDATE_VER_STR_LEN] = '\0';

        *pFromVersion = (ushort)atoi(acBuffer);
    }

    // Skip first version and separator
    pFileName += SAFETY_UPDATE_VER_STR_LEN + 1;

    // Parse the last 5 characters into a number if required
    if (NULL != pToVersion)
    {
        for (idx = 0; idx < SAFETY_UPDATE_VER_STR_LEN; idx++)
        {
            acBuffer[idx] = pFileName[idx];
        }

        acBuffer[SAFETY_UPDATE_VER_STR_LEN] = '\0';

        *pToVersion = (ushort)atoi(acBuffer);
    }

    return eRet;
}

BOOL sxm_safety_is_update_required(const SXMRfdMetadata *pMetaData,
                                   SafetyRfdUpdateType *pUpdateType,
                                   ushort *pUpdateVersion,
                                   BOOL *pRollover)
{
    int rc;
    ushort dbVersion = 0;
    ushort updateVersionFrom = 0;
    ushort updateVersionTo = 0;
    SafetyRfdUpdateType eType;
    BOOL updateRequired = FALSE;

    // Read DB version
    rc = safety_db_get_version(&dbVersion);
    if (SXM_E_OK != rc)
    {
        ERROR_PKT("Unable to get DB version");
        eType = SAFETY_RFD_UPDATE_TYPE_INVALID;
    }
    else
    {
        // Parse file name for update type and update versions
        eType = sxm_safety_parse_update_filename(pMetaData->carid,
                                                 &pMetaData->name[0],
                                                 &updateVersionFrom,
                                                 &updateVersionTo);
        if (SAFETY_RFD_UPDATE_TYPE_INVALID != eType)
        {
            // Normal case
            if (updateVersionFrom < updateVersionTo)
            {
                if ((updateVersionFrom <= dbVersion) && (dbVersion < updateVersionTo))
                {
                    updateRequired = TRUE;
                }
                if (pRollover != NULL) {
                    *pRollover = FALSE;
                }
            }
            // Rollover case
            else
            {
                if ((updateVersionFrom <= dbVersion) || (dbVersion < updateVersionTo))
                {
                    updateRequired = TRUE;
                    if (pRollover != NULL) {
                        *pRollover = TRUE;
                    }
                }
            }

            if (TRUE == updateRequired)
            {
                DEBUG_PKT("Required update %s over the current version %u",
                    &pMetaData->name[0], dbVersion);
            }
            else
            {
                DEBUG_PKT("Discarded update %s over the current version %u",
                    &pMetaData->name[0], dbVersion);
            }

            if (NULL != pUpdateType)
            {
                *pUpdateType = eType;
            }

            if (NULL != pUpdateVersion)
            {
                *pUpdateVersion = updateVersionTo;
            }
        }
        else
        {
            ERROR_PKT("Failed to parse RFD file name: %s", &pMetaData->name[0]);
        }
    }

    return updateRequired;
}

// This code determines the quadrant
// in which the point lies, within the 2x2 regions.
// latIndex is the latitude region index
// lonIndex is the longitude region index
// latOffset is -1 if in the lower half of the region, 1 of in the upper half
// lonOffset is -1 if in the left-hand half, 1 if in the right-hand half
//
// So we get the following region indexes:
//
//              lat
//               ^
//               |
//  ==========================
//  ||   '1:-1'  |   '1:1'  ||
// ------------- +-------------> lon
//  ||  '-1:-1'  |  '-1:1'  ||
//  ==========================
//
// From that we pick the 3 extra regions closest to that quadrant.

static int determineRequiredRegions(SafetyCollection *pCollection)
{
    int latIndex;
    int lonIndex;
    int latOffset;
    int lonOffset;

    SAF_REGION_LAT_INDEX(pCollection->defaultCenter.lat, latIndex, latOffset);
    SAF_REGION_LON_INDEX(pCollection->defaultCenter.lon, lonIndex, lonOffset);

    // Check indexes validity
    if (latIndex < 0 || latIndex > 32 ||
        lonIndex < 0 || lonIndex > 64)
    {
        return SXM_E_INVAL;
    }

    if (0 == latIndex)
    {
        latOffset = 1;
    }
    else if (32 == latIndex)
    {
        latOffset = -1;
    }
    if (0 == lonIndex)
    {
        lonOffset = 1;
    }
    else if (64 == lonIndex)
    {
        lonOffset = -1;
    }

    // Save required regions IDs
    pCollection->loadedRegions[0] =
        (ushort)(lonIndex * 32 + latIndex);
    pCollection->loadedRegions[1] =
        (ushort)(lonIndex * 32 + (latIndex + latOffset));
    pCollection->loadedRegions[2] =
        (ushort)((lonIndex + lonOffset) * 32 + latIndex);
    pCollection->loadedRegions[3] =
        (ushort)((lonIndex + lonOffset) * 32 + (latIndex + latOffset));

    return SXM_E_OK;
}

static int reloadRegions(SafetyCollection *pCollection)
{
    ushort oldRegions[SAF_NUM_LOADED_REGIONS_MAX];
    int rc = SXM_E_OK;
    byte iOld;
    byte iNew;
    byte found;

    // Copy old regions to local array
    memcpy(oldRegions, pCollection->loadedRegions, sizeof(oldRegions));

    // Update regions list
    rc = determineRequiredRegions(pCollection);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    // Determine unnecessary regions to be unloaded
    for (iOld = 0; iOld < SAF_NUM_LOADED_REGIONS_MAX; iOld++)
    {
        found = 0;

        for (iNew = 0; iNew < SAF_NUM_LOADED_REGIONS_MAX; iNew++)
        {
            if (oldRegions[iOld] == pCollection->loadedRegions[iNew])
            {
                found = 1;
                break;
            }
        }

        if (0 == found)
        {
            safety_db_unload_region(oldRegions[iOld]);
        }
    }

    // Load required regions
    for (iNew = 0; iNew < SAF_NUM_LOADED_REGIONS_MAX; iNew++)
    {
        rc = safety_db_load_region(pCollection->loadedRegions[iNew]);
        if (SXM_E_OK != rc)
        {
            break;
        }
    }

    return rc;
}

static void freeRequest(SafetyCollection *pCollection)
{
    if (NULL != pCollection->pLocRecords)
    {
        sxe_free(pCollection->pLocRecords);
        pCollection->pLocRecords = NULL;
    }

    if (NULL != pCollection->pSortedLocRefs)
    {
        sxe_free(pCollection->pSortedLocRefs);
        pCollection->pSortedLocRefs = NULL;
    }

    // Unload database
    safety_db_unload_all_regions();

    // Reset data
    memset(&pCollection->recentCenter, 0, sizeof(SXMPoint));
    memset(pCollection->loadedRegions,
           0, sizeof(pCollection->loadedRegions));
    pCollection->numRecordsMax = 0;
    pCollection->numCollectedRecords = 0;
    pCollection->state = SAF_COLLECTION_STATE_IDLE;

    return;
}

static int prepareNewRequest(SafetyCollection *pCollection)
{
    int rc;
    byte regionIdx = 0;
    uint numRecords = 0;
    uint readIdx = 0;
    uint writeIdx = 0;

    /* Reset recent sorting point */
    memset(&pCollection->recentCenter, 0, sizeof(SXMPoint));

    /* Determine and reload required regions */
    rc = reloadRegions(pCollection);
    if (SXM_E_OK != rc)
    {
        ERROR_REQ("Failed to load collection regions");
        freeRequest(pCollection);
        return rc;
    }

    /* Get number of locations in loaded regions */
    for (regionIdx = 0; regionIdx < SAF_NUM_LOADED_REGIONS_MAX; regionIdx++)
    {
        numRecords +=
            safety_db_get_loc_count(pCollection->loadedRegions[regionIdx]);
    }

    DEBUG_REQ("Total number of locations in loaded regions: %u",
              numRecords);

    /* Allocate(re-allocate) records list */
    if ((0 != pCollection->numRecordsMax) &&
        (numRecords > pCollection->numRecordsMax))
    {
        sxe_free(pCollection->pLocRecords);
        sxe_free(pCollection->pSortedLocRefs);
        pCollection->numRecordsMax = 0;
    }

    if (0 == pCollection->numRecordsMax)
    {
        pCollection->pLocRecords = (SafetyDbLocRecord *)
            sxe_calloc(numRecords, sizeof(SafetyDbLocRecord));
        pCollection->pSortedLocRefs =
            (uint*)sxe_calloc(numRecords, sizeof(uint));
        if ((NULL == pCollection->pLocRecords) ||
            (NULL == pCollection->pSortedLocRefs))
        {
            ERROR_REQ("Failed to allocate collection records");

            freeRequest(pCollection);
            return SXM_E_NOMEM;
        }

        pCollection->numRecordsMax = numRecords;
    }

    /* Collect all records in loaded regions */
    pCollection->numCollectedRecords = 0;
    numRecords = pCollection->numRecordsMax;
    for (regionIdx = 0; regionIdx < SAF_NUM_LOADED_REGIONS_MAX; regionIdx++)
    {
        rc = safety_db_get_loc_records(
                pCollection->loadedRegions[regionIdx],
                &numRecords,
                &pCollection->pLocRecords[pCollection->numCollectedRecords]);
        if (SXM_E_OK != rc)
        {
            freeRequest(pCollection);
            return rc;
        }

        pCollection->numCollectedRecords += numRecords;
        /* Calculate number of records left */
        numRecords = pCollection->numRecordsMax - pCollection->numCollectedRecords;
    }

    /* Keep records which are within the MBR only */
    for (readIdx = 0; readIdx < pCollection->numCollectedRecords; readIdx++)
    {
        if (0 != sxm_mbr_inside(&pCollection->mbr,
                                &pCollection->pLocRecords[readIdx].location))
        {
            if (writeIdx != readIdx)
            {
                pCollection->pLocRecords[writeIdx] =
                    pCollection->pLocRecords[readIdx];
            }

            writeIdx++;
        }
    }

    pCollection->numCollectedRecords = writeIdx;

    DEBUG_REQ("Found %u locations within the MBR: "
        "ll.lat=%f; ll.lon=%f; ur.lat=%f; ur.lon=%f",
        pCollection->numCollectedRecords,
        pCollection->mbr.ll.lat, pCollection->mbr.ll.lon,
        pCollection->mbr.ur.lat, pCollection->mbr.ur.lon);

    // Everything's OK
    return SXM_E_OK;
}

static void rebuildDistances(SafetyCollection *pCollection,
                             const SXMPoint *pLocation)
{
    uint recIdx;
    SafetyDbLocRecord *pRecord;

    for (recIdx = 0; recIdx < pCollection->numCollectedRecords; recIdx++)
    {
        pRecord = &pCollection->pLocRecords[recIdx];

        pRecord->linearDistance =
            sxm_point_distance(pLocation, &pRecord->location);
    }

    return;
}

static void insertRecordIndex(SafetyDbLocRecord *pLocRecords, uint idx,
                              uint *pSortedLocRefs, uint locRefsSize)
{
    if (0 != locRefsSize)
    {
        uint pivotIndex = locRefsSize >> 1;

        if (pLocRecords[idx].linearDistance >=
            pLocRecords[pSortedLocRefs[pivotIndex]].linearDistance)
        {
            // Insert given value (idx) into the top part
            pivotIndex++;
            insertRecordIndex(pLocRecords, idx,
                              &(pSortedLocRefs[pivotIndex]),
                              locRefsSize - pivotIndex);
            return;
        }
        else
        {
            // Insert pivot value into the top part
            insertRecordIndex(pLocRecords, pSortedLocRefs[pivotIndex],
                              &(pSortedLocRefs[pivotIndex + 1]),
                              locRefsSize - (pivotIndex + 1));
            // Insert given value (idx) into the low part
            insertRecordIndex(pLocRecords, idx, pSortedLocRefs, pivotIndex);
            return;
        }
    }

    // Add to the end
    pSortedLocRefs[locRefsSize] = idx;

    return;
}

static void sortRecordsByDistance(SafetyCollection *pCollection)
{
    uint idx = 0;

    for (idx = 0; idx < pCollection->numCollectedRecords; idx++)
    {
        insertRecordIndex(pCollection->pLocRecords, idx,
                          pCollection->pSortedLocRefs, idx);
    }
}

static void convertSpeedFromMilesToKm(SXMCameraObject *pObject)
{
    byte sublocIdx = 0;

    for (sublocIdx = 0; sublocIdx < pObject->subCount; sublocIdx++)
    {
        pObject->sublocations[sublocIdx].speed1 =
            SAF_MILES_TO_KM(pObject->sublocations[sublocIdx].speed1);
        pObject->sublocations[sublocIdx].speed2 =
            SAF_MILES_TO_KM(pObject->sublocations[sublocIdx].speed2);
    }

    return;
}

static void convertSpeedFromKmToMiles(SXMCameraObject *pObject)
{
    byte sublocIdx = 0;

    for (sublocIdx = 0; sublocIdx < pObject->subCount; sublocIdx++)
    {
        pObject->sublocations[sublocIdx].speed1 =
            SAF_KM_TO_MILES(pObject->sublocations[sublocIdx].speed1);
        pObject->sublocations[sublocIdx].speed2 =
            SAF_KM_TO_MILES(pObject->sublocations[sublocIdx].speed2);
    }

    return;
}

static int convertSpeed(SXMCameraObject *pObject,
                        byte srcUnit, byte dstUnit)
{
    if (SAFETY_UNIT_MILES == srcUnit)
    {
        if (SAFETY_UNIT_KILOMETERS == dstUnit)
        {
            // Convert from miles to kilometers
            convertSpeedFromMilesToKm(pObject);
        }
        else if (SAFETY_UNIT_MILES != dstUnit)
        {
            ERROR_REQ("Invalid destination unit: %u", dstUnit);
            return SXM_E_ERROR;
        }
    }
    else if (SAFETY_UNIT_KILOMETERS == srcUnit)
    {
        if (SAFETY_UNIT_MILES == dstUnit)
        {
            // Convert from kilometers to miles
            convertSpeedFromKmToMiles(pObject);
        }
        else if (SAFETY_UNIT_KILOMETERS != dstUnit)
        {
            ERROR_REQ("Invalid destination unit: %u", dstUnit);
            return SXM_E_ERROR;
        }
    }
    else
    {
        ERROR_REQ("Invalid source unit: %u", srcUnit);
        return SXM_E_ERROR;
    }

    return SXM_E_OK;
}

/************************************************************************
 *                                                                      *
 *            Collection Layer                                          *
 *            ================                                          *
 *                                                                      *
 ************************************************************************/

static SafetyRfdUpdateStatus *getUpdateStatus(byte carId,
                                              SafetyRfdUpdateType *peUpdateType)
{
    SafetyRfdUpdateStatus *pStatus;
    SafetyRfdUpdateType eUpdateType;

    switch (carId)
    {
    case SAFETY_CARID_SHORT_TERM_UPDATE:
        pStatus = &service->stuStatus;
        eUpdateType = SAFETY_RFD_UPDATE_TYPE_STU;
        break;
    case SAFETY_CARID_LONG_TERM_UPDATE:
        pStatus = &service->ltuStatus;
        eUpdateType = SAFETY_RFD_UPDATE_TYPE_LTU;
        break;
    default:
        pStatus = NULL;
        eUpdateType = SAFETY_RFD_UPDATE_TYPE_INVALID;
        ERROR_PKT("Invalid metadata CAR ID: %u", carId);
        break;
    };

    if (NULL != peUpdateType)
    {
        *peUpdateType = eUpdateType;
    }

    return pStatus;
}

static int cleanupRfdSlotsByCarId(byte carId, uint crc)
{
    uint slotIdx;
    SXMRfdMetadata slotMetadata;
    int rc = SXM_E_OK;

    for (slotIdx = 0; slotIdx < service->rfd_options.nslots; slotIdx++)
    {
        rc = sxm_lli_rfd_status(service->lli, (int)slotIdx, &slotMetadata);
        if (SXM_E_OK == rc)
        {
            if ((slotMetadata.carid == carId) && (slotMetadata.crc != crc))
            {
                rc = sxm_lli_rfd_remove(service->lli, (int)slotIdx);
                if (rc != SXM_E_OK) {
                    break;
                }
            }
        }
        else if (rc == SXM_E_NOENT) {
            rc = SXM_E_OK;
        }
        else {
            break;
        }
    }

    return rc;
}

static int qualifyUpdateAndClean(ushort updateVersion, BOOL rollover) {
    uint slotIdx;
    SXMRfdMetadata slotMetadata;
    BOOL rolloverStored;
    ushort updateVersionStored;
    BOOL cleaned = FALSE;

    for (slotIdx = 0; slotIdx < service->rfd_options.nslots; slotIdx++)
    {
        int rc = sxm_lli_rfd_status(service->lli,(int)slotIdx, &slotMetadata);
        if (SXM_E_OK == rc)
        {
            /* checking if stored update is really needed */
            BOOL ret = sxm_safety_is_update_required(&slotMetadata, NULL,
                &updateVersionStored, &rolloverStored);
            if (ret == TRUE) {
                /* in case if update is needed, comparing rollover and
                   version with newly received data */
                if (rolloverStored != rollover) {
                    ret = FALSE;
                }
                else if (updateVersionStored < updateVersion) {
                    /* if new update version is more than stored, lets 
                       remove old update */
                    ret = FALSE;
                }
            }

            if (ret == FALSE) {
                uint i;
                for (i = 0; i < service->rfd_options.nslots; i++) {
                    (void)sxm_lli_rfd_remove(service->lli, (int)i);
                }
                
                cleaned = TRUE;
                break;
            }
        }
    }

    return ((cleaned == TRUE) ? SXM_E_OK : SXM_E_NOENT);
}

static void processMetadata(SXMBitBuff *pkt, uint crc)
{
    int rc;
    SXMRfdMetadata incomingMetaData;
    SafetyRfdUpdateStatus *pStatus;
    SafetyRfdUpdateType eUpdateType;

    if (sxm_rfd_parse(pkt, &incomingMetaData) != 0)
    {
        ERROR_PKT("Failed to parse RFD Metadata");
        return;
    }

    incomingMetaData.crc = crc;

    pStatus = getUpdateStatus(incomingMetaData.carid, NULL);
    if (NULL == pStatus)
    {
        return;
    }

    DEBUG_PKT("Current Status: carid=%u, metadataCrc=%u, state=%d",
              incomingMetaData.carid, pStatus->metadataCrc, pStatus->state);

    SXM_SAFETY_LOG_METADATA_AU(incomingMetaData.carid, &incomingMetaData.name[0], crc);

    if (pStatus->metadataCrc == incomingMetaData.crc)
    {
        DEBUG_PKT("Skipped metadata duplicate: %s", &incomingMetaData.name[0]);
        return;
    }
    else if (pStatus->state == SAFETY_RFD_STATE_COLLECTING)
    {
        /* not needed to check, metadata is already received */
        DEBUG_PKT("Skipped metadata %s, collecting another update", 
            &incomingMetaData.name[0]);
        return;
    }
    else
    {
        // Determine if update is required
        ushort updateVersion;
        BOOL rollover;
        BOOL ret = sxm_safety_is_update_required(&incomingMetaData,
            &eUpdateType, &updateVersion, &rollover);
        if (FALSE == ret)
        {
            return;
        }

        /* removing all slots with old metadata and trying to initiate new 
           update */
        rc = cleanupRfdSlotsByCarId(incomingMetaData.carid, incomingMetaData.crc);
        if (rc != SXM_E_OK)
        {
            ERROR_PKT("Failed to cleanup rfd slots for carid %d (%s)",
                incomingMetaData.carid, sxm_sdk_format_result(rc));
            return;
        }

        rc = sxm_lli_rfd_start(service->lli, &incomingMetaData);
        if ((SXM_E_OK != rc) && (SXM_E_NOENT != rc))
        {
            ERROR_PKT("Failed to start update %s (%s)",
                &incomingMetaData.name[0], sxm_sdk_format_result(rc));
            return;
        }
        else if (SXM_E_NOENT == rc) {
            DEBUG_PKT("No free slots, comparing metadata versions and clean if needed");
            rc = qualifyUpdateAndClean(updateVersion, rollover);
            if (SXM_E_OK != rc) {
                DEBUG_PKT("More recent version in collection already or error (%s)",
                    sxm_sdk_format_result(rc));
                return;
            }
            else {
                rc = sxm_lli_rfd_start(service->lli, &incomingMetaData);
                if (SXM_E_OK != rc) {
                    ERROR_PKT("Failed to start update %s (%s)",
                        &incomingMetaData.name[0], sxm_sdk_format_result(rc));
                    return;
                }
            }
        }

        pStatus->metadataCrc = incomingMetaData.crc;
        pStatus->state = SAFETY_RFD_STATE_COLLECTING;

        EVENT_PKT("STARTED COLLECTING: CARID: %u, FILE: %s",
            incomingMetaData.carid, &incomingMetaData.name[0]);
    }

    return;
}

static void callPendingNotification(SafetyCollection *pCollection)
{
    ptr pCallbackData = NULL;
    SAFETY_REQUEST_CALLBACK notificationCallback = NULL;

    LOCK(pCollection->mutex);

    /* Check if notification is pending */
    if (0 != (pCollection->flags & SAF_REQUEST_FLAG_NOTIFICATION_PENDING))
    {
        /* Reset flag */
        pCollection->flags &= (uint)~SAF_REQUEST_FLAG_NOTIFICATION_PENDING;

        pCallbackData = pCollection->usercx;
        notificationCallback = pCollection->notification;
    }

    UNLOCK(pCollection->mutex);

    /* Call user notification if specified */
    if (NULL != notificationCallback)
    {
        CALLB_REQ("Calling request notification callback");

        notificationCallback(pCollection, pCallbackData);
    }

    return;
}

void sxm_safety_complete_au(byte *pBuff, int bufSize, ptr dsuser)
{
    SXMBitBuff bitBuf;
    // This variable name is used in pre-defined macros
    SXMBitBuff *pkt = &bitBuf;
    uint readValue = 0;
    SafetyRfdUpdateStatus *pStatus = NULL;

    UNUSED_VAR(dsuser);

    DEBUG_PKT("======================"
              " SAFETY AU PROCESSING "
              "======================");

#ifdef SXM_DEBUG_PKT_METRICS
    // Update statistics
    safety_packets++;
    safety_bytes += (uint)bufSize;
#endif //#ifdef SXM_DEBUG_PKT_METRICS

    // Prepare bit buffer (excluding CRC)
    sxm_bitbuff_setup(pkt, pBuff, (uint)(bufSize - CRC_BYTELEN));

    // Read and verify Protocol Version
    NEXT(readValue, SAFETY_PVN_BITLEN);
    if ((0 != pkt->err) || (SAFETY_PVN_VAL != readValue))
    {
        ERROR_PKT("Version verification failed (%u != %u)",
            readValue, SAFETY_PVN_VAL);
        return;
    }

    // Read and check Carousel ID
    NEXT(readValue, SAFETY_CARID_BITLEN);
    if (0 != pkt->err)
    {
        ERROR_PKT("Failed to read CARID");
        return;
    }

    switch (readValue)
    {
    case SAFETY_CARID_SHORT_TERM_UPDATE:
        pStatus = &service->stuStatus;
        // Fall through
    case SAFETY_CARID_LONG_TERM_UPDATE:
        if (NULL == pStatus)
        {
            pStatus = &service->ltuStatus;
        }

        if (SAFETY_RFD_STATE_COLLECTING != pStatus->state)
        {
            DEBUG_PKT("RFD collecting is not active. "
                "Ignoring RFD packet (CAR ID = %u)", readValue);
            break;
        }

        if (SXM_E_OK != sxm_lli_rfd_add(service->lli, pBuff, bufSize))
        {
            ERROR_PKT("Failed to add RFD packet (CAR ID: %u, size: %d)",
                      readValue, bufSize);
        }
        else
        {
            SXM_SAFETY_LOG_RFD_DATA_AU(readValue, bufSize);
        }
        break;

    case SAFETY_CARID_METADATA_UPDATE:
    {
        uint crc;
        if (sxm_crc32_check(pBuff, (uint)bufSize, &crc) != 0)
        {
            processMetadata(pkt, crc);
        }
        else
        {
            WARN_PKT("Metadata CRC check failed. AU CRC: 0x%X", crc);
        }

        break;
    }

    default:
        ERROR_PKT("Unknown CARID: %u", readValue);
        break;
    };

    SXM_SAFETY_LOG_AU_PACKET(readValue, bufSize);

    return;
}

/************************************************************************
 *                                                                      *
 *            Protocol Level                                            *
 *            ==============                                            *
 *                                                                      *
 ************************************************************************/

int sxm_safety_protocol_start(SafetyService *pService)
{
    if (NULL != service)
    {
        // Already started
        return SXM_E_STATE;
    }

    service = pService;

    return SXM_E_OK;
}

void sxm_safety_protocol_stop(void)
{
    if (service!= NULL) {
        freeRequest(&service->collection);
        service = NULL;
    };
    return;
}

/************************************************************************
 *                                                                      *
 *            User Collection and Extraction Requests                   *
 *            =======================================                   *
 *                                                                      *
 ************************************************************************/

int sxm_safety_protocol_request(SafetyCollection *pCollection,
                                const SXMMBR *pMbr,
                                const SXMPoint *pLocation,
                                SAFETY_REQUEST_CALLBACK notification,
                                ptr usercx)
{
    int rc = SXM_E_OK;

    LOCK(pCollection->mutex);

    switch (0) { default: {

        if (SAF_COLLECTION_STATE_IDLE != pCollection->state)
        {
            WARN_REQ("Request is already created");
            rc = SXM_E_BUSY;
            break;
        }

        // The location is optional. If it is not specified,
        // just use the center of the MBR as the location.
        if (NULL != pLocation)
        {
            if (!sxm_point_valid(pLocation))
            {
                ERROR_REQ("Invalid request point");
                rc = SXM_E_INVAL;
                break;
            }
            pCollection->defaultCenter = *pLocation;
        }
        else
        {
            DEBUG_REQ("Request point is not specified. Set as the MBR center");

            pCollection->defaultCenter.lon = (pMbr->ll.lon + pMbr->ur.lon) / 2;
            pCollection->defaultCenter.lat = (pMbr->ll.lat + pMbr->ur.lat) / 2;
        }

        pCollection->mbr = *pMbr;
        pCollection->notification = notification;
        pCollection->usercx = usercx;

        // Prepare request data
        rc = prepareNewRequest(pCollection);
        if (SXM_E_OK != rc)
        {
            ERROR_REQ("Failed to create new request");
            break;
        }

        pCollection->state = SAF_COLLECTION_STATE_ACTIVE;
    }}

    UNLOCK(pCollection->mutex);

    return rc;
}

int sxm_safety_protocol_modify(SafetyCollection *pCollection,
                               const SXMMBR *pMbr,
                               const SXMPoint *pLocation)
{
    int rc = SXM_E_OK;
    int modificationRequired = 0;

    LOCK(pCollection->mutex);

    switch (0) { default: {

        if (SAF_COLLECTION_STATE_ACTIVE != pCollection->state)
        {
            if (SAF_COLLECTION_STATE_IDLE == pCollection->state)
            {
                rc = SXM_E_INVAL;
            }
            else if (SAF_COLLECTION_STATE_EXTRACTING == pCollection->state)
            {
                rc = SXM_E_BUSY;
            }
            else
            {
                rc = SXM_E_STATE;
            }
            WARN_REQ("Trying to modify request in the "
                     "inappropriate state = %d", pCollection->state);
            break;
        }

        if (NULL != pMbr)
        {
            if (!sxm_mbr_valid(pMbr))
            {
                ERROR_REQ("Invalid request MBR");
                rc = SXM_E_INVAL;
                break;
            }
            // Set new MBR if required
            if (0 != memcmp(&pCollection->mbr,
                            pMbr, sizeof(SXMMBR)))
            {
                pCollection->mbr = *pMbr;
                modificationRequired = 1;

                DEBUG_REQ("Request MBR is modified");
            }
            else
            {
                DEBUG_REQ("Request MBR is not changed");
            }
        }
        else
        {
            DEBUG_REQ("Request MBR is not specified");
        }

        if (NULL != pLocation)
        {
            if (!sxm_point_valid(pLocation))
            {
               ERROR_REQ("Invalid request point");
               rc = SXM_E_INVAL;
               break;
            }
            // Set new sorting point if required
            if (0 != memcmp(&pCollection->defaultCenter,
                            pLocation, sizeof(SXMPoint)))
            {
                pCollection->defaultCenter = *pLocation;
                modificationRequired = 1;

                DEBUG_REQ("Request point is modified");
            }
            else
            {
                DEBUG_REQ("Request point is not changed");
            }
        }
        else
        {
            DEBUG_REQ("Request point is not specified");
        }

        if (modificationRequired)
        {
            rc = prepareNewRequest(pCollection);
            if (SXM_E_OK != rc)
            {
                ERROR_REQ("Failed to update request");
            }
        }
        else
        {
            DEBUG_REQ("Request modification is not required");
        }

    }}

    UNLOCK(pCollection->mutex);

    return rc;
}

int sxm_safety_protocol_remove_request(SafetyCollection *pCollection)
{
    int rc = SXM_E_OK;

    LOCK(pCollection->mutex);

    if (SAF_COLLECTION_STATE_IDLE == pCollection->state)
    {
        WARN_REQ("There is no active request");
        rc = SXM_E_INVAL;
    }
    else
    {
        freeRequest(pCollection);

        DEBUG_REQ("Request is removed");
    }

    UNLOCK(pCollection->mutex);

    return rc;
}

int sxm_safety_protocol_begin(SafetyCollection *pCollection,
                              const SXMPoint *pLocation)
{
    int rc = SXM_E_OK;

    LOCK(pCollection->mutex);

    switch (0) { default: {

        if (SAF_COLLECTION_STATE_ACTIVE != pCollection->state)
        {
            if (SAF_COLLECTION_STATE_IDLE == pCollection->state)
            {
                rc = SXM_E_INVAL;
            }
            else if (SAF_COLLECTION_STATE_EXTRACTING == pCollection->state)
            {
                rc = SXM_E_BUSY;
            }
            else
            {
                rc = SXM_E_STATE;
            }
            break;
        }

        if (NULL != pLocation)
        {
            if (!sxm_point_valid(pLocation))
            {
               rc = SXM_E_INVAL;
               break;
            }
        }
        else
        {
            // Use the default sorting point
            pLocation = &pCollection->defaultCenter;
        }

        if (0 == pCollection->numCollectedRecords)
        {
            rc = SXM_E_NOENT;
            break;
        }

        if (0 != memcmp(&pCollection->recentCenter,
                        pLocation, sizeof(SXMPoint)))
        {
            // Recalculate distances from new sorting point
            rebuildDistances(pCollection, pLocation);
            // Rebuild new locations indexes list sorted by distance
            sortRecordsByDistance(pCollection);
            // Save recent sorting point
            pCollection->recentCenter = *pLocation;
        }

        // Set initial list position
        pCollection->extractionIndex = 0;
        // Update state
        pCollection->state = SAF_COLLECTION_STATE_EXTRACTING;

    }}

    UNLOCK(pCollection->mutex);

    return rc;
}

int sxm_safety_protocol_extract(SafetyCollection *pCollection,
                                SXMCameraObject *pRet)
{
    int rc = SXM_E_OK;
    SafetyDbLocRecord *pLocRecord = NULL;
    uint locRecordIndex = 0;
    byte dbUnit = SAFETY_UNIT_MILES;
    byte systemUnit = SAFETY_UNIT_MILES;
    SXMSdkConfig config;

    LOCK(pCollection->mutex);

    switch (0) { default: {

        if (SAF_COLLECTION_STATE_EXTRACTING != pCollection->state)
        {
            if (SAF_COLLECTION_STATE_IDLE == pCollection->state)
            {
                rc = SXM_E_INVAL;
            }
            else
            {
                rc = SXM_E_STATE;
            }
            break;
        }

        if (pCollection->extractionIndex ==
            pCollection->numCollectedRecords)
        {
            rc = SXM_E_NOENT;
            break;
        }

        locRecordIndex =
            pCollection->pSortedLocRefs[pCollection->extractionIndex];
        pLocRecord = &pCollection->pLocRecords[locRecordIndex];

        // Extract current entry
        rc = safety_db_extract_location(pLocRecord->regionId,
                                        pLocRecord->locationId,
                                        &dbUnit, pRet);
        if (SXM_E_OK != rc)
        {
            break;
        }

        // Convert speed if required
        sxm_sdk_get_config(&config);
        systemUnit = (SXM_SDK_UNIT_METRIC == config.unit) ?
                      SAFETY_UNIT_KILOMETERS : SAFETY_UNIT_MILES;
        if (dbUnit != systemUnit)
        {
            rc = convertSpeed(pRet, dbUnit, systemUnit);
            if (SXM_E_OK != rc)
            {
                break;
            }
        }

        // Convert distance
        pRet->distance =
            sxm_point_true_distance(pLocRecord->linearDistance);

        // Move to the next entry
        pCollection->extractionIndex++;

    }}

    UNLOCK(pCollection->mutex);

    return rc;
}

int sxm_safety_protocol_end(SafetyCollection *pCollection)
{
    int rc = SXM_E_OK;

    LOCK(pCollection->mutex);

    switch (0) { default: {

        if (SAF_COLLECTION_STATE_IDLE == pCollection->state)
        {
            rc = SXM_E_INVAL;
            break;
        }
        else if (SAF_COLLECTION_STATE_EXTRACTING != pCollection->state)
        {
            rc = SXM_E_STATE;
            break;
        }

        pCollection->state = SAF_COLLECTION_STATE_ACTIVE;

        if (0 != (pCollection->flags & SAF_REQUEST_FLAG_UPDATING))
        {
            // RFD update is in progress.
            // Nothing else to do at this point.
            DEBUG_REQ("RFD update is in progress. "
                      "DB shall be updated after RFD update completion");
            break;
        }

        // Check if database was updated during extraction.
        // If so, it needs to be reloaded at this point.

        if (0 == (pCollection->flags & SAF_REQUEST_FLAG_DB_RELOAD_PENDING))
        {
            // DB was not updated during extraction.
            // Noting else to do at this point.
            DEBUG_REQ("DB was not updated during extraction");
            break;
        }

        DEBUG_REQ("DB was updated during extraction");

        // Reset flag
        pCollection->flags &= (uint)~SAF_REQUEST_FLAG_DB_RELOAD_PENDING;

        // DB was updated, so it should be reloaded
        rc = safety_db_commit(NULL);
        if (SXM_E_OK != rc)
        {
            break;
        }

        // Request should be reloaded as well
        rc = prepareNewRequest(pCollection);
        if (SXM_E_OK != rc)
        {
            ERROR_REQ("Failed to update request data");
            break;
        }

        DEBUG_REQ("Request data is updated");

        // Check if notification is pending
        if (0 != (pCollection->flags & SAF_REQUEST_FLAG_NOTIFICATION_PENDING))
        {
            DEBUG_REQ("One of requested regions is updated");

            /* Send the message to call notification callback in the service thread */
            rc = sxm_lli_send_event(service->lli,
                                    &pCollection,
                                    SAFETY_NOTIFICATION,
                                    sizeof(pCollection));
            if (SXM_E_OK != rc)
            {
                ERROR_LLI("Failed to send SAFETY_NOTIFICATION message (%s)",
                          sxm_sdk_format_result(rc));
            }
        }
    }}

    UNLOCK(pCollection->mutex);

    return rc;
}

int sxm_safety_protocol_handle_update_start(SafetyCollection *pCollection)
{
    int rc = SXM_E_OK;

    LOCK(pCollection->mutex);

    if (0 == (pCollection->flags & SAF_REQUEST_FLAG_UPDATING))
    {
        pCollection->flags |= SAF_REQUEST_FLAG_UPDATING;

        // DB_RELOAD_PENDING flag means transaction is still opened
        if (0 == (pCollection->flags & SAF_REQUEST_FLAG_DB_RELOAD_PENDING))
        {
            rc = safety_db_begin_transaction(NULL);
            if (SXM_E_OK != rc)
            {
                ERROR_REQ("Failed to begin DB transaction");
            }
        }
        else
        {
            DEBUG_REQ("Transaction is still opened. DB reload is pending");
        }
    }

    UNLOCK(pCollection->mutex);

    return rc;
}

void sxm_safety_protocol_handle_region_update(SafetyCollection *pCollection,
                                              ushort regionId)
{
    LOCK(pCollection->mutex);

    if (SAF_COLLECTION_STATE_IDLE != pCollection->state)
    {
        uint idx = 0;
        // Check if the updated region relates to the current request
        for (idx = 0; idx < SAF_NUM_LOADED_REGIONS_MAX; idx++)
        {
            if (regionId == pCollection->loadedRegions[idx])
            {
                // Add flag indicating notification is pending
                pCollection->flags |= SAF_REQUEST_FLAG_NOTIFICATION_PENDING;

                DEBUG_REQ("Requested Region %u is updated. Notification is pending",
                          regionId);

                break;
            }
        }
    }

    UNLOCK(pCollection->mutex);

    return;
}

void sxm_safety_protocol_handle_update_cancel(SafetyCollection *pCollection)
{
    LOCK(pCollection->mutex);

    // Reset appropriate flags
    pCollection->flags &= (uint)~(SAF_REQUEST_FLAG_UPDATING |
                                  SAF_REQUEST_FLAG_DB_RELOAD_PENDING |
                                  SAF_REQUEST_FLAG_NOTIFICATION_PENDING);

    if (SXM_E_OK != safety_db_cancel_transaction())
    {
        ERROR_REQ("Failed to cancel DB transaction");
    }

    UNLOCK(pCollection->mutex);

    return;
}

int sxm_safety_protocol_handle_update_completion(SafetyCollection *pCollection)
{
    int rc = SXM_E_OK;

    LOCK(pCollection->mutex);

    switch (0) { default: {

        if (0 == (pCollection->flags & SAF_REQUEST_FLAG_UPDATING))
        {
            WARN_REQ("Update has not been started");
            rc = SXM_E_STATE;
            break;
        }

        // Reset flag
        pCollection->flags &= (uint)~SAF_REQUEST_FLAG_UPDATING;

        if (SAF_COLLECTION_STATE_EXTRACTING == pCollection->state)
        {
            // User data shall be reloaded on extraction completion

            DEBUG_REQ("Extraction is in progress. "
                      "DB shall be updated on extraction completion");

            pCollection->flags |= SAF_REQUEST_FLAG_DB_RELOAD_PENDING;
            rc = SXM_E_BUSY;
            break;
        }

        // Reset flag
        pCollection->flags &= (uint)~SAF_REQUEST_FLAG_DB_RELOAD_PENDING;

        rc = safety_db_commit(NULL);
        if (SXM_E_OK != rc)
        {
            break;
        }

        // If request is active, it should be renewed
        if (SAF_COLLECTION_STATE_IDLE == pCollection->state)
        {
            // Nothing else to do at this point
            DEBUG_REQ("There is no active request. Request data reload is not required");
            break;
        }

        rc = prepareNewRequest(pCollection);
        if (SXM_E_OK != rc)
        {
            ERROR_REQ("Failed to update request data");
            break;
        }

        DEBUG_REQ("Request data is updated");

        /* Check if notification is pending */
        if (0 != (pCollection->flags & SAF_REQUEST_FLAG_NOTIFICATION_PENDING))
        {
            DEBUG_REQ("One of requested regions is updated");

            /* Send the message to call notification callback in the service thread */
            rc = sxm_lli_send_event(service->lli,
                                    &pCollection,
                                    SAFETY_NOTIFICATION,
                                    sizeof(pCollection));
            if (SXM_E_OK != rc)
            {
                ERROR_LLI("Failed to send SAFETY_NOTIFICATION message (%s)",
                          sxm_sdk_format_result(rc));
            }
        }
    }}

    UNLOCK(pCollection->mutex);

    return rc;
}

/*******************************************************************************
* This is the Service Message handler.
* This function runs once the message has come to via the service's monitor
* queue. Possible messages include:
*
* #SAFETY_RFD_DONE - this indicates an RFD collection has taken place and all
* related data have been released.
*
* \param[in] msgType message type
* \param[in] msgSize message size
* \param[in] pData   Pointer to message data.
*
********************************************************************************/
void sxm_safety_msg_hander(uint msgType, uint msgSize, void *pData) {
    UNUSED_VAR(msgSize);
    if (msgType == SAFETY_RFD_DONE) {
        /* Move back to idle state */
        byte carId = *(byte *)pData;
        if (carId == SAFETY_CARID_SHORT_TERM_UPDATE) {
            service->stuStatus.state = SAFETY_RFD_STATE_IDLE;
        }
        else if (carId == SAFETY_CARID_LONG_TERM_UPDATE) {
            service->ltuStatus.state = SAFETY_RFD_STATE_IDLE;
        }
    }
    else if (msgType == SAFETY_NOTIFICATION) {
        callPendingNotification(*(SafetyCollection**)pData);
    }
    else {
        DEBUG_API("Unknown message %u", msgType);
    }
}

#endif //SXM_USE_SAFETY
