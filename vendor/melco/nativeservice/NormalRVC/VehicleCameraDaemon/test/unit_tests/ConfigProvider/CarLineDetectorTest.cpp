/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigProvider/CarLineDetector.h"

#include <Error.h>
#include <gtest/gtest.h>
#include <mock/mock_VehicleConfigReader.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using common::Error;
using testing::_;
using testing::Return;
using testing::SetArgReferee;

namespace {
const std::string CAN_ARCHI_CONFIG_KEY("CAN_ARCHI");
const std::string PNET_PROXI_VEHICLE_LINE{"PNET_PROXI_VEHICLE_LINE"};
const std::string PROXI_VEHICLE_LINE{"PROXI_VEHICLE_LINE_CONFIGURATION"};
const std::string PROXI_ME_VEHICLE_LINE{"ME_VEHICLE_LINE_CONFIGURATION"};
}  // namespace

class CarLineDetectorTest
    : public ::testing::TestWithParam<std::tuple<VehicleLineID, CarlineType>> {
protected:
    enum { VEHICLE_LINE = 0, CAR_LINE };
};

TEST_P(CarLineDetectorTest, getCarLine)
{
    auto vehicleLineId = std::get<VEHICLE_LINE>(GetParam());
    auto carLine = std::get<CAR_LINE>(GetParam());
    auto vehicleConfigReader{std::make_unique<vehicleconfig::mock_VehicleConfigReader>()};

    EXPECT_CALL(*vehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::AtlLo)),
                              Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(*vehicleConfigReader, getByte(PROXI_VEHICLE_LINE, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(vehicleLineId)),
                              Return(Error::ERR_SUCCESS)));
    ASSERT_EQ(CarLineDetector::getCarLineType(std::move(vehicleConfigReader)), carLine);
}

INSTANTIATE_TEST_CASE_P(
    CarLineDetectorTestBatch,
    CarLineDetectorTest,
    testing::Values(std::make_tuple(VehicleLineID::VL_WL, CarlineType::CL_WL),
                    std::make_tuple(VehicleLineID::VL_DT25, CarlineType::CL_DT25),
                    std::make_tuple(VehicleLineID::VL_INVALID, CarlineType::CL_UNDEFINED)));

class CarLineDetectorTruckTest
    : public ::testing::TestWithParam<std::tuple<VehicleLineIdSR22, CarlineType>> {
protected:
    enum { VEHICLE_LINE = 0, CAR_LINE };
};

TEST_P(CarLineDetectorTruckTest, getCarLine)
{
    auto vehicleLineId = std::get<VEHICLE_LINE>(GetParam());
    auto carLine = std::get<CAR_LINE>(GetParam());
    auto vehicleConfigReader{std::make_unique<vehicleconfig::mock_VehicleConfigReader>()};

    EXPECT_CALL(*vehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(*vehicleConfigReader, getByte(PNET_PROXI_VEHICLE_LINE, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(vehicleLineId)),
                              Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(*vehicleConfigReader, getByte(PROXI_ME_VEHICLE_LINE, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(vehicleLineId)),
                              Return(Error::ERR_SUCCESS)));
    ASSERT_EQ(CarLineDetector::getCarLineType(std::move(vehicleConfigReader)), carLine);
}

INSTANTIATE_TEST_CASE_P(
    CarLineDetectorTruckTestBatch,
    CarLineDetectorTruckTest,
    testing::Values(std::make_tuple(VehicleLineIdSR22::VL_DS, CarlineType::CL_DS),
                    std::make_tuple(VehicleLineIdSR22::VL_DJ, CarlineType::CL_DJ),
                    std::make_tuple(VehicleLineIdSR22::VL_DT, CarlineType::CL_DT),
                    std::make_tuple(VehicleLineIdSR22::VL_RU, CarlineType::CL_RU),
                    std::make_tuple(VehicleLineIdSR22::VL_D2, CarlineType::CL_D2)));

class CarLineDetectorD2TruckTest
    : public ::testing::TestWithParam<std::tuple<VehicleLineIdSR22, CarlineType>> {
protected:
    enum { VEHICLE_LINE = 0, CAR_LINE };
};

TEST_P(CarLineDetectorD2TruckTest, getCarLine)
{
    auto vehicleLineId = std::get<VEHICLE_LINE>(GetParam());
    auto carLine = std::get<CAR_LINE>(GetParam());
    auto vehicleConfigReader{std::make_unique<vehicleconfig::mock_VehicleConfigReader>()};

    EXPECT_CALL(*vehicleConfigReader, getByte(CAN_ARCHI_CONFIG_KEY, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(ECanArchType::PNET)),
                              Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(*vehicleConfigReader, getByte(PNET_PROXI_VEHICLE_LINE, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(VehicleLineIdSR22::VL_D2)),
                              Return(Error::ERR_SUCCESS)));
    EXPECT_CALL(*vehicleConfigReader, getByte(PROXI_ME_VEHICLE_LINE, _))
        .WillRepeatedly(DoAll(SetArgReferee<1>(static_cast<uint8_t>(vehicleLineId)),
                              Return(Error::ERR_SUCCESS)));
    ASSERT_EQ(CarLineDetector::getCarLineType(std::move(vehicleConfigReader)), carLine);
}

INSTANTIATE_TEST_CASE_P(
    CarLineDetectorD2TruckTestBatch,
    CarLineDetectorD2TruckTest,
    testing::Values(std::make_tuple(VehicleLineIdSR22::VL_DD, CarlineType::CL_DD),
                    std::make_tuple(VehicleLineIdSR22::VL_DP, CarlineType::CL_DP),
                    std::make_tuple(VehicleLineIdSR22::VL_DF, CarlineType::CL_DF)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
