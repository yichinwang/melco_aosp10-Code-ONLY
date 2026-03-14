/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/SteeringCFactorProvider.h"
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
const std::string PNET_PROXI_STEERING_C_FACTOR{"PNET_PROXI_STEERING_C_FACTOR"};
}

class SteeringCFactorProviderTest : public ::testing::TestWithParam<SteeringRatioRackPinionType> {
public:
    SteeringCFactorProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<SteeringCFactorProvider>(mConfigReader)}
    {
    }

    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<SteeringCFactorProvider> mProvider;
};

TEST_F(SteeringCFactorProviderTest, errFailedWhileConfigReading)
{
    EXPECT_CALL(mConfigReader, getByte(PNET_PROXI_STEERING_C_FACTOR, _))
        .WillOnce(Return(Error::ERR_FAILED));

    ASSERT_EQ(mProvider->receiveParameter(), SteeringRatioRackPinionType::UNDEFINED);
}

TEST_P(SteeringCFactorProviderTest, checkReceiveParameter)
{
    auto value = GetParam();

    EXPECT_CALL(mConfigReader, getByte(PNET_PROXI_STEERING_C_FACTOR, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(Error::ERR_SUCCESS)));

    ASSERT_EQ(mProvider->receiveParameter(), value);
}

INSTANTIATE_TEST_CASE_P(SteeringCFactorProviderTest,
                        SteeringCFactorProviderTest,
                        testing::Values(SteeringRatioRackPinionType::TYPE_1,
                                        SteeringRatioRackPinionType::TYPE_2,
                                        SteeringRatioRackPinionType::TYPE_3,
                                        SteeringRatioRackPinionType::UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
