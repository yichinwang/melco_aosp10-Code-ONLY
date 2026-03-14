/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/SteeringRatioRackPinionTypeProvider.h"
#include "ConfigProvider/Config.h"
#include "ConfigProvider/MockIVehicleLineIDProvider.h"

#include <gtest/gtest.h>
#include <mock/mock_VehicleConfigReader.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_STEERING_RATIO_RACK_PINION_TYPE{"PROXI_STEERING_RATIO_RACK_PINION_TYPE"};
}

class SteeringRatioRackPinionTypeProviderTest
    : public ::testing::TestWithParam<SteeringRatioRackPinionType> {
public:
    SteeringRatioRackPinionTypeProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<SteeringRatioRackPinionTypeProvider>(mConfigReader)}
    {
    }

    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<SteeringRatioRackPinionTypeProvider> mProvider;
};

TEST_F(SteeringRatioRackPinionTypeProviderTest, errFailedWhileConfigReading)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_STEERING_RATIO_RACK_PINION_TYPE, _))
        .WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), SteeringRatioRackPinionType::UNDEFINED);
}

TEST_P(SteeringRatioRackPinionTypeProviderTest, checkReceiveParameter)
{
    auto value = GetParam();

    EXPECT_CALL(mConfigReader, getByte(PROXI_STEERING_RATIO_RACK_PINION_TYPE, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(SteeringRatioRackPinionTypeProviderTest,
                        SteeringRatioRackPinionTypeProviderTest,
                        testing::Values(SteeringRatioRackPinionType::TYPE_1,
                                        SteeringRatioRackPinionType::TYPE_2,
                                        SteeringRatioRackPinionType::TYPE_3,
                                        SteeringRatioRackPinionType::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
