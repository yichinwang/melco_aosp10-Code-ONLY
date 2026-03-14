/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Rle24FrameDecompressor.h"
#include "Animation.h"
#include "Frame.h"
#include "FrameAllocator.h"
#include "MockIFrameAllocator.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <vector>

using namespace com::mitsubishielectric::ahu::earlymain::impl;
using namespace ::testing;

class Rle24FrameDecompressorTest : public Test {
public:
    Rle24FrameDecompressorTest()
        : mRle24FrameDecompressor{mFrameAllocator}
    {
        auto header = std::make_unique<Header>();
        header->compressionType = FrameCompressionType::COMPRESSION_TYPE_RLE24;
        header->numOfFrames = 1;
        header->width = 7;
        header->height = 1;

        const std::vector<uint8_t> rleData{0x81, 0x40, 0x02, 0x45, 0x01, 0x56,
                                           0x01, 0x67, 0x00, 0x03, 0x45, 0x00};

        auto compressedFrame = mFrameAllocator.allocate(rleData.size(), 0);
        memcpy(compressedFrame->getData(), rleData.data(), rleData.size());
        std::vector<std::unique_ptr<IFrame>> frames;
        frames.push_back(std::move(compressedFrame));

        mAnimation = std::make_unique<Animation>(std::move(header), std::move(frames));
    }

protected:
    FrameAllocator mFrameAllocator;
    NiceMock<MockIFrameAllocator> mMockIFrameAllocator;

    std::unique_ptr<Animation> mAnimation;

    Rle24FrameDecompressor mRle24FrameDecompressor;
};

TEST_F(Rle24FrameDecompressorTest, trigger_all_destructors_for_different_memory_types)
{
    auto rle24FrameDecompressor{std::make_unique<Rle24FrameDecompressor>(mFrameAllocator)};
}

TEST_F(Rle24FrameDecompressorTest, decompression_successful)
{
    EXPECT_TRUE(mRle24FrameDecompressor.process(*mAnimation));
}

TEST_F(Rle24FrameDecompressorTest, must_return_false_if_compression_type_is_not_Rle24)
{
    auto header = std::make_unique<Header>();
    header->compressionType = FrameCompressionType::COMPRESSION_TYPE_NONE;
    Animation animation{std::move(header), {}};

    EXPECT_FALSE(mRle24FrameDecompressor.process(animation));
}

TEST_F(Rle24FrameDecompressorTest,
       must_return_false_if_memory_allocation_for_decompressed_frame_failed)
{
    std::unique_ptr<IFrame> nullFrame;

    EXPECT_CALL(mMockIFrameAllocator, allocate(_, _))
        .WillOnce(Return(ByMove(std::move(nullFrame))));

    Rle24FrameDecompressor rle24FrameDecompressor{mMockIFrameAllocator};

    EXPECT_FALSE(rle24FrameDecompressor.process(*mAnimation));
}
