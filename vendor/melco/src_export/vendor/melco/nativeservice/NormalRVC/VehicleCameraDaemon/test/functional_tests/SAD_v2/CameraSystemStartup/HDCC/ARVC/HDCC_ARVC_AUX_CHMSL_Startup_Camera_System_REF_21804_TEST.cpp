/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_AUX_CHMSL_Startup_Camera_System_REF_21804.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_ARVC_AUX_CHMSL_Startup_Camera_System_REF_21804_TEST
    : public TestWithParam<VehicleLineIdSR22> {
protected:
    HDCC_ARVC_AUX_CHMSL_Startup_Camera_System_REF_21804 mStartupCameraSystem;
};

TEST_P(HDCC_ARVC_AUX_CHMSL_Startup_Camera_System_REF_21804_TEST, ARVC_CHMSL_setup)
{
    mStartupCameraSystem.setUpCarline(GetParam());
    mStartupCameraSystem.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mStartupCameraSystem.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);
    mStartupCameraSystem.setUpSequence();
    mStartupCameraSystem.startSequence();

    mStartupCameraSystem.stopSequence();
}

TEST_P(HDCC_ARVC_AUX_CHMSL_Startup_Camera_System_REF_21804_TEST, ARVC_AUX_setup)
{
    mStartupCameraSystem.setUpCarline(GetParam());
    mStartupCameraSystem.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mStartupCameraSystem.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);
    mStartupCameraSystem.setUpSequence();
    mStartupCameraSystem.startSequence();

    mStartupCameraSystem.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(OptionalCameras,
                         HDCC_ARVC_AUX_CHMSL_Startup_Camera_System_REF_21804_TEST,
                         Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
