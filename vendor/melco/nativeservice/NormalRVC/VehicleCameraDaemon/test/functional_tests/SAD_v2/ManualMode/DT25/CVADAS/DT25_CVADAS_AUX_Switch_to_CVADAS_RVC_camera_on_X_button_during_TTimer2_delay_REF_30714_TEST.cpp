/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_CVADAS_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852.h"
#include "DT25_CVADAS_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796.h"
#include "DT25_CVADAS_AUX_Switch_to_CVADAS_RVC_camera_on_X_button_during_TTimer2_delay_REF_30714.h"
#include "SAD_v2/AutoMode/DT25/CVADAS/DT25_CVADAS_AUX_Activate_AUX1_camera_on_CVADAS_camera_screen_REF_30584.h"
#include "SAD_v2/FunctionalTestsEnums.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {
class DT25_CVADAS_AUX_Switch_to_CVADAS_RVC_camera_on_X_button_during_TTimer2_delay_REF_30714_TEST
    : public ::testing::Test {
};

TEST_F(DT25_CVADAS_AUX_Switch_to_CVADAS_RVC_camera_on_X_button_during_TTimer2_delay_REF_30714_TEST,
       AUX1_Activated_By_Camera_Icon_From_AppMenu)
{
    DT25_CVADAS_AUX_Switch_to_CVADAS_RVC_camera_on_X_button_during_TTimer2_delay_REF_30714<
        DT25_CVADAS_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796>
        mSequence;

    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpMainCameraType(CamType::CT_CVADAS);
    mSequence.setAuxCamera(AuxCamera::AUX1);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setCameraStartedMode(EAuxActivation::FROM_APP_MENU);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
    mSequence.stopSequence();
}

TEST_F(DT25_CVADAS_AUX_Switch_to_CVADAS_RVC_camera_on_X_button_during_TTimer2_delay_REF_30714_TEST,
       AUX2_Activated_By_Camera_Icon_From_AppMenu)
{
    DT25_CVADAS_AUX_Switch_to_CVADAS_RVC_camera_on_X_button_during_TTimer2_delay_REF_30714<
        DT25_CVADAS_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796>
        mSequence;

    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpMainCameraType(CamType::CT_CVADAS);
    mSequence.setAuxCamera(AuxCamera::AUX2);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setCameraStartedMode(EAuxActivation::FROM_APP_MENU);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
    mSequence.stopSequence();
}

TEST_F(DT25_CVADAS_AUX_Switch_to_CVADAS_RVC_camera_on_X_button_during_TTimer2_delay_REF_30714_TEST,
       AUX1_Activated_By_Camera_Icon_From_RVC)
{
    DT25_CVADAS_AUX_Switch_to_CVADAS_RVC_camera_on_X_button_during_TTimer2_delay_REF_30714<
        DT25_CVADAS_AUX_Activate_AUX1_camera_on_CVADAS_camera_screen_REF_30584>
        mSequence;

    mSequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    mSequence.setUpMainCameraType(CamType::CT_CVADAS);
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setCameraStartedMode(EAuxActivation::FROM_RVC_SCREEN);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
    mSequence.stopSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
