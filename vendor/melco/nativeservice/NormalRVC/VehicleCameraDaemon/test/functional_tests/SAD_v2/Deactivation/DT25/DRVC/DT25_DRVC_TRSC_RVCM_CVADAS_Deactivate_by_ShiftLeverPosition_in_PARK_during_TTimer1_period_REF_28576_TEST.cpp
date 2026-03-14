/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_in_PARK_during_TTimer1_period_REF_28576.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_in_PARK_during_TTimer1_period_REF_28576_TEST
    : public ::testing::TestWithParam<CamType> {
};

TEST_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_in_PARK_during_TTimer1_period_REF_28576_TEST,
    test)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_in_PARK_during_TTimer1_period_REF_28576<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        dB;

    dB.setUpTTimer1Status(true);
    dB.setUpIgnition(EIgnition::RUN);
    dB.setUpMainCameraType(GetParam());
    dB.setUpSuppression();
    dB.setUpSequence();
    dB.startSequence();
    dB.stopSequence();
}

TEST_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_in_PARK_during_TTimer1_period_REF_28576_TEST,
    testCVADAS)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_in_PARK_during_TTimer1_period_REF_28576<
        DT25_CVADAS_Activate_Camera_Screen_By_ShiftLeverPosition_REF_30370>
        dB;

    dB.setUpTTimer1Status(true);
    dB.setUpIgnition(EIgnition::RUN);
    dB.setUpMainCameraType(CamType::CT_CVADAS);
    dB.setUpSuppression();
    dB.setUpSequence();
    dB.startSequence();
    dB.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_ShiftLeverPosition_in_PARK_during_TTimer1_period_REF_28576_TEST,
    testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc