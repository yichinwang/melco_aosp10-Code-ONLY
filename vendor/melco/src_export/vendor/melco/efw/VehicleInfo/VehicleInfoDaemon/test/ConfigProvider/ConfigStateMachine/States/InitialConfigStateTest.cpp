/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InitialConfigState.h"
#include "MockConfigStateMachine.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::NiceMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class InitialConfigStateTest : public ::testing::Test {
public:
    InitialConfigStateTest()
        : mInitialConfigState{mMockConfigStateMachine}
    {
    }

    NiceMock<MockConfigStateMachine> mMockConfigStateMachine;

    InitialConfigState mInitialConfigState;
};

TEST_F(InitialConfigStateTest, trigger_all_destructors_for_different_memory_types)
{
    auto initialConfigState{std::make_unique<InitialConfigState>(mMockConfigStateMachine)};
}

TEST_F(InitialConfigStateTest, must_return_correct_state_name)
{
    const auto expectedStateName{"InitialConfigState"};
    ASSERT_EQ(mInitialConfigState.getName(), expectedStateName);
}

TEST_F(InitialConfigStateTest, enter_must_set_LoadingDummy_state)
{
    EXPECT_CALL(mMockConfigStateMachine, setState(ConfigStateId::LoadingDummy));

    mInitialConfigState.enter();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
