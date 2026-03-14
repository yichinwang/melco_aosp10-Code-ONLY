/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
};

TEST_P(
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230_TEST,
    deactivate_by_ReverseGear_NOT_INSERTED)
{
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230
        mSequence(EMainCameraActivationType::BY_REVERSEGEAR);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setSubCameraDeactivationType(ESubCameraDeactivationType::BY_REVERSEGEAR);
    mSequence.setReverseGearStatus(EReverseGearStatus::NOT_INSERTED);
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230_TEST,
    deactivate_by_ReverseGear_SNA)
{
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230
        mSequence(EMainCameraActivationType::BY_REVERSEGEAR);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setSubCameraDeactivationType(ESubCameraDeactivationType::BY_REVERSEGEAR);
    mSequence.setReverseGearStatus(EReverseGearStatus::SNA);
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230_TEST,
    deactivate_by_ReverseGear_NOT_USED)
{
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230
        mSequence(EMainCameraActivationType::BY_REVERSEGEAR);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setSubCameraDeactivationType(ESubCameraDeactivationType::BY_REVERSEGEAR);
    mSequence.setReverseGearStatus(EReverseGearStatus::NOT_USED);
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230_TEST,
    deactivate_by_GearPosition_PARK)
{
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230
        mSequence(EMainCameraActivationType::BY_GEARPOSITION);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setSubCameraDeactivationType(ESubCameraDeactivationType::BY_PARKING);
    mSequence.setShiftLeverPositionStatus(EShiftLeverPositionSR22::PARK);
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230_TEST,
    deactivate_by_GearPosition_DRIVE)
{
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230
        mSequence(EMainCameraActivationType::BY_GEARPOSITION);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setSubCameraDeactivationType(ESubCameraDeactivationType::BY_GEARPOSITION);
    mSequence.setShiftLeverPositionStatus(EShiftLeverPositionSR22::DRIVE);
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230_TEST,
    deactivate_by_GearPosition_NEUTRAL)
{
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230
        mSequence(EMainCameraActivationType::BY_GEARPOSITION);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setSubCameraDeactivationType(ESubCameraDeactivationType::BY_GEARPOSITION);
    mSequence.setShiftLeverPositionStatus(EShiftLeverPositionSR22::NEUTRAL);
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230_TEST,
    deactivate_by_GearPosition_NOT_R)
{
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230
        mSequence(EMainCameraActivationType::BY_GEARPOSITION);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setSubCameraDeactivationType(ESubCameraDeactivationType::BY_GEARPOSITION);
    mSequence.setShiftLeverPositionStatus(EShiftLeverPositionSR22::NOT_R);
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230_TEST,
    deactivate_by_GearPosition_SNA)
{
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230
        mSequence(EMainCameraActivationType::BY_GEARPOSITION);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setSubCameraDeactivationType(ESubCameraDeactivationType::BY_GEARPOSITION);
    mSequence.setShiftLeverPositionStatus(EShiftLeverPositionSR22::SNA);
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_GearPosition_ReverseGear_Parking_Auto_Mode_REF_23230_TEST,
    ::testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
