#include "DRMColorFormatInfo.h"

/* edrm headers */
#include <drm_fourcc.h>

#include <unistd.h>

namespace com::mitsubishielectric::ahu::earlycamera {

DRMColorFormatInfo::DRMColorFormatInfo(uint32_t color)
    : mDrmColorFormat{color}
{
}

std::unique_ptr<IColorFormatInfo> DRMColorFormatInfo::copy() const
{
    return std::make_unique<DRMColorFormatInfo>(*this);
}

uint32_t DRMColorFormatInfo::bitsPerPixel() const
{
    switch (mDrmColorFormat) {
    case DRM_FORMAT_UYVY:
        return 16;
    case DRM_FORMAT_NV12:
        return 12;
    case DRM_FORMAT_RGB888:
        return 24;
    case DRM_FORMAT_ARGB8888:
    case DRM_FORMAT_XRGB8888:
    case DRM_FORMAT_RGBA8888:
    case DRM_FORMAT_ABGR8888:
    default:
        return 32;
    }
}

size_t DRMColorFormatInfo::getCalculatedStride(uint16_t width) const
{
    int bpp = bitsPerPixel();
    return width * bpp / 8;
}

size_t DRMColorFormatInfo::getCalculatedSize(const Resolution16_t resolution) const
{
    size_t size = 0;

    size_t page_size{};
    page_size = sysconf(_SC_PAGESIZE);
    if (resolution.width != 0u && resolution.height != 0u && page_size != 0u) {
        size_t frame_size{};
        size_t pitch = getCalculatedStride(resolution.width);
        if (pitch <= std::numeric_limits<size_t>::max() / resolution.height) {
            frame_size = pitch * resolution.height;
        }
        auto page_size_1 = (page_size - 1);
        if (std::numeric_limits<size_t>::max() - frame_size >= page_size_1) {
            size = (frame_size + page_size_1) & (~page_size_1);
        }
    }
    return size;
}

uint32_t DRMColorFormatInfo::getColorFormat() const { return mDrmColorFormat; }

}  // namespace com::mitsubishielectric::ahu::earlycamera
