/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventHandler.h"

#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

EventHandler::EventHandler(IEventSource& eventSource,
                           IEventReceiver& eventReceiver,
                           IBootdEventListener& eventHandlerInstance)
    : mEventSource{eventSource}
    , mEventReceiver{eventReceiver}
    , mEventHandlerInstance{eventHandlerInstance}
{
    mRunning = true;
    mIsTerminated.store(false);
}

void EventHandler::addEventHandler(common::InBootdEvent event,
                                   void (IBootdEventListener::*handler)())
{
    mHandlers[event] = handler;
}

void EventHandler::start()
{
    while (mRunning.load()) {
        const auto event = mEventSource.getEvent();
        if (mHandlers.count(event)) {
            std::bind(mHandlers[event], &mEventHandlerInstance)();
        }
    }
    mIsTerminated.store(true);
}

void EventHandler::stop()
{
    mRunning = false;
    // push the last event to avoid endless waiting on getEvent()
    mEventReceiver.onEventReceived(common::InBootdEvent::commonTermination);

    // LCOV_EXCL_START
    // Exclude from coverage because this branch cannot be guaranteed to be reached by unit-test
    // tools
    while (mIsTerminated.load() == false) {
        std::this_thread::sleep_for(std::chrono::milliseconds(100));
    }
    // LCOV_EXCL_STOP
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
