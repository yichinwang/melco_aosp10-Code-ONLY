/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_during_TTimer1_REF_26602.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_during_TTimer1_REF_26602_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
};

TEST_P(HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_during_TTimer1_REF_26602_TEST,
       ACTIVATED_DRVC_BY_GEARPOSITON_AUX_PRESENT_CHMSL_PRESENT)
{
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_during_TTimer1_REF_26602
        mSequence(EMainCameraActivationType::BY_GEARPOSITION);

    mSequence.setUpCarline(GetParam());
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);

    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_during_TTimer1_REF_26602_TEST,
       ACTIVATED_DRVC_BY_GEARPOSITON_AUX_ABSENT_CHMSL_PRESENT)
{
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_during_TTimer1_REF_26602
        mSequence(EMainCameraActivationType::BY_GEARPOSITION);

    mSequence.setUpCarline(GetParam());
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);

    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_during_TTimer1_REF_26602_TEST,
       ACTIVATED_DRVC_BY_REVERSEGEAR_AUX_PRESENT_CHMSL_PRESENT)
{
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_during_TTimer1_REF_26602
        mSequence(EMainCameraActivationType::BY_REVERSEGEAR);

    mSequence.setUpCarline(GetParam());
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);

    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_during_TTimer1_REF_26602_TEST,
       ACTIVATED_DRVC_BY_REVERSEGEAR_AUX_ABSENT_CHMSL_PRESENT)
{
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_during_TTimer1_REF_26602
        mSequence(EMainCameraActivationType::BY_REVERSEGEAR);

    mSequence.setUpCarline(GetParam());
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);

    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_during_TTimer1_REF_26602_TEST,
    ::testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
