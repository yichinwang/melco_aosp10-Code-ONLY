/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/VehicleLineIDProvider.h"
#include "ConfigProvider/MockICanArchTypeProvider.h"

#include <Error.h>
#include <gtest/gtest.h>
#include <mock/mock_VehicleConfigReader.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using testing::_;
using testing::Return;
using testing::SetArgReferee;

namespace {
const std::string PNET_PROXI_VEHICLE_LINE{"PNET_PROXI_VEHICLE_LINE"};
const std::string PROXI_VEHICLE_LINE{"PROXI_VEHICLE_LINE_CONFIGURATION"};
}  // namespace

class VehicleLineIDProviderNotTruckTest : public ::testing::TestWithParam<VehicleLineID> {
public:
    VehicleLineIDProviderNotTruckTest()
        : mCanArchTypeProvider{}
        , mVehicleConfigReader{}
        , mVehicleLineIDProvider{
              std::make_unique<VehicleLineIDProvider>(mCanArchTypeProvider, mVehicleConfigReader)}
    {
    }

protected:
    MockICanArchTypeProvider mCanArchTypeProvider;
    vehicleconfig::mock_VehicleConfigReader mVehicleConfigReader;
    std::unique_ptr<VehicleLineIDProvider> mVehicleLineIDProvider;
};

TEST_P(VehicleLineIDProviderNotTruckTest, getCarLine)
{
    auto carLine = GetParam();
    EXPECT_CALL(mCanArchTypeProvider, getCanArchType()).WillOnce(Return(ECanArchType::AtlLo));
    EXPECT_CALL(mVehicleConfigReader, getByte(PROXI_VEHICLE_LINE, _))
        .WillOnce(
            DoAll(SetArgReferee<1>(static_cast<uint8_t>(carLine)), Return(Error::ERR_SUCCESS)));
    ASSERT_EQ(mVehicleLineIDProvider->getVehicleLineID(), static_cast<uint8_t>(carLine));
}

INSTANTIATE_TEST_CASE_P(VehicleLineIDProviderNotTruckTestBatch,
                        VehicleLineIDProviderNotTruckTest,
                        testing::Values(VehicleLineID::VL_WL, VehicleLineID::VL_DT25));

class VehicleLineIDProviderTruckTest : public ::testing::TestWithParam<VehicleLineIdSR22> {
public:
    VehicleLineIDProviderTruckTest()
        : mCanArchTypeProvider{}
        , mVehicleConfigReader{}
        , mVehicleLineIDProvider{
              std::make_unique<VehicleLineIDProvider>(mCanArchTypeProvider, mVehicleConfigReader)}
    {
    }

protected:
    MockICanArchTypeProvider mCanArchTypeProvider;
    vehicleconfig::mock_VehicleConfigReader mVehicleConfigReader;
    std::unique_ptr<VehicleLineIDProvider> mVehicleLineIDProvider;
};

TEST_P(VehicleLineIDProviderTruckTest, getCarLine)
{
    auto carLine = GetParam();
    EXPECT_CALL(mCanArchTypeProvider, getCanArchType()).WillOnce(Return(ECanArchType::PNET));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_VEHICLE_LINE, _))
        .WillOnce(
            DoAll(SetArgReferee<1>(static_cast<uint8_t>(carLine)), Return(Error::ERR_SUCCESS)));
    ASSERT_EQ(mVehicleLineIDProvider->getVehicleLineID(), static_cast<uint8_t>(carLine));
}

TEST_F(VehicleLineIDProviderTruckTest, getDJCarLine)
{
    EXPECT_CALL(mCanArchTypeProvider, getCanArchType()).WillOnce(Return(ECanArchType::PNET));
    EXPECT_CALL(mVehicleConfigReader, getByte(PNET_PROXI_VEHICLE_LINE, _))
        .WillOnce(Return(Error::ERR_FAILED));
    ASSERT_EQ(mVehicleLineIDProvider->getVehicleLineID(),
              static_cast<uint8_t>(VehicleLineIdSR22::VL_DJ));
}

INSTANTIATE_TEST_CASE_P(VehicleLineIDProviderTruckTestBatch,
                        VehicleLineIDProviderTruckTest,
                        testing::Values(VehicleLineIdSR22::VL_DS,
                                        VehicleLineIdSR22::VL_D2,
                                        VehicleLineIdSR22::VL_DD,
                                        VehicleLineIdSR22::VL_DP,
                                        VehicleLineIdSR22::VL_DJ,
                                        VehicleLineIdSR22::VL_RU,
                                        VehicleLineIdSR22::VL_DF,
                                        VehicleLineIdSR22::VL_DT));

}  // namespace com::mitsubishielectric::ahu::normalrvc
