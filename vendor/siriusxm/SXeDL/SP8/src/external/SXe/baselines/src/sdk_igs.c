/************************************************************************
 *                                                                      *
 *            Create the IGS Baseline File                              *
 *            ============================                              *
 *                                                                      *
 *  Copyright 2013 Sirius XM Radio, Inc.                                *
 *  All Rights Reserved.                                                *
 *  Licensed Materials - Property of Sirius XM Radio, Inc.              *
 *                                                                      *
 *  Create and dump IGS almost-tfile                                    *
 *                                                                      *
 ************************************************************************/

#define DEBUG_TAG "igs"

#include "sdkfiles.h"
#include <util/sxm_bytebuff.h>
#include <util/sxm_image_internal.h>

#define SDKFILES_BUILDER
#include <igs/sxm_igs_internal.h>
#undef SDKFILES_BUILDER

STATIC_ASSERT(sizeof(Layout) <= IGS_TFILE_BLOCK_SIZE,
    IgsLayout_more_than_one_block);

typedef enum {
    IGS_FILE_TYPE_VERSION = 0,
    IGS_FILE_TYPE_BKGND,
    IGS_FILE_TYPE_LOGO,
    IGS_FILE_TYPE_CATREF,
    IGS_FILE_TYPE_SRVREF,
    IGS_FILE_TYPE_UNKNOWN
} IgsFileType;

/* channel graphic input file names */
#define IGS_INPUT_FILE_NAME_VERSION_DATA "igs_logo_version.dat"
#define IGS_INPUT_FILE_NAME_CATREF "igs_graph_ref_cat.dat"
#define IGS_INPUT_FILE_NAME_BKGND "igs_info_bgrnd.dat"
#define IGS_INPUT_FILE_NAME_LOGO "igs_info_ch_logo_lg.dat"
#define IGS_INPUT_FILE_NAME_SRVREF "igs_graph_ref_serv.dat"

/* channel graphic input directories */
#define IGS_INPUT_DIR_NAME_BKGND "igs_bg/"
#define IGS_INPUT_DIR_NAME_LOGO "igs_ll/"

#define IGS_INPUT_FILE_NAME_BKGND_IMG_LENGTH (15)
#define IGS_OUTPUT_FILE_NAME_BKGND_IMG_LENGTH (13)

#define IGS_INPUT_FILE_NAME_LOGO_PRIMARY_IMG_LENGTH (15)
#define IGS_OUTPUT_FILE_NAME_LOGO_PRIMARY_IMG_LENGTH (13)

#define IGS_FILE_TYPE_BKGND_IMAGE 'F'
#define IGS_FILE_TYPE_LOGO_IMAGE 'F'
#define IGS_FILE_TYPE_TFILE 'R'

#define IGS_DATA_FORMAT_VERSION (4U)

#define IGS_SIZE_FIELD_CHECKSUM 2 /* bytes */

/* igs_logo_version.dat file fields */
#define IGS_SIZE_FIELD_VERSION_CONTENT (2 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_VERSION_FORMAT (2 * SXM_ARCH_BITS_IN_BYTE)

#define IGS_SIZE_FIELD_BKGND_STATUS (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_BKGND_SQNUM (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_BKGND_REVNUM (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_BKGND_COLOR (3 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_BKGND_LENGTH (2 * SXM_ARCH_BITS_IN_BYTE)

/* igs_info_ch_logo_lg.dat file fields*/
#define IGS_SIZE_FIELD_LOGO_STATUS                      (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_LOGO_SEQNUM                      (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_LOGO_REVNUM                      (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_LOGO_BKGND_BITMAP_INDEX          (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_LOGO_BKGND_COLOR                 (3 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_LOGO_CONTAINS_SECONDARY_IMAGE    (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_LOGO_PRIMARY_IMAGE_DATA_LEN      (2 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_LOGO_SECONDARY_IMAGE_DATA_LEN    (2 * SXM_ARCH_BITS_IN_BYTE)

/* igs_graph_ref_cat.dat file fields */
#define IGS_SIZE_FIELD_CATREF_SEQNUM            (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_CATREF_POWERUPIND        (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_CATREF_TABLE_VALID       (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_CATREF_TABLE_ID          (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_CATREF_TABLE_SEQNUM      (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_CATREF_TABLE_SEARCH      (1 * SXM_ARCH_BITS_IN_BYTE)

/* igs_graph_ref_serv.dat file fields */
#define IGS_SIZE_FIELD_SRVREF_SEQNUM_BASE           (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_SRVREF_SEQNUM_OVERLAY        (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_SRVREF_POWERUPIND_BASE       (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_SRVREF_POWERUPIND_OVERLAY    (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_SRVREF_TABLE_VALID           (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_SRVREF_TABLE_UNUSED1         (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_SRVREF_TABLE_ID_LOGO         (2 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_SRVREF_TABLE_ID_BKGND        (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_SRVREF_TABLE_SEQNUM_LOGO     (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_SRVREF_TABLE_SEQNUM_BKGND    (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_SRVREF_TABLE_SEARCH_LOGO     (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_SRVREF_TABLE_SEARCH_BKGND    (1 * SXM_ARCH_BITS_IN_BYTE)
#define IGS_SIZE_FIELD_SRVREF_TABLE_UNUSED2         (1 * SXM_ARCH_BITS_IN_BYTE)

