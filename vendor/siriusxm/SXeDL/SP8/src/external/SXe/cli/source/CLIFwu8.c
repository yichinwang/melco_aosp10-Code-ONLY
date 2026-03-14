/************************************************************************
 *                                                                      *
 *            CLI_Fwu8.C                                                *
 *            ============                                              *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Test Program for the SXM Firmware Update SDK                      *
 *                                                                      *
 ************************************************************************/
#include "sxm_build.h"

#if SXM_USE_FWU8 
#include <sxm_sdk_cli.h>
#include <fwu8/sxm_fwu8_internal.h>

static Value *help_command(CliParserDesc parserDesc, int si);

static Value *fwu8_debug_command(CliParserDesc parserDesc, int si) {
    int level = 0;
    int rc;

    ARG_DEBUG_LEVEL(0, fwu8_debug, level);

    rc = sxm_fwu_set_debug(level);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_fwu_set_debug", rc);
    }

    CLI_RET_INT(rc);
}

static Value *fwu8_start_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    cli_printf("This command is no longer supported");

    CLI_RET_INT(rc);
}

static Value *fwu8_progress_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    cli_printf("This command is no longer supported");

    CLI_RET_INT(rc);
}

static Value *fwu8_status_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    cli_printf("This command is no longer supported");

    CLI_RET_INT(rc);
}

static Value *fwu8_error_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    cli_printf("This command is no longer supported");

    CLI_RET_INT(rc);
}

static Value *fwu8_stop_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

    UNUSED_VAR(si);

    cli_printf("This command is no longer supported");

    CLI_RET_INT(rc);
}

static Value *fwu8_info_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_printf("This command is no longer supported");

    return NULL;
}

static Prefix commands[] = {
    {"debug",       fwu8_debug_command,      "[debug]              change the debug level on the FWU module"},
    {"help",        help_command,            "                     print this text"},
    {"start",       fwu8_start_command,      "[file path] <debug>  start the FWU service (file path must be in quotes)"},
    {"status",      fwu8_status_command,     "                     show the status of the FWU service"},
    {"error",       fwu8_error_command,      "                     show the most recent FWU error state"},
    {"progress",    fwu8_progress_command,   "                     show the progress of the FWU service"},
    {"stop",        fwu8_stop_command,       "                     stop the FWU service"},
    {"info",        fwu8_info_command,       "<debug>              show radio configuration info"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_fwu8_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc,"fwu", si, commands);
}

#endif /* SXM_USE_FWU8 */
