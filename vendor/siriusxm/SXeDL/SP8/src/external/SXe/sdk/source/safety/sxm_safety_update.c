/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 * 
 * \file sxm_safety_update.c
 * \author Leslie French, Sergey Kotov
 * \date 8/20/2013
 *
 * Apply the update file to the saved database for Safety Cameras
 *
 ******************************************************************************/
#include <sxm_build.h>
#if SXM_USE_SAFETY

#define DEBUG_TAG "safety"

#include "sxm_safety_internal.h"

/* Special debug macros */
#define SXM_SAFETY_LOG_RFD_DATA_COMPLETE(_carId, _fileName, _updateVersion) \
    EVENT_UPD("PROCESSED UPDATE (CARID: %u, FILE: %s, Version: %u", (_carId), (_fileName), (_updateVersion))

// Offset size coding values
// 0 - 10 bits; 1 - 14 bits; 2 - 18 bits; 3 - 22 bits
byte offsetSizeValues[SAFETY_OSIZE_VAL_MAX + 1] = {10, 14, 18 ,22};

typedef struct
{
    ushort version;
    uint fileOffset;
} SafetyPartitionHeader;

typedef struct
{
    ushort verMin;
    byte flags;
    ushort numPartitions;
    SafetyPartitionHeader *pPartList;
} SafetyUpdateFileHeader;

typedef struct
{
    byte updateCarId;
    ushort updateFileVersion;

    // Temporary data used during update processing
    SafetyUpdateFileHeader updateFileHeader;
    ushort regionId;
    byte locIdSize;
    ushort subRegion;
    ushort division;
    ushort subDivision;
    SafetyDbLocationEntry tmpLocEntry;
    int updateResult;
    ushort dbVersion;
    ushort partNum;
} SafetyUpdateDescriptor;


static SafetyService *service = NULL;
static SafetyUpdateDescriptor *updateDesc = NULL;


static BOOL isPartitionRequired(ushort currentVersion,
                                ushort partitionVersion,
                                ushort updateVersion)
{
    if (currentVersion > updateVersion)
    {
        if (partitionVersion <= updateVersion)
        {
            // Partition is required
            return 1;
        }
        else if (partitionVersion > currentVersion)
        {
            // Partition is required
            return 1;
        }
    }
    else if (currentVersion < updateVersion)
    {
        if (partitionVersion <= updateVersion &&
            partitionVersion > currentVersion)
        {
            // Partition is required
            return 1;
        }
    }

    // Partition is not required
    return 0;
}

static void safetyFreeUpdateFileHeader(SafetyUpdateFileHeader *pHeader)
{
    if (NULL != pHeader->pPartList)
    {
        sxe_free(pHeader->pPartList);
        pHeader->pPartList = NULL;
    }

    return;
}

static int safetyReadUpdateFileHeader(SXMBitBuff *pkt,
                                      SafetyUpdateFileHeader *pHeader)
{
    ushort partNum = 0;

    // Minimal Version
    NEXT_TO(ushort, pHeader->verMin, SAFETY_VER_MIN_BITLEN);
    // File Header Flags
    NEXT_TO(byte, pHeader->flags, SAFETY_FLAGS_BITLEN);
    // Number of Partitions in the File
    NEXT_TO_ADD(ushort, pHeader->numPartitions, SAFETY_PARTITIONS_BITLEN, 1);

    if (pkt->err)
    {
        return SXM_E_CORRUPT;
    }

    // Allocate partitions list
    pHeader->pPartList = (SafetyPartitionHeader*)
        sxe_calloc(pHeader->numPartitions, sizeof(SafetyPartitionHeader));
    if (NULL == pHeader->pPartList)
    {
        return SXM_E_NOMEM;
    }

    // Partitions
    for (partNum = 0; partNum < pHeader->numPartitions; partNum++)
    {
        // Partition Version
        NEXT_TO(ushort, pHeader->pPartList[partNum].version,
                SAFETY_UPDATE_VER_BITLEN);
        // Partition Offset In The File
        NEXT(pHeader->pPartList[partNum].fileOffset,
             SAFETY_PAR_INDEX_BITLEN);
    }

    if (pkt->err)
    {
        safetyFreeUpdateFileHeader(pHeader);
        return SXM_E_CORRUPT;
    }

    return SXM_E_OK;
}

