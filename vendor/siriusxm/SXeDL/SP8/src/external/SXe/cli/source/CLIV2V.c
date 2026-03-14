/* **********************************************************************
 *                                                                      *
 *            CLI_V2V.C                                                 *
 *            ============                                              *
 *                                                                      *
 *                                 Copyright 2014 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Test Program for the SXM V2V SDK                                  *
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
#include <sxm_v2v.h>
#include <sxm_sdk_cli.h>
#include <util/sxm_file_internal.h>

//printf format string (1st arg is bundle set ID, 2nd arg is bundle index, 3rd arg is bundle count)
#define FILE_NAME_FORMAT "bundleset%02u_%02d_of_%02d.ber"

//printf format string (1st arg is bundle set ID, 2nd arg is bundle count, xx for bundle index)
#define FILE_NAME_GENERAL_FORMAT "bundleset%02u_xx_of_%02d.ber"

//The maximum number of characters to use for the text-based progress bar
#define MAX_PROG_BAR_CHARS 50

//The CLI Commands for this service
static Value *v2v_start_command(CliParserDesc parserDesc, int si);
static Value *v2v_status_command(CliParserDesc parserDesc, int si);
static Value *v2v_stop_command(CliParserDesc parserDesc, int si);
static Value *v2v_request_command(CliParserDesc parserDesc, int si);
static Value *v2v_remove_command(CliParserDesc parserDesc, int si);
static Value *v2v_progress_command(CliParserDesc parserDesc, int si);
static Value *v2v_debug_command(CliParserDesc parserDesc, int si);
static Value *help_command(CliParserDesc parserDesc, int);


//Static global variables
                                       //Help screen prints the command in the 1st 17 columns.
                                       //Don't go past the 79th column with the description:
                                       //  2         3         4         5         6         7
static Prefix commands[] = {           //89012345678901234567890123456789012345678901234567890123456789
    { "start",    v2v_start_command,    "[debug_mask] -- start the v2v service (default=no debug msgs)" },
    { "status",   v2v_status_command,   "-- show the status of the v2v service" },
    { "stop",     v2v_stop_command,     "-- stop the v2v service" },
    { "request",  v2v_request_command,  "<type> -- request collection of <type> data.\n"
                       "                           Only supported <type> is \"bundles\"." },
    { "remove",   v2v_remove_command,   "<type> -- cancel request collection of <type> data.\n"
                       "                           Only supported <type> is \"bundles\"." },
    { "progress", v2v_progress_command, "<type> <on|off> -- control printing of progress updates.\n" 
                       "                                    Only supported <type> is \"bundles\"." },
    { "debug",    v2v_debug_command,    "[debug_mask] -- change the debug mask (default=no debug msgs)" },
    { "help",     help_command,         "-- print this text\n\n"
                       "NOTICE: This implementation of a V2V service is only an EXPERIMENTAL SERVICE.\n"
                       "        If a \"production\" V2V service is created, it will supercede this\n"
                       "        EXPERIMENTAL SERVICE. The data service that this impelementation is\n"
                       "        decoding may cease to exist at any time.\n" },
    { NULL, NULL, NULL }
};

static BOOL showBundleProgress = TRUE;  //True if the printing of bundle reception progress in the CLI terminal is enabled

/*
 * This function is called by the V2V service to indicate a status change
 */
static void cli_v2v_status(int type, int param) {
    cli_print_status("v2v", type, param);
}

/*
 * This function is called by the V2V service to indicate the progress of receiving the Traveler Information Bundle Set.
 * See the sxmV2VBundleSetProgressCallback_t type definition for details.
 */
static void progressUpdate(sxmV2VProgress_t *progress) {
    char progString[MAX_PROG_BAR_CHARS + 1];
    uint i;
    uint pctDone;
    sxmV2VProgressMap_t *map;

    if (!showBundleProgress) {
        return;
    }

    pctDone = progress->percentDone;
    map = progress->mapArray;

    if (map != NULL || pctDone == 100) {
        for (i = 0; i < MAX_PROG_BAR_CHARS && i < progress->bundleCount; i++) {
            //map[i].expectedAUCount is 0 if we don't know yet how many AUs to expect for that bundle
            if (pctDone == 100 || (map[i].expectedAUCount > 0
                    && map[i].receivedAUCount == map[i].expectedAUCount)) {
                if (i == progress->mostRecentBunIndex) {
                    progString[i] = '0';
                } else {
                    progString[i] = ((i + 1) % 5 == 0) ? 'O' : 'o';
                }
            } else {
                if (i == progress->mostRecentBunIndex) {
                    progString[i] = '*';
                } else {
                    progString[i] = ((i + 1) % 5 == 0) ? '|' : '-';
                }
            }
        }
        progString[i] = '\0';
        cli_printf("V2V %s BundleSet %02u:%s %3u%%", 
                pctDone == 0 ? "duplct" : "rcving", progress->seqNum,
                progString, pctDone);
    } else {
        cli_printf("V2V rcving BundleSet %02u: %3u%%", progress->seqNum,
                pctDone);
    }
}

