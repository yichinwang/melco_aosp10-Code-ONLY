/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PreviewNotificationNotifier.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

PreviewNotificationNotifier::PreviewNotificationNotifier(ICpuComClient& cpuComClient)
    : mCpuComClient{cpuComClient}
{
}

void PreviewNotificationNotifier::onCameraEvent(InternalCameraEvent event)
{
    bool isNeedSend{true};
    if (event.getEvent() == ECameraEvent::ECameraStarted) {
        if (!mActivatedCameras.count(event.getCamera())) {
            mActivatedCameras.insert(event.getCamera());
        }
    }
    else if (event.getEvent() == ECameraEvent::ECameraStopped) {
        auto toErase = mActivatedCameras.find(event.getCamera());
        if (toErase != mActivatedCameras.end()) {
            mActivatedCameras.erase(toErase);
        }
    }
    else {
        isNeedSend = false;
    }

    if (isNeedSend) {
        std::vector<uint8_t> payload{PREVIEW_STATUS_HEADER, 0x00,
                                     mActivatedCameras.empty() ? PREVIEW_OFF : PREVIEW_ON};
        if (!mCpuComClient.sendCommand(PREVIEW_STATUS_NOTIFICATION, payload)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::PreviewNotificationNotifier_onCameraEvent_failedToSendData);
        }
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