static int safetyProcessAlertTypeUpdate(SXMBitBuff *pkt)
{
    // NOTE: Transaction must be already started

    byte numTypes = 0;
    byte updateType = 0;
    byte typeCode = 0;
    int rc = SXM_E_OK;
    char description[SAFETY_DESCRIPTION_LEN_MAX];
    SafetyDbUpdateType eUpdateType = SAFETY_DB_UPDATE_INVALID;

    DEBUG_UPD("========== UPDATING ALERT TYPES ==========");

    // Number of Alert Type updates
    NEXT_TO_ADD(byte, numTypes, SAFETY_TYPE_NUM_BITLEN, 1);

    if (pkt->err)
    {
        ERROR_UPD("Failed to read Number of Alert Type updates");
        return SXM_E_CORRUPT;
    }

    while (numTypes-- > 0)
    {
        rc = safety_db_begin_alert_types_update();
        if (SXM_E_OK != rc)
        {
            ERROR_UPD("Failed to begin Alert Types update");
            break;
        }

        // Read Update Type
        NEXT_TO(byte, updateType, SAFETY_TUTYPE_BITLEN);
        // Read Alert Type Code
        NEXT_TO(byte, typeCode, SAFETY_TYPE_BITLEN);

        if (pkt->err)
        {
            ERROR_UPD("Failed to read Alert Type Code");
            rc = SXM_E_CORRUPT;
            break;
        }

        if (SAFETY_TUTYPE_DELETE == updateType)
        {
            eUpdateType = SAFETY_DB_UPDATE_DELETE;
        }
        else if (SAFETY_TUTYPE_NEW == updateType)
        {
            eUpdateType = SAFETY_DB_UPDATE_NEW;
        }
        else if (SAFETY_TUTYPE_MODIFY == updateType)
        {
            eUpdateType = SAFETY_DB_UPDATE_MODIFY;
        }
        else
        {
            ERROR_UPD("Invalid TUTYPE: %u", updateType);
            rc = SXM_E_CORRUPT;
            break;
        }

        if (SAFETY_DB_UPDATE_DELETE != eUpdateType)
        {
            // Alert Type Description
            rc = BAUDOT(description,
                        BAUDOT_MODE_START_WITH_LETTERS,
                        SAFETY_DESC_SYMBOLS_MAX,
                        SAFETY_DESCRIPTION_LEN_MAX);
            if (SXM_E_OK != rc)
            {
                ERROR_UPD("Failed to read Alert Type Description");
                break;
            }
        }

        rc = safety_db_update_alert_type(eUpdateType,
                                         typeCode,
                                         description);
        if (SXM_E_OK != rc)
        {
            ERROR_UPD("Failed to update Alert Type Description");
            break;
        }

        rc = safety_db_complete_alert_types_update();
        if (SXM_E_OK != rc)
        {
            ERROR_UPD("Failed to complete Alert Types update");
            break;
        }
    }

    if (SXM_E_OK != rc)
    {
        safety_db_cancel_alert_types_update();
    }

    return rc;
}

static void safetyCalculateLocation(ushort region,
                                    ushort subRegion,
                                    ushort division,
                                    ushort subDivision,
                                    fix *pLon, fix *pLat)
{
    fix d1;

    *pLon = sxm_fix_int(-168 + 2*(region >> 5));
    *pLat = sxm_fix_int(12 + 2*(region & 31));

    d1 = sxm_fix_int(1) >> 3;
    *pLat += (subRegion & 15) * d1;
    *pLon += (subRegion >> 4) * d1;

    d1 >>= 4;
    *pLat += (division & 15) * d1;
    *pLon += (division >> 4) * d1;

    d1 >>= 6;
    *pLat += (subDivision & 63)*d1;
    *pLon += (subDivision >> 6)*d1;

    return;
}

