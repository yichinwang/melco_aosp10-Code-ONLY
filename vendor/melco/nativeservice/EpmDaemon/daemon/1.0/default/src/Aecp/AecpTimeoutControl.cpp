/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AecpTimeoutControl.h"

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because it uses system calls
// and cannot be covered by unit tests

#include <algorithm>
#include <cerrno>
#include <chrono>
#include <cstdint>
#include <limits>

namespace {

using namespace std::chrono;

const timespec TIMESPEC_MAX = {
    .tv_sec = std::numeric_limits<time_t>::max(),
    .tv_nsec = 999999999L,  // valid values are [0, 999999999]
};

timespec timepointToTimespec(const time_point<steady_clock>& timepoint)
{
    timespec ts;
    ts.tv_sec = duration_cast<seconds>(timepoint.time_since_epoch()).count();
    ts.tv_nsec =
        duration_cast<nanoseconds>(timepoint.time_since_epoch()).count() - ts.tv_sec * 1000000000L;
    return ts;
}

}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

AecpTimeoutControl::AecpTimeoutControl()
    : mStarted{true}
{
    mMutex = PTHREAD_MUTEX_INITIALIZER;
    pthread_condattr_init(&mTimeoutCondAttr);
    pthread_condattr_setclock(&mTimeoutCondAttr, CLOCK_MONOTONIC);
    pthread_cond_init(&mCondVar, &mTimeoutCondAttr);
}

AecpTimeoutControl::~AecpTimeoutControl()
{
    pthread_cond_destroy(&mCondVar);
    pthread_mutex_destroy(&mMutex);
}

void AecpTimeoutControl::createTask(uint16_t id,
                                    std::chrono::milliseconds timeout,
                                    std::function<void()>&& callback)
{
    pthread_mutex_lock(&mMutex);
    mTimepoints[id] = timepointToTimespec(steady_clock::now() + timeout);
    mTimeouts[id] = timeout;
    mCallbacks[id] = callback;
    pthread_cond_broadcast(&mCondVar);
    pthread_mutex_unlock(&mMutex);
}

void AecpTimeoutControl::rescheduleTask(uint16_t id)
{
    pthread_mutex_lock(&mMutex);
    if (mCallbacks.count(id) > 0) {
        mTimepoints[id] = timepointToTimespec(steady_clock::now() + mTimeouts[id]);
    }
    pthread_cond_broadcast(&mCondVar);
    pthread_mutex_unlock(&mMutex);
}

void AecpTimeoutControl::terminateTask(uint16_t id)
{
    pthread_mutex_lock(&mMutex);
    mTimepoints.erase(id);
    mTimeouts.erase(id);
    mCallbacks.erase(id);
    pthread_cond_broadcast(&mCondVar);
    pthread_mutex_unlock(&mMutex);
}

void AecpTimeoutControl::terminateAllTask()
{
    mStarted = false;
    pthread_cond_broadcast(&mCondVar);
}

void AecpTimeoutControl::mainLoop()
{
    std::pair<uint16_t, timespec> taskData;
    std::function<void()> callback;

    while (mStarted) {
        taskData.second = TIMESPEC_MAX;

        pthread_mutex_lock(&mMutex);
        if (!mTimepoints.empty()) {
            taskData = getNextTaskData();
        }

        const int rc = pthread_cond_timedwait(&mCondVar, &mMutex, &taskData.second);
        if (rc == ETIMEDOUT) {
            const uint16_t key = taskData.first;
            callback = std::move(mCallbacks[key]);

            mCallbacks.erase(key);
            mTimepoints.erase(key);
            mTimeouts.erase(key);
            pthread_mutex_unlock(&mMutex);

            callback();
        }
        else {
            pthread_mutex_unlock(&mMutex);
        }
    }
}

std::pair<uint16_t, timespec> AecpTimeoutControl::getNextTaskData() const
{
    return *std::min_element(mTimepoints.cbegin(), mTimepoints.cend(),
                             [](const auto& l, const auto& r) {
                                 timespec l_timepoint = l.second;
                                 timespec r_timepoint = r.second;

                                 if (l_timepoint.tv_sec == r_timepoint.tv_sec) {
                                     return l_timepoint.tv_nsec < r_timepoint.tv_nsec;
                                 }
                                 else {
                                     return l_timepoint.tv_sec < r_timepoint.tv_sec;
                                 }
                             });
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
