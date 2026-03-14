/************************************************************************
 *                                                                      *
 *            Build and Analise the locations database                  *
 *            ========================================                  *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Create and dump stock symbols baseline and cycle file             *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "stocks"

#include <stdlib.h>
#include "sdkfiles.h"

/** NB: TO BE SURE THAT ALL DATA STRUCTURES AND MACROSES ARE THE SAME **/
#define SDKFILES_BUILDER
#include <stocks/sxm_stocks_internal.h>
#undef SDKFILES_BUILDER

/** Maximum size of the line in baseline csv file */
#define STOCKS_CSV_LINE_SIZE_MAX    32

/** Baseline file content separator symbol */
#define STOCKS_CSV_SEPARATOR (0x09)

/** Number of column with ID value within baseline file */
#define STOCKS_CSV_COL_ID (0)

/** Number of column with name withing baseline file */
#define STOCKS_CSV_COL_NAME (1)

typedef struct {
    int id;
    const char *name;
} StocksRow;

#ifdef SDKFILES_STANDALONE_BUILD

/** Stock T-File format
 * The T-File is a set of blocks where lay certain number of symbols referenced by 
 * index as offset.
 */
static SXMTqlStatement tql = NULL;

SXMTQL_TABLES()
    SXMTQL_TABLE(symbols)
        SXMTQL_COLUMN(id, INT, StocksRow, id)
        SXMTQL_COLUMN(name, STR, StocksRow, name)
    SXMTQL_TABLE_END()
SXMTQL_TABLES_END()

/*******************************************************************************
 *
 * Function    :  stocks_check_tfile
 *
 ********************************************************************************/
