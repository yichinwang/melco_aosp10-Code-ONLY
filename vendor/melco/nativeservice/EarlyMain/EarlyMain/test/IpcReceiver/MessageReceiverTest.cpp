/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageReceiver.h"

#include "IEventReceiverMock.h"
#include "ISubscriptionManagerMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>
#include <vector>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::StrictMock;
using ::testing::Test;

const std::vector<common::InEarlyMainEvent> allEvents{
    common::InEarlyMainEvent::bootDaemonSubscribed,
    common::InEarlyMainEvent::bootDaemonReady,
    common::InEarlyMainEvent::terminationRequest,
    common::InEarlyMainEvent::earlyCameraSubscribed,
    common::InEarlyMainEvent::earlyCameraReady,
    common::InEarlyMainEvent::userStatus_On,
    common::InEarlyMainEvent::userStatus_Off,
    common::InEarlyMainEvent::reverseGear_On,
    common::InEarlyMainEvent::reverseGear_Off,
    common::InEarlyMainEvent::splashTimeout,
    common::InEarlyMainEvent::startupAnimationDisplayed,
};

const std::vector<common::InEarlyMainEvent> notSubscriptionEvents{
    common::InEarlyMainEvent::bootDaemonReady,
    common::InEarlyMainEvent::terminationRequest,
    common::InEarlyMainEvent::earlyCameraReady,
    common::InEarlyMainEvent::userStatus_On,
    common::InEarlyMainEvent::userStatus_Off,
    common::InEarlyMainEvent::reverseGear_On,
    common::InEarlyMainEvent::reverseGear_Off,
    common::InEarlyMainEvent::splashTimeout,
    common::InEarlyMainEvent::startupAnimationDisplayed,
};

const std::vector<common::InEarlyMainEvent> subscriprionEvents{
    common::InEarlyMainEvent::bootDaemonSubscribed,
    common::InEarlyMainEvent::earlyCameraSubscribed,
};

class MessageReceiverTest : public Test {
protected:
    MessageReceiverTest()
        : mMessageReceiver{mEventReceiverMock, mSubscriptionManagerMock}
    {
    }

    const int defaultClienId{1};
    const std::vector<uint8_t> defaultData{1, 2, 3};

    NiceMock<IEventReceiverMock> mEventReceiverMock;
    NiceMock<ISubscriptionManagerMock> mSubscriptionManagerMock;

    MessageReceiver mMessageReceiver;
};

TEST_F(MessageReceiverTest, trigger_all_destructors)
{
    auto messageReceiver{
        std::make_unique<MessageReceiver>(mEventReceiverMock, mSubscriptionManagerMock)};
}

TEST_F(MessageReceiverTest, must_call_onSubscribe_when_earlyCameraSubscribed_event_received)
{
    EXPECT_CALL(mSubscriptionManagerMock,
                onSubscribe(defaultClienId, common::InEarlyMainEvent::earlyCameraSubscribed))
        .Times(1);

    mMessageReceiver.onMessageReady(defaultClienId, common::InEarlyMainEvent::earlyCameraSubscribed,
                                    defaultData);
}

TEST_F(MessageReceiverTest, must_call_onSubscribe_when_bootDaemonSubscribed_event_received)
{
    EXPECT_CALL(mSubscriptionManagerMock,
                onSubscribe(defaultClienId, common::InEarlyMainEvent::bootDaemonSubscribed))
        .Times(1);

    mMessageReceiver.onMessageReady(defaultClienId, common::InEarlyMainEvent::bootDaemonSubscribed,
                                    defaultData);
}

TEST_F(MessageReceiverTest, must_not_call_onSubscribe_on_other_methods)
{
    EXPECT_CALL(mSubscriptionManagerMock, onSubscribe(_, _)).Times(0);

    for (common::InEarlyMainEvent event : notSubscriptionEvents) {
        mMessageReceiver.onMessageReady(defaultClienId, event, defaultData);
    }
}

TEST_F(MessageReceiverTest, must_call_onEventReceiver_for_each_event)
{
    StrictMock<IEventReceiverMock> eventReceiverMock;
    MessageReceiver messageReceiver{eventReceiverMock, mSubscriptionManagerMock};

    for (common::InEarlyMainEvent event : allEvents) {
        EXPECT_CALL(eventReceiverMock, onEventReceived(event)).Times(1);
        messageReceiver.onMessageReady(defaultClienId, event, defaultData);
    }
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
