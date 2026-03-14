/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FrameDecompressor.h"
#include "MockIAnimation.h"
#include "MockIFrameDecompressor.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::earlymain::impl;
using namespace ::testing;

class FrameDecompressorTest : public Test {
public:
    FrameDecompressorTest()
        : mMockIFrameDecompressor1{std::make_unique<NiceMock<MockIFrameDecompressor>>()}
        , mMockIFrameDecompressor1Ptr{mMockIFrameDecompressor1.get()}
        , mMockIFrameDecompressor2{std::make_unique<NiceMock<MockIFrameDecompressor>>()}
        , mMockIFrameDecompressor2Ptr{mMockIFrameDecompressor2.get()}
    {
        mFrameDecompressors.push_back(std::move(mMockIFrameDecompressor1));
        mFrameDecompressors.push_back(std::move(mMockIFrameDecompressor2));

        mFrameDecompressor = std::make_unique<FrameDecompressor>(std::move(mFrameDecompressors));
    }

protected:
    NiceMock<MockIAnimation> mMockIAnimation;

    std::unique_ptr<MockIFrameDecompressor> mMockIFrameDecompressor1;
    MockIFrameDecompressor* mMockIFrameDecompressor1Ptr;

    std::unique_ptr<MockIFrameDecompressor> mMockIFrameDecompressor2;
    MockIFrameDecompressor* mMockIFrameDecompressor2Ptr;

    std::vector<std::unique_ptr<IFrameDecompressor>> mFrameDecompressors;

    std::unique_ptr<FrameDecompressor> mFrameDecompressor;
};

TEST_F(FrameDecompressorTest,
       must_return_true_if_at_least_one_decompressor_processed_animation_successfully)
{
    EXPECT_CALL(*mMockIFrameDecompressor1Ptr, process(_)).WillOnce(Return(true));

    EXPECT_TRUE(mFrameDecompressor->process(mMockIAnimation));
}

TEST_F(FrameDecompressorTest, must_return_false_if_processing_failed_for_each_decompressor)
{
    EXPECT_FALSE(mFrameDecompressor->process(mMockIAnimation));
}
