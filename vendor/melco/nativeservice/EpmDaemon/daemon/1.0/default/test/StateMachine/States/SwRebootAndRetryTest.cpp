/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SwRebootAndRetry.h"

#include "Defs.h"
#include "MockEpmdFsmContext.h"
#include "MockEpmdStateMachine.h"
#include "MockRebootRequestSender.h"
#include "MockResultNotifier.h"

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

class SwRebootAndRetryTest : public Test {
public:
    SwRebootAndRetryTest()
        : mSwRebootAndRetry{mMockEpmdStateMachine, mMockRebootRequestSender, mMockResultNotifier}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockRebootRequestSender> mMockRebootRequestSender;
    NiceMock<MockResultNotifier> mMockResultNotifier;
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    SwRebootAndRetry mSwRebootAndRetry;
};

TEST_F(SwRebootAndRetryTest, getName)
{
    EXPECT_EQ(mSwRebootAndRetry.getName(), "SwRebootAndRetry");
}

TEST_F(SwRebootAndRetryTest, onEnter_getRetry_false_bothUpdatesRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, getRetry()).WillOnce(Return(false));
    EXPECT_CALL(mMockEpmdFsmContext, setRetry(true)).Times(1);

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);

    EXPECT_CALL(mMockRebootRequestSender, sendRebootRequest(BOOTLOADER_FILE_PATH)).Times(1);

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mSwRebootAndRetry.onEnter();
}

TEST_F(SwRebootAndRetryTest, onEnter_getRetry_false_fwUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, getRetry()).WillOnce(Return(false));
    EXPECT_CALL(mMockEpmdFsmContext, setRetry(true)).Times(1);

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(_)).Times(0);

    EXPECT_CALL(mMockRebootRequestSender, sendRebootRequest(BOOTLOADER_FILE_PATH)).Times(1);

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mSwRebootAndRetry.onEnter();
}

TEST_F(SwRebootAndRetryTest, onEnter_getRetry_false_cfgUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, getRetry()).WillOnce(Return(false));
    EXPECT_CALL(mMockEpmdFsmContext, setRetry(true)).Times(1);

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(_)).Times(0);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);

    EXPECT_CALL(mMockRebootRequestSender, sendRebootRequest(BOOTLOADER_FILE_PATH)).Times(1);

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mSwRebootAndRetry.onEnter();
}

TEST_F(SwRebootAndRetryTest, onEnter_getRetry_false_noUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, getRetry()).WillOnce(Return(false));
    EXPECT_CALL(mMockEpmdFsmContext, setRetry(true)).Times(1);

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(_)).Times(0);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(_)).Times(0);

    EXPECT_CALL(mMockRebootRequestSender, sendRebootRequest(BOOTLOADER_FILE_PATH)).Times(1);

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mSwRebootAndRetry.onEnter();
}

TEST_F(SwRebootAndRetryTest, onEnter_getRetry_true)
{
    static constexpr EUpdateResult TEST_UPDATE_RESULT{EUpdateResult::NO_ERROR};
    ON_CALL(mMockEpmdFsmContext, getRetry()).WillByDefault(Return(true));
    ON_CALL(mMockEpmdFsmContext, getUpdateResult()).WillByDefault(Return(TEST_UPDATE_RESULT));

    EXPECT_CALL(mMockEpmdFsmContext, getRetry()).WillOnce(Return(true));
    EXPECT_CALL(mMockEpmdFsmContext, setRetry(false)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, getUpdateResult()).WillOnce(Return(TEST_UPDATE_RESULT));
    EXPECT_CALL(mMockResultNotifier, onUpdateResult(TEST_UPDATE_RESULT)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::NormalOperation)).Times(1);
    EXPECT_CALL(mMockRebootRequestSender, sendRebootRequest(_)).Times(0);

    mSwRebootAndRetry.onEnter();
}

static constexpr EpmdStateId TEST_NEXT_STATE{EpmdStateId::NormalOperation};

TEST_F(SwRebootAndRetryTest, onContinueUpdate_BOOTLOADER_IS_NOT_CORRUPTED)
{
    EXPECT_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillOnce(Return(ECheckStartupResult::NO_ERROR_NORMAL_OPERATION));
    EXPECT_CALL(mMockEpmdFsmContext, getNextState()).WillOnce(Return(TEST_NEXT_STATE));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(TEST_NEXT_STATE)).Times(1);

    mSwRebootAndRetry.onContinueUpdate();
}

TEST_F(SwRebootAndRetryTest, onContinueUpdate_BOOTLOADER_IS_CORRUPTED)
{
    EXPECT_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillOnce(Return(ECheckStartupResult::BOOTLOADER_IS_CORRUPTED));
    EXPECT_CALL(mMockEpmdFsmContext, setRetry(false)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setNextState(EpmdStateId::CheckUpdateRequired)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::HwResetAndRetry)).Times(1);

    mSwRebootAndRetry.onContinueUpdate();
}

TEST_F(SwRebootAndRetryTest, onRebootError)
{
    EXPECT_CALL(mMockEpmdFsmContext, setRetry(false)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setNextState(EpmdStateId::CheckUpdateRequired)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::HwResetAndRetry)).Times(1);

    mSwRebootAndRetry.onRebootError(ERebootError::NOT_AVAILABLE);
}

TEST_F(SwRebootAndRetryTest, onUsbConnectionTimeout)
{
    EXPECT_CALL(mMockEpmdFsmContext, setRetry(false)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setNextState(EpmdStateId::CheckUpdateRequired)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::HwResetAndRetry)).Times(1);

    mSwRebootAndRetry.onUsbConnectionTimeout();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
