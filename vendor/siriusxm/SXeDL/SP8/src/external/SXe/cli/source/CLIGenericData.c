/************************************************************************
 *
 *            CLI_GENERICDATA.C
 *            ===========
 *
 *                                 Copyright 2013 Sirius XM Radio, Inc. 
 *                                                 All Rights Reserved. 
 *               Licensed Materials - Property of Sirius XM Radio, Inc. 
 *
 *    Test Program for the SXM Generic Data SDK
 *
 ************************************************************************/

#include "sxm_build.h"

#if SXM_USE_GD
#include <sxm_gd.h>
#include <sxm_sdk_cli.h>

static int requestid = 0;

static void callback_gd(int type, int param) {
    cli_print_status("Generic Data", type, param);
}

static Value *help_command(CliParserDesc, int);

static Value *gd_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_gd_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_gd_set_debug", rc);

    CLI_RET_INT(rc);
}

static Value *gd_start_command(CliParserDesc parserDesc, int si) {
    int rc;
    int level = 0;

    cli_parser_get_debug_level(parserDesc, si, &level);
    if ((rc = sxm_gd_start(callback_gd, level)) != 0)
        cli_sdk_error("sxm_gd_start", rc);
    else
        cli_stoplist_push(sxm_gd_stop);
    CLI_RET_INT(rc);
}

static Value *gd_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_gd_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_gd_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

static Value *gd_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_gd_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_gd_stop", rc);
    else
        cli_stoplist_remove(sxm_gd_stop);
    CLI_RET_INT(rc);
}

static Value *gd_remove_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;

    ARG_HANDLE(0, gd_remove, VALUE_HANDLE_GD_REQ, handle);

    if ((rc = sxm_gd_remove(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_gd_remove", rc);
    CLI_RET_INT(rc);
}

static void gd_notification(ptr req, int type, int param1, int param2, ptr user) {

    UNUSED_VAR(user);

    cli_printf("Generic Data request %p collection updated", req);
    if (type == SXM_CALLBACK_SUBS) {
        cli_printf("DSI subscription for collection %p updated to %d, userdata %d", req, param1, *((int *)user));
    }
    else if (type == SXM_CALLBACK_GD_DATA) {
        cli_printf("Collection %p updated with new payload size %d, total payloads %d", req,
            param1, param2, *((int *)user));
    }
}

static Value *gd_request_command(CliParserDesc parserDesc, int si) {
    ptr rv;
    int rc, dtype, dsi, maxau, count;

    if (!cli_parser_get_int(parserDesc, si, &dtype)) {
        cli_parser_error("Expected argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (!cli_parser_get_int(parserDesc, si + 1, &dsi)) {
        cli_parser_error("Expected argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (!cli_parser_get_int(parserDesc, si + 2, &maxau)) {
        cli_parser_error("Expected argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }

    if (!cli_parser_get_int(parserDesc, si + 3, &count)) {
        cli_parser_error("Expected argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }


    rc = sxm_gd_request((SXM_GD_DATA_TYPE)dtype, dsi, maxau, count, gd_notification, &requestid, &rv);
    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_gd_request", rc);
        rv = NULL;
    }

    requestid++;

    CLI_RET_HANDLE(VALUE_HANDLE_GD_REQ, rv);
}

static Value *gd_begin_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;

    ARG_HANDLE(0, gd_begin, VALUE_HANDLE_GD_REQ, handle);

    if  ((rc = sxm_gd_begin(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_gd_begin", rc);

    CLI_RET_INT(rc);
}

static Value *gd_end_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;

    ARG_HANDLE(0, gd_end, VALUE_HANDLE_GD_REQ, handle);

    if ((rc = sxm_gd_end(handle)) != SXM_E_OK)
        cli_sdk_error("sxm_gd_end", rc);
    CLI_RET_INT(rc);
}

static Value *gd_extract_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc;
    int size = 0;
    byte *buffer = NULL;

    ARG_HANDLE(0, gd_extract, VALUE_HANDLE_GD_REQ, handle);

    cli_parser_get_int(parserDesc, si + 1, &size);

    if (size) {
        buffer = (byte *)sxe_malloc(sizeof(byte) * (uint)size);
    }

    rc = sxm_gd_extract(handle, &size, buffer);
    if (rc == SXM_E_OK) {
        if (buffer) {
            int i;
            printf("Extracted buffer of size %d : ", size);
            for (i = 0; i < size; i++) {
                if (i > 0) printf(",");
                printf("%02X", buffer[i]);
            }
            cli_printf("");
        }
        else {
            cli_printf("Need %d bytes to extract payload.", size);
        }
    } else if (rc == SXM_E_RESOURCE)
        cli_printf("Buffer is too small, need %d bytes for payload", size);

    if (buffer) sxe_free(buffer);

    CLI_RET_INT(rc);
}

static Value *gd_modify_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc, dmic = 0;
    ushort *dmis = NULL;

    ARG_HANDLE(0, gd_modify, VALUE_HANDLE_GD_REQ, handle);

    cli_parser_get_int(parserDesc, si + 1, &dmic);

    if (dmic > 0) {
        int i, tmpint;
        dmis = (ushort *)sxe_calloc(1, (uint)dmic * sizeof(ushort));
        if (dmis) {
            for (i = 0; i < dmic; i++) {
                cli_parser_get_int(parserDesc, si + 2 + i, &tmpint);
                dmis[i] = (ushort)tmpint;
            }
        }
        else {
            cli_sdk_error("Failed to allocate memory for DMIs", SXM_E_NOMEM);
        }
    }

    if ((rc = sxm_gd_modify(handle, dmic, dmis)) != 0)
        cli_sdk_error("sxm_gd_modify", rc);

    if (dmis) sxe_free(dmis);

    CLI_RET_INT(rc);
}

static Value *gd_get_dmis_command(CliParserDesc parserDesc, int si) {
    ptr handle;
    int rc, dmic = 0;
    ushort *dmis = NULL;

    ARG_HANDLE(0, gd_get_dmis, VALUE_HANDLE_GD_REQ, handle);

    if ((rc = sxm_gd_get_dmis(handle, &dmic, NULL)) != SXM_E_OK)
        cli_sdk_error("sxm_gd_get_dmis", rc);
    else if (dmic) {
        dmis = (ushort *)sxe_calloc(1, sizeof(ushort) * (uint)dmic);
        if (dmis) {
            if ((rc = sxm_gd_get_dmis(handle, &dmic, dmis)) != SXM_E_OK) {
                cli_sdk_error("sxm_gd_get_dmis", rc);
            }
            else {
                int i;
                printf("Returned %d DMI items: ", dmic);
                for (i = 0; i < dmic; i++) {
                    if (i > 0) printf(",");
                    printf("%u", dmis[i]);
                }
                cli_printf("");
            }
        }
        else {
            cli_sdk_error("Failed to allocate memory or DMIs", SXM_E_NOMEM);
        }
    }

    if (dmis) sxe_free(dmis);

    CLI_RET_INT(rc);
}

static Prefix commands[] = {
    {"debug", gd_debug_command,     "[debug].  change the debug level on "
                                        "the Generic Data module"},
    {"help", help_command,          "print this text"},
    {"remove", gd_remove_command,   "[req].  remove a request"},
    {"start", gd_start_command,     "[debug].  start the Generic Data service"},
    {"status", gd_status_command,   "show the status of the Generic Data module"},
    {"stop", gd_stop_command,       "stop the gd service"},
    {"begin", gd_begin_command,     "[req].  start an extraction"},
    {"end", gd_end_command,         "[req].  end an extraction"},
    {"extract", gd_extract_command, "[req] [size]."
                                        " extract and display a payload"},
    {"modify", gd_modify_command,   "[req] [dmic] [dmi1] [dmi2] ... .  modify a "
                                        "Generic Data request"},
    {"remove", gd_remove_command,   "[req].  remove a request"},
    {"request", gd_request_command, "[dtype] [dsi] [maxau] [count]. start a Generic Data "
                                        "request"},
    {"dmis", gd_get_dmis_command, "[req]. show available DMI items for a request"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_gd_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "gd", si, commands);
}
#endif
