/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NotificationCounter.h"
#include <gtest/gtest.h>
#include <mutex>

namespace com::mitsubishielectric::ahu::normalrvc::test {

NotificationCounter::NotificationCounter()
    : mCount(0)
{
}

NotificationCounter& NotificationCounter::operator++()
{
    std::lock_guard<std::mutex> lock(mMutex);
    ++mCount;
    return *this;
}

NotificationCounter& NotificationCounter::operator--()
{
    bool isEqualZero{false};
    {
        std::lock_guard<std::mutex> lock(mMutex);
        EXPECT_GT(mCount, 0) << "The counter has been decreased to zero.";
        isEqualZero = !(--mCount);
    }
    if (isEqualZero)
        mCondition.notify_all();
    return *this;
}

NotificationCounter& NotificationCounter::operator+=(int delta)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mCount += delta;
    return *this;
}

void NotificationCounter::decIfPositive()
{
    bool isEqualZero{false};
    {
        std::lock_guard<std::mutex> lock(mMutex);
        if (mCount > 0)
            isEqualZero = !(--mCount);
    }
    if (isEqualZero)
        mCondition.notify_all();
}

void NotificationCounter::waitForAllNotifications()
{
    std::unique_lock<std::mutex> lock(mMutex);
    if (mCount != 0) {
        mCondition.wait(lock, [this] { return mCount == 0; });
    }
}

bool NotificationCounter::waitForAllNotificationsWithTimeout(std::chrono::milliseconds timeout)
{
    std::unique_lock<std::mutex> lock(mMutex);
    bool result{mCount == 0};
    if (!result) {
        result = mCondition.wait_for(lock, timeout, [this] { return mCount == 0; });
    }
    return result;
}

}  // namespace com::mitsubishielectric::ahu::normalrvc::test
