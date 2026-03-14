/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IonBufferDRMObject.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

IonBufferDRMObject::IonBufferDRMObject(uint8_t index,
                                       int ionMapFd,
                                       void* mapped_pointer,
                                       std::unique_ptr<IColorFormatInfo> colorFormat,
                                       const Resolution16_t& bufferResolution,
                                       unsigned int handle,
                                       uint32_t frameBufferId)
    : IonBufferMemObject(index, ionMapFd, mapped_pointer, std::move(colorFormat), bufferResolution)
    , mHandle{handle}
    , mFrameBufferId{frameBufferId}
{
}

unsigned int IonBufferDRMObject::getHandle() const { return mHandle; }

uint32_t IonBufferDRMObject::getFrameBufferId() const { return mFrameBufferId; }

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
