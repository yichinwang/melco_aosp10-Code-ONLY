/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_AUX_CHMSL_Stop_TTimer2_on_CHMSL_camera_screen_activated_on_DRVC_screen_REF_25255.h"

using namespace ::testing;

namespace com::mitsubishielectric::ahu::normalrvc {

class
    HDCC_DRVC_AUX_CHMSL_Stop_TTimer2_on_CHMSL_camera_screen_activated_on_DRVC_screen_REF_25255_TEST
    : public TestWithParam<VehicleLineIdSR22> {
public:
    void TearDown() override { mSequence.stopSequence(); }

protected:
    HDCC_DRVC_AUX_CHMSL_Stop_TTimer2_on_CHMSL_camera_screen_activated_on_DRVC_screen_REF_25255
        mSequence;
};

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Stop_TTimer2_on_CHMSL_camera_screen_activated_on_DRVC_screen_REF_25255_TEST,
    test)
{
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_P(
    HDCC_DRVC_AUX_CHMSL_Stop_TTimer2_on_CHMSL_camera_screen_activated_on_DRVC_screen_REF_25255_TEST,
    test_with_AUX)
{
    mSequence.setUpCarline(GetParam());
    mSequence.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpSequence();
    mSequence.startSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_DRVC_AUX_CHMSL_Stop_TTimer2_on_CHMSL_camera_screen_activated_on_DRVC_screen_REF_25255_TEST,
    Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