void stocks_check_tfile(const char *query, SXMMakePathCallback_t makePath)
{
    int blockId = -1;
    const char *block = NULL;
    char name[SXM_STOCK_SYMBOL_NAME_LEN_MAX + 1];
    StocksRow row;
    size_t counter = 0;
    int rc;
    SXMTFile *tFile = NULL;
    uint schema;

    switch (0) { default: {
        const StocksDBRoot *dbRoot;
        SXMTFileStat st;

        if (query) {
            if (SXM_E_OK != sxm_tql_statement(&tql, SXMTQL_DEFAULT_INTERFACE,
                query, SXMTQL_SERVICE_TABLES)) {
                    WARN_SDK("Failed to create statement for TQL query %s", query);
                    break;
            }
            else if (!tql) {
                break;
            }
        }

        // Open the file
        tFile = sxm_tfile_open_cust(STOCKS_DB_FILE_TYPE,
                                    STOCKS_SERVICE_NAME,
                                    STOCKS_DB_NAME, "rb",
                                    STOCKS_SERVICE_NAME,
                                    &schema, makePath, &rc);
        if (NULL == tFile) {
            WARN_SDK("failed to open DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        // Check schema
        rc = sxm_tfile_stat(tFile, &st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to get statistics (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(STOCKS_SERVICE_NAME, st);

        if (st.dschema != STOCKS_TFILE_SCHEMA_VERSION) {
            WARN_SDK("Unsupported schema version %u", st.dschema);
            break;
        }

        // Get root data
        dbRoot = (const StocksDBRoot *)sxm_tfile_root(tFile);
        if (!dbRoot) {
            WARN_SDK("Failed to get root data");
            break;
        }

        if (!tql) {
            uint idx;
            DEBUG_SDK("Versions: data version %u\n\tSchema version %u\n",
                st.dversion, st.dschema);

            // Show the provider data
            DEBUG_SDK("\nData Provider:\n"
                "\tSeqID: %d\n"
                "\tSize : %d\n"
                "\tText : '%s'\n"
                "\n",
                (int)dbRoot->provider.seq, (int)dbRoot->provider.size,
                dbRoot->provider.text);

            DEBUG_SDK("Symbol Deltas Guardian, where used %d of %d =>",
                (int)dbRoot->guardian.count, (int)ARRAY_SIZE(dbRoot->guardian.crcs));
            for (idx = 0; idx < ARRAY_SIZE(dbRoot->guardian.crcs); ++idx) {
                if (idx && !(idx % 4)) {
                    DEBUG_SDK("");
                }
                DEBUG_SDK("%08X ", dbRoot->guardian.crcs[idx]);
            }
            DEBUG_SDK("\n");

            DEBUG_SDK("Symbol Groups:");
            for (idx = 0; idx < (sizeof(dbRoot->groups) / sizeof(*dbRoot->groups)); ++idx) {
                size_t symIter;
                const StocksDBGroup *gr = &dbRoot->groups[idx];
                uint maxId = (idx + 1) * STOCKS_TFILE_SYMBOLS_PER_BLOCK - 1;
                if (maxId >= STOCK_SYMBOLS_COUNT_MAX) {
                    maxId = STOCK_SYMBOLS_COUNT_MAX - 1;
                }
                DEBUG_SDK("\t Group #%03u [%5d : %5u, LEN [%d : %d], BLK %03d] = ",
                    idx, idx * STOCKS_TFILE_SYMBOLS_PER_BLOCK, maxId,
                    (int)gr->minLen, (int)gr->maxLen, (int)gr->blockId);
                for (symIter = STOCKS_TFILE_DISP_FIRST; symIter <= STOCKS_TFILE_DISP_LAST; ++symIter) {
                    if (STOCKS_TFILE_GROUP_GET(gr, symIter)) {
                        DEBUG_SDK("'%c' ", (char)symIter);
                    }
                }
                DEBUG_SDK("");
            }
            DEBUG_SDK("");
        }

        // Looking through all symbols and count them.
        for (row.id = 0; row.id < STOCK_SYMBOLS_COUNT_MAX; ++row.id) {
            if (STOCKS_TFILE_BIT_GET(dbRoot->mask, row.id)) {
                const char *symbol;
                // Calculate the group for the symbols
                int idx = STOCKS_TFILE_SYMBOL_GROUP_BY_ID(row.id);
                if ((blockId != idx)) {
                    if (block) {
                        sxe_free((void*)block);
                    }
                    block = (const char *)sxm_tfile_alloc_and_read(tFile,
                                            dbRoot->groups[idx].blockId, 1, NULL, &rc);
                    if (!block) {
                        WARN_SDK("Failed to read block for group %d [%d]",
                            (int)dbRoot->groups[idx].blockId, rc);
                        break;
                    }
                    blockId = idx;
                }

                // Get the symbol's content address
                symbol = block + STOCKS_TFILE_SYMBOL_OFFSET_BY_ID(row.id);
                memcpy(name, symbol + 1, (byte)*symbol);
                name[(int)(*symbol)] = '\0';
                row.name = &name[0];
                if (tql) {
                    rc = sxm_tql_evaluate(tql, &row);
                    if ((rc!= SXM_E_OK) && (rc != SXM_E_NOENT)) {
                       WARN_SDK("Failed to evaluate TQL");
                       break;
                    }
                }
                ++counter;
            }
        }

    }}

    // Clean up any memory blocks allocated for the
    if (!tql) {
        DEBUG_SDK("There are %d symbol(s)", (int)counter);
    }
    if (block) {
        sxe_free((void*)block);
        block = NULL;
    }
    if (tFile) {
        sxm_tfile_close(tFile);
        tFile = NULL;
    }
    if (tql) {
        sxm_tql_statement_destroy(tql);
        tql = NULL;
    }
}

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

static int stocks_build_symbols(SXMTFile *pDbFile, void *pData, 
    size_t tDataSize) {
    int rc = SXM_E_OK;
    uint idx;
    SXMTFileChain* chains[STOCKS_TFILE_SYMBOLS_BLOCKS];
    char *blocks[STOCKS_TFILE_SYMBOLS_BLOCKS];
    SxmCsvParser *pCsv = NULL;

    memset(chains, 0, sizeof(chains));
    memset(blocks, 0, sizeof(blocks));

    switch (0) { default: {
        char *symbolContent;
        StocksDBRoot *pDbRoot;
        uint symCount = 0;

        rc = sxm_csv_buffer_new(pData, tDataSize,
            STOCKS_CSV_LINE_SIZE_MAX,
            SXM_CSV_OPTION_NO_HEADER,
            STOCKS_CSV_SEPARATOR, &pCsv);
        if (SXM_E_OK != rc) {
            PLOG_SDK("CSV parser creation failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        pDbRoot = (StocksDBRoot *)sxm_tfile_root(pDbFile);
        if (NULL == pDbRoot) {
            WARN_SDK("Failed to get root address");
            rc = SXM_E_ERROR;
            break;
        }

        /* Reading baseline file */
        while (SXM_E_OK == rc) {

            int intValue;
            const char *pName;
            size_t nameLen;

            rc = sxm_csv_next_line(pCsv);
            if (SXM_E_OK != rc) {
                if (SXM_E_NOENT == rc) {
                    rc = SXM_E_OK;
                }
                break;
            }

            /* Read and verify ID */
            rc = sxm_csv_get_int_val(pCsv, STOCKS_CSV_COL_ID, &intValue);
            if (SXM_E_OK != rc) {
                WARN_SDK("Failed to get ID. Line: %u",
                          sxm_csv_current_line(pCsv));
                break;
            }

            if (!IS_IN_RANGE(intValue, 0, STOCK_SYMBOLS_COUNT_MAX - 1)) {
                WARN_SDK("Stocks symbol index %d is out of range. Line: %u",
                          intValue, sxm_csv_current_line(pCsv));
                continue;
            }

            /* Read and verify VALUE */
            pName = sxm_csv_str_val(pCsv, STOCKS_CSV_COL_NAME, &rc);
            if (SXM_E_OK != rc) {
                WARN_SDK("Failed to get VALUE. Line: %u",
                          sxm_csv_current_line(pCsv));
                continue;
            }

            nameLen = strlen(pName);
            if (nameLen > SXM_STOCK_SYMBOL_NAME_LEN_MAX) {
                WARN_SDK("Stocks symbol #%d name '%s' too long (%u > %u)."
                          " Line: %u", intValue, pName,
                          nameLen, SXM_STOCK_SYMBOL_NAME_LEN_MAX,
                          sxm_csv_current_line(pCsv));
                continue;
            }

            // Calculate the group for the symbols
            idx = STOCKS_TFILE_SYMBOL_GROUP_BY_ID(intValue);
            if (!blocks[idx]) {
                SXMTFileChain *chain;
                rc = sxm_tfile_alloc(pDbFile, 1, &chain);
                if (rc != SXM_E_OK) {
                    WARN_SDK("Failed to allocate block for group %u [%d]", idx, rc);
                    break;
                }
                DEBUG_SDK("Allocated block for group #%u", idx);
                pDbRoot->groups[idx].blockId = sxm_tfile_chain_start(chain);
                chains[idx] = chain;
                blocks[idx] = (char*)sxe_calloc(1, sxm_tfile_bsize(pDbFile));
                if (NULL == blocks[idx]) {
                    WARN_SDK("Failed to allocate memory for the block #%u content", idx);
                    rc = SXM_E_NOMEM;
                    break;
                }
                pDbRoot->groups[idx].minLen = pDbRoot->groups[idx].maxLen = (byte)nameLen;
            }
            else {
                /* Set minimum value */
                if (nameLen < (size_t)pDbRoot->groups[idx].minLen) {
                    pDbRoot->groups[idx].minLen = (byte)nameLen;
                }
                /* Set maximum value */
                if (nameLen >(size_t)pDbRoot->groups[idx].maxLen) {
                    pDbRoot->groups[idx].maxLen = (byte)nameLen;
                }
            }

            /* Update symbol's content inside the block's memory */
            symbolContent = blocks[idx] + STOCKS_TFILE_SYMBOL_OFFSET_BY_ID(intValue);
            *symbolContent = (char)nameLen;
            memcpy(symbolContent + 1, pName, nameLen);
            if (STOCKS_TFILE_ISVALID(pName[0])) {
                /* Update the first letter of symbol's name within the group */
                STOCKS_TFILE_GROUP_SET(&pDbRoot->groups[idx], pName[0]);
            }

            /* Update the mask for symbol existence by ID */
            STOCKS_TFILE_BIT_SET(pDbRoot->mask, intValue);

            ++symCount; /* Just count */
        }

        DEBUG_SDK("    Loaded %u symbol(s)", symCount);

        /* Write all allocated block to the file */
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to generate DB, aborting (%s)", sxm_sdk_format_result(rc));
            break;
        }

        for (idx = 0; idx < ARRAY_SIZE(blocks); ++idx) {
            if (blocks[idx] != NULL) {
                rc = sxm_tfile_write(pDbFile, chains[idx],
                    sxm_tfile_chain_count(chains[idx]), blocks[idx]);
                if (rc != sxm_tfile_chain_count(chains[idx])) {
                    WARN_SDK("Failed to write block %d",
                        (int)pDbRoot->groups[idx].blockId);
                    rc = SXM_E_PIPE;
                    break;
                }
                else {
                    DEBUG_SDK("Written block #%u", idx);
                    rc = SXM_E_OK;
                }
            }
        }

    }} /* switch (0) { default: { */

    /* Clean up temp memory blocks */
    for (idx = 0; idx < ARRAY_SIZE(blocks); ++idx) {
        if (NULL != blocks[idx]) {
            sxe_free(blocks[idx]);
            blocks[idx] = NULL;
        }
        sxm_tfile_chain_free(chains[idx]);
        chains[idx] = NULL;
    }

    if (pCsv != NULL) {
        sxm_csv_delete(pCsv);
    }

    return rc;
}

/*******************************************************************************
 *
 * Function    :  stocks_build
 *
 ********************************************************************************/
int stocks_build(const SXMFilesInput *pFilesInput, SXMMakePathCallback_t makePath,
    int version)
{
    int rc;
    SXMTFile *tFile = NULL;
    void *pFileBuffer = NULL;
    size_t tSize;

    UNUSED_VAR(version);

    switch (0) { default: {

        SXMTFileStat st;

        tFile = sxm_tfile_create(STOCKS_DB_FILE_TYPE,
                                 STOCKS_SERVICE_NAME,
                                 STOCKS_DB_NAME,
                                 STOCKS_SERVICE_NAME,
                                 STOCKS_TFILE_SCHEMA_VERSION,
                                 SXM_TFILE_VERSION,
                                 STOCKS_TFILE_ROOT_BLOCKS_COUNT * STOCKS_TFILE_BLOCK_SIZE,
                                 STOCKS_TFILE_BLOCKS_COUNT,
                                 STOCKS_TFILE_BLOCK_SIZE, makePath, &rc);
        if (NULL == tFile) {
            WARN_SDK("Failed to create DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Start transaction */
        rc = sxm_tfile_start(tFile);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to start DB transaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Enumerate files */
        rc = sxm_files_input_find_alloc_and_read(pFilesInput,
            "stocks.txt", &pFileBuffer, &tSize);
        if (SXM_E_OK != rc) {
            PLOG_SDK("Failed to read baseline file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = stocks_build_symbols(tFile, pFileBuffer, tSize);
        if (SXM_E_OK != rc) {
            PLOG_SDK("Failed to build symbols (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* No real content version, thus use 0 */
        rc = sxm_tfile_update_version(tFile, 0);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to update DB version (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_commit(tFile);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to commit DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(tFile, &st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(STOCKS_SERVICE_NAME, st);

    }} /* switch (0) { default: { */

    if (NULL != pFileBuffer) {
        sxe_free(pFileBuffer);
    }

    if (NULL != tFile) {
        sxm_tfile_close(tFile);
    }

    if (rc != SXM_E_OK) {
        sxm_file_remove_cust(STOCKS_DB_FILE_TYPE,
                             STOCKS_SERVICE_NAME,
                             STOCKS_DB_NAME,
                             makePath);
    }

    return rc;
}
