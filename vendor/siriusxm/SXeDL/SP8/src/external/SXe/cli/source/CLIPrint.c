/************************************************************************
 *                                                                      *
 *            CLIPrint.c                                                *
 *            ==========                                                *
 *                                                                      *
 *  Copyright 2013 Sirius XM Radio, Inc.                                *
 *  All Rights Reserved.                                                *
 *  Licensed Materials - Property of Sirius XM Radio, Inc.              *
 *                                                                      *
 ************************************************************************/

#include <sxm_build.h>
#include "sxm_sdk_cli.h"
#include <stdarg.h>
#include <sxm_stdtrace.h>

/* Console output flag */
static BOOL console_output_enabled = TRUE;
/* Console timestamp output flag */
static BOOL console_timestamp_enabled = SXM_CLI_TIME_STAMP_PUT;
/* SID output flag */
static BOOL console_print_sid = FALSE;

#ifdef WIN32
#include <Windows.h>
#else /* #ifdef WIN32 */
#include <time.h>
#include <errno.h>
#include <string.h>
#endif /* #ifdef WIN32 ... #else ... */

static int cli_print_timestamp(char *pBuf, size_t bufSize) {
    SXMTimeSpec ts;
    unsigned long hh, mm, ss;
    int ret = 0;

    sxm_clock_gettime(SXM_PAL_CLOCK_REAL, &ts);
    ss = (unsigned long)(ts.tv_sec % (24 * 3600));
    hh = ss / 3600;
    mm = (ss % 3600) / 60;
    ss %= 60;

    ret = sxm_snprintf(pBuf, bufSize,
                    "%02lu:%02lu:%02lu.%06lu|",
                    hh, mm, ss, ts.tv_nsec / 1000);
    if ((ret < 0) || (ret >= (int)bufSize)) {
        ret = 0;
    }
    return ret;
}

#if defined(SXM_USE_SMS)
#include "osal.h"
/* Log file descriptor */
static FILE *log_file = NULL;

/* All output except for the command prompt comes through this routine
   it is patched into an OSAL call for SMS */
static int cli_output(const char *text)
{
    return OSAL.iPuts(text);
}
#else /* #if defined(SXM_USE_SMS) */
/* Log file descriptor */
static SXM_FILE *log_file = NULL;

/* All output except for the command prompt comes through this routine
   it is patched into an OSAL call for SMS */
#include <stdio.h>
static int cli_output(const char *text)
{
    if (NULL != log_file) {
        sxm_fputs(text, log_file);
        sxm_fputs("\n", log_file);
    }

    return sxm_puts(text);
}
#endif /* #if defined(SXM_USE_SMS) ... #else ... */

int cli_puts(const char* text)
{
    return cli_printf("%s", text);
}

int cli_printf(const char *fmt, ...) {

    int ret = 0;

    if (TRUE == console_output_enabled) {

        va_list args;

        va_start(args, fmt);

        ret = cli_vprintf(fmt, args);

        va_end(args);
    }

    return ret;
}

int cli_vprintf(const char *fmt, va_list args) {

    int ret = 0;
    int numPrinted = 0;
    char tmpBuf[CLI_PBUFFER_SIZE];
    int remainingSize = CLI_PBUFFER_SIZE;

    if (TRUE == console_timestamp_enabled) {
        numPrinted += cli_print_timestamp(&tmpBuf[numPrinted],
                                          (size_t)remainingSize);
        remainingSize -= numPrinted;
    }

    numPrinted = sxm_vsnprintf(&tmpBuf[numPrinted],
                               (size_t)remainingSize,
                               fmt, args);
    if (numPrinted > 0) {
        tmpBuf[CLI_PBUFFER_SIZE - 1] = '\0';
        ret = cli_output(tmpBuf);
    }

    return ret;
}

