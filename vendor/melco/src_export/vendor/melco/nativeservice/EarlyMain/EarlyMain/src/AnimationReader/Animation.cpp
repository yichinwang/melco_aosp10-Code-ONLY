/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Animation.h"

#include <sstream>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

Animation::Animation(std::unique_ptr<Header> header, std::vector<std::unique_ptr<IFrame>>&& frames)
    : mHeader{std::move(header)}
    , mFrames{std::move(frames)}
{
}

const Header& Animation::getHeader() const { return *mHeader; }

const std::vector<std::unique_ptr<IFrame>>& Animation::getFrames() const { return mFrames; }

std::vector<std::unique_ptr<IFrame>>& Animation::getFrames() { return mFrames; }

Animation::operator std::string() const
{
    std::stringstream ss;

    ss << mHeader->width << "x" << mHeader->height << ", " << mHeader->fps << " fps, "
       << mHeader->numOfFrames << " frames (" << mHeader->imageSize << "b), "
       << "compression type " << static_cast<uint32_t>(mHeader->compressionType);

    return ss.str();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com