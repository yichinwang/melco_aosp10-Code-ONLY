/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_CVADAS_AUX_Display_blue_screen_upon_pressing_AUX1_AUX2_soft_button_while_AUX1_AUX2_cameras_is_not_connected_REF_30586.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

TEST(
    DT25_CVADAS_AUX_Display_blue_screen_upon_pressing_AUX1_AUX2_soft_button_while_AUX1_AUX2_cameras_is_not_connected_REF_30586_TEST,
    switchFromRVCToAux1)
{
    DT25_CVADAS_AUX_Display_blue_screen_upon_pressing_AUX1_AUX2_soft_button_while_AUX1_AUX2_cameras_is_not_connected_REF_30586<
        DT25_CVADAS_Activate_Camera_Screen_By_ShiftLeverPosition_REF_30370>
        sequence;

    sequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    sequence.setUpMainCameraType(CamType::CT_CVADAS);
    sequence.setOptionalCamera(AuxCamera::AUX1);
    sequence.setAuxActivation(EAuxActivation::FROM_RVC_SCREEN);
    sequence.setUpIgnition(EIgnition::RUN);
    sequence.setUpSuppression();
    sequence.setUpSequence();
    sequence.startSequence();
}

TEST(
    DT25_CVADAS_AUX_Display_blue_screen_upon_pressing_AUX1_AUX2_soft_button_while_AUX1_AUX2_cameras_is_not_connected_REF_30586_TEST,
    switchFromAux1ToAux2)
{
    DT25_CVADAS_AUX_Display_blue_screen_upon_pressing_AUX1_AUX2_soft_button_while_AUX1_AUX2_cameras_is_not_connected_REF_30586<
        DT25_CVADAS_AUX_Activate_AUX1_camera_on_CVADAS_camera_screen_REF_30584>
        sequence;

    sequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    sequence.setUpMainCameraType(CamType::CT_CVADAS);
    sequence.setOptionalCamera(AuxCamera::AUX1);
    sequence.setAuxActivation(EAuxActivation::FROM_AUX_SCREEN);
    sequence.setUpIgnition(EIgnition::RUN);
    sequence.setUpSuppression();
    sequence.setUpSequence();
    sequence.startSequence();
}

TEST(
    DT25_CVADAS_AUX_Display_blue_screen_upon_pressing_AUX1_AUX2_soft_button_while_AUX1_AUX2_cameras_is_not_connected_REF_30586_TEST,
    switchFromAux2ToAux1)
{
    DT25_CVADAS_AUX_Display_blue_screen_upon_pressing_AUX1_AUX2_soft_button_while_AUX1_AUX2_cameras_is_not_connected_REF_30586<
        DT25_CVADAS_AUX_Switch_between_AUX_camera_screens_by_pressing_camera_icon_REF_30585<
            DT25_CVADAS_AUX_Activate_AUX1_camera_on_CVADAS_camera_screen_REF_30584>>
        sequence;

    sequence.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    sequence.setUpMainCameraType(CamType::CT_CVADAS);
    sequence.setOptionalCamera(AuxCamera::AUX2);
    sequence.setAuxActivation(EAuxActivation::FROM_AUX_SCREEN);
    sequence.setUpIgnition(EIgnition::RUN);
    sequence.setUpSuppression();
    sequence.setUpSequence();
    sequence.startSequence();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
