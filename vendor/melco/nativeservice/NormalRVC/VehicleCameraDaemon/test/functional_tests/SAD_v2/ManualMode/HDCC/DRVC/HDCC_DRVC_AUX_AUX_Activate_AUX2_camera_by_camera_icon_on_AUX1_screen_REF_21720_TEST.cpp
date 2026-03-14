/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_AUX_AUX_Activate_AUX2_camera_by_camera_icon_on_AUX1_screen_REF_21720.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_DRVC_AUX_AUX_Activate_AUX2_camera_by_camera_icon_on_AUX1_screen_REF_21720_TEST
    : public TestWithParam<VehicleLineIdSR22> {
};

TEST_P(HDCC_DRVC_AUX_AUX_Activate_AUX2_camera_by_camera_icon_on_AUX1_screen_REF_21720_TEST,
       activateAuxCameraOnRVCscreenActivatedByIcon)
{
    HDCC_DRVC_AUX_AUX_Activate_AUX2_camera_by_camera_icon_on_AUX1_screen_REF_21720 mSequence(
        EMainCameraActivationType::BY_ICON);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);

    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(HDCC_DRVC_AUX_AUX_Activate_AUX2_camera_by_camera_icon_on_AUX1_screen_REF_21720_TEST,
       activateAuxCameraOnRVCscreenActivatedByGearPosition)
{
    HDCC_DRVC_AUX_AUX_Activate_AUX2_camera_by_camera_icon_on_AUX1_screen_REF_21720 mSequence(
        EMainCameraActivationType::BY_GEARPOSITION);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);

    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(HDCC_DRVC_AUX_AUX_Activate_AUX2_camera_by_camera_icon_on_AUX1_screen_REF_21720_TEST,
       activateAuxCameraOnRVCscreenActivatedByReverseGear)
{
    HDCC_DRVC_AUX_AUX_Activate_AUX2_camera_by_camera_icon_on_AUX1_screen_REF_21720 mSequence(
        EMainCameraActivationType::BY_REVERSEGEAR);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);

    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_AUX_AUX_Activate_AUX2_camera_by_camera_icon_on_AUX1_screen_REF_21720_TEST,
    Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
