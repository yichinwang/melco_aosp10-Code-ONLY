/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "OpenCloseControl.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

void OpenCloseControl::open()
{
    // open all cameras
    for (auto it = mUnitsList.begin(); it != mUnitsList.end(); ++it) {
        std::shared_ptr<ICameraBase> cameraUnitItem = it->second;
        if (cameraUnitItem)
            cameraUnitItem->open();
    }
}

void OpenCloseControl::close()
{
    // close all cameras
    for (auto it = mUnitsList.rbegin(); it != mUnitsList.rend(); ++it) {
        std::shared_ptr<ICameraBase> cameraUnitItem = it->second;
        if (cameraUnitItem)
            cameraUnitItem->close();
    }
}

void OpenCloseControl::onCameraEvent(InternalCameraEvent event)
{
    if (isValidCameraValue(event.getCamera())) {
        if (event.getEvent() == ECameraEvent::ECameraOpened)
            mStateList[event.getCamera()] = ECameraStatus::Opened;
        if (event.getEvent() == ECameraEvent::ECameraClosed)
            mStateList[event.getCamera()] = ECameraStatus::Closed;
    }
}

bool OpenCloseControl::putCamera(ECameraTarget key, std::shared_ptr<ICameraBase> unit)
{
    bool res = false;

    MLOGD(LogFuncId::NRVC, LogId::OpenCloseControl_putCamera, static_cast<int8_t>(key));

    if (key >= ECameraTarget::MainCam && key < ECameraTarget::MAX_CAMERAS) {
        if (unit) {
            if (mUnitsList.find(key) != mUnitsList.end()) {
                MLOGW(LogFuncId::NRVC, LogId::OpenCloseControl_putCamera_overwriten_key,
                      static_cast<int8_t>(key));
            }

            mUnitsList[key] = unit;
            mStateList[key] = ECameraStatus::Closed;
            res = true;
        }
    }

    return res;
}

ECameraStatus OpenCloseControl::getCameraStatus(ECameraTarget key)
{
    ECameraStatus result = ECameraStatus::Closed;

    auto it = mStateList.find(key);
    if (it != mStateList.end())
        result = mStateList[key];

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
