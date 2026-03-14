/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_Deactivate_By_Automatic_Transmission_Before_SwitchRoleOfTouchControl_REF_16942.h"

using namespace ::testing;
using ::android::binder::Status;
namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_ARVC_Deactivate_By_Automatic_Transmission_Before_SwitchRoleOfTouchControl_REF_16942_TEST
    : public ::testing::TestWithParam<EShiftLeverPositionSR22> {
protected:
    HDCC_ARVC_Deactivate_By_Automatic_Transmission_Before_SwitchRoleOfTouchControl_REF_16942
        mDeactivate;
};

INSTANTIATE_TEST_CASE_P(
    ShiftLeverPositionParam,
    HDCC_ARVC_Deactivate_By_Automatic_Transmission_Before_SwitchRoleOfTouchControl_REF_16942_TEST,
    ::testing::Values(EShiftLeverPositionSR22::DRIVE,
                      EShiftLeverPositionSR22::NEUTRAL,
                      EShiftLeverPositionSR22::NOT_R,
                      EShiftLeverPositionSR22::PARK,
                      EShiftLeverPositionSR22::SNA));

TEST_P(
    HDCC_ARVC_Deactivate_By_Automatic_Transmission_Before_SwitchRoleOfTouchControl_REF_16942_TEST,
    Switch_Role_Of_Touch_Control_Is_Received)
{
    mDeactivate.setUpTransmission(ETransmissionEquipped::AUTOMATIC);
    mDeactivate.setUpTouchControl(true);

    mDeactivate.setUpSequence();
    mDeactivate.setGearPosition(GetParam());

    mDeactivate.stopSequence();
}

TEST_P(
    HDCC_ARVC_Deactivate_By_Automatic_Transmission_Before_SwitchRoleOfTouchControl_REF_16942_TEST,
    Switch_Role_Of_Touch_Control_Is_Not_Received)
{
    mDeactivate.setUpTransmission(ETransmissionEquipped::AUTOMATIC);
    mDeactivate.setUpTouchControl(false);

    mDeactivate.setUpSequence();
    mDeactivate.setGearPosition(GetParam());

    mDeactivate.stopSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
