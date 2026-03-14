/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NonCompressedFrameReader.h"
#include "LogConstants.h"
#include <EarlyLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

NonCompressedFrameReader::NonCompressedFrameReader(IFrameAllocator& frameAllocator)
    : mFrameAllocator{frameAllocator}
{
}

std::vector<std::unique_ptr<IFrame>> NonCompressedFrameReader::read(IStorageDevice& storageDevice,
                                                                    const Header& header) const
{
    std::vector<std::unique_ptr<IFrame>> frames;

    if (header.compressionType != FrameCompressionType::COMPRESSION_TYPE_DEFLATE &&
        header.compressionType != FrameCompressionType::COMPRESSION_TYPE_RLE24) {
        for (uint32_t frameNo = 0U; frameNo < header.numOfFrames; frameNo++) {
            auto frame = mFrameAllocator.allocate(header.imageSize, 0);

            if (frame != nullptr) {
                if (storageDevice.read(frame->getData(), frame->getSize())) {
                    frames.push_back(std::move(frame));
                }
                else {
                    frames.clear();
                    common::EarlyLogE(
                        EARLYMAIN_TAG,
                        "NonCompressedFrameReader::read: Could not read frame data\n");
                    break;
                }
            }
            else {
                frames.clear();
                break;
            }
        }  // LCOV_EXCL_LINE - exclude compiler specific generated stuff
    }

    return frames;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
