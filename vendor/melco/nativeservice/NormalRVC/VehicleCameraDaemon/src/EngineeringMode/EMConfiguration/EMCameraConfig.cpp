/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EMCameraConfig.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

EMCameraConfig::EMCameraConfig(int height, int width, std::string name)
    : mCameraParameters(height, width, name)
{
}

std::weak_ptr<IDisplayInfoList> EMCameraConfig::getDisplayInfoList() { return mDisplayConfigList; }

std::string EMCameraConfig::getName() const { return mCameraParameters.mName; }

int EMCameraConfig::getCameraResolutionWidth() const { return mCameraParameters.mWidth; }

int EMCameraConfig::getCameraResolutionHeight() const { return mCameraParameters.mHeight; }

void EMCameraConfig::setName(const std::string& name) { mCameraParameters.mName = name; }

void EMCameraConfig::setCameraResolution(int width, int height)
{
    mCameraParameters.mWidth = width;
    mCameraParameters.mHeight = height;
}

void EMCameraConfig::setDisplayInfoList(const std::shared_ptr<IDisplayInfoList>& displayInfoList)
{
    mDisplayConfigList = displayInfoList;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
