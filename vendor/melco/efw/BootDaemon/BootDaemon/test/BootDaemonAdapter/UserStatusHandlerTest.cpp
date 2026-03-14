/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UserStatusHandler.h"

#include "MockIEventReceiver.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Test;

class UserStatusHandlerTest : public Test {
protected:
    UserStatusHandlerTest()
        : mUserStatusHandler{mEventReceiverMock}
    {
    }

    NiceMock<MockIEventReceiver> mEventReceiverMock;

    UserStatusHandler mUserStatusHandler;
};

TEST_F(UserStatusHandlerTest, trigger_all_destructors)
{
    auto userStatusHandler = std::make_unique<UserStatusHandler>(mEventReceiverMock);
}

TEST_F(UserStatusHandlerTest, must_send_correct_event_in_onValueChanged_with_userOn)
{
    const std::string userOnValue{"1"};

    EXPECT_CALL(mEventReceiverMock, onEventReceived(common::InBootdEvent::userStatus_on)).Times(1);

    mUserStatusHandler.onValueChanged(userOnValue);
}

TEST_F(UserStatusHandlerTest, must_send_correct_event_in_onValueChanged_with_userOff)
{
    const std::string userOffValue{"0"};

    EXPECT_CALL(mEventReceiverMock, onEventReceived(common::InBootdEvent::userStatus_off)).Times(1);

    mUserStatusHandler.onValueChanged(userOffValue);
}

TEST_F(UserStatusHandlerTest, must_not_send_any_events_in_onValueChanged_with_unknown_value)
{
    const std::string unknownValue{"2"};

    EXPECT_CALL(mEventReceiverMock, onEventReceived(_)).Times(0);

    mUserStatusHandler.onValueChanged(unknownValue);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
