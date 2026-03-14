/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CheckUpdateRequired.h"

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

class CheckUpdateRequiredTest : public Test {
public:
    CheckUpdateRequiredTest()
        : mCheckUpdateRequired{mMockEpmdStateMachine, mMockResultNotifier}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    NiceMock<MockResultNotifier> mMockResultNotifier;
    CheckUpdateRequired mCheckUpdateRequired;
};

TEST_F(CheckUpdateRequiredTest, getName)
{
    EXPECT_EQ(mCheckUpdateRequired.getName(), "CheckUpdateRequired");
}

TEST_F(CheckUpdateRequiredTest, get_fw_cfg_UpdateRequired_no_no)
{
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(EUpdateResult::NO_ERROR)).Times(1);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::NormalOperation)).Times(1);

    mCheckUpdateRequired.onEnter();
}

TEST_F(CheckUpdateRequiredTest, get_fw_cfg_UpdateRequired_yes_no)
{
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::RebootBootloader)).Times(1);

    mCheckUpdateRequired.onEnter();
}

TEST_F(CheckUpdateRequiredTest, get_fw_cfg_UpdateRequired_no_yes)
{
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UP_TO_DATE));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::RebootBootloader)).Times(1);

    mCheckUpdateRequired.onEnter();
}

TEST_F(CheckUpdateRequiredTest, get_fw_cfg_UpdateRequired_yes_yes)
{
    ON_CALL(mMockEpmdFsmContext, getFwUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));
    ON_CALL(mMockEpmdFsmContext, getCfgUpdateState())
        .WillByDefault(Return(EFileUpdateState::UPDATE_REQUIRED));

    EXPECT_CALL(mMockResultNotifier, onUpdateResult(_)).Times(0);
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::RebootBootloader)).Times(1);

    mCheckUpdateRequired.onEnter();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
