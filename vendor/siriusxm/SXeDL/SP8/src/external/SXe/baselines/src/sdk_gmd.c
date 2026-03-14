/************************************************************************
 *                                                                      *
 *            Analyse the GMD cycle file                                *
 *            ==========================                                *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "gmd"

#include <sxm_build.h>

#if (SXM_USE_GMD)
#include <ctype.h>
#include "sdkfiles.h"
#define SDKFILES_BUILDER
#include <gmd/sxm_gmd_internal.h>
#undef SDKFILES_BUILDER

#define GMD_FILE_SUFFIX "csv"

#define GMD_FILE_LINE_SIZE_MAX (512)
#define GMD_STRING_BUFFER_SIZE (512)

/* common metadata csv files definitions */
#define GMD_METADATA_VERSION_COLUMN (2U)
#define GMD_METADATA_COUNT_COLUMN (3U)
#define GMD_METADATA_HEADER_LINES_BEFORE (6)
#define GMD_METADATA_HEADER_LINES_AFTER (3)

/* teamids.csv file definitions */
#define GMD_TEAM_COLUMN_ID (2U)
#define GMD_TEAM_COLUMN_ABBREV (3U)
#define GMD_TEAM_COLUMN_NAME (4U)
#define GMD_TEAM_COLUMN_NICK (5U)
#define GMD_TEAM_COLUMN_LL (6U)
#define GMD_TEAM_COLUMN_TR (7U)

/* leagueids.csv file definitions */
#define GMD_LEAGUE_COLUMN_ID (2U)
#define GMD_LEAGUE_COLUMN_SN (3U)
#define GMD_LEAGUE_COLUMN_LN (4U)
#define GMD_LEAGUE_COLUMN_TYPE (5U)
#define GMD_LEAGUE_COLUMN_SF_ENABLED (6U)
#define GMD_LEAGUE_COLUMN_SF_TIERS (7U)

 /* trafficids.csv file definitions */
#define GMD_TRAFFIC_COLUMN_ID (2U)
#define GMD_TRAFFIC_COLUMN_ABBREV (3U)
#define GMD_TRAFFIC_COLUMN_NAME (4U)

 /* change log.csv file definitions */
#define GMD_LOG_HEADER_LINES (4)
#define GMD_LOG_COLUMN_VER (1)
#define GMD_LOG_VERSION_LENGTH (7)

 /* separator inside metadata csv files */
#define GMD_BASELINE_SEPARATOR      (',')

 /* metadata input file names */
#define GMD_BASELINE_TEAMS_NAME   "teamids"
#define GMD_BASELINE_TRAFFIC_NAME "trafficids"
#define GMD_BASELINE_LEAGUES_NAME "leagueids"
#define GMD_BASELINE_LOG_NAME "change log"

#define GMD_FILE_SEPARATOR (',')

 /* known input file types */
typedef enum {
    GMD_FILE_TYPE_TEAMS = 0,
    GMD_FILE_TYPE_TRAFFIC,
    GMD_FILE_TYPE_LEAGUES,
    GMD_FILE_TYPE_LOG,
    GMD_FILE_TYPE_INVALID
} GmdFileType;


enum {
    /** \name General
     * @{
     */
    /** @} */
    /** \name Metadata
    * @{
    */
    GMD_TEAM_ID_MIN = 1,
    GMD_TEAM_ID_MAX = 1023,

    GMD_LEAGUE_ID_MIN = 0,
    GMD_LEAGUE_ID_MAX = 127,

    GMD_TIER_VALUE_MIN = 0,
    GMD_TIER_VALUE_MAX = 3,

    GMD_SF_ENABLED_VALUE_MIN = 0,
    GMD_SF_ENABLED_VALUE_MAX = 1,

    GMD_TRAFFIC_WEATHER_ID_MIN = 0,
    GMD_TRAFFIC_WEATHER_ID_MAX = 127
    /** @} */
};

/*************************/
/* T-File                */
/*************************/
// COUNTS
enum {
    GMD_DB_BLOCK_SIZE = (1024),
    GMD_MARKETS_MAX = (32),
    GMD_LEAGUES_MAX = (32),
    GMD_TEAMS_MAX = (1024),
    GMD_DB_USER_BLOCK_SIZE = sxm_tfile_bsize_static(GMD_DB_BLOCK_SIZE),
    GMD_MARKETS_BLOCKS_COUNT = ((sizeof(SXMTraffic) * GMD_MARKETS_MAX + \
        GMD_DB_USER_BLOCK_SIZE - 1) / GMD_DB_USER_BLOCK_SIZE),
    GMD_TEAMS_BLOCKS_COUNT = ((sizeof(SXMTeam) * GMD_TEAMS_MAX + \
        GMD_DB_USER_BLOCK_SIZE - 1) / GMD_DB_USER_BLOCK_SIZE),
    GMD_LEAGUES_BLOCKS_COUNT = ((sizeof(SXMLeague) * GMD_LEAGUES_MAX + \
        GMD_DB_USER_BLOCK_SIZE - 1) / GMD_DB_USER_BLOCK_SIZE),
    GMD_ROOT_BLOCKS_COUNT = (sizeof(GMDRootHeader) + GMD_DB_BLOCK_SIZE - 1) / GMD_DB_BLOCK_SIZE,
    GMD_ROOT_SIZE = GMD_ROOT_BLOCKS_COUNT * GMD_DB_BLOCK_SIZE,
    /** Data start block calculated as header (which is 8 kB) + 2 root blocks */
    GMD_DATA_START_BLOCK = 
        (sizeof(SXMTFileHeader) + GMD_DB_BLOCK_SIZE - 1) / GMD_DB_BLOCK_SIZE + SXM_TFILE_TRANSACTION_MAX * GMD_ROOT_BLOCKS_COUNT,
    GMD_DB_NUM_BLOCKS_MAX = 
        GMD_DATA_START_BLOCK + GMD_MARKETS_BLOCKS_COUNT + GMD_TEAMS_BLOCKS_COUNT + GMD_LEAGUES_BLOCKS_COUNT
};


/* This structure contain items provided in file handling callback */
typedef struct {
    SXMTFile *dbfile;       /* TFile struct pointer */
    GMDMetadataMap *pMap;   /* Pointer to metadata map */
    int version;
} GMDUserData;

#ifdef SDKFILES_STANDALONE_BUILD

// TQL related definitions
// =======================

typedef struct {
    byte id;
    const char *abbr;
    const char *full;
} TqlGmdTrafficRow;

typedef struct {
    int id;
    const char *sn;
    const char *ln;
    const char *lt;
    char sfe;
    char sft;
} TqlGmdLeagueRow;

typedef struct {
    int id;
    const char *sn;
    const char *mn;
    const char *ln;
    char cnt;
    const char *sports;
    const char *tiers;
} TqlGmdTeamRow;

SXMTQL_TABLES()
    SXMTQL_TABLE(markets)
        SXMTQL_COLUMN(id, INT, TqlGmdTrafficRow, id)
        SXMTQL_COLUMN(abbr, STR, TqlGmdTrafficRow, abbr)
        SXMTQL_COLUMN(full, STR, TqlGmdTrafficRow, full)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(leagues)
        SXMTQL_COLUMN(id, INT, TqlGmdLeagueRow, id)
        SXMTQL_COLUMN(sn, STR, TqlGmdLeagueRow, sn)
        SXMTQL_COLUMN(ln, STR, TqlGmdLeagueRow, ln)
        SXMTQL_COLUMN(lt, STR, TqlGmdLeagueRow, lt)
        SXMTQL_COLUMN(sfe, BOOL, TqlGmdLeagueRow, sfe)
        SXMTQL_COLUMN(sft, INT, TqlGmdLeagueRow, sft)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(teams)
        SXMTQL_COLUMN(id, INT, TqlGmdTeamRow, id)
        SXMTQL_COLUMN(sn, STR, TqlGmdTeamRow, sn)
        SXMTQL_COLUMN(mn, STR, TqlGmdTeamRow, mn)
        SXMTQL_COLUMN(ln, STR, TqlGmdTeamRow, ln)
        SXMTQL_COLUMN(cnt, INT, TqlGmdTeamRow, cnt)
        SXMTQL_COLUMN(sports, BLOB, TqlGmdTeamRow, sports)
        SXMTQL_COLUMN(tiers, BLOB, TqlGmdTeamRow, tiers)
    SXMTQL_TABLE_END()
SXMTQL_TABLES_END()

#define TQL_TRAFFIC_ROW_ASSIGN(_pStruct, _pTqlRow) \
    (_pTqlRow)->id = (_pStruct)->id; \
    (_pTqlRow)->abbr = (_pStruct)->abbr; \
    (_pTqlRow)->full = (_pStruct)->full;

#define TQL_LEAGUE_ROW_ASSIGN(_pStruct, _pTqlRow) \
    (_pTqlRow)->id = (_pStruct)->id; \
    (_pTqlRow)->sn = (_pStruct)->sn; \
    (_pTqlRow)->ln = (_pStruct)->ln; \
    (_pTqlRow)->lt = (_pStruct)->lt; \
    (_pTqlRow)->sfe = (_pStruct)->sfe; \
    (_pTqlRow)->sft = (_pStruct)->sft;

#define TQL_TEAM_ROW_ASSIGN(_pStruct, _pTqlRow) \
    (_pTqlRow)->id = (_pStruct)->id; \
    (_pTqlRow)->sn = (_pStruct)->sn; \
    (_pTqlRow)->mn = (_pStruct)->mn; \
    (_pTqlRow)->ln = (_pStruct)->ln; \
    (_pTqlRow)->cnt = (_pStruct)->cnt; \
    (_pTqlRow)->sports = (_pStruct)->sports; \
    (_pTqlRow)->tiers = (_pStruct)->tiers;

// Builder/Checker implementation
// ==============================

static void gmd_show_def(const WbmdDefTable *def) {
    uint idx;
    DEBUG_SDK("tdver %3u, ttime %5u, lbno %3u", (uint)def->tdver, (uint)def->ttime, (uint)def->lbno);
    for (idx = 0U; idx < def->lbno; ++idx) {
        const TdsLabel *lbl = &def->label[idx];
        DEBUG_SDK("[%3u] valid %u, lbid %3u, lbtype %3u, dtype %3u, lbsize %5u, lensize %3u, arraymax %5u, extcnt %5u",
            idx, lbl->valid, (uint)lbl->lbid, (uint)lbl->lbtype, (uint)lbl->dtype, (uint)lbl->lbsize,
            (uint)lbl->lensize, (uint)lbl->arraymax, (uint)lbl->extcnt);
    }
    return;
}

static void gmd_show_leagues(const gmdLeagueStruct *l) {
    int i;

    DEBUG_SDK("Version = %d", l->header.version);
    for  (i = 0; i < l->header.entcnt; i++) {
        DEBUG_SDK("    [%u]    %d   '%s'   '%s'", i, 
                                                 l->gmdLeague[i].id, 
                                                 l->gmdLeague[i].sn, 
                                                 l->gmdLeague[i].ln);
    }
    return;
}

static void gmd_show_teams(const gmdTeamStruct *t) {
    int i;

    DEBUG_SDK("Version = %d", t->header.version);
    for  (i = 0; i < t->header.entcnt; i++) {
        DEBUG_SDK("    [%3u]    %3d   %p '%s'   '%s'    '%s'", i, t->gmdTeam[i].id, 
                                                                 t->gmdTeam[i].sports,
                                                                 t->gmdTeam[i].sn, 
                                                                 t->gmdTeam[i].mn, 
                                                                 t->gmdTeam[i].ln);
    }
    return;
}

static void gmd_show_traffic(const gmdTrafficStruct *u) {
    int i;

    DEBUG_SDK("Version = %d", u->header.version);
    for  (i = 0; i < u->header.entcnt; i++) {
        DEBUG_SDK("    [%3u]    %3d   '%s'   '%s'", i, u->gmdTraffic[i].id, 
                                                      u->gmdTraffic[i].abbr, 
                                                      u->gmdTraffic[i].full);
    }
    return;
}

static void gmd_show_presets(const gmdPresetStruct *p) {
    int i;
    int j;

    DEBUG_SDK("Version = %d", p->header.version);
    for  (i = 0; i < p->header.entcnt; i++) {
        DEBUG_SDK("    [%3u]    %3d   o=%d s=%d p=%d", i, p->gmdPreset[i].id, 
                                                         p->gmdPreset[i].order, 
                                                         p->gmdPreset[i].seq, 
                                                         p->gmdPreset[i].purpose); 
        DEBUG_SDK("        '%s' '%s' '%s'", p->gmdPreset[i].sn, 
                                           p->gmdPreset[i].mn, 
                                           p->gmdPreset[i].ln);
        DEBUG_SDK("Bank 1: ");
        for (j = 0; j < p->gmdPreset[i].bc1; j++)
            DEBUG_SDK(" %3u", p->gmdPreset[i].bank1[j]);
        DEBUG_SDK("");
        DEBUG_SDK("Bank 2: ");
        for (j = 0; j < p->gmdPreset[i].bc2; j++)
            DEBUG_SDK(" %3u", p->gmdPreset[i].bank2[j]);
        DEBUG_SDK("");
        DEBUG_SDK("Bank 3: ");
        for (j = 0; j < p->gmdPreset[i].bc3; j++)
            DEBUG_SDK(" %3u", p->gmdPreset[i].bank3[j]);
        DEBUG_SDK("");
        DEBUG_SDK("Bank 4: ");
        for (j = 0; j < p->gmdPreset[i].bc4; j++)
            DEBUG_SDK(" %3u", p->gmdPreset[i].bank4[j]);
        DEBUG_SDK("");
    }
    return;
}

