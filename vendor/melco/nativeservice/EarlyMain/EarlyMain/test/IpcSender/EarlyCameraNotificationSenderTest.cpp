/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyCameraNotificationSender.h"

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

class EarlyCameraNotificationSenderTest : public Test {
protected:
    EarlyCameraNotificationSenderTest()
        : mEarlyCameraNotificationSender{mRawMessageSenderMock, mClientidProviderMock}
    {
        ON_CALL(mClientidProviderMock, getClientId(ClientType::EarlyCamera))
            .WillByDefault(Return(defaulClient));
    }

    const int defaulClient{1234};

    NiceMock<IRawMessageSenderMock> mRawMessageSenderMock;
    NiceMock<IClientIdProviderMock> mClientidProviderMock;

    EarlyCameraNotificationSender mEarlyCameraNotificationSender;
};

TEST_F(EarlyCameraNotificationSenderTest, trigger_all_destructors)
{
    auto earlyCameraNotificationSender{std::make_unique<EarlyCameraNotificationSender>(
        mRawMessageSenderMock, mClientidProviderMock)};
}

TEST_F(EarlyCameraNotificationSenderTest, must_send_correct_event_on_rvcOn_method)
{
    const auto testEvent{common::OutEarlyMainEvent::rvcOn};
    Message<common::OutEarlyMainEvent> testMsg{testEvent};
    const auto expectedMsg = testMsg.serialize();

    EXPECT_CALL(mRawMessageSenderMock, send(defaulClient, expectedMsg));

    mEarlyCameraNotificationSender.rvcOn();
}

TEST_F(EarlyCameraNotificationSenderTest, must_send_correct_event_on_rvcOff_method)
{
    const auto testEvent{common::OutEarlyMainEvent::rvcOff};
    Message<common::OutEarlyMainEvent> testMsg{testEvent};
    const auto expectedMsg = testMsg.serialize();

    EXPECT_CALL(mRawMessageSenderMock, send(defaulClient, expectedMsg));

    mEarlyCameraNotificationSender.rvcOff();
}

TEST_F(EarlyCameraNotificationSenderTest, must_send_correct_event_on_terminateEarlyCamera_method)
{
    const auto testEvent{common::OutEarlyMainEvent::terminateEarlyCamera};
    Message<common::OutEarlyMainEvent> testMsg{testEvent};
    const auto expectedMsg = testMsg.serialize();

    EXPECT_CALL(mRawMessageSenderMock, send(defaulClient, expectedMsg));

    mEarlyCameraNotificationSender.terminateEarlyCamera();
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
