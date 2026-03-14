/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "CameraRecoverSequence_REF_19520.h"
#include "Common/EarlyCameraSetup.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {
using namespace std::chrono_literals;
class CameraRecoverSequence_REF_19520_Test : public ::testing::TestWithParam<EarlyCameraSetup> {
};

INSTANTIATE_TEST_CASE_P(CameraRecover,
                        CameraRecoverSequence_REF_19520_Test,
                        testing::Values(ARVC_SETUP, DRVC_SETUP, SVC_SETUP, FFC_SETUP));

TEST_P(CameraRecoverSequence_REF_19520_Test, EarlyCameraReceivedErrorOnceSuccess)
{
    CameraRecoverSequence_REF_19520 cameraRecoverSequence;

    cameraRecoverSequence.expectRvcOn();
    cameraRecoverSequence.expectError(100ms);
    // Send terminate to avoid infinite rvcOn
    cameraRecoverSequence.expectTerminate();
    cameraRecoverSequence.setUpSequence(GetParam(), true);
    cameraRecoverSequence.expectQCarCamStart();
    cameraRecoverSequence.expectQCarCamStop();
    cameraRecoverSequence.startEarlyCamera();
}

TEST_P(CameraRecoverSequence_REF_19520_Test, EarlyCameraReceivedErrorFewTimesWithin100msSuccess)
{
    CameraRecoverSequence_REF_19520 cameraRecoverSequence;

    cameraRecoverSequence.expectRvcOn();
    cameraRecoverSequence.expectError(100ms);
    cameraRecoverSequence.expectError(40ms);
    cameraRecoverSequence.expectError(40ms);
    // Send terminate to avoid infinite rvcOn
    cameraRecoverSequence.expectTerminate();
    cameraRecoverSequence.setUpSequence(GetParam(), true);
    cameraRecoverSequence.expectQCarCamStart();
    cameraRecoverSequence.expectQCarCamStop();
    cameraRecoverSequence.startEarlyCamera();
}

TEST_P(CameraRecoverSequence_REF_19520_Test, EarlyCameraReceivedErrorFewTimesAfter100msSuccess)
{
    CameraRecoverSequence_REF_19520 cameraRecoverSequence;

    cameraRecoverSequence.expectRvcOn();
    cameraRecoverSequence.expectError(100ms);
    cameraRecoverSequence.expectError(120ms);
    // Send terminate to avoid infinite rvcOn
    cameraRecoverSequence.expectTerminate();
    cameraRecoverSequence.setUpSequence(GetParam(), true);
    cameraRecoverSequence.expectQCarCamStart();
    cameraRecoverSequence.expectQCarCamStop();
    cameraRecoverSequence.expectQCarCamStart();
    cameraRecoverSequence.expectQCarCamStop();
    cameraRecoverSequence.startEarlyCamera();
}

TEST_P(CameraRecoverSequence_REF_19520_Test, EarlyCameraRecoverStartFailed)
{
    CameraRecoverSequence_REF_19520 cameraRecoverSequence;

    cameraRecoverSequence.expectRvcOn();
    cameraRecoverSequence.expectError(100ms);
    // Send terminate to avoid infinite rvcOn
    cameraRecoverSequence.expectTerminate();
    cameraRecoverSequence.setUpSequence(GetParam(), false);
    cameraRecoverSequence.expectQCarCamStart();
    cameraRecoverSequence.expectQCarCamStop();
    cameraRecoverSequence.startEarlyCamera();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
