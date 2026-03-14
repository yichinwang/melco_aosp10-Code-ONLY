/************************************************************************
 *                                                                      *
 *            Build and Analyse the apogee databases                    *
 *            ======================================                    *
 *                                                                      *
 *                                 Copyright 2015 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Create and dump Historical TFile and Pattern binary files.        *
 *                                                                      *
 *    The TFile includes all the indexing data for the historical data. *
 *                                                                      *
 *    The root block contains 2048 bytes and has array of 2 byte        *
 *    offsets for each defined Table. The first entry contains the      *
 *    number of valid entries. The offsets reference the area that      *
 *    follows the table.                                                *
 *                                                                      *
 *    At that offset, the structure is:                                 *
 *        ushort count;           // of entries following               *
 *        ushort blockno[count];  // block number for data for BSA[X]   *
 *                                                                      *
 *    Valid blockno values are references to single TFile blocks for    *
 *    each bsa, containing the following structure:                     *
 *        uint patterns;                // Number of distinct patterns  *
 *        ushort ptrn_ver[256];         // used for OTA updates         *
 *        byte history_index[1344];     // 1344 entries                 *
 *                                      // Summer:Sun:Intervals 0-95    *
 *                                      // Summer:Mon:Intervals 0-95    *
 *                                      // ...                          *
 *                                      // Winter:Sat:Intervals 0-95    *
 *                                                                      *
 *    The binary files follow the format defined in the Apogee protocol *
 *    specification for LAne and Ramp flow. Each file has a header      *
 *    section:                                                          *
 *        ushort version;        // Version number of file              *
 *        int lane_datalen;      // length of the lane data             *
 *        int ramp_datalen;      // length of the ramp data             *
 *        ushort num_tmc_ramps;  // Number of TMC ramps                 *
 *        ushort num_sxm_ramps;  // Number of SXM ramps                 *
 *                                                                      *
 *    The lane data starts at an offset directly following the header,  *
 *    the ramp data starts directly following the lane data.            *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "apogee"

#include <sxm_build.h>

#if (SXM_USE_APOGEE_FULL == 1)

#include <ctype.h>
#include <sys/stat.h>
#include "sdkfiles.h"
#include <util/sxm_bytebuff.h>

#define SDKFILES_BUILDER
#include "apogee/sxm_apogee_internal.h"
#undef SDKFILES_BUILDER

#define READBUFFER_SIZE                          (8192)

#define APOGEE_TABLE_DIR_PREFIX                 "table"
#define APOGEE_LOCATIONS_FILE_PREFIX            "locations"
#define APOGEE_PATTERN_FILE_TEMPLATE            "BSA%u_patterns.txt"
#define APOGEE_TABLE_ID_LEN                     2
#define APOGEE_CSV_LINE_SIZE_MAX                256

//
// T-File
//
#define APOGEE_HISTORY_FILENAME                  "History.txt"
#define APOGEE_PATTERNS_DEFAULT_DB_VERSION       (1)
#define APOGEE_PATTERNS_TFILE_BLOCK_COUNT        (1024)
#define APOGEE_PATTERNS_TFILE_ROOT_BLOCK_COUNT   ((8192 + (APOGEE_PDB_TFILE_BLOCK_SIZE - 1)) / APOGEE_PDB_TFILE_BLOCK_SIZE)
#define APOGEE_PATTERNS_TFILE_ROOT_BLOCK_SIZE    (APOGEE_PATTERNS_TFILE_ROOT_BLOCK_COUNT * APOGEE_PDB_TFILE_BLOCK_SIZE)
#define APOGEE_PATTERNS_TFILE_BSA_BLOCK_COUNT    (1)
#define APOGEE_PATTERNS_TFILE_BSA_BLOCK_SIZE     (APOGEE_PATTERNS_TFILE_BSA_BLOCK_COUNT * APOGEE_PDB_TFILE_BLOCK_SIZE)
#define APOGEE_PATTERNS_TFILE_BSA_DATA_SIZE      (APOGEE_PDB_TFILE_BLOCK_SIZE/sizeof(ushort) - ((SXM_APOGEE_MAX_TABLE_COUNT + 1)*sizeof(ushort)))
#define APOGEE_PATTERNS_MAX_DATASIZE             (1024 * 128)
#define APOGEE_PATTERNS_MAX_RAMPOFFSET           (0xFFFFFF)

#define APOGEE_PATTERNS_INDEX_SECTION_TAG        ".index "
#define APOGEE_PATTERNS_LANE_SECTION_TAG         ".lane "
#define APOGEE_PATTERNS_RAMPT_SECTION_TAG        ".ramp T"
#define APOGEE_PATTERNS_RAMPS_SECTION_TAG        ".ramp S"
#define APOGEE_HISTORY_BSA_SECTION_TAG           ".bsa "

enum DATA_TYPES      { DATATYPE_NONE, DATATYPE_LANE, DATATYPE_RAMPT, DATATYPE_RAMPS };
enum DATA_TYPE_CODES { DATACODE_END, DATACODE_POS, DATACODE_NEG, DATACODE_ALL };

typedef struct {
    uint lane_type;
    uint num_linears;
    char * pLinearStr[1<<14];
}LINEAR_BUFF;

typedef struct {
    uint num_lanes;
    LINEAR_BUFF linear_buff[APOGEE_FLOW_MAX_LANES];
    char rampt_str[READBUFFER_SIZE+1];
    char ramps_str[READBUFFER_SIZE+1];
} LANE_BUFF;


// Metrics
typedef struct {
    int bytes_encoded;
    int bytes_store_raw;
    int bytes_store_4K;
    int bytes_store_512;
    int num_tables;
    int num_bsas;
    int num_indexes;
    int bytes_encoded_per_table;
    int bytes_encoded_per_bsa;
    int indexes_per_table;
} PTRN_METRICS;


// Parsing info
typedef struct {
    char InputFilename[SXE_FILE_PATH_MAX_SIZE + 1];
    int parse_line_num;
    char read_buffer[READBUFFER_SIZE+1];
    uint maxBsa[SXM_APOGEE_MAX_TABLE_COUNT+1];
    ushort version;
    const SXMFilesInput *pFilesInput;
    PTRN_METRICS metrics;
    SXMMakePathCallback_t makePath;
} PARSE_INFO;

// Read values from pattern files
#define READ_VAL(_s,_v) { (_v)=0; \
                          if (*(_s) == ':') (_s)++; \
                          if (*(_s)<'0' || *(_s)>'9') {WARN_SDK( "Parsing error in file %s, line %d", pInfo->InputFilename, pInfo->parse_line_num ); rc = SXM_E_ERROR; break;}; \
                          while ( *(_s)>='0' && *(_s)<='9') {(_v) = (_v)*10 + (uint)(*(_s) - '0'); (_s)++;} \
                        }

/*******************************************************************************
 *
 * Function    :  clear_lanebuff
 *
 * Description :  Empties the LANE_BUFF structure.
 *
 * Parameters  :  
 *          1  :  pLaneBuffer = pointer to the lane buffer structure
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void clear_lanebuff(LANE_BUFF *pLaneBuff)
{
    int lx;

    pLaneBuff->num_lanes = 0;
    pLaneBuff->rampt_str[0] = 0;
    pLaneBuff->ramps_str[0] = 0;
    for ( lx=0; lx<APOGEE_FLOW_MAX_LANES; lx++ )
        pLaneBuff->linear_buff[lx].num_linears = 0;
}


/*******************************************************************************
 *
 * Function    :  encode_pattern
 *
 * Description :  Encodes file data to CARID0/1 format.
 *
 * Parameters  : 
 *          1  :  pHdr = Pointer to Data Header structure.
 *          2  :  index = Pattern Index
 *          3  :  pMetrics = pointer to the metrics structure
 *          4  :  pInfo = Pointer to parser information.
 *          5  :  pLaneBuffer = pointer to the lane buffer structure
 *          6  :  pBitBuff = pointer to the bit buffer
 *
 * Returns     :  SXM_E_OK on success
 *
 * Note        :
 *
 ********************************************************************************/
