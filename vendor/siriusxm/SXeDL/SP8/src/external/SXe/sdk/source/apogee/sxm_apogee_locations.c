/************************************************************************
 *
 *            SXM_APOGEE_LOCATIONS.C
 *            ======================
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    Manage the locations and sxm ramps files
 *
 ************************************************************************/

#define DEBUG_TAG "apogee"

#include "sxm_apogee_internal.h"

typedef int (*TABLE_BSAS_DATA_FUNC)(int tableNumber, BSA *bsas);
typedef int (*BSA_LINEAR_DATA_FUNC)(BSA *bsa, Linear *linear);
typedef int (*FILTER_LINEAR_DATA_FUNC)(SXMApogeeBSAFilter *bsaFilter, SXMFixMBR *reqMbr, int type, BSA *bsa, Linear *linear);

static ApogeeService *service = NULL;

/******************************************************************************
 *
 * Helper functions
 *
******************************************************************************/

/*******************************************************************************
 *
 * Function    :  sxmMbrToFixedMbr
 *
 * Description :  This function converts an MBR in floating point notation to 
 *             :  fixed point notation.
 *
 * Parameters  :
 *          1  :  mbr - Pointer to MBR to convert.
 *          2  :  fixMbr - Pointer to fixed point MBR memory.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
static SXE_INLINE void sxmMbrToFixedMbr(const SXMMBR *mbr, SXMFixMBR *fixMbr) {
#if !SXM_USE_FIX
    fixMbr->ll.lat = float2fix(mbr->ll.lat);
    fixMbr->ll.lon = float2fix(mbr->ll.lon);
    fixMbr->ur.lat = float2fix(mbr->ur.lat);
    fixMbr->ur.lon = float2fix(mbr->ur.lon);
#else
    // These should be the same in memory.  But they are built of different types.
    // Make an assignment anyway, it is the most safe going forward. It is expected that
    // the conversion operation is done once per external API call.
    fixMbr->ll.lat = mbr->ll.lat;
    fixMbr->ll.lon = mbr->ll.lon;
    fixMbr->ur.lat = mbr->ur.lat;
    fixMbr->ur.lon = mbr->ur.lon;
#endif
}

/*******************************************************************************
 *
 * Function    :  addBsas
 *
 * Description :  This function adds data for a given BSA to the collection table.
 *
 * Parameters  :
 *          1  :  req - Pointer to a request handle.
 *          2  :  reqMbr - Pointer to MBR that defines the area this data falls in.
 *          3  :  readBuffer - Pointer to memory where the BSA data will be saved.
 *
 * Returns     :  SXM_E_OK - BSA added successfully.
 *             :  SXM_E_BAD_LOCS - Location database is corrupt or missing.
 *             :  SXM_E_NOMEM - Exceeded maximum count of BSAs.
 *
 * Note        :  
 *
 ********************************************************************************/
