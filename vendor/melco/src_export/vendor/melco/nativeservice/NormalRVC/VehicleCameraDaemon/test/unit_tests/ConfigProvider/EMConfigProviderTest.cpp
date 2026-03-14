/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/EMConfigProvider.h"
#include "ConfigProvider/MockIVehicleLineIDProvider.h"

#include "mock/mock_VehicleConfigReader.h"

#include <gtest/gtest.h>

#include <Error.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const std::string NRVC_VEHICLE_SHAPE("PROXI_CAR_SHAPE_CONFIGURATION");
const std::string PNET_BODY_STYLE("PNET_PROXI_BODY_STYLE");
}  // namespace

class EMConfigProviderTestGetCarTypeGood
    : public ::testing::TestWithParam<std::tuple<bool, VehicleShapeID>> {
public:
    EMConfigProviderTestGetCarTypeGood()
        : mConfigReader{}
        , mVehicleLineIDProvider{}
        , mProvider{mConfigReader, mVehicleLineIDProvider}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    MockIVehicleLineIDProvider mVehicleLineIDProvider;
    EMConfigProvider mProvider;

    enum { IS_TRUCK, VEHICLE_SHAPE_ID };
};

TEST_P(EMConfigProviderTestGetCarTypeGood, getCarType)
{
    auto isTruck = std::get<IS_TRUCK>(GetParam());
    auto vehicleShapeId = std::get<VEHICLE_SHAPE_ID>(GetParam());

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).WillOnce(Return(isTruck));
    EXPECT_CALL(mConfigReader, getByte(isTruck ? PNET_BODY_STYLE : NRVC_VEHICLE_SHAPE, _))
        .WillOnce(DoAll(SetArgReferee<1>(static_cast<uint8_t>(vehicleShapeId)),
                        Return(Error::ERR_SUCCESS)));

    std::string carType;
    ASSERT_TRUE(mProvider.getCarType(carType));
    ASSERT_EQ(carType, VehicleShapes.at(vehicleShapeId));
}

INSTANTIATE_TEST_CASE_P(EMConfigProviderTestBatch,
                        EMConfigProviderTestGetCarTypeGood,
                        testing::Values(std::make_tuple(false, VehicleShapeID::VS_INVALID),
                                        std::make_tuple(false, VehicleShapeID::VS_SEDAN),
                                        std::make_tuple(false, VehicleShapeID::VS_STATION_WAGON),
                                        std::make_tuple(false, VehicleShapeID::VS_CARGO),
                                        std::make_tuple(false, VehicleShapeID::VS_COMBI),
                                        std::make_tuple(false, VehicleShapeID::VS_PANORAMA),
                                        std::make_tuple(false, VehicleShapeID::VS_CABRIO),
                                        std::make_tuple(false, VehicleShapeID::VS_HATCH),
                                        std::make_tuple(false, VehicleShapeID::VS_SUV),
                                        std::make_tuple(false, VehicleShapeID::VS_CUV),
                                        std::make_tuple(false, VehicleShapeID::VS_TRUCK),
                                        std::make_tuple(false, VehicleShapeID::VS_PICKUP),
                                        std::make_tuple(true, VehicleShapeID::VS_INVALID),
                                        std::make_tuple(true, VehicleShapeID::VS_SEDAN),
                                        std::make_tuple(true, VehicleShapeID::VS_STATION_WAGON),
                                        std::make_tuple(true, VehicleShapeID::VS_CARGO),
                                        std::make_tuple(true, VehicleShapeID::VS_COMBI),
                                        std::make_tuple(true, VehicleShapeID::VS_PANORAMA),
                                        std::make_tuple(true, VehicleShapeID::VS_CABRIO),
                                        std::make_tuple(true, VehicleShapeID::VS_HATCH),
                                        std::make_tuple(true, VehicleShapeID::VS_SUV),
                                        std::make_tuple(true, VehicleShapeID::VS_CUV),
                                        std::make_tuple(true, VehicleShapeID::VS_TRUCK),
                                        std::make_tuple(true, VehicleShapeID::VS_PICKUP)));

class EMConfigProviderTestGetCarTypeBad : public ::testing::TestWithParam<bool> {
public:
    EMConfigProviderTestGetCarTypeBad()
        : mConfigReader{}
        , mVehicleLineIDProvider{}
        , mProvider{mConfigReader, mVehicleLineIDProvider}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    MockIVehicleLineIDProvider mVehicleLineIDProvider;
    EMConfigProvider mProvider;
};

TEST_P(EMConfigProviderTestGetCarTypeBad, getCarType_getByte_error)
{
    auto isTruck = GetParam();

    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).WillOnce(Return(isTruck));
    EXPECT_CALL(mConfigReader, getByte(isTruck ? PNET_BODY_STYLE : NRVC_VEHICLE_SHAPE, _))
        .WillOnce(Return(Error::ERR_FAILED));

    std::string carType;
    ASSERT_FALSE(mProvider.getCarType(carType));
}

INSTANTIATE_TEST_CASE_P(EMConfigProviderTestBatch,
                        EMConfigProviderTestGetCarTypeBad,
                        testing::Values(false, true));

class EMConfigProviderTestGetCarLineSR22Good : public ::testing::TestWithParam<VehicleLineIdSR22> {
public:
    EMConfigProviderTestGetCarLineSR22Good()
        : mConfigReader{}
        , mVehicleLineIDProvider{}
        , mProvider{mConfigReader, mVehicleLineIDProvider}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    MockIVehicleLineIDProvider mVehicleLineIDProvider;
    EMConfigProvider mProvider;
};

TEST_P(EMConfigProviderTestGetCarLineSR22Good, getCarLine)
{
    auto vehicleLineId = GetParam();
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(vehicleLineId)));
    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).WillOnce(Return(true));

    std::string carLine;
    ASSERT_TRUE(mProvider.getCarLine(carLine));
    ASSERT_EQ(carLine, VehicleLinesSR22.at(vehicleLineId));
}

INSTANTIATE_TEST_CASE_P(EMConfigProviderTestBatch,
                        EMConfigProviderTestGetCarLineSR22Good,
                        testing::Values(VehicleLineIdSR22::VL_D2,
                                        VehicleLineIdSR22::VL_DS,
                                        VehicleLineIdSR22::VL_DJ,
                                        VehicleLineIdSR22::VL_DT,
                                        VehicleLineIdSR22::VL_RU));

class EMConfigProviderTestGetCarLineGood : public ::testing::TestWithParam<VehicleLineID> {
public:
    EMConfigProviderTestGetCarLineGood()
        : mConfigReader{}
        , mVehicleLineIDProvider{}
        , mProvider{mConfigReader, mVehicleLineIDProvider}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    MockIVehicleLineIDProvider mVehicleLineIDProvider;
    EMConfigProvider mProvider;
};

TEST_P(EMConfigProviderTestGetCarLineGood, getCarLine)
{
    auto vehicleLineId = GetParam();
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID())
        .WillOnce(Return(static_cast<uint8_t>(vehicleLineId)));
    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).WillOnce(Return(false));

    std::string carLine;
    ASSERT_TRUE(mProvider.getCarLine(carLine));
    ASSERT_EQ(carLine, VehicleLines.at(vehicleLineId));
}

INSTANTIATE_TEST_CASE_P(EMConfigProviderTestBatch,
                        EMConfigProviderTestGetCarLineGood,
                        testing::Values(VehicleLineID::VL_INVALID,
                                        VehicleLineID::VL_WL,
                                        VehicleLineID::VL_DT25));

class EMConfigProviderTestGetCarLineBad : public ::testing::TestWithParam<bool> {
public:
    EMConfigProviderTestGetCarLineBad()
        : mConfigReader{}
        , mVehicleLineIDProvider{}
        , mProvider{std::make_unique<EMConfigProvider>(mConfigReader, mVehicleLineIDProvider)}
    {
    }

protected:
    ::testing::StrictMock<vehicleconfig::mock_VehicleConfigReader> mConfigReader;
    MockIVehicleLineIDProvider mVehicleLineIDProvider;
    std::unique_ptr<EMConfigProvider> mProvider;
};

TEST_P(EMConfigProviderTestGetCarLineBad, getCarLine)
{
    auto isTruck = GetParam();
    EXPECT_CALL(mVehicleLineIDProvider, getVehicleLineID()).WillOnce(Return(-1));
    EXPECT_CALL(mVehicleLineIDProvider, isTruck()).WillOnce(Return(isTruck));

    std::string carLine;
    ASSERT_FALSE(mProvider->getCarLine(carLine));
}

INSTANTIATE_TEST_CASE_P(EMConfigProviderTestBatch,
                        EMConfigProviderTestGetCarLineBad,
                        testing::Values(false, true));

}  // namespace com::mitsubishielectric::ahu::normalrvc
