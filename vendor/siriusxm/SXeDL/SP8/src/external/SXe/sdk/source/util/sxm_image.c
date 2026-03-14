/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
*
* \file sxm_image.c
* \author Alexander Pylchagin
* \date 7/03/2017
* \brief Implementation of SXe image interface.
*
********************************************************************************/

#define DEBUG_TAG "image"

#include "sxm_build.h"
#include <util/sxm_image_internal.h>
#include <util/sxm_common_internal.h>
#include <util/sxm_noname_internal.h>

enum {
    /** \name PNG Header related values
     * @{ */
    SXM_PNG_FILE_SIZE_MIN       = 56,
    SXM_PNG_HDR_SIZE_MAX        = SXM_PNG_FILE_SIZE_MIN,
    SXM_PNG_SIGNATURE_SIZE      = 8,
    SXM_PNG_IHDR_OFFSET         = 12,
    SXM_PNG_IHDR_MARKER_SIZE    = 4,
    SXM_PNG_WIDTH_OFFSET        = 16,
    SXM_PNG_HEIGHT_OFFSET       = 20,
    SXM_PNG_BITDEPTH_OFFSET     = 24,
    SXM_PNG_COLORTYPE_OFFSET    = 25,
    SXM_PNG_INTERLACE_OFFSET    = 28,
    /* @} */
    /** \name JPEG Header related values
     * @{ */
    SXM_JPG_FILE_SIZE_MIN         = 256,
    SXM_JPG_HDR_SIZE_MAX          = 2512,
    SXM_JPG_SEGMENT_MARKER_PREFIX = 0xFF,
    SXM_JPG_SOI_MARKER_VALUE      = 0xD8,
    SXM_JPG_SOI_SEGMENT_SIZE      = 2,
    SXM_JPG_SOF0_MARKER_VALUE     = 0xC0,
    SXM_JPG_SOF0_SEGMENT_SIZE     = 13,
    SXM_JPG_SOF0_HEIGHT_OFFSET    = 5,
    SXM_JPG_SOF0_WIDTH_OFFSET     = 7,
    /* @} */
    /** \name SVG related values
     * @{ */
    SXM_SVG_FILE_SIZE_MIN       = 32,
    SXM_SVG_HDR_SIZE_MAX        = SXM_SVG_FILE_SIZE_MIN,
    /* @} */
    /** \name SVGZ related values
     *  The SVGZ format is the GZIP
     * \sa https://en.wikipedia.org/wiki/Scalable_Vector_Graphics
     * \sa https://en.wikipedia.org/wiki/Gzip
     * @{ */
    SXM_SVGZ_FILE_SIZE_MIN      = 10, /* a.k.a. gzip header */
    SXM_SVGZ_HDR_SIZE_MAX       = SXM_SVGZ_FILE_SIZE_MIN,
    SXM_SVGZ_HDR                = 0x8b1f, /* gzip header */
    /* @} */
    /** \name WEBP related values
     * \sa https://developers.google.com/speed/webp/docs/riff_container
     */
    SXM_WEBP_FILE_SIZE_MIN      = 12, /* assume the webp header */
    SXM_WEBP_HDR_SIZE_MAX       = SXM_WEBP_FILE_SIZE_MIN,
    SXM_WEBP_HDR_WEBP_OFFSET    = 8,
    /** @} */
    /** \name Generic
     * @{ */
    SXM_IMG_SIGNATURE_SIZE_MIN  = 4U,
    /* @} */
};

static const byte pngSignature[] = { 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A };
static const char pngIHDRChunkMarker[] = "IHDR";
static const char svgMarker[] = "<svg";
static const char svgXmlMarker[] = "<?xml";
static const char webpMarkerRiff[] = "RIFF";
static const char webpMarkerWebp[] = "WEBP";

