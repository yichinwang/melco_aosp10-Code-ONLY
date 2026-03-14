/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InvalidConfigState.h"
#include "MockConfigStateMachine.h"
#include "MockIConfigValiditySetter.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

using ::testing::NiceMock;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class InvalidConfigStateTest : public ::testing::Test {
public:
    InvalidConfigStateTest()
        : mInvalidConfigState{mMockConfigStateMachine, mMockIConfigValiditySetter}
    {
    }

    NiceMock<MockConfigStateMachine> mMockConfigStateMachine;
    NiceMock<MockIConfigValiditySetter> mMockIConfigValiditySetter;

    InvalidConfigState mInvalidConfigState;
};

TEST_F(InvalidConfigStateTest, trigger_all_destructors_for_different_memory_types)
{
    auto loadingByVehicleModel{
        std::make_unique<InvalidConfigState>(mMockConfigStateMachine, mMockIConfigValiditySetter)};
}

TEST_F(InvalidConfigStateTest, enter_must_set_invalid_config_parameter)
{
    EXPECT_CALL(mMockIConfigValiditySetter, markInvalid());
    mInvalidConfigState.enter();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
