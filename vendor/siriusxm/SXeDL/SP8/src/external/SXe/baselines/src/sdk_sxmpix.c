/************************************************************************
 *                                                                      *
 *            Create the SXMPix Baseline File                           *
 *            ===============================                           *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Create and dump SXMPix TFile                                      *
 *                                                                      *
 ************************************************************************/

#include <sxm_build.h>
#define SDKFILES_BUILDER
#include <pix/sxm_pix_internal.h>
#undef SDKFILES_BUILDER

#include <ctype.h>
#include "sdkfiles.h"

STATIC_ASSERT(sizeof(SXMPixLayout) <= SXM_PIX_TFILE_BLOCK_SIZE,
    PixLayout_more_than_one_block);

#ifdef SDKFILES_STANDALONE_BUILD

static SXMTqlStatement tql = NULL;

typedef struct {
#if SXM_USE_HQPIX
    uint imgID;
#else
    uint sid;
#endif
    uint ver;
    const char *fn;
} PixRow;

SXMTQL_TABLES()
    SXMTQL_TABLE(base)
#if SXM_USE_HQPIX
        SXMTQL_COLUMN(imgID, INT, PixRow, imgID)
#else
        SXMTQL_COLUMN(sid, INT, PixRow, sid)
#endif
        SXMTQL_COLUMN(ver, INT, PixRow, ver)
        SXMTQL_COLUMN(fn, STR, PixRow, fn)
    SXMTQL_TABLE_END()
SXMTQL_TABLES_END()

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

typedef struct {
    SXMMakePathCallback_t makePath;
    SXMPixLayout *pLayout;
    uint fileCount;
} CallbackData;

static int calculate_crc(const SXMFilesInputRecord *pRecord, ushort *pCrc) {

    int rc;
    void *pFileData;
    size_t fileSize;

    rc = sxm_files_input_alloc_and_read(pRecord, &pFileData, &fileSize);
    if (SXM_E_OK == rc) {

        *pCrc = sxm_crc16_calculate(pFileData, (uint)fileSize);
        if (0 == *pCrc)
        {
            *pCrc = 0xFFFF;
        }

        sxe_free(pFileData);
    }

    return rc;
}

