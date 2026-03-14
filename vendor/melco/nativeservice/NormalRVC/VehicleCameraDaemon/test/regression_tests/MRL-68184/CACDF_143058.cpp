/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_143058_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_143058_H_

#include <gmock/gmock.h>

#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "Base/Dispatcher/MockIDispatcherFactory.h"
#include <AidlRelated/Mocks/MockIAuxButtonNameListener.h>
#include <AidlRelated/Mocks/MockISettingsListener.h>
#include <AndroidPropertyManager/MockIAndroidInit.h>
#include <Base/MockICmdStorage.h>
#include <Base/MockSubscriptionBase.h>
#include <CameraSystem/MockIPowerStateChangedNotifier.h>
#include <ConfigProvider/MockIOptionCamTypeProvider.h>
#include <CpuComInteraction/MockICpuComClient.h>
#include <CpuComInteraction/MockICpuComHandler.h>

#include "Settings/SettingSubscription/SettingManager.h"
#include "Settings/SettingSubscription/SettingSubscription.h"

#include "Settings/SettingsConstants.h"
#include "Settings/SettingsHolder.h"
#include "Settings/SettingsHolderBuilder.h"
#include "Settings/SettingsUnit.h"

#include "CpuComInteraction/CpuComCmdProcessor.h"

using namespace ::testing;

namespace com::mitsubishielectric::ahu::normalrvc {

const std::vector<uint8_t> DYNAMIC_CHMSL_CENTERLINE_PAYLOAD{0xc0, 1};
const std::vector<uint8_t> DYNAMIC_CHMSL_CENTERLINE_NOTIFICATION_PAYLOAD{0xFF, 1};

class CACDF_143058 : public ::testing::TestWithParam<CarlineType> {
public:
    void SetUp() override
    {
        EXPECT_CALL(mDispatcherFactory, createDispatcher()).WillRepeatedly([]() {
            return std::make_unique<MockDelayIDispatcher>();
        });

        mMockSettingsListener =
            android::sp<MockISettingsListener>(std::make_shared<MockISettingsListener>());
    }

    MockIDispatcherFactory mDispatcherFactory;
    android::sp<MockISettingsListener> mMockSettingsListener;
    MockIAndroidInit mMockIAndroidInit;
    MockICpuComClient mMockICpuComClient;
    MockIOptionCamTypeProvider mMockIOptionCamTypeProvider;
    MockIPowerStateChangedNotifier mMockIPowerStateChangedNotifier;

    CpuComCmdProcessor mCpuComCmdProcessor;
};

TEST_P(CACDF_143058, test)
{
    SettingsUnit settingsUnit(mDispatcherFactory.createDispatcher(),
                              std::make_unique<SettingsHolderBuilder>(
                                  CamType::CT_SVC, GetParam(), mMockIAndroidInit,
                                  mMockICpuComClient, mCpuComCmdProcessor,
                                  mMockIOptionCamTypeProvider, mMockIPowerStateChangedNotifier));

    android::sp<ISettingManager> settingManager;
    settingsUnit.getSettingManager(settingManager);

    ASSERT_NE(settingManager, nullptr);

    settingManager->addSettingsListener(mMockSettingsListener);

    bool returnedDefaultValue;
    settingManager->getSetting(static_cast<int32_t>(ISettingManager::DYNAMIC_CHMSL_CENTERLINE),
                               &returnedDefaultValue);
    EXPECT_TRUE(returnedDefaultValue);

    EXPECT_CALL(mMockICpuComClient, sendCommand(SETTINGS_REQUEST, DYNAMIC_CHMSL_CENTERLINE_PAYLOAD))
        .WillOnce(Return(true));

    // Notify binder client after setSetting
    EXPECT_CALL(*mMockSettingsListener,
                onSettingSet(ISettingManager::DYNAMIC_CHMSL_CENTERLINE,
                             static_cast<bool>(EVehicleSettingStatus::OFF)));
    settingManager->setSetting(static_cast<int32_t>(ISettingManager::DYNAMIC_CHMSL_CENTERLINE),
                               false);

    // Notify binder client after VCPU notification
    EXPECT_CALL(*mMockSettingsListener, onSettingSet(ISettingManager::DYNAMIC_CHMSL_CENTERLINE,
                                                     static_cast<bool>(EVehicleSettingStatus::ON)));

    mCpuComCmdProcessor.processCommand(CHMSL_GUIDELINE_NOTIFICATION,
                                       DYNAMIC_CHMSL_CENTERLINE_NOTIFICATION_PAYLOAD);
}

INSTANTIATE_TEST_CASE_P(CACDF_143058Params,
                        CACDF_143058,
                        testing::Values(CarlineType::CL_DJ,
                                        CarlineType::CL_DF,
                                        CarlineType::CL_DP,
                                        CarlineType::CL_DD,
                                        CarlineType::CL_D2,
                                        CarlineType::CL_DT));

}  // namespace com::mitsubishielectric::ahu::normalrvc

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_143058_H_
