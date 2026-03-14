/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_Camera_shall_not_deactivate_by_TTimer2_Conditions_in_AutoMode.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_Camera_shall_not_deactivate_by_TTimer2_Conditions_in_AutoMode_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mDB.stopSequence(); }

    DT25_DRVC_TRSC_RVCM_Camera_shall_not_deactivate_by_TTimer2_Conditions_in_AutoMode mDB;
};

TEST_P(DT25_DRVC_TRSC_RVCM_Camera_shall_not_deactivate_by_TTimer2_Conditions_in_AutoMode_TEST, test)
{
    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setUpMainCameraType(GetParam());

    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Camera_shall_not_deactivate_by_TTimer2_Conditions_in_AutoMode_TEST,
    testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc
