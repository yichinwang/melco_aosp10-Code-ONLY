/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "RebootBootloader.h"

#include "MockEpmdFsmContext.h"
#include "MockEpmdStateMachine.h"
#include "MockRebootRequestSender.h"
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

class RebootBootloaderTest : public Test {
public:
    RebootBootloaderTest()
        : mRebootBootloader{mMockEpmdStateMachine, mMockRebootRequestSender}
    {
        ON_CALL(mMockEpmdStateMachine, context()).WillByDefault(ReturnRef(mMockEpmdFsmContext));
    }

protected:
    void handleErrorCalls()
    {
        EXPECT_CALL(mMockEpmdFsmContext, setNextState(EpmdStateId::CheckUpdateRequired)).Times(1);
        EXPECT_CALL(mMockEpmdFsmContext, setUpdateResult(EUpdateResult::ENDPOINT_REBOOT_FAILED))
            .Times(1);
    }

protected:
    NiceMock<MockRebootRequestSender> mMockRebootRequestSender;
    NiceMock<MockEpmdFsmContext> mMockEpmdFsmContext;
    NiceMock<MockEpmdStateMachine> mMockEpmdStateMachine;
    RebootBootloader mRebootBootloader;
};

TEST_F(RebootBootloaderTest, getName)
{
    EXPECT_EQ(mRebootBootloader.getName(), "RebootBootloader");
}

TEST_F(RebootBootloaderTest, onEnter)
{
    EXPECT_CALL(mMockRebootRequestSender, sendRebootRequest(BOOTLOADER_FILE_PATH)).Times(1);

    mRebootBootloader.onEnter();
}

TEST_F(RebootBootloaderTest, onContinueUpdate_result_true)
{
    EXPECT_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillOnce(Return(ECheckStartupResult::NO_ERROR_UNDER_UPDATE));
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::PrepareUpdate));

    mRebootBootloader.onContinueUpdate();
}

TEST_F(RebootBootloaderTest, onContinueUpdate_result_not_under_update)
{
    EXPECT_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillOnce(Return(ECheckStartupResult::NO_ERROR_NORMAL_OPERATION));

    handleErrorCalls();
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::SwRebootAndRetry)).Times(1);

    mRebootBootloader.onContinueUpdate();
}

TEST_F(RebootBootloaderTest, onContinueUpdate_result_BOOTLOADER_IS_CORRUPTED)
{
    EXPECT_CALL(mMockEpmdFsmContext, getStartupResult())
        .WillOnce(Return(ECheckStartupResult::BOOTLOADER_IS_CORRUPTED));
    handleErrorCalls();
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::HwResetAndRetry)).Times(1);

    mRebootBootloader.onContinueUpdate();
}

TEST_F(RebootBootloaderTest, onRebootError)
{
    handleErrorCalls();
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::HwResetAndRetry)).Times(1);

    mRebootBootloader.onRebootError(ERebootError::NOT_AVAILABLE);
}

TEST_F(RebootBootloaderTest, onUsbConnectionTimeout)
{
    handleErrorCalls();
    EXPECT_CALL(mMockEpmdStateMachine, transitionTo(EpmdStateId::HwResetAndRetry)).Times(1);

    mRebootBootloader.onUsbConnectionTimeout();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
