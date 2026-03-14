/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WriteOperationFailed.h"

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

class WriteOperationFailedTest : public Test {
public:
    WriteOperationFailedTest()
        : mWriteOperationFailed{mMockEpmdStateMachine}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    WriteOperationFailed mWriteOperationFailed;
};

TEST_F(WriteOperationFailedTest, getName)
{
    EXPECT_EQ(mWriteOperationFailed.getName(), "WriteOperationFailed");
}

TEST_F(WriteOperationFailedTest, onEnter_fwUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, setNextState(EpmdStateId::CheckUpdateRequired)).Times(1);

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockEpmdFsmContext, setUpdateResult(EUpdateResult::WRITE_FW_FAILED)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::SwRebootAndRetry)).Times(1);

    mWriteOperationFailed.onEnter();
}

TEST_F(WriteOperationFailedTest, onEnter_cfgUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, setNextState(EpmdStateId::CheckUpdateRequired)).Times(1);

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockEpmdFsmContext, setUpdateResult(EUpdateResult::WRITE_CFG_FAILED)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::SwRebootAndRetry)).Times(1);

    mWriteOperationFailed.onEnter();
}

TEST_F(WriteOperationFailedTest, onEnter_noUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, setNextState(EpmdStateId::CheckUpdateRequired)).Times(1);

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockEpmdFsmContext, setUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::SwRebootAndRetry)).Times(1);

    mWriteOperationFailed.onEnter();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
