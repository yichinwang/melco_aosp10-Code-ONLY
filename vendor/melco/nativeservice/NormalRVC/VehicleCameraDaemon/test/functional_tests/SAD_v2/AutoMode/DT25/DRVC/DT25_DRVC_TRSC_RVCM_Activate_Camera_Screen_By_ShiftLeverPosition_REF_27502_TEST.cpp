/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mActivateInAutoMode.stopSequence(); }

protected:
    DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502 mActivateInAutoMode;
};

TEST_P(DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502_TEST, test)
{
    mActivateInAutoMode.setUpMainCameraType(GetParam());
    mActivateInAutoMode.setUpIgnition(EIgnition::RUN);
    mActivateInAutoMode.setUpSuppression();
    mActivateInAutoMode.setUpSequence();
    mActivateInAutoMode.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502_TEST,
    testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc
