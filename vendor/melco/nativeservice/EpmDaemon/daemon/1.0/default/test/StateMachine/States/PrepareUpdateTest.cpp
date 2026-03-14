/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PrepareUpdate.h"

#include "MockEndpointFileService.h"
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

class PrepareUpdateTest : public Test {
public:
    PrepareUpdateTest()
        : mPrepareUpdate{mMockEpmdStateMachine, mMockEndpointFileService}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockEndpointFileService> mMockEndpointFileService;
    PrepareUpdate mPrepareUpdate;
};

TEST_F(PrepareUpdateTest, getName) { EXPECT_EQ(mPrepareUpdate.getName(), "PrepareUpdate"); }

TEST_F(PrepareUpdateTest, onEnter_get_Cfg_Fw_Update_no_no)
{
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockEndpointFileService, open(_)).Times(0);

    mPrepareUpdate.onEnter();
}

TEST_F(PrepareUpdateTest, onEnter_get_Cfg_Fw_Update_no_yes)
{
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockEndpointFileService, open(CFG_FILE_PATH)).Times(1);

    mPrepareUpdate.onEnter();
}

TEST_F(PrepareUpdateTest, onEnter_get_Cfg_Fw_Update_yes_no)
{
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockEndpointFileService, open(FW_FILE_PATH)).Times(1);

    mPrepareUpdate.onEnter();
}

TEST_F(PrepareUpdateTest, onEnter_get_Cfg_Fw_Update_yes_yes)
{
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockEndpointFileService, open(FW_FILE_PATH)).Times(1);

    mPrepareUpdate.onEnter();
}

TEST_F(PrepareUpdateTest, onOpen_fileOperationStatus_OK)
{
    const uint16_t testHandle = 0x0001;

    EXPECT_CALL(mMockEpmdFsmContext, setCurrentFileHandle(testHandle));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::EraseFile)).Times(1);

    mPrepareUpdate.onOpen("", EFileOperationStatus::OK, testHandle);
}

TEST_F(PrepareUpdateTest, onOpen_fileOperationStatus_not_OK)
{
    EXPECT_CALL(mMockEpmdFsmContext, setCurrentFileHandle(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::WriteOperationFailed)).Times(1);

    mPrepareUpdate.onOpen("", EFileOperationStatus::FATAL_ERROR, 0x0001);
}

TEST_F(PrepareUpdateTest, onOpenTimeout)
{
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::WriteOperationTimeout)).Times(1);

    mPrepareUpdate.onOpenTimeout("PATH");
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
