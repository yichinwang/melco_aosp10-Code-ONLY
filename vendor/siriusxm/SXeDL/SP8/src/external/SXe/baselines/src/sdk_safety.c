/************************************************************************
 *                                                                      *
 *      Build and Analyze the SAFETY database and cycle file            *
 *      ====================================================            *
 *                                                                      *
 *  Copyright 2013 Sirius XM Radio, Inc.                                *
 *  All Rights Reserved.                                                *
 *  Licensed Materials - Property of Sirius XM Radio, Inc.              *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>
#if SXM_USE_SAFETY

#define DEBUG_TAG "safety"

#include <ctype.h>
#include "sdkfiles.h"

/** NB: TO BE SURE THAT ALL INTERNAL DATA STRUCTURES AND MACROSES ARE THE SAME **/
#define SDKFILES_BUILDER
#include <safety/sxm_safety_internal.h>
#undef SDKFILES_BUILDER

/* TQL related definitions
   =======================*/
typedef struct {
    byte typeId;
    const char *desc;
} TqlAlertTypeEntry;

typedef struct {
    uint locId;
    byte sublocId;
    byte typeCode;
    double lat;
    double lon;
    ushort direction;
    ushort speed1;
    ushort speed2;
} TqlSublocationEntry;

typedef struct {
    ushort region;
    uint locId;
    double lat;
    double lon;
    const char *desc;
    byte unit;
    byte subCount;
} TqlLocationEntry;

#ifdef SDKFILES_STANDALONE_BUILD

SXMTQL_TABLES()
    SXMTQL_TABLE(alerttypes)
        SXMTQL_COLUMN(type,     INT,    TqlAlertTypeEntry, typeId)
        SXMTQL_COLUMN(desc,     STR,    TqlAlertTypeEntry, desc)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(locations)
        SXMTQL_COLUMN(region,   INT,    TqlLocationEntry, region)
        SXMTQL_COLUMN(locid,    INT,    TqlLocationEntry, locId)
        SXMTQL_COLUMN(lat,      REAL,   TqlLocationEntry, lat)
        SXMTQL_COLUMN(lon,      REAL,   TqlLocationEntry, lon)
        SXMTQL_COLUMN(desc,     STR,    TqlLocationEntry, desc)
        SXMTQL_COLUMN(unit,     INT,    TqlLocationEntry, unit)
        SXMTQL_COLUMN(subcount, INT,    TqlLocationEntry, subCount)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(sublocations)
        SXMTQL_COLUMN(locid,    INT,    TqlSublocationEntry, locId)
        SXMTQL_COLUMN(sublocid, INT,    TqlSublocationEntry, sublocId)
        SXMTQL_COLUMN(type,     INT,    TqlSublocationEntry, typeCode)
        SXMTQL_COLUMN(lat,      REAL,   TqlSublocationEntry, lat)
        SXMTQL_COLUMN(lon,      REAL,   TqlSublocationEntry, lon)
        SXMTQL_COLUMN(direction,INT,    TqlSublocationEntry, direction)
        SXMTQL_COLUMN(speed1,   INT,    TqlSublocationEntry, speed1)
        SXMTQL_COLUMN(speed2,   INT,    TqlSublocationEntry, speed2)
    SXMTQL_TABLE_END()
SXMTQL_TABLES_END()

static SXMTqlStatement tql = NULL;

#endif

/* CSV FORMAT RELATED DEFINITIONS
   ==============================*/

typedef struct
{
    uint idx;
    char *name;
} CsvIndex;

typedef struct
{
    CsvIndex iType;
    CsvIndex iDesc;
} AlertTypesCsvIndexes;

typedef struct
{
    CsvIndex iRegion;
    CsvIndex iId;
    CsvIndex iLat;
    CsvIndex iLon;
    CsvIndex iInfo;
    CsvIndex iUnit;
    CsvIndex iNosub;
    CsvIndex iSub;
    CsvIndex iType;
    CsvIndex iOffsetLat;
    CsvIndex iOffsetLon;
    CsvIndex iDir;
    CsvIndex iSpeed1;
    CsvIndex iSpeed2;
} LocationsCsvIndexes;

typedef struct
{
    byte processed;
    ushort regionId;
    uint locationId;
    fix fixLat;
    fix fixLon;
    char desc[SAFETY_DESC_FILED_SIZE];
    byte unit;
    byte subCount;
    byte sublocId;
    byte typeCode;
    short latOffset;
    short lonOffset;
    ushort direction;
    ushort speed1;
    ushort speed2;
} SafetyCsvRecord;

static AlertTypesCsvIndexes typCsvIdxs =
{
    {0, "Type"},
    {0, "Desc"}
};

static LocationsCsvIndexes locCsvIdxs =
{
    {0, "Region"},
    {0, "Id"},
    {0, "Lat"},
    {0, "Lon"},
    {0, "Info"},
    {0, "Unit"},
    {0, "Nosub"},
    {0, "Sub"},
    {0, "Type"},
    {0, "Offset Lat"},
    {0, "Offset Lon"},
    {0, "Dir"},
    {0, "Speed1"},
    {0, "Speed2"}
};

typedef struct {
    ushort baselineVersion;
    SXMMakePathCallback_t makePath;
} CallbackData;

#define SAFETY_CSV_LINE_SIZE_MAX    (120)

