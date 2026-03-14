/************************************************************************
 *                                                                      *
 *        Build and Analyse the apogee sxm ramps database               *
 *        ===============================================               *
 *                                                                      *
 *                                 Copyright 2016 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Create and dump sramps tfile                                      *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "apogee"

#include <ctype.h>
#include <sys/stat.h>
#include "sdkfiles.h"

#define SDKFILES_BUILDER
#include "apogee/sxm_apogee_internal.h"
#undef SDKFILES_BUILDER

#define SXM_SXMRAMP_DB_TFILE_DEFAULT_VERSION     (1)
#define SXM_SXMRAMP_DB_TFILE_ROOT_BLOCKS         (2)
#define SXM_SXMRAMP_DB_TFILE_ROOT_SIZE           (SXM_SXMRAMP_DB_TFILE_BLOCK_SIZE * SXM_SXMRAMP_DB_TFILE_ROOT_BLOCKS)
#define SXM_SXMRAMP_DB_TFILE_NUM_BLOCKS_MAX      ((1024 * 1024) / SXM_SXMRAMP_DB_TFILE_BLOCK_SIZE)  //1MB

#define SXM_SXMRAMP_CSV_LINE_SIZE_MAX            (256U)

#define APOGEE_TABLE_DIR_PREFIX                 "table"
#define APOGEE_LOCATIONS_FILE_PREFIX            "locations"
#define APOGEE_TABLE_ID_LEN                     2
#define APOGEE_CSV_LINE_SIZE_MAX                256

typedef struct {
    SXMTFile *dbfile;
    LocationTable *pRoot;
    SXMTFileStream *stream;
    BSA *pBsaBuffer;
    size_t bsaBufferSize;
    uint blockSize;
    const SXMFilesInput *pFilesInput;
} RampsInputData;

typedef struct {
    uint il_type;
    uint il_idx;
    uint il_llon;
    uint il_llat;
    uint il_ulon;
    uint il_ulat;
} LocationIndexes;

typedef struct {
    uint ir_bsa;
    uint ir_loc;
    uint ir_rtype;
    uint ir_llon;
    uint ir_llat;
    uint ir_ulon;
    uint ir_ulat;
} RampsIndexes;

//
// Stand Alone Section
//
#ifdef SDKFILES_STANDALONE_BUILD

// TQL tables definition
typedef struct  
{
    ushort id, offset, count;
    double ll_lon, ll_lat, ur_lon, ur_lat;
} TableRow;

typedef struct {
    ushort tableId, id, linear, lcount, ramp, rcount;
    double ll_lon, ll_lat, ur_lon, ur_lat;
}BSARow;

typedef struct {
    char *ltype;
    ushort tableId, bsaId, id, tmc1, tmc2, count, type;
    double ll_lon, ll_lat, ur_lon, ur_lat;
}LinearRow;

SXMTQL_TABLES()
    SXMTQL_TABLE(tables)
        SXMTQL_COLUMN(id, INT, TableRow, id)
        SXMTQL_COLUMN(offset, INT, TableRow, offset)
        SXMTQL_COLUMN(count, INT, TableRow, count)
        SXMTQL_COLUMN(ll_lon, REAL, TableRow, ll_lon)
        SXMTQL_COLUMN(ll_lat, REAL, TableRow, ll_lat)
        SXMTQL_COLUMN(ur_lon, REAL, TableRow, ur_lon)
        SXMTQL_COLUMN(ur_lat, REAL, TableRow, ur_lat)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(bsas)
        SXMTQL_COLUMN(tableid, INT, BSARow, tableId)
        SXMTQL_COLUMN(id, INT, BSARow, id)
        SXMTQL_COLUMN(linear, INT, BSARow, linear)
        SXMTQL_COLUMN(lcount, INT, BSARow, lcount)
        SXMTQL_COLUMN(ramp, INT, BSARow, ramp)
        SXMTQL_COLUMN(rcount, INT, BSARow, rcount)
        SXMTQL_COLUMN(ll_lon, REAL, BSARow, ll_lon)
        SXMTQL_COLUMN(ll_lat, REAL, BSARow, ll_lat)
        SXMTQL_COLUMN(ur_lon, REAL, BSARow, ur_lon)
        SXMTQL_COLUMN(ur_lat, REAL, BSARow, ur_lat)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(linears)
        SXMTQL_COLUMN(ltype, STR, LinearRow, ltype)
        SXMTQL_COLUMN(tableid, INT, LinearRow, tableId)
        SXMTQL_COLUMN(bsaid, INT, LinearRow, bsaId)
        SXMTQL_COLUMN(id, INT, LinearRow, id)
        SXMTQL_COLUMN(tmc1, INT, LinearRow, tmc1)
        SXMTQL_COLUMN(tmc2, INT, LinearRow, tmc2)
        SXMTQL_COLUMN(count, INT, LinearRow, count)
        SXMTQL_COLUMN(type, INT, LinearRow, type)
        SXMTQL_COLUMN(ll_lon, REAL, LinearRow, ll_lon)
        SXMTQL_COLUMN(ll_lat, REAL, LinearRow, ll_lat)
        SXMTQL_COLUMN(ur_lon, REAL, LinearRow, ur_lon)
        SXMTQL_COLUMN(ur_lat, REAL, LinearRow, ur_lat)
    SXMTQL_TABLE_END()
SXMTQL_TABLES_END()

// Query tables
#define QTYPE_NONE    (0)
#define QTYPE_TABLES  (1)
#define QTYPE_BSAS    (2)
#define QTYPE_LINEARS (3)

// Linear types
#define LTYPE_LINEAR (0)
#define LTYPE_RAMP   (1)
static const char *g_lTypes[2] = {"Linear", "Ramp"};

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

/*******************************************************************************
 *
 * Function    :  saveLinears
 *
 * Description :  Allocates new blocks for linears and stores to database.
 *
 * Parameters  : 
 *          1  :  pStream = pointer to the data stream
 *          2  :  pBSA = pointer to the BSA record for the linears
 *
 * Returns     :  SXM_E_OK on success
 *
 * Note        :  
 *
 ********************************************************************************/
