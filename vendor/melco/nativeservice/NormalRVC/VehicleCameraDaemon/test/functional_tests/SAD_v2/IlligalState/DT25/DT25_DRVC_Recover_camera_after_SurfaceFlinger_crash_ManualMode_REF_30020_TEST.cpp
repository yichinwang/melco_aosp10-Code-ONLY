/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_DRVC_Recover_camera_after_SurfaceFlinger_crash_ManualMode_REF_30020.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_Recover_camera_after_SurfaceFlinger_crash_ManualMode_REF_30020_TEST
    : public ::testing::Test {
protected:
    void TearDown() override { mSequence.stopSequence(); }

protected:
    DT25_DRVC_Recover_camera_after_SurfaceFlinger_crash_ManualMode_REF_30020 mSequence;
};

TEST_F(DT25_DRVC_Recover_camera_after_SurfaceFlinger_crash_ManualMode_REF_30020_TEST,
       testSurfaceInitilaized)
{
    mSequence.setUpMainCameraType(CamType::CT_DRVC);
    mSequence.setUpSurfaceInitialized(true);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setShiftLeverPosition(EShiftLeverPosition::PARK);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

TEST_F(DT25_DRVC_Recover_camera_after_SurfaceFlinger_crash_ManualMode_REF_30020_TEST,
       testSurfaceUninitilaized)
{
    mSequence.setUpMainCameraType(CamType::CT_DRVC);
    mSequence.setUpSurfaceInitialized(false);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setShiftLeverPosition(EShiftLeverPosition::PARK);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
