/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigStateContext.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

class ConfigStateContextTest : public ::testing::Test {
};

TEST_F(ConfigStateContextTest, trigger_all_destructors_for_different_memory_types)
{
    auto configStateContext{std::make_unique<ConfigStateContext>()};
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
