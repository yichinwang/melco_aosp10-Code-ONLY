/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComListener.h"
#include "MockCpuCmdReceiver.h"

#include <mock/mock_CpuCom.h>

#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

using common::CpuCommand;
using cpucom::v2::mock_ICpuCom;

using ::testing::NiceMock;
using ::testing::StrictMock;
using ::testing::Test;

class CpuComListenerTest : public Test {
public:
    CpuComListenerTest()
        : mCpuComMock{std::make_shared<NiceMock<mock_ICpuCom>>()}
        , mCpuComListener{mCpuComMock}
    {
    }

protected:
    ~CpuComListenerTest();

    std::shared_ptr<NiceMock<mock_ICpuCom>> mCpuComMock;
    CpuComListener mCpuComListener;

    CpuCommand mCpuComand1{0x00, 0x00};
    CpuCommand mCpuComand2{0x01, 0x00};
    CpuCommand mCpuComand3{0x02, 0x00};

    StrictMock<MockCpuCmdReceiver> mMockCpuCmdReceiver1;
    StrictMock<MockCpuCmdReceiver> mMockCpuCmdReceiver2;
    StrictMock<MockCpuCmdReceiver> mMockCpuCmdReceiver3;

    const std::vector<uint8_t> mData;
};

CpuComListenerTest::~CpuComListenerTest() {}

TEST_F(CpuComListenerTest, trigger_all_destructors)
{
    auto cpuComListener{std::make_unique<CpuComListener>(mCpuComMock)};
}

TEST_F(CpuComListenerTest, onReceiveCommandSubscribeToOneCmdOnce)
{
    mCpuComListener.subscribe(mCpuComand1, mMockCpuCmdReceiver1);

    EXPECT_CALL(mMockCpuCmdReceiver1, onReceive(mCpuComand1, mData)).Times(1);

    mCpuComListener.onReceiveCommand(mCpuComand1, mData);
}

TEST_F(CpuComListenerTest, onReceiveCommandSubscribeToOneCmdTwice)
{
    mCpuComListener.subscribe(mCpuComand1, mMockCpuCmdReceiver1);
    mCpuComListener.subscribe(mCpuComand1, mMockCpuCmdReceiver2);

    EXPECT_CALL(mMockCpuCmdReceiver1, onReceive(mCpuComand1, mData)).Times(1);
    EXPECT_CALL(mMockCpuCmdReceiver2, onReceive(mCpuComand1, mData)).Times(0);

    mCpuComListener.onReceiveCommand(mCpuComand1, mData);
}

TEST_F(CpuComListenerTest, onReceiveCommandSubscribeToDifferentCmdAndReceiveOne)
{
    mCpuComListener.subscribe(mCpuComand1, mMockCpuCmdReceiver1);
    mCpuComListener.subscribe(mCpuComand2, mMockCpuCmdReceiver2);

    EXPECT_CALL(mMockCpuCmdReceiver1, onReceive(mCpuComand1, mData)).Times(1);
    EXPECT_CALL(mMockCpuCmdReceiver2, onReceive(mCpuComand1, mData)).Times(0);

    mCpuComListener.onReceiveCommand(mCpuComand1, mData);
}

TEST_F(CpuComListenerTest, onReceiveCommandSubscribeToDifferentCmdAndReceiveBoth)
{
    mCpuComListener.subscribe(mCpuComand1, mMockCpuCmdReceiver1);
    mCpuComListener.subscribe(mCpuComand2, mMockCpuCmdReceiver2);

    EXPECT_CALL(mMockCpuCmdReceiver1, onReceive(mCpuComand1, mData)).Times(1);
    EXPECT_CALL(mMockCpuCmdReceiver2, onReceive(mCpuComand2, mData)).Times(1);

    mCpuComListener.onReceiveCommand(mCpuComand1, mData);
    mCpuComListener.onReceiveCommand(mCpuComand2, mData);
}

TEST_F(CpuComListenerTest, onReceiveCommandSubscribeToOneAndReceiveOtherCommand)
{
    mCpuComListener.subscribe(mCpuComand1, mMockCpuCmdReceiver1);

    mCpuComListener.onReceiveCommand(mCpuComand2, mData);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
