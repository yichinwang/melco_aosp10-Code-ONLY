/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventHandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

EventHandler::EventHandler(IEventSource& eventSource, IEarlyMainEventListener& eventHandlerInstance)
    : mEventSource{eventSource}
    , mEventHandlerInstance{eventHandlerInstance}
{
}

void EventHandler::addEventHandler(common::InEarlyMainEvent event,
                                   void (IEarlyMainEventListener::*handler)())
{
    mHandlers[event] = handler;
}

void EventHandler::start()
{
    mRunning = true;

    while (mRunning.load()) {
        const auto event = mEventSource.getEvent();

        if (mHandlers.count(event)) {
            std::bind(mHandlers[event], &mEventHandlerInstance)();
        }
    }
}

void EventHandler::stop() { mRunning = false; }

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
