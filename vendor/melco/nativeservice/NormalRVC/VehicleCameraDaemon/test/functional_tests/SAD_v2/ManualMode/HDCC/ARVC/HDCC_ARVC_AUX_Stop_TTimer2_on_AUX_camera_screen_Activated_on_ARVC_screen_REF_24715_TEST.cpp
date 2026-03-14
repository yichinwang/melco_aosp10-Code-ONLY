/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_AUX_Stop_TTimer2_on_AUX_camera_screen_Activated_on_ARVC_screen_REF_24715.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_ARVC_AUX_Stop_TTimer2_on_AUX_camera_screen_Activated_on_ARVC_screen_REF_24715_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
protected:
    HDCC_ARVC_AUX_Stop_TTimer2_on_AUX_camera_screen_Activated_on_ARVC_screen_REF_24715 mSequence;
};

TEST_P(HDCC_ARVC_AUX_Stop_TTimer2_on_AUX_camera_screen_Activated_on_ARVC_screen_REF_24715_TEST,
       test_timeout)
{
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_ARVC_AUX_Stop_TTimer2_on_AUX_camera_screen_Activated_on_ARVC_screen_REF_24715_TEST,
    ::testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
