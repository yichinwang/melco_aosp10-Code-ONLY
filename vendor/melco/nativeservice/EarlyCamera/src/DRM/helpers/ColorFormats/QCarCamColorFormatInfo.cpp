#include "QCarCamColorFormatInfo.h"
#include "Log/LogConstants.h"

namespace com::mitsubishielectric::ahu::earlycamera {
QCarCamColorFormatInfo::QCarCamColorFormatInfo(qcarcam_color_fmt_t colorFormat)
    : mColorFormat{colorFormat}
{
}

std::unique_ptr<IColorFormatInfo> QCarCamColorFormatInfo::copy() const
{
    return std::make_unique<QCarCamColorFormatInfo>(*this);
}

uint32_t QCarCamColorFormatInfo::bitsPerPixel() const
{
    unsigned int result = 0;
    switch (mColorFormat) {
    case QCARCAM_FMT_YUYV_8:
    case QCARCAM_FMT_UYVY_8:
        result = 16;  // 2;
        break;

    default:
        EarlyLogI("QCarCamColorFormatInfo::getCalculatedSize: Unknown format 0x%x", mColorFormat);
        break;
    }

    return result;
}

size_t QCarCamColorFormatInfo::getCalculatedStride(const uint16_t width) const
{
    unsigned int stride = 0;
    switch (mColorFormat) {
    case QCARCAM_FMT_YUYV_8:
    case QCARCAM_FMT_UYVY_8:
        stride = width * bitsPerPixel() / 8;
        break;

    default:
        EarlyLogI("QCarCamColorFormatInfo::getCalculatedSize: Unknown format 0x%x", mColorFormat);
        break;
    }

    return stride;
}

size_t QCarCamColorFormatInfo::getCalculatedSize(const Resolution16_t resolution) const
{
    unsigned int stride = getCalculatedStride(resolution.width);
    unsigned int returnedSize = 0;
    switch (mColorFormat) {
    case QCARCAM_FMT_YUYV_8:
    case QCARCAM_FMT_UYVY_8:
        if (stride <= std::numeric_limits<unsigned int>::max() / resolution.height) {
            returnedSize = stride * resolution.height;
            break;
        }
        [[fallthrough]];
    default:
        EarlyLogI("QCarCamColorFormatInfo::getCalculatedSize: Unknown format 0x%x", mColorFormat);
        break;
    }

    return returnedSize;
}

uint32_t QCarCamColorFormatInfo::getColorFormat() const { return mColorFormat; }

qcarcam_color_fmt_t QCarCamColorFormatInfo::getQCarCamFormat() const { return mColorFormat; }

}  // namespace com::mitsubishielectric::ahu::earlycamera