static SXMResultCode getCsvIndex(SxmCsvParser *pCsv, CsvIndex *pIndex)
{
     int idx = sxm_csv_index(pCsv, pIndex->name);
     if (idx < 0)
     {
        WARN_SDK("Column '%s' is not found", pIndex->name);
        return SXM_E_INVAL;
     }

     pIndex->idx = (uint)idx;

     return SXM_E_OK;
}

/* DATABESE BUILDER
   ================*/

#define SAFETY_ALERT_TYPES_PSV_FILE_NAME_PREFIX "AlertTypeBaseline"
#define SAFETY_LOCATIONS_PSV_FILE_NAME_PREFIX   "AlertLocationBaseline"
#define SAFETY_PSV_FILE_VER_LEN_MAX             5
#define SAFETY_PSV_FILE_VER_VAL_MAX             65535

static byte encodeUnit(const char* unit)
{
    if ('M' == unit[0])
    {
        return SAFETY_UNIT_MILES;
    }
    else if ('K' == unit[0])
    {
        return SAFETY_UNIT_KILOMETERS;
    }

    return 0xFF;
}

static SXMResultCode buildAlertTypes(SxmCsvParser *pCsv, SXMMakePathCallback_t makePath)
{
    SXMResultCode rc;
    int typeCode;
    char description[SAFETY_DESCRIPTION_LEN_MAX];
    byte numTypes = 0;

    switch(0) { default: {

        /* Read CSV fields indexes */

        rc = getCsvIndex(pCsv, &typCsvIdxs.iType);
        if (SXM_E_OK != rc)
        {
            break;
        }

        rc = getCsvIndex(pCsv, &typCsvIdxs.iDesc);
        if (SXM_E_OK != rc)
        {
            break;
        }

        rc = safety_db_begin_transaction(makePath);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to begin transaction "
                      "for Alert Types update (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = safety_db_begin_alert_types_update();
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to begin Alert Types update (%s)", sxm_sdk_format_result(rc));
            break;
        }

        while (SXM_E_OK == rc)
        {
            rc = (SXMResultCode)sxm_csv_next_line(pCsv);
            if (SXM_E_OK != rc)
            {
                if (SXM_E_NOENT == rc)
                {
                    rc = SXM_E_OK;
                }

                break;
            }

            /* Check number of types */
            if (numTypes++ >= SAFETY_NUM_TYPES_MAX)
            {
                WARN_SDK("Max number of types (%u) exceeded max (%u). Line: %u",
                    numTypes, SAFETY_NUM_TYPES_MAX, sxm_csv_current_line(pCsv));
                break;
            }

            /* Read and verify Type Code */
            rc = (SXMResultCode)sxm_csv_get_int_val(pCsv, typCsvIdxs.iType.idx, &typeCode);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get Type. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            if (!IS_IN_RANGE(typeCode, 0, SAFATY_TYPE_CODE_MAX))
            {
                /* Ignore unsupported value */
                WARN_SDK("Unsupported Type: %d. Line: %u",
                          typeCode, sxm_csv_current_line(pCsv));
                continue;
            }

            /* Read Description */
            rc = (SXMResultCode)sxm_csv_get_str_val(pCsv,
                                     typCsvIdxs.iDesc.idx,
                                     description,
                                     SAFETY_DESCRIPTION_LEN_MAX);
            if (SXM_E_OK != rc)
            {
                if (SXM_E_RESOURCE == rc)
                {
                    string_limit_warning("Desc",
                        sxm_csv_str_val(pCsv, typCsvIdxs.iDesc.idx, NULL),
                        SAFETY_DESCRIPTION_LEN_MAX, description,
                        sxm_csv_current_line(pCsv));
                }
                else
                {
                    WARN_SDK("Failed to get Desc. Line: %u",
                              sxm_csv_current_line(pCsv));
                    break;
                }
            }

            rc = safety_db_update_alert_type(SAFETY_DB_UPDATE_NEW,
                                             (byte)typeCode,
                                             description);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to update Alert Type %d (%s)",
                         typeCode, sxm_sdk_format_result(rc));
                break;
            }
        }

        if (SXM_E_OK == rc)
        {
            rc = safety_db_complete_alert_types_update();
            if (SXM_E_OK == rc)
            {
                rc = safety_db_commit(makePath);
                if (SXM_E_OK != rc)
                {
                    safety_db_cancel_transaction();
                    WARN_SDK("Failed to commit for "
                              "Alert Types update (%s)", sxm_sdk_format_result(rc));
                }
            }
            else
            {
                safety_db_cancel_transaction();
                WARN_SDK("Failed to complete Alert Types update (%s)", sxm_sdk_format_result(rc));
            }
        }
        else
        {
            safety_db_cancel_transaction();
        }

    }} /* switch(0) { default: { */

    if (rc != SXM_E_OK)
    {
        WARN_SDK("Alert Types are built with error (%s)", sxm_sdk_format_result(rc));
    }

    return rc;
}

static SXMResultCode parseLocationsData(SxmCsvParser *pCsv,
                                        SafetyCsvRecord *pRecords,
                                        uint *pNumRecords)
{
    SXMResultCode rc = SXM_E_OK;
    int tempReadValue;
    uint numRecords = 0;
    int corruptedLocId = -1;
    const char *pUnit;

    rc = (SXMResultCode)sxm_csv_reset(pCsv);
    if (SXM_E_OK != rc)
    {
        WARN_SDK("CSV Parser reset failed");
        return rc;
    }

    /* Read CSV fields indexes */
    rc = getCsvIndex(pCsv, &locCsvIdxs.iRegion);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pCsv, &locCsvIdxs.iId);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pCsv, &locCsvIdxs.iLat);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pCsv, &locCsvIdxs.iLon);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pCsv, &locCsvIdxs.iInfo);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pCsv, &locCsvIdxs.iUnit);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pCsv, &locCsvIdxs.iNosub);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pCsv, &locCsvIdxs.iSub);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pCsv, &locCsvIdxs.iType);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pCsv, &locCsvIdxs.iOffsetLat);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pCsv, &locCsvIdxs.iOffsetLon);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pCsv, &locCsvIdxs.iDir);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pCsv, &locCsvIdxs.iSpeed1);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    rc = getCsvIndex(pCsv, &locCsvIdxs.iSpeed2);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    while (SXM_E_OK == rc)
    {
        rc = (SXMResultCode)sxm_csv_next_line(pCsv);
        if (SXM_E_OK != rc)
        {
            if (SXM_E_NOENT == rc)
            {
                rc = SXM_E_OK;
            }

            break;
        }

        /* Read and verify Region ID */
        rc = (SXMResultCode)sxm_csv_get_int_val(pCsv, locCsvIdxs.iRegion.idx, &tempReadValue);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to read Region ID. Line: %u",
                      sxm_csv_current_line(pCsv));
            break;
        }

        if ((tempReadValue < 0) || (tempReadValue > SAFETY_REGIONID_MAX))
        {
            /* Ignore unsupported value */
            WARN_SDK("Unsupported Region ID: %d. Line: %u",
                      tempReadValue, sxm_csv_current_line(pCsv));
            continue;
        }
        pRecords[numRecords].regionId = (ushort)tempReadValue;

        /* Read and verify Location ID */
        rc = (SXMResultCode)sxm_csv_get_int_val(pCsv, locCsvIdxs.iId.idx, &tempReadValue);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to get Location ID. Line: %u",
                      sxm_csv_current_line(pCsv));
            break;
        }

        if (tempReadValue < 0 || tempReadValue > SAFETY_LOCID_MAX)
        {
            /* Ignore unsupported value */
            WARN_SDK("Unsupported Location ID: %d. Line: %u",
                      tempReadValue, sxm_csv_current_line(pCsv));
            continue;
        }
        pRecords[numRecords].locationId = (uint)tempReadValue;

        /* Ignore the whole location if any of
           location/sublocation data is unsupported */
        if ((int)pRecords[numRecords].locationId == corruptedLocId)
        {
            WARN_SDK("Ignored corrupted Location ID: %d."
                      " Line: %u", corruptedLocId,
                      sxm_csv_current_line(pCsv));
            continue;
        }
        else if (-1 != corruptedLocId)
        {
            corruptedLocId = -1;
        }

        /* Read location data */

        rc = (SXMResultCode)sxm_csv_get_fix_val(pCsv, locCsvIdxs.iLon.idx,
                                 &pRecords[numRecords].fixLon);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to get LON. Line: %u",
                      sxm_csv_current_line(pCsv));
            break;
        }

        rc = (SXMResultCode)sxm_csv_get_fix_val(pCsv, locCsvIdxs.iLat.idx,
                                 &pRecords[numRecords].fixLat);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to get LAT. Line: %u",
                      sxm_csv_current_line(pCsv));
            break;
        }

        /* Check that the location coordinates belong to the region */
        if (!grid_check_location(pRecords[numRecords].regionId,
                                 pRecords[numRecords].fixLat,
                                 pRecords[numRecords].fixLon))
        {
            WARN_SDK("Location %u outside the region %u "
                      "(lat: %s [%d], lon: %s [%d]). Line: %u",
                      pRecords[numRecords].locationId,
                      pRecords[numRecords].regionId,
                      sxm_csv_str_val(pCsv, locCsvIdxs.iLat.idx, NULL),
                      (int)pRecords[numRecords].fixLat,
                      sxm_csv_str_val(pCsv, locCsvIdxs.iLon.idx, NULL),
                      (int)pRecords[numRecords].fixLon,
                      sxm_csv_current_line(pCsv));
        }

        rc = (SXMResultCode)sxm_csv_get_str_val(pCsv, locCsvIdxs.iInfo.idx,
                                 pRecords[numRecords].desc,
                                 SAFETY_DESC_FILED_SIZE);
        if (SXM_E_OK != rc)
        {
            if (SXM_E_RESOURCE == rc)
            {
                string_limit_warning("Info",
                    sxm_csv_str_val(pCsv, locCsvIdxs.iInfo.idx, NULL),
                    SAFETY_DESC_FILED_SIZE, pRecords[numRecords].desc,
                    sxm_csv_current_line(pCsv));
            }
            else
            {
                WARN_SDK("Failed to get Info. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }
        }

        /* Check if UNIT is available */
        pUnit = sxm_csv_str_val(pCsv, locCsvIdxs.iUnit.idx, (int*)&rc);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to get Unit. Line: %u",
                      sxm_csv_current_line(pCsv));
            break;
        }

        /* Read and encode UNIT value */
        pRecords[numRecords].unit = encodeUnit(pUnit);
        if (0xFF == pRecords[numRecords].unit)
        {
            corruptedLocId = (int)pRecords[numRecords].locationId;
            WARN_SDK("Unsupported Unit: %s. Line: %u", pUnit,
                      sxm_csv_current_line(pCsv));
            continue;
        }

        rc = (SXMResultCode)sxm_csv_get_int_val(pCsv, locCsvIdxs.iNosub.idx,
                                 &tempReadValue);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to get NOSUB. Line: %u",
                      sxm_csv_current_line(pCsv));
            break;
        }

        if ((tempReadValue < 0) || (tempReadValue >= SAFETY_SUBLOC_COUNT_MAX))
        {
            corruptedLocId = (int)pRecords[numRecords].locationId;
            WARN_SDK("Unsupported Subloc Count: %d. Line: %u",
                        tempReadValue, sxm_csv_current_line(pCsv));
            continue;
        }
        pRecords[numRecords].subCount = (byte)(tempReadValue + 1);

        rc = (SXMResultCode)sxm_csv_get_int_val(pCsv, locCsvIdxs.iSub.idx, &tempReadValue);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to get SUB. Line: %u",
                      sxm_csv_current_line(pCsv));
            break;
        }

        if ((tempReadValue < 0) || (tempReadValue > SAFETY_SUBID_MAX))
        {
            corruptedLocId = (int)pRecords[numRecords].locationId;
            WARN_SDK("Unsupported Subloc ID: %d. Line: %u",
                      tempReadValue, sxm_csv_current_line(pCsv));
            continue;
        }
        pRecords[numRecords].sublocId = (byte)tempReadValue;

        rc = (SXMResultCode)sxm_csv_get_int_val(pCsv, locCsvIdxs.iType.idx, &tempReadValue);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to get TYPE. Line: %u",
                      sxm_csv_current_line(pCsv));
            break;
        }

        if ((tempReadValue < 0) || (tempReadValue > SAFATY_TYPE_CODE_MAX))
        {
            /* Ignore unsupported value */
            corruptedLocId = (int)pRecords[numRecords].locationId;
            WARN_SDK("Unsupported Subloc Type Code: %d. Line: %u",
                      tempReadValue, sxm_csv_current_line(pCsv));
            continue;
        }
        pRecords[numRecords].typeCode = (byte)tempReadValue;

        pRecords[numRecords].lonOffset =
            (short)sxm_csv_int_val(pCsv, locCsvIdxs.iOffsetLon.idx, (int*)&rc);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to get OFFSET LON. Line: %u",
                      sxm_csv_current_line(pCsv));
            break;
        }

        pRecords[numRecords].latOffset =
            (short)sxm_csv_int_val(pCsv, locCsvIdxs.iOffsetLat.idx, (int*)&rc);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to get OFFSET LAT. Line: %u",
                      sxm_csv_current_line(pCsv));
            break;
        }

        rc = (SXMResultCode)sxm_csv_get_int_val(pCsv, locCsvIdxs.iDir.idx, &tempReadValue);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to get DIR. Line: %u",
                      sxm_csv_current_line(pCsv));
            break;
        }

        if ((tempReadValue < 0) || (tempReadValue >= 360))
        {
            corruptedLocId = (int)pRecords[numRecords].locationId;
            WARN_SDK("Unsupported Subloc Dir: %d. Line: %u",
                      tempReadValue, sxm_csv_current_line(pCsv));
            continue;
        }
        pRecords[numRecords].direction = (ushort)tempReadValue;

        rc = (SXMResultCode)sxm_csv_get_int_val(pCsv, locCsvIdxs.iSpeed1.idx, &tempReadValue);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to get SPEED1. Line: %u",
                      sxm_csv_current_line(pCsv));
            break;
        }

        if ((tempReadValue < 0) || (tempReadValue > SAFETY_SPEED_MAX))
        {
            corruptedLocId = (int)pRecords[numRecords].locationId;
            WARN_SDK("Unsupported Speed1: %d. Line: %u",
                      tempReadValue, sxm_csv_current_line(pCsv));
            continue;
        }
        pRecords[numRecords].speed1 = (ushort)tempReadValue;

        rc = (SXMResultCode)sxm_csv_get_int_val(pCsv, locCsvIdxs.iSpeed2.idx, &tempReadValue);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to get SPEED2. Line: %u",
                      sxm_csv_current_line(pCsv));
            break;
        }

        if ((tempReadValue < 0) || (tempReadValue > SAFETY_SPEED_MAX))
        {
            corruptedLocId = (int)pRecords[numRecords].locationId;
            WARN_SDK("Unsupported Speed2: %d. Line: %u",
                      tempReadValue, sxm_csv_current_line(pCsv));
            continue;
        }
        pRecords[numRecords].speed2 = (ushort)tempReadValue;

        /* Record is successfully saved */
        numRecords++;
    }

    if (SXM_E_OK == rc)
    {
        *pNumRecords = numRecords;
    }

    return rc;
}

