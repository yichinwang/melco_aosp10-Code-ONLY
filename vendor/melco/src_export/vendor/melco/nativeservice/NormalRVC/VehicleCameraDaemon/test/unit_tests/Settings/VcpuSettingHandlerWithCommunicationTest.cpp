
/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "Settings/DataHandlers/VcpuSettingHandlerWithCommunication.h"
#include "Base/Dispatcher/MockIDispatcherFactory.h"
#include "CameraSystem/MockIPowerStateChangedNotifier.h"
#include "CpuComInteraction/CpuComClient.h"
#include "CpuComInteraction/EVehicleSettingStatus.h"
#include "CpuComInteraction/GridlineSender.h"
#include "Settings/ESettingType.h"
#include "Settings/MockISettingChangeListener.h"
#include "Settings/SettingsConstants.h"
#include <AndroidPropertyManager/MockIAndroidInit.h>

#include <gtest/gtest.h>
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {
const ESettingType setting{ESettingType::SVC_GUIDELINE};
const EVehicleSettingStatus defaultSettingStatus{EVehicleSettingStatus::ON};
using testing::_;
using testing::NiceMock;
using ::testing::Return;

class VcpuSettingHandlerWithCommunicationTest : public ::testing::Test {
protected:
    VcpuSettingHandlerWithCommunicationTest()
        : mMockISettingChangeListener{new NiceMock<MockISettingChangeListener>()}
        , mSettingChangeListener{mMockISettingChangeListener}
        , mCpuComProxyValid{cpucom::ICpuCom::create()}
        , mCpuComClientValid(mCpuComProxyValid, mDispatcherFactory)
    {
    }
    void SetUp()
    {
        ON_CALL(mMockIAndroidInit, propertyGet("propertyName", _)).WillByDefault(Return(true));
        mVcpuSettingHandlerWithCommunication =
            std::make_unique<VcpuSettingHandlerWithCommunication>(
                setting, mMockIAndroidInit, "propertyName", defaultSettingStatus,
                HDCC_SVC_DYNAMIC_GUIDELINE_INDEX,
                std::make_shared<GridlineSender>(mCpuComClientValid));
    }
    void TearDown() { delete mMockISettingChangeListener; }
    MockIDispatcherFactory mDispatcherFactory;
    MockIAndroidInit mMockIAndroidInit;

    std::unique_ptr<VcpuSettingHandlerWithCommunication> mVcpuSettingHandlerWithCommunication;
    MockISettingChangeListener* mMockISettingChangeListener;
    ISettingChangeListener* mSettingChangeListener;
    CpuComProxy mCpuComProxyValid;
    CpuComClient mCpuComClientValid;
};

TEST_F(VcpuSettingHandlerWithCommunicationTest, ctor_propertyGet_FALSE_Set_system_property)
{
    EXPECT_CALL(mMockIAndroidInit, propertySet("propertyName", "1"));

    ON_CALL(mMockIAndroidInit, propertyGet("propertyName", _)).WillByDefault(Return(false));
    auto vcpuSettingHandlerWithCommunication =
        std::make_unique<VcpuSettingHandlerWithCommunication>(
            setting, mMockIAndroidInit, "propertyName", defaultSettingStatus,
            HDCC_SVC_DYNAMIC_GUIDELINE_INDEX, std::make_shared<GridlineSender>(mCpuComClientValid));
}

TEST_F(VcpuSettingHandlerWithCommunicationTest, onPowerStateChanged_TRUE)
{
    mVcpuSettingHandlerWithCommunication->addHandler(*mSettingChangeListener);
    EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(setting, _)).Times(1);
    mVcpuSettingHandlerWithCommunication->onPowerStateChanged(true);
}

TEST_F(VcpuSettingHandlerWithCommunicationTest, onPowerStateChanged_TRUE_propertyGet_TRUE)
{
    mVcpuSettingHandlerWithCommunication->addHandler(*mSettingChangeListener);
    EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(setting, _)).Times(1);
    ON_CALL(mMockIAndroidInit, propertyGet(_, _)).WillByDefault(Return(true));
    mVcpuSettingHandlerWithCommunication->onPowerStateChanged(true);
}

