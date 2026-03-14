/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 *
 *   $Workfile:      CLISportsLogo.c $
 *   $Author(s):     Eugene Lopatukhin $
 *   $Creation Date: 6/8/2016 $
 *
 *   DESCRIPTION
 *
 *
 *   Test code for Sports Logo Service.

 ********************************************************************************/
#include <sxm_build.h>

#if SXM_USE_SPORTSLOGO
#include <sxm_sportslogo.h>
#include <sxm_sdk_cli.h>
#include "CLIImageInternal.h"

#if SXM_USE_HQ_SPORTSLOGO
 /* Function prototypes */
void cli_sportslogo_request_complete(uint type, uint param, uint logoId, byte logoVer, ptr usercx);
extern void cli_sportslogo_request_complete(uint type, uint param, uint logoId, byte logoVer, ptr usercx);

/* array of league strings for display purposes*/
static char *leagueString[] = {"NFL","MLB","NBA","NHL","CFB","CBK","WCBK"};

#else
 /* Function prototypes */
void cli_sportslogo_request_complete(uint type, uint param, byte logoId, byte logoVer, ptr usercx);
extern void cli_sportslogo_request_complete(uint type, uint param, byte logoId, byte logoVer, ptr usercx);

/* array of league strings for display purposes*/
static char *leagueString[] = {"NFL","MLB","NBA","NHL"};
#endif

/* this is the directory logos will be extracted to */
#define dirPath "c:\\temp\\sportslogos\\"

/************************************************************************
* Name: callback_sportslogo
* 
* Description : This function is a test callback function for a sportslogo
*               start. It is called when there is a status update, such
*               as when the startup completes.
*
* Parameters  :
*           1 : type - int indicating the type of message, such as error or status.
*           2 : param - int containing a parameter that may be passed to the callback.
* 
************************************************************************/
static void callback_sportslogo(int type, int param) {
    cli_print_status("SportsLogo callback", type, param);
}

/************************************************************************
* Name: sportslogo_request_complete
* 
* Description : This function is a test callback function for a sportslogo
*               request. When a request is successful this function will be called
*               and we can test or simulate possible Host actions here.
*
* Parameters  :
*           1 : type - Indicates what request data caused the callback.
*           2 : param - uint.
*           3 : logoId - logo id of file delivered.
*           4 : logoVer - logo version of file delivered.
*           5 : usercx - caller context pointer
* 
************************************************************************/
#if SXM_USE_HQ_SPORTSLOGO
void cli_sportslogo_request_complete(uint type, uint param, uint logoId, byte logoVer, ptr usercx) {

    static const char * typeString[]   = {"SXM_SPORTSLOGO_UPDATE"};
    static const char * detailString[] = {"ASSIGNMENT_TABLE", "LOGO_FILE_UPDATE"};
    UNUSED_VAR(usercx);

    cli_printf("sportslogo collection updated, type = %s, param = %s logoId = %d logoVer = %d", 
        typeString[type], detailString[param], logoId, logoVer);
}

#else
void cli_sportslogo_request_complete(uint type, uint param, byte logoId, byte logoVer, ptr usercx) {

    static const char * typeString[]   = {"SXM_SPORTSLOGO_UPDATE"};
    static const char * detailString[] = {"ASSIGNMENT_TABLE", "LOGO_FILE_UPDATE"};
    UNUSED_VAR(usercx);

    cli_printf("sportslogo collection updated, type = %s, param = %s logoId = %d logoVer = %d", 
        typeString[type], detailString[param], logoId, logoVer);
}
#endif

