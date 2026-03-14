/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_TRSC_CVPM_NCD_Configuration_At_Startup_REF_16476.h"

#include "NCDMain/CarLineBase.h"

using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_CVPM_NCD_Configuration_At_Startup_REF_16476_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
protected:
    void SetUp()
    {
        mDetectTrscCvpmCamera.setUpCarline(GetParam());
        mDetectTrscCvpmCamera.setUpSequence();
    }

protected:
    HDCC_TRSC_CVPM_NCD_Configuration_At_Startup_REF_16476 mDetectTrscCvpmCamera;
};

INSTANTIATE_TEST_CASE_P(CarlineType,
                        HDCC_TRSC_CVPM_NCD_Configuration_At_Startup_REF_16476_TEST,
                        testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));
TEST_P(HDCC_TRSC_CVPM_NCD_Configuration_At_Startup_REF_16476_TEST, detection)
{
    // Check carline type
    ASSERT_NE(dynamic_cast<CarLineBase*>(mDetectTrscCvpmCamera.mNCDCreator.mNCD.get()), nullptr);
    // Check camera type
    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_TRSC_CVPM));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
