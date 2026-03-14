/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HwResetAndRetry.h"

#include "MockEndpointPowerControl.h"
#include "MockEpmdFsmContext.h"
#include "MockEpmdStateMachine.h"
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

class HwResetAndRetryTest : public Test {
public:
    HwResetAndRetryTest()
        : mHwResetAndRetry{mMockEpmdStateMachine, mMockEndpointPowerControl, mMockResultNotifier}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEndpointPowerControl> mMockEndpointPowerControl;
    NiceMock<MockResultNotifier> mMockResultNotifier;
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    HwResetAndRetry mHwResetAndRetry;
};

TEST_F(HwResetAndRetryTest, getName) { EXPECT_EQ(mHwResetAndRetry.getName(), "HwResetAndRetry"); }

TEST_F(HwResetAndRetryTest, onEnter_getRetry_false_bothUpdatesRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, getRetry()).WillOnce(Return(false));
    EXPECT_CALL(mMockEpmdFsmContext, setRetry(true)).Times(1);

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);

    EXPECT_CALL(mMockEndpointPowerControl, resetEndpoint()).Times(1);

    EXPECT_CALL(mMockResultNotifier, onHwResetRequested()).Times(1);

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mHwResetAndRetry.onEnter();
}

TEST_F(HwResetAndRetryTest, onEnter_getRetry_false_fwUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, getRetry()).WillOnce(Return(false));
    EXPECT_CALL(mMockEpmdFsmContext, setRetry(true)).Times(1);

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(_)).Times(0);

    EXPECT_CALL(mMockEndpointPowerControl, resetEndpoint()).Times(1);

    EXPECT_CALL(mMockResultNotifier, onHwResetRequested()).Times(1);

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mHwResetAndRetry.onEnter();
}

TEST_F(HwResetAndRetryTest, onEnter_getRetry_false_cfgUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, getRetry()).WillOnce(Return(false));
    EXPECT_CALL(mMockEpmdFsmContext, setRetry(true)).Times(1);

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UPDATE_DONE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(_)).Times(0);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);

    EXPECT_CALL(mMockEndpointPowerControl, resetEndpoint()).Times(1);

    EXPECT_CALL(mMockResultNotifier, onHwResetRequested()).Times(1);

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mHwResetAndRetry.onEnter();
}

TEST_F(HwResetAndRetryTest, onEnter_getRetry_false_noUpdateRequired)
{
    EXPECT_CALL(mMockEpmdFsmContext, getRetry()).WillOnce(Return(false));
    EXPECT_CALL(mMockEpmdFsmContext, setRetry(true)).Times(1);

    EXPECT_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));
    EXPECT_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillOnce(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(_)).Times(0);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(_)).Times(0);

    EXPECT_CALL(mMockEndpointPowerControl, resetEndpoint()).Times(1);

    EXPECT_CALL(mMockResultNotifier, onHwResetRequested()).Times(1);

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mHwResetAndRetry.onEnter();
}

TEST_F(HwResetAndRetryTest, onEnter_getRetry_true)
{
    static constexpr EUpdateResult TEST_UPDATE_RESULT{EUpdateResult::OTHER_ERROR};
    ON_CALL(mMockEpmdFsmContext, getRetry()).WillByDefault(Return(true));
    ON_CALL(mMockEpmdFsmContext, getUpdateResult()).WillByDefault(Return(TEST_UPDATE_RESULT));

    EXPECT_CALL(mMockEpmdFsmContext, getUpdateResult()).WillOnce(Return(TEST_UPDATE_RESULT));
    EXPECT_CALL(mMockResultNotifier, onUpdateResult(TEST_UPDATE_RESULT)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::NormalOperation)).Times(1);
    EXPECT_CALL(mMockEndpointPowerControl, resetEndpoint()).Times(0);

    mHwResetAndRetry.onEnter();
}

TEST_F(HwResetAndRetryTest, onContinueUpdate_BOOTLOADER_IS_NOT_CORRUPTED)
{
    static constexpr EpmdStateId TEST_EPMD_STATE_ID{EpmdStateId::NormalOperation};

    EXPECT_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillOnce(Return(ECheckStartupResult::NO_ERROR_NORMAL_OPERATION));
    EXPECT_CALL(mMockEpmdFsmContext, getNextState()).WillOnce(Return(TEST_EPMD_STATE_ID));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(TEST_EPMD_STATE_ID)).Times(1);

    mHwResetAndRetry.onContinueUpdate();
}

TEST_F(HwResetAndRetryTest, onContinueUpdate_BOOTLOADER_IS_CORRUPTED)
{
    EXPECT_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillOnce(Return(ECheckStartupResult::BOOTLOADER_IS_CORRUPTED));
    EXPECT_CALL(mMockEpmdFsmContext, getNextState()).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(_)).Times(0);

    mHwResetAndRetry.onContinueUpdate();
}

TEST_F(HwResetAndRetryTest, onUsbConnectionTimeout)
{
    constexpr EUpdateResult updateResult = EUpdateResult::OTHER_ERROR;
    ON_CALL(mMockEpmdFsmContext, getUpdateResult).WillByDefault(Return(updateResult));

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(updateResult)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::NormalOperation)).Times(1);

    mHwResetAndRetry.onUsbConnectionTimeout();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
