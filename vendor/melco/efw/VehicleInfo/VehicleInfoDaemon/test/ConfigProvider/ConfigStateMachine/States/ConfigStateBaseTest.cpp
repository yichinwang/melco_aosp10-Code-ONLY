/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigStateBase.h"
#include "MockConfigStateMachine.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::StrictMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class ConfigStateBaseTest : public ::testing::Test {
public:
    ConfigStateBaseTest()
        : mConfigStateBase{mMockConfigStateMachine}
    {
    }

    StrictMock<MockConfigStateMachine> mMockConfigStateMachine;

    ConfigStateBase mConfigStateBase;
};

TEST_F(ConfigStateBaseTest, must_return_correct_state_name)
{
    const auto expectedStateName{"ConfigStateBase"};
    ASSERT_EQ(mConfigStateBase.getName(), expectedStateName);
}

TEST_F(ConfigStateBaseTest, trigger_all_destructors_for_different_memory_types)
{
    auto configStateBase{std::make_unique<ConfigStateBase>(mMockConfigStateMachine)};
}

TEST_F(ConfigStateBaseTest, must_do_nothing_in_enter_method) { mConfigStateBase.enter(); }

TEST_F(ConfigStateBaseTest, must_do_nothing_in_exit_method) { mConfigStateBase.exit(); }

TEST_F(ConfigStateBaseTest, must_do_nothing_in_stateChangeNotification)
{
    mConfigStateBase.stateChangeNotification({});
}

TEST_F(ConfigStateBaseTest, must_do_nothing_in_onTimeout) { mConfigStateBase.onTimeout({}); }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