/************************************************************************
* Name: sportslogo_debug_command
* 
* Description : This function sets the debug level for the service.
*
* Parameters  :
*           1 : si - int
* 
************************************************************************/
static Value *sportslogo_debug_command(CliParserDesc parserDesc, int si) {
    int rc = 0;

    cli_parser_get_int(parserDesc, si, &rc);

    rc = sxm_sportslogo_set_debug(rc);
    if (rc != SXM_E_OK)
        cli_sdk_error("sxm_sportslogo_set_debug", rc);

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: sportslogo_start_command
* 
* Description: This function starts the service and reports an
* error if the service fails.
*
* Parameters:
* si - int
* 
************************************************************************/
static Value *sportslogo_start_command(CliParserDesc parserDesc, int si) {
    int rc;
    int level = 0;

    cli_parser_get_int(parserDesc, si, &level);

    if ((rc = sxm_sportslogo_start(callback_sportslogo, level)) != SXM_E_OK) {
        cli_sdk_error("sxm_sportslogo_start", rc);
    } else {
        cli_stoplist_push(sxm_sportslogo_stop);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: sportslogo_status_command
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
static Value *sportslogo_status_command(CliParserDesc parserDesc, int si) {

    SXMStatus status;
    int rc = sxm_sportslogo_status(&status);

    UNUSED_VAR(si);

    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_sportslogo_status", rc);
    } else {
        show_status(&status);
    }

    CLI_RET_INT(rc);
}

/************************************************************************
* Name: sportslogo_request_command
*
* Description: This function starts the service requests. This 
* starts the process of collecting logos for the service.
*
* Parameters:
* si - int  Currently not used.
* 
* Returns:
* Value indicating success or failure of the request command.
*
************************************************************************/
static Value *sportslogo_request_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    /* start requests */
    rc = sxm_sportslogo_request(&cli_sportslogo_request_complete, NULL);
    if (rc != SXM_E_OK) {
        cli_sdk_error("sxm_sportslogo_request", rc);
    }
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: sportslogo_showver_command
* 
* Description: This function displays assignent version for specified leagueId.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
static Value *sportslogo_showver_command(CliParserDesc parserDesc, int si) {
    int rc = SXM_E_OK;
    uint lver;
    int leagueId;
    
    cli_parser_get_int(parserDesc, si, &leagueId);
        
    if ((rc = sxm_sportslogo_get_version((SPORTS_LOGO_LEAGUE_ID)leagueId, &lver)) == SXM_E_OK) {
        cli_printf("league version is %d for league id %s", lver, leagueString[leagueId]);
    } else {
        if (rc == SXM_E_INVAL) {
            cli_sdk_error("sxm_sportslogo_request leagueId out of range", rc);
        }
        else {
            cli_sdk_error("sportslogo_showver_command", rc);
        }
    }
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: sportslogo_show_assignment
* 
* Description: This function displays assignent tables.
*
* Parameters:
* assignmentTable - pointer to sportslogo assignment table.
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
#if SXM_USE_HQ_SPORTSLOGO
static void sportslogo_show_assignment(SXMSportsLogoAssignmentTable *assignmentTable) {

    int leagueId, teamId, logoId;

    cli_printf("**********************************************");
    cli_printf("fallbackVerValid = %01d logoVer = %03d",
        assignmentTable->versionInfo.fallbackVerInfo.valid,
        assignmentTable->versionInfo.fallbackVerInfo.logoVer);

    /* process image id assignment info */
    for (leagueId = 0; leagueId < FIRST_NCAA_SPORTS_ID; leagueId++) {
        cli_printf("**********************************************");
        cli_printf("League = %02d LeagueVer = %03d", leagueId,
            assignmentTable->assignmentInfo.assignmentInfoLeague[leagueId].laver);

        for (teamId = 0; teamId < SXM_SPORTS_LOGO_TEAM_MAX_COUNT_STD; teamId++) {
            cli_printf("teamId = %02d logoIdValid = %01d sportsLogoId = %03d", teamId,
                assignmentTable->assignmentInfo.assignmentInfoLeague[leagueId].sportsLogoAssignLogoId[teamId].valid,
                assignmentTable->assignmentInfo.assignmentInfoLeague[leagueId].sportsLogoAssignLogoId[teamId].sportsLogoId);
        }
        cli_printf("");

        for (logoId = 0; logoId < SXM_SPORTSLOGO_ID_SIZE_MAX_STD; logoId++) {
            cli_printf("logoId = %02d logoVerValid = %01d LogoVer = %03d", logoId,
                assignmentTable->versionInfo.logoVerInfo[leagueId][logoId].valid,
                assignmentTable->versionInfo.logoVerInfo[leagueId][logoId].logoVer);
        }
        cli_printf("**********************************************");
    }
    for (leagueId = 0; leagueId < SXM_SPORTS_MAX_LEAGUES_NCAA; leagueId++) {
         cli_printf("**********************************************");
         cli_printf("League = %02d LeagueVer = %03d", (leagueId + SXM_HQ_CFB),
                assignmentTable->assignmentInfo.assignmentInfoLeagueNCAA[leagueId].laver);

        for (teamId = 0; teamId < SXM_SPORTS_LOGO_TEAM_MAX_COUNT_NCAA; teamId++) {
            cli_printf("teamId = %02d logoIdValid = %01d sportsLogoId = %03d", teamId,
                assignmentTable->assignmentInfo.assignmentInfoLeagueNCAA[leagueId].sportsLogoAssignLogoId[teamId].valid,
                assignmentTable->assignmentInfo.assignmentInfoLeagueNCAA[leagueId].sportsLogoAssignLogoId[teamId].sportsLogoId);
        }
        cli_printf("");
        cli_printf("**********************************************");
    }
    for (logoId = 0; logoId < SXM_SPORTSLOGO_ID_SIZE_MAX_NCAA; logoId++) {
        cli_printf("logoId = %02d logoVerValid = %01d LogoVer = %03d", logoId,
            assignmentTable->versionInfoNCAA.logoVerInfo[logoId].valid,
            assignmentTable->versionInfoNCAA.logoVerInfo[logoId].logoVer);
    }
    cli_printf("**********************************************");
}
#else

static void sportslogo_show_assignment(SXMSportsLogoAssignmentTable *assignmentTable) {

    int leagueId, teamId, logoId;

    cli_printf("**********************************************");
    cli_printf("fallbackVerValid = %01d logoVer = %03d",
        assignmentTable->versionInfo.fallbackVerInfo.valid,
        assignmentTable->versionInfo.fallbackVerInfo.logoVer);

    /* process image id assignment info */
    for (leagueId = 0; leagueId < SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX; leagueId++) {
        cli_printf("**********************************************");
        cli_printf("LeagueId = %02d LeagueVer = %03d", leagueId,
            assignmentTable->assignmentInfo.assignmentInfoLeague[leagueId].laver);

        for (teamId = 0; teamId < SXM_SPORTS_LOGO_TEAM_MAX_COUNT; teamId++) {
            cli_printf("teamId = %02d logoIdValid = %01d sportsLogoId = %03d", teamId,
                assignmentTable->assignmentInfo.assignmentInfoLeague[leagueId].sportsLogoAssignLogoId[teamId].valid,
                assignmentTable->assignmentInfo.assignmentInfoLeague[leagueId].sportsLogoAssignLogoId[teamId].sportsLogoId);
        }

        cli_printf("");

        for (logoId = 0; logoId < SXM_SPORTSLOGO_ID_SIZE_MAX; logoId++) {
            cli_printf("logoId = %02d logoVerValid = %01d LogoVer = %03d", logoId,
                assignmentTable->versionInfo.logoVerInfo[leagueId][logoId].valid,
                assignmentTable->versionInfo.logoVerInfo[leagueId][logoId].logoVer);
        }
        cli_printf("**********************************************");
    }
}
#endif

/************************************************************************
* Name: sportslogo_show_assignment_command
* 
* Description: This function displays assignent tables.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
static Value *sportslogo_show_assignment_command(CliParserDesc parserDesc, int si) {
  
    int rc = SXM_E_OK;
    SXMSportsLogoAssignmentTable assignmentTable;
    UNUSED_VAR(si);
            
    sxm_sportslogo_extract_assignment_table(&assignmentTable);
    sportslogo_show_assignment(&assignmentTable);
        
    CLI_RET_INT(rc);
}

/************************************************************************
* Name: sportslogo_extract_command
* 
* Description: This function starts an extraction for specified team/league.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
#if SXM_USE_HQ_SPORTSLOGO
static Value *sportslogo_extract_command(CliParserDesc parserDesc, int si) {

    SXMSportsLogoImage img;
    char fName[SXE_FILE_PATH_MAX_SIZE];
    int rc = SXM_E_INVAL;
    int intLID, intTID, intType;
    SPORTS_LOGO_LEAGUE_ID leagueId;
    UINT16 teamId;
    SPORTS_LOGO_BTYPE bType;

    cli_parser_get_int(parserDesc, si, &intLID);
    cli_parser_get_int(parserDesc, si+1, &intTID);
    cli_parser_get_int(parserDesc, si+2, &intType);

    leagueId = (SPORTS_LOGO_LEAGUE_ID)intLID;
    teamId = (UINT16)(intTID & 0xFFFF);
    bType = (SPORTS_LOGO_BTYPE)intType;
    if (teamId == 0) {                   
        rc = sxm_sportslogo_extract_league_logo(leagueId, bType, &img);
    } else {
        rc = sxm_sportslogo_extract_league_team_logo(leagueId, teamId, bType, &img);
    }

    if (rc == SXM_E_OK) {
        sxm_snprintf(&fName[0], sizeof(fName), "%s%s", dirPath, img.img.desc.file);
        cli_image_show(&img.img);
        /* show some image data */
        cli_printf("Logo ID = %d, Logo Length = %d, Version = %d, Fallback = %d", img.lId, img.ll, img.lVer, img.fallbackLogoFlag);

        if ((rc = sxm_mkdir(dirPath)) != SXM_E_OK) {
            cli_sdk_error("Cannot create path. Image extraction may not be possible", rc);
        }
        else {
            rc = cli_image_write(&fName[0], &img.img);
            if (rc == SXM_E_OK) {
                cli_printf("Logo extracted to %s\n", fName);
            }
        }
    }
    else {
        cli_sdk_error("Cannot extract image for given parameters", rc);
    }
    CLI_RET_INT(rc);
}

#else
static Value *sportslogo_extract_command(CliParserDesc parserDesc, int si) {

    SXMSportsLogoImage img;
    char fName[SXE_FILE_PATH_MAX_SIZE];
    int rc = SXM_E_INVAL;
    int intLID, intTID, intType;
    SPORTS_LOGO_LEAGUE_ID leagueId;
    UINT8 teamId;
    SPORTS_LOGO_BTYPE bType;

    cli_parser_get_int(parserDesc, si, &intLID);
    cli_parser_get_int(parserDesc, si+1, &intTID);
    cli_parser_get_int(parserDesc, si+2, &intType);

    if (intLID >= SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX || intLID < 0) {
        cli_sdk_error("invalid leagueId", rc);
    } else if (intTID > SXM_SPORTS_LOGO_TEAM_ID_MAX || intTID < 0) {
        cli_sdk_error("invalid teamId", rc);
    } else if ((intType != LIGHT) && (intType != DARK)) {
        cli_sdk_error("invalid background type", rc);
    } else {
        leagueId = (SPORTS_LOGO_LEAGUE_ID)intLID;
        teamId = (UINT8) intTID;
        bType = (SPORTS_LOGO_BTYPE)intType;
        if (teamId == 0) {                   
            rc = sxm_sportslogo_extract_league_logo(leagueId, bType, &img);
        } else {
            rc = sxm_sportslogo_extract_league_team_logo(leagueId, teamId, bType, &img);
        }

        if (rc == SXM_E_OK) {
            sxm_snprintf(&fName[0], sizeof(fName), "%sslogo_l%02d_t%02d.png", dirPath, leagueId, teamId);
            cli_image_show(&img.img);

            if ((rc = sxm_mkdir(dirPath)) != SXM_E_OK) {
                cli_sdk_error("Cannot create path. Image extraction may not be possible", rc);
            }
            else {
                rc = cli_image_write(&fName[0], &img.img);
                if (rc == SXM_E_OK) {
                    cli_printf("Logo extracted to %s\n", fName);
                }
            }
        }
        else {
            cli_sdk_error("Cannot extract image for given parameters", rc);
        }
    }
    CLI_RET_INT(rc);
}
#endif

/************************************************************************
* Name: sportslogo_extract_id_command
*
* Description: This function starts an extraction for specified image ID/version.
*
* Parameters:
* si - int
*
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
#if SXM_USE_HQ_SPORTSLOGO
static Value *sportslogo_extract_id_command(CliParserDesc parserDesc, int si) {

    SXMSportsLogoImage img;
    char fName[SXE_FILE_PATH_MAX_SIZE];
    int rc = SXM_E_INVAL;
    int intLID, intImageID, intImageVer, intType;
    SPORTS_LOGO_LEAGUE_ID leagueId;
    UINT16 logoId;
    UINT8 logoVer;
    SPORTS_LOGO_BTYPE bType;

    cli_parser_get_int(parserDesc, si, &intLID);
    cli_parser_get_int(parserDesc, si + 1, &intImageID);
    cli_parser_get_int(parserDesc, si + 2, &intImageVer);
    cli_parser_get_int(parserDesc, si + 3, &intType);


    leagueId = (SPORTS_LOGO_LEAGUE_ID)intLID;
    logoId = (UINT16)(intImageID & 0xFFFF);
    logoVer = (UINT8)(intImageVer & 0xFF);
    bType = (SPORTS_LOGO_BTYPE)intType;

    rc = sxm_sportslogo_extract_logo_by_id(leagueId, logoId, logoVer, bType, &img);

    if (rc == SXM_E_OK) {
        /* show some image data */
        cli_printf("Logo ID = %d, Logo Length = %d, Version = %d, Fallback = %d", img.lId, img.ll, img.lVer, img.fallbackLogoFlag);
        sxm_snprintf(&fName[0], sizeof(fName), "%s%s", dirPath, img.img.desc.file);
        cli_image_show(&img.img);
        if ((rc = sxm_mkdir(dirPath)) != SXM_E_OK) {
            cli_sdk_error("Cannot create path. Image extraction may not be possible", rc);
        }
        else {
            rc = cli_image_write(&fName[0], &img.img);
            if (rc == SXM_E_OK) {
                cli_printf("Logo extracted to %s\n", fName);
            }
        }
    }
    else {
        cli_sdk_error("Cannot extract image for given parameters", rc);
    }

    CLI_RET_INT(rc);
}

#else
static Value *sportslogo_extract_id_command(CliParserDesc parserDesc, int si) {

    SXMSportsLogoImage img;
    char fName[SXE_FILE_PATH_MAX_SIZE];
    int rc = SXM_E_INVAL;
    int intLID, intImageID, intImageVer, intType;
    SPORTS_LOGO_LEAGUE_ID leagueId;
    UINT8 logoId, logoVer;
    SPORTS_LOGO_BTYPE bType;

    cli_parser_get_int(parserDesc, si, &intLID);
    cli_parser_get_int(parserDesc, si + 1, &intImageID);
    cli_parser_get_int(parserDesc, si + 2, &intImageVer);
    cli_parser_get_int(parserDesc, si + 3, &intType);

    if (intLID >= SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX || intLID < 0) {
        cli_sdk_error("invalid leagueId", rc);
    }
    else if (intImageID > 0xFF || intImageID < 0) {
        cli_sdk_error("invalid logo ID", rc);
    }
    else if (intImageVer > 0xFF || intImageVer < 0) {
        cli_sdk_error("invalid logo version", rc);
    }
    else if ((intType != LIGHT) && (intType != DARK)) {
        cli_sdk_error("invalid background type", rc);
    }
    else {
        leagueId = (SPORTS_LOGO_LEAGUE_ID)intLID;
        logoId = (UINT8)(intImageID & 0xFF);
        logoVer = (UINT8)(intImageVer & 0xFF);
        bType = (SPORTS_LOGO_BTYPE)intType;

        rc = sxm_sportslogo_extract_logo_by_id(leagueId, logoId, logoVer, bType, &img);

        if (rc == SXM_E_OK) {
            sxm_snprintf(&fName[0], sizeof(fName), "%sslogo_l%02d_i%03d_v%03d.png", dirPath, leagueId, logoId, logoVer);
            cli_image_show(&img.img);
            if ((rc = sxm_mkdir(dirPath)) != SXM_E_OK) {
                cli_sdk_error("Cannot create path. Image extraction may not be possible", rc);
            }
            else {
                rc = cli_image_write(&fName[0], &img.img);
                if (rc == SXM_E_OK) {
                    cli_printf("Logo extracted to %s\n", fName);
                }
            }
        }
        else {
            cli_sdk_error("Cannot extract image for given parameters", rc);
        }
    }

    CLI_RET_INT(rc);
}
#endif

/************************************************************************
* Name: sportslogo_extract_all_command
* 
* Description: This function starts an extraction all sports logos.
*
* Parameters:
* si - int
* 
* Returns:
* Value indicating success or failure of the extract command.
*
************************************************************************/
#if SXM_USE_HQ_SPORTSLOGO
static Value *sportslogo_extract_all_command(CliParserDesc parserDesc, int si) {

    SXMSportsLogoImage img;
    char fName[SXE_FILE_PATH_MAX_SIZE];
    int rc = SXM_E_NOENT, iLID;
    SPORTS_LOGO_LEAGUE_ID leagueId;
    UINT16 teamId;
    SPORTS_LOGO_BTYPE bType = LIGHT;
    UINT16 maxNumberTeams;
    UNUSED_VAR(si);

    if ((rc = sxm_mkdir(dirPath)) != SXM_E_OK) {
        cli_sdk_error("Cannot create path. Image extraction may not be possible", rc);
    }
    else {
        for (iLID = 0; iLID < SXM_SPORTS_HQ_LOGO_LEAGUE_COUNT_MAX; iLID++) {
            leagueId = (SPORTS_LOGO_LEAGUE_ID)iLID;
            if (leagueId < SXM_HQ_CFB) {
                maxNumberTeams = SXM_SPORTS_LOGO_TEAM_ID_MAX;
            }
            else {
                maxNumberTeams = SXM_SPORTS_LOGO_TEAM_MAX_COUNT_NCAA;
            }
            for (teamId = 0; teamId <= maxNumberTeams; teamId++) {
                if (teamId == 0) {
                    rc = sxm_sportslogo_extract_league_logo(leagueId, bType, &img);
                }
                else {
                    rc = sxm_sportslogo_extract_league_team_logo(leagueId, teamId, bType, &img);
                }

                if (rc == SXM_E_OK) {
                    sxm_snprintf(&fName[0], sizeof(fName), "%s%s", dirPath, img.img.desc.file);
                    cli_image_show(&img.img);
                    rc = cli_image_write(&fName[0], &img.img);
                    if (rc == SXM_E_OK) {
                        cli_printf("Logo extracted to %s\n", fName);
                    }
                }
            }
        }
    }

    CLI_RET_INT(rc);
}

