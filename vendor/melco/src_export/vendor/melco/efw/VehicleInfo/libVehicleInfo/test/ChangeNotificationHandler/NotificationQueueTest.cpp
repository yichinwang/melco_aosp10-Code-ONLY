/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NotificationQueue.h"
#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace lib {

using namespace testing;
using data_t = std::vector<std::uint8_t>;

MATCHER_P(CyclicNotificationEqual, cn, "")
{
    return arg.mName == cn.mName && arg.mData == cn.mData && arg.mType == cn.mType;
}

class NotificationQueueTest : public Test {
protected:
    NotificationQueueTest()
    {
        for (uint8_t i = 1; i < 10; i++) {
            std::string key = std::to_string(i);
            data_t data(i, 3);
            common::CyclicNotification notification{key, data, common::ParamType::TYPE_INT};

            notifications.push_back(notification);
        }
    }

    std::vector<common::CyclicNotification> notifications;
    NotificationQueue mNotificationQueue;
};

TEST_F(NotificationQueueTest, trigger_all_destructors_for_different_memory_types)
{
    auto notificationQueue{std::make_unique<NotificationQueue>()};
}

TEST_F(NotificationQueueTest, handleQueue)
{
    for (const auto& notification : notifications) {
        mNotificationQueue.handle(notification);
    }

    for (const auto& notification : notifications) {
        auto value = mNotificationQueue.readQueue();
        EXPECT_THAT(value, CyclicNotificationEqual(notification));
    }
}

TEST_F(NotificationQueueTest, handleQueueLock)
{
    std::thread t([&]() {
        for (const auto& notification : notifications) {
            std::this_thread::sleep_for(std::chrono::milliseconds(100));
            mNotificationQueue.handle(notification);
        }
    });
    for (const auto& notification : notifications) {
        mNotificationQueue.waitNotEmpty();
        auto value = mNotificationQueue.readQueue();
        EXPECT_THAT(value, CyclicNotificationEqual(notification));
    }
    t.join();
}

TEST_F(NotificationQueueTest, waitNotEmpty_must_return_True_if_queue_is_not_empty)
{
    mNotificationQueue.handle(notifications[0]);
    ASSERT_TRUE(mNotificationQueue.waitNotEmpty());
}

}  // namespace lib
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
