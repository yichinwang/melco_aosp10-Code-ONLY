/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_AUX_CHMSL_Deactivate_AUX1_camera_screen_by_X_button_when_activated_from_CHMSL_camera_screen_REF_21767.h"

using namespace ::testing;

namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_DRVC_AUX_CHMSL_Deactivate_AUX1_camera_screen_by_X_button_when_activated_from_CHMSL_camera_screen_REF_21767_TEST
    : public TestWithParam<VehicleLineIdSR22> {
};

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Deactivate_AUX1_camera_screen_by_X_button_when_activated_from_CHMSL_camera_screen_REF_21767_TEST,
    activateAuxCameraOnRVCscreenActivatedByIcon)
{
    HDCC_DRVC_AUX_CHMSL_Deactivate_AUX1_camera_screen_by_X_button_when_activated_from_CHMSL_camera_screen_REF_21767
        mActivateAux(EMainCameraActivationType::BY_ICON);
    mActivateAux.setUpCarline(GetParam());
    mActivateAux.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateAux.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateAux.setUpSequence();
    mActivateAux.startSequence();

    mActivateAux.stopSequence();
}

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Deactivate_AUX1_camera_screen_by_X_button_when_activated_from_CHMSL_camera_screen_REF_21767_TEST,
    activateAuxCameraOnRVCscreenActivatedByGearPosition)
{
    HDCC_DRVC_AUX_CHMSL_Deactivate_AUX1_camera_screen_by_X_button_when_activated_from_CHMSL_camera_screen_REF_21767
        mActivateAux(EMainCameraActivationType::BY_GEARPOSITION);
    mActivateAux.setUpCarline(GetParam());
    mActivateAux.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateAux.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateAux.setUpSequence();
    mActivateAux.startSequence();

    mActivateAux.stopSequence();
}

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Deactivate_AUX1_camera_screen_by_X_button_when_activated_from_CHMSL_camera_screen_REF_21767_TEST,
    activateAuxCameraOnRVCscreenActivatedByReverseGear)
{
    HDCC_DRVC_AUX_CHMSL_Deactivate_AUX1_camera_screen_by_X_button_when_activated_from_CHMSL_camera_screen_REF_21767
        mActivateAux(EMainCameraActivationType::BY_REVERSEGEAR);
    mActivateAux.setUpCarline(GetParam());
    mActivateAux.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateAux.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateAux.setUpSequence();
    mActivateAux.startSequence();

    mActivateAux.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_AUX_CHMSL_Deactivate_AUX1_camera_screen_by_X_button_when_activated_from_CHMSL_camera_screen_REF_21767_TEST,
    Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
