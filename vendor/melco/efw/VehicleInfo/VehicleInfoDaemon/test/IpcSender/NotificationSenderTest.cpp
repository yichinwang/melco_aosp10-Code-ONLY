/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockIRawMessageSender.h"
#include <Message.h>
#include <MessageType.h>
#include <NotificationSender.h>
#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using namespace ::testing;
using com::mitsubishielectric::ahu::common::Message;

using common::CyclicNotification;
using common::MessageType;

class NotificationSenderTest : public Test {
public:
    NotificationSenderTest()
        : notificationSender{mMockIRawMessageSender}
    {
    }

    MockIRawMessageSender mMockIRawMessageSender;
    NotificationSender notificationSender;
};

TEST_F(NotificationSenderTest, trigger_all_destructors_for_different_memory_types)
{
    auto notificationSender{std::make_unique<NotificationSender>(mMockIRawMessageSender)};
}

TEST_F(NotificationSenderTest, sendTest)
{
    const int clientId = 16;
    const CyclicNotification cn{.mName = "KEY_NAME", .mData = {0x3f, 0x54, 0x11, 0x54, 0xff}};

    const auto rawResponse = serialize(cn);
    const Message<MessageType> message{MessageType::NOTIFY_CHANGES, rawResponse};
    const auto rawMessage = message.serialize();

    EXPECT_CALL(mMockIRawMessageSender, send(clientId, ContainerEq(rawMessage))).Times(1);

    notificationSender.sendNotification(clientId, cn);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
