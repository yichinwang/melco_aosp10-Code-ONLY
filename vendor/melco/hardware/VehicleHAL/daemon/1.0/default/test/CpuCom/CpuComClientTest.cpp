/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MockCpuCmdReceiver.h"
#include "MockCpuComSubscription.h"

#include "CpuComClient.h"

#include <gtest/gtest.h>
#include <mock/mock_CpuCom.h>

namespace vendor {
namespace hardware {
namespace automotive {
namespace vehicle {
namespace V1_0 {

using ::testing::NiceMock;
using ::testing::Test;

using com::mitsubishielectric::ahu::cpucom::v2::mock_ICpuCom;

class CpuComClientTest : public Test {
public:
    CpuComClientTest()
        : mCpuComMock{std::make_shared<NiceMock<mock_ICpuCom>>()}
        , mCpuComClientTest{mCpuComMock, mMockCpuCmdReceiver, mMockCpuComSubscription}
    {
    }

protected:
    ~CpuComClientTest() override;

    std::shared_ptr<NiceMock<mock_ICpuCom>> mCpuComMock;
    NiceMock<MockCpuCmdReceiver> mMockCpuCmdReceiver;
    NiceMock<MockCpuComSubscription> mMockCpuComSubscription;

    CpuComClient mCpuComClientTest;
};

CpuComClientTest::~CpuComClientTest() {}

TEST_F(CpuComClientTest, trigger_all_destructors)
{
    auto cpuComClient{
        std::make_unique<CpuComClient>(mCpuComMock, mMockCpuCmdReceiver, mMockCpuComSubscription)};
}

TEST_F(CpuComClientTest, must_call_connect_method_in_CpuComClient_constructor)
{
    EXPECT_CALL(*mCpuComMock, connect()).Times(1);
    CpuComClient cpuComClient{mCpuComMock, mMockCpuCmdReceiver, mMockCpuComSubscription};
}

TEST_F(CpuComClientTest,
       must_not_call_connect_method_during_second_invocation_after_CpuComClient_constructor)
{
    EXPECT_CALL(*mCpuComMock, connect()).Times(1);
    CpuComClient cpuComClient{mCpuComMock, mMockCpuCmdReceiver, mMockCpuComSubscription};

    EXPECT_CALL(*mCpuComMock, connect()).Times(0);
    cpuComClient.connect();
}

}  // namespace V1_0
}  // namespace vehicle
}  // namespace automotive
}  // namespace hardware
}  // namespace vendor
