/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IsmDaemonNotifier.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

IsmDaemonNotifier::IsmDaemonNotifier(std::shared_ptr<ICameraDaemonClient> normalRvcClient)
    : mNormalRvcClient{normalRvcClient}
{
}

void IsmDaemonNotifier::onCpuComActivationCompleted()
{
    if (mNormalRvcClient) {
        MLOGI(LogFuncId::NRVC,
              LogId::IsmDaemonNotifier_onCpuComActivationCompleted_notify_camera_ready);
        mNormalRvcClient->cameraReady();
    }
}

void IsmDaemonNotifier::onRoleChanged() { mIsRoleChanged = true; }

void IsmDaemonNotifier::onCameraEvent(InternalCameraEvent status)
{
    if (mIsRoleChanged || !mNormalRvcClient) {
        MLOGW(LogFuncId::NRVC, LogId::IsmDaemonNotifier_onCameraEvent_didntSendEventToIsmDaemon,
              static_cast<bool>(mIsRoleChanged));
    }
    else {
        if (status.isMainCamera()) {
            switch (status.getEvent()) {
            case ECameraEvent::ECameraStarted:
                mNormalRvcClient->rvcDisplayCompleted();
                MLOGI(LogFuncId::NRVC,
                      LogId::IsmDaemonNotifier_onCameraEvent_rvcDisplayCompleted_event_sent,
                      static_cast<int8_t>(status.getCamera()));
                break;
            case ECameraEvent::ECameraDeactivated:
                mNormalRvcClient->rvcCancelation();
                MLOGI(LogFuncId::NRVC,
                      LogId::IsmDaemonNotifier_onCameraEvent_rvcCancelation_event_sent,
                      static_cast<int8_t>(status.getCamera()));
                break;
            default:
                break;
            }
        }
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
