/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComSubscription.h"
#include "MockCpuCmdReceiver.h"

#include <mock/mock_CpuCom.h>

#include <gtest/gtest.h>

#include <memory>

namespace vendor {
namespace hardware {
namespace automotive {
namespace vehicle {
namespace V1_0 {

using com::mitsubishielectric::ahu::common::CpuCommand;
using com::mitsubishielectric::ahu::cpucom::v2::mock_ICpuCom;

using ::testing::NiceMock;
using ::testing::StrictMock;
using ::testing::Test;

class CpuComSubscriptionTest : public Test {
public:
    CpuComSubscriptionTest()
        : mCpuComMock{std::make_shared<NiceMock<mock_ICpuCom>>()}
        , mCpuComSubscription{mCpuComMock}
    {
    }

protected:
    ~CpuComSubscriptionTest();

    std::shared_ptr<NiceMock<mock_ICpuCom>> mCpuComMock;
    CpuComSubscription mCpuComSubscription;

    CpuCommand mCpuComand1{0x00, 0x00};
    CpuCommand mCpuComand2{0x01, 0x00};
    CpuCommand mCpuComand3{0x02, 0x00};

    StrictMock<MockCpuCmdReceiver> mMockCpuCmdReceiver1;
    StrictMock<MockCpuCmdReceiver> mMockCpuCmdReceiver2;
    StrictMock<MockCpuCmdReceiver> mMockCpuCmdReceiver3;

    const std::vector<uint8_t> mData;
};

CpuComSubscriptionTest::~CpuComSubscriptionTest() {}

TEST_F(CpuComSubscriptionTest, trigger_all_destructors)
{
    auto cpuComListener{std::make_unique<CpuComSubscription>(mCpuComMock)};
}

TEST_F(CpuComSubscriptionTest, onReceiveCommandSubscribeToOneCmdOnce)
{
    mCpuComSubscription.subscribe(mCpuComand1, mMockCpuCmdReceiver1);

    EXPECT_CALL(mMockCpuCmdReceiver1, onReceive(mCpuComand1, mData)).Times(1);

    mCpuComSubscription.onReceiveCommand(mCpuComand1, mData);
}

TEST_F(CpuComSubscriptionTest, onReceiveCommandSubscribeToOneCmdTwice)
{
    mCpuComSubscription.subscribe(mCpuComand1, mMockCpuCmdReceiver1);
    mCpuComSubscription.subscribe(mCpuComand1, mMockCpuCmdReceiver2);

    EXPECT_CALL(mMockCpuCmdReceiver1, onReceive(mCpuComand1, mData)).Times(1);
    EXPECT_CALL(mMockCpuCmdReceiver2, onReceive(mCpuComand1, mData)).Times(0);

    mCpuComSubscription.onReceiveCommand(mCpuComand1, mData);
}

TEST_F(CpuComSubscriptionTest, onReceiveCommandSubscribeToDifferentCmdAndReceiveOne)
{
    mCpuComSubscription.subscribe(mCpuComand1, mMockCpuCmdReceiver1);
    mCpuComSubscription.subscribe(mCpuComand2, mMockCpuCmdReceiver2);

    EXPECT_CALL(mMockCpuCmdReceiver1, onReceive(mCpuComand1, mData)).Times(1);
    EXPECT_CALL(mMockCpuCmdReceiver2, onReceive(mCpuComand1, mData)).Times(0);

    mCpuComSubscription.onReceiveCommand(mCpuComand1, mData);
}

TEST_F(CpuComSubscriptionTest, onReceiveCommandSubscribeToDifferentCmdAndReceiveBoth)
{
    mCpuComSubscription.subscribe(mCpuComand1, mMockCpuCmdReceiver1);
    mCpuComSubscription.subscribe(mCpuComand2, mMockCpuCmdReceiver2);

    EXPECT_CALL(mMockCpuCmdReceiver1, onReceive(mCpuComand1, mData)).Times(1);
    EXPECT_CALL(mMockCpuCmdReceiver2, onReceive(mCpuComand2, mData)).Times(1);

    mCpuComSubscription.onReceiveCommand(mCpuComand1, mData);
    mCpuComSubscription.onReceiveCommand(mCpuComand2, mData);
}

TEST_F(CpuComSubscriptionTest, onReceiveCommandSubscribeToOneAndReceiveOtherCommand)
{
    mCpuComSubscription.subscribe(mCpuComand1, mMockCpuCmdReceiver1);

    mCpuComSubscription.onReceiveCommand(mCpuComand2, mData);
}

}  // namespace V1_0
}  // namespace vehicle
}  // namespace automotive
}  // namespace hardware
}  // namespace vendor