static SXMResultCode loadLocationsData(SxmCsvParser *pCsv,
                                       SafetyCsvRecord **ppRecords,
                                       uint *pNumRecords)
{
    SXMResultCode rc = SXM_E_OK;
    uint numLines = 0;
    SafetyCsvRecord *pRecords = NULL;

    switch (0) { default: {

        /* Calculate number of lines */
        rc = (SXMResultCode)sxm_csv_skip_line(pCsv);
        while (SXM_E_OK == rc)
        {
            numLines++;
            rc = (SXMResultCode)sxm_csv_skip_line(pCsv);
        }

        if (SXM_E_NOENT != rc)
        {
            WARN_SDK("CSV reading failed after line %u", numLines);
            break;
        }

        if (0 == numLines)
        {
            WARN_SDK("CSV file has no records");
            rc = SXM_E_CORRUPT;
            break;
        }

        /* Allocate data */
        pRecords = (SafetyCsvRecord*)sxe_calloc(numLines, sizeof(SafetyCsvRecord));
        if (NULL == pRecords)
        {
            WARN_SDK("Failed to allocate %u SafetyCsvRecord records", numLines);
            rc = SXM_E_NOMEM;
            break;
        }

        /* Parse and save records */
        rc = parseLocationsData(pCsv, pRecords, pNumRecords);
        if (SXM_E_OK != rc)
        {
            break;
        }

    }} /* switch (0) { default: { */

    if (SXM_E_OK == rc)
    {
        *ppRecords = pRecords;
    }
    else if (NULL != pRecords)
    {
        sxe_free(pRecords);
    }

    return rc;
}

