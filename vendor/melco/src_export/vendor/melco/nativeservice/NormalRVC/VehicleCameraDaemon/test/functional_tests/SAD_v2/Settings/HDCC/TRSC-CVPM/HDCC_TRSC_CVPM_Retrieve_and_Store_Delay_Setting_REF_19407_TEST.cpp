/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "HDCC_TRSC_CVPM_Retrieve_and_Store_Delay_Setting_REF_19407.h"

using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class HDCC_TRSC_CVPM_Retrieve_and_Store_Delay_Setting_REF_19407_TEST
    : public ::testing::TestWithParam<VehicleLineIdSR22> {
protected:
    void SetUp()
    {
        mDetectTrscCVPMCamera.setUpCarline(GetParam());
        mDetectTrscCVPMCamera.setUpSequence();
    }

    HDCC_TRSC_CVPM_Retrieve_and_Store_Delay_Setting_REF_19407 mDetectTrscCVPMCamera;
};

TEST_P(HDCC_TRSC_CVPM_Retrieve_and_Store_Delay_Setting_REF_19407_TEST,
       retrieveCachedDelaySettingValue)
{
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);

    android::sp<ISettingManager> settingManager{nullptr};
    cameraService->getSettingManager(&settingManager);
    ASSERT_NE(settingManager, nullptr);

    mDetectTrscCVPMCamera.setNoExpectationOfPropertyGet();
    bool isDelayOn{false};

    ASSERT_TRUE(settingManager->getSetting(settingManager->SVC_DELAY_SETTING, &isDelayOn).isOk());
    ASSERT_FALSE(isDelayOn);
}

TEST_P(HDCC_TRSC_CVPM_Retrieve_and_Store_Delay_Setting_REF_19407_TEST, setOldDelaySettingValue)
{
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);

    android::sp<ISettingManager> settingManager{nullptr};
    cameraService->getSettingManager(&settingManager);
    ASSERT_NE(settingManager, nullptr);

    mDetectTrscCVPMCamera.setNoExpectationOfPropertySet();
    bool isDelayOn{false};

    ASSERT_TRUE(settingManager->setSetting(settingManager->SVC_DELAY_SETTING, isDelayOn).isOk());
}

TEST_P(HDCC_TRSC_CVPM_Retrieve_and_Store_Delay_Setting_REF_19407_TEST, setNewDelaySettingValue)
{
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);

    android::sp<ISettingManager> settingManager{nullptr};
    cameraService->getSettingManager(&settingManager);
    ASSERT_NE(settingManager, nullptr);

    mDetectTrscCVPMCamera.setExpectationOfPropertySet(VALUE_ONE);
    bool isDelayOn{true};

    ASSERT_TRUE(settingManager->setSetting(settingManager->SVC_DELAY_SETTING, isDelayOn).isOk());
}

INSTANTIATE_TEST_CASE_P(HDCC_TRSC_CVPM,
                        HDCC_TRSC_CVPM_Retrieve_and_Store_Delay_Setting_REF_19407_TEST,
                        testing::Values(VehicleLineIdSR22::VL_DJ, VehicleLineIdSR22::VL_D2));

}  // namespace com::mitsubishielectric::ahu::normalrvc