#else
static Value *sportslogo_extract_all_command(CliParserDesc parserDesc, int si) {

    SXMSportsLogoImage img;
    char fName[SXE_FILE_PATH_MAX_SIZE];
    int rc = SXM_E_NOENT, iLID;
    SPORTS_LOGO_LEAGUE_ID leagueId;
    UINT8 teamId;
    SPORTS_LOGO_BTYPE bType = LIGHT;
    UNUSED_VAR(si);

    if ((rc = sxm_mkdir(dirPath)) != SXM_E_OK) {
        cli_sdk_error("Cannot create path. Image extraction may not be possible", rc);
    }
    else {
        for (iLID = 0; iLID < SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX; iLID++) {
            leagueId = (SPORTS_LOGO_LEAGUE_ID)iLID;
            for (teamId = 0; teamId <= SXM_SPORTS_LOGO_TEAM_ID_MAX; teamId++) {
                if (teamId == 0) {
                    rc = sxm_sportslogo_extract_league_logo(leagueId, bType, &img);
                }
                else {
                    rc = sxm_sportslogo_extract_league_team_logo(leagueId, teamId, bType, &img);
                }

                if (rc == SXM_E_OK) {

                    sxm_snprintf(&fName[0], sizeof(fName), "%sslogo_l%02d_t%02d.png", dirPath, leagueId, teamId);
                    cli_image_show(&img.img);
                    rc = cli_image_write(&fName[0], &img.img);
                    if (rc == SXM_E_OK) {
                        cli_printf("Logo extracted to %s\n", fName);
                    }
                }
            }
        }
    }

    CLI_RET_INT(rc);
}
#endif

/************************************************************************
* Name: sportslogo_stop_command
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
static Value *sportslogo_stop_command(CliParserDesc parserDesc, int si) {
    int rc;

    UNUSED_VAR(si);

    if ((rc = sxm_sportslogo_stop()) != SXM_E_OK)
        cli_sdk_error("sxm_sportslogo_stop", rc);
    else
        cli_stoplist_remove(sxm_sportslogo_stop);

    CLI_RET_INT(rc);
}


static Value *help_command(CliParserDesc, int);


static Prefix commands[] = {
    {"debug", sportslogo_debug_command, "[debug]. change the debug level on the sportslogo module"},
    {"help", help_command, "print this text"},
    {"start", sportslogo_start_command, "[debug].  start the sportslogo service"},
    {"status", sportslogo_status_command, "show the status of the sportslogo module"},
    {"request", sportslogo_request_command, "start a sportslogo request"},
    {"extractall", sportslogo_extract_all_command, "Extract logos for all leagues/teams"},
    {"extract", sportslogo_extract_command, "[leagueId][teamId 0-league_logo][background 0-light 1-dark]Extract logo for specified league/team/background"},
    {"extractid", sportslogo_extract_id_command, "[leagueId][logoID 0-default][logoVer][background 0-light 1-dark]Extract logo image for specified ID/version/background"},
    {"showver", sportslogo_showver_command, "[leagueId] Show league logo version for specified league"},
    {"showassignment", sportslogo_show_assignment_command, "Show assignment data for sportslogo service"},
    {"stop", sportslogo_stop_command, "stop the sportslogo service"},
    {NULL, NULL, NULL}
};

static Value *help_command(CliParserDesc parserDesc, int si) {

    UNUSED_VAR(parserDesc);
    UNUSED_VAR(si);

    cli_print_help(commands);
    return NULL;
}

Value *cli_sportslogo_command(CliParserDesc parserDesc, int si) {
    return cli_parser_dispatch(parserDesc, "sportslogo", si, commands);
}
#endif
