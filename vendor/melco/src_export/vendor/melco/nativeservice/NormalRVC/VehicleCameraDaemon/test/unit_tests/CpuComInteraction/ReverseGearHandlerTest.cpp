/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/ReverseGearHandler.h"
#include "Base/EReverseGearStatus.h"

#include <gtest/gtest.h>

#include <vector>

using std::vector;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const vector<uint8_t> WRONG_PAYLOAD{0x0F};
vector<uint8_t> PAYLOAD(REVERSE_GEAR_DATA_SIZE, 0);
}  // namespace

class ReverseGearHandlerTest : public ::testing::Test {
protected:
    ReverseGearHandler mReverseGearHandler{};
};

TEST_F(ReverseGearHandlerTest, get_command_test)
{
    EXPECT_EQ(mReverseGearHandler.getCommand(), REVERSE_GEAR_NOTIFICATION);
}

TEST_F(ReverseGearHandlerTest, empty_payload_test)
{
    EXPECT_FALSE(mReverseGearHandler.process({}));  // empty payload
}

TEST_F(ReverseGearHandlerTest, wrong_ignition_test)
{
    EXPECT_FALSE(mReverseGearHandler.process(WRONG_PAYLOAD));
}

TEST_F(ReverseGearHandlerTest, reverse_gear_off_test)
{
    PAYLOAD[REVERSE_GEAR_STATUS_INDEX] = static_cast<uint8_t>(EReverseGearStatus::NOT_INSERTED);

    EXPECT_TRUE(mReverseGearHandler.process(PAYLOAD));
}

TEST_F(ReverseGearHandlerTest, reverse_gear_on_test)
{
    PAYLOAD[REVERSE_GEAR_STATUS_INDEX] = static_cast<uint8_t>(EReverseGearStatus::INSERTED);

    EXPECT_TRUE(mReverseGearHandler.process(PAYLOAD));
}

TEST_F(ReverseGearHandlerTest, reverse_gear_unused_test)
{
    PAYLOAD[REVERSE_GEAR_STATUS_INDEX] = static_cast<uint8_t>(EReverseGearStatus::NOT_USED);

    EXPECT_TRUE(mReverseGearHandler.process(PAYLOAD));
}

TEST_F(ReverseGearHandlerTest, reverse_gear_sna_test)
{
    PAYLOAD[REVERSE_GEAR_STATUS_INDEX] = static_cast<uint8_t>(EReverseGearStatus::SNA);

    EXPECT_TRUE(mReverseGearHandler.process(PAYLOAD));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
