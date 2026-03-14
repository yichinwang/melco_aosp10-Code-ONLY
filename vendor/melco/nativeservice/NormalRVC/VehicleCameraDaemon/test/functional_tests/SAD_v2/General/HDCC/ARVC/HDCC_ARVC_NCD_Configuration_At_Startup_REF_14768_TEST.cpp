/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_ARVC_NCD_Configuration_At_Startup_REF_14768.h"

#include "NCDMain/CarLineBase.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_ARVC_NCD_Configuration_At_Startup_REF_14768_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
protected:
    void SetUp() override
    {
        mDetectHDCCArvc.setUpCarline(GetParam());
        mDetectHDCCArvc.setUpSequence();
        mDetectHDCCArvc.startSequence();

        mDetectHDCCArvc.stopSequence();
    }

protected:
    HDCC_ARVC_NCD_Configuration_At_Startup_REF_14768 mDetectHDCCArvc;
};

INSTANTIATE_TEST_CASE_P(CarlineType,
                        HDCC_ARVC_NCD_Configuration_At_Startup_REF_14768_TEST,
                        testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

TEST_P(HDCC_ARVC_NCD_Configuration_At_Startup_REF_14768_TEST, detection)
{
    // Check carline type
    ASSERT_NE(dynamic_cast<CarLineBase*>(mDetectHDCCArvc.mNCDCreator.mNCD.get()), nullptr);
    // Check camera type
    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_ARVC));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
