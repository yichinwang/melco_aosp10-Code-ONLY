/************************************************************************
 *                                                                      *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Simple parser for the SXM SDK CLI                                 *
 *                                                                      *
 ************************************************************************/
#include <sxm_build.h>
#include "sms_sdk_cli.h"
#include "../source/sxm_sdk_cli.h"

static char cmdBuffer[64];
static int gSdkStart = 1;

void SMSD_SXMSDK_vMenuEnter ( void )
{
    cli_parser_init();
    if(gSdkStart){
        // Set the SXe CLI path using SMS one
        //Use empty device path for SMS
        if (sxm_sdk_start(port_path, cli_makepath, cli_puts) == SXM_E_OK)
        {
            gSdkStart = 0;
        }
    }
    strcpy(cmdBuffer, "help\n");
    cli_process_console_line(cmdBuffer);
}

int SMSD_SXMSDK_iMenuHandler (char *pcCmdLine)
{
    int iReturn = 1;

    // Make sure NULL pointer is not passed
    if (pcCmdLine == NULL)
    {
        cli_printf( "\nInvalid command.  Type 'help' for a list of commands." );
    }
    else
    {
        iReturn = cli_process_console_line(pcCmdLine);
    }

    return iReturn;
}
