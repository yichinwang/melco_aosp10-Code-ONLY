/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "SAD_v2/DTC/DT25/DT25_CVADAS_AUX_Process_Video_input_status_on_new_status_received_from_driver_REF_30762.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_AUX_Process_Video_input_status_on_new_status_received_from_driver_REF_30762_TEST
    : public ::testing::TestWithParam<std::tuple<bool, AuxCamera>> {
protected:
    enum { ENABLE_CONDITION = 0 };
};

TEST_P(DT25_CVADAS_AUX_Process_Video_input_status_on_new_status_received_from_driver_REF_30762_TEST,
       activate_on_svadas_screen)
{
    DT25_CVADAS_AUX_Process_Video_input_status_on_new_status_received_from_driver_REF_30762<
        DT25_CVADAS_AUX_Activate_AUX1_camera_on_CVADAS_camera_screen_REF_30584>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(CamType::CT_CVADAS);
    test.setEnableCondition(std::get<ENABLE_CONDITION>(GetParam()));
    test.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    test.setInputSignal(QCARCAM_INPUT_SIGNAL_VALID);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();

    test.stopSequence();
}

TEST_P(DT25_CVADAS_AUX_Process_Video_input_status_on_new_status_received_from_driver_REF_30762_TEST,
       activate_by_camera_icon)
{
    DT25_CVADAS_AUX_Process_Video_input_status_on_new_status_received_from_driver_REF_30762<
        DT25_DRVC_TRSC_RVCM_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(CamType::CT_CVADAS);
    test.setEnableCondition(std::get<ENABLE_CONDITION>(GetParam()));
    test.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    test.setAuxCamera(std::get<AuxCamera>(GetParam()));
    test.setInputSignal(QCARCAM_INPUT_SIGNAL_VALID);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();

    test.stopSequence();
}

TEST_P(DT25_CVADAS_AUX_Process_Video_input_status_on_new_status_received_from_driver_REF_30762_TEST,
       activate_from_rvc_screen)
{
    DT25_CVADAS_AUX_Process_Video_input_status_on_new_status_received_from_driver_REF_30762<
        DT25_CVADAS_AUX_Activate_AUX1_camera_from_RVC_screen_REF_29852>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(CamType::CT_CVADAS);
    test.setEnableCondition(std::get<ENABLE_CONDITION>(GetParam()));
    test.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    test.setAuxCamera(std::get<AuxCamera>(GetParam()));
    test.setInputSignal(QCARCAM_INPUT_SIGNAL_VALID);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();

    test.stopSequence();
}

TEST_P(DT25_CVADAS_AUX_Process_Video_input_status_on_new_status_received_from_driver_REF_30762_TEST,
       switch_between_aux_cameras_manual_mode)
{
    DT25_CVADAS_AUX_Process_Video_input_status_on_new_status_received_from_driver_REF_30762<
        DT25_CVADAS_AUX_Switch_between_AUX2_and_AUX1_camera_screens_REF_29854<
            DT25_CVADAS_AUX_Activate_AUX1_or_AUX2_camera_by_camera_icon_from_App_menu_REF_29796>>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(CamType::CT_CVADAS);
    test.setEnableCondition(std::get<ENABLE_CONDITION>(GetParam()));
    test.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    test.setInputSignal(QCARCAM_INPUT_SIGNAL_VALID);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();

    test.stopSequence();
}

TEST_P(DT25_CVADAS_AUX_Process_Video_input_status_on_new_status_received_from_driver_REF_30762_TEST,
       switch_between_aux_cameras_automatic_mode)
{
    DT25_CVADAS_AUX_Process_Video_input_status_on_new_status_received_from_driver_REF_30762<
        DT25_CVADAS_AUX_Switch_between_AUX_camera_screens_by_pressing_camera_icon_REF_30585<
            DT25_CVADAS_AUX_Activate_AUX1_camera_on_CVADAS_camera_screen_REF_30584>>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(CamType::CT_CVADAS);
    test.setEnableCondition(std::get<ENABLE_CONDITION>(GetParam()));
    test.setProxiAuxiliaryCamera(OPTION_CAMERA_TYPE_PRESENT);
    test.setInputSignal(QCARCAM_INPUT_SIGNAL_VALID);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();

    test.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_CVADAS,
    DT25_CVADAS_AUX_Process_Video_input_status_on_new_status_received_from_driver_REF_30762_TEST,
    testing::Combine(testing::Values(true, false),
                     testing::Values(AuxCamera::AUX1, AuxCamera::AUX2)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
