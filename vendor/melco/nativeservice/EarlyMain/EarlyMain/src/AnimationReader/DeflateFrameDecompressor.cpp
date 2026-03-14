/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DeflateFrameDecompressor.h"
#include "Frame.h"
#include "LogConstants.h"
#include <EarlyLog.h>
#include <limits>
#include <stdint.h>

#include <zlib.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

constexpr uint8_t bytesPerPixel{3U};

DeflateFrameDecompressor::DeflateFrameDecompressor(IFrameAllocator& frameAllocator)
    : mFrameAllocator{frameAllocator}
{
}

bool DeflateFrameDecompressor::process(IAnimation& animation)
{
    bool decompressionSuccess{true};

    if (animation.getHeader().compressionType == FrameCompressionType::COMPRESSION_TYPE_DEFLATE) {
        const auto width = animation.getHeader().width;
        const auto height = animation.getHeader().height;

        std::vector<std::unique_ptr<IFrame>> decompressedFrames;

        for (auto& frame : animation.getFrames()) {
            auto decompressedFrame = decompressFrame(*frame, width, height);

            if (decompressedFrame != nullptr) {
                decompressedFrames.push_back(std::move(decompressedFrame));
            }
            else {
                decompressionSuccess = false;
                break;
            }
        }  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

        if (decompressionSuccess) {
            std::swap(animation.getFrames(), decompressedFrames);
        }
    }
    else {
        decompressionSuccess = false;
    }

    return decompressionSuccess;
}

std::unique_ptr<IFrame> DeflateFrameDecompressor::decompressFrame(const IFrame& frame,
                                                                  const uint32_t targetWidth,
                                                                  const uint32_t targetHeight) const
{
    if (targetWidth == 0 || targetHeight == 0) {
        common::EarlyLogE(EARLYMAIN_TAG,
                          "DeflateFrameDecompressor::decompressFrame: Invalid parameters: width = "
                          "%d, height = %d.",
                          targetWidth, targetHeight);
        return nullptr;
    }

    if (((std::numeric_limits<std::uint32_t>::max() / targetWidth) / targetHeight) <
        bytesPerPixel) {
        common::EarlyLogE(EARLYMAIN_TAG, "DeflateFrameDecompressor::decompressFrame: Frame "
                                         "decompression failed allocate input parameter too long");
        return nullptr;
    }

    auto decompressedFrame =
        mFrameAllocator.allocate(bytesPerPixel * targetWidth * targetHeight, 0);

    if (decompressedFrame != nullptr) {
        auto decompressionBuffer = std::make_unique<z_stream>();

        decompressionBuffer->zalloc = Z_NULL;
        decompressionBuffer->zfree = Z_NULL;
        decompressionBuffer->opaque = Z_NULL;
        decompressionBuffer->avail_in = frame.getSize();
        decompressionBuffer->next_in = (z_const Bytef*)(frame.getData());
        decompressionBuffer->avail_out = decompressedFrame->getSize();
        decompressionBuffer->next_out = decompressedFrame->getData();

        inflateInit(decompressionBuffer.get());

        const auto decompressionSuccess = inflate(decompressionBuffer.get(), Z_FINISH);

        // LCOV_EXCL_START - this is external dependency and it's hard to simulate/test
        if (!decompressionSuccess) {
            common::EarlyLogE(
                EARLYMAIN_TAG,
                "DeflateFrameDecompressor::decompressFrame: Frame decompression failed");
            decompressedFrame = nullptr;
        }
        // LCOV_EXCL_STOP

        inflateEnd(decompressionBuffer.get());
    }

    return decompressedFrame;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
