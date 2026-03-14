/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
 *
 * \file sxm_safety_database.c
 * \author Leslie French, Sergey Kotov
 * \date 8/20/2013
 *
 * Safety Cameras database implementation.
 * Database stores Safety Locations in the T-File.
 *
 ******************************************************************************/
#include <sxm_build.h>
#if SXM_USE_SAFETY

#define DEBUG_TAG "safety"
#define DEBUG_VAR (NULL != database) ? database->debugMask : (uint)-1

#include <util/sxm_bytebuff.h>
#include "sxm_safety_internal.h"

#ifdef SDKFILES_STANDALONE_BUILD

#define LOCK(...)
#define UNLOCK(...)

#undef ERROR_DBF
#define ERROR_DBF dbgPrint
#undef WARN_DBF
#define WARN_DBF dbgPrint
#undef DEBUG_DBF
#define DEBUG_DBF dbgPrint

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

#define SAFETY_DB_INTEGRITY_WARNING     WARN_DBF

/******************************************************************************
Safety database has following structure:
0) T-File internal Header section (8 Kb, defined as THeader structure)
1) Root section
1.1) Database version: 2 bytes (unsigned short)
1.2) Regions map section's index and size:
      Index of the block in the file (offset): 2 bytes (unsigned short)
      Number of blocks: 2 bytes (unsigned short)
1.3) Maximal Alert Type Code: 2 bytes (unsigned short)
1.4) Alert Types section's index and size:
      Index of the block in the file (offset): 2 bytes (unsigned short)
      Number of blocks: 2 bytes (unsigned short)
2) Regions map section (regions sections indexes and sizes)
      This section has fixed size = <max number of regions> * 4 (2 unsigned short) = 2048 * 4 = 8192 bytes.
      Each Region is indexed by 4 bytes (2 unsigned short):
      Index of the block in the file (offset): 2 bytes (unsigned short)
      Number of blocks: 2 bytes (unsigned short)
      So each Region can be found in the map by Region ID as:
      region section's block index = regionsMap[regionId * sizeof(ushort)]
      region section's blocks count = regionsMap[regionId * sizeof(ushort) + 1]
3) Alert Types section
3.1) Alert Types index map: <Maximal Alert Type Code + 1> * 4 (unsigned int) bytes
      Each map element holds byte offset to the appropriate description text
      from the beginning of the Alert Types Descriptions section.
      Description offset can be found in the map as [<Alert Type Code>].
3.2) Alert Tpes Descriptions
      This section contains a list of NUL-separated text strings
      representing Alert Types descriptions.
4) Regions Sections
   Each Region Section includes following data:
4.1) Number of locations in the region: 4 bytes (unsigned int)
4.2) Locations IDs and offsets: <Number of locations in the region> * 8 (2 unsigned int) bytes
     Each element holds:
         Location ID: 4 bytes (unsigned int)
         Location entry offset: 4 bytes (unsigned int)
         This is byte offset to the appropriate location entry
         from the beginning of the region's Location entries section.
4.3) Location entries (int-aligned)
4.3.1) Location entry data:
       Latitude: 4 bytes (fix)
       Longitude: 4 bytes (fix)
       Speed measure unit and number of sub-locations: 1 byte
         One most significant bit - measure unit:
           0 - miles per hour, 1 - kilometers per hour
         Seven least significant bits - number of sub-locations
       Description: NUL-terminated string
       INT alignment
4.3.2) Sub-locations data: <sub-location entry size> * <number of sub-locations>
       Each sub-location entry includes following data:
       ID: 1 byte
       Type Code: 1 byte
       Latitude offset: 2 bytes (short)
       Longitude offset: 2 bytes (short)
       Direction: 2 bytes (unsigned short)
       Speed 1: 2 bytes (unsigned short)
       Speed 2: 2 bytes (unsigned short)
       INT alignment
****************************************************************************/

#define SAF_DB_INVALID_REGION_ID        (0xFFFF)
#define SAF_DB_INVALID_LOCATION_ID      (0xFFFFFFFF)
#define SAF_DB_INVALID_OFFSET           (0xFFFFFFFF)

/* Get/set seven least significant bits */
#define SAF_DB_GET_NUM_SUBLOC(_val)             (byte)((_val) & 0x7F)
#define SAF_DB_SET_NUM_SUBLOC(_dst, _src)       ((_dst) = (byte)(((_dst) & 0x80) | (_src)))
/* Get/set one most significant bit */
#define SAF_DB_GET_MEASURE_UNIT(_val)           (byte)((_val) >> 7)
#define SAF_DB_SET_MEASURE_UNIT(_dst, _src)     ((_dst) = (byte)(((_dst) & 0x7F) | ((_src) << 7)))

typedef struct
{
    /** Version */
    ushort version;
    /** Regions map section's index and size */
    ushort regionsMapBlockIndex;
    ushort regionsMapNumBlocks;
    /** Max Alert Type Code */
    ushort alertTypeCodeMax;
    /** Alert Types section's index and size */
    ushort alertTypesBlockIndex;
    ushort alertTypesNumBlocks;

} SafetyRootHeader;

/** Root section descriptor */
typedef struct
{
    /** Root section's fixed data */
    SafetyRootHeader *pHeader;

    /** Alert Types section data pointer */
    byte *pAlertTypesData;
    /** Reference to the Alert Types map blocks chain */
    SXMTFileChain *pAlertTypesDataChain;
    /** Alert Types Descriptions offsets map */
    uint *alertTypesMap;
    /** Start of the Alert Types Descriptions section */
    byte *descriptionsBase;
    /** Alert Types Descriptions section buffer */
    SXMByteBuff descriptionsBuf;

    /** Regions map section data */
    ushort *regionsMap;
    /** Reference to the regions map blocks chain */
    SXMTFileChain *pRegMapChain;
} SafetyDbRoot;

/** Region section descriptor */
typedef struct
{
    /** Loaded Region ID
     *  (SAF_DB_INVALID_REGION_ID by default)
     */
    ushort regionId;
    /** Region section data pointer */
    byte *pRegionData;
    /** Reference to the region data blocks chain */
    SXMTFileChain *pRegDataChain;

    /** Number of location in this region */
    uint numLocations;
    /** Locations IDs and offsets
     *  Location ID = locIds[index * 2]
     *   Offset = locIds[index * 2 + 1]
     */
    uint *locIds;
    /** Start of the Locations data section */
    byte *locEntriesBase;
    /** Locations data section buffer */
    SXMByteBuff locationsBuf;

} SafetyDbRegion;

typedef struct
{
    SXMTFile *tFile;
    /** Descriptor of the Root data section */
    SafetyDbRoot root;
    /** Descriptors of the Region data sections */
    SafetyDbRegion regions[SAF_NUM_LOADED_REGIONS_MAX];
} SafetyDbInstance;

typedef enum
{
    SAF_DB_UPDATE_NONE = 0,
    SAF_DB_UPDATE_REGION,
    SAF_DB_UPDATE_ALERT_TYPES
} SafetyDbUpdateState;

/** Database entity */
typedef struct
{
    uint debugMask;

#ifndef SDKFILES_STANDALONE_BUILD
    /** Mutex to sync data access */
    SXMMutex_t db_mutex;
#endif /* #ifndef SDKFILES_STANDALONE_BUILD */

    /** Descriptor of DB accessible by the user */
    SafetyDbInstance *pUserDb;
    /** Descriptor of DB currently being updated */
    SafetyDbInstance *pUpdatingDb;

    /** Current update state */
    SafetyDbUpdateState eUpdateState;

    /** Entries map used during update */
    uint updatingIdMax;
    uint updatingNumEntries;
    uint updatingIndexMap[SAFETY_NUM_LOCATIONS_MAX * 2];

    /** TFile Stream used during update */
    SXMTFileStream *pStream;

} SafetyDatabase;

/** Database instance */
static SafetyDatabase *database = NULL;

/* ===================================
 * FOLLOWING SECTION IS FOR DEBUG ONLY
 * ===================================*/

/* Extra log enabling/disabling */
#ifndef SAF_DB_DBG_EXTRA_LOG
#define SAF_DB_DBG_EXTRA_LOG    (0)
#endif

#if (SAF_DB_DBG_EXTRA_LOG)

#include <stdarg.h>

#define SAF_DBG_PRINT_TO_FILE   (0)
#define SAF_DBG_FILE_PATH       "saf_db_dbg_log.txt"

typedef struct
{
    uint blockSize;

    uint numSublocTotal;

    uint numSublocMin;
    size_t locEntrySizeMin;

    uint numSublocMax;
    size_t locEntrySizeMax;

    uint numSavedRegions;
    size_t allRegionsDataSize;
    size_t averageRegionSize;

    uint minRegion;
    uint numLocationsMin;
    size_t minRegionSize;

    uint maxRegion;
    uint numLocationsMax;
    size_t maxRegionSize;

    uint locIdMax;

} SafDbDbgStatistics;

static SafDbDbgStatistics dbgStat = {0};

