/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConditionVariable.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ConditionVariable::ConditionVariable()
{
    mMutex = PTHREAD_MUTEX_INITIALIZER;
    pthread_condattr_init(&mCondAttr);
    pthread_condattr_setclock(&mCondAttr, CLOCK_MONOTONIC);
    pthread_cond_init(&mCondVar, &mCondAttr);
}

ConditionVariable::~ConditionVariable()
{
    pthread_cond_destroy(&mCondVar);
    pthread_mutex_destroy(&mMutex);
    pthread_condattr_destroy(&mCondAttr);
}

void ConditionVariable::lock() { pthread_mutex_lock(&mMutex); }

void ConditionVariable::unlock() { pthread_mutex_unlock(&mMutex); }

void ConditionVariable::notify_all() { pthread_cond_broadcast(&mCondVar); }

int ConditionVariable::wait_until(const TimePoint& timePoint)
{
    return pthread_cond_timedwait(&mCondVar, &mMutex, &timePoint.get());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
