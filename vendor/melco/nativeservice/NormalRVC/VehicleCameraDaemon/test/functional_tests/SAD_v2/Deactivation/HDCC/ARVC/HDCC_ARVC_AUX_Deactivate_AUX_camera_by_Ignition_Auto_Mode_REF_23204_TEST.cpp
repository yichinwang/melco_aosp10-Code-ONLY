/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_ARVC_AUX_Deactivate_AUX_camera_by_Ignition_Auto_Mode_REF_23204.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_ARVC_AUX_Deactivate_AUX_camera_by_Ignition_Auto_Mode_REF_23204_TEST
    : public ::testing::TestWithParam<EIgnitionSR22> {
};

TEST_P(HDCC_ARVC_AUX_Deactivate_AUX_camera_by_Ignition_Auto_Mode_REF_23204_TEST,
       test_BY_GEARPOSITION)
{
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_Ignition_Auto_Mode_REF_23204 mSequence(
        EMainCameraActivationType::BY_GEARPOSITION);
    mSequence.setIgnitionStatus(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(HDCC_ARVC_AUX_Deactivate_AUX_camera_by_Ignition_Auto_Mode_REF_23204_TEST,
       test_BY_REVERSEGEAR)
{
    HDCC_ARVC_AUX_Deactivate_AUX_camera_by_Ignition_Auto_Mode_REF_23204 mSequence(
        EMainCameraActivationType::BY_REVERSEGEAR);
    mSequence.setIgnitionStatus(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(OptionalCameras,
                         HDCC_ARVC_AUX_Deactivate_AUX_camera_by_Ignition_Auto_Mode_REF_23204_TEST,
                         ::testing::Values(EIgnitionSR22::IGN_LK,
                                           EIgnitionSR22::OFF_ACC,
                                           EIgnitionSR22::SNA,
                                           EIgnitionSR22::START));

}  // namespace com::mitsubishielectric::ahu::normalrvc
