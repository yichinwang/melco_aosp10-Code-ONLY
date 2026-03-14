/************************************************************************
 *                                                                      *
 *            Analyse the SXi cycle file                                *
 *            ==========================                                *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "sxi"

#include <sxm_build.h>

#if (!SXM_USE_GEN8)
#include <ctype.h>
#include <sxm_sxi.h>
#include <sxi/sxm_sxi_internal.h>
#include "sdkfiles.h"

/*************************/
/*       Metadata        */
/*************************/
/* common metadata csv files definitions */
#define SXI_METADATA_VERSION_COLUMN (2U)
#define SXI_METADATA_COUNT_COLUMN (3U)
#define SXI_METADATA_HEADER_LINES_BEFORE (6)
#define SXI_METADATA_HEADER_LINES_AFTER (3)

/* teamids.csv file definitions */
#define SXI_TEAM_COLUMN_ID (2U)
#define SXI_TEAM_COLUMN_ABBREV (3U)
#define SXI_TEAM_COLUMN_NAME (4U)
#define SXI_TEAM_COLUMN_NICK (5U)
#define SXI_TEAM_COLUMN_LL (6U)
#define SXI_TEAM_COLUMN_TR (7U)

/* leagueids.csv file definitions */
#define SXI_LEAGUE_COLUMN_ID (2U)
#define SXI_LEAGUE_COLUMN_SN (3U)
#define SXI_LEAGUE_COLUMN_LN (4U)
#define SXI_LEAGUE_COLUMN_TYPE (5U)
#define SXI_LEAGUE_COLUMN_SF_ENABLED (6U)
#define SXI_LEAGUE_COLUMN_SF_TIERS (7U)

/* trafficids.csv file definitions */
#define SXI_TRAFFIC_COLUMN_ID (2U)
#define SXI_TRAFFIC_COLUMN_ABBREV (3U)
#define SXI_TRAFFIC_COLUMN_NAME (4U)

/* change log.csv file definitions */
#define SXI_LOG_HEADER_LINES (4)
#define SXI_LOG_COLUMN_VER (1)
#define SXI_LOG_VERSION_LENGTH (7)

/* separator inside metadata csv files */
#define SXI_BASELINE_SEPARATOR      (',')

/* metadata input file names */
#define SXI_BASELINE_TEAMS_NAME   "teamids"
#define SXI_BASELINE_TRAFFIC_NAME "trafficids"
#define SXI_BASELINE_LEAGUES_NAME "leagueids"
#define SXI_BASELINE_LOG_NAME "change log"

/** A number of symbols enough to keep file description */
#define SXI_BUFFER_SIZE (4000)

/* known input file types */
typedef enum {
    SXI_FILE_TYPE_TEAMS = 0,
    SXI_FILE_TYPE_TRAFFIC,
    SXI_FILE_TYPE_LEAGUES,
    SXI_FILE_TYPE_LOG,
    SXI_FILE_TYPE_INVALID
} SxiFileType;

enum {
    /** \name General
    * @{
    */
    SXI_FILE_PATH_SIZE_MAX = 255,
    /** @} */
    /** \name Metadata
    * @{
    */
    SXI_TEAM_ID_MIN = 1,
    SXI_TEAM_ID_MAX = 1023,

    SXI_LEAGUE_ID_MIN = 0,
    SXI_LEAGUE_ID_MAX = 127,

    SXI_TIER_VALUE_MIN = 0,
    SXI_TIER_VALUE_MAX = 3,

    SXI_SF_ENABLED_VALUE_MIN = 0,
    SXI_SF_ENABLED_VALUE_MAX = 1,

    SXI_TRAFFIC_WEATHER_ID_MIN = 0,
    SXI_TRAFFIC_WEATHER_ID_MAX = 127
    /** @} */
};

/*************************/
/* T-File                */
/*************************/

// COUNTS
enum {
    SXI_DB_BLOCK_SIZE = (1024),
    SXI_MARKETS_MAX = (32),
    SXI_LEAGUES_MAX = (32),
    SXI_TEAMS_MAX = (1024),
    SXI_DB_USER_BLOCK_SIZE = sxm_tfile_bsize_static(SXI_DB_BLOCK_SIZE),
    SXI_MARKETS_BLOCKS_COUNT = ((sizeof(SXMTraffic) * SXI_MARKETS_MAX + \
        SXI_DB_USER_BLOCK_SIZE - 1) / SXI_DB_USER_BLOCK_SIZE),
    SXI_TEAMS_BLOCKS_COUNT = ((sizeof(SXMTeam) * SXI_TEAMS_MAX + \
        SXI_DB_USER_BLOCK_SIZE - 1) / SXI_DB_USER_BLOCK_SIZE),
    SXI_LEAGUES_BLOCKS_COUNT = ((sizeof(SXMLeague) * SXI_LEAGUES_MAX + \
        SXI_DB_USER_BLOCK_SIZE - 1) / SXI_DB_USER_BLOCK_SIZE),
    SXI_ROOT_BLOCKS_COUNT = (sizeof(SXIRootHeader) + SXI_DB_BLOCK_SIZE - 1) / SXI_DB_BLOCK_SIZE,
    SXI_ROOT_SIZE = SXI_ROOT_BLOCKS_COUNT * SXI_DB_BLOCK_SIZE,
    /** Data start block calculated as header (which is 8 kB) + 2 root blocks */
    SXI_DATA_START_BLOCK =
        (sizeof(SXMTFileHeader) + SXI_DB_BLOCK_SIZE - 1) / SXI_DB_BLOCK_SIZE + SXM_TFILE_TRANSACTION_MAX * SXI_ROOT_BLOCKS_COUNT,
    SXI_DB_NUM_BLOCKS_MAX =
        SXI_DATA_START_BLOCK + SXI_MARKETS_BLOCKS_COUNT + SXI_TEAMS_BLOCKS_COUNT + SXI_LEAGUES_BLOCKS_COUNT,
    /** Maximum size of the line in baseline files */
    SXI_BASELINE_LINE_SIZE_MAX = 256,
};


typedef struct {
    SXMTFile *pDbFile;
    int version;
} SxiCallbackData;

#ifdef SDKFILES_STANDALONE_BUILD
// TQL related definitions
// =======================

typedef struct {
    byte id;
    const char *abbr;
    const char *full;
} TqlSxiTrafficRow;

typedef struct {
    int id;
    const char *sn;
    const char *ln;
    const char *lt;
    char sfe;
    char sft;
} TqlSxiLeagueRow;

typedef struct {
    int id;
    const char *sn;
    const char *mn;
    const char *ln;
    char cnt;
    const char *sports;
    const char *tiers;
} TqlSxiTeamRow;

SXMTQL_TABLES()
    SXMTQL_TABLE(markets)
        SXMTQL_COLUMN(id, INT, TqlSxiTrafficRow, id)
        SXMTQL_COLUMN(abbr, STR, TqlSxiTrafficRow, abbr)
        SXMTQL_COLUMN(full, STR, TqlSxiTrafficRow, full)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(leagues)
        SXMTQL_COLUMN(id, INT, TqlSxiLeagueRow, id)
        SXMTQL_COLUMN(sn, STR, TqlSxiLeagueRow, sn)
        SXMTQL_COLUMN(ln, STR, TqlSxiLeagueRow, ln)
        SXMTQL_COLUMN(lt, STR, TqlSxiLeagueRow, lt)
        SXMTQL_COLUMN(sfe, BOOL, TqlSxiLeagueRow, sfe)
        SXMTQL_COLUMN(sft, INT, TqlSxiLeagueRow, sft)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(teams)
        SXMTQL_COLUMN(id, INT, TqlSxiTeamRow, id)
        SXMTQL_COLUMN(sn, STR, TqlSxiTeamRow, sn)
        SXMTQL_COLUMN(mn, STR, TqlSxiTeamRow, mn)
        SXMTQL_COLUMN(ln, STR, TqlSxiTeamRow, ln)
        SXMTQL_COLUMN(cnt, INT, TqlSxiTeamRow, cnt)
        SXMTQL_COLUMN(sports, BLOB, TqlSxiTeamRow, sports)
        SXMTQL_COLUMN(tiers, BLOB, TqlSxiTeamRow, tiers)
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

void sxi_check_cfile(SXMMakePathCallback_t makePath) {
    SXMCFile *cfile;
    SXMLeague *l = NULL;
    SXMPreset *p = NULL;
    SXMTeam *t = NULL;
    SXMTraffic *u = NULL;
    char *buffer = NULL;

    switch (0) { default:
    {
        SXMCFileRootBlock root;
        int rc;
        uint schema;
        uint i;
        int j;
        uint count;
        size_t sizep;

        cfile = sxm_cfile_open_ro(SXI_FILE_FORMAT, SXI_CFILE_NAME, makePath);
        if (cfile == NULL)
        {
            PLOG_SDK("Failed to open SXI cycle file");
            break;
        }

        rc = sxm_cfile_load_root(cfile, &root);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Failed to load SXI cycle file root (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_cfile_check_format(&root, SXI_FILE_FORMAT, &schema);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Failed to verify cfile format (%s)", sxm_sdk_format_result(rc));
            break;
        }

        if (schema != SXI_CFILE_SCHEMA_VERSION)
        {
            PLOG_SDK("Unsupported schema version (expected %u but file has %u)",
                SXI_CFILE_SCHEMA_VERSION, schema);
            break;
        }

        DEBUG_SDK("Schema version is correct: %u", schema);

        buffer = (char *)sxe_malloc(SXI_BUFFER_SIZE);
        if (buffer == NULL)
        {
            PLOG_SDK("Cannot allocate buffer for description");
            break;
        }

        sizep = sxm_cfile_describe(&root, SXI_BUFFER_SIZE, buffer);
        if (sizep <= 0)
        {
            PLOG_SDK("Cannot get CFile description");
            break;
        }

        DEBUG_SDK("%s", buffer);

        DEBUG_SDK("Leagues");
        DEBUG_SDK("=======");
        rc = sxm_cfile_alloc_and_load_section(cfile, &root, SECTION_LEAGUE, (void**)&l);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Cannot load league section (%s)", sxm_sdk_format_result(rc));
            break;
        }

        count = sxm_cfile_count(&root, SECTION_LEAGUE);
        if (count == 0)
        {
            WARN_SDK("Cannot get count for leagues section (or count is 0)");
        }
        else
        {
            for (i = 0; i < count; i++)
            {
                DEBUG_SDK("    [%u]    %d   '%s'   '%s'", i, l[i].id, l[i].sn, l[i].ln);
            }
        }
        sxe_free(l);
        l = NULL;

        DEBUG_SDK("Teams");
        DEBUG_SDK("=====");

        rc = sxm_cfile_alloc_and_load_section(cfile, &root, SECTION_TEAM, (void**)&t);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Cannot load teams section (%s)", sxm_sdk_format_result(rc));
            break;
        }

        count = sxm_cfile_count(&root, SECTION_TEAM);
        if (count == 0)
        {
            WARN_SDK("Cannot get count for teams section (or count is 0)");
            break;
        }
        else
        {
            for (i = 0; i < count; i++)
            {
                DEBUG_SDK("    [%3u]    %3d   %p '%s'   '%s'    '%s'", i, t[i].id, t[i].sports,
                    t[i].sn, t[i].mn, t[i].ln);
            }
        }
        sxe_free(t);
        t = NULL;

        DEBUG_SDK("Traffic");
        DEBUG_SDK("======");
        rc = sxm_cfile_alloc_and_load_section(cfile, &root, SECTION_TRAFFIC, (void**)&u);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Cannot load traffic section (%s)", sxm_sdk_format_result(rc));
            break;
        }

        count = sxm_cfile_count(&root, SECTION_TRAFFIC);
        if (count == 0)
        {
            WARN_SDK("Cannot get count for traffic section (or count is 0)");
        }
        else
        {
            for (i = 0; i < count; i++)
            {
                DEBUG_SDK("    [%3u]    %3d   '%s'   '%s'", i, u[i].id, u[i].abbr, u[i].full);
            }
        }
        sxe_free(u);
        u = NULL;

        DEBUG_SDK("Presets");
        DEBUG_SDK("=======");

        rc = sxm_cfile_alloc_and_load_section(cfile, &root, SECTION_PRESET, (void**)&p);
        if (rc != SXM_E_OK)
        {
            PLOG_SDK("Cannot load presets section (%s)", sxm_sdk_format_result(rc));
            break;
        }

        count = sxm_cfile_count(&root, SECTION_PRESET);
        if (count == 0)
        {
            WARN_SDK("Cannot get count for presets section (or count is 0)");
        }
        else
        {
            for (i = 0; i < count; i++) {
                DEBUG_SDK("    [%3u]    %3d   o=%d s=%d p=%d", i, p[i].id,
                    p[i].order, p[i].seq, p[i].purpose);
                DEBUG_SDK("        '%s' '%s' '%s'", p[i].sn, p[i].mn, p[i].ln);
                DEBUG_SDK("Bank 1: ");
                for (j = 0; j < p[i].bc1; j++)
                    DEBUG_SDK(" %3u", p[i].bank1[j]);
                DEBUG_SDK(" ");
                DEBUG_SDK("Bank 2: ");
                for (j = 0; j < p[i].bc2; j++)
                    DEBUG_SDK(" %3u", p[i].bank2[j]);
                DEBUG_SDK(" ");
                DEBUG_SDK("Bank 3: ");
                for (j = 0; j < p[i].bc3; j++)
                    DEBUG_SDK(" %3u", p[i].bank3[j]);
                DEBUG_SDK(" ");
                DEBUG_SDK("Bank 4: ");
                for (j = 0; j < p[i].bc4; j++)
                    DEBUG_SDK(" %3u", p[i].bank4[j]);
                DEBUG_SDK(" ");
            }
        }
    }}

    if (l != NULL)
    {
        sxe_free(l);
    }

    if (t != NULL)
    {
        sxe_free(t);
    }

    if (u != NULL)
    {
        sxe_free(u);
    }

    if (p != NULL)
    {
        sxe_free(p);
    }

    if (buffer != NULL) {
        sxe_free(buffer);
    }

    if (cfile != NULL)
    {
        sxm_cfile_close(cfile, NULL);
    }
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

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
    
    for (i = 0; i < SXI_METADATA_HEADER_LINES_BEFORE; i++) {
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

    rc = sxm_csv_get_int_val(pCsv, SXI_METADATA_VERSION_COLUMN, pVersion);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to get version (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    rc = sxm_csv_get_int_val(pCsv, SXI_METADATA_COUNT_COLUMN, pCount);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to get count (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    /* skipping lines before main data */
    for (i = 0; i < SXI_METADATA_HEADER_LINES_AFTER; i++) {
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
        rc = sxm_csv_get_int_val(pCsv, SXI_TRAFFIC_COLUMN_ID, &inttmp);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get 'Market ID'. Line: %u",
                      sxm_csv_current_line(pCsv));
            continue;
        }

        if (!IS_IN_RANGE(inttmp, SXI_TRAFFIC_WEATHER_ID_MIN, SXI_TRAFFIC_WEATHER_ID_MAX)) {
            WARN_SDK("Unsupported Market ID: %d. Line: %u",
                inttmp, sxm_csv_current_line(pCsv));
            continue;
        }

        traffic.id = (byte)inttmp;

        strtmp = sxm_csv_str_val(pCsv, SXI_TRAFFIC_COLUMN_ABBREV, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(traffic.abbr, strtmp,
                    SXI_TRAFFIC_WEATHER_ABBREVIATION_MAX - 1);
            if (strlen(strtmp) > (SXI_TRAFFIC_WEATHER_ABBREVIATION_MAX - 1)) {
                string_limit_warning("Market Abbrev", strtmp,
                    SXI_TRAFFIC_WEATHER_ABBREVIATION_MAX,
                    traffic.abbr, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get market abbreviation at line %u (%s)",
                     sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }

        strtmp = sxm_csv_str_val(pCsv, SXI_TRAFFIC_COLUMN_NAME, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(traffic.full, strtmp,
                    SXI_TRAFFIC_WEATHER_NAME_MAX - 1);
            if (strlen(strtmp) > (SXI_TRAFFIC_WEATHER_NAME_MAX - 1)) {
                string_limit_warning("Market Name", strtmp,
                    SXI_TRAFFIC_WEATHER_NAME_MAX,
                    traffic.full, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get market name at line %u (%s)",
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
    for (i = 0; i < SXI_METADATA_HEADER_LINES_BEFORE; i++) {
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

    rc = sxm_csv_get_int_val(pCsv, SXI_METADATA_VERSION_COLUMN, pVersion);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to get version (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    rc = sxm_csv_get_int_val(pCsv, SXI_METADATA_COUNT_COLUMN, pCount);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to get count (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    /* skipping lines before main data */
    for (i = 0; i < SXI_METADATA_HEADER_LINES_AFTER; i++) {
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
        rc = sxm_csv_get_int_val(pCsv, SXI_TEAM_COLUMN_ID, &team.id);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get 'Team ID'. Line: %u",
                      sxm_csv_current_line(pCsv));
            continue;
        }

        if (!IS_IN_RANGE(team.id, SXI_TEAM_ID_MIN, SXI_TEAM_ID_MAX)) {
            WARN_SDK("Unsupported Team ID: %d. Line: %u",
                      team.id, sxm_csv_current_line(pCsv));
            continue;
        }

        leagues_count = 0;
        list = sxm_csv_str_val(pCsv, SXI_TEAM_COLUMN_LL, &rc);
        if ((rc != SXM_E_OK) || (list == NULL)){
            WARN_SDK("Failed to get team league list at line %u (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }
        else {
            while ((*list != '\0') && (isdigit(*list) == 0)) {
                list++;
            }

            if (*list == '\0') {
                WARN_SDK("Failed to get team league list at line %u",
                         sxm_csv_current_line(pCsv));
                rc = SXM_E_OK;
            }
            else {
                do {
                    longtmp = strtol(list, (char**)&list, 10);
                    if (!IS_IN_RANGE(longtmp, SXI_LEAGUE_ID_MIN, SXI_LEAGUE_ID_MAX)) {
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
        list = sxm_csv_str_val(pCsv, SXI_TEAM_COLUMN_TR, &rc);
        if ((rc != SXM_E_OK) || (list == NULL)) {
            WARN_SDK("Failed to get team tier list at line %u (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }
        else {
            while ((*list != '\0') && (isdigit(*list) == 0)) {
                list++;
            }

            if (*list == '\0') {
                WARN_SDK("Failed to get team tier list at line %u",
                         sxm_csv_current_line(pCsv));
                rc = SXM_E_OK;
            }
            else {
                do {
                    longtmp = strtol(list, (char**)&list, 10);
                    if (!IS_IN_RANGE(longtmp, SXI_TIER_VALUE_MIN, SXI_TIER_VALUE_MAX)) {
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

        strtmp = sxm_csv_str_val(pCsv, SXI_TEAM_COLUMN_NAME, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(team.ln, strtmp, SXI_TEAM_NAME_MAX - 1);
            if (strlen(strtmp) > (SXI_TEAM_NAME_MAX - 1)) {
                string_limit_warning("Team Name", strtmp,
                                     SXI_TEAM_NAME_MAX,
                                     team.ln, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get team name at line %u (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }

        strtmp = sxm_csv_str_val(pCsv, SXI_TEAM_COLUMN_ABBREV, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(team.sn, strtmp, SXI_TEAM_ABBREVIATION_MAX - 1);
            if (strlen(strtmp) > (SXI_TEAM_ABBREVIATION_MAX - 1)) {
                string_limit_warning("Team Abbrev", strtmp,
                                     SXI_TEAM_ABBREVIATION_MAX,
                                     team.sn, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get team abbreviation at line %u (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }

        strtmp = sxm_csv_str_val(pCsv, SXI_TEAM_COLUMN_NICK, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(team.mn, strtmp, SXI_TEAM_NICKNAME_MAX - 1);
            if (strlen(strtmp) > (SXI_TEAM_NICKNAME_MAX - 1)) {
                string_limit_warning("Team Nickname", strtmp,
                                     SXI_TEAM_NICKNAME_MAX,
                                     team.mn, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get team nick at line %u (%s)",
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
    for (i = 0; i < SXI_METADATA_HEADER_LINES_BEFORE; i++) {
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

    rc = sxm_csv_get_int_val(pCsv, SXI_METADATA_VERSION_COLUMN, pVersion);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to get version (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    rc = sxm_csv_get_int_val(pCsv, SXI_METADATA_COUNT_COLUMN, pCount);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to get count (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    /* skipping lines before main data */
    for (i = 0; i < SXI_METADATA_HEADER_LINES_AFTER; i++) {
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
        rc = sxm_csv_get_int_val(pCsv, SXI_LEAGUE_COLUMN_ID, &league.id);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get 'League ID'. Line: %u (rc = %d)",
                      sxm_csv_current_line(pCsv), rc);
            continue;
        }

        if (!IS_IN_RANGE(league.id, SXI_LEAGUE_ID_MIN, SXI_LEAGUE_ID_MAX)) {
            WARN_SDK("Unsupported League ID: %d. Line: %u",
                      league.id, sxm_csv_current_line(pCsv));
            continue;
        }

        /* Read and verify SportsFlash Enabled */
        rc = sxm_csv_get_int_val(pCsv, SXI_LEAGUE_COLUMN_SF_ENABLED, &inttmp);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get 'SportsFlash Enabled'. Line: %u (rc = %d)",
                      sxm_csv_current_line(pCsv), rc);
        }
        else if (!IS_IN_RANGE(inttmp, SXI_SF_ENABLED_VALUE_MIN, SXI_SF_ENABLED_VALUE_MAX)) {
            WARN_SDK("Unsupported 'SportsFlash Enabled': %d, forced to 0. Line: %u",
                      inttmp, sxm_csv_current_line(pCsv));
            inttmp = SXI_SF_ENABLED_VALUE_MIN;
        }
        else {
            league.sfe = (char)inttmp;
        }

        /* Read and verify SportsFlash Tiers */
        rc = sxm_csv_get_int_val(pCsv, SXI_LEAGUE_COLUMN_SF_TIERS, &inttmp);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to get 'SportsFlash Tiers'. Line: %u (rc = %d)",
                      sxm_csv_current_line(pCsv), rc);
        }
        else if (!IS_IN_RANGE(inttmp, SXI_TIER_VALUE_MIN, SXI_TIER_VALUE_MAX)) {
            WARN_SDK("Unsupported 'SportsFlash Tiers': %d, forced to 0. Line: %u",
                      inttmp, sxm_csv_current_line(pCsv));
            inttmp = SXI_TIER_VALUE_MIN;
        }
        else {
            league.sft = (char)inttmp;
        }

        strtmp = sxm_csv_str_val(pCsv, SXI_LEAGUE_COLUMN_SN, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(league.sn, strtmp, SXI_LEAGUE_SHORT_NAME_MAX - 1);
            if (strlen(strtmp) > (SXI_LEAGUE_SHORT_NAME_MAX - 1)) {
                string_limit_warning("League Short Name", strtmp,
                                     SXI_LEAGUE_SHORT_NAME_MAX,
                                     league.sn, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get league short name at line %u (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }

        strtmp = sxm_csv_str_val(pCsv, SXI_LEAGUE_COLUMN_TYPE, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(league.lt, strtmp, SXI_LEAGUE_TYPE_MAX - 1);
            if (strlen(strtmp) > (SXI_LEAGUE_TYPE_MAX - 1)) {
                string_limit_warning("League Type", strtmp,
                                     SXI_LEAGUE_TYPE_MAX,
                                     league.lt, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get league type at line %u (%s)",
                sxm_csv_current_line(pCsv), sxm_sdk_format_result(rc));
            rc = SXM_E_OK;
        }

        strtmp = sxm_csv_str_val(pCsv, SXI_LEAGUE_COLUMN_LN, &rc);
        if ((NULL != strtmp) && (rc == SXM_E_OK)) {
            strncpy(league.ln, strtmp, SXI_LEAGUE_LONG_NAME_MAX - 1);
            if (strlen(strtmp) > (SXI_LEAGUE_LONG_NAME_MAX - 1)) {
                string_limit_warning("Long Name", strtmp,
                                     SXI_LEAGUE_LONG_NAME_MAX,
                                     league.ln, sxm_csv_current_line(pCsv));
            }
        }
        else {
            WARN_SDK("Failed to get league long name at line %u (%s)",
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
static int sxi_parse_file_name(const char *pFileName,
                               SxiFileType *pType) {

    /* Determine file type */
    if (0 == strncmp_lowercase(pFileName,
                               SXI_BASELINE_TEAMS_NAME,
                               strlen(SXI_BASELINE_TEAMS_NAME))) {
        *pType = SXI_FILE_TYPE_TEAMS;
    }
    else if (0 == strncmp_lowercase(pFileName,
                                    SXI_BASELINE_TRAFFIC_NAME,
                                    strlen(SXI_BASELINE_TRAFFIC_NAME))) {
        *pType = SXI_FILE_TYPE_TRAFFIC;
    }
    else if (0 == strncmp_lowercase(pFileName,
                                    SXI_BASELINE_LEAGUES_NAME,
                                    strlen(SXI_BASELINE_LEAGUES_NAME))) {
        *pType = SXI_FILE_TYPE_LEAGUES;
    }
    else if (0 == strncmp_lowercase(pFileName, SXI_BASELINE_LOG_NAME,
        strlen(SXI_BASELINE_LOG_NAME))) {
        *pType = SXI_FILE_TYPE_LOG;
    }
    else {
        WARN_SDK("Unsupported SXi baseline: %s", pFileName);
        return SXM_E_INVAL;
    }

    return SXM_E_OK;
}

static int get_version(SxmCsvParser *pCsv, int *pVersion) {
    int i, rc = SXM_E_OK;

    /* skip lines with redundant data */
    for (i = 0; i < SXI_LOG_HEADER_LINES; i++) {
        rc = sxm_csv_skip_line(pCsv);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to skip line %u (%s)",
                     i, sxm_sdk_format_result(rc));
            return rc;
        }
    }

    rc = sxm_csv_next_line(pCsv);
    if (rc == SXM_E_OK) {
        char strtmp1[SXI_LOG_VERSION_LENGTH];
        char strtmp2[SXI_LOG_VERSION_LENGTH];
        rc = sxm_csv_get_str_val(pCsv, SXI_LOG_COLUMN_VER, strtmp1, SXI_LOG_VERSION_LENGTH - 1);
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
static int sxi_files_input_callback(const SXMFilesInputProps *pProps,
                                    const SXMFilesInputRecord *pRecord,
                                    void *pUserData)
{
    int rc = SXM_E_OK;
    SxiFileType ftype;
    SxmCsvParser *pCsvParser = NULL;
    SxiCallbackData *pCallbackData = (SxiCallbackData *)pUserData;
    void *pData;
    size_t tDataSize;

    rc = sxi_parse_file_name(sdkfiles_get_file_name_pointer(pProps->pFileName),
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

    if (ftype == SXI_FILE_TYPE_LOG) {
        rc = sxm_csv_buffer_new(pData, tDataSize,
            SXI_BASELINE_LINE_SIZE_MAX,
            SXM_CSV_OPTION_DATA_OWNER | SXM_CSV_OPTION_NO_HEADER | 
            SXM_CSV_OPTION_IGNORE_QUOTES,
            SXI_BASELINE_SEPARATOR, &pCsvParser);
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
        SXIMetadataTypes sectionId = SXI_TFILE_SECT_MAX;
        SXIRootHeader *pHeader = NULL;
        SXMTFileStream *pStream = NULL;

        pHeader = (SXIRootHeader*)sxm_tfile_root(pCallbackData->pDbFile);
        if (NULL == pHeader) {
            WARN_SDK("Failed to get Root data");
            return SXM_E_ERROR;
        }

        rc = sxm_tstream_create(pCallbackData->pDbFile, &pStream);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to create stream (%s)", sxm_sdk_format_result(rc));
            return rc;
        }

        rc = sxm_csv_buffer_new(pData, tDataSize,
            SXI_BASELINE_LINE_SIZE_MAX,
            SXM_CSV_OPTION_DATA_OWNER | SXM_CSV_OPTION_NO_HEADER,
            SXI_BASELINE_SEPARATOR, &pCsvParser);
        if (SXM_E_OK != rc) {
            WARN_SDK("CSV parser creation failed");
            sxe_free(pData);
        }

        if (SXM_E_OK == rc) {

            int count = 0;

            switch (ftype) {
                case SXI_FILE_TYPE_TRAFFIC: {
                    rc = build_traffic(pStream, pCsvParser, &count, &version);
                    sectionId = SXI_TFILE_SECT_TRAFFIC;
                }
                break;

                case SXI_FILE_TYPE_TEAMS: {
                    rc = build_teams(pStream, pCsvParser, &count, &version);
                    sectionId = SXI_TFILE_SECT_TEAMS;
                }
                break;

                case SXI_FILE_TYPE_LEAGUES: {
                    rc = build_leagues(pStream, pCsvParser, &count, &version);
                    sectionId = SXI_TFILE_SECT_LEAGUES;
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
                    pHeader->meta_map[sectionId].count = (UINT16)count;
                    pHeader->meta_map[sectionId].version = (UINT16)version;
                    pHeader->meta_map[sectionId].idx = (UINT8)bstart;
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

/***************************************************************************//**
*
* The routine creates SXI metadata TFile
*
* \param[in] pFilesInput A structure containing references to input file names list
* \param[in] version A whole metadata file version defined by creator (or -1)
*
* \retval SXM_E_OK Success
* \retval SXM_E_INVAL Invalid input file or files
* \retval SXM_E_NOMEM Memory allocation failed
* \retval SXM_E_PIPE File operation failed
* \retval SXM_E_ERROR General error
*
******************************************************************************/
int sxi_build_tfile(const SXMFilesInput *pFilesInput,
    SXMMakePathCallback_t makePath, int version) {

    int rc = SXM_E_OK;
    SXMTFile *pDbFile = NULL;

    switch (0) { default: {

        SXMTFileStat st;
        SXIRootHeader *pHeader = NULL;
        SxiCallbackData data;

        /* Create empty DB file */
        pDbFile = sxm_tfile_create(SXI_TFILE_TYPE,
                                   SXI_MODULE_MANE,
                                   SXI_TFILE_NAME,
                                   SXI_FILE_FORMAT,
                                   SXI_TFILE_SCHEMA_VERSION,
                                   SXM_TFILE_VERSION,
                                   SXI_ROOT_SIZE,
                                   (uint)SXM_TFILE_DYNAMIC_NO_OF_BLOCKS,
                                   SXI_DB_BLOCK_SIZE, makePath, &rc);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to create DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_start(pDbFile);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to start DB transaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        pHeader = (SXIRootHeader*)sxm_tfile_root(pDbFile);
        if (NULL == pHeader) {
            WARN_SDK("Failed to get Root data");
            rc = SXM_E_ERROR;
            break;
        }

        data.pDbFile = pDbFile;

        /* Enumarate files */
        rc = sxm_files_input_enumerate(pFilesInput, "csv",
                                       sxi_files_input_callback,
                                       &data);
        if (rc != SXM_E_OK) {
            WARN_SDK("Input files enumeration failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        if (version != -1) {
            data.version = (UINT16)version;
        }

        DEBUG_SDK("Database version %d", data.version);
        rc =sxm_tfile_update_version(pDbFile, (uint)data.version);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to update DB version (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_commit(pDbFile);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to commit file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(pDbFile, &st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        if (st.fsize > SXI_DB_NUM_BLOCKS_MAX) {
            WARN_SDK("File is bigger than expected, %u blocks vs %d",
                      st.fsize, SXI_DB_NUM_BLOCKS_MAX);
        }

        print_tfile_statistics(SXI_MODULE_MANE, st);
    }}

    if (NULL != pDbFile) {
        sxm_tfile_close(pDbFile);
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
            TqlSxiTrafficRow tqlTrafficRow;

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
            TqlSxiTeamRow tqlTeamRow;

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
            TqlSxiLeagueRow leagueTqlRow;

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
 * Function    :  sxi_check_tfile
 *
 ********************************************************************************/
void sxi_check_tfile(const char *pQuery, SXMMakePathCallback_t makePath) {
    int i;
    const void *pBlock = NULL;
    const SXIRootHeader *root;
    SXMTFile *dbfile = NULL;
    SXMTqlStatement tql = NULL;
    SXMTFileStat st;

    switch (0) { default: {
        uint schema, bsize;
        int rc;
        if (pQuery) {
            if (SXM_E_OK != sxm_tql_statement(&tql, SXMTQL_DEFAULT_INTERFACE,
                pQuery, SXMTQL_SERVICE_TABLES))
            {
                WARN_SDK("failed to create statement for TQL query %s", pQuery);
                break;
            }
            else if (!tql) {
                break;
            }
        }

        dbfile = sxm_tfile_open_cust(SXI_TFILE_TYPE,
                                     SXI_MODULE_MANE,
                                     SXI_TFILE_NAME,
                                     "rb",
                                     SXI_FILE_FORMAT,
                                     &schema, makePath, &rc);
        if (NULL == dbfile) {
            WARN_SDK("failed to open DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(dbfile, &st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(SXI_MODULE_MANE, st);

        if (schema != SXI_TFILE_SCHEMA_VERSION) {
            WARN_SDK("Unsupported schema version %u", schema);
            break;
        }
        root = (const SXIRootHeader *) sxm_tfile_root(dbfile);
        if (!root) {
            WARN_SDK("failed to obtain root");
            break;
        }
        bsize = sxm_tfile_bsize(dbfile);

        if (!tql) {
            DEBUG_SDK("DB version is %u", root->version);
            DEBUG_SDK("Metadata map:");
        }
        for (i = 0; i < SXI_TFILE_SECT_MAX; ++i) {
            uint size = 0, bcount;
            
            switch(i) {
                case SXI_TFILE_SECT_TRAFFIC:
                    if (!tql) DEBUG_SDK("\tTraffic Markets: ");
                    size = sizeof(SXMTraffic);
                    break;
                case SXI_TFILE_SECT_LEAGUES:
                    if (!tql) DEBUG_SDK("\tLeagues: ");
                    size = sizeof(SXMLeague);
                    break;
                case SXI_TFILE_SECT_TEAMS:
                    if (!tql) DEBUG_SDK("\tTeams: ");
                    size = sizeof(SXMTeam);
                    break;
            };

            if (!tql) {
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
                case SXI_TFILE_SECT_TRAFFIC:
                    if ((tql && (SXM_E_OK == sxm_tql_query_table(tql, "markets"))) || !tql) {
                        check_traffic(tql, (const SXMTraffic*)pBlock, root->meta_map[i].count);
                    }
                    break;
                case SXI_TFILE_SECT_LEAGUES:
                    if ((tql && (SXM_E_OK == sxm_tql_query_table(tql, "leagues"))) || !tql) {
                        check_leagues(tql, (const SXMLeague*)pBlock, root->meta_map[i].count);
                    }
                    break;
                case SXI_TFILE_SECT_TEAMS:
                    if ((tql && (SXM_E_OK == sxm_tql_query_table(tql, "teams"))) || !tql) {
                        check_teams(tql, (const SXMTeam*)pBlock, root->meta_map[i].count);
                    }
                    break;
            };
            sxe_free((void*)pBlock);
        }
    }}

    if (tql) {
        sxm_tql_statement_destroy(tql);
        tql = NULL;
    }

    if (dbfile) {
        sxm_tfile_close(dbfile);
    }
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
#endif /* !SXM_USE_GEN8 */