#define IGS_BUFFER_SIZE (4000)

typedef struct {
    int dataContentVersion;
    int dataFormatVersion;
} IgsVersionData;

typedef struct {
    const SXMFilesInput *pInput;
    Layout *pLayout;
    SXMMakePathCallback_t makePath;
    ushort numLogosSaved;
    ushort numBackgroundsSaved;
} IgsCallbackData;

#ifdef SDKFILES_STANDALONE_BUILD

static SXMTqlStatement tql = NULL;

typedef struct {
    int id;
    union
    {
        Back b;
        CatRef c;
        Logo l;
        SidRef s;
    } v;
} IgsRow;

SXMTQL_TABLES()
    SXMTQL_TABLE(bkg)
        SXMTQL_COLUMN(id, INT, IgsRow, id)
        SXMTQL_COLUMN(valid, INT, IgsRow, v.b.valid)
        SXMTQL_COLUMN(seq, INT, IgsRow, v.b.seq)
        SXMTQL_COLUMN(rev, INT, IgsRow, v.b.rev)
        SXMTQL_COLUMN(len, INT, IgsRow, v.b.len)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(catref)
        SXMTQL_COLUMN(cat, INT, IgsRow, id)
        SXMTQL_COLUMN(valid, INT, IgsRow, v.c.valid)
        SXMTQL_COLUMN(id, INT, IgsRow, v.c.id)
        SXMTQL_COLUMN(seq, INT, IgsRow, v.c.seq)
        SXMTQL_COLUMN(search, INT, IgsRow, v.c.search)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(logo)
        SXMTQL_COLUMN(id, INT, IgsRow, id)
        SXMTQL_COLUMN(valid, INT, IgsRow, v.l.valid)
        SXMTQL_COLUMN(seq, INT, IgsRow, v.l.seq)
        SXMTQL_COLUMN(rev, INT, IgsRow, v.l.rev)
        SXMTQL_COLUMN(len1, INT, IgsRow, v.l.len1)
        SXMTQL_COLUMN(len2, INT, IgsRow, v.l.len2)
    SXMTQL_TABLE_END()
    SXMTQL_TABLE(stdref)
        SXMTQL_COLUMN(sid, INT, IgsRow, id)
        SXMTQL_COLUMN(valid, INT, IgsRow, v.s.valid)
        SXMTQL_COLUMN(id, INT, IgsRow, v.s.lid)
        SXMTQL_COLUMN(backgid, INT, IgsRow, v.s.bgid)
        SXMTQL_COLUMN(seq, INT, IgsRow, v.s.lseq)
        SXMTQL_COLUMN(backseq, INT, IgsRow, v.s.bseq)
        SXMTQL_COLUMN(search, INT, IgsRow, v.s.search)
        SXMTQL_COLUMN(backsearch, INT, IgsRow, v.s.bsearch)
    SXMTQL_TABLE_END()
SXMTQL_TABLES_END()

#endif /* #ifdef SDKFILES_STANDALONE_BUILD */

static int igs_check_image_data(SXMIgsImageType imageType,
                                const char *pImageFileName,
                                SXM_FILE *pFile) {
    int rc = SXM_E_OK;
    size_t imageSizeMax = 0;
    uint requiredHeight = 0;
    uint requiredWidthMin = 0;
    uint requiredWidthMax = 0;
    SXMImageFormat requiredFormat = SXM_IMAGE_UNKNOWN;

    /* Check type and specify required image size */
    switch (imageType) {
        case SXM_IGS_PRIMARY: {
            requiredFormat = SXM_IMAGE_PNG;
            imageSizeMax = IGS_LOGO_IMAGE_SIZE_MAX;
            requiredHeight = IGS_LOGO_IMAGE_HEIGHT;
            requiredWidthMin = IGS_LOGO_IMAGE_WIDTH_MIN;
            requiredWidthMax = IGS_LOGO_IMAGE_WIDTH_MAX;
        }
        break;

        case SXM_IGS_BACKGROUND: {
            requiredFormat = SXM_IMAGE_JPEG;
            imageSizeMax = IGS_BACKGROUND_IMAGE_SIZE_MAX;
            requiredHeight = IGS_BACKGROUND_IMAGE_HEIGHT;
            requiredWidthMin = IGS_BACKGROUND_IMAGE_WIDTH;
            requiredWidthMax = IGS_BACKGROUND_IMAGE_WIDTH;
        }
        break;

        default:
            WARN_SDK("Unsupported image type: %d", imageType);
            rc = SXM_E_INVAL;
            break;
    }

    if ((TRUE == sdkfiles_params()->img_check) && (SXM_E_OK == rc)) {
        SXMImageProps imageProps;
        imageProps.format = SXM_IMAGE_UNKNOWN;
        rc = sxm_image_file_props(pFile, &imageProps);
        if (SXM_E_OK != rc) {
            DEBUG_SDK("Failed to read file '%s' properties (%s)",
                      pImageFileName, sxm_sdk_format_result(rc));
        }

        if (requiredFormat != imageProps.format) {
            WARN_SDK_EXT(SXM_GLOBAL_ID(imageType,
                            SXM_IGS_PRIMARY, "SXM-1332009",
                            SXM_IGS_BACKGROUND, "SXM-1332002"),
                         "Image '%s' is not properly %s coded",
                         pImageFileName,
                         SXM_GLOBAL_ID(requiredFormat,
                                SXM_IMAGE_PNG, "PNG",
                                SXM_IMAGE_JPEG, "JPEG"));
            rc = SXM_E_INVAL;
        }
        else if ((imageProps.width < requiredWidthMin) ||
                 (imageProps.width > requiredWidthMax) ||
                 (imageProps.height != requiredHeight)) {

            WARN_SDK_EXT(SXM_GLOBAL_ID(imageType,
                                SXM_IGS_PRIMARY, "SXM-1332012",
                                SXM_IGS_BACKGROUND, "SXM-1331992"),
                         "Image '%s' actual size (H%uxW%u)"
                         " != expected size (H%uxW[%u-%u])",
                         pImageFileName, imageProps.height,
                         imageProps.width, requiredHeight,
                         requiredWidthMin, requiredWidthMax);

            rc = SXM_E_INVAL;
        }
        else {
            size_t fileSize;
            /* Check file size */
            rc = sxm_fdsize(pFile, &fileSize);
            if (0 == rc) {
                if (fileSize > imageSizeMax) {
                    WARN_SDK_EXT(SXM_GLOBAL_ID(imageType,
                                    SXM_IGS_PRIMARY, "SXM-1332013",
                                    SXM_IGS_BACKGROUND, "SXM-1332005"),
                        "Image '%s' data size (%u) exceeds maximum (%u)",
                        pImageFileName, (uint)fileSize, (uint)imageSizeMax);

                    rc = SXM_E_INVAL;
                }
            }
            else {
                PLOG_SDK("sxm_fdsize failed (%d)", rc);
                rc = SXM_E_PIPE;
            }
        }
    }

    return rc;
}

static int copyLogoPrimaryImage(const SXMFilesInput *pInput, int index, byte revision,
    SXMMakePathCallback_t makePath) {
    char inputname[IGS_INPUT_FILE_NAME_LOGO_PRIMARY_IMG_LENGTH];
    char fname[IGS_OUTPUT_FILE_NAME_LOGO_PRIMARY_IMG_LENGTH];
    SXM_FILE *pLogo;
    int rc;

    memset(inputname, 0, sizeof(inputname));
    sxm_snprintf(inputname, sizeof(inputname), "%s%.3u.png", 
        IGS_INPUT_DIR_NAME_LOGO, (uint)index);
    memset(fname, 0, sizeof(fname));
    sxm_snprintf(fname, sizeof(fname), "L%.3uV%.3u.png", (uint)index, revision);

    /* Copy file to the appropriate resource location */
    pLogo = sxm_file_open_cust(IGS_FILE_TYPE_BKGND_IMAGE,
                            IGS_SERVICE_NAME, fname, "w+b", makePath);
    if (NULL == pLogo) {
        WARN_SDK("File creation failed: type %c module %s file %s'",
            IGS_FILE_TYPE_LOGO_IMAGE, IGS_SERVICE_NAME, fname);
        rc = SXM_E_PIPE;
    }
    else {
        rc = sxm_files_input_find_and_copy(pInput, inputname, pLogo);

        if (SXM_E_OK == rc) {
            igs_check_image_data(SXM_IGS_PRIMARY, inputname, pLogo);
        }
        else if (SXM_E_NOENT == rc) {
            WARN_SDK("Missing file '%s'", inputname);
            rc = SXM_E_OK;
        }
        else {
            WARN_SDK("File copy failed (%s): '%s'->'%c %s %s'",
                sxm_sdk_format_result(rc), fname, IGS_FILE_TYPE_LOGO_IMAGE,
                IGS_SERVICE_NAME, fname);
        }

        sxm_fclose(pLogo);
    }

    return rc;
}

static int copyBkgndImage(const SXMFilesInput *pInput, int index, byte revision,
    SXMMakePathCallback_t makePath) {
    char inputname[IGS_INPUT_FILE_NAME_BKGND_IMG_LENGTH];
    char fname[IGS_OUTPUT_FILE_NAME_BKGND_IMG_LENGTH];
    SXM_FILE *pBkgnd;
    int rc;

    memset(inputname, 0, sizeof(inputname));
    sxm_snprintf(inputname, sizeof(inputname), "%s%.3u.jpg", IGS_INPUT_DIR_NAME_BKGND,
        (uint)index);
    memset(fname, 0, sizeof(fname));
    sxm_snprintf(fname, sizeof(fname), "B%.3uV%.3u.jpg", (uint)index, revision);

    /* Copy file to the appropriate resource location */
    pBkgnd = sxm_file_open_cust(IGS_FILE_TYPE_BKGND_IMAGE,
                            IGS_SERVICE_NAME, fname, "w+b", makePath);
    if (NULL == pBkgnd) {
        WARN_SDK("File creation failed: type %c, mdoule %s, file %s",
            IGS_FILE_TYPE_BKGND_IMAGE, IGS_SERVICE_NAME, fname);
        rc = SXM_E_PIPE;
    }
    else {
        rc = sxm_files_input_find_and_copy(pInput, inputname, pBkgnd);

        if (SXM_E_OK == rc) {
            igs_check_image_data(SXM_IGS_BACKGROUND, inputname, pBkgnd);
        }
        else if (SXM_E_NOENT == rc) {
            WARN_SDK("Missing file '%s'", inputname);
            rc = SXM_E_OK;
        }
        else {
            WARN_SDK("File copy failed (%s): '%s'->'%c %s %s'",
                sxm_sdk_format_result(rc), fname, IGS_FILE_TYPE_BKGND_IMAGE,
                IGS_SERVICE_NAME, fname);
        }

        sxm_fclose(pBkgnd);
    }

    return rc;
}