/*
 * This function is called by the V2V service to indicate a Traveler Information Bundle Set has been completely recevied.
 * See the sxmV2VBundleSetReceivedCallback_t for details.
 */
static void bundleSetReceived(int bundleSetID) {
    int err, bunIndex, bunCount, fileWrittenCount;
    uint han;
    byte *bunData;
    size_t maxSize, bunSize;
    char fname[128];
    SXM_FILE *out;

    err = sxm_v2v_begin_bundle_set((uint)bundleSetID, &han, &bunCount, &maxSize);
    if (err) {
        cli_sdk_error("sxm_v2v_begin_bundle_set", err);
        return;
    }

    bunData = (byte *) sxe_malloc(maxSize);
    if (bunData == NULL) {
        cli_sdk_error("malloc error for v2v bundle data", SXM_E_NOMEM);
        return;
    }
    bunIndex = 0;
    fileWrittenCount = 0;
    while (sxm_v2v_extract_next_bundle(han, maxSize, bunData, &(bunSize)) == 0) {

        //write bundle to file
        sxm_sprintf(fname, FILE_NAME_FORMAT, bundleSetID, bunIndex + 1, bunCount);
        if ((out = sxm_file_open('T', "v2v", fname, "wb")) == NULL) {
            cli_printf(
                    "***Error: unable to open a T-type v2v module file \"%s\" for writing.  No file created.",
                    fname);
        } else {
            sxm_fwrite(bunData, CLI_MIN(bunSize, maxSize), 1, out);
            sxm_fclose(out);
            fileWrittenCount++;
        }

        bunIndex++;
    }
    sxe_free(bunData);
    sxm_sprintf(fname, FILE_NAME_GENERAL_FORMAT, bundleSetID, bunCount);
    cli_printf(
            "V2V wrote %d of %d bundles to T v2v \"%s\" (xx = bundle #)",
            fileWrittenCount, bunCount, fname);
    sxm_v2v_end_bundle_set(han);
}

/*
 * A CLI command to change the debug mask for the V2V service (only effective when service is running)
 */
static Value *v2v_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_v2v_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_v2v_set_debug", rc);

    CLI_RET_INT(rc);
}

/*
 * A CLI command to start the v2v service
 */
static Value *v2v_start_command(CliParserDesc parserDesc, int si) {
    int rc;
    int debug_level = 0;

    cli_parser_get_debug_level(parserDesc, si, &debug_level);

    if ((rc = sxm_v2v_start(cli_v2v_status, debug_level)) != SXM_E_OK) {
        cli_sdk_error("sxm_v2v_start", rc);
    }

    CLI_RET_INT(rc);
}

/*
 * A CLI command to request that data be collected (and notifications when data is received)
 * Currently only "bundles" (for Traveler Information Bundles) is supported
 */
static Value *v2v_request_command(CliParserDesc parserDesc, int si) {
    int rc;

    if (cli_parser_word(parserDesc, si, "bundles"))
    {
        rc = sxm_v2v_request_bundle_set(progressUpdate, bundleSetReceived);
        if (rc != SXM_E_OK)
        {
            cli_sdk_error("sxm_v2v_request_bundle_set", rc);
        }
        else
        {
            cli_printf("V2V bundle notifications are now enabled.");
        }
    }
    else
    {
        cli_parser_error("missing or invalid arg to request cmd:"
                   "1st argument must be \"bundles\"");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    CLI_RET_INT(rc);
}

/*
 * A CLI command to remove a request that data be collected.
 * Currently only "bundles" (for Traveler Information Bundles) is supported
 */
static Value *v2v_remove_command(CliParserDesc parserDesc, int si) {
    int rc;

    if (cli_parser_word(parserDesc, si, "bundles")) {
        if ((rc = sxm_v2v_remove_bundle_set()) != SXM_E_OK) {
            cli_sdk_error("sxm_v2v_remove_bundle_set", rc);
        } else {
            cli_printf("V2V bundle notifications are now disabled");
        }
    } else {
        cli_parser_error("missing or invalid arg to remove cmd:"
                   " 1st arg must be \"bundles\"");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    CLI_RET_INT(rc);
}

/*
 * A CLI command to turn off the printing of progress info to the CLI.
 * Currently only "bundles" (for Traveler Information Bundles) is supported
 */
static Value *v2v_progress_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;

    if (cli_parser_word(parserDesc, si, "bundles")) {
        showBundleProgress = cli_parser_word(parserDesc, si + 1, "on");
        cli_printf("V2V progress printing for bundles is now %s.",
                showBundleProgress ? "ON" : "OFF");
    } else {
        cli_parser_error("missing or invalid 1st arg to progress cmd:"
                   " 1st arg must be \"bundles\"");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    CLI_RET_INT(rc);
}

/*
 * A CLI command to get the status of the V2V data service
 */
static Value *v2v_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_v2v_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_v2v_status", rc);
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
static Value *v2v_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_v2v_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_v2v_stop", rc);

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
Value *cli_v2v_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "v2v", si, commands);
}
#endif
