/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_139624_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_139624_H_

#include <chrono>
#include <gtest/gtest.h>
#include <thread>

#include "CameraSystem/MockIPowerStateChangedNotifier.h"
#include "Settings/DataHandlers/VcpuSettingHandlerWithCommunication.h"
#include "Settings/DataHandlers/VcpuSettingRequest.h"
#include "Settings/ESettingType.h"
#include "Settings/MockISettingChangeListener.h"
#include "Settings/SettingsConstants.h"
#include <AndroidPropertyManager/MockIAndroidInit.h>

using namespace ::testing;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const ESettingType SVC_setting{ESettingType::SVC_GUIDELINE};
const ESettingType FFC_setting{ESettingType::FFC_GUIDELINE};
const ESettingType CHMSL_setting{ESettingType::DYNAMIC_CHMSL_CENTERLINE};
const EVehicleSettingStatus defaultSettingStatus{EVehicleSettingStatus::ON};

class CACDF_139624 {
public:
    CACDF_139624()
        : mMockISettingChangeListener{std::make_shared<MockISettingChangeListener>()}
        , mSettingChangeListener{mMockISettingChangeListener.get()}
        , mSvcVcpuHandler{std::make_unique<VcpuSettingHandlerWithCommunication>(
              SVC_setting,
              mMockIAndroidInit,
              "propertyName",
              defaultSettingStatus,
              HDCC_SVC_DYNAMIC_GUIDELINE_INDEX,
              mMockISettingChangeListener)}
        , mFfcVcpuHandler{std::make_unique<VcpuSettingRequest>(FFC_setting,
                                                               HDCC_FFC_DYNAMIC_GUIDELINE_INDEX,
                                                               defaultSettingStatus,
                                                               mMockISettingChangeListener)}
        , mChmslVcpuHandler{std::make_unique<VcpuSettingRequest>(CHMSL_setting,
                                                                 CHMSL_D_DYNAMIC_GUIDELINE_INDEX,
                                                                 defaultSettingStatus,
                                                                 mMockISettingChangeListener)}
    {
    }

    void setUpSequence()
    {
        using namespace std::chrono_literals;

        ASSERT_NE(mSvcVcpuHandler, nullptr);
        ASSERT_NE(mFfcVcpuHandler, nullptr);
        ASSERT_NE(mChmslVcpuHandler, nullptr);

        mSvcVcpuHandler->addHandler(*mSettingChangeListener);
        mFfcVcpuHandler->addHandler(*mSettingChangeListener);
        mChmslVcpuHandler->addHandler(*mSettingChangeListener);

        EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(SVC_setting, _)).Times(2);
        mSvcVcpuHandler->onPowerStateChanged(true);
        std::this_thread::sleep_for(10ms);

        EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(FFC_setting, _)).Times(1);
        mFfcVcpuHandler->onPowerStateChanged(true);
        std::this_thread::sleep_for(10ms);

        EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(CHMSL_setting, _)).Times(1);
        mChmslVcpuHandler->onPowerStateChanged(true);
        std::this_thread::sleep_for(10ms);
    }

    MockIAndroidInit mMockIAndroidInit;

    std::shared_ptr<MockISettingChangeListener> mMockISettingChangeListener;
    ISettingChangeListener* mSettingChangeListener;

    std::unique_ptr<VcpuSettingHandlerWithCommunication> mSvcVcpuHandler;
    std::unique_ptr<VcpuSettingRequest> mFfcVcpuHandler;
    std::unique_ptr<VcpuSettingRequest> mChmslVcpuHandler;
};

TEST(CACDF_139624, test)
{
    CACDF_139624 testSuite;

    testSuite.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_139624_H_
