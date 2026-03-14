/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_143765_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_143765_H_

#include "CameraSystem/MockIPowerStateChangedNotifier.h"
#include "CpuComInteraction/CpuComCmdProcessor.h"
#include "Settings/SettingsConstants.h"
#include <AndroidPropertyManager/MockIAndroidInit.h>
#include <ConfigProvider/MockIOptionCamTypeProvider.h>
#include <CpuComInteraction/MockICpuComClient.h>
#include <CpuComInteraction/MockICpuComHandler.h>
#include <Settings/SettingsHolderBuilder.h>

#include <com/mitsubishielectric/ahu/normalrvc/ISettingManager.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace {
const char* const DELAY_PROPERTY{"persist.NCD.DELAY"};
const char* const CHMSL_GUIDELINE_PROPERTY{"persist.NCD.CHMSL_GUIDELINE"};
const std::vector<uint8_t> FFC_GUIDELINE_NOTIFICATION_PAYLOAD{0x1, 0x0};
const std::vector<uint8_t> SVC_GUIDELINE_NOTIFICATION_PAYLOAD{0x0, 0x0};
const std::vector<uint8_t> DYNAMIC_CHMSL_CENTERLINE_NOTIFICATION_PAYLOAD{0x1, 0x0};
const std::vector<uint8_t> DYNAMIC_CHMSL_CENTERLINE_PAYLOAD{0xc0, 0x2};
const std::vector<uint8_t> FFC_GRIDLINE_PAYLOAD{0xa6, 0x2};
}  // namespace

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CACDF_143765 : public ::testing::TestWithParam<CarlineType> {
public:
    CACDF_143765() {}
    void SetUp() override
    {
        EXPECT_CALL(mMockIPowerStateChangedNotifier, addListener(_)).WillRepeatedly(Return(false));
        EXPECT_CALL(mMockIOptionCamTypeProvider, getOrderedOptionCameras())
            .WillRepeatedly(Return(std::vector<EOptionCamType>{}));
        EXPECT_CALL(mMockIAndroidInit, propertyGet(DELAY_PROPERTY, _)).WillOnce(Return(false));
        EXPECT_CALL(mMockIAndroidInit, propertySet(DELAY_PROPERTY, "0")).WillOnce(Return(true));
        EXPECT_CALL(mMockIAndroidInit, propertySet(GUIDELINE_PROPERTY, _))
            .WillRepeatedly(Return(true));
        EXPECT_CALL(mMockIAndroidInit, propertySet(FFC_GUIDELINE_PROPERTY, _))
            .WillRepeatedly(Return(true));
        EXPECT_CALL(mMockIAndroidInit, propertySet(DYNAMIC_CHMSL_CENTERLINE_PROPERTY, _))
            .WillRepeatedly(Return(true));
    }

    MockIAndroidInit mMockIAndroidInit;
    MockICpuComClient mMockICpuComClient;
    MockIOptionCamTypeProvider mMockIOptionCamTypeProvider;
    MockIPowerStateChangedNotifier mMockIPowerStateChangedNotifier;
    CpuComCmdProcessor mCmdStorage;

    void testSettingValueGet(std::shared_ptr<SettingsHolder> retrievedHolder,
                             ESettingType settingtype,
                             bool expected_value)
    {
        ASSERT_NE(retrievedHolder, nullptr);
        auto variant =
            retrievedHolder->getSetting(settingtype).template get<EVehicleSettingStatus>();

        ASSERT_NE(variant, nullptr);

        auto value = (*variant == EVehicleSettingStatus::ON);
        EXPECT_EQ(value, expected_value);
    }
};

