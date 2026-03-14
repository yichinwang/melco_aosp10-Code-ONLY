/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_CHMSL_Activate_CHMSL_camera_by_camera_icon_on_RVC_camera_screen_REF_22793.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_ARVC_CHMSL_Activate_CHMSL_camera_by_camera_icon_on_RVC_camera_screen_REF_22793_TEST
    : public TestWithParam<VehicleLineIdSR22> {
};

TEST_P(HDCC_ARVC_CHMSL_Activate_CHMSL_camera_by_camera_icon_on_RVC_camera_screen_REF_22793_TEST,
       byGearPosition)
{
    HDCC_ARVC_CHMSL_Activate_CHMSL_camera_by_camera_icon_on_RVC_camera_screen_REF_22793
        mActivateCHMSL(EMainCameraActivationType::BY_GEARPOSITION);
    mActivateCHMSL.setUpCarline(GetParam());
    mActivateCHMSL.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSL.setUpSequence();
    mActivateCHMSL.startSequence();

    mActivateCHMSL.stopSequence();
}

TEST_P(HDCC_ARVC_CHMSL_Activate_CHMSL_camera_by_camera_icon_on_RVC_camera_screen_REF_22793_TEST,
       byReverseGear)
{
    HDCC_ARVC_CHMSL_Activate_CHMSL_camera_by_camera_icon_on_RVC_camera_screen_REF_22793
        mActivateCHMSL(EMainCameraActivationType::BY_REVERSEGEAR);
    mActivateCHMSL.setUpCarline(GetParam());
    mActivateCHMSL.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateCHMSL.setUpSequence();
    mActivateCHMSL.startSequence();

    mActivateCHMSL.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_ARVC_CHMSL_Activate_CHMSL_camera_by_camera_icon_on_RVC_camera_screen_REF_22793_TEST,
    Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc