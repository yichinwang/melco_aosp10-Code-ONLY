/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_DRVC_NCD_Configuration_At_Startup_REF_14816.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_DRVC_NCD_Configuration_At_Startup_REF_14816_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
protected:
    void SetUp()
    {
        mDetectHDCCDrvc.setUpCarline(GetParam());
        mDetectHDCCDrvc.setUpSequence();
        mDetectHDCCDrvc.startSequence();
    }

protected:
    HDCC_DRVC_NCD_Configuration_At_Startup_REF_14816 mDetectHDCCDrvc;
};

INSTANTIATE_TEST_CASE_P(CarlineType,
                        HDCC_DRVC_NCD_Configuration_At_Startup_REF_14816_TEST,
                        testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

TEST_P(HDCC_DRVC_NCD_Configuration_At_Startup_REF_14816_TEST, detection)
{
    // Check camera type
    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_DRVC));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
