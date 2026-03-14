/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WriteOperationTimeout.h"

#include "MockEpmdFsmContext.h"
#include "MockEpmdStateMachine.h"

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
using ::testing::Return;
using ::testing::ReturnRef;
using ::testing::Test;

class WriteOperationTimeoutTest : public Test {
public:
    WriteOperationTimeoutTest()
        : mWriteOperationTimeout{mMockEpmdStateMachine}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    WriteOperationTimeout mWriteOperationTimeout;
};

TEST_F(WriteOperationTimeoutTest, getName)
{
    EXPECT_EQ(mWriteOperationTimeout.getName(), "WriteOperationTimeout");
}

TEST_F(WriteOperationTimeoutTest, onEnter_fwUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, setNextState(EpmdStateId::CheckUpdateRequired)).Times(1);

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockEpmdFsmContext, setUpdateResult(EUpdateResult::WRITE_FW_FAILED)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::HwResetAndRetry)).Times(1);

    mWriteOperationTimeout.onEnter();
}

TEST_F(WriteOperationTimeoutTest, onEnter_cfgUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, setNextState(EpmdStateId::CheckUpdateRequired)).Times(1);

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockEpmdFsmContext, setUpdateResult(EUpdateResult::WRITE_CFG_FAILED)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::HwResetAndRetry)).Times(1);

    mWriteOperationTimeout.onEnter();
}

TEST_F(WriteOperationTimeoutTest, onEnter_noUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, setNextState(EpmdStateId::CheckUpdateRequired)).Times(1);

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockEpmdFsmContext, setUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::HwResetAndRetry)).Times(1);

    mWriteOperationTimeout.onEnter();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