int cli_printf_for_sid(ushort sid, char *fmt, ...) {

    int ret = 0;

    if (TRUE == console_output_enabled) {

        char tmpBuf[CLI_PBUFFER_SIZE];
        char *pBufPtr = &tmpBuf[0];
        int numPrinted = 0;
        int remainingSize = CLI_PBUFFER_SIZE;
        va_list args;

        if (TRUE == console_print_sid) {
            numPrinted = snprintf(pBufPtr, (size_t)remainingSize, "SID:%4u|", sid);
            if ((numPrinted > 0) && (numPrinted < remainingSize)) {
                pBufPtr += numPrinted;
                remainingSize -= numPrinted;
            }
            else {
                numPrinted = 0;
            }
        }

        if (TRUE == console_timestamp_enabled) {
            numPrinted = cli_print_timestamp(pBufPtr,
                                             (size_t)remainingSize);
            if ((numPrinted > 0) && (numPrinted < remainingSize)) {
                pBufPtr += numPrinted;
                remainingSize -= numPrinted;
            }
            else {
                numPrinted = 0;
            }
        }

        va_start(args, fmt);

        numPrinted = vsnprintf(pBufPtr,
                               (size_t)remainingSize,
                               fmt, args);
        if (numPrinted > 0) {
            tmpBuf[CLI_PBUFFER_SIZE - 1] = '\0';
            ret = cli_output(tmpBuf);
        }

        va_end(args);
    }

    return ret;
}

static void cli_prefix_output(const char *pPrefix, const char *pFmt, va_list argList)
{
    char tmpBuf[CLI_PBUFFER_SIZE];
    char *pBufPtr = &tmpBuf[0];
    int numPrinted = 0;
    int remainingSize = CLI_PBUFFER_SIZE;

    numPrinted = snprintf(pBufPtr, (size_t)remainingSize, "%s|", pPrefix);
    if ((numPrinted <= 0) || (numPrinted >= remainingSize)) {
        numPrinted = 0;
    }
    else {
        pBufPtr += numPrinted;
        remainingSize -= numPrinted;
    }

    if (TRUE == console_timestamp_enabled) {
        numPrinted = cli_print_timestamp(pBufPtr,
                                         (size_t)remainingSize);
        if ((numPrinted > 0) && (numPrinted < remainingSize)) {
            pBufPtr += numPrinted;
            remainingSize -= numPrinted;
        }
        else {
            numPrinted = 0;
        }
    }

    numPrinted = vsnprintf(pBufPtr, (size_t)remainingSize, pFmt, argList);
    if (numPrinted > 0) {
        tmpBuf[CLI_PBUFFER_SIZE - 1] = '\0';
        cli_output(&tmpBuf[0]);
    }

    return;
}

void cli_sdk_error(const char *msg, int rc)
{
    cli_log(CLI_LOG_OUTPUT_ALL,
            "SDK ERROR: %s: %s",
            msg, sxm_sdk_format_result(rc));
}

void cli_parser_error(const char *fmt, ...)
{
    va_list args;
    va_start(args, fmt);
    cli_prefix_output("PARSER ERROR", fmt, args);
    va_end(args);
}

void cli_error(const char *fmt, ...)
{
    va_list args;
    va_start(args, fmt);
    cli_prefix_output("ERROR", fmt, args);
    va_end(args);
}

void cli_print_help_line(const char *fmt, ...)
{
    if (TRUE == console_output_enabled) {

        char temp[CLI_PBUFFER_SIZE];
        va_list ap;

        va_start(ap, fmt);
        sxm_vsnprintf(temp, sizeof(temp), fmt, ap);
        temp[CLI_PBUFFER_SIZE - 1] = '\0';
        va_end(ap);

        cli_output(temp);
    }
}

void cli_prints(char *buffer, const char *fmt, ...)
{
    va_list ap;

    va_start(ap, fmt);
    vsprintf(buffer + strlen(buffer), fmt, ap);
    va_end(ap);
}

