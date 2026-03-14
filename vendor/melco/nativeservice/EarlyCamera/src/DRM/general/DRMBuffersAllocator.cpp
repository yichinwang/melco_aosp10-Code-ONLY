/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRMBuffersAllocator.h"

#include "DRM/DRMConstants.h"
#include "Log/LogConstants.h"

#include <string.h>
#include <sys/mman.h>
#include <unistd.h>

/* edrm headers */
#include <drm.h>
#include <drm/msm_drm.h>
#include <drm_fourcc.h>
#include <libdrm_macros.h>
#include <xf86drm.h>
#include <xf86drmMode.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

DRMBuffersAllocator::DRMBuffersAllocator(
    std::shared_ptr<VideoBuffersHolder<IonBufferDRMObject>> buffersHolder)
    : mDeviceFD(-1)
    , mIonDevice(ION_NODE)
    , mBuffersHolder(buffersHolder)
{
}

DRMBuffersAllocator::~DRMBuffersAllocator() { mIonDevice.freeDevice(); }

bool DRMBuffersAllocator::setDeviceData(int deviceFD)
{
    bool result = false;
    if (mDeviceFD == -1) {
        mDeviceFD = deviceFD;
        result = true;
    }
    return result;
}

bool DRMBuffersAllocator::allocateBuffers(const IColorFormatInfo& colorFormat,
                                          const Resolution16_t& resolution,
                                          uint8_t buffersNum)
{
    bool result = true;
    int ionMapFd = -1;
    void* mappedPtr = nullptr;
    unsigned int handle = 0;
    uint32_t fbid = 0;
    size_t calculatedSize = colorFormat.getCalculatedSize(resolution);
    do {
        if (buffersNum > ION_MAX_ALLOWED_VIDEO_BUFFERS || !buffersNum) {
            result = false;
            EarlyLogW("DRMBuffersAllocator::AllocateBuffers: ION_MAX_ALLOWED_VIDEO_BUFFERS "
                      "exceeded or no buffers to allocate");
            break;
        }

        if (!calculatedSize) {
            result = false;
            EarlyLogW("DRMBuffersAllocator::AllocateBuffers: Wrong buffer size");
            break;
        }

        if (!mBuffersHolder) {
            result = false;
            EarlyLogW("DRMBuffersAllocator::AllocateBuffers: No mBuffersHolder");
            break;
        }

        if (mDeviceFD < 0) {
            result = false;
            EarlyLogW("DRMBuffersAllocator::AllocateBuffers: No device file descriptor set");
            break;
        }

        if (!mIonDevice.openDevice()) {
            result = false;
            EarlyLogW("DRMBuffersAllocator::AllocateBuffers: Can't init ION Device");
            break;
        }

        for (int i = 0; i < buffersNum; i++) {
            // file descriptor of ION allocated buffer
            ionMapFd = mIonDevice.AllocateMemoryBuffer(calculatedSize);

            if (ionMapFd < 0) {
                EarlyLogW(
                    "DRMBuffersAllocator::AllocateBuffers: failed to allocate memory from ion: %zu",
                    colorFormat.getColorFormat());
                result = false;
                break;
            }

            // convert to handle for DRM frame buffer
            if (!linkIonFDToDrmHandle(ionMapFd, handle)) {
                result = false;
                EarlyLogW("DRMBuffersAllocator::AllocateBuffers : Failed to retrieve handle");
                break;
            }

            mappedPtr =
                drm_mmap(0, calculatedSize, PROT_READ | PROT_WRITE, MAP_SHARED, ionMapFd, 0);
            if (mappedPtr == MAP_FAILED) {
                mappedPtr = NULL;
                result = false;
                EarlyLogW("DRMBuffersAllocator::AllocateBuffers : Failed to map");
                break;
            }

            if (!addDRMFrameBuffer(handle, fbid, colorFormat, resolution)) {
                result = false;
                EarlyLogW("DRMBuffersAllocator::AllocateBuffers : Failed to allocate frame buffer");
                break;
            }

            uint8_t idx = mBuffersHolder->getSize();
            mBuffersHolder->addBufferObject(IonBufferDRMObject(
                idx, ionMapFd, mappedPtr, colorFormat.copy(), resolution, handle, fbid));

            EarlyLogI("DRMBuffersAllocator::AllocateBuffers : Added buffer size %d [%d, %d] with "
                      "ionMapFd = %d and fbid = %d",
                      colorFormat.getColorFormat(), resolution.width, resolution.height, ionMapFd,
                      fbid);
        }

        mIonDevice.freeDevice();
    } while (false);

    if (result) {
        auto drmBuffers = mBuffersHolder->getBuffers();
        for (auto& buffer : drmBuffers) {
            buffer.fillWithColor(DRM_COLOR_ARGB_NONE);
        }
    }
    else {
        EarlyLogE("DRMBuffersAllocator::AllocateBuffers : Could not allocate display buffers\n");
        if (mBuffersHolder)
            freeBuffers();
    }

    return result;
}

bool DRMBuffersAllocator::freeBuffers()
{
    if (mBuffersHolder) {
        std::vector<IonBufferDRMObject> buffers = mBuffersHolder->getBuffers();

        for (unsigned int i = 0; i < buffers.size(); i++) {
            if (mDeviceFD > 0)
                drmModeRmFB(mDeviceFD, buffers[i].getFrameBufferId());

            void* pointer = buffers[i].getMappedPointer();
            if (pointer)
                SYS_CALL_MUNMAP(pointer, buffers[i].getSize());

            int ionFD = buffers[i].getIonMapFD();
            if (ionFD != -1)
                SYS_CALL_CLOSE(ionFD);
        }

        mBuffersHolder->clearBufferObjects();
    }
    return true;
}

bool DRMBuffersAllocator::linkIonFDToDrmHandle(int ionMapFD, unsigned int& handle)
{
    int ret = 0;
    bool result = true;

    struct drm_prime_handle prime_req;
    prime_req.fd = ionMapFD;

    ret = drmIoctl(mDeviceFD, DRM_IOCTL_PRIME_FD_TO_HANDLE, &prime_req);
    if (ret) {
        EarlyLogW("DRMBuffersAllocator::AllocateBuffers: Failed get prime handle: %d\n", ret);
        result = false;
    }
    else {
        handle = prime_req.handle;
    }

    return result;
}

bool DRMBuffersAllocator::addDRMFrameBuffer(unsigned int handle,
                                            uint32_t& fbid,
                                            const IColorFormatInfo& colorFormat,
                                            const Resolution16_t& resolution)
{
    int ret = 0;
    bool result = true;

    unsigned int handles[4] = {}, pitches[4] = {}, offsets[4] = {};

    handles[0] = handle;
    pitches[0] = colorFormat.getCalculatedStride(resolution.width);
    offsets[0] = 0;

    ret = drmModeAddFB2(mDeviceFD, resolution.width, resolution.height,
                        colorFormat.getColorFormat(), handles, pitches, offsets, &fbid, 0);

    if (ret) {
        result = false;
        EarlyLogW("DRMBuffersAllocator::addFB: Cannot create framebuffer for "
                  "device %d, ret = %d\n",
                  mDeviceFD, ret);
    }

    return result;
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