static int addBsas(SXMApogeeRequest *req, const SXMMBR *reqMbr, byte *readBuffer) {
    int i,j;
    int rc;
    BSA *bsa = (BSA*)(void*)readBuffer;
    LocationTable *table;
    SXMFixMBR fixMbr;

    // Tables are indexed by table number 1 thru LDB_TABLE_COUNT
    table = (LocationTable*)sxm_tfile_root(service->dbfile);
    if  (table == NULL)
        return SXM_E_BAD_LOCS;

    req->bsac = 0;
    req->country_code = SXM_APOGEE_COUNTRY_CODE;
    sxmMbrToFixedMbr(reqMbr, &fixMbr);

    for(i = 1; i <= LDB_TABLE_COUNT; i++) {
        if (!sxm_fixmbr_intersects(&fixMbr, (SXMFixMBR*)&table[i]))
            continue;

        rc = sxm_apogee_helper_ldbTableGetBsas(i, bsa);
        if (rc != SXM_E_OK) {
            ERROR_REQ("Failed to get BSAs (TABLE: %d) (%s)", i, sxm_sdk_format_result(rc));
            return rc;
        }

        DEBUG_PKT("TABLE: %d BSA count: %u", i, table[i].count);

        for (j = 0; j < table[i].count; j++) {
            if (sxm_fixmbr_intersects(&fixMbr, (SXMFixMBR*)&bsa[j])) {
                if (req->bsac >= SXM_APOGEE_MAX_REQ_BSAREF_COUNT) {
                    ERROR_REQ("Exceeded configured bsaref count (%u >= %u)",
                              req->bsac, SXM_APOGEE_MAX_REQ_BSAREF_COUNT);
                    return SXM_E_NOMEM;
                }
                req->bsaref[req->bsac] = (ushort)BSAREF(i,j);
                req->bsac++;
                DEBUG_PKT("Added TABLE: %d BSA: %d", i, j);
            }
        }
    }

    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  filterAddLinears
 *
 * Description :  This function adds Linear filters to a BSA Filter.
 *
 * Parameters  :
 *          1  :  bsaFilter - Pointer to the BSA Linears filter data.
 *          2  :  reqMbr - Pointer to MBR that defines the area this data falls in.
 *          3  :  type - Not used.
 *          4  :  bsa - Pointer to the BSA structure.
 *          5  :  linear - Pointer to Linear data to add.
 *
 * Returns     :  SXM_E_OK - Filter added.
 *             :  SXM_E_BAD_LOCS - Location database is corrupt or missing.
 *
 * Note        :  Adds linears within the selected request MBR (reqMBR) only.
 *
 ********************************************************************************/
static int filterAddLinears(SXMApogeeBSAFilter *bsaFilter, SXMFixMBR *reqMbr, int type, BSA *bsa, Linear *linear) {
    int i;

    UNUSED_VAR(type);
    
    if (bsa->lcount > SXM_APOGEE_MAX_BSA_LINEAR_COUNT) {
        ERROR_REQ("bsa exceeds linear count: count=%d maxcount=%d", bsa->lcount, SXM_APOGEE_MAX_BSA_LINEAR_COUNT);
        return SXM_E_BAD_LOCS;
    }
    
    bsaFilter->lc = 0;
    for (i = 0; i < bsa->lcount; i++) {
        if (sxm_fixmbr_intersects(reqMbr, (SXMFixMBR*)&linear[i])) {
            BITS(bsaFilter->lf, i);
            bsaFilter->lc = bsaFilter->lc + 1;
        }
    }

    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  filterAddRamps
 *
 * Description :  This function adds Ramp filters to a BSA Filter.
 *
 * Parameters  :
 *          1  :  bsaFilter - Pointer to the BSA Linears filter data.
 *          2  :  reqMbr - Pointer to MBR that defines the area this data falls in.
 *          3  :  type - LDB_RAMP_TMC or LDB_RAMP_SXM depending on format of data.
 *          4  :  bsa - Pointer to the BSA structure.
 *          5  :  linear - Pointer to data to add.
 *
 * Returns     :  SXM_E_OK - Filter added.
 *             :  SXM_E_BAD_LOCS - Location database is corrupt or missing.
 *
 * Note        :  Adds ramps within the selected request MBR (reqMBR) only.
 *
 ********************************************************************************/
static int filterAddRamps(SXMApogeeBSAFilter *bsaFilter, SXMFixMBR *reqMbr, int type, BSA *bsa, Linear *linear) {
    int i;
    
    if (bsa->rcount > SXM_APOGEE_MAX_BSA_LINEAR_COUNT) {
        ERROR_REQ("bsa exceeds ramp count: count=%d maxcount=%d", bsa->rcount, SXM_APOGEE_MAX_BSA_LINEAR_COUNT);
        return SXM_E_BAD_LOCS;
    }
    
    bsaFilter->lc = 0;
    for (i = 0; i < bsa->rcount; i++) {
        if (linear[i].type == type) {
            if (sxm_fixmbr_intersects(reqMbr, (SXMFixMBR*)&linear[i])) {
                BITS(bsaFilter ->lf, i);
                bsaFilter->lc = bsaFilter->lc + 1;
            }
        }
    }
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  makeFilter
 *
 * Description :  This function creates a BSA Filter.
 *
 * Parameters  :
 *          1  :  bsaFilter - Pointer to the BSA Linears filter data.
 *          2  :  reqMbr - Pointer to MBR that defines the area this data falls in.
 *          3  :  bsaRef - Reference to the BSA to add the filter to.
 *          4  :  type - The type of data to filter (Linear, Ramp, C & I).
 *          5  :  TableDataFunc - Function to use to get the BSA data for a table.
 *          6  :  bsaDataFunc - Function to use to get the BSA data.
 *          7  :  filterDataFunc - Function to use to add the filter.
 *
 * Returns     :  SXM_E_OK - Filter created.
 *             :  SXM_E_BAD_LOCS - Location database is corrupt or missing.
 *             :  SXM_E_INVAL - BSARef not found or its table reference is invalid.
 *
 * Note        :  This is a generic function that is combined with above functions
 *             :  to add filters for specific data types.
 *
 ********************************************************************************/
static int makeFilter(SXMApogeeBSAFilter *bsaFilter,
              SXMMBR *reqMbr,
              ushort bsaRef,
              int type,
              TABLE_BSAS_DATA_FUNC tableDataFunc,
              BSA_LINEAR_DATA_FUNC bsaDataFunc,
              FILTER_LINEAR_DATA_FUNC filterDataFunc) {
    int rc;
    int tableNumber, bsaIndex;
    byte *readBuffer = NULL;
    BSA *bsa;
    Linear *linear;
    LocationTable *table;
    SXMFixMBR fixMbr;

    table = (LocationTable *)sxm_tfile_root(service->dbfile);
    if  (table == NULL)
        return SXM_E_BAD_LOCS;

    tableNumber = BSAREF_TABLE(bsaRef);
    bsaIndex = BSAREF_INDEX(bsaRef);
    
    if (tableNumber == 0 || tableNumber > LDB_TABLE_COUNT)
        return SXM_E_INVAL;
    
    if (bsaIndex >= table[tableNumber].count)
        return SXM_E_INVAL;
    
    // We need enough memory for a table set of bsas and a bsa set of filters.
    readBuffer = (byte *)sxe_malloc(LDB_BSA_BUFFER_SIZE + LDB_FILTER_BUFFER_SIZE);
    if (!readBuffer) {
        ERROR_REQ("Failed to allocate %d bytes for read buffer.", LDB_BSA_BUFFER_SIZE + LDB_FILTER_BUFFER_SIZE);
        return SXM_E_NOMEM;
    }
    
    bsa = (BSA*)(void*)readBuffer;
    linear = (Linear*)(void*)(readBuffer + LDB_BSA_BUFFER_SIZE);
    sxmMbrToFixedMbr(reqMbr, &fixMbr);
    
    switch (0) { default: {
        if ((rc = tableDataFunc(tableNumber, bsa)) != SXM_E_OK) {
            ERROR_REQ("Failed to get bsas: bsaRef=%02x type=%d", bsaRef, type);
            break;
        }

        if ((rc = bsaDataFunc(&bsa[bsaIndex], linear)) != SXM_E_OK) {
            ERROR_REQ("Failed to get data: bsaRef=%02x type=%d", bsaRef, type);
            break;
        }
    
        if ((rc = filterDataFunc(bsaFilter, &fixMbr, type, &bsa[bsaIndex], linear)) != SXM_E_OK) {
            ERROR_REQ("Failed to process data: bsaRef=%02x type=%d", bsaRef, type);
            break;
        }
    }};
    
    sxe_free(readBuffer);
    return rc;
}

/*******************************************************************************
 *
 * Function    :  makeAllFilters
 *
 * Description :  This function creates all BSA Filters for a given type.
 *
 * Parameters  :
 *          1  :  filters - Pointer to a list of BSA Linears filter data.
 *          2  :  reqMbr - Pointer to MBR that defines the area this data falls in.
 *          3  :  req - Pointer to a request handle.
 *          4  :  type - The type of data to filter (Linear, Ramp, C & I).
 *          5  :  TableDataFunc - Function to use to get the BSA data for a table.
 *          6  :  bsaDataFunc - Function to use to get the BSA data.
 *          7  :  filterDataFunc - Function to use to add the filter.
 *
 * Returns     :  SXM_E_OK - Filters created.
 *             :  SXM_E_BAD_LOCS - Location database is corrupt or missing.
 *             :  SXM_E_INVAL - BSARef not found or its table reference is invalid.
 *             :  SXM_E_NOMEM - Insufficient memory to build the filters.
 *
 * Note        :  
 *
 ********************************************************************************/
static int makeAllFilters(SXMApogeeFilter *filters,
              SXMMBR *reqMbr,
              SXMApogeeRequest *req,
              int type,
              TABLE_BSAS_DATA_FUNC tableDataFunc,
              BSA_LINEAR_DATA_FUNC bsaDataFunc,
              FILTER_LINEAR_DATA_FUNC filterDataFunc) {
    int rc = SXM_E_OK;
    int i,j;
    int tableNumber, bsaIndex;
    byte *readBuffer = NULL;
    BSA *bsa;
    Linear *linear;
    byte tableState[LDB_TABLE_COUNT];
    SXMFixMBR fixMbr;
    
    if ((rc = sxm_apogee_helper_reqValidateSXMRequest(req, NULL)) != SXM_E_OK)
        return rc;
    
    // We need enough memory for a table set of bsas and a bsa set of filters.
    readBuffer = (byte *)sxe_malloc(LDB_BSA_BUFFER_SIZE + LDB_FILTER_BUFFER_SIZE );
    if (!readBuffer) {
        ERROR_REQ("Failed to allocate %d bytes for read buffer.", LDB_BSA_BUFFER_SIZE + LDB_FILTER_BUFFER_SIZE);
        return SXM_E_NOMEM;
    }
    
    bsa = (BSA *)(void*)readBuffer;
    linear = (Linear *)(void*)(readBuffer + LDB_BSA_BUFFER_SIZE);
    memset(tableState, 0, sizeof(tableState));
    memset(filters, 0, sizeof(SXMApogeeFilter));
    filters->bsac = req->bsac;
    sxmMbrToFixedMbr(reqMbr, &fixMbr);

    //
    // This is structured to minimize the number of times a table set of bsas is retrieved.
    // We loop over the bsa references in the request once for each unique table we encounter.
    //
    
    for (i = 0; i < req->bsac; i++) {
        tableNumber = BSAREF_TABLE(req->bsaref[i]);
    
        // We already saw this table so all bsarefs that use this table have been processed.
        if (tableState[tableNumber])
            continue;
    
        //
        // The bsaref is for a table we have not processed.
        //
    
        // Get the bsas for this table.
        if ((rc = tableDataFunc(tableNumber, bsa)) != SXM_E_OK) {
            ERROR_REQ("Failed to get bsas: table=%d", tableNumber);
            break;
        }
    
        // Start at the current bsaref we are on in the request.  All prior ones have been handled.
        for (j = i; j < req->bsac; j++) {
            // Not the current table.
            if (BSAREF_TABLE(req->bsaref[j]) != tableNumber) 
                continue;
        
            bsaIndex = BSAREF_INDEX(req->bsaref[j]);
        
            if ((rc = bsaDataFunc(&bsa[bsaIndex], linear)) != SXM_E_OK) {
                ERROR_REQ("Failed to get data: table=%d bsaindex=%d type=%d", tableNumber, bsaIndex, type);
                break;
            }

            if ((rc = filterDataFunc(&filters->f[j], &fixMbr, type, &bsa[bsaIndex], linear)) != SXM_E_OK) {
                ERROR_REQ("Failed to process data: table=%d bsaindex=%d type=%d", tableNumber, bsaIndex, type);
                break;
            }
        }
    
        if (rc != SXM_E_OK)
            break;
    
        // We have processed all bsarefs in the request for this table.
        tableState[tableNumber] = 1;
    }
    
    sxe_free(readBuffer);
    return rc;
}

/******************************************************************************
 *
 * Shared helper functions
 *
******************************************************************************/

/*******************************************************************************
 *
 * Function    :  sxm_apogee_helper_ldbTableGetBsas
 *
 * Description :  This function reads the Location Database into memory.
 *
 * Parameters  :
 *          1  :  tableNumber - Pointer to a list of BSA Linears filter data.
 *          2  :  bsas - Pointer to MBR that defines the area this data falls in.
 *
 * Returns     :  SXM_E_OK - File read successfully.
 *             :  SXM_E_BAD_LOCS - Location database is corrupt or missing.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_helper_ldbTableGetBsas(int tableNumber, BSA *bsas) {
    int result;
    uint blockCount;
    LocationTable *table = (LocationTable*)sxm_tfile_root(service->dbfile);

    if  (table == NULL)
        return SXM_E_BAD_LOCS; 

    blockCount = (uint)NUM_ALIGNED_BLOCKS(table[tableNumber].count * sizeof(BSA), sxm_tfile_bsize(service->dbfile));

    if (blockCount) {
        result = sxm_tfile_read(service->dbfile, table[tableNumber].offset, blockCount, NULL, bsas);
        if (result != (int)blockCount) {
        ERROR_REQ("sxm_tfile_read(%s) failed: offset=%u result=%d blockCount=%u",
              SXM_LOCATION_DB_FILE_NAME,
              table[tableNumber].offset,
              result,
              blockCount);
            return SXM_E_BAD_LOCS;
        }
    }

    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_helper_ldbLinearTypeGetRequiredBytes
 *
 * Description :  This function calculates the number of bytes needed for a 
 *             :  BSA Linear in the collection table.
 *
 * Parameters  :
 *          1  :  count - Number of Linears in the collection.
 *
 * Returns     :  Size (in bytes) needed.
 *
 * Note        :  
 *
 ********************************************************************************/
size_t sxm_apogee_helper_ldbLinearTypeGetRequiredBytes(ushort count) {
    uint blockSize = sxm_tfile_bsize(service->dbfile);
    return (NUM_ALIGNED_BLOCKS(count * sizeof(Linear), blockSize) * blockSize);
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_helper_ldbBsaGetLinears
 *
 * Description :  This function reads Linears from the Location Database.
 *
 * Parameters  :
 *          1  :  bsa - Pointer to the desired BSA.
 *          2  :  linear - Pointer to memory where the linear will be saved.
 *
 * Returns     :  SXM_E_OK - File read successfully.
 *             :  SXM_E_BAD_LOCS - Location database is corrupt or missing.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_helper_ldbBsaGetLinears(BSA *bsa, Linear *linear) {
    int result;
    uint blockCount;

    blockCount = (uint)NUM_ALIGNED_BLOCKS(bsa->lcount * sizeof(Linear), sxm_tfile_bsize(service->dbfile));

    if (blockCount) {
        result = sxm_tfile_read(service->dbfile,  bsa->linear, blockCount, NULL, linear);
        if (result != (int)blockCount) {
            ERROR_REQ("sxm_tfile_read(%s) failed: offset=%u result=%d blockCount=%u",
                  SXM_LOCATION_DB_FILE_NAME,
                  bsa->linear,
                  result,
                  blockCount);
            return SXM_E_BAD_LOCS;
        }
    }
    
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_helper_ldbBsaGetRamps
 *
 * Description :  This function reads Ramp data from the Location Database.
 *
 * Parameters  :
 *          1  :  bsa - Pointer to the desired BSA.
 *          2  :  linear - Pointer to memory where the Ramp will be saved.
 *
 * Returns     :  SXM_E_OK - File read successfully.
 *             :  SXM_E_BAD_LOCS - Location database is corrupt or missing.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_helper_ldbBsaGetRamps(BSA *bsa, Linear *linear) {
    int result;
    uint blockCount;

    blockCount = (uint)NUM_ALIGNED_BLOCKS(bsa->rcount * sizeof(Linear), sxm_tfile_bsize(service->dbfile));

    if (blockCount) {
        result = sxm_tfile_read(service->dbfile, bsa->ramp, blockCount, NULL, (void*)linear);
        if (result != (int)blockCount) {
            ERROR_REQ("sxm_tfile_read(%s) failed: offset=%u result=%d blockCount=%u",
                  SXM_LOCATION_DB_FILE_NAME, bsa->ramp, result, blockCount);
            return SXM_E_BAD_LOCS;
        }
    }
    
    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_helper_rdbTableGetBsas
 *
 * Description :  This function reads the SXM Ramps Database into memory.
 *
 * Parameters  :
 *          1  :  tableNumber - Pointer to a list of BSA Linears filter data.
 *          2  :  bsas - Pointer to MBR that defines the area this data falls in.
 *
 * Returns     :  SXM_E_OK - File read successfully.
 *             :  SXM_E_BAD_DB - SXM Ramps database is corrupt.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_helper_rdbTableGetBsas(int tableNumber, BSA *bsas) {
    int result;
    uint blockCount;
    LocationTable *table = (LocationTable*)sxm_tfile_root(service->dbfile_ramps);

    if  (table == NULL)
        return SXM_E_BAD_DB; 

    blockCount = (uint)NUM_ALIGNED_BLOCKS(table[tableNumber].count * sizeof(BSA), sxm_tfile_bsize(service->dbfile_ramps));

    if (blockCount) {
        result = sxm_tfile_read(service->dbfile_ramps, table[tableNumber].offset, blockCount, NULL, (byte*)bsas);
        if (result != (int)blockCount) {
        ERROR_REQ("sxm_tfile_read(%s) failed: offset=%u result=%d blockCount=%u",
                SXM_SXMRAMP_DB_FILE_NAME,
                table[tableNumber].offset,
                result,
                blockCount);
            return SXM_E_BAD_DB;
        }
    }

    return SXM_E_OK;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_helper_rdbLinearTypeGetRequiredBytes
 *
 * Description :  This function calculates the number of bytes needed for a 
 *             :  BSA Linear in the collection table.
 *
 * Parameters  :
 *          1  :  count - Number of Linears in the collection.
 *
 * Returns     :  Size (in bytes) needed.
 *
 * Note        :  
 *
 ********************************************************************************/
size_t sxm_apogee_helper_rdbLinearTypeGetRequiredBytes(ushort count) {
    uint blockSize = sxm_tfile_bsize(service->dbfile_ramps);
    return (NUM_ALIGNED_BLOCKS(count * sizeof(Linear), blockSize) * blockSize);
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_helper_rdbBsaGetRamps
 *
 * Description :  This function reads Ramp data from the SXM Ramps Database.
 *
 * Parameters  :
 *          1  :  bsa - Pointer to the desired BSA.
 *          2  :  linear - Pointer to memory where the Ramp will be saved.
 *
 * Returns     :  SXM_E_OK - File read successfully.
 *             :  SXM_E_BAD_DB - SXM Ramps database is corrupt.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_helper_rdbBsaGetRamps(BSA *bsa, Linear *linear) {
    int result;
    uint blockCount;

    blockCount = (uint)NUM_ALIGNED_BLOCKS(bsa->rcount * sizeof(Linear), sxm_tfile_bsize(service->dbfile_ramps));

    if (blockCount) {
        result = sxm_tfile_read(service->dbfile_ramps, bsa->ramp, blockCount, NULL, (void*)linear);
        if (result != (int)blockCount) {
            ERROR_REQ("sxm_tfile_read(%s) failed: offset=%u result=%d blockCount=%u",
                  SXM_SXMRAMP_DB_FILE_NAME, bsa->ramp, result, blockCount);
            return SXM_E_BAD_DB;
        }
    }
    
    return SXM_E_OK;
}


/******************************************************************************
 *
 * API entry point functions
 *
******************************************************************************/

/*******************************************************************************
 *
 * Function    :  sxm_apogee_locations_start
 *
 * Description :  This function starts the locations service by opening and 
 *             :  validating the location database.
 *
 * Parameters  :
 *          1  :  svc - Pointer to the service memory for Apogee.
 *
 * Returns     :  SXM_E_OK - File read successfully.
 *             :  SXM_E_NO_LOCS - Location database not found.
 *             :  SXM_E_BAD_LOCS - Location database is corrupt.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_locations_start(ApogeeService *svc) {
    int rc, i;
    LocationTable *table;
    uint schema;

    service = svc;

    DEBUG_DBF("sxm_apogee_locations_start(%c, %s, %s, %s, %s)",
          SXM_LOCATION_DB_TFILE_TYPE, SXM_LOCATION_DB_FOLDER_NAME,
          SXM_LOCATION_DB_FILE_NAME, "rb", SXM_LOCATION_DB_FILE_FORMAT);

    service->dbfile = sxm_tfile_open(SXM_LOCATION_DB_TFILE_TYPE,
                     service->ds.service,
                     SXM_LOCATION_DB_FILE_NAME,
                     "rb",
                     SXM_LOCATION_DB_FILE_FORMAT,
                     &schema, &rc);
    
    if (service->dbfile == NULL) {
        ERROR_DBF("sxm_tfile_open(%c, %s, %s, %s, %s) failed (%s)",
                  SXM_LOCATION_DB_TFILE_TYPE, SXM_LOCATION_DB_FOLDER_NAME,
                  SXM_LOCATION_DB_FILE_NAME, "rb", SXM_LOCATION_DB_FILE_FORMAT,
                  sxm_sdk_format_result(rc));

        if (rc == SXM_E_NO_DB)
            return SXM_E_NO_LOCS;
        else if (rc == SXM_E_BAD_DB)
            return SXM_E_BAD_LOCS;
        return rc;
    }
    
    // We can only fail due to the location database validity from here on.
    switch (0) { default: {

        if (SXM_LOCATION_DB_TFILE_SCHEMA_VERSION != schema) {
            ERROR_DBF("Unsupported schema version %u", schema);
            rc = SXM_E_BAD_LOCS;
            break;
        }

        // Range check the table bsa counts to the apogee max once here so we do not need to do it at points of usage later.
        // Tables are indexed by table number 1 thru LDB_TABLE_COUNT
        rc = SXM_E_OK;
        table = (LocationTable*)sxm_tfile_root(service->dbfile);
        for (i = 1; i <= LDB_TABLE_COUNT; i++) {
            if (table[i].count > SXM_APOGEE_MAX_TABLE_BSA_COUNT) {
                ERROR_DBF("Invalid table bsa count: table=%d count=%d max=%d",
                    i, table[i].count, SXM_APOGEE_MAX_TABLE_BSA_COUNT);
                rc = SXM_E_BAD_LOCS;
                break;
            }
        }
    
        if (rc != SXM_E_OK)
            break;

        sxm_apogee_sxmramps_start(svc);

        return SXM_E_OK;
    }};

    // if an error occurred then stop the service
    sxm_apogee_locations_stop();

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_locations_stop
 *
 * Description :  This function stops the locations service by closing the 
 *             :  location database file and setting the service pointer to NULL.
 *
 * Parameters  :
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_apogee_locations_stop() {

    DEBUG_DBF("");

    if (service->dbfile != NULL) {
        sxm_tfile_close(service->dbfile);
        service->dbfile = NULL;
    }

    sxm_apogee_sxmramps_stop();

    service = NULL;

    return;
}

/*******************************************************************************
 *
 * Function    :  addBsas
 *
 * Description :  This function adds data for a given BSA to the collection table.
 *
 * Parameters  :
 *          1  :  req - Pointer to a request handle.
 *          2  :  reqMbr - Pointer to MBR that defines the area this data falls in.
 *
 * Returns     :  SXM_E_OK - BSA added successfully.
 *             :  SXM_E_BAD_LOCS - Location database is corrupt or missing.
 *             :  SXM_E_NOMEM - Exceeded maximum count of BSAs or failed to allocate
 *             :  memory to save the BSA data in.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_locations_add_bsas(SXMApogeeRequest *req, const SXMMBR *reqMbr) {
    int rc;
    byte *readBuffer = NULL;
    
    // We only need enough memory for a tables worth of bsas.
    readBuffer = (byte*)sxe_malloc(LDB_BSA_BUFFER_SIZE);
    if (!readBuffer) {
        ERROR_REQ("Failed to allocate %d bytes for read buffer.", LDB_BSA_BUFFER_SIZE);
        return SXM_E_NOMEM;
    }
    
    rc = addBsas(req, reqMbr, readBuffer);

    sxe_free(readBuffer);
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_locations_add_linears
 *
 * Description :  This function creates a filter for adding linear data.
 *
 * Parameters  :
 *          1  :  bsaFilter - Pointer to the filter to add.
 *          2  :  reqMbr - Pointer to MBR that defines the area this data falls in.
 *          3  :  bsaRef - Reference to the BSA to add the filter to.
 *
 * Returns     :  SXM_E_OK - Filter created.
 *             :  SXM_E_BAD_LOCS - Location database is corrupt or missing.
 *             :  SXM_E_INVAL - BSARef not found or its table reference is invalid.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_locations_add_linears(SXMApogeeBSAFilter *bsaFilter,
                     SXMMBR *reqMbr,
                     ushort bsaRef) {
    return makeFilter(bsaFilter, reqMbr, bsaRef, LDB_LINEAR, sxm_apogee_helper_ldbTableGetBsas, sxm_apogee_helper_ldbBsaGetLinears, filterAddLinears);
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_locations_add_all_linears
 *
 * Description :  This function creates all BSA Filters for all Linears.
 *
 * Parameters  :
 *          1  :  filters - Pointer to a list of BSA Linears filter data.
 *          2  :  reqMbr - Pointer to MBR that defines the area this data falls in.
 *          3  :  req - Pointer to a request handle.
 *
 * Returns     :  SXM_E_OK - Filters created.
 *             :  SXM_E_BAD_LOCS - Location database is corrupt or missing.
 *             :  SXM_E_INVAL - BSARef not found or its table reference is invalid.
 *             :  SXM_E_NOMEM - Insufficient memory to build the filters.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_locations_add_all_linears(SXMApogeeFilter *filters,
                     SXMMBR *reqMbr,
                     SXMApogeeRequest *req) {
    return makeAllFilters(filters, reqMbr, req, LDB_LINEAR, sxm_apogee_helper_ldbTableGetBsas, sxm_apogee_helper_ldbBsaGetLinears, filterAddLinears);
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_locations_add_ramps
 *
 * Description :  This function creates a BSA Filter for Ramps.
 *
 * Parameters  :
 *          1  :  bsaFilter - Pointer to the BSA Linears filter data.
 *          2  :  reqMbr - Pointer to MBR that defines the area this data falls in.
 *          3  :  bsaRef - Reference to the BSA to add the filter to.
 *          4  :  type - LDB_RAMP_TMC or LDB_RAMP_SXM depending on format of data.
 *
 * Returns     :  SXM_E_OK - Filter created.
 *             :  SXM_E_BAD_LOCS - Location database is corrupt or missing.
 *             :  SXM_E_INVAL - BSARef not found or its table reference is invalid.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_locations_add_ramps(SXMApogeeBSAFilter *bsaFilter,
                   SXMMBR *reqMbr,
                   ushort bsaRef,
                   int type) {
    int rc = SXM_E_INVAL;
    switch(type) {
        case LDB_RAMP_TMC: rc = makeFilter(bsaFilter, reqMbr, bsaRef, type, sxm_apogee_helper_ldbTableGetBsas, sxm_apogee_helper_ldbBsaGetRamps, filterAddRamps); break;
        case LDB_RAMP_SXM: rc = makeFilter(bsaFilter, reqMbr, bsaRef, type, sxm_apogee_helper_rdbTableGetBsas, sxm_apogee_helper_rdbBsaGetRamps, filterAddRamps); break;
    }
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_locations_add_all_ramps
 *
 * Description :  This function creates BSA Filters for all Ramps.
 *
 * Parameters  :
 *          1  :  filters - Pointer to a list of BSA Ramps filter data.
 *          2  :  reqMbr - Pointer to MBR that defines the area this data falls in.
 *          3  :  bsaRef - Reference to the BSA to add the filter to.
 *          4  :  type - LDB_RAMP_TMC or LDB_RAMP_SXM depending on format of data.
 *
 * Returns     :  SXM_E_OK - Filters created.
 *             :  SXM_E_BAD_LOCS - Location database is corrupt or missing.
 *             :  SXM_E_INVAL - BSARef not found or its table reference is invalid.
 *             :  SXM_E_NOMEM - Insufficient memory to build the filters.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_locations_add_all_ramps(SXMApogeeFilter *filters,
                       SXMMBR *reqMbr,
                       SXMApogeeRequest *req,
                       int type) {
    int rc = SXM_E_INVAL;
    switch(type) {
        case LDB_RAMP_TMC: rc = makeAllFilters(filters, reqMbr, req, type, sxm_apogee_helper_ldbTableGetBsas, sxm_apogee_helper_ldbBsaGetRamps, filterAddRamps); break;
        case LDB_RAMP_SXM: rc = makeAllFilters(filters, reqMbr, req, type, sxm_apogee_helper_rdbTableGetBsas, sxm_apogee_helper_rdbBsaGetRamps, filterAddRamps); break;
    }
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_locations_version
 *
 * Description :  This function returns the version number for the location database.
 *
 * Parameters  :
 *          1  :  pVer - Pointer to IVI memory where the version is saved.
 *
 * Returns     :  SXM_E_OK - Version number valid.
 *             :  SXM_E_NOENT - Location database is corrupt or missing.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_locations_version(uint *pVer) {
    int ret = SXM_E_OK;

    ENTER_DBF("(pVer: %p)", pVer);

    if (service->dbfile)
        *pVer = *sxm_tfile_user(service->dbfile);
    else
        ret = SXM_E_NOENT;

    LEAVE_DBF("%s", sxm_sdk_format_result(ret));

    return ret;
}


/*******************************************************************************
 *
 * Function    :  sxm_apogee_sxmramps_open
 *
 * Description :  This function opens and validates the sxm ramps database.
 *
 * Parameters  :
 *          1  :  ppTFile - Pointer to a SXMTFile pointer
 *          2  :  mode - the file open mode  ("rb", "r+b" or "w+b" usually)
 *
 * Returns     :  SXM_E_OK - File read successfully.
 *             :  SXM_E_NO_DB - SXM ramps database not found.
 *             :  SXM_E_BAD_DB - SXM ramps database is corrupt.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_sxmramps_open(SXMTFile **ppTFile, const char *mode) {
    int rc = SXM_E_NO_DB;
    uint schema;
    int i;
    LocationTable *table;

    ENTER_DBF("()");

    *ppTFile = sxm_tfile_open( SXM_SXMRAMP_DB_TFILE_TYPE,
                            SXM_SXMRAMP_DB_FOLDER_NAME,
                            SXM_SXMRAMP_DB_FILE_NAME,
                            mode,
                            SXM_SXMRAMP_DB_FILE_FORMAT,
                            &schema, &rc);
    
    if (*ppTFile) {
        if (SXM_SXMRAMP_DB_TFILE_SCHEMA_VERSION != schema) {
            ERROR_DBF("Unsupported schema version %u", schema);
            rc = SXM_E_BAD_DB;
        } else {
            // Range check the table bsa counts to the apogee max once here so we do not need to do it at points of usage later.
            // Tables are indexed by table number 1 thru LDB_TABLE_COUNT
            table = (LocationTable*)sxm_tfile_root(*ppTFile);
            if (!table) {
                ERROR_DBF("Invalid sxmramps root block");
                rc = SXM_E_BAD_DB;
            }
            else {
                for (i = 1; i <= LDB_TABLE_COUNT; i++) {
                    if (table[i].count > SXM_APOGEE_MAX_TABLE_BSA_COUNT) {
                        ERROR_DBF("Invalid table bsa count: table=%d count=%d max=%d",
                            i, table[i].count, SXM_APOGEE_MAX_TABLE_BSA_COUNT);
                        rc = SXM_E_BAD_DB;
                        break;
                    }
                }
            }
        }    
    }
    else {
        DEBUG_DBF("Ramps DB open failed (%s)", sxm_sdk_format_result(rc));
    }

    // return file pointer if we have it
    if (rc != SXM_E_OK)
    {
        if (*ppTFile)
            sxm_tfile_close(*ppTFile);
        *ppTFile = NULL;
    }

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}


/*******************************************************************************
 *
 * Function    :  sxm_apogee_sxmramps_start
 *
 * Description :  This function opens and validates the sxm ramps database.
 *
 * Parameters  :
 *          1  :  svc - Pointer to the service memory for Apogee.
 *
 * Returns     :  SXM_E_OK - File read successfully.
 *             :  SXM_E_NO_DB - SXM ramps database not found.
 *             :  SXM_E_BAD_DB - SXM ramps database is corrupt.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_sxmramps_start(ApogeeService *svc) {
    int rc;

    UNUSED_VAR(svc);

    ENTER_DBF("");

    rc = sxm_apogee_sxmramps_open(&service->dbfile_ramps, "rb");

    // if an error occurred then stop the sxm ramps service
    if (SXM_E_OK != rc)
        sxm_apogee_sxmramps_stop();

    LEAVE_DBF("%s", sxm_sdk_format_result(rc));

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_sxmramps_stop
 *
 * Description :  This function closes the sxmramps database file.
 *
 * Parameters  :
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_apogee_sxmramps_stop() {
    if (service) 
    {
        ENTER_DBF("");

        if (service->dbfile_ramps != NULL) {
            sxm_tfile_close(service->dbfile_ramps);
            service->dbfile_ramps = NULL;
        }

        LEAVE_DBF("");
    }

    return;
}


/*******************************************************************************
 *
 * Function    :  sxm_apogee_sxmramps_version
 *
 * Description :  This function returns the version number for the sxm ramps 
 *                database.
 *
 * Parameters  :
 *          1  :  pVer - Pointer to IVI memory where the version is saved.
 *
 * Returns     :  SXM_E_OK - Version number valid.
 *             :  SXM_E_NOENT - SXM Ramps database is corrupt or missing.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_sxmramps_version(uint *pVer) {
    int ret = SXM_E_OK;

    ENTER_DBF("pVer: %p", pVer);

    if (service->dbfile_ramps)
        *pVer = *sxm_tfile_user(service->dbfile_ramps);
    else
        ret = SXM_E_NOENT;

    LEAVE_DBF("%s", sxm_sdk_format_result(ret));

    return ret;
}


/*******************************************************************************
 *
 * Function    :  sxm_apogee_sxmramps_restart
 *
 * Description :  This function restarts the sxm ramps database after update.
 *
 * Parameters  :  None
 *
 * Returns     :  SXM_E_OK - File read successfully.
 *             :  SXM_E_NO_DB - Ramps database not found.
 *             :  SXM_E_BAD_DB - Ramps database is corrupt.
 *             :  SXM_E_FAULT - Ramps service was not initialized.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_sxmramps_restart(void)
{
    int ret = SXM_E_FAULT;

    if  (service)
    {
        // Close db file
        if (service->dbfile_ramps != NULL) 
        {
            sxm_tfile_close(service->dbfile_ramps);
            service->dbfile_ramps = NULL;
        }

        // Re-open database
        ret = sxm_apogee_sxmramps_open(&service->dbfile_ramps, "rb");
    
        // if an error occurred then stop the sxm ramps service
        if (ret != SXM_E_OK)
            sxm_apogee_sxmramps_stop();
    }

    return ret;
}
