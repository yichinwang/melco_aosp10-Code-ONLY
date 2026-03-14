/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_Activate_Camera_Screen_By_GearPosition_Before_Switch_Role_Of_Touch_Control_REF_16178.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class
    HDCC_ARVC_Activate_Camera_Screen_By_GearPosition_Before_Switch_Role_Of_Touch_Control_REF_16178_TEST
    : public ::testing::Test {
protected:
    void TearDown() override { mActivateInAutoMode.stopSequence(); }

    HDCC_ARVC_Activate_Camera_Screen_By_GearPosition_Before_Switch_Role_Of_Touch_Control_REF_16178
        mActivateInAutoMode;
};

TEST_F(
    HDCC_ARVC_Activate_Camera_Screen_By_GearPosition_Before_Switch_Role_Of_Touch_Control_REF_16178_TEST,
    Switch_Role_Of_Touch_Control_Is_Not_Received)
{
    mActivateInAutoMode.setUpTransmission(ETransmissionEquipped::AUTOMATIC);
    mActivateInAutoMode.setUpTouchControl(false);
    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();
}

TEST_F(
    HDCC_ARVC_Activate_Camera_Screen_By_GearPosition_Before_Switch_Role_Of_Touch_Control_REF_16178_TEST,
    Switch_Role_Of_Touch_Control_Is_Received)
{
    mActivateInAutoMode.setUpTransmission(ETransmissionEquipped::AUTOMATIC);
    mActivateInAutoMode.setUpTouchControl(true);
    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