// Function returns:
//              0 - in case of no location changes
// positive value - if location is read successfully
// negative value - in case of reading error
static int safetyReadGeoLocation(SXMBitBuff *pkt,
                                 fix *pLon, fix *pLat)
{
    byte locPreamble = 0;

    // Location Preamble
    NEXT_TO(byte, locPreamble, SAFETY_LOC_PREAMBLE_BITLEN);

    if (pkt->err)
    {
        // Return error
        return -1;
    }

    if (SAFETY_LOC_PREAMBLE_NO_CHANGE == locPreamble)
    {
        return 0;
    }

    // Sub-region
    if (SAFETY_LOC_PREAMBLE_SUBREGION == locPreamble)
    {
        NEXT_TO(ushort, updateDesc->subRegion, SAFETY_LOC_SUBREGION_BITLEN);
    }
    // Division
    if (SAFETY_LOC_PREAMBLE_DIVISION == locPreamble ||
        SAFETY_LOC_PREAMBLE_SUBREGION == locPreamble)
    {
        NEXT_TO(ushort, updateDesc->division, SAFETY_LOC_DIVISION_BITLEN);
    }
    // Sub-division
    NEXT_TO(ushort, updateDesc->subDivision, SAFETY_LOC_SUBDIVISION_BITLEN);

    if (pkt->err)
    {
        // Return error
        return -1;
    }

    // Convert to longitude and latitude
    safetyCalculateLocation(updateDesc->regionId,
                            updateDesc->subRegion,
                            updateDesc->division,
                            updateDesc->subDivision,
                            pLon, pLat);

    return 1;
}

// Find appropriate sub-location in the location entry
// If found, pSublocEntry will point to an existing entry in pLocEntry
// If not found, pSublocEntry will point to a newly added entry
// or will be NULL depending on existingOnly argument
static SafetyDbSublocationEntry * safetyGetSublocEntry(SafetyDbLocationEntry *pLocEntry,
                                                       byte sublocId, byte existingOnly)
{
    byte sublocIdx = 0;

    for (sublocIdx = 0; sublocIdx < pLocEntry->subCount; sublocIdx++)
    {
        if (sublocId == pLocEntry->sublocations[sublocIdx].Id)
        {
            DEBUG_UPD("Found Sub-location %u", sublocId);
            return &pLocEntry->sublocations[sublocIdx];
        }
    }

    // Try to add new entry if required
    if (0 != existingOnly)
    {
        DEBUG_UPD("Sub-location %u not found", sublocId);
        return NULL;
    }
    else if (SAFETY_NUM_SUB_LOCATIONS_MAX <= pLocEntry->subCount)
    {
        ERROR_UPD("There is no available slot for new sub-location");
        return NULL;
    }

    pLocEntry->sublocations[pLocEntry->subCount].Id = sublocId;

    DEBUG_UPD("Added Sub-location %u at index %u",
        sublocId, pLocEntry->subCount);

    return &pLocEntry->sublocations[pLocEntry->subCount++];
}

static void extractSublocationOffset(uint srcOffsetValue,
                                     byte offsetSize,
                                     short *pLatOffset,
                                     short *pLonOffset)
{
    // Most Significant Sub-field of the OFFSET field
    // represents the Latitude offset.
    // Least Significant Sub-field represents the Longitude offset.
    // In each Sub-field, the MSB provides the sign bit,
    // where a 0 is a positive value and a '1' is a negative value.
    // The remainder of the Sub-field provides the offset magnitude,
    // where each increment is 1/32,768th of a degree
    // (0.00003052 degrees), or approximately 12 feet.

    ushort signBitMask = (ushort)(1 << (offsetSize - 1));

    // Latitude offset
    short subField = (short)(srcOffsetValue >> offsetSize);
    *pLatOffset = (short)(subField & (signBitMask - 1));
    if (0 != (subField & signBitMask))
    {
        *pLatOffset = (short)(-(*pLatOffset));
    }

    // Longitude offset
    *pLonOffset = (short)(srcOffsetValue & (signBitMask - 1U));
    if (0 != (srcOffsetValue & signBitMask))
    {
        *pLonOffset = (short)(-(*pLonOffset));
    }

    return;
}

static int safetyProcessSublocation(SXMBitBuff *pkt,
                                    byte offsetSize,
                                    SafetyDbSublocationEntry *pSublocEntry)
{
    uint offsetVal = 0;

    // Alert Type
    if (FLAG())
    {
        NEXT_TO(byte, pSublocEntry->typeCode, SAFETY_ALERT_TYPE_BITLEN);
    }

    // Sub-location offset
    if (FLAG())
    {
        NEXT(offsetVal, offsetSize);

        if (pkt->err)
        {
            return SXM_E_CORRUPT;
        }

        // Read sub-location offset
        extractSublocationOffset(offsetVal, offsetSize >> 1,
                                 &pSublocEntry->latOffset,
                                 &pSublocEntry->lonOffset);
    }

    // Direction of Approach
    if (FLAG())
    {
        NEXT_TO(ushort, pSublocEntry->direction, SAFETY_DIR_BITLEN);
        if (pSublocEntry->direction > SAFETY_DIR_FIELD_VAL_MAX) {
            ERROR_UPD("Invalid DIR value: %u > max (%u)",
                      pSublocEntry->direction, SAFETY_DIR_FIELD_VAL_MAX);
            return SXM_E_CORRUPT;
        }
        pSublocEntry->direction =
            (ushort)(pSublocEntry->direction * SAFETY_DIR_LSB_VALUE);
    }

    // Speed#1
    if (FLAG())
    {
        NEXT_TO_ADD(ushort, pSublocEntry->speed1, SAFETY_SPEED_BITLEN, 1);
        pSublocEntry->speed1 =
            (ushort)(pSublocEntry->speed1 * SAFETY_SPEED_LSB_VALUE);
    }

    // Speed#2
    if (FLAG())
    {
        NEXT_TO_ADD(ushort, pSublocEntry->speed2, SAFETY_SPEED_BITLEN, 1);
        pSublocEntry->speed2 =
            (ushort)(pSublocEntry->speed2 * SAFETY_SPEED_LSB_VALUE);
    }

    if (pkt->err)
    {
        return SXM_E_CORRUPT;
    }

    return SXM_E_OK;
}

static int safetyProcessLocation(SXMBitBuff *pkt)
{
    // NOTE: Transaction and region update must be already started

    // Temporary location data
    SafetyDbLocationEntry *pLocEntry = &updateDesc->tmpLocEntry;
    SafetyDbSublocationEntry *pSublocEntry = NULL;
    byte updateType;
    SafetyDbUpdateType eUpdateType = SAFETY_DB_UPDATE_INVALID;
    byte updatable = 1; // Set to 0 if location entry doesn't exist in the DB
    uint locationId;
    byte sublocId;
    int rc = SXM_E_OK;
    byte offsetSize;
    byte numSublocations = 0;

    // Location Update Type
    NEXT_TO(byte, updateType, SAFETY_UTYPE_BITLEN);
    if (pkt->err)
    {
        ERROR_UPD("Failed to read Location Update Type");
        return SXM_E_CORRUPT;
    }
    else if (SAFETY_UTYPE_END_OF_LIST == updateType)
    {
        return SXM_E_NOENT;
    }

    // Alert Location ID
    NEXT(locationId, updateDesc->locIdSize);
    if (pkt->err)
    {
        ERROR_UPD("Failed to read Alert Location ID");
        return SXM_E_CORRUPT;
    }

    // Clean location entry data
    memset(pLocEntry, 0, sizeof(SafetyDbLocationEntry));

    // Check update type
    if (SAFETY_UTYPE_DELETE == updateType)
    {
        DEBUG_UPD("Deleting location %u", locationId);

        rc = safety_db_update_location(SAFETY_DB_UPDATE_DELETE,
                                       locationId, NULL);
        if (SXM_E_NOENT == rc)
        {
            // It's ok if entry doesn't exist in the DB
            rc = SXM_E_OK;
        }
        return rc;
    }
    else if (SAFETY_UTYPE_NEW == updateType)
    {
        DEBUG_UPD("Adding new location %u", locationId);

        eUpdateType = SAFETY_DB_UPDATE_NEW;
    }
    else if (SAFETY_UTYPE_MODIFY == updateType)
    {
        DEBUG_UPD("Modifying location %u", locationId);

        // Read location entry from DB
        rc = safety_db_read_location(updateDesc->regionId, locationId, pLocEntry);
        if (SXM_E_NOENT == rc)
        {
            updatable = 0;
            rc = SXM_E_OK;
        }
        else if (SXM_E_OK != rc)
        {
            return rc;
        }

        eUpdateType = SAFETY_DB_UPDATE_MODIFY;
    }
    else
    {
        ERROR_UPD("Invalid UTYPE: %u", updateType);

        return SXM_E_ERROR;
    }

    // Read and decode geo-location
    rc = safetyReadGeoLocation(pkt,
                               &pLocEntry->fixLon,
                               &pLocEntry->fixLat);
    if (rc < 0)
    {
        ERROR_UPD("Failed to read geo-location");
        return SXM_E_CORRUPT;
    }
    else
    {
        rc = SXM_E_OK;
    }

    // Offset Field Size
    NEXT_TO(byte, offsetSize, SAFETY_OSIZE_BITLEN);
    if (pkt->err || offsetSize > SAFETY_OSIZE_VAL_MAX)
    {
        ERROR_UPD("Failed to read OSIZE");
        return SXM_E_CORRUPT;
    }
    offsetSize = offsetSizeValues[offsetSize];

    // Descriptive text for the Alert Location
    if (FLAG())
    {
        BAUDOT(pLocEntry->desc,
               BAUDOT_MODE_START_WITH_LETTERS,
               SAFETY_DESC_SYMBOLS_MAX,
               SAFETY_DESCRIPTION_LEN_MAX);
    }

    // Units of measure of Speed Limit
    if (FLAG())
    {
        NEXT_TO(byte, pLocEntry->unit, SAFETY_UNIT_BITLEN);
    }

    // Number of Sub-locations
    if (FLAG())
    {
        NEXT_TO_ADD(byte, numSublocations, SAFETY_NOSUB_BITLEN, 1);
    }

    if (pkt->err)
    {
        ERROR_UPD("Failed to read location info");
        return SXM_E_CORRUPT;
    }

    // Process sub-locations
    while (numSublocations-- > 0)
    {
        // Sub-location ID
        if (FLAG())
        {
            NEXT_TO(byte, sublocId, SAFETY_SUBID_BITLEN);
        }
        else
        {
            break;
        }

        // Find appropriate sub-location in the location entry.
        // If found, pSublocEntry will point to an existing entry in pLocEntry.
        // If not found, pSublocEntry will point to a newly added entry
        // or will be NULL if maximum number of sublocations exceeds.
        pSublocEntry = safetyGetSublocEntry(pLocEntry, sublocId, 0);
        if (NULL == pSublocEntry)
        {
            rc = SXM_E_ERROR;
            break;
        }

        // Read data and update sub-location entry
        rc = safetyProcessSublocation(pkt, offsetSize, pSublocEntry);
        if (SXM_E_OK != rc)
        {
            break;
        }
    }

    // Extra data (skip as not required)
    if (FLAG())
    {
        uint byteCount = 0;

        NEXT(byteCount, SAFETY_EXTCNT_BITLEN) + 1;
        while (byteCount--)
        {
            SKIP(SXM_ARCH_BITS_IN_BYTE);
        }
    }

    if (pkt->err)
    {
        rc = SXM_E_CORRUPT;
    }

    if (SXM_E_OK != rc)
    {
        ERROR_UPD("Failed to process location entry");
        return rc;
    }

    if (updatable)
    {
        DEBUG_UPD("Updating location %u. Update type: %d",
            locationId, eUpdateType);

        rc = safety_db_update_location(eUpdateType, locationId, pLocEntry);
    }

    return rc;
}

