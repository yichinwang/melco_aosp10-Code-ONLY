/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DrawManager.h"
#include "Animation.h"
#include "Consts.h"
#include "Frame.h"
#include "MockIAnimation.h"
#include <numeric>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using namespace ::testing;

class DrawManagerTest : public ::testing::Test {
public:
    DrawManagerTest()
    {
        std::unique_ptr<IAnimation> mockIAnimation = std::make_unique<MockIAnimation>();
        std::unique_ptr<IAnimation> mockISplash = std::make_unique<MockIAnimation>();
        mMockIAnimation = mockIAnimation.get();
        mMockISplash = mockISplash.get();
        mDrawManager = std::make_unique<DrawManager>();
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
            std::iota(frame->getData(), frame->getData() + animationHeader->imageSize, 0);
            frames.push_back(std::move(frame));
        }
        return std::make_unique<Animation>(std::move(animationHeader), std::move(frames));
    }

    std::unique_ptr<IAnimation> prepareAnimation(uint32_t numberOfFrames,
                                                 const uint32_t screenWidth,
                                                 const uint32_t screenHeight)
    {
        auto animationHeader = std::make_unique<Header>();
        animationHeader->numOfFrames = numberOfFrames;
        animationHeader->imageSize = screenWidth * screenHeight * common::BITS_PER_PIXEL;
        animationHeader->width = screenWidth;
        animationHeader->height = screenHeight;
        std::vector<std::unique_ptr<IFrame>> frames;
        FrameAllocator frameAllocator;
        for (uint32_t iFrame = 0; iFrame < animationHeader->numOfFrames; ++iFrame) {
            auto frame = frameAllocator.allocate(animationHeader->imageSize, 0);
            std::iota(frame->getData(), frame->getData() + animationHeader->imageSize, 0);
            frames.push_back(std::move(frame));
        }
        return std::make_unique<Animation>(std::move(animationHeader), std::move(frames));
    }

    IAnimation* mMockISplash;
    IAnimation* mMockIAnimation;
    const uint32_t mScreenWidth = 1053;  // random value;
    const uint32_t mScreenHeight = 741;  // random value;
    std::unique_ptr<DrawManager> mDrawManager;
};

TEST_F(DrawManagerTest, clear_buffer_test)
{
    mDrawManager->setScreenSize(mScreenWidth, mScreenHeight);
    std::vector<uint8_t> testData;
    testData.resize(mScreenWidth * mScreenHeight * common::BITS_PER_PIXEL);
    std::iota(testData.begin(), testData.end(), 27);

    mDrawManager->clearBuffer(testData.data());
    for (const auto& element : testData) {
        EXPECT_EQ(element, uint8_t(0));
    }
}

TEST_F(DrawManagerTest, clear_buffer_test_incorrect_size)
{
    const uint32_t width{std::numeric_limits<uint32_t>::max()};
    mDrawManager->setScreenSize(static_cast<uint32_t>(width), mScreenHeight);
    const auto testSize{10};
    std::vector<uint8_t> testData(testSize);
    std::iota(testData.begin(), testData.end(), 0);

    mDrawManager->clearBuffer(testData.data());
    for (uint8_t i = 0; i < testSize; i++) {
        EXPECT_EQ(testData[i], i);
    }
}

TEST_F(DrawManagerTest, fill_buffer_with_frame_test)
{
    mDrawManager->setScreenSize(mScreenWidth, mScreenHeight);
    const auto& animation = prepareAnimation(1);
    const auto& frames = animation->getFrames();
    const auto& header = animation->getHeader();
    auto bufferPtr =
        std::make_unique<uint8_t[]>(mScreenWidth * mScreenHeight * common::BITS_PER_PIXEL);
    mDrawManager->fillBufferWithFrame(bufferPtr.get(), header, *frames[0].get());

    const auto& testData = bufferPtr.get();
    const auto& dataPtr = frames[0]->getData();
    for (uint32_t iPixel = 0; iPixel < header.imageSize; ++iPixel) {
        EXPECT_EQ(testData[iPixel], dataPtr[iPixel]);
    }
}

TEST_F(DrawManagerTest, fill_buffer_with_frame_incorrect_screen_width)
{
    const uint32_t screenWidth{5};  // must be less than "std::uint8_t::max() / second iteration
                                    // index (= 1) / common::BITS_PER_PIXEL
                                    // to stop loop after first iteration
    const uint32_t screenHeight{5};

    mDrawManager->setScreenSize(screenWidth, screenHeight);
    const auto& animation = prepareAnimation(1, screenWidth, screenHeight);
    const auto& frames = animation->getFrames();
    const auto& header = animation->getHeader();
    const uint32_t imgSize = screenWidth * screenHeight * common::BITS_PER_PIXEL;
    auto bufferPtr = std::make_unique<uint8_t[]>(imgSize);
    std::fill(bufferPtr.get(), bufferPtr.get() + imgSize, 0);

    mDrawManager->fillBufferWithFrame(bufferPtr.get(), header, *frames[0].get());

    const auto& testData = bufferPtr.get();
    const auto& dataPtr = frames[0]->getData();

    // first iteration for height must be filled
    for (uint32_t iPixel = 0; iPixel < header.width * common::BITS_PER_PIXEL; ++iPixel) {
        EXPECT_EQ(testData[iPixel], dataPtr[iPixel]);
    }

    // next iteration must be skiped due to wrong screenWidth
    for (uint32_t iPixel = header.width * common::BITS_PER_PIXEL; iPixel < header.imageSize;
         ++iPixel) {
        EXPECT_NE(testData[iPixel], dataPtr[iPixel]);
    }
}

TEST_F(DrawManagerTest, fill_buffer_with_frame_incorrect_header_width)
{
    const uint32_t screenWidth{90};  // greater than uint8t::max / 1 / BITS_PER_PIXEL
    const uint32_t screenHeight{5};  // must be less than "std::uint8_t::max() / second iteration
    // index (= 1) / common::BITS_PER_PIXEL
    // to stop loop after first iteration in header.width size check

    mDrawManager->setScreenSize(screenWidth, screenHeight);
    const auto& animation = prepareAnimation(1, 5, screenHeight);
    const auto& frames = animation->getFrames();
    const auto& header = animation->getHeader();
    const uint32_t imgSize = screenWidth * screenHeight * common::BITS_PER_PIXEL;
    auto bufferPtr = std::make_unique<uint8_t[]>(imgSize);
    std::fill(bufferPtr.get(), bufferPtr.get() + imgSize, 0);

    mDrawManager->fillBufferWithFrame(bufferPtr.get(), header, *frames[0].get());

    const auto& testData = bufferPtr.get();
    const auto& dataPtr = frames[0]->getData();

    // first iteration for height must be filled
    for (uint32_t iPixel = 0; iPixel < header.width * common::BITS_PER_PIXEL; ++iPixel) {
        EXPECT_EQ(testData[iPixel], dataPtr[iPixel]);
    }

    // next iteration must be skiped due to wrong header width
    for (uint32_t iPixel = header.width * common::BITS_PER_PIXEL; iPixel < header.imageSize;
         ++iPixel) {
        EXPECT_NE(testData[iPixel], dataPtr[iPixel]);
    }
}

TEST_F(DrawManagerTest, get_screen_size_test)
{
    mDrawManager->setScreenSize(mScreenWidth, mScreenHeight);
    const auto screenSize = mDrawManager->getScreenSize();
    EXPECT_EQ(screenSize.first, mScreenWidth);
    EXPECT_EQ(screenSize.second, mScreenHeight);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
