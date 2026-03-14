/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockIGetStatusRequestSender.h"
#include "MockIGetStatusResponseListener.h"

#include "StartupHealthChecker.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::_;
using ::testing::NiceMock;
using ::testing::Test;

class StartupHealthCheckerTest : public Test {
protected:
    StartupHealthCheckerTest()
        : mIGetStatusResponseListenerMock{std::make_shared<
              NiceMock<IGetStatusResponseListenerMock>>()}
        , mStartupHealthChecker{mIGetStatusResponseListenerMock, mIGetStatusRequestSenderMock}
    {
    }
    virtual ~StartupHealthCheckerTest() override;

    std::shared_ptr<IGetStatusResponseListener> mIGetStatusResponseListenerMock;
    NiceMock<IGetStatusRequestSenderMock> mIGetStatusRequestSenderMock;
    StartupHealthChecker mStartupHealthChecker;
};

StartupHealthCheckerTest::~StartupHealthCheckerTest() {}

TEST_F(StartupHealthCheckerTest, startHealthCheck)
{
    EXPECT_CALL(mIGetStatusRequestSenderMock, sendGetStatusRequest(_)).Times(1);
    mStartupHealthChecker.startHealthCheck();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