static int encode_pattern(PTRN_BIN_HEADER * pHdr, uint index, PTRN_METRICS *pMetrics,
                          PARSE_INFO *pInfo, LANE_BUFF *pLaneBuff, BIT_BUFFER *pBitBuff)
{
    int rc = SXM_E_OK;
    uint lane_idx, linear_idx;
    char * pRampStr;
    uint rlevel, rx;
    ushort num_tmc_ramps, num_sxm_ramps;
    int lane_datalen, ramp_datalen;

    switch (0) { default: {
        //
        // Lane Data
        //

        // F+LANES field
        if ( ( pLaneBuff->num_lanes  == 1 ) && (pLaneBuff->linear_buff[0].lane_type == 0) )
        {
            rc = bitbuff_add( pBitBuff,  0, 1 );  // Default single lane main roadbed case
        }
        else if ( pLaneBuff->num_lanes )
        {
            rc = bitbuff_add( pBitBuff,  1, 1 );
            if (SXM_E_OK == rc)
            {
                rc = bitbuff_add( pBitBuff, pLaneBuff->num_lanes - 1 , 3 );
                if (SXM_E_OK != rc)
                {
                    break;
                }
            }

            // LTYPE fields
            for ( lane_idx = 0; lane_idx < pLaneBuff->num_lanes ;lane_idx++ )
            {
                rc = bitbuff_add( pBitBuff, pLaneBuff->linear_buff[lane_idx].lane_type, 3 );
                if (SXM_E_OK != rc)
                {
                    break;
                }
            }
        }
        else
        {
            PLOG_SDK( "Main roadbed missing in file %s: line %d", pInfo->InputFilename, pInfo->parse_line_num );
            rc = SXM_E_ERROR;
        }

        if (SXM_E_OK != rc)
        {
            break;
        }

        // Add Linears
        for ( lane_idx = 0; lane_idx < pLaneBuff->num_lanes ;lane_idx++ )
        {
            // LCOUNT field
            rc = bitbuff_add( pBitBuff, pLaneBuff->linear_buff[lane_idx].num_linears-1 , 14 );
            if (SXM_E_OK != rc)
            {
                break;
            }

            for ( linear_idx = 0; linear_idx < pLaneBuff->linear_buff[lane_idx].num_linears ;linear_idx++ )
            {
                char * pLinearStr = pLaneBuff->linear_buff[lane_idx].pLinearStr[linear_idx];
                int n_present = 0;
                uint bucket, clevel, extent, temp;

                // Construct Linear Data
                while (*pLinearStr >= ' ')
                {
                    char code = *pLinearStr++;

                    switch ( code )
                    {
                        case 'E':
                            rc = bitbuff_add( pBitBuff, DATACODE_END, 2 );
                            pLinearStr--;
                            break;
                        case 'N':
                            n_present=1;
                            // Fall thru
                        case 'P':
                            READ_VAL(pLinearStr, bucket);
                            READ_VAL(pLinearStr, clevel);
                            READ_VAL(pLinearStr, extent);

                            if ( (bucket>0xF) || (clevel>0x7) || (extent==0) || (extent>0xFFF) ) {  // extent is special, can be broken up
                                WARN_SDK( "Linear value exceeded bounds in file %s, line %d", pInfo->InputFilename, pInfo->parse_line_num );
                                rc = SXM_E_ERROR;
                                break;
                            }

                            if ( n_present && (code=='P') ) {
                                WARN_SDK( "N field preceeds a P field in file %s: line %d", pInfo->InputFilename, pInfo->parse_line_num );
                                rc = SXM_E_ERROR;
                                break;
                            }

                            do
                            {
                                temp = MIN( extent, 128 );
                                rc = bitbuff_add( pBitBuff, (code=='P')?DATACODE_POS:DATACODE_NEG, 2 );
                                if (SXM_E_OK != rc)
                                {
                                    break;
                                }

                                rc = bitbuff_add( pBitBuff, bucket, 4 );
                                if (SXM_E_OK != rc)
                                {
                                    break;
                                }

                                rc = bitbuff_add( pBitBuff, clevel, 3 );
                                if (SXM_E_OK != rc)
                                {
                                    break;
                                }

                                rc = bitbuff_add( pBitBuff, temp - 1, 7 );
                                if (SXM_E_OK != rc)
                                {
                                    break;
                                }

                                extent -= temp;

                            } while ( extent );
                            break;
                        case 'A':
                            READ_VAL(pLinearStr, bucket);
                            READ_VAL(pLinearStr, clevel);

                            if ( (bucket>0xF) || (clevel>0x7) ) {
                                WARN_SDK( "Linear value exceeded bounds in file %s, line %d", pInfo->InputFilename, pInfo->parse_line_num );
                                rc = SXM_E_ERROR;
                                break;
                            }

                            rc = bitbuff_add( pBitBuff, DATACODE_ALL, 2 );
                            if (SXM_E_OK != rc)
                            {
                                break;
                            }

                            rc = bitbuff_add( pBitBuff, bucket, 4 );
                            if (SXM_E_OK != rc)
                            {
                                break;
                            }

                            rc = bitbuff_add( pBitBuff, clevel, 3 );
                            if (SXM_E_OK != rc)
                            {
                                break;
                            }
                            break;
                        default:
                            WARN_SDK( "Parsing error in file %s, line %d", pInfo->InputFilename, pInfo->parse_line_num );
                            rc = SXM_E_ERROR;
                            break;
                    }
                    // Check for any parsing errors
                    if (rc != SXM_E_OK)
                        break;

                    pLinearStr++;
                }
                if (rc != SXM_E_OK)
                    break;

                // free up resource
                sxe_free(pLaneBuff->linear_buff[lane_idx].pLinearStr[linear_idx]);
            }

            if (rc != SXM_E_OK)
                break;
        }

        if (rc != SXM_E_OK)
            break;

        bitbuff_align_w( pBitBuff );
        lane_datalen = (int)(bitbuff_length(pBitBuff) - sizeof(PTRN_BIN_HEADER));

        //
        // Ramp Data
        //
        num_tmc_ramps = (ushort)(strlen(pLaneBuff->rampt_str)/2);
        num_sxm_ramps = (ushort)(strlen(pLaneBuff->ramps_str)/2);
        if (!num_tmc_ramps && !num_sxm_ramps)
        {
            // No ramp data
            pHdr->ramp_offset = 0;
            ramp_datalen = 0;
        }
        else
        {
            // Ensure offset fits in field
            if ( lane_datalen > APOGEE_PATTERNS_MAX_RAMPOFFSET )
            {
                WARN_SDK( "Lane data too large for ramp data offset field in file %s, Index %u", pInfo->InputFilename, index );
                rc = SXM_E_ERROR;
                break;
            }

            // Ramp data exists
            pHdr->ramp_offset = (uint)lane_datalen;

            // Add RAMP T and S count
            rc = bitbuff_add( pBitBuff, num_tmc_ramps, 12 );
            if (SXM_E_OK == rc)
            {
                rc = bitbuff_add( pBitBuff, num_sxm_ramps, 12 );
                if (SXM_E_OK != rc)
                {
                    break;
                }
            }

            // Ramp T Data
            pRampStr = pLaneBuff->rampt_str;
            for (rx = 0; rx < num_tmc_ramps ; rx++)
            {
                READ_VAL(pRampStr, rlevel);
                pRampStr++;

                rc = bitbuff_add( pBitBuff, rlevel, 2 );
                if (SXM_E_OK != rc)
                {
                    break;
                }
            }
            // Check for any parsing errors
            if (rc != SXM_E_OK)
                break;

            // Ramp S Data
            pRampStr = pLaneBuff->ramps_str;
            for (rx = 0; rx < num_sxm_ramps ; rx++)
            {
                READ_VAL(pRampStr, rlevel);
                pRampStr++;

                rc = bitbuff_add( pBitBuff, rlevel, 2 );
                if (rc != SXM_E_OK)
                {
                    break;
                }
            }
            // Check for any parsing errors
            if (rc != SXM_E_OK)
                break;

            bitbuff_align_w( pBitBuff );
            ramp_datalen = (int)(bitbuff_length(pBitBuff) - sizeof(PTRN_BIN_HEADER)) - lane_datalen;
        }

        // Update Record Header
        bitbuff_write( pBitBuff, 0, sizeof(PTRN_BIN_HEADER), pHdr );

        // Metrics
        pMetrics->bytes_encoded += (lane_datalen + ramp_datalen);
        pMetrics->bytes_encoded_per_table += (lane_datalen + ramp_datalen);
        pMetrics->bytes_encoded_per_bsa += (lane_datalen + ramp_datalen);
    }}

    return rc;
}