#ifdef SDKFILES_STANDALONE_BUILD
static void dbgPrint(char *pacText, ...)
{
    char acBuffer[BUFSIZ];
    va_list tArgList;

    va_start(tArgList, pacText);

    sxm_vsnprintf(acBuffer, BUFSIZ, pacText, tArgList);

    va_end(tArgList);

#if (SAF_DBG_PRINT_TO_FILE)
    {
    SXM_FILE *pFile = sxm_fopen(SAF_DBG_FILE_PATH, "a");
    if (NULL != pFile)
    {
        sxm_fprintf(pFile, "%s\n", acBuffer);
        sxm_fclose(pFile);
    }
    }
#else
    PLOG_DBF("%s\n", acBuffer);
#endif

    return;
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

static void dbgInitStatictics(uint blockSize)
{
#if (SAF_DBG_PRINT_TO_FILE)
    SXM_FILE *pFile = sxm_fopen(SAF_DBG_FILE_PATH, "a");
    if (NULL != pFile)
    {
        sxm_fprintf(pFile, "\nBEGIN SAFETY DB STATISTICS"
                       "\n==========================\n");
        sxm_fclose(pFile);
    }
#else
    sxm_printf("\nBEGIN SAFETY DB STATISTICS"
             "\n==========================\n");
#endif

    memset(&dbgStat, 0, sizeof(dbgStat));
    dbgStat.blockSize = blockSize;
    dbgStat.numSublocMin = 0xFFFFFFFF;
    dbgStat.locEntrySizeMin = 0xFFFFFFFF;
    dbgStat.numLocationsMin = 0xFFFFFFFF;
    dbgStat.minRegionSize = 0xFFFFFFFF;

    return;
}

static void dbgUpdateLocationsStatistics(uint numSubloc,
                                         size_t locEntrySize)
{
    dbgStat.numSublocTotal += numSubloc;

    if (numSubloc > dbgStat.numSublocMax)
    {
        dbgStat.numSublocMax = numSubloc;
    }
    if (numSubloc < dbgStat.numSublocMin)
    {
        dbgStat.numSublocMin = numSubloc;
    }

    if (locEntrySize > dbgStat.locEntrySizeMax)
    {
        dbgStat.locEntrySizeMax = locEntrySize;
    }
    if (locEntrySize < dbgStat.locEntrySizeMin)
    {
        dbgStat.locEntrySizeMin = locEntrySize;
    }

    return;
}

static void dbgUpdateRegionsStatistics(ushort regionId,
                                       uint numLocations,
                                       uint locIdMax,
                                       size_t regDataSize)
{
    dbgStat.numSavedRegions++;
    dbgStat.allRegionsDataSize += regDataSize;
    dbgStat.averageRegionSize =
        dbgStat.allRegionsDataSize / dbgStat.numSavedRegions;

    if (regDataSize > dbgStat.maxRegionSize)
    {
        dbgStat.maxRegion = regionId;
        dbgStat.maxRegionSize = regDataSize;
        dbgStat.numLocationsMax = numLocations;
    }
    if (regDataSize < dbgStat.minRegionSize)
    {
        dbgStat.minRegion = regionId;
        dbgStat.minRegionSize = regDataSize;
        dbgStat.numLocationsMin = numLocations;
    }

    if (locIdMax > dbgStat.locIdMax)
    {
        dbgStat.locIdMax = locIdMax;
    }

    return;
}

static uint calculateNumBlocks(uint blockSize, uint dataSize);

static void dbgPrintStatisticsToFile(SXM_FILE *pFile)
{
    sxm_fprintf(pFile, "\nSAFETY DATABASE UPDATE STATISTICS\n"
                     "=================================\n");

    sxm_fprintf(pFile, "Block size:                     %u bytes\n\n",
        dbgStat.blockSize);

    sxm_fprintf(pFile, "Min number of sub-locations:    %u\n",
        dbgStat.numSublocMin);
    sxm_fprintf(pFile, "Min location entry size:        %u bytes\n\n",
        dbgStat.locEntrySizeMin);

    sxm_fprintf(pFile, "Max number of sub-locations:    %u\n",
        dbgStat.numSublocMax);
    sxm_fprintf(pFile, "Max location entry size:        %u bytes\n\n",
        dbgStat.locEntrySizeMax);

    sxm_fprintf(pFile, "Total number of sub-locations:  %u\n\n",
        dbgStat.numSublocTotal);

    sxm_fprintf(pFile, "Average region size:            %u bytes (%u block(s))\n\n",
        dbgStat.averageRegionSize,
        calculateNumBlocks(dbgStat.blockSize, dbgStat.averageRegionSize));

    sxm_fprintf(pFile, "Min region ID:                  %u\n",
        dbgStat.minRegion);
    sxm_fprintf(pFile, "Min region locations:           %u\n",
        dbgStat.numLocationsMin);
    sxm_fprintf(pFile, "Min region size:                %u bytes (%u block(s))\n\n",
        dbgStat.minRegionSize,
        calculateNumBlocks(dbgStat.blockSize, dbgStat.minRegionSize));

    sxm_fprintf(pFile, "Max region ID:                  %u\n",
        dbgStat.maxRegion);
    sxm_fprintf(pFile, "Max region locations:           %u\n",
        dbgStat.numLocationsMax);
    sxm_fprintf(pFile, "Max region size:                %u bytes (%u block(s))\n\n",
            dbgStat.maxRegionSize,
            calculateNumBlocks(dbgStat.blockSize, dbgStat.maxRegionSize));

    sxm_fprintf(pFile, "Number of updated regions:      %u\n",
        dbgStat.numSavedRegions);
    sxm_fprintf(pFile, "Total regions data size:        %u bytes (%u block(s))\n\n",
        dbgStat.allRegionsDataSize,
        calculateNumBlocks(dbgStat.blockSize, dbgStat.allRegionsDataSize));

    sxm_fprintf(pFile, "Maximal Location ID:            %u\n\n", dbgStat.locIdMax);

    return;
}

static void dbgPrintStatistics(void)
{
#if (SAF_DBG_PRINT_TO_FILE)
    SXM_FILE *pFile = sxm_fopen(SAF_DBG_FILE_PATH, "a");
    if (NULL != pFile)
    {
        dbgPrintStatisticsToFile(pFile);
        sxm_fclose(pFile);
    }
#else
    dbgPrintStatisticsToFile(sxm_stdout);
#endif

    return;
}

static char dbgDecodeUnit(byte unit)
{
    if (SAFETY_UNIT_MILES == unit)
    {
        return 'M';
    }
    else if (SAFETY_UNIT_KILOMETERS == unit)
    {
        return 'K';
    }

    return ' ';
}

static SXMResultCode readAlertTypeDescription(SafetyDbRoot *pRoot,
                                              byte typeCode,
                                              char *description,
                                              uint decsBufSize);

static void dbgPrintLocationToFile(SXM_FILE *pFile, uint locId,
                                   SafetyDbLocationEntry *pLocEntry)
{
    byte sublocIndex = 0;
    SafetyDbSublocationEntry *pSublocEntry = NULL;
    char description[SAFETY_DESCRIPTION_LEN_MAX] = {0};
    int rc = SXM_E_OK;

    sxm_fprintf(pFile, "LOCATION %5u\n"
           "==============\n", locId);
    /* Latitude and Longitude */
    sxm_fprintf(pFile, "Coordinates: %f, %f\n",
        fix2float(pLocEntry->fixLat), fix2float(pLocEntry->fixLon));
    /* Description */
    sxm_fprintf(pFile, "Description: %s\n", pLocEntry->desc);

    /* Print sub-locations */
    for (sublocIndex = 0;
         sublocIndex < pLocEntry->subCount;
         sublocIndex++)
    {
        pSublocEntry = &pLocEntry->sublocations[sublocIndex];

        /* Sub-location ID */
        sxm_fprintf(pFile, "    Sub-location %2u\n"
               "    ---------------\n", pSublocEntry->Id);
        /* Alert Type */
        rc = readAlertTypeDescription(&database->pUserDb->root,
                                      pSublocEntry->typeCode,
                                      description,
                                      SAFETY_DESCRIPTION_LEN_MAX);
        if (SXM_E_OK == rc)
        {
            sxm_fprintf(pFile, "    Type:        %u (%s)\n", pSublocEntry->typeCode, description);
        }
        else
        {
            sxm_fprintf(pFile, "    Type:        %u (UNKNOWN)\n", pSublocEntry->typeCode);
        }
        /* Latitude and Longitude offsets */
        sxm_fprintf(pFile, "    Offset:      %d, %d\n",
               pSublocEntry->latOffset, pSublocEntry->lonOffset);
        /* Latitude and Longitude */
        sxm_fprintf(pFile, "    Coordinates: %f, %f\n",
               fix2float(pLocEntry->fixLat + pSublocEntry->latOffset),
               fix2float(pLocEntry->fixLon + pSublocEntry->lonOffset));
        /* Direction */
        sxm_fprintf(pFile, "    Direction:   %u\n", pSublocEntry->direction);
        /* Speed 1 */
        sxm_fprintf(pFile, "    Speed 1:     %u %c\n",
               pSublocEntry->speed1, dbgDecodeUnit(pLocEntry->unit));
        /* Speed 2 */
        sxm_fprintf(pFile, "    Speed 2:     %u %c\n",
               pSublocEntry->speed2, dbgDecodeUnit(pLocEntry->unit));
    }

    sxm_fputc('\n', pFile);

    return;
}

static void dbgPrintLocation(uint locId, SafetyDbLocationEntry *pLocEntry)
{
#if (SAF_DBG_PRINT_TO_FILE)
    SXM_FILE *pFile = sxm_fopen(SAF_DBG_FILE_PATH, "a");
    if (NULL != pFile)
    {
        dbgPrintLocationToFile(pFile, locId, pLocEntry);
        sxm_fclose(pFile);
    }
#else
    dbgPrintLocationToFile(sxm_stdout, locId, pLocEntry);
#endif

    return;
}

#else /* #if (SAF_DB_DBG_EXTRA_LOG) */

#define dbgPrint(...)
#define dbgInitStatictics(...)
#define dbgUpdateLocationsStatistics(...)
#define dbgUpdateRegionsStatistics(...)
#define dbgPrintStatistics(...)
#define dbgPrintLocation(...)

#endif /* #if (SAF_DB_DBG_EXTRA_LOG) ... #else ... */

/* Internal utility functions
   ==========================*/

static void copyData(byte **ppSrcBuf,
                     SXMTFileStream *pDstStream,
                     size_t size)
{
    sxm_tstream_putb(pDstStream, *ppSrcBuf, size);
    (*ppSrcBuf) += size;

    return;
}

static void copyString(byte **ppSrcBuf, SXMTFileStream *pDstStream)
{
    size_t size = strlen((char*)*ppSrcBuf) + 1;

    sxm_tstream_putb(pDstStream, *ppSrcBuf, size);
    (*ppSrcBuf) += size;

    return;
}

static uint calculateNumBlocks(uint blockSize, uint dataSize)
{
    uint ret = dataSize / blockSize;

    if (0 != (dataSize % blockSize))
    {
        ret++;
    }

    return ret;
}

static void alignBuf(byte **ppBuf, size_t size)
{
    if (0 != (size % SXM_ARCH_INT_SIZE))
    {
        (*ppBuf) += SXM_ARCH_INT_SIZE - (size % SXM_ARCH_INT_SIZE);
    }

    return;
}

static SafetyDbRegion * getRegion(SafetyDbInstance *pDb,
                                  ushort regionId)
{
    byte iReg = 0;
    int iEmpty = -1;

    for (iReg = 0; iReg < SAF_NUM_LOADED_REGIONS_MAX; iReg++)
    {
        if (regionId == pDb->regions[iReg].regionId)
        {
            return &pDb->regions[iReg];
        }

        if ((SAF_DB_INVALID_REGION_ID == pDb->regions[iReg].regionId)
            && (-1 == iEmpty))
        {
            iEmpty = iReg;
        }
    }

    if (-1 != iEmpty)
    {
        return &pDb->regions[iEmpty];
    }

    return NULL;
}

static SafetyDbRegion * getLoadedRegion(SafetyDbInstance *pDb,
                                        ushort regionId)
{
    SafetyDbRegion *pRegion = getRegion(pDb, regionId);

    if (NULL == pRegion)
    {
        return NULL;
    }
    else if (SAF_DB_INVALID_REGION_ID == pRegion->regionId)
    {
        return NULL;
    }

    return pRegion;
}

static SXMResultCode loadAlertTypesData(SafetyDbInstance *pDb)
{
    if (0 != pDb->root.pHeader->alertTypesNumBlocks)
    {
        int rc;
        size_t dataSize;

        pDb->root.pAlertTypesData =
            (byte*)sxm_tfile_alloc_and_read(pDb->tFile,
                                            pDb->root.pHeader->alertTypesBlockIndex,
                                            pDb->root.pHeader->alertTypesNumBlocks,
                                            &pDb->root.pAlertTypesDataChain,
                                            &rc);
        if (NULL == pDb->root.pAlertTypesData)
        {
            ERROR_DBF("Failed to read Alert Types section");
            return (SXMResultCode)rc;
        }

        /* First section is the Alert Types Descriptions Offsets map */
        pDb->root.alertTypesMap = (uint*)(void*)pDb->root.pAlertTypesData;

        /* Calculate map size */
        dataSize = (pDb->root.pHeader->alertTypeCodeMax + 1U) * sizeof(uint);

        /* Next is the Alerts Descriptions section */
        pDb->root.descriptionsBase = pDb->root.pAlertTypesData + dataSize;

        /* Calculate Descriptions data size */
        dataSize = (uint)(SAFETY_DB_BLOCK_SIZE *
                          pDb->root.pHeader->alertTypesNumBlocks) - dataSize;

        /* Init buffer pointing to the beginning
           of the Alerts Descriptions section */
        sxm_bytebuff_init(&pDb->root.descriptionsBuf,
                          pDb->root.descriptionsBase,
                          (int)dataSize, 0);
    }

    return SXM_E_OK;
}

static SXMResultCode loadRegionsMapData(SafetyDbInstance *pDb)
{
    if (0 != pDb->root.pHeader->regionsMapNumBlocks)
    {
        int rc;

        pDb->root.regionsMap =
            (ushort*)sxm_tfile_alloc_and_read(pDb->tFile,
                                              pDb->root.pHeader->regionsMapBlockIndex,
                                              pDb->root.pHeader->regionsMapNumBlocks,
                                              &pDb->root.pRegMapChain,
                                              &rc);
        if (NULL == pDb->root.regionsMap)
        {
            ERROR_DBF("Failed to read Regions Map section");
            return (SXMResultCode)rc;
        }
    }
    else
    {
        pDb->root.pHeader->regionsMapNumBlocks =
            (ushort)calculateNumBlocks(sxm_tfile_bsize(pDb->tFile),
                                       2 * sizeof(ushort) * SAFETY_DB_NUM_REGIONS_MAX);

        /* Allocate Regions Map */
        pDb->root.regionsMap =
            (ushort*)sxe_calloc(pDb->root.pHeader->regionsMapNumBlocks,
                                sxm_tfile_bsize(pDb->tFile));
        if (NULL == pDb->root.regionsMap)
        {
            ERROR_DBF("Failed to allocate Regions Map");
            pDb->root.pHeader->regionsMapNumBlocks = 0;
            return SXM_E_NOMEM;
        }
    }

    return SXM_E_OK;
}

static SXMResultCode loadRootData(SafetyDbInstance *pDb)
{
    SafetyDbRoot *pRoot = &pDb->root;
    SXMResultCode rc;

    /* Get root block data pointer */
    pRoot->pHeader = (SafetyRootHeader*)sxm_tfile_root(pDb->tFile);
    if (NULL == pDb->root.pHeader)
    {
        ERROR_DBF("Root section is empty");
        return SXM_E_ERROR;
    }

    /* Load Alert Types section */
    rc = loadAlertTypesData(pDb);
    if (SXM_E_OK != rc)
    {
        ERROR_DBF("Failed to load Alert Types data");
        return rc;
    }

    /* Load Regions Map section */
    rc = loadRegionsMapData(pDb);
    if (SXM_E_OK != rc)
    {
        ERROR_DBF("Failed to load Regions Map");
        return rc;
    }

    return SXM_E_OK;
}

static void freeRegionsMap(SafetyDbRoot *pRoot)
{
    if (NULL != pRoot->regionsMap)
    {
        sxe_free(pRoot->regionsMap);
        pRoot->regionsMap = NULL;
    }

    if (NULL != pRoot->pRegMapChain)
    {
        sxm_tfile_chain_free(pRoot->pRegMapChain);
        pRoot->pRegMapChain = NULL;
    }

    return;
}

static void freeAlertTypesData(SafetyDbRoot *pRoot)
{
    if (NULL != pRoot->pAlertTypesData)
    {
        sxe_free(pRoot->pAlertTypesData);
        pRoot->pAlertTypesData = NULL;
    }

    if (NULL != pRoot->pAlertTypesDataChain)
    {
        sxm_tfile_chain_free(pRoot->pAlertTypesDataChain);
        pRoot->pAlertTypesDataChain = NULL;
    }

    return;
}

static void freeRootData(SafetyDbRoot *pRoot)
{
    if (NULL != pRoot)
    {
        freeRegionsMap(pRoot);

        freeAlertTypesData(pRoot);
    }

    return;
}

static SXMResultCode writeRegionsMap(SafetyDbInstance *pDb)
{
    SafetyDbRoot *pRoot = &pDb->root;
    SXMResultCode rc = SXM_E_OK;

    /* Request blocks for new data */
    SXMTFileChain *pNewChain;

    rc = (SXMResultCode)sxm_tfile_alloc(pDb->tFile,
                         pRoot->pHeader->regionsMapNumBlocks,
                         &pNewChain);
    if (SXM_E_OK != rc)
    {
        ERROR_DBF("Failed to allocate %u blocks for Regions Map",
                  pRoot->pHeader->regionsMapNumBlocks);
        return rc;
    }

    /* Write data */
    rc = (SXMResultCode)sxm_tfile_write(pDb->tFile,
                         pNewChain,
                         sxm_tfile_chain_count(pNewChain),
                         pRoot->regionsMap);
    if (rc != sxm_tfile_chain_count(pNewChain))
    {
        ERROR_DBF("Failed to write %u blocks to %u for Regions Map",
                  sxm_tfile_chain_count(pNewChain),
                  sxm_tfile_chain_start(pNewChain));
        sxm_tfile_chain_free(pNewChain);
        return SXM_E_PIPE;
    }

    /* Free old blocks */
    if (0 != pRoot->pHeader->regionsMapBlockIndex)
    {
        rc = (SXMResultCode)sxm_tfile_free(pDb->tFile, pRoot->pRegMapChain);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to free %u blocks from 0x%X",
                      pRoot->pHeader->regionsMapNumBlocks,
                      pRoot->pHeader->regionsMapBlockIndex);
            sxm_tfile_chain_free(pNewChain);
            return rc;
        }
    }

    /* Save new block index */
    sxm_tfile_chain_free(pRoot->pRegMapChain);
    pRoot->pRegMapChain = pNewChain;
    pRoot->pHeader->regionsMapBlockIndex = sxm_tfile_chain_start(pNewChain);
    pRoot->pHeader->regionsMapNumBlocks = sxm_tfile_chain_count(pNewChain);

    return SXM_E_OK;
}

