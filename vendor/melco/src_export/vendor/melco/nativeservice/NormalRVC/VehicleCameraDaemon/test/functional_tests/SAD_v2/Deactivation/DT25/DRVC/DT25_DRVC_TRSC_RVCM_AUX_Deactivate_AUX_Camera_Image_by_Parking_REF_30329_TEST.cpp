/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Parking_REF_30329.h"

#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Parking_REF_30329_TEST
    : public ::testing::TestWithParam<std::tuple<CamType>> {
protected:
    enum { MAINCAMERATYPE = 0 };
};

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Parking_REF_30329_TEST,
       Switch_to_AUX1_from_AUX2)
{
    DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Parking_REF_30329<
        DT25_DRVC_TRSC_RVCM_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854<
            DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852>>
        mSequence;

    mSequence.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setEnableCondition(true);

    mSequence.setAuxCamera(AuxCamera::AUX1);
    mSequence.setCurrentAUXCamera(AuxCamera::AUX2);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
    mSequence.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Parking_REF_30329_TEST,
       Switch_to_AUX2_from_AUX1)
{
    DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Parking_REF_30329<
        DT25_DRVC_TRSC_RVCM_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854<
            DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852>>
        mSequence;

    mSequence.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setEnableCondition(true);

    mSequence.setAuxCamera(AuxCamera::AUX2);
    mSequence.setCurrentAUXCamera(AuxCamera::AUX1);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
    mSequence.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Parking_REF_30329_TEST,
       Activatet_from_RVC)
{
    DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Parking_REF_30329<
        DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852>
        mSequence;

    mSequence.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setEnableCondition(true);

    mSequence.setAuxCamera(AuxCamera::AUX1);
    mSequence.setCurrentAUXCamera(AuxCamera::AUX1);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
    mSequence.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Parking_REF_30329_TEST,
       Activatet_from_AppDrawer_AUX1)
{
    DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Parking_REF_30329<
        DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796>
        mSequence;

    mSequence.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setEnableCondition(true);

    mSequence.setAuxCamera(AuxCamera::AUX1);
    mSequence.setCurrentAUXCamera(AuxCamera::AUX1);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
    mSequence.stopSequence();
}

TEST_P(DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Parking_REF_30329_TEST,
       Activatet_from_AppDrawer_AUX2)
{
    DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Parking_REF_30329<
        DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796>
        mSequence;

    mSequence.setUpMainCameraType(std::get<MAINCAMERATYPE>(GetParam()));
    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setEnableCondition(true);

    mSequence.setAuxCamera(AuxCamera::AUX2);
    mSequence.setCurrentAUXCamera(AuxCamera::AUX2);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
    mSequence.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    DT25_DRVC_TRSC_RVCM_AUX,
    DT25_DRVC_TRSC_RVCM_AUX_Deactivate_AUX_Camera_Image_by_Parking_REF_30329_TEST,
    Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc
