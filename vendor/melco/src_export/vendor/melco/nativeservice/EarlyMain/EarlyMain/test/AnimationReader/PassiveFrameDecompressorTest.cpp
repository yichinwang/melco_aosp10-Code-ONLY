/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PassiveFrameDecompressor.h"
#include "Animation.h"
#include "Frame.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::earlymain::impl;
using namespace ::testing;

class PassiveFrameDecompressorTest : public Test {
public:
    PassiveFrameDecompressorTest()
        : mHeader{std::make_unique<Header>()}
        , mHeaderPtr{mHeader.get()}
    {
        mHeader->compressionType = FrameCompressionType::COMPRESSION_TYPE_NONE;
        mAnimation = std::make_unique<Animation>(std::move(mHeader), std::move(mFrames));
    }

protected:
    std::unique_ptr<Header> mHeader;
    Header* mHeaderPtr;
    std::vector<std::unique_ptr<IFrame>> mFrames;
    std::unique_ptr<Animation> mAnimation;

    PassiveFrameDecompressor mPassiveFrameDecompressor;
};

TEST_F(PassiveFrameDecompressorTest, trigger_all_destructors_for_different_memory_types)
{
    auto passiveFrameDecompressor{std::make_unique<PassiveFrameDecompressor>()};
}

TEST_F(PassiveFrameDecompressorTest, must_return_true_for_noncompressed_frames)
{
    EXPECT_TRUE(mPassiveFrameDecompressor.process(*mAnimation));
}

TEST_F(PassiveFrameDecompressorTest, must_return_false_if_compression_type_is_Deflate)
{
    mHeaderPtr->compressionType = FrameCompressionType::COMPRESSION_TYPE_DEFLATE;
    EXPECT_FALSE(mPassiveFrameDecompressor.process(*mAnimation));
}

TEST_F(PassiveFrameDecompressorTest, must_return_false_if_compression_type_is_Rle24)
{
    mHeaderPtr->compressionType = FrameCompressionType::COMPRESSION_TYPE_RLE24;
    EXPECT_FALSE(mPassiveFrameDecompressor.process(*mAnimation));
}
