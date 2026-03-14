/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "CameraHideSequence_REF_19456.h"
#include "Common/EarlyCameraSetup.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class CameraHideSequence_REF_19456_Test : public ::testing::TestWithParam<EarlyCameraSetup> {
};

INSTANTIATE_TEST_CASE_P(CameraHide,
                        CameraHideSequence_REF_19456_Test,
                        testing::Values(ARVC_SETUP, DRVC_SETUP, SVC_SETUP, FFC_SETUP));

TEST_P(CameraHideSequence_REF_19456_Test, EarlyCameraCameraHide)
{
    CameraHideSequence_REF_19456 cameraHideSequence;
    cameraHideSequence.expectRvcOn();
    cameraHideSequence.expectFrameReady();
    cameraHideSequence.expectRvcOff();
    // Send terminate to avoid infinite rvcOff
    cameraHideSequence.expectTerminate();
    cameraHideSequence.setUpSequence(GetParam());
    cameraHideSequence.startEarlyCamera();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
