/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Animation.h"
#include "Header.h"
#include "MockIFrame.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <cstring>

using namespace com::mitsubishielectric::ahu::earlymain::impl;
using namespace ::testing;

class AnimationTest : public Test {
public:
    AnimationTest()
        : mHeader{std::make_unique<Header>()}
        , mHeaderPtr{mHeader.get()}
        , mFrame1{std::make_unique<MockIFrame>()}
        , mFrame2{std::make_unique<MockIFrame>()}
    {
        mFrames.push_back(std::move(mFrame1));
        mFrames.push_back(std::move(mFrame2));
        mFrameNum = mFrames.size();

        strcpy(mHeaderPtr->magic, LOGO_IMG_MAGIC);
        mHeaderPtr->displayId = 0;
        mHeaderPtr->width = 1024;
        mHeaderPtr->height = 768;
        mHeaderPtr->fps = 30;
        mHeaderPtr->numOfFrames = 1;
        mHeaderPtr->compressionType = FrameCompressionType::COMPRESSION_TYPE_DEFLATE;
        mHeaderPtr->numOfBlocks = 600;
        mHeaderPtr->imageSize = 1024 * 768;
        mHeaderPtr->offset = 0;
    }

protected:
    std::unique_ptr<Header> mHeader;
    Header* mHeaderPtr;

    std::unique_ptr<MockIFrame> mFrame1;
    std::unique_ptr<MockIFrame> mFrame2;
    std::vector<std::unique_ptr<IFrame>> mFrames;
    size_t mFrameNum;
};

TEST_F(AnimationTest, must_return_valid_header)
{
    Animation animation{std::move(mHeader), std::move(mFrames)};
    auto header = animation.getHeader();

    EXPECT_STREQ(header.magic, mHeaderPtr->magic);
    EXPECT_EQ(header.displayId, mHeaderPtr->displayId);
    EXPECT_EQ(header.width, mHeaderPtr->width);
    EXPECT_EQ(header.height, mHeaderPtr->height);
    EXPECT_EQ(header.fps, mHeaderPtr->fps);
    EXPECT_EQ(header.numOfFrames, mHeaderPtr->numOfFrames);
    EXPECT_EQ(header.compressionType, mHeaderPtr->compressionType);
    EXPECT_EQ(header.numOfBlocks, mHeaderPtr->numOfBlocks);
    EXPECT_EQ(header.imageSize, mHeaderPtr->imageSize);
    EXPECT_EQ(header.offset, mHeaderPtr->offset);
}

TEST_F(AnimationTest, must_return_valid_frames)
{
    Animation animation{std::move(mHeader), std::move(mFrames)};
    std::vector<std::unique_ptr<IFrame>>& frames = animation.getFrames();

    EXPECT_EQ(frames.size(), mFrameNum);
}

TEST_F(AnimationTest, must_return_valid_const_frames)
{
    const Animation animation{std::move(mHeader), std::move(mFrames)};
    const std::vector<std::unique_ptr<IFrame>>& frames = animation.getFrames();

    EXPECT_EQ(frames.size(), mFrameNum);
}

TEST_F(AnimationTest, convert_to_string_must_return_valid_string)
{
    const Animation animation{std::move(mHeader), std::move(mFrames)};
    const std::string expectedString{"1024x768, 30 fps, 1 frames (786432b), compression type 2"};

    EXPECT_EQ(static_cast<std::string>(animation), expectedString);
}
