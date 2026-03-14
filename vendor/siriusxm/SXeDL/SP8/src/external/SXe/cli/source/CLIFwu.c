/************************************************************************
 *                                                                      *
 *            CLI_Fwu.C                                                 *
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

#if SXM_USE_FWU

#include <sxm_fwu.h>
#include <sxm_sdk_cli.h>

static void callback_fwu(int type, int param) {

    cli_print_status("FWU", type, param);

    if (SXM_CALLBACK_FWU_RADIO_INFO == type) {
        int rc;
        SXMRadio radioInfo;

        rc = sxm_sxi_extract_radio(&radioInfo);
        if (SXM_E_OK == rc) {
            show_radio(&radioInfo);
        }
        else {
            cli_sdk_error("sxm_sxi_extract_radio", rc);
        }
    }
}

static Value *help_command(CliParserDesc parserDesc, int si);

static Value *fwu_debug_command(CliParserDesc parserDesc, int si) {
    int level = 0;
    int rc;

    ARG_DEBUG_LEVEL(0, fwu_debug, level);

    rc = sxm_fwu_set_debug(level);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_fwu_set_debug", rc);
    }

    CLI_RET_INT(rc);
}

static Value *fwu_start_command(CliParserDesc parserDesc, int si) {
    int rc;
    int level = 0;
    char *imageFilePath;

    ARG_QSTRING(0, fwu_start, imageFilePath);

    /* if SDK not yet started, start it */
    if (0 == sdk_started()) {
        rc = sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);
        if (rc != SXM_E_OK) {
            cli_sdk_error("sxm_sdk_start", rc);
            CLI_RET_INT(rc);
        }
    }

    cli_parser_get_debug_level(parserDesc, si + 1, &level);

    rc = sxm_fwu_start(callback_fwu, level, imageFilePath);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_fwu_start", rc);
    }

    CLI_RET_INT(rc);
}

static Value *fwu_progress_command(CliParserDesc parserDesc, int si) {
    int rc;
    int percentCompleted;

    UNUSED_VAR(si);

    rc = sxm_fwu_progress(&percentCompleted);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_fwu_progress", rc);
    }
    else
    {
        show_fwu_progress(percentCompleted);
    }

    CLI_RET_INT(rc);
}

static Value *fwu_status_command(CliParserDesc parserDesc, int si) {
    SXMStatus status = {SXM_SERVICE_STOPPED, SXM_SUBS_NONE};
    int rc;

    UNUSED_VAR(si);

    rc = sxm_fwu_status(&status);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_fwu_status", rc);
    }
    else
    {
        show_fwu_status(&status);
    }

    CLI_RET_INT(rc);
}

static Value *fwu_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    rc = sxm_fwu_stop();
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_fwu_stop", rc);
    }

    CLI_RET_INT(rc);
}

static Value *fwu_info_command(CliParserDesc parserDesc, int si) {
    int rc;
    int level = 0;

    /* if SDK not yet started, start it */
    if (0 == sdk_started()) {
        rc = sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);
        if (rc != SXM_E_OK) {
            cli_sdk_error("sxm_sdk_start", rc);
            CLI_RET_INT(rc);
        }
    }

    cli_parser_get_int(parserDesc, si, &level);

    rc = sxm_fwu_start(callback_fwu, level, NULL);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_fwu_start", rc);
    }

    return NULL;
}

static Prefix commands[] = {
    {"debug",       fwu_debug_command,      "[debug]              change the debug level on the FWU module"},
    {"help",        help_command,           "                     print this text"},
    {"start",       fwu_start_command,      "[file path] <debug>  start the FWU service (file path must be in quotes)"},
    {"status",      fwu_status_command,     "                     show the status of the FWU service"},
    {"progress",    fwu_progress_command,   "                     show the progress of the FWU service"},
    {"stop",        fwu_stop_command,       "                     stop the FWU service"},
    {"info",        fwu_info_command,       "<debug>              show radio configuration info"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_fwu_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc,"fwu", si, commands);
}

#endif /* SXM_USE_FWU */
