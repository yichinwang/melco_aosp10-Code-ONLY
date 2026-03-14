/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageServer/CameraStatusNotifier.h"
#include "LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

CameraStatusNotifier::CameraStatusNotifier(IBootDaemonNotificationSender& sender)
    : mSender{sender}
    , mScreenStatus{false}
{
}

void CameraStatusNotifier::onInternalEvent(EInternalEvent event)
{
    EarlyLogI("CameraStatusNotifier::onInternalEvent: event = [%d]", static_cast<int32_t>(event));

    switch (event) {
    case EInternalEvent::BootDaemonSubscribed:
        if (mScreenStatus)
            mSender.cameraOn();
        else
            mSender.cameraOff();

        break;
    case EInternalEvent::ScreenOn:
        mScreenStatus = true;
        mSender.cameraOn();
        break;
    case EInternalEvent::ScreenOff:
        mScreenStatus = false;
        mSender.cameraOff();
        break;
    default:
        break;
    }
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
