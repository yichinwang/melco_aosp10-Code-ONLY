/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "SAD_v2/DTC/DT25/DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_REF_28717.h"
#include "SAD_v2/ManualMode/DT25/DRVC/DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class
    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_REF_28717_TEST
    : public ::testing::TestWithParam<std::tuple<bool, CamType>> {
protected:
    enum { ENABLE_CONDITION, CAM_TYPE };
};

TEST_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_REF_28717_TEST,
    generalTestCase_preview_AM)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_REF_28717<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(std::get<CAM_TYPE>(GetParam()));
    test.setEnableCondition(std::get<ENABLE_CONDITION>(GetParam()));
    test.setInputSignal(QCARCAM_INPUT_SIGNAL_VALID);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();

    test.stopSequence();
}

TEST_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_REF_28717_TEST,
    generalTestCase_bluescreen_AM)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_REF_28717<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Screen_By_ShiftLeverPosition_REF_27502>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(std::get<CAM_TYPE>(GetParam()));
    test.setEnableCondition(std::get<ENABLE_CONDITION>(GetParam()));
    test.setInputSignal(QCARCAM_INPUT_SIGNAL_LOST);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();

    test.stopSequence();
}

TEST_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_REF_28717_TEST,
    generalTestCase_preview_MM)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_REF_28717<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(std::get<CAM_TYPE>(GetParam()));
    test.setEnableCondition(std::get<ENABLE_CONDITION>(GetParam()));
    test.setInputSignal(QCARCAM_INPUT_SIGNAL_VALID);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();

    test.stopSequence();
}

TEST_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_REF_28717_TEST,
    generalTestCase_bluescreen_MM)
{
    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_REF_28717<
        DT25_DRVC_TRSC_RVCM_Activate_Camera_Image_By_Camera_Icon_REF_27571>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(std::get<CAM_TYPE>(GetParam()));
    test.setEnableCondition(std::get<ENABLE_CONDITION>(GetParam()));
    test.setInputSignal(QCARCAM_INPUT_SIGNAL_LOST);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();

    test.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_CVADAS,
    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_REF_28717_TEST,
    testing::Combine(testing::Values(true, false),
                     testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM, CamType::CT_CVADAS)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
