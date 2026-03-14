/************************************************************************
 *
 *            SXM_APOGEE_UPDATE.C
 *            ===================
 *
 *                                 Copyright 2016 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    Apply the update file to the saved databases / pattern files
 *
 ************************************************************************/

#define DEBUG_TAG "apogee"

#include "sxm_apogee_internal.h"

/* Special debug macros */
#define SXM_APOGEE_LOG_RFD_DATA_COMPLETE(_carId, _fileName, _updateType, _updateVersion) \
    EVENT_UPD("PROCESSED UPDATE (CARID: %u, FILE: %s, TYPE: %u, Version: %u", \
        (_carId), (_fileName), (_updateType), (_updateVersion))

#define APOGEE_UPDATE_PROTOCOL_VER      1

#define APOGEE_UPDATE_PTRN_BLK_START    5U
#define APOGEE_UPDATE_PTRN_BLK_SIZE     6U

#define APOGEE_UPDATE_RAMP_BLK_START    5U
#define APOGEE_UPDATE_RAMP_BLK_SIZE     5U

#define APOGEE_UPDATE_BUFFER_SIZE       (1024U)

typedef struct 
{
    SXMTFile *dbfile;                                  // The Tfile for Apogee
    SXMTFileStream *stream;                            // Update data stream
    SXMTFileChain *pBSAChain;                          // Pointer to the current BSAS table chain
    SXMTFileChain *pLinearChain;                       // Pointer to the current linear chain

    SXMBitBuff *pInput;                                // Input file bit buffer
    uint newVer;                                       // Update version number
    uint ucount;                                       // Number of updates

    // Temp variables for current update block
    uint bsaDataIdx;                                   // BSA data index for BSA_data table in DB
    uint currBsaOffset;                                // Current BSA offset in DB
    uint currIndex;                                    // Current Index
    uint tableNum;                                     // Table Number
    uint bsaIdx;                                       // BSA Index
    uint fileOffset;                                   // File offset to start of update block

    // Used for ramp updates only
    LocationTable *pRampRoot;                          // The root of the ramps TFile
    BSA *pBSA;                                         // Pointer to bsa entries for table
    uint currTableNum;                                 // Current Table number
    uint bsaBlockCount;                                // blocks needed for bsas for working table

#if (SXM_USE_APOGEE_FULL == 1)
    byte fb[APOGEE_UPDATE_BUFFER_SIZE];                // Temporary buffer for pattern data
    PTRN_ROOT_BLOCK *pPtrnRoot;                        // The root of the pattern TFile
    PTRN_DATA_BLOCK *pPtrnData;                        // Pointer to data block for pattern data

    // Temp variables for current update block (needed for patterns only)
    uint nextFileOffset;                               // File offset to start of next update block
    uint ptrnIdx;                                      // Pattern Index
    uint preCount;                                     // Number of pre-moves
    uint postCount;                                    // Number of pre-moves
    uint currBinFileVer;                               // Version number of binary pattern data file (from TFile)
    uint laneStart;                                    // File offset to start of Lane Directory
    uint rampOffset;                                   // Ramp Offset to start of ramp update portion (0: no ramps)
#endif //SXM_USE_APOGEE_FULL
} ApogeeUpdate;

static ApogeeUpdate *upd = NULL; 

// Static Prototypes
#if (SXM_USE_APOGEE_FULL == 1)
    static int isolateStagePatternDB( ApogeeService *service );
    static int updateStagePatternDB( ApogeeService *service );
    static int useStagePatternDB( ApogeeService *service );
    static int processPatternUpdate( ApogeeService *service );
#endif //SXM_USE_APOGEE_FULL
static int saveRampBSA( ApogeeService *service );
static int saveRampLinear( ApogeeService *service );
static int processRampData( ApogeeService *service );
static int processRampUpdate( ApogeeService *service );

#if (SXM_USE_APOGEE_FULL == 1)

/*******************************************************************************
 *
 * Function    :  updateStagePatternDB
 *
 * Description :  Updates the binary pattern data file.
 *
 * Parameters  :  
 *          1  :  service - Pointer to the service structure for Apogee.
 *
 * Returns     :  SXM_E_OK = Parsing completed.
 *             :  SXM_E_ERROR = Error in parsing.
 *
 * Note        :  
 *
 ********************************************************************************/
