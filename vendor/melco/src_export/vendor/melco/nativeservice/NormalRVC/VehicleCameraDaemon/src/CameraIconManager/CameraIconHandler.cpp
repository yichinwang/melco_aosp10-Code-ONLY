/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraIconHandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraIconHandler::CameraIconHandler()
    : mStatusIcon{BnCameraIconManager::DISABLE_CAMERA_ICON}
    , mIsIgnActive{false}

{
}

void CameraIconHandler::onIgnStatusChanged(bool isIgnActive)
{
    mIsIgnActive = isIgnActive;
    if (updateStatusIcon()) {
        notifyListeners<&ICameraIconSubscription::onCameraIconStatusChange>(mStatusIcon);
    }
}

bool CameraIconHandler::getIgnitionStatus() const { return mIsIgnActive; }

bool CameraIconHandler::updateStatusIcon()
{
    int32_t status = mStatusIcon;

    mStatusIcon = mIsIgnActive ? BnCameraIconManager::ENABLE_CAMERA_ICON
                               : BnCameraIconManager::DEACTIVATE_CAMERA_ICON;

    return status != mStatusIcon;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
