/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraSystem/MockIPowerStateChangedNotifier.h"
#include <AndroidPropertyManager/MockIAndroidInit.h>
#include <Base/MockICmdStorage.h>
#include <ConfigProvider/MockIOptionCamTypeProvider.h>
#include <CpuComInteraction/MockICpuComClient.h>
#include <CpuComInteraction/MockICpuComHandler.h>
#include <Settings/SettingsHolderBuilder.h>

#include <com/mitsubishielectric/ahu/normalrvc/ISettingManager.h>
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const std::string True{"1"};
const std::string False{"0"};

const char* const GUIDELINE_PROPERTY{"persist.NCD.GUIDELINE"};
const char* const STATIC_GUIDELINE_PROPERTY{"persist.NCD.STAT_GUIDELINE"};
const char* const DELAY_PROPERTY{"persist.NCD.DELAY"};

class SettingsHolderBuilderTest : public ::testing::Test {
public:
    SettingsHolderBuilderTest() {}

protected:
    void SetUp() override {}

    MockIAndroidInit mMockIAndroidInit;
    MockICpuComClient mMockICpuComClient;
    MockICmdStorage<common::CpuCommand, ICpuComHandler> mCmdStorage;
    MockIOptionCamTypeProvider mMockIOptionCamTypeProvider;
    MockIPowerStateChangedNotifier mMockIPowerStateChangedNotifier;

    void testSettingValueGet(std::shared_ptr<SettingsHolder> retrievedHolder,
                             ESettingType settingtype,
                             bool expected_value)
    {
        ASSERT_NE(retrievedHolder, nullptr);
        auto varian =
            retrievedHolder->getSetting(settingtype).template get<EVehicleSettingStatus>();

        ASSERT_NE(varian, nullptr);

        auto value = (*varian == EVehicleSettingStatus::ON);
        EXPECT_EQ(value, expected_value);
    }

    void expectSetDefaultValues()
    {
        EXPECT_CALL(mMockIAndroidInit, propertySet(DELAY_PROPERTY, False)).WillOnce(Return(true));

        EXPECT_CALL(mMockIAndroidInit, propertySet(GUIDELINE_PROPERTY, True))
            .WillOnce(Return(true));

        EXPECT_CALL(mMockIAndroidInit, propertySet(STATIC_GUIDELINE_PROPERTY, False))
            .WillOnce(Return(true));
    }
};

TEST_F(SettingsHolderBuilderTest, build_DT_DRVC_defaultValues)
{
    EXPECT_CALL(mMockIAndroidInit, propertyGet(DELAY_PROPERTY, _)).WillOnce(Return(false));

    EXPECT_CALL(mMockIAndroidInit, propertyGet(GUIDELINE_PROPERTY, _)).WillOnce(Return(false));

    EXPECT_CALL(mMockIAndroidInit, propertyGet(STATIC_GUIDELINE_PROPERTY, _))
        .WillOnce(Return(false));

    expectSetDefaultValues();

    SettingsHolderBuilder settingsHolderBuilder(
        CamType::CT_DRVC, CarlineType::CL_DT, mMockIAndroidInit, mMockICpuComClient, mCmdStorage,
        mMockIOptionCamTypeProvider, mMockIPowerStateChangedNotifier);

    std::shared_ptr<SettingsHolder> retrievedHolder = settingsHolderBuilder.build();

    testSettingValueGet(retrievedHolder, static_cast<ESettingType>(ISettingManager::DELAY_SETTING),
                        false);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::GUIDELINE_SETTING), true);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::STATIC_GUIDELINE_SETTING),
                        false);
}

TEST_F(SettingsHolderBuilderTest, build_DT_DRVC_androidValues)
{
    EXPECT_CALL(mMockIAndroidInit, propertyGet(DELAY_PROPERTY, _))
        .WillOnce(DoAll(SetArgReferee<1>(True), Return(true)));

    EXPECT_CALL(mMockIAndroidInit, propertyGet(GUIDELINE_PROPERTY, _))
        .WillOnce(DoAll(SetArgReferee<1>(True), Return(true)));

    EXPECT_CALL(mMockIAndroidInit, propertyGet(STATIC_GUIDELINE_PROPERTY, _))
        .WillOnce(DoAll(SetArgReferee<1>(False), Return(true)));

    SettingsHolderBuilder settingsHolderBuilder(
        CamType::CT_DRVC, CarlineType::CL_DT, mMockIAndroidInit, mMockICpuComClient, mCmdStorage,
        mMockIOptionCamTypeProvider, mMockIPowerStateChangedNotifier);

    std::shared_ptr<SettingsHolder> retrievedHolder = settingsHolderBuilder.build();

    testSettingValueGet(retrievedHolder, static_cast<ESettingType>(ISettingManager::DELAY_SETTING),
                        true);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::GUIDELINE_SETTING), true);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::STATIC_GUIDELINE_SETTING),
                        false);
}