static SXMResultCode buildNextRegion(SafetyCsvRecord *pRecords,
                                     uint numRecords,
                                     uint *pNextIdxToProcess,
                                     SXMMakePathCallback_t makePath)
{
    SXMResultCode rc = SXM_E_OK;
    uint currentIdx = *pNextIdxToProcess;
    uint nextIdxToProcess = 0;
    int requiredRegionId = -1;
    int prevLocId = -1;
    uint numSavedLocations = 0;
    SafetyDbLocationEntry locEntry;
    SafetyDbSublocationEntry *pSublocEntry;
    ushort subCount = 0;

    /* Zero-initialize the structure */
    memset(&locEntry, 0, sizeof(locEntry));

    for (currentIdx = *pNextIdxToProcess;
         currentIdx < numRecords;
         currentIdx++)
    {
        /* Check if the line is already processed */
        if (pRecords[currentIdx].processed)
        {
            continue;
        }

        if (pRecords[currentIdx].regionId != requiredRegionId)
        {
            if (requiredRegionId < 0)
            {
                /* This is the first block of required region */
                requiredRegionId = pRecords[currentIdx].regionId;

                /* Begin transaction for each region */
                rc = safety_db_begin_transaction(makePath);
                if (SXM_E_OK != rc)
                {
                    WARN_SDK("Failed to begin transaction "
                             "for Region %d update (%s)",
                             requiredRegionId, sxm_sdk_format_result(rc));
                    break;
                }

                /* Start region update */
                rc = safety_db_begin_region_update((ushort)requiredRegionId);
                if (SXM_E_OK != rc)
                {
                    WARN_SDK("Failed to begin Region %d update (%s)",
                             requiredRegionId, sxm_sdk_format_result(rc));
                    break;
                }
            }
            else
            {
                /* Save index of the next record after the first
                   section of data for the region being processed */
                if (0 == nextIdxToProcess)
                {
                    nextIdxToProcess = currentIdx;
                }

                /* Skip unnecessary region */
                continue;
            }
        }

        if ((int)pRecords[currentIdx].locationId != prevLocId)
        {
            if (prevLocId >= 0)
            {
                if ((0 == subCount) ||
                    (subCount != locEntry.subCount))
                {
                    /* Ignore invalid entry */
                    WARN_SDK("Invalid subloc count (%u != %u)"
                              " for Location %u:%u",
                              locEntry.subCount, subCount,
                              requiredRegionId, prevLocId);
                }
                else
                {
                    /* Update assembled location entry */
                    rc = safety_db_update_location(SAFETY_DB_UPDATE_NEW,
                                                   (uint)prevLocId,
                                                   &locEntry);
                    if (SXM_E_OK == rc)
                    {
                        numSavedLocations++;
                    }
                    else
                    {
                        WARN_SDK("Failed to update Location %d:%d (%s)",
                                 requiredRegionId, prevLocId, sxm_sdk_format_result(rc));
                        break;
                    }
                }
            }

            /* Start new location entry collection */
            memset(&locEntry, 0, sizeof(SafetyDbLocationEntry));
            subCount = 0;

            /* Copy location data */
            locEntry.fixLon = pRecords[currentIdx].fixLon;
            locEntry.fixLat = pRecords[currentIdx].fixLat;
            strcpy(locEntry.desc, pRecords[currentIdx].desc);
            locEntry.unit = pRecords[currentIdx].unit;
            locEntry.subCount = pRecords[currentIdx].subCount;

            /* Save Location ID */
            prevLocId = (int)pRecords[currentIdx].locationId;
        }

        pSublocEntry = &locEntry.sublocations[subCount++];

        /* Copy sub-location info */
        pSublocEntry->Id = pRecords[currentIdx].sublocId;
        pSublocEntry->typeCode = pRecords[currentIdx].typeCode;
        pSublocEntry->lonOffset = pRecords[currentIdx].lonOffset;
        pSublocEntry->latOffset = pRecords[currentIdx].latOffset;
        pSublocEntry->direction = pRecords[currentIdx].direction;
        pSublocEntry->speed1 = pRecords[currentIdx].speed1;
        pSublocEntry->speed2 = pRecords[currentIdx].speed2;

        /* Mark the record as processed */
        pRecords[currentIdx].processed = 1;
    }

    if (0 != nextIdxToProcess)
    {
        *pNextIdxToProcess = nextIdxToProcess;
    }
    else
    {
        *pNextIdxToProcess = currentIdx + 1;
    }

    /* Save last read location */
    if ((SXM_E_OK == rc) && (prevLocId >= 0))
    {
        if ((0 == subCount) ||
            (subCount != locEntry.subCount))
        {
            /* Ignore invalid entry */
            WARN_SDK("Invalid subloc count (%u != %u)"
                      " for Location %u:%u",
                      locEntry.subCount, subCount,
                      requiredRegionId, prevLocId);
        }
        else
        {
            /* Update assembled location entry */
            rc = safety_db_update_location(SAFETY_DB_UPDATE_NEW,
                                           (uint)prevLocId,
                                           &locEntry);
            if (SXM_E_OK == rc)
            {
                numSavedLocations++;
            }
            else
            {
                WARN_SDK("Failed to update Location %d:%d (%s)",
                         requiredRegionId, prevLocId, sxm_sdk_format_result(rc));
            }
        }
    }

    /* Save region */
    if (requiredRegionId >= 0)
    {
        if (SXM_E_OK == rc)
        {
            /* Save assembled region */
            rc = safety_db_complete_region_update();
            if (SXM_E_OK == rc)
            {
                rc = safety_db_commit(makePath);
                if (SXM_E_OK != rc)
                {
                    safety_db_cancel_transaction();
                    WARN_SDK("Failed to commit for Region %d update (%s)",
                             requiredRegionId, sxm_sdk_format_result(rc));
                }
            }
            else
            {
                safety_db_cancel_transaction();
                WARN_SDK("Failed to complete Region %d update (%s)",
                         requiredRegionId, sxm_sdk_format_result(rc));
            }
        }
        else
        {
            safety_db_cancel_transaction();
            WARN_SDK("Cancelled Region %d update", requiredRegionId);
        }

        return rc;
    }

    return SXM_E_NOENT;
}

