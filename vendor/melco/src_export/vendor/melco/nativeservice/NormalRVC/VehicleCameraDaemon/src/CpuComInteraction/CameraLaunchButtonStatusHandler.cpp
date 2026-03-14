/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraLaunchButtonStatusHandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const common::CpuCommand& CameraLaunchButtonStatusHandler::getCommand() const
{
    return LAUNCH_BUTTON_STATUS_NOTIFICATION_WL;
}

const common::CpuCommand& CameraLaunchButtonStatusHandler::getRequestCommand() const
{
    return LAUNCH_BUTTON_STATUS_REQUEST_WL;
}

bool CameraLaunchButtonStatusHandler::process(const std::vector<uint8_t>& payload)
{
    bool status{true};

    if (payload.size() < CAMERA_LAUNCH_BUTTON_STATUS_DATA_INDEX + 1) {
        status = false;
    }
    else {
        uint8_t readData = payload[CAMERA_LAUNCH_BUTTON_STATUS_DATA_INDEX];

        ELaunchButtonStatus launchButtonStatusValue = static_cast<ELaunchButtonStatus>(readData);
        switch (launchButtonStatusValue) {
        case ELaunchButtonStatus::NOT_PRESSED:
        case ELaunchButtonStatus::PRESSED:
            notifyListeners<&ICameraLaunchButtonStatusListener::onCameraLaunchButton>(
                launchButtonStatusValue);
            break;
        default:
            status = false;
            break;
        }
    }

    return status;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
