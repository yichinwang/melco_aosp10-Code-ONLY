/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraDaemonNotificationSender.h"
#include "ICameraDaemonNotificationSender.h"
#include "IEarlyHmiNotificationSender.h"

#include "IClientIdProviderMock.h"
#include "IRawMessageSenderMock.h"
#include "MockIVpdNotificationSender.h"

#include "IpcSender.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

class IpcSenderTest : public ::testing::Test {
protected:
    IpcSenderTest()
        : mIpcSender{mRawMessageSenderMock, mClientIdProviderMock, mVpdNotificationSenderMock}
    {
    }
    ~IpcSenderTest() override;

    IRawMessageSenderMock mRawMessageSenderMock;
    IClientIdProviderMock mClientIdProviderMock;
    MockIVpdNotificationSender mVpdNotificationSenderMock;

    IpcSender mIpcSender;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
IpcSenderTest::~IpcSenderTest(){};

TEST_F(IpcSenderTest, getEarlyHmiNotificationSender_test)
{
    IEarlyHmiNotificationSender* expextedEarlyHmiNotificationSender =
        &mIpcSender.getEarlyHmiNotificationSender();
    ASSERT_NE(expextedEarlyHmiNotificationSender, nullptr);
}

TEST_F(IpcSenderTest, getCameraDaemonNotificationSender_test)
{
    ICameraDaemonNotificationSender* expextedCameraDaemonNotificationSender =
        &mIpcSender.getCameraDaemonNotificationSender();
    ASSERT_NE(expextedCameraDaemonNotificationSender, nullptr);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
