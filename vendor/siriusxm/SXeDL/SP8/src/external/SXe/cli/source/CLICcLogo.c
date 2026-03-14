/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 *
 *   $Workfile:      CLICcLogo.c $
 *   $Author(s):     David Franklin $
 *   $Creation Date: 3/31/2016 $
 *
 *   DESCRIPTION
 *
 *
 *   Test code for Channel & Category Logo Service.

 ********************************************************************************/
#include <sxm_build.h>

#if (SXM_USE_CCLOGO || SXM_USE_HQCCLOGO)
#include <sxm_cclogo.h>
#include <sxm_sdk_cli.h>
#include <CLIImageInternal.h>

 /* Function prototypes */
void cli_cclogo_request_complete(uint type, uint param, ushort id, byte version, ptr usercx);

/* this is the directory images will be extracted to */
static char dirString[SXE_FILE_PATH_MAX_SIZE] = {'\0'}; //{"D:\\Projects\\SXM17\\test\\"};

extern void sxm_cclogo_cb_channel_version_update(UINT16 *version);
extern void sxm_cclogo_cb_super_category_version_update(UINT16 *version);
extern void sxm_cclogo_cb_category_version_update(UINT16 *version);
extern void sxm_cclogo_complete_au(byte *buff, int pl, ptr dsuser);
extern void cli_cclogo_request_complete(uint type, uint param, ushort id, byte version, ptr usercx);
static Value *help_command(CliParserDesc parserDesc, int si);

/************************************************************************
* Name: callback_cclogo
* 
* Description : This function is a test callback function for a cclogo
*               start. It is called when there is a status update, such
*               as when the startup completes.
*
* Parameters  :
*           1 : type - int indicating the type of message, such as error or status.
*           2 : param - int containing a parameter that may be passed to the callback.
* 
************************************************************************/
static void callback_cclogo(int type, int param) {
    cli_print_status("CCLogo", type, param);
}

/************************************************************************
* Name: cclogo_request_complete
* 
* Description : This function is a test callback function for a cclogo
*               request. When a request is successful this function will be called
*               and we can test or simulate possible Host actions here.
*
* Parameters  :
*           1 : type - Indicates what request data caused the callback.
*           2 : param - uint.
* 
************************************************************************/
void cli_cclogo_request_complete(uint type, uint param, ushort id, byte version, ptr usercx) {
    UNUSED_VAR(usercx);

    cli_printf("cclogo collection updated, type = %i, param = %i", type, param);
    switch (type) {
    case SXM_CCLOGO_ASSIGNMENT_CHANGE:
        if (param == SXM_CCLOGO_CHANNEL_TABLE)
            cli_printf("Channel Assignment table update");
        else if (param == SXM_CCLOGO_SUPER_CATEGORY_TABLE)
            cli_printf("Super Category Assignment table update");
        else if (param == SXM_CCLOGO_CATEGORY_TABLE)
            cli_printf("Category Assignment table update");
        else
            cli_printf("Unknown Assignment table");
        break;
    case SXM_CCLOGO_DEFAULT_CHANGE:
        if (param == SXM_CCLOGO_CHANNEL_TABLE) {
            cli_printf("Default Channel Logo Changed, version = %d", version);
        }
        else if (param == SXM_CCLOGO_SUPER_CATEGORY_TABLE) {
            cli_printf("Default Super Category Logo Changed, version = %d", version);
        }
        else if (param == SXM_CCLOGO_CATEGORY_TABLE) {
            cli_printf("Default Category Logo Changed, version = %d", version);
        }
        break;
    case SXM_CCLOGO_IMAGE_CHANGE:
        if (param == SXM_CCLOGO_CHANNEL_TABLE) {
            cli_printf("Channel Logo Changed, ID = %d, version = %d", id, version);
        }
        else if (param == SXM_CCLOGO_SUPER_CATEGORY_TABLE) {
            cli_printf("Super Category Logo Changed, ID = %d, version = %d", id, version);
        }
        else if (param == SXM_CCLOGO_CATEGORY_TABLE) {
            cli_printf("Category Logo Changed, ID = %d, version = %d", id, version);
        }        break;
    case SXM_CCLOGO_IMAGE_DELETE:
        if (param == SXM_CCLOGO_CHANNEL_TABLE) {
            cli_printf("Channel Logo Deleted, ID = %d, version = %d", id, version);
        }
        else if (param == SXM_CCLOGO_SUPER_CATEGORY_TABLE) {
            cli_printf("Super Category Logo Deleted, ID = %d, version = %d", id, version);
        }
        else if (param == SXM_CCLOGO_CATEGORY_TABLE) {
            cli_printf("Category Logo Deleted, ID = %d, version = %d", id, version);
        }        break;
    default:
        cli_printf("Unknown request type");
    }

}

