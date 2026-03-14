/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DeflateFrameDecompressor.h"
#include "Animation.h"
#include "Frame.h"
#include "FrameAllocator.h"
#include "MockIFrameAllocator.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::earlymain::impl;
using namespace ::testing;

class DeflateFrameDecompressorTest : public Test {
public:
    DeflateFrameDecompressorTest()
        : mDeflateFrameDecompressor{mFrameAllocator}
    {
        auto header = std::make_unique<Header>();
        header->compressionType = FrameCompressionType::COMPRESSION_TYPE_DEFLATE;
        header->numOfFrames = 2;
        header->width = 1024;
        header->height = 768;

        std::vector<std::unique_ptr<IFrame>> frames;
        frames.push_back(mFrameAllocator.allocate(500, 12));
        frames.push_back(mFrameAllocator.allocate(1000, 24));

        mAnimation = std::make_unique<Animation>(std::move(header), std::move(frames));
    }

protected:
    FrameAllocator mFrameAllocator;
    MockIFrameAllocator mMockIFrameAllocator;

    std::unique_ptr<Animation> mAnimation;

    DeflateFrameDecompressor mDeflateFrameDecompressor;
};

TEST_F(DeflateFrameDecompressorTest, trigger_all_destructors_for_different_memory_types)
{
    auto deflateFrameDecompressor{std::make_unique<DeflateFrameDecompressor>(mFrameAllocator)};
}

TEST_F(DeflateFrameDecompressorTest, decompression_successful)
{
    EXPECT_TRUE(mDeflateFrameDecompressor.process(*mAnimation));
}

TEST_F(DeflateFrameDecompressorTest, must_return_false_if_compression_type_is_not_Deflate)
{
    auto header = std::make_unique<Header>();
    header->compressionType = FrameCompressionType::COMPRESSION_TYPE_NONE;
    Animation animation{std::move(header), {}};

    EXPECT_FALSE(mDeflateFrameDecompressor.process(animation));
}

TEST_F(DeflateFrameDecompressorTest,
       must_return_false_if_memory_allocation_for_decompressed_frame_failed)
{
    MockIFrameAllocator mockIFrameAllocator;
    std::unique_ptr<IFrame> nullFrame;

    EXPECT_CALL(mockIFrameAllocator, allocate(_, _)).WillOnce(Return(ByMove(std::move(nullFrame))));

    DeflateFrameDecompressor deflateFrameDecompressor{mockIFrameAllocator};

    EXPECT_FALSE(deflateFrameDecompressor.process(*mAnimation));
}

TEST_F(DeflateFrameDecompressorTest, must_return_false_if_animation_width_is_zero)
{
    auto headerInvalid = std::make_unique<Header>();
    headerInvalid->compressionType = FrameCompressionType::COMPRESSION_TYPE_DEFLATE;
    headerInvalid->numOfFrames = 1;
    headerInvalid->width = 0;
    headerInvalid->height = 768;

    std::vector<std::unique_ptr<IFrame>> frames;
    frames.push_back(mFrameAllocator.allocate(1000, 24));

    std::unique_ptr<Animation> invalidAnimation =
        std::make_unique<Animation>(std::move(headerInvalid), std::move(frames));
    EXPECT_FALSE(mDeflateFrameDecompressor.process(*invalidAnimation));
}

TEST_F(DeflateFrameDecompressorTest, must_return_false_if_animation_heigh_is_zero)
{
    auto headerInvalid = std::make_unique<Header>();
    headerInvalid->compressionType = FrameCompressionType::COMPRESSION_TYPE_DEFLATE;
    headerInvalid->numOfFrames = 1;
    headerInvalid->width = 1024;
    headerInvalid->height = 0;

    std::vector<std::unique_ptr<IFrame>> frames;
    frames.push_back(mFrameAllocator.allocate(500, 12));

    std::unique_ptr<Animation> invalidAnimation =
        std::make_unique<Animation>(std::move(headerInvalid), std::move(frames));
    EXPECT_FALSE(mDeflateFrameDecompressor.process(*invalidAnimation));
}

TEST_F(DeflateFrameDecompressorTest, must_return_false_if_animation_width_height_are_too_long)
{
    auto headerInvalid = std::make_unique<Header>();
    headerInvalid->compressionType = FrameCompressionType::COMPRESSION_TYPE_DEFLATE;
    headerInvalid->numOfFrames = 1;
    headerInvalid->width = std::numeric_limits<std::uint32_t>::max();
    headerInvalid->height = std::numeric_limits<std::uint32_t>::max() / 2;

    std::vector<std::unique_ptr<IFrame>> frames;
    frames.push_back(mFrameAllocator.allocate(500, 12));

    std::unique_ptr<Animation> invalidAnimation =
        std::make_unique<Animation>(std::move(headerInvalid), std::move(frames));
    EXPECT_FALSE(mDeflateFrameDecompressor.process(*invalidAnimation));
}
