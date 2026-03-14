/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IonBufferMemObject.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

IonBufferMemObject::IonBufferMemObject(uint8_t index,
                                       int ionMapFd,
                                       void* mapped_pointer,
                                       std::unique_ptr<IColorFormatInfo> colorFormat,
                                       const Resolution16_t& bufferResolution)
    : IonBufferObjectBase(index, ionMapFd, std::move(colorFormat), bufferResolution)
    , mMappedPointer{mapped_pointer}
{
}

void* IonBufferMemObject::getMappedPointer() const { return mMappedPointer; }

void IonBufferMemObject::fillWithColor(const uint32_t colorARGB)
{
    auto rowPtr = getMappedPointer();
    if (nullptr != rowPtr) {
        uint32_t* row_start = static_cast<uint32_t*>(rowPtr);

        size_t rowCount = getSize() / sizeof(uint32_t);
        for (size_t row = 0; row < rowCount; row++) {
            *row_start = colorARGB;
            row_start++;
        }
    }
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
