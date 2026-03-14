/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FrameDecompressor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

FrameDecompressor::FrameDecompressor(
    std::vector<std::unique_ptr<IFrameDecompressor>>&& decompressors)
    : mDecompressors{std::move(decompressors)}
{
}

bool FrameDecompressor::process(IAnimation& animation)
{
    bool decompressionSuccess{false};

    for (auto& decompressor : mDecompressors) {
        if (decompressor->process(animation)) {
            decompressionSuccess = true;
            break;
        }
    }

    return decompressionSuccess;
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
