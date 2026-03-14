/* ===========================================================================
 * Copyright (c) 2017-2020 Qualcomm Technologies, Inc.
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

#include <sys/mman.h>

#ifdef TESTUTIL_VENDOR_LIB
#include <binder/ProcessState.h>
#endif

#include "test_util.h"
#include "test_util_la.h"

//QCarCam require minimum 16byte alignment
#define STRIDE_ALIGN 16

#define KGSL_USER_MEM_TYPE_ION 3

/*For now force to use HAL_PIXEL_FORMAT_YCRCB_420_SP */
//#define USE_NV12_HEIGHT_ALIGNED

typedef enum
{
    TEST_UTIL_PATTERN_BLACK = 0
}test_util_pattern_t;


static qcarcam_ret_t get_display_info(test_util_ctxt_t *ctxt)
{
    int err = 0;
    // Get main display parameters.
#ifdef ANDROID_P_AOSP
    sp <IBinder> displayToken = SurfaceComposerClient::getBuiltInDisplay(
            ISurfaceComposer::eDisplayIdMain);
#else //ANDROID_Q_AOSP or above
    sp<IBinder> displayToken = SurfaceComposerClient::getInternalDisplayToken();
#endif
    if (displayToken == nullptr) {
        QCARCAM_ERRORMSG("ERROR: no internal display");
        return QCARCAM_RET_FAILED;
    }
#if defined(ANDROID_P_AOSP) || defined(ANDROID_Q_AOSP)
    err = SurfaceComposerClient::getDisplayInfo(displayToken, &ctxt->m_displayInfo);
    if (err != NO_ERROR) {
        QCARCAM_ERRORMSG("ERROR: unable to get display characteristics");
        return QCARCAM_RET_FAILED;
    }
    uint32_t width, height, orientation;
    if (ctxt->m_displayInfo.orientation != DISPLAY_ORIENTATION_0 &&
            ctxt->m_displayInfo.orientation != DISPLAY_ORIENTATION_180) {
        // rotated
        width = ctxt->m_displayInfo.h;
        height = ctxt->m_displayInfo.w;
    } else {
        width = ctxt->m_displayInfo.w;
        height = ctxt->m_displayInfo.h;
    }
    orientation = ctxt->m_displayInfo.orientation;
#else //ANDROID_R_AOSP or above
    err = SurfaceComposerClient::getActiveDisplayConfig(displayToken, &ctxt->m_displayConfig);
    if (err != NO_ERROR) {
        QCARCAM_ERRORMSG("ERROR: unable to get getActiveDisplayConfig\n");
        return QCARCAM_RET_FAILED;
    }
    err = SurfaceComposerClient::getDisplayState(displayToken, &ctxt->m_displayState);
    if (err != NO_ERROR) {
        QCARCAM_ERRORMSG("ERROR: unable to get getDisplayState\n");
        return QCARCAM_RET_FAILED;
    }
    const ui::Size& resolution = ctxt->m_displayConfig.resolution;
    auto width = resolution.getWidth();
    auto height = resolution.getHeight();
    auto orientation = ctxt->m_displayState.orientation;
    if (ctxt->m_displayState.orientation != ui::ROTATION_0 &&
            ctxt->m_displayState.orientation != ui::ROTATION_180) {
        // flip width/height
        std::swap(width, height);
    }
#endif
    ctxt->m_surfaceComposer = new SurfaceComposerClient();
    if (0 == ctxt->m_surfaceComposer.get())
    {
        QCARCAM_ERRORMSG("Failed to create SurfaceComposerClient");
        return QCARCAM_RET_FAILED;
    }

    // update display projection info
    android::Rect destRect(width, height);

    SurfaceComposerClient::Transaction t;
    t.setDisplayProjection(displayToken, orientation, destRect, destRect);

    return QCARCAM_RET_OK;
}

