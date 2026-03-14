/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DrmDevice.h"

#include "EarlyLog.h"
#include "LogConstants.h"
#include "drm_fourcc.h"
#include "libdrm_macros.h"
#include "xf86drm.h"
#include "xf86drmMode.h"
#include <errno.h>
#include <fcntl.h>
#include <limits>
#include <sys/mman.h>

enum {
    DRM_FAILURE = -1,
};

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using namespace com::mitsubishielectric::ahu::earlymain::common;

DrmDevice::DrmDevice() { mFd = DRM_FAILURE; }

DrmDevice::~DrmDevice()
{
    if (mFd != DRM_FAILURE) {
        ::close(mFd);
        mFd = DRM_FAILURE;
    }
}

drmModeResPtr DrmDevice::drmModeGetResources() { return ::drmModeGetResources(mFd); }

drmModeConnectorPtr DrmDevice::drmModeGetConnector(uint32_t connector_id)
{
    return ::drmModeGetConnector(mFd, connector_id);
}

void DrmDevice::drmModeFreeResources(drmModeResPtr ptr) { ::drmModeFreeResources(ptr); }

drmModeEncoderPtr DrmDevice::drmModeGetEncoder(uint32_t encoder_id)
{
    return ::drmModeGetEncoder(mFd, encoder_id);
}

void DrmDevice::drmModeFreeConnector(drmModeConnectorPtr ptr) { ::drmModeFreeConnector(ptr); }

drmModeCrtcPtr DrmDevice::drmModeGetCrtc(uint32_t crtcId) { return ::drmModeGetCrtc(mFd, crtcId); }

void DrmDevice::drmModeFreeCrtc(drmModeCrtcPtr ptr) { ::drmModeFreeCrtc(ptr); }

void* DrmDevice::drmMmap(void* addr, size_t length, int prot, int flags, loff_t offset)
{
    const auto returnValue = drm_mmap(addr, length, prot, flags, mFd, offset);
    return returnValue;
}

int DrmDevice::drmUnmap(drmAddress address, drmSize size) { return ::drmUnmap(address, size); }

int DrmDevice::drmModeSetCrtc(uint32_t crtcId,
                              uint32_t bufferId,
                              uint32_t x,
                              uint32_t y,
                              uint32_t* connectors,
                              int count,
                              drmModeModeInfoPtr drmModePtr)
{
    return ::drmModeSetCrtc(mFd, crtcId, bufferId, x, y, connectors, count, drmModePtr);
}

int DrmDevice::drmHandleEvent(drmEventContext* eventContextPtr)
{
    return ::drmHandleEvent(mFd, eventContextPtr);
}

int DrmDevice::drmGetCap(uint64_t flag, uint64_t* value) { return ::drmGetCap(mFd, flag, value); }

void DrmDevice::drmModeFreeEncoder(drmModeEncoderPtr encoder) { ::drmModeFreeEncoder(encoder); }

int DrmDevice::drmModeAddFB(uint32_t width,
                            uint32_t height,
                            uint8_t depth,
                            uint8_t bpp,
                            uint32_t pitch,
                            uint32_t bo_handle,
                            uint32_t* buf_id)
{
    return ::drmModeAddFB(mFd, width, height, depth, bpp, pitch, bo_handle, buf_id);
}

int DrmDevice::drmModeRmFB(uint32_t bufferId) { return ::drmModeRmFB(mFd, bufferId); }

int DrmDevice::drmModePageFlip(uint32_t crtc_id, uint32_t fb_id, uint32_t flags, void* user_data)
{
    return ::drmModePageFlip(mFd, crtc_id, fb_id, flags, user_data);
}

int DrmDevice::open(const char* path, int flag, int option)
{
    if (mFd < 0) {
        mFd = ::open(path, flag, option);
    }
    else {
        ::close(mFd);
        mFd = ::open(path, flag, option);
    }
    if (mFd < 0) {
        common::EarlyLogE(EARLYMAIN_TAG, "DrmDevice::open() cannot open '%s'", path);
        mFd = DRM_FAILURE;
        return mFd;
    }

    uint64_t hasDumb = 0U;
    if (::drmGetCap(mFd, DRM_CAP_DUMB_BUFFER, &hasDumb) < 0 || !hasDumb) {
        common::EarlyLogE(EARLYMAIN_TAG,
                          "DisplayController::openGraphicsCardDriver() drm device '%s' does not "
                          "support dumb buffers",
                          path);
        ::close(mFd);
        mFd = DRM_FAILURE;
        return mFd;
    }
    return mFd;
}

int DrmDevice::close()
{
    const int resultOfOperation = ::close(mFd);
    mFd = DRM_FAILURE;
    return resultOfOperation;
}

int DrmDevice::drmIoctl(unsigned long request, void* arg) { return ::drmIoctl(mFd, request, arg); }

int DrmDevice::select(fd_set* readfds, fd_set* writefds, fd_set* exceptfds, timeval* timeout)
{
    if (mFd > (INT_MAX - 1)) {
        common::EarlyLogE(EARLYMAIN_TAG, "DrmDevice::select(): invalid FD value");
        return DRM_FAILURE;
    }

    return ::select(mFd + 1, readfds, writefds, exceptfds, timeout);
}

int DrmDevice::fdIsSet(fd_set* fdSet)
{
    const auto ret = FD_ISSET(mFd, fdSet);
    return ret;
}

void DrmDevice::fdSet(fd_set* fdSet) { FD_SET(mFd, fdSet); }

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
