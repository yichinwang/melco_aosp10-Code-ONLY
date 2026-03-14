/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_vehicle_speed_exceeding_during_TTimer1_REF_28469.h"

#include <tuple>

namespace com::mitsubishielectric::ahu::normalrvc {

namespace {
extern uint16_t const VEHICLE_SPEED_LOW{100};   // 10 km/h
extern uint16_t const VEHICLE_SPEED_HIGH{200};  // 20 km/h (> 12.8 km/h)
}  // namespace

class DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_vehicle_speed_exceeding_during_TTimer1_REF_28469_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, uint16_t>> {
};

TEST_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_vehicle_speed_exceeding_during_TTimer1_REF_28469_TEST,
    test)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_vehicle_speed_exceeding_during_TTimer1_REF_28469<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        dB;

    dB.setUpTTimer1Status(true);
    dB.setUpIgnition(EIgnition::RUN);
    dB.setUpMainCameraType(std::get<0>(GetParam()));
    dB.setUpSpeed(std::get<1>(GetParam()));

    dB.setUpSuppression();
    dB.setUpSequence();
    dB.startSequence();
    dB.stopSequence();
}

TEST_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_vehicle_speed_exceeding_during_TTimer1_REF_28469_TEST,
    testCVADAS)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_vehicle_speed_exceeding_during_TTimer1_REF_28469<
        DT25_CVADAS_Activate_Camera_Screen_By_ShiftLeverPosition_REF_30370>
        dB;

    dB.setUpTTimer1Status(true);
    dB.setUpIgnition(EIgnition::RUN);
    dB.setUpMainCameraType(CamType::CT_CVADAS);
    dB.setUpSpeed(std::get<1>(GetParam()));

    dB.setUpSuppression();
    dB.setUpSequence();
    dB.startSequence();
    dB.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_CVADAS,
    DT25_DRVC_TRSC_RVCM_CVADAS_Deactivate_by_vehicle_speed_exceeding_during_TTimer1_REF_28469_TEST,
    testing::Values(std::make_tuple(CamType::CT_DRVC, VEHICLE_SPEED_LOW),
                    std::make_tuple(CamType::CT_DRVC, VEHICLE_SPEED_HIGH),
                    std::make_tuple(CamType::CT_TRSC_RVCM, VEHICLE_SPEED_LOW),
                    std::make_tuple(CamType::CT_TRSC_RVCM, VEHICLE_SPEED_HIGH)));

}  // namespace com::mitsubishielectric::ahu::normalrvc