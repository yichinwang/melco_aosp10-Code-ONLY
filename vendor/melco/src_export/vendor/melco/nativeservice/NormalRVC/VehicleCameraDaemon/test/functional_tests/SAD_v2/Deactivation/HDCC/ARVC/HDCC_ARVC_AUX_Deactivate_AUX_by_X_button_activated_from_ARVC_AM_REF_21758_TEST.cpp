/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCC_ARVC_AUX_Deactivate_AUX_by_X_button_activated_from_ARVC_AM_REF_21758.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_ARVC_AUX_Deactivate_AUX_by_X_button_activated_from_ARVC_AM_REF_21758_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
};

TEST_P(HDCC_ARVC_AUX_Deactivate_AUX_by_X_button_activated_from_ARVC_AM_REF_21758_TEST,
       test_BY_GEARPOSITION)
{
    HDCC_ARVC_AUX_Deactivate_AUX_by_X_button_activated_from_ARVC_AM_REF_21758 mSequence(
        EMainCameraActivationType::BY_GEARPOSITION);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(HDCC_ARVC_AUX_Deactivate_AUX_by_X_button_activated_from_ARVC_AM_REF_21758_TEST,
       test_BY_REVERSEGEAR)
{
    HDCC_ARVC_AUX_Deactivate_AUX_by_X_button_activated_from_ARVC_AM_REF_21758 mSequence(
        EMainCameraActivationType::BY_REVERSEGEAR);
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    HDCCCarlines,
    HDCC_ARVC_AUX_Deactivate_AUX_by_X_button_activated_from_ARVC_AM_REF_21758_TEST,
    ::testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
