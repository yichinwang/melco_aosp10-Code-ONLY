/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AnimationReader.h"
#include "MockIFrame.h"
#include "MockIFrameDecompressor.h"
#include "MockIFrameReader.h"
#include "MockIHeaderReader.h"
#include "MockIStorageDevice.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::earlymain::impl;
using namespace ::testing;

class AnimationReaderTest : public Test {
public:
    AnimationReaderTest()
        : mHeader{std::make_unique<Header>()}
        , mHeaderPtr{mHeader.get()}
        , mFrame1{std::make_unique<NiceMock<MockIFrame>>()}
        , mFrame2{std::make_unique<NiceMock<MockIFrame>>()}
        , mAnimationReader{mMockIStorageDevice, mMockIStorageDevice, mMockIHeaderReader,
                           mMockIFrameReader, mMockIFrameDecompressor}
    {
        mFrames.push_back(std::move(mFrame1));
        mFrames.push_back(std::move(mFrame2));
        mHeaderPtr->numOfFrames = mFrames.size();

        ON_CALL(mMockIStorageDevice, open()).WillByDefault(Return(true));
        ON_CALL(mMockIStorageDevice, setPosition(_)).WillByDefault(Return(true));
        ON_CALL(mMockIStorageDevice, seekForward(_)).WillByDefault(Return(true));
        ON_CALL(mMockIHeaderReader, read(_)).WillByDefault(Return(ByMove(std::move(mHeader))));
        ON_CALL(mMockIFrameReader, read(_, _)).WillByDefault(Return(ByMove(std::move(mFrames))));
        ON_CALL(mMockIFrameDecompressor, process(_)).WillByDefault(Return(true));
    }

protected:
    std::unique_ptr<Header> mHeader;
    Header* mHeaderPtr;
    std::vector<std::unique_ptr<IFrame>> mFrames;

    NiceMock<MockIStorageDevice> mMockIStorageDevice;
    NiceMock<MockIHeaderReader> mMockIHeaderReader;
    NiceMock<MockIFrameReader> mMockIFrameReader;
    NiceMock<MockIFrameDecompressor> mMockIFrameDecompressor;
    std::unique_ptr<NiceMock<MockIFrame>> mFrame1;
    std::unique_ptr<NiceMock<MockIFrame>> mFrame2;

    AnimationReader mAnimationReader;
};

TEST_F(AnimationReaderTest, trigger_all_destructors_for_different_memory_types)
{
    auto animationReader = std::make_unique<AnimationReader>(
        mMockIStorageDevice, mMockIStorageDevice, mMockIHeaderReader, mMockIFrameReader,
        mMockIFrameDecompressor);
}

TEST_F(AnimationReaderTest, read_startup_animation)
{
    auto animation = mAnimationReader.readStartupAnimation();
    EXPECT_TRUE(animation != nullptr);
}

TEST_F(AnimationReaderTest, read_splash_animation)
{
    auto animation = mAnimationReader.readSplashAnimation();
    EXPECT_TRUE(animation != nullptr);
}

TEST_F(AnimationReaderTest, must_return_nullptr_if_startup_device_cannot_be_opened)
{
    EXPECT_CALL(mMockIStorageDevice, open()).WillOnce(Return(false));
    auto animation = mAnimationReader.readStartupAnimation();
    EXPECT_TRUE(animation == nullptr);
}

TEST_F(AnimationReaderTest, must_return_nullptr_if_splash_device_cannot_be_opened)
{
    EXPECT_CALL(mMockIStorageDevice, open()).WillOnce(Return(false));
    auto animation = mAnimationReader.readSplashAnimation();
    EXPECT_TRUE(animation == nullptr);
}

TEST_F(AnimationReaderTest, must_return_nullptr_if_header_read_failed)
{
    EXPECT_CALL(mMockIHeaderReader, read(_)).WillOnce(Return(ByMove(nullptr)));
    auto animation = mAnimationReader.readStartupAnimation();
    EXPECT_TRUE(animation == nullptr);
}

TEST_F(AnimationReaderTest, must_return_nullptr_if_wrong_number_of_frames_were_read)
{
    std::vector<std::unique_ptr<IFrame>> empty;
    EXPECT_CALL(mMockIFrameReader, read(_, _)).WillOnce(Return(ByMove(std::move(empty))));
    auto animation = mAnimationReader.readStartupAnimation();
    EXPECT_TRUE(animation == nullptr);
}

TEST_F(AnimationReaderTest, must_return_nullptr_if_frame_decompression_failed)
{
    EXPECT_CALL(mMockIFrameDecompressor, process(_)).WillOnce(Return(false));
    auto animation = mAnimationReader.readStartupAnimation();
    EXPECT_TRUE(animation == nullptr);
}
