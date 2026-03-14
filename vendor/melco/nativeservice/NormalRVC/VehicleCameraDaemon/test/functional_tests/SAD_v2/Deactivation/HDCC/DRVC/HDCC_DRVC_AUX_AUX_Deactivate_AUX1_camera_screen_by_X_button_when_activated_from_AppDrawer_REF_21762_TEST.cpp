/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_DRVC_AUX_AUX_Deactivate_AUX1_camera_screen_by_X_button_when_activated_from_AppDrawer_REF_21762.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_DRVC_AUX_AUX_Deactivate_AUX1_camera_screen_by_X_button_when_activated_from_AppDrawer_REF_21762_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
protected:
    void TearDown() override { mSequence.stopSequence(); }

    HDCC_DRVC_AUX_AUX_Deactivate_AUX1_camera_screen_by_X_button_when_activated_from_AppDrawer_REF_21762
        mSequence;
};

TEST_P(
    HDCC_DRVC_AUX_AUX_Deactivate_AUX1_camera_screen_by_X_button_when_activated_from_AppDrawer_REF_21762_TEST,
    test)
{
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setUpSequence();
    mSequence.startSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_AUX_AUX_Deactivate_AUX1_camera_screen_by_X_button_when_activated_from_AppDrawer_REF_21762_TEST,
    ::testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
