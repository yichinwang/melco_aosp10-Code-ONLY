/************************************************************************
 *                                                                      *
 *            CLI COMMAND                                               *
 *            ===========                                               *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *     Command Parser for SXM SDK Testbed (CLI)                         *
 *                                                                      *
 ************************************************************************/
#include "sxm_build.h"
#include "sxm_sdk_cli.h"
#include <time.h>

#define CLI_ARRAY_COUNT_MAX         (1024)

/** Defines the stop list size */
#define CLI_STOP_LIST_SIZE          (32)

/** Defines the history depth */
#define CLI_HISTORY_DEPTH           (32)

/************************************************************************
 *                                                                      *
 *            Internal implementation                                   *
 *            =======================                                   *
 *                                                                      *
 ************************************************************************/

/* The stoplist is used to clean up when multiple services are running */
static struct  
{
    int (*func)(void); //!< Stop function
    const char *msg; //!< Some message attached to the stop function
} stopList[CLI_STOP_LIST_SIZE]; //!< Stop list

/** The mask to reflect \p stopList utilization. The size of the mask (array)
 * is calculated taking into account number of elements kept by \p stopList
 */
static uint stopListMask[(CLI_ARRAY_SIZE(stopList) + sizeof(uint) * 8 - 1) / (sizeof(uint) * 8)];

/** Defines the history data keeper */
typedef struct {
    char command[CLI_COMMAND_LINE_LEN_MAX + 1];
} CliHistoryStackRecord;

typedef struct {
    size_t size;
    CliHistoryStackRecord records[CLI_HISTORY_DEPTH];
} CliHistoryStack;
static CliHistoryStack gHistory;

// These routines need access to the command table
static Value *help_command(CliParserDesc, int);
static int cli_run_file_script(CliParserDesc parserDesc);

static void cli_script_thread_func(void *pArg)
{
    cli_run_file_script((CliParserDesc)pArg);

    cli_parser_destroy_desc((CliParserDesc)pArg);

    return;
}

static Value *script_command(CliParserDesc parserDesc, int si)
{
    CliParserDesc newDesc = cli_parser_new_script_desc(parserDesc, si);
    int rc;

    if (NULL == newDesc)
    {
        CLI_RET_ERROR(PARSE_ERROR);
    }

    // Run script in the current thread
    rc = cli_run_file_script(newDesc);

    cli_parser_destroy_desc(newDesc);

    if (rc < 0)
    {
        CLI_RET_ERROR(PARSE_ERROR);
    }

    return NULL;
}

static Value *thread_command(CliParserDesc parserDesc, int si)
{
    CliParserDesc newDesc = cli_parser_new_script_desc(parserDesc, si);
    SXMThread_t tid;

    if (NULL == newDesc)
    {
        cli_parser_error("thread: Failed to create parser descriptor");
        CLI_RET_ERROR(PARSE_ERROR);
    }

    // Run script in the new thread
    if (sxm_thread_create(&tid, NULL, &cli_script_thread_func, newDesc) != 0)
    {
        cli_parser_error("thread: Failed to run new thread");
        cli_parser_destroy_desc(newDesc);
        CLI_RET_ERROR(PARSE_ERROR);
    }

    return NULL;
}

static Value *array_command(CliParserDesc parserDesc, int si)
{
    int iSize, iCount;
    size_t size, count;
    Array *pArray = NULL;

    ARG_INT(0, array_command, iSize);
    ARG_INT(1, array_command, iCount);
    size = (size_t)iSize;
    count = (size_t)iCount;

    if (size != 1 && size != 2 && size != 4)
    {
        cli_parser_error("array: element size must be 1, 2 or 4");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (count > CLI_ARRAY_COUNT_MAX)
    {
        cli_parser_error("array: element count must be 1..%d",
                         CLI_ARRAY_COUNT_MAX);
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    // Create new Array
    pArray = HEAPNEW(Array);
    pArray->size = (int)size;
    pArray->count = (int)count;
    pArray->array.b = (byte*)cli_heap_alloc(size * count);

    // Return Array value
    CLI_RET_ARRAY(pArray);
}

static Value *aset_command(CliParserDesc parserDesc, int si)
{
    Value *obj;
    Array *a;
    int ix, value;

    if ((obj = cli_parser_get(parserDesc, si)) == NULL ||
        obj->type != VALUE_ARRAY)
    {
        cli_parser_error("aset: first argument must be array variable");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    a = (Array *)obj->v.p;

    if (cli_parser_get_int(parserDesc, si+1, &ix) == 0 ||
        ix < 0 || ix > a->count)
    {
        cli_parser_error("aset: invalid index");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (cli_parser_get_int(parserDesc, si+2, &value) == 0)
    {
        cli_parser_error("aset: value expected");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (a->size == 1)
    {
        a->array.b[ix] = (byte)value;
    }
    else if (a->size == 2)
    {
        a->array.s[ix] = (ushort)value;
    }
    else
    {
        a->array.i[ix] = (uint)value;
    }

    return obj;
}

static Value *null_handle_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(si);

    CLI_RET_HANDLE(VALUE_OBJECT_UNDEFINED, NULL);
}

static Value *integer_command(CliParserDesc parserDesc, int si)
{
    int ret = 0;

    cli_parser_get_int(parserDesc, si, &ret);

    CLI_RET_INT(ret);
}

static Value *language_command(CliParserDesc parserDesc, int si) {
    int ret;
    char *lang;
    const char *lang_hint = "";
    SXMSdkConfig config;

    ARG_WORD(0, lang, lang);

    if (strcmp("en", lang) == 0)
    {
        config.lang = SXM_SDK_LANG_ENGLISH;
        lang_hint = "English";
    }
    else if (strcmp("fr", lang) == 0)
    {
        config.lang = SXM_SDK_LANG_FRENCH;
        lang_hint = "French";
    }
    else if (strcmp("sp", lang) == 0)
    {
        config.lang = SXM_SDK_LANG_SPANISH;
        lang_hint = "Spanish";
    }
    else {
        cli_parser_error("Invalid language argument '%s'", lang);
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    config.flags = SXM_SDK_CONFIG_LANGUAGE;
    ret = sxm_sdk_set_config(&config);
    if (ret != SXM_E_OK)
    {
        cli_sdk_error("sxm_sdk_set_config", ret);
    }
    else 
    {
        cli_printf("Language set to %s", lang_hint);
    }
    CLI_RET_INT(ret);
}

static Value *units_command(CliParserDesc parserDesc, int si) {
    int ret;
    char *units;
    const char *units_hint = "";
    SXMSdkConfig config;

    ARG_WORD(0, units, units);

    if (strcmp("m", units) == 0) {
        config.unit = SXM_SDK_UNIT_METRIC;
        units_hint = "metric";
    }
    else if (strcmp("i", units) == 0) {
        config.unit = SXM_SDK_UNIT_IMPERIAL;
        units_hint = "imperial";
    }
    else {
        cli_parser_error("Invalid units argument '%s'", units);
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    config.flags = SXM_SDK_CONFIG_UNIT;
    ret = sxm_sdk_set_config(&config);
    if (ret != SXM_E_OK)
    {
        cli_sdk_error("sxm_sdk_set_config", ret);
    }
    else 
    {
        cli_printf("Measurement units set to %s", units_hint);
    }
    CLI_RET_INT(ret);
}

static Value *mbr_command(CliParserDesc parserDesc, int si)
{
    SXMFLOAT llon, llat, ulon, ulat;

    if (cli_parser_get_fix(parserDesc, si,     &llon) &&
        cli_parser_get_fix(parserDesc, si + 1, &llat) &&
        cli_parser_get_fix(parserDesc, si + 2, &ulon) &&
        cli_parser_get_fix(parserDesc, si + 3, &ulat))
    {
        SXMMBR *p = HEAPNEW(SXMMBR);
        p->ll.lon = llon;
        p->ll.lat = llat;
        p->ur.lon = ulon;
        p->ur.lat = ulat;
        CLI_RET_OBJECT(VALUE_OBJECT_MBR, p);
    }

    cli_parser_error("mbr: invalid arguments");
    CLI_RET_ERROR(PARSE_E_ARG);
}

static Value *mbr_about_command(CliParserDesc parserDesc, int si)
{
    SXMPoint point;
    SXMFLOAT miles = 0;
    Value *ret;
    int rc = SXM_E_OK;

    ret = cli_parser_get(parserDesc, si);
    if (!ret) {
        cli_parser_error("mbr_about: arguments required");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    memset(&point, 0, sizeof(point));

    if (ret->type == VALUE_FIX) {
        if (!cli_parser_get_fix(parserDesc, si,     &point.lon) ||
            !cli_parser_get_fix(parserDesc, si + 1, &point.lat) ||
            !cli_parser_get_fix(parserDesc, si + 2, &miles)) {
            rc = PARSE_E_ARG;
        }
    }
    else if ((ret->type == VALUE_OBJECT) && (ret->subtype == VALUE_OBJECT_POINT)) {
        ptr pPoint = cli_parser_get_object_subtype(parserDesc, si, VALUE_OBJECT_POINT);

        if (pPoint) {
            point = *(SXMPoint *)pPoint;

            if (!cli_parser_get_fix(parserDesc, si + 1, &miles)) {
                rc = PARSE_E_ARG;
            }
        } else {
            rc = PARSE_E_ARG;
        }

    }

    if (rc == SXM_E_OK) {
        SXMMBR *p = HEAPNEW(SXMMBR);
        sxm_mbr_about(p, &point, miles);
        CLI_RET_OBJECT(VALUE_OBJECT_MBR, p);
    }
    else {
        cli_parser_error("mbr_about: invalid arguments");
        CLI_RET_ERROR(PARSE_E_ARG);
    }
}

static Value *point_command(CliParserDesc parserDesc, int si)
{
    SXMFLOAT lon, lat;

    if (cli_parser_get_fix(parserDesc, si,     &lon) &&
        cli_parser_get_fix(parserDesc, si + 1, &lat))
    {
        SXMPoint *p = HEAPNEW(SXMPoint);
        p->lon = lon;
        p->lat = lat;
        CLI_RET_OBJECT(VALUE_OBJECT_POINT, p);
    }

    cli_parser_error("point: invalid arguments");
    CLI_RET_ERROR(PARSE_E_ARG);
}

static Value *say_command(CliParserDesc parserDesc, int si)
{
    Value *ret;
    char ctemp[512];

    ctemp[0] = '\0';
    while ((ret = cli_parser_get(parserDesc, si++)) != NULL)
    {
        if (ret->type == VALUE_ERROR)
        {
            cli_prints(ctemp, "Error=%d", ret->v.i);
        }
        else if (ret->type == VALUE_INT)
        {
            cli_prints(ctemp, "%d", ret->v.i);
        }
        else if (ret->type == VALUE_TIME_T)
        {
            cli_prints(ctemp, "%lld", (long long int)ret->v.t);
        }
        else if (ret->type == VALUE_FIX)
        {
#if SXM_USE_FIX
            char fb[SXM_FIXED_DISPLAY_BUFFER_SIZE];
            cli_prints(ctemp, "%s ", sxm_fix_sprint(fb, ret->v.f));
#else
            cli_prints(ctemp, "%f", ret->v.f);
#endif
        }
        else if (ret->type == VALUE_WORD    ||
                 ret->type == VALUE_QSTRING ||
                 ret->type == VALUE_STRING)
        {
            cli_prints(ctemp, "%s", ret->v.s);
        }
        else
        {
            cli_prints(ctemp, "O[%d](%p)", ret->subtype, ret->v.p);
        }
    }

    cli_log(CLI_LOG_OUTPUT_CONSOLE, ctemp);
    return ret;
}

static Value *sleep_command(CliParserDesc parserDesc, int si)
{
    int time;

    ARG_INT(0, sleep_command, time);

    sxm_sleep((uint)time);

    return NULL;
}

#ifndef SXM_USE_SMS
static Value *time_command(CliParserDesc parserDesc, int si)
{
    Value *ret = cli_parser_get(parserDesc, si);
    SXMTime t;

    if (ret)
    {
        if (ret->type == VALUE_INT)
        {
            sxm_time_decode((SXMTime_t)ret->v.i, &t);
            cli_printf("%d = %04d/%02d/%02d %02d:%02d:%02d",
                ret->v.i, t.year, t.mon, t.day, t.hour, t.min, t.sec);
        }
        else if (ret->type == VALUE_WORD)
        {
            SXMTime_t now = 0U;
            int offset = 0;
            memset(&t, 0, sizeof(t));
            if (strcmp("local", ret->v.s) == 0)
            {
                now = sxm_time_now();
                offset = sxm_time_get_utc_offset();
            }
            else if (strcmp("utc", ret->v.s) == 0)
            {
                now = sxm_time_now_utc();
            }
            else {
                cli_parser_error("time: invalid argument %s", ret->v.s);
                CLI_RET_ERROR(PARSE_E_ARG);
            }
            if (now == 0U) {
                cli_sdk_error("Time is unknown", SXM_E_STATE);
                CLI_RET_ERROR(SXM_E_STATE);
            }
            sxm_time_decode(now, &t);
            cli_printf("%d = %04d/%02d/%02d %02d:%02d:%02d (UTC%4d)",
                now, t.year, t.mon, t.day, t.hour, t.min, t.sec, offset);
        }
        else if (ret->type == VALUE_QSTRING)
        {
            memset(&t, 0, sizeof(t));
            
            sscanf(ret->v.s, "%hu/%hhu/%hhu %hhu:%hhu",
                &t.year, &t.mon, &t.day, &t.hour, &t.min);

            if ((t.mon > 0) && (t.mon <= 12))
            {
                cli_printf("%s = %u", ret->v.s, sxm_time_encode(&t));
            }
            else
            {
                cli_parser_error("time: invalid argument");
                CLI_RET_ERROR(PARSE_E_ARG);
            }
        }
        else
        {
            cli_parser_error("time: invalid argument");
            CLI_RET_ERROR(PARSE_E_ARG);
        }
    }
    else
    {
        cli_printf("Current Time in Sec = %u", time(NULL));
    }

    return NULL;
}

static Value *exit_command(CliParserDesc parserDesc, int si)
{
    int rc = 0;

    cli_parser_get_int(parserDesc, si, &rc);

#if (!SXM_USE_GEN8)
    sxm_audio_stop(SXI_PWR_MODE_DOWN);
#endif
    sxm_sdk_stop();
    cli_parser_term();
    cli_log_close();

    exit(rc);
}

static Value *quit_command(CliParserDesc parserDesc, int si)
{
    int rc = 0;

    cli_parser_get_int(parserDesc, si, &rc);

    cli_parser_term();
    cli_log_close();

    exit(rc);
}

static Value *random_command(CliParserDesc parserDesc, int si)
{
    int minVal, maxVal;
    int ret;

    ARG_INT(0, random, minVal);
    ARG_INT(1, random, maxVal);

    if (minVal > maxVal)
    {
        cli_parser_error("random: max value must be"
            " greater than or equal to min value");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    ret = minVal + (rand() % (maxVal - minVal + 1));

    CLI_RET_INT(ret);
}

static Value * history_command(CliParserDesc parserDesc, int si) {
    int ret = 0;
    size_t record;
    size_t start = (gHistory.size > CLI_ARRAY_SIZE(gHistory.records)) ? (gHistory.size - CLI_ARRAY_SIZE(gHistory.records)) : 0U;

    ARG_INT_OPT(0, size_t, record, -1);
    if (record == (size_t)-1) {
        for (; start < gHistory.size; ++start) {
            cli_printf("%3d   %s", (unsigned int)start, &gHistory.records[start % CLI_ARRAY_SIZE(gHistory.records)].command[0]);
        }
    }
    else if ((gHistory.size > 0) && (start <= record) && (record < gHistory.size)) {
        cli_printf("%s", &gHistory.records[record % CLI_ARRAY_SIZE(gHistory.records)].command[0]);
    }
    else {
        cli_error("Record %u not found", (unsigned int)record);
        ret = PARSE_E_ARG;
    }
    CLI_RET_INT(ret);
}

static Value *inc_command(CliParserDesc parserDesc, int si)
{
    Value *pRetVal = cli_parser_get(parserDesc, si);

    if (NULL == pRetVal || pRetVal->type != VALUE_INT)
    {
        cli_parser_error("inc: Integer argument expected");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    pRetVal->v.i++;

    return pRetVal;
}

static Value *dec_command(CliParserDesc parserDesc, int si)
{
    Value *pRetVal = cli_parser_get(parserDesc, si);

    if (NULL == pRetVal || pRetVal->type != VALUE_INT)
    {
        cli_parser_error("dec: Integer argument expected");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    pRetVal->v.i--;

    return pRetVal;
}
#else

static Value *exit_command(CliParserDesc parserDesc, int si) {
    cli_printf("Exiting menu");
    return NULL;
}

#endif

static Prefix top_level_commands[] =
{
#if SXM_USE_APOGEE
    {"apogee", cli_apogee_command, "control the Apogee traffic service"},
#endif
    {"array", array_command, "[size] [count]  create an empty array"},
    {"aset", aset_command, "[array] [index] [value]  set an array element"},
    {"audio", cli_audio_command, "control the audio service"},
    {"baseline_dir", cli_baseline_dir_command, "set/show baseline dir (changes are on next audio start)"},
#if SXM_USE_CANFUEL
    {"canfuel", cli_canfuel_command, "control the Canadian fuel service"},
#endif
#if (SXM_USE_CCLOGO)
    {"cclogo", cli_cclogo_command, "test the Channel and Category Logo service"},
#endif
#if SXM_USE_BCATIMAGE
    {"bcatimage", cli_bcatimage_command, "test the Background Category Image service"},
#endif
#if SXM_USE_SPORTSLOGO
    {"sportslogo", cli_sportslogo_command, "test the Sports Logo service"},
#endif
#if SXM_USE_GMD
    {"gmd", cli_gmd_command, "control the Global Metadata service"},
#endif
#ifndef SXM_USE_SMS
    {"dec", dec_command, "[val]  decrement integer value"},
#endif
    {"dir", cli_dir_command, "set/show working dir (changes are on next audio start)"},
#ifdef SXM_ENGMODE
    {"eng", cli_eng_command, "for SXM use only"},
#endif
#if SXM_USE_EPG
    {"epg", cli_epg_command, "control the EPG service"},
#endif
    {"epoch", cli_epoch_bias_command, "[bias] set epoch bias"},
#if SXM_USE_EV
    {"ev", cli_ev_command, "control the EV service"},
#endif
    {"exit", exit_command, "<N>  leave the CLI (cleanly)"},
#if SXM_USE_FISHMAP
    {"fishmap", cli_fishmap_command, "control the fishmap service"},
#endif
#if SXM_USE_FUEL
    {"fuel", cli_fuel_command, "control the fuel service"},
#endif
#if SXM_USE_FWU
    {"fwu", cli_fwu_command, "control firmware update service"},
#endif
#if SXM_USE_FWU8
    {"fwu8", cli_fwu8_command, "control firmware update service"},
#endif
#if SXM_USE_FCADS8
    { "fcads8", cli_fcads8_command, "control FCADS update service" },
#endif
#if SXM_USE_GD
    {"gd", cli_gd_command, "control Generic Data service"},
#endif
    {"handle", null_handle_command, "create a new handle variable"},
    {"help", help_command, "print this text"},
#if SXM_USE_IGS
    {"igs", cli_igs_command, "control the IGS service"},
#endif
    {"history", &history_command, "shows the history"},
#ifndef SXM_USE_SMS
    {"inc", inc_command, "[val]  increment integer value"},
#endif
    {"integer", integer_command, "<N>  create a new integer variable"},
#if SXM_USE_IVSM
    {"ivsm", cli_ivsm_command, "control the IVSM service"},
#endif
    {"language", language_command, "[val] set sdk language (en:English, sp:Spanish, fr:French)"},
#if(!SXM_USE_GEN8)
    {"link", cli_link_command, "control the UART link layer"},
#endif
#if SXM_USE_SXI
    {"list", cli_list_command, "display contents of global data lists"},
#endif
    {"log", cli_log_command, "<file name/path>  control log output"},
    {"mbr", mbr_command, "[llon] [llat] [ulon] [ulat]  create an MBR object"},
    {"mbr_about", mbr_about_command, "{[lon] [lat] | [point]} [miles]  create an MBR object based on center point distance around it"},
#if SXM_USE_MOVIES
    {"movies", cli_movies_command, "control the movies service"},
#endif
    {"null", null_handle_command, "create a NULL pointer"},
    {"output", cli_output_command, "control console output"},
    {"pal", cli_pal_command, "control the PAL interface"},
#if SXM_USE_PARKING
    {"parking", cli_parking_command, "control the parking service"},
#endif
#if SXM_USE_PHONETICS
    {"phonetics", cli_phonetics_command, "control the phonetics service"},
#endif
#if SXM_USE_PIX
    {"pix", cli_pix_command, "control the pix service"},
#endif
    {"point", point_command, "[lon] [lat]  create a point object"},
#if SXM_USE_PROMO
    {"promo", cli_promo_command, "control the promo service"},
#endif
#ifndef SXM_USE_SMS
    {"port", cli_port_command, "set/show serial port name (changes are on next audio start)"},
    {"quit", quit_command, "<N>  leave the CLI (do not shutdown)"},
    {"random", random_command, "[min value] [max value]  returns random value in range specified"},
#endif
#if SXM_USE_RFD
    {"rfd", cli_rfd_command, "examine RFD data"},
#endif
#if SXM_USE_SAFETY
    {"safety", cli_safety_command, "control the safety service"},
#endif
    {"say", say_command, "<anything>  echo the rest of the line"},
    {"script", script_command, "[file name/path]  run script from a file specified"},
    {"sdk", cli_sdk_command, "control the SDK"},
#if !defined(SXM_USE_SDKFILES) || (defined(SXM_USE_SDKFILES) && (SXM_USE_SDKFILES != 0))
    {"sdkfiles", cli_sdkfiles_command, "control sdkfiles generation"},
#endif
    {"show", cli_show_command, "[name]  display a variable or structure"},
    {"sleep", sleep_command, "[N]  sleep for N seconds"},
#if SXM_USE_SPORTS
    {"sports", cli_sports_command, "control the sports service"},
#endif
#if SXM_USE_STOCKS
    {"stocks", cli_stocks_command, "control the stocks service"},
#endif
#if SXM_USE_SXI

#if (SXM_USE_GEN8)
    {"sxi8", cli_sxi8_dispatch, "control the SXi8 layer"},

#else
    {"sxi", cli_sxi_command, "control the SXi layer"},
#endif

#endif
    {"thread", thread_command, "[file name/path]  run script in a separate thread"},
#ifndef SXM_USE_SMS
    {"time", time_command, "[utc|local|offset|<time value in sec>] test the time routines"},
#endif
#if SXM_USE_TRAFFIC
    {"traffic", cli_traffic_command, "control the SXM Traffic service"},
#endif
    {"units", units_command, "[val]  set sdk measurement units (i:Imperial, m:Metric)"},
#if SXM_USE_V2V
    {"v2v", cli_v2v_command, "control the v2v service [AN EXPERIMENTAL SERVICE]"},
    {"v2vcrl", cli_v2vcrl_command, "control the v2v CRL service [AN EXPERIMENTAL SERVICE]"},
#endif
#if SXM_USE_WBMD
    {"wbmd", cli_wbmd_command, "test the wideband metadata service"},
#endif
#if SXM_USE_WXAGW
    {"wxagw", cli_wxagw_command, "control the wxagw service"},
#endif
#if SXM_USE_WXALERTS
    {"wxalerts", cli_wxalerts_command, "control the wxalerts service"},
#endif
#if SXM_USE_WXMA
    {"wxma", cli_wxma_command, "control the wxma service"},
#endif
#if SXM_USE_WXTAB
    {"wxtab", cli_wxtab_command, "control the wxtab service"},
#endif
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(top_level_commands);
    cli_parser_print_help();
    return NULL;
}

static int cli_run_file_script(CliParserDesc parserDesc)
{
    char *fileName = cli_parser_get_filename(parserDesc);
    char strBuf[CLI_COMMAND_LINE_LEN_MAX + 1];
    const char *pFullPath = NULL;
    SXM_FILE *pInputFile = NULL;
    int ret;

    if (NULL == fileName)
    {
        cli_parser_error("ERROR: Script file name is not specified");
        return -1;
    }

    pFullPath = cli_get_file_path(&strBuf[0],
                                  CLI_COMMAND_LINE_LEN_MAX,
                                  fileName);
    if (NULL == pFullPath) {
        cli_error("Failed to build full path for '%s'", fileName);
        return -1;
    }

    pInputFile = sxm_fopen(pFullPath, "rb");
    if (NULL == pInputFile)
    {
        cli_parser_error("Failed to open file '%s'", pFullPath);
        return -1;
    }

    cli_log(CLI_LOG_OUTPUT_FILE,
            "Running script: %s",
            fileName);

    // Loop while input reading and executing commands
    do
    {
        if (sxm_fgets(strBuf, sizeof(strBuf), pInputFile) != NULL)
        {
            ret = cli_parser_process_line(parserDesc,
                                          strBuf,
                                          top_level_commands);
        }
        else
        {
            // Normal exit (end of file)
            ret = 0;
        }

    } while (ret > 0);

    cli_log(CLI_LOG_OUTPUT_FILE,
            "Exiting script: %s (%d)",
            fileName, ret);

    sxm_fclose(pInputFile);

    if (ret < 0)
    {
        cli_parser_error("Script '%s' failed with result %d",
                         fileName, ret);
    }

    return ret;
}

/************************************************************************
 *                                                                      *
 *            External functions                                        *
 *            ==================                                        *
 *                                                                      *
 ************************************************************************/

int cli_run_console_script(void)
{
    int ret;

    // Loop while input reading and executing commands
    do
    {
        char cmdBuffer[CLI_COMMAND_LINE_LEN_MAX + 1];
        sxm_printf("$> ");
        if (sxm_fgets(&cmdBuffer[0], sizeof(cmdBuffer), sxm_stdin()) == NULL)
        {
            ret = 0;
            break;
        }
        /* Stash the record */
        cli_strtrim(&cmdBuffer[0]);
        if ((cmdBuffer[0] != '\0') && (cli_strstarts(&cmdBuffer[0], "history") == 0) && (cli_strstarts(&cmdBuffer[0], "help") == 0))
        {
            CliHistoryStackRecord* pRecord = &gHistory.records[gHistory.size % CLI_ARRAY_SIZE(gHistory.records)];
            memcpy(&pRecord->command[0], &cmdBuffer[0], sizeof(cmdBuffer));
            gHistory.size++;
        }
        ret = cli_process_console_line(NULL, &cmdBuffer[0]);

        // Ignore command execution error
        if (ret < 0)
        {
            ret = 1;
        }

    } while (ret > 0);

    return ret;
}

int cli_process_console_line(CliParserDesc parserDesc, char *in)
{
    return cli_parser_process_line(parserDesc, in, top_level_commands);
}

//  stop list

void cli_stoplist_push_func(int (*stop)(void), const char *msg)
{
    size_t i, empty = CLI_ARRAY_SIZE(stopList);

    for (i = 0; i < CLI_ARRAY_SIZE(stopList); ++i)
    {
        if (CLI_BITP(stopListMask, i))
        {
            if (stopList[i].func == stop)
                return;
        }
        else 
        {
            empty = i;
        }
    }

    if (empty != CLI_ARRAY_SIZE(stopList))
    {
        stopList[empty].func = stop;
        stopList[empty].msg = msg;
        CLI_BITS(stopListMask, empty);
    }
}

void cli_stoplist_remove(int (*stop)(void))
{
    size_t i;
    for (i = 0; i < CLI_ARRAY_SIZE(stopList); ++i)
    {
        if (CLI_BITP(stopListMask, i) && (stopList[i].func == stop))
        {
            CLI_BITC(stopListMask, i);
            stopList[i].func = NULL;
            stopList[i].msg = NULL;
            return;
        }
    }
    cli_printf("Has no function %p to remove");
}

void cli_stoplist_do(void)
{
    size_t i;
    cli_printf("Executing stop list item");
    
    for (i = 0; i < CLI_ARRAY_SIZE(stopList); ++i)
    {
        if (CLI_BITP(stopListMask, i) && stopList[i].func)
        {
            int rc;
            cli_printf("[%d] Calling %s", i, stopList[i].msg);
            rc = stopList[i].func();
            cli_printf("Finished with rc=%d", rc);
        }
    }

    memset(stopList, 0, sizeof(stopList));
    memset(stopListMask, 0, sizeof(stopListMask));
}
