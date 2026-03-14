/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_DRVC_AUX_AUX_Deactivate_AUX2_camera_screen_by_X_button_when_activated_from_AUX1_camera_screen_REF_21765.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_DRVC_AUX_AUX_Deactivate_AUX2_camera_screen_by_X_button_when_activated_from_AUX1_camera_screen_REF_21765_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
};

TEST_P(
    HDCC_DRVC_AUX_AUX_Deactivate_AUX2_camera_screen_by_X_button_when_activated_from_AUX1_camera_screen_REF_21765_TEST,
    test_BY_GEARPOSITION)
{
    HDCC_DRVC_AUX_AUX_Deactivate_AUX2_camera_screen_by_X_button_when_activated_from_AUX1_camera_screen_REF_21765
        mSequence(EMainCameraActivationType::BY_GEARPOSITION);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);

    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(
    HDCC_DRVC_AUX_AUX_Deactivate_AUX2_camera_screen_by_X_button_when_activated_from_AUX1_camera_screen_REF_21765_TEST,
    test_BY_REVERSEGEAR)
{
    HDCC_DRVC_AUX_AUX_Deactivate_AUX2_camera_screen_by_X_button_when_activated_from_AUX1_camera_screen_REF_21765
        mSequence(EMainCameraActivationType::BY_REVERSEGEAR);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);

    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_AUX_AUX_Deactivate_AUX2_camera_screen_by_X_button_when_activated_from_AUX1_camera_screen_REF_21765_TEST,
    ::testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
