/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventDispatcherStopper.h"
#include "LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

EventDispatcherStopper::EventDispatcherStopper(std::weak_ptr<IEventDispatcher> dispatcher)
    : mIsPlaybackStopped{true}
    , mIsTerminateReceived{false}
    , mIsStarted{false}
    , mDispatcher{dispatcher}
{
}

EventDispatcherStopper::~EventDispatcherStopper() { stop(); }

void EventDispatcherStopper::start()
{
    if (!mIsStarted) {
        mIsStarted = true;

        {
            std::lock_guard<std::mutex> lock(mMutex);
            mIsPlaybackStopped = true;
            mIsTerminateReceived = false;
        }

        if (!mThread)
            mThread =
                std::make_unique<std::thread>(&EventDispatcherStopper::waitingForConditions, this);
    }
}

void EventDispatcherStopper::stop()
{
    if (mIsStarted) {
        mIsStarted = false;

        {
            std::lock_guard<std::mutex> lock(mMutex);
            mIsPlaybackStopped = true;
            mIsTerminateReceived = true;
            mCondVar.notify_one();
        }

        if (mThread && mThread->joinable()) {
            mThread->join();
            mThread.reset();
            EarlyLogI("EventDispatcherStopper: stop");
        }
    }
}

void EventDispatcherStopper::waitingForConditions()
{
    std::unique_lock<std::mutex> lock(mMutex);
    mCondVar.wait(lock, [this] { return mIsPlaybackStopped && mIsTerminateReceived; });

    if (auto dispatcher = mDispatcher.lock())
        dispatcher->stop();
};

void EventDispatcherStopper::onInternalEvent(EInternalEvent event)
{
    bool isEventProcessed{false};

    if (event == EInternalEvent::ScreenOn) {
        isEventProcessed = true;
        std::lock_guard<std::mutex> lock(mMutex);
        mIsPlaybackStopped = false;
        mCondVar.notify_one();
    }
    else if (event == EInternalEvent::ScreenOff) {
        isEventProcessed = true;
        std::lock_guard<std::mutex> lock(mMutex);
        mIsPlaybackStopped = true;
        mCondVar.notify_one();
    }
    else if (event == EInternalEvent::Terminate) {
        isEventProcessed = true;
        std::lock_guard<std::mutex> lock(mMutex);
        mIsTerminateReceived = true;
        mCondVar.notify_one();
    }

    if (isEventProcessed)
        EarlyLogI("EventDispatcherStopper::onInternalEvent: event = [%d]",
                  static_cast<int32_t>(event));
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