static SXMResultCode buildLocations(SxmCsvParser *pCsv, SXMMakePathCallback_t makePath)
{
    SXMResultCode rc = SXM_E_OK;
    SafetyCsvRecord *pRecords = NULL;
    uint numRecords = 0;
    uint nextIdxToProcess = 0;

    rc = loadLocationsData(pCsv, &pRecords, &numRecords);
    if (SXM_E_OK != rc)
    {
        return rc;
    }

    while (SXM_E_OK == rc)
    {
        rc = buildNextRegion(pRecords,
                             numRecords,
                             &nextIdxToProcess, makePath);
    }

    sxe_free(pRecords);

    if (SXM_E_NOENT == rc)
    {
        rc = SXM_E_OK;
    }

    if (rc != SXM_E_OK)
    {
        WARN_SDK("Locations are built with error (%s)", sxm_sdk_format_result(rc));
    }

    return rc;
}

/* SDK FILES IMPLEMENTATION
   ========================*/

static int safety_get_baseline_version(const char *pFileName,
                                       const char *pPrefix,
                                       ushort *pVersion)
{
    char acBuffer[SAFETY_PSV_FILE_VER_LEN_MAX + 1];
    size_t bufLen = 0;
    uint readVersion;

    bufLen = strlen(pPrefix);

    /* Verify prefix */
    if (0 != strncmp_lowercase(pFileName, pPrefix, bufLen))
    {
        return SXM_E_INVAL;
    }

    pFileName += bufLen;

    /* Parse last characters as a version */
    bufLen = 0;
    while (('.' != *pFileName) &&
           (bufLen < SAFETY_PSV_FILE_VER_LEN_MAX))
    {
        if (0 == isdigit(*pFileName))
        {
            return SXM_E_INVAL;
        }
        acBuffer[bufLen++] = *(pFileName++);
    }

    if ('.' != *pFileName)
    {
        return SXM_E_INVAL;
    }

    acBuffer[bufLen] = '\0';
    readVersion = (uint)atoi(acBuffer);

    if (readVersion > SAFETY_PSV_FILE_VER_VAL_MAX) {
        return SXM_E_INVAL;
    }

    *pVersion = (ushort)readVersion;

    return SXM_E_OK;
}

static int safety_files_input_callback(const SXMFilesInputProps *pProps,
                                       const SXMFilesInputRecord *pRecord,
                                       void *pUserData)
{
    int rc = SXM_E_OK;
    SxmCsvParser *pPsvParser = NULL;
    CallbackData *pData = (CallbackData *)pUserData;
    const char *pFileName = sdkfiles_get_file_name_pointer(pProps->pFileName);

    /* Create PSV parser */
    rc = sdkfiles_create_buffer_psv_parser(pRecord, '|',
                                  SAFETY_CSV_LINE_SIZE_MAX,
                                  &pPsvParser);
    if (SXM_E_OK == rc) {

        rc = safety_get_baseline_version(pFileName,
                                         SAFETY_LOCATIONS_PSV_FILE_NAME_PREFIX,
                                         &pData->baselineVersion);
        if (SXM_E_OK == rc)
        {
            rc = buildLocations(pPsvParser, pData->makePath);
        }
        else if (NULL != strstr_lowercase(pFileName,
                            SAFETY_ALERT_TYPES_PSV_FILE_NAME_PREFIX))
        {
            rc = buildAlertTypes(pPsvParser, pData->makePath);
        }
        else
        {
            WARN_SDK("Unsupported Safety baseline: %s", pProps->pFileName);
            rc = SXM_E_INVAL;
        }

        sxm_csv_delete(pPsvParser);
    }

    /* Try to continue processing in case
       if there was not enough TFile space or RAM
       to complete the current operation. */
    if (SXM_E_NOMEM == rc)
    {
        rc = SXM_E_OK;
    }

    return rc;
}

