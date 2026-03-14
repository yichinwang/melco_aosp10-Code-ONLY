/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_CVADAS_Restore_camera_image_when_video_input_status_is_recovered_REF_30418.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_CVADAS_Restore_camera_image_when_video_input_status_is_recovered_REF_30418_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mSequence.stopSequence(); }

protected:
    DT25_CVADAS_Restore_camera_image_when_video_input_status_is_recovered_REF_30418 mSequence;
};

TEST_P(DT25_CVADAS_Restore_camera_image_when_video_input_status_is_recovered_REF_30418_TEST, test)
{
    mSequence.setUpMainCameraType(GetParam());
    mSequence.setUpIgnition(EIgnition::RUN);
    mSequence.setUpSuppression();
    mSequence.setUpSequence();
    mSequence.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_CVADAS,
    DT25_CVADAS_Restore_camera_image_when_video_input_status_is_recovered_REF_30418_TEST,
    testing::Values(CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
