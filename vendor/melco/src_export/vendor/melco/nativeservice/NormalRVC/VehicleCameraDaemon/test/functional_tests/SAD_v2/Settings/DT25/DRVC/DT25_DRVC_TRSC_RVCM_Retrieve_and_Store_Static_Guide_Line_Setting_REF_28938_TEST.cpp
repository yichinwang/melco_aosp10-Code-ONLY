/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_DRVC_TRSC_RVCM_Retrieve_and_Store_Static_Guide_Line_Setting_REF_28938.h"

using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_Retrieve_and_Store_Static_Guide_Line_Setting_REF_28938_TEST
    : public ::testing::TestWithParam<CamType> {
protected:
    void SetUp()
    {
        // getByte() is called with lots of other PROXIes which are not interested
        // here. But in order not to fail VehicleConfigMock should expect calls with
        // any parameter.
        EXPECT_CALL(mDetectMainCamera.getVehicleConfigMock(), getByte(_, _))
            .WillRepeatedly(Return(common::ERR_SUCCESS));

        mDetectMainCamera.setUpMainCameraType(GetParam());
        mDetectMainCamera.setUpSuppression();
        mDetectMainCamera.setUpSequence();
        mDetectMainCamera.startSequence();
        mDetectMainCamera.setUpAndCheckSettings();
    }

    DT25_DRVC_TRSC_RVCM_Retrieve_and_Store_Static_Guide_Line_Setting_REF_28938 mDetectMainCamera;
};

TEST_P(DT25_DRVC_TRSC_RVCM_Retrieve_and_Store_Static_Guide_Line_Setting_REF_28938_TEST,
       retrieveCachedStaticGuideLineSettingValue)
{
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);

    android::sp<ISettingManager> settingManager{nullptr};
    cameraService->getSettingManager(&settingManager);
    ASSERT_NE(settingManager, nullptr);

    mDetectMainCamera.setNoExpectationOfPropertyGet();
    bool isStaticGuideLineSettingValueOn{false};

    ASSERT_TRUE(
        settingManager
            ->getSetting(settingManager->STATIC_GUIDELINE_SETTING, &isStaticGuideLineSettingValueOn)
            .isOk());
    ASSERT_FALSE(isStaticGuideLineSettingValueOn);
}

TEST_P(DT25_DRVC_TRSC_RVCM_Retrieve_and_Store_Static_Guide_Line_Setting_REF_28938_TEST,
       setOldStaticGuideLineSettingValue)
{
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);

    android::sp<ISettingManager> settingManager{nullptr};
    cameraService->getSettingManager(&settingManager);
    ASSERT_NE(settingManager, nullptr);

    mDetectMainCamera.setNoExpectationOfPropertySet();
    bool isStaticGuideLineSettingValueOn{false};

    ASSERT_TRUE(
        settingManager
            ->setSetting(settingManager->STATIC_GUIDELINE_SETTING, isStaticGuideLineSettingValueOn)
            .isOk());
}

TEST_P(DT25_DRVC_TRSC_RVCM_Retrieve_and_Store_Static_Guide_Line_Setting_REF_28938_TEST,
       setNewStaticGuideLineSettingValue)
{
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);

    android::sp<ISettingManager> settingManager{nullptr};
    cameraService->getSettingManager(&settingManager);
    ASSERT_NE(settingManager, nullptr);

    mDetectMainCamera.setExpectationOfPropertySet(VALUE_ONE);
    bool isStaticGuideLineSettingValueOn{true};

    ASSERT_TRUE(
        settingManager
            ->setSetting(settingManager->STATIC_GUIDELINE_SETTING, isStaticGuideLineSettingValueOn)
            .isOk());
}

INSTANTIATE_TEST_CASE_P(
    DT25_DRVC_TRSC_RVCM,
    DT25_DRVC_TRSC_RVCM_Retrieve_and_Store_Static_Guide_Line_Setting_REF_28938_TEST,
    testing::Values(CamType::CT_DRVC, CamType::CT_TRSC_RVCM));

}  // namespace com::mitsubishielectric::ahu::normalrvc