static void test_util_fill_planes(qcarcam_buffer_t* pBuffer, qcarcam_color_fmt_t fmt)
{
    switch (fmt)
    {
    case QCARCAM_FMT_RGB_888:
        pBuffer->planes[0].stride = TESTUTIL_ALIGN(pBuffer->planes[0].width * 3, STRIDE_ALIGN);
        pBuffer->planes[0].size = pBuffer->planes[0].stride * pBuffer->planes[0].height;
        break;
    case QCARCAM_FMT_MIPIRAW_8:
        pBuffer->planes[0].stride = pBuffer->planes[0].width;
        pBuffer->planes[0].size = pBuffer->planes[0].stride * pBuffer->planes[0].height;
        break;
    case QCARCAM_FMT_MIPIRAW_10:
        if (0 == (pBuffer->planes[0].width % 4))
        {
            pBuffer->planes[0].stride = TESTUTIL_ALIGN(pBuffer->planes[0].width * 5 / 4, STRIDE_ALIGN);
            pBuffer->planes[0].size = pBuffer->planes[0].stride * pBuffer->planes[0].height;
        }
        break;
    case QCARCAM_FMT_MIPIRAW_12:
        if (0 == (pBuffer->planes[0].width % 2))
        {
            pBuffer->planes[0].stride = TESTUTIL_ALIGN(pBuffer->planes[0].width * 3 / 2, STRIDE_ALIGN);
            pBuffer->planes[0].size = pBuffer->planes[0].stride * pBuffer->planes[0].height;
        }
        break;
    case QCARCAM_FMT_MIPIRAW_16:
    case QCARCAM_FMT_PLAIN16_10:
    case QCARCAM_FMT_PLAIN16_12:
    case QCARCAM_FMT_PLAIN16_14:
    case QCARCAM_FMT_PLAIN16_16:
    case QCARCAM_FMT_UYVY_8:
        pBuffer->planes[0].stride = TESTUTIL_ALIGN(pBuffer->planes[0].width * 2, STRIDE_ALIGN);
        pBuffer->planes[0].size = pBuffer->planes[0].stride * pBuffer->planes[0].height;
        break;
    case QCARCAM_FMT_UYVY_10:
        pBuffer->planes[0].stride = TESTUTIL_ALIGN(pBuffer->planes[0].width * 5 / 4, STRIDE_ALIGN);
        pBuffer->planes[0].size = pBuffer->planes[0].stride * pBuffer->planes[0].height;
        break;
    case QCARCAM_FMT_UYVY_12:
        if (0 == (pBuffer->planes[0].width % 2))
        {
            pBuffer->planes[0].stride = TESTUTIL_ALIGN(pBuffer->planes[0].width * 2 * 3 / 2, STRIDE_ALIGN);
        }
        pBuffer->planes[0].size = pBuffer->planes[0].stride * pBuffer->planes[0].height;
        break;
    case QCARCAM_FMT_NV12:
    case QCARCAM_FMT_NV21:
    {
#ifdef USE_NV12_HEIGHT_ALIGNED
        uint32 width_align = 64;
        uint32 height_align = 64;
#else
        uint32 width_align = 64;
        uint32 height_align = 32;
#endif
        pBuffer->n_planes = 2;

        pBuffer->planes[0].stride = TESTUTIL_ALIGN(pBuffer->planes[0].width, width_align);

        //plane 2
        pBuffer->planes[1].width = pBuffer->planes[0].width;
        pBuffer->planes[1].height = pBuffer->planes[0].height / 2;
        pBuffer->planes[1].stride = pBuffer->planes[0].stride;

        pBuffer->planes[0].size = pBuffer->planes[0].stride * TESTUTIL_ALIGN(pBuffer->planes[0].height, height_align);
        pBuffer->planes[1].size = pBuffer->planes[1].stride * pBuffer->planes[1].height;

#ifndef USE_NV12_HEIGHT_ALIGNED
        //plane 0 is 4k aligned
        pBuffer->planes[0].size = TESTUTIL_ALIGN(pBuffer->planes[0].size, 4096);
#endif
        break;
    }
    default:
        QCARCAM_ERRORMSG("Unknown format 0x%x", fmt);
        pBuffer->planes[0].size = 0;
        break;
    }
}

static void test_util_fill_native_planes(test_util_window_t *user_ctxt, test_util_buffer_t* pCtxtBuffer, qcarcam_buffer_t* pBuffer)
{
    switch(user_ctxt->format)
    {
    case TESTUTIL_FMT_RGB_565:
        pBuffer->planes[0].stride = pCtxtBuffer->private_hndl->width * 2;
        pBuffer->planes[0].size = pCtxtBuffer->private_hndl->size;
        break;
    case TESTUTIL_FMT_RGB_888:
        pBuffer->planes[0].stride = pCtxtBuffer->private_hndl->width * 3;
        pBuffer->planes[0].size = pCtxtBuffer->private_hndl->size;
        break;
    case TESTUTIL_FMT_RGBX_8888:
        pBuffer->planes[0].stride = pCtxtBuffer->private_hndl->width * 4;
        pBuffer->planes[0].size = pCtxtBuffer->private_hndl->size;
        break;
    case TESTUTIL_FMT_UYVY_8:
        pBuffer->planes[0].stride = pCtxtBuffer->private_hndl->width * 2;
        pBuffer->planes[0].size = pCtxtBuffer->private_hndl->size;
        break;
    case TESTUTIL_FMT_NV12:
    {
#ifdef USE_NV12_HEIGHT_ALIGNED
        //HAL_PIXEL_FORMAT_YCBCR_420_888 width,height 64 aligned
        uint32 width_align = 64;
        uint32 height_align = 64;
#else
        //HAL_PIXEL_FORMAT_YCRCB_420_SP width,height 32 aligned. UV offset 4k aligned
        uint32 width_align = 64;
        uint32 height_align = 32;
#endif

        pBuffer->n_planes = 2;
        pBuffer->planes[0].stride = TESTUTIL_ALIGN(pBuffer->planes[0].width, width_align);
        pBuffer->planes[0].size = pBuffer->planes[0].stride *
            TESTUTIL_ALIGN(pBuffer->planes[0].height, height_align);
        pBuffer->planes[0].size = TESTUTIL_ALIGN(pBuffer->planes[0].size, 4096);

        pBuffer->planes[1].width = pBuffer->planes[0].width;
        pBuffer->planes[1].height = pBuffer->planes[0].height / 2;
        pBuffer->planes[1].stride = pBuffer->planes[0].stride;
        pBuffer->planes[1].size = pBuffer->planes[1].stride *
            TESTUTIL_ALIGN(pBuffer->planes[0].height, height_align) / 2;

        QCARCAM_ERRORMSG("NV12 allocation %dx%d [%d,%d] (%d vs %d)",
            pBuffer->planes[0].width, pBuffer->planes[0].height,
            pBuffer->planes[0].stride, pBuffer->planes[0].size,
            (pBuffer->planes[0].size + pBuffer->planes[1].size), pCtxtBuffer->private_hndl->size);
        break;
    }
    case TESTUTIL_FMT_MIPIRAW_8:
    default:
        pBuffer->planes[0].stride = pCtxtBuffer->private_hndl->width;
        pBuffer->planes[0].size = pCtxtBuffer->private_hndl->size;
    }

    pCtxtBuffer->size[0] = pBuffer->planes[0].size;
    pCtxtBuffer->size[1] = pBuffer->planes[1].size;
}

