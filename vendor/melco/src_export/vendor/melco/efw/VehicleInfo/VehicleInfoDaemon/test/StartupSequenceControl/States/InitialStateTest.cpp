/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InitialState.h"
#include "MockStartupState.h"
#include "MockStartupStateMachine.h"
#include "MockStartupStatesFactory.h"
#include "StartupStateId.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::NiceMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::ByMove;
using ::testing::Eq;
using ::testing::Return;

class InitialStateTest : public ::testing::Test {
protected:
    InitialStateTest()
        : mMockSubscribingToCpuCom{std::make_unique<NiceMock<MockStartupState>>()}
        , mSubscribingToCpuCom{mMockSubscribingToCpuCom.get()}
        , mInitialState{mMockStartupStateMachine, mMockStartupStatesFactory}
    {
        ON_CALL(mMockStartupStatesFactory, makeStartupState(StartupStateId::SubscribingToCpuCom))
            .WillByDefault(Return(ByMove(std::move(mMockSubscribingToCpuCom))));
    }
    ~InitialStateTest() override;

    std::unique_ptr<MockStartupState> mMockSubscribingToCpuCom;
    MockStartupState* const mSubscribingToCpuCom;

    NiceMock<MockStartupStateMachine> mMockStartupStateMachine;
    NiceMock<MockStartupStatesFactory> mMockStartupStatesFactory;

    InitialState mInitialState;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
InitialStateTest::~InitialStateTest() {}

TEST_F(InitialStateTest, the_state_must_return_its_state_name)
{
    const std::string expectedStateName{"InitialState"};
    EXPECT_THAT(mInitialState.getName(), Eq(expectedStateName));
}

TEST_F(InitialStateTest, set_state_to_SubscribingToCpuCom_in_onAppStartColdboot_method)
{
    EXPECT_CALL(mMockStartupStateMachine, doSetState(mSubscribingToCpuCom)).Times(1);
    mInitialState.onAppStartColdboot();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
