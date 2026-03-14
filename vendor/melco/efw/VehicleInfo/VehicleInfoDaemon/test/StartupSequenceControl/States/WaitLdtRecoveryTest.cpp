/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitLdtRecovery.h"
#include "MockICounter.h"
#include "MockISelfRebootRequester.h"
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

class WaitLdtRecoveryTest : public ::testing::Test {
protected:
    WaitLdtRecoveryTest()
        : mMockStarted{std::make_unique<NiceMock<MockStartupState>>()}
        , mStarted{mMockStarted.get()}
        , mMockStopping{std::make_unique<NiceMock<MockStartupState>>()}
        , mStopping{mMockStopping.get()}
        , mMockPrepareToRestoreLdtCommunication{std::make_unique<NiceMock<MockStartupState>>()}
        , mPrepareToRestoreLdtCommunication{mMockPrepareToRestoreLdtCommunication.get()}
        , mWaitLdtRecovery{mMockStartupStateMachine, mMockStartupStatesFactory,
                           mMockStartupTimerCtrl, mLdtRecoveryCounter, mMockISelfRebootRequester}
    {
        ON_CALL(mMockStartupStatesFactory, makeStartupState(StartupStateId::Started))
            .WillByDefault(Return(ByMove(std::move(mMockStarted))));

        ON_CALL(mMockStartupStatesFactory, makeStartupState(StartupStateId::Stopping))
            .WillByDefault(Return(ByMove(std::move(mMockStopping))));

        ON_CALL(mMockStartupStatesFactory,
                makeStartupState(StartupStateId::PrepareToRestoreLdtCommunication))
            .WillByDefault(Return(ByMove(std::move(mMockPrepareToRestoreLdtCommunication))));
    }
    ~WaitLdtRecoveryTest() override;

    std::unique_ptr<MockStartupState> mMockStarted;
    MockStartupState* const mStarted;
    std::unique_ptr<MockStartupState> mMockStopping;
    MockStartupState* const mStopping;
    std::unique_ptr<MockStartupState> mMockPrepareToRestoreLdtCommunication;
    MockStartupState* const mPrepareToRestoreLdtCommunication;

    NiceMock<MockStartupStateMachine> mMockStartupStateMachine;
    NiceMock<MockStartupStatesFactory> mMockStartupStatesFactory;

    NiceMock<MockITimerCtrl> mMockStartupTimerCtrl;
    NiceMock<MockICounter> mLdtRecoveryCounter;
    NiceMock<MockISelfRebootRequester> mMockISelfRebootRequester;

    WaitLdtRecovery mWaitLdtRecovery;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
WaitLdtRecoveryTest::~WaitLdtRecoveryTest() {}

TEST_F(WaitLdtRecoveryTest, the_state_must_return_its_state_name)
{
    const std::string expectedStateName{"WaitLdtRecovery"};
    EXPECT_THAT(mWaitLdtRecovery.getName(), Eq(expectedStateName));
}

TEST_F(WaitLdtRecoveryTest, onCyclicDataReceive)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mStarted)).Times(1);
    mWaitLdtRecovery.onCyclicDataReceive();
}

TEST_F(WaitLdtRecoveryTest, onAppStop)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mStopping)).Times(1);
    mWaitLdtRecovery.onAppStop();
}

TEST_F(WaitLdtRecoveryTest, onTimeout_positivePass)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mPrepareToRestoreLdtCommunication)).Times(1);
    mWaitLdtRecovery.onTimeout(TimerId::WaitForLdtRecovery);
}

TEST_F(WaitLdtRecoveryTest, onTimeout_negativePass)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(_)).Times(0);
    mWaitLdtRecovery.onTimeout(TimerId::WaitForCyclicDataRecv);
}

TEST_F(WaitLdtRecoveryTest, onEnterReachMaxRecoveryCounter)
{
    ON_CALL(mLdtRecoveryCounter, getCount()).WillByDefault(Return(3));
    ON_CALL(mLdtRecoveryCounter, pre_increment())
        .WillByDefault(ReturnPointee(&mLdtRecoveryCounter));

    EXPECT_CALL(mMockStartupTimerCtrl, startTimer(TimerId::WaitForLdtRecovery)).Times(1);
    EXPECT_CALL(mMockISelfRebootRequester, requestSelfReboot()).Times(1);

    mWaitLdtRecovery.enter();
}

TEST_F(WaitLdtRecoveryTest,
       onEnter_must_not_request_self_reboot_if_getCount_returns_failThreshold_not_reached)
{
    constexpr int notFailThreshold = 1;

    ON_CALL(mLdtRecoveryCounter, getCount()).WillByDefault(Return(notFailThreshold));
    ON_CALL(mLdtRecoveryCounter, pre_increment())
        .WillByDefault(ReturnPointee(&mLdtRecoveryCounter));

    EXPECT_CALL(mMockStartupTimerCtrl, startTimer(TimerId::WaitForLdtRecovery)).Times(1);
    EXPECT_CALL(mMockISelfRebootRequester, requestSelfReboot()).Times(0);

    mWaitLdtRecovery.enter();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
