/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventProcessor/NotificationTimer.h"
#include "EarlyMain/MockIEarlyCameraClient.h"
#include "EventProcessor/EarlyMainEventReceiver.h"
#include "EventProcessor/MockEventDispatcher.h"

#include <condition_variable>
#include <gtest/gtest.h>
#include <memory>
#include <mutex>

using ::testing::Invoke;
using ::testing::Return;

namespace {
const uint16_t NOTIFICATION_PERIOD_MS{30};
const uint16_t ANSWER_TIMEOUT_MS{1000};
const uint16_t TEST_RESULT_WAITING_MS{100};
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class NotificationTimerTest : public ::testing::Test {
public:
    NotificationTimerTest() {}

    void SetUp() override
    {
        mEventDispatcher = std::make_shared<MockEventDispatcher>();
        ASSERT_NE(mEventDispatcher, nullptr);

        mSender = std::make_shared<MockIEarlyCameraClient>();
        ASSERT_NE(mSender, nullptr);

        mEarlyMainEventReceiver = std::make_shared<EarlyMainEventReceiver>();
        ASSERT_NE(mEarlyMainEventReceiver, nullptr);

        mNotificationTimer = std::make_shared<NotificationTimer>(
            mEventDispatcher, mSender.get(), NOTIFICATION_PERIOD_MS, ANSWER_TIMEOUT_MS);
        ASSERT_NE(mNotificationTimer, nullptr);

        ASSERT_TRUE(mEarlyMainEventReceiver->addListener(*mNotificationTimer));
    }

    void TearDown() override
    {
        ASSERT_TRUE(mEarlyMainEventReceiver->removeListener(*mNotificationTimer));
    }

protected:
    std::shared_ptr<MockEventDispatcher> mEventDispatcher;
    std::shared_ptr<MockIEarlyCameraClient> mSender;
    std::shared_ptr<EarlyMainEventReceiver> mEarlyMainEventReceiver;
    std::shared_ptr<NotificationTimer> mNotificationTimer;
};

TEST_F(NotificationTimerTest, stop_by_timeout)
{
    std::mutex mutex;
    std::condition_variable cond_var;
    bool done{false};

    EXPECT_CALL(*mSender, earlyCameraReady()).WillRepeatedly(Return());
    EXPECT_CALL(*mEventDispatcher, stop()).Times(1).WillOnce(Invoke([&]() -> int {
        std::lock_guard<std::mutex> lock(mutex);
        done = true;
        cond_var.notify_one();
        return 1;
    }));

    mNotificationTimer->start();

    std::unique_lock<std::mutex> lock(mutex);
    EXPECT_TRUE(cond_var.wait_for(
        lock, std::chrono::milliseconds(ANSWER_TIMEOUT_MS + TEST_RESULT_WAITING_MS),
        [&done] { return done; }));
}

TEST_F(NotificationTimerTest, stop_by_earlymain_event)
{
    EXPECT_CALL(*mSender, earlyCameraReady()).WillRepeatedly(Return());
    EXPECT_CALL(*mEventDispatcher, stop()).Times(0);
    mNotificationTimer->start();
    std::this_thread::sleep_for(std::chrono::milliseconds(TEST_RESULT_WAITING_MS));
    mEarlyMainEventReceiver->rvcOff();
    std::this_thread::sleep_for(std::chrono::milliseconds(TEST_RESULT_WAITING_MS));
}

TEST_F(NotificationTimerTest, stop_by_destructor_call)
{
    EXPECT_CALL(*mSender, earlyCameraReady()).WillRepeatedly(Return());
    mNotificationTimer->start();
    std::this_thread::sleep_for(std::chrono::milliseconds(TEST_RESULT_WAITING_MS));
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
