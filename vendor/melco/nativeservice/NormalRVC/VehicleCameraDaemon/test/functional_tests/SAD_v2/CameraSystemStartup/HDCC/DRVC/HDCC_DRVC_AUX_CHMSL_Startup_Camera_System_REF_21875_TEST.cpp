/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_AUX_CHMSL_Startup_Camera_System_REF_21875.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_DRVC_AUX_CHMSL_Startup_Camera_System_REF_21875_TEST
    : public TestWithParam<VehicleLineIdSR22> {
protected:
    void TearDown() override { mStartupCameraSystem.stopSequence(); }

    HDCC_DRVC_AUX_CHMSL_Startup_Camera_System_REF_21875 mStartupCameraSystem;
};

TEST_P(HDCC_DRVC_AUX_CHMSL_Startup_Camera_System_REF_21875_TEST,
       setup_DRVC_CHMSL_PRESENT_AUX_ABSENT)
{
    mStartupCameraSystem.setUpCarline(GetParam());
    mStartupCameraSystem.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_ABSENT);
    mStartupCameraSystem.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mStartupCameraSystem.setUpSequence();
    mStartupCameraSystem.startSequence();
}

TEST_P(HDCC_DRVC_AUX_CHMSL_Startup_Camera_System_REF_21875_TEST,
       setup_DRVC_CHMSL_ABSENT_AUX_PRESENT)
{
    mStartupCameraSystem.setUpCarline(GetParam());
    mStartupCameraSystem.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mStartupCameraSystem.setProxiChmslCamera(OPTION_CAMERA_TYPE_ABSENT);

    mStartupCameraSystem.setUpSequence();
    mStartupCameraSystem.startSequence();
}

TEST_P(HDCC_DRVC_AUX_CHMSL_Startup_Camera_System_REF_21875_TEST,
       setup_DRVC_CHMSL_PRESENT_AUX_PRESENT)
{
    mStartupCameraSystem.setUpCarline(GetParam());
    mStartupCameraSystem.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mStartupCameraSystem.setProxiChmslCamera(OPTION_CAMERA_TYPE_PRESENT);

    mStartupCameraSystem.setUpSequence();
    mStartupCameraSystem.startSequence();
}

INSTANTIATE_TEST_SUITE_P(OptionalCameras,
                         HDCC_DRVC_AUX_CHMSL_Startup_Camera_System_REF_21875_TEST,
                         Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
