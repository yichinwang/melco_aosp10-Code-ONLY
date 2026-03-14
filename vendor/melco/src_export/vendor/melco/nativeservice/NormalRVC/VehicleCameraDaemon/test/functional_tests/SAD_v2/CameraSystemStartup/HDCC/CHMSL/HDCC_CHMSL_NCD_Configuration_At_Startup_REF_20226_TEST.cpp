/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_CHMSL_NCD_Configuration_At_Startup_REF_20226.h"

#include "NCDMain/CarLineBase.h"

using namespace ::testing;
using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_CHMSL_NCD_Configuration_At_Startup_REF_20226_TEST
    : public TestWithParam<VehicleLineIdSR22> {
protected:
    void SetUp()
    {
        // getByte() is called with lots of PROXIes which are not interested here.
        // But in order not to fail VehicleConfigMock should expect calls with any parameter.
        EXPECT_CALL(mDetectHDCCChmsl.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        // load backup settings
        EXPECT_CALL(mDetectHDCCChmsl.getAndroidInitMock(), property_get(_, _, _))
            .WillRepeatedly(Return(1));
        EXPECT_CALL(mDetectHDCCChmsl.getAndroidInitMock(), property_set(_, _))
            .WillRepeatedly(Return(1));

        mDetectHDCCChmsl.setUpCarline(GetParam());
        mDetectHDCCChmsl.setUpSequence();
    }

protected:
    HDCC_CHMSL_NCD_Configuration_At_Startup_REF_20226 mDetectHDCCChmsl;
};

TEST_P(HDCC_CHMSL_NCD_Configuration_At_Startup_REF_20226_TEST, detection)
{
    // Check carline type
    ASSERT_NE(dynamic_cast<CarLineBase*>(mDetectHDCCChmsl.mNCDCreator.mNCD.get()), nullptr);
    // Check camera type
    int cameraType{INormalRVCService::CAMTYPE_NOCAM};
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);
    auto res = cameraService->getCameraType(&cameraType);
    EXPECT_EQ(res, Status::ok());
    EXPECT_EQ(cameraType, static_cast<int32_t>(CamType::CT_CHMSL));
}

INSTANTIATE_TEST_CASE_P(CarlineType,
                        HDCC_CHMSL_NCD_Configuration_At_Startup_REF_20226_TEST,
                        testing::Values(VehicleLineIdSR22::VL_D2,
                                        VehicleLineIdSR22::VL_DD,
                                        VehicleLineIdSR22::VL_DF,
                                        VehicleLineIdSR22::VL_DJ,
                                        VehicleLineIdSR22::VL_DP));

}  // namespace com::mitsubishielectric::ahu::normalrvc
