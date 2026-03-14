/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigValidityState.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::Eq;

class ConfigValidityStateTest : public ::testing::Test {
public:
    ConfigValidityState mConfigState;
};

TEST_F(ConfigValidityStateTest, trigger_all_destructors_for_different_memory_types)
{
    auto сonfigValidityState{std::make_unique<ConfigValidityState>()};
}

TEST_F(ConfigValidityStateTest, initial_state_must_be_set_to_valid)
{
    EXPECT_THAT(mConfigState.isValid(), Eq(true));
}

TEST_F(ConfigValidityStateTest, must_allow_to_set_invalid_config_state)
{
    mConfigState.markInvalid();
    EXPECT_THAT(mConfigState.isValid(), Eq(false));
}

TEST_F(ConfigValidityStateTest, must_preserve_invalid_state_if_marked_invalid_more_than_one_time)
{
    mConfigState.markInvalid();
    mConfigState.markInvalid();
    EXPECT_THAT(mConfigState.isValid(), Eq(false));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