int safety_build(const SXMFilesInput *pFilesInput, 
    SXMMakePathCallback_t makePath, int version)
{
    SXMResultCode rc;
    CallbackData sData;
    SXMTFileStat st;

    sData.baselineVersion = 0;
    sData.makePath = makePath;

    switch(0) { default: {
        /* Create empty DB file */
        rc = safety_db_create_empty(0, makePath);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("TFile creation failed");
            break;
        }

        /* Open created DB */
        rc = safety_db_start((uint)-1, makePath);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to start DB (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Enumarate psv files */
        rc = (SXMResultCode)sxm_files_input_enumerate(pFilesInput, "psv",
                                       safety_files_input_callback,
                                       &sData);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Input files enumeration failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        if (version != -1)
        {
            sData.baselineVersion = (ushort)version;
        }

        rc = safety_db_begin_transaction(makePath);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to begin transaction "
                      "for version update (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = safety_db_update_version(sData.baselineVersion);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to update DB version (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = safety_db_commit(makePath);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to commit for version update (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = safety_db_stat(&st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(SAFETY_SERVICE_NAME, st);

    }} /* switch(0) { default: { */

    if (SXM_E_OK == rc)
    {
        DEBUG_SDK("SAFETY DB IS SUCCESSFULLY BUILT."
               " DB VERSION: %u", sData.baselineVersion);
    }
    else
    {
        DEBUG_SDK("SAFETY DB IS BUILT WITH ERROR (%s). "
                  "DB VERSION: %u", sxm_sdk_format_result(rc),
                  sData.baselineVersion);
    }

    /* Cleanup */
    safety_db_stop();

    return rc;
}

#ifdef SDKFILES_STANDALONE_BUILD

static void printColumn(uint colWidth,
    const char *format,
    ...)
{
    int rc;
    uint numPrinted = 0;
    uint numPaddingChars = 0;

    va_list args;
    va_start(args, format);

    /* Print arguments */
    numPrinted += (uint)sxm_printf(" ");
    rc = vprintf(format, args);
    if (rc > 0) {
        numPrinted += (uint)rc;
    }

    /* Calculate number of padding characters */
    if (colWidth > numPrinted) {
        numPaddingChars = colWidth - numPrinted;
    }

    /* Print padding characters and separator */
    sxm_printf("%*s", numPaddingChars, "|");

    va_end(args);

    return;
}

static void printFooter(uint length)
{
    while (0 != length--) {
        sxm_putchar('-');
    }

    sxm_putchar('\n');
    return;
}

static SXMResultCode printAlertTypes(void)
{
    ushort typeNum = 0;
    char description[SAFETY_DESC_FILED_SIZE] = {0};
    TqlAlertTypeEntry tqlAlertType;

    if (!tql)
    {
        /* Print header */
        sxm_printf("ALERT TYPES:\n");
        printFooter(10 + SAFETY_DESC_FILED_SIZE);
        printColumn(10, "TYPE ID");
        printColumn(SAFETY_DESC_FILED_SIZE, "DESCRIPTION");
        sxm_printf("\n"); printFooter(10 + SAFETY_DESC_FILED_SIZE);
    }
    else if (SXM_E_OK != sxm_tql_query_table(tql, "alerttypes"))
    {
        return SXM_E_OK;
    }

    while (typeNum <= SAFATY_TYPE_CODE_MAX)
    {
        SXMResultCode rc =
            safety_db_extract_alert_type((byte)typeNum,
                                         description,
                                         SAFETY_DESC_FILED_SIZE);
        if (SXM_E_OK == rc)
        {
            if (!tql)
            {
                printColumn(10, "%u", typeNum);
                printColumn(SAFETY_DESC_FILED_SIZE, "%s", description);
                sxm_printf("\n"); printFooter(10 + SAFETY_DESC_FILED_SIZE);
            }
            else
            {
                tqlAlertType.typeId = (byte) typeNum;
                tqlAlertType.desc = description;

                rc = (SXMResultCode)sxm_tql_evaluate(tql, &tqlAlertType);
                if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT))
                {
                    WARN_SDK("Failed to evaluate 'Alert Types'"
                              " TQL statement (%s)", sxm_sdk_format_result(rc));
                    return rc;
                }
            }
        }
        else if (SXM_E_NOENT != rc)
        {
            WARN_SDK("Failed to extract alert type %u", typeNum);
            return rc;
        }

        typeNum++;
    }

    return SXM_E_OK;
}

static void dbLocationToTqlEntry(ushort regionId, uint locationId,
                                 SafetyDbLocationEntry *pDbLocation,
                                 TqlLocationEntry *pTqlLocation)
{
    pTqlLocation->region = regionId;
    pTqlLocation->locId = locationId;
    pTqlLocation->lat = fix2float(pDbLocation->fixLat);
    pTqlLocation->lon = fix2float(pDbLocation->fixLon);
    pTqlLocation->desc = pDbLocation->desc;
    pTqlLocation->unit = pDbLocation->unit;
    pTqlLocation->subCount = pDbLocation->subCount;

    return;
}

static void dbSublocationToTqlEntry(uint locationId,
                                    SafetyDbLocationEntry *pDbLocation,
                                    SafetyDbSublocationEntry *pDbSublocation,
                                    TqlSublocationEntry *pTqlSubocation)
{
    pTqlSubocation->locId = locationId;
    pTqlSubocation->sublocId = pDbSublocation->Id;
    pTqlSubocation->typeCode = pDbSublocation->typeCode;
    pTqlSubocation->lat = fix2float(pDbLocation->fixLat + pDbSublocation->latOffset);
    pTqlSubocation->lon = fix2float(pDbLocation->fixLon + pDbSublocation->lonOffset);
    pTqlSubocation->direction = pDbSublocation->direction;
    pTqlSubocation->speed1 = pDbSublocation->speed1;
    pTqlSubocation->speed2 = pDbSublocation->speed2;

    return;
}