static int updateStagePatternDB( ApogeeService *service )
{
    int rc = SXM_E_OK;

    // Update if needed
    if (upd->currBinFileVer != upd->newVer)
    {
        // Use the SXMBitBuff resource, it will be restored on the next item.
        if (0 != sxm_bitbuff_seek(upd->pInput, upd->laneStart))
        {
            ERROR_UPD_EXT("SXM-1356631",
                "Failed to seek to data in update buffer.");
            rc = SXM_E_ERROR;
        }            
        else
        {
            char fname[32] = {0};
            SXM_FILE *pDstFile;
            uint dataLength = upd->nextFileOffset - upd->laneStart;
            PTRN_BIN_HEADER header;
            size_t bytesRead = 0;

            // Construct output filename
            sxm_snprintf( fname, sizeof(fname) - 1, "T%03uB%03uP%03u.bin", upd->tableNum, upd->bsaIdx, upd->ptrnIdx );
            fname[sizeof(fname) - 1] = '\0';

            pDstFile = sxm_file_open(APOGEE_PDB_BINFILE_TYPE, APOGEE_SERVICE_NAME, fname, "wb");
            if (NULL == pDstFile)
            {
                ERROR_UPD("Failed to open to pattern file for writing.");
                rc = SXM_E_ERROR;
            }
            else
            {
                // Fill in header
                memset(&header, 0, sizeof(header));
                header.version = (ushort)upd->newVer;
                header.ramp_offset = upd->rampOffset;

                if (1 != sxm_fwrite(&header, sizeof(header), 1, pDstFile))
                {
                    ERROR_UPD("Failed to write data to pattern file.");
                    rc = SXM_E_ERROR;
                }
                else
                {
                    // Copy the input file data to the output file
                    while (dataLength > 0)
                    {
                        bytesRead = sxm_bitbuff_read_bytes(upd->pInput, (dataLength > 
                            sizeof(upd->fb))?sizeof(upd->fb):dataLength, upd->fb);
                        if (bytesRead > 0)
                        {
                            if (1 != sxm_fwrite(upd->fb, bytesRead, 1, pDstFile))
                            {
                                ERROR_UPD("Failed to write data to pattern file.");
                                rc = SXM_E_ERROR;
                                break;
                            }
                            dataLength -= (uint)bytesRead;
                        }
                        else
                        {
                            // end of file/buffer
                            break;
                        }
                    }
                }
                sxm_file_close(pDstFile);
            }
        }
    } 

    return rc;
}


/*******************************************************************************
 *
 * Function    :  isolateStagePatternDB
 *
 * Description :  Performs the pre-moves involved in the History and 
 *                Patterns update.
 *
 * Parameters  :  
 *          1  :  service - Pointer to the service structure for Apogee.
 *
 * Returns     :  SXM_E_OK = Parsing completed.
 *             :  SXM_E_ERROR = Error in parsing.
 *
 * Note        :  
 *
 ********************************************************************************/
