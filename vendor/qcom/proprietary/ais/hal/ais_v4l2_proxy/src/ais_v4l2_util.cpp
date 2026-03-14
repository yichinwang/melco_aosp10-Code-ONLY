/* ===========================================================================
 * Copyright (c) 2019 Qualcomm Technologies, Inc.
 * All Rights Reserved.
 * Confidential and Proprietary - Qualcomm Technologies, Inc.
 =========================================================================== */
#include <ctype.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <stdbool.h>
#include <unistd.h>
#include <time.h>
#include <errno.h>
#include <pthread.h>
#include <sys/ioctl.h>
#include <linux/videodev2.h>

#include <sys/mman.h>

#include "ais_v4l2_proxy_util.h"

#define KGSL_USER_MEM_TYPE_ION 3

static unsigned int qcarcam_get_stride(qcarcam_color_fmt_t fmt, unsigned int width)
{
    unsigned int stride = 0;
    switch(fmt)
    {
        case QCARCAM_FMT_RGB_888:
            stride = width*3;
            break;
        case QCARCAM_FMT_MIPIRAW_8:
            stride = width;
            break;
        case QCARCAM_FMT_MIPIRAW_10:
            if (0 == (width % 4))
                stride = width*5/4;
            break;
        case QCARCAM_FMT_MIPIRAW_12:
            if (0 == (width % 2))
                stride = width*3/2;
            break;
        case QCARCAM_FMT_UYVY_8:
            return width*2;
        case QCARCAM_FMT_UYVY_10:
            if (0 == (width % 4))
                stride = width*2*5/4;
            break;
        case QCARCAM_FMT_UYVY_12:
            if (0 == (width % 2))
                stride = width*2*3/2;
            break;
        default:
            break;
    }

    return stride;
}

static unsigned int v4l2_get_stride(unsigned int fmt, unsigned int width)
{
    unsigned int stride = width*2;
    switch(fmt)
    {
        case V4L2_PIX_FMT_UYVY:
            stride = width*2;
            break;
        case V4L2_PIX_FMT_NV12:
        case V4L2_PIX_FMT_YUV420:
            //stride = width*3/2;
            stride = width*1.5;
            break;
        case V4L2_PIX_FMT_RGB24:
            stride = width*3;
            break;
        default:
            break;
    }

    return stride;
}

qcarcam_color_fmt_t get_qcarcam_format_from_v4l2(unsigned int fmt)
{
    qcarcam_color_fmt_t q_fmt = QCARCAM_FMT_UYVY_8;
    switch(fmt)
    {
        case V4L2_PIX_FMT_UYVY:
            q_fmt = QCARCAM_FMT_UYVY_8;
            break;
        case V4L2_PIX_FMT_NV12:
        case V4L2_PIX_FMT_YUV420:
            q_fmt = QCARCAM_FMT_UYVY_12;
            break;
        case V4L2_PIX_FMT_RGB24:
            q_fmt = QCARCAM_FMT_RGB_888;
            break;
        default:
            break;
    }

    return q_fmt;
}

static int qcarcam_to_native_color_format(qcarcam_color_fmt_t fmt)
{
    switch(fmt)
    {
        case QCARCAM_FMT_MIPIRAW_8:
        case QCARCAM_FMT_MIPIRAW_10:
        case QCARCAM_FMT_MIPIRAW_12:
        case QCARCAM_FMT_RGB_888:
            return HAL_PIXEL_FORMAT_BGR_888;
        case QCARCAM_FMT_UYVY_8:
        case QCARCAM_FMT_UYVY_10:
        case QCARCAM_FMT_UYVY_12:
            return HAL_PIXEL_FORMAT_NV12_ENCODEABLE;
        case QCARCAM_FMT_YUYV_8:
        case QCARCAM_FMT_YUYV_10:
        case QCARCAM_FMT_YUYV_12:
        default:
            return HAL_PIXEL_FORMAT_CbYCrY_422_I;
            break;
    }
    return 0;
}

