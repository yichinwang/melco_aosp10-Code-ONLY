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

#define DEBUG_TAG "bcatimage"

#include <ctype.h>
#include "sdkfiles.h"
#include <util/sxm_file_internal.h>
#include <util/sxm_image_internal.h>

#define SDKFILES_BUILDER
#include <bcatimage/sxm_bcatimage_internal.h>
#undef SDKFILES_BUILDER

#define BCATIMAGE_SRC_FPATH_MAX_CHAR        (128)

#define BCATIMAGE_NUM_BASELINE_IMAGES_MAX   65
#define BCATIMAGE_PORTRAIT_HEIGHT           1920
#define BCATIMAGE_PORTRAIT_WIDTH            1455
#define BCATIMAGE_LANDSCAPE_HEIGHT          800
#define BCATIMAGE_LANDSCAPE_WIDTH           1300

typedef struct {
    bCatImageRunTimeFileVersionData *pVersionInfo;
    SXMMakePathCallback_t makePath;
    ushort numFilesTotal;
    ushort numImagesSaved;
} CallbackData;

static SXMResultCode bcatimage_check_image_data(BCAT_IMAGE_TYPE type,
                                                const char *pImageFileName,
                                                SXM_FILE *pFile) {
    SXMResultCode rc;
    uint expectedWidth = 0;
    uint expectedHeight = 0;
    SXMImageProps imageProps;

    if (PORTRAIT == type) {
        expectedWidth = BCATIMAGE_PORTRAIT_WIDTH;
        expectedHeight = BCATIMAGE_PORTRAIT_HEIGHT;
    }
    else if (LANDSCAPE == type) {
        expectedWidth = BCATIMAGE_LANDSCAPE_WIDTH;
        expectedHeight = BCATIMAGE_LANDSCAPE_HEIGHT;
    }
    else {
        WARN_SDK("Unsupported image type: %d", type);
        return SXM_E_INVAL;
    }

    imageProps.format = SXM_IMAGE_UNKNOWN;

    rc = sxm_image_file_props(pFile, &imageProps);

    if (SXM_IMAGE_JPEG != imageProps.format) {
        WARN_SDK_EXT("SXM-1435754",
            "Image '%s' is not JPG coded", pImageFileName);
        return SXM_E_INVAL;
    }

    if ((SXM_E_OK != rc) &&
        ((imageProps.width == 0) || (imageProps.height == 0))) {
        WARN_SDK_EXT("SXM-1435754",
            "Start of Frame (SOF0) is missing in '%s' image",
            pImageFileName);
        return SXM_E_INVAL;
    }

    if ((expectedWidth != imageProps.width) ||
        (expectedHeight != imageProps.height)) {

        DEBUG_SDK("Image '%s' actual size (H%uxW%u)"
                  " != expected size (H%uxW%u)",
                  pImageFileName,
                  imageProps.height, imageProps.width,
                  expectedHeight, expectedWidth);
    }

    return rc;
}

static void bcatimage_build_assignment_table(bCatImageRunTimeAssignmentData *pAssgnementInfo) {
    /* set to invalid which insures assignment table processing on cold start */
    pAssgnementInfo->backver = SXM_BCATIMAGE_ASSIGN_TABLE_VER_INVAL;
    /* clear out image id info */
    memset(pAssgnementInfo->catAssignImageId, 0, sizeof(pAssgnementInfo->catAssignImageId));
}

static int bcatimage_parse_file_name(const char *pFileName,
                                     BCAT_IMAGE_TYPE *pType,
                                     byte *pId, byte *pVersion)
{
    char acBuffer[SXM_BCATIMAGE_IMAGE_FNAME_LENGTH];
    byte acBufLen = 0;

    /* Verify length */
    if (strlen(pFileName) != SXM_BCATIMAGE_IMAGE_FNAME_LENGTH) {
        return SXM_E_INVAL;
    }

    /* Verify first character 'B' */
    if (BCATIMAGE_UPDATE_FNAME_PREFIX != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Verify 2nd character 'P' or 'L' */
    if (BCATIMAGE_UPDATE_FNAME_PREFIX_P == *pFileName) {
        *pType = PORTRAIT;
    }
    else if (BCATIMAGE_UPDATE_FNAME_PREFIX_L == *pFileName) {
        *pType = LANDSCAPE;
    }
    else {
        return SXM_E_INVAL;
    }
    pFileName++;

    /* Verify next character '_' */
    if ('_' != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Parse next 2 characters as an Id */
    acBufLen = 0;
    while (acBufLen < SXM_BCATIMAGE_IMAGE_FNAME_ID_LEN) {
        if (0 == isdigit(*pFileName)) {
            return SXM_E_INVAL;
        }
        acBuffer[acBufLen++] = *(pFileName++);
    }
    acBuffer[SXM_BCATIMAGE_IMAGE_FNAME_ID_LEN] = '\0';
    *pId = (byte)atoi(acBuffer);

    if (*pId > SXM_BCATIMAGE_IMAGE_ID_MAX_VAL) {
        return SXM_E_INVAL;
    }

    /* Verify next character '_' */
    if ('_' != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Verify next character 'V' */
    if (BCATIMAGE_UPDATE_FNAME_PREFIX_V != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Parse next 3 characters as a Version */
    acBufLen = 0;
    while (acBufLen < SXM_BCATIMAGE_IMAGE_FNAME_VER_LEN)
    {
        if (0 == isdigit(*pFileName)) {
            return SXM_E_INVAL;
        }
        acBuffer[acBufLen++] = *(pFileName++);
    }
    acBuffer[SXM_BCATIMAGE_IMAGE_FNAME_VER_LEN] = '\0';
    *pVersion = (byte)atoi(acBuffer);

    /* Verify extension */
    if (0 != strcmp(pFileName, SXM_BCATIMAGE_IMAGE_FNAME_EXTENSION)) {
        return SXM_E_INVAL;
    }

    return SXM_E_OK;
}

static int bcatimage_files_input_callback(const SXMFilesInputProps *pProps,
                                          const SXMFilesInputRecord *pRecord,
                                          void *pUserData)
{
    int rc = SXM_E_OK;

    if (FALSE == pProps->isDirectory) {

        CallbackData *pCallbackData = (CallbackData *)pUserData;
        const char *pFileName = sdkfiles_get_file_name_pointer(pProps->pFileName);

        ++pCallbackData->numFilesTotal;

        if (pCallbackData->numImagesSaved >= BCATIMAGE_NUM_BASELINE_IMAGES_MAX) {
            WARN_SDK_EXT("SXM-1435754",
                         "%u images already stored."
                         " Skipped Image[%03u]: %s",
                         BCATIMAGE_NUM_BASELINE_IMAGES_MAX,
                         pCallbackData->numFilesTotal, pFileName);
        }
        else {
            BCAT_IMAGE_TYPE type;
            byte imageId, imageVersion;

            /* Check file size limit */
            if (pProps->fileSize > SXM_BCATIMAGE_IMAGE_SIZE_BYTES_MAX) {
                /* Just output warning message
                   Continue files iteration */
                WARN_SDK_EXT("SXM-1435754",
                    "File '%s' size (%u) > max(%u)",
                    pProps->pFileName, pProps->fileSize,
                    SXM_BCATIMAGE_IMAGE_SIZE_BYTES_MAX);
            }

            rc = bcatimage_parse_file_name(pFileName, &type,
                                           &imageId, &imageVersion);
            if (SXM_E_OK != rc) {
                /* Skip this file */
                WARN_SDK_EXT("SXM-1448100",
                    "Unsupported file name: %s", pFileName);
                /* Continue files iteration */
                rc = SXM_E_OK;
            }
            else {

                SXM_FILE *pImageFile = NULL;

                /* Set mode provided by first input image type */
                if (pCallbackData->pVersionInfo->imageType == MAX_BCAT_IMAGE_TYPE) {
                    pCallbackData->pVersionInfo->imageType = type;
                }
                else if (pCallbackData->pVersionInfo->imageType != type) {
                    WARN_SDK("Current database supports image type %d. File %s is ignored.",
                             pCallbackData->pVersionInfo->imageType, pFileName);
                    /* Continue files iteration */
                    return SXM_E_OK;
                }

                /* Copy file to the appropriate resource location */
                pImageFile = sxm_file_open_cust(SXM_BCATIMAGE_IMAGES_FILE_TYPE,
                                                SXM_BCATIMAGE_SERVICE_NAME,
                                                pFileName, "w+b", pCallbackData->makePath);
                if (NULL == pImageFile) {
                    PLOG_SDK("File creation failed: %c/%s/%s",
                             SXM_BCATIMAGE_IMAGES_FILE_TYPE,
                             SXM_BCATIMAGE_SERVICE_NAME,
                             pFileName);
                    /* Stop iteration */
                    rc = SXM_E_PIPE;
                }
                else {
                    rc = sxm_files_input_copy(pRecord, pImageFile);

                    if (SXM_E_OK != rc) {
                        PLOG_SDK("File '%c/%s/%s'copy failed (%s)",
                                 SXM_BCATIMAGE_IMAGES_FILE_TYPE,
                                 SXM_BCATIMAGE_SERVICE_NAME,
                                 pFileName,
                                 sxm_sdk_format_result(rc));
                    }
                    else {
                        DEBUG_SDK("Saved Image '%c/%s/%s'",
                                  SXM_BCATIMAGE_IMAGES_FILE_TYPE,
                                  SXM_BCATIMAGE_SERVICE_NAME,
                                  pFileName);

                        ++pCallbackData->numImagesSaved;

                        if (sdkfiles_params()->img_check == TRUE) {
                            /* Check image properties */
                            bcatimage_check_image_data(type, pFileName, pImageFile);
                        }

                        pCallbackData->pVersionInfo->fileVerForImageId[imageId].valid = 1;
                        pCallbackData->pVersionInfo->fileVerForImageId[imageId].fileVerForImageId
                            = imageVersion;
                        pCallbackData->pVersionInfo->fileVerForImageId[imageId].type = type;

                        /* Set maximum found version */
                        if (imageVersion > pCallbackData->pVersionInfo->updateFileVersion) {
                            pCallbackData->pVersionInfo->updateFileVersion = imageVersion;
                        }
                    }

                    sxm_fclose(pImageFile);
                }
            }
        }
    }

    return rc;
}

static int bcatimage_build_version_table(const SXMFilesInput *pFilesInput,
                                         SXMMakePathCallback_t makePath,
                                         bCatImageRunTimeFileVersionData *pVersionInfo) {
    int rc;
    CallbackData sData;

    /* Clear out image version info */
    memset(pVersionInfo->fileVerForImageId, 0,
           sizeof(pVersionInfo->fileVerForImageId));
    pVersionInfo->imageType = MAX_BCAT_IMAGE_TYPE;

    sData.pVersionInfo = pVersionInfo;
    sData.makePath = makePath;
    sData.numFilesTotal = 0;
    sData.numImagesSaved = 0;

    /* Enumarate psv files */
    rc = sxm_files_input_enumerate(pFilesInput, NULL,
                                   bcatimage_files_input_callback,
                                   &sData);
    if (SXM_E_OK != rc) {
        PLOG_SDK("Input files enumeration failed (%s). %u images saved.",
                 sxm_sdk_format_result(rc), sData.numImagesSaved);
    }
    else {
        DEBUG_SDK("BcatImage files copy complete. "
                  "Files total: %u, Images saved: %u.",
                  sData.numFilesTotal, sData.numImagesSaved);
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  bcatimage_ver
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
void bcatimage_ver(const char *pSource, BOOL isArchive, void *pUserData) {
    const char *start;
    int *pVersion = (int *)pUserData;
    const char *pFileName = sdkfiles_get_file_name_pointer(pSource);

    /* checking if this is zip file */
    if (TRUE != isArchive) {
        return;
    }

    start = strpbrk(pFileName, "0123456789");
    if (NULL != start) {
        int ver = atoi(start);
        if (ver > *pVersion) {
            *pVersion = ver;
        }
    }

    return;
}

int bcatimage_build(const SXMFilesInput *pFilesInput, SXMMakePathCallback_t makePath, int version) {

    int rc = SXM_E_OK;
    SXMTFile *dbfile = NULL;
    BCatImageRootBlock *root = NULL;
    SXMTFileStat st;

    switch (0) { default : {

        dbfile = sxm_tfile_create(SXM_BCATIMAGE_DB_FILE_TYPE,
                                  SXM_BCATIMAGE_SERVICE_NAME,
                                  SXM_BCATIMAGE_DB_NAME,
                                  SXM_BCATIMAGE_SERVICE_NAME,
                                  SXM_BCATIMAGE_TFILE_SCHEMA_VERSION,
                                  SXM_TFILE_VERSION,
                                  SXM_BCATIMAGE_TFILE_ROOT_BLOCK_COUNT *
                                      SXM_BCATIMAGE_TFILE_BLOCK_SIZE,
                                  SXM_BCATIMAGE_TFILE_BLOCK_COUNT,
                                  SXM_BCATIMAGE_TFILE_BLOCK_SIZE,
                                  makePath, &rc);
        if (NULL == dbfile) {
            WARN_SDK("Failed to create DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Get root section */
        root = (BCatImageRootBlock *)(void*)sxm_tfile_root(dbfile);
        if (NULL == root) {
            WARN_SDK("Failed to get root data");
            rc = SXM_E_ERROR;
            break;
        }

        /* Build assignment table */
        bcatimage_build_assignment_table(&root->assignmentInfo);
        /* Build versions table */
        rc = bcatimage_build_version_table(pFilesInput,
                                           makePath,
                                           &root->versionInfo);
        if (SXM_E_OK != rc) {
            break;
        }

        if (-1 != version) {
            /* Save specified version */
            root->versionInfo.updateFileVersion = (uint)version;
        }

        /* Start update transaction */
        rc = sxm_tfile_start(dbfile);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to start DB (%s)",
                     sxm_sdk_format_result(rc));
            break;
        }

        /* Update version of t-file */
        rc = sxm_tfile_update_version(dbfile,
                root->versionInfo.updateFileVersion);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to update DB version (%s)",
                     sxm_sdk_format_result(rc));
            break;
        }

        /* Commit current transactions */
        rc = sxm_tfile_commit(dbfile);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to commit DB (%s)",
                     sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(dbfile, &st);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to gather stat from the t-file (%s)",
                     sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(SXM_BCATIMAGE_SERVICE_NAME, st);

    }} /* switch (0) { default : { */

    if (NULL != dbfile) {
        sxm_tfile_close(dbfile);
    }

    return rc;
}

#ifdef SDKFILES_STANDALONE_BUILD
void bcatimage_check_tfile(const char *query, SXMMakePathCallback_t makePath) {

    int rc;
    SXMTFileStat st;
    SXMTFile *dbfile;
    BCatImageRootBlock *root;
    uint schema;
    int i = 0; 

    UNUSED_VAR(query);

    dbfile = sxm_tfile_open_cust(SXM_BCATIMAGE_DB_FILE_TYPE,
                                 SXM_BCATIMAGE_SERVICE_NAME,
                                 SXM_BCATIMAGE_DB_NAME,
                                 "rb",
                                 SXM_BCATIMAGE_SERVICE_NAME,
                                 &schema, makePath, &rc);
    if (NULL == dbfile) {
        WARN_SDK("Failed to open DB file (%s)", sxm_sdk_format_result(rc));
        return;
    }

    rc = sxm_tfile_stat(dbfile, &st);
    if (SXM_E_OK != rc) {
        WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
        sxm_tfile_close(dbfile);
        return;
    }

    print_tfile_statistics(SXM_BCATIMAGE_SERVICE_NAME, st);

    root =(BCatImageRootBlock *)(void*)sxm_tfile_root(dbfile);

    DEBUG_SDK("********************* Assignment Info *********************");
    DEBUG_SDK("assignmentInfo.backver = %d",root->assignmentInfo.backver);
    for (i = 0; i < SXM_BCATIMAGE_CATID_MAX_NUM_CNT; i++) {
        DEBUG_SDK("catid = %02d valid = %d image id = %2d",i,
            root->assignmentInfo.catAssignImageId[i].valid,
            root->assignmentInfo.catAssignImageId[i].catAssignImageId);
    }
    DEBUG_SDK("***********************************************************");

    DEBUG_SDK("**************** Supported Image Type *********************");
    DEBUG_SDK("image type = %d", root->versionInfo.imageType);
    DEBUG_SDK("***********************************************************");

    DEBUG_SDK("**************** Image File Version Info ******************");
    DEBUG_SDK("versionInfo.updateFileVersion = %d",
              root->versionInfo.updateFileVersion);
    for (i = 0; i < SXM_BCATIMAGE_IMAGE_ID_MAX_NUM_CNT; i++) {
        DEBUG_SDK("imageid = %02d valid = %d version = %03d, type = %d",i,
            root->versionInfo.fileVerForImageId[i].valid,
            root->versionInfo.fileVerForImageId[i].fileVerForImageId,
            root->versionInfo.fileVerForImageId[i].type);
    }

    sxm_tfile_close(dbfile);
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */