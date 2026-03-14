/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "UserStatusHandler.h"

#include "IEventReceiverMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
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

    const std::string mUserOffValue{"0"};
    const std::string mUserOnValue{"1"};
    NiceMock<IEventReceiverMock> mEventReceiverMock;

    UserStatusHandler mUserStatusHandler;
};

TEST_F(UserStatusHandlerTest, trigger_all_destructors)
{
    auto userStatusHandler{std::make_unique<UserStatusHandler>(mEventReceiverMock)};
}

TEST_F(UserStatusHandlerTest, must_send_userStatusOff_event)
{
    const auto userOffEvent{common::InEarlyMainEvent::userStatus_Off};

    EXPECT_CALL(mEventReceiverMock, onEventReceived(userOffEvent));

    mUserStatusHandler.onValueChanged(mUserOffValue);
}

TEST_F(UserStatusHandlerTest, must_send_userStatusOn_event)
{
    const auto userOnEvent{common::InEarlyMainEvent::userStatus_On};

    EXPECT_CALL(mEventReceiverMock, onEventReceived(userOnEvent));

    mUserStatusHandler.onValueChanged(mUserOnValue);
}

TEST_F(UserStatusHandlerTest, must_not_send_any_events_on_unrecognized_value)
{
    const auto unrecognizedValue{"value"};

    EXPECT_CALL(mEventReceiverMock, onEventReceived(_)).Times(0);

    mUserStatusHandler.onValueChanged(unrecognizedValue);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
