/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_CVADAS_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mDB.stopSequence(); }

    DT25_CVADAS_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852 mDB;
};

TEST_P(DT25_CVADAS_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852_TEST, Activate_AUX1_Camera)
{
    mDB.setUpMainCameraType(GetParam());
    mDB.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mDB.setUpIgnition(EIgnition::RUN);

    mDB.setAuxCamera(AuxCamera::AUX1);
    mDB.setUpSuppression();
    mDB.setUpSequence();
    mDB.startSequence();
}

INSTANTIATE_TEST_SUITE_P(DT25_CVADAS,
                         DT25_CVADAS_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852_TEST,
                         Values(CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
