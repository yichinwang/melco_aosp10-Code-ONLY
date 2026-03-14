/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Ignition_REF_30130.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Ignition_REF_30130_TEST
    : public ::testing::TestWithParam<std::tuple<CamType, EIgnition>> {
protected:
    enum { MAINCAMERATYPE = 0, IGNSTATE };
};

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Ignition_REF_30130_TEST,
       Switch_to_AUX1_from_AUX2)
{
    DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Ignition_REF_30130<
        DT25_DRVC_TRSC_RVCM_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854<
            DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852>>
        mSequence;

    mSequence.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setEnableCondition(true);

    mSequence.setAuxCamera(AuxCamera::AUX1);
    mSequence.setCurrentAUXCamera(AuxCamera::AUX2);
    mSequence.setNextIgnitionState(std::get<IGNSTATE>(GetParam()));
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
    mSequence.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Ignition_REF_30130_TEST,
       Switch_to_AUX2_from_AUX1)
{
    DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Ignition_REF_30130<
        DT25_DRVC_TRSC_RVCM_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854<
            DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852>>
        mSequence;

    mSequence.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setEnableCondition(true);

    mSequence.setAuxCamera(AuxCamera::AUX2);
    mSequence.setCurrentAUXCamera(AuxCamera::AUX1);
    mSequence.setNextIgnitionState(std::get<IGNSTATE>(GetParam()));
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
    mSequence.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Ignition_REF_30130_TEST,
       AUX_activated_from_AppDrawer)
{
    DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Ignition_REF_30130<
        DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796>
        mSequence;

    mSequence.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setEnableCondition(true);

    mSequence.setAuxCamera(AuxCamera::AUX1);
    mSequence.setCurrentAUXCamera(AuxCamera::AUX1);
    mSequence.setNextIgnitionState(std::get<IGNSTATE>(GetParam()));
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
    mSequence.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Ignition_REF_30130_TEST,
       AUX1_activatet_from_RVC)
{
    DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Ignition_REF_30130<
        DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852>
        mSequence;

    mSequence.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setEnableCondition(true);

    mSequence.setAuxCamera(AuxCamera::AUX1);
    mSequence.setCurrentAUXCamera(AuxCamera::AUX1);
    mSequence.setNextIgnitionState(std::get<IGNSTATE>(GetParam()));
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
    mSequence.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    DT25_DRVC_TRSC_RVCM_AUX,
    DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Ignition_REF_30130_TEST,
    testing::Combine(Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM),
                     Values(EIgnition::ACC, EIgnition::IGN_LK, EIgnition::SNA, EIgnition::START)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