static SXMResultCode loadRegion(SafetyDbInstance *pDb,
                                ushort regionId,
                                SafetyDbRegion **ppRegion)
{
    SafetyDbRoot *pRoot = &pDb->root;
    SafetyDbRegion *pRegion;
    ushort blockIndex;
    ushort numBlocks;
    int rc = SXM_E_OK;

    if (regionId >= SAFETY_DB_NUM_REGIONS_MAX)
    {
        ERROR_DBF("Invalid Region ID: %u", regionId);
        return SXM_E_INVAL;
    }

    pRegion = getRegion(pDb, regionId);
    if (NULL == pRegion)
    {
        ERROR_DBF("Failed to allocate Region %u", regionId);
        return SXM_E_ERROR;
    }

    if (SAF_DB_INVALID_REGION_ID != pRegion->regionId)
    {
        DEBUG_DBF("Region %u is already loaded", regionId);
        return SXM_E_OK;
    }

    /* Load region data section */

    blockIndex = pRoot->regionsMap[regionId << 1];
    numBlocks = pRoot->regionsMap[(regionId << 1) + 1];

    if (0 != numBlocks)
    {
        size_t dataSize;
        byte *pData =
            (byte*)sxm_tfile_alloc_and_read(pDb->tFile,
                                            blockIndex,
                                            numBlocks,
                                            &pRegion->pRegDataChain,
                                            &rc);
        if (NULL == pData)
        {
            ERROR_DBF("Failed to load data for region %u", regionId);
            return (SXMResultCode)rc;
        }

        /* Save data pointer */
        pRegion->pRegionData = pData;

        /* Number of locations in this region */
        pRegion->numLocations = *((uint*)(void*)pData);

        /* Location IDs and offsets. Size = numLocations * 2 * sizeof(uint) */
        pRegion->locIds = (uint*)(void*)(pData + sizeof(uint));

        /* Calculate map size */
        dataSize = sizeof(uint) + (pRegion->numLocations * sizeof(uint) * 2);

        /* Save the beginning of the Location entries section */
        pRegion->locEntriesBase = pData + dataSize;

        /* Calculate Locations data size */
        dataSize = (uint)(numBlocks * SAFETY_DB_BLOCK_SIZE) - dataSize;

        /* Init buffer pointing to the beginning
           of the location entries section */
        sxm_bytebuff_init(&pRegion->locationsBuf,
                          pRegion->locEntriesBase,
                          (int)dataSize, 0);

        DEBUG_DBF("Loaded Region %u from %u-%u: %u locations",
            regionId, blockIndex, numBlocks, pRegion->numLocations);
    }
    else
    {
        memset(pRegion, 0, sizeof(SafetyDbRegion));

        DEBUG_DBF("Region %u is empty", regionId);

        rc = SXM_E_NOENT;
    }

    /* Set Region ID */
    pRegion->regionId = regionId;

    if (NULL != ppRegion)
    {
        *ppRegion = pRegion;
    }

    return (SXMResultCode)rc;
}

static void freeRegion(SafetyDbRegion *pRegion)
{
    if (NULL == pRegion)
    {
        return;
    }

    if (NULL != pRegion->pRegionData)
    {
        sxe_free(pRegion->pRegionData);
        pRegion->pRegionData = NULL;
    }

    if (NULL != pRegion->pRegDataChain)
    {
        sxm_tfile_chain_free(pRegion->pRegDataChain);
        pRegion->pRegDataChain = NULL;
    }

    pRegion->regionId = SAF_DB_INVALID_REGION_ID;

    return;
}

