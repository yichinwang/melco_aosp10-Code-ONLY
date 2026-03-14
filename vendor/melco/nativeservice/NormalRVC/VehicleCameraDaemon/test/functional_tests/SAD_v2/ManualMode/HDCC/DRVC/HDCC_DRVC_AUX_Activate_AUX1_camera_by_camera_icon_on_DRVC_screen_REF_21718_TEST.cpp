/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_AUX_Activate_AUX1_camera_by_camera_icon_on_DRVC_screen_REF_21718.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_DRVC_AUX_Activate_AUX1_camera_by_camera_icon_on_DRVC_screen_REF_21718_TEST
    : public TestWithParam<VehicleLineIdSR22> {
};

TEST_P(HDCC_DRVC_AUX_Activate_AUX1_camera_by_camera_icon_on_DRVC_screen_REF_21718_TEST,
       activateAuxCameraOnRVCscreenActivatedByIcon)
{
    HDCC_DRVC_AUX_Activate_AUX1_camera_by_camera_icon_on_DRVC_screen_REF_21718 mActivateAux(
        EMainCameraActivationType::BY_ICON);
    mActivateAux.setUpCarline(GetParam());
    mActivateAux.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateAux.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);

    mActivateAux.setUpSequence();
    mActivateAux.startSequence();

    mActivateAux.stopSequence();
}

TEST_P(HDCC_DRVC_AUX_Activate_AUX1_camera_by_camera_icon_on_DRVC_screen_REF_21718_TEST,
       activateAuxCameraOnRVCscreenActivatedByGearPosition)
{
    HDCC_DRVC_AUX_Activate_AUX1_camera_by_camera_icon_on_DRVC_screen_REF_21718 mActivateAux(
        EMainCameraActivationType::BY_GEARPOSITION);
    mActivateAux.setUpCarline(GetParam());
    mActivateAux.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateAux.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);

    mActivateAux.setUpSequence();
    mActivateAux.startSequence();

    mActivateAux.stopSequence();
}

TEST_P(HDCC_DRVC_AUX_Activate_AUX1_camera_by_camera_icon_on_DRVC_screen_REF_21718_TEST,
       activateAuxCameraOnRVCscreenActivatedByReverseGear)
{
    HDCC_DRVC_AUX_Activate_AUX1_camera_by_camera_icon_on_DRVC_screen_REF_21718 mActivateAux(
        EMainCameraActivationType::BY_REVERSEGEAR);
    mActivateAux.setUpCarline(GetParam());
    mActivateAux.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateAux.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);

    mActivateAux.setUpSequence();
    mActivateAux.startSequence();

    mActivateAux.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_AUX_Activate_AUX1_camera_by_camera_icon_on_DRVC_screen_REF_21718_TEST,
    Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
