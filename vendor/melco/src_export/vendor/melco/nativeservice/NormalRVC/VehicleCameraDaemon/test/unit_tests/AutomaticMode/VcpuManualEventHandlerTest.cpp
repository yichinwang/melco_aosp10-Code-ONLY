/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticMode/VcpuManualEventHandler.h"

#include "AutomaticMode/AutomaticTimerHandler.h"
#include "Base/CameraDaemonConstants.h"
#include "Base/MockAutomaticTimerHandler.h"
#include "Base/MockIChecker.h"
#include "Camera/CameraControl/MockICameraActor.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Settings/MockISettingsUnit.h"
#include "TouchEvents/TouchControlSubscription/MockITouchControlStatusProvider.h"

#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::_;
using ::testing::Return;
using ::testing::SetArgReferee;
using namespace std::chrono_literals;

namespace {
const SpeedData sHighSpeed{131, VEHICLE_SPEED_VSO_SNA_VALUE};
const SpeedData sLowSpeed{129, VEHICLE_SPEED_VSO_SNA_VALUE};
const std::chrono::microseconds sStartCameraDelay{750ms};
const std::chrono::microseconds sStopCameraDelay{100ms};
const std::chrono::microseconds sEarlyCameraStopDelay{200ms};
}  // namespace

class VcpuManualEventHandlerTest : public ::testing::Test {
protected:
    VcpuManualEventHandlerTest()
        : mVcpuEventHandler{CamType::CT_DRVC,  mReverseActor,         mChatteringActor,
                            mSettingsUnit,     sStartCameraDelay,     sStopCameraDelay,
                            mSpeedChecker,     mAutomaticEnableTimer, mAutomaticDisableTimer,
                            mCameraModeContext}
    {
        mAutomaticEnableTimer.delegateCalls();
        mAutomaticDisableTimer.delegateCalls();
    }

    void SetUp() override
    {
        ASSERT_TRUE(mReverseActor);
        ASSERT_TRUE(mChatteringActor);
        mVcpuEventHandler.onIgnStatusChanged(true);
    }

protected:
    std::shared_ptr<MockICameraActor> mReverseActor{new MockICameraActor};
    std::shared_ptr<MockICameraActor> mChatteringActor{new MockICameraActor};

    MockISettingsUnit mSettingsUnit;
    MockIChecker<SpeedData> mSpeedChecker;
    MockAutomaticTimerHandler mAutomaticEnableTimer;
    MockAutomaticTimerHandler mAutomaticDisableTimer;
    std::shared_ptr<MockICameraModeContext> mCameraModeContext{
        std::make_shared<MockICameraModeContext>()};

    VcpuManualEventHandler mVcpuEventHandler;
};

TEST_F(VcpuManualEventHandlerTest, onReverseGearStatusNotified_failedToStartCamera)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();
    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(false));
    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));
    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();
}

TEST_F(VcpuManualEventHandlerTest, onSpeed_cameraNotStopOnSpeedExceeding_Inserted)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();

    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));
    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));
    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    EXPECT_CALL(mSpeedChecker, compare(sHighSpeed)).WillOnce(Return(true));
    EXPECT_CALL(*mReverseActor, disable()).Times(0);
    mVcpuEventHandler.onSpeed(sHighSpeed);
}

TEST_F(VcpuManualEventHandlerTest, onSpeed_cameraStopOnSpeedExceeding_NotInserted)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    EXPECT_CALL(mSpeedChecker, compare(sHighSpeed)).WillOnce(Return(true));
    EXPECT_CALL(*mReverseActor, disable()).WillOnce(Return(false));
    mVcpuEventHandler.onSpeed(sHighSpeed);
}

TEST_F(VcpuManualEventHandlerTest, onSpeed_cameraStopOnSpeedExceeding_DoubleSpeed)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();

    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sHighSpeed)).WillOnce(Return(true));
    EXPECT_CALL(*mReverseActor, disable()).Times(0);

    mVcpuEventHandler.onSpeed(sHighSpeed);
    mVcpuEventHandler.onSpeed(sHighSpeed);
}

