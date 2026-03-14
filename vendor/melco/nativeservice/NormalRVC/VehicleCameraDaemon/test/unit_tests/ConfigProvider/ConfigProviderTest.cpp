/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/ConfigProvider.h"
#include <Error.h>
#include <mock/mock_VehicleConfigReader.h>

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using common::Error;
using ::testing::_;
using ::testing::AnyNumber;
using ::testing::Return;
using ::testing::SetArgReferee;
using vehicleconfig::mock_VehicleConfigReader;

namespace {
const uint8_t CAMERA_PRESENT{1};
const uint8_t CAMERA_ABSENT{0};

const std::string PROXI_CVPAM_PRESENCE{"PROXI_CVPAM_PRESENCE"};
const std::string PROXI_REAR_VIEW_CAMERA{"PROXI_REAR_VIEW_CAMERA"};
const std::string PROXI_VEHICLE_LINE_CONFIGURATION{"PROXI_VEHICLE_LINE_CONFIGURATION"};
const std::string PROXI_CAR_SHAPE_CONFIGURATION{"PROXI_CAR_SHAPE_CONFIGURATION"};
}  // namespace

class ConfigProviderTest : public ::testing::Test {
public:
    ConfigProviderTest()
        : mConfigReader()
    {
    }

    void SetUp() override { EXPECT_CALL(mConfigReader, getByte(_, _)).Times(AnyNumber()); }

    ::testing::NiceMock<mock_VehicleConfigReader> mConfigReader;
};

TEST_F(ConfigProviderTest, getCameraType_NoCam)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_VEHICLE_LINE_CONFIGURATION, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(VehicleLineID::VL_WL)),
                        Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    ConfigProvider p(mConfigReader);
    ASSERT_EQ(CamType::CT_NOCAM, p.getProvider<CameraTypeProvider>().getCameraType());
}

TEST_F(ConfigProviderTest, getCameraType_DRVC)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_VEHICLE_LINE_CONFIGURATION, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(VehicleLineID::VL_WL)),
                        Return(Error::ERR_SUCCESS)));

    EXPECT_CALL(mConfigReader, getByte(PROXI_REAR_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    ConfigProvider p(mConfigReader);
    ASSERT_EQ(CamType::CT_DRVC, p.getProvider<CameraTypeProvider>().getCameraType());
}

TEST_F(ConfigProviderTest, getCarLine_Success_RetValid)
{
    for (auto const vehicleLine : VehicleLines) {
        EXPECT_CALL(mConfigReader, getByte(PROXI_VEHICLE_LINE_CONFIGURATION, _))
            .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(vehicleLine.first)),
                            Return(Error::ERR_SUCCESS)));

        std::string value;
        EXPECT_TRUE(
            ConfigProvider{mConfigReader}.getProvider<EMConfigProvider>().getCarLine(value));
        if (vehicleLine.second != "Invalid") {
            EXPECT_EQ(value, vehicleLine.second);
        }
    }
}

TEST_F(ConfigProviderTest, getCarLine_Success_RetInvalid)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_VEHICLE_LINE_CONFIGURATION, _))
        .WillOnce(DoAll(SetArgReferee<1>(250), Return(Error::ERR_SUCCESS)));

    std::string value = "untouched_string";
    ASSERT_FALSE(ConfigProvider{mConfigReader}.getProvider<EMConfigProvider>().getCarLine(value));
    ASSERT_EQ(value, "untouched_string");
}

TEST_F(ConfigProviderTest, getCarLine_DefaultErrFailed)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_VEHICLE_LINE_CONFIGURATION, _))
        .WillOnce(Return(Error::ERR_FAILED));

    std::string value;
    ASSERT_TRUE(ConfigProvider{mConfigReader}.getProvider<EMConfigProvider>().getCarLine(value));
    ASSERT_EQ(value, "DT25");
}

TEST_F(ConfigProviderTest, getCarLine_DefaultSetZero)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_VEHICLE_LINE_CONFIGURATION, _))
        .WillOnce(DoAll(SetArgReferee<1>(0), Return(Error::ERR_SUCCESS)));

    std::string value;
    ASSERT_TRUE(ConfigProvider{mConfigReader}.getProvider<EMConfigProvider>().getCarLine(value));
    ASSERT_EQ(value, "Invalid");
}

TEST_F(ConfigProviderTest, getCarType_Success_RetValid)
{
    for (auto const vehicleShape : VehicleShapes) {
        EXPECT_CALL(mConfigReader, getByte(PROXI_CAR_SHAPE_CONFIGURATION, _))
            .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(vehicleShape.first)),
                            Return(Error::ERR_SUCCESS)));

        std::string value;
        EXPECT_TRUE(
            ConfigProvider{mConfigReader}.getProvider<EMConfigProvider>().getCarType(value));
        EXPECT_EQ(value, vehicleShape.second);
    }
}

TEST_F(ConfigProviderTest, getCarType_Success_RetInvalid)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_CAR_SHAPE_CONFIGURATION, _))
        .WillOnce(DoAll(SetArgReferee<1>(250), Return(Error::ERR_SUCCESS)));

    std::string value = "untouched_string";
    ASSERT_FALSE(ConfigProvider{mConfigReader}.getProvider<EMConfigProvider>().getCarType(value));
    ASSERT_EQ(value, "untouched_string");
}

TEST_F(ConfigProviderTest, getCarType_Failure)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_CAR_SHAPE_CONFIGURATION, _))
        .WillOnce(Return(Error::ERR_FAILED));

    std::string value = "untouched_string";
    ASSERT_FALSE(ConfigProvider{mConfigReader}.getProvider<EMConfigProvider>().getCarType(value));
    ASSERT_EQ(value, "untouched_string");
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
