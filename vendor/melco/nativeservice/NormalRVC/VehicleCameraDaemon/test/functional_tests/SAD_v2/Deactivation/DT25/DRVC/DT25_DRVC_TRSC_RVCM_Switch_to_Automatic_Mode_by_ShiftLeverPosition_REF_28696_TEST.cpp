/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_Switch_to_Automatic_Mode_by_ShiftLeverPosition_REF_28696.h"
#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_Switch_to_Automatic_Mode_by_ShiftLeverPosition_REF_28696_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mSwitchToAutomaticMode.stopSequence(); }

    DT25_DRVC_TRSC_RVCM_Switch_to_Automatic_Mode_by_ShiftLeverPosition_REF_28696
        mSwitchToAutomaticMode;
};

TEST_P(DT25_DRVC_TRSC_RVCM_Switch_to_Automatic_Mode_by_ShiftLeverPosition_REF_28696_TEST, test)
{
    mSwitchToAutomaticMode.setUpMainCameraType(GetParam());
    mSwitchToAutomaticMode.setUpSuppression();
    mSwitchToAutomaticMode.setUpSequence();
    mSwitchToAutomaticMode.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Switch_to_Automatic_Mode_by_ShiftLeverPosition_REF_28696_TEST,
    testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc