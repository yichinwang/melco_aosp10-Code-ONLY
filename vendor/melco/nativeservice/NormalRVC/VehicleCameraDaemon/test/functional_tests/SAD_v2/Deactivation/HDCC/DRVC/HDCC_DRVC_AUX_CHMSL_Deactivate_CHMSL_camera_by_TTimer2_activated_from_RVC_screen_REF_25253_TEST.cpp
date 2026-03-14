/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer2_activated_from_RVC_screen_REF_25253_TEST_H_
#define com_mitsubishielectric_ahu_normalrvc_HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer2_activated_from_RVC_screen_REF_25253_TEST_H_

#include "HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer2_activated_from_RVC_screen_REF_25253.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer2_activated_from_RVC_screen_REF_25253_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
};

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer2_activated_from_RVC_screen_REF_25253_TEST,
    AUX_CHMSL)
{
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer2_activated_from_RVC_screen_REF_25253
        mActivateCHMSLSubCamera;

    mActivateCHMSLSubCamera.setUpCarline(GetParam());
    mActivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mActivateCHMSLSubCamera.setUpSequence();
    mActivateCHMSLSubCamera.startSequence();

    mActivateCHMSLSubCamera.stopSequence();
}

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer2_activated_from_RVC_screen_REF_25253_TEST,
    NONE_CHMSL)
{
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer2_activated_from_RVC_screen_REF_25253
        mActivateCHMSLSubCamera;

    mActivateCHMSLSubCamera.setUpCarline(GetParam());
    mActivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mActivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mActivateCHMSLSubCamera.setUpSequence();
    mActivateCHMSLSubCamera.startSequence();

    mActivateCHMSLSubCamera.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer2_activated_from_RVC_screen_REF_25253_TEST,
    ::testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc

#endif  // com_mitsubishielectric_ahu_normalrvc_HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_TTimer2_activated_from_RVC_screen_REF_25253_TEST_H
