/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "IpcSender.h"

#include "IClientIdProviderMock.h"
#include "IRawMessageSenderMock.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

using ::testing::NiceMock;
using ::testing::Test;

class IpcSenderTest : public Test {
protected:
    IpcSenderTest()
        : mIpcSender{mRawMessageSenderMock, mClientIdProviderMock}
    {
    }

    NiceMock<IRawMessageSenderMock> mRawMessageSenderMock;
    NiceMock<IClientIdProviderMock> mClientIdProviderMock;

    IpcSender mIpcSender;
};

TEST_F(IpcSenderTest, must_return_correct_object_from_getEarlyCameraNotificationSender)
{
    IEarlyCameraNotificationSender* expectedEarlyCameraNotificationSender =
        &mIpcSender.getEarlyCameraNotificationSender();

    EXPECT_NE(expectedEarlyCameraNotificationSender, nullptr);
}

TEST_F(IpcSenderTest, must_return_correct_object_from_getBootDaemonNotificationSender)
{
    IBootDaemonNotificationSender* expectedBootDaemonNotificationSender =
        &mIpcSender.getBootDaemonNotificationSender();

    EXPECT_NE(expectedBootDaemonNotificationSender, nullptr);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
