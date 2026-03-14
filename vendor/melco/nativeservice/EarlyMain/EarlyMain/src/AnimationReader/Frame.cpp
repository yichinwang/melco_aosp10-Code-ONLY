/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Frame.h"
#include "LogConstants.h"
#include <EarlyLog.h>

#include <new>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

Frame::Frame(uint32_t frameSize, uint32_t padSize, std::unique_ptr<uint8_t[]> data)
    : mSize{frameSize}
    , mPadSize{padSize}
    , mData{std::move(data)}
{
}

uint32_t Frame::getSize() const { return mSize; }

uint32_t Frame::getPadSize() const { return mPadSize; }

uint8_t* Frame::getData() { return mData.get(); }

const uint8_t* Frame::getData() const { return mData.get(); }

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
