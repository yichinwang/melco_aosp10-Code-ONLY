/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_CHMSL_Switch_to_RVC_camera_image_by_pressing_soft_button_on_CHMSL_camera_image_Activated_from_RVC_screen_Manual_Mode_REF_24352.h"

using namespace ::testing;
using ::android::binder::Status;
namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_ARVC_CHMSL_Switch_to_RVC_camera_image_by_pressing_soft_button_on_CHMSL_camera_image_Activated_from_RVC_screen_Manual_Mode_REF_24352_TEST
    : public TestWithParam<VehicleLineIdSR22> {
};

TEST_P(
    HDCC_ARVC_CHMSL_Switch_to_RVC_camera_image_by_pressing_soft_button_on_CHMSL_camera_image_Activated_from_RVC_screen_Manual_Mode_REF_24352_TEST,
    Activated_from_RVC_screen)
{
    HDCC_ARVC_CHMSL_Switch_to_RVC_camera_image_by_pressing_soft_button_on_CHMSL_camera_image_Activated_from_RVC_screen_Manual_Mode_REF_24352
        mDeactivateCHMSLCamera;

    mDeactivateCHMSLCamera.setUpCarline(GetParam());
    mDeactivateCHMSLCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDeactivateCHMSLCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mDeactivateCHMSLCamera.setUpTransmission(ETransmissionEquipped::AUTOMATIC);

    mDeactivateCHMSLCamera.setUpSequence();
    mDeactivateCHMSLCamera.startSequence();

    mDeactivateCHMSLCamera.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_ARVC_CHMSL_Switch_to_RVC_camera_image_by_pressing_soft_button_on_CHMSL_camera_image_Activated_from_RVC_screen_Manual_Mode_REF_24352_TEST,
    Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc