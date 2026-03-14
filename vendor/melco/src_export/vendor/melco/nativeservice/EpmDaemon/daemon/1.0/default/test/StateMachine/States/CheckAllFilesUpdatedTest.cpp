/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckAllFilesUpdated.h"

#include "Defs.h"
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

class CheckAllFilesUpdatedTest : public Test {
public:
    CheckAllFilesUpdatedTest()
        : mCheckAllFilesUpdated{mMockEpmdStateMachine}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    CheckAllFilesUpdated mCheckAllFilesUpdated;
};

TEST_F(CheckAllFilesUpdatedTest, getName)
{
    EXPECT_EQ(mCheckAllFilesUpdated.getName(), "CheckAllFilesUpdated");
}

TEST_F(CheckAllFilesUpdatedTest, onEnter_Set_Current_File_Handle)
{
    EXPECT_CALL(mMockEpmdFsmContext, setCurrentFileHandle(INVALID_HANDLE));

    mCheckAllFilesUpdated.onEnter();
}

TEST_F(CheckAllFilesUpdatedTest, fw_cfg_updateState_no_no)
{
    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillRepeatedly(Return(EFileUpdateState::UP_TO_DATE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillRepeatedly(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(_)).Times(0);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::RebootAfterUpdate)).Times(1);

    mCheckAllFilesUpdated.onEnter();
}

TEST_F(CheckAllFilesUpdatedTest, fw_cfg_updateState_no_yes)
{
    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillRepeatedly(Return(EFileUpdateState::UP_TO_DATE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_REQUIRED))
        .WillRepeatedly(Return(EFileUpdateState::UPDATE_DONE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(_)).Times(0);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(EFileUpdateState::UPDATE_DONE)).Times(1);

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::RebootAfterUpdate)).Times(1);

    mCheckAllFilesUpdated.onEnter();
}

TEST_F(CheckAllFilesUpdatedTest, fw_cfg_updateState_yes_no)
{
    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_REQUIRED))
        .WillRepeatedly(Return(EFileUpdateState::UPDATE_DONE));

    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillRepeatedly(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(EFileUpdateState::UPDATE_DONE)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(_)).Times(0);

    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::RebootAfterUpdate)).Times(1);

    mCheckAllFilesUpdated.onEnter();
}

TEST_F(CheckAllFilesUpdatedTest, fw_cfg_updateState_yes_yes)
{
    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillRepeatedly(Return(EFileUpdateState::UPDATE_REQUIRED));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillRepeatedly(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(EFileUpdateState::UPDATE_DONE)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::PrepareUpdate)).Times(1);

    mCheckAllFilesUpdated.onEnter();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
