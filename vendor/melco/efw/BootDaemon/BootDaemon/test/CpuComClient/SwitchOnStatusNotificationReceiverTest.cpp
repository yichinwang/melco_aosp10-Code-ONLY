/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SwitchOnStatusNotificationReceiver.h"
#include "CpuCommands.h"
#include "MockIEventReceiver.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::StrictMock;
using ::testing::Test;

using common::InBootdEvent;

class SwitchOnStatusNotificationReceiverTest : public Test {
protected:
    ~SwitchOnStatusNotificationReceiverTest();

    StrictMock<MockIEventReceiver> mMockEventReceiver;
    SwitchOnStatusNotificationReceiver mSwitchOnStatusNotificationReceiverTest{mMockEventReceiver};
};

SwitchOnStatusNotificationReceiverTest::~SwitchOnStatusNotificationReceiverTest() {}

TEST_F(SwitchOnStatusNotificationReceiverTest, trigger_all_destructors)
{
    auto switchOnStatusNotificationReceiver{
        std::make_unique<SwitchOnStatusNotificationReceiver>(mMockEventReceiver)};
}

TEST_F(SwitchOnStatusNotificationReceiverTest, onReceive_invalidCmd)
{
    CpuCommand INVALID_CMD{0x00, 0x00};

    EXPECT_CALL(mMockEventReceiver, onEventReceived(_)).Times(0);

    mSwitchOnStatusNotificationReceiverTest.onReceive(INVALID_CMD, {});
}

TEST_F(SwitchOnStatusNotificationReceiverTest, onReceive_emptyData)
{
    EXPECT_CALL(mMockEventReceiver, onEventReceived(_)).Times(0);

    mSwitchOnStatusNotificationReceiverTest.onReceive(SWITCHON_STATUS_NOTIFICATION, {});
}

TEST_F(SwitchOnStatusNotificationReceiverTest, onReceive_invalidDataRange)
{
    EXPECT_CALL(mMockEventReceiver, onEventReceived(InBootdEvent::switchOnStatus_true)).Times(0);

    mSwitchOnStatusNotificationReceiverTest.onReceive(SWITCHON_STATUS_NOTIFICATION, {UINT8_MAX});
}

TEST_F(SwitchOnStatusNotificationReceiverTest, onReceive_switchOnStatusFalse)
{
    EXPECT_CALL(mMockEventReceiver, onEventReceived(InBootdEvent::switchOnStatus_false)).Times(1);

    mSwitchOnStatusNotificationReceiverTest.onReceive(SWITCHON_STATUS_NOTIFICATION, {0});
}

TEST_F(SwitchOnStatusNotificationReceiverTest, onReceive_switchOnStatusTrue)
{
    EXPECT_CALL(mMockEventReceiver, onEventReceived(InBootdEvent::switchOnStatus_true)).Times(1);

    mSwitchOnStatusNotificationReceiverTest.onReceive(SWITCHON_STATUS_NOTIFICATION, {1});
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
