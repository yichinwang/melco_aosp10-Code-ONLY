/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IonBufferObjectBase.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

IonBufferObjectBase::IonBufferObjectBase(uint8_t index,
                                         int ionMapFd,
                                         std::unique_ptr<IColorFormatInfo> colorFormat,
                                         const Resolution16_t& bufferResolution)
    : mIndex{index}
    , mIonMapFd{ionMapFd}
    , mColorFormat{std::move(colorFormat)}
    , mBufferResolution{bufferResolution}
{
}

IonBufferObjectBase::IonBufferObjectBase(const IonBufferObjectBase& copy)
{
    this->mIndex = copy.mIndex;
    this->mIonMapFd = copy.mIonMapFd;
    this->mColorFormat = copy.mColorFormat->copy();
    this->mBufferResolution = copy.mBufferResolution;
}

int IonBufferObjectBase::getIonMapFD() const { return mIonMapFd; }

uint8_t IonBufferObjectBase::getIndex() const { return mIndex; }

size_t IonBufferObjectBase::getSize() const
{
    size_t result = 0;
    if (mColorFormat)
        result = mColorFormat->getCalculatedSize(mBufferResolution);
    return result;
}

size_t IonBufferObjectBase::getStride() const
{
    size_t result = 0;
    if (mColorFormat)
        result = mColorFormat->getCalculatedStride(mBufferResolution.width);
    return result;
}

Resolution16_t IonBufferObjectBase::getResolution() const { return mBufferResolution; }

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