TEST_F(VcpuManualEventHandlerTest, onSpeed_cameraStopOnSpeedExceeding_InvalidDelay)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();
    SettingsVariant variant;
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    EXPECT_CALL(mSpeedChecker, compare(sHighSpeed)).Times(0);
    EXPECT_CALL(*mReverseActor, disable()).Times(0);
    mVcpuEventHandler.onSpeed(sHighSpeed);
}

TEST_F(VcpuManualEventHandlerTest, onSpeed_cameraStopOnExceededSpeed_noDelay)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    EXPECT_CALL(*mReverseActor, disable()).Times(0);
    mVcpuEventHandler.onSpeed(sHighSpeed);
}

TEST_F(VcpuManualEventHandlerTest, onSpeed_cameraStopOnExceededSpeed_UnknownSpeed)
{
    SettingsVariant variant;
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    EXPECT_CALL(*mReverseActor, disable()).Times(0);
    mVcpuEventHandler.onSpeed(sHighSpeed);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    EXPECT_CALL(*mReverseActor, disable()).Times(0);
    mVcpuEventHandler.onSpeed({VEHICLE_SPEED_UNKNOWN, VEHICLE_SPEED_VSO_SNA_VALUE});
}

TEST_F(VcpuManualEventHandlerTest, onSpeed_cameraStopOnExceededSpeed_lowSpeed)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();

    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).WillOnce(Return(false));

    EXPECT_CALL(*mReverseActor, disable()).Times(0);
    mVcpuEventHandler.onSpeed(sLowSpeed);
}

TEST_F(VcpuManualEventHandlerTest, onReverseGearStatusNotified_checkRedundantValueUpdate)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();

    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));
    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
}

TEST_F(VcpuManualEventHandlerTest, onReverseGearStatusNotified_ReverseActorNull)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();

    EXPECT_CALL(*mReverseActor, enable()).Times(0);

    mReverseActor.reset();
    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
}

TEST_F(VcpuManualEventHandlerTest, onReverseGearStatusNotified_stopCameraOnNonReverse_delayOff)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();

    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));
    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    EXPECT_CALL(*mReverseActor, disable()).WillOnce(Return(false));
    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);
}

TEST_F(VcpuManualEventHandlerTest,
       onReverseGearStatusNotified_stopCameraOnNonReverse_delayOff_InvalidReverseActor)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();

    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));
    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(*mReverseActor, disable()).Times(0);

    mReverseActor.reset();
    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);
}

TEST_F(VcpuManualEventHandlerTest, nonReverse_withoutIgnition)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();
    mVcpuEventHandler.onIgnStatusChanged(false);
    SettingsVariant variant;
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).Times(0);
    mVcpuEventHandler.onSpeed(sLowSpeed);
    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);
    EXPECT_CALL(*mReverseActor, enable()).Times(0);
    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).Times(0);
    EXPECT_CALL(*mChatteringActor, enable()).Times(0);
    EXPECT_CALL(*mReverseActor, disable()).WillOnce(Return(false));
    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);
}

TEST_F(VcpuManualEventHandlerTest,
       onReverseGearStatusNotified_stopCameraOnNonReverse_delayOnChattering)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).WillOnce(Return(false));

    mVcpuEventHandler.onSpeed(sLowSpeed);

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);

    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).WillOnce(Return(false));
    EXPECT_CALL(*mChatteringActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(mAutomaticDisableTimer, runTimer(_, _));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);
    EXPECT_CALL(*mChatteringActor, disable()).WillOnce(Return(true));
    mAutomaticDisableTimer.run();
}

TEST_F(
    VcpuManualEventHandlerTest,
    onReverseGearStatusNotified_stopCameraOnNonReverse_delayOnChattering_InvalidChatteringActorEnable)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).WillOnce(Return(false));
    mVcpuEventHandler.onSpeed(sLowSpeed);

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);

    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));
    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).WillOnce(Return(false));
    EXPECT_CALL(*mChatteringActor, enable()).Times(0);
    mChatteringActor.reset();

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);
}

