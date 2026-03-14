/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockIRawMessageSender.h"
#include <Message.h>
#include <MessageType.h>
#include <SubscriptionResponseSender.h>
#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace ::testing;
using com::mitsubishielectric::ahu::common::Message;

using common::MessageType;
using common::SubscriptionResponse;
using common::SubscriptionResponseStatus;

class SubscriptionResponseSenderTest : public Test {
public:
    SubscriptionResponseSenderTest()
        : subscriptionResponseSender{mMockIRawMessageSender}
    {
    }

    MockIRawMessageSender mMockIRawMessageSender;
    SubscriptionResponseSender subscriptionResponseSender;
};

TEST_F(SubscriptionResponseSenderTest, trigger_all_destructors_for_different_memory_types)
{
    auto subscriptionResponseSender{
        std::make_unique<SubscriptionResponseSender>(mMockIRawMessageSender)};
}

TEST_F(SubscriptionResponseSenderTest, sendSubscribeResponseTest)
{
    const int clientId = 42;

    const SubscriptionResponse sr{
        .mRequestId = 235443,
        .mStatus = SubscriptionResponseStatus::KEY_NOT_FOUND,
    };

    const auto rawResponse = serialize(sr);
    const Message<MessageType> message{MessageType::SUBSCRIBE_RESPONSE, rawResponse};
    const auto rawMessage = message.serialize();

    EXPECT_CALL(mMockIRawMessageSender, send(clientId, ContainerEq(rawMessage))).Times(1);

    subscriptionResponseSender.sendSubscribeResponse(clientId, sr);
}

TEST_F(SubscriptionResponseSenderTest, sendUnsubscribeResponseTest)
{
    const int clientId = 42;

    const SubscriptionResponse sr{
        .mRequestId = 235443,
        .mStatus = SubscriptionResponseStatus::KEY_NOT_FOUND,
    };

    const auto rawResponse = serialize(sr);
    const Message<MessageType> message{MessageType::UNSUBSCRIBE_RESPONSE, rawResponse};
    const auto rawMessage = message.serialize();

    EXPECT_CALL(mMockIRawMessageSender, send(clientId, ContainerEq(rawMessage))).Times(1);

    subscriptionResponseSender.sendUnsubscribeResponse(clientId, sr);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
