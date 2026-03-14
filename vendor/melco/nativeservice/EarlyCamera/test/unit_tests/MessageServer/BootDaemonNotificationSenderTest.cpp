/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MessageServer/BootDaemonNotificationSender.h"
#include "MessageServer/MockIClientIdProvider.h"
#include "MessageServer/MockIRawMessageSender.h"
#include <Message.h>

#include <gtest/gtest.h>
#include <memory>

using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class BootDaemonNotificationSenderTest : public ::testing::Test {
public:
    BootDaemonNotificationSenderTest()
        : mClientIdProvider{}
        , mMessageSender{}
        , mBootDaemonNotificationSender{mMessageSender, mClientIdProvider}
    {
    }

protected:
    MockIClientIdProvider mClientIdProvider;
    MockIRawMessageSender mMessageSender;
    BootDaemonNotificationSender mBootDaemonNotificationSender;
};

TEST_F(BootDaemonNotificationSenderTest, cameraOn_received)
{
    using com::mitsubishielectric::ahu::common::Message;
    Message<base::EOutEventMessage> msgToSend{base::EOutEventMessage::CameraStatusOn};

    int clientId{42};
    EXPECT_CALL(mClientIdProvider, getClientId(ClientType::BootDaemon)).WillOnce(Return(clientId));
    EXPECT_CALL(mMessageSender, send(clientId, msgToSend.serialize()));
    mBootDaemonNotificationSender.cameraOn();
}

TEST_F(BootDaemonNotificationSenderTest, cameraOff_received)
{
    using com::mitsubishielectric::ahu::common::Message;
    Message<base::EOutEventMessage> msgToSend{base::EOutEventMessage::CameraStatusOff};

    int clientId{42};
    EXPECT_CALL(mClientIdProvider, getClientId(ClientType::BootDaemon)).WillOnce(Return(clientId));
    EXPECT_CALL(mMessageSender, send(clientId, msgToSend.serialize()));
    mBootDaemonNotificationSender.cameraOff();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
