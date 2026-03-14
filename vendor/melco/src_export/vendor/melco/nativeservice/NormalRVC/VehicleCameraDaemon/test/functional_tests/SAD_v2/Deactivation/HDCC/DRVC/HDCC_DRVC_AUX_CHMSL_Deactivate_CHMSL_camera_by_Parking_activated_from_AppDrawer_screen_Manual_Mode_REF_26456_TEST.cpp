/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Parking_activated_from_AppDrawer_screen_Manual_Mode_REF_26456.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Parking_activated_from_AppDrawer_screen_Manual_Mode_REF_26456_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
protected:
    void TearDown() override { mSequence.stopSequence(); }

    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Parking_activated_from_AppDrawer_screen_Manual_Mode_REF_26456
        mSequence;
};

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Parking_activated_from_AppDrawer_screen_Manual_Mode_REF_26456_TEST,
    AUX_PRESENT_CHMSL_PRESENT)
{
    mSequence.setUpCarline(GetParam());
    mSequence.setUpTransmission(ETransmissionEquipped::AUTOMATIC);

    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Parking_activated_from_AppDrawer_screen_Manual_Mode_REF_26456_TEST,
    AUX_ABSENT_CHMSL_PRESENT)
{
    mSequence.setUpCarline(GetParam());
    mSequence.setUpTransmission(ETransmissionEquipped::AUTOMATIC);

    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mSequence.setUpSequence();
    mSequence.startSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Parking_activated_from_AppDrawer_screen_Manual_Mode_REF_26456_TEST,
    ::testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
