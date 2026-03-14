/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "PrepareToRestoreLdtCommunication.h"
#include "MockITimerCtrl.h"
#include "MockLdtControl.h"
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

class PrepareToRestoreLdtCommunicationTest : public ::testing::Test {
protected:
    PrepareToRestoreLdtCommunicationTest()
        : mMockStopped{std::make_unique<NiceMock<MockStartupState>>()}
        , mStopped{mMockStopped.get()}
        , mMockRequestingInfoData{std::make_unique<NiceMock<MockStartupState>>()}
        , mRequestingInfoData{mMockRequestingInfoData.get()}
        , mPrepareToRestoreLdtCommunication{mMockStartupStateMachine, mMockStartupStatesFactory,
                                            mMockStartupTimerCtrl, mMockLdtControl}
    {
        ON_CALL(mMockStartupStatesFactory, makeStartupState(StartupStateId::Stopped))
            .WillByDefault(Return(ByMove(std::move(mMockStopped))));

        ON_CALL(mMockStartupStatesFactory, makeStartupState(StartupStateId::RequestingInfoData))
            .WillByDefault(Return(ByMove(std::move(mMockRequestingInfoData))));
    }
    ~PrepareToRestoreLdtCommunicationTest() override;

    std::unique_ptr<MockStartupState> mMockStopped;
    MockStartupState* const mStopped;
    std::unique_ptr<MockStartupState> mMockRequestingInfoData;
    MockStartupState* const mRequestingInfoData;

    NiceMock<MockStartupStateMachine> mMockStartupStateMachine;
    NiceMock<MockStartupStatesFactory> mMockStartupStatesFactory;

    NiceMock<MockITimerCtrl> mMockStartupTimerCtrl;
    NiceMock<MockLdtControl> mMockLdtControl;

    PrepareToRestoreLdtCommunication mPrepareToRestoreLdtCommunication;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
PrepareToRestoreLdtCommunicationTest::~PrepareToRestoreLdtCommunicationTest() {}

TEST_F(PrepareToRestoreLdtCommunicationTest, the_state_must_return_its_state_name)
{
    const std::string expectedStateName{"PrepareToRestoreLdtCommunication"};
    EXPECT_THAT(mPrepareToRestoreLdtCommunication.getName(), Eq(expectedStateName));
}

TEST_F(PrepareToRestoreLdtCommunicationTest, onEnter)
{
    EXPECT_CALL(mMockLdtControl, cyclicDataReceiveStopNotify()).Times(1);
    EXPECT_CALL(mMockStartupTimerCtrl, startTimer(TimerId::WaitBeforeRestoreLdtCommunication))
        .Times(1);
    mPrepareToRestoreLdtCommunication.enter();
}

TEST_F(PrepareToRestoreLdtCommunicationTest, onAppStop)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mStopped)).Times(1);
    mPrepareToRestoreLdtCommunication.onAppStop();
}

TEST_F(PrepareToRestoreLdtCommunicationTest, onTimeout_positivePass)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mRequestingInfoData)).Times(1);
    mPrepareToRestoreLdtCommunication.onTimeout(TimerId::WaitBeforeRestoreLdtCommunication);
}

TEST_F(PrepareToRestoreLdtCommunicationTest, onTimeout_negativePass)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(_)).Times(0);
    mPrepareToRestoreLdtCommunication.onTimeout(TimerId::WaitForCyclicDataRecv);
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
