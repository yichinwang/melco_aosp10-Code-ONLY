/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AvnuCounters.h"
#include <gmock/gmock.h>
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

using ::testing::Matcher;
using ::testing::Test;

TEST(AvnuCountersTest, value)
{
    std::vector<uint32_t> data(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0);
    data[1] = 5;

    AvnuCounters counters(data);
    EXPECT_EQ(counters.value(0), data[1]);
}

TEST(AvnuCountersTest, value_out_of_range)
{
    std::vector<uint32_t> data(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0);
    data[1] = 5;

    AvnuCounters counters(data);
    EXPECT_NE(counters.value(33), data[1]);
}

TEST(AvnuCountersTest, set_value)
{
    std::vector<uint32_t> data(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0);
    data[1] = 5;
    uint32_t value = 10;

    AvnuCounters counters(data);
    EXPECT_TRUE(counters.setValue(0, value));
}

TEST(AvnuCountersTest, set_value_out_of_range)
{
    std::vector<uint32_t> data(AVNU_COUNTERS_INPUT_VECTOR_SIZE, 0);
    data[1] = 5;
    uint32_t value = 10;

    AvnuCounters counters(data);
    EXPECT_FALSE(counters.setValue(33, value));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