static SXMResultCode updateRegionData(SafetyDbInstance *pDb,
                                      SafetyDbRegion *pRegion,
                                      SXMTFileStream *pStream)
{
    SafetyDbRoot *pRoot = &pDb->root;
    ushort oldNumBlocks =
        pRoot->regionsMap[pRegion->regionId * sizeof(ushort) + 1];
    uint newBlockIndex;
    uint newNumBlocks;
    SXMResultCode rc = SXM_E_OK;

    /* Write Region's data and update Regions Map */
    rc = (SXMResultCode)sxm_tstream_commit(pStream, &newBlockIndex, &newNumBlocks);
    if (SXM_E_OK != rc)
    {
        ERROR_DBF("Failed to write region %u data (%u bytes)",
            pRegion->regionId, sxm_tstream_tell(database->pStream));
        return rc;
    }

    DEBUG_DBF("Written Region %u data: %u bytes [%u-%u]",
              pRegion->regionId, sxm_tstream_tell(database->pStream),
              newBlockIndex, newNumBlocks);

    /* Release old blocks */
    if (oldNumBlocks > 0)
    {
        rc = (SXMResultCode)sxm_tfile_free(pDb->tFile, pRegion->pRegDataChain);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to free Region %u old block(s)",
                      pRegion->regionId);
            return rc;
        }

        DEBUG_DBF("Freed Region %u old block(s)", pRegion->regionId);
    }

    /* Update Regions Map */
    pRoot->regionsMap[pRegion->regionId  * sizeof(ushort)] =
        (ushort)newBlockIndex;
    pRoot->regionsMap[pRegion->regionId  * sizeof(ushort) + 1] =
        (ushort)newNumBlocks;

    DEBUG_DBF("Updated Regions Map[%u]: %u-%u",
              pRegion->regionId, newBlockIndex, newNumBlocks);

    return SXM_E_OK;
}

static SXMResultCode updateAlertTypesData(SafetyDbInstance *pDb,
                                          SXMTFileStream *pStream)
{
    ushort oldNumBlocks = pDb->root.pHeader->alertTypesNumBlocks;
    uint newBlockIndex;
    uint newNumBlocks;
    SXMResultCode rc = SXM_E_OK;

    rc = (SXMResultCode)sxm_tstream_commit(pStream, &newBlockIndex, &newNumBlocks);
    if (SXM_E_OK != rc)
    {
        ERROR_DBF("Failed to write Alert Types data (%u bytes)",
                  sxm_tstream_tell(database->pStream));
        return rc;
    }

    DEBUG_DBF("Written Alert Types data: %u bytes [%u-%u]",
              sxm_tstream_tell(database->pStream),
              newBlockIndex, newNumBlocks);

    /* Release old blocks */
    if (oldNumBlocks > 0)
    {
        rc = (SXMResultCode)sxm_tfile_free(pDb->tFile, pDb->root.pAlertTypesDataChain);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to free Alert Types old block(s)");
            return rc;
        }

        DEBUG_DBF("Freed Alert Types old block(s)");
    }

    /* Update Regions Map */
    pDb->root.pHeader->alertTypesBlockIndex = (ushort)newBlockIndex;
    pDb->root.pHeader->alertTypesNumBlocks = (ushort)newNumBlocks;

    DEBUG_DBF("Updated Alert Types data: %u-%u",
              newBlockIndex, newNumBlocks);

    return SXM_E_OK;
}

static SXMResultCode deleteRegion(SafetyDbInstance *pDb,
                                  SafetyDbRegion *pRegion)
{
    ushort numBlocks =
        pDb->root.regionsMap[pRegion->regionId * sizeof(ushort) + 1];

    /* Release region's blocks */
    if (numBlocks > 0)
    {
        int rc =
            sxm_tfile_free(pDb->tFile, pRegion->pRegDataChain);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to free Region %u block(s)",
                      pRegion->regionId);
            return (SXMResultCode)rc;
        }

        /* Update Regions Map */
        pDb->root.regionsMap[pRegion->regionId * sizeof(ushort)] = 0;
        pDb->root.regionsMap[pRegion->regionId * sizeof(ushort) + 1] = 0;

        DEBUG_DBF("Freed Region %u", pRegion->regionId);
    }

    return SXM_E_OK;
}

static void insertLocationId(uint locationId, uint offset,
                             uint *pSortedIds, uint numIds)
{
    /* pSortedIds array includes location IDs and offsets
       Location ID = pSortedIds[index * 2]
       Offset = pSortedIds[index * 2 + 1] */

    if (0 != numIds)
    {
        uint pivotIndex = numIds >> 1;

        if (locationId >= pSortedIds[pivotIndex << 1])
        {
            /* Insert given values into the top part */
            pivotIndex++;
            insertLocationId(locationId, offset,
                             &(pSortedIds[pivotIndex << 1]),
                             numIds - pivotIndex);
            return;
        }
        else
        {
            /* Insert pivot value into the top part */
            insertLocationId(pSortedIds[pivotIndex << 1],
                             pSortedIds[(pivotIndex << 1) + 1],
                             &(pSortedIds[(pivotIndex + 1) << 1]),
                             numIds - (pivotIndex + 1));
            /* Insert given values into the low part */
            insertLocationId(locationId, offset, pSortedIds, pivotIndex);
            return;
        }
    }

    /* Add given values to the end */
    pSortedIds[numIds << 1] = locationId;
    pSortedIds[(numIds << 1) + 1] = offset;

    return;
}

/* Quick search in the sorted array */
static uint findLocationIndex(uint locationId,
                              uint *pSortedIds,
                              uint startIndex,
                              uint numIds)
{
    /* pSortedIds array includes location IDs and offsets
       Location ID = pSortedIds[index * 2]
       Offset = pSortedIds[index * 2 + 1]*/

    if (0 != numIds)
    {
        uint pivotIndex = startIndex + (numIds >> 1);

        if (locationId == pSortedIds[pivotIndex << 1])
        {
            return pivotIndex;
        }
        else if (locationId > pSortedIds[pivotIndex << 1])
        {
            /* Find in the top part */
            pivotIndex++;
            return findLocationIndex(locationId,
                                     pSortedIds,
                                     pivotIndex,
                                     startIndex + numIds - pivotIndex);
        }
        else
        {
            /* Find in the low part */
            return findLocationIndex(locationId,
                                     pSortedIds,
                                     startIndex,
                                     pivotIndex - startIndex);
        }
    }

    return SAF_DB_INVALID_OFFSET;
}

static uint getLocationOffset(SafetyDbRegion *pRegion, uint locationId)
{
    uint locIdx = findLocationIndex(locationId,
                                    pRegion->locIds, 0,
                                    pRegion->numLocations);

    if (SAF_DB_INVALID_OFFSET != locIdx)
    {
        return pRegion->locIds[(locIdx << 1) + 1];
    }

    return SAF_DB_INVALID_OFFSET;
}

static SXMResultCode copyLocationData(byte *pSrcBuf,
                                      SXMTFileStream *pDstStream)
{
    byte *pSrcPointer = pSrcBuf;
    byte numSubloc = 0;

    /* Latitude */
    copyData(&pSrcPointer, pDstStream, sizeof(fix));
    /* Longitude */
    copyData(&pSrcPointer, pDstStream, sizeof(fix));
    /* Measure unit and number of sub-locations */
    numSubloc = SAF_DB_GET_NUM_SUBLOC(*pSrcPointer);
    copyData(&pSrcPointer, pDstStream, sizeof(byte));

    /* Description */
    copyString(&pSrcPointer, pDstStream);

    /* Align buffer and stream */
    alignBuf(&pSrcPointer, (size_t)(pSrcPointer - pSrcBuf));
    sxm_tstream_alignup(pDstStream, SXM_ARCH_INT_SIZE);

    /* Sublocations */
    copyData(&pSrcPointer, pDstStream,
             numSubloc * sizeof(SafetyDbSublocationEntry));

    /* Align stream */
    sxm_tstream_alignup(pDstStream, SXM_ARCH_INT_SIZE);

    /* For debug only */
    dbgUpdateLocationsStatistics(numSubloc, (size_t)(pSrcPointer - pSrcBuf));

    if (SXM_TFILE_STREAM_OK != sxm_tstream_state(pDstStream))
    {
        ERROR_DBF("Failed to write location data");
        return SXM_E_PIPE;
    }

    return SXM_E_OK;
}

static SXMResultCode readLocationEntry(SXMByteBuff *pBuf,
                                       uint locEntryOffset,
                                       SafetyDbLocationEntry *pLocEntry)
{
    byte numSublocations;
    sxm_bytebuff_seek(pBuf, locEntryOffset);

    /* Latitude and longitude */
    pLocEntry->fixLat = (fix)sxm_bytebuff_g4(pBuf);
    pLocEntry->fixLon = (fix)sxm_bytebuff_g4(pBuf);

    /* Measure unit and number of sub-locations */
    numSublocations = (byte)sxm_bytebuff_b1(pBuf);
    pLocEntry->unit = SAF_DB_GET_MEASURE_UNIT(numSublocations);
    pLocEntry->subCount = SAF_DB_GET_NUM_SUBLOC(numSublocations);

    if (SXM_BYTEBUFF_STATE_OK != sxm_bytebuff_state(pBuf))
    {
        ERROR_DBF("Failed to read location data");
        return SXM_E_PIPE;
    }

    if (pLocEntry->subCount > SAFETY_SUBLOC_COUNT_MAX)
    {
        ERROR_DBF("Number of sublocations is out of range (%u > %u)",
                  pLocEntry->subCount, SAFETY_SUBLOC_COUNT_MAX);
        return SXM_E_CORRUPT;
    }

    /* Description */
    sxm_bytebuff_string(pBuf, &pLocEntry->desc[0], sizeof(pLocEntry->desc));

    /* Align buffer by int */
    sxm_bytebuff_alignup(pBuf, sizeof(int));

    /* Read sub-locations */
    sxm_bytebuff_blob(pBuf, pLocEntry->sublocations,
        (uint)(pLocEntry->subCount * sizeof(SafetyDbSublocationEntry)));

    if (SXM_BYTEBUFF_STATE_OK != sxm_bytebuff_state(pBuf))
    {
        ERROR_DBF("Failed to read location data");
        return SXM_E_PIPE;
    }

    return SXM_E_OK;
}

static byte getActualSublocCount(SafetyDbLocationEntry *pLocEntry)
{
    byte sublocIdx;
    byte numSublocations = 0;

    for (sublocIdx = 0;
         sublocIdx < pLocEntry->subCount;
         sublocIdx++)
    {
        if (SAFETY_ALERT_TYPE_DELETE !=
            pLocEntry->sublocations[sublocIdx].typeCode)
        {
            numSublocations++;
        }
    }

    return numSublocations;
}

