/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_Deactivate_By_Manual_Transmission_Before_SwitchRoleOfTouchControl_REF_16948.h"
using namespace ::testing;
using ::android::binder::Status;
namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_DRVC_Deactivate_By_Manual_Transmission_Before_SwitchRoleOfTouchControl_REF_16948_TEST
    : public ::testing::Test {
protected:
    void TearDown() override { mDeactivate.stopSequence(); }

    HDCC_DRVC_Deactivate_By_Manual_Transmission_Before_SwitchRoleOfTouchControl_REF_16948
        mDeactivate;
};

TEST_F(HDCC_DRVC_Deactivate_By_Manual_Transmission_Before_SwitchRoleOfTouchControl_REF_16948_TEST,
       Switch_Role_Of_Touch_Control_Is_Received)
{
    mDeactivate.setUpTransmission(ETransmissionEquipped::MANUAL);
    mDeactivate.setUpTouchControl(true);
    mDeactivate.setUpSequence();
    mDeactivate.startSequence();
}

TEST_F(HDCC_DRVC_Deactivate_By_Manual_Transmission_Before_SwitchRoleOfTouchControl_REF_16948_TEST,
       Switch_Role_Of_Touch_Control_Is_NOT_Received)
{
    mDeactivate.setUpTransmission(ETransmissionEquipped::MANUAL);
    mDeactivate.setUpTouchControl(false);
    mDeactivate.setUpSequence();
    mDeactivate.startSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc