/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BlackScreenSource.h"
#include "Consts.h"
#include "FrameAllocator.h"
#include "IAnimation.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using namespace ::testing;

class BlackScreenSourceTest : public ::testing::Test {
public:
    BlackScreenSourceTest()
        : mBlackScreenSource(mFrameAllocator, mScreenWidth, mScreenHeight)
    {
    }

protected:
    uint32_t mScreenWidth = 1234;  /*rand val*/
    uint32_t mScreenHeight = 2345; /*rand val*/
    FrameAllocator mFrameAllocator;
    BlackScreenSource mBlackScreenSource;
};

TEST_F(BlackScreenSourceTest, black_screen_header_test)
{
    const auto& header = mBlackScreenSource.getHeader();
    EXPECT_EQ(header.fps, uint32_t(0));
    EXPECT_EQ(header.height, mScreenHeight);
    EXPECT_EQ(header.width, mScreenWidth);
    EXPECT_EQ(header.imageSize, mScreenWidth * mScreenHeight * common::BITS_PER_PIXEL);
    EXPECT_EQ(header.numOfFrames, size_t(1));
}

TEST_F(BlackScreenSourceTest, black_screen_header_test_incorrect_width)
{
    const uint32_t width{std::numeric_limits<std::uint32_t>::max()};
    const BlackScreenSource blackScreenSource{mFrameAllocator, width, mScreenHeight};

    const auto& header = blackScreenSource.getHeader();
    EXPECT_EQ(header.fps, uint32_t{0});
    EXPECT_EQ(header.height, mScreenHeight);
    EXPECT_EQ(header.width, width);
    EXPECT_EQ(header.imageSize, std::numeric_limits<std::uint32_t>::max());
    EXPECT_EQ(header.numOfFrames, size_t{1});
}

TEST_F(BlackScreenSourceTest, black_screen_const_frames_test)
{
    const BlackScreenSource blackScreenSource{mFrameAllocator, static_cast<uint32_t>(mScreenWidth),
                                              static_cast<uint32_t>(mScreenHeight)};
    const std::vector<std::unique_ptr<IFrame>>& frames = blackScreenSource.getFrames();
    const auto& header = blackScreenSource.getHeader();
    EXPECT_EQ(frames.size(), size_t(1));
    const auto& frame = frames[0];
    const uint8_t* data = frame->getData();
    for (uint32_t i = 0; i < header.imageSize; ++i) {
        EXPECT_EQ(data[i], uint8_t(0));
    }
}

TEST_F(BlackScreenSourceTest, black_screen_non_const_frames_test)
{
    std::vector<std::unique_ptr<IFrame>>& frames = mBlackScreenSource.getFrames();
    const auto& header = mBlackScreenSource.getHeader();
    EXPECT_EQ(frames.size(), size_t(1));
    const auto& frame = frames[0];
    const uint8_t* data = frame->getData();
    for (uint32_t i = 0; i < header.imageSize; ++i) {
        EXPECT_EQ(data[i], uint8_t(0));
    }
}

TEST_F(BlackScreenSourceTest, black_screen_string_test)
{
    std::string blackScreenSourceString = static_cast<std::string>(mBlackScreenSource);
    std::string expectedString = "BlackScreenSource";
    EXPECT_EQ(blackScreenSourceString, expectedString);
}

TEST_F(BlackScreenSourceTest, trigger_all_destructors_test)
{
    std::make_unique<BlackScreenSource>(mFrameAllocator, mScreenWidth, mScreenHeight);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