static int saveLinears(SXMTFileStream *pStream, BSA *pBSA) {
    int rc = SXM_E_OK;
    const size_t datasize = sxm_tstream_tell(pStream);
    uint start, blockc;

    if (pBSA && datasize) {
        rc = sxm_tstream_commit(pStream, &start, &blockc);
        if (rc == SXM_E_OK) {
            pBSA->ramp = (ushort)start;
            rc = sxm_tstream_clean(pStream);
        }
    }
    return rc;
}

/*******************************************************************************
 *
 * Function    :  saveBsa
 *
 * Description :  Allocates new blocks for BSAs and stores to database.
 *
 * Parameters  : 
 *          1  :  pDb = pointer to the database
 *          2  :  pTable = pointer to the Table record for tbe BSAs
 *          3  :  pBSA = pointer to the BSA record
 *          4  :  blockCount = number of blocks needed for the data.
 *
 * Returns     :  SXM_E_OK on success
 *
 * Note        :  
 *
 ********************************************************************************/
static int saveBsa(SXMTFile *pDb, LocationTable *pTable, BSA *pBSA, uint blockCount) {
    int rc;
    int ret;
    SXMTFileChain *pChain = NULL;

    rc = sxm_tfile_alloc(pDb, blockCount, &pChain);

    if (rc == SXM_E_OK) {
        pTable->offset = sxm_tfile_chain_start(pChain);
        ret = sxm_tfile_write(pDb, pChain, (uint)-1, pBSA);
        if (ret != (int)blockCount)
        {
            rc = SXM_E_PIPE;
        }
    }
    sxm_tfile_chain_free(pChain);

    return rc;
}

