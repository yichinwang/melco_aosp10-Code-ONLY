/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>
#include <thread>

#include "HDCC_TRSC_RVCM_Retrieve_and_Store_Delay_Setting_REF_19148.h"

using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_TRSC_RVCM_Retrieve_and_Store_Delay_Setting_REF_19148_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
protected:
    void SetUp()
    {
        // getByte() is called with lots of other PROXIes which are not interested here.
        // But in order not to fail VehicleConfigMock should expect calls with any parameter.
        EXPECT_CALL(mDetectTrscRVCMCamera.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        mDetectTrscRVCMCamera.setUpCarline(GetParam());
        mDetectTrscRVCMCamera.setUpSequence();

        // The following delay is for postponing adding new expectations of this test until
        // completing NCD creation in the parent test. It's a kind of an attempt to synchronize
        // access to gmock expectations.
        std::this_thread::sleep_for(100ms);
    }

    HDCC_TRSC_RVCM_Retrieve_and_Store_Delay_Setting_REF_19148 mDetectTrscRVCMCamera;
};

TEST_P(HDCC_TRSC_RVCM_Retrieve_and_Store_Delay_Setting_REF_19148_TEST,
       retrieveCachedDelaySettingValue)
{
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);

    android::sp<ISettingManager> settingManager{nullptr};
    cameraService->getSettingManager(&settingManager);
    ASSERT_NE(settingManager, nullptr);

    mDetectTrscRVCMCamera.setNoExpectationOfPropertyGet();
    bool isDelayOn{false};

    ASSERT_TRUE(settingManager->getSetting(settingManager->DELAY_SETTING, &isDelayOn).isOk());
    ASSERT_FALSE(isDelayOn);
}

TEST_P(HDCC_TRSC_RVCM_Retrieve_and_Store_Delay_Setting_REF_19148_TEST, setOldDelaySettingValue)
{
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);

    android::sp<ISettingManager> settingManager{nullptr};
    cameraService->getSettingManager(&settingManager);
    ASSERT_NE(settingManager, nullptr);

    mDetectTrscRVCMCamera.setNoExpectationOfPropertySet();
    bool isDelayOn{false};

    ASSERT_TRUE(settingManager->setSetting(settingManager->DELAY_SETTING, isDelayOn).isOk());
}

TEST_P(HDCC_TRSC_RVCM_Retrieve_and_Store_Delay_Setting_REF_19148_TEST, setNewDelaySettingValue)
{
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);

    android::sp<ISettingManager> settingManager{nullptr};
    cameraService->getSettingManager(&settingManager);
    ASSERT_NE(settingManager, nullptr);

    mDetectTrscRVCMCamera.setExpectationOfPropertySet(VALUE_ONE);
    bool isDelayOn{true};

    ASSERT_TRUE(settingManager->setSetting(settingManager->DELAY_SETTING, isDelayOn).isOk());
}

INSTANTIATE_TEST_CASE_P(HDCC_TRSC_RVCM,
                        HDCC_TRSC_RVCM_Retrieve_and_Store_Delay_Setting_REF_19148_TEST,
                        testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