static int pix_parse_file_name(const char *pFileName,
                               ushort *pIndex, byte *pVersion)
{
    char acBuffer[SXM_PIX_FILENAME_SIZE];
    byte acBufLen = 0;

    /* Verify length */
    if (strlen(pFileName) != (SXM_PIX_FILENAME_SIZE - 1)) {
        return SXM_E_INVAL;
    }

    /* Verify first character 'A' for Pix 'H' for HQPix */
    if (SXM_PIX_FILENAME_INDEX_PREFIX != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Parse next 4 characters as an Index */
    acBufLen = 0;
    while (acBufLen < SXM_PIX_FILENAME_INDEX_LEN) {
        if (0 == isdigit(*pFileName)) {
            return SXM_E_INVAL;
        }
        acBuffer[acBufLen++] = *(pFileName++);
    }
    acBuffer[SXM_PIX_FILENAME_INDEX_LEN] = '\0';
    *pIndex = (ushort)atoi(acBuffer);

    if (*pIndex >= SXM_PIX_DEFAULT_IMAGE_LIST_SIZE_SPEC) {
        return SXM_E_INVAL;
    }

#if SXM_USE_HQPIX
    /* next character '_' skip */
    *(pFileName++);
#endif

    /* Verify next character 'V' */
    if (SXM_PIX_FILENAME_VERSION_PREFIX != *(pFileName++)) {
        return SXM_E_INVAL;
    }

    /* Parse next 3 characters as a Version */
    acBufLen = 0;
    while (acBufLen < SXM_PIX_FILENAME_VERSION_LEN)
    {
        if (0 == isdigit(*pFileName)) {
            return SXM_E_INVAL;
        }
        acBuffer[acBufLen++] = *(pFileName++);
    }
    acBuffer[SXM_PIX_FILENAME_VERSION_LEN] = '\0';
    uint verNum = atoi(acBuffer);
    if (verNum > SXM_PIX_DEFAULT_IMAGE_VER_MAX) {
        return SXM_E_INVAL;
    }
    *pVersion = (byte)verNum;


    return SXM_E_OK;
}

static int pix_files_input_callback(const SXMFilesInputProps *pProps,
                                    const SXMFilesInputRecord *pRecord,
                                    void *pUserData)
{
    int rc = SXM_E_OK;

    if (FALSE == pProps->isDirectory) {

        CallbackData *pData = (CallbackData *)pUserData;
        ushort imageIndex;
        byte imageVersion;
        const char *pFileName = sdkfiles_get_file_name_pointer(pProps->pFileName);

        rc = pix_parse_file_name(pFileName, &imageIndex, &imageVersion);
        if (SXM_E_OK != rc) {
            /* Ignore this file */
            WARN_SDK("Unsupported file name: %s", pProps->pFileName);
            rc = SXM_E_OK;
        }
        else {
#if SXM_USE_HQPIX
            /* safety check, do not allow more than maximum number of default images specified */
            if (pData->fileCount < SXM_PIX_DEFAULT_MAX_NUMBER_OF_FILES) {
#endif
                /* Copy file to the appropriate resource location */
                SXM_FILE *pImageFile =
                    sxm_file_open_cust(SXM_PIX_IMAGES_FILE_TYPE,
                        SXM_PIX_SERVICE_NAME,
                        pFileName, "w+b",
                        pData->makePath);
                if (NULL == pImageFile) {
                    WARN_SDK("File creation failed: '%c/%s/%s'",
                        SXM_PIX_IMAGES_FILE_TYPE,
                        SXM_PIX_SERVICE_NAME,
                        pFileName);
                    rc = SXM_E_PIPE;
                }
                else {
                    rc = sxm_files_input_copy(pRecord, pImageFile);
                    sxm_fclose(pImageFile);
                }

                if (SXM_E_OK != rc) {
                    WARN_SDK("File copy failed (%s): '%s' -> '%c/%s/%s'",
                        sxm_sdk_format_result(rc), pProps->pFileName,
                        SXM_PIX_IMAGES_FILE_TYPE, SXM_PIX_SERVICE_NAME, pFileName);
                }
                else {
                    rc = calculate_crc(pRecord, &pData->pLayout->d.csum[imageIndex]);
                    if (SXM_E_OK == rc) {

                        pData->pLayout->d.version[imageIndex] = imageVersion;

                        if (imageVersion > pData->pLayout->h.h.version) {
                            pData->pLayout->h.h.version = imageVersion;
                        }
#if SXM_USE_HQPIX
                        pData->fileCount = pData->fileCount + 1;
#endif

                    }
                    else {
                        WARN_SDK("Failed to calculate file CRC: %s",
                            pProps->pFileName);
                    }
                }
#if SXM_USE_HQPIX
            }
            else {
                WARN_SDK("Exceeded maximum number of allowed Default Images");
            }
#endif
        }
    }

    return rc;
}

int sxmpix_build(const SXMFilesInput *pFilesInput,
                 SXMMakePathCallback_t makePath, int version) {

    SXMTFile *tFile = NULL;
    int rc = SXM_E_OK;

    switch (0) { default: {
        SXMTFileStat st;
        CallbackData sData;

        // Create DB file
        DEBUG_SDK("\nCreate DB File");
        tFile = sxm_tfile_create(SXM_PIX_DB_FILE_TYPE,
                                 SXM_PIX_SERVICE_NAME,
                                 SXM_PIX_DB_FILE_NAME,
                                 SXM_PIX_SERVICE_NAME,
                                 SXM_PIX_TFILE_SCHEMA_VERSION,
                                 SXM_TFILE_VERSION,
                                 SXM_PIX_TFILE_BLOCK_SIZE,
                                 SXM_PIX_TFILE_NUM_BLOCKS_MAX,
                                 SXM_PIX_TFILE_BLOCK_SIZE,
                                 makePath, &rc);
        if (NULL == tFile) {
            WARN_SDK("Failed to create tfile (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_start(tFile);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to begin transaction");
            break;
        }

        sData.pLayout = (SXMPixLayout*)sxm_tfile_root(tFile);
        if (NULL == sData.pLayout) {
            WARN_SDK("Failed to get root data");
            rc = SXM_E_ERROR;
            break;
        }
        sData.makePath = makePath;
        sData.fileCount = 0;
        memset(&sData.pLayout->d.version, UINT8MAX, sizeof(sData.pLayout->d.version));

        /* Enumerate files */
        rc = sxm_files_input_enumerate(pFilesInput, NULL,
                                       pix_files_input_callback,
                                       &sData);
        if (SXM_E_OK != rc)
        {
            WARN_SDK("Input files enumeration failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        /* Check if service default image present */
        if (0 == sData.pLayout->d.csum[0]) {
            rc = SXM_E_ERROR;
            WARN_SDK("No service default image");
            break;
        }

#if SXM_USE_HQPIX
        /* save number of files to keep track as there is a maximum allowed */
        sData.pLayout->h.h.fileCount = sData.fileCount;
#endif

        if (version >= 0) {
            sData.pLayout->h.h.version = (uint)version;
        }

        DEBUG_SDK("Database version %d", sData.pLayout->h.h.version);
        rc = sxm_tfile_update_version(tFile, sData.pLayout->h.h.version);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to update DB version");
            break;
        }

        rc = sxm_tfile_commit(tFile);
        if (SXM_E_OK != rc) {
            WARN_SDK("DB commit failed");
            break;
        }

        rc = sxm_tfile_stat(tFile, &st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(SXM_PIX_SERVICE_NAME, st);
    }}

    if (NULL != tFile) {
        sxm_tfile_close(tFile);
    }

    return rc;
}

/*******************************************************************************
*
* Function    :  sxmpix_ver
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
void sxmpix_ver(const char *pSource, BOOL isArchive, void *pUserData) {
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

void sxmpix_check_tfile(const char *query, SXMMakePathCallback_t makePath) {
    int rc = SXM_E_OK;
    SXMTFile *tFile = NULL;
    uint schema;
    SXMPixLayout *pLayout = NULL;
    char fileName[SXM_PIX_FILENAME_SIZE];
    PixRow row;
    uint i;
    ushort index;
    SXMTFileStat st;

    switch (0) { default: {

        if (query) {
            rc = sxm_tql_statement(&tql, SXMTQL_DEFAULT_INTERFACE,
                                   query, SXMTQL_SERVICE_TABLES);
            if (SXM_E_OK != rc) {
                WARN_SDK("Failed to create statement for TQL query %s", query);
                break;
            }
            else if (!tql) {
                break;
            }
        }

        // Open the file
        tFile = sxm_tfile_open_cust(SXM_PIX_DB_FILE_TYPE, SXM_PIX_SERVICE_NAME, 
            SXM_PIX_DB_FILE_NAME, "rb", SXM_PIX_SERVICE_NAME, &schema,
            makePath, &rc);
        if (NULL == tFile) {
            WARN_SDK("Failed to open DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(tFile, &st);
        if (rc != SXM_E_OK) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(SXM_PIX_SERVICE_NAME, st);

        if (SXM_PIX_TFILE_SCHEMA_VERSION != schema) {
            WARN_SDK("Unsupported schema version %u", schema);
            rc = SXM_E_BAD_DB;
            break;
        }

        pLayout = (SXMPixLayout*)sxm_tfile_root(tFile);
        if (NULL == pLayout) {
            WARN_SDK("Failed to get root data");
            rc = SXM_E_BAD_DB;
            break;
        }

        for (i = 1;
            i < SXM_PIX_MAX_IMAGES &&
            (!tql || !sxm_tql_query_table(tql, "base"));
             i++)
        {
#if SXM_USE_HQPIX
            index = pLayout->h.h.dimageid[i];
            if (index) {
                row.imgID = index;
                row.ver = pLayout->d.version[index];
#else
            index = pLayout->h.h.index[i];
            if (index) {
                row.sid = i;
                row.ver = pLayout->d.version[index];
#endif
#if SXM_USE_HQPIX
                sxm_snprintf(fileName, SXM_PIX_FILENAME_SIZE, SXM_PIX_FILENAME_TEMPLATE, row.imgID, row.ver);
#else
                sxm_snprintf(fileName, SXM_PIX_FILENAME_SIZE, SXM_PIX_FILENAME_TEMPLATE, index, row.ver);
#endif

                row.fn = fileName;

                if (tql) {
                    rc = sxm_tql_evaluate(tql, &row);
                    if (rc != SXM_E_OK) {
                        if (rc == SXM_E_NOENT) {
                            rc = SXM_E_OK;
                        }
                        else {
                            WARN_SDK("Failed to evaluate TQL statement (%s)", sxm_sdk_format_result(rc));
                            break;
                        }
                    }
                }
                else {
                    DEBUG_SDK("SID: %3d, Ver: %3d, Image: %s", i, row.ver, row.fn);
                }
            }
        }

        if (SXM_E_OK != rc) {
            break;
        }

        index = 0;
        for (i = 0; i < SXM_PIX_DEFAULT_IMAGE_LIST_SIZE_SPEC; i++) {
            if (pLayout->d.csum[i]) {
                DEBUG_SDK(" Image: %4d, Version: %3d, Csum: %04x",
                       i, pLayout->d.version[i], pLayout->d.csum[i]);
                index++;
            }
        }
        DEBUG_SDK("Image Count: %d", index);
    }}

    if (tFile) {
        sxm_tfile_close(tFile);
    }

    if (tql) {
        sxm_tql_statement_destroy(tql);
        tql = NULL;
    }
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
