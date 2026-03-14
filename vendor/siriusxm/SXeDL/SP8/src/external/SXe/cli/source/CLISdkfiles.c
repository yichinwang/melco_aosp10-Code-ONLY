/************************************************************************
 *                                                                      *
 *            CLISdkfiles.c                                             *
 *            =============                                             *
 *                                                                      *
 *  Copyright 2016 Sirius XM Radio, Inc.                                *
 *  All Rights Reserved.                                                *
 *  Licensed Materials - Property of Sirius XM Radio, Inc.              *
 *                                                                      *
 ************************************************************************/

#include <sxm_build.h>

#if SXM_USE_SDKFILES
#include "sxm_sdk_cli.h"

#include <sxm_common.h>
#include "sxm_sdkfiles.h"

static Value *sdkfiles_help_command(CliParserDesc, int);

static int sdkfiles_parse_filter(char *pFilter, SXMSdkfilesServicesFilter *ptFilter) {
    int rc = SXM_E_ERROR;

    *ptFilter = SXM_SDKFILES_SERVICES_FILTER_NONE;
    while (pFilter != NULL)
    {
        SXMSdkfilesServiceType serviceType;
        char *pSep = strrchr(pFilter, ',');
        if (pSep != NULL)
        {
            *pSep = '\0';
        }
        rc = sxm_sdkfiles_map_name(pFilter, &serviceType);
        if (rc == SXM_E_OK)
        {
            SXM_SDKFILES_SERVICES_FILTER_ADD(*ptFilter, serviceType);
        }
        else
        {
            cli_sdk_error("sxm_sdkfiles_map_name", rc);
            break;
        }
        pFilter = (pSep != NULL) ? (pSep + 1) : NULL;
    }
    return rc;
}

static Value *sdkfiles_create_command(CliParserDesc parserDesc, int si)
{
    char *serviceName;
    int version;
    char *baseDir;
    char *filePath;
    char *filter;
    int rc;
    SXMSdkfilesServiceType serviceType;

    /* Get mandatory arguments */
    ARG_WORD(0, sdkfiles_create, serviceName);
    ARG_INT(1, sdkfiles_create, version);
    ARG_QSTRING(2, sdkfiles_create, baseDir);
    ARG_QSTRING(3, sdkfiles_create, filePath);
    ARG_QSTRING_OPT(4, sdkfiles_create, filter, NULL);

    rc = sxm_sdkfiles_map_name(serviceName, &serviceType);
    if (SXM_E_OK == rc)
    {
        SXMSdkfilesServicesFilter tFilter;
        if (filter == NULL)
        {
            tFilter = SXM_SDKFILES_SERVICES_FILTER_ALL;
        }
        else
        {
            /* compose the filter */
            rc = sdkfiles_parse_filter(filter, &tFilter);
        }

        if (rc == SXM_E_OK)
        {
            rc = sxm_sdkfiles_create(version,
                serviceType,
                tFilter,
                filePath,
                baseDir,
                &cli_makepath);
            if (SXM_E_OK != rc)
            {
                cli_sdk_error("sxm_sdkfiles_create", rc);
            }
        }
        else
        {
            cli_sdk_error("sdkfiles_parse_filter", rc);
        }

        CLI_RET_INT(rc);
    }
    else
    {
        /* No service match found */
        cli_parser_error("Invalid service name argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }
}

static BOOL sdkfiles_filters_callback(const char *pName, SXMSdkfilesServiceType serviceType, void *pArg) {
    UNUSED_VAR(pArg);
    cli_printf("type %4d -> %s", (int)serviceType, pName);
    return TRUE;
}

static Value *sdkfiles_filters_command(CliParserDesc parserDesc, int si)
{
    const int rc = sxm_sdkfiles_lookup(&sdkfiles_filters_callback, NULL);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_sdkfiles_lookup", rc);
    }
    CLI_RET_INT(rc);
}

static Value *sdkfiles_version_command(CliParserDesc parserDesc, int si)
{
    char *serviceName;
    int rc = SXM_E_OK;
    SXMSdkfilesServiceType serviceType;

    /* Get mandatory arguments */
    ARG_WORD(0, sdkfiles_version, serviceName);
    rc = sxm_sdkfiles_map_name(serviceName, &serviceType);
    if (SXM_E_OK == rc) {
        rc = sxm_sdkfiles_getversion(serviceType, &cli_makepath);
        if (rc >= 0)
        {
            cli_printf("%s DB version: %u", serviceName, rc);
            rc = SXM_E_OK;
        }
        else
        {
            rc = SXM_E_ERROR;
            cli_sdk_error("sxm_sdkfiles_getversion", rc);
        }

        CLI_RET_INT(rc);
    }
    else {
        /* No service match found */
        cli_parser_error("Invalid service name argument");
        CLI_RET_ERROR(PARSE_E_ARG);
    }
}

static Value *sdkfiles_debug_command(CliParserDesc parserDesc, int si)
{
    int debugLevel = 0;

    /* Get mandatory arguments */
    ARG_INT(0, sdkfiles_create, debugLevel);
    sxm_sdkfiles_set_debug(debugLevel);

    return NULL;
}

static Prefix commands[] =
{
    {"help", sdkfiles_help_command,         "                                                       print this text"},
    {"create", sdkfiles_create_command,     "[service] [version] [base dir] [psv|zip file path(s)] [filer]  creates DB file"},
    {"filters", sdkfiles_filters_command,   "                                                       list the set of supported filters" },
    {"version", sdkfiles_version_command,   "[service]                                              shows DB version"},
    {"debug", sdkfiles_debug_command,       "[mask]                                                 sets mask for debug printout"},
    {NULL, NULL, NULL}
};

static Value *sdkfiles_help_command(CliParserDesc parserDesc, int si)
{
    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_sdkfiles_command(CliParserDesc parserDesc, int si)
{
    return cli_parser_dispatch(parserDesc, "sdkfiles", si, commands);
}

#endif /* #if (SXM_USE_SDKFILES) */
