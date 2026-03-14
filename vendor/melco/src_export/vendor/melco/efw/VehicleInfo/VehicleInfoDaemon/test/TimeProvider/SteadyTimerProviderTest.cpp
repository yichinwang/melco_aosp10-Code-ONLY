/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SteadyTimeProvider.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

TEST(SteadyTimerProviderTest, trigger_all_destructors_for_different_memory_types)
{
    auto steadyTimerProvicer{std::make_unique<SteadyTimeProvider>()};
}

TEST(SteadyTimerProviderTest, must_return_different_time_point)
{
    SteadyTimeProvider timerProvider;
    ASSERT_NE(timerProvider.now(), timerProvider.now());
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