/*******************************************************************************
*
* Function    :  get_location_indexes
*
* Description :  Reading field indexes from locations file
*
*******************************************************************************/
static int get_location_indexes(SxmCsvParser *pCsvParser, LocationIndexes *pIdxs) {
    int rc = SXM_E_INVAL;

    switch (0) {
    default: {
        int tmp;

        tmp = sxm_csv_index(pCsvParser, "SXMTYPE");
        if (tmp < 0) {
            PLOG_SDK("Column 'SXMTYPE' is not found");
            break;
        }
        pIdxs->il_type = (uint)tmp;

        tmp = sxm_csv_index(pCsvParser, "SXMINDEX");
        if (tmp < 0) {
            PLOG_SDK("Column 'SXMINDEX' is not found");
            break;
        }
        pIdxs->il_idx = (uint)tmp;

        tmp = sxm_csv_index(pCsvParser, "SXLLLON");
        if (tmp < 0) {
            PLOG_SDK("Column 'SXLLLON' is not found");
            break;
        }
        pIdxs->il_llon = (uint)tmp;

        tmp = sxm_csv_index(pCsvParser, "SXLLLAT");
        if (tmp < 0) {
            PLOG_SDK("Column 'SXLLLAT' is not found");
            break;
        }
        pIdxs->il_llat = (uint)tmp;

        tmp = sxm_csv_index(pCsvParser, "SXURLON");
        if (tmp < 0) {
            PLOG_SDK("Column 'SXURLON' is not found");
            break;
        }
        pIdxs->il_ulon = (uint)tmp;

        tmp = sxm_csv_index(pCsvParser, "SXURLAT");
        if (tmp < 0) {
            PLOG_SDK("Column 'SXURLAT' is not found");
            break;
        }
        pIdxs->il_ulat = (uint)tmp;

        rc = SXM_E_OK;
    }
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  get_ramps_indexes
*
* Description :  Reading field indexes from ramps file
*
*******************************************************************************/
static int get_ramps_indexes(SxmCsvParser *pCsvParser, RampsIndexes *pIdxs) {
    int rc = SXM_E_INVAL;

    switch (0) {
    default: {
        int tmp;

        tmp = sxm_csv_index(pCsvParser, "BSA");
        if (tmp < 0) {
            PLOG_SDK("Column 'BSA' is not found");
            break;
        }
        pIdxs->ir_bsa = (uint)tmp;

        tmp = sxm_csv_index(pCsvParser, "LOCATION");
        if (tmp < 0) {
            PLOG_SDK("Column 'LOCATION' is not found");
            break;
        }
        pIdxs->ir_loc = (uint)tmp;

        tmp = sxm_csv_index(pCsvParser, "SXLLLON");
        if (tmp < 0) {
            PLOG_SDK("Column 'SXLLLON' is not found");
            break;
        }
        pIdxs->ir_llon = (uint)tmp;

        tmp = sxm_csv_index(pCsvParser, "SXLLLAT");
        if (tmp < 0) {
            PLOG_SDK("Column 'SXLLLAT' is not found");
            break;
        }
        pIdxs->ir_llat = (uint)tmp;

        tmp = sxm_csv_index(pCsvParser, "SXURLON");
        if (tmp < 0) {
            PLOG_SDK("Column 'SXURLON' is not found");
            break;
        }
        pIdxs->ir_ulon = (uint)tmp;

        tmp = sxm_csv_index(pCsvParser, "SXURLAT");
        if (tmp < 0) {
            PLOG_SDK("Column 'SXURLAT' is not found");
            break;
        }
        pIdxs->ir_ulat = (uint)tmp;

        tmp = sxm_csv_index(pCsvParser, "RTYPE");
        if (tmp < 0) {
            PLOG_SDK("Column 'RTYPE' is not found");
            break;
        }
        pIdxs->ir_rtype = (uint)tmp;

        rc = SXM_E_OK;
    }
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  process_table_entry
*
* Description :  Reading table type row
*
*******************************************************************************/
static int process_table_entry(SxmCsvParser *pCsvParser,
                               const LocationIndexes *pIdxs,
                               LocationTable *pTable) {
    int rc;

    switch (0) {
    default: {
        /* Read SXLLLON */
        rc = sxm_csv_get_fix_val(pCsvParser, pIdxs->il_llon,
            &pTable->ll_lon);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get SXLLLON. Line: %u",
                sxm_csv_current_line(pCsvParser));
            break;
        }

        /* Read SXLLLAT */
        rc = sxm_csv_get_fix_val(pCsvParser, pIdxs->il_llat,
            &pTable->ll_lat);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get SXLLLAT. Line: %u",
                sxm_csv_current_line(pCsvParser));
            break;
        }

        /* Read SXURLON */
        rc = sxm_csv_get_fix_val(pCsvParser, pIdxs->il_ulon,
            &pTable->ur_lon);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get SXURLON. Line: %u",
                sxm_csv_current_line(pCsvParser));
            break;
        }

        /* Read SXURLAT */
        rc = sxm_csv_get_fix_val(pCsvParser, pIdxs->il_ulat,
            &pTable->ur_lat);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get SXURLAT. Line: %u",
                sxm_csv_current_line(pCsvParser));
            break;
        }
    }
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  process_bsa_entry
*
* Description :  Reading BSA type row
*
*******************************************************************************/
static int process_bsa_entry(SxmCsvParser *pCsvParser, 
    const LocationIndexes *pIdxs, BSA *pBsaEntry) {
    int rc;

    switch (0) {
    default: {

        /* Read SXLLLON */
        rc = sxm_csv_get_fix_val(pCsvParser, pIdxs->il_llon,
            &pBsaEntry->ll_lon);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get SXLLLON. Line: %u",
                sxm_csv_current_line(pCsvParser));
            break;
        }

        /* Read SXLLLAT */
        rc = sxm_csv_get_fix_val(pCsvParser, pIdxs->il_llat,
            &pBsaEntry->ll_lat);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get SXLLLAT. Line: %u",
                sxm_csv_current_line(pCsvParser));
            break;
        }

        /* Read SXURLON */
        rc = sxm_csv_get_fix_val(pCsvParser, pIdxs->il_ulon,
            &pBsaEntry->ur_lon);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get SXURLON. Line: %u",
                sxm_csv_current_line(pCsvParser));
            break;
        }

        /* Read SXURLAT */
        rc = sxm_csv_get_fix_val(pCsvParser, pIdxs->il_ulat,
            &pBsaEntry->ur_lat);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get SXURLAT. Line: %u",
                sxm_csv_current_line(pCsvParser));
            break;
        }

        pBsaEntry->lcount = 0;
        pBsaEntry->rcount = 0;
    }
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  parse_locations_file
*
* Description :  Parsing single locations file
*
*******************************************************************************/
static int parse_locations_file(const SXMFilesInputProps *pProps,
                                const SXMFilesInputRecord *pRecord,
                                RampsInputData *pInputData,
                                LocationTable *pTable) {

    int rc = SXM_E_OK;
    SxmCsvParser *pCsvParser = NULL;

    switch (0) {
    default: {
        LocationIndexes idxs;
        int bsa = -1;

        rc = sdkfiles_create_buffer_psv_parser(pRecord, ',',
            SXM_SXMRAMP_CSV_LINE_SIZE_MAX,
            &pCsvParser);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to create CSV parser: %s", pProps->pFileName);
            break;
        }

        rc = get_location_indexes(pCsvParser, &idxs);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to get columns indexes: %s", pProps->pFileName);
            break;
        }

        // Clear the BSA table
        memset(pInputData->pBsaBuffer, 0, pInputData->bsaBufferSize);
        while (SXM_E_OK == rc) {
            const char *tt;

            rc = sxm_csv_next_line(pCsvParser);
            if (SXM_E_OK != rc) {
                if (SXM_E_NOENT == rc) {
                    rc = SXM_E_OK;
                }
                break;
            }

            tt = sxm_csv_str_val(pCsvParser, idxs.il_type, &rc);
            if (rc != SXM_E_OK) {
                WARN_SDK("Failed to get SXMTYPE. Line: %u",
                    sxm_csv_current_line(pCsvParser));
                rc = SXM_E_OK;
            }
            else if (*tt == 'T') {
                rc = process_table_entry(pCsvParser, &idxs, pTable);
                if (rc != SXM_E_OK) {
                    PLOG_SDK("Failed to get table information");
                    break;
                }
            }
            else if (*tt == 'B') {
                int csv_rc;
                const char *pBsa = sxm_csv_str_val(pCsvParser, idxs.il_idx, &csv_rc);
                if (SXM_E_OK != csv_rc) {
                    WARN_SDK("Failed to get SXMINDEX. Line: %u",
                        sxm_csv_current_line(pCsvParser));
                    rc = SXM_E_OK;
                }

                bsa = atoi(pBsa);
                if ((bsa > SXM_APOGEE_MAX_TABLE_BSA_COUNT) || (bsa < 0)) {
                    WARN_SDK("Invalid BSA index (%d > max(%d)). Line: %u",
                             bsa, SXM_APOGEE_MAX_TABLE_BSA_COUNT,
                             sxm_csv_current_line(pCsvParser));
                    /* skipping invalid index */
                }
                else {
                    rc = process_bsa_entry(pCsvParser, &idxs,
                        &pInputData->pBsaBuffer[bsa]);
                    if (rc != SXM_E_OK) {
                        WARN_SDK("Failed to process bsa entry %d", bsa);
                    }
                    else {
                        pTable->count++;
                    }
                }
            }
            else if ((*tt != 'L') && (*tt != 'l') && (*tt != 'R') && (*tt != 'C')) {
                WARN_SDK("Unknown record type %s", tt);
            }
        }
    }
    }

    if (NULL != pCsvParser) {
        sxm_csv_delete(pCsvParser);
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  process_ramp_entry
*
* Description :  Reading ramp type row
*
*******************************************************************************/
static int process_ramp_entry(SxmCsvParser *pCsvParser, RampsIndexes *pIdxs,
    Linear *pLinear) {
    int rc = SXM_E_INVAL;
    const char *str;
    
    switch (0) {
    default: {

        str = sxm_csv_str_val(pCsvParser, pIdxs->ir_loc, &rc);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get LOCATION. Line: %u",
                sxm_csv_current_line(pCsvParser));
            break;
        }

        pLinear->tmc1 = (ushort)atoi(str);

        str = sxm_csv_str_val(pCsvParser, pIdxs->ir_rtype, &rc);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get RTYPE. Line: %u",
                sxm_csv_current_line(pCsvParser));
            break;
        }

        pLinear->type = (ushort)atoi(str);

        /* Read SXLLLON */
        rc = sxm_csv_get_fix_val(pCsvParser, pIdxs->ir_llon,
            &pLinear->ll_lon);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get SXLLLON. Line: %u",
                sxm_csv_current_line(pCsvParser));
            break;
        }

        /* Read SXLLLAT */
        rc = sxm_csv_get_fix_val(pCsvParser, pIdxs->ir_llat,
            &pLinear->ll_lat);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get SXLLLAT. Line: %u",
                sxm_csv_current_line(pCsvParser));
            break;
        }

        /* Read SXURLON */
        rc = sxm_csv_get_fix_val(pCsvParser, pIdxs->ir_ulon,
            &pLinear->ur_lon);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get SXURLON. Line: %u",
                sxm_csv_current_line(pCsvParser));
            break;
        }

        /* Read SXURLAT */
        rc = sxm_csv_get_fix_val(pCsvParser, pIdxs->ir_ulat,
            &pLinear->ur_lat);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get SXURLAT. Line: %u",
                sxm_csv_current_line(pCsvParser));
            break;
        }

        pLinear->tmc2 = pLinear->tmc1;
        pLinear->count = 1;

        rc = SXM_E_OK;
    }
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  parse_locations_file_name
*
* Description :  Parsing file name to verify it and get table id
*
*******************************************************************************/
static int parse_locations_file_name(const char *pFileName, byte *pTableId) {

    const char *pParsingPointer = sdkfiles_get_file_name_pointer(pFileName);
    char acBuffer[APOGEE_TABLE_ID_LEN + 1];
    size_t bufLen = 0;

    /* Set pointer to the directory name */
    bufLen = strlen(APOGEE_TABLE_DIR_PREFIX);
    pParsingPointer =
        sdkfiles_get_file_name_pointer(pFileName) - 1 - APOGEE_TABLE_ID_LEN - bufLen;

    /* Verify directory name */
    if (0 != strncmp_lowercase(pParsingPointer,
        APOGEE_TABLE_DIR_PREFIX,
        bufLen))
    {
        return SXM_E_INVAL;
    }
    pParsingPointer += bufLen;

    /* Get Table Id from directory name */
    bufLen = 0;
    while (bufLen < APOGEE_TABLE_ID_LEN) {
        if (0 == isdigit(*pParsingPointer)) {
            return SXM_E_INVAL;
        }
        acBuffer[bufLen++] = *(pParsingPointer++);
    }
    acBuffer[APOGEE_TABLE_ID_LEN] = '\0';
    *pTableId = (byte)atoi(acBuffer);

    if (*pTableId == 0 || *pTableId > SXM_APOGEE_MAX_TABLE_COUNT) {
        return SXM_E_INVAL;
    }

    pParsingPointer++;

    /* Verify Locations file name */
    bufLen = strlen(APOGEE_LOCATIONS_FILE_PREFIX);
    if (0 != strncmp_lowercase(pParsingPointer,
        APOGEE_LOCATIONS_FILE_PREFIX,
        bufLen))
    {
        return SXM_E_INVAL;
    }
    pParsingPointer += bufLen;

    /* Compare Table Id */
    bufLen = 0;
    while (bufLen < APOGEE_TABLE_ID_LEN) {
        if (0 == isdigit(*pParsingPointer)) {
            return SXM_E_INVAL;
        }
        acBuffer[bufLen++] = *(pParsingPointer++);
    }
    acBuffer[APOGEE_TABLE_ID_LEN] = '\0';

    if (*pTableId != (byte)atoi(acBuffer)) {
        return SXM_E_INVAL;
    }

    return SXM_E_OK;
}

