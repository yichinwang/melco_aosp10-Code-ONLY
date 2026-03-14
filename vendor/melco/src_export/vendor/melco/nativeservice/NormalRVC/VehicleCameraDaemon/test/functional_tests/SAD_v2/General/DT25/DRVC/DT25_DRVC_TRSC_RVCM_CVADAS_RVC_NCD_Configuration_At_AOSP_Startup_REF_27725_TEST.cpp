#include "SAD_v2/General/DT25/DRVC/DT25_DRVC_TRSC_RVCM_CVADAS_RVC_NCD_Configuration_At_AOSP_Startup_REF_27725.h"
#include <gtest/gtest.h>

using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_CVADAS_RVC_NCD_Configuration_At_AOSP_Startup_REF_27725_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void TearDown() override { mDetectMainCamera.stopSequence(); }

protected:
    DT25_DRVC_TRSC_RVCM_CVADAS_RVC_NCD_Configuration_At_AOSP_Startup_REF_27725 mDetectMainCamera;
};

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_RVC_NCD_Configuration_At_AOSP_Startup_REF_27725_TEST, test)
{
    mDetectMainCamera.setUpMainCameraType(GetParam());
    mDetectMainCamera.setUpSuppression();
    mDetectMainCamera.setUpSequence();
    mDetectMainCamera.startSequence();
    mDetectMainCamera.setUpAndCheckSettings();

    // Check camera type
    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(GetParam()));
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM_CVADAS_RVC,
    DT25_DRVC_TRSC_RVCM_CVADAS_RVC_NCD_Configuration_At_AOSP_Startup_REF_27725_TEST,
    testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM, CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
