/************************************************************************
 *
 *            SXM_APOGEE_PATTERNS.C
 *            =====================
 *
 *                                 Copyright 2015 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    Manage the Patterns file
 *
 ************************************************************************/

#include <sxm_build.h>

#define DEBUG_TAG "apogee"

#include "sxm_apogee_internal.h"

#if (SXM_USE_APOGEE_FULL == 1)

static ApogeeService *service = NULL;

/******************************************************************************
 *
 * API entry point functions
 *
******************************************************************************/

/*******************************************************************************
 *
 * Function    :  sxm_apogee_patternsdb_update_inmem
 *
 * Description :  This function updates the patterns database in memory root
*                 block while update is occurring.
 *
 * Parameters  :
 *          1  :  dataIndex - index into the BSA_data table.
 *          2  :  newOffset - new value to store.
 *
 * Returns     :  SXM_E_OK - File read successfully.
 *             :  SXM_E_NO_DB - Patterns database not found.
 *             :  SXM_E_BAD_DB - Patterns database is corrupt.
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_apogee_patternsdb_update_inmem(uint dataIndex, ushort newOffset)
{
    PTRN_ROOT_BLOCK *pTable = (PTRN_ROOT_BLOCK*)sxm_tfile_root(service->dbfile_ptrn);

    if  (pTable != NULL)
    {
        pTable->BSA_data[dataIndex] = newOffset;        
    }    
}


/*******************************************************************************
 *
 * Function    :  sxm_apogee_patternsdb_open
 *
 * Description :  This function opens and validates the patterns database.
 *
 * Parameters  :
 *          1  :  ppTFile - Pointer to a SXMTFile pointer
 *          2  :  mode - the file open mode  ("rb", "r+b" or "w+b" usually)
 *
 * Returns     :  SXM_E_OK - File read successfully.
 *             :  SXM_E_NO_DB - Patterns database not found.
 *             :  SXM_E_BAD_DB - Patterns database is corrupt.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_patternsdb_open(SXMTFile **ppTFile, const char *mode)
{
    int rc = SXM_E_NO_DB;
    uint schema;

    ENTER_DBF("");

    // open the grid database
    *ppTFile = sxm_tfile_open( APOGEE_PDB_TFILE_TYPE, 
                             service->ds.service, 
                             APOGEE_PDB_FILENAME, 
                             mode, 
                             APOGEE_PDB_FILE_FORMAT, 
                             &schema, 
                             &rc);
    if (*ppTFile)
    {
        // if schema does not match, it is of no use
        if (APOGEE_PDB_TFILE_SCHEMA_VERSION != schema)
        {
            ERROR_DBF("Unsupported schema version %u", schema);
            rc = SXM_E_BAD_DB;
        }
    }
    else {
        ERROR_DBF("Patterns DB open failed (%s)", sxm_sdk_format_result(rc));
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
 * Function    :  sxm_apogee_patterns_start
 *
 * Description :  This function starts the patterns service by opening and 
 *             :  validating the patterns database.
 *
 * Parameters  :
 *          1  :  svc - Pointer to the service memory for Apogee.
 *
 * Returns     :  SXM_E_OK - File read successfully.
 *             :  SXM_E_NO_DB - Patterns database not found.
 *             :  SXM_E_BAD_DB - Patterns database is corrupt.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_patterns_start(ApogeeService *svc) 
{
    int ret;
    
    service = svc;

    ENTER_DBF("");

    ret = sxm_apogee_patternsdb_open(&service->dbfile_ptrn, "rb");
    
    // if an error occurred then stop the patterns service
    if (ret != SXM_E_OK)
        sxm_apogee_patterns_stop();

    LEAVE_DBF("%s", sxm_sdk_format_result(ret));

    return ret;
}


/*******************************************************************************
 *
 * Function    :  sxm_apogee_patterns_stop
 *
 * Description :  This function stops the patterns service by closing the 
 *             :  patterns database file and setting the service pointer to NULL.
 *
 * Parameters  :
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_apogee_patterns_stop( void )
{
    if (service)
    {
        CALLR_DBF("");

        if (service->dbfile_ptrn != NULL) 
        {
            sxm_tfile_close(service->dbfile_ptrn);
            service->dbfile_ptrn = NULL;
        }
        service = NULL;
    }

    return;
}


/*******************************************************************************
 *
 * Function    :  sxm_apogee_patterns_restart
 *
 * Description :  This function restarts the patterns database after update.
 *
 * Parameters  :  None
 *
 * Returns     :  SXM_E_OK - File read successfully.
 *             :  SXM_E_NO_DB - Patterns database not found.
 *             :  SXM_E_BAD_DB - Patterns database is corrupt.
 *             :  SXM_E_FAULT - Patterns service was not initialized.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_patterns_restart( void ) 
{
    int ret = SXM_E_FAULT;

    if  (service)
    {
        // Close db file
        if (service->dbfile_ptrn != NULL) 
        {
            sxm_tfile_close(service->dbfile_ptrn);
            service->dbfile_ptrn = NULL;
        }

        // Re-open database
        ret = sxm_apogee_patternsdb_open(&service->dbfile_ptrn, "rb");
    
        // if an error occurred then stop the patterns service
        if (ret != SXM_E_OK)
            sxm_apogee_patterns_stop();
    }

    return ret;
}


/*******************************************************************************
 *
 * Function    :  sxm_apogee_patterns_version
 *
 * Description :  This function returns the version number for the patterns database.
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
int sxm_apogee_patterns_version(uint *pVer) 
{
    int ret = SXM_E_NOENT;

    *pVer = 0;
    if (service) 
    {
        ENTER_DBF("(pVer: %p)", pVer);

        if (service->dbfile_ptrn)
        {
            *pVer = *sxm_tfile_user(service->dbfile_ptrn);
            ret = SXM_E_OK; 
        }

        LEAVE_DBF("%s", sxm_sdk_format_result(ret));
    }

    return ret;
}


/*******************************************************************************
 *
 * Function    :  sxm_apogee_patterns_open_hist_pattern
 *
 * Description :  This function returns a pointer to a file bit buffer for a stored 
 *                traffic pattern for a given historical index.
 *
 * Parameters  :
 *          1  :  tableNumber - Table number of requested pattern.
 *          2  :  bsa - BSA of requested pattern.
 *          3  :  season_idx - Season index (Summer = 0, Winter = 1).
 *          3  :  day_idx - Day of the week index (Sun = 0, ... Fri = 5, Sat = 6).
 *          3  :  interval_idx - Interval index (00:00-00:15UTC = 0, 00:15-00:30UTC = 1, ...).
 *          4  :  pPtrnBuf - Pointer to a bit buffer structure of pattern data.
 *
 * Returns     :  SXM_E_OK - Data is ready to be loaded into buffer.
 *             :  SXM_E_BAD_DB - History database is corrupt.
 *             :  SXM_E_NOENT - Pattern file doesn't exist.
 *             :  SXM_E_PIPE - Pattern file is corrupt.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_patterns_open_hist_pattern(uint tableNumber, uint bsa, 
                                          uint season_idx, uint day_idx, uint interval_idx, 
                                          PTRN_BIN_BUFFER *pPtrnBuf)
{
    int ret = SXM_E_OK;    

    PTRN_ROOT_BLOCK *pTable = (PTRN_ROOT_BLOCK*)sxm_tfile_root(service->dbfile_ptrn);

    if  (pTable == NULL)
        ret =  SXM_E_BAD_DB;
    else
    {
        uint bsa_offset = pTable->BSA_data[pTable->offset[tableNumber] - sizeof(pTable->offset) + 1 + bsa];
        PTRN_DATA_BLOCK* pData;
        int result;
            
        pData = (PTRN_DATA_BLOCK*) sxm_tfile_alloc_and_read(service->dbfile_ptrn, bsa_offset, 1, NULL, &result);

        if (pData == NULL) 
        {
            ERROR_REQ("sxm_tfile_read(%s) failed: offset=%u result=%d",
                  APOGEE_PDB_FILENAME,
                  pTable->offset,
                  result);
            ret = SXM_E_BAD_DB;
        }
        else
        {
            uint pattern = pData->history_index[(season_idx * APOGEE_PDB_TFILE_SEASONS_OFFSET) + (day_idx * APOGEE_PDB_TFILE_DAYS_OFFSET) + interval_idx];
            sxe_free(pData);

            ret = sxm_apogee_patterns_open_pattern(tableNumber, bsa, pattern, pPtrnBuf);
        }
    }

    return ret;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_patterns_open_pattern
 *
 * Description :  This function returns a pointer to a file bit buffer for a stored 
 *                traffic pattern.
 *
 * Parameters  :
 *          1  :  tableNumber - Table number of requested pattern.
 *          2  :  bsa - BSA of requested pattern.
 *          3  :  pattern - Pattern index of requested pattern.
 *          4  :  pPtrnBuf - Pointer to a bit buffer structure of pattern data.
 *
 * Returns     :  SXM_E_OK - Data is ready to be loaded into buffer.
 *             :  SXM_E_NOENT - Pattern file doesn't exist.
 *             :  SXM_E_PIPE - Pattern file is corrupt.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_patterns_open_pattern(uint tableNumber, uint bsa, uint pattern, PTRN_BIN_BUFFER *pPtrnBuf)
{
    int ret;    

    // Check if its already open
    if (pPtrnBuf->BitBuf.in && (pPtrnBuf->table == tableNumber) && (pPtrnBuf->bsa == bsa) && (pPtrnBuf->pattern == pattern) )
        ret = SXM_E_OK;
    else
    {
        char fname[32] = {0};

        sxm_apogee_patterns_close_pattern(pPtrnBuf);

        sxm_snprintf( fname, sizeof(fname) - 1, "T%03uB%03uP%03u.bin", tableNumber, bsa, pattern );

        pPtrnBuf->state = PTRN_BUFF_STATE_NONE;
        pPtrnBuf->table = tableNumber;
        pPtrnBuf->bsa = bsa;
        pPtrnBuf->pattern = pattern;
        if ( (pPtrnBuf->BitBuf.in = sxm_file_open(APOGEE_PDB_BINFILE_TYPE, service->ds.service, fname, "rb")) == NULL )
            ret = SXM_E_NOENT;
        else
        {
            if ( sxm_fread(&pPtrnBuf->header, sizeof(PTRN_BIN_HEADER), 1, pPtrnBuf->BitBuf.in ) != 1 )
            {
                sxm_fclose(pPtrnBuf->BitBuf.in);
                pPtrnBuf->BitBuf.in = NULL;
                ret = SXM_E_PIPE;
            }
            else 
                ret = SXM_E_OK;
        }
    }

    return ret;
}


/*******************************************************************************
 *
 * Function    :  sxm_apogee_patterns_load_lane
 *
 * Description :  This function initializes the bit buffer to the start of 
 *                the lane data.
 *
 * Parameters  :
 *          1  :  pPtrnBuf - Pointer to a bit buffer structure of pattern data.
 *
 * Returns     :  SXM_E_OK - Bit Buffer is ready.
 *             :  SXM_E_PIPE - Pattern file is corrupt.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_patterns_load_lane(PTRN_BIN_BUFFER *pPtrnBuf)
{
    int ret;    

    ret = sxm_bitfilebuff_setup(&pPtrnBuf->BitBuf, pPtrnBuf->BitBuf.in,
        (uint)sizeof(PTRN_BIN_HEADER), 0);

    if ( ret != SXM_E_OK )
        sxm_apogee_patterns_close_pattern(pPtrnBuf);
    else
        pPtrnBuf->state = PTRN_BUFF_STATE_LANE;
    
    return ret;
}


/*******************************************************************************
 *
 * Function    :  sxm_apogee_patterns_load_ramp
 *
 * Description :  This function initializes the bit buffer to the start of 
 *                the ramp data.
 *
 * Parameters  :
 *          1  :  pPtrnBuf - Pointer to a bit buffer structure of pattern data.
 *
 * Returns     :  SXM_E_OK - Bit Buffer is ready.
 *             :  SXM_E_NOENT - No ramp data exists.
 *             :  SXM_E_PIPE - Pattern file is corrupt.
 *
 * Note        :  
 *
 ********************************************************************************/
