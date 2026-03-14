/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainWaitingTimer.h"

#include <IEventReceiver.h>
#include <InBootdEvent.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

EarlyMainWaitingTimer::EarlyMainWaitingTimer(IEventReceiver& eventReceiver,
                                             std::chrono::milliseconds waitTime)
    : mEventReceiver{eventReceiver}
    , mWaitTime{waitTime}
{
    mStopRequested = true;
}

EarlyMainWaitingTimer::~EarlyMainWaitingTimer()
{
    // LCOV_EXCL_START
    // Excluded from UT coverage because it is hard to test due to
    // multithreading.
    if (mThread.joinable()) {
        mThread.join();
    }
    // LCOV_EXCL_STOP
}

void EarlyMainWaitingTimer::start()
{
    stop();
    mStopRequested = false;

    mThread = std::thread{&EarlyMainWaitingTimer::timerLoop, this};
}

void EarlyMainWaitingTimer::stop()
{
    std::unique_lock<std::mutex> lock{mMutex};
    if (!mStopRequested) {
        mStopRequested = true;
        lock.unlock();
        mCondVar.notify_one();
    }

    if (mThread.joinable()) {
        mThread.join();
    }
}

void EarlyMainWaitingTimer::timerLoop()
{
    std::unique_lock<std::mutex> lock{mMutex};

    // LCOV_EXCL_START
    // Excluded from UT coverage because to emulate this case sleep in the test is required, that is
    // not good practice
    if (!mCondVar.wait_for(lock, mWaitTime, [this]() { return mStopRequested; })) {
        mEventReceiver.onEventReceived(common::InBootdEvent::earlyMainWaitingTimeout);
        mStopRequested = true;
    }
    // LCOV_EXCL_STOP
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
