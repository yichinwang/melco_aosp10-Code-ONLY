/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/MeVehicleLineProvider.h"

#include "mock/mock_VehicleConfigReader.h"

#include <gtest/gtest.h>

#include <Error.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string PROXI_ME_VEHICLE_LINE{"ME_VEHICLE_LINE_CONFIGURATION"};
}  // namespace

class MeVehicleLineProviderTest : public ::testing::TestWithParam<VehicleLineIdSR22> {
public:
    MeVehicleLineProviderTest()
        : mConfigReader{}
        , mProvider{std::make_unique<MeVehicleLineProvider>(mConfigReader)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    std::unique_ptr<MeVehicleLineProvider> mProvider;
};

TEST_P(MeVehicleLineProviderTest, getMeVehicleLineID)
{
    auto meVehiceLineID = GetParam();
    EXPECT_CALL(mConfigReader, getByte(PROXI_ME_VEHICLE_LINE, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(meVehiceLineID)),
                        Return(Error::ERR_SUCCESS)));
    ASSERT_EQ(static_cast<uint8_t>(meVehiceLineID), mProvider->getMeVehicleLineID());
}

INSTANTIATE_TEST_CASE_P(MeVehicleLineProviderTestBatch,
                        MeVehicleLineProviderTest,
                        testing::Values(VehicleLineIdSR22::VL_DS,
                                        VehicleLineIdSR22::VL_DD,
                                        VehicleLineIdSR22::VL_DJ,
                                        VehicleLineIdSR22::VL_RU,
                                        VehicleLineIdSR22::VL_DF,
                                        VehicleLineIdSR22::VL_DT));

TEST_F(MeVehicleLineProviderTest, getMeVehicleLineId_VL_D2)
{
    EXPECT_CALL(mConfigReader, getByte(PROXI_ME_VEHICLE_LINE, _))
        .WillOnce(Return(Error::ERR_FAILED));
    ASSERT_EQ(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2), mProvider->getMeVehicleLineID());
    ASSERT_EQ(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2), mProvider->getMeVehicleLineID());
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
