/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "AutomaticMode/AutomaticTimerHandler.h"
#include "AutomaticMode/VcpuEventHandlerUnit.h"
#include "Base/Dispatcher/Dispatcher.h"
#include "Base/Notifications/MockListenerContainer.h"
#include "Camera/CameraControl/MockICameraActor.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "ConfigProvider/MockITransmissionTypeChecker.h"
#include "ConfigProvider/VehicleSpeed/MockIVehicleSpeedHandlerHolder.h"
#include "CpuComInteraction/ReverseGearHandler.h"
#include "CpuComInteraction/ShiftLeverPositionConverter.h"
#include "CpuComInteraction/ShiftLeverPositionHandler.h"
#include "Settings/MockISettingsUnit.h"
#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Return;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
std::vector<uint8_t> PAYLOAD(REVERSE_GEAR_DATA_SIZE, 0);
std::vector<uint8_t> PAYLOAD_SHIFT(SHIFT_LEVER_POSITION_DATA_SIZE, 0);
}  // namespace

class CACDF_137936 : public ::testing::Test {
protected:
    std::shared_ptr<MockICameraActor> mReverseActor{new MockICameraActor};
    std::shared_ptr<MockICameraActor> mChatteringActor{new MockICameraActor};
    MockISettingsUnit mSettingUnit;
    MockITransmissionTypeChecker mTransmissionTypeChecker;
    MockIVehicleSpeedHandlerHolder mVehicleSpeedHandlerHolder;
    MockListenerContainer<IShiftLeverPositionListener> mShiftPositionSubscription;
    MockListenerContainer<IReverseGearStatusListener> mReverseGearSubscription;
    ReverseGearHandler mReverseGearHandler;
    ShiftLeverPositionHandler mShiftLeverPositionHandler;
    std::shared_ptr<IDispatcher> mDispatcher{std::make_shared<Dispatcher>()};
    AutomaticTimerHandler mAutomaticEnableTimer{mDispatcher};
    AutomaticTimerHandler mAutomaticDisableTimer{mDispatcher};
    std::shared_ptr<MockICameraModeContext> mCameraModeContext{
        std::make_shared<MockICameraModeContext>()};
};

TEST_F(CACDF_137936,
       manual_transmition_do_not_enable_camera_when_reverse_gear_inserted_if_no_camera_type)
{
    EXPECT_CALL(mTransmissionTypeChecker, isManualTransmission()).WillRepeatedly(Return(true));
    EXPECT_CALL(mShiftPositionSubscription, addListener(_)).Times(0);
    EXPECT_CALL(mShiftPositionSubscription, removeListener(_)).Times(0);
    EXPECT_CALL(mVehicleSpeedHandlerHolder, registerListener(_));

    std::unique_ptr<VcpuEventHandlerUnit> mVcpuEventHandlerUnit =
        std::make_unique<VcpuEventHandlerUnit>(
            CamType::CT_NOCAM, CarlineType::CL_D2, mReverseActor, mChatteringActor, mSettingUnit,
            mTransmissionTypeChecker, mVehicleSpeedHandlerHolder, mShiftPositionSubscription,
            mReverseGearHandler, mAutomaticEnableTimer, mAutomaticDisableTimer, mCameraModeContext,
            mDispatcher);

    mVcpuEventHandlerUnit->onRoleChanged();
    mVcpuEventHandlerUnit->onCameraRoleChanged();

    // check if reverse actor do not enable the camera
    EXPECT_CALL(*mReverseActor, enable()).Times(0);

    // emulating receiving inserted reverse gear
    PAYLOAD[REVERSE_GEAR_STATUS_INDEX] = static_cast<uint8_t>(EReverseGearStatus::INSERTED);
    mReverseGearHandler.process(PAYLOAD);
    mDispatcher->Stop();
}

TEST_F(CACDF_137936,
       automatic_transmition_do_not_enable_camera_when_reverse_gear_inserted_if_no_camera_type)
{
    EXPECT_CALL(mTransmissionTypeChecker, isManualTransmission()).WillRepeatedly(Return(false));
    EXPECT_CALL(mReverseGearSubscription, addListener(_)).Times(0);
    EXPECT_CALL(mReverseGearSubscription, removeListener(_)).Times(0);
    EXPECT_CALL(mVehicleSpeedHandlerHolder, registerListener(_));

    std::unique_ptr<VcpuEventHandlerUnit> mVcpuEventHandlerUnit =
        std::make_unique<VcpuEventHandlerUnit>(
            CamType::CT_NOCAM, CarlineType::CL_D2, mReverseActor, mChatteringActor, mSettingUnit,
            mTransmissionTypeChecker, mVehicleSpeedHandlerHolder, mShiftLeverPositionHandler,
            mReverseGearSubscription, mAutomaticEnableTimer, mAutomaticDisableTimer,
            mCameraModeContext, mDispatcher);

    mVcpuEventHandlerUnit->onRoleChanged();
    mVcpuEventHandlerUnit->onCameraRoleChanged();

    // check if reverse actor do not enable the camera
    EXPECT_CALL(*mReverseActor, enable()).Times(0);

    // emulating receiving shift lever position change to reverse
    PAYLOAD_SHIFT[GEAR_POSITION_DATA] = static_cast<uint8_t>(EShiftLeverPosition::REVERSE);
    mShiftLeverPositionHandler.process(PAYLOAD_SHIFT);
    mDispatcher->Stop();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
