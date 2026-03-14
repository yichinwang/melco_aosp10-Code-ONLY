/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_Deactivate_By_Automatic_Transmission_Before_SwitchRoleOfTouchControl_REF_16949.h"

using namespace ::testing;
using ::android::binder::Status;
namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_DRVC_Deactivate_By_Automatic_Transmission_Before_SwitchRoleOfTouchControl_REF_16949_TEST
    : public ::testing::TestWithParam<EShiftLeverPositionSR22> {
protected:
    void TearDown() override { mDeactivate.stopSequence(); }

    HDCC_DRVC_Deactivate_By_Automatic_Transmission_Before_SwitchRoleOfTouchControl_REF_16949
        mDeactivate;
};

TEST_P(
    HDCC_DRVC_Deactivate_By_Automatic_Transmission_Before_SwitchRoleOfTouchControl_REF_16949_TEST,
    Switch_Role_Of_Touch_Control_Is_Received)
{
    mDeactivate.setUpTransmission(ETransmissionEquipped::AUTOMATIC);
    mDeactivate.setUpTouchControl(true);

    mDeactivate.setGearPosition(GetParam());
    mDeactivate.setUpSequence();
    mDeactivate.startSequence();
}

TEST_P(
    HDCC_DRVC_Deactivate_By_Automatic_Transmission_Before_SwitchRoleOfTouchControl_REF_16949_TEST,
    Switch_Role_Of_Touch_Control_Is_Not_Received)
{
    mDeactivate.setUpTransmission(ETransmissionEquipped::AUTOMATIC);
    mDeactivate.setUpTouchControl(false);

    mDeactivate.setGearPosition(GetParam());
    mDeactivate.setUpSequence();
    mDeactivate.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    ShiftLeverPositionParam,
    HDCC_DRVC_Deactivate_By_Automatic_Transmission_Before_SwitchRoleOfTouchControl_REF_16949_TEST,
    ::testing::Values(EShiftLeverPositionSR22::DRIVE,
                      EShiftLeverPositionSR22::NEUTRAL,
                      EShiftLeverPositionSR22::NOT_R,
                      EShiftLeverPositionSR22::PARK,
                      EShiftLeverPositionSR22::SNA));

}  // namespace com::mitsubishielectric::ahu::normalrvc