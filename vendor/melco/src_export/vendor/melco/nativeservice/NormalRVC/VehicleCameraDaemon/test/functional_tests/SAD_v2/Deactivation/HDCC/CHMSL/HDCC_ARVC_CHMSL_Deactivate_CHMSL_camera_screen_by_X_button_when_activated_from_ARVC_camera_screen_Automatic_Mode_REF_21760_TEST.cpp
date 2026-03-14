/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SAD_v2/Deactivation/HDCC/CHMSL/HDCC_ARVC_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_when_activated_from_ARVC_camera_screen_Automatic_Mode_REF_21760.h"

#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_ARVC_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_when_activated_from_ARVC_camera_screen_Automatic_Mode_REF_21760_TEST
    : public TestWithParam<VehicleLineIdSR22> {
};

TEST_P(
    HDCC_ARVC_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_when_activated_from_ARVC_camera_screen_Automatic_Mode_REF_21760_TEST,
    byGearPosition)
{
    HDCC_ARVC_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_when_activated_from_ARVC_camera_screen_Automatic_Mode_REF_21760
        mDeactivateCHMSLCamera(EMainCameraActivationType::BY_GEARPOSITION);
    mDeactivateCHMSLCamera.setUpCarline(GetParam());
    mDeactivateCHMSLCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDeactivateCHMSLCamera.setUpSequence();
    mDeactivateCHMSLCamera.startSequence();

    mDeactivateCHMSLCamera.stopSequence();
}

TEST_P(
    HDCC_ARVC_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_when_activated_from_ARVC_camera_screen_Automatic_Mode_REF_21760_TEST,
    byReverseGear)
{
    HDCC_ARVC_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_when_activated_from_ARVC_camera_screen_Automatic_Mode_REF_21760
        mDeactivateCHMSLCamera(EMainCameraActivationType::BY_REVERSEGEAR);
    mDeactivateCHMSLCamera.setUpCarline(GetParam());
    mDeactivateCHMSLCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDeactivateCHMSLCamera.setUpSequence();
    mDeactivateCHMSLCamera.startSequence();

    mDeactivateCHMSLCamera.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_ARVC_CHMSL_Deactivate_CHMSL_camera_screen_by_X_button_when_activated_from_ARVC_camera_screen_Automatic_Mode_REF_21760_TEST,
    Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
