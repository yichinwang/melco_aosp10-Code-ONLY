/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CompressedFrameReader.h"
#include "FrameAllocator.h"
#include "Header.h"
#include "MockIFrame.h"
#include "MockIFrameAllocator.h"
#include "MockIStorageDevice.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using namespace com::mitsubishielectric::ahu::earlymain::impl;
using namespace ::testing;

class CompressedFrameReaderTest : public Test {
public:
    CompressedFrameReaderTest()
        : mSizeDataLen{sizeof(uint32_t)}
        , mFrameSize{1024}
        , mCompressedFrameReader{mFrameAllocator}
    {
        // Simulate reading of frame size or pad size
        ON_CALL(mMockIStorageDevice, read(_, mSizeDataLen))
            .WillByDefault([this](void* buffer, uint32_t) {
                const uint32_t size{this->mFrameSize};
                memcpy(buffer, &size, this->mSizeDataLen);
                return true;
            });

        // Simulate reading of frame data
        ON_CALL(mMockIStorageDevice, read(_, mFrameSize)).WillByDefault(Return(true));

        ON_CALL(mMockIStorageDevice, seekForward(_)).WillByDefault(Return(true));
        ON_CALL(mMockIStorageDevice, setPosition(_)).WillByDefault(Return(true));
    }

protected:
    const uint32_t mSizeDataLen;
    const uint32_t mFrameSize;

    NiceMock<MockIStorageDevice> mMockIStorageDevice;

    FrameAllocator mFrameAllocator;
    std::unique_ptr<MockIFrame> mMockIFrame;

    CompressedFrameReader mCompressedFrameReader;
};

TEST_F(CompressedFrameReaderTest, trigger_all_destructors_for_different_memory_types)
{
    auto compressedFrameReader{std::make_unique<CompressedFrameReader>(mFrameAllocator)};
}

TEST_F(CompressedFrameReaderTest, read_frames_with_deflate_compression)
{
    Header header;
    header.compressionType = FrameCompressionType::COMPRESSION_TYPE_DEFLATE;
    header.numOfFrames = 2;

    auto frames = mCompressedFrameReader.read(mMockIStorageDevice, header);
    EXPECT_EQ(frames.size(), header.numOfFrames);
}

TEST_F(CompressedFrameReaderTest, read_frames_with_rle24_compression)
{
    Header header;
    header.compressionType = FrameCompressionType::COMPRESSION_TYPE_RLE24;
    header.numOfFrames = 2;

    auto frames = mCompressedFrameReader.read(mMockIStorageDevice, header);
    EXPECT_EQ(frames.size(), header.numOfFrames);
}

TEST_F(CompressedFrameReaderTest, must_return_empty_result_if_frames_are_not_compressed)
{
    Header header;
    header.compressionType = FrameCompressionType::COMPRESSION_TYPE_NONE;
    header.numOfFrames = 2;

    auto frames = mCompressedFrameReader.read(mMockIStorageDevice, header);
    EXPECT_TRUE(frames.empty());
}

TEST_F(CompressedFrameReaderTest, must_return_empty_result_if_read_frame_size_failed)
{
    Header header;
    header.compressionType = FrameCompressionType::COMPRESSION_TYPE_DEFLATE;
    header.numOfFrames = 2;

    EXPECT_CALL(mMockIStorageDevice, read(_, mSizeDataLen)).WillOnce(Return(false));

    auto frames = mCompressedFrameReader.read(mMockIStorageDevice, header);
    EXPECT_TRUE(frames.empty());
}

TEST_F(CompressedFrameReaderTest, must_return_empty_result_if_read_pad_size_failed)
{
    Header header;
    header.compressionType = FrameCompressionType::COMPRESSION_TYPE_DEFLATE;
    header.numOfFrames = 2;

    EXPECT_CALL(mMockIStorageDevice, read(_, mSizeDataLen))
        .WillOnce(Return(true))    // read frame size
        .WillOnce(Return(false));  // read pad size

    auto frames = mCompressedFrameReader.read(mMockIStorageDevice, header);
    EXPECT_TRUE(frames.empty());
}

TEST_F(CompressedFrameReaderTest, must_return_empty_result_if_read_frame_failed)
{
    Header header;
    header.compressionType = FrameCompressionType::COMPRESSION_TYPE_DEFLATE;
    header.numOfFrames = 2;

    EXPECT_CALL(mMockIStorageDevice, read(_, _))
        .WillOnce([this](void* buffer, uint32_t) {
            const uint32_t size{this->mFrameSize};
            memcpy(buffer, &size, this->mSizeDataLen);
            return true;
        })                         // read frame size
        .WillOnce(Return(true))    // read pad size
        .WillOnce(Return(false));  // read frame

    auto frames = mCompressedFrameReader.read(mMockIStorageDevice, header);
    EXPECT_TRUE(frames.empty());
}

TEST_F(CompressedFrameReaderTest, must_return_empty_result_if_frame_memory_allocation_failed)
{
    Header header;
    header.compressionType = FrameCompressionType::COMPRESSION_TYPE_DEFLATE;

    MockIFrameAllocator mockIFrameAllocator;
    std::unique_ptr<IFrame> nullFrame;
    EXPECT_CALL(mockIFrameAllocator, allocate(_, _)).WillOnce(Return(ByMove(std::move(nullFrame))));

    CompressedFrameReader compressedFrameReader{mockIFrameAllocator};
    auto frames = compressedFrameReader.read(mMockIStorageDevice, header);

    EXPECT_TRUE(frames.empty());
}

TEST_F(CompressedFrameReaderTest, must_return_empty_result_if_seek_to_the_next_frame_failed)
{
    Header header;
    header.compressionType = FrameCompressionType::COMPRESSION_TYPE_DEFLATE;
    header.numOfFrames = 2;

    EXPECT_CALL(mMockIStorageDevice, seekForward(_)).WillOnce(Return(false));

    auto frames = mCompressedFrameReader.read(mMockIStorageDevice, header);
    EXPECT_TRUE(frames.empty());
}
