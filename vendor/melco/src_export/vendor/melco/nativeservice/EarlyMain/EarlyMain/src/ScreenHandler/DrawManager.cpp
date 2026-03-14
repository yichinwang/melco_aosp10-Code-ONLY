/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DrawManager.h"
#include "Consts.h"
#include <EarlyLog.h>
#include <LogConstants.h>
#include <limits>
#include <stdint.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

void DrawManager::setScreenSize(uint32_t width, uint32_t height)
{
    mScreenWidth = width;
    mScreenHeight = height;
}

void DrawManager::clearBuffer(void* buffer_prt)
{
    if (mScreenWidth >
        (std::numeric_limits<std::uint32_t>::max() / mScreenHeight) / common::BITS_PER_PIXEL) {
        common::EarlyLogE(EARLYMAIN_TAG, "DrawManager::clearBuffer: Can not clear buffer\n");
    }
    else {
        memset(buffer_prt, 0x0, mScreenWidth * mScreenHeight * common::BITS_PER_PIXEL);
    }
}

void DrawManager::fillBufferWithFrame(uint8_t* mapPtr, const Header& header, const IFrame& frame)
{
    const auto frameData = frame.getData();
    for (uint32_t iHeight = 0U; iHeight < mScreenHeight && iHeight < header.height; ++iHeight) {
        if ((iHeight != 0U) &&
            (mScreenWidth <
             (std::numeric_limits<std::uint8_t>::max() / iHeight) / common::BITS_PER_PIXEL)) {
            common::EarlyLogE(
                EARLYMAIN_TAG,
                "DrawManager::fillBufferWithFrame: Can not fill, incorrect 'ptr' calculation\n");
            continue;
        }
        uint8_t* ptr = mapPtr + iHeight * mScreenWidth * common::BITS_PER_PIXEL;
        if ((iHeight != 0) && (header.width < (std::numeric_limits<std::uint8_t>::max() / iHeight) /
                                                  common::BITS_PER_PIXEL)) {
            common::EarlyLogE(EARLYMAIN_TAG, "DrawManager::fillBufferWithFrame: Can not fill, "
                                             "incorrect 'frameDataByRow' calculation\n");
            continue;
        }
        const uint8_t* frameDataByRow = frameData + iHeight * header.width * common::BITS_PER_PIXEL;
        for (uint32_t jWidth = 0U; jWidth < mScreenWidth && jWidth < header.width; ++jWidth) {
            ptr[0] = *frameDataByRow++;
            ptr[1] = *frameDataByRow++;
            ptr[2] = *frameDataByRow++;
            ptr += common::BITS_PER_PIXEL;
        }
    }
}

std::pair<uint32_t, uint32_t> DrawManager::getScreenSize() const
{
    return std::pair<uint32_t, uint32_t>(mScreenWidth, mScreenHeight);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