static int test_util_get_native_format(test_util_color_fmt_t fmt)
{
    switch(fmt)
    {
    case TESTUTIL_FMT_RGB_565:
        return HAL_PIXEL_FORMAT_RGB_565;
    case TESTUTIL_FMT_RGB_888:
        return HAL_PIXEL_FORMAT_RGB_888;
    case TESTUTIL_FMT_RGBX_8888:
        return HAL_PIXEL_FORMAT_RGBA_8888;
    case TESTUTIL_FMT_UYVY_8:
        return HAL_PIXEL_FORMAT_CbYCrY_422_I;
    case TESTUTIL_FMT_NV12:
#ifdef USE_NV12_HEIGHT_ALIGNED
        return HAL_PIXEL_FORMAT_YCBCR_420_888;
#else
        //return HAL_PIXEL_FORMAT_YCRCB_420_SP;
        return HAL_PIXEL_FORMAT_YCbCr_420_SP;
#endif
    case TESTUTIL_FMT_MIPIRAW_8:
    default:
        return HAL_PIXEL_FORMAT_Y8;
    }
    return 0;
}

static void test_util_fill_buffer(test_util_buffer_t* buffer, test_util_pattern_t pattern, test_util_color_fmt_t format)
{
    if (format == TESTUTIL_FMT_UYVY_8)
    {
        //grey
        memset(buffer->ptr[0], 0x80, buffer->size[0]);
    }
    else if (format == TESTUTIL_FMT_NV12)
    {
        //black
#if 0
        memset(buffer->ptr[0], 0x0, buffer->size[0]);
        memset(buffer->ptr[1], 0x80, buffer->size[1]);
#else
        memset(buffer->ptr[0], 0x80, buffer->size[0]);
        memset(buffer->ptr[1], 0xFF, buffer->size[1]);
#endif
    }
    else
    {
        memset(buffer->ptr[0], 0x0, buffer->size[0]);
    }
}

static qcarcam_ret_t alloc_graphic_buffers(test_util_window_t *user_ctxt, qcarcam_buffers_t *buffers)
{
    qcarcam_ret_t rc = QCARCAM_RET_OK;
    const int graphicsUsage  = android::GraphicBuffer::USAGE_SW_READ_OFTEN |
            android::GraphicBuffer::USAGE_SW_WRITE_OFTEN;

    user_ctxt->gfx_bufs = (sp<GraphicBuffer>*)calloc(user_ctxt->n_buffers, sizeof(sp<GraphicBuffer>));
    if(!user_ctxt->gfx_bufs)
    {
        QCARCAM_ERRORMSG("Failed to allocate GraphicBuffer lists");
        return QCARCAM_RET_NOMEM;
    }

    for (int i = 0; i < user_ctxt->n_buffers; i++)
    {
        uint32 allocSize;

        QCARCAM_DBGMSG("%dx%d 0x%x",
            user_ctxt->width, user_ctxt->height, buffers->color_fmt);

        test_util_fill_planes(&buffers->buffers[i], buffers->color_fmt);

        user_ctxt->buffers[i].stride[0] = buffers->buffers[i].planes[0].stride;
        user_ctxt->buffers[i].stride[1] = buffers->buffers[i].planes[1].stride;
        user_ctxt->buffers[i].size[0] = buffers->buffers[i].planes[0].size;
        user_ctxt->buffers[i].size[1] = buffers->buffers[i].planes[1].size;
        allocSize = buffers->buffers[i].planes[0].size + buffers->buffers[i].planes[1].size;

        QCARCAM_DBGMSG("%dx%d %d %d",
            user_ctxt->width, user_ctxt->height, user_ctxt->buffers[i].stride[0], allocSize);

        user_ctxt->gfx_bufs[i] = new GraphicBuffer(allocSize,
                1,
                HAL_PIXEL_FORMAT_BLOB,
                graphicsUsage);

        if (!user_ctxt->gfx_bufs[i])
        {
            QCARCAM_ERRORMSG("Failed to allocate buffer %dx%d (fmt=0x%x) %d",
                user_ctxt->width, user_ctxt->height, buffers->color_fmt, allocSize);
            rc = QCARCAM_RET_FAILED;


            while (--i)
            {
                munmap(user_ctxt->buffers[i].ptr[0], user_ctxt->buffers[i].private_hndl->size);
            }

            goto EXIT;
        }

        user_ctxt->buffers[i].private_hndl = (struct private_handle_t *)(user_ctxt->gfx_bufs[i]->getNativeBuffer()->handle);
        buffers->buffers[i].planes[0].p_buf = (void*)(uintptr_t)(user_ctxt->buffers[i].private_hndl->fd);
        user_ctxt->buffers[i].is_dequeud = 1;

        user_ctxt->buffers[i].ptr[0] =
                mmap(NULL, user_ctxt->buffers[i].private_hndl->size,
                        PROT_READ | PROT_WRITE, MAP_SHARED,
                        user_ctxt->buffers[i].private_hndl->fd, 0);
        if (user_ctxt->buffers[i].ptr[0] == MAP_FAILED)
        {
            QCARCAM_ERRORMSG("Failed to map buffer %d (size=%d)", i, user_ctxt->buffers[i].private_hndl->size);
            rc = QCARCAM_RET_FAILED;

            while (--i)
            {
                munmap(user_ctxt->buffers[i].ptr[0], user_ctxt->buffers[i].private_hndl->size);
            }

            goto EXIT;
        }

        user_ctxt->buffers[i].ptr[1] = (void*)((uintptr_t)(user_ctxt->buffers[i].ptr[0]) + user_ctxt->buffers[i].size[0]);
    }

    // Prefill all buffers as black
    for (int i = 0; i < user_ctxt->n_buffers; i++)
    {
        test_util_fill_buffer(&user_ctxt->buffers[i], TEST_UTIL_PATTERN_BLACK, user_ctxt->format);
    }

EXIT:
    return rc;
}

