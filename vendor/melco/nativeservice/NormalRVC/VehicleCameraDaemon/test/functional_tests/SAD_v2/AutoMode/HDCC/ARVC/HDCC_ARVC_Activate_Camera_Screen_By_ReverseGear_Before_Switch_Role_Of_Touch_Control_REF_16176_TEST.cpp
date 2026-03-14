/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_Activate_Camera_Screen_By_ReverseGear_Before_Switch_Role_Of_Touch_Control_REF_16176.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class
    HDCC_ARVC_Activate_Camera_Screen_By_ReverseGear_Before_Switch_Role_Of_Touch_Control_REF_16176_TEST
    : public ::testing::Test {
protected:
    HDCC_ARVC_Activate_Camera_Screen_By_ReverseGear_Before_Switch_Role_Of_Touch_Control_REF_16176
        mActivateInAutoMode;
};

TEST_F(
    HDCC_ARVC_Activate_Camera_Screen_By_ReverseGear_Before_Switch_Role_Of_Touch_Control_REF_16176_TEST,
    Switch_Role_Of_Touch_Control_Is_Not_Received)
{
    mActivateInAutoMode.setUpTransmission(ETransmissionEquipped::MANUAL);
    mActivateInAutoMode.setUpTouchControl(false);
    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();

    mActivateInAutoMode.stopSequence();
}

TEST_F(
    HDCC_ARVC_Activate_Camera_Screen_By_ReverseGear_Before_Switch_Role_Of_Touch_Control_REF_16176_TEST,
    Switch_Role_Of_Touch_Control_Is_Received)
{
    mActivateInAutoMode.setUpTransmission(ETransmissionEquipped::MANUAL);
    mActivateInAutoMode.setUpTouchControl(true);
    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();

    mActivateInAutoMode.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
