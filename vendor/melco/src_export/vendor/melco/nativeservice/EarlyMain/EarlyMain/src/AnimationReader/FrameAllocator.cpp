/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FrameAllocator.h"
#include "Frame.h"
#include "LogConstants.h"
#include <EarlyLog.h>

#include <new>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

// LCOV_EXCL_START - this is external dependency and it's hard to simulate/test

std::unique_ptr<IFrame> FrameAllocator::allocate(uint32_t frameSize, uint32_t padSize) const
{
    std::unique_ptr<Frame> frame{nullptr};
    if (frameSize != 0U) {
        auto buffer = std::unique_ptr<uint8_t[]>{new (std::nothrow) uint8_t[frameSize]};

        if (buffer != nullptr) {
            frame = std::unique_ptr<Frame>(new Frame(frameSize, padSize, std::move(buffer)));
        }
        else {
            common::EarlyLogE(EARLYMAIN_TAG,
                              "FrameAllocator::allocate: memory allocation (%ub) failed",
                              frameSize);
        }
    }

    return frame;
}

// LCOV_EXCL_STOP

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
