/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <android-base/file.h>
#include <errno.h>
#include <memory>
#include <string.h>

#include "CommandLineParser.h"
#include "Config.h"
#include "ConfigProvider.h"
#include "LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

ConfigProvider::ConfigProvider()
    : mCameraType{ECamType::NOCAM}
{
}

void ConfigProvider::readCmdLine(std::string cmdLine)
{
    std::array<uint16_t, CONFIG_DATA_SIZE> configData =
        CommandLineParser::parseCommandLine(cmdLine);
    mCameraType = static_cast<ECamType>(configData[CAMERA_TYPE_POS]);

    mResolution.width = configData[RESOLUTION_WIDTH_DATA_POS];
    mResolution.height = configData[RESOLUTION_HEIGHT_DATA_POS];

    mClippingRect.clippingtop = configData[CLIPPING_TOP_DATA_POS];
    mClippingRect.clippingbottom = configData[CLIPPING_BOTTOM_DATA_POS];
    mClippingRect.clippingleft = configData[CLIPPING_LEFT_DATA_POS];
    mClippingRect.clippingright = configData[CLIPPING_RIGHT_DATA_POS];

    mDisplayAdjRect.clippingtop = configData[DISPLAY_ADJ_TOP_DATA_POS];
    mDisplayAdjRect.clippingbottom = configData[DISPLAY_ADJ_BOTTOM_DATA_POS];
    mDisplayAdjRect.clippingleft = configData[DISPLAY_ADJ_LEFT_DATA_POS];
    mDisplayAdjRect.clippingright = configData[DISPLAY_ADJ_RIGHT_DATA_POS];

    mResizeMode = static_cast<EResizeMode>(configData[FULLSCREEN]);

    EarlyLogI(
        "ConfigProvider::readCmdLine: cameraType = %d, width = %d, height = %d, top = %d, bottom = "
        "%d, left = %d, right = %d",
        configData[CAMERA_TYPE_POS], configData[RESOLUTION_WIDTH_DATA_POS],
        configData[RESOLUTION_HEIGHT_DATA_POS], configData[CLIPPING_TOP_DATA_POS],
        configData[CLIPPING_BOTTOM_DATA_POS], configData[CLIPPING_LEFT_DATA_POS],
        configData[CLIPPING_RIGHT_DATA_POS]);
}

ECamType ConfigProvider::getCameraType() const { return mCameraType; }

Resolution16_t ConfigProvider::getCameraResolution() const { return mResolution; }

ClippingRect ConfigProvider::getClipping() const { return mClippingRect; }

ClippingRect ConfigProvider::getDisplayAdj() const { return mDisplayAdjRect; }

EResizeMode ConfigProvider::getResizeMode() const { return mResizeMode; }

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
