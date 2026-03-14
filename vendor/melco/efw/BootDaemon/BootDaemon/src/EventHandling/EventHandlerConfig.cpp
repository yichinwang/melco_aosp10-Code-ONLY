/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventHandlerConfig.h"

#include <IBootdEventListener.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

EventHandlerConfig::EventHandlerConfig(IEventHandler& eventHandler)
    : mEventHandler{eventHandler}
{
}

void EventHandlerConfig::doConfig()
{
    using common::InBootdEvent;
    auto bindEvent = [this](InBootdEvent event, void (IBootdEventListener::*handler)()) {
        mEventHandler.addEventHandler(event, handler);
    };

    bindEvent(InBootdEvent::notifyEarlyHmiReady, &IBootdEventListener::earlyHmiReady);
    bindEvent(InBootdEvent::disclaimerReadyToEnd, &IBootdEventListener::disclaimerIsReadyToEnd);
    bindEvent(InBootdEvent::splashscreenReadyToEnd, &IBootdEventListener::splashscreenDisplayEnd);
    bindEvent(InBootdEvent::shutdownScreenDisplayEnd,
              &IBootdEventListener::shutdownScreenDisplayEnd);
    bindEvent(InBootdEvent::vpsReady, &IBootdEventListener::vpsReady);
    bindEvent(InBootdEvent::endEarlyHmi, &IBootdEventListener::endEarlyHmi);
    bindEvent(InBootdEvent::forcedCompletionEarlyServices,
              &IBootdEventListener::forcedCompletionEarlyServices);
    bindEvent(InBootdEvent::cameraDaemonSubscribed, &IBootdEventListener::cameraDaemonSubscribed);
    bindEvent(InBootdEvent::cameraReady, &IBootdEventListener::cameraReady);
    bindEvent(InBootdEvent::rvcDisplayCompleted, &IBootdEventListener::rvcDisplayCompleted);
    bindEvent(InBootdEvent::rvcCancelation, &IBootdEventListener::rvcCancelation);
    bindEvent(InBootdEvent::displayShutdownAnimationRequest,
              &IBootdEventListener::shutdownAnimationRequest);
    bindEvent(InBootdEvent::cancelShutdownAnimationRequest,
              &IBootdEventListener::shutdownAnimationRequestCancel);
    bindEvent(InBootdEvent::switchOnStatus_true, &IBootdEventListener::switchOnStatusTrue);
    bindEvent(InBootdEvent::switchOnStatus_false, &IBootdEventListener::switchOnStatusFalse);
    bindEvent(InBootdEvent::userStatus_on, &IBootdEventListener::userStatusOn);
    bindEvent(InBootdEvent::userStatus_off, &IBootdEventListener::userStatusOff);
    bindEvent(InBootdEvent::earlyServicesFinished, &IBootdEventListener::earlyServicesFinished);
    bindEvent(InBootdEvent::earlyServicesFinishedStartupAndSplash,
              &IBootdEventListener::earlyServicesFinishedStartupAndSplash);
    bindEvent(InBootdEvent::earlyServicesFinishedStartupAnimDisplayed,
              &IBootdEventListener::earlyServicesFinishedStartupAnimDisplayed);
    bindEvent(InBootdEvent::earlyCamera_On, &IBootdEventListener::earlyCameraOn);
    bindEvent(InBootdEvent::earlyCamera_Off, &IBootdEventListener::earlyCameraOff);
    bindEvent(InBootdEvent::surfaceflingerAvaliable, &IBootdEventListener::surfaceflingerAvailable);
    bindEvent(InBootdEvent::earlyMainWaitingTimeout, &IBootdEventListener::earlyMainWaitingTimeout);
    bindEvent(InBootdEvent::commonTermination, &IBootdEventListener::commonTermination);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