/***************************************************************************//**
 * This function retrieves properties of supported image formats from image data.
 *
 * \param[in] pImageFileData    Image data pointer
 * \param[in] imageDataSize     Image data size in bytes
 * \param[out] pImageFileProps  A pointer to the SXMImageProps object that is
 *                              populated with the image properties.
 *
 * \retval SXM_E_OK          Success
 * \retval SXM_E_UNSUPPORTED The image format is not recognized
 * \retval SXM_E_INVAL       The image data is not properly coded
 *
 ******************************************************************************/
SXMResultCode sxm_image_data_props(const byte *pImageData,
                                   size_t imageDataSize,
                                   SXMImageProps *pImageFileProps) {
    SXMResultCode rc = SXM_E_OK;

    memset(pImageFileProps, 0, sizeof(SXMImageProps));

    /* Check JPEG Start Of Image (SOI) segment marker */
    if ((imageDataSize >= SXM_JPG_FILE_SIZE_MIN) &&
        (SXM_JPG_SEGMENT_MARKER_PREFIX == pImageData[0]) &&
             (SXM_JPG_SOI_MARKER_VALUE == pImageData[1])) {

        pImageFileProps->format = SXM_IMAGE_JPEG;

        imageDataSize -= SXM_JPG_SOI_SEGMENT_SIZE;
        pImageData += SXM_JPG_SOI_SEGMENT_SIZE;

        /* Find SOF0 segment start */
        while (imageDataSize > 0) {

            if ((SXM_JPG_SEGMENT_MARKER_PREFIX == pImageData[0]) &&
                    (SXM_JPG_SOF0_MARKER_VALUE == pImageData[1])) {
                break;
            }

            --imageDataSize;
            ++pImageData;
        }

        if (imageDataSize > SXM_JPG_SOF0_SEGMENT_SIZE) {

            /* Read image size (2x2 bytes) */
            pImageFileProps->width = (uint)x2(pImageData, SXM_JPG_SOF0_WIDTH_OFFSET);
            pImageFileProps->height = (uint)x2(pImageData, SXM_JPG_SOF0_HEIGHT_OFFSET);
        }
        else {
            rc = SXM_E_INVAL;
        }
    }
    /* Check PNG file signature */
    else if ((imageDataSize >= SXM_PNG_FILE_SIZE_MIN) &&
             (0 == memcmp(pngSignature, pImageData, SXM_PNG_SIGNATURE_SIZE))) {

        /* Check for IHDR chunk marker */
        if (0 == memcmp(pngIHDRChunkMarker,
                        &pImageData[SXM_PNG_IHDR_OFFSET],
                        SXM_PNG_IHDR_MARKER_SIZE)) {

            pImageFileProps->format = SXM_IMAGE_PNG;

            /* Read header data */
            pImageFileProps->width = x4(pImageData, SXM_PNG_WIDTH_OFFSET);
            pImageFileProps->height = x4(pImageData, SXM_PNG_HEIGHT_OFFSET);
            pImageFileProps->ext.png.bitDepth = pImageData[SXM_PNG_BITDEPTH_OFFSET];
            pImageFileProps->ext.png.colorType = pImageData[SXM_PNG_COLORTYPE_OFFSET];
            pImageFileProps->ext.png.interlace = pImageData[SXM_PNG_INTERLACE_OFFSET];
        }
        else {
            rc = SXM_E_INVAL;
        }
    }
    /* Check SVGZ file signature */
    else if ((imageDataSize >= SXM_SVGZ_FILE_SIZE_MIN) &&
             ( pImageData[0]        == (SXM_SVGZ_HDR & 0x000000FF)) &&
             ((pImageData[1] <<  8) == (SXM_SVGZ_HDR & 0x0000FF00)))
    {
        pImageFileProps->format = SXM_IMAGE_SVGZ;
    }
    /* Check WEBP file signature */
    else if ((imageDataSize >= SXM_WEBP_FILE_SIZE_MIN) &&
             (memcmp(&pImageData[0], &webpMarkerRiff[0], sizeof(webpMarkerRiff) - 1U) == 0) &&
             (memcmp(&pImageData[SXM_WEBP_HDR_WEBP_OFFSET], &webpMarkerWebp[0], sizeof(webpMarkerWebp) - 1U) == 0))
    {
        pImageFileProps->format = SXM_IMAGE_WEBP;
    }
    /* Check SVG file signature */
    else if ((imageDataSize >= SXM_SVG_FILE_SIZE_MIN) &&
             ((0 == memcmp(svgMarker, pImageData, sizeof(svgMarker) - 1U)) ||
              (0 == memcmp(svgXmlMarker, pImageData, sizeof(svgXmlMarker) - 1U))))
    {
        pImageFileProps->format = SXM_IMAGE_SVG;
    }
    else {
        rc = SXM_E_UNSUPPORTED;
    }

    return rc;
}

