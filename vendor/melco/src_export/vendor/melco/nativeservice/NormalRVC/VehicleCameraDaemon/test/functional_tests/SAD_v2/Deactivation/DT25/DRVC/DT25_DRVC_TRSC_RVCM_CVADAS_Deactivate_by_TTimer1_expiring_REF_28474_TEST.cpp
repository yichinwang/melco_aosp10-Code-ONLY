/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_TTimer1_expiring_REF_28474.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_TTimer1_expiring_REF_28474_TEST
    : public ::testing::TestWithParam<CamType> {
};

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_TTimer1_expiring_REF_28474_TEST, test)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_TTimer1_expiring_REF_28474<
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

TEST_F(DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_TTimer1_expiring_REF_28474_TEST, testCVADAS)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_TTimer1_expiring_REF_28474<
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

INSTANTIATE_TEST_CASE_P(DT25_DRVC_TRSC_RVCM,
                        DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_TTimer1_expiring_REF_28474_TEST,
                        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc
