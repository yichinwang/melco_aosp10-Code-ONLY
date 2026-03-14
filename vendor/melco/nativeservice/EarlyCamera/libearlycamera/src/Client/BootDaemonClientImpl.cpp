/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootDaemonClientImpl.h"
#include "IBootDaemonListener.h"
#include "LogConstants.h"

#include <functional>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {
namespace lib {

BootDaemonClientImpl::BootDaemonClientImpl(const std::weak_ptr<IBootDaemonListener> listener)
    : mListener{listener}
{
    mEventHandlers[base::EOutEventMessage::CameraStatusOff] = &IBootDaemonListener::cameraStatusOff;
    mEventHandlers[base::EOutEventMessage::CameraStatusOn] = &IBootDaemonListener::cameraStatusOn;
}

BootDaemonClientImpl::~BootDaemonClientImpl() {}

void BootDaemonClientImpl::onEventReceived(const base::EOutEventMessage eventMessage)
{
    if (mEventHandlers.count(eventMessage) == 1) {
        if (auto sp = mListener.lock()) {
            EarlyLogI("BootDaemonClientImpl: Received known event message [%d]",
                      static_cast<int>(eventMessage));
            const auto functionToCall = mEventHandlers[eventMessage];
            std::bind(functionToCall, sp)();
        }
        else {
            EarlyLogW("BootDaemonClientImpl: Pointer to listener is invalid, event message [%d]",
                      static_cast<int>(eventMessage));
        }
    }
    else {
        EarlyLogW("BootDaemonClientImpl: Received unrecognized event message [%d]",
                  static_cast<int>(eventMessage));
    }
}

}  // namespace lib
}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
