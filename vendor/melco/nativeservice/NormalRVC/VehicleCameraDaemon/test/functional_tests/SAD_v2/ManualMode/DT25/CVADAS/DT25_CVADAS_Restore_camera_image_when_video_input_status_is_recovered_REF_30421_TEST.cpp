/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_CVADAS_Activate_Camera_Image_By_Camera_Icon_REF_30427_REF_30606.h"
#include "DT25_CVADAS_Display_blue_screen_when_CVADAS_camera_is_not_connected_REF_30420.h"
#include "DT25_CVADAS_Restore_camera_image_when_video_input_status_is_recovered_REF_30421.h"

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_Restore_camera_image_when_video_input_status_is_recovered_REF_30421_TEST
    : public ::testing::TestWithParam<CamType> {
};

TEST_P(DT25_CVADAS_Restore_camera_image_when_video_input_status_is_recovered_REF_30421_TEST, test_1)
{
    DT25_CVADAS_Restore_camera_image_when_video_input_status_is_recovered_REF_30421<
        DT25_CVADAS_Activate_Camera_Image_By_Camera_Icon_REF_30427_REF_30606>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(GetParam());
    test.setIsQCarCamStartOk(false);
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();
    test.stopSequence();
}

TEST_P(DT25_CVADAS_Restore_camera_image_when_video_input_status_is_recovered_REF_30421_TEST, test_2)
{
    DT25_CVADAS_Restore_camera_image_when_video_input_status_is_recovered_REF_30421<
        DT25_CVADAS_Display_blue_screen_when_CVADAS_camera_is_not_connected_REF_30420>
        test;

    test.setUpIgnition(EIgnition::RUN);
    test.setUpMainCameraType(GetParam());
    test.setUpSuppression();
    test.setUpSequence();
    test.startSequence();
    test.stopSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_CVADAS,
    DT25_CVADAS_Restore_camera_image_when_video_input_status_is_recovered_REF_30421_TEST,
    testing::Values(CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