void gmd_check_cfile(SXMMakePathCallback_t makePath) {

    gmdCycleData *cfiledata = NULL;
    SXMCFile *cfile;

    switch (0) { default: {
        int rc;
        uint fileschema;
        SXMCFileValidationResult vc;
        /* Try to load the file */
        cfile = sxm_cfile_open_ro(SXM_GMD_SERVICE_NAME, GMD_CYCLE_FILE_NAME, makePath);
        if (NULL == cfile) {
            WARN_SDK("Failed to open CFile");
            break;
        }
        /* Load the cycle file */
        rc = sxm_cfile_alloc_and_load(cfile, sizeof(*cfiledata), (ptr*)&cfiledata);
        if (((size_t)rc * sizeof(SXMSector)) != sizeof(*cfiledata)) {
            WARN_SDK("Failed read %d bytes (rc=%d)", sizeof(*cfiledata), rc);
            break;
        }
        /* validate cycle file data */
        vc = sxm_cfile_validate(&cfiledata->sFileRoot);
        if (vc == SXM_CFILE_INVALID) {
            WARN_SDK("File is invalid, abort reading");
        }
        DEBUG_SDK("C-File is %s valid", ((vc == SXM_CFILE_FULLY_VALID) ? "fully" : "partially"));

        /* Check version and format */
        rc = sxm_cfile_check_format(&cfiledata->sFileRoot, SXM_GMD_SERVICE_NAME, &fileschema);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to check format/schema (%s)", sxm_sdk_format_result(rc));
            break;
        }
        DEBUG_SDK("Schema version %u", fileschema);
        if (GMD_CFILE_SCHEMA_VERSION != fileschema) {
            WARN_SDK("Unsupported schema version %u", fileschema);
            break;
        }

        DEBUG_SDK("Leagues\n"
                  "=======");
        rc = sxm_cfile_check(&cfiledata->sFileRoot, GMD_SECTION_LEAGUE_TAB_DEF_OFFSET, FALSE);
        if (rc != 0) {
            gmd_show_def(&cfiledata->gmdLeagueTable.gmdDefTable[0]);
        }
        else {
            WARN_SDK("Section #%d is corrupted", GMD_SECTION_LEAGUE_TAB_DEF_OFFSET);
        }
        rc = sxm_cfile_check(&cfiledata->sFileRoot, GMD_SECTION_LEAGUE_TAB_ENTRY_OFFSET, FALSE);
        if (rc != 0) {
            const gmdLeagueVersion *l = &cfiledata->gmdLeague.gmdDataTable[0];
            if ((l->slot0.header.fCurrent == TRUE) && (l->slot0.header.fValid == TRUE)) {
                gmd_show_leagues(&l->slot0);
            }
            else if ((l->slot1.header.fCurrent == TRUE) && (l->slot1.header.fValid == TRUE)) {
                gmd_show_leagues(&l->slot1);
            }
            else {
                DEBUG_SDK("No valid League Table found");
            }
        }
        else {
            WARN_SDK("Section #%d is corrupted", GMD_SECTION_LEAGUE_TAB_ENTRY_OFFSET);
        }

        DEBUG_SDK("Teams\n"
                  "=====");
        rc = sxm_cfile_check(&cfiledata->sFileRoot, GMD_SECTION_TEAM_TAB_DEF_OFFSET, FALSE);
        if (rc != 0) {
            gmd_show_def(&cfiledata->gmdTeamTable.gmdDefTable[0]);
        }
        else {
            WARN_SDK("Section #%d is corrupted", GMD_SECTION_TEAM_TAB_DEF_OFFSET);
        }
        rc = sxm_cfile_check(&cfiledata->sFileRoot, GMD_SECTION_TEAM_TAB_ENTRY_OFFSET, FALSE);
        if (rc != 0) {
            const gmdTeamVersion *t = &cfiledata->gmdTeam.gmdDataTable[0];
            if ((t->slot0.header.fCurrent == TRUE) && (t->slot0.header.fValid == TRUE)) {
                gmd_show_teams(&t->slot0);
            }
            else if ((t->slot1.header.fCurrent == TRUE) && (t->slot1.header.fValid == TRUE)) {
                gmd_show_teams(&t->slot1);
            }
            else {
                DEBUG_SDK("No valid Team Table found");
            }
        }
        else {
            WARN_SDK("Section #%d is corrupted", GMD_SECTION_TEAM_TAB_ENTRY_OFFSET);
        }

        DEBUG_SDK("Traffic\n"
                  "=======");
        rc = sxm_cfile_check(&cfiledata->sFileRoot, GMD_SECTION_CITY_TAB_DEF_OFFSET, FALSE);
        if (rc != 0) {
            gmd_show_def(&cfiledata->gmdCityTable.gmdDefTable[0]);
        }
        else {
            WARN_SDK("Section #%d is corrupted", GMD_SECTION_CITY_TAB_DEF_OFFSET);
        }
        rc = sxm_cfile_check(&cfiledata->sFileRoot, GMD_SECTION_CITY_TAB_ENTRY_OFFSET, FALSE);
        if (rc != 0) {
            gmdCityVersion *u = &cfiledata->gmdTraffic.gmdDataTable[0];
            if ((u->slot0.header.fCurrent == TRUE) && (u->slot0.header.fValid == TRUE)) {
                gmd_show_traffic(&u->slot0);
            }
            else if ((u->slot1.header.fCurrent == TRUE) && (u->slot1.header.fValid == TRUE)) {
                gmd_show_traffic(&u->slot1);
            }
            else {
                DEBUG_SDK("No valid Traffic Table found");
            }
        }
        else {
            WARN_SDK("Section #%d is corrupted", GMD_SECTION_CITY_TAB_ENTRY_OFFSET);
        }

        DEBUG_SDK("Presets\n"
                  "=======");
        rc = sxm_cfile_check(&cfiledata->sFileRoot, GMD_SECTION_PRESET_TAB_DEF_OFFSET, FALSE);
        if (rc != 0) {
            gmd_show_def(&cfiledata->gmdPresetTable.gmdDefTable[0]);
        }
        else {
            WARN_SDK("Section #%d is corrupted", GMD_SECTION_PRESET_TAB_DEF_OFFSET);
        }
        rc = sxm_cfile_check(&cfiledata->sFileRoot, GMD_SECTION_PRESET_TAB_ENTRY_OFFSET, FALSE);
        if (rc != 0) {
            const gmdPresetVersion *p = &cfiledata->gmdPreset.gmdDataTable[0];
            if ((p->slot0.header.fCurrent == TRUE) && (p->slot0.header.fValid == TRUE)) {
                gmd_show_presets(&p->slot0);
            }
            else if ((p->slot1.header.fCurrent == TRUE) && (p->slot1.header.fValid == TRUE)) {
                gmd_show_presets(&p->slot1);
            }
            else {
                DEBUG_SDK("No valid Preset Table found");
            }
        }
        else {
            WARN_SDK("Section #%d is corrupted", GMD_SECTION_PRESET_TAB_ENTRY_OFFSET);
        }
    }}

    if (cfiledata != NULL) {
        sxe_free(cfiledata);
    }
    if (cfile != NULL) {
        sxm_cfile_close(cfile, NULL);
    }
    return;
}

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