static SXMResultCode writeLocationEntry(SXMTFileStream *pDstStream,
                                        SafetyDbLocationEntry *pLocEntry,
                                        byte numSublocations)
{
    byte sublocIndex = 0;
    SafetyDbSublocationEntry *pSublocEntry = NULL;
#if (SAF_DB_DBG_EXTRA_LOG)
    size_t initialStreamPos = sxm_tstream_tell(pDstStream);
#endif /* #if (SAF_DB_DBG_EXTRA_LOG) */

    /* Latitude */
    sxm_tstream_put(pDstStream, pLocEntry->fixLat);
    /* Longitude */
    sxm_tstream_put(pDstStream, pLocEntry->fixLon);
    /* Measure unit and number of sub-locations */
    SAF_DB_SET_MEASURE_UNIT(numSublocations, pLocEntry->unit);
    sxm_tstream_put(pDstStream, numSublocations);

    /* Keep number of sublocations only */
    numSublocations = SAF_DB_GET_NUM_SUBLOC(numSublocations);

    /* Description */
    sxm_tstream_puts(pDstStream, pLocEntry->desc);

    /* Align stream */
    sxm_tstream_alignup(pDstStream, SXM_ARCH_INT_SIZE);

    /* Write sub-locations */
    for (sublocIndex = 0;
         sublocIndex < pLocEntry->subCount;
         sublocIndex++)
    {
        pSublocEntry = &pLocEntry->sublocations[sublocIndex];

        /* Ignore deleted entries */
        if (SAFETY_ALERT_TYPE_DELETE != pSublocEntry->typeCode)
        {
            sxm_tstream_putb(pDstStream, pSublocEntry,
                             sizeof(SafetyDbSublocationEntry));
        }
    }

    /* Align stream */
    sxm_tstream_alignup(pDstStream, SXM_ARCH_INT_SIZE);

    /* For debug only */
    dbgUpdateLocationsStatistics(numSublocations,
        sxm_tstream_tell(pDstStream) - initialStreamPos);

    if (SXM_TFILE_STREAM_OK != sxm_tstream_state(pDstStream))
    {
        ERROR_DBF("Failed to write location");
        return SXM_E_PIPE;
    }

    return SXM_E_OK;
}

static SXMResultCode readAlertTypeDescription(SafetyDbRoot *pRoot,
                                              byte typeCode,
                                              char *description,
                                              uint decsBufSize)
{
    SXMResultCode rc;

    /* Check Type Code validity */
    if (typeCode > pRoot->pHeader->alertTypeCodeMax)
    {
        ERROR_DBF("Invalid Alert Type Code: %u > %u",
                  typeCode, pRoot->pHeader->alertTypeCodeMax);
        rc = SXM_E_NOENT;
    }
    /* Check offset */
    else if (SAF_DB_INVALID_OFFSET == pRoot->alertTypesMap[typeCode])
    {
        WARN_DBF("There is no description for Alert Type Code %u", typeCode);
        rc = SXM_E_NOENT;
    }
    else
    {
        /* Copy description text */
        sxm_bytebuff_seek(&pRoot->descriptionsBuf,
                          pRoot->alertTypesMap[typeCode]);
        sxm_bytebuff_string(&pRoot->descriptionsBuf, 
                            description, decsBufSize);
        if (SXM_BYTEBUFF_STATE_OK !=
            sxm_bytebuff_state(&pRoot->descriptionsBuf))
        {
            ERROR_DBF("Failed to read description: [%u] = %u",
                      typeCode, pRoot->alertTypesMap[typeCode]);
            rc = SXM_E_PIPE;
        }
        else
        {
            rc = SXM_E_OK;
        }
    }

    return rc;
}

static void destroySafetyDbInstance(SafetyDbInstance *pDb)
{
    byte iReg = 0;

    if (NULL == pDb)
    {
        return;
    }

    while (iReg < SAF_NUM_LOADED_REGIONS_MAX)
    {
        freeRegion(&pDb->regions[iReg++]);
    }

    freeRootData(&pDb->root);

    if (NULL != pDb->tFile)
    {
        sxm_tfile_close(pDb->tFile);
    }

    sxe_free(pDb);

    return;
}

static SXMResultCode createSafetyDbInstance(char *mode, 
    SXMMakePathCallback_t makePath, SafetyDbInstance **ppDb)
{
    SafetyDbInstance *pDb;
    int rc;
    uint schema;

    /* Allocate object instance */
    pDb = (SafetyDbInstance *)sxe_calloc(1, sizeof(SafetyDbInstance));
    if (NULL == pDb)
    {
        ERROR_DBF("Failed to allocate DB instance");
        rc = SXM_E_NOMEM;
    }
    /* Open T-File */
    else if (NULL == (pDb->tFile = 
        sxm_tfile_open_cust(SAFETY_DB_FILE_TYPE,
                            SAFETY_SERVICE_NAME,
                            SAFETY_DB_FILE_NAME,
                            mode, SAFETY_SERVICE_NAME,
                            &schema, makePath, &rc)))
    {
        ERROR_DBF("Failed to open DB file");
    }
    /* Check schema version */
    else if (SAFETY_TFILE_SCHEMA_VERSION != schema)
    {
        ERROR_DBF("Invalid schema version");
        rc = SXM_E_BAD_DB;
    }
    /* Init root block data */
    else if (SXM_E_OK != (rc = loadRootData(pDb)))
    {
        ERROR_DBF("Failed to load root data");
    }
    else
    {
        byte regionIdx = 0;

        /* Set initial Region IDs */
        for (regionIdx = 0; regionIdx < SAF_NUM_LOADED_REGIONS_MAX; regionIdx++)
        {
            pDb->regions[regionIdx].regionId = SAF_DB_INVALID_REGION_ID;
        }

        /* Everything's OK */
        *ppDb = pDb;
        return SXM_E_OK;
    }

    /* ERROR. Cleanup */
    destroySafetyDbInstance(pDb);

    return (SXMResultCode)rc;
}

static SXMResultCode reloadUserDb(SXMMakePathCallback_t makePath)
{
    SXMResultCode rc = SXM_E_OK;

    destroySafetyDbInstance(database->pUserDb);
    database->pUserDb = NULL;

    /* Create user DB instance with read only access */
    rc = createSafetyDbInstance("rb", makePath, &database->pUserDb);
    if (SXM_E_OK != rc)
    {
        ERROR_DBF("Failed to create User DB instance");
    }

    return rc;
}

/* Database interface
   ==================*/

void safety_db_stop(void)
{
    if (NULL == database)
    {
        return;
    }

    if (NULL != database->pUserDb)
    {
        destroySafetyDbInstance(database->pUserDb);
        database->pUserDb = NULL;
    }

    if (NULL != database->pUpdatingDb)
    {
        WARN_DBF("Transaction is not completed");
        safety_db_cancel_transaction();
    }

    if (SAF_DB_UPDATE_NONE != database->eUpdateState)
    {
        WARN_DBF("Data update is not completed, state: %d",
                 database->eUpdateState);
    }

#ifndef SDKFILES_STANDALONE_BUILD
    sxm_mutex_destroy(&database->db_mutex);
#endif /* #ifndef SDKFILES_STANDALONE_BUILD */

    sxe_free(database);
    database = NULL;

    return;
}

SXMResultCode safety_db_start(uint debugMask, SXMMakePathCallback_t makePath)
{
    SXMResultCode rc;

    if (NULL != database)
    {
        /* Already started */
        return SXM_E_STATE;
    }

    /* Allocate main object */
    database = (SafetyDatabase *)sxe_calloc(1, sizeof(SafetyDatabase));
    if (NULL == database)
    {
        ERROR_DBF("Failed to allocate main DB object");
        return SXM_E_NOMEM;
    }

    database->debugMask = debugMask;

#ifndef SDKFILES_STANDALONE_BUILD
    sxm_mutex_init(&database->db_mutex, SXM_MUTEX_TYPE_REGULAR);
#endif /* #ifndef SDKFILES_STANDALONE_BUILD */

    /* Create user DB instance with read only access */
    rc = createSafetyDbInstance("rb", makePath, &database->pUserDb);
    if (SXM_E_OK != rc)
    {
        ERROR_DBF("Failed to create DB instance");

        safety_db_stop();
        return rc;
    }

    /* For debug only */
    dbgInitStatictics(sxm_tfile_bsize(database->pUserDb->tFile));

    /* Everything's OK */
    return SXM_E_OK;
}

SXMResultCode safety_db_get_version(ushort *pVersion)
{
    LOCK(database->db_mutex);

    if (NULL != database->pUpdatingDb)
    {
        /* UpdatingDb is available during on-going transaction */
        *pVersion = database->pUpdatingDb->root.pHeader->version;
    }
    else
    {
        /* UserDb is always available */
        *pVersion = database->pUserDb->root.pHeader->version;
    }

    UNLOCK(database->db_mutex);

    return SXM_E_OK;
}

SXMResultCode safety_db_update_version(ushort newVersion)
{
    LOCK(database->db_mutex);

    if (NULL == database->pUpdatingDb)
    {
        ERROR_DBF("Version update is not permitted"
                  " because transaction is not started");
        UNLOCK(database->db_mutex);
        return SXM_E_STATE;
    }

    /* Update local variable */
    database->pUpdatingDb->root.pHeader->version = newVersion;

    UNLOCK(database->db_mutex);

    return SXM_E_OK;
}

SXMResultCode safety_db_begin_transaction(SXMMakePathCallback_t makePath)
{
    SXMResultCode rc;

    LOCK(database->db_mutex);

    switch (0) { default: {

        /* Check if transaction is in progress */
        if (NULL != database->pUpdatingDb)
        {
            WARN_DBF("Transaction is already in progress");
            rc = SXM_E_STATE;
            break;
        }

        /* Create separate DB instance for update with read/write access */
        rc = createSafetyDbInstance("r+b", makePath, &database->pUpdatingDb);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to create Updating DB instance");
            break;
        }

        /* Start TFile transaction */
        rc = (SXMResultCode)sxm_tfile_start(database->pUpdatingDb->tFile);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to start TFile transaction");
            /* Cleanup */
            destroySafetyDbInstance(database->pUpdatingDb);
            database->pUpdatingDb = NULL;
            break;
        }

        /* Create TFile Stream */
        rc = (SXMResultCode)sxm_tstream_create(database->pUpdatingDb->tFile,
                                &database->pStream);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to create TFile Stream");
            /* Cleanup */
            sxm_tfile_cancel(database->pUpdatingDb->tFile);
            destroySafetyDbInstance(database->pUpdatingDb);
            database->pUpdatingDb = NULL;
            break;
        }
    }}

    UNLOCK(database->db_mutex);

    return rc;
}