/***************************************************************************//**
 * This function retrieves properties of supported image formats from image file.
 *
 * \param[in] pFile             Image file handle
 * \param[out] pImageFileProps  A pointer to the SXMImageProps object that is
 *                              populated with the image properties.
 *
 * \retval SXM_E_OK          Success
 * \retval SXM_E_UNSUPPORTED The image format is not recognized
 * \retval SXM_E_INVAL       The image data is not properly coded
 * \retval SXM_E_NOMEM       Memory allocation failed
 * \retval  SXM_E_PIPE       File reading failed
 *
 ******************************************************************************/
SXMResultCode sxm_image_file_props(SXM_FILE *pFile, SXMImageProps *pImageFileProps)
{
    SXMResultCode rc = SXM_E_OK;
    const long pos = sxm_ftell(pFile); /* stash the current file position */

    /* Make sure the reading is done from the beginning */
    if (sxm_fseek(pFile, 0, SXM_FILE_SEEK_SET) != 0) {
        return SXM_E_PIPE;
    }

    while (SXM_E_OK == rc) {

        size_t readSize;
        size_t headerDataSize = 0;
        byte signature[SXM_IMG_SIGNATURE_SIZE_MIN];
        byte *pHeaderData = &signature[0];

        /* Check 4 signature bytes first */
        readSize = sxm_fread(pHeaderData, 1U, SXM_IMG_SIGNATURE_SIZE_MIN, pFile);
        if (readSize < SXM_IMG_SIGNATURE_SIZE_MIN) {
            rc = SXM_E_PIPE;
            break;
        }

        if ((SXM_JPG_SEGMENT_MARKER_PREFIX == pHeaderData[0]) &&
                 (SXM_JPG_SOI_MARKER_VALUE == pHeaderData[1])) {
            headerDataSize = SXM_JPG_HDR_SIZE_MAX;
        }
        else if (0 == memcmp(&pngSignature[0], pHeaderData, SXM_IMG_SIGNATURE_SIZE_MIN)) {
            headerDataSize = SXM_PNG_HDR_SIZE_MAX;
        }
        else if ( (pHeaderData[0]       == (SXM_SVGZ_HDR & 0x00FFU)) &&
                 ((pHeaderData[1] << 8) == (SXM_SVGZ_HDR & 0xFF00U))) {
            headerDataSize = SXM_SVGZ_HDR_SIZE_MAX;
        }
        else if (0 == memcmp(&webpMarkerRiff[0], pHeaderData, SXM_IMG_SIGNATURE_SIZE_MIN)) {
            headerDataSize = SXM_WEBP_HDR_SIZE_MAX;
        }
        else if ((0 == memcmp(&svgMarker[0], pHeaderData, SXM_IMG_SIGNATURE_SIZE_MIN)) ||
                 (0 == memcmp(&svgXmlMarker[0], pHeaderData, SXM_IMG_SIGNATURE_SIZE_MIN)))
        {
            headerDataSize = SXM_SVG_HDR_SIZE_MAX;
        }
        else {
            rc = SXM_E_UNSUPPORTED;
            break;
        }

        pHeaderData = (byte*)sxe_malloc(headerDataSize);
        if (NULL == pHeaderData) {
            rc = SXM_E_NOMEM;
            break;
        }

        /* Copy signature */
        memcpy(pHeaderData, &signature[0], SXM_IMG_SIGNATURE_SIZE_MIN);

        /* Read the rest of header data */
        readSize = sxm_fread(&pHeaderData[SXM_IMG_SIGNATURE_SIZE_MIN], 1U,
                        headerDataSize - SXM_IMG_SIGNATURE_SIZE_MIN, pFile);

        rc = sxm_image_data_props(pHeaderData,
                                  readSize + SXM_IMG_SIGNATURE_SIZE_MIN,
                                  pImageFileProps);

        sxe_free(pHeaderData);

        break;
    }

    /* Restore the initial file position */
    (void)sxm_fseek(pFile, pos, SXM_FILE_SEEK_SET);
    return rc;
}

