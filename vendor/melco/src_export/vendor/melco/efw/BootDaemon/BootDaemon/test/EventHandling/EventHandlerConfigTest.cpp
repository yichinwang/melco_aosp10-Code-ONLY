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
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Test;

const std::vector<common::InBootdEvent> allEvents{
    common::InBootdEvent::notifyEarlyHmiReady,
    common::InBootdEvent::disclaimerReadyToEnd,
    common::InBootdEvent::splashscreenReadyToEnd,
    common::InBootdEvent::shutdownScreenDisplayEnd,
    common::InBootdEvent::vpsReady,
    common::InBootdEvent::endEarlyHmi,
    common::InBootdEvent::forcedCompletionEarlyServices,
    common::InBootdEvent::cameraDaemonSubscribed,
    common::InBootdEvent::cameraReady,
    common::InBootdEvent::rvcDisplayCompleted,
    common::InBootdEvent::rvcCancelation,
    common::InBootdEvent::displayShutdownAnimationRequest,
    common::InBootdEvent::cancelShutdownAnimationRequest,
    common::InBootdEvent::switchOnStatus_true,
    common::InBootdEvent::switchOnStatus_false,
    common::InBootdEvent::userStatus_on,
    common::InBootdEvent::userStatus_off,
    common::InBootdEvent::earlyServicesFinished,
    common::InBootdEvent::earlyServicesFinishedStartupAndSplash,
    common::InBootdEvent::earlyServicesFinishedStartupAnimDisplayed,
    common::InBootdEvent::earlyCamera_On,
    common::InBootdEvent::earlyCamera_Off,
    common::InBootdEvent::surfaceflingerAvaliable,
    common::InBootdEvent::earlyMainWaitingTimeout,
    common::InBootdEvent::commonTermination,
};

class EventHandlerConfigTest : public Test {
protected:
    EventHandlerConfigTest()
        : mEventHandlerConfig{mEventHandlerMock}
    {
    }

    NiceMock<IEventHandlerMock> mEventHandlerMock;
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
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
