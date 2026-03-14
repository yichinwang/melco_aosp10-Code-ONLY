/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockIRawMessageSender.h"
#include <GetResponseSender.h>
#include <Message.h>
#include <MessageType.h>
#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace ::testing;
using com::mitsubishielectric::ahu::common::Message;

using common::GetResponse;
using common::GetResponseStatus;
using common::MessageType;

class GetResponseSenderTest : public Test {
public:
    GetResponseSenderTest()
        : getResponseSender{mMockIRawMessageSender}
    {
    }

    MockIRawMessageSender mMockIRawMessageSender;
    GetResponseSender getResponseSender;
};

TEST_F(GetResponseSenderTest, trigger_all_destructors_for_different_memory_types)
{
    auto getResponseSender{std::make_unique<GetResponseSender>(mMockIRawMessageSender)};
}

TEST_F(GetResponseSenderTest, sendTest)
{
    const int clientId = 42;
    const GetResponse gr{
        .mRequest = 235443,
        .mStatus = GetResponseStatus::KEY_NOT_FOUND,
        .mData = {0x3f, 0x54, 0x11, 0x54, 0xff},
    };

    const auto rawResponse = serialize(gr);
    const Message<MessageType> message{MessageType::GET_RESPONSE, rawResponse};
    const auto rawMessage = message.serialize();

    EXPECT_CALL(mMockIRawMessageSender, send(clientId, ContainerEq(rawMessage))).Times(1);

    getResponseSender.sendGetResponse(clientId, gr);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
