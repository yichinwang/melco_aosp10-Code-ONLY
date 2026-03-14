/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Stopping.h"
#include "MockLdtControl.h"
#include "MockStartupState.h"
#include "MockStartupStateMachine.h"
#include "MockStartupStatesFactory.h"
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

class StoppingTest : public ::testing::Test {
protected:
    StoppingTest()
        : mMockStopped{std::make_unique<NiceMock<MockStartupState>>()}
        , mStopped{mMockStopped.get()}
        , mStopping{mMockStartupStateMachine, mMockStartupStatesFactory, mMockLdtControl}
    {
        ON_CALL(mMockStartupStatesFactory, makeStartupState(StartupStateId::Stopped))
            .WillByDefault(Return(ByMove(std::move(mMockStopped))));
    }
    ~StoppingTest() override;

    std::unique_ptr<MockStartupState> mMockStopped;
    MockStartupState* const mStopped;

    NiceMock<MockStartupStateMachine> mMockStartupStateMachine;
    NiceMock<MockStartupStatesFactory> mMockStartupStatesFactory;

    NiceMock<MockLdtControl> mMockLdtControl;

    Stopping mStopping;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
StoppingTest::~StoppingTest() {}

TEST_F(StoppingTest, the_state_must_return_its_state_name)
{
    const std::string expectedStateName{"Stopping"};
    EXPECT_THAT(mStopping.getName(), Eq(expectedStateName));
}

TEST_F(StoppingTest, must_request_LDT_to_stop_sending_Cyclic_Data_in_enter_method)
{
    EXPECT_CALL(mMockLdtControl, cyclicDataReceiveStopNotify()).Times(1);
    mStopping.enter();
}

TEST_F(StoppingTest, state_must_be_set_to_Stopped_in_onCancelEvent_method)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mStopped)).Times(1);
    mStopping.onCancelEvent();
}

TEST_F(StoppingTest, state_must_be_set_to_Stopped_in_onFailEvent_method)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mStopped)).Times(1);
    mStopping.onFailEvent();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
