// -*- C++ -*-
/*
 * COPYRIGHT (C) 2018-2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "LocSvcMe_ContextTiming"

#include "ContextTiming.h"
#include "log/Macros.h"

namespace libgnssins {

#define NSEC_PER_MSEC (1000*1000)
#define NSEC_PER_SEC (1000*NSEC_PER_MSEC)

ContextTiming::ContextTiming() :
    mTimerFd(-1),
    mFlags(0)
{
    LOC_LOGD("%s]: ", __func__);

    mutexInit(&mMutex);
    condInit(&mCond);
}

ContextTiming::~ContextTiming()
{
    LOC_LOGD("%s]: ", __func__);

    if (mTimerFd >= 0) {
        close(mTimerFd);
        mTimerFd = -1;
    }

    pthread_cond_destroy(&mCond);
    pthread_mutex_destroy(&mMutex);
}

int
ContextTiming::setup(bool /* exitPending */)
{
    LOC_LOGD("%s]: ", __func__);

    if (mTimerFd >= 0) {
        close(mTimerFd);
        mTimerFd = -1;
    }

    int ret = 0;
    int timerFd = -1;
    struct itimerspec timeout{};

    timerFd = timerfd_create(CLOCK_MONOTONIC, 0);
    if (timerFd < 0) {
        LOC_LOGE("%s]: timerfd_create: errno=%d", __func__, errno);
        goto BAIL;
    }

    timeout.it_interval.tv_sec = 0;
    timeout.it_interval.tv_nsec = 100 * NSEC_PER_MSEC;
    timeout.it_value.tv_sec = timeout.it_interval.tv_sec;
    timeout.it_value.tv_nsec = timeout.it_interval.tv_nsec;

    ret = timerfd_settime(timerFd, 0, &timeout, NULL);
    if (ret < 0) {
        LOC_LOGE("%s]: timerfd_settime: errno=%d", __func__, errno);
        goto BAIL;
    }

    mTimerFd = timerFd;

    return 0;

BAIL:
    if (timerFd >= 0) {
        close(timerFd);
        timerFd = -1;
    }

    return -1;
}

int
ContextTiming::tearDown()
{
    LOC_LOGD("%s]: ", __func__);

    if (mTimerFd >= 0) {
        close(mTimerFd);
        mTimerFd = -1;
    }

    broadcast();

    return 0;
}

int
ContextTiming::execute(bool /* exitPending */)
{
    //LOC_LOGD("%s]: ", __func__);

    uint64_t timeouts = 0;
    ssize_t bytes = read(mTimerFd, &timeouts, sizeof(timeouts));
    if (bytes != static_cast<ssize_t>(sizeof(timeouts))) {
        if (bytes < 0) {
            if (errno == EINTR) {
                // retry
                return 0;
            }
            LOC_LOGE("%s]: read: errno=%d", __func__, errno);
        }
        LOC_LOGE("%s]: read: bytes(%zd) != sizeof(timeouts)",
                 __func__, bytes);
        return -1;
    }

    if (timeouts < 1) {
        LOC_LOGW("%s]: read: (timeouts < 1)", __func__);
        return 0;
    }

    int ret = broadcast();
    if (ret != 0) {
        LOC_LOGW("%s]: broadcast: ret=%d", __func__, ret);
    }

    return 0;
}

int
ContextTiming::mutexInit(pthread_mutex_t* mutex)
{
    pthread_mutexattr_t mutexattr;
    pthread_mutexattr_init(&mutexattr);
    int ret = pthread_mutex_init(mutex, &mutexattr);
    pthread_mutexattr_destroy(&mutexattr);
    return ret;
}

int
ContextTiming::condInit(pthread_cond_t* cond)
{
    pthread_condattr_t condattr;
    pthread_condattr_init(&condattr);
#if defined(__linux__)
    pthread_condattr_setclock(&condattr, CLOCK_MONOTONIC);
#endif
    int ret = pthread_cond_init(cond, &condattr);
    pthread_condattr_destroy(&condattr);
    return ret;
}

}  // namespace libgnssins
