/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#ifndef com_mitsubishielectric_ahu_normalrvc_CACDF_145051_H_
#define com_mitsubishielectric_ahu_normalrvc_CACDF_145051_H_

#include "AndroidPropertyManager/MockIAndroidInit.h"
#include "CameraSystem/MockIPowerStateChangedNotifier.h"
#include "Settings/DataHandlers/AndroidPropertyHandlerWithVcpuRequest.h"
#include "Settings/ESettingType.h"
#include "Settings/MockISettingChangeListener.h"
#include "Settings/SettingsConstants.h"

#include <gtest/gtest.h>
#include <qcarcam_types.h>

#include <chrono>
#include <memory>
#include <thread>

using namespace ::testing;
using namespace std::chrono_literals;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const ESettingType Guideline_setting{ESettingType::DYNAMIC_GUIDELINE};
const EVehicleSettingStatus defaultSettingStatus{EVehicleSettingStatus::ON};

class CACDF_145051 {
public:
    CACDF_145051()
        : mMockISettingChangeListener{std::make_shared<MockISettingChangeListener>()}
        , mSettingChangeListener{mMockISettingChangeListener.get()}
        , mDynamicGuidelineHandler{
              std::make_unique<AndroidPropertyHandlerWithVcpuRequest>(Guideline_setting,
                                                                      mAndroidInit,
                                                                      GUIDELINE_PROPERTY,
                                                                      defaultSettingStatus,
                                                                      mMockISettingChangeListener)}
    {
    }

    void setUpSequence()
    {
        using namespace std::chrono_literals;

        ASSERT_NE(mMockISettingChangeListener, nullptr);
        ASSERT_NE(mDynamicGuidelineHandler, nullptr);

        mDynamicGuidelineHandler->addHandler(*mSettingChangeListener);

        EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(Guideline_setting, _)).Times(2);
        mDynamicGuidelineHandler->onPowerStateChanged(true);
        std::this_thread::sleep_for(10ms);
    }

    std::shared_ptr<MockISettingChangeListener> mMockISettingChangeListener;
    ISettingChangeListener* mSettingChangeListener;

    MockIAndroidInit mAndroidInit;
    std::unique_ptr<AndroidPropertyHandlerWithVcpuRequest> mDynamicGuidelineHandler;
};

TEST(CACDF_145051, test)
{
    CACDF_145051 testSuite;

    testSuite.setUpSequence();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

#endif  // com_mitsubishielectric_ahu_normalrvc_CACDF_145051_H_