static int doBackground(SXMBitBuff *pInput, IgsCallbackData *pData) {

    ushort ix = 0;
    int rc = SXM_E_OK;

    /* Read till the end of input buffer */
    while (pInput->b < pInput->e) {

        if (ix >= IGS_BACK_MAX) {

            WARN_SDK_EXT("SXM-1332019",
                "%u background indexes already processed. "
                "Skipped background image index %u.", IGS_BACK_MAX, ix);

            sxm_bitbuff_skip(pInput,
                             IGS_SIZE_FIELD_BKGND_STATUS +
                             IGS_SIZE_FIELD_BKGND_SQNUM +
                             IGS_SIZE_FIELD_BKGND_REVNUM +
                             IGS_SIZE_FIELD_BKGND_COLOR +
                             IGS_SIZE_FIELD_BKGND_LENGTH);
        }
        else {

            pData->pLayout->b[ix].valid =
                (byte)sxm_bitbuff_read_rev(pInput, IGS_SIZE_FIELD_BKGND_STATUS);

            pData->pLayout->b[ix].seq =
                (byte)sxm_bitbuff_read_rev(pInput, IGS_SIZE_FIELD_BKGND_SQNUM);

            pData->pLayout->b[ix].rev =
                (byte)sxm_bitbuff_read_rev(pInput, IGS_SIZE_FIELD_BKGND_REVNUM);

            sxm_bitbuff_skip(pInput, IGS_SIZE_FIELD_BKGND_COLOR);

            pData->pLayout->b[ix].len =
                (ushort)sxm_bitbuff_read_rev(pInput, IGS_SIZE_FIELD_BKGND_LENGTH);

            if (0 != pInput->err) {
                WARN_SDK("Background file reading failed");
                rc = SXM_E_INVAL;
                break;
            }

            if (pData->pLayout->b[ix].valid != 0) {

                rc = copyBkgndImage(pData->pInput, ix,
                                    pData->pLayout->b[ix].rev,
                                    pData->makePath);
                if (rc != SXM_E_OK) {

                    WARN_SDK("Failed to store background image "
                             "index %d revision %u size %u (%s)",
                             ix, pData->pLayout->b[ix].rev,
                             pData->pLayout->b[ix].len,
                             sxm_sdk_format_result(rc));

                    /* Ignore image copy error */
                    rc = SXM_E_OK;
                }
                else {
                    ++pData->numBackgroundsSaved;
                }
            }
        }

        ++ix;
    }

    return rc;
}

static int doCatRef(SXMBitBuff *pInput, Layout *pLayout) {
    int ix, rc = SXM_E_OK;
    byte id, valid, seq, search;

    sxm_bitbuff_skip(pInput, IGS_SIZE_FIELD_CATREF_SEQNUM + 
        IGS_SIZE_FIELD_CATREF_POWERUPIND);

    for (ix = 0; ix < IGS_CAT_MAX; ix++) {
        valid = (byte)sxm_bitbuff_read_rev(pInput, IGS_SIZE_FIELD_CATREF_TABLE_VALID);
        id = (byte)sxm_bitbuff_read_rev(pInput, IGS_SIZE_FIELD_CATREF_TABLE_ID);
        seq = (byte)sxm_bitbuff_read_rev(pInput, IGS_SIZE_FIELD_CATREF_TABLE_SEQNUM);
        search = (byte)sxm_bitbuff_read_rev(pInput, IGS_SIZE_FIELD_CATREF_TABLE_SEARCH);
        if (id < IGS_BACK_MAX) {
            pLayout->c[ix].valid = valid;
            pLayout->c[ix].id = id;
            pLayout->c[ix].seq = seq;
            pLayout->c[ix].search = search;
        }
        else {
            pLayout->c[ix].valid = 0;
            pLayout->c[ix].id = 0;
            pLayout->c[ix].seq = IGS_SEQ_UNREFERENCED;
            pLayout->c[ix].search = 0;

            WARN_SDK("Unsupported category "
                "reference id (%u >= max(%u)) for category %d",
                id, IGS_CAT_MAX, ix);
        }
    }

    if (pInput->err != 0) {
        WARN_SDK("Catref file reading failed");
        rc = SXM_E_INVAL;
    }

    return rc;
}

