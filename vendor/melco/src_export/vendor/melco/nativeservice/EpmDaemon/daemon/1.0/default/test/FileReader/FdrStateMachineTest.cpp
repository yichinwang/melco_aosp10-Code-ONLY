/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FdrStateMachine.h"

#include "CloseFileImmediateClose.h"
#include "FdrNormalOperation.h"
#include "FdrStateId.h"
#include "MockFdrState.h"
#include "MockFdrStateFactory.h"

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
using ::testing::Sequence;
using ::testing::Test;

class FdrStateMachineTest : public Test {
public:
    FdrStateMachineTest()
        : mFdrStateMachine{mMockFdrStateFactory}
    {
        using ::testing::ByMove;
        using ::testing::Return;

        mMockState1 = std::make_unique<NiceMock<MockFdrState>>();
        mMockStateRaw1 = mMockState1.get();
        mMockState2 = std::make_unique<NiceMock<MockFdrState>>();
        mMockStateRaw2 = mMockState2.get();

        ON_CALL(mMockFdrStateFactory, getState(mStateId1, _))
            .WillByDefault(Return(ByMove(std::move(mMockState1))));
        ON_CALL(mMockFdrStateFactory, getState(mStateId2, _))
            .WillByDefault(Return(ByMove(std::move(mMockState2))));

        mFdrStateMachine.getContext().setCurrentHandle(handle);
        mFdrStateMachine.getContext().setCurrentFileName(fileName);
    }

protected:
    const std::string fileName{"NAME"};
    static constexpr EFileOperationStatus status = EFileOperationStatus::OK;
    static constexpr uint16_t handle = 0xAA;

    static constexpr FdrStateId mStateId1 = FdrStateId::NormalOperation;
    static constexpr FdrStateId mStateId2 = FdrStateId::CloseFileImmediateClose;

    std::unique_ptr<NiceMock<MockFdrState>> mMockState1;
    NiceMock<MockFdrState>* mMockStateRaw1;
    std::unique_ptr<NiceMock<MockFdrState>> mMockState2;
    NiceMock<MockFdrState>* mMockStateRaw2;

    NiceMock<MockFdrStateFactory> mMockFdrStateFactory;
    FdrStateMachine mFdrStateMachine;
};

TEST_F(FdrStateMachineTest, transition_from_null)
{
    Sequence s1;

    EXPECT_CALL(*mMockStateRaw1, onExit()).Times(0);
    EXPECT_CALL(*mMockStateRaw2, onExit()).Times(0);
    EXPECT_CALL(*mMockStateRaw2, getName()).InSequence(s1);
    EXPECT_CALL(*mMockStateRaw2, onEnter()).InSequence(s1);

    mFdrStateMachine.transitionTo(mStateId2);
}

TEST_F(FdrStateMachineTest, transitionTo)
{
    Sequence s1, s2;
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, getName()).InSequence(s1);
    EXPECT_CALL(*mMockStateRaw1, onExit()).InSequence(s1);
    EXPECT_CALL(*mMockStateRaw2, getName()).InSequence(s2);
    EXPECT_CALL(*mMockStateRaw2, onEnter()).InSequence(s2);

    mFdrStateMachine.transitionTo(mStateId2);
}

TEST_F(FdrStateMachineTest, onOpen)
{
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, onOpen(fileName, status, handle)).Times(1);

    mFdrStateMachine.onOpen(fileName, status, handle);
}

TEST_F(FdrStateMachineTest, onOpen_failure)
{
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, onOpen(_, _, _)).Times(0);

    mFdrStateMachine.onOpen("", status, handle);
}

TEST_F(FdrStateMachineTest, onClose)
{
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, onClose(handle, status)).Times(1);

    mFdrStateMachine.onClose(handle, status);
}

TEST_F(FdrStateMachineTest, onClose_failure)
{
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, onClose(_, _)).Times(0);

    mFdrStateMachine.onClose(INVALID_HANDLE, status);
}

TEST_F(FdrStateMachineTest, onRead)
{
    const std::vector<uint8_t> data{0xAA, 0xFF};
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, onRead(handle, status, data)).Times(1);

    mFdrStateMachine.onRead(handle, status, data);
}

TEST_F(FdrStateMachineTest, onRead_failure)
{
    const std::vector<uint8_t> data{0xAA, 0xFF};
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, onRead(_, _, _)).Times(0);

    mFdrStateMachine.onRead(INVALID_HANDLE, status, data);
}

TEST_F(FdrStateMachineTest, onWrite)
{
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, onWrite(handle, status)).Times(1);

    mFdrStateMachine.onWrite(handle, status);
}

TEST_F(FdrStateMachineTest, onWrite_failure)
{
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, onWrite(_, _)).Times(0);

    mFdrStateMachine.onWrite(INVALID_HANDLE, status);
}

TEST_F(FdrStateMachineTest, onTimeout)
{
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, onTimeout(handle)).Times(1);

    mFdrStateMachine.onTimeout(handle);
}

TEST_F(FdrStateMachineTest, onTimeout_failure)
{
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, onTimeout(_)).Times(0);

    mFdrStateMachine.onTimeout(INVALID_HANDLE);
}

TEST_F(FdrStateMachineTest, onOpenTimeout)
{
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, onOpenTimeout(fileName)).Times(1);

    mFdrStateMachine.onOpenTimeout(fileName);
}

TEST_F(FdrStateMachineTest, onOpenTimeout_failure)
{
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, onOpenTimeout(_)).Times(0);

    mFdrStateMachine.onOpenTimeout("");
}

TEST_F(FdrStateMachineTest, readData)
{
    constexpr uint32_t LOGFILE_SIZE{0xFAFA};
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, readData(fileName, LOGFILE_SIZE)).Times(1);

    mFdrStateMachine.readData(fileName, LOGFILE_SIZE);
}

TEST_F(FdrStateMachineTest, stopReading)
{
    mFdrStateMachine.transitionTo(mStateId1);

    EXPECT_CALL(*mMockStateRaw1, stopReading()).Times(1);

    mFdrStateMachine.stopReading();
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