static SXMTFile * create_db(int version, GMDMetadataMap **pMap,
    SXMMakePathCallback_t makePath) {
    SXMTFile *dbfile;
    int rc = SXM_E_ERROR;

    dbfile = sxm_tfile_create(GMD_DB_FILE_TYPE, SXM_GMD_SERVICE_NAME, GMD_TFILE_NAME, GMD_FILE_FORMAT,
        GMD_TFILE_SCHEMA_VERSION, SXM_TFILE_VERSION,
        GMD_ROOT_SIZE, (uint)SXM_TFILE_DYNAMIC_NO_OF_BLOCKS, GMD_DB_BLOCK_SIZE, 
        makePath, &rc);
    if (rc != SXM_E_OK) {
        WARN_SDK("failed to create DB (%s)", sxm_sdk_format_result(rc));
    }
    else {
        GMDRootHeader *pHeader = (GMDRootHeader *)sxm_tfile_root(dbfile);
        if (pHeader == NULL) {
            WARN_SDK("Failed to allocate Root data.");
            sxm_tfile_close(dbfile);
            dbfile = NULL;
        }
        else {
            /* Store version */
            pHeader->version = (UINT16)version;
            *pMap = pHeader->meta_map;
        }
    }

    return dbfile;
}

/***************************************************************************//**
 *
 * Converts data from input traffic csv file to TFile
 *
 *******************************************************************************/