/*******************************************************************************
*
* Function    :  parse_ramps_file
*
* Description :  Parsing single ramps file
*
*******************************************************************************/
static int parse_ramps_file(const SXMFilesInputProps *pProps,
                            const SXMFilesInputRecord *pRecord,
                            RampsInputData *pInputData,
                            LocationTable *pTable) {
    int rc = SXM_E_OK;
    SxmCsvParser *pCsvParser = NULL;

    switch (0) {
    default: {
        RampsIndexes idxs;
        int bsa = -1, prev_bsa = 0;
        Linear newLinear;

        rc = sdkfiles_create_buffer_psv_parser(pRecord, ',',
            SXM_SXMRAMP_CSV_LINE_SIZE_MAX,
            &pCsvParser);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to create CSV parser: %s", pProps->pFileName);
            break;
        }

        rc = get_ramps_indexes(pCsvParser, &idxs);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to get columns indexes: %s", pProps->pFileName);
            break;
        }

        while (SXM_E_OK == rc) {
            const char *str;
            memset(&newLinear, 0, sizeof(Linear));

            rc = sxm_csv_next_line(pCsvParser);
            if (SXM_E_OK != rc) {
                if (SXM_E_NOENT == rc) {
                    rc = SXM_E_OK;
                }
                break;
            }

            str = sxm_csv_str_val(pCsvParser, idxs.ir_bsa, &rc);
            if (SXM_E_OK != rc) {
                WARN_SDK("Failed to get BSA. Line: %u", 
                    sxm_csv_current_line(pCsvParser));
                rc = SXM_E_OK;
            }
            else {
                int tmp = atoi(str);
                if ((tmp >= pTable->count) || (tmp < 0)) {
                    WARN_SDK("BSA %d out of range, ignoring. Line: %u",
                        sxm_csv_current_line(pCsvParser));
                    rc = SXM_E_OK;
                }
                else {
                    bsa = tmp;
                    if (prev_bsa > bsa) {
                        PLOG_SDK("Invalid BSA order (previous BSA %d > "
                            "current BSA %d)", prev_bsa, bsa);
                        rc = SXM_E_ERROR;
                        break;
                    }
                    else if (prev_bsa < bsa) {
                        /* next bsa detected, store previous set of ramps */
                        rc = saveLinears(pInputData->stream, &pInputData->pBsaBuffer[prev_bsa]);
                        if (SXM_E_OK != rc) {
                            PLOG_SDK("Failed to save to stream (%s)", sxm_sdk_format_result(rc));
                            break;
                        }
                        prev_bsa = bsa;

                        rc = process_ramp_entry(pCsvParser, &idxs,
                            &newLinear);
                        if (SXM_E_OK != rc) {
                            WARN_SDK("Failed to get ramp information (%s)."
                                     " Line %u", sxm_sdk_format_result(rc),
                                     sxm_csv_current_line(pCsvParser));
                        }
                        else {
                            rc = sxm_tstream_write(pInputData->stream, &newLinear,
                                sizeof(Linear), FALSE);
                            if (SXM_E_OK != rc) {
                                PLOG_SDK("Failed to save to stream (%s)", sxm_sdk_format_result(rc));
                                break;
                            }
                            pInputData->pBsaBuffer[bsa].rcount++;
                        }
                    }
                }
            }
        }

        // Save the last set of ramps
        if (rc == SXM_E_OK) {
            rc = saveLinears(pInputData->stream, &pInputData->pBsaBuffer[prev_bsa]);
            if (rc != SXM_E_OK) {
                PLOG_SDK("Failed to save to stream (%s)", sxm_sdk_format_result(rc));
            }
        }
    }
    }

    if (NULL != pCsvParser) {
        sxm_csv_delete(pCsvParser);
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  apogee_ramp_files_input_callback
*
* Description :  Callback for locations csv files
*
*******************************************************************************/
static int apogee_ramp_files_input_callback(const SXMFilesInputProps *pProps,
                                            const SXMFilesInputRecord *pRecord,
                                            void *pUserData)
{
    int rc;
    RampsInputData *pInputData = (RampsInputData*)pUserData;
    byte tableId;
    char in_ramp_name_buffer[SXE_FILE_PATH_MAX_SIZE + 1] = { 0 };
    const SXMFilesInputRecord *pRampRecord;

    /* Verify file name */
    rc = parse_locations_file_name(pProps->pFileName, &tableId);
    if (SXM_E_OK != rc) {
        WARN_SDK("Invalid file name: %s (%s)",
                 pProps->pFileName,
                 sxm_sdk_format_result(rc));
        return SXM_E_OK;
    }
    
    DEBUG_SDK("Table %u found:", tableId);
    rc = parse_locations_file(pProps, pRecord, pInputData, &pInputData->pRoot[tableId]);

    sxm_snprintf(in_ramp_name_buffer, SXE_FILE_PATH_MAX_SIZE, "Ramps%02d.csv", tableId);

    if (SXM_E_OK == rc) {
        uint bc_bsa, i;

        /* looking for ramps file */
        rc = sxm_files_input_find(pInputData->pFilesInput, in_ramp_name_buffer, &pRampRecord);
        if (SXM_E_OK == rc) {
            rc = parse_ramps_file(pProps, pRampRecord, pInputData, &pInputData->pRoot[tableId]);
            if (SXM_E_OK != rc) {
                PLOG_SDK("Cannot parse ramps file (%s)", sxm_sdk_format_result(rc));
            }
        }
        else if (SXM_E_NOENT != rc) {
            WARN_SDK("Failed to search for ramps file %s (%s)",
                     in_ramp_name_buffer, sxm_sdk_format_result(rc));
        }

        // Write out bsa blocks
        bc_bsa = (uint)NUM_ALIGNED_BLOCKS(pInputData->pRoot[tableId].count * sizeof(BSA),
            pInputData->blockSize);
        rc = saveBsa(pInputData->dbfile, &pInputData->pRoot[tableId], 
            pInputData->pBsaBuffer, bc_bsa);
        if (SXM_E_OK != rc) {
            PLOG_SDK("Cannot save db file (%s)", sxm_sdk_format_result(rc));
        }

        // Print BSA table
        DEBUG_SDK("\t%u BSAs.  (%u block(s) at %u)",
            pInputData->pRoot[tableId].count, bc_bsa, pInputData->pRoot[tableId].offset);
        for (i = 0; i < pInputData->pRoot[tableId].count; i++) {
            DEBUG_SDK("%6u: Linear %4u @ %4u.   Ramp %4u @ %4u.", i,
                pInputData->pBsaBuffer[i].lcount, pInputData->pBsaBuffer[i].linear,
                pInputData->pBsaBuffer[i].rcount, pInputData->pBsaBuffer[i].ramp);
        }
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  prepare_db_file
*
* Description :  Ramps db file initialization
*
*******************************************************************************/
static int prepare_db_file(RampsInputData *pInputData,
    SXMMakePathCallback_t makePath) {
    int rc;

    switch (0) {
    default: {

        memset(pInputData, 0, sizeof(*pInputData));

        pInputData->dbfile = sxm_tfile_create(
            SXM_SXMRAMP_DB_TFILE_TYPE,
            SXM_SXMRAMP_DB_FOLDER_NAME,
            SXM_SXMRAMP_DB_FILE_NAME,
            SXM_SXMRAMP_DB_FILE_FORMAT,
            SXM_SXMRAMP_DB_TFILE_SCHEMA_VERSION,
            SXM_TFILE_VERSION,
            SXM_SXMRAMP_DB_TFILE_ROOT_SIZE,
            SXM_SXMRAMP_DB_TFILE_NUM_BLOCKS_MAX,
            SXM_SXMRAMP_DB_TFILE_BLOCK_SIZE, makePath, &rc);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to create DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_start(pInputData->dbfile);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to start transaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Get pointer to the root block
        pInputData->pRoot = (LocationTable *)sxm_tfile_root(pInputData->dbfile);
        if (pInputData->pRoot == NULL) {
            WARN_SDK("failed to get root");
            rc = SXM_E_ERROR;
            break;
        }

        // Create the stream for update
        rc = sxm_tstream_create(pInputData->dbfile, &pInputData->stream);
        if (rc != SXM_E_OK) {
            WARN_SDK("failed to create stream (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Create buffer for BSA Indexes to linears
        pInputData->blockSize = sxm_tfile_bsize(pInputData->dbfile);
        pInputData->bsaBufferSize = NUM_ALIGNED_BLOCKS(
            SXM_APOGEE_MAX_TABLE_BSA_COUNT * sizeof(BSA),
            pInputData->blockSize) * pInputData->blockSize;
        pInputData->pBsaBuffer = (BSA*)sxe_malloc(pInputData->bsaBufferSize);
        if (pInputData->pBsaBuffer == NULL) {
            WARN_SDK("Failed to allocate %d bytes", pInputData->bsaBufferSize);
            rc = SXM_E_NOMEM;
            break;
        }
    }
    }

    if (rc != SXM_E_OK) {
        if (pInputData->pBsaBuffer != NULL) {
            sxe_free(pInputData->pBsaBuffer);
            pInputData->pBsaBuffer = NULL;
        }

        if (pInputData->stream != NULL) {
            (void)sxm_tstream_destroy(pInputData->stream);
            pInputData->stream = NULL;
        }

        if (pInputData->dbfile != NULL) {
            (void)sxm_tfile_cancel(pInputData->dbfile);
            sxm_tfile_close(pInputData->dbfile);
            pInputData->dbfile = NULL;
        }
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  apogee_sxmramp_ver
*
* Description :  Parses input file names to get version
*
* Parameters  :
*          1  :  pSource = pointer to file name with path
*          2  :  isArchive = TRUE if passed file name is archive
*          3  :  pUserData = pointer to version variable
*
* Returns     :  Nothing
*
********************************************************************************/
void apogee_sxmramp_ver(const char *pSource, BOOL isArchive, void *pUserData) {
    const char *start;
    const char *pFileName = sdkfiles_get_file_name_pointer(pSource);

    /* checking if this is zip file */
    if (TRUE != isArchive) {
        return;
    }

    start = strrchr(pFileName, 'v');
    if (NULL != start) {
        ++start;
        if (('\0' != *start) && (isdigit((unsigned char)(*start)) != 0)) {
            *((int*)pUserData) = atoi(start);
        }
    }

    return;
}

/*******************************************************************************
 *
 * Function    :  apogee_sxmramp_build
 *
 * Description :  Creates a baseline SXM ramps database T-file.
 *
 * Parameters  :
 *          1  :  pFilesInput = Input files iterator (-i parameter).
 *          2  :  makePath = callback to generate file path
 *          3  :  version = version number to apply to file (-1 for default).
 *
 * Returns     :  SXe error code
 *
 * Note        :
 *
 ********************************************************************************/
int apogee_sxmramp_build(const SXMFilesInput *pFilesInput, 
    SXMMakePathCallback_t makePath, int version) {
    int rc = SXM_E_OK;
    RampsInputData rampsData;

    if (version == -1) {
        version = SXM_SXMRAMP_DB_TFILE_DEFAULT_VERSION;
    }

    switch (0) { default: {
        SXMTFileStat st;

        rc = prepare_db_file(&rampsData, makePath);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to prepare db file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rampsData.pFilesInput = pFilesInput;

        DEBUG_SDK("\n---------- Ramps processing started --------------");

        /* Enumarate table csv files */
        rc = sxm_files_input_enumerate(pFilesInput, "csv",
            apogee_ramp_files_input_callback,
            &rampsData);
        if (SXM_E_OK != rc) {
            WARN_SDK("Input files enumeration failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Set the DB version
        rc = sxm_tfile_update_version(rampsData.dbfile, (uint)version);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to update version (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_commit(rampsData.dbfile);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to commit file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(rampsData.dbfile, &st);
        if (rc != SXM_E_OK) {
            PLOG_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(SXM_SXMRAMP_DB_FILE_NAME, st);
    }}

    if (NULL != rampsData.stream) {
        sxm_tstream_destroy(rampsData.stream);
    }

    if (NULL != rampsData.dbfile) {
        sxm_tfile_close(rampsData.dbfile);
    }

    if (NULL != rampsData.pBsaBuffer) {
        sxe_free(rampsData.pBsaBuffer);
    }

    DEBUG_SDK("------ Ramps processing completed --------");

    return rc;
}

#ifdef SDKFILES_STANDALONE_BUILD
static void tql_tableConvert(ushort id, LocationTable *src, TableRow *row)
{
    row->id = id;
    row->count = src->count;
    row->offset = src->offset;
    row->ll_lat = fix2float(src->ll_lat);
    row->ll_lon = fix2float(src->ll_lon);
    row->ur_lat = fix2float(src->ur_lat);
    row->ur_lon = fix2float(src->ur_lon);
}

static void tql_bsaConvert(ushort tableId, ushort id, BSA *src, BSARow *row)
{
    row->id = id;
    row->tableId = tableId;
    row->lcount = src->lcount;
    row->linear = src->linear;
    row->rcount = src->rcount;
    row->ramp = src->ramp;
    row->ll_lat = fix2float(src->ll_lat);
    row->ll_lon = fix2float(src->ll_lon);
    row->ur_lat = fix2float(src->ur_lat);
    row->ur_lon = fix2float(src->ur_lon);
}

static void tql_linearConvert(byte ltype, ushort tableId, ushort bsaId, ushort id, Linear *src, LinearRow *row)
{
    row->ltype = (char*)&(g_lTypes[ltype])[0];
    row->id = id;
    row->tableId = tableId;
    row->bsaId = bsaId;
    row->tmc1 = src->tmc1;
    row->tmc2 = src->tmc2;
    row->count = src->count;
    row->type = src->type;
    row->ll_lat = fix2float(src->ll_lat);
    row->ll_lon = fix2float(src->ll_lon);
    row->ur_lat = fix2float(src->ur_lat);
    row->ur_lon = fix2float(src->ur_lon);
}

/*******************************************************************************
 *
 * Function    :  apogee_sxmramp_check_tfile
 *
 * Description :  Processes a SXM ramps T-file and displays its contents.
 *
 * Parameters  : 
 *          1  :  query = tql query
 *          2  :  makePath = callback to generate file path
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void apogee_sxmramp_check_tfile(const char *query, SXMMakePathCallback_t makePath) {
    SXMTqlStatement tql = NULL;
    SXMTFile *dbfile = NULL;
    SXMTFileStat st;

    switch (0) { default: {
        int rc = SXM_E_OK;
        uint dbschema;
        LocationTable *pTables;
        BSA *pBSA;
        Linear *pLinear;
        ushort i, j, k;
        ushort qtype = QTYPE_NONE;
        uint blockSize;

        if (query) {
            if (SXM_E_OK != sxm_tql_statement(&tql, SXMTQL_DEFAULT_INTERFACE,
                                              query, SXMTQL_SERVICE_TABLES)) {
                WARN_SDK("failed to create statement for TQL query %s", query);
                break;
            }
            else if (!tql) {
                break;
            }

            if (SXM_E_OK == sxm_tql_query_table(tql, "tables")) {
                qtype = QTYPE_TABLES;
            }
            else if (SXM_E_OK == sxm_tql_query_table(tql, "bsas")) {
                qtype = QTYPE_BSAS;
            }
            else if (SXM_E_OK == sxm_tql_query_table(tql, "linears")) {
                qtype = QTYPE_LINEARS;
            }
            else {
                break;
            }
        }

        dbfile = sxm_tfile_open_cust(SXM_SXMRAMP_DB_TFILE_TYPE,
                                    SXM_SXMRAMP_DB_FOLDER_NAME,
                                    SXM_SXMRAMP_DB_FILE_NAME, "rb",
                                    SXM_SXMRAMP_DB_FILE_FORMAT, &dbschema,
                                    makePath, &rc);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to open DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(dbfile, &st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(SXM_SXMRAMP_DB_FILE_NAME, st);

        if (dbschema != SXM_SXMRAMP_DB_TFILE_SCHEMA_VERSION) {
            WARN_SDK("Unsupported schema version %u", dbschema);
            break;
        }

        pTables = (LocationTable *)sxm_tfile_root(dbfile);
        blockSize = sxm_tfile_bsize(dbfile);
        if (!pTables) {
            WARN_SDK("Failed to access memory for root!");
            break;
        }

        //    dump_alloc_map();
        for  (i = 0; i < 36; i++) {
            ushort bsac = pTables[i].count;
            uint bc = (uint)NUM_ALIGNED_BLOCKS(bsac * sizeof(BSA), blockSize);

            if  (bsac == 0)
                continue;

            if (!tql) {
                DEBUG_SDK("Table %2u: (%u, %u) [%f %f %f %f]", i, pTables[i].offset, bc,
                    fix2float(pTables[i].ll_lon), fix2float(pTables[i].ll_lat), 
                    fix2float(pTables[i].ur_lon), fix2float(pTables[i].ur_lat));
            }
            else {
                if (qtype == QTYPE_TABLES) {
                    TableRow row;

                    tql_tableConvert(i, &pTables[i], &row);
                    rc = sxm_tql_evaluate(tql, &row);
                    if (rc != SXM_E_OK) {
                        if (rc == SXM_E_NOENT) {
                            rc = SXM_E_OK;
                        }
                        else {
                            WARN_SDK("Failed to evaluate TQL statement (%s)", sxm_sdk_format_result(rc));
                            break;
                        }
                    }
                    continue;
                }
            }

            pBSA = (BSA*)sxm_tfile_alloc_and_read(dbfile, pTables[i].offset, bc, NULL, &rc);
            if (!pBSA) {
                WARN_SDK("Failed to load %u block(s) from %u (%s)",
                   bc, pTables[i].offset, sxm_sdk_format_result(rc));
                break;
            }
            else {
                for  (j = 0; j < bsac; j++) {
                    if (!tql) {
                        DEBUG_SDK("    BSA %2u:  [%f %f %f %f] %u:%u %u:%u", j,
                            fix2float(pBSA[j].ll_lon), fix2float(pBSA[j].ll_lat), 
                            fix2float(pBSA[j].ur_lon), fix2float(pBSA[j].ur_lat),
                            pBSA[j].linear, pBSA[j].lcount, pBSA[j].ramp, pBSA[j].rcount);
                    }
                    else {
                        if (qtype == QTYPE_BSAS) {
                            BSARow row;

                            tql_bsaConvert(i, j, &pBSA[j], &row);
                            rc = sxm_tql_evaluate(tql, &row);
                            if (rc != SXM_E_OK) {
                                if (rc == SXM_E_NOENT) {
                                    rc = SXM_E_OK;
                                }
                                else {
                                    WARN_SDK("Failed to evaluate TQL statement (%s)",
                                             sxm_sdk_format_result(rc));
                                    break;
                                }
                            }
                            continue;
                        }
                    }

                    if  (pBSA[j].rcount > 0) {
                        bc = (uint)NUM_ALIGNED_BLOCKS(pBSA[j].rcount * sizeof(Linear), blockSize);

                        pLinear = (Linear*)sxm_tfile_alloc_and_read(dbfile, pBSA[j].ramp, bc, NULL, &rc);
                        if (!pLinear) {
                            WARN_SDK("Failed to load %u block(s) from %u (%s)",
                                   bc, pBSA[j].ramp, sxm_sdk_format_result(rc));
                            break;
                        }
                        else {
                            for  (k = 0; k < pBSA[j].rcount; k++) {
                                if (!tql) {
                                    DEBUG_SDK("        Ramp %4u: [%f %f %f %f] %u..%u %u:%u", k,
                                        fix2float(pLinear[k].ll_lon), fix2float(pLinear[k].ll_lat), 
                                        fix2float(pLinear[k].ur_lon), fix2float(pLinear[k].ur_lat),
                                        pLinear[k].tmc1, pLinear[k].tmc2, pLinear[k].count, pLinear[k].type);
                                }
                                else {
                                    if (qtype == QTYPE_LINEARS) {
                                        LinearRow row;

                                        tql_linearConvert(LTYPE_RAMP, i, j, k, &pLinear[k], &row);
                                        rc = sxm_tql_evaluate(tql, &row);
                                        if (rc != SXM_E_OK) {
                                            if (rc == SXM_E_NOENT) {
                                                rc = SXM_E_OK;
                                            }
                                            else {
                                                WARN_SDK("Failed to evaluate TQL statement (%s)",
                                                         sxm_sdk_format_result(rc));
                                                break;
                                            }
                                        }
                                        continue;
                                    }
                                }
                            }

                            sxe_free(pLinear);
                        }
                    }
                }

                sxe_free(pBSA);    
            }
        }
    }}


    if (dbfile) {
        sxm_tfile_close(dbfile);
    }

    if (tql) {
        sxm_tql_statement_destroy(tql);
    }
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
