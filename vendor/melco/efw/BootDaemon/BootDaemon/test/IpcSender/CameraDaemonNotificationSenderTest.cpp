/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IClientIdProviderMock.h"
#include "IRawMessageSenderMock.h"

#include <Message.h>

#include "CameraDaemonNotificationSender.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using com::mitsubishielectric::ahu::common::Message;
using ::testing::NiceMock;
using ::testing::Return;

class CameraDaemonNotificationSenderTest : public ::testing::Test {
protected:
    CameraDaemonNotificationSenderTest()
        : mCameraDaemonNotificationSender{mRawMessageSenderMock, mClientIdProviderMock}
    {
    }

    ~CameraDaemonNotificationSenderTest() override;

    const ClientId mDefaultClientId;
    NiceMock<IRawMessageSenderMock> mRawMessageSenderMock;
    NiceMock<IClientIdProviderMock> mClientIdProviderMock;

    CameraDaemonNotificationSender mCameraDaemonNotificationSender;
};

TEST_F(CameraDaemonNotificationSenderTest, trigger_all_destructors)
{
    auto cameraDaemonNotificationSender{std::make_unique<CameraDaemonNotificationSender>(
        mRawMessageSenderMock, mClientIdProviderMock)};
}

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
CameraDaemonNotificationSenderTest::~CameraDaemonNotificationSenderTest() {}

TEST_F(CameraDaemonNotificationSenderTest, should_send_switchCameraRole_event_message)
{
    const auto testEvent = common::OutBootdEvent::switchCameraRole;

    EXPECT_CALL(mClientIdProviderMock, getClientId(ClientType::CameraDaemon))
        .WillOnce(Return(mDefaultClientId));

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mCameraDaemonNotificationSender.switchCameraRole();
}

TEST_F(CameraDaemonNotificationSenderTest, should_send_switchRoleOfTouchControl_event_message)
{
    const auto testEvent = common::OutBootdEvent::switchRoleOfTouchControl;

    EXPECT_CALL(mClientIdProviderMock, getClientId(ClientType::CameraDaemon))
        .WillOnce(Return(mDefaultClientId));

    EXPECT_CALL(mRawMessageSenderMock, send(mDefaultClientId, testEvent)).Times(1);

    mCameraDaemonNotificationSender.switchRoleOfTouchControl();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
