/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyCameraNotificationSender.h"

#include "MockIEarlyBootDaemonClient.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::StrictMock;
using ::testing::Test;

class EarlyCameraNotificationSenderTest : public Test {
protected:
    EarlyCameraNotificationSenderTest()
        : mEarlyCameraNotificationSender{&mNativeClientMock}
    {
    }
    StrictMock<MockIEarlyBootDaemonClient> mNativeClientMock;

    EarlyCameraNotificationSender mEarlyCameraNotificationSender;
};

TEST_F(EarlyCameraNotificationSenderTest, trigger_all_destructors)
{
    auto earlyCameraNotificationSender{
        std::make_unique<EarlyCameraNotificationSender>(&mNativeClientMock)};
}

TEST_F(EarlyCameraNotificationSenderTest, must_not_call_disconnect_if_client_not_exists)
{
    EarlyCameraNotificationSender earlyCameraNotificationSender{nullptr};
    EXPECT_CALL(mNativeClientMock, disconnect()).Times(0);

    earlyCameraNotificationSender.disconnect();
}

TEST_F(EarlyCameraNotificationSenderTest, must_call_disconnect_if_client_exists)
{
    EXPECT_CALL(mNativeClientMock, disconnect()).Times(1);

    mEarlyCameraNotificationSender.disconnect();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