static int doLogo(SXMBitBuff *pInput, IgsCallbackData *pData) {

    ushort ix = 0;
    int rc = SXM_E_OK;

    /* Read till the end of input buffer */
    while (pInput->b < pInput->e) {

        if (ix >= IGS_LOGO_MAX) {

            WARN_SDK_EXT("SXM-1332019",
                "%u logo indexes already processed. "
                "Skipped logo image index %u.", IGS_LOGO_MAX, ix);

            sxm_bitbuff_skip(pInput,
                             IGS_SIZE_FIELD_LOGO_STATUS +
                             IGS_SIZE_FIELD_LOGO_SEQNUM +
                             IGS_SIZE_FIELD_LOGO_REVNUM +
                             IGS_SIZE_FIELD_LOGO_BKGND_BITMAP_INDEX +
                             IGS_SIZE_FIELD_LOGO_BKGND_COLOR +
                             IGS_SIZE_FIELD_LOGO_CONTAINS_SECONDARY_IMAGE +
                             IGS_SIZE_FIELD_LOGO_PRIMARY_IMAGE_DATA_LEN +
                             IGS_SIZE_FIELD_LOGO_SECONDARY_IMAGE_DATA_LEN);
        }
        else {
            pData->pLayout->l[ix].valid =
                (byte)sxm_bitbuff_read_rev(pInput, IGS_SIZE_FIELD_LOGO_STATUS);

            pData->pLayout->l[ix].seq =
                (byte)sxm_bitbuff_read_rev(pInput, IGS_SIZE_FIELD_LOGO_SEQNUM);

            pData->pLayout->l[ix].rev =
                (byte)sxm_bitbuff_read_rev(pInput, IGS_SIZE_FIELD_LOGO_REVNUM);

            sxm_bitbuff_skip(pInput,
                             IGS_SIZE_FIELD_LOGO_BKGND_BITMAP_INDEX +
                             IGS_SIZE_FIELD_LOGO_BKGND_COLOR +
                             IGS_SIZE_FIELD_LOGO_CONTAINS_SECONDARY_IMAGE);

            pData->pLayout->l[ix].len1 =
                (ushort)sxm_bitbuff_read_rev(pInput,IGS_SIZE_FIELD_LOGO_PRIMARY_IMAGE_DATA_LEN);

            pData->pLayout->l[ix].len2 =
                (ushort)sxm_bitbuff_read_rev(pInput, IGS_SIZE_FIELD_LOGO_SECONDARY_IMAGE_DATA_LEN);

            if (0 != pInput->err) {
                WARN_SDK("Logos file reading failed");
                rc = SXM_E_INVAL;
                break;
            }

            if (pData->pLayout->l[ix].valid != 0) {

                rc = copyLogoPrimaryImage(pData->pInput, ix,
                                          pData->pLayout->l[ix].rev,
                                          pData->makePath);
                if (rc != SXM_E_OK) {

                    WARN_SDK("Failed to store logo image "
                             "index %d revision %u size %u (%s)",
                             ix, pData->pLayout->l[ix].rev,
                             pData->pLayout->l[ix].len1,
                             sxm_sdk_format_result(rc));

                    /* Ignore image copy error */
                    rc = SXM_E_OK;
                }
                else {
                    ++pData->numLogosSaved;
                }
            }
        }

        ++ix;
    }

    return rc;
}

static int doServRef(SXMBitBuff *pInput, Layout *pLayout) {
    int ix = 0, rc = SXM_E_OK;
    ushort lid;
    byte bgid, valid, lseq, bseq, search, bsearch;

    sxm_bitbuff_skip(pInput, IGS_SIZE_FIELD_SRVREF_SEQNUM_BASE +
        IGS_SIZE_FIELD_SRVREF_SEQNUM_OVERLAY +
        IGS_SIZE_FIELD_SRVREF_POWERUPIND_BASE +
        IGS_SIZE_FIELD_SRVREF_POWERUPIND_OVERLAY);

    for (ix = 0; ix < IGS_SID_MAX; ix++) {
        valid = (byte)sxm_bitbuff_read_rev(pInput,
            IGS_SIZE_FIELD_SRVREF_TABLE_VALID);
        sxm_bitbuff_skip(pInput, IGS_SIZE_FIELD_SRVREF_TABLE_UNUSED1);
        lid = (ushort)sxm_bitbuff_read_rev(pInput,
            IGS_SIZE_FIELD_SRVREF_TABLE_ID_LOGO);
        bgid = (byte)sxm_bitbuff_read_rev(pInput,
            IGS_SIZE_FIELD_SRVREF_TABLE_ID_BKGND);
        lseq = (byte)sxm_bitbuff_read_rev(pInput,
            IGS_SIZE_FIELD_SRVREF_TABLE_SEQNUM_LOGO);
        bseq = (byte)sxm_bitbuff_read_rev(pInput,
            IGS_SIZE_FIELD_SRVREF_TABLE_SEQNUM_BKGND);
        search = (byte)sxm_bitbuff_read_rev(pInput,
            IGS_SIZE_FIELD_SRVREF_TABLE_SEARCH_LOGO);
        bsearch = (byte)sxm_bitbuff_read_rev(pInput,
            IGS_SIZE_FIELD_SRVREF_TABLE_SEARCH_BKGND);
        sxm_bitbuff_skip(pInput, IGS_SIZE_FIELD_SRVREF_TABLE_UNUSED2);
        if (lid >= IGS_LOGO_MAX) {
            pLayout->s[ix].valid = 0;
            pLayout->s[ix].lid = 0;
            pLayout->s[ix].lseq = IGS_SEQ_UNREFERENCED;
            pLayout->s[ix].search = 0;
            WARN_SDK("Unsupported service logo "
                "reference id (%u >= max(%u)) for SID %d",
                lid, IGS_LOGO_MAX, ix);
        }
        else {
            pLayout->s[ix].valid = valid;
            pLayout->s[ix].lid = lid;
            pLayout->s[ix].lseq = lseq;
            pLayout->s[ix].search = search;
        }

        if (bgid >= IGS_BACK_MAX) {
            pLayout->s[ix].valid = 0;
            pLayout->s[ix].bgid = 0;
            pLayout->s[ix].bseq = IGS_SEQ_UNREFERENCED;
            pLayout->s[ix].bsearch = 0;

            WARN_SDK("Unsupported service background "
                "reference id (%u >= max(%u)) for SID %d",
                bgid, IGS_BACK_MAX, ix);
        }
        else {
            pLayout->s[ix].valid = valid;
            pLayout->s[ix].bgid = bgid;
            pLayout->s[ix].bseq = bseq;
            pLayout->s[ix].bsearch = bsearch;
        }
    }

    if (pInput->err != 0) {
        WARN_SDK("Logos file reading failed");
        rc = SXM_E_INVAL;
    }

    return rc;
}

