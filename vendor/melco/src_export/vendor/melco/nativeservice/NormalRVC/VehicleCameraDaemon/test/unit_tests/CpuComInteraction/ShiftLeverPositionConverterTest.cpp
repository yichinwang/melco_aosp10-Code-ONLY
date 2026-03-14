/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/ShiftLeverPositionConverter.h"
#include "AutomaticMode/MockIShiftLeverPositionListener.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;

class ShiftLeverPositionConverterTest : public ::testing::Test {
protected:
    ShiftLeverPositionConverterTest() { mShiftLeverPositionConverter.addListener(mListener); }

    MockIShiftLeverPositionListener mListener;
    ShiftLeverPositionConverter mShiftLeverPositionConverter;
};

TEST_F(ShiftLeverPositionConverterTest, onShiftLeverPositionNotified_park_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::PARK)).Times(1);
    mShiftLeverPositionConverter.onShiftLeverPositionNotified(EShiftLeverPositionSR22::PARK);
}

TEST_F(ShiftLeverPositionConverterTest, onShiftLeverPositionNotified_drive_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::DRIVE)).Times(1);
    mShiftLeverPositionConverter.onShiftLeverPositionNotified(EShiftLeverPositionSR22::DRIVE);
}

TEST_F(ShiftLeverPositionConverterTest, onShiftLeverPositionNotified_neutral_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::NEUTRAL)).Times(1);
    mShiftLeverPositionConverter.onShiftLeverPositionNotified(EShiftLeverPositionSR22::NEUTRAL);
}

TEST_F(ShiftLeverPositionConverterTest, onShiftLeverPositionNotified_reverse_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE)).Times(1);
    mShiftLeverPositionConverter.onShiftLeverPositionNotified(EShiftLeverPositionSR22::REVERSE);
}

TEST_F(ShiftLeverPositionConverterTest, onShiftLeverPositionNotified_notR_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::DRIVE)).Times(1);
    mShiftLeverPositionConverter.onShiftLeverPositionNotified(EShiftLeverPositionSR22::NOT_R);
}

TEST_F(ShiftLeverPositionConverterTest, onShiftLeverPositionNotified_SNA_test)
{
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(EShiftLeverPosition::SNA)).Times(1);
    mShiftLeverPositionConverter.onShiftLeverPositionNotified(EShiftLeverPositionSR22::SNA);
}

TEST_F(ShiftLeverPositionConverterTest,
       onShiftLeverPositionNotified_invalid_shift_lever_position_test)
{
    uint8_t invalid_shift = 0xFF;
    EXPECT_CALL(mListener, onShiftLeverPositionNotified(_)).Times(0);
    mShiftLeverPositionConverter.onShiftLeverPositionNotified(
        static_cast<EShiftLeverPositionSR22>(invalid_shift));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
