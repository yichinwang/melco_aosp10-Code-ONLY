/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 *
 *   $Workfile:      sxm_pix.c $
 *   $Author(s):     Leslie French, David Franklin $
 *   $Creation Date: 8/20/2013 $
 *
 *   DESCRIPTION
 *
 *
 *	Test code for Album Art (SXM Pix)	

 ********************************************************************************/
#include <sxm_build.h>
#if SXM_USE_PIX
#include <sxm_pix.h>
#include <sxm_sdk_cli.h>
#include "CLIPixInternal.h"
#include "CLIImageInternal.h"

/* this is the directory images will be extracted to */
static char dirString[MAX_FILENAME_SIZE + 1] = {'\0'};

/* demo items used to pass information from the request callback to the main loop */
static ushort requestSID = 0;
static uint requestPID = 0;

extern void pix_request_complete(ushort sid, uint pid);

/************************************************************************
* Name: callback_pix
* 
* Description : This function is a test callback function for a pix
*               start. It is called when there is a status update, such
*               as when the startup completes.
*
* Parameters  :
*           1 : type - int indicating the type of message, such as error or status.
*           2 : param - int containing a parameter that may be passed to the callback.
* 
************************************************************************/
static void callback_pix(int type, int param) {
    cli_print_status("Pix", type, param);
}

/************************************************************************
* Name: pix_request_complete
* 
* Description : This function is a test callback function for a pix
*               request. When a request is successful this function will be called
*               and we can test or simulate possible Host actions here.
*
* Parameters  :
*           1 : sid - ushort indicating which SID has been acted upon.
*           2 : pid - uint indicating which PID has been acted upon.
* 
************************************************************************/
void pix_request_complete(ushort sid, uint pid) {
 
    cli_printf("Pix collection updated, SID = %i, PID = %i", sid, pid);
    requestSID = sid;
    requestPID = pid;
}


static Value *help_command(CliParserDesc, int);

