/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DTC/DTCManager/VehicleConfigurationMismatch.h"
#include "Renderer/MockIDisplayInfoProvider.h"

using ::testing::_;
using testing::DoAll;
using testing::Return;
using testing::SetArgReferee;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
// Display high resolution
const int DISPLAY_HIGH_WIDTH{1920};
const int DISPLAY_HIGH_HEIGHT{1200};
// Display low resolution
const int DISPLAY_LOW_WIDTH{1024};
const int DISPLAY_LOW_HEIGHT{768};
}  // namespace

class VehicleConfigurationMismatchTest : public ::testing::Test {
protected:
    MockIDisplayInfoProvider mMockIDisplayInfoProvider;
};

TEST_F(VehicleConfigurationMismatchTest, get_display_resolutions_fail)
{
    EXPECT_CALL(mMockIDisplayInfoProvider, getDisplayResolution(_))
        .Times(1)
        .WillOnce(Return(false));

    VehicleConfigurationMismatch vcm{mMockIDisplayInfoProvider, ERadioDisplayType::TYPE_2};

    EXPECT_FALSE(vcm.isVehicleConfigurationMatch());
}

TEST_F(VehicleConfigurationMismatchTest, misconfiguration_TYPE_3_low_display_resolution)
{
    Resolution resolution{DISPLAY_LOW_WIDTH, DISPLAY_LOW_HEIGHT};

    EXPECT_CALL(mMockIDisplayInfoProvider, getDisplayResolution(_))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<0>(resolution), Return(true)));

    VehicleConfigurationMismatch vcm{mMockIDisplayInfoProvider, ERadioDisplayType::TYPE_3};

    EXPECT_FALSE(vcm.isVehicleConfigurationMatch());
}

TEST_F(VehicleConfigurationMismatchTest, misconfiguration_TYPE_2_high_display_resolution)
{
    Resolution resolution{DISPLAY_HIGH_WIDTH, DISPLAY_HIGH_HEIGHT};

    EXPECT_CALL(mMockIDisplayInfoProvider, getDisplayResolution(_))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<0>(resolution), Return(true)));

    VehicleConfigurationMismatch vcm{mMockIDisplayInfoProvider, ERadioDisplayType::TYPE_2};

    EXPECT_FALSE(vcm.isVehicleConfigurationMatch());
}

TEST_F(VehicleConfigurationMismatchTest, TYPE_3_high_display_resolution)
{
    Resolution resolution{DISPLAY_HIGH_WIDTH, DISPLAY_HIGH_HEIGHT};

    EXPECT_CALL(mMockIDisplayInfoProvider, getDisplayResolution(_))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<0>(resolution), Return(true)));

    VehicleConfigurationMismatch vcm{mMockIDisplayInfoProvider, ERadioDisplayType::TYPE_3};

    EXPECT_TRUE(vcm.isVehicleConfigurationMatch());
}

TEST_F(VehicleConfigurationMismatchTest, TYPE_2_low_display_resolution)
{
    Resolution resolution{DISPLAY_LOW_WIDTH, DISPLAY_LOW_HEIGHT};

    EXPECT_CALL(mMockIDisplayInfoProvider, getDisplayResolution(_))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<0>(resolution), Return(true)));

    VehicleConfigurationMismatch vcm{mMockIDisplayInfoProvider, ERadioDisplayType::TYPE_2};

    EXPECT_TRUE(vcm.isVehicleConfigurationMatch());
}

TEST_F(VehicleConfigurationMismatchTest, RadioDisplayTypea_VC_UNDEFINED)
{
    Resolution resolution{DISPLAY_HIGH_WIDTH, DISPLAY_HIGH_HEIGHT};

    EXPECT_CALL(mMockIDisplayInfoProvider, getDisplayResolution(_))
        .Times(1)
        .WillOnce(DoAll(SetArgReferee<0>(resolution), Return(true)));

    VehicleConfigurationMismatch vcm{mMockIDisplayInfoProvider, ERadioDisplayType::UNDEFINED};

    EXPECT_FALSE(vcm.isVehicleConfigurationMatch());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
