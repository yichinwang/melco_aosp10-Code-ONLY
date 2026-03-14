/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Started.h"
#include "MockICounter.h"
#include "MockITimerCtrl.h"
#include "MockStartupState.h"
#include "MockStartupStateMachine.h"
#include "MockStartupStatesFactory.h"
#include "StartupStateId.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::ByMove;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class StartedTest : public ::testing::Test {
protected:
    StartedTest()
        : mMockStopping{std::make_unique<NiceMock<MockStartupState>>()}
        , mStopping{mMockStopping.get()}
        , mMockInitiatingInfoDataReceive{std::make_unique<NiceMock<MockStartupState>>()}
        , mInitiatingInfoDataReceive{mMockInitiatingInfoDataReceive.get()}
        , mMockPrepareToRestoreLdtCommunication{std::make_unique<NiceMock<MockStartupState>>()}
        , mPrepareToRestoreLdtCommunication{mMockPrepareToRestoreLdtCommunication.get()}
        , mStarted{mMockStartupStateMachine, mMockStartupStatesFactory, mMockStartupTimerCtrl,
                   mLdtRecoveryCounter}
    {
        ON_CALL(mMockStartupStatesFactory, makeStartupState(StartupStateId::Stopping))
            .WillByDefault(Return(ByMove(std::move(mMockStopping))));

        ON_CALL(mMockStartupStatesFactory,
                makeStartupState(StartupStateId::InitiatingInfoDataReceive))
            .WillByDefault(Return(ByMove(std::move(mMockInitiatingInfoDataReceive))));

        ON_CALL(mMockStartupStatesFactory,
                makeStartupState(StartupStateId::PrepareToRestoreLdtCommunication))
            .WillByDefault(Return(ByMove(std::move(mMockPrepareToRestoreLdtCommunication))));
    }

    ~StartedTest() override;

    std::unique_ptr<MockStartupState> mMockStopping;
    MockStartupState* const mStopping;
    std::unique_ptr<MockStartupState> mMockInitiatingInfoDataReceive;
    MockStartupState* const mInitiatingInfoDataReceive;
    std::unique_ptr<MockStartupState> mMockPrepareToRestoreLdtCommunication;
    MockStartupState* const mPrepareToRestoreLdtCommunication;

    NiceMock<MockStartupStateMachine> mMockStartupStateMachine;
    NiceMock<MockStartupStatesFactory> mMockStartupStatesFactory;

    NiceMock<MockITimerCtrl> mMockStartupTimerCtrl;
    NiceMock<MockICounter> mLdtRecoveryCounter;

    Started mStarted;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
StartedTest::~StartedTest() {}

TEST_F(StartedTest, the_state_must_return_its_state_name)
{
    const std::string expectedStateName{"Started"};
    EXPECT_THAT(mStarted.getName(), Eq(expectedStateName));
}

TEST_F(StartedTest, state_must_be_set_to_Stopping_in_onAppStop_method)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mStopping)).Times(1);
    mStarted.onAppStop();
}

TEST_F(StartedTest, state_must_be_set_to_InitiatingInfoDataReceive_in_onFailEvent_method)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mInitiatingInfoDataReceive)).Times(1);
    mStarted.onFailEvent();
}

TEST_F(StartedTest, onEnter)
{
    EXPECT_CALL(mLdtRecoveryCounter, resetCount()).Times(1);
    mStarted.enter();
}

TEST_F(StartedTest, onCyclicDataReceive)
{
    EXPECT_CALL(mMockStartupTimerCtrl, resetTimer(TimerId::WaitForCyclicDataRecv)).Times(1);
    mStarted.onCyclicDataReceive();
}

TEST_F(StartedTest, onTimeout_positivePass)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mPrepareToRestoreLdtCommunication)).Times(1);
    mStarted.onTimeout(TimerId::WaitForCyclicDataRecv);
}

TEST_F(StartedTest, doSetState_must_not_be_called_when_timer_id_is_WaitForLdtRecovery)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(_)).Times(0);
    mStarted.onTimeout(TimerId::WaitForLdtRecovery);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
