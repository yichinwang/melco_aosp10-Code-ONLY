/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TimerCtrl.h"

#include "VehicleInfoDaemonLog.h"

#include <algorithm>
#include <cstdint>
#include <limits>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using std::chrono::duration_cast;
using std::chrono::nanoseconds;
using std::chrono::seconds;
using std::chrono::steady_clock;
using std::chrono::time_point;
using std::chrono_literals::operator""s;

TimerCtrl::TimerCtrl(ITimeoutReceiver& timeoutReceiver,
                     const TimerIdDurationMap& timerIdDurationMap)
    : mTimeoutReceiver{timeoutReceiver}
    , mTimerIdDurationMap{timerIdDurationMap}
    , mStopTimerLoop{false}
{
    mMutex = PTHREAD_MUTEX_INITIALIZER;

    pthread_condattr_init(&mCondAttr);
    pthread_condattr_setclock(&mCondAttr, CLOCK_MONOTONIC);
    pthread_cond_init(&mCondVar, &mCondAttr);

    mTimerThread = std::thread{&TimerCtrl::timerLoop, this};
}

TimerCtrl::~TimerCtrl()
{
    pthread_mutex_lock(&mMutex);
    mStopTimerLoop = true;
    pthread_cond_broadcast(&mCondVar);
    pthread_mutex_unlock(&mMutex);

    // LCOV_EXCL_START
    // This is excluded from a unit test coverage report because it is hard to test due to
    // multithreading.
    if (mTimerThread.joinable()) {
        mTimerThread.join();
    }
    // LCOV_EXCL_STOP
}

auto TimerCtrl::startTimer(const TimerId timerId) -> void
{
    const auto it{mTimerIdDurationMap.find(timerId)};

    if (it != mTimerIdDurationMap.end()) {
        const auto duration{it->second};
        startTimer(timerId, duration);
    }
    else {
        MLOGW(LogFuncId::VID, LogId::TimerCtrl_startTimer_already_started,
              timerIdToString(timerId));
    }
}

auto TimerCtrl::startTimer(const TimerId timerId, const std::chrono::nanoseconds& duration) -> void
{
    pthread_mutex_lock(&mMutex);

    auto timer{findTimerById(timerId)};

    if (timer == mTimers.end()) {
        const auto ts{timepointToTimespec(steady_clock::now() + duration)};
        mTimers.push_back({timerId, ts, duration});
    }

    pthread_mutex_unlock(&mMutex);
    pthread_cond_broadcast(&mCondVar);
}

auto TimerCtrl::stopTimerRequest(const TimerId timerId) -> void
{
    pthread_mutex_lock(&mMutex);

    mRemoveTimerRequests.push_back(timerId);

    pthread_mutex_unlock(&mMutex);
    pthread_cond_broadcast(&mCondVar);
}

auto TimerCtrl::resetTimer(const TimerId timerId) -> bool
{
    bool result{false};
    pthread_mutex_lock(&mMutex);

    auto timer{findTimerById(timerId)};

    if (timer != mTimers.end()) {
        timer->timePoint = timepointToTimespec(steady_clock::now() + timer->duration);
        result = true;
    }
    else {
        const auto it{mTimerIdDurationMap.find(timerId)};
        if (it != mTimerIdDurationMap.end()) {
            const auto duration{it->second};
            const auto ts{timepointToTimespec(steady_clock::now() + duration)};
            mTimers.push_back({timerId, ts, duration});
            result = true;
        }
    }

    pthread_mutex_unlock(&mMutex);
    pthread_cond_broadcast(&mCondVar);

    return result;
}

