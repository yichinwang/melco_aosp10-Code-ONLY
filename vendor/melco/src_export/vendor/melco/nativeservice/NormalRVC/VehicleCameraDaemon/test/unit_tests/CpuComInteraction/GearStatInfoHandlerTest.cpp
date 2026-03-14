/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComInteraction/GearStatInfoHandler.h"
#include "AutomaticMode/MockIShiftLeverPositionListener.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class GearStatInfoHandlerTest : public ::testing::Test {
protected:
    GearStatInfoHandler mGearStatInfoHandler;
    MockIShiftLeverPositionListener mShiftLeverPositionListener;

public:
    GearStatInfoHandlerTest() { mGearStatInfoHandler.addListener(mShiftLeverPositionListener); }
};

TEST_F(GearStatInfoHandlerTest, putValidShiftLeverValues)
{
    std::vector<EShiftLeverPosition> validShiftLeverValues = {
        EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE, EShiftLeverPosition::PARK,
        EShiftLeverPosition::REVERSE, EShiftLeverPosition::NEUTRAL, EShiftLeverPosition::SNA};

    for (const auto& val : validShiftLeverValues) {
        EXPECT_CALL(mShiftLeverPositionListener, onShiftLeverPositionNotified(val)).Times(1);
        mGearStatInfoHandler.onShiftLeverPositionNotified(val);
    }
}

TEST_F(GearStatInfoHandlerTest, putDriveValues)
{
    std::vector<EShiftLeverPosition> validShiftLeverValues = {
        EShiftLeverPosition::DRIVE, EShiftLeverPosition::LOW,   EShiftLeverPosition::TIP_AUTOSTICK,
        EShiftLeverPosition::PLUS,  EShiftLeverPosition::MINUS, EShiftLeverPosition::SPORT};

    for (const auto& val : validShiftLeverValues) {
        EXPECT_CALL(mShiftLeverPositionListener,
                    onShiftLeverPositionNotified(EShiftLeverPosition::DRIVE))
            .Times(1);
        mGearStatInfoHandler.onShiftLeverPositionNotified(val);
    }
}

TEST_F(GearStatInfoHandlerTest, putInvalidValue)
{
    EXPECT_CALL(mShiftLeverPositionListener, onShiftLeverPositionNotified(EShiftLeverPosition::SNA))
        .Times(1);

    mGearStatInfoHandler.onShiftLeverPositionNotified(static_cast<EShiftLeverPosition>(255));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
