/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_CVADAS_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854.h"
#include "DT25_CVADAS_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852.h"
#include "DT25_CVADAS_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854_TEST
    : public ::testing::TestWithParam<CamType> {
};

TEST_P(DT25_CVADAS_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854_TEST,
       Activate_AUX1_Camera_From_AUX2_Screen)
{
    DT25_CVADAS_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854<
        DT25_CVADAS_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796>
        mDB;

    mDB.setUpMainCameraType(GetParam());
    mDB.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDB.setAuxCamera(AuxCamera::AUX1);
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

TEST_P(DT25_CVADAS_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854_TEST,
       Activate_AUX2_Camera_From_AUX1_Screen)
{
    DT25_CVADAS_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854<
        DT25_CVADAS_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796>
        mDB;

    mDB.setUpMainCameraType(GetParam());
    mDB.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDB.setAuxCamera(AuxCamera::AUX2);
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

TEST_P(DT25_CVADAS_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854_TEST,
       Activate_AUX2_Camera_After_AUX1_From_RVC_Screen)
{
    DT25_CVADAS_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854<
        DT25_CVADAS_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852>
        mDB;

    mDB.setUpMainCameraType(GetParam());
    mDB.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDB.setAuxCamera(AuxCamera::AUX1);
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();

    mDB.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(DT25_DRVC_TRSC_RVCM_AUX,
                         DT25_CVADAS_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854_TEST,
                         Values(CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
