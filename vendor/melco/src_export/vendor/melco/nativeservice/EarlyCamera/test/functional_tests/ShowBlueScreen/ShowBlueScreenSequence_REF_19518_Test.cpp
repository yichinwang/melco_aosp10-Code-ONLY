/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Common/EarlyCameraSetup.h"
#include "ShowBlueScreenSequence_REF_19518.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

class ShowBlueScreenSequence_REF_19518_Test : public ::testing::TestWithParam<EarlyCameraSetup> {
};

INSTANTIATE_TEST_CASE_P(ShowBlueScreen,
                        ShowBlueScreenSequence_REF_19518_Test,
                        testing::Values(ARVC_SETUP, DRVC_SETUP, SVC_SETUP, FFC_SETUP));

TEST_P(ShowBlueScreenSequence_REF_19518_Test, EarlyCameraShowBlueScreenOnStartFailed)
{
    ShowBlueScreenSequence_REF_19518 showBlueScreenSequence;
    showBlueScreenSequence.expectRvcOn();
    // Send terminate to avoid infinite rvcOn
    showBlueScreenSequence.expectTerminate();
    showBlueScreenSequence.setUpSequence(GetParam());
    showBlueScreenSequence.expectQCarCamStartFailed();
    showBlueScreenSequence.startEarlyCamera();
}

TEST_P(ShowBlueScreenSequence_REF_19518_Test, EarlyCameraShowBlueScreenOnUnavailableEvent)
{
    ShowBlueScreenSequence_REF_19518 showBlueScreenSequence;

    showBlueScreenSequence.expectRvcOn();

    showBlueScreenSequence.setUpSequence(GetParam());
    showBlueScreenSequence.expectInputUnavailable();
    // Send terminate to avoid infinite rvcOn
    showBlueScreenSequence.expectTerminate();
    showBlueScreenSequence.expectQCarCamStart();
    showBlueScreenSequence.expectQCarCamStop();
    showBlueScreenSequence.startEarlyCamera();
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
