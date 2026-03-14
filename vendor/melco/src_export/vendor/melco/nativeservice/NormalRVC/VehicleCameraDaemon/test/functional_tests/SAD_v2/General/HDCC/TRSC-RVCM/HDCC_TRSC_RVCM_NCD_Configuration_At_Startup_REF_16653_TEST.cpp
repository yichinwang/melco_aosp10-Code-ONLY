/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_TRSC_RVCM_NCD_Configuration_At_Startup_REF_16653.h"

#include "NCDMain/CarLineBase.h"

using ::android::binder::Status;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class HDCC_TRSC_RVCM_NCD_Configuration_At_Startup_REF_16653_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
protected:
    void SetUp() override
    {
        // getByte() is called with lots of other PROXIes which are not interested here.
        // But in order not to fail VehicleConfigMock should expect calls with any parameter.
        EXPECT_CALL(mDetectTrscRVCMCamera.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        mDetectTrscRVCMCamera.setUpCarline(GetParam());
        mDetectTrscRVCMCamera.setUpSequence();
    }

protected:
    HDCC_TRSC_RVCM_NCD_Configuration_At_Startup_REF_16653 mDetectTrscRVCMCamera;
};

INSTANTIATE_TEST_CASE_P(CarlineType,
                        HDCC_TRSC_RVCM_NCD_Configuration_At_Startup_REF_16653_TEST,
                        testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

TEST_P(HDCC_TRSC_RVCM_NCD_Configuration_At_Startup_REF_16653_TEST, detection)
{
    // Check carline type
    ASSERT_NE(dynamic_cast<CarLineBase*>(mDetectTrscRVCMCamera.mNCDCreator.mNCD.get()), nullptr);
    // Check camera type
    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_TRSC_RVCM));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
