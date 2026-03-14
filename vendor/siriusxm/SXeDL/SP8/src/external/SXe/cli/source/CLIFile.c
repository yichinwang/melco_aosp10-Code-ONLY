/************************************************************************
 *                                                                      *
 *            File                                                      *
 *            ======                                                    *
 *                                                                      *
 *                                 Copyright 2013 Sirius XM Radio, Inc. *
 *                                                 All Rights Reserved. *
 *               Licensed Materials - Property of Sirius XM Radio, Inc. *
 *                                                                      *
 *    Just some useful string functions                                 *
 *                                                                      *
 ************************************************************************/

#include <sxm_pal.h>
#include "sxm_sdk_cli.h"


/** Copy directory callback argument */
typedef struct cli_copydir_nftw_callback_arg {
    char fileNameToDir[MAX_FILENAME_SIZE + 1]; //!< Intermediate destination path buffer
    size_t fromDirPathOffset; //!< Keeps the offset inside the input path
    size_t toDirPathOffset; //!< Keeps the offset inside the out path
    char copyBuff[1024]; //!< Intermediate data copy buffer
} CliCopyDirNftwArg;

/** The callback function for the copydir function to reconstruct the
 * single folder structure.
 * \param[in] path the file system object path
 * \param[in] type the file system object type
 * \param[in] arg the callback argument provided alongside with the callback
 * \retval SXM_PAL_NFTW_CBR_CONTINUE the object has been copied
 * \retval SXM_PAL_NFTW_CBR_ERROR failed to copy the object, but not fatal
 * \retval SXM_PAL_NFTW_CBR_FATAL unsupported object type or internal error occurs
 */
static SXMPalNftwCallbackResult_t copydir_nftw_callback(const char *path,
                                                        SXMPalNftwType_t type,
                                                        void *arg)
{
    CliCopyDirNftwArg* parg = (CliCopyDirNftwArg*)arg;
    SXMPalNftwCallbackResult_t rc = SXM_PAL_NFTW_CBR_CONTINUE;
    const int intRc = sxm_snprintf(&parg->fileNameToDir[parg->toDirPathOffset],
                                   sizeof(parg->fileNameToDir) - parg->toDirPathOffset,
                                   "/%s",
                                   &path[parg->fromDirPathOffset]);
    if (intRc != -1) {
        switch (type) {
            case SXM_PAL_NFTW_D:
                rc = (sxm_mkdir(&parg->fileNameToDir[0]) == 0) ?
                        SXM_PAL_NFTW_CBR_CONTINUE : SXM_PAL_NFTW_CBR_ERROR;
                break;
            case SXM_PAL_NFTW_F: {
                SXM_FILE *fdCopyFrom = sxm_fopen(path, "rb");
                if (fdCopyFrom != NULL) {
                    SXM_FILE *fdCopyTo = sxm_fopen(&parg->fileNameToDir[0], "wb");
                    if (fdCopyTo != NULL) {
                        size_t bytesRead;
                        while ((bytesRead = sxm_fread(parg->copyBuff, 1U, sizeof(parg->copyBuff), fdCopyFrom)) > 0) {
                            if (1U != sxm_fwrite(parg->copyBuff, bytesRead, 1U, fdCopyTo))
                            {
                                cli_error("Failed to copy file");
                                rc = SXM_PAL_NFTW_CBR_ERROR;
                                break;
                            }
                        }
                        (void) sxm_fclose(fdCopyTo);
                    }
                    else {
                        cli_error("Failed to open file %s", &parg->fileNameToDir[0]);
                        rc = SXM_PAL_NFTW_CBR_ERROR;
                    }
                    (void) sxm_fclose(fdCopyFrom);
                }
                else {
                    cli_error("Failed to open file %s", path);
                    rc = SXM_PAL_NFTW_CBR_ERROR;
                }
            }
            break;
            default:
                cli_error("Unsupported filesystem object type %u", (unsigned int)type);
                rc = SXM_PAL_NFTW_CBR_FATAL;
                break;
        }
    }
    else {
        cli_error("Failed to compose destination path");
        rc = SXM_PAL_NFTW_CBR_FATAL;
    }
    return rc;
}

/*****************************************************************************//**
 * This function copies all files from one directory to another directory
 *
 * \param[in]   to_dir_name    The path name for the destination directory.
 * \param[in]   from_dir_name  The path name to the directory where files should be copied to
 *
 * \retval      SXM_E_OK      Success
 * \retval      SXM_E_ERROR   Failed to find the source directory.
 *
 **********************************************************************************/
int copydir(const char *to_dir_name, const char *from_dir_name)
{
    CliCopyDirNftwArg arg;
    memset(&arg, 0, sizeof(arg));
    arg.toDirPathOffset = strlen(to_dir_name);
    arg.fromDirPathOffset = strlen(from_dir_name);
    memcpy(&arg.fileNameToDir[0], to_dir_name, arg.toDirPathOffset);
    if (sxm_nftw(from_dir_name, SXM_PAL_NFTW_F_NONE, &copydir_nftw_callback, &arg) == 0) {
        return SXM_E_OK;
    }
    cli_error("Failed copy directory %s to %s", from_dir_name, to_dir_name);
    return SXM_E_ERROR;
}
