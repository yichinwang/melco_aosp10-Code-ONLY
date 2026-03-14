/************************************************************************
 *                                                                      *
 *            Create the SXMBcatimage Baseline File                     *
 *            ===============================                           *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Create HQ CClogo service resources                                *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "hqcclogo"

#include <sxm_build.h>

#if (SXM_USE_HQCCLOGO)

#include <ctype.h>
#include "sdkfiles.h"
#include <util/sxm_image_internal.h>

#define SDKFILES_BUILDER
#include <cclogo/sxm_hqcclogo_internal.h>
#undef SDKFILES_BUILDER

#define SXM_HQCCLOGO_NUM_BASELINE_IMAGES_MAX  2000

typedef struct {
    SXMMakePathCallback_t makePath;
    ushort numFilesTotal;
    ushort numLogosSaved;
} CallbackData;

static int hqcclogo_verify_logo_id(char uVal, ushort logoId) {

    int rc = SXM_E_OK;

    switch (uVal) {
        case SXM_HQCCLOGO_LOGO_FNAME_UVAL_CHAN: 
            if (logoId > SXM_HQCCLOGO_CHAN_LOGOID_MAX) {
                rc = SXM_E_INVAL;
            }
            break;
        case SXM_HQCCLOGO_LOGO_FNAME_UVAL_SUPERCAT:
            if (logoId > SXM_HQCCLOGO_SUPERCAT_LOGOID_MAX) {
                rc = SXM_E_INVAL;
            }
            break;
        case SXM_HQCCLOGO_LOGO_FNAME_UVAL_CAT:
            if (logoId > SXM_HQCCLOGO_CAT_LOGOID_MAX) {
                rc = SXM_E_INVAL;
            }
            break;
        case SXM_HQCCLOGO_LOGO_FNAME_UVAL_FALLBACK: 
            if (logoId != 0) {
                rc = SXM_E_INVAL;
            }
            break;
        default: 
            WARN_SDK("Unsupported U type: %c", uVal);
            rc = SXM_E_INVAL;
            break;
    }

    return rc;
}

static int hqcclogo_verify_file_name(const char *pFileName, char *pUseVal) {
    int rc = SXM_E_OK;
    char acBuffer[SXM_HQCCLOGO_LOGO_FNAME_ID_LEN + 1];
    byte acBufLen = 0;

    UNUSED_VAR(pFileName);
    UNUSED_VAR(pUseVal);
    UNUSED_VAR(rc);

    /* Verify length */
    if ((strlen(pFileName) != SXM_HQCCLOGO_MAX_SVGZ_FILENAME_LEN) && 
        (strlen(pFileName) != SXM_HQCCLOGO_MAX_PNG_FILENAME_LEN)) {
        return SXM_E_INVAL;
    }

    /* Verify first character 'L' */
    if (SXM_HQCCLOGO_LOGO_FNAME_PREFIX != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* 2nd character is 'Use' value */
    *pUseVal = *(pFileName++);

    /* Parse next 4 characters as a Logo Id */
    acBufLen = 0;
    while (acBufLen < SXM_HQCCLOGO_LOGO_FNAME_ID_LEN) {
        if (0 == isdigit(*pFileName)) {
            return SXM_E_INVAL;
        }
        acBuffer[acBufLen++] = *(pFileName++);
    }
    acBuffer[SXM_HQCCLOGO_LOGO_FNAME_ID_LEN] = '\0';

    rc = hqcclogo_verify_logo_id(*pUseVal, (ushort)atoi(acBuffer));
    if (SXM_E_OK != rc) {
        return rc;
    }

    /* Verify next character '_' */
    if ('_' != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Verify next character 'T' */
    if (SXM_HQCCLOGO_LOGO_FNAME_TYPE_PREFIX != *(pFileName++)) {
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
    if (SXM_HQCCLOGO_LOGO_FNAME_VER_PREFIX != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Parse next 3 characters as a Version */
    acBufLen = 0;
    while (acBufLen++ < SXM_HQCCLOGO_LOGO_FNAME_VER_LEN) {
        if (0 == isdigit(*(pFileName++))) {
            return SXM_E_INVAL;
        }
    }

    if ('.' != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* verify valid extension */
    if ((0 != strcmp(pFileName, SXM_HQCCLOGO_LOGO_FNAME_PNG_EXTENSION)) &&
        (0 != strcmp(pFileName, SXM_HQCCLOGO_LOGO_FNAME_SVG_EXTENSION))) {
        return SXM_E_INVAL;
    }

    return SXM_E_OK;
}


static int hqcclogo_check_image_data(char useVal,
                                     const char *pImageFileName,
                                     SXM_FILE *pFile) {

    SXMResultCode rc = SXM_E_OK;
    uint requiredWidth = 0;
    uint requiredHeight = 0;

    /* Check type and specify required image size */
    switch (useVal) {
        case SXM_HQCCLOGO_LOGO_FNAME_UVAL_CHAN:
        case SXM_HQCCLOGO_LOGO_FNAME_UVAL_FALLBACK:
            requiredWidth = SXM_HQCCLOGO_CHANNEL_LOGO_WIDTH;
            requiredHeight = SXM_HQCCLOGO_CHANNEL_LOGO_HEIGHT;
            break;
        case SXM_HQCCLOGO_LOGO_FNAME_UVAL_SUPERCAT:
        case SXM_HQCCLOGO_LOGO_FNAME_UVAL_CAT:
            requiredWidth = SXM_HQCCLOGO_CATEGORY_LOGO_WIDTH;
            requiredHeight = SXM_HQCCLOGO_CATEGORY_LOGO_HEIGHT;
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
        
        /* got image properties */
        if (SXM_E_OK == rc) {
            switch (imageProps.format) {
                case SXM_IMAGE_PNG:
                    if (0 != imageProps.ext.png.interlace) {
                        WARN_SDK_EXT("SXM-1593691",
                                     "Logo '%s' has unsupported interlace method %u",
                                     pImageFileName, imageProps.ext.png.interlace);
                        rc = SXM_E_INVAL;
                    } else if ((imageProps.width != requiredWidth) ||
                        (imageProps.height != requiredHeight)) {
                        WARN_SDK_EXT("SXM-1331289",
                                     "Logo '%s' actual size (H%uxW%u)"
                                     " != expected size (H%uxW%u)",
                                     pImageFileName,
                                     imageProps.height, imageProps.width,
                                     requiredHeight, requiredWidth);
                        rc = SXM_E_INVAL;
                    }
                    break;
                case SXM_IMAGE_SVGZ:
                    // no validation
                    break;
                default:
                    WARN_SDK("Invalid image format for HQ image. Format value: %c", imageProps.format);
                    rc = SXM_E_INVAL;
                    break;
            }

        } else {
            DEBUG_SDK("Failed to read file '%s' properties (%s)",
                      pImageFileName, sxm_sdk_format_result(rc));

        }
    }

    return rc;
}

static int hqcclogo_files_input_callback(const SXMFilesInputProps *pProps,
                                       const SXMFilesInputRecord *pRecord,
                                       void *pUserData) {
    int rc = SXM_E_OK;

    UNUSED_VAR(pProps);
    UNUSED_VAR(pRecord);
    UNUSED_VAR(pUserData);


    if (FALSE == pProps->isDirectory) {

        CallbackData *pData = (CallbackData*)pUserData;

        ++pData->numFilesTotal;

        if (pData->numLogosSaved >= SXM_HQCCLOGO_NUM_BASELINE_IMAGES_MAX) {
            WARN_SDK_EXT("SXM-1329258",
                         "%u hq logos already stored. Skipped logo[%03u]: %s",
                         SXM_HQCCLOGO_NUM_BASELINE_IMAGES_MAX,
                         pData->numFilesTotal, pProps->pFileName);
        }
        else {
            char useVal;

            rc = hqcclogo_verify_file_name(pProps->pFileName, &useVal);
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

                if (SXM_HQCCLOGO_LOGO_FNAME_UVAL_FALLBACK == useVal) {
                    imgtype = SXM_CCLOGO_FALLBACK_FILE_TYPE;
                }
                else {
                    imgtype = SXM_HQCCLOGO_IMAGE_FILE_TYPE;
                }


                pImageFile = sxm_file_open_cust(imgtype,
                                                SXM_HQCCLOGO_SERVICE_NAME,
                                                pProps->pFileName, "w+b",
                                                pData->makePath);
                if (NULL == pImageFile) {
                    PLOG_SDK("HQ Logo file creation failed: %c/%s/%s",
                             imgtype,
                             SXM_HQCCLOGO_SERVICE_NAME,
                             pProps->pFileName);
                    /* Stop iteration */
                    rc = SXM_E_PIPE;
                }
                else {
                    rc = sxm_files_input_copy(pRecord, pImageFile);
                    if (SXM_E_OK != rc) {
                        PLOG_SDK("HQ Logo '%c/%s/%s' copy failed (%s)",
                                 imgtype,
                                 SXM_HQCCLOGO_SERVICE_NAME,
                                 pProps->pFileName,
                                 sxm_sdk_format_result(rc));
                    }
                    else {
                        DEBUG_SDK("Saved logo '%c/%s/%s'",
                                  imgtype,
                                  SXM_HQCCLOGO_SERVICE_NAME,
                                  pProps->pFileName);

                        ++pData->numLogosSaved;



                        /* Check image properties */
                        if (sdkfiles_params()->img_check == TRUE) {
                            size_t fileSize;
                            hqcclogo_check_image_data(useVal, pProps->pFileName, pImageFile);
                            /* Check file size */
                            rc = sxm_fdsize(pImageFile, &fileSize);
                            if (0 == rc) {
                                if (fileSize > SXM_HQCCLOGO_MAX_IMAGE_SIZE) {
                                    WARN_SDK_EXT("SXM-1331292",
                                        "Logo '%s' data size (%u) exceeds maximum (%u)",
                                        pProps->pFileName, (uint)fileSize, SXM_HQCCLOGO_MAX_IMAGE_SIZE);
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

int hqcclogo_build(const SXMFilesInput *pFilesInput,
                 SXMMakePathCallback_t makePath,
                 int version) {

    int rc = SXM_E_OK;

    CallbackData sData;

    UNUSED_VAR(version);

    sData.makePath = makePath;
    sData.numFilesTotal = 0;
    sData.numLogosSaved = 0;

    /* Enumerate images files */
    rc = sxm_files_input_enumerate(pFilesInput, NULL,
                                   hqcclogo_files_input_callback,
                                   &sData);
    if (SXM_E_OK != rc) {
        PLOG_SDK("Input files enumeration failed (%s). %u logos saved.",
                 sxm_sdk_format_result(rc), sData.numLogosSaved);
    }
    else {
        DEBUG_SDK("HQCCLogo files copy complete. "
                  "Files total: %u, Logos saved: %u.",
                  sData.numFilesTotal, sData.numLogosSaved);
    }
    return rc;
}

#ifdef SDKFILES_STANDALONE_BUILD
/* Assignment Table types */
#define SXM_CCLOGO_ATYPE_CHAN                   0
#define SXM_CCLOGO_ATYPE_SUPERCAT               1
#define SXM_CCLOGO_ATYPE_CAT                    2
static const char * atypeToStr(UINT8 atype) {

    const char *pTypeStr = "INVALID";

    switch (atype) {
        case SXM_HQCCLOGO_ATYPE_CHAN:
            pTypeStr = "CHANNEL";
        break;

        case SXM_HQCCLOGO_ATYPE_SUPERCAT:
            pTypeStr = "SUPER_CATEGORY";
        break;

        case SXM_HQCCLOGO_ATYPE_CAT:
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
        UINT8 curGroup;

        if (pData->atype == SXM_CCLOGO_ATYPE_CHAN) {
            for (curGroup = 0; curGroup < pData->groupCount; curGroup++) {
                for (idx = 0; idx < pData->chAssignGroupInfo[curGroup].acnt; idx++) {
                    DEBUG_SDK("BASE_ESID:%05d [%03d]: ID: %03d, Version: %d", (int)pData->chAssignGroupInfo[curGroup].baseEsid, (int)idx,
                        (int)pData->logoID[idx], (int)pData->logoVer[idx]);
                }
            }
        } else {
            for (idx = 0; idx < pData->acnt; idx++) {
                DEBUG_SDK("[%03d]: ID: %03d, Version: %d", (int)idx,
                    (int)pData->logoID[idx], (int)pData->logoVer[idx]);
            }
        }
    }

    return;
}

static void printAssignmentTables(const ccLogoAssignmentTable *pAssignment) {

    DEBUG_SDK("\nHQ CHANNEL TABLE:"
              "\n--------------");
    printAssignmentData(&pAssignment->chTable);

    DEBUG_SDK("\nHQ SUPER CATEGORY TABLE:"
              "\n---------------------");
    printAssignmentData(&pAssignment->superCatTable);

    DEBUG_SDK("\nHQ CATEGORY TABLE:"
              "\n---------------");
    printAssignmentData(&pAssignment->catTable);

    return;
}

void hqcclogo_check_cfile(SXMMakePathCallback_t makePath) {

    int rc = SXM_E_OK;
    uint schemaVersion;
    SXMCFile *pCycleFile = NULL;
    hqccLogoCycleData *pCycleData = NULL;
    SXMCFileValidationResult vc = SXM_CFILE_INVALID;

    switch (0) { default: {

        pCycleFile = sxm_cfile_open_ro(SXM_HQCCLOGO_SERVICE_NAME,
                                       SXM_HQCCLOGO_CYCLE_FILE_NAME,
                                       makePath);
        if (NULL == pCycleFile) {
            WARN_SDK("Failed to open CFile");
            break;
        }

        rc = sxm_cfile_alloc_and_load(pCycleFile,
                                      sizeof(hqccLogoCycleData),
                                      (ptr*)&pCycleData);
        if (NULL == pCycleData) {
            WARN_SDK("Failed to load CFile content");
            break;
        }

        rc = sxm_cfile_check_format(&pCycleData->sFileRoot,
                                    SXM_HQCCLOGO_SERVICE_NAME,
                                    &schemaVersion);
        if (SXM_E_OK != rc) {
            WARN_SDK("CFile format (%s) verification failed (%s)",
                     SXM_HQCCLOGO_SERVICE_NAME, sxm_sdk_format_result(rc));
            break;
        }

        DEBUG_SDK("Schema version %u", schemaVersion);

        if (SXM_HQCCLOGO_CFILE_SCHEMA_VERSION != schemaVersion) {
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
                                 HQCCLOGO_SECTION_TAB_OFFSET, FALSE)) {
            WARN_SDK("TABLE section (%u) is corrupted via light check",
                     HQCCLOGO_SECTION_TAB_OFFSET);
            break;
        }

        if (0 == sxm_cfile_check(&pCycleData->sFileRoot,
                                 HQCCLOGO_SECTION_TAB_OFFSET, TRUE)) {
            WARN_SDK("TABLE section (%u) is corrupted via deep check",
                     HQCCLOGO_SECTION_TAB_OFFSET);
            break;
        }

        /* Check DELETE section */
        if (0 == sxm_cfile_check(&pCycleData->sFileRoot,
                                 HQCCLOGO_SECTION_DEL_OFFSET, FALSE)) {
            WARN_SDK("DELETE section (%u) is corrupted via light check",
                     HQCCLOGO_SECTION_DEL_OFFSET);
            break;
        }

        if (0 == sxm_cfile_check(&pCycleData->sFileRoot,
                                 HQCCLOGO_SECTION_DEL_OFFSET, TRUE)) {
            WARN_SDK("DELETE section (%u) is corrupted via deep check",
                     HQCCLOGO_SECTION_DEL_OFFSET);
            break;
        }

        /* Print AU data */
        DEBUG_SDK("\nTABLE DELETE:"
                  "\n=============");
        DEBUG_SDK("VALID: %s, VERSION: %d",
            0 != pCycleData->hqccLogoDelete.hqccLogoDeleteDef[0].fValid ? "TRUE" : "FALSE",
            (int)pCycleData->hqccLogoDelete.hqccLogoDeleteDef[0].ldVer);

        DEBUG_SDK("\nASSIGNMENT SLOT 0:"
                  "\n==================");
        printAssignmentTables(&pCycleData->hqccLogoTable.hqccLogoTableDef[0].slot0);

        DEBUG_SDK("\nASSIGNMENT SLOT 1:"
                  "\n==================");
        printAssignmentTables(&pCycleData->hqccLogoTable.hqccLogoTableDef[0].slot1);

    }} /* switch (0) { default: { */

    if (NULL != pCycleData) {
        sxe_free(pCycleData);
    }

    if (NULL != pCycleFile) {
        sxm_cfile_close(pCycleFile, NULL);
    }

    return;
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

#endif /* #ifdef SXM_USE_HQCCLOGO */
