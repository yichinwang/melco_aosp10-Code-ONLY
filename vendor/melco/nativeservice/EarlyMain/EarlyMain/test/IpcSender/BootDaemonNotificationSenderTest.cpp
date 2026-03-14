/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootDaemonNotificationSender.h"

#include "IClientIdProviderMock.h"
#include "IRawMessageSenderMock.h"

#include <Message.h>

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using com::mitsubishielectric::ahu::common::Message;

using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

class BootDaemonNotificationSenderTest : public Test {
protected:
    BootDaemonNotificationSenderTest()
        : mBootDaemonNotificationSender{mRawMessageSenderMock, mClientIdProviderMock}
    {
        ON_CALL(mClientIdProviderMock, getClientId(ClientType::BootDaemon))
            .WillByDefault(Return(defaultClient));
    }

    const int defaultClient{1234};

    NiceMock<IRawMessageSenderMock> mRawMessageSenderMock;
    NiceMock<IClientIdProviderMock> mClientIdProviderMock;

    BootDaemonNotificationSender mBootDaemonNotificationSender;
};

TEST_F(BootDaemonNotificationSenderTest, trigger_all_destructors)
{
    auto bootDaemonNotificationSender{std::make_unique<BootDaemonNotificationSender>(
        mRawMessageSenderMock, mClientIdProviderMock)};
}

TEST_F(BootDaemonNotificationSenderTest, must_send_correct_event_on_earlyServicesFinished_method)
{
    const auto testEvent{common::OutEarlyMainEvent::earlyServicesFinished};
    const Message<common::OutEarlyMainEvent> testMsg{testEvent};
    const auto expectedMsg = testMsg.serialize();

    EXPECT_CALL(mRawMessageSenderMock, send(defaultClient, expectedMsg));

    mBootDaemonNotificationSender.earlyServicesFinished();
}

TEST_F(BootDaemonNotificationSenderTest,
       must_send_correct_event_on_earlyServicesFinishedStartupAndSplash_method)
{
    const auto testEvent{common::OutEarlyMainEvent::earlyServicesFinishedStartupAndSplash};
    const Message<common::OutEarlyMainEvent> testMsg{testEvent};
    const auto expectedMsg = testMsg.serialize();

    EXPECT_CALL(mRawMessageSenderMock, send(defaultClient, expectedMsg));

    mBootDaemonNotificationSender.earlyServicesFinishedStartupAndSplash();
}

TEST_F(BootDaemonNotificationSenderTest,
       must_send_correct_event_on_earlyServicesFinishedStartupAnimDisplayed_method)
{
    const auto testEvent{common::OutEarlyMainEvent::earlyServicesFinishedStartupAnimDisplayed};
    const Message<common::OutEarlyMainEvent> testMsg{testEvent};
    const auto expectedMsg = testMsg.serialize();

    EXPECT_CALL(mRawMessageSenderMock, send(defaultClient, expectedMsg));

    mBootDaemonNotificationSender.earlyServicesFinishedStartupAnimDisplayed();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
