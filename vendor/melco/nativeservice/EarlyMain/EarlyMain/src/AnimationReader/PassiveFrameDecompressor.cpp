/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PassiveFrameDecompressor.h"
#include "FrameCompressionType.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

bool PassiveFrameDecompressor::process(IAnimation& animation)
{
    const auto& compressionType = animation.getHeader().compressionType;

    return compressionType != FrameCompressionType::COMPRESSION_TYPE_DEFLATE &&
           compressionType != FrameCompressionType::COMPRESSION_TYPE_RLE24;
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
