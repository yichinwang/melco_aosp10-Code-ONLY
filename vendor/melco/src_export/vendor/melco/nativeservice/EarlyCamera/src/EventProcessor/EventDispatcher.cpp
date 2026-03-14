/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventProcessor/EventDispatcher.h"
#include "Log/LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

EventDispatcher::EventDispatcher()
    : mEventLoopStarted{false}
{
}

EventDispatcher::~EventDispatcher() {}

void EventDispatcher::start()
{
    EarlyLogI("EventDispatcher::start()");
    mEventLoopStarted = true;

    while (mEventLoopStarted.load()) {
        EInternalEvent event{EInternalEvent::UndefinedEvent};
        {
            std::unique_lock<std::mutex> lock(mMutex);
            mCondVar.wait(lock, [this] { return !mEventQueue.empty(); });

            event = mEventQueue.front();
            mEventQueue.pop();
        }

        notifyListeners<&IInternalEventListener::onInternalEvent>(event);
    }
}

void EventDispatcher::stop()
{
    if (mEventLoopStarted.load()) {
        mEventLoopStarted = false;
        EarlyLogI("EventDispatcher::stop()");

        std::lock_guard<std::mutex> lock(mMutex);
        mEventQueue.push(EInternalEvent::EventDispatcherStopped);
        mCondVar.notify_one();
    }
}

void EventDispatcher::pushEvent(EInternalEvent event)
{
    if (mEventLoopStarted.load()) {
        EarlyLogI("EventDispatcher::pushEvent(%d)", static_cast<uint8_t>(event));

        std::lock_guard<std::mutex> lock(mMutex);
        mEventQueue.push(event);
        mCondVar.notify_one();
    }
    else {
        EarlyLogI("EventDispatcher::pushEvent(%d) not handled - EventDispatcher has been stopped",
                  static_cast<uint8_t>(event));
    }
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
