/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "CameraShowSequence_REF_19408.h"
#include "Common/EarlyCameraSetup.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class CameraShowSequence_REF_19408_Test : public ::testing::TestWithParam<EarlyCameraSetup> {
};

INSTANTIATE_TEST_CASE_P(CameraShow,
                        CameraShowSequence_REF_19408_Test,
                        testing::Values(ARVC_SETUP, DRVC_SETUP, SVC_SETUP, FFC_SETUP));

TEST_P(CameraShowSequence_REF_19408_Test, EarlyCameraCameraShow)
{
    CameraShowSequence_REF_19408 cameraShowSequence;
    cameraShowSequence.expectRvcOn();
    cameraShowSequence.expectFrameReady();
    cameraShowSequence.setUpSequence(GetParam());

    // Send terminate to avoid infinite rvcOn
    cameraShowSequence.expectTerminate();
    cameraShowSequence.startEarlyCamera();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