static int safetyProcessRegion(SXMBitBuff *pkt)
{
    int rc = SXM_E_OK;

    // Region ID
    NEXT_TO(ushort, updateDesc->regionId, SAFETY_AREGION_BITLEN);
    // Size of Location ID Field
    NEXT_TO_ADD(byte, updateDesc->locIdSize, SAFETY_IDSIZE_BITLEN, 1);

    if (pkt->err)
    {
        ERROR_UPD("Failed to read Region ID");
        return SXM_E_CORRUPT;
    }

    DEBUG_UPD("========== UPDATING REGION %u ==========",
              updateDesc->regionId);

    // Prepare for region update
    rc = safety_db_begin_region_update(updateDesc->regionId);
    if (SXM_E_OK != rc)
    {
        ERROR_UPD("Failed to begin Region %u update",
            updateDesc->regionId);
        return rc;
    }

    updateDesc->subRegion = 0;
    updateDesc->division = 0;
    updateDesc->subDivision = 0;

    while ((rc = safetyProcessLocation(pkt)) == SXM_E_OK);

    if (SXM_E_NOENT == rc)
    {
        // All entries are successfully processed
        rc = safety_db_complete_region_update();
    }
    else
    {
        // Something's wrong. Discard changes.
        safety_db_cancel_region_update();

        ERROR_UPD("REGION %u UPDATE IS CANCELLED",
            updateDesc->regionId);
    }

    DEBUG_UPD("REGION %u UPDATE IS COMPLETED WITH RESULT: %s",
              updateDesc->regionId, sxm_sdk_format_result(rc));

    return rc;
}