auto TimerCtrl::resetTimer(const TimerId timerId, const std::chrono::nanoseconds& duration) -> bool
{
    bool result{false};
    pthread_mutex_lock(&mMutex);

    auto timer{findTimerById(timerId)};

    if (timer != mTimers.end()) {
        timer->timePoint = timepointToTimespec(steady_clock::now() + duration);
        result = true;
    }
    else {
        const auto ts{timepointToTimespec(steady_clock::now() + duration)};
        mTimers.push_back({timerId, ts, duration});
        result = true;
    }

    pthread_mutex_unlock(&mMutex);
    pthread_cond_broadcast(&mCondVar);

    return result;
}

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is hard to test due to
// multithreading
auto TimerCtrl::timerLoop() -> void
{
    const timespec timePointMax = {
        .tv_sec = std::numeric_limits<time_t>::max(),
        .tv_nsec = 999999999L,  // valid values are [0, 999999999]
    };

    bool notifyTimeout = false;
    auto timerId = TimerId::InvalidId;

    while (true) {
        pthread_mutex_lock(&mMutex);
        if (mStopTimerLoop) {
            pthread_mutex_unlock(&mMutex);
            break;
        }

        if (!mTimers.empty()) {
            auto timer = getMinTimer();
            int rc = pthread_cond_timedwait(&mCondVar, &mMutex, &timer->timePoint);
            if (rc == ETIMEDOUT) {
                timerId = timer->id;
                notifyTimeout = true;
                removeTimer(timer);
            }

            if (isTimerRemoveRequestByIdExist(timerId)) {
                notifyTimeout = false;
                stopRequestedTimers();
            }
        }
        else {
            pthread_cond_timedwait(&mCondVar, &mMutex, &timePointMax);
        }
        pthread_mutex_unlock(&mMutex);

        if (notifyTimeout) {
            // "onTimeout()" must be called outside of the locked mutex, as its call may set a new
            // timer which may lead to a deadlock.
            mTimeoutReceiver.onTimeout(timerId);
            timerId = TimerId::InvalidId;
            notifyTimeout = false;
        }
    }
}
// LCOV_EXCL_STOP

auto TimerCtrl::findTimerById(const TimerId timerId) -> std::vector<Timer>::iterator
{
    return std::find_if(mTimers.begin(), mTimers.end(),
                        [&timerId](const auto& e) { return e.id == timerId; });
}

auto TimerCtrl::isTimerRemoveRequestByIdExist(const TimerId timerId) const -> bool
{
    const auto findedRemoveRequestIterator =
        std::find(mRemoveTimerRequests.begin(), mRemoveTimerRequests.end(), timerId);
    return findedRemoveRequestIterator != mRemoveTimerRequests.end();
}

auto TimerCtrl::timepointToTimespec(const time_point<steady_clock>& timePoint) -> timespec
{
    timespec ts;
    ts.tv_sec = duration_cast<seconds>(timePoint.time_since_epoch()).count();
    ts.tv_nsec =
        duration_cast<nanoseconds>(timePoint.time_since_epoch()).count() % nanoseconds(1s).count();
    return ts;
}

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it is hard to test due to
// multithreading.
auto TimerCtrl::getMinTimer() -> std::vector<Timer>::iterator
{
    return std::min_element(begin(mTimers), end(mTimers), [](const Timer& lhs, const Timer& rhs) {
        if (lhs.timePoint.tv_sec == rhs.timePoint.tv_sec) {
            return lhs.timePoint.tv_nsec < rhs.timePoint.tv_nsec;
        }
        return lhs.timePoint.tv_sec < rhs.timePoint.tv_sec;
    });
}

auto TimerCtrl::stopRequestedTimers() -> void
{
    std::for_each(mRemoveTimerRequests.begin(), mRemoveTimerRequests.end(),
                  [this](const TimerId& timerIdRemoveRequest) {
                      const auto removeTimerIterator = findTimerById(timerIdRemoveRequest);
                      if (removeTimerIterator != mTimers.end()) {
                          removeTimer(removeTimerIterator);
                      }
                  });
    mRemoveTimerRequests.clear();
}

auto TimerCtrl::removeTimer(const std::vector<Timer>::iterator& timer) -> void
{
    mTimers.erase(timer);
}
// LCOV_EXCL_STOP

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
