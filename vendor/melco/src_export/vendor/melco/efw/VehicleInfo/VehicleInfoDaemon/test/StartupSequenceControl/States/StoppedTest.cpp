/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Stopped.h"
#include "MockStartupState.h"
#include "MockStartupStateMachine.h"
#include "MockStartupStatesFactory.h"
#include "MockVpdClient.h"
#include "StartupStateId.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::ByMove;
using ::testing::Eq;
using ::testing::NiceMock;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class StoppedTest : public ::testing::Test {
protected:
    StoppedTest()
        : mMockInitiatingInfoDataReceive{std::make_unique<NiceMock<MockStartupState>>()}
        , mInitiatingInfoDataReceive{mMockInitiatingInfoDataReceive.get()}
        , mStopped{mMockStartupStateMachine, mMockStartupStatesFactory, mVpdClient}
    {
        ON_CALL(mMockStartupStatesFactory,
                makeStartupState(StartupStateId::InitiatingInfoDataReceive))
            .WillByDefault(Return(ByMove(std::move(mMockInitiatingInfoDataReceive))));
    }
    ~StoppedTest() override;

    std::unique_ptr<MockStartupState> mMockInitiatingInfoDataReceive;
    MockStartupState* const mInitiatingInfoDataReceive;

    NiceMock<MockStartupStateMachine> mMockStartupStateMachine;
    NiceMock<MockStartupStatesFactory> mMockStartupStatesFactory;

    NiceMock<MockVpdClient> mVpdClient;

    Stopped mStopped;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
StoppedTest::~StoppedTest() {}

TEST_F(StoppedTest, the_state_must_return_its_state_name)
{
    const std::string expectedStateName{"Stopped"};
    EXPECT_THAT(mStopped.getName(), Eq(expectedStateName));
}

TEST_F(StoppedTest, must_notify_VPD_that_Info_Daemon_is_ready_to_be_stopped_in_enter_method)
{
    EXPECT_CALL(mVpdClient, stopProcessingComplete()).Times(1);
    mStopped.enter();
}

TEST_F(StoppedTest, state_must_be_set_to_InitiatingInfoDataReceive_in_onAppResume_method)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mInitiatingInfoDataReceive)).Times(1);
    mStopped.onAppResume();
}

TEST_F(StoppedTest, state_must_be_set_to_InitiatingInfoDataReceive_in_onAppRestart_method)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mInitiatingInfoDataReceive)).Times(1);
    mStopped.onAppRestart();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
