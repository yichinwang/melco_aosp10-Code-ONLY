/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SwitchOnStatusRequestSender.h"
#include "CpuCommands.h"

#include <mock/mock_CpuCom.h>

#include <gtest/gtest.h>
#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using cpucom::v2::mock_ICpuCom;

using ::testing::_;
using ::testing::StrictMock;
using ::testing::Test;

class SwitchOnStatusRequestSenderTest : public Test {
protected:
    SwitchOnStatusRequestSenderTest()
        : mCpuComMock{std::make_shared<StrictMock<mock_ICpuCom>>()}
        , mSwitchOnStatusRequestSenderTest{mCpuComMock}
    {
    }

protected:
    ~SwitchOnStatusRequestSenderTest();

    std::shared_ptr<StrictMock<mock_ICpuCom>> mCpuComMock;
    SwitchOnStatusRequestSender mSwitchOnStatusRequestSenderTest;
};

SwitchOnStatusRequestSenderTest::~SwitchOnStatusRequestSenderTest() {}

TEST_F(SwitchOnStatusRequestSenderTest, trigger_all_destructors)
{
    auto switchOnStatusRequestSender{std::make_unique<SwitchOnStatusRequestSender>(mCpuComMock)};
}

TEST_F(SwitchOnStatusRequestSenderTest, sendSwitchOnStatusRequest_normalBehavior)
{
    EXPECT_CALL(*mCpuComMock, send(SWITCHON_STATUS_REQUEST, std::vector<uint8_t>())).Times(1);

    mSwitchOnStatusRequestSenderTest.sendSwitchOnStatusRequest();
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