TEST_F(SettingsHolderBuilderTest, build_DJ_DRVC)
{
    EXPECT_CALL(mMockIAndroidInit, propertyGet(DELAY_PROPERTY, _)).WillOnce(Return(false));

    EXPECT_CALL(mMockIAndroidInit, propertyGet(GUIDELINE_PROPERTY, _)).WillOnce(Return(false));

    EXPECT_CALL(mMockIAndroidInit, propertyGet(STATIC_GUIDELINE_PROPERTY, _))
        .WillOnce(Return(false));

    expectSetDefaultValues();

    SettingsHolderBuilder settingsHolderBuilder(
        CamType::CT_DRVC, CarlineType::CL_DJ, mMockIAndroidInit, mMockICpuComClient, mCmdStorage,
        mMockIOptionCamTypeProvider, mMockIPowerStateChangedNotifier);

    std::shared_ptr<SettingsHolder> retrievedHolder = settingsHolderBuilder.build();

    testSettingValueGet(retrievedHolder, static_cast<ESettingType>(ISettingManager::DELAY_SETTING),
                        false);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::GUIDELINE_SETTING), true);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::STATIC_GUIDELINE_SETTING),
                        false);
}

TEST_F(SettingsHolderBuilderTest, build_D2_DRVC_Enable)
{
    EXPECT_CALL(mMockIAndroidInit, propertyGet(DELAY_PROPERTY, _))
        .WillOnce(DoAll(SetArgReferee<1>(False), Return(true)));

    EXPECT_CALL(mMockIAndroidInit, propertyGet(GUIDELINE_PROPERTY, _))
        .WillOnce(DoAll(SetArgReferee<1>(False), Return(true)));

    EXPECT_CALL(mMockIAndroidInit, propertyGet(STATIC_GUIDELINE_PROPERTY, _))
        .WillOnce(DoAll(SetArgReferee<1>(False), Return(true)));

    SettingsHolderBuilder settingsHolderBuilder(
        CamType::CT_DRVC, CarlineType::CL_D2, mMockIAndroidInit, mMockICpuComClient, mCmdStorage,
        mMockIOptionCamTypeProvider, mMockIPowerStateChangedNotifier);

    std::shared_ptr<SettingsHolder> retrievedHolder = settingsHolderBuilder.build();

    testSettingValueGet(retrievedHolder, static_cast<ESettingType>(ISettingManager::DELAY_SETTING),
                        false);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::GUIDELINE_SETTING), false);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::STATIC_GUIDELINE_SETTING),
                        false);

    SettingsVariant variant_on;
    variant_on.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mMockIAndroidInit, propertySet(DELAY_PROPERTY, True)).WillOnce(Return(true));

    EXPECT_CALL(mMockIAndroidInit, propertySet(GUIDELINE_PROPERTY, True)).WillOnce(Return(true));

    EXPECT_CALL(mMockIAndroidInit, propertySet(STATIC_GUIDELINE_PROPERTY, True))
        .WillOnce(Return(true));

    bool status = retrievedHolder->setSetting(
        static_cast<ESettingType>(ISettingManager::DELAY_SETTING), variant_on);
    EXPECT_TRUE(status);

    status = retrievedHolder->setSetting(
        static_cast<ESettingType>(ISettingManager::GUIDELINE_SETTING), variant_on);
    EXPECT_TRUE(status);

    status = retrievedHolder->setSetting(
        static_cast<ESettingType>(ISettingManager::STATIC_GUIDELINE_SETTING), variant_on);
    EXPECT_TRUE(status);
}

TEST_F(SettingsHolderBuilderTest, build_D2_DRVC_Disable)
{
    EXPECT_CALL(mMockIAndroidInit, propertyGet(DELAY_PROPERTY, _))
        .WillOnce(DoAll(SetArgReferee<1>(True), Return(true)));

    EXPECT_CALL(mMockIAndroidInit, propertyGet(GUIDELINE_PROPERTY, _))
        .WillOnce(DoAll(SetArgReferee<1>(True), Return(true)));

    EXPECT_CALL(mMockIAndroidInit, propertyGet(STATIC_GUIDELINE_PROPERTY, _))
        .WillOnce(DoAll(SetArgReferee<1>(True), Return(true)));

    SettingsHolderBuilder settingsHolderBuilder(
        CamType::CT_DRVC, CarlineType::CL_D2, mMockIAndroidInit, mMockICpuComClient, mCmdStorage,
        mMockIOptionCamTypeProvider, mMockIPowerStateChangedNotifier);

    std::shared_ptr<SettingsHolder> retrievedHolder = settingsHolderBuilder.build();

    testSettingValueGet(retrievedHolder, static_cast<ESettingType>(ISettingManager::DELAY_SETTING),
                        true);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::GUIDELINE_SETTING), true);
    testSettingValueGet(retrievedHolder,
                        static_cast<ESettingType>(ISettingManager::STATIC_GUIDELINE_SETTING), true);

    SettingsVariant variant_off;
    variant_off.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);

    EXPECT_CALL(mMockIAndroidInit, propertySet(DELAY_PROPERTY, False)).WillOnce(Return(true));

    EXPECT_CALL(mMockIAndroidInit, propertySet(GUIDELINE_PROPERTY, False)).WillOnce(Return(true));

    EXPECT_CALL(mMockIAndroidInit, propertySet(STATIC_GUIDELINE_PROPERTY, False))
        .WillOnce(Return(true));

    bool status = retrievedHolder->setSetting(
        static_cast<ESettingType>(ISettingManager::DELAY_SETTING), variant_off);
    EXPECT_TRUE(status);

    status = retrievedHolder->setSetting(
        static_cast<ESettingType>(ISettingManager::GUIDELINE_SETTING), variant_off);
    EXPECT_TRUE(status);

    status = retrievedHolder->setSetting(
        static_cast<ESettingType>(ISettingManager::STATIC_GUIDELINE_SETTING), variant_off);
    EXPECT_TRUE(status);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
