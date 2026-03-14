/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SplashLastFrameSource.h"
#include "Animation.h"
#include "Consts.h"
#include "FrameAllocator.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

SplashLastFrameSource::SplashLastFrameSource(const IAnimation& splash)
{
    const auto& splashHeader = splash.getHeader();
    auto splashLastFrameHeader = std::make_unique<Header>(splashHeader);
    splashLastFrameHeader->numOfFrames = 1U;

    FrameAllocator frameAllocator;
    auto newFrame = frameAllocator.allocate(splashHeader.imageSize, 0);
    const auto& splashFrames = splash.getFrames();
    const auto& splashLastFrame = splashFrames[splashHeader.numOfFrames - 1U];
    std::copy(splashLastFrame->getData(), splashLastFrame->getData() + splashHeader.imageSize,
              newFrame->getData());

    std::vector<std::unique_ptr<IFrame>> frames;
    frames.push_back(std::move(newFrame));
    mSplashLastFrameAnimation =
        std::make_unique<Animation>(std::move(splashLastFrameHeader), std::move(frames));
}

const Header& SplashLastFrameSource::getHeader() const
{
    return mSplashLastFrameAnimation->getHeader();
}

const std::vector<std::unique_ptr<IFrame>>& SplashLastFrameSource::getFrames() const
{
    return mSplashLastFrameAnimation->getFrames();
}

std::vector<std::unique_ptr<IFrame>>& SplashLastFrameSource::getFrames()
{
    return mSplashLastFrameAnimation->getFrames();
}

SplashLastFrameSource::operator std::string() const { return common::LAST_SPLASH_FRAME_NAME; }

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
