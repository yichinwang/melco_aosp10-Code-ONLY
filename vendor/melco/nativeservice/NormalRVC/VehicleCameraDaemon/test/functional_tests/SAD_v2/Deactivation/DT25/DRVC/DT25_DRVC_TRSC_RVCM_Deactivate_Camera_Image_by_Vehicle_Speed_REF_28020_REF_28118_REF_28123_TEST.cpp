/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_Deactivate_Camera_Image_by_Vehicle_Speed_REF_28020_REF_28118_REF_28123.h"
#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class
    DT25_DRVC_TRSC_RVCM_Deactivate_Camera_Image_by_Vehicle_Speed_REF_28020_REF_28118_REF_28123_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mDeactivateByButton.stopSequence(); }

    DT25_DRVC_TRSC_RVCM_Deactivate_Camera_Image_by_Vehicle_Speed_REF_28020_REF_28118_REF_28123
        mDeactivateByButton;
};

TEST_P(
    DT25_DRVC_TRSC_RVCM_Deactivate_Camera_Image_by_Vehicle_Speed_REF_28020_REF_28118_REF_28123_TEST,
    REF_28020_and_REF_28123)
{
    mDeactivateByButton.setUpMainCameraType(GetParam());
    mDeactivateByButton.setResetTimerBeforeExpired(false);
    mDeactivateByButton.setUpSuppression();
    mDeactivateByButton.setUpSequence();
    mDeactivateByButton.startSequence();
}

TEST_P(
    DT25_DRVC_TRSC_RVCM_Deactivate_Camera_Image_by_Vehicle_Speed_REF_28020_REF_28118_REF_28123_TEST,
    REF_28118)
{
    mDeactivateByButton.setUpMainCameraType(GetParam());
    mDeactivateByButton.setResetTimerBeforeExpired(true);
    mDeactivateByButton.setUpSuppression();
    mDeactivateByButton.setUpSequence();
    mDeactivateByButton.startSequence();
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Deactivate_Camera_Image_by_Vehicle_Speed_REF_28020_REF_28118_REF_28123_TEST,
    testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc