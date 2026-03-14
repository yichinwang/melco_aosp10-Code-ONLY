/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EMDisplayConfig.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

EMDisplayConfig::EMDisplayConfig()
    : mWidth{0}
    , mHeight{0}
{
}

int EMDisplayConfig::getDisplayResolutionWidth() const { return mWidth; }

int EMDisplayConfig::getDisplayResolutionHeight() const { return mHeight; }

std::weak_ptr<IDisplayControl> EMDisplayConfig::getDisplayControl() { return mDisplayControl; }

void EMDisplayConfig::setDisplayResolution(int width, int height)
{
    mWidth = width;
    mHeight = height;
}

void EMDisplayConfig::setDisplayControl(const std::shared_ptr<IDisplayControl>& displayControl)
{
    mDisplayControl = displayControl;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