SXMResultCode safety_db_cancel_transaction(void)
{
    SXMResultCode rc = SXM_E_OK;

    LOCK(database->db_mutex);

    if (NULL == database->pUpdatingDb)
    {
        WARN_DBF("Transaction is not started");
        rc = SXM_E_STATE;
    }
    else
    {
        SXMResultCode cleanupResult;

        if (NULL != database->pStream)
        {
            cleanupResult = (SXMResultCode)sxm_tstream_destroy(database->pStream);
            if (SXM_E_OK != cleanupResult)
            {
                ERROR_DBF("Failed to destroy TFile Stream");
                rc = cleanupResult;
            }
            database->pStream = NULL;
        }

        cleanupResult = (SXMResultCode)sxm_tfile_cancel(database->pUpdatingDb->tFile);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to cancel TFile transaction");
            rc = cleanupResult;
        }

        destroySafetyDbInstance(database->pUpdatingDb);
        database->pUpdatingDb = NULL;
    }

    UNLOCK(database->db_mutex);

    return rc;
}

SXMResultCode safety_db_commit(SXMMakePathCallback_t makePath)
{
    SXMResultCode rc;
    SXMResultCode commitResult = SXM_E_OK;

    LOCK(database->db_mutex);

    if (NULL == database->pUpdatingDb)
    {
        ERROR_DBF("Transaction has not been started");

        UNLOCK(database->db_mutex);
        return SXM_E_STATE;
    }

    if (SAF_DB_UPDATE_NONE != database->eUpdateState)
    {
        WARN_DBF("Data update is not completed, state: %d",
                 database->eUpdateState);
    }

    /* Write Regions Map */
    rc = writeRegionsMap(database->pUpdatingDb);
    if (SXM_E_OK != rc)
    {
        commitResult = rc;
        ERROR_DBF("Failed to write Regions Map");
    }
    else
    {
        /* Commit TFile */
        rc = (SXMResultCode)sxm_tfile_commit(database->pUpdatingDb->tFile);
        if (SXM_E_OK != rc)
        {
            commitResult = rc;
            ERROR_DBF("TFile commit failed");
        }
        else
        {
            DEBUG_DBF("TFile is committed. Reload User DB...");

            /* Finally reload User DB */
            rc = reloadUserDb(makePath);
            if (SXM_E_OK != rc)
            {
                commitResult = rc;
                ERROR_DBF("Failed to reload User DB");
            }
            else
            {
                DEBUG_DBF("User DB is reloaded");
            }
        }
    }

    rc = (SXMResultCode)sxm_tstream_destroy(database->pStream);
    if (SXM_E_OK != rc)
    {
        commitResult = rc;
        ERROR_DBF("Failed to destroy TFile Stream");
    }
    database->pStream = NULL;

    /* Delete updating DB instance */
    destroySafetyDbInstance(database->pUpdatingDb);
    database->pUpdatingDb = NULL;

    /* For debug only */
    dbgPrintStatistics();

    UNLOCK(database->db_mutex);

    return commitResult;
}

SXMResultCode safety_db_begin_region_update(ushort regionId)
{
    SXMResultCode rc = SXM_E_OK;
    SafetyDbRegion *pRegion = NULL;

    if (NULL == database->pUpdatingDb)
    {
        ERROR_DBF("Region update is not permitted"
                  " because transaction is not started");
        return SXM_E_STATE;
    }

    if (SAF_DB_UPDATE_NONE != database->eUpdateState)
    {
        ERROR_DBF("Region update is not permitted, state: %d",
                  database->eUpdateState);
        return SXM_E_STATE;
    }

    rc = loadRegion(database->pUpdatingDb, regionId, &pRegion);
    if (SXM_E_OK != rc && SXM_E_NOENT != rc)
    {
        ERROR_DBF("Failed to load Region %u for update",
                  regionId);
        return rc;
    }

    /* Set state */
    database->eUpdateState = SAF_DB_UPDATE_REGION;

    /* Init updating data */
    database->updatingIdMax = 0;
    database->updatingNumEntries = 0;

    rc = (SXMResultCode)sxm_tstream_clean(database->pStream);
    if (SXM_E_OK != rc)
    {
        ERROR_DBF("Failed to clean TFile Stream");
        freeRegion(pRegion);
        return rc;
    }

    return SXM_E_OK;
}

SXMResultCode safety_db_cancel_region_update(void)
{
    if (NULL == database->pUpdatingDb)
    {
        ERROR_DBF("Region update is not permitted"
                  " because transaction is not started");
        return SXM_E_STATE;
    }

    if (SAF_DB_UPDATE_REGION != database->eUpdateState)
    {
        ERROR_DBF("Region update is not permitted, state: %d",
                  database->eUpdateState);
        return SXM_E_STATE;
    }

    /* Free allocated memory
       (only one region can be loaded during update) */
    freeRegion(&database->pUpdatingDb->regions[0]);

    /* Reset state */
    database->eUpdateState = SAF_DB_UPDATE_NONE;

    return SXM_E_OK;
}

SXMResultCode safety_db_complete_region_update(void)
{
    SafetyDbRegion *pRegion = NULL;
    uint locIdx = 0;
    uint locationId = 0;
    uint locOffset = 0;
    SXMResultCode rc = SXM_E_OK;

    if (NULL == database->pUpdatingDb)
    {
        ERROR_DBF("Region update is not permitted"
                  " because transaction is not started");
        return SXM_E_STATE;
    }

    if (SAF_DB_UPDATE_REGION != database->eUpdateState)
    {
        ERROR_DBF("Region update is not permitted, state: %d",
                  database->eUpdateState);
        return SXM_E_STATE;
    }

    /* Only one region can be loaded during update */
    pRegion = &database->pUpdatingDb->regions[0];

    /* Copy old non-modified entries */
    for (locIdx = 0; locIdx < pRegion->numLocations; locIdx++)
    {
        locOffset = pRegion->locIds[(locIdx << 1) + 1];

        /* Ignore empty record */
        if (SAF_DB_INVALID_OFFSET == locOffset)
        {
            continue;
        }

        locationId = pRegion->locIds[locIdx << 1];

        /* Update max index (for debug only) */
        if (locationId > database->updatingIdMax)
        {
            database->updatingIdMax = locationId;
        }

        /* Add location ID and offset
           Location IDs must be sorted for quick search
           Note: first element of updatingIndexMap keeps number of locations
                 so Ids are added from index 1 */
        insertLocationId(locationId,
                         (uint)sxm_tstream_tell(database->pStream),
                         database->updatingIndexMap + 1,
                         database->updatingNumEntries);

        /* Copy location entry */
        rc = copyLocationData(pRegion->locEntriesBase + locOffset,
                              database->pStream);
        if (SXM_E_OK == rc)
        {
            /* Update number of saved entries */
            database->updatingNumEntries++;
        }
        else
        {
            ERROR_DBF("Failed to copy location %u-%u",
                      pRegion->regionId, locationId);
            break;
        }
    }

    if (SXM_E_OK == rc)
    {
        /* Merge Location IDs Map + Location Entries into the stream */
        if (0 != database->updatingNumEntries)
        {
            size_t dataSize;

            /* First element of updatingIndexMap keeps number of locations */
            database->updatingIndexMap[0] = database->updatingNumEntries;

            /* Calculate Location IDs Map size */
            dataSize = (1 + (2 * database->updatingNumEntries)) * sizeof(uint);

            /* Write Location IDs Map at the beginning of the stream */
            rc = (SXMResultCode)sxm_tstream_write(database->pStream,
                                   &database->updatingIndexMap[0],
                                   dataSize, TRUE);
            if (SXM_E_OK == rc)
            {
                /* For debug only */
                dbgUpdateRegionsStatistics(pRegion->regionId,
                                           database->updatingNumEntries,
                                           database->updatingIdMax,
                                           sxm_tstream_tell(database->pStream));

                /* Write Region's data into the file */
                rc = updateRegionData(database->pUpdatingDb,
                                      pRegion,
                                      database->pStream);
                if (SXM_E_OK == rc)
                {
                    DEBUG_DBF("SAVED REGION %4u: %u location(s); size: %u",
                        pRegion->regionId, database->updatingNumEntries,
                        sxm_tstream_tell(database->pStream));
                }
            }
        }
        else
        {
            /* Delete from TFile */
            rc = deleteRegion(database->pUpdatingDb, pRegion);
        }
    }

    /* Free allocated memory */
    freeRegion(pRegion);

    /* Reset state */
    database->eUpdateState = SAF_DB_UPDATE_NONE;

    return rc;
}

SXMResultCode safety_db_read_location(ushort regionId,
                                      uint locationId,
                                      SafetyDbLocationEntry *pEntry)
{
    SafetyDbRegion *pRegion = NULL;
    uint dataOffset = SAF_DB_INVALID_OFFSET;
    SXMResultCode rc;

    if (NULL != database->pUpdatingDb)
    {
        pRegion = getLoadedRegion(database->pUpdatingDb, regionId);
    }
    else
    {
        pRegion = getLoadedRegion(database->pUserDb, regionId);
    }

    if (NULL == pRegion)
    {
        ERROR_DBF("Region %u is not loaded", regionId);
        return SXM_E_ERROR;
    }

    dataOffset = getLocationOffset(pRegion, locationId);
    if (SAF_DB_INVALID_OFFSET == dataOffset)
    {
        DEBUG_DBF("There is no Location ID %u in the Region %u",
                  locationId, pRegion->regionId);
        return SXM_E_NOENT;
    }

    rc = readLocationEntry(&pRegion->locationsBuf, dataOffset, pEntry);
    if (SXM_E_OK != rc)
    {
        ERROR_DBF("Failed to read location %u-%u",
                  pRegion->regionId, locationId);
        return rc;
    }

    /* For debug only */
    dbgPrintLocation(locationId, pEntry);

    return SXM_E_OK;
}

SXMResultCode safety_db_update_location(SafetyDbUpdateType eUpdateType,
                                        uint locationId,
                                        SafetyDbLocationEntry *pEntry)
{
    SafetyDbRegion *pRegion = NULL;
    uint locIdx = SAF_DB_INVALID_OFFSET;
    byte existingEntry = 0;

    if (NULL == database->pUpdatingDb)
    {
        ERROR_DBF("Location update is not permitted"
                  " because transaction is not started");
        return SXM_E_STATE;
    }

    if (SAF_DB_UPDATE_REGION != database->eUpdateState)
    {
        ERROR_DBF("Location update is not permitted, state: %d",
                  database->eUpdateState);
        return SXM_E_STATE;
    }

    pRegion = &database->pUpdatingDb->regions[0];

    locIdx = findLocationIndex(locationId, pRegion->locIds, 0, pRegion->numLocations);
    if (SAF_DB_INVALID_OFFSET != locIdx)
    {
        /* ID match found, check if entry exists */

        uint dataOffset = pRegion->locIds[(locIdx << 1) + 1];

        /* If valid location entry exists, mark it as empty */
        if (SAF_DB_INVALID_OFFSET != dataOffset)
        {
            existingEntry = 1;
            pRegion->locIds[(locIdx << 1) + 1] = SAF_DB_INVALID_OFFSET;
        }
        else
        {
            DEBUG_DBF("There is no Location ID %u in the Region %u",
                      locationId, pRegion->regionId);
        }
    }

    /* Debug warnings */
    if (0 == existingEntry)
    {
        if (SAFETY_DB_UPDATE_DELETE == eUpdateType)
        {
            SAFETY_DB_INTEGRITY_WARNING(
                "Attempt to delete nonexistent Location %u"
                " in the region %u. Shall be ignored",
                locationId, pRegion->regionId);
            return SXM_E_NOENT;
        }
        else if (SAFETY_DB_UPDATE_MODIFY == eUpdateType)
        {
            SAFETY_DB_INTEGRITY_WARNING(
                "Attempt to modify nonexistent Location %u"
                " in the region %u. Shall be ignored",
                locationId, pRegion->regionId);
            return SXM_E_NOENT;
        }
    }
    else
    {
        if (SAFETY_DB_UPDATE_NEW == eUpdateType)
        {
            SAFETY_DB_INTEGRITY_WARNING(
                "Attempt to add existing Location %u"
                " into the region %u. Shall be replaced",
                locationId, pRegion->regionId);
        }
    }

    switch (eUpdateType)
    {
    case SAFETY_DB_UPDATE_DELETE:
        /* All done: entry is already marked as empty */
        DEBUG_DBF("Deleted Location %u from the Region %u",
                  locationId, pRegion->regionId);
        break;

    case SAFETY_DB_UPDATE_MODIFY:
        /* Fall through */
    case SAFETY_DB_UPDATE_NEW:
    {
        SXMResultCode rc;
        byte numSublocations = getActualSublocCount(pEntry);

        /* Check number of sub-locations */
        if (0 == numSublocations)
        {
            SAFETY_DB_INTEGRITY_WARNING(
                "There are no valid sub-locations for location %u-%u."
                " Location is removed.", pRegion->regionId, locationId);
            return SXM_E_INVAL;
        }

        if (numSublocations > SAFETY_NUM_SUB_LOCATIONS_MAX)
        {
            ERROR_DBF("Number of sub-locations is out of range (%u)"
                      " for location %u-%u",
                      numSublocations, pRegion->regionId, locationId);
            return SXM_E_INVAL;
        }

        DEBUG_DBF("Saving Location %u into the Region %u",
                  locationId, pRegion->regionId);

        /* For debug only */
        dbgPrintLocation(locationId, pEntry);

        /* Update max index (for debug only) */
        if (locationId > database->updatingIdMax)
        {
            database->updatingIdMax = locationId;
        }

        /* Add location ID and offset
           Location IDs must be sorted for quick search
           Note: first element of tmpIndexMap keeps number of locations
                 so Ids are added from index 1 */
        insertLocationId(locationId,
                         (uint)sxm_tstream_tell(database->pStream),
                         database->updatingIndexMap + 1,
                         database->updatingNumEntries);

        /* Write entry into the stream */
        rc = writeLocationEntry(database->pStream, pEntry, numSublocations);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to write location %u-%u",
                      pRegion->regionId, locationId);
            return rc;
        }

        /* Update number of saved entries */
        database->updatingNumEntries++;
    }
    break;

    default:
        ERROR_DBF("Invalid DB modify type");
        return SXM_E_ERROR;
    };

    return SXM_E_OK;
}

SXMResultCode safety_db_begin_alert_types_update(void)
{
    SXMResultCode rc;

    if (NULL == database->pUpdatingDb)
    {
        ERROR_DBF("Alert Types update is not permitted"
                  " because transaction is not started");
        return SXM_E_STATE;
    }

    if (SAF_DB_UPDATE_NONE != database->eUpdateState)
    {
        ERROR_DBF("Alert Types update is not permitted, state: %d",
                  database->eUpdateState);
        return SXM_E_STATE;
    }

    /* Set state */
    database->eUpdateState = SAF_DB_UPDATE_ALERT_TYPES;

    /* Init temporary data */

    /* Set initial index range */
    database->updatingIdMax =
        database->pUpdatingDb->root.pHeader->alertTypeCodeMax;

    /* Reset index map */
    memset(database->updatingIndexMap,
           (int)SAF_DB_INVALID_OFFSET,
           sizeof(database->updatingIndexMap));

    /* Reset number of entries */
    database->updatingNumEntries = 0;

    /* Reset stream */
    rc = (SXMResultCode)sxm_tstream_clean(database->pStream);
    if (SXM_E_OK != rc)
    {
        ERROR_DBF("Failed to clean TFile Stream");
        return rc;
    }

    return SXM_E_OK;
}

void safety_db_cancel_alert_types_update(void)
{
    /* Reset state */
    database->eUpdateState = SAF_DB_UPDATE_NONE;

    return;
}

SXMResultCode safety_db_complete_alert_types_update(void)
{
    SafetyDbRoot *pRoot = NULL;
    uint typeCode = 0;
    uint descOffset = 0;
    size_t dataSize = 0;
    SXMResultCode rc;

    if (NULL == database->pUpdatingDb)
    {
        ERROR_DBF("Alert Types update is not permitted"
                  " because transaction is not started");
        return SXM_E_STATE;
    }

    if (SAF_DB_UPDATE_ALERT_TYPES != database->eUpdateState)
    {
        ERROR_DBF("Alert Types update is not permitted, state: %d",
                  database->eUpdateState);
        return SXM_E_STATE;
    }

    pRoot = &database->pUpdatingDb->root;

    /* Copy old non-modified entries */
    if (NULL != pRoot->alertTypesMap)
    {
        char *pDescription;

        for (typeCode = 0;
             typeCode <= pRoot->pHeader->alertTypeCodeMax;
             typeCode++)
        {
            descOffset = pRoot->alertTypesMap[typeCode];

            /* Ignore empty records */
            if (SAF_DB_INVALID_OFFSET != descOffset)
            {
                /* Update offset */
                database->updatingIndexMap[typeCode] =
                    (uint)sxm_tstream_tell(database->pStream);

                pDescription = (char*)(pRoot->descriptionsBase + descOffset);

                rc = (SXMResultCode)sxm_tstream_puts(database->pStream, pDescription);
                if (SXM_E_OK != rc)
                {
                    ERROR_DBF("Failed to write "
                              "Alert Type %u description",
                              typeCode);
                    return rc;
                }

                /* Update number of saved entries */
                database->updatingNumEntries++;
            }
        }
    }

    /* Calculate Alert Types Descriptions map size */
    dataSize = sizeof(uint) * (database->updatingIdMax + 1);

    switch (0) { default: {

        /* Write Alert Types Descriptions map at the beginning of the stream */
        rc = (SXMResultCode)sxm_tstream_write(database->pStream,
                               &database->updatingIndexMap[0],
                               dataSize, TRUE);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to write alert Types Map into the stream");
            break;
        }

        /* Write Alert Types data into the file */
        rc = updateAlertTypesData(database->pUpdatingDb,
                                  database->pStream);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to save Alert Types data");
            break;
        }

        /* Set new max Type Code */
        pRoot->pHeader->alertTypeCodeMax = (ushort)database->updatingIdMax;

        /* Reload Alert Types data */
        freeAlertTypesData(&database->pUpdatingDb->root);
        rc = loadAlertTypesData(database->pUpdatingDb);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to reload Alert Types data");
            break;
        }

        DEBUG_DBF("SAVED Alert Types data");
    }}

    /* Reset state */
    database->eUpdateState = SAF_DB_UPDATE_NONE;

    return rc;
}

SXMResultCode safety_db_update_alert_type(SafetyDbUpdateType eUpdateType,
                                          byte typeCode,
                                          const char *description)
{
    SafetyDbRoot *pRoot = NULL;
    byte existingEntry = 0;

    if (NULL == database->pUpdatingDb)
    {
        ERROR_DBF("Alert Types update is not permitted"
                  " because transaction is not started");
        return SXM_E_STATE;
    }

    if (SAF_DB_UPDATE_ALERT_TYPES != database->eUpdateState)
    {
        ERROR_DBF("Alert Types update is not permitted, state: %d",
                  database->eUpdateState);
        return SXM_E_STATE;
    }

    pRoot = &database->pUpdatingDb->root;

    /* If entry exists, mark as empty in the old map */
    if ((NULL != pRoot->alertTypesMap) &&
        (typeCode <= pRoot->pHeader->alertTypeCodeMax))
    {
        if (SAF_DB_INVALID_OFFSET != pRoot->alertTypesMap[typeCode])
        {
            existingEntry = 1;
            pRoot->alertTypesMap[typeCode] = SAF_DB_INVALID_OFFSET;
        }
    }

    /* Debug warnings */
    if (0 == existingEntry)
    {
        if (SAFETY_DB_UPDATE_DELETE == eUpdateType)
        {
            SAFETY_DB_INTEGRITY_WARNING(
                "Attempt to delete nonexistent Alert Type %u."
                " Shall be ignored", typeCode);
        }
        else if (SAFETY_DB_UPDATE_MODIFY == eUpdateType)
        {
            SAFETY_DB_INTEGRITY_WARNING(
                "Attempt to modify nonexistent Alert Type %u."
                " Shall be added", typeCode);
        }
    }
    else
    {
        if (SAFETY_DB_UPDATE_NEW == eUpdateType)
        {
            SAFETY_DB_INTEGRITY_WARNING(
                "Attempt to add existing Alert Type %u."
                " Shall be replaced", typeCode);
        }
    }

    switch (eUpdateType)
    {
    case SAFETY_DB_UPDATE_DELETE:
        /* All done: marked as empty in the old map */
        break;

    case SAFETY_DB_UPDATE_NEW:
        /* Fall through */
    case SAFETY_DB_UPDATE_MODIFY:
    {
        SXMResultCode rc;

        /* Update map and max index */
        database->updatingIndexMap[typeCode] =
            (uint)sxm_tstream_tell(database->pStream);

        if (typeCode > database->updatingIdMax)
        {
            database->updatingIdMax = typeCode;
        }

        /* Add Alert Type Description */
        rc = (SXMResultCode)sxm_tstream_puts(database->pStream, description);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to write Alert Type %u description",
                      typeCode);
            return rc;
        }

        /* Update number of saved entries */
        database->updatingNumEntries++;
    }
    break;

    default:
        ERROR_DBF("Invalid update type");
        return SXM_E_ERROR;
    };

    return SXM_E_OK;
}

