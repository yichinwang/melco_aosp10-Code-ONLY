/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticMode/VcpuAutomaticEventHandler.h"

#include "AutomaticMode/AutomaticTimerHandler.h"
#include "Base/CameraDaemonConstants.h"
#include "Base/MockAutomaticTimerHandler.h"
#include "Base/MockIChecker.h"
#include "Camera/CameraControl/MockICameraActor.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Settings/MockISettingsUnit.h"
#include "TouchEvents/TouchControlSubscription/MockITouchControlStatusProvider.h"

#include <gtest/gtest.h>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace std::chrono_literals;
using ::testing::_;
using ::testing::Return;

namespace {
const uint16_t sStopCameraSpeed{130};  // 13 km/h * 10
const std::chrono::microseconds sStartCameraDelay{750ms};
const std::chrono::microseconds sStopCameraDelay{100ms};
const std::chrono::microseconds sEarlyCameraStopDelay{200ms};
}  // namespace

class VcpuAutomaticEventHandlerTest : public ::testing::Test {
protected:
    VcpuAutomaticEventHandlerTest()
        : mVcpuHandler{CamType::CT_DRVC,       mReverseActor,     mChatteringActor,
                       mSettingsUnit,          sStartCameraDelay, sStopCameraDelay,
                       mSpeedChecker,          mDelayChecker,     mAutomaticEnableTimer,
                       mAutomaticDisableTimer, mCameraModeContext}
    {
        mAutomaticEnableTimer.delegateCalls();
        mAutomaticDisableTimer.delegateCalls();
    }

    void do_ShiftLeverPosition_reverse_on()
    {
        EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(true));
        EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));

        mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);

        mAutomaticEnableTimer.run();
    }

    void SetUp() override
    {
        ASSERT_TRUE(mReverseActor);
        ASSERT_TRUE(mChatteringActor);
        mVcpuHandler.onIgnStatusChanged(true);
    }

protected:
    std::shared_ptr<MockICameraActor> mReverseActor{new MockICameraActor};
    std::shared_ptr<MockICameraActor> mChatteringActor{new MockICameraActor};
    std::shared_ptr<MockICameraModeContext> mCameraModeContext{
        std::make_shared<MockICameraModeContext>()};

    MockISettingsUnit mSettingsUnit;

    VcpuAutomaticEventHandler mVcpuHandler;

    MockIChecker<SpeedData> mSpeedChecker;
    MockIChecker<EShiftLeverPosition> mDelayChecker;

    MockAutomaticTimerHandler mAutomaticEnableTimer;
    MockAutomaticTimerHandler mAutomaticDisableTimer;
};

TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_reverse_on)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    do_ShiftLeverPosition_reverse_on();
}

TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_reverse_on_enable_failed)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    EXPECT_CALL(mAutomaticEnableTimer, runTimer(_, _));
    EXPECT_CALL(*mReverseActor, enable()).WillOnce(Return(false));

    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
    mAutomaticEnableTimer.run();
}

// R->P AND Delay_Setting = true
// expected - stop camera without Delay
TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_park)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    do_ShiftLeverPosition_reverse_on();

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::PARK)).WillOnce(Return(false));
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(*mReverseActor, disable());
    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::PARK);
}

// Delay_Setting = true
// AND
// R->any other shift position
// expected - Delay
TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_otherThanPark)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    do_ShiftLeverPosition_reverse_on();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mAutomaticEnableTimer, timerReset());
    EXPECT_CALL(mAutomaticDisableTimer, runTimer(_, _));
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE))
        .WillOnce(Return(true));
    EXPECT_CALL(*mChatteringActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(*mChatteringActor, disable());

    mVcpuHandler.onShiftLeverPositionNotified(
        EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE);
    mAutomaticDisableTimer.run();
}

TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_withoutIgnition)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    mVcpuHandler.onIgnStatusChanged(false);

    do_ShiftLeverPosition_reverse_on();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE))
        .WillOnce(Return(true));
    EXPECT_CALL(*mChatteringActor, enable()).Times(0);
    EXPECT_CALL(*mChatteringActor, disable()).Times(0);

    mVcpuHandler.onShiftLeverPositionNotified(
        EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE);
}

