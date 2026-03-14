/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_XButton_on_bluescreen.h"
#include <gtest/gtest.h>

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_XButton_on_bluescreen_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mDeactivateByButton.stopSequence(); }

    DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_XButton_on_bluescreen mDeactivateByButton;
};

TEST_P(DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_XButton_on_bluescreen_TEST, test)
{
    mDeactivateByButton.setUpMainCameraType(GetParam());
    mDeactivateByButton.setUpSuppression();
    mDeactivateByButton.setEnableCondition(true);
    mDeactivateByButton.setIsQCarCamStartOk(false);
    mDeactivateByButton.setUpSequence();
    mDeactivateByButton.startSequence();
}

INSTANTIATE_TEST_CASE_P(DT25_DRVC_TRSC_RVCM,
                        DT25_DRVC_TRSC_RVCM_Deactivate_RVC_Image_By_XButton_on_bluescreen_TEST,
                        testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc
