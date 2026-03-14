/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FrameReader.h"
#include "Header.h"
#include "MockIFrame.h"
#include "MockIFrameReader.h"
#include "MockIStorageDevice.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::earlymain::impl;
using namespace ::testing;

class FrameReaderTest : public Test {
public:
    FrameReaderTest()
        : mFrame1{std::make_unique<MockIFrame>()}
        , mFrame2{std::make_unique<MockIFrame>()}

        , mMockFrameReader1{std::make_unique<MockIFrameReader>()}
        , mMockFrameReader1Ptr{mMockFrameReader1.get()}

        , mMockFrameReader2{std::make_unique<MockIFrameReader>()}
        , mMockFrameReader2Ptr{mMockFrameReader2.get()}
    {
        mFrames.push_back(std::move(mFrame1));
        mFrames.push_back(std::move(mFrame2));
        mFrameNum = mFrames.size();

        mFrameReaders.push_back(std::move(mMockFrameReader1));
        mFrameReaders.push_back(std::move(mMockFrameReader2));

        mFrameReader = std::make_unique<FrameReader>(std::move(mFrameReaders));
    }

protected:
    MockIStorageDevice mMockIStorageDevice;

    std::unique_ptr<MockIFrame> mFrame1;
    std::unique_ptr<MockIFrame> mFrame2;
    std::vector<std::unique_ptr<IFrame>> mFrames;
    size_t mFrameNum;

    std::unique_ptr<MockIFrameReader> mMockFrameReader1;
    MockIFrameReader* mMockFrameReader1Ptr;

    std::unique_ptr<MockIFrameReader> mMockFrameReader2;
    MockIFrameReader* mMockFrameReader2Ptr;

    std::vector<std::unique_ptr<IFrameReader>> mFrameReaders;
    std::unique_ptr<FrameReader> mFrameReader;
};

TEST_F(FrameReaderTest, must_return_valid_frames_if_read_successful)
{
    EXPECT_CALL(*mMockFrameReader1Ptr, read(_, _)).WillOnce(Return(ByMove(std::move(mFrames))));
    auto frames = mFrameReader->read(mMockIStorageDevice, {});
    EXPECT_EQ(frames.size(), mFrameNum);
}

TEST_F(FrameReaderTest, must_return_empty_vector_if_read_failed)
{
    EXPECT_CALL(*mMockFrameReader1Ptr, read(_, _))
        .WillOnce(Return(ByMove(std::vector<std::unique_ptr<IFrame>>{})));
    EXPECT_CALL(*mMockFrameReader2Ptr, read(_, _))
        .WillOnce(Return(ByMove(std::vector<std::unique_ptr<IFrame>>{})));

    auto frames = mFrameReader->read(mMockIStorageDevice, {});
    EXPECT_TRUE(frames.empty());
}
