/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticMode/VcpuEventHandlerUnit.h"
#include "AutomaticMode/AutomaticTimerHandler.h"
#include "Base/Dispatcher/MockIDispatcher.h"
#include "Base/Notifications/MockListenerContainer.h"
#include "Camera/CameraControl/MockICameraActor.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "ConfigProvider/MockITransmissionTypeChecker.h"
#include "ConfigProvider/VehicleSpeed/MockIVehicleSpeedHandlerHolder.h"
#include "CpuComInteraction/ShiftLeverPositionConverter.h"
#include "Settings/MockISettingsUnit.h"
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class VcpuEventHandlerUnitTest : public ::testing::Test {
protected:
    std::shared_ptr<MockICameraActor> mReverseActor{new MockICameraActor};
    std::shared_ptr<MockICameraActor> mChatteringActor{new MockICameraActor};
    MockISettingsUnit mSettingUnit;
    MockITransmissionTypeChecker mTransmissionTypeChecker;
    MockIVehicleSpeedHandlerHolder mVehicleSpeedHandlerHolder;
    MockListenerContainer<IShiftLeverPositionListener> mShiftPositionSubscription;
    MockListenerContainer<IReverseGearStatusListener> mReverseGearSubscription;
    std::shared_ptr<MockIDispatcher> mDispatcher{std::make_shared<MockIDispatcher>()};
    AutomaticTimerHandler mAutomaticEnableTimer{mDispatcher};
    AutomaticTimerHandler mAutomaticDisableTimer{mDispatcher};
    std::shared_ptr<MockICameraModeContext> mCameraModeContext{
        std::make_shared<MockICameraModeContext>()};
};

TEST_F(VcpuEventHandlerUnitTest, vcpuEventHandlerAnalogueCreation)
{
    EXPECT_CALL(mTransmissionTypeChecker, isManualTransmission())
        .Times(2)
        .WillRepeatedly(Return(true));
    EXPECT_CALL(mShiftPositionSubscription, addListener(_)).Times(0);
    EXPECT_CALL(mReverseGearSubscription, addListener(_)).WillOnce(Return(true));
    EXPECT_CALL(mShiftPositionSubscription, removeListener(_)).Times(0);
    EXPECT_CALL(mReverseGearSubscription, removeListener(_)).WillOnce(Return(true));
    EXPECT_CALL(mVehicleSpeedHandlerHolder, registerListener(_));

    std::unique_ptr<VcpuEventHandlerUnit> mVcpuEventHandlerUnit =
        std::make_unique<VcpuEventHandlerUnit>(
            CamType::CT_ARVC, CarlineType::CL_D2, mReverseActor, mChatteringActor, mSettingUnit,
            mTransmissionTypeChecker, mVehicleSpeedHandlerHolder, mShiftPositionSubscription,
            mReverseGearSubscription, mAutomaticEnableTimer, mAutomaticDisableTimer,
            mCameraModeContext, mDispatcher);

    mVcpuEventHandlerUnit->onRoleChanged();
    mVcpuEventHandlerUnit->onCameraRoleChanged();
}

TEST_F(VcpuEventHandlerUnitTest, vcpuEventHandlerCreation)
{
    EXPECT_CALL(mTransmissionTypeChecker, isManualTransmission())
        .Times(2)
        .WillRepeatedly(Return(false));
    EXPECT_CALL(mShiftPositionSubscription, addListener(_)).WillOnce(Return(true));
    EXPECT_CALL(mShiftPositionSubscription, removeListener(_)).WillOnce(Return(true));
    EXPECT_CALL(mReverseGearSubscription, addListener(_)).Times(0);
    EXPECT_CALL(mReverseGearSubscription, removeListener(_)).Times(0);
    EXPECT_CALL(mVehicleSpeedHandlerHolder, registerListener(_));

    std::unique_ptr<VcpuEventHandlerUnit> mVcpuEventHandlerUnit =
        std::make_unique<VcpuEventHandlerUnit>(
            CamType::CT_DRVC, CarlineType::CL_D2, mReverseActor, mChatteringActor, mSettingUnit,
            mTransmissionTypeChecker, mVehicleSpeedHandlerHolder, mShiftPositionSubscription,
            mReverseGearSubscription, mAutomaticEnableTimer, mAutomaticDisableTimer,
            mCameraModeContext, mDispatcher);

    mVcpuEventHandlerUnit->onRoleChanged();
    mVcpuEventHandlerUnit->onCameraRoleChanged();
}

TEST_F(VcpuEventHandlerUnitTest, invalidDelayChecker)
{
    EXPECT_CALL(mTransmissionTypeChecker, isManualTransmission()).WillOnce(Return(true));
    EXPECT_CALL(mShiftPositionSubscription, addListener(_)).Times(0);
    EXPECT_CALL(mReverseGearSubscription, addListener(_)).Times(0);
    EXPECT_CALL(mReverseGearSubscription, removeListener(_)).Times(0);
    EXPECT_CALL(mShiftPositionSubscription, removeListener(_)).Times(0);
    EXPECT_CALL(mVehicleSpeedHandlerHolder, registerListener(_)).Times(0);
    std::unique_ptr<VcpuEventHandlerUnit> mVcpuEventHandlerUnit =
        std::make_unique<VcpuEventHandlerUnit>(
            CamType::CT_DRVC, CarlineType::CL_WL, mReverseActor, mChatteringActor, mSettingUnit,
            mTransmissionTypeChecker, mVehicleSpeedHandlerHolder, mShiftPositionSubscription,
            mReverseGearSubscription, mAutomaticEnableTimer, mAutomaticDisableTimer,
            mCameraModeContext, mDispatcher);
}

TEST_F(VcpuEventHandlerUnitTest, invalidSpeedChecker)
{
    EXPECT_CALL(mTransmissionTypeChecker, isManualTransmission());
    EXPECT_CALL(mShiftPositionSubscription, addListener(_)).Times(0);
    EXPECT_CALL(mReverseGearSubscription, addListener(_)).Times(0);
    EXPECT_CALL(mReverseGearSubscription, removeListener(_)).Times(0);
    EXPECT_CALL(mShiftPositionSubscription, removeListener(_)).Times(0);
    EXPECT_CALL(mVehicleSpeedHandlerHolder, registerListener(_)).Times(0);

    std::unique_ptr<VcpuEventHandlerUnit> mVcpuEventHandlerUnit =
        std::make_unique<VcpuEventHandlerUnit>(
            CamType::CT_DRVC, CarlineType::CL_UNDEFINED, mReverseActor, mChatteringActor,
            mSettingUnit, mTransmissionTypeChecker, mVehicleSpeedHandlerHolder,
            mShiftPositionSubscription, mReverseGearSubscription, mAutomaticEnableTimer,
            mAutomaticDisableTimer, mCameraModeContext, mDispatcher);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
