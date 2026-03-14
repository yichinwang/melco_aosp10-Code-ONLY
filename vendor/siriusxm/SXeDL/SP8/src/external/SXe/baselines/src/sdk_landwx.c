/************************************************************************
 *                                                                      *
 *            Build and Analyze the landwx files                        *
 *            ==================================                        *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Create and dump tfile; analyse cfile                              *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "landwx"

#include "sdkfiles.h"

/** NB: TO BE SURE THAT ALL DATA STRUCTURES AND MACROSES ARE THE SAME **/
#define SDKFILES_BUILDER
#include <wxtab/sxm_wxtab_internal.h>
#undef SDKFILES_BUILDER

enum {
    /** Defines t-file use data size in single block */
    WXTAB_BLOCK_USER_SIZE = sxm_tfile_bsize_static(WXTAB_TFILE_BLOCK_SIZE),
    /** Number of blocks for one state */
    WXTAB_BLOCKS_PER_STATE = (sizeof(WxTabDbState) + WXTAB_BLOCK_USER_SIZE - 1) / WXTAB_BLOCK_USER_SIZE,
    /** Calculating root block size */
    WXTAB_ROOT_BLOCK_COUNT = (sizeof(WxTabDbRoot) + WXTAB_TFILE_BLOCK_SIZE - 1) / WXTAB_TFILE_BLOCK_SIZE,
    /** Total number of blocks in TFile */
    WXTAB_BLOCKS_COUNT =
        (WXTAB_STATES_NUMBER_MAX + (sizeof(SXMTFileHeader) + WXTAB_TFILE_BLOCK_SIZE - 1) / WXTAB_TFILE_BLOCK_SIZE) +
        WXTAB_ROOT_BLOCK_COUNT * SXM_TFILE_TRANSACTION_MAX + 1,
    /** Maximum size of the line in psv files */
    WXTAB_PSV_LINE_SIZE_MAX = 256
};

STATIC_ASSERT(WXTAB_BLOCKS_PER_STATE == 1, state_must_use_one_block);

#ifdef SDKFILES_STANDALONE_BUILD

typedef struct
{
    int state;
    int locid;
    const char *name;
    double lon;
    double lat;
    const char *icao;
    double dist;
    SXM_TQL_BOOL ski;
    byte flags;
} WxTabRow;

SXMTQL_TABLES()
    SXMTQL_TABLE(locs)
        SXMTQL_COLUMN(state, INT, WxTabRow, state)
        SXMTQL_COLUMN(locid, INT, WxTabRow, locid)
        SXMTQL_COLUMN(ski, BOOL, WxTabRow, ski)
        SXMTQL_COLUMN(name, STR, WxTabRow, name)
        SXMTQL_COLUMN(lon, REAL, WxTabRow, lon)
        SXMTQL_COLUMN(lat, REAL, WxTabRow, lat)
        SXMTQL_COLUMN(icao, STR, WxTabRow, icao)
        SXMTQL_COLUMN(dist, REAL, WxTabRow, dist)
    SXMTQL_TABLE_END()
SXMTQL_TABLES_END()
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

#define WXTAB_BUFFER_SIZE (4000)

static int wxtab_save_state_data(SXMTFile *dbfile,
                                 SXMTFileChain **ppChain,
                                 const WxTabDbState *pStateData)
{
    int rc = sxm_tfile_write(dbfile, *ppChain, sxm_tfile_chain_count(*ppChain), pStateData);
    if (rc != sxm_tfile_chain_count(*ppChain))
    {
        WARN_SDK("Failed to write data for state");
        rc = SXM_E_PIPE;
    }
    else
    {
        rc = SXM_E_OK;
    }

    sxm_tfile_chain_free(*ppChain);
    *ppChain = NULL;

    return rc;
}

static int wxtab_build_locations(SXMTFile *pDbFile, SxmCsvParser *pCsv)
{
    int rc = SXM_E_OK;
    SXMTFileChain *pChain = NULL;
    WxTabDbState *pStateData = NULL;

    switch (0) { default: {

        int istate, ilocid, iski, ilat, ilon, idistance, iname, iicao;
        int state, locid;
        int prevState = -1;
        const char *pText;
        char skiFlag;
        WxTabDbRoot *pRoot;

        /* Read fields indexes */

        istate = sxm_csv_index(pCsv, "STATE");
        if (istate < 0)
        {
            WARN_SDK("Column 'STATE' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ilocid = sxm_csv_index(pCsv, "ID");
        if (ilocid < 0)
        {
            WARN_SDK("Column 'ID' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iski = sxm_csv_index(pCsv, "SKIFLAG");
        if (iski < 0)
        {
            WARN_SDK("Column 'SKIFLAG' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ilat = sxm_csv_index(pCsv, "LAT");
        if (ilat < 0)
        {
            WARN_SDK("Column 'LAT' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        ilon = sxm_csv_index(pCsv, "LON");
        if (ilon < 0)
        {
            WARN_SDK("Column 'LON' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        idistance = sxm_csv_index(pCsv, "DIST");
        if (idistance < 0)
        {
            WARN_SDK("Column 'DIST' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iname = sxm_csv_index(pCsv, "NAME");
        if (iname < 0)
        {
            WARN_SDK("Column 'NAME' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        iicao = sxm_csv_index(pCsv, "ICAO");
        if (iicao < 0)
        {
            WARN_SDK("Column 'ICAO' is not found");
            rc = SXM_E_INVAL;
            break;
        }

        /* Get root data */
        pRoot = (WxTabDbRoot *)sxm_tfile_root(pDbFile);
        if (NULL == pRoot)
        {
            WARN_SDK("Failed to get root data");
            rc = SXM_E_ERROR;
            break;
        }

        /* Allocating space for state data */
        pStateData = (WxTabDbState *)sxe_calloc(1, sxm_tfile_bsize(pDbFile));
        if (pStateData == NULL)
        {
            WARN_SDK("Failed to allocate memory for state data");
            rc = SXM_E_NOMEM;
            break;
        }

        /* Reading the lines from PSV file in cycle */
        while (SXM_E_OK == rc)
        {
            rc = sxm_csv_next_line(pCsv);
            if (SXM_E_OK != rc)
            {
                if (SXM_E_NOENT == rc)
                {
                    rc = SXM_E_OK;
                }

                break;
            }

            /* Read and verify STATE */
            rc = sxm_csv_get_int_val(pCsv, (uint)istate, &state);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get STATE. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            if (!IS_IN_RANGE(state, 1, WXTAB_STATES_NUMBER_MAX))
            {
                WARN_SDK("Unsupported STATE: %d. Line: %u",
                          state, sxm_csv_current_line(pCsv));
                continue;
            }

            /* Read and verify ID */
            rc = sxm_csv_get_int_val(pCsv, (uint)ilocid, &locid);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get ID. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            if (!IS_IN_RANGE(locid, 0, WXTAB_LOCATIONS_NUMBER_MAX - 1))
            {
                WARN_SDK("Unsupported ID: %d. Line: %u",
                          locid, sxm_csv_current_line(pCsv));
                continue;
            }

            /* Read and verify SKIFLAG */
            rc = sxm_csv_get_char_val(pCsv, (uint)iski, &skiFlag);
            if (SXM_E_OK != rc)
            {
                if (SXM_E_NOENT == rc)
                {
                    skiFlag = '\0';
                    rc = SXM_E_OK;
                }
                else
                {
                    WARN_SDK("Failed to get SKIFLAG. Line: %u",
                              sxm_csv_current_line(pCsv));
                    break;
                }
            }
            else if ('S' != skiFlag)
            {
                WARN_SDK("Unsupported SKIFLAG: '%c'. Line: %u",
                          skiFlag, sxm_csv_current_line(pCsv));
                continue;
            }

            if (state != prevState)
            {
                if (prevState != -1)
                {
                    /* Reserving block in t-file to write */
                    rc = sxm_tfile_alloc(pDbFile, WXTAB_BLOCKS_PER_STATE, &pChain);
                    if (rc != SXM_E_OK)
                    {
                        WARN_SDK("Failed to allocate blocks (%s)", sxm_sdk_format_result(rc));
                        break;
                    }

                    pRoot->sblocks[prevState] = sxm_tfile_chain_start(pChain);

                    rc = wxtab_save_state_data(pDbFile, &pChain, pStateData);
                    if (rc != SXM_E_OK)
                    {
                        break;
                    }

                    memset(pStateData, 0, sxm_tfile_bsize(pDbFile));
                }

                prevState = state;
            }

            /* Raising valid flag for this location */
            pStateData->locs[locid].flags |= (1 << WXTAB_LOCATION_FLAG_VALID);

            /* Setting distance flag since distance to ICAO always presents in
               baseline file */
            pStateData->locs[locid].flags |= (1 << WXTAB_LOCATION_FLAG_DISTANCE);

            /* Checking if ski flag should be set */
            if ('S' == skiFlag)
            {
                pStateData->locs[locid].flags |= (1 << WXTAB_LOCATION_FLAG_SKI);
            }

            /* Read LON */
            rc = sxm_csv_get_fix_val(pCsv, (uint)ilon,
                                     &pStateData->locs[locid].lon);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get LON. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            /* Read LAT */
            rc = sxm_csv_get_fix_val(pCsv, (uint)ilat,
                                     &pStateData->locs[locid].lat);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get LAT. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            /* Read DIST */
            rc = sxm_csv_get_fix_val(pCsv, (uint)idistance,
                                     &pStateData->locs[locid].icao_dist);
            if (SXM_E_OK != rc)
            {
                WARN_SDK("Failed to get DIST. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            pText = sxm_csv_str_val(pCsv, (uint)iname, NULL);
            if (NULL != pText)
            {
                strncpy(pStateData->locs[locid].name, pText,
                        SXM_WXTAB_LOCATION_NAME_SIZE_MAX - 1);
                pStateData->locs[locid].name[SXM_WXTAB_LOCATION_NAME_SIZE_MAX - 1] = '\0';

                if (strlen(pText) >= SXM_WXTAB_LOCATION_NAME_SIZE_MAX)
                {
                    string_limit_warning("NAME", pText,
                        SXM_WXTAB_LOCATION_NAME_SIZE_MAX,
                        pStateData->locs[locid].name,
                        sxm_csv_current_line(pCsv));
                }
            }

            pText = sxm_csv_str_val(pCsv, (uint)iicao, NULL);
            if (NULL != pText)
            {
                strncpy(pStateData->locs[locid].icao, pText,
                        SXM_WXTAB_LOCATION_ICAO_SIZE_MAX - 1);
                pStateData->locs[locid].icao[SXM_WXTAB_LOCATION_ICAO_SIZE_MAX - 1] = '\0';

                if (strlen(pText) >= SXM_WXTAB_LOCATION_ICAO_SIZE_MAX)
                {
                    string_limit_warning("ICAO", pText,
                        SXM_WXTAB_LOCATION_ICAO_SIZE_MAX,
                        pStateData->locs[locid].icao,
                        sxm_csv_current_line(pCsv));
                }
            }
        }

        /* Saving the last state */
        if ((SXM_E_OK == rc) && (prevState > 0))
        {
            /* Reserving block in t-file to write */
            rc = sxm_tfile_alloc(pDbFile, WXTAB_BLOCKS_PER_STATE, &pChain);
            if (rc != SXM_E_OK)
            {
                WARN_SDK("Failed to allocate blocks (%s)", sxm_sdk_format_result(rc));
                break;
            }

            pRoot->sblocks[prevState] = sxm_tfile_chain_start(pChain);

            rc = wxtab_save_state_data(pDbFile, &pChain, pStateData);
        }
    }} /* switch (0) { default: { */

    if (NULL != pChain)
    {
        sxm_tfile_chain_free(pChain);
    }

    if (NULL != pStateData)
    {
        sxe_free(pStateData);
    }

    return rc;
}

static int wxtab_files_input_callback(const SXMFilesInputProps *pProps,
                                      const SXMFilesInputRecord *pRecord,
                                      void *pUserData)
{
    int rc = SXM_E_OK;
    SxmCsvParser *pPsvParser = NULL;
    SXMTFile *pDbFile = (SXMTFile*)pUserData;

    UNUSED_VAR(pProps);

    rc = sdkfiles_create_buffer_psv_parser(pRecord, '|',
                                  WXTAB_PSV_LINE_SIZE_MAX,
                                  &pPsvParser);
    if (SXM_E_OK == rc)
    {
        rc = wxtab_build_locations(pDbFile, pPsvParser);

        sxm_csv_delete(pPsvParser);
    }

    return rc;
}

int wxtab_build(const SXMFilesInput *pFilesInput, SXMMakePathCallback_t makePath,
    int version)
{
    int rc = SXM_E_OK;
    SXMTFile *dbfile = NULL;

    switch (0) { default: {

        SXMTFileStat st;

        dbfile = sxm_tfile_create(WXTAB_SERVICE_DB_FILE_TYPE,
                                  WXTAB_SERVICE_NAME,
                                  WXTAB_SERVICE_DB_NAME,
                                  WXTAB_SERVICE_NAME,
                                  WXTAB_TFILE_SCHEMA_VERSION,
                                  SXM_TFILE_VERSION,
                                  WXTAB_ROOT_BLOCK_COUNT * WXTAB_TFILE_BLOCK_SIZE,
                                  WXTAB_BLOCKS_COUNT,
                                  WXTAB_TFILE_BLOCK_SIZE, makePath, &rc);
        if (dbfile == NULL)
        {
            WARN_SDK("Failed to create DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_start(dbfile);
        if (rc != SXM_E_OK)
        {
            WARN_SDK("Failed to start DB transaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Enumarate psv files */
        rc = sxm_files_input_enumerate(pFilesInput, "psv",
                                       wxtab_files_input_callback,
                                       dbfile);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Input files enumeration failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* If version has not been set, lets put it to 0 */
        if (version == -1)
        {
            version = 0;
        }

        DEBUG_SDK("Database version %d", version);

        /* Set the DB version to initial/never updated value */
        rc = sxm_tfile_update_version(dbfile, (uint)version);
        if (rc != SXM_E_OK)
        {
            WARN_SDK("Failed to update DB version (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_commit(dbfile);
        if (rc != SXM_E_OK)
        {
            WARN_SDK("Failed to commit DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(dbfile, &st);
        if (rc != SXM_E_OK)
        {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(WXTAB_SERVICE_NAME, st);

    }} /* switch (0) { default: { */

    if (dbfile != NULL)
    {
        sxm_tfile_close(dbfile);
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  wxtab_ver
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
void wxtab_ver(const char *pSource, BOOL isArchive, void *pUserData) {
    const char *start;
    int *pVersion = (int *)pUserData;
    const char *pFileName = sdkfiles_get_file_name_pointer(pSource);

    UNUSED_VAR(isArchive);

    start = strpbrk(pFileName, "0123456789");
    if (NULL != start) {
        *pVersion = atoi(start);
    }

    return;
}

#ifdef SDKFILES_STANDALONE_BUILD

void wxtab_check_tfile(const char *query, SXMMakePathCallback_t makePath) {
    int i, j, found, rc;
    WxTabDbState *state_data = NULL;
    SXMTqlStatement tql = NULL;
    SXMTFile *dbfile = NULL;
    WxTabDbRoot *root;

    switch (0) { default: {
        uint schema;
        SXMTFileStat st;

        if (query)
        {
            if (SXM_E_OK != sxm_tql_statement(&tql, SXMTQL_DEFAULT_INTERFACE,
                query, SXMTQL_SERVICE_TABLES))
            {
                WARN_SDK("failed to create statement for TQL query %s", query);
                break;
            }
            else if (!tql)
            {
                break;
            }
        }

        dbfile = sxm_tfile_open_cust(WXTAB_SERVICE_DB_FILE_TYPE,
                                     WXTAB_SERVICE_NAME,
                                     WXTAB_SERVICE_DB_NAME, "rb",
                                     WXTAB_SERVICE_NAME, &schema,
                                     makePath, &rc);
        if (dbfile == NULL)
        {
            WARN_SDK("Failed to open DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(dbfile, &st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(WXTAB_SERVICE_NAME, st);

        if (st.dschema != WXTAB_TFILE_SCHEMA_VERSION)
        {
            WARN_SDK("Unsupported schema version %u", st.dschema);
            break;
        }

        root = (WxTabDbRoot *)sxm_tfile_root(dbfile);
        if (!root)
        {
            WARN_SDK("Cannot get root");
            break;
        }

        // Allocating space for state data
        state_data = (WxTabDbState *)sxe_calloc(1, sxm_tfile_bsize(dbfile));
        if (state_data == NULL)
        {
            WARN_SDK("Failed to allocate memory for state data!!!");
            break;
        }

        for (i = 1; i <= WXTAB_STATES_NUMBER_MAX; i++)
        {
            if (!root->sblocks[i])
            {
                // no state data available, going to next
                continue;
            }

            rc = sxm_tfile_read(dbfile, (uint)root->sblocks[i], WXTAB_BLOCKS_PER_STATE, NULL, state_data);
            if (rc != WXTAB_BLOCKS_PER_STATE)
            {
                DEBUG_SDK("Read error happened in block %d, skipping", root->sblocks[i]);
                continue;
            }

            if (!tql)
                DEBUG_SDK("Checking location records for state %d...", i);
            // initializing number of found locations to 0
            found = 0;
            for (j = 0; j < WXTAB_LOCATIONS_NUMBER_MAX; j++)
            {
                if (state_data->locs[j].flags & 
                    (1 << WXTAB_LOCATION_FLAG_VALID))
                {
                    WxTabRow row;
                    row.state = i;
                    row.locid = j;
                    row.flags = state_data->locs[j].flags; 
                    row.ski = row.flags & (1 << WXTAB_LOCATION_FLAG_SKI) ?
                                    SXM_TQL_TRUE : SXM_TQL_FALSE;
                    row.name = state_data->locs[j].name;
                    row.lat = fix2float(state_data->locs[j].lat);
                    row.lon = fix2float(state_data->locs[j].lon);
                    row.icao = state_data->locs[j].icao;
                    row.dist = (row.flags & (1 << WXTAB_LOCATION_FLAG_DISTANCE)) ?
                        fix2float(state_data->locs[j].icao_dist) : 0.0f;

                    if (tql)
                    {
                        rc = sxm_tql_evaluate(tql, &row);
                        if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT))
                        {
                            WARN_SDK("failed to evaluate SQL statement (%d)", rc);
                            break;
                        }
                    }
                    else
                    {
                        if (found++ == 0)
                        {
                            // first time? lets put header then
                            DEBUG_SDK("+-----+---+------------------------------+"
                                       "-----+-------+----+------+");
                            DEBUG_SDK("|LOCID|SKI|             NAME             |"
                                      " LAT |  LON  |ICAO| DIST |");
                            DEBUG_SDK("+-----+---+------------------------------+"
                                      "-----+-------+----+------+");
                        }

                        DEBUG_SDK("|%4u |%3s|%-30.30s|%5.2f|%7.2f|%4s|",
                            row.locid, 
                            row.ski ? "Yes" : "No",
                            row.name,
                            row.lat,
                            row.lon,
                            row.icao);

                        // check if distance to ICAO presents in this location
                        if (row.flags & (1 << WXTAB_LOCATION_FLAG_DISTANCE))
                        {
                            DEBUG_SDK("%6.2f|", row.dist);
                        }
                        else
                        {
                            DEBUG_SDK("      |");
                        }
                    } 
                }
            }

            if (!tql)
            {
                if (found > 0)
                {
                    DEBUG_SDK("+-----+---+------------------------------+"
                              "-----+-------+----+------+");
                }

                DEBUG_SDK("Found %d locations\n", found);
            }
        }
    }}

    if (state_data != NULL)
    {
        sxe_free(state_data);
    }
    
    if (tql != NULL)
    {
        sxm_tql_statement_destroy(tql);
    }

    if (dbfile)
    {
        sxm_tfile_close(dbfile);
    }
}

void wxtab_check_cfile(SXMMakePathCallback_t makePath)
{
    SXMCFileRootBlock root;
    int rc;
    SXMCFile *cfile = sxm_cfile_open_ro(WXTAB_SERVICE_NAME,
        WXTAB_SERVICE_CFILE_NAME, makePath);
    if (cfile == NULL)
    {
        PLOG_SDK("Failed to open WxTab CFile");
        return;
    }

    switch (0) { default:
    {
        uint schema;
        char *buffer;
        size_t desc;

        rc = sxm_cfile_load_root(cfile, &root);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Failed to load WxTab CFile root block (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_cfile_check_format(&root, WXTAB_SERVICE_NAME, &schema);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Failed to check WxTab CFile format (%s)", sxm_sdk_format_result(rc));
            break;
        }

        if (schema != WXTAB_CFILE_SCHEMA_VERSION)
        {
            PLOG_SDK("Unsupported schema version %u (expected %u)", schema,
                WXTAB_CFILE_SCHEMA_VERSION);
            break;
        }

        buffer = sxe_malloc(WXTAB_BUFFER_SIZE);
        if (buffer == NULL)
        {
            PLOG_SDK("Cannot allocate buffer");
            break;
        }

        desc = sxm_cfile_describe(&root, WXTAB_BUFFER_SIZE, buffer);
        if (desc <= 0)
        {
            PLOG_SDK("Failed to get CFile description");
            sxe_free(buffer);
            break;
        }

        DEBUG_SDK("%s", buffer);
        sxe_free(buffer);
    }}

    sxm_cfile_close(cfile, NULL);

    return;
}

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
