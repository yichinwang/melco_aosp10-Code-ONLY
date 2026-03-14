/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdStateMachine.h"

#include "MockEpmdState.h"
#include "MockEpmdStateFactory.h"
#include "com/mitsubishielectric/ahu/appservice/epm/daemon/1.0/types.h"

#include <memory>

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
using ::testing::ByMove;
using ::testing::NiceMock;
using ::testing::Return;
using ::testing::Test;

constexpr uint16_t TEST_HANDLE = 0x0001;
constexpr uint16_t WRONG_HANDLE = 0x0002;

constexpr auto TEST_STATUS = EFileOperationStatus::OK;

class EpmdStateMachineTest : public Test {
public:
    EpmdStateMachineTest()
        : mEpmdStateMachine{mEpmdStateFactory}
    {
        mMockEpmdState1 = std::make_unique<NiceMock<MockEpmdState>>();
        mMockEpmdState1Raw = mMockEpmdState1.get();
        mMockEpmdState2 = std::make_unique<NiceMock<MockEpmdState>>();
        mMockEpmdState2Raw = mMockEpmdState2.get();

        ON_CALL(mEpmdStateFactory, getState(mEpmdState1, _))
            .WillByDefault(Return(ByMove(std::move(mMockEpmdState1))));
        ON_CALL(mEpmdStateFactory, getState(mEpmdState2, _))
            .WillByDefault(Return(ByMove(std::move(mMockEpmdState2))));

        mEpmdStateMachine.context().setCurrentFileHandle(TEST_HANDLE);

        mEpmdStateMachine.transitionTo(mEpmdState1);
    }

protected:
    const EpmdStateId mEpmdState1 = EpmdStateId::NormalOperation;
    const EpmdStateId mEpmdState2 = EpmdStateId::OpenFwFile;

    std::unique_ptr<NiceMock<MockEpmdState>> mMockEpmdState1;
    NiceMock<MockEpmdState>* mMockEpmdState1Raw;
    std::unique_ptr<NiceMock<MockEpmdState>> mMockEpmdState2;
    NiceMock<MockEpmdState>* mMockEpmdState2Raw;

    NiceMock<MockEpmdStateFactory> mEpmdStateFactory;
    EpmdStateMachine mEpmdStateMachine;
};

TEST_F(EpmdStateMachineTest, Context_Test) { mEpmdStateMachine.context(); }

TEST_F(EpmdStateMachineTest, transition_to_new_state_onEnter_onExit_Test)
{
    ::testing::Sequence s1;

    EXPECT_CALL(*mMockEpmdState1Raw, onExit()).InSequence(s1);
    EXPECT_CALL(*mMockEpmdState2Raw, onEnter()).InSequence(s1);

    mEpmdStateMachine.transitionTo(mEpmdState2);
}

TEST_F(EpmdStateMachineTest, onDisconnect_Called)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onDisconnect()).Times(1);

    mEpmdStateMachine.onDisconnect();
}

TEST_F(EpmdStateMachineTest, onStartUpdate_Called)
{
    const std::string testString{""};

    EXPECT_CALL(*mMockEpmdState1Raw, onStartUpdate(testString)).Times(1);

    mEpmdStateMachine.onStartUpdate(testString);
}

TEST_F(EpmdStateMachineTest, onContinueUpdate_Called)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onContinueUpdate()).Times(1);

    mEpmdStateMachine.onContinueUpdate();
}

TEST_F(EpmdStateMachineTest, onStopUpdate_Called)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onStopUpdate()).Times(1);

    mEpmdStateMachine.onStopUpdate();
}

TEST_F(EpmdStateMachineTest, onTimeout_Called)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onTimeout(TEST_HANDLE)).Times(1);

    mEpmdStateMachine.onTimeout(TEST_HANDLE);
}

TEST_F(EpmdStateMachineTest, onTimeout_Called_incorrect_handle)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onTimeout(_)).Times(0);

    mEpmdStateMachine.onTimeout(0xFF);
}

TEST_F(EpmdStateMachineTest, onOpenTimeout_Called_FW_PATH)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onOpenTimeout(FW_FILE_PATH)).Times(1);

    mEpmdStateMachine.onOpenTimeout(FW_FILE_PATH);
}

TEST_F(EpmdStateMachineTest, onOpenTimeout_Called_CFG_PATH)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onOpenTimeout(CFG_FILE_PATH)).Times(1);

    mEpmdStateMachine.onOpenTimeout(CFG_FILE_PATH);
}

TEST_F(EpmdStateMachineTest, onOpenTimeout_Invalid_PATH)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onOpenTimeout(_)).Times(0);

    mEpmdStateMachine.onOpenTimeout("PATH");
}

TEST_F(EpmdStateMachineTest, onRebootError_Called)
{
    constexpr ERebootError error = ERebootError::NOT_AVAILABLE;

    EXPECT_CALL(*mMockEpmdState1Raw, onRebootError(error)).Times(1);

    mEpmdStateMachine.onRebootError(error);
}

TEST_F(EpmdStateMachineTest, onStartupResult_Called)
{
    constexpr ECheckStartupResult testStartupResult{ECheckStartupResult::NO_ERROR_NORMAL_OPERATION};

    EXPECT_CALL(*mMockEpmdState1Raw, onStartupResult(testStartupResult)).Times(1);

    mEpmdStateMachine.onStartupResult(testStartupResult);
}

TEST_F(EpmdStateMachineTest, onStopDiagReadTimeout_Called)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onStopDiagReadTimeout()).Times(1);

    mEpmdStateMachine.onStopDiagReadTimeout();
}

TEST_F(EpmdStateMachineTest, onOpen_Called_fwPath)
{
    const std::string testString{"/bin/firmware.bin"};

    EXPECT_CALL(*mMockEpmdState1Raw, onOpen(testString, TEST_STATUS, TEST_HANDLE)).Times(1);

    mEpmdStateMachine.onOpen(testString, TEST_STATUS, TEST_HANDLE);
}

TEST_F(EpmdStateMachineTest, onOpen_Called_cfgPath)
{
    const std::string testString{"/bin/configuration.tlv"};

    EXPECT_CALL(*mMockEpmdState1Raw, onOpen(testString, TEST_STATUS, TEST_HANDLE)).Times(1);

    mEpmdStateMachine.onOpen(testString, TEST_STATUS, TEST_HANDLE);
}

TEST_F(EpmdStateMachineTest, onOpen_Called_wrongPath)
{
    const std::string testString{"/bin/wrongPath.bin"};

    EXPECT_CALL(*mMockEpmdState1Raw, onOpen(testString, TEST_STATUS, TEST_HANDLE)).Times(0);

    mEpmdStateMachine.onOpen(testString, TEST_STATUS, TEST_HANDLE);
}

TEST_F(EpmdStateMachineTest, onClose_correctHandle)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onClose(TEST_HANDLE, TEST_STATUS)).Times(1);

    mEpmdStateMachine.onClose(TEST_HANDLE, TEST_STATUS);
}

TEST_F(EpmdStateMachineTest, onClose_wrongHandle)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onClose(_, _)).Times(0);

    mEpmdStateMachine.onClose(WRONG_HANDLE, TEST_STATUS);
}

// Actually, EpmdStateMachine does not handle onRead callback
// but this line is required to improve code coverage
TEST_F(EpmdStateMachineTest, onRead) { mEpmdStateMachine.onRead(TEST_HANDLE, TEST_STATUS, {}); }

TEST_F(EpmdStateMachineTest, onWrite_correctHandle)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onWrite(TEST_HANDLE, TEST_STATUS)).Times(1);

    mEpmdStateMachine.onWrite(TEST_HANDLE, TEST_STATUS);
}

TEST_F(EpmdStateMachineTest, onWrite_wrongHandle)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onWrite(_, _)).Times(0);

    mEpmdStateMachine.onWrite(WRONG_HANDLE, TEST_STATUS);
}

TEST_F(EpmdStateMachineTest, onErase_correctHandle)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onErase(TEST_HANDLE, TEST_STATUS)).Times(1);

    mEpmdStateMachine.onErase(TEST_HANDLE, TEST_STATUS);
}

TEST_F(EpmdStateMachineTest, onErase_wrongHandle)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onErase(_, _)).Times(0);

    mEpmdStateMachine.onErase(WRONG_HANDLE, TEST_STATUS);
}

TEST_F(EpmdStateMachineTest, onVerify_correctHandle)
{
    constexpr file_signature testFileSignature{};

    EXPECT_CALL(*mMockEpmdState1Raw, onVerify(TEST_HANDLE, TEST_STATUS, testFileSignature))
        .Times(1);

    mEpmdStateMachine.onVerify(TEST_HANDLE, TEST_STATUS, testFileSignature);
}

TEST_F(EpmdStateMachineTest, onVerify_wrongHandle)
{
    constexpr file_signature testFileSignature{};

    EXPECT_CALL(*mMockEpmdState1Raw, onVerify(_, _, _)).Times(0);

    mEpmdStateMachine.onVerify(WRONG_HANDLE, TEST_STATUS, testFileSignature);
}

TEST_F(EpmdStateMachineTest, onSign_correctHandle)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onSign(TEST_HANDLE, TEST_STATUS)).Times(1);

    mEpmdStateMachine.onSign(TEST_HANDLE, TEST_STATUS);
}

TEST_F(EpmdStateMachineTest, onSign_wrongHandle)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onSign(_, _)).Times(0);

    mEpmdStateMachine.onSign(WRONG_HANDLE, TEST_STATUS);
}

TEST_F(EpmdStateMachineTest, onUsbConnectionTimeout)
{
    EXPECT_CALL(*mMockEpmdState1Raw, onUsbConnectionTimeout()).Times(1);

    mEpmdStateMachine.onUsbConnectionTimeout();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