TEST_F(VcpuSettingHandlerWithCommunicationTest, onPowerStateChanged_TRUE_propertyGet_FALSE)
{
    mVcpuSettingHandlerWithCommunication->addHandler(*mSettingChangeListener);
    EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(setting, _)).Times(1);
    ON_CALL(mMockIAndroidInit, propertyGet(_, _)).WillByDefault(Return(false));
    mVcpuSettingHandlerWithCommunication->onPowerStateChanged(true);
}

TEST_F(VcpuSettingHandlerWithCommunicationTest, onPowerStateChanged_FALSE)
{
    mVcpuSettingHandlerWithCommunication->addHandler(*mSettingChangeListener);
    EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(setting, _)).Times(0);
    mVcpuSettingHandlerWithCommunication->onPowerStateChanged(false);
}

TEST_F(VcpuSettingHandlerWithCommunicationTest, onPowerStateChanged_withoutHandler)
{
    EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(setting, _)).Times(0);
    mVcpuSettingHandlerWithCommunication->onPowerStateChanged(true);
}

TEST_F(VcpuSettingHandlerWithCommunicationTest, onData_settingOFF)
{
    const std::vector<uint8_t>& payload = {0};
    mVcpuSettingHandlerWithCommunication->addHandler(*mSettingChangeListener);
    EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(setting, _)).Times(0);
    mVcpuSettingHandlerWithCommunication->onData(payload);
}

TEST_F(VcpuSettingHandlerWithCommunicationTest, onData_settingON)
{
    const std::vector<uint8_t>& payload = {1};
    mVcpuSettingHandlerWithCommunication->addHandler(*mSettingChangeListener);
    EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(setting, _)).Times(1);
    mVcpuSettingHandlerWithCommunication->onData(payload);
}

TEST_F(VcpuSettingHandlerWithCommunicationTest, onData_settingUndefined)
{
    const std::vector<uint8_t>& payload = {255};
    mVcpuSettingHandlerWithCommunication->addHandler(*mSettingChangeListener);
    EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(setting, _)).Times(0);
    mVcpuSettingHandlerWithCommunication->onData(payload);
}

TEST_F(VcpuSettingHandlerWithCommunicationTest, onData_withoutHandler)
{
    const std::vector<uint8_t>& payload = {0};
    EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(setting, _)).Times(0);
    mVcpuSettingHandlerWithCommunication->onData(payload);
}

TEST_F(VcpuSettingHandlerWithCommunicationTest, setValue_settingON)
{
    SettingsVariant value;
    EVehicleSettingStatus settingStatus{EVehicleSettingStatus::ON};
    value.set<EVehicleSettingStatus>(std::move(settingStatus));
    mVcpuSettingHandlerWithCommunication->addHandler(*mSettingChangeListener);
    EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(setting, _)).Times(1);
    mVcpuSettingHandlerWithCommunication->setValue(value);
}

TEST_F(VcpuSettingHandlerWithCommunicationTest, setValue_settingOFF)
{
    SettingsVariant value;
    EVehicleSettingStatus settingStatus{EVehicleSettingStatus::OFF};
    value.set<EVehicleSettingStatus>(std::move(settingStatus));
    mVcpuSettingHandlerWithCommunication->addHandler(*mSettingChangeListener);
    EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(setting, _)).Times(1);
    mVcpuSettingHandlerWithCommunication->setValue(value);
}

TEST_F(VcpuSettingHandlerWithCommunicationTest, setValue_settingUndefined)
{
    SettingsVariant value;
    EVehicleSettingStatus settingStatus{EVehicleSettingStatus::UNDEFINED};
    value.set<EVehicleSettingStatus>(std::move(settingStatus));
    mVcpuSettingHandlerWithCommunication->addHandler(*mSettingChangeListener);
    EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(setting, _)).Times(1);
    mVcpuSettingHandlerWithCommunication->setValue(value);
}

TEST_F(VcpuSettingHandlerWithCommunicationTest, setValue_withoutHandler)
{
    SettingsVariant value;
    EVehicleSettingStatus settingStatus{EVehicleSettingStatus::OFF};
    value.set<EVehicleSettingStatus>(std::move(settingStatus));
    EXPECT_CALL(*mMockISettingChangeListener, onSettingChanged(setting, _)).Times(0);
    mVcpuSettingHandlerWithCommunication->setValue(value);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com