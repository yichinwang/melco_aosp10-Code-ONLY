/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DRM/helpers/VideoBuffersInfo.h"
#include "Log/LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

#define COLOR_DATA_ALIGN(x, y) (((x) + ((y)-1)) & ~((y)-1))

VideoBuffersInfo::VideoBuffersInfo(const Resolution16_t& resolution,
                                   qcarcam_color_fmt_t colorFormat)
    : mResolution{resolution}
    , mColorFormat{colorFormat}
{
}

size_t VideoBuffersInfo::getCalculatedStride() const
{
    return mColorFormat.getCalculatedStride(mResolution.width);
}

size_t VideoBuffersInfo::getCalculatedSize() const
{
    return mColorFormat.getCalculatedSize(mResolution);
}

uint16_t VideoBuffersInfo::getHeight() const { return mResolution.height; }

uint16_t VideoBuffersInfo::getWidth() const { return mResolution.width; }

qcarcam_color_fmt_t VideoBuffersInfo::getColorFormat() const
{
    return mColorFormat.getQCarCamFormat();
}

QCarCamColorFormatInfo VideoBuffersInfo::getColorFormaInfo() const { return mColorFormat; }

std::vector<VideoBuffer> VideoBuffersInfo::getBuffers() const { return mBuffers; }

void VideoBuffersInfo::addBuffer(uint32_t ionMapFD)
{
    VideoBuffer add_buffer;
    add_buffer.mStride = getCalculatedStride();
    add_buffer.mSize = getCalculatedSize();
    add_buffer.mIonMapFD = ionMapFD;
    mBuffers.push_back(add_buffer);
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
