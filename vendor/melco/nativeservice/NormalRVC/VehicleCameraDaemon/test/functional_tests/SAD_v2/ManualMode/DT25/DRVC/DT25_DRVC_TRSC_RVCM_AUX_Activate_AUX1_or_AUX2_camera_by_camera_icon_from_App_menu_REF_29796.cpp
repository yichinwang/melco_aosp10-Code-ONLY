/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class
    DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mDB.stopSequence(); }

    DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796 mDB;
};

TEST_P(
    DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796_TEST,
    Activate_AUX1_Camera)
{
    mDB.setUpMainCameraType(GetParam());
    mDB.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDB.setAuxCamera(AuxCamera::AUX1);
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
}

TEST_P(
    DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796_TEST,
    Activate_AUX2_Camera)
{
    mDB.setUpMainCameraType(GetParam());
    mDB.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDB.setAuxCamera(AuxCamera::AUX2);
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
}

INSTANTIATE_TEST_SUITE_P(
    DT25_DRVC_TRSC_RVCM_AUX,
    DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796_TEST,
    Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM, CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
