/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CompressedFrameReader.h"
#include "LogConstants.h"
#include <EarlyLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

CompressedFrameReader::CompressedFrameReader(IFrameAllocator& frameAllocator)
    : mFrameAllocator{frameAllocator}
{
}

std::vector<std::unique_ptr<IFrame>> CompressedFrameReader::read(IStorageDevice& storageDevice,
                                                                 const Header& header) const
{
    std::vector<std::unique_ptr<IFrame>> frames;

    if (header.compressionType == FrameCompressionType::COMPRESSION_TYPE_DEFLATE ||
        header.compressionType == FrameCompressionType::COMPRESSION_TYPE_RLE24) {
        for (uint32_t frameNo = 0; frameNo < header.numOfFrames; frameNo++) {
            uint32_t frameSize;

            if (readSize(storageDevice, frameSize)) {
                uint32_t padSize;

                if (readSize(storageDevice, padSize)) {
                    auto frame = mFrameAllocator.allocate(frameSize, padSize);

                    if (frame != nullptr && readFrame(storageDevice, *frame)) {
                        frames.push_back(std::move(frame));
                    }
                    else {
                        frames.clear();
                        break;
                    }
                }  // LCOV_EXCL_LINE - exclude compiler specific generated stuff
                else {
                    frames.clear();
                    break;
                }
            }
            else {
                frames.clear();
                break;
            }
        }
    }

    return frames;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

bool CompressedFrameReader::readSize(IStorageDevice& storageDevice, uint32_t& size) const
{
    const bool readSuccess = storageDevice.read(&size, sizeof(size));

    if (!readSuccess) {
        common::EarlyLogE(EARLYMAIN_TAG,
                          "CompressedFrameReader::readSize: Could not read size data\n");
    }

    return readSuccess;
}

bool CompressedFrameReader::readFrame(IStorageDevice& storageDevice, IFrame& frame) const
{
    bool readSuccess = storageDevice.read(frame.getData(), frame.getSize());

    if (readSuccess) {
        if (!storageDevice.seekForward(frame.getPadSize())) {
            readSuccess = false;
            common::EarlyLogE(EARLYMAIN_TAG, "CompressedFrameReader::readFrame: Could not set read "
                                             "position to the next frame\n");
        }
    }
    else {
        common::EarlyLogE(EARLYMAIN_TAG,
                          "CompressedFrameReader::readFrame: Could not read frame data\n");
    }

    return readSuccess;
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