int sxm_apogee_patterns_load_ramp(PTRN_BIN_BUFFER *pPtrnBuf)
{
    int ret;

    if (0 == pPtrnBuf->header.ramp_offset)
        ret = SXM_E_NOENT;
    else
        ret = sxm_bitfilebuff_setup(&pPtrnBuf->BitBuf, pPtrnBuf->BitBuf.in,
            (uint)(sizeof(PTRN_BIN_HEADER) + pPtrnBuf->header.ramp_offset), 0);

    if ( ret != SXM_E_OK )
        sxm_apogee_patterns_close_pattern(pPtrnBuf);
    else
        pPtrnBuf->state = PTRN_BUFF_STATE_RAMP;

    return ret;
}


/*******************************************************************************
 *
 * Function    :  sxm_apogee_patterns_close_pattern
 *
 * Description :  This function frees resources used by pattern buffer.
 *
 * Parameters  :
 *          1  :  pPtrnBuf - Pointer to a bit buffer structure of pattern data.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_apogee_patterns_close_pattern(PTRN_BIN_BUFFER *pPtrnBuf)
{
    if ( pPtrnBuf && pPtrnBuf->BitBuf.in )
    {
        sxm_fclose(pPtrnBuf->BitBuf.in);
        pPtrnBuf->BitBuf.in = NULL;
        pPtrnBuf->state = PTRN_BUFF_STATE_NONE;
    }
}

#else

void sxm_apogee_patternsdb_update_inmem(uint dataIndex, ushort newOffset) { UNUSED_VAR(dataIndex); UNUSED_VAR(newOffset); }

int sxm_apogee_patterns_start(ApogeeService *svc) { UNUSED_VAR(svc); return SXM_E_NO_DB; }

void sxm_apogee_patterns_stop( void ) {}

int sxm_apogee_patterns_restart( void ) { return SXM_E_NO_DB; }

int sxm_apogee_patterns_version(uint *pVer) { *pVer = 0; return SXM_E_NOENT; }

int sxm_apogee_patterns_open_hist_pattern(uint tableNumber, uint bsa, uint season_idx, uint day_idx, uint interval_idx, PTRN_BIN_BUFFER *pPtrnBuf)
{
    UNUSED_VAR(tableNumber);
    UNUSED_VAR(bsa);
    UNUSED_VAR(season_idx);
    UNUSED_VAR(day_idx);
    UNUSED_VAR(interval_idx);
    UNUSED_VAR(pPtrnBuf);
    return SXM_E_NOENT;
}

int sxm_apogee_patterns_open_pattern(uint tableNumber, uint bsa, uint pattern, PTRN_BIN_BUFFER *pPtrnBuf)
{
    UNUSED_VAR(tableNumber);
    UNUSED_VAR(bsa);
    UNUSED_VAR(pattern);
    UNUSED_VAR(pPtrnBuf);
    return SXM_E_NOENT;
}

int sxm_apogee_patterns_load_lane(PTRN_BIN_BUFFER *pPtrnBuf) { UNUSED_VAR(pPtrnBuf); return SXM_E_PIPE; }

int sxm_apogee_patterns_load_ramp(PTRN_BIN_BUFFER *pPtrnBuf) { UNUSED_VAR(pPtrnBuf); return SXM_E_PIPE; }

void sxm_apogee_patterns_close_pattern(PTRN_BIN_BUFFER *pPtrnBuf) { UNUSED_VAR(pPtrnBuf); }

#endif
