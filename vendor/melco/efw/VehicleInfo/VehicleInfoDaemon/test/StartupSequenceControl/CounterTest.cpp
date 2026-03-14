/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Counter.h"

#include <gmock/gmock.h>
#include <gtest/gtest.h>

#include <memory>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using ::testing::Eq;

class CounterTest : public ::testing::Test {
protected:
    ~CounterTest() override;

    Counter mCounter;
};

// Prevent "-Wweak-vtables" compiler warning by providing at least 1 (destructor in this case)
// out-of-line virtual method definition.
CounterTest::~CounterTest(){};

TEST_F(CounterTest, trigger_all_destructors_for_different_memory_types)
{
    auto counter{std::make_unique<Counter>()};
}

TEST_F(CounterTest, must_be_0_on_init) { EXPECT_THAT(mCounter.getCount(), Eq(0)); }

TEST_F(CounterTest, must_be_0_after_reset)
{
    mCounter.resetCount();
    EXPECT_THAT(mCounter.getCount(), Eq(0));
}

TEST_F(CounterTest, must_increment_by_1)
{
    ++mCounter;
    EXPECT_THAT(mCounter.getCount(), Eq(1));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
