/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdStateMachineExecutor.h"

#include "EpmdStateMachine.h"
#include "MockEpmdStateFactory.h"
#include "com/mitsubishielectric/ahu/appservice/epm/daemon/1.0/types.h"
#include <mock/mock_IExecutor.h>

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

using common::mock_IExecutor;
using ::testing::_;
using ::testing::Test;

class EpmdStateMachineExecutorTest : public Test {
public:
    EpmdStateMachineExecutorTest()
        : mEpmdStateMachine{mMockEpmdStateFactory}
        , mEpmdStateMachineExecutor{mMockExecutor, mEpmdStateMachine}
    {
    }

protected:
    mock_IExecutor mMockExecutor;
    MockEpmdStateFactory mMockEpmdStateFactory;
    EpmdStateMachine mEpmdStateMachine;
    EpmdStateMachineExecutor mEpmdStateMachineExecutor;
};

TEST_F(EpmdStateMachineExecutorTest, onDisconnect_Test)
{
    EXPECT_CALL(mMockExecutor, execute(_)).Times(1);

    mEpmdStateMachineExecutor.onDisconnect();
}

TEST_F(EpmdStateMachineExecutorTest, onStartUpdate_Test)
{
    EXPECT_CALL(mMockExecutor, execute(_)).Times(1);

    mEpmdStateMachineExecutor.onStartUpdate("");
}

TEST_F(EpmdStateMachineExecutorTest, onContinueUpdate_Test)
{
    EXPECT_CALL(mMockExecutor, execute(_)).Times(1);

    mEpmdStateMachineExecutor.onContinueUpdate();
}

TEST_F(EpmdStateMachineExecutorTest, onStopUpdate_Test)
{
    EXPECT_CALL(mMockExecutor, execute(_)).Times(1);

    mEpmdStateMachineExecutor.onStopUpdate();
}

TEST_F(EpmdStateMachineExecutorTest, onStartupResult_Test)
{
    EXPECT_CALL(mMockExecutor, execute(_)).Times(1);

    mEpmdStateMachineExecutor.onStartupResult(ECheckStartupResult::NO_ERROR_NORMAL_OPERATION);
}

TEST_F(EpmdStateMachineExecutorTest, onStopDiagReadTimeout_Test)
{
    EXPECT_CALL(mMockExecutor, execute(_)).Times(1);

    mEpmdStateMachineExecutor.onStopDiagReadTimeout();
}

TEST_F(EpmdStateMachineExecutorTest, onOpen_Test)
{
    EXPECT_CALL(mMockExecutor, execute(_)).Times(1);

    mEpmdStateMachineExecutor.onOpen("", EFileOperationStatus::ALREADY_OPEN, 0);
}

TEST_F(EpmdStateMachineExecutorTest, onClose_Test)
{
    EXPECT_CALL(mMockExecutor, execute(_)).Times(1);

    mEpmdStateMachineExecutor.onClose(0, EFileOperationStatus::ALREADY_OPEN);
}

TEST_F(EpmdStateMachineExecutorTest, onWrite_Test)
{
    EXPECT_CALL(mMockExecutor, execute(_)).Times(1);

    mEpmdStateMachineExecutor.onWrite(0, EFileOperationStatus::ALREADY_OPEN);
}

TEST_F(EpmdStateMachineExecutorTest, onErase_Test)
{
    EXPECT_CALL(mMockExecutor, execute(_)).Times(1);

    mEpmdStateMachineExecutor.onErase(0, EFileOperationStatus::ALREADY_OPEN);
}

TEST_F(EpmdStateMachineExecutorTest, onVerify_Test)
{
    EXPECT_CALL(mMockExecutor, execute(_)).Times(1);

    mEpmdStateMachineExecutor.onVerify(0, EFileOperationStatus::ALREADY_OPEN, file_signature{});
}

TEST_F(EpmdStateMachineExecutorTest, onSign_Test)
{
    EXPECT_CALL(mMockExecutor, execute(_)).Times(1);

    mEpmdStateMachineExecutor.onSign(0, EFileOperationStatus::ALREADY_OPEN);
}

TEST_F(EpmdStateMachineExecutorTest, onOpenTimeout_Test)
{
    EXPECT_CALL(mMockExecutor, execute(_)).Times(1);

    mEpmdStateMachineExecutor.onOpenTimeout("PATH");
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