TEST_F(CACDF_143765, cameraType_TRSC_CVPM_carline_DT_check_settings_values)
{
    SettingsHolderBuilder settingsHolderBuilder(
        CamType::CT_TRSC_CVPM, CarlineType::CL_DT, mMockIAndroidInit, mMockICpuComClient,
        mCmdStorage, mMockIOptionCamTypeProvider, mMockIPowerStateChangedNotifier);

    // emulating scenario when settings was not previosly saved to backup
    EXPECT_CALL(mMockIAndroidInit, propertyGet(GUIDELINE_PROPERTY, _)).WillOnce(Return(false));
    EXPECT_CALL(mMockIAndroidInit, propertyGet(FFC_GUIDELINE_PROPERTY, _)).WillOnce(Return(false));
    EXPECT_CALL(mMockIAndroidInit, propertyGet(DYNAMIC_CHMSL_CENTERLINE_PROPERTY, _))
        .WillOnce(Return(false));

    std::shared_ptr<SettingsHolder> retrievedHolder = settingsHolderBuilder.build();

    // check if proper settings values was set
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::SVC_DELAY_SETTING), false);

    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::SVC_GUIDELINE_SETTING), true);

    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::FRONT_GUIDELINE_SETTING), true);

    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::DYNAMIC_CHMSL_CENTERLINE), true);

    // emulating receiving new settings data from V-CPU and check if settings was changed
    mCmdStorage.processCommand(HDCC_GUIDELINE_NOTIFICATION, SVC_GUIDELINE_NOTIFICATION_PAYLOAD);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::SVC_GUIDELINE_SETTING), false);

    mCmdStorage.processCommand(HDCC_GUIDELINE_NOTIFICATION, FFC_GUIDELINE_NOTIFICATION_PAYLOAD);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::FRONT_GUIDELINE_SETTING), false);

    mCmdStorage.processCommand(CHMSL_GUIDELINE_NOTIFICATION,
                               DYNAMIC_CHMSL_CENTERLINE_NOTIFICATION_PAYLOAD);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::DYNAMIC_CHMSL_CENTERLINE),
                        false);

    // check if sending correct V-CPU data in case of settings change
    EXPECT_CALL(mMockICpuComClient,
                sendCommand(SETTINGS_REQUEST, DYNAMIC_CHMSL_CENTERLINE_PAYLOAD));

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    retrievedHolder->setSetting(
        static_cast<ESettingType>(ISettingManager::DYNAMIC_CHMSL_CENTERLINE), std::move(variant));

    EXPECT_CALL(mMockICpuComClient, sendCommand(SETTINGS_REQUEST, FFC_GRIDLINE_PAYLOAD));

    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    retrievedHolder->setSetting(static_cast<ESettingType>(ISettingManager::FRONT_GUIDELINE_SETTING),
                                std::move(variant));
}

TEST_P(CACDF_143765, cameraType_SVC_check_settings_values)
{
    auto carLine = GetParam();

    SettingsHolderBuilder settingsHolderBuilder(
        CamType::CT_SVC, carLine, mMockIAndroidInit, mMockICpuComClient, mCmdStorage,
        mMockIOptionCamTypeProvider, mMockIPowerStateChangedNotifier);

    // emulating scenario when settings was not previosly saved to backup
    EXPECT_CALL(mMockIAndroidInit, propertyGet(GUIDELINE_PROPERTY, _)).WillOnce(Return(false));
    EXPECT_CALL(mMockIAndroidInit, propertyGet(FFC_GUIDELINE_PROPERTY, _)).WillOnce(Return(false));
    EXPECT_CALL(mMockIAndroidInit, propertyGet(DYNAMIC_CHMSL_CENTERLINE_PROPERTY, _))
        .WillOnce(Return(false));

    // check if CHMSL_GUIDELINE property was not set(this setting was removed in fix)
    EXPECT_CALL(mMockIAndroidInit, propertySet(CHMSL_GUIDELINE_PROPERTY, _)).Times(0);

    std::shared_ptr<SettingsHolder> retrievedHolder = settingsHolderBuilder.build();

    // check if proper default settings values was set
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::SVC_DELAY_SETTING), false);

    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::SVC_GUIDELINE_SETTING), true);

    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::FRONT_GUIDELINE_SETTING), true);

    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::DYNAMIC_CHMSL_CENTERLINE), true);

    // emulating receiving new settings data from V-CPU and check if settings was changed
    mCmdStorage.processCommand(HDCC_GUIDELINE_NOTIFICATION, SVC_GUIDELINE_NOTIFICATION_PAYLOAD);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::SVC_GUIDELINE_SETTING), false);

    mCmdStorage.processCommand(HDCC_GUIDELINE_NOTIFICATION, FFC_GUIDELINE_NOTIFICATION_PAYLOAD);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::FRONT_GUIDELINE_SETTING), false);

    mCmdStorage.processCommand(CHMSL_GUIDELINE_NOTIFICATION,
                               DYNAMIC_CHMSL_CENTERLINE_NOTIFICATION_PAYLOAD);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::DYNAMIC_CHMSL_CENTERLINE),
                        false);

    // check if sending correct V-CPU data in case of settings change
    EXPECT_CALL(mMockICpuComClient,
                sendCommand(SETTINGS_REQUEST, DYNAMIC_CHMSL_CENTERLINE_PAYLOAD));

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    retrievedHolder->setSetting(
        static_cast<ESettingType>(ISettingManager::DYNAMIC_CHMSL_CENTERLINE), std::move(variant));

    EXPECT_CALL(mMockICpuComClient, sendCommand(SETTINGS_REQUEST, FFC_GRIDLINE_PAYLOAD));

    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    retrievedHolder->setSetting(static_cast<ESettingType>(ISettingManager::FRONT_GUIDELINE_SETTING),
                                std::move(variant));
}

INSTANTIATE_TEST_CASE_P(CACDF_143765_Carlines_DJ_D2_DP_DF_DD,
                        CACDF_143765,
                        testing::Values(CarlineType::CL_DJ,
                                        CarlineType::CL_D2,
                                        CarlineType::CL_DP,
                                        CarlineType::CL_DF,
                                        CarlineType::CL_DD));

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_143765_H_