/************************************************************************
* Name: pix_debug_command
* 
* Description : This function sets the debug level for the Pix service.
*
* Parameters  :
*           1 : si - int
* 
************************************************************************/
static Value *pix_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_pix_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_pix_set_debug", rc);

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: pix_start_command
* 
* Description: This function starts the pix service and reports an
* error if the service fails.
*
* Parameters:
* si - int
* 
************************************************************************/
static Value *pix_start_command(CliParserDesc parserDesc, int si) {
    int rc;
    int level = 0;

    cli_parser_get_debug_level(parserDesc, si, &level);

    if ((rc = sxm_pix_start(callback_pix, level)) != SXM_E_OK) {
        cli_sdk_error("sxm_pix_start", rc);
    }
    else {
        cli_stoplist_push(sxm_pix_stop);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: pix_status_command
* 
* Description: This function retrieves the current status of the pix
* service and displays it on the debug interface.
*
* Parameters:
* si - int
* 
* Returns:
* Value showing the status of the service.
*
************************************************************************/
static Value *pix_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_pix_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_pix_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: pix_stop_command
* 
* Description: This function stops the pix service.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the stop command.
*
************************************************************************/
static Value *pix_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_pix_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_pix_stop", rc);
    else
        cli_stoplist_remove(sxm_pix_stop);

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: pix_version_command
* 
* Description: This function provides the pix service content version.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the version command.
*
************************************************************************/
static Value *pix_version_command(CliParserDesc parserDesc, int si) {
    int rc;
    uint ver;

    UNUSED_VAR(si);

    rc = sxm_pix_get_version(&ver);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_pix_get_version", rc);
    }
    else {
        cli_printf("DB version is %u", ver);
    }
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: pix_request_command
*
* Description: This function starts the pix service requests. This 
* starts the process of collecting images for the service.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *pix_request_command(CliParserDesc parserDesc, int si) {
    void (*callback)(ushort, uint);
    /* initialize SID to given SID for testing */
    int rc;
    int filter;

    ARG_INT(0, pix, filter);

    /* setup a callback function to be notified when a request has been completed */
    callback = &pix_request_complete;
    /* start requests */
    if ((rc = sxm_pix_request(callback,  (byte)filter)) != 0) {
        cli_sdk_error("sxm_pix_request", rc);
    }
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: get_dir_path
*
* Description: This function sets up a directory path that may be used
*              to save extracted images to. It corrects wrong delimiters
*              (i.e. using a '/' when a '\' is needed for WIN32).
*
* Parameters:
* 
* Returns:
*
*
************************************************************************/
static void get_dir_path(void) {
#ifdef _WIN32
#define VALID_PATH_CHAR        '\\'
#define INVALID_PATH_CHAR       '/'
#else
#define VALID_PATH_CHAR       '/'
#define INVALID_PATH_CHAR       '\\'
#endif
    char *ptrInvalidStr, *cRet;
    size_t strSize;

    cli_printf("Enter path for saving files: ");
    cRet = sxm_fgets(dirString, sizeof(dirString), sxm_stdin());
    if (cRet == NULL) {
        cli_parser_error("No path string");
        dirString[0] = '\0';
        return;
    }

    // Rid of EOL from the input string if any
    strSize = strlen(dirString);
    while ((strSize > 0) &&
            ((dirString[strSize - 1] == '\r') ||
            ((dirString[strSize - 1] == '\n'))))
    {
        dirString[strSize - 1] = '\0';
        --strSize;
    }
    /* validate the string, correct invalid path characters */
    ptrInvalidStr = strchr(dirString, INVALID_PATH_CHAR);
    while (ptrInvalidStr != NULL) {
        dirString[ptrInvalidStr - dirString] = VALID_PATH_CHAR;
        ptrInvalidStr = strchr(dirString, INVALID_PATH_CHAR);
    }
    /* make sure path ends with an appropriate path character */
    if ((strSize > 0) && (dirString[strSize - 1] != VALID_PATH_CHAR)) {
        if (strSize < sizeof(dirString) - 1) {
            dirString[strSize] = VALID_PATH_CHAR;
            dirString[strSize + 1] = '\0';
        } else {
            dirString[sizeof(dirString) - 2] = VALID_PATH_CHAR;
            dirString[sizeof(dirString) - 1] = '\0';
        }
    }
}

/************************************************************************
* Name: pix_extract_command
* 
* Description: This function starts a pix extraction for the given
* SID/PID.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
static Value *pix_extract_command(CliParserDesc parserDesc, int si) {
    SXMPixImage pic;

    int rc;
    int sid;
    int pid;
  
    ARG_INT(0, pix, sid);
    ARG_INT(1, pix, pid);

    if  ((rc = sxm_pix_extract_image((ushort)sid, (uint)pid, &pic)) == SXM_E_OK) {
        char fName[MAX_FILENAME_SIZE + 1];
        if (pic.imageClass == SXM_IMAGE_CONTENT)
        {
            cli_printf("Image found.");
        }
        else if (pic.imageClass == SXM_IMAGE_PIX_DEFAULT)
        {
            cli_printf("Default Image found.");
        }
        /* if no path has been set then request one now */
        if (dirString[0] == '\0') {
            get_dir_path();
        }
        if (pic.img.format == SXM_IMAGE_JPEG) {
            sxm_snprintf(&fName[0], sizeof(fName), "%sextract_sid_%03d_pid_%08d.jpg", dirString, sid, pid);
        }
        else if (pic.img.format == SXM_IMAGE_WEBP) {
            sxm_snprintf(&fName[0], sizeof(fName), "%sextract_sid_%03d_pid_%08d.webp", dirString, sid, pid);
        }
        else {
            cli_error("Unknown File Format %d", pic.img.format);
        }
        cli_image_show(&pic.img);
        rc = cli_image_write(&fName[0], &pic.img);
        if (rc == SXM_E_OK)
        {
            cli_printf("Image extracted to %s\n", fName);
        }
        /* if file failed to open then maybe there is a problem with the path */
        else {
            cli_printf("File %s failed to write (rc=%d).\nCheck path and try again.\n", fName, rc);
            /* clear the path name so user will have to reenter the path next time */
            dirString[0] = '\0';
        }

    } else {
        switch (rc) {
        case SXM_E_FAULT:
            cli_printf("User-provided SXIImage memory is NULL.");
            break;
        case SXM_E_INVAL:
            cli_printf("Invalid SID provided. SID = %d.", sid);
            break;
        case SXM_E_NOENT:
            cli_printf("No image could be found for the SID. SID = %d.", sid);
            break;
        case SXM_E_STATE:
            cli_printf("Service is not running.", sid);
            break;
        default:
            cli_printf("Unknown error. No image available.");
            break;
        }
    }
    CLI_RET_INT(rc);
}


/************************************************************************
* Name: pix_ir_set_current_sid_command
* 
* Description: 
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *pix_ir_set_current_sid_command(CliParserDesc parserDesc, int si) {
    int sid;
    int rc;

    ARG_INT(0, pix, sid);

    rc = sxm_pix_set_current_sid((ushort)sid);
    if (rc == SXM_E_OK)
    {
        cli_printf("Current SID set to %d", sid);
    }
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: pix_ir_update_smart_fav_sid_command
* 
* Description:
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *pix_ir_update_smart_fav_sid_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int listToUse;
    ushort favList1[20] = {40, 45, 41, 49, 70, 74, 4, 5, 6, 7, 8, 9, 20, 25, 63, 73, 294, 17, 92, 34};
    ushort favList2[20] = {41, 46, 72, 48, 60, 74, 46, 5, 6, 7, 8, 9, 20, 25, 63, 73, 294, 17, 92, 34};

    ARG_INT(0, pix, listToUse);

    if (listToUse == 1) {
#if (SXM_PIX_BUFF_CNT_ENABLED == 1)
        rc = sxm_audio_set_smart_favorite(20, favList1);
#endif
        if (rc == SXM_E_OK) {
            rc = sxm_pix_update_smart_fav_list(favList1);
        }
    }
    else {
#if (SXM_PIX_BUFF_CNT_ENABLED == 1)
        rc = sxm_audio_set_smart_favorite(20, favList2);
#endif
        if (rc == SXM_E_OK) {
            rc = sxm_pix_update_smart_fav_list(favList2);
        }
    }

    if (rc == SXM_E_OK) {
        cli_printf("Smart Favorites updated.");
    }
    else {
        cli_printf("Failure trying to update Smart Favorites.");
    }
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: pix_display_command
* 
* Description:
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *pix_display_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    ushort x;

    UNUSED_VAR(si);

    /* if no path has been set then request one now */
    if (dirString[0] == '\0') {
        get_dir_path();
    }

    for (x = 0; x <= SXM_ARCH_NUM_SIDS; x++)
    {
        SXMPixImage pic;
        SXMAudioContentObject content;
        char fName[50];

        memset(&content, 0, sizeof(content));
        content.pix = &pic;
        if ((sxm_audio_extract_content(x, &content) == SXM_E_OK) && (content.valid & SXM_AUDIO_CONTENT_PIX))
        {
            if (content.pix->img.format == SXM_IMAGE_JPEG) {
                sxm_snprintf(&fName[0], sizeof(fName), "%ssid_%04d.jpg", dirString, x);
            }
            else if (content.pix->img.format == SXM_IMAGE_WEBP) {
                sxm_snprintf(&fName[0], sizeof(fName), "%ssid_%04d.webp", dirString, x);
            }

            cli_image_show(&content.pix->img);
            rc = cli_image_write(&fName[0], &content.pix->img);
            if (rc != SXM_E_OK) {
                cli_sdk_error("Failed to write image", rc);
            }
            else {
                cli_printf("Image has been saved to %s", &fName[0]);
            }
        }
    }
    CLI_RET_INT(rc);
}

#ifdef _DEBUG
/************************************************************************
* Name: pix_traverse_buff_cnt_list_command
* 
* Description: 
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *pix_traverse_buff_cnt_list_command(CliParserDesc parserDesc, int si) {

    int rc = SXM_E_OK;
    int sid;

    ARG_INT(0, pix, sid);

    rc = sxm_pix_traverse_buff_cnt_list((ushort)sid);

    CLI_RET_INT(rc);
}
#endif

/************************************************************************
* Name: pix_demo_command
* 
* Description: This function serves as a demonstration showing how to
*              start, monitor and use the Pix service.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *pix_demo_command(CliParserDesc parserDesc, int si) {
    char *word[3];
    int x;
    int rc = SXM_E_OK;

    /* read any option the user may have added to the demo command */
    for (x = 0; x < 3; x++) {
        word[x] = cli_parser_get_word(parserDesc, si+x);
        if (!word[x]) {
            break;
        }
    }
    /* start the demo */
    rc = cli_pix_demo_main(x, word);
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: pix_restore_command
* 
* Description: This function restores default settings for the Pix Service.
* This is done by deleting all Channel Default images and the pix database,
* then replacing these items with default settings stored in the folder 
* 'baselines' within the 'sirius-xm' folder. The 'baselines' folder will
* follow the same structure as 'sirius-xm', so the Channel Default Images
* will be in the sub-folder 'F\pix' and the database will be in the 
* sub-folder 'W\pix'. It is a good idea to stop the service first, if it 
* is running, then start it again when the restore operation is complete.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *pix_restore_command(CliParserDesc parserDesc, int si) {
    int rc;
    int isRestored = SXM_E_ERROR;
    void (*callback)(ushort, uint);
    UNUSED_VAR(si);

    rc = sxm_pix_stop();
    /* if stop OK or already stopped then proceed with Restore operation */
    if (rc == SXM_E_OK || rc == SXM_E_STATE) {
        isRestored = sxm_pix_restore_default_example();
        /* once complete then restart the service, here we are using some defaults
           but you can also save previous settings and use them here */
        rc = sxm_pix_start(callback_pix, 0);
        /* send a request */
        if (rc == SXM_E_OK) {
            /* setup a callback function to be notified when a request has been completed */
            callback = &pix_request_complete;
            /* start requests */
            rc = sxm_pix_request(callback, 0);
        }
    }
    if (isRestored != SXM_E_OK) {
        cli_printf("Restore Pix Operation failed!");
    }

    CLI_RET_INT(rc);
}

static Prefix commands[] = {
    {"debug", pix_debug_command, "[debug]. change the debug level on the pix module"},
    {"help", help_command, "print this text"},
    {"demo", pix_demo_command, " [run] [l#] [c#] [d#] run a demonstration of the pix module \n"	
     "              run options: \n"
     "                 r_all  - request callback for all SIDs (default)\n"
     "                 r_curr - request callback for current SID    \n"
     "                 r_sf   - request callback for current and Smart Favorite SIDs \n"
     "              other options:\n"
     "                 l - demo length in minutes (default = 1) \n"
     "                 c - number of channels to tune (default = 20)\n"
     "                 d - debug level\n"
    },
    {"start", pix_start_command, "[debug].  start the pix service"},
    {"status", pix_status_command, "show the status of the pix module"},
    {"request", pix_request_command, "start a pix request"},
    {"extract", pix_extract_command, "start a pix extraction"},
    {"stop", pix_stop_command, "stop the pix service"},
#ifdef _DEBUG
    {"list", pix_traverse_buff_cnt_list_command, "list the pix service image list for a given SID"},
#endif
    {"setsid", pix_ir_set_current_sid_command, "set current SID for the pix service IR image list"},
    {"updatefav", pix_ir_update_smart_fav_sid_command, "[id]. add a SID for the pix service Smart Favorite image list"},
    {"display", pix_display_command, "Display most recent images for all valid SIDs. \n"
    "                 If there is no valid image then the default channel image is shown"
    },
    {"version", pix_version_command, "Default Image Assignment Version"},
    {"restore", pix_restore_command, "Restore Default Images and Database."},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_pix_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "pix", si, commands);
}
#endif
