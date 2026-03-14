/************************************************************************
 *                                                                      *
 *            Create the SXMBcatimage Baseline File                     *
 *            ===============================                           *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Create and dump SXMBcatimage almost-tfile                         *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "sportslogo"

#include <sxm_build.h>

#if SXM_USE_SPORTSLOGO

#include "sdkfiles.h"
#include <ctype.h>
#include <util/sxm_image_internal.h>

#define SDKFILES_BUILDER
#include <sportslogo/sxm_sportslogo_internal.h>
#undef SDKFILES_BUILDER

#define SXM_SPORTSLOGO_NUM_BASELINE_LOGOS_MAX 400


/* Sports Logo user data used in file enumeration */
typedef struct {
    sportsLogoRunTimeFileVersionData *pVersionInfo; /* Pointer to file version structure */
    uint numAddedFiles;                             /* Number of files saved */
    uint numFilesTotal;                             /* Total number of files */
    SXMMakePathCallback_t makePath;
} SportsLogoUserData;

static void sportslogo_build_assignment_table(sportsLogoRunTimeAssignmentData *pAssgnementInfo) {
    /* clear out image id info */
    memset(pAssgnementInfo, 0, sizeof(sportsLogoRunTimeAssignmentData));
    /* set to invalid which insures assignment table processing on cold start */
    pAssgnementInfo->laver = SXM_SPORTSLOGO_ASSIGN_TABLE_VER_INVAL;
}

static int sportslogo_encode_league_id(char charVal,
                                       SPORTS_LOGO_LEAGUE_ID *pLeagueId) {
    int rc = SXM_E_OK;

    switch (charVal) {
        case 'M': {
            *pLeagueId = SXM_MLB;
        }
        break;

        case 'F': {
            *pLeagueId = SXM_NFL;
        }
        break;

        case 'H': {
            *pLeagueId = SXM_NHL;
        }
        break;

        case 'B': {
            *pLeagueId = SXM_NBA;
        }
        break;

        case 'S': {
            *pLeagueId = SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX;
        }
        break;

        default: {
            rc = SXM_E_INVAL;
        }
            break;
    }

    return rc;
}

static int sportslogo_parse_file_name(const char *pFileName,
                                      SPORTS_LOGO_LEAGUE_ID *pLeagueId,
                                      byte *pLogoId, byte *pLogoVer) {

    char acBuffer[SXM_SPORTSLOGO_LOGO_FNAME_VER_LEN + 1];
    byte acBufLen = 0;
    int rc = SXM_E_OK;

    /* Verify length */
    if (strlen(pFileName) != SXM_SPORTSLOGO_LOGO_FNAME_LENGTH) {
        return SXM_E_INVAL;
    }

    /* Verify first character 'S' */
    if (SXM_SPORTSLOGO_LOGO_FNAME_PREFIX != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Verify 2nd character and encode to League ID value */
    rc = sportslogo_encode_league_id(*(pFileName++), pLeagueId);
    if (SXM_E_OK != rc) {
        return SXM_E_INVAL;
    }

    /* Parse next 2 characters as a Logo Id */
    acBufLen = 0;
    while (acBufLen < SXM_SPORTSLOGO_LOGO_FNAME_ID_LEN)
    {
        if (0 == isdigit(*pFileName)) {
            return SXM_E_INVAL;
        }
        acBuffer[acBufLen++] = *(pFileName++);
    }
    acBuffer[SXM_SPORTSLOGO_LOGO_FNAME_ID_LEN] = '\0';
    *pLogoId = (byte)atoi(acBuffer);

    if (*pLogoId > SXM_SPORTSLOGO_ID_MAX) {
        return SXM_E_INVAL;
    }

    /* Verify next character '_' */
    if ('_' != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Verify next character 'T' */
    if (SXM_SPORTSLOGO_LOGO_FNAME_TYPE_PREFIX != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Verify next character 'b', 'd' or 'l' */
    if (('b' != *pFileName) && ('d' != *pFileName) && ('l' != *pFileName)) {
        return SXM_E_INVAL;
    }
    pFileName++;

    /* Verify next character '_' */
    if ('_' != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Verify next character 'V' */
    if (SXM_SPORTSLOGO_LOGO_FNAME_VER_PREFIX != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Parse next 3 characters as a Version */
    acBufLen = 0;
    while (acBufLen < SXM_SPORTSLOGO_LOGO_FNAME_VER_LEN)
    {
        if (0 == isdigit(*pFileName)) {
            return SXM_E_INVAL;
        }
        acBuffer[acBufLen++] = *(pFileName++);
    }
    acBuffer[SXM_SPORTSLOGO_LOGO_FNAME_VER_LEN] = '\0';
    *pLogoVer = (byte)atoi(acBuffer);

    /* Verify extension */
    if (0 != strcmp(pFileName, SXM_SPORTSLOGO_LOGO_FNAME_EXTENSION)) {
        return SXM_E_INVAL;
    }

    return SXM_E_OK;
}

static int sportslogo_check_image_data(const char *pImageFileName, SXM_FILE *pFile) {

    SXMImageProps imageProps;
    SXMResultCode rc = sxm_image_file_props(pFile, &imageProps);

    if ((SXM_E_OK != rc) || (SXM_IMAGE_PNG != imageProps.format)) {

        WARN_SDK_EXT("SXM-1338626",
                     "Logo '%s' is not properly PNG coded",
                     pImageFileName);
        rc = SXM_E_INVAL;
    }
    else if ((imageProps.width != SXM_SPORTSLOGO_LOGO_WIDTH) ||
             (imageProps.height != SXM_SPORTSLOGO_LOGO_HEIGHT)) {

        WARN_SDK_EXT("SXM-1338627",
                     "Logo '%s' actual size (H%uxW%u)"
                     " != expected size (H%uxW%u)",
                     pImageFileName,
                     imageProps.height,imageProps.width,
                     SXM_SPORTSLOGO_LOGO_HEIGHT,
                     SXM_SPORTSLOGO_LOGO_WIDTH);
        rc = SXM_E_INVAL;
    }

    return rc;
}

static int sportslogo_files_input_callback(const SXMFilesInputProps *pProps,
                                           const SXMFilesInputRecord *pRecord,
                                           void *pUserData) {
    int rc = SXM_E_OK;

    if (FALSE == pProps->isDirectory) {

        SportsLogoUserData *pLogoData = (SportsLogoUserData*)pUserData;
        const char *pFileName = sdkfiles_get_file_name_pointer(pProps->pFileName);

        ++pLogoData->numFilesTotal;

        if (pLogoData->numAddedFiles >= SXM_SPORTSLOGO_NUM_BASELINE_LOGOS_MAX) {
            WARN_SDK_EXT("SXM-1329526",
                         "%u logos already stored. Skipped logo[%03u]: %s",
                         SXM_SPORTSLOGO_NUM_BASELINE_LOGOS_MAX,
                         pLogoData->numFilesTotal, pFileName);
        }
        else {
            SPORTS_LOGO_LEAGUE_ID leagueId = SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX;
            byte logoId, logoVer;

            rc = sportslogo_parse_file_name(pFileName, &leagueId, &logoId, &logoVer);
            if (SXM_E_OK != rc) {
                /* Ignore this file */
                WARN_SDK_EXT("SXM-1329162",
                             "Logo '%s' file name is invalid. Skipped.",
                             pFileName);
                /* Continue files iteration */
                rc = SXM_E_OK;
            }
            else {
                /* Copy file to the appropriate resource location */
                SXM_FILE *pImageFile =
                    sxm_file_open_cust(SXM_SPORTSLOGO_IMAGE_FILE_TYPE,
                                       SXM_SPORTSLOGO_SERVICE_NAME,
                                       pFileName, "w+b",
                                       pLogoData->makePath);
                if (NULL == pImageFile) {
                    WARN_SDK("Logo file creation failed: %c/%s/%s",
                              SXM_SPORTSLOGO_IMAGE_FILE_TYPE,
                              SXM_SPORTSLOGO_SERVICE_NAME,
                              pFileName);
                    /* Stop iteration */
                    rc = SXM_E_PIPE;
                }
                else {
                    rc = sxm_files_input_copy(pRecord, pImageFile);
                    if (SXM_E_OK != rc) {
                        PLOG_SDK("Logo '%c/%s/%s' copy failed (%s)",
                                 SXM_SPORTSLOGO_IMAGE_FILE_TYPE,
                                 SXM_SPORTSLOGO_SERVICE_NAME,
                                 pFileName, sxm_sdk_format_result(rc));
                    }
                    else {
                        DEBUG_SDK("Saved logo '%c/%s/%s'",
                                  SXM_SPORTSLOGO_IMAGE_FILE_TYPE,
                                  SXM_SPORTSLOGO_SERVICE_NAME,
                                  pFileName);

                        pLogoData->numAddedFiles++;

                        /* Check image properties */
                        if (sdkfiles_params()->img_check == TRUE) {
                            size_t fileSize;
                            sportslogo_check_image_data(pFileName, pImageFile);

                            /* Check file size */
                            rc = sxm_fdsize(pImageFile, &fileSize);
                            if (0 == rc) {
                                if (fileSize > SXM_SPORTSLOGO_LOGO_SIZE_BYTES_MAX) {
                                    WARN_SDK_EXT("SXM-1338629",
                                        "Logo '%s' data size (%u) exceeds maximum (%u)",
                                        pFileName, (uint)fileSize, SXM_SPORTSLOGO_LOGO_SIZE_BYTES_MAX);
                                }
                                /* Continue files iteration */
                                rc = SXM_E_OK;
                            }
                            else {
                                PLOG_SDK("sxm_fdsize failed (%d)", rc);
                                /* Stop files iteration */
                                rc = SXM_E_PIPE;
                            }
                        }

                        if (leagueId < SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX) {
                            pLogoData->pVersionInfo->logoVerInfo[leagueId][logoId].valid = 1;
                            pLogoData->pVersionInfo->logoVerInfo[leagueId][logoId].logoVer = logoVer;
                        }
                        else {
                            pLogoData->pVersionInfo->fallbackVerInfo.valid = 1;
                            pLogoData->pVersionInfo->fallbackVerInfo.logoVer = logoVer;
                        }

                        /* Set maximum found version */
                        if (logoVer > pLogoData->pVersionInfo->baselineFileVersion) {
                            pLogoData->pVersionInfo->baselineFileVersion = logoVer;
                        }
                    }

                    sxm_fclose(pImageFile);
                }
            }
        }
    }

    return rc;
}

static int sportslogo_build_version_table(const SXMFilesInput *pFilesInput,
                                          sportsLogoRunTimeFileVersionData *pVersionInfo,
                                          SXMMakePathCallback_t makePath) {
    int rc;
    SportsLogoUserData sUserData;
    
    /* Clear out version info */
    memset(pVersionInfo, 0, sizeof(sportsLogoRunTimeFileVersionData));

    sUserData.pVersionInfo = pVersionInfo;
    sUserData.numAddedFiles = 0;
    sUserData.numFilesTotal = 0;
    sUserData.makePath = makePath;

    /* Enumarate psv files */
    rc = sxm_files_input_enumerate(pFilesInput, NULL,
                                   sportslogo_files_input_callback,
                                   &sUserData);

    if (0 == sUserData.numAddedFiles) {
        WARN_SDK("No input files added");
    }

    if (SXM_E_OK != rc) {
        PLOG_SDK("Input files enumeration failed (%s). %u logos saved.",
                 sxm_sdk_format_result(rc), sUserData.numAddedFiles);
    }
    else {
        DEBUG_SDK("SportsLogo files copy complete. Files total: %u, Logos saved: %u",
                  sUserData.numFilesTotal, sUserData.numAddedFiles);
    }

    return rc;
}

int sportslogo_build(const SXMFilesInput *pFilesInput,
    SXMMakePathCallback_t makePath, int version) {

    int rc, i;
    SXMTFileStat st;
    SXMTFile *dbfile = NULL;
    SportsLogoRootBlock *root;

    switch (0) { default: {

        dbfile =
            sxm_tfile_create(SXM_SPORTSLOGO_DB_FILE_TYPE,
                             SXM_SPORTSLOGO_SERVICE_NAME,
                             SXM_SPORTSLOGO_DB_NAME,
                             SXM_SPORTSLOGO_SERVICE_NAME,
                             SXM_SPORTSLOGO_TFILE_SCHEMA_VERSION,
                             SXM_TFILE_VERSION,
                             SXM_SPORTSLOGO_TFILE_ROOT_BLOCK_COUNT * SXM_SPORTSLOGO_TFILE_BLOCK_SIZE,
                             SXM_SPORTSLOGO_TFILE_BLOCK_COUNT,
                             SXM_SPORTSLOGO_TFILE_BLOCK_SIZE, makePath, &rc);
        if (NULL == dbfile) {
            WARN_SDK("Failed to create DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Get root section */
        root = (SportsLogoRootBlock *)sxm_tfile_root(dbfile);
        if (NULL == root) {
            WARN_SDK("Failed to get root data");
            rc = SXM_E_ERROR;
            break;
        }

        /* Build assgnment table for each league */
        for (i = 0; i < SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX; i++) {
            sportslogo_build_assignment_table(&(root->assignmentInfo[i]));
        }

        /* Build versions table */
        rc = sportslogo_build_version_table(pFilesInput,
                                            &root->versionInfo,
                                            makePath);
        if (SXM_E_OK != rc) {
            break;
        }

        if (-1 != version) {
            /* Set specified version */
            root->versionInfo.baselineFileVersion = (uint)version;
        }

        /* Start update transaction */
        rc = sxm_tfile_start(dbfile);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to start DB (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Updata version of t-file */
        rc = sxm_tfile_update_version(dbfile,
                root->versionInfo.baselineFileVersion);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to update DB version (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Commit current transactions */
        rc = sxm_tfile_commit(dbfile);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to commit DB (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* get statistics information about t-file created */
        rc = sxm_tfile_stat(dbfile, &st);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(SXM_SPORTSLOGO_SERVICE_NAME, st);

    }} /* switch (0) { default: { */

    if (NULL != dbfile) {
        sxm_tfile_close(dbfile);
    }

    return rc;
}


/*******************************************************************************
*
* Function    :  sportslogo_ver
*
* Description :  Parses input file names to get version
*
* Parameters  :
*          1  :  pSource = pointer to file name with path
*          2  :  isArchive = TRUE if passed file name is archive
*          3  :  pUserData = pointer to version variable
*
* Returns     :  Nothing
*
********************************************************************************/
void sportslogo_ver(const char *pSource, BOOL isArchive, void *pUserData) {
    const char *start;
    int *pVersion = (int *)pUserData;
    const char *pFileName = sdkfiles_get_file_name_pointer(pSource);

    /* checking if this is zip file */
    if (TRUE != isArchive) {
        return;
    }

    start = strpbrk(pFileName, "0123456789");
    if (NULL != start) {
        *pVersion = atoi(start);
    }

    return;
}

#ifdef SDKFILES_STANDALONE_BUILD

void sportslogo_check_tfile(const char *query, SXMMakePathCallback_t makePath) {

    int rc;
    SXMTFileStat st;
    SXMTFile *dbfile;
    SportsLogoRootBlock *root;
    uint schema;
    int i = 0;
    int leagueId; 
    char *leagueName[] = {"NFL","MLB","NBA","NHL",};

    if (query != NULL) i++; // removes warning. (el)

    dbfile = sxm_tfile_open_cust(SXM_SPORTSLOGO_DB_FILE_TYPE,
                                 SXM_SPORTSLOGO_SERVICE_NAME,
                                 SXM_SPORTSLOGO_DB_NAME, "rb",
                                 SXM_SPORTSLOGO_SERVICE_NAME, &schema,
                                 makePath, &rc);
    if (NULL == dbfile) {
        PLOG_SDK("failed to open DB file (%s)", sxm_sdk_format_result(rc));
        return;
    }

    rc = sxm_tfile_stat(dbfile, &st);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
        sxm_tfile_close(dbfile);
        return;
    }

    print_tfile_statistics(SXM_SPORTSLOGO_SERVICE_NAME, st);

    root = (SportsLogoRootBlock *)sxm_tfile_root(dbfile);

    for (leagueId = SXM_NFL; leagueId < SXM_SPORTS_LOGO_LEAGUE_COUNT_MAX; leagueId++) {

        DEBUG_SDK("********************* Assignment Info (%s)*********************", leagueName[leagueId]);
        DEBUG_SDK("assignmentInfo.laver = %d",root->assignmentInfo[leagueId].laver);
        for (i = 0; i < SXM_SPORTS_LOGO_TEAM_MAX_COUNT; i++) {
            DEBUG_SDK("teamId = %02d valid = %d logo id = %2d",i,
                root->assignmentInfo[leagueId].sportsLogoAssignLogoId[i].valid, 
                root->assignmentInfo[leagueId].sportsLogoAssignLogoId[i].sportsLogoId);
        }
        DEBUG_SDK("***************************************************************");

        DEBUG_SDK("**************** Image File Version Info (%s)*****************",leagueName[leagueId]);
        DEBUG_SDK("versionInfo.updateFileVersion = %d", root->versionInfo.baselineFileVersion);
        for (i = 0; i < SXM_SPORTSLOGO_ID_SIZE_MAX; i++) {
            DEBUG_SDK("logoId = %02d valid = %d version = %03d",i,root->versionInfo.logoVerInfo[leagueId][i].valid, 
                root->versionInfo.logoVerInfo[leagueId][i].logoVer);   
        }
    }
    sxm_tfile_close(dbfile);
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

#endif /* SXM_USE_SPORTSLOGO */
