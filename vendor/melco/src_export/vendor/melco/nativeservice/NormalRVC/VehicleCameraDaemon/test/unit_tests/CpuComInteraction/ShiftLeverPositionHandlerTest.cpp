/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/ShiftLeverPositionHandler.h"
#include "AutomaticMode/MockIShiftLeverPositionListener.h"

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

class ShiftLeverPositionHandlerTest : public ::testing::Test {
protected:
    ShiftLeverPositionHandlerTest() { mShiftLeverPositionHandler.addListener(mListener); }

    MockIShiftLeverPositionListener mListener;
    ShiftLeverPositionHandler mShiftLeverPositionHandler{};
};

TEST_F(ShiftLeverPositionHandlerTest, get_command_test)
{
    EXPECT_EQ(mShiftLeverPositionHandler.getCommand(), SHIFT_LEVER_POSITION_NOTIFICATION);
}

TEST_F(ShiftLeverPositionHandlerTest, empty_payload_test)
{
    EXPECT_FALSE(mShiftLeverPositionHandler.process({}));  // empty payload
}

TEST_F(ShiftLeverPositionHandlerTest, wrong_gear_position_payload_test)
{
    EXPECT_FALSE(mShiftLeverPositionHandler.process(WRONG_PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTest, no_selection_test)
{
    EXPECT_CALL(mListener,
                onShiftLeverPositionNotified(EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE))
        .Times(1);
    PAYLOAD[GEAR_POSITION_DATA] =
        static_cast<uint8_t>(EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTest, park_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::PARK)).Times(1);

    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPosition::PARK);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTest, reverse_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE)).Times(1);
    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPosition::REVERSE);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTest, neutral_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::NEUTRAL)).Times(1);
    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPosition::NEUTRAL);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTest, drive_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::DRIVE)).Times(1);
    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPosition::DRIVE);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTest, low_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::LOW)).Times(1);
    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPosition::LOW);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTest, tip_autostick_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::TIP_AUTOSTICK))
        .Times(1);
    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPosition::TIP_AUTOSTICK);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTest, plus_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::PLUS)).Times(1);
    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPosition::PLUS);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTest, minus_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::MINUS)).Times(1);
    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPosition::MINUS);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTest, sport_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::SPORT)).Times(1);
    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPosition::SPORT);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

TEST_F(ShiftLeverPositionHandlerTest, sna_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::SNA)).Times(1);
    PAYLOAD[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPosition::SNA);

    EXPECT_TRUE(mShiftLeverPositionHandler.process(PAYLOAD));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
