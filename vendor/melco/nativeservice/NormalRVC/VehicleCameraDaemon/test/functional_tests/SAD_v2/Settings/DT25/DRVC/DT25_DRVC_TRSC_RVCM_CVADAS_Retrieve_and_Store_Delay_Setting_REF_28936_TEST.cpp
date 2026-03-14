/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "DT25_DRVC_TRSC_RVCM_CVADAS_Retrieve_and_Store_Delay_Setting_REF_28936.h"

using ::android::binder::Status;

namespace com::mitsubishielectric::ahu::normalrvc {

class DT25_DRVC_TRSC_RVCM_CVADAS_Retrieve_and_Store_Delay_Setting_REF_28936_TEST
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

    DT25_DRVC_TRSC_RVCM_CVADAS_Retrieve_and_Store_Delay_Setting_REF_28936 mDetectMainCamera;
};

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_Retrieve_and_Store_Delay_Setting_REF_28936_TEST,
       retrieveCachedDelaySettingValue)
{
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);

    android::sp<ISettingManager> settingManager{nullptr};
    cameraService->getSettingManager(&settingManager);
    ASSERT_NE(settingManager, nullptr);

    mDetectMainCamera.setNoExpectationOfPropertyGet();
    bool isDelayOn{false};

    ASSERT_TRUE(settingManager->getSetting(settingManager->DELAY_SETTING, &isDelayOn).isOk());
    ASSERT_FALSE(isDelayOn);
}

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_Retrieve_and_Store_Delay_Setting_REF_28936_TEST,
       setOldDelaySettingValue)
{
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);

    android::sp<ISettingManager> settingManager{nullptr};
    cameraService->getSettingManager(&settingManager);
    ASSERT_NE(settingManager, nullptr);

    mDetectMainCamera.setNoExpectationOfPropertySet();
    bool isDelayOn{false};

    ASSERT_TRUE(settingManager->setSetting(settingManager->DELAY_SETTING, isDelayOn).isOk());
}

TEST_P(DT25_DRVC_TRSC_RVCM_CVADAS_Retrieve_and_Store_Delay_Setting_REF_28936_TEST,
       setNewDelaySettingValue)
{
    auto cameraService = getCameraService();
    ASSERT_NE(cameraService, nullptr);

    android::sp<ISettingManager> settingManager{nullptr};
    cameraService->getSettingManager(&settingManager);
    ASSERT_NE(settingManager, nullptr);

    mDetectMainCamera.setExpectationOfPropertySet(VALUE_ONE);
    bool isDelayOn{true};

    ASSERT_TRUE(settingManager->setSetting(settingManager->DELAY_SETTING, isDelayOn).isOk());
}

INSTANTIATE_TEST_CASE_P(DT25_DRVC_TRSC_RVCM_CVADAS,
                        DT25_DRVC_TRSC_RVCM_CVADAS_Retrieve_and_Store_Delay_Setting_REF_28936_TEST,
                        testing::Values(CamType::CT_DRVC,
                                        CamType::CT_TRSC_RVCM,
                                        CamType::CT_CVADAS));

}  // namespace com::mitsubishielectric::ahu::normalrvc
