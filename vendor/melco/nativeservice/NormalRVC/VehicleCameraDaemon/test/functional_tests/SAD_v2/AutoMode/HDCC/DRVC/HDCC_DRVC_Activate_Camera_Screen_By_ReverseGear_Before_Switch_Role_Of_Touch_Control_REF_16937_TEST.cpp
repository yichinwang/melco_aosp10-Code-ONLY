/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_Activate_Camera_Screen_By_ReverseGear_Before_Switch_Role_Of_Touch_Control_REF_16937.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class
    HDCC_DRVC_Activate_Camera_Screen_By_ReverseGear_Before_Switch_Role_Of_Touch_Control_REF_16937_TEST
    : public ::testing::Test {
protected:
    void TearDown() override { mActivateInAutoMode.stopSequence(); }

    HDCC_DRVC_Activate_Camera_Screen_By_ReverseGear_Before_Switch_Role_Of_Touch_Control_REF_16937
        mActivateInAutoMode;
};

TEST_F(
    HDCC_DRVC_Activate_Camera_Screen_By_ReverseGear_Before_Switch_Role_Of_Touch_Control_REF_16937_TEST,
    Switch_Role_Of_Touch_Control_Is_Not_Received)
{
    mActivateInAutoMode.setUpTransmission(ETransmissionEquipped::MANUAL);
    mActivateInAutoMode.setUpTouchControl(false);

    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();
}

TEST_F(
    HDCC_DRVC_Activate_Camera_Screen_By_ReverseGear_Before_Switch_Role_Of_Touch_Control_REF_16937_TEST,
    Switch_Role_Of_Touch_Control_Is_Received)
{
    mActivateInAutoMode.setUpTransmission(ETransmissionEquipped::MANUAL);
    mActivateInAutoMode.setUpTouchControl(true);

    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
