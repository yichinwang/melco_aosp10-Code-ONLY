/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Parking_Auto_Mode_REF_26455.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Parking_Auto_Mode_REF_26455_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
protected:
    void TearDown() override { mSequence.stopSequence(); }

    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Parking_Auto_Mode_REF_26455 mSequence;
};

TEST_P(HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Parking_Auto_Mode_REF_26455_TEST,
       AUX_PRESENT_CHMSL_PRESENT)
{
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Parking_Auto_Mode_REF_26455_TEST,
       AUX_ABSENT_CHMSL_PRESENT)
{
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mSequence.setUpSequence();
    mSequence.startSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_AUX_CHMSL_Deactivate_CHMSL_camera_by_Parking_Auto_Mode_REF_26455_TEST,
    ::testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