/*******************************************************************************
 *
 * Function    :  savePatternIndex
 *
 * Description :  Allocates new blocks for the Pattern Index and stores to
 *                database.
 *
 * Parameters  :  
 *          1  :  table = Table Index
 *          2  :  bsa = Bsa Index
 *          3  :  index = Pattern Index
 *          4  :  pOutDir = Directory path for file.
 *          5  :  pHeader = Pointer to Data Header structure.
 *          6  :  pMetrics = pointer to the metrics structure
 *          7  :  pInfo = Pointer to parser information.
 *          8  :  pLaneBuffer = pointer to the lane buffer structure
 *          9  :  pBitBuff = pointer to the bit buffer
 *
 * Returns     :  SXM_E_OK on success
 *
 * Note        :  
 *
 ********************************************************************************/
static int savePatternIndex(int table, int bsa, uint index,
                            PTRN_BIN_HEADER * pHdr,
                            PTRN_METRICS *pMetrics,
                            PARSE_INFO *pInfo,
                            LANE_BUFF *pLaneBuff,
                            BIT_BUFFER *pBitBuff)
{
    int rc = SXM_E_OK;
    char fileName[SXE_FILE_PATH_MAX_SIZE +1] = {0};
    SXM_FILE *out = NULL;
    size_t len;

    switch (0) { default: {
        rc = encode_pattern( pHdr, index, pMetrics, pInfo, pLaneBuff, pBitBuff);
        if (rc != SXM_E_OK) {
            break;
        }

        pMetrics->num_indexes++;

        /* Create binary file */
        sxm_snprintf(&fileName[0], SXE_FILE_PATH_MAX_SIZE,
                 "T%03dB%03dP%03u.bin",
                 table, bsa, index);
        out = sxm_file_open_cust(APOGEE_PDB_BINFILE_TYPE, APOGEE_SERVICE_NAME, fileName, "wb", pInfo->makePath);
        if (out == NULL) {
            WARN_SDK("Failed to open output file: %s", fileName);
            rc = SXM_E_PIPE;
            break;
        }

        len = bitbuff_length( pBitBuff );
        if (sxm_fwrite( bitbuff_get( pBitBuff, 0 ), 1, len , out) != len) {
            WARN_SDK("Failed to write output file %s", fileName);
            rc = SXM_E_PIPE;
            break;
        }

        // Metrics
        pMetrics->bytes_store_raw += (int)len;
        pMetrics->bytes_store_4K += ((int)len + 4095) / 4096;
        pMetrics->bytes_store_512 += ((int)len + 511) / 512;
    }}

    if (out) {
        sxm_file_close(out);
    }

    return rc;
}

static int parse_locations_file_name(const char *pFileName, byte *pTableId) {

    const char *pParsingPointer = sdkfiles_get_file_name_pointer(pFileName);
    char acBuffer[APOGEE_TABLE_ID_LEN + 1];
    size_t bufLen = 0;

    /* Check if this is loctions file.
       Return SXM_E_UNSUPPORTED to indicate another file type. */
    bufLen = strlen(APOGEE_LOCATIONS_FILE_PREFIX);
    if (0 != strncmp_lowercase(pParsingPointer,
                               APOGEE_LOCATIONS_FILE_PREFIX,
                               bufLen))
    {
        return SXM_E_UNSUPPORTED;
    }
    pParsingPointer += bufLen;

    /* Get Table Id from locations file name */
    bufLen = 0;
    while (bufLen < APOGEE_TABLE_ID_LEN) {
        if (0 == isdigit(*pParsingPointer)) {
            return SXM_E_INVAL;
        }
        acBuffer[bufLen++] = *(pParsingPointer++);
    }
    acBuffer[APOGEE_TABLE_ID_LEN] = '\0';
    *pTableId = (byte)atoi(acBuffer);

    /* Verify Table Id */
    if (*pTableId == 0 || *pTableId > SXM_APOGEE_MAX_TABLE_COUNT) {
        return SXM_E_INVAL;
    }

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

    /* Compare Table Id */
    if (*pTableId != (byte)atoi(acBuffer)) {
        return SXM_E_INVAL;
    }

    return SXM_E_OK;
}

