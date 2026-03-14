/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_AUX_Deactivate_AUX_Camera_Screen_By_Parking_REF_22242_REF_23403.h"

using namespace ::testing;
using ::android::binder::Status;
namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_ARVC_AUX_Deactivate_AUX_Camera_Screen_By_Parking_REF_22242_REF_23403_TEST
    : public TestWithParam<VehicleLineIdSR22> {
protected:
    HDCC_ARVC_AUX_Deactivate_AUX_Camera_Screen_By_Parking_REF_22242_REF_23403 mDeactivateAuxCamera;
};

TEST_P(HDCC_ARVC_AUX_Deactivate_AUX_Camera_Screen_By_Parking_REF_22242_REF_23403_TEST,
       Activated_from_RVC_screen)
{
    mDeactivateAuxCamera.setAuxActivation(EAuxActivation::FROM_RVC_SCREEN);
    mDeactivateAuxCamera.setUpSequence();
    mDeactivateAuxCamera.startSequence();

    mDeactivateAuxCamera.stopSequence();
}

TEST_P(HDCC_ARVC_AUX_Deactivate_AUX_Camera_Screen_By_Parking_REF_22242_REF_23403_TEST,
       Activated_from_app_menu)
{
    mDeactivateAuxCamera.setAuxActivation(EAuxActivation::FROM_APP_MENU);
    mDeactivateAuxCamera.setUpSequence();
    mDeactivateAuxCamera.startSequence();

    mDeactivateAuxCamera.stopSequence();
}

INSTANTIATE_TEST_SUITE_P(
    OptionalCameras,
    HDCC_ARVC_AUX_Deactivate_AUX_Camera_Screen_By_Parking_REF_22242_REF_23403_TEST,
    Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
