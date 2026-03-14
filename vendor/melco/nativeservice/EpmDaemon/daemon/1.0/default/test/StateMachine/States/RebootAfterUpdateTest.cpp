/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RebootAfterUpdate.h"

#include "MockEpmdFsmContext.h"
#include "MockEpmdStateMachine.h"
#include "MockRebootRequestSender.h"
#include "MockResultNotifier.h"
#include "com/mitsubishielectric/ahu/appservice/epm/daemon/1.0/types.h"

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

class RebootAfterUpdateTest : public Test {
public:
    RebootAfterUpdateTest()
        : mRebootAfterUpdate{mMockEpmdStateMachine, mMockRebootRequestSender, mMockResultNotifier}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    void handleErrorCalls()
    {
        EXPECT_CALL(mMockEpmdFsmContext, setUpdateResult(EUpdateResult::ENDPOINT_REBOOT_FAILED))
            .Times(1);
        EXPECT_CALL(mMockEpmdFsmContext, setNextState(EpmdStateId::CheckUpdateRequired)).Times(1);

        EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::HwResetAndRetry)).Times(1);
    }

protected:
    NiceMock<MockRebootRequestSender> mMockRebootRequestSender;
    NiceMock<MockResultNotifier> mMockResultNotifier;
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    RebootAfterUpdate mRebootAfterUpdate;
};

TEST_F(RebootAfterUpdateTest, getName)
{
    EXPECT_EQ(mRebootAfterUpdate.getName(), "RebootAfterUpdate");
}

TEST_F(RebootAfterUpdateTest, onEnter)
{
    EXPECT_CALL(mMockRebootRequestSender, sendRebootRequest(FW_FILE_PATH)).Times(1);

    mRebootAfterUpdate.onEnter();
}

TEST_F(RebootAfterUpdateTest, onContinueUpdate_result_normalOperation)
{
    EXPECT_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillOnce(Return(ECheckStartupResult::NO_ERROR_NORMAL_OPERATION));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::OpenFwAfterReboot));

    mRebootAfterUpdate.onContinueUpdate();
}

TEST_F(RebootAfterUpdateTest, onContinueUpdate_result_retry)
{
    EXPECT_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillOnce(Return(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED));
    EXPECT_CALL(mMockEpmdFsmContext, getRetry()).WillOnce(Return(true));
    EXPECT_CALL(mMockResultNotifier, onUpdateResult(EUpdateResult::ENDPOINT_REBOOT_FAILED))
        .Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::NormalOperation)).Times(1);

    mRebootAfterUpdate.onContinueUpdate();
}

TEST_F(RebootAfterUpdateTest, onContinueUpdate_result_bootloaderCorrupted)
{
    EXPECT_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillOnce(Return(ECheckStartupResult::BOOTLOADER_IS_CORRUPTED));
    EXPECT_CALL(mMockEpmdFsmContext, getRetry()).WillOnce(Return(false));
    EXPECT_CALL(mMockResultNotifier, onUpdateResult(EUpdateResult::ENDPOINT_REBOOT_FAILED))
        .Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::NormalOperation)).Times(1);

    mRebootAfterUpdate.onContinueUpdate();
}

TEST_F(RebootAfterUpdateTest, onContinueUpdate_result_firmwareCorupted_bothUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillOnce(Return(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED));
    EXPECT_CALL(mMockEpmdFsmContext, getRetry()).WillOnce(Return(false));

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);

    handleErrorCalls();

    mRebootAfterUpdate.onContinueUpdate();
}

TEST_F(RebootAfterUpdateTest, onContinueUpdate_result_firmwareCorupted_fwUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillOnce(Return(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED));
    EXPECT_CALL(mMockEpmdFsmContext, getRetry()).WillOnce(Return(false));

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(_)).Times(0);

    handleErrorCalls();

    mRebootAfterUpdate.onContinueUpdate();
}

TEST_F(RebootAfterUpdateTest, onContinueUpdate_result_firmwareCorupted_cfgUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillOnce(Return(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED));
    EXPECT_CALL(mMockEpmdFsmContext, getRetry()).WillOnce(Return(false));

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(_)).Times(0);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);

    handleErrorCalls();

    mRebootAfterUpdate.onContinueUpdate();
}

TEST_F(RebootAfterUpdateTest, onRebootError)
{
    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);

    handleErrorCalls();

    mRebootAfterUpdate.onRebootError(ERebootError::NOT_AVAILABLE);
}

TEST_F(RebootAfterUpdateTest, onUsbConnectionTimeout)
{
    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);

    handleErrorCalls();

    mRebootAfterUpdate.onUsbConnectionTimeout();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
