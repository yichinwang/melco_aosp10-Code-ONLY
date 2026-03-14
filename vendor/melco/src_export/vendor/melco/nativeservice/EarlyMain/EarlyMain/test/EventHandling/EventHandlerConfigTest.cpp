/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventHandlerConfig.h"

#include "IEventHandlerMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::_;
using ::testing::StrictMock;
using ::testing::Test;

const std::vector<common::InEarlyMainEvent> allEvents{
    common::InEarlyMainEvent::bootDaemonSubscribed,
    common::InEarlyMainEvent::bootDaemonReady,
    common::InEarlyMainEvent::terminationRequest,
    common::InEarlyMainEvent::earlyCameraSubscribed,
    common::InEarlyMainEvent::earlyCameraReady,
    common::InEarlyMainEvent::earlyCameraFinished,
    common::InEarlyMainEvent::userStatus_On,
    common::InEarlyMainEvent::userStatus_Off,
    common::InEarlyMainEvent::reverseGear_On,
    common::InEarlyMainEvent::reverseGear_Off,
    common::InEarlyMainEvent::blackScreenDisplayed,
    common::InEarlyMainEvent::splashTimeout,
    common::InEarlyMainEvent::startupAnimationDisplayed,
    common::InEarlyMainEvent::timeout};

class EventHandlerConfigTest : public Test {
protected:
    EventHandlerConfigTest()
        : mEventHandlerConfig{mEventHandlerMock}
    {
    }

    StrictMock<IEventHandlerMock> mEventHandlerMock;
    EventHandlerConfig mEventHandlerConfig;
};

TEST_F(EventHandlerConfigTest, must_call_addEvent_from_eventHandler)
{
    for (auto event : allEvents) {
        EXPECT_CALL(mEventHandlerMock, addEventHandler(event, _));
    }

    mEventHandlerConfig.doConfig();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