static void alloc_graphic_buffers(qcarcam_frame_buffer_t *user_ctxt, qcarcam_buffers_t *buffers)
{
    const int graphicsUsage  = android::GraphicBuffer::USAGE_HW_TEXTURE |
        android::GraphicBuffer::USAGE_SW_WRITE_OFTEN;
    const int nativeBufferFormat = qcarcam_to_native_color_format((qcarcam_color_fmt_t)user_ctxt->format);

    user_ctxt->n_buffers = buffers->n_buffers;
    user_ctxt->buffer_size[0] = buffers->buffers[0].planes[0].width;
    user_ctxt->buffer_size[1] = buffers->buffers[0].planes[0].height;
    user_ctxt->stride = qcarcam_get_stride(buffers->color_fmt, buffers->buffers[0].planes[0].width);

    QCARCAM_DBGMSG("Graphic Buffers %d width = %d height = %d \n",
            user_ctxt->n_buffers, user_ctxt->buffer_size[0], user_ctxt->buffer_size[1]);

    user_ctxt->buffers = (ais_buffer_t*)calloc(user_ctxt->n_buffers, sizeof(*user_ctxt->buffers));
    user_ctxt->pbuf = (void**)calloc(user_ctxt->n_buffers, sizeof(void*));
    user_ctxt->gfx_bufs = (sp<GraphicBuffer>*)calloc(user_ctxt->n_buffers, sizeof(sp<GraphicBuffer>));

    if(NULL == user_ctxt->buffers)
    {
        QCARCAM_ERRORMSG("Value of user_ctxt->buffers is NULL");
        return;
    }

    if(NULL == user_ctxt->pbuf)
    {
        QCARCAM_ERRORMSG("Value of user_ctxt->pbuf is NULL");
        return;
    }

    if(NULL == user_ctxt->gfx_bufs)
    {
        QCARCAM_ERRORMSG("Value of user_ctxt->gfx_bufs is NULL");
        return;
    }


    for (int i=0; i<user_ctxt->n_buffers; i++)
    {
        buffers->buffers[i].planes[0].stride = qcarcam_get_stride(buffers->color_fmt, buffers->buffers[i].planes[0].width);
        buffers->buffers[i].planes[0].size = buffers->buffers[i].planes[0].height * buffers->buffers[i].planes[0].stride;

        QCARCAM_DBGMSG("%dx%d %d %d", buffers->buffers[i].planes[0].width, buffers->buffers[i].planes[0].height, buffers->buffers[i].planes[0].stride, buffers->buffers[i].planes[0].size);

        user_ctxt->gfx_bufs[i] = new GraphicBuffer(buffers->buffers[i].planes[0].width,
                buffers->buffers[i].planes[0].height,
                nativeBufferFormat,
                graphicsUsage);

        struct private_handle_t * private_hndl = (struct private_handle_t *)(user_ctxt->gfx_bufs[i]->getNativeBuffer()->handle);
        QCARCAM_DBGMSG("%d %p\n",i, private_hndl);
        buffers->buffers[i].planes[0].p_buf = (void*)(uintptr_t)(private_hndl->fd);

        if (user_ctxt->pbuf)
        {
            user_ctxt->pbuf[i] = buffers->buffers[i].planes[0].p_buf;
        }

        if (user_ctxt->buffers)
        {
            user_ctxt->buffers[i].fd = private_hndl->fd;
        }

        user_ctxt->buffers[i].is_dequeud = 1;
        user_ctxt->buffers[i].size = buffers->buffers[i].planes[0].size;

        user_ctxt->buffers[i].ptr =
            mmap(NULL, user_ctxt->buffers[i].size,
                    PROT_READ | PROT_WRITE, MAP_SHARED,
                    user_ctxt->buffers[i].fd, 0);
    }
}


///////////////////////////////////////////////////////////////////////////////
/// qcarcam_init_gfx_buffers
///
/// @brief Initialize window for display
///
/// @param ctxt             Pointer to display context
/// @param user_ctxt        Pointer to structure containing window parameters
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t qcarcam_init_gfx_buffers(qcarcam_frame_buffer_t **user_ctxt, qcarcam_buffers_t *buffers)
{
    *user_ctxt = (qcarcam_frame_buffer_t*)calloc(1, sizeof(struct qcarcam_frame_buffer_t));
    if (!*user_ctxt)
    {
        return QCARCAM_RET_NOMEM;
    }
    alloc_graphic_buffers(*user_ctxt, buffers);

    return QCARCAM_RET_OK;
}

void ConvertUyvyToYuv420P1(uint8_t* destFrame, uint8_t* srcFrame, int width, int height)
{

    uint8_t* pyFrame = destFrame;
    uint8_t* pvFrame = pyFrame + width*height;
    uint8_t* puFrame = pvFrame+1;
    int uvOffset = width * 2 * sizeof(uint8_t);
    int i,j;

    for(i=0; i<height; i++)
    {
        for(j=0;j<width;j+=2)
        {
            uint16_t calc;
            if ((i&1) == 0)
            {
                calc = *srcFrame;
                calc += *(srcFrame + uvOffset);
                calc /= 2;
                *puFrame = (uint8_t) calc;
                puFrame+=2;
            }
            srcFrame++;
            *pyFrame++ = *srcFrame++;

            if ((i&1) == 0)
            {
                calc = *srcFrame;
                calc += *(srcFrame + uvOffset);
                calc /= 2;
                *pvFrame = (uint8_t) calc;
                pvFrame+=2;

            }
            srcFrame++;
            *pyFrame++ = *srcFrame++;
        }
    }
}

///////////////////////////////////////////////////////////////////////////////
/// post_gfx_buffer_to_v4l2node
///
/// @brief Send frame to v4l2node
///
/// @param v4l2sink         v4l2node where data will be dumped
/// @param user_ctxt        Pointer to structure containing window parameters
/// @param idx              Frame ID number
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t post_gfx_buffer_to_v4l2node(unsigned int v4l2sink, qcarcam_frame_buffer_t *user_ctxt, unsigned int idx, qcarcam_v4l2_param_t *ctxt)
{
    /* write into v4l2loopback node */
    {
        size_t numBytesWritten = 0;
        size_t numByteToWrite = 0;
        unsigned char *pBuf = 0;
        unsigned int v4l2_stride = -1;

        v4l2_stride = v4l2_get_stride(ctxt->pixformat, ctxt->width);
        QCARCAM_DBGMSG("Posting %d buffer to v4l2node, width=%d, height=%d, format=%d, stride=%d\n", idx, ctxt->width, ctxt->height, ctxt->pixformat, v4l2_stride);

        if (!user_ctxt->buffers[idx].ptr)
        {
            QCARCAM_ERRORMSG("buffer is not mapped");
            return QCARCAM_RET_FAILED;
        }

        pBuf = (unsigned char *)user_ctxt->buffers[idx].ptr;

        numByteToWrite = v4l2_stride * ctxt->height;

        numBytesWritten = write(v4l2sink, pBuf, numByteToWrite);

        if (numBytesWritten != numByteToWrite)
        {
            QCARCAM_ERRORMSG("Error::Written only %d bytes \n", numBytesWritten);
        }
    }
    return QCARCAM_RET_OK;
}

///////////////////////////////////////////////////////////////////////////////
/// qcarcam_dump_frame_buffer
///
/// @brief Dump frame to a file
///
/// @param ctxt             Pointer to display context
/// @param user_ctxt        Pointer to structure containing window parameters
/// @param idx              Frame ID number
/// @param filename         Char pointer to file name to be dumped
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t qcarcam_dump_frame_buffer(qcarcam_frame_buffer_t *user_ctxt, unsigned int idx, const char *filename)
{
    FILE *fp;
    size_t numBytesWritten = 0;
    size_t numByteToWrite = 0;
    unsigned char *pBuf = 0;

    if (!user_ctxt->buffers[idx].ptr)
    {
        QCARCAM_ERRORMSG("buffer is not mapped");
        return QCARCAM_RET_FAILED;
    }

    fp = fopen(filename, "w+");
    QCARCAM_ERRORMSG("dumping qcarcam frame %s numbytes %d", filename,
            user_ctxt->buffers[idx].size);

    if (0 != fp)
    {
        pBuf = (unsigned char *)user_ctxt->buffers[idx].ptr;
        numByteToWrite = user_ctxt->buffers[idx].size;

        numBytesWritten = fwrite(pBuf, 1, numByteToWrite, fp);

        if (numBytesWritten != numByteToWrite)
        {
            QCARCAM_ERRORMSG("error no data written to file");
        }
        fclose(fp);
    }
    else
    {
        QCARCAM_ERRORMSG("failed to open file");
        return QCARCAM_RET_FAILED;
    }

    return QCARCAM_RET_OK;
}

