/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyHmiClientImpl.h"

#include <IEarlyHmiListener.h>
#include <ISocketClient.h>

#include <LibBootdLog.h>

#include <functional>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace lib {

using common::OutBootdEvent;

EarlyHmiClientImpl::EarlyHmiClientImpl(std::weak_ptr<IEarlyHmiListener> listener)
    : mListener{listener}
{
    auto bindEvent = [this](OutBootdEvent event, void (IEarlyHmiListener::*handler)()) {
        mEventHandlers[event] = handler;
    };

    bindEvent(OutBootdEvent::displayHmiViaEarlyDrm, &IEarlyHmiListener::displayHmiViaEarlyDrm);
    bindEvent(OutBootdEvent::displayHmiViaSurfaceflinger,
              &IEarlyHmiListener::displayHmiViaSurfaceflinger);
    bindEvent(OutBootdEvent::showStartupAnimationViaEarlyDrm,
              &IEarlyHmiListener::showStartupAnimationViaEarlyDrm);
    bindEvent(OutBootdEvent::showStartupAnimationViaSurfaceflinger,
              &IEarlyHmiListener::showStartupAnimationViaSurfaceflinger);
    bindEvent(OutBootdEvent::displaySplashScreenViaSurfaceflinger,
              &IEarlyHmiListener::displaySplashScreenViaSurfaceflinger);
    bindEvent(OutBootdEvent::displayDisclaimerViaEarlyDrm,
              &IEarlyHmiListener::displayDisclaimerViaEarlyDrm);
    bindEvent(OutBootdEvent::displayDisclaimerWithAcceptButtonViaEarlyDrm,
              &IEarlyHmiListener::displayDisclaimerWithAcceptButtonViaEarlyDrm);
    bindEvent(OutBootdEvent::displayDisclaimerViaSurfaceflinger,
              &IEarlyHmiListener::displayDisclaimerViaSurfaceflinger);
    bindEvent(OutBootdEvent::displayDisclaimerWithAcceptButtonViaSurfaceflinger,
              &IEarlyHmiListener::displayDisclaimerWithAcceptButtonViaSurfaceflinger);
    bindEvent(OutBootdEvent::displayTouchViaEarlyDrm, &IEarlyHmiListener::displayTouchViaEarlyDrm);
    bindEvent(OutBootdEvent::displayTouchViaSurfaceflinger,
              &IEarlyHmiListener::displayTouchViaSurfaceflinger);
    bindEvent(OutBootdEvent::hideTouchScreen, &IEarlyHmiListener::hideTouchScreen);
    bindEvent(OutBootdEvent::showBlackScreenViaEarlyDrm,
              &IEarlyHmiListener::showBlackScreenViaEarlyDrm);
    bindEvent(OutBootdEvent::showBlackScreenViaSurfaceflinger,
              &IEarlyHmiListener::showBlackScreenViaSurfaceflinger);
    bindEvent(OutBootdEvent::showShutdownAnimationViaEarlyDrm,
              &IEarlyHmiListener::showShutdownAnimationViaEarlyDrm);
    bindEvent(OutBootdEvent::showShutdownAnimationViaSurfaceflinger,
              &IEarlyHmiListener::showShutdownAnimationViaSurfaceflinger);
    bindEvent(OutBootdEvent::cancelShutdownAnimation, &IEarlyHmiListener::cancelShutdownAnimation);
    bindEvent(OutBootdEvent::showAcceptButton, &IEarlyHmiListener::showAcceptButton);
    bindEvent(OutBootdEvent::finishRole, &IEarlyHmiListener::finishRole);
    bindEvent(OutBootdEvent::endScreen, &IEarlyHmiListener::endScreen);
}

void EarlyHmiClientImpl::onEventReceived(OutBootdEvent event)
{
    using common::outBootdEventToStr;

    if (mEventHandlers.count(event)) {
        const auto functionToCall = mEventHandlers[event];

        if (auto sp = mListener.lock()) {
            MLOGI(LogFuncId::BOOTDL, LogId::EarlyHmiClientImpl_onEventReceived_eventReceived,
                  outBootdEventToStr(event));
            std::bind(functionToCall, sp)();
        }
        else {
            MLOGW(LogFuncId::BOOTDL, LogId::EarlyHmiClientImpl_onEventReceived_invalidListener,
                  outBootdEventToStr(event));
        }
    }
    else {
        MLOGW(LogFuncId::BOOTDL, LogId::EarlyHmiClientImpl_onEventReceived_unrecognizedEvent,
              static_cast<int>(event), outBootdEventToStr(event));
    }
}

}  // namespace lib
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
