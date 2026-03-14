/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/VehicleProviderForIntValue.h"
#include "ConfigProvider/Config.h"

#include <gtest/gtest.h>
#include <mock/mock_VehicleConfigReader.h>

namespace com::mitsubishielectric::ahu::normalrvc {

namespace {
const uint8_t UNDEFINED_VALUE{5};
const uint8_t CAMERA_UNDEFINED{255};
const uint8_t CAMERA_PRESENT{1};
const uint8_t CAMERA_ABSENT{0};
const std::string PROXI_SURROUND_VIEW_CAMERA{"PROXI_SURROUND_VIEW_CAMERA"};
}  // namespace

using common::Error;
using ::testing::_;
using ::testing::AnyNumber;
using ::testing::Return;
using ::testing::SetArgReferee;

class VehicleProviderForIntValueTest : public ::testing::Test {
public:
    VehicleProviderForIntValueTest()
        : mConfigReader{}
        , mProvider(std::make_unique<VehicleProviderForIntValue>(PROXI_SURROUND_VIEW_CAMERA,
                                                                 mConfigReader))
    {
    }

    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<VehicleProviderForIntValue> mProvider;
};

TEST_F(VehicleProviderForIntValueTest, errFailedWhileConfigReading)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_SURROUND_VIEW_CAMERA, _))
        .WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), CAMERA_UNDEFINED);
}

TEST_F(VehicleProviderForIntValueTest, isCameraTypeAbsent)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_SURROUND_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_ABSENT), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), 0);
}

TEST_F(VehicleProviderForIntValueTest, isCameraTypePresent)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_SURROUND_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(CAMERA_PRESENT), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), CAMERA_PRESENT);
}

TEST_F(VehicleProviderForIntValueTest, returnUndefinedValueAfterGettingMismatchEnumValue)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_SURROUND_VIEW_CAMERA, _))
        .WillOnce(DoAll(SetArgReferee<1>(UNDEFINED_VALUE), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), UNDEFINED_VALUE);
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
