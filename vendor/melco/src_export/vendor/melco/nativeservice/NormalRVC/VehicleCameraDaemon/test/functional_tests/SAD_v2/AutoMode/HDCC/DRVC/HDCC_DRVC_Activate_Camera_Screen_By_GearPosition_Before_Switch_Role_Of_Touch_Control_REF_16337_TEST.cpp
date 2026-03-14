/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_Activate_Camera_Screen_By_GearPosition_Before_Switch_Role_Of_Touch_Control_REF_16337.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class
    HDCC_DRVC_Activate_Camera_Screen_By_GearPosition_Before_Switch_Role_Of_Touch_Control_REF_16337_TEST
    : public ::testing::Test {
protected:
    HDCC_DRVC_Activate_Camera_Screen_By_GearPosition_Before_Switch_Role_Of_Touch_Control_REF_16337
        mActivateInAutoMode;
};

TEST_F(
    HDCC_DRVC_Activate_Camera_Screen_By_GearPosition_Before_Switch_Role_Of_Touch_Control_REF_16337_TEST,
    Switch_Role_Of_Touch_Control_Is_Not_Received)
{
    mActivateInAutoMode.setUpTransmission(ETransmissionEquipped::AUTOMATIC);
    mActivateInAutoMode.setUpTouchControl(false);

    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();

    mActivateInAutoMode.stopSequence();
}

TEST_F(
    HDCC_DRVC_Activate_Camera_Screen_By_GearPosition_Before_Switch_Role_Of_Touch_Control_REF_16337_TEST,
    Switch_Role_Of_Touch_Control_Is_Received)
{
    mActivateInAutoMode.setUpTransmission(ETransmissionEquipped::AUTOMATIC);
    mActivateInAutoMode.setUpTouchControl(true);

    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();

    mActivateInAutoMode.stopSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
