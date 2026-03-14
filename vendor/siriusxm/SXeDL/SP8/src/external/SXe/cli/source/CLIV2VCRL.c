/* **********************************************************************
 *                                                                      *
 *            CLI_V2VCRL.C                                              *
 *            ============                                              *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Test Program for the SXM V2V CRL SDK                              *
 *                                                                      *
 **** IMPORTANT NOTICE ***** IMPORTANT NOTICE ***** IMPORTANT NOTICE ****
 *                                                                      *
 * This implementation of a V2V service is only an EXPERIMENTAL SERVICE.*
 * If a "production" V2V service is created, it will supercede this     *
 * EXPERIMENTAL SERVICE. The data service that this impelementation is  *
 * decoding may cease to exist at any time.                             *
 *                                                                      *
 **** IMPORTANT NOTICE ***** IMPORTANT NOTICE ***** IMPORTANT NOTICE ****
 ************************************************************************/
#include <sxm_build.h>

#if SXM_USE_V2V
#include <sxm_v2v_crl.h>
#include <sxm_sdk_cli.h>


//The CLI Commands for this service
static Value *v2vcrl_start_command(CliParserDesc parserDesc, int si);
static Value *v2vcrl_status_command(CliParserDesc parserDesc, int si);
static Value *v2vcrl_stop_command(CliParserDesc parserDesc, int si);
static Value *v2vcrl_request_command(CliParserDesc parserDesc, int si);
static Value *v2vcrl_modify_command(CliParserDesc parserDesc, int si);
static Value *v2vcrl_remove_command(CliParserDesc parserDesc, int si);
static Value *v2vcrl_debug_command(CliParserDesc parserDesc, int si);
static Value *help_command(CliParserDesc parserDesc, int);


//Static global variables
                                          //Help screen prints the command in the 1st 17 columns.
                                          //Don't go past the 79th column with the description:
                                          //  2         3         4         5         6         7
static Prefix commands[] = {              //89012345678901234567890123456789012345678901234567890123456789
    { "start",    v2vcrl_start_command,    "[debug_mask] -- start the v2v service (default=no debug msgs)" },
    { "status",   v2vcrl_status_command,   "-- show the status of the v2v service" },
    { "stop",     v2vcrl_stop_command,     "-- stop the v2v service" },
    { "request",  v2vcrl_request_command,  "[\"ignorename\"] -- request notify on CRL rx other than ignorename."},
    { "modify",   v2vcrl_modify_command,   "[\"ignorename\"] -- change the ignorename for existing request."},
    { "remove",   v2vcrl_remove_command,   "-- cancel request"},
    { "debug",    v2vcrl_debug_command,    "[debug_mask] -- change the debug mask (default=no debug msgs)" },
    { "help",     help_command,            "-- print this text\n\n"
                       "NOTICE: This implementation of a V2V service is only an EXPERIMENTAL SERVICE.\n"
                       "        If a \"production\" V2V service is created, it will supercede this\n"
                       "        EXPERIMENTAL SERVICE. The data service that this impelementation is\n"
                       "        decoding may cease to exist at any time.\n" },
    { NULL, NULL, NULL }
};


/*
 * This function is called by the V2V CRL service to indicate a status change
 */
static void cli_v2vcrl_status(int type, int param) {
    cli_print_status("v2vcrl", type, param);
}


/*
 * This function is called by the V2V CRL service to indicate a CRL has been completely received.
 */
static void crlReceived(void) {
    int rc; //return code
    size_t crlSize, bytesRead;
    void *buffer;
    char crlName[128];

    rc = sxm_v2v_crl_begin(crlName, 128, &crlSize);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_v2v_crl_begin", rc);
        return;
    }

    buffer = sxe_malloc(crlSize);
    if (buffer == NULL) {
        cli_sdk_error("malloc error for v2v CRL data", SXM_E_NOMEM);
        return;
    }

    rc = sxm_v2v_crl_extract(buffer, crlSize, &bytesRead);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_v2v_crl_extract", rc);
    }

    rc = sxm_v2v_crl_end();
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_v2v_crl_end", rc);
    }

    sxe_free(buffer);
    cli_printf("Received %d-byte V2V CRL named \"%s\" .", bytesRead, crlName);
    return;
}

/*
 * A CLI command to change the debug mask for the V2V CRL service (only effective when service is running)
 */
static Value *v2vcrl_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_v2v_crl_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_v2v_set_debug", rc);

    CLI_RET_INT(rc);
}

/*
 * A CLI command to start the V2V CRL service
 */
static Value *v2vcrl_start_command(CliParserDesc parserDesc, int si) {
    int rc;
    int debug_level = 0;

    cli_parser_get_debug_level(parserDesc, si, &debug_level);

    if ((rc = sxm_v2v_crl_start(cli_v2vcrl_status, debug_level)) != SXM_E_OK) {
        cli_sdk_error("sxm_v2v_crl_start", rc);
    }

    CLI_RET_INT(rc);
}

/*
 * A CLI command to request that data be collected (and notifications when data is received)
 */
static Value *v2vcrl_request_command(CliParserDesc parserDesc, int si) {
    int rc;
    size_t crlSize, bytesRead;
    void *buffer;
    char crlName[128];

    Value *argValue = cli_parser_get(parserDesc, si);
    if (argValue != NULL && argValue->type != VALUE_QSTRING)
    {
        cli_parser_error("ignorename argument is not a quoted string");
        CLI_RET_ERROR(PARSE_E_ARG);
    }
    else
    {
        char *ignoreName = argValue ? argValue->v.s : NULL;
        rc = sxm_v2v_crl_request(crlReceived, ignoreName);
        if (rc != SXM_E_OK)
        {
            cli_sdk_error("sxm_v2v_crl_request", rc);
        }
        else if (ignoreName)
        {
            cli_printf("V2V CRL notifications are now enabled (ignoring CRLs named \"%s\").", ignoreName);
        } else {
            cli_printf("V2V CRL notifications are now enabled (ignoring nothing).");
        }

        //There is a chance that a CRL was received before notifications were enabled, so check.
        rc = sxm_v2v_crl_begin(crlName, 128, &crlSize);
        if (rc != SXM_E_OK && rc != SXM_E_NOENT) {
            cli_sdk_error("sxm_v2v_crl_begin", rc);
            CLI_RET_INT(rc);
        }

        if (rc != SXM_E_NOENT) {

            buffer = sxe_malloc(crlSize);
            if (buffer == NULL) {
                cli_sdk_error("malloc error for v2v CRL data", SXM_E_NOMEM);
                CLI_RET_INT(SXM_E_NOMEM);
            }


            rc = sxm_v2v_crl_extract(buffer, crlSize, &bytesRead);
            if (rc != SXM_E_OK) {
                cli_sdk_error("sxm_v2v_crl_extract", rc);
            }

            rc = sxm_v2v_crl_end();
            if (rc != SXM_E_OK) {
                cli_sdk_error("sxm_v2v_crl_end", rc);
            }
            sxe_free(buffer);
            cli_printf("Received %d-byte V2V CRL named \"%s\" .", bytesRead, crlName);
        }
        CLI_RET_INT(rc);
    }
}

/*
 * A CLI command to request change an existing collection/notification request.
 */
static Value *v2vcrl_modify_command(CliParserDesc parserDesc, int si) {
    int rc;
    size_t crlSize, bytesRead;
    void *buffer;
    char crlName[128];
    
    Value *argValue = cli_parser_get(parserDesc, si);
    if (argValue != NULL && argValue->type != VALUE_QSTRING)
    {
        cli_parser_error("ignorename argument is not a quoted string");
        CLI_RET_ERROR(PARSE_E_ARG);
    }
    else
    {
        char *ignoreName = argValue ? argValue->v.s : NULL;
        rc = sxm_v2v_crl_modify(ignoreName);
        if (rc != SXM_E_OK)
        {
            cli_sdk_error("sxm_v2v_crl_modify", rc);
        }
        else if (ignoreName)
        {
            cli_printf("V2V CRL notifications are now ignoring CRLs named \"%s\".", ignoreName);
        } else {
            cli_printf("V2V CRL notifications are now ignoring nothing.");
        }

        //There's a chance that a the previously ignored CRL was received before we changed the ignoreName, check
        rc = sxm_v2v_crl_begin(crlName, 128, &crlSize);
        if (rc != SXM_E_OK && rc != SXM_E_NOENT) {
            cli_sdk_error("sxm_v2v_crl_begin", rc);
            CLI_RET_INT(rc);
        }

        if (rc != SXM_E_NOENT) {

            buffer = sxe_malloc(crlSize);
            if (buffer == NULL) {
                cli_sdk_error("malloc error for v2v CRL data", SXM_E_NOMEM);
                CLI_RET_INT(SXM_E_NOMEM);
            }


            rc = sxm_v2v_crl_extract(buffer, crlSize, &bytesRead);
            if (rc != SXM_E_OK) {
                cli_sdk_error("sxm_v2v_crl_extract", rc);
            }

            rc = sxm_v2v_crl_end();
            if (rc != SXM_E_OK) {
                cli_sdk_error("sxm_v2v_crl_end", rc);
            }
            sxe_free(buffer);
            cli_printf("Received %d-byte V2V CRL named \"%s\" .", bytesRead, crlName);
        }

        CLI_RET_INT(rc);
    }
}


/*
 * A CLI command to remove a request that data be collected.
 * Currently only "bundles" (for Traveler Information Bundles) is supported
 */
static Value *v2vcrl_remove_command(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(si);

    if ((rc = sxm_v2v_crl_remove()) != SXM_E_OK) {
        cli_sdk_error("sxm_v2v_crl_remove", rc);
    } else {
        cli_printf("V2V CRL notifications are now disabled");
    }

    CLI_RET_INT(rc);
}

/*
 * A CLI command to get the status of the V2V data service
 */
static Value *v2vcrl_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_v2v_crl_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_v2v_crl_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/*
 * A CLI command to stop the V2V data service
 */
static Value *v2vcrl_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_v2v_crl_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_v2v_crl_stop", rc);

    CLI_RET_INT(rc);
}

/*
 * A CLI command to print the V2V commands
 */
static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

/*
 * Parse and execute a V2V CLI command
 */
Value *cli_v2vcrl_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "v2vcrl", si, commands);
}
#endif