TEST_F(VcpuManualEventHandlerTest,
       onReverseGearStatusNotified_s_delayOnChattering_InvalidChatteringActorDisable)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).WillOnce(Return(false));

    mVcpuEventHandler.onSpeed(sLowSpeed);

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);

    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));
    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).WillOnce(Return(false));
    EXPECT_CALL(*mChatteringActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(mAutomaticDisableTimer, runTimer(_, _));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);
    mAutomaticDisableTimer.run();

    EXPECT_CALL(*mChatteringActor, disable()).Times(0);
    mChatteringActor.reset();
}

TEST_F(VcpuManualEventHandlerTest,
       onReverseGearStatusNotified_stopCameraOnNonReverse_delayOnChattering_InvalidDelay)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();

    SettingsVariant variant;
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).Times(0);

    mVcpuEventHandler.onSpeed(sLowSpeed);

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);

    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));
    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).Times(0);
    EXPECT_CALL(*mChatteringActor, enable()).Times(0);
    EXPECT_CALL(*mReverseActor, disable()).WillOnce(Return(false));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);
}

TEST_F(VcpuManualEventHandlerTest, onReverseGearStatusNotified_disableChatteringActorDelay)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).WillOnce(Return(false));

    mVcpuEventHandler.onSpeed(sLowSpeed);

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);

    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).WillOnce(Return(false));
    EXPECT_CALL(*mChatteringActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(mAutomaticDisableTimer, runTimer(_, _));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);
    EXPECT_CALL(*mChatteringActor, disable()).WillOnce(Return(false));
    mAutomaticDisableTimer.run();
}

TEST_F(VcpuManualEventHandlerTest, onReverseGearStatusNotified_EarlyState)
{
    mVcpuEventHandler.onRoleChanged();
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).WillOnce(Return(false));

    mVcpuEventHandler.onSpeed(sLowSpeed);

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);

    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(*mReverseActor, disable()).WillOnce(Return(true));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);
}

TEST_F(VcpuManualEventHandlerTest,
       onReverseGearStatusNotified_stopCameraOnNonReverse_EarlyStateSwithcCome)
{
    mVcpuEventHandler.onCameraRoleChanged();

    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mAutomaticDisableTimer, runTimer(_, _));
    EXPECT_CALL(*mChatteringActor, enable()).WillOnce(Return(true));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);
    EXPECT_CALL(*mChatteringActor, disable()).WillOnce(Return(true));
    mAutomaticDisableTimer.run();
}

TEST_F(VcpuManualEventHandlerTest, onReverseGearStatusNotified_disableChatteringFailedStart)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).WillOnce(Return(false));
    mVcpuEventHandler.onSpeed(sLowSpeed);
    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);

    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));
    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sLowSpeed)).WillOnce(Return(false));
    EXPECT_CALL(*mChatteringActor, enable()).WillOnce(Return(false));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);
}

TEST_F(VcpuManualEventHandlerTest,
       onReverseGearStatusNotified_stopCameraOnNonReverse_noDelayOnSpeedExceeding)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sHighSpeed)).WillOnce(Return(false));

    mVcpuEventHandler.onSpeed(sHighSpeed);

    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));
    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(sHighSpeed)).WillOnce(Return(true));
    EXPECT_CALL(*mReverseActor, disable()).WillOnce(Return(true));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);
}

TEST_F(VcpuManualEventHandlerTest,
       onReverseGearStatusNotified_stopCameraOnNonReverse_noDelayOnSpeedUnknowExceeding)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();

    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));
    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(mSpeedChecker, compare(::testing::_)).Times(1);
    EXPECT_CALL(mAutomaticDisableTimer, runTimer(_, _));
    EXPECT_CALL(*mChatteringActor, enable()).WillOnce(Return(true));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_INSERTED);
    EXPECT_CALL(*mChatteringActor, disable()).WillOnce(Return(true));

    mAutomaticDisableTimer.run();
}

TEST_F(VcpuManualEventHandlerTest, onReverseGearStatusNotified_invalidNotUsed)
{
    mVcpuEventHandler.onCameraRoleChanged();
    mVcpuEventHandler.onRoleChanged();

    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));
    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::INSERTED);
    mAutomaticEnableTimer.run();

    mVcpuEventHandler.onReverseGearStatusNotified(EReverseGearStatus::NOT_USED);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
