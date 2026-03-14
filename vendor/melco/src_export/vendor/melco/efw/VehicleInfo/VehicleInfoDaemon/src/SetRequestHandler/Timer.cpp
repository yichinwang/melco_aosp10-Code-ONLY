/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is time consuming during each test
// run to test this.

#include "Timer.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace std::chrono;

static timespec timepointToTimespec(const time_point<steady_clock>& timepoint)
{
    timespec ts{};
    ts.tv_sec = duration_cast<seconds>(timepoint.time_since_epoch()).count();
    ts.tv_nsec =
        duration_cast<nanoseconds>(timepoint.time_since_epoch()).count() - ts.tv_sec * 1000000000L;
    return ts;
}

Timer::Timer(std::chrono::milliseconds timeout, IExternalNotification& notification)
    : mTimeout{timeout}
    , mMutex(PTHREAD_MUTEX_INITIALIZER)
    , mIsRunning{false}
    , mNotification{notification}
{
    pthread_condattr_init(&mAttr);
    pthread_condattr_setclock(&mAttr, CLOCK_MONOTONIC);
    pthread_cond_init(&mShouldStop, &mAttr);
}

void Timer::start()
{
    if (!mIsRunning) {
        mIsRunning = true;
        mTimerThread = std::thread(&Timer::notificationLoop, this);
    }
}

Timer::~Timer() { stop(); }

void Timer::stop()
{
    mIsRunning = false;
    pthread_cond_broadcast(&mShouldStop);
    if (mTimerThread.joinable()) {
        mTimerThread.join();
    }
}

void Timer::notificationLoop()
{
    auto startTimeStamp = steady_clock::now();
    auto diff = startTimeStamp - startTimeStamp;

    while (mIsRunning) {
        while (diff > mTimeout) {
            diff -= mTimeout;
        }

        const auto ts = timepointToTimespec(steady_clock::now() + mTimeout - diff);
        pthread_mutex_lock(&mMutex);
        const auto rc = pthread_cond_timedwait(&mShouldStop, &mMutex, &ts);
        pthread_mutex_unlock(&mMutex);

        if (rc == ETIMEDOUT) {
            startTimeStamp = steady_clock::now();
            mNotification.notify();
            diff = steady_clock::now() - startTimeStamp;
        }
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
