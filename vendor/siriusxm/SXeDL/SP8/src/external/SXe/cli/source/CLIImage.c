/************************************************************************
*                                                                      *
*            CLIIMAGE.C                                                *
*            ===========                                               *
*                                                                      *
*  Copyright 2013 Sirius XM Radio, Inc.                                *
*  All Rights Reserved.                                                *
*  Licensed Materials - Property of Sirius XM Radio, Inc.              *
*                                                                      *
*  Image related utilities in SXM SDK CLI                              *
*                                                                      *
************************************************************************/
#include <sxm_build.h>
#include <sxm_common.h>
#include "sxm_sdk_cli.h"
#include "CLIImageInternal.h"

void cli_image_show(const SXMImage *pImage) {
    char path[SXE_FILE_PATH_MAX_SIZE];
    int rc;
    cli_printf("Image:\n"
               "\ttype        : %d\n"
               "\tsize        : %u byte(s)\n"
               "\tdesc::type  : %c\n"
               "\tdesc::module: %s\n"
               "\tdesc::file  : %s\n",
        pImage->format, (uint)pImage->size, pImage->desc.type,
        &pImage->desc.module[0], &pImage->desc.file[0]);
    rc = sxm_image_path(pImage, &path[0], sizeof(path));
    if (rc == SXM_E_OK) {
        cli_printf("\tpath        : %s\n", &path[0]);
    }
    else {
        cli_sdk_error("Failed to get file path", rc);
    }
    return;
}

int cli_image_write(const char *fName, const SXMImage *pImage) {
    void *pData;
    int rc;
    if (pImage->size > 0U) {
        pData = sxe_malloc(pImage->size);
        if (pData == NULL) {
            cli_printf("Unable to allocate storage %u byte(s) size\n", pImage->size);
            rc = SXM_E_NOMEM;
        }
        else {
            /* read image content */
            rc = sxm_image_content(pImage, pData, pImage->size);
            if (rc == SXM_E_OK) {
                SXM_FILE *fp = sxm_fopen(fName, "wb");
                if (fp != NULL) {
                    if (sxm_fwrite(pData, pImage->size, 1, fp) != 1) {
                        rc = SXM_E_PIPE;
                    }
                    else {
                        cli_printf("Image written to %s\n", fName);
                        rc = SXM_E_OK;
                    }
                    sxm_fclose(fp);

                }
                else {
                    cli_printf("Unable to create file %s\n", fName);
                    rc = SXM_E_PIPE;
                }
            }
            sxe_free(pData);
        }
    }
    else {
        cli_printf("Image is empty, i.e. size is zero");
        rc = SXM_E_NOENT;
    }
    return rc;
}