/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Common/EarlyCameraSetup.h"
#include "UpdateCameraPreviewSequence_REF_19519.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class UpdateCameraPreviewSequence_REF_19519_Test
    : public ::testing::TestWithParam<EarlyCameraSetup> {
};

INSTANTIATE_TEST_CASE_P(UpdateCameraPreview,
                        UpdateCameraPreviewSequence_REF_19519_Test,
                        testing::Values(ARVC_SETUP, DRVC_SETUP, SVC_SETUP, FFC_SETUP));

TEST_P(UpdateCameraPreviewSequence_REF_19519_Test, EarlyCameraUpdateCameraPreview)
{
    UpdateCameraPreviewSequence_REF_19519 updateCameraPreviewSequence;

    updateCameraPreviewSequence.expectRvcOn();
    updateCameraPreviewSequence.expectInputUnavailable();
    updateCameraPreviewSequence.expectInputAvailable();
    updateCameraPreviewSequence.expectFrameReady();
    // Send terminate to avoid infinite rvcOn
    updateCameraPreviewSequence.expectTerminate();
    updateCameraPreviewSequence.setUpSequence(GetParam());
    updateCameraPreviewSequence.startEarlyCamera();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
