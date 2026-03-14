/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/ShiftLeverPositionHandlerSR22.h"
#include "AutomaticMode/MockIShiftLeverPositionListenerSR22.h"

#include <gtest/gtest.h>

#include <vector>

using std::vector;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
vector<uint8_t> PAYLOAD(SHIFT_LEVER_POSITION_DATA_SIZE, 0);
const vector<uint8_t> WRONG_PAYLOAD{0xFF, 0x00};
}  // namespace

class ShiftLeverPositionHandlerTestSR22 : public ::testing::Test {
protected:
    ShiftLeverPositionHandlerTestSR22() { mShiftLeverPositionHandler.addListener(mListener); }

    MockIShiftLeverPositionListenerSR22 mListener;
    ShiftLeverPositionHandlerSR22 mShiftLeverPositionHandler{};
};

TEST_F(ShiftLeverPositionHandlerTestSR22, get_command_test)
{
    EXPECT_EQ(mShiftLeverPositionHandler.getCommand(), SHIFT_LEVER_POSITION_NOTIFICATION);
}

TEST_F(ShiftLeverPositionHandlerTestSR22, empty_payload_test)
{
    EXPECT_FALSE(mShiftLeverPositionHandler.process({}));  // empty payload
}

TEST_F(ShiftLeverPositionHandlerTestSR22, wrong_gear_position_payload_test)
{
    EXPECT_FALSE(mShiftLeverPositionHandler.process(WRONG_PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTestSR22, park_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPositionSR22::PARK)).Times(1);

    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPositionSR22::PARK);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTestSR22, reverse_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPositionSR22::REVERSE)).Times(1);
    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPositionSR22::REVERSE);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTestSR22, neutral_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPositionSR22::NEUTRAL)).Times(1);
    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPositionSR22::NEUTRAL);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTestSR22, drive_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPositionSR22::DRIVE)).Times(1);
    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPositionSR22::DRIVE);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTestSR22, notR_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPositionSR22::NOT_R)).Times(1);
    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPositionSR22::NOT_R);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTestSR22, sna_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPositionSR22::SNA)).Times(1);
    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPositionSR22::SNA);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
