/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_AUX_Deactivate_AUX_Camera_Screen_By_GearPosition_REF_22152.h"

using namespace ::testing;
using ::android::binder::Status;
namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_ARVC_AUX_Deactivate_AUX_Camera_Screen_By_GearPosition_REF_22152_TEST
    : public ::testing::Test {
protected:
    HDCC_ARVC_AUX_Deactivate_AUX_Camera_Screen_By_GearPosition_REF_22152 mDeactivateAuxCamera;
};

TEST_F(HDCC_ARVC_AUX_Deactivate_AUX_Camera_Screen_By_GearPosition_REF_22152_TEST,
       Activated_from_RVC_screen)
{
    mDeactivateAuxCamera.setAuxActivation(EAuxActivation::FROM_RVC_SCREEN);
    mDeactivateAuxCamera.setUpSequence();
    mDeactivateAuxCamera.startSequence();

    mDeactivateAuxCamera.stopSequence();
}

TEST_F(HDCC_ARVC_AUX_Deactivate_AUX_Camera_Screen_By_GearPosition_REF_22152_TEST,
       Activated_from_app_menu)
{
    mDeactivateAuxCamera.setAuxActivation(EAuxActivation::FROM_APP_MENU);
    mDeactivateAuxCamera.setUpSequence();
    mDeactivateAuxCamera.startSequence();

    mDeactivateAuxCamera.stopSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc