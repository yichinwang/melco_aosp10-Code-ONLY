/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 *
 *   $Workfile:      CLIgmd.c $
 *   $Author(s):     David Franklin $
 *   $Creation Date: 6/30/2016 $
 *
 *   DESCRIPTION
 *
 *
 *   Test code for Global Metadata Service.

 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_GMD
#include <sxm_gmd.h>
#include <sxm_sdk_cli.h>

static Value *help_command(CliParserDesc parserDesc, int si);

/************************************************************************
* Name: gmd_debug_command
* 
* Description : This function sets the debug level for the service.
*
* Parameters  :
*           1 : si - int
* 
************************************************************************/
static Value *gmd_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_gmd_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_gmd_set_debug", rc);

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: gmd_status_command
* 
* Description: This function retrieves the current status of the 
* service and displays it on the debug interface.
*
* Parameters:
* si - int
* 
* Returns:
* Value showing the status of the service.
*
************************************************************************/
static Value *gmd_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_gmd_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_gmd_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: gmd_begin_command
* 
* Description: This function calls the begin extraction function.
*
* Parameters:
* si - int
* 
************************************************************************/
static Value *gmd_begin_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_gmd_table_begin()) != SXM_E_OK)
        cli_sdk_error("sxm_gmd_table_begin", rc);

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: gmd_end_command
* 
* Description: This function calls the end extraction function.
*
* Parameters:
* si - int
* 
************************************************************************/
static Value *gmd_end_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_gmd_table_end()) != SXM_E_OK)
        cli_sdk_error("sxm_gmd_table_end", rc);

    CLI_RET_INT(rc);
}

static Prefix commands[] = {
    {"debug", gmd_debug_command, "[debug]. change the debug level on the module"},
    {"help", help_command, "print this text"},
    {"status", gmd_status_command, "show the status of the GMD module"},
    {"begin", gmd_begin_command, "start an extraction of the GMD module"},
    {"end", gmd_end_command, "start an extraction of the GMD module"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_gmd_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "gmd", si, commands);
}
#endif
