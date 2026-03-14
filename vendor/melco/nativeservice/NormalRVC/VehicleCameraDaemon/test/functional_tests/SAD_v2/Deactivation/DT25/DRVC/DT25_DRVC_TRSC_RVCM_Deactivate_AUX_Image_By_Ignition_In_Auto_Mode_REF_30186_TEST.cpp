/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <tuple>

#include "DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Ignition_In_Auto_Mode_REF_30186.h"
#include "test/functional_tests/SAD_v2/FunctionalTestsMaps.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Ignition_In_Auto_Mode_REF_30186_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, EIgnition, AuxCamera>> {
protected:
    DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Ignition_In_Auto_Mode_REF_30186<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        mDeactivationSequence;
};

TEST_P(DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Ignition_In_Auto_Mode_REF_30186_TEST, test)
{
    mDeactivationSequence.setUpIgnition(EIgnition::RUN);
    mDeactivationSequence.setUpMainCameraType(std::get<CamType>(GetParam()));
    mDeactivationSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDeactivationSequence.setIgnitionStatus(std::get<EIgnition>(GetParam()));
    mDeactivationSequence.setOptionalCamera(std::get<AuxCamera>(GetParam()));
    mDeactivationSequence.setUpTTimer1Status(false);

    mDeactivationSequence.setUpSuppression();
    mDeactivationSequence.setUpSequence();
    mDeactivationSequence.startSequence();
    mDeactivationSequence.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Deactivate_AUX_Image_By_Ignition_In_Auto_Mode_REF_30186_TEST,
    testing::Combine(testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
                     testing::Values(EIgnition::INITIALIZATION,
                                     EIgnition::IGN_LK,
                                     EIgnition::ACC,
                                     EIgnition::START,
                                     EIgnition::SNA),
                     testing::Values(AuxCamera::AUX1, AuxCamera::AUX2)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
