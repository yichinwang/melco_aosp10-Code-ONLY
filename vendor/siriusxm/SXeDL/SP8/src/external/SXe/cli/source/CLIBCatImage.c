/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 *
 *   $Workfile:      CLIBCatImage.c $
 *   $Author(s):     Eugene Lopatukhin $
 *   $Creation Date: 4/15/2016 $
 *
 *   DESCRIPTION
 *
 *
 *   Test code for Background Category Image Service.

 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_BCATIMAGE
#include <sxm_bcatimage.h>
#include <sxm_sdk_cli.h>
#include "CLIImageInternal.h"

/* Function prototypes */
void cli_bcatimage_request_complete(uint type, uint param, byte catId, ptr usercx);
extern void cli_bcatimage_request_complete(uint type, uint param, byte catId, ptr usercx);

static int save_image(const char *pathName, const SXMBcatImage *pic) {
    int rc;
    cli_printf("Saving image as %s %s",
        (pic->iType == LANDSCAPE ? "landscape" : "portrait"), pathName);
    cli_image_show(&pic->img);
    rc = cli_image_write(pathName, &pic->img);
    if (rc != SXM_E_OK) {
        cli_sdk_error("Failed to save image", rc);
    }
    else {
        cli_printf("Image has been saved to %s", pathName);
    }
    return rc;
}

/************************************************************************
* Name: callback_bcatimage
* 
* Description : This function is a test callback function for a bcatimage
*               start. It is called when there is a status update, such
*               as when the startup completes.
*
* Parameters  :
*           1 : type - int indicating the type of message, such as error or status.
*           2 : param - int containing a parameter that may be passed to the callback.
* 
************************************************************************/
static void callback_bcatimage(int type, int param) {
    cli_print_status("BCatImage callback", type, param);
}

/************************************************************************
* Name: cli_bcatimage_request_complete
* 
* Description : This function is a test callback function for a bcatimage
*               request. When a request is successful this function will be called
*               and we can test or simulate possible Host actions here.
*
* Parameters  :
*           1 : type - Indicates what request data caused the callback.
*           2 : param - uint.
* 
************************************************************************/
void cli_bcatimage_request_complete(uint type, uint param, byte catId, ptr usercx) {
    static const char * typeString[]   = {"SXM_BCATIMAGE_UPDATE"};
    static const char * detailString[] = {"ASSIGNMENT_TABLE", "IMAGE_FILE_UPDATE"}; 
    UNUSED_VAR(usercx);

    cli_printf("bcatimage collection updated, type = %s, param = %s catId = %d", typeString[type], detailString[param], catId);
}

