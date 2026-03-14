/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FrameBufferHandler.h"

#include <EarlyLog.h>
#include <LogConstants.h>
#include <cerrno>
#include <sys/mman.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

FrameBufferHandler::FrameBufferHandler(IDrmDevice& drmDevice)
    : mDrmDevice{drmDevice}
{
}

void* FrameBufferHandler::allocateDrmBuffer(drm_mode_create_dumb createArg,
                                            drm_mode_map_dumb mapArg)
{
    const auto drmMapPtr =
        mDrmDevice.drmMmap(0, createArg.size, PROT_READ | PROT_WRITE, MAP_SHARED, mapArg.offset);
    if (drmMapPtr == MAP_FAILED) {
        common::EarlyLogE(EARLYMAIN_TAG, "failed to map buffer: %s\n", strerror(errno));
        return nullptr;
    }
    return drmMapPtr;
}

drm_mode_create_dumb FrameBufferHandler::createDumb(int width, int height)
{
    drm_mode_create_dumb createArg;

    /* create dumb buffer */
    memset(&createArg, 0, sizeof(createArg));
    createArg.width = width;
    createArg.height = height;
    constexpr auto bitsPerPixel = 24;
    createArg.bpp = bitsPerPixel;
    const int ret = mDrmDevice.drmIoctl(DRM_IOCTL_MODE_CREATE_DUMB, &createArg);
    if (ret < 0) {
        common::EarlyLogE(EARLYMAIN_TAG,
                          "FrameBufferHandler::createDumb() cannot create dumb buffer");
        memset(&createArg, 0, sizeof(createArg));
        return createArg;
    }

    return createArg;
}

drm_mode_map_dumb FrameBufferHandler::mapDumb(int handle)
{
    struct drm_mode_map_dumb mapArg;
    memset(&mapArg, 0, sizeof(mapArg));
    mapArg.handle = handle;

    const int ret = mDrmDevice.drmIoctl(DRM_IOCTL_MODE_MAP_DUMB, &mapArg);
    if (ret) {
        common::EarlyLogE(EARLYMAIN_TAG,
                          "FrameBufferHandler::mapDumb() failed to map dumb buffer: %s\n",
                          strerror(errno));
        memset(&mapArg, 0, sizeof(mapArg));
        return mapArg;
    }
    return mapArg;
}

int FrameBufferHandler::modesetCreateFB(FrameBuffer* buf)
{
    /* create dumb buffer */
    drm_mode_create_dumb creq = createDumb(buf->width, buf->height);
    buf->stride = creq.pitch;
    buf->size = creq.size;
    buf->handle = creq.handle;

    /* create framebuffer object for the dumb-buffer */
    constexpr auto bitsPerPixel = 24;
    constexpr auto depth = 24;
    const int ret = mDrmDevice.drmModeAddFB(buf->width, buf->height, depth, bitsPerPixel,
                                            buf->stride, buf->handle, &buf->fb);
    if (ret) {
        common::EarlyLogE(EARLYMAIN_TAG, "FrameBufferHandler::mapDumb() cannot create framebuffer");
        return ret;
    }
    common::EarlyLogI(EARLYMAIN_TAG,
                      "FrameBufferHandler::modesetCreateFB() created framebuffer id = %d", buf->fb);

    /* prepare buffer for memory mapping */
    drm_mode_map_dumb mreq = mapDumb(creq.handle);

    /* perform actual memory mapping */
    buf->map = static_cast<uint8_t*>(allocateDrmBuffer(creq, mreq));

    if (buf->map != nullptr) {
        /* clear the framebuffer to 0 */
        memset(buf->map, 0, buf->size);
        constexpr auto SUCCESS_OPERATION = 0;
        return SUCCESS_OPERATION;
    }

    constexpr auto FAILED_OPERATION = -1;
    return FAILED_OPERATION;
}

void FrameBufferHandler::modesetDestroyFB(FrameBuffer* buf)
{
    if (!buf->map) {
        return;
    }

    drm_mode_destroy_dumb dreq;

    /* unmap buffer */
    mDrmDevice.drmUnmap(buf->map, buf->size);

    /* delete framebuffer */
    mDrmDevice.drmModeRmFB(buf->fb);

    /* delete dumb buffer */
    memset(&dreq, 0, sizeof(dreq));
    dreq.handle = buf->handle;
    mDrmDevice.drmIoctl(DRM_IOCTL_MODE_DESTROY_DUMB, &dreq);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
