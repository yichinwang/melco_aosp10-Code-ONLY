/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraDaemonClientImpl.h"

#include <ICameraDaemonListener.h>

#include <LibBootdLog.h>

#include <functional>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace lib {

using common::OutBootdEvent;

CameraDaemonClientImpl::CameraDaemonClientImpl(std::weak_ptr<ICameraDaemonListener> listener)
    : mListener{listener}
{
    auto bindEvent = [this](OutBootdEvent event, void (ICameraDaemonListener::*handler)()) {
        mEventHandlers[event] = handler;
    };

    bindEvent(OutBootdEvent::switchCameraRole, &ICameraDaemonListener::switchCameraRole);
    bindEvent(OutBootdEvent::switchRoleOfTouchControl,
              &ICameraDaemonListener::switchRoleOfTouchControl);
}

void CameraDaemonClientImpl::onEventReceived(common::OutBootdEvent event)
{
    using common::outBootdEventToStr;

    if (mEventHandlers.count(event)) {
        const auto functionToCall = mEventHandlers[event];

        if (auto sp = mListener.lock()) {
            MLOGI(LogFuncId::BOOTDL, LogId::CameraDaemonClientImpl_onEventReceived_eventReceived,
                  outBootdEventToStr(event));
            std::bind(functionToCall, sp)();
        }
        else {
            MLOGW(LogFuncId::BOOTDL, LogId::CameraDaemonClientImpl_onEventReceived_invalidListener,
                  outBootdEventToStr(event));
        }
    }
    else {
        MLOGW(LogFuncId::BOOTDL, LogId::CameraDaemonClientImpl_onEventReceived_unrecognizedEvent,
              static_cast<int>(event), outBootdEventToStr(event));
    }
}

}  // namespace lib
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
