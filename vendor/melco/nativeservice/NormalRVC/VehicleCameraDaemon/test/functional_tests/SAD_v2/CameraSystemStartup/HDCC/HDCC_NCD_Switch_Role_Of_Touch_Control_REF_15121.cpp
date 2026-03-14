/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SAD_v2/CameraSystemStartup/HDCC/ARVC/HDCC_ARVC_NCD_Startup_Camera_System_REF_14992.h"

#include "HDCC_NCD_Switch_Role_Of_Touch_Control_REF_15121.h"
#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_NCD_Switch_Role_Of_Touch_Control_REF_15121_TEST
    : public ::testing::TestWithParam<ETransmissionEquipped> {
};

INSTANTIATE_TEST_CASE_P(TransmissionType,
                        HDCC_NCD_Switch_Role_Of_Touch_Control_REF_15121_TEST,
                        testing::Values(ETransmissionEquipped::MANUAL,
                                        ETransmissionEquipped::AUTOMATIC));

TEST_P(HDCC_NCD_Switch_Role_Of_Touch_Control_REF_15121_TEST, test)
{
    HDCC_ARVC_NCD_Startup_Camera_System_REF_14992 mStartupCameraSystem;
    mStartupCameraSystem.setUpTransmission(GetParam());
    mStartupCameraSystem.setUpSequence();
    HDCC_NCD_Switch_Role_Of_Touch_Control_REF_15121 mSwitchRoleOfTouchControl;
    mSwitchRoleOfTouchControl.setUpSequence();

    mStartupCameraSystem.startSequence();
    mSwitchRoleOfTouchControl.startSequence();

    mStartupCameraSystem.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
