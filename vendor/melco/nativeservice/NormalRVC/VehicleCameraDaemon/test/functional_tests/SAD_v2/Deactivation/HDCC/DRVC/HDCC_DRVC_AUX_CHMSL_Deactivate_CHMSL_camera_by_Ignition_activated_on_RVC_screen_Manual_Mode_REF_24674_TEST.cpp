/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Ignition_activated_on_RVC_screen_Manual_Mode_REF_24674_TEST_H_
#define com_mitsubishielectric_ahu_normalrvc_HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Ignition_activated_on_RVC_screen_Manual_Mode_REF_24674_TEST_H_

#include "HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Ignition_activated_on_RVC_screen_Manual_Mode_REF_24674.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Ignition_activated_on_RVC_screen_Manual_Mode_REF_24674_TEST
    : public ::testing::TestWithParam<EIgnitionSR22> {
protected:
    void TearDown() override { mDeactivateCHMSLSubCamera.stopSequence(); }

    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Ignition_activated_on_RVC_screen_Manual_Mode_REF_24674
        mDeactivateCHMSLSubCamera;
};

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Ignition_activated_on_RVC_screen_Manual_Mode_REF_24674_TEST,
    VL_DJ_AUX_CHMSL)
{
    mDeactivateCHMSLSubCamera.setUpCarline(VehicleLineIdSR22::VL_DJ);
    mDeactivateCHMSLSubCamera.setUpIgnitionStatus(GetParam());

    mDeactivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDeactivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mDeactivateCHMSLSubCamera.setUpSequence();
    mDeactivateCHMSLSubCamera.startSequence();

    mDeactivateCHMSLSubCamera.stopSequence();
}

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Ignition_activated_on_RVC_screen_Manual_Mode_REF_24674_TEST,
    VL_D2_AUX_CHMSL)
{
    mDeactivateCHMSLSubCamera.setUpCarline(VehicleLineIdSR22::VL_D2);
    mDeactivateCHMSLSubCamera.setUpIgnitionStatus(GetParam());

    mDeactivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDeactivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mDeactivateCHMSLSubCamera.setUpSequence();
    mDeactivateCHMSLSubCamera.startSequence();

    mDeactivateCHMSLSubCamera.stopSequence();
}

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Ignition_activated_on_RVC_screen_Manual_Mode_REF_24674_TEST,
    VL_DJ_NONE_CHMSL)
{
    mDeactivateCHMSLSubCamera.setUpCarline(VehicleLineIdSR22::VL_DJ);
    mDeactivateCHMSLSubCamera.setUpIgnitionStatus(GetParam());

    mDeactivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mDeactivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mDeactivateCHMSLSubCamera.setUpSequence();
    mDeactivateCHMSLSubCamera.startSequence();

    mDeactivateCHMSLSubCamera.stopSequence();
}

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Ignition_activated_on_RVC_screen_Manual_Mode_REF_24674_TEST,
    VL_D2_NONE_CHMSL)
{
    mDeactivateCHMSLSubCamera.setUpCarline(VehicleLineIdSR22::VL_D2);
    mDeactivateCHMSLSubCamera.setUpIgnitionStatus(GetParam());

    mDeactivateCHMSLSubCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mDeactivateCHMSLSubCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mDeactivateCHMSLSubCamera.setUpSequence();
    mDeactivateCHMSLSubCamera.startSequence();

    mDeactivateCHMSLSubCamera.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Ignition_activated_on_RVC_screen_Manual_Mode_REF_24674_TEST,
    ::testing::Values(EIgnitionSR22::IGN_LK,
                      EIgnitionSR22::OFF_ACC,
                      EIgnitionSR22::SNA,
                      EIgnitionSR22::START));

}  // namespace com::mitsubishielectric::ahu::normalrvc

#endif  // com_mitsubishielectric_ahu_normalrvc_HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Ignition_activated_on_RVC_screen_Manual_Mode_REF_24674_TEST_H
