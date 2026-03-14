/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SplashLastFrameSource.h"
#include "Animation.h"
#include "Consts.h"
#include "FrameAllocator.h"
#include <numeric>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using namespace ::testing;

class SplashLastFrameSourceTest : public ::testing::Test {
public:
    SplashLastFrameSourceTest()
        : mSplash{prepareAnimation(3)}
        , mSplashLastFrameSource(*mSplash)
    {
    }

protected:
    std::unique_ptr<IAnimation> prepareAnimation(uint32_t numberOfFrames)
    {
        auto animationHeader = std::make_unique<Header>();
        animationHeader->numOfFrames = numberOfFrames;
        animationHeader->imageSize = mScreenWidth * mScreenHeight * common::BITS_PER_PIXEL;
        animationHeader->width = mScreenWidth;
        animationHeader->height = mScreenHeight;
        std::vector<std::unique_ptr<IFrame>> frames;
        FrameAllocator frameAllocator;
        for (uint32_t iFrame = 0; iFrame < animationHeader->numOfFrames; ++iFrame) {
            auto frame = frameAllocator.allocate(animationHeader->imageSize, 0);
            std::iota(frame->getData(), frame->getData() + animationHeader->imageSize, iFrame);
            frames.push_back(std::move(frame));
        }
        return std::make_unique<Animation>(std::move(animationHeader), std::move(frames));
    }
    uint32_t mScreenWidth = 2345;
    uint32_t mScreenHeight = 1324;
    std::unique_ptr<IAnimation> mSplash;
    SplashLastFrameSource mSplashLastFrameSource;
};

TEST_F(SplashLastFrameSourceTest, splash_last_frame_header_test)
{
    const auto& header = mSplashLastFrameSource.getHeader();
    EXPECT_EQ(header.fps, uint32_t(0));
    EXPECT_EQ(header.height, mScreenHeight);
    EXPECT_EQ(header.width, mScreenWidth);
    EXPECT_EQ(header.imageSize, mScreenWidth * mScreenHeight * common::BITS_PER_PIXEL);
    EXPECT_EQ(header.numOfFrames, uint32_t(1));
}

TEST_F(SplashLastFrameSourceTest, splash_last_frame_const_frames_test)
{
    const SplashLastFrameSource splashLastFrameSource{*mSplash};
    const std::vector<std::unique_ptr<IFrame>>& frames = splashLastFrameSource.getFrames();
    const auto& header = splashLastFrameSource.getHeader();
    EXPECT_EQ(frames.size(), size_t(1));
    const auto& frame = frames[0];
    const uint8_t* data = frame->getData();
    for (uint32_t i = 0; i < header.imageSize; ++i) {
        EXPECT_EQ(data[i], static_cast<uint8_t>(i + 2));
    }
}

TEST_F(SplashLastFrameSourceTest, splash_last_frame_non_const_frames_test)
{
    std::vector<std::unique_ptr<IFrame>>& frames = mSplashLastFrameSource.getFrames();
    const auto& header = mSplashLastFrameSource.getHeader();
    EXPECT_EQ(frames.size(), size_t(1));
    const auto& frame = frames[0];
    const uint8_t* data = frame->getData();
    for (uint32_t i = 0; i < header.imageSize; ++i) {
        EXPECT_EQ(data[i], static_cast<uint8_t>(i + 2));
    }
}

TEST_F(SplashLastFrameSourceTest, splash_last_frame_string_test)
{
    std::string splashLastFrameSourceString = static_cast<std::string>(mSplashLastFrameSource);
    std::string expectedString = "SplashLastFrameSource";
    EXPECT_EQ(splashLastFrameSourceString, expectedString);
}

TEST_F(SplashLastFrameSourceTest, trigger_all_destructors_test)
{
    std::make_unique<SplashLastFrameSource>(*mSplash);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