static int safetyProcessLocationUpdate(SXMBitBuff *pkt)
{
    ushort numRegions;
    int rc = SXM_E_OK;

    // Each partition includes several regions

    // Regions Count
    NEXT_TO_ADD(ushort, numRegions, SAFETY_RCOUNT_BITLEN, 1);
    if (0 != pkt->err)
    {
        ERROR_UPD("Failed to read regions count");
        return SXM_E_CORRUPT;
    }

    while (numRegions-- > 0)
    {
        rc = safetyProcessRegion(pkt);
        if (SXM_E_OK == rc)
        {
            // If active request includes updated region,
            // the user shall be notified after update completion.
            sxm_safety_protocol_handle_region_update(&service->collection,
                                                     updateDesc->regionId);
        }
        else
        {
            ERROR_UPD("Region processing failed");
            return rc;
        }
    }

    return SXM_E_OK;
}

/***************************************************************************//**
 * This function is called to process a single partition in update.
 *
 *  \param[in] rfd       RFD metadata 
 *  \param[in] pkt       SXMBitBuff address
 *  \param[in] pArg      User data pointer
 *
 *  \retval SXM_E_OK      Iteration passed successfully
 *  \retval SXM_E_STATE   Service is stopping, need to interrupt
 *  \retval SXM_E_NOENT   Update is fully processed
 *  \retval SXM_E_PIPE    Cannot read or store file contents
 *  \retval SXM_E_CORRUPT Cannot read update
 *  \retval SXM_E_NOMEM   Not enough space in DB
 *
 *  \note this function runs in RFD thread context
 *
 *****************************************************************************/
int sxm_safety_update_process(const SXMRfdMetadata *pMetaData, SXMBitBuff *pkt,
    ptr pArg)
{
    int rc = SXM_E_OK;
    SafetyPartitionHeader *pPartHeader = NULL;
    // Changes shall not be committed if alert types are updated only
    BOOL commitUpdate = FALSE;
    SXMStatus status;

    UNUSED_VAR(pArg);

    ENTER_UPD("pMetaData: %p, pkt: %p", pMetaData, pkt);

    (void)sxm_safety_status(&status);
    if (status.service == SXM_SERVICE_STOPPING) {
        updateDesc->updateResult = SXM_E_STATE;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_STATE));
        return SXM_E_STATE;
    }

    if (updateDesc->updateFileHeader.numPartitions <= updateDesc->partNum)
    {
        updateDesc->updateResult = SXM_E_NOENT;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_NOENT));
        return SXM_E_NOENT;
    }

    pPartHeader = &updateDesc->updateFileHeader.pPartList[updateDesc->partNum];

    // Ignore unnecessary partitions
    if (FALSE == isPartitionRequired(updateDesc->dbVersion,
                                     pPartHeader->version,
                                     updateDesc->updateFileVersion))
    {
        DEBUG_UPD("Discarded %s partition %u with version %u older than %u",
            (SAFETY_FLAG_TYPE & updateDesc->updateFileHeader.flags) ?
            "'Alert Types'" : "'Locations'",
            updateDesc->partNum, pPartHeader->version, updateDesc->dbVersion);

        updateDesc->partNum++;
        updateDesc->updateResult = SXM_E_OK;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_OK));
        return SXM_E_OK;
    }
    else
    {
        DEBUG_UPD("Required %s partition %u with version %u newer than %u",
            (SAFETY_FLAG_TYPE & updateDesc->updateFileHeader.flags) ?
            "'Alert Types'" : "'Locations'",
            updateDesc->partNum, pPartHeader->version, updateDesc->dbVersion);
    }

    // Setup bit buffer by appropriate partition's offset
    rc = sxm_bitbuff_seek(pkt, pPartHeader->fileOffset);
    if (0 != rc)
    {
        ERROR_UPD("Failed to setup bit-buffer for partition %u "
            "by offset %u", updateDesc->partNum, pPartHeader->fileOffset);

        updateDesc->updateResult = SXM_E_PIPE;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_PIPE));
        return SXM_E_PIPE;
    }

    // Start update (if not yet started)
    // It includes DB transaction start
    rc = sxm_safety_protocol_handle_update_start(&service->collection);
    if (SXM_E_OK != rc)
    {
        ERROR_UPD("Failed to begin data update");

        updateDesc->updateResult = SXM_E_PIPE;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_PIPE));
        return SXM_E_PIPE;
    }

    // Each partition includes several regions.
    // First partition may contain Alert Types Update
    // depending on the file header flag.

    // Check if the first partition contains an Alert Type Update
    if (SAFETY_FLAG_TYPE & updateDesc->updateFileHeader.flags)
    {
        // Process Alert Types Update
        rc = safetyProcessAlertTypeUpdate(pkt);
        // Reset flag
        updateDesc->updateFileHeader.flags = 0;
    }
    else
    {
        // Process Locations Update
        rc = safetyProcessLocationUpdate(pkt);
        // Now we shall commit changes
        commitUpdate = TRUE;
    }

    if (SXM_E_OK != rc)
    {
        ERROR_UPD("Partition %u processing failed", updateDesc->partNum);
        if ((rc != SXM_E_CORRUPT) && (rc != SXM_E_NOMEM)) {
            /* converting any error other than CORRUPT and NOMEM to PIPE error */
            rc = SXM_E_PIPE;
        }

        updateDesc->updateResult = rc;
        LEAVE_UPD("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    if (FALSE == commitUpdate)
    {
        DEBUG_UPD("Partition %u is applied but not committed yet",
            updateDesc->partNum);

        updateDesc->partNum++;
        updateDesc->updateResult = SXM_E_OK;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_OK));
        return SXM_E_OK;
    }

    // Change DB version
    rc = safety_db_update_version(pPartHeader->version);
    if (SXM_E_OK != rc)
    {
        ERROR_UPD("Failed to save DB version");
        updateDesc->updateResult = SXM_E_PIPE;
        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_PIPE));
        return SXM_E_PIPE;
    }

    DEBUG_UPD("DB Version is changed: %u -> %u",
              updateDesc->dbVersion, pPartHeader->version);

    updateDesc->dbVersion = pPartHeader->version;

    // Complete data update
    // It includes DB commit and active request update
    // Returns SXM_E_BUSY if DB commit is deferred
    rc = sxm_safety_protocol_handle_update_completion(&service->collection);

    if (rc != SXM_E_OK) {
        /* converting any error to PIPE error */
        rc = SXM_E_PIPE;
    }
    else {
        updateDesc->partNum++;
    }

    updateDesc->updateResult = rc;

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}