SXMResultCode safety_db_load_region(ushort regionId)
{
    SXMResultCode rc;

    LOCK(database->db_mutex);

    /* Load new region data */
    rc = loadRegion(database->pUserDb, regionId, NULL);
    if (SXM_E_NOENT == rc)
    {
        rc = SXM_E_OK;
    }

    UNLOCK(database->db_mutex);

    return rc;
}

uint safety_db_get_loc_count(ushort regionId)
{
    SafetyDbRegion *pRegion;
    uint ret = 0;

    LOCK(database->db_mutex);

    pRegion = getLoadedRegion(database->pUserDb, regionId);
    if (NULL != pRegion)
    {
        ret = pRegion->numLocations;
    }
    else
    {
        DEBUG_DBF("Region %u is not loaded", regionId);
    }

    UNLOCK(database->db_mutex);

    return ret;
}

SXMResultCode safety_db_get_loc_records(ushort regionId,
                                        uint *pRecCount,
                                        SafetyDbLocRecord *pLocRecords)
{
    SafetyDbRegion *pRegion;
    SXMResultCode rc;

    LOCK(database->db_mutex);

    pRegion = getLoadedRegion(database->pUserDb, regionId);
    if (NULL == pRegion)
    {
        ERROR_DBF("Region %u is not loaded", regionId);
        rc = SXM_E_ERROR;
    }
    else if (*pRecCount < pRegion->numLocations)
    {
        ERROR_DBF("Insufficient locations count: %u < %u",
                  *pRecCount, pRegion->numLocations);
        rc = SXM_E_INVAL;
    }
    else
    {
        uint locIdx = 0;
        uint dataOffset = 0;
        byte *pLocData = NULL;

        *pRecCount = 0;
        for (locIdx = 0; locIdx < pRegion->numLocations; locIdx++)
        {
            /* Data decoding:
            locationId = pRegion->locIds[locIdx * 2]
            dataOffset = pRegion->locIds[locIdx * 2 + 1]
            pLocData = pRegion->locEntriesBase + dataOffset */

            dataOffset = pRegion->locIds[(locIdx << 1) + 1];

            if (SAF_DB_INVALID_OFFSET == dataOffset)
            {
                DEBUG_DBF("There is no Location ID %u in the Region %u",
                          pRegion->locIds[locIdx], regionId);
                continue;
            }

            pLocData = pRegion->locEntriesBase + dataOffset;
            /* Read latitude */
            pLocRecords[*pRecCount].location.lat =
                SAF_DB_FIX_TO_FLOAT(*((fix*)(void*)pLocData));
            pLocData += sizeof(fix);
            /* Read longitude */
            pLocRecords[*pRecCount].location.lon =
                SAF_DB_FIX_TO_FLOAT(*((fix*)(void*)pLocData));

            pLocRecords[*pRecCount].regionId = regionId;
            pLocRecords[*pRecCount].locationId = pRegion->locIds[locIdx << 1];
            (*pRecCount)++;
        }

        rc = SXM_E_OK;
    }

    UNLOCK(database->db_mutex);

    return rc;
}

SXMResultCode safety_db_extract_location(ushort regionId,
                                         uint locationId,
                                         byte *pDbUnit,
                                         SXMCameraObject *pRet)
{
    SafetyDbRegion *pRegion = NULL;
    uint dataOffset = 0;
    SXMResultCode rc;

    LOCK(database->db_mutex);

    /* Read from User DB */
    pRegion = getLoadedRegion(database->pUserDb, regionId);
    if (NULL == pRegion)
    {
        ERROR_DBF("Region %u is not loaded", regionId);
        rc = SXM_E_ERROR;
    }
    else if (SAF_DB_INVALID_OFFSET ==
             (dataOffset = getLocationOffset(pRegion, locationId)))
    {
        DEBUG_DBF("There is no Location ID %u in the Region %u",
                  locationId, regionId);
        rc = SXM_E_NOENT;
    }
    else
    {
        SafetyDbLocationEntry dbLocEntry;
        byte sublocIndex = 0;
        SafetyDbSublocationEntry *pDbSublocEntry;
        SXMSafetySublocation *pSublocation;

        rc = readLocationEntry(&pRegion->locationsBuf,
                               dataOffset, &dbLocEntry);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to read location %u-%u",
                      pRegion->regionId, locationId);
            UNLOCK(database->db_mutex);
            return rc;
        }

        /* For debug only */
        dbgPrintLocation(locationId, &dbLocEntry);

        pRet->lat = SAF_DB_FIX_TO_FLOAT(dbLocEntry.fixLat);
        pRet->lon = SAF_DB_FIX_TO_FLOAT(dbLocEntry.fixLon);
        *pDbUnit = dbLocEntry.unit;
        pRet->subCount = dbLocEntry.subCount;
        strcpy(pRet->desc, dbLocEntry.desc);

        /* Read sub-locations */
        for (sublocIndex = 0;
             sublocIndex < pRet->subCount;
             sublocIndex++)
        {
            pDbSublocEntry = &dbLocEntry.sublocations[sublocIndex];
            pSublocation = &pRet->sublocations[sublocIndex];

            pSublocation->type = dbLocEntry.sublocations[sublocIndex].typeCode;

            /* Calculate sublocation latitude and longitude
               based on location coordinates and sublocation offset */
            pSublocation->lat =
                SAF_DB_FIX_TO_FLOAT(dbLocEntry.fixLat + pDbSublocEntry->latOffset);
            pSublocation->lon =
                SAF_DB_FIX_TO_FLOAT(dbLocEntry.fixLon + pDbSublocEntry->lonOffset);

            pSublocation->direction = pDbSublocEntry->direction;
            pSublocation->speed1 = SAF_DB_INT_TO_FLOAT(pDbSublocEntry->speed1);
            pSublocation->speed2 = SAF_DB_INT_TO_FLOAT(pDbSublocEntry->speed2);

            /* Read Alert Type description */
            rc = readAlertTypeDescription(&database->pUserDb->root,
                                          pSublocation->type,
                                          pSublocation->desc,
                                          sizeof(pSublocation->desc));
            if (SXM_E_OK != rc)
            {
                pSublocation->desc[0] = '\0';
            }
        }

        /* Set Region ID and Location ID */
        pRet->region = regionId;
        pRet->id = locationId;

        rc = SXM_E_OK;
    }

    UNLOCK(database->db_mutex);

    return rc;
}

void safety_db_unload_region(ushort regionId)
{
    LOCK(database->db_mutex);

    freeRegion(getLoadedRegion(database->pUserDb, regionId));

    UNLOCK(database->db_mutex);

    return;
}

void safety_db_unload_all_regions(void)
{
    byte iReg = 0;

    LOCK(database->db_mutex);

    while (iReg < SAF_NUM_LOADED_REGIONS_MAX)
    {
        freeRegion(&database->pUserDb->regions[iReg++]);
    }

    UNLOCK(database->db_mutex);

    return;
}

SXMResultCode safety_db_extract_alert_type(byte typeCode,
                                           char *description,
                                           uint descBufSize)
{
    SXMResultCode rc = SXM_E_OK;

    if (NULL == description)
    {
        ERROR_DBF("description is NULL");
        return SXM_E_FAULT;
    }

    LOCK(database->db_mutex);

    /* Read from User DB */
    rc = readAlertTypeDescription(&database->pUserDb->root,
                                  typeCode,
                                  description,
                                  descBufSize);

    UNLOCK(database->db_mutex);

    return rc;
}

SXMResultCode safety_db_create_empty(ushort version, SXMMakePathCallback_t makePath)
{
    SXMTFile *dbFile;
    int rc = SXM_E_OK;

    /* CREATE THE FILE */

    dbFile = sxm_tfile_create(SAFETY_DB_FILE_TYPE,
                              SAFETY_SERVICE_NAME,
                              SAFETY_DB_FILE_NAME,
                              SAFETY_SERVICE_NAME,
                              SAFETY_TFILE_SCHEMA_VERSION,
                              SXM_TFILE_VERSION,
                              SAFETY_DB_BLOCK_SIZE,
                              SAFETY_DB_NUM_BLOCKS_MAX,
                              SAFETY_DB_BLOCK_SIZE,
                              makePath, &rc);
    if (NULL == dbFile)
    {
        ERROR_DBF("Failed to create TFile");
        return (SXMResultCode)rc;
    }

    switch (0) { default: {

        SafetyRootHeader *pHeader;

        /* INIT ROOT SECTION */

        pHeader = (SafetyRootHeader*)sxm_tfile_root(dbFile);
        if (NULL == pHeader)
        {
            ERROR_DBF("Failed to get root data");
            rc = SXM_E_ERROR;
            break;
        }

        rc = sxm_tfile_start(dbFile);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to begin transaction");
            break;
        }

        /* Write version */
        pHeader->version = version;

        /* Empty Regions Map */
        pHeader->regionsMapNumBlocks = 0;
        pHeader->regionsMapBlockIndex = 0;

        /* Set Maximal Alert Type Code */
        pHeader->alertTypeCodeMax = 0;

        /* Empty Alert Types Map */
        pHeader->alertTypesNumBlocks = 0;
        pHeader->alertTypesBlockIndex = 0;

        /* Set the DB version and commit */
        rc = sxm_tfile_update_version(dbFile, version);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to update TFile version");
            break;
        }

        rc = sxm_tfile_commit(dbFile);
        if (SXM_E_OK != rc)
        {
            ERROR_DBF("Failed to commit TFile");
            break;
        }
    }}

    sxm_tfile_close(dbFile);

    return (SXMResultCode)rc;
}

SXMResultCode safety_db_stat(SXMTFileStat *pStat)
{
    int rc = SXM_E_OK;

    LOCK(database->db_mutex);

    if (NULL != database->pUpdatingDb)
    {
        /* UpdatingDb is available during on-going transaction */
        rc = sxm_tfile_stat(database->pUpdatingDb->tFile, pStat);
    }
    else
    {
        /* UserDb is always available */
        rc = sxm_tfile_stat(database->pUserDb->tFile, pStat);
    }

    UNLOCK(database->db_mutex);

    return (SXMResultCode)rc;
}
#endif // SXM_USE_SAFETY
