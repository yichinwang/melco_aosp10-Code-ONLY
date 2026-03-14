/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FrameReader.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

FrameReader::FrameReader(std::vector<std::unique_ptr<IFrameReader>>&& frameReaders)
    : mFrameReaders{std::move(frameReaders)}
{
}

std::vector<std::unique_ptr<IFrame>> FrameReader::read(IStorageDevice& storageDevice,
                                                       const Header& header) const
{
    std::vector<std::unique_ptr<IFrame>> frames;

    for (auto& frameReader : mFrameReaders) {
        frames = frameReader->read(storageDevice, header);
        if (!frames.empty()) {
            break;
        }
    }

    return frames;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