/***************************************************************************//**
 * This function is invoked by the RFD thread to start the update.
 *
 * \param[in] rfd   SXMRfdMetadata address
 * \param[in] pkt   Update bit buffer
 * \param[in] pArg  User data pointer
 *
 * \retval SXM_E_OK     update start successfully completed
 * \retval SXM_E_NOMEM  heap memory allocation failed
 * \retval SXM_E_PIPE   failed to open file
 * \retval SXM_E_STATE  the callback has been called in wrong state
 *
 * \note this function runs in RFD thread context
 *
 ******************************************************************************/
int sxm_safety_update_start(const SXMRfdMetadata *pMetaData, SXMBitBuff *pkt,
    ptr pArg)
{
    int rc = SXM_E_ERROR;
    BOOL updateRequired = FALSE;
    SafetyUpdateFileHeader *pUpdateHeader;

    UNUSED_VAR(pArg);

    ENTER_UPD("pMetaData: %p, pkt: %p", pMetaData, pkt);

    DEBUG_UPD("RFD FILE:  %s;  SIZE: %u bytes;  COMPRESSION MODE: %u",
        pMetaData->name, pMetaData->size, pMetaData->comp);

    // Allocate update descriptor if not yet allocated
    if (updateDesc == NULL)
    {
        updateDesc =
            (SafetyUpdateDescriptor*)sxe_calloc(1, sizeof(SafetyUpdateDescriptor));
        if (updateDesc == NULL)
        {
            ERROR_UPD("Unable to allocate update descriptor");
            LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_NOMEM));
            // Tell the RFD engine to apply this update later
            return SXM_E_NOMEM;
        }
    }

    // Parse file name and determine if update is required
    updateRequired = sxm_safety_is_update_required(pMetaData, NULL,
        &updateDesc->updateFileVersion, NULL);
    if (FALSE == updateRequired)
    {
        sxe_free(updateDesc);
        updateDesc = NULL;

        LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_UNSUPPORTED));
        // Tell the RFD engine that this update is not needed anymore
        return SXM_E_UNSUPPORTED;
    }

    updateDesc->updateCarId = pMetaData->carid;
    pUpdateHeader = &updateDesc->updateFileHeader;

    // Read Update File Header
    rc = safetyReadUpdateFileHeader(pkt, pUpdateHeader);
    if (SXM_E_OK != rc)
    {
        sxe_free(updateDesc);
        updateDesc = NULL;
        ERROR_UPD("Failed to read update file header");
        LEAVE_UPD("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    DEBUG_UPD("UPDATE HEADER:  VER MIN: %u; FLAGS: 0x%X; NUM PARTITIONS: %u",
        pUpdateHeader->verMin, pUpdateHeader->flags,
        pUpdateHeader->numPartitions);

    // Get DB version
    rc = safety_db_get_version(&updateDesc->dbVersion);
    if (SXM_E_OK != rc)
    {
        ERROR_UPD("Failed to get DB version");
        safetyFreeUpdateFileHeader(pUpdateHeader);
        sxe_free(updateDesc);
        updateDesc = NULL;
        LEAVE_UPD("%s", sxm_sdk_format_result(rc));
        return rc;
    }

    DEBUG_UPD("Current DB Version: %u", updateDesc->dbVersion);

    LEAVE_UPD("%s", sxm_sdk_format_result(SXM_E_OK));
    return SXM_E_OK;
}

