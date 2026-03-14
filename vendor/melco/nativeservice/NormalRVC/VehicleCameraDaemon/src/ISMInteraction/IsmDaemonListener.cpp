/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IsmDaemonListener.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

IsmDaemonListener::IsmDaemonListener(ICameraServiceActivator& cameraServiceActivator)
    : mCameraServiceActivator{cameraServiceActivator}
{
}

void IsmDaemonListener::switchCameraRole()
{
    MLOGI(LogFuncId::NRVC, LogId::IsmDaemonListener_switchCameraRole_switchCameraRoleNotified);

    mCameraServiceActivator.activate();
    Notifier<void (
        ICameraRoleListener::*)()>::notifyListeners<&ICameraRoleListener::onCameraRoleChanged>();
}

void IsmDaemonListener::switchRoleOfTouchControl()
{
    MLOGI(LogFuncId::NRVC,
          LogId::IsmDaemonListener_switchRoleOfTouchControl_switchRoleOfTouchControlNotified);

    Notifier<void (ITouchControlRoleListener::*)()>::notifyListeners<
        &ITouchControlRoleListener::onRoleChanged>();
}

void IsmDaemonListener::addCameraRoleListener(ICameraRoleListener& listener)
{
    addListener<ICameraRoleListener>(listener);
}

void IsmDaemonListener::removeCameraRoleListener(ICameraRoleListener& listener)
{
    removeListener<ICameraRoleListener>(listener);
}

void IsmDaemonListener::addTouchControlRoleListener(ITouchControlRoleListener& listener)
{
    addListener<ITouchControlRoleListener>(listener);
}

void IsmDaemonListener::removeTouchControlRoleListener(ITouchControlRoleListener& listener)
{
    removeListener<ITouchControlRoleListener>(listener);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