static SXMResultCode printRegions(void)
{
    ushort regionId = 0;
    SafetyDbLocationEntry dbLocEntry;
    SXMResultCode rc = SXM_E_OK;
    uint numRecords;
    SafetyDbLocRecord *pLocRecords;
    uint locIdx = 0;
    TqlLocationEntry tqlLocation;
    TqlSublocationEntry tqlSublocation;
    byte queryLocations = 0;
    byte querySublocations = 0;

    memset(&dbLocEntry, 0, sizeof(dbLocEntry));

    if (tql)
    {
        if (SXM_E_OK == sxm_tql_query_table(tql, "locations"))
        {
            queryLocations = 1;
        }
        else if (SXM_E_OK == sxm_tql_query_table(tql, "sublocations"))
        {
            querySublocations = 1;
        }
        else
        {
            return SXM_E_OK;
        }
    }

    for (regionId = 0; regionId < SAFETY_DB_NUM_REGIONS_MAX; regionId++)
    {
        rc = safety_db_load_region(regionId);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to load region %u with result %d",
                      regionId, rc);
            return rc;
        }

        /* Get number of locations in the region */
        numRecords = safety_db_get_loc_count(regionId);
        if (0 == numRecords)
        {
            /* Skip empty region */
            safety_db_unload_region(regionId);
            continue;
        }

        /* Allocate records list */
        pLocRecords =
            (SafetyDbLocRecord *)sxe_calloc(numRecords,
                                            sizeof(SafetyDbLocRecord));
        if (NULL == pLocRecords)
        {
            WARN_SDK("Failed to allocate records list");
            return SXM_E_NOMEM;
        }

        rc = safety_db_get_loc_records(regionId, &numRecords, pLocRecords);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to get locations for Region %u (%s)",
                     regionId, sxm_sdk_format_result(rc));
            sxe_free(pLocRecords);
            safety_db_unload_region(regionId);
            return rc;
        }

        if (!tql)
        {
            sxm_printf("\nLOADED REGION  %4u            Number of locations: %5u"
                   "\n===========================================================\n",
                    regionId, numRecords);
        }

        for (locIdx = 0; locIdx < numRecords; locIdx++)
        {
            rc = safety_db_read_location(regionId,
                                         pLocRecords[locIdx].locationId,
                                         &dbLocEntry);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to read location %u-%u (%s)",
                         regionId, pLocRecords[locIdx].locationId,
                         sxm_sdk_format_result(rc));
                sxe_free(pLocRecords);
                safety_db_unload_region(regionId);
                return rc;
            }

            if (tql && queryLocations)
            {
                dbLocationToTqlEntry(regionId,
                                     pLocRecords[locIdx].locationId,
                                     &dbLocEntry, &tqlLocation);

                rc = (SXMResultCode)sxm_tql_evaluate(tql, &tqlLocation);
                if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT))
                {
                    WARN_SDK("Failed to evaluate 'Locations' TQL statement (%s)",
                             sxm_sdk_format_result(rc));
                    sxe_free(pLocRecords);
                    safety_db_unload_region(regionId);
                    return rc;
                }
            }
            else if (querySublocations)
            {
                byte sublocIndex;

                for (sublocIndex = 0;
                     sublocIndex < dbLocEntry.subCount;
                     sublocIndex++)
                {
                    dbSublocationToTqlEntry(pLocRecords[locIdx].locationId,
                                            &dbLocEntry,
                                            &dbLocEntry.sublocations[sublocIndex],
                                            &tqlSublocation);

                    rc = (SXMResultCode)sxm_tql_evaluate(tql, &tqlSublocation);
                    if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT))
                    {
                        WARN_SDK("Failed to evaluate 'Sublocations' TQL statement (%s)",
                                 sxm_sdk_format_result(rc));
                        sxe_free(pLocRecords);
                        safety_db_unload_region(regionId);
                        return rc;
                    }
                }
            }
        }

        sxe_free(pLocRecords);
        safety_db_unload_region(regionId);
    }

    return SXM_E_OK;
}

void safety_check_tfile(const char *query, SXMMakePathCallback_t makePath)
{
    SXMResultCode rc = SXM_E_OK;
    ushort version;
    SXMTFileStat st;

    switch(0) { default: {

        if (query)
        {
            rc = (SXMResultCode)sxm_tql_statement(&tql, SXMTQL_DEFAULT_INTERFACE,
                                   query, SXMTQL_SERVICE_TABLES);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to create statement for TQL query %s", query);
                break;
            }
            else if (!tql)
            {
                break;
            }
        }

        /* Open DB */
        sxm_printf("\nOpen DB File\n");
        rc = safety_db_start((uint)-1, makePath);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to open TFile (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = safety_db_stat(&st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(SAFETY_SERVICE_NAME, st);

        /* Print version */
        rc = safety_db_get_version(&version);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Failed to read DB Version.");
            break;
        }
        sxm_printf("\nSafety DB Version: %u\n", version);

        rc = printAlertTypes();
        if (SXM_E_OK != rc)
        {
            break;
        }

        rc = printRegions();
        if (SXM_E_OK != rc)
        {
            break;
        }

        sxm_printf("\nSAFETY DB CHECK SUCCESSFULLY COMPLETED.\n");
    }}

    /* Cleanup */
    safety_db_stop();

    if (tql)
    {
        sxm_tql_statement_destroy(tql);
        tql = NULL;
    }

    return;
}
#endif

#endif //SXM_USE_SAFETY