/************************************************************************
* Name: bcatimage_debug_command
* 
* Description : This function sets the debug level for the service.
*
* Parameters  :
*           1 : si - int
* 
************************************************************************/
static Value *bcatimage_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_debug_level(parserDesc, si, &rc);

    rc = sxm_bcatimage_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_bcatimage_set_debug", rc);

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: bcatimage_start_command
* 
* Description: This function starts the service and reports an
* error if the service fails.
*
* Parameters:
* si - int
* 
************************************************************************/
static Value *bcatimage_start_command(CliParserDesc parserDesc, int si) {
    int rc;
    int level = 0;

    cli_parser_get_debug_level(parserDesc, si, &level);

    if ((rc = sxm_bcatimage_start(callback_bcatimage, level)) != SXM_E_OK) {
        cli_sdk_error("sxm_bcatimage_start", rc);
    } else {
        cli_stoplist_push(sxm_bcatimage_stop);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: bcatimage_status_command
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
static Value *bcatimage_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_bcatimage_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_bcatimage_status", rc);
    } else {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: bcatimage_request_command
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
static Value *bcatimage_request_command(CliParserDesc parserDesc, int si) {
    int rc;
    UNUSED_VAR(si);

    /* start requests */
    rc = sxm_bcatimage_request(&cli_bcatimage_request_complete, NULL);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_bcatimage_request", rc);
    }
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: bcatimage_show_assignment
* 
* Description: This function displays assignment tables.
*
* Parameters:
* assignmentTable - pointer to bcatimage assignment table.
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
static void bcatimage_show_assignment(SXMBcatImageAssignmentTable *assignmentTable) {
    int catId, imageId;

    printf("\nbackver = %03d\n", assignmentTable->assignmentInfo.backver);     
    for (catId = 0; catId < SXM_BCATIMAGE_CATID_MAX_NUM_COUNT; catId++) {
         printf("catId = %03d valid = %01d imageId = %03d\n",
            catId, 
            assignmentTable->assignmentInfo.catAssignImageId[catId].valid,
            assignmentTable->assignmentInfo.catAssignImageId[catId].catAssignImageId);
    }

    printf("\nupdateFileVer = %03d\n", assignmentTable->versionInfo.updateFileVersion);
    for (imageId = 0; imageId < SXM_BCATIMAGE_IMAGE_ID_MAX_NUM_COUNT; imageId++) {
        printf("imageId = %03d valid = %01d imageVer = %03d\n",
            imageId,
            assignmentTable->versionInfo.fileVerForImageId[imageId].valid,
            assignmentTable->versionInfo.fileVerForImageId[imageId].fileVerForImageId);
    }
}

/************************************************************************
* Name: sportslogo_show_assignment_command
* 
* Description: This function displays assignment tables.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
static Value *bcatimage_show_assignment_command(CliParserDesc parserDesc, int si) {
  
    int rc = SXM_E_OK;
    SXMBcatImageAssignmentTable assignmentTable;
    UNUSED_VAR(si);
            
    sxm_bcatimage_extract_assignment_table(&assignmentTable);
    bcatimage_show_assignment(&assignmentTable);
        
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: bcatimage_extract_command
* 
* Description: This function starts an extraction for the given cat id.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
static Value *bcatimage_extract_command(CliParserDesc parserDesc, int si) {
    SXMBcatImage img;
    int rc = SXM_E_INVAL;
    int catId, from, to, i;
  
    ARG_INT(0, bcatimage, catId);
    switch(rc) {
    default:
        if (catId == 255) {
            from = SXM_BCATIMAGE_MIN_CAT_NUM;
            to = SXM_BCATIMAGE_MAX_CAT_NUM;
        } else if (catId >= SXM_BCATIMAGE_MIN_CAT_NUM && catId <= SXM_BCATIMAGE_MAX_CAT_NUM) {
            from = to = catId;
        } else {
            cli_parser_error("Argument out of range.");
            CLI_RET_ERROR(PARSE_E_ARG);
          }

        for (i = from; i <= to; i++)
        {
            if  ((rc = sxm_bcatimage_extract_image((UINT8)i,  &img)) == SXM_E_OK)
            {
                char *path = NULL;
                char fName[SXE_FILE_PATH_MAX_SIZE] = "";
                ARG_QSTRING(1, bcatimage, path);
                sxm_snprintf(fName, sizeof(fName) - 1, "%s\\catId%02d.jpg", path, i);
                rc = save_image(&fName[0], &img);
            }
            else
            {
                cli_printf("Image for category %d not available.", i);
            }
        }
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: bcatimage_extract_by_id_command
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
static Value *bcatimage_extract_by_id_command(CliParserDesc parserDesc, int si) {
    SXMBcatImage img;
    int rc;
    int id, version;

    ARG_INT(0, bcatimage, id);
    ARG_INT(1, bcatimage, version);

    if ((rc = sxm_bcatimage_extract_image_by_id((UINT8)id, (UINT8)version, &img)) == SXM_E_OK)
    {
        char *path = NULL;
        char fName[SXE_FILE_PATH_MAX_SIZE] = "";
        ARG_QSTRING(2, bcatimage, path);
        sxm_snprintf(fName, sizeof(fName) - 1, "%s\\id%02dver%03d.jpg", path, id, version);
        rc = save_image(&fName[0], &img);
    }
    else
    {
        switch (rc)
        {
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
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: bcatimage_stop_command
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
static Value *bcatimage_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_bcatimage_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_bcatimage_stop", rc);
    else
        cli_stoplist_remove(sxm_bcatimage_stop);

    CLI_RET_INT(rc);
}


static Value *help_command(CliParserDesc, int);


static Prefix commands[] = {
    {"debug", bcatimage_debug_command, "[debug]. change the debug level on the bcatimage module"},
    {"help", help_command, "print this text"},
    {"start", bcatimage_start_command, "[debug].  start the bcatimage service"},
    {"status", bcatimage_status_command, "show the status of the bcatimage module"},
    {"request", bcatimage_request_command, "start a bcatimage request"},
    {"extract", bcatimage_extract_command, "[categoryId or 255 for all cats][path] Extract image for specified category id"},
    {"extract_by_id", bcatimage_extract_by_id_command, "[id][version][path] Extract image by id and version"},
    {"showassignment", bcatimage_show_assignment_command, "Show assignment data for bcatimage service"},
    {"stop", bcatimage_stop_command, "stop the bcatimage service"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_bcatimage_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "bcatimage", si, commands);
}
#endif
