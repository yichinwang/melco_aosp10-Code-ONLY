/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "SAD_v2/DTC/DT25/DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_MM_REF_29002.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class
    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_MM_REF_29002_TEST
    : public ::testing::TestWithParam<std::tuple<bool, CamType>> {
protected:
    void TearDown() override { test.stopSequence(); }

    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_MM_REF_29002
        test;

    enum { ENABLE_CONDITION, CAM_TYPE };
};

TEST_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_MM_REF_29002_TEST,
    generalTestCase_preview)
{
    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(std::get<CAM_TYPE>(GetParam()));
    test.setEnableCondition(std::get<ENABLE_CONDITION>(GetParam()));
    test.setInputSignal(QCARCAM_INPUT_SIGNAL_VALID);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();
}

TEST_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_MM_REF_29002_TEST,
    generalTestCase_bluescreen)
{
    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(std::get<CAM_TYPE>(GetParam()));
    test.setEnableCondition(std::get<ENABLE_CONDITION>(GetParam()));
    test.setInputSignal(QCARCAM_INPUT_SIGNAL_LOST);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_CVADAS_Process_Video_input_status_on_starting_camera_preview_MM_REF_29002_TEST,
    testing::Combine(testing::Values(true, false),
                     testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM, CamType::CT_CVADAS)));

}  // namespace com::mitsubishielectric::ahu::normalrvc
