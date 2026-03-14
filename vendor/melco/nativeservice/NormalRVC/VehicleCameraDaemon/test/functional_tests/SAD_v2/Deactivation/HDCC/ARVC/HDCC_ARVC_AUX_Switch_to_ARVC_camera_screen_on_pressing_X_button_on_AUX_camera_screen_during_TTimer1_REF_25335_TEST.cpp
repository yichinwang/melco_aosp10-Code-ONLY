/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_AUX_Switch_to_ARVC_camera_screen_on_pressing_X_button_on_AUX_camera_screen_during_TTimer1_REF_25335.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_ARVC_AUX_Switch_to_ARVC_camera_screen_on_pressing_X_button_on_AUX_camera_screen_during_TTimer1_REF_25335_TEST
    : public TestWithParam<VehicleLineIdSR22> {
};

TEST_P(
    HDCC_ARVC_AUX_Switch_to_ARVC_camera_screen_on_pressing_X_button_on_AUX_camera_screen_during_TTimer1_REF_25335_TEST,
    activateeAuxCameraOnRVCscreenActivatedByGearPosition)
{
    HDCC_ARVC_AUX_Switch_to_ARVC_camera_screen_on_pressing_X_button_on_AUX_camera_screen_during_TTimer1_REF_25335
        mActivateAux(EMainCameraActivationType::BY_GEARPOSITION);
    mActivateAux.setUpCarline(GetParam());
    mActivateAux.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateAux.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mActivateAux.setUpSequence();
    mActivateAux.startSequence();

    mActivateAux.stopSequence();
}

TEST_P(
    HDCC_ARVC_AUX_Switch_to_ARVC_camera_screen_on_pressing_X_button_on_AUX_camera_screen_during_TTimer1_REF_25335_TEST,
    activateAuxCameraOnRVCscreenActivatedByReverseGear)
{
    HDCC_ARVC_AUX_Switch_to_ARVC_camera_screen_on_pressing_X_button_on_AUX_camera_screen_during_TTimer1_REF_25335
        mActivateAux(EMainCameraActivationType::BY_REVERSEGEAR);
    mActivateAux.setUpCarline(GetParam());
    mActivateAux.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mActivateAux.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mActivateAux.setUpSequence();
    mActivateAux.startSequence();

    mActivateAux.mNCDCreator.cleanUpNCD();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_ARVC_AUX_Switch_to_ARVC_camera_screen_on_pressing_X_button_on_AUX_camera_screen_during_TTimer1_REF_25335_TEST,
    Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
