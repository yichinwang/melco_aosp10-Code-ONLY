/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventHandlerConfig.h"

#include <IEarlyMainEventListener.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

EventHandlerConfig::EventHandlerConfig(IEventHandler& eventHandler)
    : mEventHandler{eventHandler}
{
}

void EventHandlerConfig::doConfig()
{
    using common::InEarlyMainEvent;
    auto bindEvent = [this](InEarlyMainEvent event, void (IEarlyMainEventListener::*handler)()) {
        mEventHandler.addEventHandler(event, handler);
    };

    bindEvent(InEarlyMainEvent::bootDaemonSubscribed,
              &IEarlyMainEventListener::bootDaemonSubscribed);
    bindEvent(InEarlyMainEvent::bootDaemonReady, &IEarlyMainEventListener::bootDaemonReady);
    bindEvent(InEarlyMainEvent::terminationRequest, &IEarlyMainEventListener::terminationRequest);
    bindEvent(InEarlyMainEvent::earlyCameraSubscribed,
              &IEarlyMainEventListener::earlyCameraSubscribed);
    bindEvent(InEarlyMainEvent::earlyCameraReady, &IEarlyMainEventListener::earlyCameraReady);
    bindEvent(InEarlyMainEvent::earlyCameraFinished, &IEarlyMainEventListener::earlyCameraFinished);
    bindEvent(InEarlyMainEvent::userStatus_On, &IEarlyMainEventListener::userStatusOn);
    bindEvent(InEarlyMainEvent::userStatus_Off, &IEarlyMainEventListener::userStatusOff);
    bindEvent(InEarlyMainEvent::reverseGear_On, &IEarlyMainEventListener::reverseGearOn);
    bindEvent(InEarlyMainEvent::reverseGear_Off, &IEarlyMainEventListener::reverseGearOff);
    bindEvent(InEarlyMainEvent::blackScreenDisplayed,
              &IEarlyMainEventListener::blackScreenDisplayed);
    bindEvent(InEarlyMainEvent::splashTimeout, &IEarlyMainEventListener::splashTimeout);
    bindEvent(InEarlyMainEvent::startupAnimationDisplayed,
              &IEarlyMainEventListener::startupAnimationDisplayed);
    bindEvent(InEarlyMainEvent::timeout, &IEarlyMainEventListener::timeout);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