static int data_callback(const SXMFilesInputProps *pProps,
    const SXMFilesInputRecord *pRecord, void *pUserData) {
    IgsCallbackData *pCallData = (IgsCallbackData *)pUserData;
    int rc = SXM_E_INVAL;
    const char *start = sdkfiles_get_file_name_pointer(pProps->pFileName);

    switch (0) {
    default: {
        SXMBitBuff buffer;
        void *pData;
        size_t dataSize;
        IgsFileType ftype = IGS_FILE_TYPE_UNKNOWN;

        if (start == NULL) {
            WARN_SDK("Failed to get file name for file %s", 
                pProps->pFileName);
            break;
        }
        
        if (strcmp(start, IGS_INPUT_FILE_NAME_BKGND) == 0) {
            DEBUG_SDK("Found background information file");
            ftype = IGS_FILE_TYPE_BKGND;
        }
        else if (strcmp(start, IGS_INPUT_FILE_NAME_LOGO) == 0) {
            DEBUG_SDK("Found logo information file");
            ftype = IGS_FILE_TYPE_LOGO;
        }
        else if (strcmp(start, IGS_INPUT_FILE_NAME_CATREF) == 0) {
            DEBUG_SDK("Found catref file");
            ftype = IGS_FILE_TYPE_CATREF;
        }
        else if (strcmp(start, IGS_INPUT_FILE_NAME_SRVREF) == 0) {
            DEBUG_SDK("Found servref file");
            ftype = IGS_FILE_TYPE_SRVREF;
        }
        else if (strcmp(start, IGS_INPUT_FILE_NAME_VERSION_DATA) == 0) {
            ftype = IGS_FILE_TYPE_VERSION;
            /* already processed; silently skipping */
        }
        else {
            DEBUG_SDK("Skipping %s file processing", start);
            rc = SXM_E_OK;
            break;
        }

        rc = sxm_files_input_alloc_and_read(pRecord, &pData, &dataSize);
        if (SXM_E_OK != rc) {
            WARN_SDK("Input file %s read failed (%s)",
                     start, sxm_sdk_format_result(rc));
            break;
        }

        sxm_bitbuff_setup(&buffer, pData,
            (uint)(dataSize - IGS_SIZE_FIELD_CHECKSUM));

        switch (ftype) {
            case IGS_FILE_TYPE_BKGND: {
                rc = doBackground(&buffer, pCallData);
                break;
            }
            case IGS_FILE_TYPE_LOGO: {
                rc = doLogo(&buffer, pCallData);
                break;
            }
            case IGS_FILE_TYPE_CATREF: {
                rc = doCatRef(&buffer, pCallData->pLayout);
                break;
            }
            case IGS_FILE_TYPE_SRVREF: {
                rc = doServRef(&buffer, pCallData->pLayout);
                break;
            }
            default: {
                break;
            }
        }

        sxe_free(pData);
    }
    }

    return rc;
}

static int doVersionRead(const SXMFilesInput *pInput,
    IgsVersionData *pVersionData) {
    int rc = SXM_E_OK;
    SXMBitBuff buffer;
    void *pData;
    size_t tDataSize;

    /* looking for version */
    rc = sxm_files_input_find_alloc_and_read(pInput, IGS_INPUT_FILE_NAME_VERSION_DATA,
        &pData, &tDataSize);
    if (SXM_E_OK != rc) {
        WARN_SDK("Version file not found (%s)", sxm_sdk_format_result(rc));
        return rc;
    }

    DEBUG_SDK("Found version information file");

    sxm_bitbuff_setup(&buffer, (byte*)pData, (uint)tDataSize);
    pVersionData->dataContentVersion = (int)sxm_bitbuff_read_rev(&buffer,
        IGS_SIZE_FIELD_VERSION_CONTENT);
    pVersionData->dataFormatVersion = (int)sxm_bitbuff_read_rev(&buffer,
        IGS_SIZE_FIELD_VERSION_FORMAT);
    if (buffer.err == 0) {
        DEBUG_SDK("Data content version is %u, data format version is %u",
            (uint)pVersionData->dataContentVersion,
            (uint)pVersionData->dataFormatVersion);
    }
    else {
        WARN_SDK("Failed to get data from version file");
        rc = SXM_E_ERROR;
    }

    sxe_free(pData);

    return rc;
}

