/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <tuple>

#include "DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Speed_In_Auto_Mode_REF_30187.h"
#include "test/functional_tests/SAD_v2/FunctionalTestsMaps.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

namespace {
extern uint16_t const VEHICLE_SPEED_LOW{100};   // 10 km/h
extern uint16_t const VEHICLE_SPEED_HIGH{200};  // 20 km/h (> 12.8 km/h)
}  // namespace

class DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Speed_In_Auto_Mode_REF_30187_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, uint16_t, AuxCamera>> {
protected:
    DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Speed_In_Auto_Mode_REF_30187<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        mDeactivationSequence;
};

TEST_P(DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Speed_In_Auto_Mode_REF_30187_TEST, AUX1)
{
    mDeactivationSequence.setUpTTimer1Status(true);
    mDeactivationSequence.setUpIgnition(EIgnition::RUN);
    mDeactivationSequence.setUpMainCameraType(std::get<0>(GetParam()));
    mDeactivationSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDeactivationSequence.setOptionalCamera(std::get<AuxCamera>(GetParam()));
    mDeactivationSequence.setUpSpeed(std::get<1>(GetParam()));

    mDeactivationSequence.setUpSuppression();
    mDeactivationSequence.setUpSequence();
    mDeactivationSequence.startSequence();
    mDeactivationSequence.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Speed_In_Auto_Mode_REF_30187_TEST,
    testing::Combine(testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
                     testing::Values(VEHICLE_SPEED_LOW, VEHICLE_SPEED_HIGH),
                     testing::Values(AuxCamera::AUX1, AuxCamera::AUX2)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
