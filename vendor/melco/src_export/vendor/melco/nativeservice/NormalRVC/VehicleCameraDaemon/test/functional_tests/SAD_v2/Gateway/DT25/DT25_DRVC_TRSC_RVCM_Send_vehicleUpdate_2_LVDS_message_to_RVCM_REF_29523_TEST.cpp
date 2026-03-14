/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SAD_v2/Gateway/DT25/DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523.h"
#include "ConfigProvider/Config.h"
#include "CpuComInteraction/AirSuspensionStatusHandler.h"
#include "SAD_v2/TestParamPrinter.h"
#include "gtest/gtest-param-test.h"
#include <gtest/gtest.h>
#include <optional>
#include <tuple>

namespace com::mitsubishielectric::ahu::normalrvc {

typedef std::tuple<CamType,
                   std::optional<SteeringRatioRackPinionType>,
                   std::optional<std::vector<uint8_t>>,
                   std::optional<std::vector<uint8_t>>,
                   std::optional<uint8_t>,
                   std::optional<uint8_t>,
                   std::optional<EPamTuningSet>>
    TestParam;

class DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523_TEST
    : public ::testing::TestWithParam<TestParam> {
protected:
    enum {
        CAM_TYPE = 0,
        STEERING_RATIO_RACK_PINION_TYPE,
        SPEED,
        STEERING_ANGLE,
        SHIFT_LEVER_POSITION,
        AIR_SUSPENSION_STATUS,
        PAM_TUNING_SET
    };

    DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523 mDB;
};

TEST_P(DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523_TEST, test)
{
    mDB.setUpMainCameraType(std::get<CamType>(GetParam()));
    mDB.setSteeringRatioRackPinionType(
        std::get<std::optional<SteeringRatioRackPinionType>>(GetParam()));
    mDB.setVehicleSpeedVSOSig(std::get<SPEED>(GetParam()));
    mDB.setSteeringAngle(std::get<STEERING_ANGLE>(GetParam()));
    mDB.setShiftLeverPosition(std::get<SHIFT_LEVER_POSITION>(GetParam()));
    mDB.setAirSuspensionStatus(std::get<AIR_SUSPENSION_STATUS>(GetParam()));
    mDB.setPamTuningSet(std::get<PAM_TUNING_SET>(GetParam()));

    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
    mDB.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_VehicleUpdate2_SteeringRatioRackPinionType,
    DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523_TEST,
    testing::Combine(
        /* Camera Type */
        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
        /* Steering Ratio Rack Pinion Type */
        testing::Values(
            std::optional<SteeringRatioRackPinionType>(),
            std::optional<SteeringRatioRackPinionType>(SteeringRatioRackPinionType::TYPE_1),
            std::optional<SteeringRatioRackPinionType>(SteeringRatioRackPinionType::TYPE_2),
            std::optional<SteeringRatioRackPinionType>(SteeringRatioRackPinionType::TYPE_3),
            std::optional<SteeringRatioRackPinionType>(SteeringRatioRackPinionType::UNDEFINED)),
        /* Vehicle Speed VSO Sig */
        testing::Values(
            /* 100 */ std::optional<std::vector<uint8_t>>({0x00, 0x64})),
        /* Steering Angle */
        testing::Values(
            /* 10000 */ std::optional<std::vector<uint8_t>>({0x27, 0x10})),
        /* Shift Lever Position */
        testing::Values(std::optional<uint8_t>(0x01)),
        /* Air Suspension Status */
        testing::Values(std::optional<uint8_t>(0x01)),
        /* PAM Tuning Set */
        testing::Values(std::optional<EPamTuningSet>(EPamTuningSet::BASE))),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523_TEST::ParamType>&
           info) { return test::getParamValueCombinationStr(info.index == 0, info.param); });

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_VehicleUpdate2_VehicleSpeedVSOSig,
    DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523_TEST,
    testing::Combine(
        /* Camera Type */
        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
        /* Steering Ratio Rack Pinion Type */
        testing::Values(
            std::optional<SteeringRatioRackPinionType>(SteeringRatioRackPinionType::TYPE_2)),
        /* Vehicle Speed VSO Sig */
        testing::Values(std::optional<std::vector<uint8_t>>(),
                        /* 0 */ std::optional<std::vector<uint8_t>>({0x00, 0x00}),
                        /* 10 */ std::optional<std::vector<uint8_t>>({0x00, 0x0A}),
                        /* 100 */ std::optional<std::vector<uint8_t>>({0x00, 0x64}),
                        /* 1000 */ std::optional<std::vector<uint8_t>>({0x03, 0xE8}),
                        /* 8190 */ std::optional<std::vector<uint8_t>>({0x1F, 0xFE}),
                        /* 8191 */ std::optional<std::vector<uint8_t>>({0x1F, 0xFF}),
                        /* 8192 */ std::optional<std::vector<uint8_t>>({0x20, 0x00}),
                        /* 65535 */ std::optional<std::vector<uint8_t>>({0xFF, 0xFF})),
        /* Steering Angle */
        testing::Values(
            /* 10000 */ std::optional<std::vector<uint8_t>>({0x27, 0x10})),
        /* Shift Lever Position */
        testing::Values(std::optional<uint8_t>(0x01)),
        /* Air Suspension Status */
        testing::Values(std::optional<uint8_t>(0x01)),
        /* PAM Tuning Set */
        testing::Values(std::optional<EPamTuningSet>(EPamTuningSet::BASE))),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523_TEST::ParamType>&
           info) { return test::getParamValueCombinationStr(info.index == 0, info.param); });

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_VehicleUpdate2_SteeringAngle,
    DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523_TEST,
    testing::Combine(
        /* Camera Type */
        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
        /* Steering Ratio Rack Pinion Type */
        testing::Values(
            std::optional<SteeringRatioRackPinionType>(SteeringRatioRackPinionType::TYPE_2)),
        /* Vehicle Speed VSO Sig */
        testing::Values(
            /* 100 */ std::optional<std::vector<uint8_t>>({0x00, 0x64})),
        /* Steering Angle */
        testing::Values(std::optional<std::vector<uint8_t>>(),
                        /* 0 */ std::optional<std::vector<uint8_t>>({0x00, 0x00}),
                        /* 10 */ std::optional<std::vector<uint8_t>>({0x00, 0x0A}),
                        /* 100 */ std::optional<std::vector<uint8_t>>({0x00, 0x64}),
                        /* 1000 */ std::optional<std::vector<uint8_t>>({0x03, 0xE8}),
                        /* 10000 */ std::optional<std::vector<uint8_t>>({0x27, 0x10}),
                        /* 14399 */ std::optional<std::vector<uint8_t>>({0x38, 0x3F}),
                        /* 14400 */ std::optional<std::vector<uint8_t>>({0x38, 0x40}),
                        /* 14401 */ std::optional<std::vector<uint8_t>>({0x38, 0x41}),
                        /* 65535 */ std::optional<std::vector<uint8_t>>({0xFF, 0xFF})),
        /* Shift Lever Position */
        testing::Values(std::optional<uint8_t>(0x01)),
        /* Air Suspension Status */
        testing::Values(std::optional<uint8_t>(0x01)),
        /* PAM Tuning Set */
        testing::Values(std::optional<EPamTuningSet>(EPamTuningSet::BASE))),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523_TEST::ParamType>&
           info) { return test::getParamValueCombinationStr(info.index == 0, info.param); });

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_VehicleUpdate2_ShiftLeverPosition,
    DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523_TEST,
    testing::Combine(
        /* Camera Type */
        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
        /* Steering Ratio Rack Pinion Type */
        testing::Values(
            std::optional<SteeringRatioRackPinionType>(SteeringRatioRackPinionType::TYPE_2)),
        /* Vehicle Speed VSO Sig */
        testing::Values(
            /* 100 */ std::optional<std::vector<uint8_t>>({0x00, 0x64})),
        /* Steering Angle */
        testing::Values(
            /* 10000 */ std::optional<std::vector<uint8_t>>({0x27, 0x10})),
        /* Shift Lever Position */
        testing::Values(std::optional<uint8_t>(),
                        std::optional<uint8_t>(0x00),
                        std::optional<uint8_t>(0x01),
                        std::optional<uint8_t>(0x02),
                        std::optional<uint8_t>(0x03),
                        std::optional<uint8_t>(0x04),
                        std::optional<uint8_t>(0x05),
                        std::optional<uint8_t>(0x06),
                        std::optional<uint8_t>(0x07),
                        std::optional<uint8_t>(0x08),
                        std::optional<uint8_t>(0x09),
                        std::optional<uint8_t>(0x0A),
                        std::optional<uint8_t>(0x0B),
                        std::optional<uint8_t>(0x0C),
                        std::optional<uint8_t>(0x0D),
                        std::optional<uint8_t>(0x0E),
                        std::optional<uint8_t>(0x0F),
                        std::optional<uint8_t>(0x10)),
        /* Air Suspension Status */
        testing::Values(std::optional<uint8_t>(0x01)),
        /* PAM Tuning Set */
        testing::Values(std::optional<EPamTuningSet>(EPamTuningSet::BASE))),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523_TEST::ParamType>&
           info) { return test::getParamValueCombinationStr(info.index == 0, info.param); });

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_VehicleUpdate2_AirSuspensionStatus,
    DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523_TEST,
    testing::Combine(
        /* Camera Type */
        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
        /* Steering Ratio Rack Pinion Type */
        testing::Values(
            std::optional<SteeringRatioRackPinionType>(SteeringRatioRackPinionType::TYPE_2)),
        /* Vehicle Speed VSO Sig */
        testing::Values(
            /* 100 */ std::optional<std::vector<uint8_t>>({0x00, 0x64})),
        /* Steering Angle */
        testing::Values(
            /* 10000 */ std::optional<std::vector<uint8_t>>({0x27, 0x10})),
        /* Shift Lever Position */
        testing::Values(std::optional<uint8_t>(0x03)),
        /* Air Suspension Status */
        testing::Values(std::optional<uint8_t>(),
                        std::optional<uint8_t>(0x00),
                        std::optional<uint8_t>(0x01),
                        std::optional<uint8_t>(0x02),
                        std::optional<uint8_t>(0x03),
                        std::optional<uint8_t>(0x04),
                        std::optional<uint8_t>(0x05),
                        std::optional<uint8_t>(0x06),
                        std::optional<uint8_t>(0x07),
                        std::optional<uint8_t>(0x08),
                        std::optional<uint8_t>(0x09),
                        std::optional<uint8_t>(0x0A),
                        std::optional<uint8_t>(0x0B),
                        std::optional<uint8_t>(0x0C),
                        std::optional<uint8_t>(0x0D),
                        std::optional<uint8_t>(0x0E),
                        std::optional<uint8_t>(0x0F),
                        std::optional<uint8_t>(0x10)),
        /* PAM Tuning Set */
        testing::Values(std::optional<EPamTuningSet>(EPamTuningSet::BASE))),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523_TEST::ParamType>&
           info) { return test::getParamValueCombinationStr(info.index == 0, info.param); });

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_VehicleUpdate2_PAMTuningSet,
    DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523_TEST,
    testing::Combine(
        /* Camera Type */
        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
        /* Steering Ratio Rack Pinion Type */
        testing::Values(
            std::optional<SteeringRatioRackPinionType>(SteeringRatioRackPinionType::TYPE_2)),
        /* Vehicle Speed VSO Sig */
        testing::Values(
            /* 100 */ std::optional<std::vector<uint8_t>>({0x00, 0x64})),
        /* Steering Angle */
        testing::Values(
            /* 10000 */ std::optional<std::vector<uint8_t>>({0x27, 0x10})),
        /* Shift Lever Position */
        testing::Values(std::optional<uint8_t>(0x03)),
        /* Air Suspension Status */
        testing::Values(std::optional<uint8_t>(0x01)),
        /* PAM Tuning Set */
        testing::Values(std::optional<EPamTuningSet>(),
                        std::optional<EPamTuningSet>(EPamTuningSet::NONE),
                        std::optional<EPamTuningSet>(EPamTuningSet::BASE),
                        std::optional<EPamTuningSet>(EPamTuningSet::REBEL),
                        std::optional<EPamTuningSet>(EPamTuningSet::TRX),
                        std::optional<EPamTuningSet>(EPamTuningSet::TUNGSTEN),
                        std::optional<EPamTuningSet>(EPamTuningSet::BIG_HORN_LONE_STAR),
                        std::optional<EPamTuningSet>(EPamTuningSet::REPB_BEV),
                        std::optional<EPamTuningSet>(EPamTuningSet::UNDEFINED))),
    [](const testing::TestParamInfo<
        DT25_DRVC_TRSC_RVCM_Send_vehicleUpdate_2_LVDS_message_to_RVCM_REF_29523_TEST::ParamType>&
           info) { return test::getParamValueCombinationStr(info.index == 0, info.param); });

}  // namespace com::mitsubishielectric::ahu::normalrvc