/***************************************************************************//**
 * This function is invoked by the RFD thread to apply the update and 
 * deallocate resources
 *
 * \param[in] rfd   SXMRfdMetadata address
 * \param[in] pArg  User data pointer
 *
 *  \retval SXM_E_OK      Processing completed, remove update
 *  \retval SXM_E_STATE   Service is stopping, need to interrupt
 *  \retval SXM_E_NOMEM   Not enough memory to proceed
 *  \retval SXM_E_PIPE    Cannot read or store file contents
 *
 * \note this function runs in RFD thread context
 *
 ******************************************************************************/
int sxm_safety_update_apply(const SXMRfdMetadata *pMetaData, ptr pArg)
{
    int rc = updateDesc->updateResult;

    UNUSED_VAR(pArg);

    ENTER_UPD("pMetaData: %p", pMetaData);

    if ((SXM_E_OK != rc) && (SXM_E_BUSY != rc) &&
        (SXM_E_NOENT != rc) && (SXM_E_STATE != rc))
    {
        // Something's wrong. Discard changes.
        ERROR_UPD("Data update is unsuccessful. Discard changes");
        sxm_safety_protocol_handle_update_cancel(&service->collection);
    }

    safetyFreeUpdateFileHeader(&updateDesc->updateFileHeader);

    if ((rc == SXM_E_OK) || (rc == SXM_E_NOENT))
    {
        SXM_SAFETY_LOG_RFD_DATA_COMPLETE(pMetaData->carid,
                                         &pMetaData->name[0],
                                         updateDesc->updateFileVersion);

        sxm_lli_rfd_set_db_updated(service->lli);
        rc = SXM_E_OK;
    }
    else
    {
        ERROR_UPD("Update '%s' processing failed (%s)",
                  &pMetaData->name[0], sxm_sdk_format_result(rc));
        // We do not need to keep this update if
        // the update content is broken or DB is full
        if ((rc == SXM_E_CORRUPT) || (rc == SXM_E_NOMEM))
        {
            rc = SXM_E_OK;
        }
    }

    // Update completed
    sxe_free(updateDesc);
    updateDesc = NULL;

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    // Let the RFD Engine know
    // that RFD update is successfully applied or not
    return rc;
}

/***************************************************************************//**
 * This function is invoked by the RFD thread to restore service specific
 * resources
 *
 * \param[in] rfd   SXMRfdMetadata address
 * \param[in] pArg  User data pointer
 *
 *  \retval None
 *
 * \note this function runs in RFD thread context
 *
 ******************************************************************************/
void sxm_safety_rfd_done(const SXMRfdMetadata *pMetaData, ptr pArg)
{
    UNUSED_VAR(pArg);

    /* make sure the LLI is ready to accept the messages */
    if ((service != NULL))
    {
        int rc;
        rc = sxm_lli_send_event(service->lli, &pMetaData->carid, SAFETY_RFD_DONE, sizeof(byte));
        if (rc != SXM_E_OK)
        {
            ERROR_LLI("Failed to send SAFETY_RFD_DONE message, rc=%d", rc);
        }
    }
}

int sxm_safety_update_init(SafetyService *pService)
{
    service = pService;
    return SXM_E_OK;
}

void sxm_safety_update_uninit(void)
{
    service = NULL;

    if (NULL != updateDesc)
    {
        sxe_free(updateDesc);
        updateDesc = NULL;
    }

    return;
}

#endif //SXM_USE_SAFETY
