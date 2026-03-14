/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NonCompressedFrameReader.h"
#include "FrameAllocator.h"
#include "Header.h"
#include "MockIFrameAllocator.h"
#include "MockIStorageDevice.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::earlymain::impl;
using namespace ::testing;

class NonCompressedFrameReaderTest : public Test {
public:
    NonCompressedFrameReaderTest()
        : mNonCompressedFrameReader{mFrameAllocator}
    {
        ON_CALL(mMockIStorageDevice, read(_, _)).WillByDefault(Return(true));
    }

protected:
    NiceMock<MockIStorageDevice> mMockIStorageDevice;
    FrameAllocator mFrameAllocator;
    NonCompressedFrameReader mNonCompressedFrameReader;
};

TEST_F(NonCompressedFrameReaderTest, trigger_all_destructors_for_different_memory_types)
{
    auto nonCompressedFrameReader{std::make_unique<NonCompressedFrameReader>(mFrameAllocator)};
}

TEST_F(NonCompressedFrameReaderTest, read_frames_without_compression)
{
    Header header;
    header.compressionType = FrameCompressionType::COMPRESSION_TYPE_NONE;
    header.numOfFrames = 2;
    header.imageSize = 1024 * 768;

    auto frames = mNonCompressedFrameReader.read(mMockIStorageDevice, header);
    EXPECT_EQ(frames.size(), header.numOfFrames);
}

TEST_F(NonCompressedFrameReaderTest, must_return_empty_result_if_frames_are_deflate_compressed)
{
    Header header;
    header.compressionType = FrameCompressionType::COMPRESSION_TYPE_DEFLATE;
    header.numOfFrames = 2;
    header.imageSize = 1024 * 768;

    auto frames = mNonCompressedFrameReader.read(mMockIStorageDevice, header);
    EXPECT_TRUE(frames.empty());
}

TEST_F(NonCompressedFrameReaderTest, must_return_empty_result_if_frames_are_rle24_compressed)
{
    Header header;
    header.compressionType = FrameCompressionType::COMPRESSION_TYPE_RLE24;
    header.numOfFrames = 2;
    header.imageSize = 1024 * 768;

    auto frames = mNonCompressedFrameReader.read(mMockIStorageDevice, header);
    EXPECT_TRUE(frames.empty());
}

TEST_F(NonCompressedFrameReaderTest, must_return_empty_result_if_read_frame_failed)
{
    Header header;
    header.compressionType = FrameCompressionType::COMPRESSION_TYPE_NONE;
    header.numOfFrames = 2;
    header.imageSize = 1024 * 768;

    EXPECT_CALL(mMockIStorageDevice, read(_, _)).WillOnce(Return(false));

    auto frames = mNonCompressedFrameReader.read(mMockIStorageDevice, header);
    EXPECT_TRUE(frames.empty());
}

TEST_F(NonCompressedFrameReaderTest, must_return_empty_result_if_frame_memory_allocation_failed)
{
    Header header;
    header.compressionType = FrameCompressionType::COMPRESSION_TYPE_NONE;

    MockIFrameAllocator mockIFrameAllocator;
    std::unique_ptr<IFrame> nullFrame;
    EXPECT_CALL(mockIFrameAllocator, allocate(_, _)).WillOnce(Return(ByMove(std::move(nullFrame))));

    NonCompressedFrameReader nonCompressedFrameReader{mockIFrameAllocator};

    auto frames = nonCompressedFrameReader.read(mMockIStorageDevice, header);

    EXPECT_TRUE(frames.empty());
}
