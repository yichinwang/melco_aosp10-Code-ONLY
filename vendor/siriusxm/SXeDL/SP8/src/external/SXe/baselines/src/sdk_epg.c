/************************************************************************
 *                                                                      *
 *          Analyse the EPG cycle file                                  *
 *          ==========================                                  *
 *                                                                      *
 *  Copyright 2014 Sirius XM Radio, Inc.                                *
 *  All Rights Reserved.                                                *
 *  Licensed Materials - Property of Sirius XM Radio, Inc.              *
 *                                                                      *
 ************************************************************************/
#include "sxm_build.h"
#if SXM_USE_EPG

#define DEBUG_TAG "epg"

#include "sdkfiles.h"

/** NB: TO BE SURE THAT ALL INTERNAL DATA STRUCTURES AND MACROSES ARE THE SAME **/
#define SDKFILES_BUILDER
#include <epg/sxm_epg_internal.h>
#undef SDKFILES_BUILDER

// Test Output
// ===========

// Output formatting
#define EPG_DBG_SCHEDULE_COL_WIDTH      (20)
#define EPG_DBG_SEG_POOL_COL_WIDTH      (5)
#define EPG_DBG_AU_POOL_COL_WIDTH       (10)

#if SXM_USE_EPG && defined(SDKFILES_STANDALONE_BUILD)
static void printAuPool(EpgAuPoolIndex *pIndexes, byte index)
{
    uint segNum = 0;

    EpgAuPoolIndex *pIndex = &pIndexes[index];

    // Print header
    DEBUG_SDK("\nAU POOL[%u] (EPOCH: %u; VERSION: %u; SEGMENTS: %u):",
        index, pIndex->epoch, pIndex->version, pIndex->numSegmentsReady);
    DEBUG_SDK("-------------------------------");
    DEBUG_SDK("|%*s|%*s|%*s|", EPG_DBG_AU_POOL_COL_WIDTH, "SEG#", 
        EPG_DBG_AU_POOL_COL_WIDTH, "GRID", EPG_DBG_AU_POOL_COL_WIDTH, "TEXT");
    DEBUG_SDK("-------------------------------");

    for (segNum = 0; segNum < EPG_NUM_DAYS_MAX; segNum++)
    {
        // Print segment index, number of grid AUs, number of text AUs
        // and footer
        DEBUG_SDK("|%*u|%4u/%5u|%4u/%5u|", EPG_DBG_AU_POOL_COL_WIDTH, 
            segNum, pIndex->segmentIndex[segNum].numGridAuSaved,
            pIndex->segmentIndex[segNum].numGridAuTotal,
            pIndex->segmentIndex[segNum].numTextAuSaved,
            pIndex->segmentIndex[segNum].numTextAuTotal);
        DEBUG_SDK("-------------------------------");
    }
}

void epg_check_cfile(SXMMakePathCallback_t makePath)
{
    SXMCFile *pCycleFile = NULL;
    int rc = SXM_E_OK;
    EpgCycleData *pCycleData = NULL;
    uint schema;
    SXMCFileValidationResult vc = SXM_CFILE_INVALID;
    byte poolIndex;

    switch(0) { default: {

        pCycleFile = sxm_cfile_open_ro(EPG_SERVICE_NAME, EPG_CYCLE_FILE_NAME, makePath);
        if (NULL == pCycleFile)
        {
            WARN_SDK("Failed to open CFile");
            break;
        }

        rc = sxm_cfile_alloc_and_load(pCycleFile,
                                      sizeof(EpgCycleData),
                                      (ptr*)&pCycleData);
        if (NULL == pCycleData)
        {
            WARN_SDK("Failed to load CFile content");
            break;
        }

        rc = sxm_cfile_check_format(&pCycleData->sFileRoot,
                                    EPG_SERVICE_NAME, &schema);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("CFile format (%s) verification failed",
                      EPG_SERVICE_NAME);
            break;
        }

        DEBUG_SDK("Schema version %u", schema);

        if (EPG_CFILE_SCHEMA_VERSION != schema)
        {
            WARN_SDK("Unsupported schema version %u", schema);
            break;
        }

        vc = sxm_cfile_validate(&pCycleData->sFileRoot);
        if (SXM_CFILE_FULLY_VALID != vc)
        {
            WARN_SDK("CFile validation failed with result %d", vc);
            break;
        }

        /* Check INDEX section */
        if (0 == sxm_cfile_check(&pCycleData->sFileRoot, EPG_INDEX_OFFSET, FALSE))
        {
            WARN_SDK("INDEX section (%u) is corrupted via light check",
                      EPG_INDEX_OFFSET);
            break;
        }

        if (0 == sxm_cfile_check(&pCycleData->sFileRoot, EPG_INDEX_OFFSET, TRUE))
        {
            WARN_SDK("INDEX section (%u) is corrupted via deep check",
                      EPG_INDEX_OFFSET);
            break;
        }

        /* Check HEAP section */
        if (0 == sxm_cfile_check(&pCycleData->sFileRoot, EPG_AU_HEAP_OFFSET, FALSE))
        {
            WARN_SDK("HEAP section (%u) is corrupted via light check",
                      EPG_AU_HEAP_OFFSET);
            break;
        }

        if (0 == sxm_cfile_check(&pCycleData->sFileRoot, EPG_AU_HEAP_OFFSET, TRUE))
        {
            WARN_SDK("HEAP section (%u) is corrupted via deep check",
                      EPG_AU_HEAP_OFFSET);
            break;
        }

        /* Print AU data */
        for (poolIndex = 0; poolIndex < EPG_NUM_AU_POOLS; poolIndex++)
        {
            printAuPool(pCycleData->uIndex.index, poolIndex);
        }
    }}

    if (NULL != pCycleData)
    {
        sxe_free(pCycleData);
    }

    if (NULL != pCycleFile)
    {
        sxm_cfile_close(pCycleFile, NULL);
    }
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
#endif /* SXM_USE_EPG */
