/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_AUX_CHMSL_Switch_to_DRVC_camera_image_by_ReverseGear_from_CHMSL_camera_image_Activated_from_RVC_screen_REF_24426.h"

using namespace ::testing;
using ::android::binder::Status;
namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_DRVC_AUX_CHMSL_Switch_to_DRVC_camera_image_by_ReverseGear_from_CHMSL_camera_image_Activated_from_RVC_screen_REF_24426_TEST
    : public TestWithParam<VehicleLineIdSR22> {
protected:
    void TearDown() override
    {
        mDeactivateCHMSLCamera.stopSequence();
    }

    HDCC_DRVC_AUX_CHMSL_Switch_to_DRVC_camera_image_by_ReverseGear_from_CHMSL_camera_image_Activated_from_RVC_screen_REF_24426
        mDeactivateCHMSLCamera;
};

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Switch_to_DRVC_camera_image_by_ReverseGear_from_CHMSL_camera_image_Activated_from_RVC_screen_REF_24426_TEST,
    Activated_from_RVC_screen)
{
    mDeactivateCHMSLCamera.setUpCarline(GetParam());
    mDeactivateCHMSLCamera.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDeactivateCHMSLCamera.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDeactivateCHMSLCamera.setUpTransmission(ETransmissionEquipped::MANUAL);

    mDeactivateCHMSLCamera.setUpSequence();
    mDeactivateCHMSLCamera.startSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_AUX_CHMSL_Switch_to_DRVC_camera_image_by_ReverseGear_from_CHMSL_camera_image_Activated_from_RVC_screen_REF_24426_TEST,
    Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
