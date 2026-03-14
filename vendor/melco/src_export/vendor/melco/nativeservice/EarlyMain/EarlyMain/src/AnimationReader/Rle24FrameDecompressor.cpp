/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Rle24FrameDecompressor.h"
#include "Frame.h"
#include <EarlyLog.h>
#include <LogConstants.h>
#include <limits>
#include <stdint.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

Rle24FrameDecompressor::Rle24FrameDecompressor(IFrameAllocator& frameAllocator)
    : mFrameAllocator{frameAllocator}
{
}

bool Rle24FrameDecompressor::process(IAnimation& animation)
{
    bool decompressionSuccess{true};

    if (animation.getHeader().compressionType == FrameCompressionType::COMPRESSION_TYPE_RLE24) {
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

std::unique_ptr<IFrame> Rle24FrameDecompressor::decompressFrame(const IFrame& frame,
                                                                const uint32_t targetWidth,
                                                                const uint32_t targetHeight) const
{
    constexpr uint8_t bytesPerPixel{3};
    auto decompressedFrame =
        mFrameAllocator.allocate(bytesPerPixel * targetWidth * targetHeight, 0);

    if (decompressedFrame != nullptr) {
        uint32_t pos = 0;
        uint64_t count = 0;
        uint32_t x = 0, y = 0;
        uint8_t* p;

        const uint64_t targetArea = (uint64_t)targetWidth * targetHeight;
        while (count < targetArea) {
            const uint8_t run = *(frame.getData() + pos);
            const bool repeatRun = (run & 0x80);
            const uint runLen = (run & 0x7f) + 1U;
            uint runPos;

            /* consume the run byte */
            pos++;

            p = decompressedFrame->getData() + (y * targetWidth + x) * bytesPerPixel;

            /* start of a run */
            for (runPos = 0; runPos < runLen; runPos++) {
                *p++ = *(decompressedFrame->getData() + pos);
                *p++ = *(decompressedFrame->getData() + pos + 1);
                *p++ = *(decompressedFrame->getData() + pos + 2);
                count++;

                x++;

                /* if a run of raw pixels, consume an input pixel */
                if (!repeatRun)
                    pos += bytesPerPixel;
            }

            /* if this was a run of repeated pixels,
               consume the one input pixel we repeated */
            if (repeatRun)
                pos += bytesPerPixel;

            /* the generator will keep compressing data line by line
               don't cross the lines */
            if (x == targetWidth) {
                y++;
                x = 0;
            }
        }
    }

    return decompressedFrame;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