static qcarcam_ret_t alloc_native_window_buffers(test_util_window_t *user_ctxt, qcarcam_buffers_t *buffers)
{
    qcarcam_ret_t rc = QCARCAM_RET_OK;

    user_ctxt->nativeWindow->query(user_ctxt->nativeWindow,
            NATIVE_WINDOW_MIN_UNDEQUEUED_BUFFERS, &user_ctxt->min_num_buffers);
    QCARCAM_DBGMSG("NATIVE_WINDOW_MIN_UNDEQUEUED_BUFFERS %d", user_ctxt->min_num_buffers);

    native_window_set_buffer_count(user_ctxt->nativeWindow, user_ctxt->n_buffers);

#ifndef USE_NV12_HEIGHT_ALIGNED
    //If non aligned NV12 format, force height to 32 aligned
    if (user_ctxt->format == TESTUTIL_FMT_NV12)
    {
        user_ctxt->height = TESTUTIL_ALIGN(user_ctxt->height, 32);
    }
#endif

    native_window_set_buffers_dimensions(user_ctxt->nativeWindow, user_ctxt->width, user_ctxt->height);

    native_window_set_scaling_mode(user_ctxt->nativeWindow,
            NATIVE_WINDOW_SCALING_MODE_SCALE_TO_WINDOW);

    native_window_api_connect(user_ctxt->nativeWindow, NATIVE_WINDOW_API_CAMERA);

    for (int i = 0; i < user_ctxt->n_buffers; i++)
    {
        int err = 0;
        ANativeWindowBuffer* window_buf;

        err = user_ctxt->nativeWindow->dequeueBuffer(user_ctxt->nativeWindow,
                &window_buf, &user_ctxt->buffers[i].fenceFd);
        QCARCAM_DBGMSG("window_buf[%d]=%p", i, window_buf);
        if(err)
        {
            QCARCAM_ERRORMSG("Dequeue buffer failed for %d, fence = %d, err = %d",
                    i, user_ctxt->buffers[i].fenceFd, err);
            rc = QCARCAM_RET_FAILED;

            while (--i)
            {
                munmap(user_ctxt->buffers[i].ptr[0], user_ctxt->buffers[i].private_hndl->size);
            }

            goto EXIT;
        }
        user_ctxt->buffers[i].window_buf = window_buf;

        user_ctxt->buffers[i].private_hndl = (struct private_handle_t *)window_buf->handle;
        buffers->buffers[i].planes[0].p_buf = (void*)(uintptr_t)(user_ctxt->buffers[i].private_hndl->fd);
        user_ctxt->buffers[i].is_dequeud = 1;

        test_util_fill_native_planes(user_ctxt, &user_ctxt->buffers[i], &buffers->buffers[i]);

        QCARCAM_ERRORMSG("%dx%d %d [%d] %d %d",
            window_buf->width, window_buf->height,
            buffers->buffers[i].planes[0].stride,
            window_buf->stride,
            buffers->buffers[i].planes[0].size,
            user_ctxt->buffers[i].private_hndl->size);

        user_ctxt->buffers[i].ptr[0] =
            mmap(NULL, user_ctxt->buffers[i].private_hndl->size,
                    PROT_READ | PROT_WRITE, MAP_SHARED,
                    user_ctxt->buffers[i].private_hndl->fd, 0);
        if (user_ctxt->buffers[i].ptr[0] == MAP_FAILED)
        {
            QCARCAM_ERRORMSG("Failed to map buffer %d (size=%d)", i, user_ctxt->buffers[i].private_hndl->size);
            rc = QCARCAM_RET_FAILED;

            while (--i)
            {
                munmap(user_ctxt->buffers[i].ptr[0], user_ctxt->buffers[i].private_hndl->size);
            }

            goto EXIT;
        }

        user_ctxt->buffers[i].ptr[1] = (void*)((uintptr_t)(user_ctxt->buffers[i].ptr[0]) + user_ctxt->buffers[i].size[0]);
    }

    for (int i=0; i<user_ctxt->min_num_buffers;i++)
    {
        int err = 0;
        err = user_ctxt->nativeWindow->cancelBuffer(user_ctxt->nativeWindow,
                user_ctxt->buffers[i].window_buf, user_ctxt->buffers[i].fenceFd);
        if(err)
        {
            QCARCAM_ERRORMSG("Cancel buffer failed. Error = %d",err);

        }

        user_ctxt->buffers[i].is_dequeud = 0;
    }

    // Fill last buffer with 0 pattern. Some applications allocate one extra buffer
    // to send it constantly to display in the event of loss of signal from the sensor
    // instead of the last captured frame.
    test_util_fill_buffer(&user_ctxt->buffers[user_ctxt->n_buffers-1], TEST_UTIL_PATTERN_BLACK, user_ctxt->format);

EXIT:
    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_init
///
/// @brief Initialize context that is to be used to display content on the screen.
///
/// @param ctxt   Pointer to context to be initialized
/// @param params Parameters to init ctxt
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t test_util_init(test_util_ctxt_t **ctxt, test_util_ctxt_params_t *params)
{
    qcarcam_ret_t rc;
    test_util_ctxt_t* pCtxt;

    *ctxt = NULL;

    if (!params)
    {
        return QCARCAM_RET_BADPARAM;
    }

    pCtxt = (test_util_ctxt_t*)calloc(1, sizeof(struct test_util_ctxt_t));
    if (!pCtxt)
    {
        return QCARCAM_RET_NOMEM;
    }

    pCtxt->params = *params;

    if (!pCtxt->params.disable_display)
    {
#ifdef TESTUTIL_VENDOR_LIB
        ProcessState::initWithDriver("/dev/binder");
#endif

        rc = get_display_info(pCtxt);
        if (rc != QCARCAM_RET_OK)
        {
            goto fail;
        }
    }

    *ctxt = pCtxt;

    return QCARCAM_RET_OK;

fail:
    free(pCtxt);
    return QCARCAM_RET_FAILED;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_init_window
///
/// @brief Initialize window for display
///
/// @param ctxt             Pointer to display context
/// @param user_ctxt        Pointer to structure containing window parameters
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t test_util_init_window(test_util_ctxt_t *ctxt, test_util_window_t **user_ctxt)
{
    *user_ctxt = (test_util_window_t*)calloc(1, sizeof(struct test_util_window_t));
    if (!*user_ctxt)
    {
        return QCARCAM_RET_NOMEM;
    }

    return QCARCAM_RET_OK;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_init_window_buffers
///
/// @brief Initialize buffers for display
///
/// @param ctxt             Pointer to display context
/// @param user_ctxt        Pointer to structure containing window parameters
/// @param buffers          Pointer to qcarcam buffers
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t test_util_init_window_buffers(test_util_ctxt_t *ctxt, test_util_window_t *user_ctxt, qcarcam_buffers_t *buffers)
{
    qcarcam_ret_t rc;

    user_ctxt->n_buffers = buffers->n_buffers;
    user_ctxt->buffers = (test_util_buffer_t*)calloc(user_ctxt->n_buffers, sizeof(*user_ctxt->buffers));
    if(NULL == user_ctxt->buffers)
    {
        QCARCAM_ERRORMSG("Failed to allocate buffer list");
        return QCARCAM_RET_NOMEM;
    }

    user_ctxt->width = buffers->buffers[0].planes[0].width;
    user_ctxt->height = buffers->buffers[0].planes[0].height;

    QCARCAM_DBGMSG("Buffers %d width = %d height = %d",
            user_ctxt->n_buffers, user_ctxt->width, user_ctxt->height);

    if (!ctxt->params.disable_display)
    {
        rc = alloc_native_window_buffers(user_ctxt, buffers);
    }
    else
    {
        rc = alloc_graphic_buffers(user_ctxt, buffers);
    }

    if (rc != QCARCAM_RET_OK)
    {
        free(user_ctxt->buffers);
        user_ctxt->buffers = NULL;

        if (user_ctxt->gfx_bufs)
        {
            free(user_ctxt->gfx_bufs);
            user_ctxt->gfx_bufs = NULL;
        }
    }

    return rc;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_post_window_buffer
///
/// @brief Send frame to display
///
/// @param ctxt             Pointer to display context
/// @param user_ctxt        Pointer to structure containing window parameters
/// @param idx              Frame ID number
/// @param p_rel_buf_idx    List to fill with buffers ready to release
/// @param field_type     Field type in current frame buffer if interlaced
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t test_util_post_window_buffer(test_util_ctxt_t *ctxt, test_util_window_t *user_ctxt, unsigned int idx,
        std::list<uint32>* p_rel_buf_idx, qcarcam_field_t field_type)
{
    if (!ctxt->params.disable_display)
    {
        int err = 0;
        int fenceFd = 0;
        ANativeWindowBuffer* window_buf = NULL;

        if (user_ctxt->buffers[idx].is_dequeud)
        {
            if (ctxt->params.enable_di == SW_BOB_30FPS)
            {
                android_native_rect_t rect = {0, 14, user_ctxt->width, (DE_INTERLACE_HEIGHT/2) + 14};
                native_window_set_crop(user_ctxt->nativeWindow, &rect);

                err = user_ctxt->nativeWindow->queueBuffer(user_ctxt->nativeWindow,
                        user_ctxt->buffers[idx].window_buf, user_ctxt->buffers[idx].fenceFd);
                if(err)
                {
                    QCARCAM_ERRORMSG("Queuebuffer %d returned with err = %d", idx, err);
                }
                else
                {
                    user_ctxt->buffers[idx].is_dequeud = 0;
                    user_ctxt->num_queued_buf++;
                }
            }
            else if (ctxt->params.enable_di == SW_BOB_60FPS)
            {
                if (field_type == QCARCAM_FIELD_ODD_EVEN)
                {
                    android_native_rect_t rect = {0, 13, user_ctxt->width, (DE_INTERLACE_HEIGHT/2) + 13};
                    native_window_set_crop(user_ctxt->nativeWindow, &rect);

                    err = user_ctxt->nativeWindow->queueBuffer(user_ctxt->nativeWindow,
                            user_ctxt->buffers[idx].window_buf, user_ctxt->buffers[idx].fenceFd);
                    if(err)
                    {
                        QCARCAM_ERRORMSG("Queuebuffer %d returned with err = %d", idx, err);
                    }

                    err = user_ctxt->nativeWindow->dequeueBuffer(user_ctxt->nativeWindow,
                            &window_buf, &fenceFd);
                    if(err)
                    {
                        QCARCAM_ERRORMSG("Dequeuebuffer %d returned with err = %d", idx, err);
                    }

                    rect = {0, (DE_INTERLACE_HEIGHT/2) + 27,user_ctxt->width, DE_INTERLACE_HEIGHT + 27};
                    native_window_set_crop(user_ctxt->nativeWindow, &rect);

                    err = user_ctxt->nativeWindow->queueBuffer(user_ctxt->nativeWindow,
                            user_ctxt->buffers[idx].window_buf, user_ctxt->buffers[idx].fenceFd);
                    if(err)
                    {
                        QCARCAM_ERRORMSG("Queuebuffer %d returned with err = %d", idx, err);
                    }
                    else
                    {
                        user_ctxt->buffers[idx].is_dequeud = 0;
                        user_ctxt->num_queued_buf++;
                    }
                }
                else if (field_type == QCARCAM_FIELD_EVEN_ODD)
                {
                    android_native_rect_t rect = {0, 14, user_ctxt->width, (DE_INTERLACE_HEIGHT/2) + 14};
                    native_window_set_crop(user_ctxt->nativeWindow, &rect);

                    err = user_ctxt->nativeWindow->queueBuffer(user_ctxt->nativeWindow,
                            user_ctxt->buffers[idx].window_buf, user_ctxt->buffers[idx].fenceFd);
                    if(err)
                    {
                        QCARCAM_ERRORMSG("Queuebuffer %d returned with err = %d", idx, err);
                    }

                    err = user_ctxt->nativeWindow->dequeueBuffer(user_ctxt->nativeWindow,
                            &window_buf, &fenceFd);
                    if(err)
                    {
                        QCARCAM_ERRORMSG("Dequeuebuffer %d returned with err = %d", idx, err);
                    }

                    rect = {0, (DE_INTERLACE_HEIGHT/2) + 27,user_ctxt->width, DE_INTERLACE_HEIGHT + 27};
                    native_window_set_crop(user_ctxt->nativeWindow, &rect);

                    err = user_ctxt->nativeWindow->queueBuffer(user_ctxt->nativeWindow,
                            user_ctxt->buffers[idx].window_buf, user_ctxt->buffers[idx].fenceFd);
                    if(err)
                    {
                        QCARCAM_ERRORMSG("Queuebuffer %d returned with err = %d", idx, err);
                    }
                    else
                    {
                        user_ctxt->buffers[idx].is_dequeud = 0;
                        user_ctxt->num_queued_buf++;
                    }
                }
            }
            else
            {
                err = user_ctxt->nativeWindow->queueBuffer(user_ctxt->nativeWindow,
                        user_ctxt->buffers[idx].window_buf, user_ctxt->buffers[idx].fenceFd);
                if(err)
                {
                    QCARCAM_ERRORMSG("Queuebuffer %d returned with err = %d", idx, err);
                }
                else
                {
                    user_ctxt->buffers[idx].is_dequeud = 0;
                    user_ctxt->num_queued_buf++;
                }
            }
        }
        else
        {
            QCARCAM_ERRORMSG("Trying to post a non-dequeued buffer %u", idx);
        }

        while (user_ctxt->num_queued_buf > user_ctxt->min_num_buffers)
        {
            err = user_ctxt->nativeWindow->dequeueBuffer(user_ctxt->nativeWindow, &window_buf, &fenceFd);
            if (err)
            {
                QCARCAM_ERRORMSG("Dequeuebuffer returned with err = %d", err);
                usleep(10000);
            }
            else
            {
                user_ctxt->num_queued_buf--;

                for (int i = 0; i < user_ctxt->n_buffers; i++) {
                    if (user_ctxt->buffers[i].window_buf == window_buf)
                    {
                        user_ctxt->buffers[i].is_dequeud = 1;
                        user_ctxt->buffers[i].fenceFd = fenceFd;

                        if (p_rel_buf_idx)
                        {
                            p_rel_buf_idx->push_back(i);
                        }

                        break;
                    }
                }
            }
        }
    }
    else
    {
        if (p_rel_buf_idx)
        {
            p_rel_buf_idx->push_back(idx);
        }
    }

    return QCARCAM_RET_OK;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_dump_window_buffer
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
qcarcam_ret_t test_util_dump_window_buffer(test_util_ctxt_t *ctxt, test_util_window_t *user_ctxt, unsigned int idx, const char *filename)
{
    FILE *fp;
    size_t numBytesWritten = 0;
    size_t numByteToWrite = 0;

    if (!user_ctxt->buffers[idx].ptr[0])
    {
        QCARCAM_ERRORMSG("buffer is not mapped");
        return QCARCAM_RET_FAILED;
    }

    fp = fopen(filename, "w+");

    QCARCAM_ERRORMSG("dumping qcarcam frame %s", filename);

    if (0 != fp)
    {
        test_util_buffer_t* buffer = &user_ctxt->buffers[idx];

        numByteToWrite = buffer->size[0];
        numBytesWritten = fwrite(buffer->ptr[0], 1, buffer->size[0], fp);

        if (user_ctxt->format == TESTUTIL_FMT_NV12)
        {
            numByteToWrite += buffer->size[1];
            numBytesWritten += fwrite(buffer->ptr[1], 1, buffer->size[1], fp);
        }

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
/// test_util_get_buf_ptr
///
/// @brief Get source and destination buffer virtual address
///
/// @param di_info         Input souce/dest buffer context
/// @param buf_ptr        Pointer to output virtual address
/// @param stride          Pointer to output line size
///
/// @return Void
///////////////////////////////////////////////////////////////////////////////
void test_util_get_buf_ptr(test_util_sw_di_t *di_info, test_util_buf_ptr_t *buf_ptr, uint32_t *stride)
{
  int qcarcam_idx = di_info->source_buf_idx;
  int display_idx = di_info->dest_buf_idx;
 
  buf_ptr->source = (unsigned char*)di_info->qcarcam_window->buffers[qcarcam_idx].ptr[0];
  buf_ptr->dest = (unsigned char*)di_info->display_window->buffers[display_idx].ptr[0];
  *stride = di_info->qcarcam_window->buffers[qcarcam_idx].stride[0];
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_deinit_window
///
/// @brief Destroy window
///
/// @param ctxt             Pointer to display context
/// @param user_ctxt        Pointer to structure containing window parameters
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t test_util_deinit_window(test_util_ctxt_t *ctxt, test_util_window_t *user_ctxt)
{
    // Deinit window/surface if any
    free(user_ctxt);

    return QCARCAM_RET_OK;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_deinit_window_buffer
///
/// @brief Destroy window buffers
///
/// @param ctxt             Pointer to display context
/// @param user_ctxt        Pointer to structure containing window parameters
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t test_util_deinit_window_buffer(test_util_ctxt_t *ctxt, test_util_window_t *user_ctxt)
{
    int i = 0;

    if (user_ctxt->buffers)
    {
        for (i=0; i<user_ctxt->n_buffers; i++)
        {
            if (user_ctxt->buffers[i].private_hndl)
            {
                munmap(user_ctxt->buffers[i].ptr[0],
                    user_ctxt->buffers[i].private_hndl->size);
            }
        }

        free(user_ctxt->buffers);
    }

    if (user_ctxt->gfx_bufs)
    {
        free(user_ctxt->gfx_bufs);
    }

    memset(user_ctxt, 0x0, sizeof(*user_ctxt));

    return QCARCAM_RET_OK;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_deinit
///
/// @brief Destroy context and free memory.
///
/// @param ctxt   Pointer to context to be destroyed
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t test_util_deinit(test_util_ctxt_t *ctxt)
{
    return QCARCAM_RET_OK;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_create_c2d_surface
///
/// @brief Create a C2D surface
///
/// @param ctxt             Pointer to display context
/// @param user_ctxt        Pointer to structure containing window parameters
/// @param idx              Frame ID number
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t test_util_create_c2d_surface(test_util_ctxt_t *ctxt, test_util_window_t *user_ctxt, unsigned int idx)
{
#ifndef C2D_DISABLED
    void *gpuaddr = NULL;
    int stride = qcarcam_get_stride(QCARCAM_FMT_UYVY_8, user_ctxt->width);
    int length = stride * user_ctxt->height;
    length = (length + 4096 - 1) & ~(4096 - 1);

    C2D_STATUS c2d_status;
    C2D_YUV_SURFACE_DEF c2d_yuv_surface_def;
    c2d_yuv_surface_def.format = C2D_COLOR_FORMAT_422_UYVY;
    c2d_yuv_surface_def.width = user_ctxt->width;
    c2d_yuv_surface_def.height = user_ctxt->height;
    c2d_yuv_surface_def.stride0 = stride;
    c2d_yuv_surface_def.plane0 = user_ctxt->buffers[idx].ptr[0];
    c2d_status = c2dMapAddr(user_ctxt->buffers[idx].fd, user_ctxt->buffers[idx].ptr[0], length, 0, KGSL_USER_MEM_TYPE_ION, &gpuaddr);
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
#endif
    return QCARCAM_RET_OK;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_get_c2d_surface_id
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
qcarcam_ret_t test_util_get_c2d_surface_id(test_util_ctxt_t *ctxt, test_util_window_t *user_ctxt, unsigned int idx, unsigned int *surface_id)
{
    if (!surface_id)
        return QCARCAM_RET_BADPARAM;

    *surface_id = user_ctxt->buffers[idx].c2d_surface_id;

    return QCARCAM_RET_OK;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_set_window_param
///
/// @brief Send window parameters to display
///
/// @param ctxt             Pointer to display context
/// @param user_ctxt        Pointer to structure containing window parameters
/// @param window_params    Pointer to structure with window properties
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t test_util_set_window_param(test_util_ctxt_t *ctxt, test_util_window_t *user_ctxt, test_util_window_param_t *window_params)
{
    user_ctxt->format = window_params->format;
    user_ctxt->native_format = test_util_get_native_format(window_params->format);

    if (!ctxt->params.disable_display)
    {
#if defined(ANDROID_P_AOSP) || defined(ANDROID_Q_AOSP)
        unsigned int disp_w = ctxt->m_displayInfo.w;
        unsigned int disp_h = ctxt->m_displayInfo.h;
#else //ANDROID_R_AOSP and above
        unsigned int disp_w = ctxt->m_displayConfig.resolution.getWidth();
        unsigned int disp_h = ctxt->m_displayConfig.resolution.getHeight();
        if (ctxt->m_displayState.orientation != ui::ROTATION_0 &&
                ctxt->m_displayState.orientation != ui::ROTATION_180) {
            std::swap(disp_w, disp_h);
        }
#endif
        unsigned int w = disp_w * window_params->window_size[0];
        unsigned int h = disp_h * window_params->window_size[1];
        int x          = disp_w * window_params->window_pos[0];
        int y          = disp_h * window_params->window_pos[1];
        int src_width  = window_params->buffer_size[0] * window_params->window_source_size[0];
        int src_height = window_params->buffer_size[1] * window_params->window_source_size[1];
        int src_x      = window_params->buffer_size[0] * window_params->window_source_pos[0];
        int src_y      = window_params->buffer_size[1] * window_params->window_source_pos[1];

        QCARCAM_DBGMSG("w = %u h = %u", w, h);
        QCARCAM_DBGMSG("x = %d y= %d", x, y);

        if (ctxt->m_surfaceComposer.get())
        {
#if defined(ANDROID_P_AOSP) || defined(ANDROID_Q_AOSP)
            user_ctxt->m_surfaceControl = ctxt->m_surfaceComposer->createSurface(android::String8(window_params->debug_name),
                    ctxt->m_displayInfo.w,
                    ctxt->m_displayInfo.h,
                    user_ctxt->native_format);
#else //ANDROID_R_AOSP and above
            user_ctxt->m_surfaceControl =
                ctxt->m_surfaceComposer->createSurface(android::String8(window_params->debug_name),
                        w, h, user_ctxt->native_format);
#endif
            if (0 == user_ctxt->m_surfaceControl.get())
            {
                QCARCAM_ERRORMSG("createSurface() failed");
                return QCARCAM_RET_FAILED;
            }
        }
        else
        {
            QCARCAM_ERRORMSG("ctxt->m_surfaceComposer.get() failed");
            return QCARCAM_RET_FAILED;
        }

        android::SurfaceComposerClient::Transaction{}
        .setSize(user_ctxt->m_surfaceControl, w, h)
            .setLayer(user_ctxt->m_surfaceControl, 0x40000000)
            .setPosition(user_ctxt->m_surfaceControl, x, y)
            .show(user_ctxt->m_surfaceControl)
            .apply();

        sp<ANativeWindow> anw = user_ctxt->m_surfaceControl->getSurface();
        user_ctxt->nativeWindow = anw.get();

        android_native_rect_t rect = {src_x, src_y, src_width, src_height};
        native_window_set_crop(user_ctxt->nativeWindow, &rect);
    }

    user_ctxt->width = window_params->buffer_size[0];
    user_ctxt->height = window_params->buffer_size[1];

    return QCARCAM_RET_OK;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_set_diag
///
/// @brief set the diagnostic structure to test_util_window_t
///
/// @param ctxt             Pointer to display context
/// @param user_ctxt        Pointer to structure containing window parameters
/// @param diag             diagnostic structure
///
/// @return Void
///////////////////////////////////////////////////////////////////////////////
void test_util_set_diag(test_util_ctxt_t *ctxt, test_util_window_t *user_ctxt, test_util_diag_t* diag)
{
    if(user_ctxt)
    {
        user_ctxt->diag = diag;
    }
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_gpio_interrupt_config
///
/// @brief enable IO privileges, configure the gpio and set it up for interrupts
///
/// @param intr             Pointer for the IRQ to be stored
/// @param gpio_number      Specific gpio that is being utilized
/// @param trigger          Instance of the signal which shall causes the interrupt
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t test_util_gpio_interrupt_config(uint32_t *intr, int gpio_number, test_util_trigger_type_t trigger)
{
    return QCARCAM_RET_UNSUPPORTED;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_interrupt_attach
///
/// @brief create a thread to handle the interrupt
///
/// @param arguments    arguments to pass to the newly created thread
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t test_util_interrupt_attach(test_util_intr_thrd_args_t *arguments)
{
    return QCARCAM_RET_UNSUPPORTED;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_interrupt_wait_and_unmask
///
/// @brief wait for a GPIO interrupt and then unmask it
///
/// @param irq              IRQ to unmask
/// @param interrupt_id     interrupt id to unmask
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t test_util_interrupt_wait_and_unmask(uint32_t irq, int interrupt_id)
{
    return QCARCAM_RET_UNSUPPORTED;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_get_param
///
/// @brief get the value of the window parameter of the window
///
/// @param user_ctxt        window we want to use
/// @param param            window parameter you are trying to access
/// @param value            value of parameter will be stored here
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t test_util_get_param(test_util_window_t *user_ctxt, test_util_params_t param, int *value)
{
    return QCARCAM_RET_UNSUPPORTED;
}

///////////////////////////////////////////////////////////////////////////////
/// test_util_set_param
///
/// @brief set the value of the window parameter
///
/// @param user_ctxt        window we want to use
/// @param param            window parameter you want to change
/// @param value            value you want to set the param to
///
/// @return QCARCAM_RET_OK if successful
///////////////////////////////////////////////////////////////////////////////
qcarcam_ret_t test_util_set_param(test_util_window_t *user_ctxt, test_util_params_t param, int value)
{
    return QCARCAM_RET_UNSUPPORTED;
}

