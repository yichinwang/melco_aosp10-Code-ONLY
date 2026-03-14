/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_CHMSL_Switch_to_RVC_camera_image_by_pressing_soft_button_on_CHMSL_camera_image_Activated_from_RVC_screen_Automatic_Mode_REF_24361.h"

using namespace ::testing;
using ::android::binder::Status;
namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_ARVC_CHMSL_Switch_to_RVC_camera_image_by_pressing_soft_button_on_CHMSL_camera_image_Activated_from_RVC_screen_Automatic_Mode_REF_24361_TEST
    : public TestWithParam<VehicleLineIdSR22> {
};

TEST_P(
    HDCC_ARVC_CHMSL_Switch_to_RVC_camera_image_by_pressing_soft_button_on_CHMSL_camera_image_Activated_from_RVC_screen_Automatic_Mode_REF_24361_TEST,
    RVC_screen_activate_BY_GEARPOSITION)
{
    HDCC_ARVC_CHMSL_Switch_to_RVC_camera_image_by_pressing_soft_button_on_CHMSL_camera_image_Activated_from_RVC_screen_Automatic_Mode_REF_24361
        mDeactivateCHMSLCamera(EMainCameraActivationType::BY_GEARPOSITION);

    mDeactivateCHMSLCamera.setUpCarline(GetParam());
    mDeactivateCHMSLCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDeactivateCHMSLCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mDeactivateCHMSLCamera.setUpTransmission(ETransmissionEquipped::AUTOMATIC);

    mDeactivateCHMSLCamera.setUpSequence();
    mDeactivateCHMSLCamera.startSequence();

    mDeactivateCHMSLCamera.stopSequence();
}

TEST_P(
    HDCC_ARVC_CHMSL_Switch_to_RVC_camera_image_by_pressing_soft_button_on_CHMSL_camera_image_Activated_from_RVC_screen_Automatic_Mode_REF_24361_TEST,
    RVC_screen_activate_BY_REVERSEGEAR)
{
    HDCC_ARVC_CHMSL_Switch_to_RVC_camera_image_by_pressing_soft_button_on_CHMSL_camera_image_Activated_from_RVC_screen_Automatic_Mode_REF_24361
        mDeactivateCHMSLCamera(EMainCameraActivationType::BY_REVERSEGEAR);

    mDeactivateCHMSLCamera.setUpCarline(GetParam());
    mDeactivateCHMSLCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDeactivateCHMSLCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mDeactivateCHMSLCamera.setUpTransmission(ETransmissionEquipped::MANUAL);

    mDeactivateCHMSLCamera.setUpSequence();
    mDeactivateCHMSLCamera.startSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_ARVC_CHMSL_Switch_to_RVC_camera_image_by_pressing_soft_button_on_CHMSL_camera_image_Activated_from_RVC_screen_Automatic_Mode_REF_24361_TEST,
    Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc