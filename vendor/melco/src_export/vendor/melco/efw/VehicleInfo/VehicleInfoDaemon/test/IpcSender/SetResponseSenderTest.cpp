/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockIRawMessageSender.h"
#include <Message.h>
#include <MessageType.h>
#include <SetResponseSender.h>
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
using common::SetResponse;
using common::SetResponseStatus;

class SetResponseSenderTest : public Test {
public:
    SetResponseSenderTest()
        : subscriptionResponseSender{mMockIRawMessageSender}
    {
    }

    MockIRawMessageSender mMockIRawMessageSender;
    SetResponseSender subscriptionResponseSender;
};

TEST_F(SetResponseSenderTest, trigger_all_destructors_for_different_memory_types)
{
    auto setResponseSender{std::make_unique<SetResponseSender>(mMockIRawMessageSender)};
}

TEST_F(SetResponseSenderTest, sendTest)
{
    const int clientId = 42;

    const SetResponse sr{
        .mRequest = 235443,
        .mStatus = SetResponseStatus::KEY_NOT_FOUND,
    };

    const auto rawResponse = serialize(sr);
    const Message<MessageType> message{MessageType::SET_RESPONSE, rawResponse};
    const auto rawMessage = message.serialize();

    EXPECT_CALL(mMockIRawMessageSender, send(clientId, ContainerEq(rawMessage))).Times(1);

    subscriptionResponseSender.sendResponse(clientId, sr);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