/***************************************************************************//**
 * This function provides the file path to the image in accordance with the
 * passed descriptor.
 *
 * \param[in] img   image descriptor.
 * \param[out] path address to the pre-allocated memory where to put the path
 * \param[in] size  the size in bytes of the memory addressed by \p path
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_FAULT NULL parameter(s) provided
 * \retval SXM_E_INVAL Invalid argument
 * \retval SXM_E_NOENT The image is absent
 * \retval SXM_E_NOMEM Not enough memory to generate the path
 ******************************************************************************/
int sxm_image_path(const SXMImage *img, char *path, size_t size) {
    SXMResultCode rc;
    if ((img == NULL) || (path == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if ((size == 0U) ||
             (img->desc.module[0] == '\0') || (img->desc.file[0] == '\0'))
    {
        rc = SXM_E_INVAL;
    }
    else {
        const char *res = sxm_file_make_path(img->desc.type,
                                             &img->desc.module[0],
                                             &img->desc.file[0], path, size);
        if (res != path) {
            rc = SXM_E_NOMEM;
        }
        else {
            /* check that file is accessible, in order to save CPU time there is
             * no need in calling some SXe api to check file existence since it
             * may cause additional make-path execution.
             */
            SXM_FILE *pFile = sxm_fopen(res, "rb");
            if (pFile != NULL) {
                sxm_fclose(pFile);
                rc = SXM_E_OK;
            }
            else {
                rc = SXM_E_NOENT;
            }
        }
    }
    return rc;
}

/***************************************************************************//**
 * This function provides the image's content in accordance with the passed
 * descriptor.
 *
 * \param[in] img   image descriptor.
 * \param[out] pData address to the pre-allocated memory where to put the image
 * \param[in] size  the size in bytes of the memory addressed by \p path
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_INVAL The image description doesn't match to the real file,
 *                     but content has been loaded and can be used if needed.
 * \retval SXM_E_FAULT NULL parameter(s) provided
 * \retval SXM_E_INVAL Invalid argument
 * \retval SXM_E_NOENT The image is absent
 ******************************************************************************/
int sxm_image_content(const SXMImage *img, void *pData, size_t size) {
    SXMResultCode rc;
    if ((img == NULL) || (pData == NULL) || (size == 0U)) {
        rc = SXM_E_FAULT;
    }
    else if ((img->desc.module[0] == '\0') || (img->desc.file[0] == '\0')) {
        rc = SXM_E_INVAL;
    }
    else {
        int ioRc;
        size_t outSize = 0U;
        /* load files content via common API */
        ioRc = sxm_file_load_type(img->desc.type, &img->desc.module[0],
                                  &img->desc.file[0], pData, size, &outSize);
        if (ioRc != 0) {
            rc = SXM_E_NOENT;
        }
        /* Seems like the image is incorrect */
        else if (outSize != img->size) {
            rc = SXM_E_INVAL;
        }
        else {
            rc = SXM_E_OK;
        }
    }
    return rc;
}

/***************************************************************************//**
 * This function retrieves the file size in accordance with the passed descriptor
 *
 * \param[in] img   image descriptor to be initialized
 * \param[out] size   the file's size in case of success
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_NOENT The image is absent
 ******************************************************************************/
SXMResultCode sxm_image_size(const SXMImage *img, size_t *size)
{   
    SXMResultCode rc;
    size_t outSize;
    if (sxm_file_size(img->desc.type, &img->desc.module[0], &img->desc.file[0], &outSize) == -1) {
        *size = 0U;
        rc = SXM_E_NOENT;
    }
    else {
        *size = outSize;
        rc = SXM_E_OK;
    }
    return rc;
}

/***************************************************************************//**
 * This function initializes the image's description in accordance with the passed
 * parameters.
 *
 * \param[out] img   image descriptor to be initialized
 * \param[in] type   file type
 * \param[in] module the name of the module requesting the file
 * \param[in] file   the name of the file, relative to the module name;
 *                   can be NULL to leave the value as-is
 * \param[in] size   the file's size, \p -1 in case if the caller wishes to retrieve it
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_INVAL Invalid argument
 * \retval SXM_E_NOENT The image is absent
 ******************************************************************************/
int sxm_image_init(SXMImage *img, char type, const char *module, const char *file, size_t size)
{
    SXMResultCode rc = SXM_E_OK;
    img->size = 0U;
    img->desc.type = type;
    strncpy(&img->desc.module[0], module, sizeof(img->desc.module) - 1);
    if (&img->desc.file[0] != file) {
        if (file != NULL) {
            strncpy(&img->desc.file[0], file, sizeof(img->desc.file) - 1);
        }
        /* at this point the file name must not be empty */
        if (img->desc.file[0] == '\0') {
            rc = SXM_E_INVAL;
        }
    }
    /* request the image size if the size has not been provided */
    if ((rc == SXM_E_OK) && (size == SXM_IMAGE_UNKNOWN_SIZE)) {
        rc = sxm_image_size(img, &size);
    }
    if (rc == SXM_E_OK) {
        img->size = size;
    }
    return rc;
}

/***************************************************************************//**
 * This function saves the image's content to the file which is described by
 * the image instance.
 *
 * \param[in] img    valid image descriptor
 * \param[in] pData  image's content which has at least SXMImage::size available bytes
 *                   taken from the \p img instance
 *
 * \retval SXM_E_OK Success
 * \retval SXM_E_PIPE Failed to perform I/O operations
 * \retval SXM_E_INVAL Invalid argument
 * \retval SXM_E_NOENT The image is absent
 ******************************************************************************/
int sxm_image_save(const SXMImage *img, const void *pData) {
    SXMResultCode rc;
    if ((img == NULL) || (pData == NULL)) {
        rc = SXM_E_FAULT;
    }
    else if ((img->desc.module[0] == '\0') || (img->desc.file[0] == '\0') || (img->size == 0U)) {
        rc = SXM_E_INVAL;
    }
    else {
        /* open the file for writing */
        SXM_FILE *pFile = sxm_file_open(img->desc.type, &img->desc.module[0], &img->desc.file[0], "wb");
        if (pFile != NULL) {
            /* try to write whole content */
            if (sxm_fwrite(pData, img->size, 1U, pFile) != 1U) {
                rc = SXM_E_PIPE;
            }
            else {
                rc = SXM_E_OK;
            }
            sxm_fclose(pFile);
            if (rc != SXM_E_OK) {
                /* remove file if the write has failed */
                sxm_file_remove(img->desc.type, &img->desc.module[0], &img->desc.file[0]);
            }
        }
        else {
            rc = SXM_E_PIPE;
        }
    }
    return rc;
}
