/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_CVADAS_Starting_TTimer1_REF_28462.h"

#include <tuple>

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_CVADAS_Starting_TTimer1_REF_28462_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, bool>> {
protected:
    void TearDown() override {}
};

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_Starting_TTimer1_REF_28462_TEST, RVC)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Starting_TTimer1_REF_28462<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        mDB;
    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setUpMainCameraType(std::get<CamType>(GetParam()));
    mDB.setUpVehicleSpeedReceiveAfterShiftPosition(std::get<bool>(GetParam()));

    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
    mDB.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_Starting_TTimer1_REF_28462_TEST, CVADAS)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Starting_TTimer1_REF_28462<
        DT25_CVADAS_Activate_Camera_Screen_By_ShiftLeverPosition_REF_30370>
        mDB;
    mDB.setUpIgnition(EIgnition::RUN);
    mDB.setUpMainCameraType(CamType::CT_CVADAS);
    mDB.setUpVehicleSpeedReceiveAfterShiftPosition(std::get<bool>(GetParam()));

    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
    mDB.stopSequence();
}

INSTANTIATE_TEST_CASE_P(DT25_DRVC_TRSC_RVCM,
                        DT25_DRVC_TRSC_RVCM_CVADAS_Starting_TTimer1_REF_28462_TEST,
                        testing::Combine(testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
                                         testing::Values(true, false)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
