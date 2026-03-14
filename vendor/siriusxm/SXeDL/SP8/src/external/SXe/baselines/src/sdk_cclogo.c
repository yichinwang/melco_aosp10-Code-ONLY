/************************************************************************
 *                                                                      *
 *            Create the SXMBcatimage Baseline File                     *
 *            ===============================                           *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Create CClogo service resources                                   *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "cclogo"

#include "sxm_build.h"

#if (SXM_USE_CCLOGO)
#include <ctype.h>
#include "sdkfiles.h"
#include <util/sxm_image_internal.h>

#define SDKFILES_BUILDER
#include <cclogo/sxm_cclogo_internal.h>
#undef SDKFILES_BUILDER

#define SXM_CCLOGO_NUM_BASELINE_IMAGES_MAX  2240

typedef struct {
    SXMMakePathCallback_t makePath;
    ushort numFilesTotal;
    ushort numLogosSaved;
} CallbackData;

static int cclogo_verify_logo_id(char uVal, ushort logoId) {

    int rc = SXM_E_OK;

    switch (uVal) {
        case SXM_CCLOGO_LOGO_FNAME_UVAL_CHAN_PNG: {
            if (logoId > SXM_CCLOGO_CHAN_LOGOID_MAX) {
                rc = SXM_E_INVAL;
            }
        }
        break;

        case SXM_CCLOGO_LOGO_FNAME_UVAL_SUPERCAT_PNG:
        /* Fall through */
        case SXM_CCLOGO_LOGO_FNAME_UVAL_SUPERCAT_SVG:{
            if (logoId > SXM_CCLOGO_SUPERCAT_LOGOID_MAX) {
                rc = SXM_E_INVAL;
            }
        }
        break;

        case SXM_CCLOGO_LOGO_FNAME_UVAL_CAT_PNG:
        /* Fall through */
        case SXM_CCLOGO_LOGO_FNAME_UVAL_CAT_SVG:{
            if (logoId > SXM_CCLOGO_CAT_LOGOID_MAX) {
                rc = SXM_E_INVAL;
            }
        }
        break;

        case SXM_CCLOGO_LOGO_FNAME_UVAL_FALLBACK_PNG: {
            if (logoId != 0) {
                rc = SXM_E_INVAL;
            }
        }
        break;

        default: {
            WARN_SDK("Unsupported U type: %c", uVal);
            rc = SXM_E_INVAL;
        }
        break;
    }

    return rc;
}

static int cclogo_verify_file_name(const char *pFileName, char *pUseVal) {

    int rc = SXM_E_OK;
    char acBuffer[SXM_CCLOGO_LOGO_FNAME_ID_LEN + 1];
    byte acBufLen = 0;

    /* Verify length */
    if (strlen(pFileName) != SXM_CCLOGO_MAX_FILENAME_LEN) {
        return SXM_E_INVAL;
    }

    /* Verify first character 'L' */
    if (SXM_CCLOGO_LOGO_FNAME_PREFIX != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* 2nd character is 'Use' value */
    *pUseVal = *(pFileName++);

    /* Parse next 4 characters as a Logo Id */
    acBufLen = 0;
    while (acBufLen < SXM_CCLOGO_LOGO_FNAME_ID_LEN) {
        if (0 == isdigit(*pFileName)) {
            return SXM_E_INVAL;
        }
        acBuffer[acBufLen++] = *(pFileName++);
    }
    acBuffer[SXM_CCLOGO_LOGO_FNAME_ID_LEN] = '\0';

    rc = cclogo_verify_logo_id(*pUseVal, (ushort)atoi(acBuffer));
    if (SXM_E_OK != rc) {
        return rc;
    }

    /* Verify next character '_' */
    if ('_' != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Verify next character 'T' */
    if (SXM_CCLOGO_LOGO_FNAME_TYPE_PREFIX != *(pFileName++)) {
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
    if (SXM_CCLOGO_LOGO_FNAME_VER_PREFIX != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Parse next 3 characters as a Version */
    acBufLen = 0;
    while (acBufLen++ < SXM_CCLOGO_LOGO_FNAME_VER_LEN) {
        if (0 == isdigit(*(pFileName++))) {
            return SXM_E_INVAL;
        }
    }

    /* Verify extension.
       "svg" for Category and Super Category SVG files,
       "png" for other files. */

    if ('.' != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    if ((SXM_CCLOGO_LOGO_FNAME_UVAL_CAT_SVG == *pUseVal) ||
        (SXM_CCLOGO_LOGO_FNAME_UVAL_SUPERCAT_SVG == *pUseVal)) {

        if (0 != strcmp(pFileName, SXM_CCLOGO_LOGO_FNAME_SVG_EXTENSION)) {
            return SXM_E_INVAL;
        }
    }
    else {
        if (0 != strcmp(pFileName, SXM_CCLOGO_LOGO_FNAME_PNG_EXTENSION)) {
            return SXM_E_INVAL;
        }
    }

    return SXM_E_OK;
}

static int cclogo_check_image_data(char useVal,
                                   const char *pImageFileName,
                                   SXM_FILE *pFile) {
    uint requiredWidth = 0;
    uint requiredHeight = 0;
    SXMResultCode rc = SXM_E_OK;
    SXMImageFormat requiredFormat = SXM_IMAGE_UNKNOWN;

    /* Check type and specify required image size */
    switch (useVal) {
        case SXM_CCLOGO_LOGO_FNAME_UVAL_CHAN_PNG:
        /* Fall trough */
        case SXM_CCLOGO_LOGO_FNAME_UVAL_FALLBACK_PNG: {
            requiredFormat = SXM_IMAGE_PNG;
            requiredWidth = SXM_CCLOGO_CHANNEL_LOGO_WIDTH;
            requiredHeight = SXM_CCLOGO_CHANNEL_LOGO_HEIGHT;
        }
        break;

        case SXM_CCLOGO_LOGO_FNAME_UVAL_CAT_PNG:
        /* Fall trough */
        case SXM_CCLOGO_LOGO_FNAME_UVAL_SUPERCAT_PNG: {
            requiredFormat = SXM_IMAGE_PNG;
            requiredWidth = SXM_CCLOGO_CATEGORY_LOGO_WIDTH;
            requiredHeight = SXM_CCLOGO_CATEGORY_LOGO_HEIGHT;
        }
        break;

        case SXM_CCLOGO_LOGO_FNAME_UVAL_CAT_SVG:
        /* Fall trough */
        case SXM_CCLOGO_LOGO_FNAME_UVAL_SUPERCAT_SVG:
            requiredFormat = SXM_IMAGE_SVG;
            /* No size check required */
            break;

        default:
            WARN_SDK("Unsupported logo type: %c", useVal);
            rc = SXM_E_INVAL;
            break;
    }

    if (SXM_E_OK == rc) {
        SXMImageProps imageProps;
        imageProps.format = SXM_IMAGE_UNKNOWN;
        rc = sxm_image_file_props(pFile, &imageProps);
        if (SXM_E_OK != rc) {
            DEBUG_SDK("Failed to read file '%s' properties (%s)",
                     pImageFileName, sxm_sdk_format_result(rc));
        }

        if (SXM_IMAGE_PNG == requiredFormat) {

            if (SXM_IMAGE_PNG != imageProps.format) {
                WARN_SDK_EXT("SXM-1331288",
                             "Logo '%s' is not properly PNG coded",
                             pImageFileName);
            }
            else if (0 != imageProps.ext.png.interlace) {
                WARN_SDK_EXT("SXM-1593691",
                             "Logo '%s' has unsupported interlace method %u",
                             pImageFileName, imageProps.ext.png.interlace);
                rc = SXM_E_INVAL;
            }
            else if ((imageProps.width != requiredWidth) ||
                     (imageProps.height != requiredHeight)) {
                WARN_SDK_EXT("SXM-1331289",
                             "Logo '%s' actual size (H%uxW%u)"
                             " != expected size (H%uxW%u)",
                             pImageFileName,
                             imageProps.height, imageProps.width,
                             requiredHeight, requiredWidth);
                rc = SXM_E_INVAL;
            }
        }
        else if (SXM_IMAGE_SVG != imageProps.format) {
            WARN_SDK_EXT("TBD_FOR_SVG",
                         "Logo '%s' is not properly SVG coded",
                         pImageFileName);
            rc = SXM_E_INVAL;
        }
    }

    return rc;
}

static int cclogo_files_input_callback(const SXMFilesInputProps *pProps,
                                       const SXMFilesInputRecord *pRecord,
                                       void *pUserData) {
    int rc = SXM_E_OK;

    if (FALSE == pProps->isDirectory) {

        CallbackData *pData = (CallbackData*)pUserData;

        ++pData->numFilesTotal;

        if (pData->numLogosSaved >= SXM_CCLOGO_NUM_BASELINE_IMAGES_MAX) {
            WARN_SDK_EXT("SXM-1329258",
                         "%u logos already stored. Skipped logo[%03u]: %s",
                         SXM_CCLOGO_NUM_BASELINE_IMAGES_MAX,
                         pData->numFilesTotal, pProps->pFileName);
        }
        else {
            char useVal;

            rc = cclogo_verify_file_name(pProps->pFileName, &useVal);
            if (SXM_E_OK != rc) {
                /* Skip this file */
                WARN_SDK_EXT("SXM-1329256",
                             "Logo '%s' file name is invalid",
                             pProps->pFileName);
                /* Continue files iteration */
                rc = SXM_E_OK;
            }
            else {
                /* Copy file to the appropriate resource location */
                char imgtype;
                SXM_FILE *pImageFile;

                if (SXM_CCLOGO_LOGO_FNAME_UVAL_FALLBACK_PNG == useVal) {
                    imgtype = SXM_CCLOGO_FALLBACK_FILE_TYPE;
                }
                else {
                    imgtype = SXM_CCLOGO_IMAGE_FILE_TYPE;
                }

                pImageFile = sxm_file_open_cust(imgtype,
                                                SXM_CCLOGO_SERVICE_NAME,
                                                pProps->pFileName, "w+b",
                                                pData->makePath);
                if (NULL == pImageFile) {
                    PLOG_SDK("Logo file creation failed: %c/%s/%s",
                             imgtype,
                             SXM_CCLOGO_SERVICE_NAME,
                             pProps->pFileName);
                    /* Stop iteration */
                    rc = SXM_E_PIPE;
                }
                else {
                    rc = sxm_files_input_copy(pRecord, pImageFile);
                    if (SXM_E_OK != rc) {
                        PLOG_SDK("Logo '%c/%s/%s' copy failed (%s)",
                                 imgtype,
                                 SXM_CCLOGO_SERVICE_NAME,
                                 pProps->pFileName,
                                 sxm_sdk_format_result(rc));
                    }
                    else {
                        DEBUG_SDK("Saved logo '%c/%s/%s'",
                                  imgtype,
                                  SXM_CCLOGO_SERVICE_NAME,
                                  pProps->pFileName);

                        ++pData->numLogosSaved;

                        /* Check image properties */
                        if (sdkfiles_params()->img_check == TRUE) {
                            size_t fileSize;
                            cclogo_check_image_data(useVal, pProps->pFileName, pImageFile);
                            /* Check file size */
                            rc = sxm_fdsize(pImageFile, &fileSize);
                            if (0 == rc) {
                                if (fileSize > SXM_CCLOGO_MAX_IMAGE_SIZE) {
                                    WARN_SDK_EXT("SXM-1331292",
                                        "Logo '%s' data size (%u) exceeds maximum (%u)",
                                        pProps->pFileName, (uint)fileSize, SXM_CCLOGO_MAX_IMAGE_SIZE);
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
                    }

                    sxm_fclose(pImageFile);
                }
            }
        }
    }

    return rc;
}

int cclogo_build(const SXMFilesInput *pFilesInput,
                 SXMMakePathCallback_t makePath,
                 int version) {

    int rc = SXM_E_OK;
    CallbackData sData;

    UNUSED_VAR(version);

    sData.makePath = makePath;
    sData.numFilesTotal = 0;
    sData.numLogosSaved = 0;

    /* Enumarate images files */
    rc = sxm_files_input_enumerate(pFilesInput, NULL,
                                   cclogo_files_input_callback,
                                   &sData);
    if (SXM_E_OK != rc) {
        PLOG_SDK("Input files enumeration failed (%s). %u logos saved.",
                 sxm_sdk_format_result(rc), sData.numLogosSaved);
    }
    else {
        DEBUG_SDK("CCLogo files copy complete. "
                  "Files total: %u, Logos saved: %u.",
                  sData.numFilesTotal, sData.numLogosSaved);
    }

    return rc;
}

#ifdef SDKFILES_STANDALONE_BUILD
static const char * atypeToStr(UINT8 atype) {

    const char *pTypeStr = "INVALID";

    switch (atype) {
        case SXM_CCLOGO_ATYPE_CHAN:
            pTypeStr = "CHANNEL";
        break;

        case SXM_CCLOGO_ATYPE_SUPERCAT:
            pTypeStr = "SUPER_CATEGORY";
        break;

        case SXM_CCLOGO_ATYPE_CAT:
            pTypeStr = "CATEGORY";
        break;

        default:
            pTypeStr = "INVALID";
        break;
    }

    return pTypeStr;
}

static void printAssignmentData(const ccLogoAssignmentData *pData) {

    DEBUG_SDK("VERSION: %d, ATYPE: %s, ACNT: %d, CURRENT: %s, VALID: %s",
        (int)pData->version, atypeToStr(pData->atype), (int)pData->acnt,
        0 != pData->fCurrent ? "TRUE" : "FALSE",
        0 != pData->fValid ? "TRUE" : "FALSE");

    if (TRUE == pData->fValid) {
        UINT16 idx = 0;
        for (idx = 0; idx <pData->acnt; idx++) {
            DEBUG_SDK("[%03d]: ID: %03d, Version: %d", (int)idx,
                (int)pData->logoID[idx], (int)pData->logoVer[idx]);
        }
    }

    return;
}

static void printAssignmentTables(const ccLogoAssignmentTable *pAssignment) {

    DEBUG_SDK("\nCHANNEL TABLE:"
              "\n--------------");
    printAssignmentData(&pAssignment->chTable);

    DEBUG_SDK("\nSUPER CATEGORY TABLE:"
              "\n---------------------");
    printAssignmentData(&pAssignment->superCatTable);

    DEBUG_SDK("\nCATEGORY TABLE:"
              "\n---------------");
    printAssignmentData(&pAssignment->catTable);

    return;
}

void cclogo_check_cfile(SXMMakePathCallback_t makePath) {

    int rc = SXM_E_OK;
    uint schemaVersion;
    SXMCFile *pCycleFile = NULL;
    ccLogoCycleData *pCycleData = NULL;
    SXMCFileValidationResult vc = SXM_CFILE_INVALID;

    switch (0) { default: {

        pCycleFile = sxm_cfile_open_ro(SXM_CCLOGO_SERVICE_NAME,
                                       SXM_CCLOGO_CYCLE_FILE_NAME,
                                       makePath);
        if (NULL == pCycleFile) {
            WARN_SDK("Failed to open CFile");
            break;
        }

        rc = sxm_cfile_alloc_and_load(pCycleFile,
                                      sizeof(ccLogoCycleData),
                                      (ptr*)&pCycleData);
        if (NULL == pCycleData) {
            WARN_SDK("Failed to load CFile content");
            break;
        }

        rc = sxm_cfile_check_format(&pCycleData->sFileRoot,
                                    SXM_CCLOGO_SERVICE_NAME,
                                    &schemaVersion);
        if (SXM_E_OK != rc) {
            WARN_SDK("CFile format (%s) verification failed (%s)",
                     SXM_CCLOGO_SERVICE_NAME, sxm_sdk_format_result(rc));
            break;
        }

        DEBUG_SDK("Schema version %u", schemaVersion);

        if (SXM_CCLOGO_CFILE_SCHEMA_VERSION != schemaVersion) {
            WARN_SDK("Unsupported schema version %u", schemaVersion);
            break;
        }

        vc = sxm_cfile_validate(&pCycleData->sFileRoot);
        if (SXM_CFILE_FULLY_VALID != vc) {
            WARN_SDK("CFile validation failed with result %d", vc);
            break;
        }

        /* Check TABLE section */
        if (0 == sxm_cfile_check(&pCycleData->sFileRoot,
                                 CCLOGO_SECTION_TAB_OFFSET, FALSE)) {
            WARN_SDK("TABLE section (%u) is corrupted via light check",
                     CCLOGO_SECTION_TAB_OFFSET);
            break;
        }

        if (0 == sxm_cfile_check(&pCycleData->sFileRoot,
                                 CCLOGO_SECTION_TAB_OFFSET, TRUE)) {
            WARN_SDK("TABLE section (%u) is corrupted via deep check",
                     CCLOGO_SECTION_TAB_OFFSET);
            break;
        }

        /* Check DELETE section */
        if (0 == sxm_cfile_check(&pCycleData->sFileRoot,
                                 CCLOGO_SECTION_DEL_OFFSET, FALSE)) {
            WARN_SDK("DELETE section (%u) is corrupted via light check",
                     CCLOGO_SECTION_DEL_OFFSET);
            break;
        }

        if (0 == sxm_cfile_check(&pCycleData->sFileRoot,
                                 CCLOGO_SECTION_DEL_OFFSET, TRUE)) {
            WARN_SDK("DELETE section (%u) is corrupted via deep check",
                     CCLOGO_SECTION_DEL_OFFSET);
            break;
        }

        /* Print AU data */
        DEBUG_SDK("\nTABLE DELETE:"
                  "\n=============");
        DEBUG_SDK("VALID: %s, VERSION: %d",
            0 != pCycleData->ccLogoDelete.ccLogoDeleteDef[0].fValid ? "TRUE" : "FALSE",
            (int)pCycleData->ccLogoDelete.ccLogoDeleteDef[0].ldVer);

        DEBUG_SDK("\nASSIGNMENT SLOT 0:"
                  "\n==================");
        printAssignmentTables(&pCycleData->ccLogoTable.ccLogoTableDef[0].slot0);

        DEBUG_SDK("\nASSIGNMENT SLOT 1:"
                  "\n==================");
        printAssignmentTables(&pCycleData->ccLogoTable.ccLogoTableDef[0].slot1);

    }} /* switch (0) { default: { */

    if (NULL != pCycleData) {
        sxe_free(pCycleData);
    }

    if (NULL != pCycleFile) {
        sxm_cfile_close(pCycleFile, NULL);
    }

    return;
}
#endif  /* #if (SXM_USE_CCLOGO) */

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */