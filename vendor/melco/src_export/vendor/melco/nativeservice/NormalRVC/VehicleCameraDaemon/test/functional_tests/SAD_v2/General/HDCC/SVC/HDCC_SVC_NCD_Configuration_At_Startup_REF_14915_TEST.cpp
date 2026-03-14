/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_SVC_NCD_Configuration_At_Startup_REF_14915.h"

#include "NCDMain/CarLineBase.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_SVC_NCD_Configuration_At_Startup_REF_14915_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
public:
    void SetUp() override
    {
        mDetectHDCCSvc.setUpCarline(GetParam());
        mDetectHDCCSvc.setUpSequence();
        mDetectHDCCSvc.startSequence();
    }

    void TearDown() override { mDetectHDCCSvc.stopSequence(); }

protected:
    HDCC_SVC_NCD_Configuration_At_Startup_REF_14915 mDetectHDCCSvc;
};

INSTANTIATE_TEST_CASE_P(CarlineType,
                        HDCC_SVC_NCD_Configuration_At_Startup_REF_14915_TEST,
                        testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

TEST_P(HDCC_SVC_NCD_Configuration_At_Startup_REF_14915_TEST, detection)
{
    // Check carline type
    ASSERT_NE(dynamic_cast<CarLineBase*>(mDetectHDCCSvc.mNCDCreator.mNCD.get()), nullptr);
    // Check camera type
    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_SVC));
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
