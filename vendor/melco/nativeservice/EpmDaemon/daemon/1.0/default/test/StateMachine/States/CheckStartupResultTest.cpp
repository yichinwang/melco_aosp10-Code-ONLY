/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckStartupResult.h"

#include "MockEpmdFsmContext.h"
#include "MockEpmdStateMachine.h"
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

class CheckStartupResultTest : public Test {
public:
    CheckStartupResultTest()
        : mCheckStartupResult{mMockEpmdStateMachine, mMockResultNotifier}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockResultNotifier> mMockResultNotifier;
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    CheckStartupResult mCheckStartupResult;
};

TEST_F(CheckStartupResultTest, getName)
{
    EXPECT_EQ(mCheckStartupResult.getName(), "CheckStartupResult");
}

TEST_F(CheckStartupResultTest, onEnter)
{
    ON_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillByDefault(Return(ECheckStartupResult::NO_ERROR_UNDER_UPDATE));

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::StopDiagRead)).Times(1);

    mCheckStartupResult.onEnter();
}

TEST_F(CheckStartupResultTest, onEnter_fw_or_cfg_corrupted)
{
    ON_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillByDefault(Return(ECheckStartupResult::FIRMWARE_OR_CONFIGURATION_IS_CORRUPTED));

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdFsmContext, setCfgUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);
    EXPECT_CALL(mMockEpmdFsmContext, setFwUpdateState(EFileUpdateState::UPDATE_REQUIRED)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::PrepareUpdate)).Times(1);

    mCheckStartupResult.onEnter();
}

TEST_F(CheckStartupResultTest, onEnter_Bootloader_Corrupted)
{
    ON_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillByDefault(Return(ECheckStartupResult::BOOTLOADER_IS_CORRUPTED));

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(EUpdateResult::OTHER_ERROR)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::NormalOperation)).Times(1);

    mCheckStartupResult.onEnter();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
