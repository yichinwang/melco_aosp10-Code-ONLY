/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IEventReceiverMock.h"
#include "ISubscriptionManagerMock.h"

#include <MessageReceiver.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;

const static std::vector<common::InBootdEvent> EVENTS = {
    common::InBootdEvent::earlyHmiSubscribed,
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
    common::InBootdEvent::earlyServicesFinishedStartupAnimDisplayed,
    common::InBootdEvent::earlyServicesFinishedStartupAndSplash,
    common::InBootdEvent::earlyCamera_On,
    common::InBootdEvent::earlyCamera_Off,
    common::InBootdEvent::surfaceflingerAvaliable};

class MessageReceiverTest : public ::testing::Test {
protected:
    MessageReceiverTest()
        : mMessageReceiver(mEventReceiverMock, mSubscriptionManagerMock)
    {
    }
    ~MessageReceiverTest() override;

    const ClientId testClientId;

    NiceMock<IEventReceiverMock> mEventReceiverMock;
    NiceMock<ISubscriptionManagerMock> mSubscriptionManagerMock;

    MessageReceiver mMessageReceiver;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
MessageReceiverTest::~MessageReceiverTest() {}

TEST_F(MessageReceiverTest, trigger_all_destructors)
{
    auto messageReceiver{
        std::make_unique<MessageReceiver>(mEventReceiverMock, mSubscriptionManagerMock)};
}

/**
 * This test verifies that onMessageReady method with earlyHmiSubscribed_event calls onSubscribe()
 * method from mSubscriptionManager with correct arguments
 */
TEST_F(MessageReceiverTest, should_call_onSubscribe_method_on_earlyHmiSubscribed_event)
{
    const auto testEvent = common::InBootdEvent::earlyHmiSubscribed;

    EXPECT_CALL(mSubscriptionManagerMock, onSubscribe(testClientId, testEvent)).Times(1);

    mMessageReceiver.onMessageReady(testClientId, testEvent);
}

/**
 * This test verifies that onMessageReady method with cameraDaemonSubscribed_event calls
 * onSubscribe() method from mSubscriptionManager with correct arguments
 */
TEST_F(MessageReceiverTest, should_call_onSubscribe_method_on_cameraDaemonSubscribed_event)
{
    const auto testEvent = common::InBootdEvent::cameraDaemonSubscribed;

    EXPECT_CALL(mSubscriptionManagerMock, onSubscribe(testClientId, testEvent));

    mMessageReceiver.onMessageReady(testClientId, testEvent);
}

/**
 * This test verifies that onMessageReady method with others events onSubscribe()
 * method will not be called
 */
TEST_F(MessageReceiverTest, should_NOT_call_onSubscribe_method_on_others_event)
{
    EXPECT_CALL(mSubscriptionManagerMock, onSubscribe(_, _)).Times(0);

    for (const auto& event : EVENTS) {
        if (event != common::InBootdEvent::earlyHmiSubscribed &&
            event != common::InBootdEvent::cameraDaemonSubscribed) {
            mMessageReceiver.onMessageReady(testClientId, event);
        }
    }
}

/**
 * This test verifies that onMessageReady() method calls onEventReceived() method from
 * mEventReceiver object
 */
TEST_F(MessageReceiverTest, should_call_onEventReceived_method_for_any_event)
{
    for (const auto& event : EVENTS) {
        EXPECT_CALL(mEventReceiverMock, onEventReceived(event)).Times(1);
        mMessageReceiver.onMessageReady(testClientId, event);
    }
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
