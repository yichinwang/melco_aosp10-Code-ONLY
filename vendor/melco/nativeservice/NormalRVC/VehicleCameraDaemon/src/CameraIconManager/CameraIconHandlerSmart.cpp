/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraIconHandlerSmart.h"
#include "Base/CameraDaemonConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const unsigned VEHSPD_MAX{128};  // 12.8 km/h * 10
}  // namespace

CameraIconHandlerSmart::CameraIconHandlerSmart()
    : mIsSpeedMax{true}
    , mIsReversePosition{false}

{
}

void CameraIconHandlerSmart::onSpeed(SpeedData speedData)
{
    uint16_t speed = speedData.vehicleSpeed;

    mIsSpeedMax = speed >= VEHSPD_MAX;
    if (updateStatusIcon()) {
        notifyListeners<&ICameraIconSubscription::onCameraIconStatusChange>(mStatusIcon);
    }
}

void CameraIconHandlerSmart::onShiftLeverPositionNotified(EShiftLeverPosition shiftLeverPosition)
{
    mIsReversePosition = EShiftLeverPosition::REVERSE == shiftLeverPosition;
    if (updateStatusIcon()) {
        notifyListeners<&ICameraIconSubscription::onCameraIconStatusChange>(mStatusIcon);
    }
}

bool CameraIconHandlerSmart::updateStatusIcon()
{
    int32_t status = mStatusIcon;
    bool isIgnActive = CameraIconHandler::getIgnitionStatus();
    if (isIgnActive) {
        if (mIsReversePosition) {
            mStatusIcon = BnCameraIconManager::DEACTIVATE_CAMERA_ICON;
        }
        else {
            mStatusIcon = mIsSpeedMax ? BnCameraIconManager::GRAY_OUT_CAMERA_ICON
                                      : BnCameraIconManager::ENABLE_CAMERA_ICON;
        }
    }
    else {
        mStatusIcon = BnCameraIconManager::DEACTIVATE_CAMERA_ICON;
    }

    return status != mStatusIcon;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
