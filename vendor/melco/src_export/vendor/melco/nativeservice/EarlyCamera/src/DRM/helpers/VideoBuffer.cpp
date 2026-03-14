/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VideoBuffer.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

VideoBuffer::VideoBuffer()
    : mIonMapFD{0}
    , mSize{0}
    , mStride{0}
{
}

uint32_t VideoBuffer::getFD() { return mIonMapFD; }

size_t VideoBuffer::getSize() { return mSize; }

unsigned int VideoBuffer::getStride() { return mStride; }

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
