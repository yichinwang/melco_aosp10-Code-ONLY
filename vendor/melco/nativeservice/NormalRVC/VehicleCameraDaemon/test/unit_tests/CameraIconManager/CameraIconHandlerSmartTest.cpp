/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Base/CameraDaemonConstants.h"
#include "CameraIconManager/CameraIconHandlerSmart.h"
#include "CameraIconManager/MockICameraIconSubscription.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const uint16_t VEHSPD_MAX{128};  // 12.8 km/h * 10
const uint16_t VEHICLE_SPEED_VSO_CORRECT{
    0xFFF};  // When the speed value is correct. Taken from a real logdog_serial.txt
}  // namespace

using ::testing::_;
using ::testing::Mock;

class CameraIconHandlerSmartTest : public testing::Test {
protected:
    void SetUp() override
    {
        mCameraIconHandler.addListener(mCameraIconSubscription);

        EXPECT_CALL(mCameraIconSubscription,
                    onCameraIconStatusChange(BnCameraIconManager::DEACTIVATE_CAMERA_ICON));

        mCameraIconHandler.onIgnStatusChanged(false);
        mCameraIconHandler.onShiftLeverPositionNotified(EShiftLeverPosition::PARK);
        mCameraIconHandler.onSpeed({0, VEHICLE_SPEED_VSO_CORRECT});

        EXPECT_TRUE(Mock::VerifyAndClearExpectations(&mCameraIconSubscription))
            << "Expectations above haven't been satisfied in the SetUp() method\n"
            << "----------------------------------------------------------------------------------";
    }

    MockICameraIconSubscription mCameraIconSubscription;
    CameraIconHandlerSmart mCameraIconHandler{};
};
TEST_F(CameraIconHandlerSmartTest, iconIsEnabledOnIgnition)
{
    EXPECT_CALL(mCameraIconSubscription,
                onCameraIconStatusChange(BnCameraIconManager::ENABLE_CAMERA_ICON));
    mCameraIconHandler.onIgnStatusChanged(true);
}

TEST_F(CameraIconHandlerSmartTest, iconIsDeactivatedAtReverse)
{
    ::testing::InSequence seq;
    EXPECT_CALL(mCameraIconSubscription,
                onCameraIconStatusChange(BnCameraIconManager::ENABLE_CAMERA_ICON));
    EXPECT_CALL(mCameraIconSubscription,
                onCameraIconStatusChange(BnCameraIconManager::DEACTIVATE_CAMERA_ICON));

    mCameraIconHandler.onIgnStatusChanged(true);
    mCameraIconHandler.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
}

TEST_F(CameraIconHandlerSmartTest, iconIsGrayedAtSpeed)
{
    ::testing::InSequence seq;
    EXPECT_CALL(mCameraIconSubscription,
                onCameraIconStatusChange(BnCameraIconManager::ENABLE_CAMERA_ICON));
    EXPECT_CALL(mCameraIconSubscription,
                onCameraIconStatusChange(BnCameraIconManager::GRAY_OUT_CAMERA_ICON));

    mCameraIconHandler.onIgnStatusChanged(true);
    mCameraIconHandler.onSpeed({VEHSPD_MAX + 1, VEHICLE_SPEED_VSO_CORRECT});
    mCameraIconHandler.onSpeed({VEHSPD_MAX, VEHICLE_SPEED_VSO_CORRECT});
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
