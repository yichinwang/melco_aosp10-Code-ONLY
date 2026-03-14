/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/GearBoxTypeProvider.h"

#include <Error.h>
#include <mock/mock_VehicleConfigReader.h>

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using testing::_;
using testing::DoAll;
using testing::Return;
using testing::SetArgReferee;

namespace {
const std::string NRVC_GEARBOX_TYPE("PROXI_GEAR_BOX_TYPE");
}

class GearBoxTypeProviderTest : public ::testing::TestWithParam<GearBoxType> {
public:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    GearBoxType mGbType{GearBoxType::GB_UNDEFINED};
};

TEST_F(GearBoxTypeProviderTest, init_invalid_configReader)
{
    EXPECT_CALL(mConfigReader, getByte(NRVC_GEARBOX_TYPE, _)).WillOnce(Return(Error::ERR_FAILED));

    auto gearBoxTypeProvider = std::make_unique<GearBoxTypeProvider>(mConfigReader);

    EXPECT_EQ(gearBoxTypeProvider->getGearBoxType(), GearBoxType::GB_UNDEFINED);
}

TEST_F(GearBoxTypeProviderTest, init_valid_configReader)
{
    EXPECT_CALL(mConfigReader, getByte(NRVC_GEARBOX_TYPE, _)).WillOnce(Return(Error::ERR_SUCCESS));

    auto gearBoxTypeProvider = std::make_unique<GearBoxTypeProvider>(mConfigReader);

    EXPECT_NE(gearBoxTypeProvider->getGearBoxType(), GearBoxType::GB_UNDEFINED);
}

TEST_F(GearBoxTypeProviderTest, isManualTransmission_GB_ATX)
{
    EXPECT_CALL(mConfigReader, getByte(NRVC_GEARBOX_TYPE, _))
        .WillOnce(DoAll(SetArgReferee<1>(0x04), Return(Error::ERR_SUCCESS)));

    auto gearBoxTypeProvider = std::make_unique<GearBoxTypeProvider>(mConfigReader);

    EXPECT_FALSE(gearBoxTypeProvider->isManualTransmission());
}

TEST_F(GearBoxTypeProviderTest, isManualTransmission_getGearBoxType_GB_MTX)
{
    EXPECT_CALL(mConfigReader, getByte(NRVC_GEARBOX_TYPE, _))
        .WillOnce(DoAll(SetArgReferee<1>(0x1), Return(Error::ERR_SUCCESS)));

    auto gearBoxTypeProvider = std::make_unique<GearBoxTypeProvider>(mConfigReader);

    EXPECT_TRUE(gearBoxTypeProvider->isManualTransmission());
}

TEST_P(GearBoxTypeProviderTest, checkGetGearBoxType)
{
    auto value = GetParam();
    EXPECT_CALL(mConfigReader, getByte(NRVC_GEARBOX_TYPE, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(value)), Return(Error::ERR_SUCCESS)));

    auto gearBoxTypeProvider = std::make_unique<GearBoxTypeProvider>(mConfigReader);

    EXPECT_EQ(gearBoxTypeProvider->getGearBoxType(), value);
}

INSTANTIATE_TEST_CASE_P(GearBoxTypeProviderTestBatch,
                        GearBoxTypeProviderTest,
                        testing::Values(GearBoxType::GB_NOT_VALID,
                                        GearBoxType::GB_MTX,
                                        GearBoxType::GB_MTA,
                                        GearBoxType::GB_DDCT,
                                        GearBoxType::GB_ATX,
                                        GearBoxType::GB_UNDEFINED));

}  // namespace com::mitsubishielectric::ahu::normalrvc
