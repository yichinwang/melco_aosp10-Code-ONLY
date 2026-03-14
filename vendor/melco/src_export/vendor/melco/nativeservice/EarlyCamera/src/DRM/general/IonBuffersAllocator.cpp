/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IonBuffersAllocator.h"

#include "DRM/DRMConstants.h"
#include "Log/LogConstants.h"

#include <string.h>
#include <sys/mman.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

IonBuffersAllocator::IonBuffersAllocator(
    std::shared_ptr<VideoBuffersHolder<IonBufferMemObject>> buffers)
    : mIonDevice(ION_NODE)
    , mBuffersHolder(buffers)
{
}

IonBuffersAllocator::~IonBuffersAllocator() { mIonDevice.freeDevice(); }

bool IonBuffersAllocator::allocateBuffers(const IColorFormatInfo& colorFormat,
                                          const Resolution16_t& resolution,
                                          uint8_t buffersNum)
{
    bool result = true;
    int ionMapFD = -1;
    void* mapPtr = nullptr;

    do {
        if (buffersNum > ION_MAX_ALLOWED_VIDEO_BUFFERS) {
            result = false;
            EarlyLogW(
                "IonBuffersAllocator::allocateBuffers: ION_MAX_ALLOWED_VIDEO_BUFFERS exceeded");
            break;
        }

        if (!mBuffersHolder) {
            result = false;
            EarlyLogW("IonBuffersAllocator::allocateBuffers: No mBuffersHolder");
            break;
        }

        if (!mIonDevice.openDevice()) {
            result = false;
            EarlyLogW("IonBuffersAllocator::allocateBuffers: Can't init ION Device");
            break;
        }

        for (int i = 0; i < buffersNum; i++) {
            ionMapFD = mIonDevice.AllocateMemoryBuffer(colorFormat.getCalculatedSize(resolution));

            if (ionMapFD < 0) {
                EarlyLogW("IonBuffersAllocator::allocateBuffers: failed to allocate memory from "
                          "ion: %zu",
                          colorFormat.getColorFormat());
                result = false;
                break;
            }

            // map to memory
            mapPtr = SYS_CALL_MMAP(nullptr, colorFormat.getCalculatedSize(resolution),
                                   PROT_READ | PROT_WRITE, MAP_SHARED, ionMapFD, 0);

            if (mapPtr == nullptr) {
                EarlyLogW("IonBuffersAllocator::allocateBuffers: failed to map memory from ion");
                result = false;
                break;
            }

            uint8_t idx = mBuffersHolder->getSize();
            mBuffersHolder->addBufferObject(
                IonBufferMemObject(idx, ionMapFD, mapPtr, colorFormat.copy(), resolution));
        }

        mIonDevice.freeDevice();
    } while (false);

    return result;
}

bool IonBuffersAllocator::freeBuffers()
{
    if (mBuffersHolder) {
        std::vector<IonBufferMemObject> buffers = mBuffersHolder->getBuffers();

        for (unsigned int i = 0; i < buffers.size(); i++) {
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

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