///////////////////////////////////////////////////////////////////////////////
/// qcarcam_deinit_gfx_buffers
///
/// @brief Destroy window
///
/// @param ctxt             Pointer to display context
/// @param user_ctxt        Pointer to structure containing window parameters
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t qcarcam_deinit_gfx_buffers(qcarcam_frame_buffer_t *user_ctxt)
{

    int i = 0;

    for (i=0; i<user_ctxt->n_buffers; i++)
    {
        if (user_ctxt->buffers[i].ptr)
        {
            munmap(user_ctxt->buffers[i].ptr,
                    user_ctxt->buffers[i].size);
        }
    }

    if (user_ctxt->buffers)
    {
        free(user_ctxt->buffers);
    }

    if (user_ctxt->pbuf)
    {
        free(user_ctxt->pbuf);
    }

    if (user_ctxt->gfx_bufs)
    {
        free(user_ctxt->gfx_bufs);
    }

    // Deinit window/surface if any
    free(user_ctxt);

    return QCARCAM_RET_OK;
}

///////////////////////////////////////////////////////////////////////////////
/// create_c2d_surface
///
/// @brief Create a C2D surface
///
/// @param ctxt             Pointer to display context
/// @param user_ctxt        Pointer to structure containing window parameters
/// @param idx              Frame ID number
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t create_c2d_surface(qcarcam_frame_buffer_t *user_ctxt, unsigned int idx)
{
#ifndef C2D_DISABLED
    void *gpuaddr = NULL;
    int stride = qcarcam_get_stride((qcarcam_color_fmt_t)user_ctxt->format, user_ctxt->buffer_size[0]);
    int length = stride * user_ctxt->buffer_size[1];
    length = (length + 4096 - 1) & ~(4096 - 1);
    if (QCARCAM_FMT_UYVY_8 == user_ctxt->format)
    {

        C2D_STATUS c2d_status;
        C2D_YUV_SURFACE_DEF c2d_yuv_surface_def;
        c2d_yuv_surface_def.format = C2D_COLOR_FORMAT_422_UYVY;
        c2d_yuv_surface_def.width = user_ctxt->buffer_size[0];
        c2d_yuv_surface_def.height = user_ctxt->buffer_size[1];
        c2d_yuv_surface_def.stride0 = stride;
        c2d_yuv_surface_def.plane0 = user_ctxt->buffers[idx].ptr;
        c2d_status = c2dMapAddr((int)(uintptr_t)user_ctxt->pbuf[idx], user_ctxt->buffers[idx].ptr, length, 0, KGSL_USER_MEM_TYPE_ION, &gpuaddr);
        c2d_yuv_surface_def.phys0 = gpuaddr;
        C2D_SURFACE_TYPE surface_type = (C2D_SURFACE_TYPE)(C2D_SURFACE_YUV_HOST | C2D_SURFACE_WITH_PHYS);
        c2d_status = c2dCreateSurface(&user_ctxt->buffers[idx].c2d_surface_id,
                                      C2D_SOURCE | C2D_TARGET,
                                      surface_type,
                                      &c2d_yuv_surface_def);
        if (c2d_status != C2D_STATUS_OK)
        {
            QCARCAM_ERRORMSG("c2dCreateSurface %d buf %d failed %d", 0, idx, c2d_status);
            return QCARCAM_RET_FAILED;
        }
    }
    else
    {
        C2D_STATUS c2d_status;
        C2D_RGB_SURFACE_DEF c2d_rgb_surface_def;
        c2d_rgb_surface_def.format = C2D_COLOR_FORMAT_565_RGB;
        c2d_rgb_surface_def.width = user_ctxt->buffer_size[0];
        c2d_rgb_surface_def.height = user_ctxt->buffer_size[1];
        c2d_rgb_surface_def.stride = user_ctxt->stride;
        c2d_rgb_surface_def.buffer = user_ctxt->buffers[idx].ptr;
        c2d_status = c2dMapAddr((int)(uintptr_t)user_ctxt->pbuf[idx], user_ctxt->buffers[idx].ptr, length, 0, KGSL_USER_MEM_TYPE_ION, &gpuaddr);
        c2d_rgb_surface_def.phys = gpuaddr;
        C2D_SURFACE_TYPE surface_type = (C2D_SURFACE_TYPE)(C2D_SURFACE_RGB_HOST | C2D_SURFACE_WITH_PHYS);
        c2d_status = c2dCreateSurface(&user_ctxt->buffers[idx].c2d_surface_id,
                                      C2D_SOURCE | C2D_TARGET,
                                      surface_type,
                                      &c2d_rgb_surface_def);

        if (c2d_status != C2D_STATUS_OK)
        {
            QCARCAM_ERRORMSG("c2dCreateSurface %d buf %d failed %d", 0, idx, c2d_status);
            return QCARCAM_RET_FAILED;
        }
    }
#endif
    return QCARCAM_RET_OK;
}