static int build_traffic(SXMTFileStream *pStream,
    SxmCsvParser *pCsv, int *pCount, int *pVersion) {
    int rc = SXM_E_OK;
    int i;

    /* skip 6 lines with redundant data */

    for (i = 0; i < GMD_METADATA_HEADER_LINES_BEFORE; i++) {
        rc = sxm_csv_skip_line(pCsv);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to skip line %d (%s)", i, sxm_sdk_format_result(rc));
            return rc;
        }
    }

    /* reading version */
    rc = sxm_csv_next_line(pCsv);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to read line (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    rc = sxm_csv_get_int_val(pCsv, GMD_METADATA_VERSION_COLUMN, pVersion);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to get version (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    rc = sxm_csv_get_int_val(pCsv, GMD_METADATA_COUNT_COLUMN, pCount);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to get count (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    /* skipping lines before main data */
    for (i = 0; i < GMD_METADATA_HEADER_LINES_AFTER; i++) {
        rc = sxm_csv_skip_line(pCsv);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to skip line %d (%s)", i, sxm_sdk_format_result(rc));
            return rc;
        }
    }

    for (i = 0; i < *pCount; i++) {
        const char* strtmp;
        int inttmp;
        SXMTraffic traffic;

        rc = sxm_csv_next_line(pCsv);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to read line (%s)", sxm_sdk_format_result(rc));
            break;
        }

        memset(&traffic, 0, sizeof(traffic));

        /* Read and verify Market ID */
        rc = sxm_csv_get_int_val(pCsv, GMD_TRAFFIC_COLUMN_ID, &inttmp);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get 'Market ID'. Line: %u",
                sxm_csv_current_line(pCsv));
            continue;
        }

        if (!IS_IN_RANGE(inttmp, GMD_TRAFFIC_WEATHER_ID_MIN, GMD_TRAFFIC_WEATHER_ID_MAX)) {
            WARN_SDK("Unsupported Market ID: %d. Line: %u",
                inttmp, sxm_csv_current_line(pCsv));
            continue;
        }

        traffic.id = (byte)inttmp;

        strtmp = sxm_csv_str_val(pCsv, GMD_TRAFFIC_COLUMN_ABBREV, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(traffic.abbr, strtmp,
                GMD_TRAFFIC_WEATHER_ABBREVIATION_MAX - 1);
            if (strlen(strtmp) > (GMD_TRAFFIC_WEATHER_ABBREVIATION_MAX - 1)) {
                string_limit_warning("Market Abbrev", strtmp,
                    GMD_TRAFFIC_WEATHER_ABBREVIATION_MAX,
                    traffic.abbr, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get market abbreviation at line %d (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }

        strtmp = sxm_csv_str_val(pCsv, GMD_TRAFFIC_COLUMN_NAME, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(traffic.full, strtmp,
                GMD_TRAFFIC_WEATHER_NAME_MAX - 1);
            if (strlen(strtmp) > (GMD_TRAFFIC_WEATHER_NAME_MAX - 1)) {
                string_limit_warning("Market Name", strtmp,
                    GMD_TRAFFIC_WEATHER_NAME_MAX,
                    traffic.full, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get market name at line %d (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }

        rc = sxm_tstream_put(pStream, traffic);
        if (rc != SXM_E_OK) {
            WARN_SDK("DB Stream write failed (%s)", sxm_sdk_format_result(rc));
            break;
        }
    }

    return rc;
}

/***************************************************************************//**
*
* Converts data from input teams csv file to TFile
*
*******************************************************************************/
static int build_teams(SXMTFileStream *pStream, SxmCsvParser *pCsv,
    int *pCount, int *pVersion) {
    int rc = SXM_E_OK;
    int i;

    /* skip 6 lines with redundant data */
    for (i = 0; i < GMD_METADATA_HEADER_LINES_BEFORE; i++) {
        rc = sxm_csv_skip_line(pCsv);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to skip line %d (%s)", i, sxm_sdk_format_result(rc));
            return rc;
        }
    }

    /* reading version */
    rc = sxm_csv_next_line(pCsv);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to read line (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    rc = sxm_csv_get_int_val(pCsv, GMD_METADATA_VERSION_COLUMN, pVersion);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to get version (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    rc = sxm_csv_get_int_val(pCsv, GMD_METADATA_COUNT_COLUMN, pCount);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to get count (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    /* skipping lines before main data */
    for (i = 0; i < GMD_METADATA_HEADER_LINES_AFTER; i++) {
        rc = sxm_csv_skip_line(pCsv);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to skip line %d (%s)", i, sxm_sdk_format_result(rc));
            return rc;
        }
    }

    for (i = 0; i < *pCount; i++) {
        int leagues_count, tiers_count;
        const char *list, *strtmp;
        long longtmp;
        SXMTeam team;

        rc = sxm_csv_next_line(pCsv);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to read line (%s)", sxm_sdk_format_result(rc));
            break;
        }

        memset(&team, 0, sizeof(team));

        /* Read and verify Team ID */
        rc = sxm_csv_get_int_val(pCsv, GMD_TEAM_COLUMN_ID, &team.id);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get 'Team ID'. Line: %u",
                      sxm_csv_current_line(pCsv));
            continue;
        }

        if (!IS_IN_RANGE(team.id, GMD_TEAM_ID_MIN, GMD_TEAM_ID_MAX)) {
            WARN_SDK("Unsupported Team ID: %d. Line: %u",
                      team.id, sxm_csv_current_line(pCsv));
            continue;
        }

        leagues_count = 0;
        list = sxm_csv_str_val(pCsv, GMD_TEAM_COLUMN_LL, &rc);
        if ((rc != SXM_E_OK) || (list == NULL)){
            WARN_SDK("Failed to get team league list at line %d (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }
        else {
            while ((*list != '\0') && (isdigit(*list) == 0)) {
                list++;
            }

            if (*list == '\0') {
                WARN_SDK("Failed to get team league list at line %d (%s)",
                    sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
                rc = SXM_E_OK;
            }
            else {
                do {
                    longtmp = strtol(list, (char**)&list, 10);
                    if (!IS_IN_RANGE(longtmp, GMD_LEAGUE_ID_MIN, GMD_LEAGUE_ID_MAX)) {
                        WARN_SDK("Unsupported Team League List item: %ld for Team ID: %d."
                            " Line: %u", longtmp, team.id, sxm_csv_current_line(pCsv));
                        break;
                    }
                    else {
                        team.sports[leagues_count++] = (char)longtmp;
                        if (*list == ',') {
                            /* lets move to next number */
                            list++;
                        }
                        else if ((*list == '\0') || (*list == ']')) {
                            /* this is end of list */
                            break;
                        }
                    }
                } while (leagues_count < MAX_LEAGUE_PER_TEAM);

                if ((leagues_count == MAX_LEAGUE_PER_TEAM) && (*list != '\0')) {
                    WARN_SDK("Team League List is too long for Team ID: %d."
                        " Line: %u", team.id, sxm_csv_current_line(pCsv));
                }
            }
        }

        tiers_count = 0;
        list = sxm_csv_str_val(pCsv, GMD_TEAM_COLUMN_TR, &rc);
        if ((rc != SXM_E_OK) || (list == NULL)) {
            WARN_SDK("Failed to get team tier list at line %d (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }
        else {
            while ((*list != '\0') && (isdigit(*list) == 0)) {
                list++;
            }

            if (*list == '\0') {
                WARN_SDK("Failed to get team tier list at line %d",
                         sxm_csv_current_line(pCsv));
                rc = SXM_E_OK;
            }
            else {
                do {
                    longtmp = strtol(list, (char**)&list, 10);
                    if (!IS_IN_RANGE(longtmp, GMD_TIER_VALUE_MIN, GMD_TIER_VALUE_MAX)) {
                        WARN_SDK("Unsupported Team Tier List item: %ld for Team ID: %d."
                            " Line: %u", longtmp, team.id, sxm_csv_current_line(pCsv));
                        break;
                    }
                    else {
                        team.tiers[tiers_count++] = (char)longtmp;
                        if (*list == ',') {
                            /* lets move to next number */
                            list++;
                        }
                        else if ((*list == '\0') || (*list == ']')) {
                            /* this is end of list */
                            break;
                        }
                    }
                } while (tiers_count < MAX_TIER_PER_TEAM);

                if ((tiers_count == MAX_TIER_PER_TEAM) && (*list != '\0')) {
                    WARN_SDK("Team Tier List is too long for Team ID: %d. Line: %u",
                        team.id, sxm_csv_current_line(pCsv));
                }
            }
        }

        team.cnt =
            (char)((leagues_count < tiers_count) ? leagues_count : tiers_count);

        strtmp = sxm_csv_str_val(pCsv, GMD_TEAM_COLUMN_NAME, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(team.ln, strtmp, GMD_TEAM_NAME_MAX - 1);
            if (strlen(strtmp) > (GMD_TEAM_NAME_MAX - 1)) {
                string_limit_warning("Team Name", strtmp,
                                     GMD_TEAM_NAME_MAX,
                                     team.ln, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get team name at line %d (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }

        strtmp = sxm_csv_str_val(pCsv, GMD_TEAM_COLUMN_ABBREV, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(team.sn, strtmp, GMD_TEAM_ABBREVIATION_MAX - 1);
            if (strlen(strtmp) > (GMD_TEAM_ABBREVIATION_MAX - 1)) {
                string_limit_warning("Team Abbrev", strtmp,
                                     GMD_TEAM_ABBREVIATION_MAX,
                                     team.sn, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get team abbreviation at line %d (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }

        strtmp = sxm_csv_str_val(pCsv, GMD_TEAM_COLUMN_NICK, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(team.mn, strtmp, GMD_TEAM_NICKNAME_MAX - 1);
            if (strlen(strtmp) > (GMD_TEAM_NICKNAME_MAX - 1)) {
                string_limit_warning("Team Nickname", strtmp,
                                     GMD_TEAM_NICKNAME_MAX,
                                     team.mn, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get team nick at line %d (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }

        rc = sxm_tstream_put(pStream, team);
        if (rc != SXM_E_OK) {
            WARN_SDK("DB Stream write failed (%s)", sxm_sdk_format_result(rc));
            break;
        }
    }

    return rc;
}

/***************************************************************************//**
*
* Converts data from input leagues csv file to TFile
*
*******************************************************************************/
static int build_leagues(SXMTFileStream *pStream,
    SxmCsvParser *pCsv, int *pCount, int *pVersion)
{
    int rc = SXM_E_OK;
    int inttmp, i;
    const char *strtmp;

    /* skip 6 lines with redundant data */
    for (i = 0; i < GMD_METADATA_HEADER_LINES_BEFORE; i++) {
        rc = sxm_csv_skip_line(pCsv);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to skip line %d (%s)", i, sxm_sdk_format_result(rc));
            return rc;
        }
    }

    /* reading version */
    rc = sxm_csv_next_line(pCsv);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to read line (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    rc = sxm_csv_get_int_val(pCsv, GMD_METADATA_VERSION_COLUMN, pVersion);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to get version (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    rc = sxm_csv_get_int_val(pCsv, GMD_METADATA_COUNT_COLUMN, pCount);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to get count (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    /* skipping lines before main data */
    for (i = 0; i < GMD_METADATA_HEADER_LINES_AFTER; i++) {
        rc = sxm_csv_skip_line(pCsv);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to skip line %d (%s)", i, sxm_sdk_format_result(rc));
            return rc;
        }
    }

    for (i = 0; i < *pCount; i++) {
        SXMLeague league;

        rc = sxm_csv_next_line(pCsv);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to read line (%s)", sxm_sdk_format_result(rc));
            break;
        }

        memset(&league, 0, sizeof(league));

        /* Read and verify League ID */
        rc = sxm_csv_get_int_val(pCsv, GMD_LEAGUE_COLUMN_ID, &league.id);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get 'League ID'. Line: %u (rc = %d)",
                      sxm_csv_current_line(pCsv), rc);
            continue;
        }

        if (!IS_IN_RANGE(league.id, GMD_LEAGUE_ID_MIN, GMD_LEAGUE_ID_MAX)) {
            WARN_SDK("Unsupported League ID: %d. Line: %u",
                      league.id, sxm_csv_current_line(pCsv));
            continue;
        }

        /* Read and verify SportsFlash Enabled */
        rc = sxm_csv_get_int_val(pCsv, GMD_LEAGUE_COLUMN_SF_ENABLED, &inttmp);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get 'SportsFlash Enabled'. Line: %u (rc = %d)",
                      sxm_csv_current_line(pCsv), rc);
        }
        else if (!IS_IN_RANGE(inttmp, GMD_SF_ENABLED_VALUE_MIN, GMD_SF_ENABLED_VALUE_MAX)) {
            WARN_SDK("Unsupported 'SportsFlash Enabled': %d, forced to 0. Line: %u",
                      inttmp, sxm_csv_current_line(pCsv));
            inttmp = GMD_SF_ENABLED_VALUE_MIN;
        }
        else {
            league.sfe = (char)inttmp;
        }

        /* Read and verify SportsFlash Tiers */
        rc = sxm_csv_get_int_val(pCsv, GMD_LEAGUE_COLUMN_SF_TIERS, &inttmp);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get 'SportsFlash Tiers'. Line: %u (rc = %d)",
                      sxm_csv_current_line(pCsv), rc);
        }
        else if (!IS_IN_RANGE(inttmp, GMD_TIER_VALUE_MIN, GMD_TIER_VALUE_MAX)) {
            WARN_SDK("Unsupported 'SportsFlash Tiers': %d, forced to 0. Line: %u",
                      inttmp, sxm_csv_current_line(pCsv));
            inttmp = GMD_TIER_VALUE_MIN;
        }
        else {
            league.sft = (char)inttmp;
        }

        strtmp = sxm_csv_str_val(pCsv, GMD_LEAGUE_COLUMN_SN, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(league.sn, strtmp, GMD_LEAGUE_SHORT_NAME_MAX - 1);
            if (strlen(strtmp) > (GMD_LEAGUE_SHORT_NAME_MAX - 1)) {
                string_limit_warning("League Short Name", strtmp,
                                     GMD_LEAGUE_SHORT_NAME_MAX,
                                     league.sn, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get league short name at line %d (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }

        strtmp = sxm_csv_str_val(pCsv, GMD_LEAGUE_COLUMN_TYPE, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(league.lt, strtmp, GMD_LEAGUE_TYPE_MAX - 1);
            if (strlen(strtmp) > (GMD_LEAGUE_TYPE_MAX - 1)) {
                string_limit_warning("League Type", strtmp,
                                     GMD_LEAGUE_TYPE_MAX,
                                     league.lt, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get league type at line %d (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }

        strtmp = sxm_csv_str_val(pCsv, GMD_LEAGUE_COLUMN_LN, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(league.ln, strtmp, GMD_LEAGUE_LONG_NAME_MAX - 1);
            if (strlen(strtmp) > (GMD_LEAGUE_LONG_NAME_MAX - 1)) {
                string_limit_warning("Long Name", strtmp,
                                     GMD_LEAGUE_LONG_NAME_MAX,
                                     league.ln, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get league long name at line %d (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }

        rc = sxm_tstream_put(pStream, league);
        if (rc != SXM_E_OK) {
            WARN_SDK("DB Stream write failed (%s)", sxm_sdk_format_result(rc));
            break;
        }
    }

    return rc;
}

/***************************************************************************//**
*
* Parses input file name to get file type
*
*******************************************************************************/
static int gmd_parse_file_name(const char *pFileName,
                               GmdFileType *pType) {

    /* Determine file type */
    if (0 == strncmp_lowercase(pFileName,
                               GMD_BASELINE_TEAMS_NAME,
                               strlen(GMD_BASELINE_TEAMS_NAME))) {
        *pType = GMD_FILE_TYPE_TEAMS;
    }
    else if (0 == strncmp_lowercase(pFileName,
                                    GMD_BASELINE_TRAFFIC_NAME,
                                    strlen(GMD_BASELINE_TRAFFIC_NAME))) {
        *pType = GMD_FILE_TYPE_TRAFFIC;
    }
    else if (0 == strncmp_lowercase(pFileName,
                                    GMD_BASELINE_LEAGUES_NAME,
                                    strlen(GMD_BASELINE_LEAGUES_NAME))) {
        *pType = GMD_FILE_TYPE_LEAGUES;
    }
    else if (0 == strncmp_lowercase(pFileName, GMD_BASELINE_LOG_NAME,
        strlen(GMD_BASELINE_LOG_NAME))) {
        *pType = GMD_FILE_TYPE_LOG;
    }
    else {
        WARN_SDK("Unsupported GMD baseline: %s", pFileName);
        return SXM_E_INVAL;
    }

    return SXM_E_OK;
}

static int get_version(SxmCsvParser *pCsv, int *pVersion) {
    int i, rc = SXM_E_OK;

    /* skip lines with redundant data */
    for (i = 0; i < GMD_LOG_HEADER_LINES; i++) {
        rc = sxm_csv_skip_line(pCsv);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to skip line %d (%s)", i, sxm_sdk_format_result(rc));
            return rc;
        }
    }

    rc = sxm_csv_next_line(pCsv);
    if (rc == SXM_E_OK) {
        char strtmp1[GMD_LOG_VERSION_LENGTH];
        char strtmp2[GMD_LOG_VERSION_LENGTH];
        rc = sxm_csv_get_str_val(pCsv, GMD_LOG_COLUMN_VER, strtmp1, GMD_LOG_VERSION_LENGTH - 1);
        if (rc == SXM_E_OK) {
            const char *from = strtmp1;
            char *to = strtmp2;
            /* skipping any symbols other than digits */
            while (*from != '\0') {
                if (isdigit(*from) != 0) {
                    *to++ = *from;
                }
                from++;
            }
            *to = '\0';

            *pVersion = atoi(strtmp2);
        }
    }

    return rc;
}

/***************************************************************************//**
*
* File enumeration callback implementation
*
*******************************************************************************/
static int gmd_files_input_callback(const SXMFilesInputProps *pProps,
    const SXMFilesInputRecord *pRecord, void *pUserData) {
    int rc = SXM_E_OK;
    GmdFileType ftype;
    SxmCsvParser *pCsvParser = NULL;
    GMDUserData *pCallbackData = (GMDUserData *)pUserData;
    void *pData;
    size_t tDataSize;

    rc = gmd_parse_file_name(sdkfiles_get_file_name_pointer(pProps->pFileName),
        &ftype);
    if (SXM_E_OK != rc) {
        /* continue parsing of files, even if one of files is unsupported */
        return SXM_E_OK;
    }

    rc = sxm_files_input_alloc_and_read(pRecord, &pData, &tDataSize);
    if (SXM_E_OK != rc) {
        WARN_SDK("Input file read failed (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    if (ftype == GMD_FILE_TYPE_LOG) {
        rc = sxm_csv_buffer_new(pData, tDataSize,
            GMD_FILE_LINE_SIZE_MAX,
            SXM_CSV_OPTION_DATA_OWNER | SXM_CSV_OPTION_NO_HEADER |
            SXM_CSV_OPTION_IGNORE_QUOTES,
            GMD_BASELINE_SEPARATOR, &pCsvParser);
        if (SXM_E_OK != rc) {
            WARN_SDK("CSV parser creation failed");
            sxe_free(pData);
        }
        else {
            rc = get_version(pCsvParser, &pCallbackData->version);
            sxm_csv_delete(pCsvParser);
        }
    }
    else {
        int version = 0;
        GMDMetadataTypes sectionId = GMD_TFILE_SECT_MAX;
        SXMTFileStream *pStream = NULL;

        rc = sxm_tstream_create(pCallbackData->dbfile, &pStream);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to create stream (%s)", sxm_sdk_format_result(rc));
            return rc;
        }

        rc = sxm_csv_buffer_new(pData, tDataSize,
            GMD_FILE_LINE_SIZE_MAX,
            SXM_CSV_OPTION_DATA_OWNER | SXM_CSV_OPTION_NO_HEADER,
            GMD_BASELINE_SEPARATOR, &pCsvParser);
        if (SXM_E_OK != rc) {
            WARN_SDK("CSV parser creation failed");
            sxe_free(pData);
        }

        if (SXM_E_OK == rc) {

            int count = 0;

            switch (ftype) {
            case GMD_FILE_TYPE_TRAFFIC: {
                rc = build_traffic(pStream, pCsvParser, &count, &version);
                sectionId = GMD_TFILE_SECT_TRAFFIC;
            }
                                        break;

            case GMD_FILE_TYPE_TEAMS: {
                rc = build_teams(pStream, pCsvParser, &count, &version);
                sectionId = GMD_TFILE_SECT_TEAMS;
            }
                                      break;

            case GMD_FILE_TYPE_LEAGUES: {
                rc = build_leagues(pStream, pCsvParser, &count, &version);
                sectionId = GMD_TFILE_SECT_LEAGUES;
            }
                                        break;

            default: {
                WARN_SDK("Unsupported type: %d", ftype);
                rc = SXM_E_INVAL;
            }
                     break;
            }

            if (rc == SXM_E_OK) {
                uint bstart, bcount;

                rc = sxm_tstream_commit(pStream, &bstart, &bcount);
                if (rc == SXM_E_OK) {
                    pCallbackData->pMap[sectionId].count = (UINT16)count;
                    pCallbackData->pMap[sectionId].version = (UINT16)version;
                    pCallbackData->pMap[sectionId].idx = (UINT8)bstart;
                    DEBUG_SDK("[%d] Count %4d, Block(s) #%02d-%02d",
                        sectionId, count, bstart, bstart + bcount - 1);
                }
                else {
                    WARN_SDK("Failed to commit DB stream (%s)", sxm_sdk_format_result(rc));
                }
            }

            sxm_csv_delete(pCsvParser);
        }

        sxm_tstream_destroy(pStream);
    }

    return rc;
}


/*******************************************************************************
 *
 * Function    :  gmd_build_tfile
 *
 ********************************************************************************/
int gmd_build_tfile(const SXMFilesInput *pFilesInput, SXMMakePathCallback_t makePath,
    int version) {
    int rc = SXM_E_OK;
    GMDUserData data;

    switch (0) { default: {
        SXMTFileStat st;

        memset(&data, 0, sizeof(data));

        // Create empty DB file
        DEBUG_SDK("\nCreate empty DB File");
        data.dbfile = create_db(version, &data.pMap, makePath);
        if (data.dbfile == NULL) {
            WARN_SDK("Failed to create DB file");
            break;
        }

        rc = sxm_tfile_start(data.dbfile);
        if (rc != SXM_E_OK) {
            WARN_SDK("failed to start transaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Enumarate input files */
        rc = sxm_files_input_enumerate(pFilesInput, GMD_FILE_SUFFIX,
            gmd_files_input_callback, &data);
        if (SXM_E_OK != rc) {
            WARN_SDK("Input files enumeration failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        DEBUG_SDK("DONE");

        if (version == -1) {
            DEBUG_SDK("Database version not defined, using version from change log (%d)",
                data.version);
            version = data.version;
        }
        else {
            DEBUG_SDK("Database version %d", version);
        }

        // Set the DB version to initial/never updated value
        rc = sxm_tfile_update_version(data.dbfile, (uint)version);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to update version");
            break;
        }

        rc = sxm_tfile_commit(data.dbfile);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to commit file");
            break;
        }

        rc = sxm_tfile_stat(data.dbfile, &st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        if (st.fsize > GMD_DB_NUM_BLOCKS_MAX) {
            WARN_SDK("File is bigger than expected, %d vs %d", 
                st.fsize, GMD_DB_NUM_BLOCKS_MAX);
            rc = SXM_E_ERROR;
            break;
        }

        print_tfile_statistics(SXM_GMD_SERVICE_NAME, st);
    }}

    if (data.dbfile != NULL) {
        sxm_tfile_close(data.dbfile);
    }

    return rc;
}

#ifdef SDKFILES_STANDALONE_BUILD

static void check_traffic(SXMTqlStatement tql, const SXMTraffic* pTraffic, const UINT16 count)
{
    UINT16 idx;
    for (idx = 0; idx < count; ++idx) {
        if (!tql) {
            DEBUG_SDK("Traffic market %d: %s, %s",
                pTraffic[idx].id, pTraffic[idx].abbr, pTraffic[idx].full);
        }
        else {
            int rc;
            TqlGmdTrafficRow tqlTrafficRow;

            TQL_TRAFFIC_ROW_ASSIGN(&pTraffic[idx], &tqlTrafficRow);

            rc = sxm_tql_evaluate(tql, &tqlTrafficRow);
            if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT))
            {
                WARN_SDK("Failed to evaluate TQL statement (%d)", rc);
                break;
            }
        }
    }
}

static void check_teams(SXMTqlStatement tql, const SXMTeam* pTeam, const UINT16 count)
{
    UINT16 idx;
    for (idx = 0; idx < count; ++idx) {
        if (!tql) {
            int k;
            DEBUG_SDK("Team %d: %s, %s, %s, %u", pTeam[idx].id,
                pTeam[idx].ln, pTeam[idx].sn, pTeam[idx].mn, pTeam[idx].cnt);
            DEBUG_SDK("\tTeam leagues: ");
            for(k = 0; k < pTeam[idx].cnt; ++k) {
                DEBUG_SDK("%d ", (int)(pTeam[idx].sports[k]));
            }

            DEBUG_SDK("\t  Team tiers: ");
            for(k = 0; k < pTeam[idx].cnt; ++k) {
                DEBUG_SDK("%d ", (int)(pTeam[idx].tiers[k]));
            }
            DEBUG_SDK("");
        }
        else {
            int rc;
            TqlGmdTeamRow tqlTeamRow;

            TQL_TEAM_ROW_ASSIGN(&pTeam[idx], &tqlTeamRow);

            rc = sxm_tql_evaluate(tql, &tqlTeamRow);
            if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT)) {
                WARN_SDK("Failed to evaluate TQL statement (%d)", rc);
                break;
            }
        }
    }
}

static void check_leagues(SXMTqlStatement tql, const SXMLeague* pLeague, const UINT16 count)
{
    UINT16 idx;
    for (idx = 0; idx < count; ++idx) {
        if (!tql) {
            DEBUG_SDK("League %d: %s, %s, %s, %u, %u", pLeague[idx].id,
                pLeague[idx].ln, pLeague[idx].sn, pLeague[idx].lt, pLeague[idx].sfe,
                pLeague[idx].sft);
        }
        else {
            int rc;
            TqlGmdLeagueRow leagueTqlRow;

            TQL_LEAGUE_ROW_ASSIGN(&pLeague[idx], &leagueTqlRow);

            rc = sxm_tql_evaluate(tql, &leagueTqlRow);
            if ((rc != SXM_E_OK) && (rc != SXM_E_NOENT)) {
                WARN_SDK("Failed to evaluate TQL statement (%d)", rc);
                break;
            }
        }
    }
}

/*******************************************************************************
 *
 * Function    :  GMD_check_tfile
 *
 ********************************************************************************/
void gmd_check_tfile(const char *pQuery, SXMMakePathCallback_t makePath) {
    int i;
    const void *pBlock = NULL;
    const GMDRootHeader *root;
    SXMTFile *dbfile = NULL;
    SXMTqlStatement gTql = NULL;

    switch (0) { default: {
        SXMTFileStat st;
        uint schema, bsize;
        int rc;
        if (pQuery != NULL) {
            if (SXM_E_OK != sxm_tql_statement(&gTql, SXMTQL_DEFAULT_INTERFACE,
                                              pQuery, SXMTQL_SERVICE_TABLES))
            {
                WARN_SDK("failed to create statement for TQL query %s", pQuery);
                break;
            }
            else if (gTql == NULL) {
                break;
            }
        }

        dbfile = sxm_tfile_open_cust(GMD_DB_FILE_TYPE,
                                     SXM_GMD_SERVICE_NAME,
                                     GMD_TFILE_NAME, "rb",
                                     GMD_FILE_FORMAT,
                                     &schema, makePath, &rc);
        if (dbfile == NULL) {
            WARN_SDK("Failed to open DB file (%s)",
                     sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(dbfile, &st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)",
                     sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(SXM_GMD_SERVICE_NAME, st);

        if (schema != GMD_TFILE_SCHEMA_VERSION) {
            WARN_SDK("Unsupported schema version %u", schema);
            break;
        }
        root = (const GMDRootHeader *) sxm_tfile_root(dbfile);
        if (root == NULL) {
            WARN_SDK("failed to obtain root");
            break;
        }
        bsize = sxm_tfile_bsize(dbfile);

        if (gTql == NULL) {
            DEBUG_SDK("DB version is %u", root->version);
            DEBUG_SDK("Metadata map:");
        }
        for (i = 0; i < GMD_TFILE_SECT_MAX; ++i) {
            uint size = 0, bcount;

            switch(i) {
                case GMD_TFILE_SECT_TRAFFIC:
                    if (gTql == NULL) DEBUG_SDK("\tTraffic Markets: ");
                    size = sizeof(SXMTraffic);
                    break;
                case GMD_TFILE_SECT_LEAGUES:
                    if (gTql == NULL) DEBUG_SDK("\tLeagues: ");
                    size = sizeof(SXMLeague);
                    break;
                case GMD_TFILE_SECT_TEAMS:
                    if (gTql == NULL) DEBUG_SDK("\tTeams: ");
                    size = sizeof(SXMTeam);
                    break;
            };

            if (gTql == NULL) {
                DEBUG_SDK("\tStart block %u, version %u, count %u", 
                    root->meta_map[i].idx, root->meta_map[i].version,
                    root->meta_map[i].count);
            }

            bcount = (root->meta_map[i].count * size + bsize - 1) / bsize;
            pBlock = sxm_tfile_alloc_and_read(dbfile, root->meta_map[i].idx, bcount, NULL, &rc);
            if (!pBlock) {
                WARN_SDK("failed to load block since %d (%s)",
                    root->meta_map[i].idx, sxm_sdk_format_result(rc));
                break;
            }

            switch(i) {
                case GMD_TFILE_SECT_TRAFFIC:
                    if ((gTql && (SXM_E_OK == sxm_tql_query_table(gTql, "markets"))) || !gTql) {
                        check_traffic(gTql, (const SXMTraffic*)pBlock, root->meta_map[i].count);
                    }
                    break;
                case GMD_TFILE_SECT_LEAGUES:
                    if ((gTql && (SXM_E_OK == sxm_tql_query_table(gTql, "leagues"))) || !gTql) {
                        check_leagues(gTql, (const SXMLeague*)pBlock, root->meta_map[i].count);
                    }
                    break;
                case GMD_TFILE_SECT_TEAMS:
                    if ((gTql && (SXM_E_OK == sxm_tql_query_table(gTql, "teams"))) || !gTql) {
                        check_teams(gTql, (const SXMTeam*)pBlock, root->meta_map[i].count);
                    }
                    break;
            };
            sxe_free((void*)pBlock);
        }
    }}

    if (gTql != NULL) {
        sxm_tql_statement_destroy(gTql);
        gTql = NULL;
    }

    if (dbfile != NULL) {
        sxm_tfile_close(dbfile);
    }
    return;
}

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

#endif /* SXM_USE_GMD */