/************************************************************************
* Name: cclogo_debug_command
* 
* Description : This function sets the debug level for the service.
*
* Parameters  :
*           1 : si - int
* 
************************************************************************/
static Value *cclogo_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_cclogo_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_cclogo_set_debug", rc);

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: cclogo_start_command
* 
* Description: This function starts the service and reports an
* error if the service fails.
*
* Parameters:
* si - int
* 
************************************************************************/
static Value *cclogo_start_command(CliParserDesc parserDesc, int si) {
    int rc;
    int level = 0;

    cli_parser_get_debug_level(parserDesc, si, &level);

    if ((rc = sxm_cclogo_start(callback_cclogo, level)) != SXM_E_OK) {
        cli_sdk_error("sxm_cclogo_start", rc);
    }
    else {
        cli_stoplist_push(sxm_cclogo_stop);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: cclogo_status_command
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
static Value *cclogo_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_cclogo_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK)
    {
        cli_sdk_error("sxm_cclogo_status", rc);
    }
    else
    {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: cclogo_request_command
*
* Description: This function starts the service requests. This 
* starts the process of collecting images for the service.
*
* Parameters:
* si - int  Currently not used.
* 
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *cclogo_request_command(CliParserDesc parserDesc, int si) {
    /* initialize SID to given SID for testing */
    int rc;
    UNUSED_VAR(si);

    /* start requests */
    rc = sxm_cclogo_request(&cli_cclogo_request_complete, NULL);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_cclogo_request", rc);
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
        cli_sdk_error("No path string", SXM_E_FAULT);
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
* Name: cclogo_extract_command
* 
* Description: This function starts an extraction for the given SID.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
static Value *cclogo_extract_command(CliParserDesc parserDesc, int si) {
    ccLogoImage pic;
    int rc;
    int iid, itype, ibckgnd;
    UINT8 type = UINT8MAX, bckgnd = UINT8MAX;
    UINT16 id = UINT8MAX;
  
    ARG_INT(0, cclogo, itype);
    ARG_INT(1, cclogo, iid);
    ARG_INT(2, cclogo, ibckgnd);

    if (0 <= itype && itype <= UINT8MAX) {
        type = (UINT8)itype;
    }
    if (0 <= iid && iid <= UINT16MAX) {
        id = (UINT16)iid;
    }
    if (0 <= ibckgnd && ibckgnd <= UINT8MAX) {
        bckgnd = (UINT8)ibckgnd;
    }

    if ((rc = sxm_cclogo_extract_image(type, id, bckgnd, &pic)) == SXM_E_OK) {
        if (pic.type == SXM_CCLOGO_CHANNEL_TABLE)
        {
            cli_printf("Channel Image found.");
        }
        else if (pic.type == SXM_CCLOGO_SUPER_CATEGORY_TABLE)
        {
            cli_printf("Super Category Image found.");
        }
        else if (pic.type == SXM_CCLOGO_CATEGORY_TABLE)
        {
            cli_printf("Category Image found.");
        }
        else {
            cli_printf("Default Image found");
        }
    } else {
        switch (rc) {
            case SXM_E_FAULT:
                cli_printf("Invalid user memory.");
                break;
            case SXM_E_INVAL:
                cli_printf("Invalid input data.");
                break;
            case SXM_E_STATE:
                cli_printf("Service not running.");
                break;
            case SXM_E_NOENT:
                cli_printf("No image available.");
                break;
        }
    }

    if (rc == SXM_E_OK) {
        char fName[196];
        /* if no path has been set then request one now */
        if (dirString[0] == '\0') {
            get_dir_path();
        }
        sxm_snprintf(fName, sizeof(fName), "%simage.png", dirString);
        cli_image_show(&pic.img);
        rc = cli_image_write(fName, &pic.img);
        if (rc != SXM_E_OK) {
            cli_sdk_error("Failed to write image", rc);
        }
        else {
            cli_printf("Image has been written to %s", fName);
        }
    }
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: cclogo_extract_by_id_command
* 
* Description: This function starts an extraction for the given ID and Version.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
static Value *cclogo_extract_by_id_command(CliParserDesc parserDesc, int si) {
    ccLogoImage pic;
    int rc;
    int iid, itype, ibckgnd, iversion;
    UINT8 type = UINT8MAX, bckgnd = UINT8MAX, version = UINT8MAX;
    UINT16 id = UINT8MAX;
  
    ARG_INT(0, cclogo, itype);
    ARG_INT(1, cclogo, iid);
    ARG_INT(2, cclogo, ibckgnd);
    ARG_INT(3, cclogo, iversion);

    if (0 <= itype && itype <= UINT8MAX) {
        type = (UINT8)itype;
    }
    if (0 <= iid && iid <= UINT16MAX) {
        id = (UINT16)iid;
    }
    if (0 <= ibckgnd && ibckgnd <= UINT8MAX) {
        bckgnd = (UINT8)ibckgnd;
    }
    if (0 <= iversion && iversion <= UINT8MAX) {
        version = (UINT8)iversion;
    }

    if  ((rc = sxm_cclogo_extract_image_by_id(type, id, bckgnd, version, &pic)) == SXM_E_OK) {
        if (pic.type == SXM_CCLOGO_CHANNEL_TABLE)
        {
            cli_printf("Channel Image found.");
        }
        else if (pic.type == SXM_CCLOGO_SUPER_CATEGORY_TABLE)
        {
            cli_printf("Super Category Image found.");
        }
        else if (pic.type == SXM_CCLOGO_CATEGORY_TABLE)
        {
            cli_printf("Category Image found.");
        }
        else {
            cli_printf("Default Image found");
        }
    } else {
        switch (rc) {
        case SXM_E_FAULT:
            cli_printf("Invalid user memory.");
            break;
        case SXM_E_INVAL:
            cli_printf("Invalid input data.");
            break;
        case SXM_E_STATE:
            cli_printf("Service not running.");
            break;
        case SXM_E_NOENT:
            cli_printf("No image available.");
            break;
        }
    }

    if (rc == SXM_E_OK) {
        char fName[196];
        /* if no path has been set then request one now */
        if (dirString[0] == '\0') {
            get_dir_path();
        }
        sxm_snprintf(fName, sizeof(fName), "%simage.png", dirString);
        cli_image_show(&pic.img);
        rc = cli_image_write(fName, &pic.img);
        if (rc != SXM_E_OK) {
            cli_sdk_error("Failed to write image", rc);
        }
        else {
            cli_printf("Image has been written to %s", fName);
        }
    }
 /*   extract_index++;*/
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: cclogo_extract_assignment_command
* 
* Description: This function starts an extraction of the current Assignments.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
static Value *cclogo_extract_assignment_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    int x;
#if (SXM_USE_HQCCLOGO)
    int group;
#endif
    ccLogoAssignmentTable table;

    UNUSED_VAR(si);

    if ((rc = sxm_cclogo_extract_assignment_table(&table)) != SXM_E_OK) {
        cli_sdk_error("Failed to extract Table", rc);
    }
    else {
        if ((table.chTable.fCurrent == TRUE) && (table.chTable.fValid == TRUE)) {
            cli_printf("Channel Table Version = %d", table.chTable.version);
            cli_printf("----------------------");

#if (SXM_USE_HQCCLOGO)
            for (group = 0; group < table.chTable.groupCount; group++) {
                for (x = 0; x < table.chTable.chAssignGroupInfo[group].acnt; x++) {
                    cli_printf("ID = %d, Version = %d", table.chTable.logoID[table.chTable.chAssignGroupInfo[group].baseEsid + x], 
                                                        table.chTable.logoVer[table.chTable.chAssignGroupInfo[group].baseEsid + x]);
                }
            }
#else

            for (x = 0; x < table.chTable.acnt; x++) {
                cli_printf("ID = %d, Version = %d", table.chTable.logoID[x], table.chTable.logoVer[x]);
            }
#endif


        }
        else {
            cli_printf("Channel Table invalid");
        }
        if ((table.superCatTable.fCurrent == TRUE) && (table.superCatTable.fValid == TRUE)) {
            cli_printf("Super Category Table Version = %d", table.superCatTable.version);
            cli_printf("----------------------");
            for (x = 0; x < table.superCatTable.acnt; x++) {
                cli_printf("ID = %d, Version = %d", table.superCatTable.logoID[x], table.superCatTable.logoVer[x]);
            }
        }
        else {
            cli_printf("Super Category Table invalid");
        }
        if ((table.catTable.fCurrent == TRUE) && (table.catTable.fValid == TRUE)) {
            cli_printf("Category Table Version = %d", table.catTable.version);
            cli_printf("----------------------");
            for (x = 0; x < table.catTable.acnt; x++) {
                cli_printf("ID = %d, Version = %d", table.catTable.logoID[x], table.catTable.logoVer[x]);
            }
        }
        else {
            cli_printf("Category Table invalid");
        }
    }
 /*   extract_index++;*/
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: cclogo_stop_command
* 
* Description: This function stops the service.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the stop command.
*
************************************************************************/
static Value *cclogo_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_cclogo_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_cclogo_stop", rc);
    else
        cli_stoplist_remove(sxm_cclogo_stop);

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: cclogo_version_command
* 
* Description: This function provides the service content version.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the version command.
*
************************************************************************/
static Value *cclogo_version_command(CliParserDesc parserDesc, int si) {
    int rc;
    uint ver;
    int type;

    ARG_INT(0, cclogo, type);

    rc = sxm_cclogo_get_version((UINT8)type, &ver);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_cclogo_get_version", rc);
    }
    else {
        switch (type) {
        case SXM_CCLOGO_CHANNEL_TABLE:
            cli_printf("Channel Table version is %u", ver);
            break;
        case SXM_CCLOGO_SUPER_CATEGORY_TABLE:
            cli_printf("Super Category Table version is %u", ver);
            break;
        case SXM_CCLOGO_CATEGORY_TABLE:
            cli_printf("Category Table version is %u", ver);
            break;
        }
    }
    CLI_RET_INT(rc);
}

/*********************************************************************************
 * This function performs the needed steps to restore defaults settings for the 
 * service. First, all existing files are deleted, then the files with
 * original default settings are copied in place of the deleted items.
 *
 * \retval      SXM_E_OK    Default settings restored.
 * \retval      SXM_E_ERROR An error occurred while trying to restore. The 
 *                          operation did not complete successfully.
 *
 **********************************************************************************/
static int sxm_cclogo_restore_default_example(void) {
    int rc = SXM_E_OK;
    char fromDirectory[MAX_FILENAME_SIZE];
    char toDirectory[MAX_FILENAME_SIZE];

    switch(rc) {
    default:
        cli_printf("Step 1: Remove current images.");
        cli_makepath(fromDirectory, MAX_FILENAME_SIZE, 'F', "cclogo", "");
        rc = sxm_rmdir(fromDirectory, SXM_PAL_RMDIR_F_RECURSIVE);
        if (rc != 0) {
            break;
        }

        /* in this example a copy of the default images is kept in the folder baselines\F\cclogo */
        cli_printf("Step 2: Restore default images.");
        cli_makepath(toDirectory, MAX_FILENAME_SIZE, 'F', "cclogo", "");
        cli_baseline_makepath(fromDirectory, MAX_FILENAME_SIZE, 'F', "cclogo", "");
        rc = copydir(toDirectory, fromDirectory);
        if (rc != SXM_E_OK) {
            break;
        }

        cli_printf("Step 3: Remove current DB.");
        cli_makepath(fromDirectory, MAX_FILENAME_SIZE, 'T', "cclogo", "");
        rc = sxm_rmdir(fromDirectory, SXM_PAL_RMDIR_F_RECURSIVE);
        if (rc != 0) {
            break;
        }

        cli_printf("Step 4: Restore default DB.");
        cli_makepath(toDirectory, MAX_FILENAME_SIZE, 'T', "cclogo", "");
        cli_baseline_makepath(fromDirectory, MAX_FILENAME_SIZE, 'T', "cclogo", "");
        rc = copydir(toDirectory, fromDirectory);
        if (rc != SXM_E_OK) {
            break;
        }
    }
    return rc;
}

/************************************************************************
* Name: cclogo_restore_command
* 
* Description: This function restores default settings for the Service.
* This is done by deleting all Channel Default images and the database,
* then replacing these items with default settings stored in the folder 
* 'baselines' within the 'sirius-xm' folder. The 'baselines' folder will
* follow the same structure as 'sirius-xm', so the Channel Default Images
* will be in the sub-folder 'F\cclogo' and the database will be in the 
* sub-folder 'W\cclogo'. It is a good idea to stop the service first, if it 
* is running, then start it again when the restore operation is complete.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the command.
*
************************************************************************/
static Value *cclogo_restore_command(CliParserDesc parserDesc, int si) {
    int rc;
    int isRestored = SXM_E_ERROR;
    UNUSED_VAR(si);

    rc = sxm_cclogo_stop();
    /* if stop OK or already stopped then proceed with Restore operation */
    if (rc == SXM_E_OK || rc == SXM_E_STATE) {
        isRestored = sxm_cclogo_restore_default_example();
        /* once complete then restart the service, here we are using some defaults
           but you can also save previous settings and use them here */
        rc = sxm_cclogo_start(callback_cclogo, 0);
        /* send a request */
        if (rc == SXM_E_OK) {
            /* start requests */
            rc = sxm_cclogo_request(&cli_cclogo_request_complete, NULL);
        }
    }
    if (isRestored == SXM_E_OK) {
        cli_printf("Restore Channel Logo Operation complete!");
    }
    else {
        cli_printf("Restore Channel Logo Operation failed!");
    }
    CLI_RET_INT(rc);
}

static Prefix commands[] = {
    {"debug", cclogo_debug_command, "[debug]. change the debug level on the channel logo module"},
    {"help", help_command, "print this text"},
    {"start", cclogo_start_command, "[debug].  start the channel logo service"},
    {"status", cclogo_status_command, "show the status of the logo module"},
    {"request", cclogo_request_command, "start a service request"},
    {"extract", cclogo_extract_command, "start a service extraction"},
    {"extract_by_id", cclogo_extract_by_id_command, "start a service extraction using ID and Version"},
    {"extract_table", cclogo_extract_assignment_command, "start a service extraction to get Assignment Table"},
    {"stop", cclogo_stop_command, "stop the service service"},
    {"version", cclogo_version_command, "Image Assignment Version"},
    {"restore", cclogo_restore_command, "Restore Default Images and Database."},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_cclogo_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "cclogo", si, commands);
}
#endif
