/************************************************************************
 *									*
 *            CLI LINK							*
 *            ========							*
 *									*
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *									*
 *    Interface to the link layer					*
 *									*
 ************************************************************************/
#include <sxm_build.h>

#if (!SXM_USE_GEN8)
#include <sxm_link.h>
#include <sxm_sdk_cli.h>

static Value *help_command(CliParserDesc, int);

static Value *link_error_command(CliParserDesc parserDesc, int si) {
    byte err[LNK_UART_ERR_RESP_PAYLOAD_NUM];
    int rc;

    UNUSED_VAR(si);

    rc = sxm_link_extract_err(err);
    if (rc == SXM_E_OK)
        cli_printf("Link Error: %02x %02x %02x %02x %02x %02x %02x %02x",
            err[0], err[1], err[2], err[3], err[4], err[5], err[6], err[7]);
    else
        cli_sdk_error("sxm_link_extract_err", rc);

    CLI_RET_INT(rc);
}

static Value *link_response_command(CliParserDesc parserDesc, int si) {
    byte resp;
    int rc;

    UNUSED_VAR(si);

    rc = sxm_link_extract_resp(&resp);
    if (rc == SXM_E_OK)
        cli_printf("Link Response: %02x", resp);
    else
        cli_sdk_error("sxm_link_extract_resp", rc);

    CLI_RET_INT(rc);
}

static Value *link_stat_command(CliParserDesc parserDesc, int si) {
    uint stat[LNK_UART_STATS_RESP_PAYLOAD_NUM];
    int rc;

    UNUSED_VAR(si);

    rc = sxm_link_stats();
    if (rc == SXM_E_OK)
    {
        rc = sxm_link_extract_stat(stat);
        if (rc == SXM_E_OK)
            cli_printf("Link Statistics %08X %08X %08X %08X",
                stat[0], stat[1], stat[2], stat[3]);
        else
            cli_sdk_error("sxm_link_extract_stat", rc);
    }
    else
        cli_sdk_error("sxm_link_stats", rc);

    CLI_RET_INT(rc);
}

static Value *link_status_command(CliParserDesc parserDesc, int si) {
#if 1
    int rc = SXM_E_OK;
    UNUSED_VAR(si);

    cli_printf("Link status check is deprecated");
#else
    SXMStatus status;
    int rc = sxm_sxi_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_sxi_status", rc);
    }
    else
    {
        show_status(&status);
    }
#endif
    CLI_RET_INT(rc);
}

static Value *link_ext_command(CliParserDesc parserDesc, int si) {
    SXMLinkExtendedStats ext;
    int rc;

    UNUSED_VAR(si);

    rc = sxm_link_extract_ext(&ext);
    if (rc == SXM_E_OK)
    {
        cli_printf("Link Extended Statistics:");
        cli_printf("    Drop bytes: %u", ext.drop_bytes);
        cli_printf("    Seq Error: %u", ext.seq_error);
        cli_printf("    Check Sum Error: %u", ext.chksum_error);
        cli_printf("    Length Error: %u", ext.len_error);
        cli_printf("    Type Error: %u", ext.type_error);
        cli_printf("    Link Count: %u", ext.link_count);
        cli_printf("    Sxi Count: %u", ext.sxi_count);
        cli_printf("    Data Count: %u", ext.data_count);
        cli_printf("    Keep Alive Count: %u", ext.keep_alive_count);
        cli_printf("    Audio Count: %u", ext.audio_count);
        cli_printf("    Link Error: %u", ext.link_error);
        cli_printf("    Sxi Error: %u", ext.sxi_error);
        cli_printf("    Data Error: %u", ext.data_error);
    }
    else
        cli_sdk_error("sxm_link_extract_ext", rc);

    CLI_RET_INT(rc);
}

static Value *link_testmode_command(CliParserDesc parserDesc, int si) {
    int rc;
    int start;

    ARG_INT(0, testmode, start);

    rc = sxm_link_testmode(sxm_sdk_get_device_path(), start);
    if (rc == SXM_E_OK)
    {
        if (start != 0)
        {
            cli_printf("Link test mode started OK");
        }
        else
        {
            cli_printf("Link test mode stopped OK");
        }
    }
    else
    {
        cli_sdk_error("sxm_link_testmode", rc);
    }

    CLI_RET_INT(rc);
}

static Prefix commands[] = {
    {"error", link_error_command, "show link error"},
    {"help", help_command, "print this text"},
    {"response", link_response_command, "show link response"},
    {"status", link_status_command, "show the status of the link module"},
    {"stat", link_stat_command, "show link statistics"},
    {"ext", link_ext_command, "show extended link statistics"},
    {"testmode", link_testmode_command, "[1|0] start/stop link layer test mode"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_link_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "link", si, commands);
}


#endif /* !SXM_USE_GEN8 */