int igs_build(const SXMFilesInput *pFilesInput, SXMMakePathCallback_t makePath, int version) {
    int rc;
    SXMTFile *tFile = NULL;

    DEBUG_SDK("\n---------- Processing started --------------");
    switch (0) {
    default: {
        Layout *pLayout;
        IgsVersionData dversion;
        IgsCallbackData cdata;
        SXMTFileStat st;

        // Create DB file
        tFile = sxm_tfile_create(
            IGS_FILE_TYPE_TFILE,
            IGS_SERVICE_NAME, 
            IGS_SERVICE_NAME,
            IGS_SERVICE_NAME,
            IGS_TFILE_SCHEMA_VERSION,
            SXM_TFILE_VERSION,
            IGS_TFILE_BLOCK_SIZE,
            IGS_TFILE_NUM_BLOCKS_MAX,
            IGS_TFILE_BLOCK_SIZE,
            makePath, &rc);
        if (NULL == tFile) {
            WARN_SDK("Failed to create DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_start(tFile);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to begin transaction (%s)", sxm_sdk_format_result(rc));
            break;
        }

        pLayout = (Layout*)sxm_tfile_root(tFile);
        if (NULL == pLayout) {
            WARN_SDK("Failed to get root data");
            rc = SXM_E_ERROR;
            break;
        }

        rc = doVersionRead(pFilesInput, &dversion);
        if (SXM_E_OK != rc) {
            PLOG_SDK("Failed to read version (%s)", sxm_sdk_format_result(rc));
            break;
        }

        if (dversion.dataFormatVersion != IGS_DATA_FORMAT_VERSION) {
            PLOG_SDK("Unsupported data format, stopping");
            rc = SXM_E_INVAL;
            break;
        }

        cdata.pInput = pFilesInput;
        cdata.pLayout = pLayout;
        cdata.makePath = makePath;
        cdata.numLogosSaved = 0;
        cdata.numBackgroundsSaved = 0;

        rc = sxm_files_input_enumerate(pFilesInput, "dat", data_callback, &cdata);
        if (SXM_E_OK != rc) {
            PLOG_SDK("Input files enumeration failed (%s). "
                     "%u backgrounds saved. %u logos saved.",
                     sxm_sdk_format_result(rc),
                     cdata.numBackgroundsSaved,
                     cdata.numLogosSaved);
            break;
        }

        DEBUG_SDK("Input files processing complete. "
                  "%u backgrounds saved. %u logos saved.",
                  cdata.numBackgroundsSaved, cdata.numLogosSaved);

        if (version == -1) {
            /* if version is not forced, use content version */
            version = dversion.dataContentVersion;
        }

        rc = sxm_tfile_update_version(tFile, (uint)version);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to update DB version (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_commit(tFile);
        if (SXM_E_OK != rc) {
            WARN_SDK("DB commit failed (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(tFile, &st);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(IGS_SERVICE_NAME, st);

    }}

    if (NULL != tFile) {
        sxm_tfile_close(tFile);
    }

    return rc;
}

#ifdef SDKFILES_STANDALONE_BUILD

void igs_check_tfile(const char *query, SXMMakePathCallback_t makePath) {
    int rc = SXM_E_OK;
    SXMTFile *tFile = NULL;
    uint schema;
    Layout *pLayout;
    IgsRow row;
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
        tFile = sxm_tfile_open_cust(IGS_DB_FILE_TYPE, IGS_SERVICE_NAME, "igs", "rb",
                               IGS_SERVICE_NAME, &schema, makePath, &rc);
        if (NULL == tFile) {
            WARN_SDK("Failed to open DB file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        rc = sxm_tfile_stat(tFile, &st);
        if (SXM_E_OK != rc) {
            WARN_SDK("Failed to gather stat from the t-file (%s)", sxm_sdk_format_result(rc));
            break;
        }

        print_tfile_statistics(IGS_SERVICE_NAME, st);

        if (IGS_TFILE_SCHEMA_VERSION != schema) {
            WARN_SDK("Unsupported schema version %u", schema);
            rc = SXM_E_BAD_DB;
            break;
        }

        pLayout = (Layout*)sxm_tfile_root(tFile);
        if (NULL == pLayout) {
            WARN_SDK("Failed to get root data");
            rc = SXM_E_BAD_DB;
            break;
        }

        for (row.id = 0;
             row.id < IGS_BACK_MAX &&
             (!tql || !sxm_tql_query_table(tql, "bkg"));
             ++row.id)
        {
            row.v.b = pLayout->b[row.id];

            if (tql) {
                rc = sxm_tql_evaluate(tql, &row);
                if (rc != SXM_E_OK) {
                    if (rc == SXM_E_NOENT) {
                        rc = SXM_E_OK;
                    }
                    else {
                        WARN_SDK("Failed to evaluate TQL statement (%d)", rc);
                        break;
                    }
                }
            }
            else {
                if (!row.id) {
                    DEBUG_SDK("BACKGROUND TABLE\n"
                         "ID, Valid, Seq, Rev, Len");
                }
                DEBUG_SDK("%d, %d, %d, %d, %d", row.id, row.v.b.valid,
                          row.v.b.seq, row.v.b.rev, row.v.b.len);
            }
        }

        if (SXM_E_OK != rc) {
            break;
        }

        for (row.id = 0;
             row.id < IGS_CAT_MAX &&
             (!tql || !sxm_tql_query_table(tql, "catref"));
             ++row.id)
        {
            row.v.c = pLayout->c[row.id];

            if (tql) {
                rc = sxm_tql_evaluate(tql, &row);
                if (rc != SXM_E_OK) {
                    if (rc == SXM_E_NOENT) {
                        rc = SXM_E_OK;
                    }
                    else {
                        WARN_SDK("Failed to evaluate TQL statement (%d)", rc);
                        break;
                    }
                }
            }
            else {
                if (!row.id) {
                    DEBUG_SDK("CATREF TABLE\n"
                        "Cat, Valid, Id, Seq, Search");
                }
                DEBUG_SDK("%d, %d, %d, %d, %d", row.id, row.v.c.valid,
                    row.v.c.id, row.v.c.seq, row.v.c.search);
            }
        }

        if (SXM_E_OK != rc) {
            break;
        }

        for (row.id = 0;
             row.id < IGS_LOGO_MAX &&
             (!tql || !sxm_tql_query_table(tql, "logo"));
             ++row.id)
        {
            row.v.l = pLayout->l[row.id];

            if (tql) {
                rc = sxm_tql_evaluate(tql, &row);
                if (rc != SXM_E_OK) {
                    if (rc == SXM_E_NOENT) {
                        rc = SXM_E_OK;
                    }
                    else {
                        WARN_SDK("Failed to evaluate TQL statement (%d)", rc);
                        break;
                    }
                }
            }
            else {
                if (!row.id) {
                    DEBUG_SDK("LOGO TABLE\n"
                        "ID, Valid, Seq, Rev, Len1, Len2");
                }
                DEBUG_SDK("%d, %d, %d, %d, %d, %d", row.id, row.v.l.valid,
                    row.v.l.seq, row.v.l.rev, row.v.l.len1, row.v.l.len2);
            }
        }

        if (SXM_E_OK != rc) {
            break;
        }

        for (row.id = 0;
             row.id < IGS_SID_MAX &&
             (!tql || !sxm_tql_query_table(tql, "stdref"));
             ++row.id)
        {
            row.v.s = pLayout->s[row.id];

            if (tql) {
                rc = sxm_tql_evaluate(tql, &row);
                if (rc != SXM_E_OK) {
                    if (rc == SXM_E_NOENT) {
                        rc = SXM_E_OK;
                    }
                    else {
                        WARN_SDK("Failed to evaluate TQL statement (%d)", rc);
                        break;
                    }
                }
            }
            else {
                if (!row.id) {
                    DEBUG_SDK("SIDREF TABLE\n"
                        "SID, Valid, Lid, BgId, LSeq, BSeq, Search, BSearch");
                }
                DEBUG_SDK("%d, %d, %d, %d, %d, %d, %d, %d", row.id,
                    row.v.s.valid, row.v.s.lid, row.v.s.bgid,
                    row.v.s.lseq, row.v.s.bseq,
                    row.v.s.search, row.v.s.bsearch);
            }
        }
    }}

    if (tFile) {
        sxm_tfile_close(tFile);
    }

    if (tql) {
        sxm_tql_statement_destroy(tql);
        tql = NULL;
    }
}

void igs_check_cfile(SXMMakePathCallback_t makePath) {
    SXMCFile *cfile = sxm_cfile_open_ro(IGS_SERVICE_NAME, IGS_CFILE_NAME,
        makePath);

    if (cfile != NULL) {
        SXMCFileRootBlock root;
        int rc;
        uint schema;
        rc = sxm_cfile_load_root(cfile, &root);
        if (rc == SXM_E_OK) {
            rc = sxm_cfile_check_format(&root, IGS_SERVICE_NAME, &schema);
            if (rc == SXM_E_OK) {
                if (IGS_CFILE_SCHEMA_VERSION == schema) {
                    size_t sizep;
                    char *buffer = (char *)sxe_malloc(IGS_BUFFER_SIZE);

                    DEBUG_SDK("File is valid, schema version %u", schema);
                    if (buffer == NULL)
                    {
                        PLOG_SDK("Cannot allocate buffer for description");
                        sxm_cfile_close(cfile, NULL);
                        return;
                    }

                    sizep = sxm_cfile_describe(&root, IGS_BUFFER_SIZE, buffer);
                    if (sizep <= 0)
                    {
                        PLOG_SDK("Cannot get CFile description");
                        sxe_free(buffer);
                        sxm_cfile_close(cfile, NULL);
                        return;
                    }

                    DEBUG_SDK("%s", buffer);
                    sxe_free(buffer);
                }
                else {
                    PLOG_SDK("Unsupported schema version %u", schema);
                }
            }
            else {
                PLOG_SDK("Wrong file format (%s)", sxm_sdk_format_result(rc));
            }
        }
        else {
            PLOG_SDK("Cannot load root block (%s)", sxm_sdk_format_result(rc));
        }

        sxm_cfile_close(cfile, NULL);
    }
    else {
        PLOG_SDK("Cannot open cfile");
    }

    return;
}
#endif /* #ifdef SDKFILES_STANDALONE_BUILD */