// Delay_Setting = true
// AND
// R->D
// Expected to check speed condition
// Text on case vehicle speed > <MAX_SPEED> = true
// expected - stop camera without Delay
TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_drive_delay_speed_greater)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    do_ShiftLeverPosition_reverse_on();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY))
        .Times(2)
        .WillRepeatedly(Return(variant));

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::REVERSE))
        .WillOnce(Return(false));  // onSpeed

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::DRIVE))
        .WillOnce(Return(true));  // onShiftLeverPositionNotified

    EXPECT_CALL(mSpeedChecker,
                compare(SpeedData{sStopCameraSpeed + 1, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .Times(2)
        .WillRepeatedly(Return(true));

    mVcpuHandler.onSpeed({sStopCameraSpeed + 1, VEHICLE_SPEED_VSO_SNA_VALUE});

    EXPECT_CALL(*mReverseActor, disable());
    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::DRIVE);
}

// Delay_Setting = true
// AND
// R->N
// Expected to check speed condition
// Text on case vehicle speed > <MAX_SPEED> = true
// expected - stop camera without Delay
TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_neutral_delay_speed_greater)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    do_ShiftLeverPosition_reverse_on();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY))
        .Times(2)
        .WillRepeatedly(Return(variant));

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::REVERSE))
        .WillOnce(Return(false));  // onSpeed

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::NEUTRAL))
        .WillOnce(Return(true));  // onShiftLeverPositionNotified

    EXPECT_CALL(mSpeedChecker,
                compare(SpeedData{sStopCameraSpeed + 1, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .Times(2)
        .WillRepeatedly(Return(true));

    mVcpuHandler.onSpeed({sStopCameraSpeed + 1, VEHICLE_SPEED_VSO_SNA_VALUE});

    EXPECT_CALL(*mReverseActor, disable());
    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::NEUTRAL);
}

// Do nothing on R->R
TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_SecondReverce)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    do_ShiftLeverPosition_reverse_on();

    EXPECT_CALL(mDelayChecker, compare(_)).Times(0);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).Times(0);
    EXPECT_CALL(*mReverseActor, disable()).Times(0);
    EXPECT_CALL(*mReverseActor, enable()).Times(0);

    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
}

TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_drive_delay_speed_less)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    do_ShiftLeverPosition_reverse_on();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY))
        .Times(2)
        .WillRepeatedly(Return(variant));

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::DRIVE))
        .WillOnce(Return(true));  // onShiftLeverPositionNotified

    EXPECT_CALL(mSpeedChecker,
                compare(SpeedData{sStopCameraSpeed - 1, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .Times(2)
        .WillRepeatedly(Return(false));

    EXPECT_CALL(*mChatteringActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(mAutomaticDisableTimer, runTimer(_, _));

    mVcpuHandler.onSpeed({sStopCameraSpeed - 1, VEHICLE_SPEED_VSO_SNA_VALUE});

    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::DRIVE);

    EXPECT_CALL(*mChatteringActor, disable()).WillOnce(Return(true));
    mAutomaticDisableTimer.run();
}

TEST_F(VcpuAutomaticEventHandlerTest, onSpeed_speed_equal_mSpeed)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    mVcpuHandler.onSpeed({sStopCameraSpeed, VEHICLE_SPEED_VSO_SNA_VALUE});

    EXPECT_CALL(mDelayChecker, compare(_)).Times(0);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).Times(0);
    EXPECT_CALL(*mReverseActor, disable()).Times(0);

    mVcpuHandler.onSpeed({sStopCameraSpeed, VEHICLE_SPEED_VSO_SNA_VALUE});
}

TEST_F(VcpuAutomaticEventHandlerTest, onSpeed_unknownSpeed)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    // added for improve branch coverage
    // case: ABS_SPEED_DIFF > abs(static_cast<int>(mLogSpeed - speed))
    mVcpuHandler.onSpeed({sStopCameraSpeed - 1, VEHICLE_SPEED_VSO_SNA_VALUE});

    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    variant.VariantValue<EVehicleSettingStatus>::clear();

    // added for improve branch coverage
    // case: when varianValue is nullptr
    mVcpuHandler.onSpeed({sStopCameraSpeed, VEHICLE_SPEED_VSO_SNA_VALUE});

    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    mVcpuHandler.onSpeed({sStopCameraSpeed - 2, VEHICLE_SPEED_VSO_SNA_VALUE});

    EXPECT_CALL(mDelayChecker, compare(_)).Times(0);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY));
    EXPECT_CALL(mSpeedChecker, compare(::testing::_)).Times(0);
    EXPECT_CALL(*mReverseActor, disable()).Times(0);

    mVcpuHandler.onSpeed({VEHICLE_SPEED_UNKNOWN, VEHICLE_SPEED_VSO_SNA_VALUE});
}

TEST_F(VcpuAutomaticEventHandlerTest, onSpeed_delay_on_speed_greater)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();

    SettingsVariant delayVariantOff;
    delayVariantOff.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY))
        .WillOnce(Return(delayVariantOff));

    // added for improve branch coverage
    // case: BEGIN_RANGE_SPEED > speed
    mVcpuHandler.onSpeed({BEGIN_RANGE_SPEED - 1, VEHICLE_SPEED_VSO_SNA_VALUE});

    uint16_t greaterSpeed{sStopCameraSpeed + 1};

    EXPECT_CALL(mDelayChecker, compare(_)).WillOnce(Return(true));

    SettingsVariant delayVariantOn;
    delayVariantOn.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY))
        .WillOnce(Return(delayVariantOn));

    EXPECT_CALL(*mReverseActor, disable()).WillRepeatedly(Return(true));
    EXPECT_CALL(mSpeedChecker, compare(SpeedData{greaterSpeed, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .WillOnce(Return(true));

    mVcpuHandler.onSpeed({greaterSpeed, VEHICLE_SPEED_VSO_SNA_VALUE});
}

TEST_F(VcpuAutomaticEventHandlerTest, onSpeed_delay_on_speed_less)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    uint16_t lessSpeed{sStopCameraSpeed - 1};

    EXPECT_CALL(mDelayChecker, compare(_)).Times(0);

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    EXPECT_CALL(*mReverseActor, disable()).Times(0);
    EXPECT_CALL(mSpeedChecker, compare(SpeedData{lessSpeed, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .WillOnce(Return(false));

    mVcpuHandler.onSpeed({lessSpeed, VEHICLE_SPEED_VSO_SNA_VALUE});
}

TEST_F(VcpuAutomaticEventHandlerTest, onSpeed_delay_off_speed_greater)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    EXPECT_CALL(mDelayChecker, compare(_)).Times(0);

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    EXPECT_CALL(*mReverseActor, disable()).Times(0);

    mVcpuHandler.onSpeed({sStopCameraSpeed + 1, VEHICLE_SPEED_VSO_SNA_VALUE});
}

TEST_F(VcpuAutomaticEventHandlerTest, onSpeed_delay_on_speed_greater_reverse)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();

    uint16_t greaterSpeed{sStopCameraSpeed + 1};
    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::REVERSE)).WillOnce(Return(false));

    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    EXPECT_CALL(mSpeedChecker, compare(SpeedData{greaterSpeed, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .WillOnce(Return(true));
    EXPECT_CALL(*mReverseActor, disable()).Times(0);

    mVcpuHandler.onSpeed({greaterSpeed, VEHICLE_SPEED_VSO_SNA_VALUE});
}

// tests added for coverage
TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_mGearPos_equal_newPos)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    mVcpuHandler.onShiftLeverPositionNotified(
        EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE);

    EXPECT_CALL(mDelayChecker, compare(_)).Times(0);
    EXPECT_CALL(*mReverseActor, disable()).Times(0);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).Times(0);

    mVcpuHandler.onShiftLeverPositionNotified(
        EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE);
}

TEST_F(VcpuAutomaticEventHandlerTest,
       processprocessChatteringShiftLeverPosition_on_unknown_speed_invalid_enable)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    do_ShiftLeverPosition_reverse_on();

    mVcpuHandler.onSpeed({VEHICLE_SPEED_UNKNOWN, VEHICLE_SPEED_VSO_SNA_VALUE});

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::DRIVE)).WillOnce(Return(true));

    SettingsVariant delayOnVariant;
    delayOnVariant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY))
        .WillOnce(Return(delayOnVariant));

    EXPECT_CALL(*mChatteringActor, enable()).WillOnce(Return(false));

    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::DRIVE);
}

TEST_F(VcpuAutomaticEventHandlerTest, disableChatteringActorDelay_valid_mChatteringActor)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    do_ShiftLeverPosition_reverse_on();

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::DRIVE)).WillOnce(Return(true));

    SettingsVariant delayOnVariant;
    delayOnVariant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY))
        .WillOnce(Return(delayOnVariant));

    EXPECT_CALL(*mChatteringActor, enable()).WillOnce(Return(true));

    EXPECT_CALL(mAutomaticDisableTimer, runTimer(_, _));

    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::DRIVE);

    EXPECT_CALL(*mChatteringActor, disable()).WillOnce(Return(false));
    mAutomaticDisableTimer.run();
}

TEST_F(VcpuAutomaticEventHandlerTest, enableChatteringActorDelay_invalid_mChatteringActor)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    do_ShiftLeverPosition_reverse_on();

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::DRIVE)).WillOnce(Return(true));

    SettingsVariant delayOnVariant;
    delayOnVariant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY))
        .WillOnce(Return(delayOnVariant));

    EXPECT_CALL(*mChatteringActor, enable()).Times(0);

    mChatteringActor.reset();

    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::DRIVE);
}

TEST_F(VcpuAutomaticEventHandlerTest, DISABLED_disableChatteringActorDelay_invalid_mChatteringActor)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    do_ShiftLeverPosition_reverse_on();

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::DRIVE)).WillOnce(Return(true));

    SettingsVariant delayOnVariant;
    delayOnVariant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY))
        .WillOnce(Return(delayOnVariant));

    EXPECT_CALL(*mChatteringActor, enable()).WillOnce(Return(true));

    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::DRIVE);

    EXPECT_CALL(*mChatteringActor, disable()).Times(0);
    mChatteringActor.reset();
}

TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_InvalidDelay)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    do_ShiftLeverPosition_reverse_on();

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::NEUTRAL)).WillOnce(Return(true));
    SettingsVariant variant;
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(*mReverseActor, disable());
    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::NEUTRAL);
}

TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_EarlyStateNoCameraRole)
{
    do_ShiftLeverPosition_reverse_on();

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::NEUTRAL)).WillOnce(Return(true));
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(*mReverseActor, disable()).WillOnce(Return(true));
    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::NEUTRAL);
}

TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_EarlyStateCameraRole)
{
    do_ShiftLeverPosition_reverse_on();
    mVcpuHandler.onCameraRoleChanged();
    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::NEUTRAL)).WillOnce(Return(true));
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(*mChatteringActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(mAutomaticDisableTimer, runTimer(_, _));
    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::NEUTRAL);

    EXPECT_CALL(*mChatteringActor, disable()).WillOnce(Return(true));

    mAutomaticDisableTimer.run();
}

TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_TouchNotActive)
{
    mVcpuHandler.onCameraRoleChanged();
    do_ShiftLeverPosition_reverse_on();

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::NEUTRAL)).WillOnce(Return(true));
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(*mChatteringActor, enable()).WillOnce(Return(true));
    EXPECT_CALL(mAutomaticDisableTimer, runTimer(_, _));
    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::NEUTRAL);

    EXPECT_CALL(*mChatteringActor, disable()).WillOnce(Return(false));
    mAutomaticDisableTimer.run();
}

TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_DisableInvalidReverseActor)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    do_ShiftLeverPosition_reverse_on();

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::PARK)).WillOnce(Return(false));
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::OFF);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));
    EXPECT_CALL(*mReverseActor, disable()).Times(0);
    mReverseActor.reset();
    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::PARK);
}

TEST_F(VcpuAutomaticEventHandlerTest, onShiftLeverPosition_EnableInvalidReverseActor)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();

    EXPECT_CALL(*mReverseActor, enable()).Times(0);

    mReverseActor.reset();

    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
}

TEST_F(VcpuAutomaticEventHandlerTest,
       processprocessChatteringShiftLeverPosition_on_greater_speed_invalid_dobleEnable)
{
    mVcpuHandler.onCameraRoleChanged();
    mVcpuHandler.onRoleChanged();
    do_ShiftLeverPosition_reverse_on();

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::REVERSE)).WillOnce(Return(false));
    EXPECT_CALL(mSpeedChecker,
                compare(SpeedData{sStopCameraSpeed + 1, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .WillOnce(Return(true));
    SettingsVariant variant;
    variant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY)).WillOnce(Return(variant));

    mVcpuHandler.onSpeed({sStopCameraSpeed + 1, VEHICLE_SPEED_VSO_SNA_VALUE});

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::DRIVE)).WillOnce(Return(true));

    SettingsVariant delayOnVariant;
    delayOnVariant.set<EVehicleSettingStatus>(EVehicleSettingStatus::ON);
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY))
        .WillOnce(Return(delayOnVariant));

    EXPECT_CALL(*mReverseActor, disable()).WillOnce(Return(true));

    EXPECT_CALL(mSpeedChecker,
                compare(SpeedData{sStopCameraSpeed + 1, VEHICLE_SPEED_VSO_SNA_VALUE}))
        .WillOnce(Return(true));

    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::DRIVE);

    EXPECT_CALL(mDelayChecker, compare(EShiftLeverPosition::NEUTRAL)).WillOnce(Return(true));
    EXPECT_CALL(mSettingsUnit, getSettingValue(ESettingType::DELAY))
        .WillOnce(Return(delayOnVariant));

    mVcpuHandler.onShiftLeverPositionNotified(EShiftLeverPosition::NEUTRAL);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
