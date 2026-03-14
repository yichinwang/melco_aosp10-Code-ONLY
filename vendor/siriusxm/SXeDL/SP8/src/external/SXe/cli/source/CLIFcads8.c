/************************************************************************
 *                                                                      *
 *            CLI_fcads8.C                                              *
 *            ============                                              *
 *                                                                      *
 *         Copyright 2014 Sirius XM Radio, Inc.                         *
 *               All Rights Reserved.                                   *
 *        Licensed Materials - Property of Sirius XM Radio, Inc.        *
 *                                                                      *
 *    Test Program for the SXM FCADS Update SDK                         *
 *                                                                      *
 ************************************************************************/
#include "sxm_build.h"

#if SXM_USE_FCADS8
#include <sxm_fcads8.h>
#include "sxm_sdk_cli.h"
#include <sxi8/sxm_sxi8_internal.h>

static void callback_fcads8(int type, int param) {

    cli_print_status("fcads8", type, param);

    if (SXM_CALLBACK_FCADS_RADIO_INFO == type) {
        SXMModuleSubscriptionStatusDispatch subStatus;
        INT32 rc;

        rc = sxm_sxi8_subscription_status_dispatch_extract(&subStatus);
        if (SXM_E_OK == rc) {
            cli_printf("FCADS Version = %d", subStatus.FCADSVersion);
        }
        else {
            cli_error("Failed to extract FCADS Version, error = %d", rc);
        }
    }
    else {
        cli_error("Unknown callback received, type = %d", type);
    }
}

static Value *help_command(CliParserDesc parserDesc, int si);

static Value *fcads8_debug_command(CliParserDesc parserDesc, int si) {
    int level = 0;
    int rc;

    ARG_DEBUG_LEVEL(0, fcads8_debug, level);

    rc = sxm_fcads_set_debug(level);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_fwu_set_debug", rc);
    }

    CLI_RET_INT(rc);
}

static Value *fcads8_start_command(CliParserDesc parserDesc, int si) {
    int rc;
    int level = 0;
    char *imageFilePath;

    ARG_QSTRING(0, fcads8_start, imageFilePath);

    /* if SDK not yet started, start it */
    if (SXM_E_OK == sdk_started()) {
        rc = sxm_sdk_start(port_path, cli_makepath, cli_sxe_log, NULL);
        if (rc != SXM_E_OK) {
            cli_sdk_error("sxm_sdk_start", rc);
            CLI_RET_INT(rc);
        }
    }

    cli_parser_get_debug_level(parserDesc, si + 1, &level);

    rc = sxm_fcads_start(callback_fcads8, level, imageFilePath);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_fwu_start", rc);
    }

    CLI_RET_INT(rc);
}

static Value *fcads8_progress_command(CliParserDesc parserDesc, int si) {
    int rc;
    SXMModuleFCADS8ProgressObject fcads8Progress;

    UNUSED_VAR(si);

    rc = sxm_fcads_progress(&fcads8Progress);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_fwu_progress", rc);
    }
    else
    {
        show_fcads8_progress(&fcads8Progress);
    }

    CLI_RET_INT(rc);
}

static Value *fcads8_status_command(CliParserDesc parserDesc, int si) {
    SXMStatus status = { SXM_SERVICE_STOPPED, SXM_SUBS_NONE };
    int rc;

    UNUSED_VAR(si);

    rc = sxm_fcads_status(&status);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_fwu_status", rc);
    }
    else
    {
        show_fcads8_status(&status);
    }

    CLI_RET_INT(rc);
}

static Value *fcads8_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    rc = sxm_fcads_stop();
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_fcads_stop", rc);
    }

    CLI_RET_INT(rc);
}

static Value *fcads8_info_command(CliParserDesc parserDesc, int si) {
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

    rc = sxm_fcads_start(callback_fcads8, level, NULL);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_fwu_start", rc);
    }

    return NULL;
}

static Prefix commands[] = {
    { "debug",       fcads8_debug_command,      "[debug]              change the debug level on the FCADS module" },
    { "help",        help_command,              "                     print this text" },
    { "start",       fcads8_start_command,      "[file path] <debug>  start the FCADS service (file path must be in quotes)" },
    { "status",      fcads8_status_command,     "                     show the status of the FCADS service" },
    { "progress",    fcads8_progress_command,   "                     show the progress of the FCADS service" },
    { "stop",        fcads8_stop_command,       "                     stop the FCADS service" },
    { "info",        fcads8_info_command,       "<debug>              show radio configuration info" },
    { NULL, NULL, NULL }
};

static Value *help_command(CliParserDesc parserDesc, int si) {
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_fcads8_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "fwu", si, commands);
}

#endif /* SXM_USE_FCADS8 */