static int build_table_pattern_files(const SXMFilesInputProps *pProps,
                                     const SXMFilesInputRecord *pRecord,
                                     PARSE_INFO *pInfo) {

    int rc = SXM_E_OK;
    char *pFileName = NULL;
    size_t fileNameBufLen = 0;
    byte tableId = 0;
    ushort bsa_id = 0;
    void *pData = NULL;
    size_t dataSize = 0;
    SXMByteBuff byteBuf;
    uint val = 0;
    enum DATA_TYPES datatype = DATATYPE_NONE;
    PTRN_BIN_HEADER hdr;
    char *pStrBuff = NULL;
    size_t read_len = 0;
    LANE_BUFF *pLaneBuff = NULL;
    BIT_BUFFER *pBitBuff = NULL;
    SxmCsvParser *pCsvParser = NULL;

    switch (0) { default: {

        int il_type, il_idx;

        /* Verify file name */
        rc = parse_locations_file_name(pProps->pFileName, &tableId);
        if (SXM_E_OK != rc) {
            if (SXM_E_UNSUPPORTED == rc) {
                /* Not a locations file. Skip. */
                rc = SXM_E_OK;
            }
            else {
                WARN_SDK("Invalid file name: %s", pProps->pFileName);
            }
            break;
        }

        pLaneBuff = (LANE_BUFF *)sxe_calloc(1, sizeof(LANE_BUFF));
        if (NULL == pLaneBuff) {
            PLOG_SDK("Failed to allocate LANE_BUFF");
            rc = SXM_E_ERROR;
            break;
        }

        pBitBuff = bitbuff_create(APOGEE_PATTERNS_MAX_DATASIZE);
        if (NULL == pBitBuff) {
            PLOG_SDK("Failed to create bitbuff");
            rc = SXM_E_ERROR;
            break;
        }

        DEBUG_SDK("Processing Table %u...", tableId);
        pInfo->metrics.num_tables++;
        pInfo->metrics.bytes_encoded_per_table = 0;
        pInfo->metrics.indexes_per_table = 0;

        /* Process location file */
        strncpy(&pInfo->InputFilename[0], pProps->pFileName, SXE_FILE_PATH_MAX_SIZE);
        pInfo->InputFilename[SXE_FILE_PATH_MAX_SIZE] = '\0';

        rc = sdkfiles_create_buffer_psv_parser(pRecord, ',',
                                      APOGEE_CSV_LINE_SIZE_MAX,
                                      &pCsvParser);
        if (SXM_E_OK != rc) {
            PLOG_SDK("Failed to create CSV parser: %s", pProps->pFileName);
            break;
        }

        il_type = sxm_csv_index(pCsvParser, "SXMTYPE");
        if (il_type < 0) {
            WARN_SDK("Column 'SXMTYPE' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        il_idx = sxm_csv_index(pCsvParser, "SXMINDEX");
        if (il_idx < 0) {
            WARN_SDK("Column 'SXMINDEX' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        while (SXM_E_OK == rc) {

            const char *tt;

            rc = sxm_csv_next_line(pCsvParser);
            if (SXM_E_OK != rc) {
                if (SXM_E_NOENT == rc) {
                    rc = SXM_E_OK;
                }
                break;
            }

            tt = sxm_csv_str_val(pCsvParser, (uint)il_type, NULL);
            if (*tt == 'B') {
                uint bsa = (uint)atoi(sxm_csv_str_val(pCsvParser, (uint)il_idx, NULL));

                if (bsa > SXM_APOGEE_MAX_TABLE_BSA_COUNT) {
                    WARN_SDK("BSA (%u) exceeds maximum count (%u). Line %u",
                             bsa, SXM_APOGEE_MAX_TABLE_BSA_COUNT,
                             sxm_csv_current_line(pCsvParser));
                    break;
                }

                if (pInfo->maxBsa[tableId] < (bsa + 1)) {
                    pInfo->maxBsa[tableId] = bsa + 1;
                }
            }
        }

        sxm_csv_delete(pCsvParser);
        pCsvParser = NULL;

        /* Prepare file name buffer to build patterns source files names */
        strncpy(pInfo->InputFilename, pProps->pFileName, SXE_FILE_PATH_MAX_SIZE);
        fileNameBufLen =
            (size_t)(sdkfiles_get_file_name_pointer(&pInfo->InputFilename[0]) - &pInfo->InputFilename[0]);
        pFileName = &pInfo->InputFilename[0] + fileNameBufLen;

        /* Process BSA files */
        for (bsa_id = 0; bsa_id <= SXM_APOGEE_MAX_TABLE_BSA_COUNT; bsa_id++) {

            uint pattern_idx = (uint)-1;
            int num_indexes_bsa = 0;

            sxm_snprintf(pFileName,
                     SXE_FILE_PATH_MAX_SIZE - fileNameBufLen,
                     APOGEE_PATTERN_FILE_TEMPLATE, bsa_id);
            pInfo->InputFilename[SXE_FILE_PATH_MAX_SIZE] = '\0';

            /* Load patterns file */
            rc = sxm_files_input_find_alloc_and_read(pInfo->pFilesInput,
                                                     &pInfo->InputFilename[0],
                                                     &pData, &dataSize);
            if (SXM_E_OK != rc) {
                if (SXM_E_NOENT == rc) {
                    rc = SXM_E_OK;
                }
                else {
                    WARN_SDK("Failed to load file: %s", &pInfo->InputFilename[0]);
                    break;
                }
            }
            else {

                if (NULL == sxm_bytebuff_init(&byteBuf, pData, (int)dataSize, 0)) {
                    PLOG_SDK("bytebuff init failed");
                    rc = SXM_E_ERROR;
                    break;
                }

                pInfo->metrics.bytes_encoded_per_bsa = 0;

                pInfo->parse_line_num = 0;
                clear_lanebuff(pLaneBuff);

                // Add Header
                bitbuff_clear(pBitBuff);
                memset(&hdr, 0, sizeof(PTRN_BIN_HEADER));
                hdr.version = pInfo->version;
                bitbuff_write(pBitBuff, 0, sizeof(PTRN_BIN_HEADER), &hdr);

                while (SXM_E_OK == rc) {

                    pInfo->read_buffer[0] = '\0';
                    sxm_bytebuff_strline(&byteBuf, &pInfo->read_buffer[0], sizeof(pInfo->read_buffer));
                    if ('\0' == pInfo->read_buffer[0]) {
                        break;
                    }

                    pInfo->parse_line_num++;

                    // Double check sze of readbuffer
                    read_len = strlen(pInfo->read_buffer);
                    if (read_len >= READBUFFER_SIZE) {
                        WARN_SDK("Read buffer too small for file %s, line %d",
                                  pInfo->InputFilename, pInfo->parse_line_num);
                        rc = SXM_E_ERROR;
                        break;
                    }

                    // Parse the file line by line
                    if (strncmp(pInfo->read_buffer,
                                APOGEE_PATTERNS_INDEX_SECTION_TAG,
                                sizeof(APOGEE_PATTERNS_INDEX_SECTION_TAG) - 1) == 0) {

                        // write data for previous index
                        if (pattern_idx != (uint)-1) {
                            rc = savePatternIndex(tableId, bsa_id, pattern_idx, &hdr,
                                                  &pInfo->metrics, pInfo, pLaneBuff, pBitBuff);
                            if (rc != SXM_E_OK) {
                                break;
                            }
                        }

                        // Read index value
                        pStrBuff = &pInfo->read_buffer[sizeof(APOGEE_PATTERNS_INDEX_SECTION_TAG)-1];
                        READ_VAL(pStrBuff, pattern_idx);
                        if (pattern_idx > APOGEE_PDB_TFILE_MAX_PATTERN_INDEX) {
                            WARN_SDK("Invalid index (%u > max(%u)) in file %s, line %d",
                                     pattern_idx, APOGEE_PDB_TFILE_MAX_PATTERN_INDEX,
                                     pInfo->InputFilename, pInfo->parse_line_num);
                            rc = SXM_E_ERROR;
                            break;
                        }

                        // Init values
                        datatype = DATATYPE_NONE;
                        clear_lanebuff(pLaneBuff);

                        // Add Header
                        bitbuff_clear( pBitBuff );
                        memset( &hdr, 0, sizeof(PTRN_BIN_HEADER) );
                        hdr.version = pInfo->version;
                        bitbuff_write( pBitBuff, 0, sizeof(PTRN_BIN_HEADER), &hdr );

                        num_indexes_bsa++;
                    }
                    else if (strncmp(pInfo->read_buffer,
                                     APOGEE_PATTERNS_LANE_SECTION_TAG,
                                     sizeof(APOGEE_PATTERNS_LANE_SECTION_TAG) - 1) == 0) {
                        if (pLaneBuff->num_lanes >= APOGEE_FLOW_MAX_LANES) {
                            WARN_SDK("Too many lanes (%u >= max(%u)) in file %s, line %d",
                                     pLaneBuff->num_lanes, APOGEE_FLOW_MAX_LANES,
                                     pInfo->InputFilename, pInfo->parse_line_num);
                            rc = SXM_E_ERROR;
                            break;
                        }

                        // Read lane value
                        pStrBuff = &pInfo->read_buffer[sizeof(APOGEE_PATTERNS_LANE_SECTION_TAG)-1];
                        READ_VAL(pStrBuff, val);
                        if (val >= APOGEE_FLOW_MAX_LANES) {
                            WARN_SDK("Invalid lane type (%u > max(%u)) in file %s, line %d",
                                     val, APOGEE_FLOW_MAX_LANES, pInfo->InputFilename, pInfo->parse_line_num);
                            rc = SXM_E_ERROR;
                            break;
                        }

                        datatype = DATATYPE_LANE;
                        pLaneBuff->linear_buff[pLaneBuff->num_lanes].lane_type = val;
                        pLaneBuff->num_lanes++;
                    }
                    else if (strncmp(pInfo->read_buffer,
                                     APOGEE_PATTERNS_RAMPT_SECTION_TAG,
                                     sizeof(APOGEE_PATTERNS_RAMPT_SECTION_TAG) - 1) == 0) {
                        datatype = DATATYPE_RAMPT;
                    }
                    else if (strncmp(pInfo->read_buffer,
                                     APOGEE_PATTERNS_RAMPS_SECTION_TAG,
                                     sizeof(APOGEE_PATTERNS_RAMPS_SECTION_TAG) - 1) == 0) {
                        datatype = DATATYPE_RAMPS;
                    }
                    else if (0 != read_len) {
                        switch ( datatype )
                        {
                            case DATATYPE_LANE:
                                pStrBuff = (char*)sxe_malloc(read_len + 1);
                                if (pStrBuff == NULL) {
                                    WARN_SDK("Memory allocation failure");
                                    rc = SXM_E_NOMEM;
                                    break;
                                }

                                pLaneBuff->linear_buff[pLaneBuff->num_lanes-1].pLinearStr[pLaneBuff->linear_buff[pLaneBuff->num_lanes-1].num_linears] = pStrBuff;
                                strncpy( pStrBuff, pInfo->read_buffer, read_len+1 );
                                pLaneBuff->linear_buff[pLaneBuff->num_lanes-1].num_linears++;
                                break;

                            case DATATYPE_RAMPT:
                                strncpy( pLaneBuff->rampt_str, pInfo->read_buffer, READBUFFER_SIZE );
                                pLaneBuff->rampt_str[READBUFFER_SIZE] = 0;
                                if ( strspn(pLaneBuff->rampt_str, "0123 \n") != read_len )
                                {
                                    WARN_SDK("Invalid Ramp T data specified in file %s, line %d",
                                              pInfo->InputFilename, pInfo->parse_line_num);
                                    rc = SXM_E_ERROR;
                                    break;
                                }
                                break;

                            case DATATYPE_RAMPS:
                                strncpy( pLaneBuff->ramps_str, pInfo->read_buffer, READBUFFER_SIZE );
                                if ( strspn(pLaneBuff->rampt_str, "0123 \n") != read_len )
                                {
                                    WARN_SDK("Invalid Ramp S data specified in file %s, line %d",
                                              pInfo->InputFilename, pInfo->parse_line_num);
                                    rc = SXM_E_ERROR;
                                    break;
                                }
                                break;

                            default:
                                break;
                        }

                        if (rc != SXM_E_OK) {
                            break;
                        }
                    }
                }

                if (rc != SXM_E_OK) {
                    break;
                }

                // Process final entry
                rc = savePatternIndex(tableId, bsa_id, pattern_idx, &hdr,
                                      &pInfo->metrics, pInfo, pLaneBuff, pBitBuff);
                if (rc != SXM_E_OK) {
                    WARN_SDK("Failed to save pattern index (%s)", sxm_sdk_format_result(rc));
                    break;
                }

                sxe_free(pData);
                pData = NULL;

                DEBUG_SDK("  BSA %3d Complete,  Idx: %4d   Data: %8d",
                    bsa_id, num_indexes_bsa, pInfo->metrics.bytes_encoded_per_bsa);
                pInfo->metrics.num_bsas++;
                pInfo->metrics.indexes_per_table += num_indexes_bsa;
            }
        }

        if (rc != SXM_E_OK) {
            break;
        }

        DEBUG_SDK("  ---------------------------------------------");
        DEBUG_SDK("  >>> Table %2d Totals:    %4d         %8d",
               tableId, pInfo->metrics.indexes_per_table,
               pInfo->metrics.bytes_encoded_per_table);
    }}

    // Cleanup
    if (NULL != pCsvParser) {
        sxm_csv_delete(pCsvParser);
    }

    if (NULL != pData) {
        sxe_free(pData);
    }

    if (NULL != pBitBuff) {
        bitbuff_destroy(pBitBuff);
    }

    if (NULL != pLaneBuff) {
        sxe_free(pLaneBuff);
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  locations_files_input_callback
*
* Description :  Callback for input files processing
*
********************************************************************************/
static int locations_files_input_callback(const SXMFilesInputProps *pProps,
                                          const SXMFilesInputRecord *pRecord,
                                          void *pUserData)
{
    return build_table_pattern_files(pProps, pRecord, (PARSE_INFO*)pUserData);
}

/*******************************************************************************
*
* Function    :  build_pattern_files
*
* Description :  Processing of pattern csv files
*
********************************************************************************/
static int build_pattern_files(PARSE_INFO *pInfo) {

    int rc;

    memset(&pInfo->metrics, 0, sizeof(PTRN_METRICS));

    /* Enumarate csv files */
    rc = sxm_files_input_enumerate(pInfo->pFilesInput, "csv",
                                   locations_files_input_callback,
                                   pInfo);
    if (SXM_E_OK != rc) {
        PLOG_SDK("Input files enumeration failed (%s)", sxm_sdk_format_result(rc));
    }
    else {
        DEBUG_SDK("Pattern Processing Complete.");
        DEBUG_SDK("Metrics:");
        DEBUG_SDK("  Payload Bytes Encoded : %7u MB", pInfo->metrics.bytes_encoded / (1024 * 1024));
        DEBUG_SDK("  Storage");
        DEBUG_SDK("    Raw                 : %7u MB", pInfo->metrics.bytes_store_raw / (1024 * 1024));
        DEBUG_SDK("    512 sector size     : %7u MB", (pInfo->metrics.bytes_store_512 * 512) / (1024 * 1024));
        DEBUG_SDK("    4K sector size      : %7u MB", (pInfo->metrics.bytes_store_4K * 4096) / (1024 * 1024));
        DEBUG_SDK("  Number of Tables      : %7d", pInfo->metrics.num_tables);
        DEBUG_SDK("  Number of BSAs        : %7d", pInfo->metrics.num_bsas);
        DEBUG_SDK("  Number of Patterns    : %7d", pInfo->metrics.num_indexes);
        DEBUG_SDK("");
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  parseHistoryBsa
 *
 * Description :  Parses a BSA in the History file.
 *
 * Parameters  : 
 *          1  :  pFile = File pointer of file being parsed.
 *          2  :  pBSA = Pointer to bsa table.
 *          3  :  pBuff = Pointer to read buffer.
 *          4  :  numPatterns = Number of patterns in BSA.
 *          5  :  blockSize = tfile block size.
 *          6  :  pInfo = Pointer to parser information.
 *
 * Returns     :  SXM_E_OK on success
 *
 * Note        :
 *
 ********************************************************************************/
static int parseHistoryBsa(SXMByteBuff *pByteBuf, PTRN_DATA_BLOCK *pBSA,
                           uint numPatterns, uint blockSize, PARSE_INFO *pInfo)
{
    int rc = SXM_E_OK;
    int sx, dx, ix;
    uint val;
    char *pBuff;

    // Initialize data
    memset( pBSA, 0, blockSize);
    pBSA->patterns = numPatterns;
    for (ix = 0; ix <= APOGEE_PDB_TFILE_MAX_PATTERN_INDEX; ix++) {
        pBSA->ptrn_ver[ix] = pInfo->version;
    }

    for (sx = 0; sx < SXM_APOGEE_HIST_NUM_SEASONS ; sx++)
    {
        pInfo->read_buffer[0] = '\0';
        sxm_bytebuff_strline(pByteBuf, &pInfo->read_buffer[0], sizeof(pInfo->read_buffer));
        if ('\0' == pInfo->read_buffer[0]) {
            WARN_SDK("Error in file %s, line %d", pInfo->InputFilename, pInfo->parse_line_num);
            rc = SXM_E_ERROR;
            break;
        }

        pInfo->parse_line_num++;

        for ( dx = 0; dx < SXM_APOGEE_HIST_NUM_DAYS ; dx++ )
        {
            pInfo->read_buffer[0] = '\0';
            sxm_bytebuff_strline(pByteBuf, &pInfo->read_buffer[0], sizeof(pInfo->read_buffer));
            if ('\0' == pInfo->read_buffer[0]) {
                WARN_SDK("Error in file %s, line %d", pInfo->InputFilename, pInfo->parse_line_num);
                rc = SXM_E_ERROR;
                break;
            }

            pInfo->parse_line_num++;

            pInfo->read_buffer[0] = '\0';
            sxm_bytebuff_strline(pByteBuf, &pInfo->read_buffer[0], sizeof(pInfo->read_buffer));
            if ('\0' == pInfo->read_buffer[0]) {
                WARN_SDK("Error in file %s, line %d", pInfo->InputFilename, pInfo->parse_line_num);
                rc = SXM_E_ERROR;
                break;
            }

            pInfo->parse_line_num++;

            // Double check sze of readbuffer
            if ( strlen(&pInfo->read_buffer[0]) >= READBUFFER_SIZE )
            {
                WARN_SDK( "Read buffer too small for file %s, line %d", pInfo->InputFilename, pInfo->parse_line_num );
                rc = SXM_E_ERROR;
                break;
            }

            ix = 0;
            pBuff = &pInfo->read_buffer[0];

            while ((*pBuff != 0) && (ix != SXM_APOGEE_HIST_NUM_INTERVALS))
            {
                while(*pBuff == ' ') {
                    pBuff++;
                }
                READ_VAL(pBuff, val);
                pBSA->history_index[(sx * APOGEE_PDB_TFILE_SEASONS_OFFSET) + (dx * APOGEE_PDB_TFILE_DAYS_OFFSET) + ix++] = (byte)val;
            }

            // Check for any parsing errors
            if (rc != SXM_E_OK) {
                break;
            }

            // Check if we have enough values
            if (ix != SXM_APOGEE_HIST_NUM_INTERVALS)
            {
                WARN_SDK("Parsing error in file %s, line %d",
                          pInfo->InputFilename, pInfo->parse_line_num);
                rc = SXM_E_ERROR;
                break;
            }
        }
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  parseHistory
 *
 * Description :  Parses the History file.
 *
 * Parameters  : 
 *          1  :  pFilename = Filename of file containing historical data.
 *          2  :  pDb = pointer to the database handle
 *          3  :  pTable = Pointer to root block.
 *          5  :  pInfo = Pointer to parser information.
 *
 * Returns     :  SXM_E_OK on success
 *
 * Note        :
 *
 ********************************************************************************/
static int parseHistory(char *pFilename, SXMTFile *pDb, PTRN_ROOT_BLOCK *pTable, PARSE_INFO *pInfo)
{
    int rc = SXM_E_OK;
    void *pData = NULL;
    size_t dataSize;
    uint cur_table = 0;
    PTRN_DATA_BLOCK *pBSA = NULL;
    uint bsa_data_start = 0;
    uint bsa, patterns;
    uint table;
    uint blockSize = sxm_tfile_bsize(pDb);
    int bsa_blocks = 0;
    uint bsadata_used = 0;
    SXMTFileChain *pChain = NULL;
    SXMByteBuff byteBuf;

    pInfo->parse_line_num = 0;
    switch (0) { default: {

        pBSA = (PTRN_DATA_BLOCK *)sxe_calloc(1, blockSize);
        if (NULL == pBSA)
        {
            WARN_SDK("Memory allocation failure");
            rc = SXM_E_NOMEM;
            break;
        }

        /* Load history file */
        rc = sxm_files_input_find_alloc_and_read(pInfo->pFilesInput,
                                                 pFilename, &pData, &dataSize);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to load file: %s", pFilename);
            break;
        }

        if (NULL == sxm_bytebuff_init(&byteBuf, pData, (int)dataSize, 0)) {
            rc = SXM_E_ERROR;
            break;
        }

        pTable->offset[0] = SXM_APOGEE_MAX_TABLE_COUNT;

        while (SXM_E_OK == rc) {

            pInfo->read_buffer[0] = '\0';
            sxm_bytebuff_strline(&byteBuf, &pInfo->read_buffer[0], sizeof(pInfo->read_buffer));
            if ('\0' == pInfo->read_buffer[0]) {
                break;
            }

            // Double check sze of readbuffer
            pInfo->parse_line_num++;
            if ( strlen(&pInfo->read_buffer[0]) >= READBUFFER_SIZE )
            {
                WARN_SDK( "Read buffer too small for file %s, line %d", pInfo->InputFilename, pInfo->parse_line_num );
                rc = SXM_E_ERROR;
                break;
            }

            if ( sscanf(&pInfo->read_buffer[0], ".bsa %u %u %u", &table, &bsa, &patterns ) != 3 )
            {
                WARN_SDK( "Parsing error in file %s, line %d", pInfo->InputFilename, pInfo->parse_line_num );
                rc = SXM_E_ERROR;
                break;
            }

            // Read History Pattern Data for BSA
            rc = parseHistoryBsa(&byteBuf, pBSA, patterns, blockSize, pInfo);
            if (rc != SXM_E_OK) {
                break;
            }

            // Check ranges and skip items outside valid bounds
            if (table == 0 || table > SXM_APOGEE_MAX_TABLE_COUNT)
            {
                WARN_SDK("Table ID %d ouside range of [1..%d] in file %s, line %d",
                    table, SXM_APOGEE_MAX_TABLE_COUNT, pInfo->InputFilename, pInfo->parse_line_num);
            }
            else if ( bsa > SXM_APOGEE_MAX_TABLE_BSA_COUNT )
            {
                WARN_SDK("BSA ID %d ouside range of [0..%d] in file %s, line %d",
                    bsa, SXM_APOGEE_MAX_TABLE_BSA_COUNT, pInfo->InputFilename, pInfo->parse_line_num);
            }
            else if ( patterns > APOGEE_PDB_TFILE_MAX_PATTERN_INDEX )
            {
                WARN_SDK("Pattern Index %d ouside range of [0..%d] in file %s, line %d",
                    patterns, APOGEE_PDB_TFILE_MAX_PATTERN_INDEX, pInfo->InputFilename, pInfo->parse_line_num);
            }
            else // Valid
            {
                if ( cur_table != table)
                {
                    // set start to next locatiom after last table
                    if (cur_table)
                    {
                        DEBUG_SDK("  Table %2d:  BSAs:%4d  Blocks:%4d",
                            cur_table,
                            pTable->BSA_data[pTable->offset[cur_table] - sizeof(pTable->offset)],
                            bsa_blocks);

                        bsa_data_start += pTable->BSA_data[bsa_data_start] + 1U;
                    }

                    pTable->offset[table] = (ushort)(bsa_data_start + sizeof(pTable->offset));

                    // set to max found in location file
                    if ( pTable->BSA_data[bsa_data_start] < pInfo->maxBsa[table] ) 
                        pTable->BSA_data[bsa_data_start] = (ushort)pInfo->maxBsa[table];

                    bsadata_used = bsa_data_start + pTable->BSA_data[bsa_data_start] + 1;
                    if ( bsadata_used >= APOGEE_PATTERNS_TFILE_BSA_DATA_SIZE )
                    {
                        WARN_SDK( "Root block BSA table exceeded" );
                        rc = SXM_E_ERROR;
                    }

                    bsa_blocks = 0;
                    cur_table = table;
                }

                // Write BSA data block
                if (rc == SXM_E_OK) {
                    int ret;

                    rc = sxm_tfile_alloc(pDb, APOGEE_PATTERNS_TFILE_BSA_BLOCK_COUNT, &pChain);
                    if (rc == SXM_E_OK) {

                        pTable->BSA_data[bsa_data_start + bsa + 1] = (ushort)sxm_tfile_chain_start(pChain);
                        ret = sxm_tfile_write(pDb, pChain, (uint)-1, pBSA);
                        sxm_tfile_chain_free(pChain);
                        pChain = NULL;
                        if (ret != APOGEE_PATTERNS_TFILE_BSA_BLOCK_COUNT)
                        {
                            rc = SXM_E_PIPE;
                            break;
                        }
                        bsa_blocks += APOGEE_PATTERNS_TFILE_BSA_BLOCK_COUNT;
                    }
                }

                // Check if this bsa needs to increase table size
                if ( pTable->BSA_data[bsa_data_start] < (ushort)(bsa + 1) ) 
                {
                    pTable->BSA_data[bsa_data_start] = (ushort)(bsa + 1);

                    bsadata_used = bsa_data_start + pTable->BSA_data[bsa_data_start] + 1;
                    if ( bsadata_used >= APOGEE_PATTERNS_TFILE_BSA_DATA_SIZE )
                    {
                        WARN_SDK( "Root block BSA table exceeded" );
                        rc = SXM_E_ERROR;
                        break;
                    }
                }
            }
        }

        if (rc == SXM_E_ERROR)
            break;

        if (cur_table)
        {
            DEBUG_SDK("  Table %2d:  BSAs:%4d  Blocks:%4d",
                cur_table,
                pTable->BSA_data[pTable->offset[cur_table] - sizeof(pTable->offset)],
                bsa_blocks);
            DEBUG_SDK("Root BSA Entries used %u of %d available slots.",
                bsadata_used, (int)APOGEE_PATTERNS_TFILE_BSA_DATA_SIZE);
        }
    }}

    // Cleanup
    sxm_tfile_chain_free(pChain);

    if (pBSA)
        sxe_free(pBSA);

    if (NULL != pData)
        sxe_free(pData);

    return rc;
}

/*******************************************************************************
 *
 * Function    :  build_history_db
 *
 * Description :  Builds the History TFile.
 *
 * Parameters  : 
 *          1  :  pInfo = Pointer to parser information.
 *
 * Returns     :  SXM_E_OK on success
 *
 * Note        :
 *
 ********************************************************************************/
static int build_history_db(PARSE_INFO *pInfo)
{
    int rc = SXM_E_OK;
    SXMTFile *dbfile = NULL;
    SXMTFileStat st;
    PTRN_ROOT_BLOCK *pRoot = NULL;

    DEBUG_SDK("Creating History Database");

    switch (0) { default: {

        dbfile = sxm_tfile_create(
            APOGEE_PDB_TFILE_TYPE,
            APOGEE_PDB_FOLDER_NAME,
            APOGEE_PDB_FILENAME,
            APOGEE_PDB_FILE_FORMAT,
            APOGEE_PDB_TFILE_SCHEMA_VERSION,
            SXM_TFILE_VERSION,
            APOGEE_PATTERNS_TFILE_ROOT_BLOCK_COUNT,
            APOGEE_PATTERNS_TFILE_BLOCK_COUNT,
            APOGEE_PDB_TFILE_BLOCK_SIZE, pInfo->makePath, &rc);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to create DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_start(dbfile);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to start transaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Get pointer to index block
        pRoot = (PTRN_ROOT_BLOCK *)sxm_tfile_root(dbfile);
        if (!pRoot) {
            WARN_SDK("Failed to get root");
            rc = SXM_E_ERROR;
            break;
        }

        strncpy(&pInfo->InputFilename[0], APOGEE_HISTORY_FILENAME, SXE_FILE_PATH_MAX_SIZE);
        pInfo->InputFilename[SXE_FILE_PATH_MAX_SIZE] = '\0';

        rc = parseHistory(&pInfo->InputFilename[0], dbfile, pRoot, pInfo);
        if (SXM_E_OK != rc) {
            break;
        }

        // Set the DB version
        rc = sxm_tfile_update_version(dbfile, (uint)pInfo->version);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to update version (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_commit(dbfile);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to commit file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(dbfile, &st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(APOGEE_PDB_FILENAME, st);
    }}

    if (NULL != dbfile) {
        sxm_tfile_close(dbfile);
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  apogee_patterns_ver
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
void apogee_patterns_ver(const char *pSource, BOOL isArchive,
    void *pUserData) {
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
 * Function    :  apogee_patterns_build
 *
 * Description :  Creates a baseline apogee service patterns and history 
 *                database T-file.
 *
 * Parameters  :
 *          1  :  pFileInput = pointer to SXMFilesInput structure
 *          2  :  makePath = callback to generate file path
 *          3  :  version = version number to apply to file (-1 for default).
 *
 * Returns     :  Nothing
 *
 * Note        :  if ver = -1, APOGEE_PATTERNS_DB_VERSION value will be used.
 *
 ********************************************************************************/
int apogee_patterns_build(const SXMFilesInput *pFilesInput, 
    SXMMakePathCallback_t makePath, int version)
{
    int rc = SXM_E_OK;
    PARSE_INFO info;

    memset(&info, 0 , sizeof(PARSE_INFO));

    if (version != -1) {
        info.version = (ushort)version;
    }
    else {
        info.version = APOGEE_PATTERNS_DEFAULT_DB_VERSION;
    }

    info.pFilesInput = pFilesInput;
    info.makePath = makePath;

    // Create pattern files ("F" directory)
    rc = build_pattern_files(&info);

    // Process History.txt to create Tfile
    if (rc == SXM_E_OK) {
        rc = build_history_db(&info);
    }

    return rc;
}

#ifdef SDKFILES_STANDALONE_BUILD
/*******************************************************************************
 *
 * Function    :  decode_ramp_data
 *
 * Description :  Decodes CARID1 format data (for debug).
 *
 * Parameters  :  
 *          1  :  pBitBuff = Pointer to data buffer.
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void decode_ramp_data(BIT_BUFFER * pBitBuff)
{
    uint cnt1, cnt2;
    uint rx, rlevel;

    // Number of TMC ramps
    cnt1 = bitbuff_next( pBitBuff, 12 );

    // Number of SXM ramps
    cnt2 = bitbuff_next( pBitBuff, 12 );

    // TMC ramp congestion level
    if (cnt1)
    {
        DEBUG_SDK( "%s", APOGEE_PATTERNS_RAMPT_SECTION_TAG );
        for ( rx = 1; rx <= cnt1; rx++ )
        {
            rlevel = bitbuff_next( pBitBuff, 2 );
            DEBUG_SDK( "%u ", rlevel );
        }
        DEBUG_SDK(" ");
    }

    // SXM ramp congestion level
    if (cnt2)
    {
        DEBUG_SDK( "%s", APOGEE_PATTERNS_RAMPS_SECTION_TAG );
        for ( rx = 1; rx <= cnt2; rx++ )
        {
            rlevel = bitbuff_next( pBitBuff, 2 );
            DEBUG_SDK( "%u ", rlevel );
        }
        DEBUG_SDK( " " );
    }
}

/*******************************************************************************
 *
 * Function    :  decode_lane_data
 *
 * Description :  Decodes CARID0 format data (for debug).
 *
 * Parameters  :  
 *          1  :  pBitBuff = Pointer to data buffer.
 *
 * Returns     :  Nothing
 *
 * Note        :
 *
 ********************************************************************************/
static void decode_lane_data(BIT_BUFFER * pBitBuff)
{
    uint num_lanes, num_linears, code;
    uint ltype[APOGEE_FLOW_MAX_LANES];
    uint bucket, clevel, extent;
    uint lax, lix;

    // F+LANES
    if ( bitbuff_next(pBitBuff, 1) )
    {
        num_lanes = bitbuff_next( pBitBuff, 3 ) + 1;
        for ( lax = 0; lax < num_lanes; lax++ )
            ltype[lax] = bitbuff_next( pBitBuff, 3 );        
    }
    else
    {
        num_lanes = 1;
        ltype[0] = 0;
    }

    for ( lax = 0; lax < num_lanes; lax++ )
    {
        DEBUG_SDK( "%s%d", APOGEE_PATTERNS_LANE_SECTION_TAG, ltype[lax]);

        num_linears = bitbuff_next( pBitBuff, 14 ) + 1;
        for ( lix = 0; lix < num_linears; lix++ )
        {
            code = bitbuff_next( pBitBuff, 2 );
            if ( code == DATACODE_END )
                DEBUG_SDK( "E" );
            if ( code == DATACODE_ALL )
            {
                bucket = bitbuff_next( pBitBuff, 4 );
                clevel = bitbuff_next( pBitBuff, 3 );
                DEBUG_SDK( "A:%u:%u", bucket, clevel );
            }
            else
            {
                while ( code == DATACODE_POS )
                {
                    bucket = bitbuff_next( pBitBuff, 4 );
                    clevel = bitbuff_next( pBitBuff, 3 );
                    extent = bitbuff_next( pBitBuff, 7 ) + 1;
                    DEBUG_SDK( "P:%u:%u:%u ", bucket, clevel, extent );
                    code = bitbuff_next( pBitBuff, 2 );

                    if ( code == DATACODE_END )
                        DEBUG_SDK( "E" );
                }
                while ( code == DATACODE_NEG )
                {
                    bucket = bitbuff_next( pBitBuff, 4 );
                    clevel = bitbuff_next( pBitBuff, 3 );
                    extent = bitbuff_next( pBitBuff, 7 ) + 1;
                    DEBUG_SDK ( "N:%u:%u:%u ", bucket, clevel, extent );
                    code = bitbuff_next( pBitBuff, 2 );

                    if ( code == DATACODE_END )
                        DEBUG_SDK ( "E" );
                }
                if ( code == DATACODE_POS )
                    WARN_SDK ( "*** Invalid N before P ***" );
                if ( code != DATACODE_END )
                    WARN_SDK ( "*** Missing end code ***" );
            }
        }

        bitbuff_align_r( pBitBuff );
    }
}

/*******************************************************************************
 *
 * Function    :  apogee_patterns_check_tfile
 *
 * Description :  Processes a apogee service pattern Tfile or .bin and displays 
 *                its contents.
 *
 * Parameters  :
 *          1  :  query = tql query string 
 *
 * Returns     :  Nothing
 *
 * Note        :  TQL not supported.
 *
 ********************************************************************************/
void apogee_patterns_check_tfile(const char *query, SXMMakePathCallback_t makepath)
{
    SXMTFile *dbfile = NULL;
    char path[SXE_FILE_PATH_MAX_SIZE];

    UNUSED_VAR(query);

    switch (0) { default: {

        const char *pFilePath = makepath(path, SXE_FILE_PATH_MAX_SIZE,
            APOGEE_PDB_TFILE_TYPE, APOGEE_PDB_FOLDER_NAME, APOGEE_PDB_FILENAME);
        const char *pFileName;

        if (NULL == pFilePath) {
            PLOG_SDK("No file path provided");
            break;
        }

        pFileName = sdkfiles_get_file_name_pointer(pFilePath);

        if (strstr(pFileName,".bin") != NULL)
        {
            // Pattern Bin file
            if ( strlen(pFileName) < 16 )
            {
                WARN_SDK( "Incorrect filename format: %s (shoud be TxxxByyyPzzz.bin)", pFileName);
                break;
            }
            else
            {
                SXM_FILE *bin_file;
                uint table, bsa, index;
                PTRN_BIN_HEADER *pHeader;
                byte *pFileBuff;
                BIT_BUFFER *pBitBuff;
                size_t numDataBytes;
                uint lane_datalen, ramp_datalen;

                if ( sscanf( pFileName, "T%03uB%03uP%03u.bin", &table, &bsa, &index ) != 3 ) {
                    WARN_SDK( "Incorrect filename format: %s (shoud be TxxxByyyPzzz.bin)", pFileName);
                    break;
                }

                // Get file size
                if (sxm_fsize(pFilePath, &numDataBytes) != 0) {
                    WARN_SDK("Unable to get file size '%s'", pFilePath);
                    break;
                }

                if ( (bin_file = sxm_fopen(pFilePath, "rb" )) == NULL ) {
                    WARN_SDK( "Failed to open file '%s'", pFilePath);
                    break;
                }

                pFileBuff = (byte *)sxe_malloc( numDataBytes );
                if ( !pFileBuff ) {
                    sxm_fclose(bin_file);
                    WARN_SDK( "Memory allocation failure." );
                    break;
                }

                if (sxm_fread(pFileBuff, numDataBytes, 1, bin_file ) != 1) {
                    sxe_free(pFileBuff);
                    sxm_fclose(bin_file);
                    WARN_SDK( "Error reading file '%s'", pFilePath);
                    break;
                }

                pHeader = (PTRN_BIN_HEADER *)(void*)pFileBuff;
                ramp_datalen = (pHeader->ramp_offset == 0)?0:(uint)(numDataBytes - (pHeader->ramp_offset + sizeof(PTRN_BIN_HEADER)));
                lane_datalen = (uint)(numDataBytes - sizeof(PTRN_BIN_HEADER) - ramp_datalen);

                DEBUG_SDK( " " );
                DEBUG_SDK( "Analyzing File %s.", pFileName );
                DEBUG_SDK( "  File size is %u", (uint)numDataBytes );
                DEBUG_SDK( "  Table is %u", table );
                DEBUG_SDK( "  BSA is %u", bsa );
                DEBUG_SDK( "  Version is %u", pHeader->version );
                DEBUG_SDK( "  Ramp Offset is %u", pHeader->ramp_offset );
                DEBUG_SDK( "  Lane Data Length is %u", lane_datalen );
                DEBUG_SDK( "  Ramp Data Length is %u", ramp_datalen );
                DEBUG_SDK( " " );

                pBitBuff = bitbuff_create( APOGEE_PATTERNS_MAX_DATASIZE );
                if ( !pBitBuff ) {
                    sxe_free(pFileBuff);
                    sxm_fclose(bin_file);
                    WARN_SDK( "Memory allocation failure." );
                    break;
                }

                if ( pHeader->ramp_offset > (numDataBytes - sizeof(PTRN_BIN_HEADER) - 1) ) {
                    bitbuff_destroy(pBitBuff);
                    sxe_free(pFileBuff);
                    sxm_fclose(bin_file);
                    WARN_SDK( "Invalid ramp offset detected." );
                    break;
                }

                if ( numDataBytes > APOGEE_PATTERNS_MAX_DATASIZE ) {
                    bitbuff_destroy(pBitBuff);
                    sxe_free(pFileBuff);
                    sxm_fclose(bin_file);
                    WARN_SDK( "Internal buffer too small." );
                    break;
                }

                DEBUG_SDK( "%s %u", APOGEE_PATTERNS_INDEX_SECTION_TAG, index);
                bitbuff_write(pBitBuff, 0 , lane_datalen + ramp_datalen, &pFileBuff[sizeof(PTRN_BIN_HEADER)]);

                // Decode the file data
                decode_lane_data(pBitBuff);
                if ( ramp_datalen )
                    decode_ramp_data(pBitBuff);

                bitbuff_destroy(pBitBuff);
                sxe_free(pFileBuff);
                sxm_fclose(bin_file);
            }
        }
        else
        {
            // Historical Tfile
            const char * const season_str[] = { ".summer", ".winter" };
            const char * const days_str[] =   { ".sunday", ".monday", ".tuesday", ".wednesday", ".thursday", ".friday", ".saturday" };
            SXMTFileStat st;
            uint dbschema;
            int rc = SXM_E_OK;
            PTRN_ROOT_BLOCK *pTable;
            PTRN_DATA_BLOCK *pBsa;
            int tx;
            ushort bx;
            int sx, dx, ix;
            int v_min, v_max;

            dbfile = sxm_tfile_open_cust(APOGEE_PDB_TFILE_TYPE,
                                         APOGEE_PDB_FOLDER_NAME,
                                         APOGEE_PDB_FILENAME, "rb",
                                         APOGEE_PDB_FILE_FORMAT,
                                         &dbschema, makepath, &rc);
            if (rc != SXM_E_OK) {
                WARN_SDK("Failed to open DB file (%s)", sxm_sdk_format_result(rc));
                break;
            }

            rc = sxm_tfile_stat(dbfile, &st);
            if (rc != SXM_E_OK) {
                WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
                break;
            }

            print_tfile_statistics(APOGEE_PDB_FILENAME, st);

            if (dbschema != APOGEE_PDB_TFILE_SCHEMA_VERSION) {
                WARN_SDK("Unsupported schema version %u", dbschema);
                break;
            }

            pTable = (PTRN_ROOT_BLOCK *)sxm_tfile_root(dbfile);
            if (!pTable) {
                WARN_SDK("Failed to access memory for root!");
                break;
            }

            for ( tx = 1; tx < pTable->offset[0]; tx++ )
            {
                if (pTable->offset[tx])
                {
                    ushort bsac = pTable->BSA_data[pTable->offset[tx] - sizeof(pTable->offset)];
                    DEBUG_SDK( "Table %2d:    Offset:%d BSAs:%d", tx, pTable->offset[tx], bsac );

                    for  ( bx = 0; bx < bsac; bx++ ) 
                    {
                        uint bsa_offset = pTable->BSA_data[pTable->offset[tx] - sizeof(pTable->offset) + 1 + bx];

                        if (bsa_offset)
                        {
                            pBsa = (PTRN_DATA_BLOCK *)sxm_tfile_alloc_and_read(dbfile, bsa_offset, APOGEE_PATTERNS_TFILE_BSA_BLOCK_COUNT, NULL, &rc);
                            if (!pBsa) {
                                WARN_SDK("Failed to load %u block(s) from %u (%s)",
                                         APOGEE_PATTERNS_TFILE_BSA_BLOCK_COUNT,
                                         bsa_offset, sxm_sdk_format_result(rc));
                                break;
                            }

                            // Determining version range in use
                            v_min = v_max = pBsa->ptrn_ver[0];
                            if ( pBsa->patterns > (APOGEE_PDB_TFILE_MAX_PATTERN_INDEX + 1) ) {
                                WARN_SDK("Invalid value for number of patterns (%u > max(%u)) for bsa %u",
                                         pBsa->patterns, APOGEE_PDB_TFILE_MAX_PATTERN_INDEX + 1, bx);
                            } else {
                                for ( ix = 1; ix < (int)pBsa->patterns ; ix++ )
                                {
                                   if ( pBsa->ptrn_ver[ix] < v_min) v_min = pBsa->ptrn_ver[ix];
                                   if ( pBsa->ptrn_ver[ix] > v_max) v_max = pBsa->ptrn_ver[ix];
                                }
                            }
                            DEBUG_SDK("  BSA %2u:  (%d block%s at %d)    P:%u VER:%d:%d",
                                bx, APOGEE_PATTERNS_TFILE_BSA_BLOCK_COUNT,
                                (APOGEE_PATTERNS_TFILE_BSA_BLOCK_COUNT == 1)?"":"s",
                                bsa_offset,
                                pBsa->patterns, 
                                v_min, v_max );

                            for ( sx = 0; sx < SXM_APOGEE_HIST_NUM_SEASONS ; sx++ )
                            {
                                DEBUG_SDK( "    %s", season_str[sx] ); 
                                for ( dx = 0; dx < SXM_APOGEE_HIST_NUM_DAYS ; dx++ )
                                {
                                    DEBUG_SDK( "      %s      ", days_str[dx] ); 
                                    for ( ix = 0; ix < SXM_APOGEE_HIST_NUM_INTERVALS ; ix++ )
                                    {
                                        DEBUG_SDK( "%2d ", pBsa->history_index[(sx * APOGEE_PDB_TFILE_SEASONS_OFFSET) + (dx * APOGEE_PDB_TFILE_DAYS_OFFSET) + ix] );
                                    }
                                    DEBUG_SDK( " " ); 
                                }
                            }

                            sxe_free(pBsa);
                        }
                    }
                }
            }
        }
    }} /* switch (0) { default: { */

    if (dbfile != NULL) {
        sxm_tfile_close(dbfile);
    }

    return;
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

#endif /* #if (SXM_USE_APOGEE_FULL == 1) */