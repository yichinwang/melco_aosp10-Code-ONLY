/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_ARVC_AUX_Deactivate_camera_image_by_Ignition_on_AUX_screen_activated_from_RVC_screen_Manual_Mode_REF_23404.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_ARVC_AUX_Deactivate_camera_image_by_Ignition_on_AUX_screen_activated_from_RVC_screen_Manual_Mode_REF_23404_TEST
    : public ::testing::TestWithParam<EIgnitionSR22> {
};

TEST_P(
    HDCC_ARVC_AUX_Deactivate_camera_image_by_Ignition_on_AUX_screen_activated_from_RVC_screen_Manual_Mode_REF_23404_TEST,
    test_BY_ICON)
{
    HDCC_ARVC_AUX_Deactivate_camera_image_by_Ignition_on_AUX_screen_activated_from_RVC_screen_Manual_Mode_REF_23404
        mSequence(EMainCameraActivationType::BY_ICON);
    mSequence.setIgnitionStatus(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_ARVC_AUX_Deactivate_camera_image_by_Ignition_on_AUX_screen_activated_from_RVC_screen_Manual_Mode_REF_23404_TEST,
    ::testing::Values(EIgnitionSR22::IGN_LK,
                      EIgnitionSR22::OFF_ACC,
                      EIgnitionSR22::SNA,
                      EIgnitionSR22::START));

}  // namespace com::mitsubishielectric::ahu::normalrvc