static int isolateStagePatternDB( ApogeeService *service )
{
    int rc = SXM_E_OK;
    SXMBitBuff *pkt = upd->pInput;
    int result;
    uint ix, tIndex, pIndexNew;
    SXMTFileChain *pChain;

    // Setup bit buffer by appropriate offset
    rc = sxm_bitbuff_seek(upd->pInput, upd->fileOffset);
    if (SXM_E_OK != rc)
    {
        ERROR_UPD_EXT("SXM-1356631",
            "Failed to setup bit-buffer to offset %u.", upd->fileOffset);
        rc = SXM_E_ERROR;
    }
    else
    {
        // Pre and Post Moves counts
        NEXT(upd->preCount, 10);
        NEXT(upd->postCount, 10);

        // Lane data starts after rampoffset field
        upd->laneStart = upd->fileOffset + ((20 + (upd->preCount*19) + (upd->postCount*19) + 7) / 8) + 2;

        // Apply the moves
        for (ix = 0; ix < upd->preCount; ix++)
        {
            NEXT(tIndex, 11);
            NEXT(pIndexNew, 8);

            if (tIndex < APOGEE_PDB_TFILE_NUM_HISTORY_IDX)
                upd->pPtrnData->history_index[tIndex] = (byte)pIndexNew;
        }        

        // Skip over Post-moves
        for (ix = 0; ix < upd->postCount; ix++)
            SKIP(19);

        // Read Pad Bits and Ramp offset
        ALIGN();
        NEXT(upd->rampOffset, 16);           

        // Check for bit buffer errors
        if (pkt->err)
        {
            ERROR_UPD_EXT("SXM-1356633",
                "Apogee Service parsing error in data file.  Aborting");
            rc = SXM_E_ERROR;
        }
        else
        {
            // Update if needed
            if (upd->preCount && (upd->currBinFileVer != upd->newVer))
            {
                sxm_tfile_start(upd->dbfile);
    
                rc = sxm_tfile_alloc(upd->dbfile, 1, &pChain);
                if (SXM_E_OK != rc)
                {
                    ERROR_UPD("TFile block allocation error.");
                    rc = SXM_E_ERROR;
                }
                else
                {
                    result = sxm_tfile_write(upd->dbfile, pChain, 1, upd->pPtrnData);
                    if (result != 1)
                    {
                        ERROR_UPD("TFile block write error.");
                        rc = SXM_E_ERROR;
                    }
                    else
                    {
                        upd->pPtrnRoot->BSA_data[upd->bsaDataIdx] = (ushort)sxm_tfile_chain_start(pChain);
                        if (upd->currBsaOffset)
                        {
                            sxm_tfile_free(upd->dbfile, upd->pBSAChain);
                            sxm_tfile_chain_free(upd->pBSAChain);
                            upd->pBSAChain = pChain;
                            pChain = NULL;
                        }

                        sxm_apogee_patternsdb_update_inmem(upd->bsaDataIdx, upd->pPtrnRoot->BSA_data[upd->bsaDataIdx]);

                        sxm_tfile_commit(upd->dbfile);
                    
                        upd->currBsaOffset = upd->pPtrnRoot->BSA_data[upd->bsaDataIdx];
                    }
                }
                sxm_tfile_chain_free(pChain);
            }
        }
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  useStagePatternDB
 *
 * Description :  Performs the post-moves involved in the History and 
 *                Patterns update.
 *
 * Parameters  :  
 *          1  :  service - Pointer to the service structure for Apogee.
 *
 * Returns     :  SXM_E_OK = Parsing completed.
 *             :  SXM_E_ERROR = Error in parsing.
 *
 * Note        :  
 *
 ********************************************************************************/
static int useStagePatternDB( ApogeeService *service )
{
    int rc = SXM_E_OK;
    SXMBitBuff *pkt = upd->pInput;
    int result;
    uint ix, tIndex, pIndexNew;
    SXMTFileChain *pChain;

    // Setup bit buffer by appropriate offset
    rc = sxm_bitbuff_seek(upd->pInput, upd->fileOffset);
    if (SXM_E_OK != rc)
    {
        ERROR_UPD_EXT("SXM-1356631",
            "Failed to seek bit-buffer to offset %u.", upd->fileOffset);
        rc = SXM_E_ERROR;
    }
    else
    {
        // Pre and Post Moves counts
        SKIP(20);

        // Skip over Pre-moves
        for (ix = 0; ix < upd->preCount; ix++)
            SKIP(19);

        // Apply the moves
        for (ix = 0; ix < upd->postCount; ix++)
        {
            NEXT(tIndex, 11);
            NEXT(pIndexNew, 8);

            if (tIndex < APOGEE_PDB_TFILE_NUM_HISTORY_IDX)
                upd->pPtrnData->history_index[tIndex] = (byte)pIndexNew;
        }        

        // Check for bit buffer errors
        if (pkt->err)
        {
            ERROR_UPD_EXT("SXM-1356633",
                "Apogee Service parsing error in data file.  Aborting");
            rc = SXM_E_ERROR;
        }
        else
        {
            // Update if needed
            if (upd->postCount && (upd->currBinFileVer != upd->newVer))
            {
                sxm_tfile_start(upd->dbfile);
    
                rc = sxm_tfile_alloc(upd->dbfile, 1, &pChain);
                if (SXM_E_OK != rc)
                {
                    ERROR_UPD("TFile block allocation error.");
                    rc = SXM_E_ERROR;
                }
                else
                {
                    // Update file version in db record.
                    upd->pPtrnData->ptrn_ver[upd->ptrnIdx] = (ushort)upd->newVer;

                    // Update patterns field if needed.
                    if (upd->pPtrnData->patterns < upd->ptrnIdx)
                        upd->pPtrnData->patterns = upd->ptrnIdx;

                    result = sxm_tfile_write(upd->dbfile, pChain, 1, upd->pPtrnData);
                    if (result != 1)
                    {
                        ERROR_UPD("TFile block write error.");
                        rc = SXM_E_ERROR;
                    }
                    else
                    {
                        upd->pPtrnRoot->BSA_data[upd->bsaDataIdx] = (ushort)sxm_tfile_chain_start(pChain);
                        if (upd->currBsaOffset)
                        {
                            sxm_tfile_free(upd->dbfile, upd->pBSAChain);
                            sxm_tfile_chain_free(upd->pBSAChain);
                            upd->pBSAChain = pChain;
                            pChain = NULL;
                        }
                        sxm_apogee_patternsdb_update_inmem(upd->bsaDataIdx, upd->pPtrnRoot->BSA_data[upd->bsaDataIdx]);

                        // Update the db version on last update.
                        if (upd->currIndex == upd->ucount) 
                        {
                                DEBUG_UPD("Updating Patterns DB to version %u", upd->newVer);
                                sxm_tfile_update_version(upd->dbfile, upd->newVer);
                        }
                        sxm_tfile_commit(upd->dbfile);
                    }
                }
                sxm_tfile_chain_free(pChain);
            }
        }
    }

    return rc;
}


/*******************************************************************************
 *
 * Function    :  processPatternUpdate
 *
 * Description :  Processes a CARDID 7, Type 0 update file acording to the 
 *                update protocol.
 *
 * Parameters  : 
 *          1  :  service - Pointer to the service structure for Apogee.
 *
 * Returns     :  SXM_E_OK = Parsing completed.
 *             :  SXM_E_INVAL = Update not needed or supported.
 *             :  SXM_E_ERROR = Error in parsing.
 *
 * Note        :  
 *
 ********************************************************************************/
static int processPatternUpdate( ApogeeService *service )
{
    int rc = SXM_E_OK;
    SXMBitBuff *pkt = upd->pInput;
    uint pvn, utype, ver;
    uint bsaDataTableStart;
    int result;

    ENTER_UPD("");

    // Set pointer to root block
    upd->pPtrnRoot = (PTRN_ROOT_BLOCK *)sxm_tfile_root(upd->dbfile);

    NEXT(pvn, 4);
    NEXT(utype, 4);
    NEXT(ver, 16);

    // Check update validity
    if (pvn != APOGEE_UPDATE_PROTOCOL_VER)
    {
        ERROR_UPD_EXT("SXM-1335141",
            "Apogee update protocol version %u not supported.", pvn);
        rc = SXM_E_INVAL;
    }
    else if ((utype != APOGEE_UPDATETYPE_PATTERN) || (ver != upd->newVer))
    {
        DEBUG_UPD("Apogee update type %u, version %u is is not needed at this time.", utype, ver);
        rc = SXM_E_INVAL;
    }
    else if (NULL == upd->pPtrnRoot)
    {
        ERROR_UPD("Failed to open Patterns database.");
        rc = SXM_E_ERROR;
    }
    else 
    {
        // Allocate a single block of memory
        if ((upd->pPtrnData = (PTRN_DATA_BLOCK*)sxe_malloc(APOGEE_PDB_TFILE_BLOCK_SIZE)) == NULL)
        {
            ERROR_UPD("Failed to allocate memory for update.");
            rc = SXM_E_ERROR;
        }
        else
        {
            // Number of update blocks
            NEXT(upd->ucount, 16);
    
            for (upd->currIndex = 0; (upd->currIndex <= upd->ucount) && (rc == SXM_E_OK); upd->currIndex++)
            {
                // Seek bit buffer by appropriate offset for ISOLATE stage
                rc = sxm_bitbuff_seek(upd->pInput, APOGEE_UPDATE_PTRN_BLK_START + (upd->currIndex * APOGEE_UPDATE_PTRN_BLK_SIZE));
                if (SXM_E_OK != rc)
                {
                    ERROR_UPD_EXT("SXM-1356631",
                        "Failed to setup bit-buffer for update %u.", upd->currIndex);
                    rc = SXM_E_ERROR;
                    break;
                } 

                NEXT(upd->tableNum, 8);
                NEXT(upd->bsaIdx, 8);
                NEXT(upd->ptrnIdx, 8);
                NEXT(upd->fileOffset, 24);

                // Get the next offset
                if (upd->currIndex == upd->ucount)
                {
                    // read till the end
                    upd->nextFileOffset = (uint)(-1);
                }
                else
                {
                    SKIP(24);
                    NEXT(upd->nextFileOffset, 24);
                }

                // Check for bit buffer errors
                if (pkt->err)
                {
                    ERROR_UPD_EXT("SXM-1356631",
                        "Apogee Service parsing error in data file.  Aborting");
                    rc = SXM_E_ERROR;
                    break;
                }

                // Check if database supports table number
                if (upd->tableNum == 0 || upd->tableNum > SXM_APOGEE_MAX_TABLE_COUNT)
                {
                    WARN_UPD_EXT("SXM-1335146",
                        "Skipping table %u for update %u. Adding tables is not supported.",
                        upd->tableNum, upd->currIndex);
                    continue;
                }

                // Check if database supports bsa index
                bsaDataTableStart = upd->pPtrnRoot->offset[upd->tableNum] - (uint)sizeof(upd->pPtrnRoot->offset);
                if (bsaDataTableStart >= APOGEE_PDB_TFILE_BSA_DATA_SIZE)
                {
                    // This is bad...
                    ERROR_UPD("Apogee database corruption detected for table %u (Invalid offset = %u).", upd->tableNum, upd->pPtrnRoot->offset[upd->tableNum]);
                    rc = SXM_E_ERROR;
                    break;
                }
                else if (upd->bsaIdx >= upd->pPtrnRoot->BSA_data[bsaDataTableStart])
                {
                    // We can't add bsa past end without re-creating entire root block.
                    WARN_UPD("Skipping bsa %u, table %u for update %u. Adding bsas past %u is not supported.", 
                              upd->bsaIdx, upd->tableNum, upd->currIndex, upd->pPtrnRoot->BSA_data[bsaDataTableStart]);
                    continue;
                }

                // Read the existing database record.
                upd->bsaDataIdx = bsaDataTableStart + 1 + upd->bsaIdx;
                upd->currBsaOffset = upd->pPtrnRoot->BSA_data[upd->bsaDataIdx];
                result = sxm_tfile_read(upd->dbfile,  upd->currBsaOffset, 1, &upd->pBSAChain, upd->pPtrnData);
                if (result != 1)
                {
                    // Initialize empty record
                    upd->currBsaOffset = 0;
                    memset(upd->pPtrnData, 0, APOGEE_PDB_TFILE_BLOCK_SIZE);
                    sxm_tfile_chain_free(upd->pBSAChain);
                    upd->pBSAChain = NULL;
                }

                // Store current pattern file version
                upd->currBinFileVer = upd->pPtrnData->ptrn_ver[upd->ptrnIdx];

                // Isolation Stage: Setup the pre-moves
                rc = isolateStagePatternDB(service);
                if (SXM_E_OK == rc) 
                {
                    // Update Stage: store pattern file
                    rc = updateStagePatternDB(service);
                    if (SXM_E_OK == rc)
                    {
                        // Use Stage: Setup the post-moves
                        rc = useStagePatternDB(service);
                    }
                }

                sxm_tfile_chain_free(upd->pBSAChain);
                upd->pBSAChain = NULL;
            }

            // In case there are no post moves, update the version number here.
            if (SXM_E_OK == rc)
            {
                uint *user = sxm_tfile_other_user(upd->dbfile);
                if (user && (user[0] != upd->newVer)) 
                {
                    DEBUG_UPD("Updating Patterns DB to version %u", upd->newVer);
                    sxm_tfile_start(upd->dbfile);
                    sxm_tfile_update_version(upd->dbfile, upd->newVer);
                    sxm_tfile_commit(upd->dbfile);
                }
            }

            if (upd->pPtrnData)
            {
                sxe_free(upd->pPtrnData);
                upd->pPtrnData = NULL;
            }
        }
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}
#endif //SXM_USE_APOGEE_FULL

/*******************************************************************************
 *
 * Function    :  saveRampBSA
 *
* Description :  Stores the BSA blocks to the database.
  *
 * Parameters  :  
 *          1  :  service - Pointer to the service structure for Apogee.
 *
 * Returns     :  SXM_E_OK = Linear saved to DB.
 *             :  SXM_E_NOMEM = Unable to allocate new blocks.
 *             :  SXM_E_ERROR = Error writing to DB.
 *
 * Note        :  
 *
 ********************************************************************************/
static int saveRampBSA( ApogeeService *service )
{
    int rc = SXM_E_OK;
    int ret;
    SXMTFileChain *pChain;

    rc = sxm_tfile_alloc(upd->dbfile, upd->bsaBlockCount, &pChain);
    if (rc == SXM_E_OK) 
    {
        ret = sxm_tfile_write(upd->dbfile, pChain, sxm_tfile_chain_count(pChain), upd->pBSA);
        if (sxm_tfile_chain_count(pChain) != ret)
        {
           ERROR_UPD("TFile block write error.");
           rc = SXM_E_ERROR;
        }
        else
        {
            sxm_tfile_free(upd->dbfile, upd->pBSAChain);
            upd->pRampRoot[upd->currTableNum].offset = sxm_tfile_chain_start(pChain);
        }
    }

    sxm_tfile_chain_free(pChain);
    sxm_tfile_chain_free(upd->pBSAChain);
    upd->pBSAChain = NULL;

    return rc;
}

/*******************************************************************************
 *
 * Function    :  saveRampLinear
 *
 * Description :  Stores the Linear blocks to the database.
 *
 * Parameters  :  
 *          1  :  service - Pointer to the service structure for Apogee.
 *
 * Returns     :  SXM_E_OK = Linear saved to DB.
 *             :  SXM_E_NOMEM = Unable to allocate new blocks.
 *             :  SXM_E_ERROR = Error writing to DB.
 *
 * Note        :  
 *
 ********************************************************************************/
static int saveRampLinear( ApogeeService *service )
{
    int rc = SXM_E_OK;
    uint start, blockc;

    // Commit the stream data
    rc = sxm_tstream_commit(upd->stream, &start, &blockc);
    if (rc == SXM_E_OK) 
    {
        //  release old blocks
        if (upd->pLinearChain) 
        {
            sxm_tfile_free(upd->dbfile, upd->pLinearChain);
            DEBUG_UPD("Updating linear blocks for table %u, bsaidx %u from %d,%d to %u,%u",
                      upd->tableNum, upd->bsaIdx, sxm_tfile_chain_start(upd->pLinearChain),
                      sxm_tfile_chain_count(upd->pLinearChain), start, blockc);
        }
        else
        {
            DEBUG_UPD("Adding linear blocks for table %u, bsaidx %u to %u,%u",
                upd->tableNum, upd->bsaIdx, start, blockc);
        }

        upd->pBSA[upd->bsaIdx].ramp = (ushort)start;

        rc = sxm_tstream_clean(upd->stream);
        if (rc != SXM_E_OK) 
        {
            PLOG_UPD("Failed to clean stream (%s)", sxm_sdk_format_result(rc));
        }
    }
    else
    {
        PLOG_UPD("Failed to commit stream (%s, stream state=%d)",
                 sxm_sdk_format_result(rc), sxm_tstream_state(upd->stream));
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  processRampData
 *
 * Description :  Processes the ramp data for a Table:BSA.
 *
 * Parameters  :  
 *          1  :  service - Pointer to the service structure for Apogee.
 *
 * Returns     :  SXM_E_OK = Parsing completed.
 *             :  SXM_E_ERROR = Error in parsing.
 *
 * Note        :  
 *
 ********************************************************************************/
static int processRampData( ApogeeService *service )
{
    int rc = SXM_E_OK;
    SXMBitBuff *pkt = upd->pInput;

    // Setup bit buffer by appropriate offset
    rc = sxm_bitbuff_seek(upd->pInput, upd->fileOffset);
    if (SXM_E_OK != rc)
    {
        ERROR_UPD_EXT("SXM-1356631",
            "Failed to setup bit-buffer to offset %d.", upd->fileOffset);
        rc = SXM_E_ERROR;
    }
    else
    {
        Linear newLinear;
        ushort rampCount, startIndex, ix;
        Linear *pCurrentLinearData = NULL;

        NEXT_TO(ushort, rampCount, 16);
        NEXT_TO(ushort, startIndex, 16);
        upd->pBSA[upd->bsaIdx].rcount = (ushort)(startIndex + rampCount + (ushort)1);

        upd->pLinearChain = NULL;

        // Read existing data
        if (startIndex)
        {
            uint bc = (uint)NUM_ALIGNED_BLOCKS(startIndex * sizeof(Linear), sxm_tfile_bsize(upd->dbfile));
            pCurrentLinearData = (Linear *)sxm_tfile_alloc_and_read(upd->dbfile,  upd->pBSA[upd->bsaIdx].ramp, bc, &upd->pLinearChain, &rc);
            if (NULL == pCurrentLinearData)
            {
                ERROR_UPD("Failed to read linear data from database (TABLE: %u, BSA: %u) (%s)",
                          upd->tableNum, upd->bsaIdx, sxm_sdk_format_result(rc));
                rc = SXM_E_ERROR;
            }
            else
            {
                // Copy old data into stream
                sxm_tstream_putb(upd->stream, pCurrentLinearData, startIndex * sizeof(Linear));
                sxe_free(pCurrentLinearData);
                pCurrentLinearData = NULL;
            }
        }

        if (SXM_E_OK == rc)
        {
            // Read new data
            for (ix = startIndex; ix < upd->pBSA[upd->bsaIdx].rcount; ix++)
            {
                memset(&newLinear, 0 , sizeof(Linear));

                NEXT_TO(ushort, newLinear.tmc1, 16);
                NEXT_TO(ushort, newLinear.type, 4);
                NEXT_TO(fix, newLinear.ll_lon, 25);
                NEXT_TO(fix, newLinear.ll_lat, 24);
                NEXT_TO(fix, newLinear.ur_lon, 25);
                NEXT_TO(fix, newLinear.ur_lat, 24);

                // Convert to x.15 format
                newLinear.ll_lon = -1*(newLinear.ll_lon >> 2);
                newLinear.ll_lat = newLinear.ll_lat >> 2;
                newLinear.ur_lon = -1*(newLinear.ur_lon >> 2);
                newLinear.ur_lat = newLinear.ur_lat >> 2;

                // Extra fields
                newLinear.count = 1;
                newLinear.tmc2 = newLinear.tmc1;

                sxm_tstream_put(upd->stream, newLinear);

                // Check for bit buffer errors
                if (pkt->err)
                {
                    ERROR_UPD_EXT("SXM-1356632",
                        "Apogee Service parsing error in data file. Aborting");
                    rc = SXM_E_ERROR;
                    break;
                }
            }

            if (SXM_E_OK == rc)
                rc = saveRampLinear(service);
        }

        sxm_tfile_chain_free(upd->pLinearChain);
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  processRampUpdate
 *
 * Description :  Processes a CARDID 7, Type 1 update file acording to the 
 *                update protocol.
 *
 * Parameters  :  
 *          1  :  service - Pointer to the service structure for Apogee.
 *
 * Returns     :  SXM_E_OK = Parsing completed.
 *             :  SXM_E_INVAL = Update not needed or supported.
 *             :  SXM_E_ERROR = Error in parsing.
 *
 * Note        :  
 *
 ********************************************************************************/
static int processRampUpdate( ApogeeService *service )
{
    int rc = SXM_E_OK;
    SXMBitBuff *pkt = upd->pInput;
    uint pvn, utype, ver;

    ENTER_UPD("");

    // Set pointer to root block
    upd->pRampRoot = (LocationTable *)sxm_tfile_root(upd->dbfile);

    sxm_tfile_start(upd->dbfile);

    NEXT(pvn, 4);
    NEXT(utype, 4);
    NEXT(ver, 16);

    // Check update validity
    if (pvn != APOGEE_UPDATE_PROTOCOL_VER)
    {
        ERROR_UPD_EXT("SXM-1335141",
            "Apogee update protocol version %u not supported.", pvn);
        rc = SXM_E_INVAL;
    }
    else if ((utype != APOGEE_UPDATETYPE_RAMP) || (ver != upd->newVer))
    {
        DEBUG_UPD("Apogee update type %u, version %u is is not needed at this time.", utype, ver);
        rc = SXM_E_INVAL;
    }
    else if (NULL == upd->pRampRoot)
    {
        ERROR_UPD("Failed to open SXM Ramps database.");
        rc = SXM_E_ERROR;
    }
    else
    {
        // Number of update blocks
        NEXT(upd->ucount, 16);

        for (upd->currIndex = 0; (upd->currIndex <= upd->ucount) && (rc == SXM_E_OK); upd->currIndex++)
        {
            // Setup bit buffer by appropriate offset
            rc = sxm_bitbuff_seek(upd->pInput, APOGEE_UPDATE_RAMP_BLK_START + (upd->currIndex * APOGEE_UPDATE_RAMP_BLK_SIZE));
            if (SXM_E_OK != rc)
            {
                ERROR_UPD_EXT("SXM-1356631",
                    "Failed to setup bit-buffer for update %u.", upd->currIndex);
                rc = SXM_E_ERROR;
                break;
            }

            NEXT(upd->tableNum, 8);
            NEXT(upd->bsaIdx, 8);
            NEXT(upd->fileOffset, 24);

            // Check for bit buffer errors
            if (0 != pkt->err)
            {
                ERROR_UPD_EXT("SXM-1356631",
                    "Apogee Service parsing error in data file. Aborting");
                rc = SXM_E_ERROR;
                break;
            }

            // Check if database supports table number
            if (upd->tableNum == 0 || upd->tableNum > SXM_APOGEE_MAX_TABLE_COUNT)
            {
                WARN_UPD_EXT("SXM-1335146",
                    "Skipping table %u for update %u. Adding tables is not supported.",
                    upd->tableNum, upd->currIndex);
                continue;
            }

            // Check if bsa index is inrange
            if (!upd->pRampRoot[upd->tableNum].count || (upd->bsaIdx >= upd->pRampRoot[upd->tableNum].count))
            {
                WARN_UPD("Skipping table %u, bsa %u for update %u. Adding BSA entries is not supported.", upd->tableNum, upd->bsaIdx, upd->currIndex);
                continue;
            }

            // Check for the start of a new table
            if (upd->currTableNum != upd->tableNum)
            {
                // Free previous BSA Data
                if (upd->pBSA)
                {
                    // Store previous BSA updates
                    rc = saveRampBSA(service);

                    sxe_free(upd->pBSA);
                    upd->pBSA = NULL;
                }

                if (SXM_E_OK == rc)
                {
                    // Load the bsa entries for table
                    upd->bsaBlockCount =  (uint)NUM_ALIGNED_BLOCKS(upd->pRampRoot[upd->tableNum].count * sizeof(BSA), sxm_tfile_bsize(upd->dbfile));
                    upd->pBSA = (BSA*)sxm_tfile_alloc_and_read(upd->dbfile, upd->pRampRoot[upd->tableNum].offset, upd->bsaBlockCount, &upd->pBSAChain, &rc);
                    if (NULL == upd->pBSA)
                    {
                        ERROR_UPD("Failed to read bsa data from database. (table:%u)", upd->tableNum);
                        rc = SXM_E_ERROR;
                        break;
                    }

                    upd->currTableNum = upd->tableNum;
                }
            }

            // Process the update data portion
            rc = processRampData(service);
        }

        // Store last table
        if ((upd->currTableNum) && (SXM_E_OK == rc))
        {
            rc = saveRampBSA(service);
        }

        // Free resources
        sxm_tfile_chain_free(upd->pBSAChain);
        upd->pBSAChain = NULL;
        if (upd->pBSA)
        {
            sxe_free(upd->pBSA);
            upd->pBSA = NULL;
        }

        if (SXM_E_OK == rc)
        {
            DEBUG_UPD("Updating SXM Ramps DB to version %u", upd->newVer);
            sxm_tfile_update_version(upd->dbfile, upd->newVer);
            sxm_tfile_commit(upd->dbfile);
        }
    }

    LEAVE_UPD("%s", sxm_sdk_format_result(rc));
    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_update_start
 *
 * Description :  Processes an update file delivered thru RFD.
 *                (RFD Callback)
 *
 * Parameters  : 
 *          1  :  rfd - Pointer to RFD file meta data.
 *          2  :  pArg - User data pointer
 *
 * Returns     :  SXM_E_OK = Update file processing completed.
 *             :  SXM_E_NOMEM = No memory is available for the update.
 *             :  SXM_E_ERROR = Error in copy/unzip of RFD file 
 *             |                or update service uninitilaized.
 *             :  SXM_E_PIPE = Unable to update movies database file.
 *             :  SXM_E_BAD_DB = Unsupported movies database schema version.
 *
 * Note        :  Non zero return deletes the RFD file and clears RFD slot.
 *
 ********************************************************************************/
int sxm_apogee_update_start( SXMRfdMetadata *rfd, ptr pArg)
{
    int rc =  SXM_E_ERROR;
    int isUpdated = SXM_E_ERROR;
    ApogeeService *service = (ApogeeService *)pArg;

    UNUSED_VAR(pArg);

    if (NULL != service)
    {
        ENTER_UPD("rfd->name: %s", rfd->name);

        // Allocate update memory
        if ((upd = (ApogeeUpdate*)sxe_calloc(1, sizeof(ApogeeUpdate))) == NULL)
        {
            ERROR_UPD("Failed to allocate memory for update.");
            rc = SXM_E_NOMEM;
        }
        else
        {
            LOCK(service->colMutex);
            service->rfd.bIsProcessing = TRUE;
            UNLOCK(service->colMutex);
            upd->newVer = (uint)atoi(rfd->name + 1);
            DEBUG_UPD("File %s: size %u, Compression mode: %d",
                      rfd->name, rfd->size, rfd->comp);

            // Get RFD file buffer
            rc = sxm_rfd_file_buffer(service->lliHandle, rfd, &upd->pInput);
            if (SXM_E_OK != rc)
            {
                ERROR_UPD_EXT("SXM-1357152",
                          "Unable to copy/unzip RFD File (%s)",
                          sxm_sdk_format_result(rc));
                rc = SXM_E_ERROR;
            }
            else
            {
                // Determine update type from filename
                switch (rfd->name[0])
                {
                    case 'R': {
                        rc = sxm_apogee_sxmramps_open(&upd->dbfile, "r+b");
                        if (rc != SXM_E_OK)
                        {
                            ERROR_UPD("Unable to update apogee database file (%s)",
                                      sxm_sdk_format_result(rc));
                            rc = SXM_E_PIPE;
                        }
                        else
                        {
                            rc = sxm_tstream_create(upd->dbfile, &upd->stream);
                            if (rc != SXM_E_OK)
                            {
                                PLOG_UPD("Failed to init tfile stream (%s)",
                                         sxm_sdk_format_result(rc));
                            }
                            else
                            {
                                // Process the file
                                isUpdated = processRampUpdate(service);

                                // Free update db resource
                                if (upd->dbfile != NULL) {
                                    sxm_tfile_close(upd->dbfile);
                                }

                                // If update was valid, notify change
                                if (SXM_E_INVAL != isUpdated)
                                {
                                    // Restart database
                                    sxm_apogee_sxmramps_restart();

                                    // Post DB update notification event
                                    sxm_lli_rfd_set_db_updated(service->lliHandle);

                                    SXM_APOGEE_LOG_RFD_DATA_COMPLETE(rfd->carid, &rfd->name[0],
                                                            APOGEE_UPDATETYPE_RAMP, upd->newVer);
                                }
                                else
                                {
                                    ERROR_UPD("Update '%s' processing failed (%s)",
                                        &rfd->name[0], sxm_sdk_format_result(isUpdated));
                                }
                            }
                        }
                    }
                    break;

#if (SXM_USE_APOGEE_FULL == 1)
                    case 'P': {
                        rc = sxm_apogee_patternsdb_open(&upd->dbfile, "r+b");
                        if (rc != SXM_E_OK)
                        {
                            ERROR_UPD("Unable to update apogee database file (%s)",
                                      sxm_sdk_format_result(rc));
                            rc = SXM_E_PIPE;
                        }
                        else
                        {
                            // Process the file
                            isUpdated = processPatternUpdate(service);

                            // Free update db resource
                            if (upd->dbfile != NULL) 
                                sxm_tfile_close(upd->dbfile);

                            // If update was valid, notify change
                            if (SXM_E_INVAL != isUpdated)
                            {
                                // Restart database
                                sxm_apogee_patterns_restart();

                                // Post DB update notification event
                                sxm_lli_rfd_set_db_updated(service->lliHandle);

                                SXM_APOGEE_LOG_RFD_DATA_COMPLETE(rfd->carid, &rfd->name[0],
                                                    APOGEE_UPDATETYPE_PATTERN, upd->newVer);
                            }
                            else
                            {
                                ERROR_UPD("Update '%s' processing failed (%s)",
                                    &rfd->name[0], sxm_sdk_format_result(isUpdated));
                            }
                        }
                    }
                    break;
#endif //SXM_USE_APOGEE_FULL

                    default: {
                        WARN_UPD("Unsupported RFD File Type. Filename: %s", rfd->name[0]);
                    }
                    break;
                }
            }

            // Free resources
            if (upd->stream)
                sxm_tstream_destroy(upd->stream);

            if (upd->pInput)
            {
                sxm_bitbuff_close(upd->pInput);
                sxe_free(upd->pInput);
            }

            sxe_free(upd);
            upd = NULL;
        }

        // set RFD available to process
        LOCK(service->colMutex);
        service->rfd.bIsProcessing = FALSE;
        UNLOCK(service->colMutex);
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_update_completed
 *
 * Description :  This function is called to complete update after
 *                RFD resources been released
 *
 * Parameters  :
 *          1  :  rfd - Pointer to RFD file meta data.
 *          2  :  pArg - User data pointer
 *
 * Returns     :  None
 *
 ********************************************************************************/
void sxm_apogee_rfd_done(const SXMRfdMetadata *rfd, ptr pArg)
{
    ApogeeService *service = (ApogeeService *)pArg;

    /* make sure the LLI is ready to accept the messages */
    if ((service != NULL))
    {
        int rc;
        rc = sxm_lli_send_event(service->lliHandle, &rfd->name[0], APOGEE_RFD_DONE, sizeof(char));
        if (rc != SXM_E_OK)
        {
            ERROR_LLI("Failed to send APOGEE_RFD_DONE message, rc=%d", rc);
        }
    }
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_update_init
 *
 * Description :  Initializes the RFD update service.
 *
 * Parameters  : 
 *          1  :  service - Pointer to the service structure for Apogee.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_apogee_update_init( ApogeeService *service ) 
{
    int ix;

    service->rfd.bIsProcessing = FALSE;
    for (ix = 0; ix < NUM_APOGEE_UPDATETYPES; ix++)
        service->rfd.bIsCollecting[ix] = FALSE;

    CALLR_UPD("");

    return;
}

/*******************************************************************************
 *
 * Function    :  sxm_apogee_update_uninit
 *
 * Description :  Cleanup for the update service.
 *
 * Parameters  : 
 *          1  :  service - Pointer to the service structure for Apogee.
 *
 * Returns     :  Nothing
 *
 * Note        :  
 *
 ********************************************************************************/
void sxm_apogee_update_uninit( ApogeeService *service )
{
    CALLR_UPD("");

    if (upd)
    {
        // Free up allocated data buffers
        if (upd->pInput)
        {
            sxm_bitbuff_close(upd->pInput);
            sxe_free(upd->pInput);
        }

#if (SXM_USE_APOGEE_FULL == 1)
        if (upd->pPtrnData) sxe_free(upd->pPtrnData);
#endif //SXM_USE_APOGEE_FULL

        sxe_free(upd);
        upd = NULL;
    }
}
