/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventProcessor/NotificationTimer.h"
#include "Log/LogConstants.h"

#include <chrono>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

NotificationTimer::NotificationTimer(std::weak_ptr<IEventDispatcher> dispatcher,
                                     earlymainlib::IEarlyCameraClient* sender,
                                     uint16_t notificationPeriod,
                                     uint16_t answerTimeout)
    : mTimerExit{false}
    , mSender{sender}
    , mDispatcher{dispatcher}
    , mNotificationPeriod{notificationPeriod}
    , mAnswerTimeout{answerTimeout}
{
}

NotificationTimer::~NotificationTimer() { stop(); }

void NotificationTimer::start()
{
    if (!mTimerThread)
        mTimerThread = std::make_unique<std::thread>(&NotificationTimer::notificationLoop, this);
}

void NotificationTimer::stop()
{
    if (!mTimerExit.load())
        mTimerExit = true;

    std::lock_guard<std::mutex> lock{mMutex};
    if (mTimerThread && mTimerThread->joinable()) {
        mTimerThread->join();
        mTimerThread = nullptr;
        EarlyLogI("NotificationTimer: stop()");
    }
}

void NotificationTimer::notificationLoop()
{
    unsigned int timePeriodSinceStart{0};

    EarlyLogI("NotificationTimer: notificationLoop()");

    while (!mTimerExit.load()) {
        if (mSender)
            mSender->earlyCameraReady();

        std::this_thread::sleep_for(std::chrono::milliseconds(mNotificationPeriod));
        timePeriodSinceStart += mNotificationPeriod;

        if (timePeriodSinceStart > mAnswerTimeout) {
            if (auto dispatcher = mDispatcher.lock())
                dispatcher->stop();
            mTimerExit = true;
        }
    }
}

void NotificationTimer::onEarlyMainEvent(__attribute__((unused)) const EEarlyMainEvent event)
{
    if (!mTimerExit.load())
        stop();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
