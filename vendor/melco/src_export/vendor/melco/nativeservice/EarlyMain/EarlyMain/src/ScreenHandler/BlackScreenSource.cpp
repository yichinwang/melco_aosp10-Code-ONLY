/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BlackScreenSource.h"
#include "Animation.h"
#include "Consts.h"
#include "FrameAllocator.h"
#include <EarlyLog.h>
#include <LogConstants.h>
#include <limits>
#include <stdint.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

BlackScreenSource::BlackScreenSource(IFrameAllocator& frameAllocator,
                                     uint32_t width,
                                     uint32_t height)
    : mFrameAllocator{frameAllocator}
{
    auto blackScreeenHeader = std::make_unique<Header>();
    blackScreeenHeader->fps = 0U;
    blackScreeenHeader->height = height;
    blackScreeenHeader->width = width;

    if (width > (std::numeric_limits<std::uint32_t>::max() / height) / common::BITS_PER_PIXEL) {
        common::EarlyLogE(EARLYMAIN_TAG,
                          "BlackScreenSource::constructor:  width * height > uint32_t\n");
        blackScreeenHeader->imageSize = std::numeric_limits<std::uint32_t>::max();
    }
    else {
        blackScreeenHeader->imageSize = width * height * common::BITS_PER_PIXEL;
    }

    blackScreeenHeader->numOfFrames = 1;
    auto frame = mFrameAllocator.allocate(blackScreeenHeader->imageSize, 0);
    std::fill(frame->getData(), frame->getData() + frame->getSize(), 0);

    std::vector<std::unique_ptr<IFrame>> frames;
    frames.push_back(std::move(frame));
    mBlackScreen = std::make_unique<Animation>(std::move(blackScreeenHeader), std::move(frames));
}

const Header& BlackScreenSource::getHeader() const { return mBlackScreen->getHeader(); }

const std::vector<std::unique_ptr<IFrame>>& BlackScreenSource::getFrames() const
{
    return mBlackScreen->getFrames();
}

std::vector<std::unique_ptr<IFrame>>& BlackScreenSource::getFrames()
{
    return mBlackScreen->getFrames();
}

BlackScreenSource::operator std::string() const { return common::BLACK_SCREEN_NAME; }

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