///////////////////////////////////////////////////////////////////////////////
/// get_c2d_surface_id
///
/// @brief Get the ID from a C2D surface
///
/// @param ctxt             Pointer to display context
/// @param user_ctxt        Pointer to structure containing window parameters
/// @param idx              Frame ID number
/// @param surface_id       Pointer to C2D sruface ID number
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t get_c2d_surface_id(qcarcam_frame_buffer_t *user_ctxt, unsigned int idx, unsigned int *surface_id)
{
    if (!surface_id)
        return QCARCAM_RET_BADPARAM;

    *surface_id = user_ctxt->buffers[idx].c2d_surface_id;

    return QCARCAM_RET_OK;
}

qcarcam_ret_t qcarcam_init_v4l2device(qcarcam_v4l2_param_t *v4l2_params)
{
    struct v4l2_format v;
    int t;
    int vidsendsiz;
    unsigned int stride;

    if (!v4l2_params)
    {
        QCARCAM_ERRORMSG("Invalid argument");
        return QCARCAM_RET_FAILED;
    }

    QCARCAM_DBGMSG("v4l2_params->v4l2_node - %s ", v4l2_params->v4l2_node);
    QCARCAM_DBGMSG("v4l2_params->pixformat - %d V4L2_PIX_FMT_UYVY = %d ", v4l2_params->pixformat, V4L2_PIX_FMT_UYVY);
    QCARCAM_DBGMSG("v4l2_params->width - %d ", v4l2_params->width);
    QCARCAM_DBGMSG("v4l2_params->height - %d\n", v4l2_params->height);

    v4l2_params->v4l2sink = open(v4l2_params->v4l2_node, O_WRONLY);
    if (v4l2_params->v4l2sink < 0) {
        QCARCAM_ERRORMSG("Failed to open v4l2sink device. (%s)\n", strerror(errno));
        return QCARCAM_RET_NOMEM;
    }
    // setup video for proper format
    v.type = V4L2_BUF_TYPE_VIDEO_OUTPUT;
    t = ioctl(v4l2_params->v4l2sink, VIDIOC_G_FMT, &v);
    if( t < 0 ) {
        QCARCAM_ERRORMSG("Error in VIDIOC_G_FMT");
        return QCARCAM_RET_NOMEM;
    }
    v.fmt.pix.width = v4l2_params->width;
    v.fmt.pix.height = v4l2_params->height;
    v.fmt.pix.pixelformat = v4l2_params->pixformat;
    stride = v4l2_get_stride(v4l2_params->pixformat, v4l2_params->width);
    v.fmt.pix.sizeimage = v4l2_params->height * stride;
    v4l2_params->yuv420_buf = (unsigned char*)malloc(stride * v4l2_params->height);
    if(NULL == v4l2_params->yuv420_buf)
    {
        QCARCAM_ERRORMSG("Buffer allocation failed");
        return QCARCAM_RET_FAILED;
    }
    t = ioctl(v4l2_params->v4l2sink, VIDIOC_S_FMT, &v);
    if( t < 0 ) {
        QCARCAM_ERRORMSG("VIDIOC_S_FMT failed for format %d", v.fmt.pix.pixelformat);
        return QCARCAM_RET_NOMEM;
    }

    return QCARCAM_RET_OK;
}

void qcarcam_fill_dummy_data_to_v4l2node(qcarcam_v4l2_param_t *v4l2_params)
{
    FILE *fp = NULL;
    int stride = v4l2_get_stride(v4l2_params->pixformat, v4l2_params->width);
    int vidsendsiz = 1280 * 720 *1.5;//stride * v4l2_params->height;
    static char *vidsendbuf = NULL;
    size_t numBytesWritten = 0;
    size_t numByteToWrite = 0;
    unsigned char *pBuf = 0;
    vidsendbuf = (char *)malloc( vidsendsiz );
    if (vidsendbuf != NULL)
    {
        memset(vidsendbuf, 0xff, vidsendsiz);

        /* write into v4l2loopback node */

        numByteToWrite = vidsendsiz;

        numBytesWritten = write(v4l2_params->v4l2sink, vidsendbuf, numByteToWrite);

        if (numBytesWritten != numByteToWrite)
        {
            QCARCAM_ERRORMSG("Error::Written only %d bytes \n", numBytesWritten);
        }
        free(vidsendbuf);
    }
}
