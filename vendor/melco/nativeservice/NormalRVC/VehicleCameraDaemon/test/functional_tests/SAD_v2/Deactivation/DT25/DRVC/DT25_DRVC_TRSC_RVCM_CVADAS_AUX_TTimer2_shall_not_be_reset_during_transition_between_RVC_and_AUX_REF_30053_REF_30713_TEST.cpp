/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_CVADAS_AUX_TTimer2_shall_not_be_reset_during_transition_between_RVC_and_AUX_REF_30053_REF_30713.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class
    DT25_DRVC_TRSC_RVCM_CVADAS_AUX_TTimer2_shall_not_be_reset_during_transition_between_RVC_and_AUX_REF_30053_REF_30713_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
};

TEST_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_AUX_TTimer2_shall_not_be_reset_during_transition_between_RVC_and_AUX_REF_30053_REF_30713_TEST,
    generalCase)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_AUX_TTimer2_shall_not_be_reset_during_transition_between_RVC_and_AUX_REF_30053_REF_30713<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571>
        mSequence;

    mSequence.setUpMainCameraType(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpIgnition(EIgnition::RUN);

    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_AUX_TTimer2_shall_not_be_reset_during_transition_between_RVC_and_AUX_REF_30053_REF_30713_TEST,
    withAUXSwitching)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_AUX_TTimer2_shall_not_be_reset_during_transition_between_RVC_and_AUX_REF_30053_REF_30713<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571>
        mSequence;

    mSequence.setUpMainCameraType(GetParam());
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpIgnition(EIgnition::RUN);

    mSequence.setUpSuppression();
    mSequence.setUpSequenceWithAUX2Switching();
    mSequence.startSequenceWithAUX2Switching();

    mSequence.stopSequence();
}

TEST_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_AUX_TTimer2_shall_not_be_reset_during_transition_between_RVC_and_AUX_REF_30053_REF_30713_TEST,
    CvadasGeneralCase)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_AUX_TTimer2_shall_not_be_reset_during_transition_between_RVC_and_AUX_REF_30053_REF_30713<
        DT25_CVADAS_Activate_Camera_Image_By_Camera_Icon_REF_30427_REF_30606>
        mSequence;

    mSequence.setUpMainCameraType(CamType::CT_CVADAS);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpIgnition(EIgnition::RUN);

    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();

    mSequence.stopSequence();
}

TEST_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_AUX_TTimer2_shall_not_be_reset_during_transition_between_RVC_and_AUX_REF_30053_REF_30713_TEST,
    CvadasWithAUXSwitching)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_AUX_TTimer2_shall_not_be_reset_during_transition_between_RVC_and_AUX_REF_30053_REF_30713<
        DT25_CVADAS_Activate_Camera_Image_By_Camera_Icon_REF_30427_REF_30606>
        mSequence;

    mSequence.setUpMainCameraType(CamType::CT_CVADAS);
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpIgnition(EIgnition::RUN);

    mSequence.setUpSuppression();
    mSequence.setUpSequenceWithAUX2Switching();
    mSequence.startSequenceWithAUX2Switching();

    mSequence.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_CVADAS,
    DT25_DRVC_TRSC_RVCM_CVADAS_AUX_TTimer2_shall_not_be_reset_during_transition_between_RVC_and_AUX_REF_30053_REF_30713_TEST,
    testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc
