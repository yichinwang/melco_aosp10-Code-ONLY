/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ECounterGroup.h"
#include "AecpHeader.h"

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

using ::testing::_;
using ::testing::Matcher;
using ::testing::Test;

class ECounterGroupTest : public Test {
public:
    ECounterGroupTest() {}

protected:
    ~ECounterGroupTest();
};

ECounterGroupTest::~ECounterGroupTest() {}

TEST_F(ECounterGroupTest, getCounterGroup)
{
    EXPECT_EQ(ECounterGroup::STREAM_INPUT,
              getCounterGroup(static_cast<uint16_t>(ECounterGroup::STREAM_INPUT)));
    EXPECT_EQ(ECounterGroup::CLOCK_DOMAIN,
              getCounterGroup(static_cast<uint16_t>(ECounterGroup::CLOCK_DOMAIN)));
    EXPECT_EQ(ECounterGroup::AVB_INTERFACE,
              getCounterGroup(static_cast<uint16_t>(ECounterGroup::AVB_INTERFACE)));
    EXPECT_EQ(ECounterGroup::UNKNOWN, getCounterGroup(0x0001));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