void cli_print_status(const char *module, int type, int param)
{
    switch(type) {
    case SXM_CALLBACK_ERROR:
        cli_printf("*** %s Service Reports Error %s", module, sxm_sdk_format_result(param));
        break;
    case SXM_CALLBACK_SUBS:
        if  (param == SXM_SUBS_NONE)
            cli_printf("=>> %s Service is unsubscribed", module);
        else if  (param == SXM_SUBS_PARTIAL)
            cli_printf("=>> %s Service is only partially subscribed", module);
        else if  (param == SXM_SUBS_FULL)
            cli_printf("=>> %s Service is fully subscribed", module);
        else
            cli_printf("=>> %s Service.  Subscription State %d", module, param);
        break;
    case SXM_CALLBACK_DB_UPDATED:
        cli_printf("=>> %s Service's database is updated", module);
        break;
    case SXM_CALLBACK_PROGRESS:
        if (param < 0) {
            cli_printf("=>> %s Service. Progress is UNKNOWN (%d)", module, param);
        } else {
            cli_printf("=>> %s Service. Progress is %5.1f%%", module, param / 10.0);
        }
        break;
#if (!SXM_USE_GEN8)
    case SXM_CALLBACK_FWU_PROGRESS:
        cli_printf("=>> %s Service. Programming is %5.1f%% complete", module, param / 10.0);
       break;
    case SXM_CALLBACK_FWU_RESULT:
        cli_printf("=>> %s Service. Programming result is %s", module, sxm_sdk_format_result(param));
        break;
#endif
#if SXM_USE_FCADS8
    case SXM_CALLBACK_FCADS_PROGRESS:
    {
        SXMModuleFCADS8ProgressObject fcads8_progress;
        int rc;

        /* display incremental progress as percent complete */
        cli_printf("=>> %s Service. Downloading is %5.1f%% complete", module, param / 10.0);

        /* retrieve progress metrics */
        rc = sxm_fcads_progress(&fcads8_progress);
        if (SXM_E_OK == rc)
        {
            show_fcads8_progress(&fcads8_progress);
        }
        else if (SXM_E_NOENT == rc)
        {
            cli_sdk_error("No detailed progress metrics reported yet", rc);
        }
        else
        {
            cli_sdk_error("Error: sxm_fwu8_progress() failed", rc);
        }

    }
        break;

    case SXM_CALLBACK_FCADS_RESULT:
        cli_printf("=>> %s Service. Programming result is %s", module, sxm_sdk_format_result(param));
        break;
#endif
    case SXM_CALLBACK_TIER:
        cli_printf("=>> %s Service. Tier %d status changed to %d", module, param & 0xFF, param >> 8);
        break;
    default:
        cli_printf("=>> %s Service Updated type %d param %d", module, type, param);
    }

    return;
}

void cli_print_help(Prefix *c)
{
    int idx;
    size_t cmdLen = 0, cmdLenMax = 0;

    /* Calculate max len */
    for (idx = 0; c[idx].prefix; idx++)
    {
        cmdLen = strlen(c[idx].prefix);
        if (cmdLen > cmdLenMax)
        {
            cmdLenMax = cmdLen;
        }
    }

    /* Print help lines */
    for (idx = 0; c[idx].prefix; idx++)
    {
        cli_print_help_line("%*s %s", cmdLenMax + 1,
                            c[idx].prefix, c[idx].helpline);
    }
}

void cli_output_enable(BOOL enabled)
{
    console_output_enabled = enabled;
    return;
}

void cli_sxe_log(void *ctx,
                 SxmDebugArea debugArea,
                 SxmDebugType debugType,
                 const char *logTag,
                 const char *extTag,
                 const char *prefix,
                 const char *function,
                 const char *logMessage)
{
    UNUSED_VAR(ctx);

    cli_printf("%s|%s|%-10s|%s|%s|%s|%s",
        sxm_sdk_debug_area_text(debugArea),
        sxm_sdk_debug_type_text(debugType),
        logTag, prefix, function, logMessage, extTag);

    return;
}

/* Console output control */
static Value *output_help_command(CliParserDesc parserDesc, int si);

static Value *output_enable_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_output_enable(TRUE);

    return NULL;
}

static Value *output_disable_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_output_enable(FALSE);

    return NULL;
}

