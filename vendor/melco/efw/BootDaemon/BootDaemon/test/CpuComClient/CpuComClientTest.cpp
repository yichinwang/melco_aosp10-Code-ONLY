/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComClient.h"
#include "IDispStatusSender.h"
#include "IEarlyStartCompleteSender.h"
#include "IShutdownAnimationStatusSender.h"
#include "ISwitchOnStatusRequestSender.h"
#include "MockIEventReceiver.h"

#include <gtest/gtest.h>
#include <mock/mock_CpuCom.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using ::testing::NiceMock;
using ::testing::Test;

using cpucom::v2::mock_ICpuCom;

class CpuComClientTest : public Test {
public:
    CpuComClientTest()
        : mCpuComMock{std::make_shared<NiceMock<mock_ICpuCom>>()}
        , mCpuComClientTest{mCpuComMock, mMockEventReceiver}
    {
    }

protected:
    ~CpuComClientTest() override;

    NiceMock<MockIEventReceiver> mMockEventReceiver;
    std::shared_ptr<NiceMock<mock_ICpuCom>> mCpuComMock;

    CpuComClient mCpuComClientTest;
};

CpuComClientTest::~CpuComClientTest() {}

TEST_F(CpuComClientTest, trigger_all_destructors)
{
    auto cpuComClient{std::make_unique<CpuComClient>(mCpuComMock, mMockEventReceiver)};
}

TEST_F(CpuComClientTest, must_call_connect_method)
{
    EXPECT_CALL(*mCpuComMock, connect()).Times(1);
    mCpuComClientTest.connect();
}

TEST_F(CpuComClientTest, must_not_call_connect_method_during_second_invocation)
{
    EXPECT_CALL(*mCpuComMock, connect()).Times(1);
    CpuComClient cpuComClient{mCpuComMock, mMockEventReceiver};
    cpuComClient.connect();
    cpuComClient.connect();
}

TEST_F(CpuComClientTest, must_return_earlyStartCompleteSender)
{
    IEarlyStartCompleteSender* expextedEarlyStartCompleteSender =
        &mCpuComClientTest.getEarlyStartCompleteSender();
    EXPECT_NE(expextedEarlyStartCompleteSender, nullptr);
}

TEST_F(CpuComClientTest, must_return_dispStatusSender)
{
    IDispStatusSender* expextedDispStatusSender = &mCpuComClientTest.getDispStatusSender();
    EXPECT_NE(expextedDispStatusSender, nullptr);
}

TEST_F(CpuComClientTest, must_return_shutdownAnimationStatusSender)
{
    IShutdownAnimationStatusSender* expextedShutdownAnimationStatusSender =
        &mCpuComClientTest.getShutdownAnimationStatusSender();
    EXPECT_NE(expextedShutdownAnimationStatusSender, nullptr);
}

TEST_F(CpuComClientTest, must_return_switchOnStatusRequestSender)
{
    ISwitchOnStatusRequestSender* expextedSwitchOnStatusRequestSender =
        &mCpuComClientTest.getSwitchOnStatusRequestSender();
    EXPECT_NE(expextedSwitchOnStatusRequestSender, nullptr);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
