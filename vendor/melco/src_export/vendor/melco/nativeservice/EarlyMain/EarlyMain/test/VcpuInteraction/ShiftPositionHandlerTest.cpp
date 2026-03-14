/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShiftPositionHandler.h"

#include "IEventReceiverMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::StrictMock;
using ::testing::Test;

class ShiftPositionHandlerTest : public Test {
protected:
    ShiftPositionHandlerTest()
        : mShiftPositionHandler{mEventReceiverMock}
    {
    }

    const std::string mReverseOffValue{"0"};
    const std::string mReverseOnValue{"1"};

    StrictMock<IEventReceiverMock> mEventReceiverMock;
    ShiftPositionHandler mShiftPositionHandler;
};

TEST_F(ShiftPositionHandlerTest, trigger_all_destructors)
{
    auto shiftPositionHandler{std::make_unique<ShiftPositionHandler>(mEventReceiverMock)};
}

TEST_F(ShiftPositionHandlerTest, must_send_reverseGearOff_event)
{
    const auto reverseOffEvent{common::InEarlyMainEvent::reverseGear_Off};
    EXPECT_CALL(mEventReceiverMock, onEventReceived(reverseOffEvent));

    mShiftPositionHandler.onValueChanged(mReverseOffValue);
}

TEST_F(ShiftPositionHandlerTest, must_send_reverseGearOn_event)
{
    const auto reverseOnEvent{common::InEarlyMainEvent::reverseGear_On};

    EXPECT_CALL(mEventReceiverMock, onEventReceived(reverseOnEvent));

    mShiftPositionHandler.onValueChanged(mReverseOnValue);
}

TEST_F(ShiftPositionHandlerTest, must_not_send_any_events_on_unregornized_value)
{
    const auto unrecognizedValue{"value"};

    mShiftPositionHandler.onValueChanged(unrecognizedValue);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