static Value *output_time_command(CliParserDesc parserDesc, int si)
{
    if (cli_parser_word(parserDesc, si, "on"))
    {
        console_timestamp_enabled = TRUE;
        cli_printf("Timestamp printout is now enabled.");
    }
    else if (cli_parser_word(parserDesc, si, "off"))
    {
        console_timestamp_enabled = FALSE;
        cli_printf("Timestamp printout is now disabled.");
    }
    else
    {
        cli_parser_error("Invalid argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    return NULL;
}

static Value *output_sid_command(CliParserDesc parserDesc, int si)
{
    if (cli_parser_word(parserDesc, si, "on"))
    {
        console_print_sid = TRUE;
        cli_printf("SID printout is now enabled.");
    }
    else if (cli_parser_word(parserDesc, si, "off"))
    {
        console_print_sid = FALSE;
        cli_printf("SID printout is now disabled.");
    }
    else
    {
        cli_parser_error("Invalid argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    return NULL;
}

static Prefix output_commands[] =
{
    {"disable", output_disable_command, "          Disable console output"},
    {"enable",  output_enable_command,  "          Enable console output"},
    {"time",    output_time_command,    "[on|off]  Enable/Disable timestamps in console output"},
    {"sid",     output_sid_command,     "[on|off]  Enable/Disable SID output in some commands"},
    {"help",    output_help_command,    "          Print this text"},
    {NULL, NULL, NULL}
};

static Value *output_help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(output_commands);
    return NULL;
}

Value *cli_output_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "output", si, output_commands);
}

/* Log output control */

#define SXM_CLI_LOG_AUTO_FILENAME_FORMAT    "CliLog_%04u-%02u-%02u_%02uh%02um%02us.txt"

void cli_log_open(const char *pFileName)
{
    if (NULL != log_file)
    {
        cli_printf("WARNING: Logging is already started");
    }
    else
    {
        char fullPathBuf[CLI_MAX_PATH + 1];
        const char *pFullPath;
        if (NULL != pFileName) {
            pFullPath = cli_get_file_path(&fullPathBuf[0],
                                          CLI_MAX_PATH, pFileName);
        }
        else {
            /* Build file name using current timestamp */
            pFullPath = cli_get_file_path(&fullPathBuf[0], CLI_MAX_PATH, "");
            if (NULL != pFullPath) {
                SXMTime currTime;
                size_t pathLen = strlen(pFullPath);

                cli_get_system_time(NULL, &currTime);
                snprintf(&fullPathBuf[pathLen], CLI_MAX_PATH - pathLen,
                         SXM_CLI_LOG_AUTO_FILENAME_FORMAT,
                         currTime.year, currTime.mon, currTime.day,
                         currTime.hour, currTime.min, currTime.sec);
                fullPathBuf[CLI_MAX_PATH] = '\0';
            }
        }

        if (NULL == pFullPath) {
            cli_error("Failed to build full path for '%s'", pFileName);
        }
        else {
            log_file = sxm_fopen(pFullPath, "w");
            if (NULL == log_file)
            {
                cli_error("Failed to open file: %s", pFullPath);
            }
        }
    }

    return;
}

void cli_log_close(void)
{
    if (NULL != log_file)
    {
        sxm_fclose(log_file);
        log_file = NULL;
    }

    return;
}

void cli_log(CLI_LOG_OUTPUT output, const char *fmt, ...)
{
    char temp[CLI_PBUFFER_SIZE];
    va_list ap;

    va_start(ap, fmt);
    sxm_vsnprintf(temp, sizeof(temp), fmt, ap);
    temp[CLI_PBUFFER_SIZE - 1] = '\0';
    va_end(ap);

    if ((0 != (CLI_LOG_OUTPUT_FILE & output)) && (NULL != log_file))
    {
        sxm_fputs(temp, log_file);
        sxm_fputs("\n", log_file);
    }

    if (0 != (CLI_LOG_OUTPUT_CONSOLE & output))
    {
        sxm_puts(temp);
    }

    return;
}

static Value *log_help_command(CliParserDesc parserDesc, int si);

static Value *log_start_command(CliParserDesc parserDesc, int si)
{
    cli_log_open(cli_parser_get_any_string(parserDesc, si));
    return NULL;
}

static Value *log_stop_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_log_close();
    return NULL;
}

static Prefix log_commands[] =
{
    {"help",  log_help_command,  "            Print this text"},
    {"start", log_start_command, "[filename]  Start logging to a file specified (owerwrite existing file)"},
    {"stop",  log_stop_command,  "            Stop logging (close opened log)"},
    {NULL, NULL, NULL}
};

static Value *log_help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(log_commands);
    return NULL;
}

Value *cli_log_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "log", si, log_commands);
}
