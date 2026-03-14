/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticMode/VcpuAutomaticEventHandler.h"

#include "AutomaticModeControllerUnit/AutomaticModeConfig.h"
#include "Base/CameraDaemonConstants.h"
#include "Base/EShiftLeverPosition.h"
#include "ConfigProvider/Config.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <chrono>

using namespace com::mitsubishielectric::ahu::normalrvc;
using namespace std::chrono_literals;

namespace {
const std::chrono::microseconds sEarlyCameraStopDelay{200ms};
}  // namespace

VcpuAutomaticEventHandler::VcpuAutomaticEventHandler(
    CamType camType,
    std::weak_ptr<ICameraActor> reverseActor,
    std::weak_ptr<ICameraActor> chatteringActor,
    ISettingsUnit& settingsUnit,
    std::chrono::microseconds startDelay,
    std::chrono::microseconds stopDelay,
    const IChecker<SpeedData>& speedChecker,
    const IChecker<EShiftLeverPosition>& delayChecker,
    IAutomaticTimerHandler& automaticEnableTimer,
    IAutomaticTimerHandler& automaticDisableTimer,
    std::weak_ptr<IReverseDebDelayEventNotifier> reverseDebDelayEventNotifier)
    : mCamType{camType}
    , mReverseActor{reverseActor}
    , mChatteringActor{chatteringActor}
    , mReverseDebDelayEventNotifier{reverseDebDelayEventNotifier}
    , mSettingsUnit{settingsUnit}
    , mShiftLeverPosition{EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE}
    , mSpeed{0, 0}
    , mStartCameraDelay{startDelay}
    , mStopCameraDelay{stopDelay}
    , mSpeedChecker{speedChecker}
    , mDelayChecker{delayChecker}
    , mIsCameraRoleChanged{false}
    , mIsTouchControlRoleChanged{false}
    , mIgnitionStatus{false}
    , mAutomaticEnableTimer{automaticEnableTimer}
    , mAutomaticDisableTimer{automaticDisableTimer}
{
}

void VcpuAutomaticEventHandler::onSpeed(SpeedData speedData)
{
    if (mSpeed != speedData) {
        MLOGI(LogFuncId::NRVC, LogId::VcpuAutomaticEventHandler_onSpeed_Update,
              static_cast<uint16_t>(speedData.vehicleSpeed));

        mSpeed = speedData;
        auto delayValuePtr =
            mSettingsUnit.getSettingValue(AutomaticModeConfig::getDelayType(mCamType))
                .get<EVehicleSettingStatus>();

        if (delayValuePtr && *delayValuePtr == EVehicleSettingStatus::ON &&
            mSpeedChecker.check(mSpeed)) {
            if (mDelayChecker.check(mShiftLeverPosition)) {
                mAutomaticDisableTimer.timerReset();
                disableReverseActor();
            }
        }
    }
}

void VcpuAutomaticEventHandler::onShiftLeverPositionNotified(EShiftLeverPosition shiftLeverPosition)
{
    if (mShiftLeverPosition != shiftLeverPosition) {
        MLOGI(LogFuncId::NRVC, LogId::VcpuAutomaticEventHandler_onShiftLeverPosition_Update,
              static_cast<uint8_t>(shiftLeverPosition));

        LogHash();

        // if gear position is changed from R to non-R, reset enable timer
        if (mShiftLeverPosition == EShiftLeverPosition::REVERSE) {
            mAutomaticEnableTimer.timerReset();
            if (auto reverseDebDelayEventNotifier = mReverseDebDelayEventNotifier.lock()) {
                reverseDebDelayEventNotifier->onReverseDebDelayRejected();
            }
        }

        // if gear position is changed from non-R to R
        if (shiftLeverPosition == EShiftLeverPosition::REVERSE) {
            // stop disable timer
            mAutomaticDisableTimer.timerReset();

            if (mCamType != CamType::CT_NOCAM) {
                if (auto reverseDebDelayEventNotifier = mReverseDebDelayEventNotifier.lock()) {
                    reverseDebDelayEventNotifier->onReverseDebDelayActivated();
                }
                mAutomaticEnableTimer.runTimer(
                    mStartCameraDelay,
                    std::bind(&VcpuAutomaticEventHandler::enableReverseActorDelay, this));
            }
            else {
                MLOGI(LogFuncId::NRVC,
                      LogId::VcpuAutomaticEventHandler_onShiftLeverPosition_cameraNotDetected);
            }
        }
        else {
            auto delayValuePtr =
                mSettingsUnit.getSettingValue(AutomaticModeConfig::getDelayType(mCamType))
                    .get<EVehicleSettingStatus>();

            if (mDelayChecker.check(shiftLeverPosition) && delayValuePtr &&
                *delayValuePtr == EVehicleSettingStatus::ON && isCameraRoleChanged() &&
                mIgnitionStatus) {
                if (mShiftLeverPosition == EShiftLeverPosition::REVERSE &&
                    !processSpeedLimitCheck()) {
                    processChattering();
                }
            }
            else {
                // stop disable timer
                mAutomaticDisableTimer.timerReset();
                disableReverseActor();
            }
        }

        mShiftLeverPosition = shiftLeverPosition;
    }
}

void VcpuAutomaticEventHandler::onIgnStatusChanged(bool isIgnOn)
{
    mIgnitionStatus = isIgnOn;

    if (!mIgnitionStatus) {
        mAutomaticDisableTimer.timerReset();
    }
}

void VcpuAutomaticEventHandler::onFFCViewAWD4LOStatusChanged(EFFC4LO isFFC4LOMode)
{
    if (isFFC4LOMode == EFFC4LO::FFCNon4LO || isFFC4LOMode == EFFC4LO::FFC4LO) {
        mAutomaticDisableTimer.timerReset();
    }
}

bool VcpuAutomaticEventHandler::processSpeedLimitCheck()
{
    bool result = false;
    if (mSpeedChecker.check(mSpeed)) {  // speed greater that limit
        MLOGI(LogFuncId::NRVC,
              VcpuAutomaticEventHandler_processSpeedLimitCheck_disableReverseActor_by_speed_limit,
              static_cast<uint32_t>(mSpeed.vehicleSpeed));
        disableReverseActor();
        result = true;
    }
    return result;
}

void VcpuAutomaticEventHandler::processChattering()
{
    if (auto chatteringActor = mChatteringActor.lock()) {
        if (chatteringActor->enable()) {
            MLOGI(LogFuncId::NRVC,
                  LogId::VcpuAutomaticEventHandler_processChattering_Wait_for_stop_timeout);
            // start disable timer

            mAutomaticDisableTimer.runTimer(
                isTouchControlRoleChanged() ? mStopCameraDelay : sEarlyCameraStopDelay,
                std::bind(&VcpuAutomaticEventHandler::disableChatteringActorDelay, this));
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::VcpuAutomaticEventHandler_processChattering_failed_to_start_chattering);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::VcpuAutomaticEventHandler_processChattering_chattering_actor_is_null);
    }
}

void VcpuAutomaticEventHandler::disableReverseActor()
{
    if (isCameraRoleChanged() && !isTouchControlRoleChanged()) {
        processChattering();
    }
    else if (auto reverseActor = mReverseActor.lock()) {
        if (!reverseActor->disable()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::VcpuAutomaticEventHandler_disableReverseActor_failed_to_stop_camera);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::VcpuAutomaticEventHandler_disableReverseActor_reverse_actor_is_null);
    }
}

void VcpuAutomaticEventHandler::enableReverseActorDelay()
{
    MLOGD(LogFuncId::NRVC,
          LogId::VcpuAutomaticEventHandler_enableReverseActorDelay_Starting_camera_by_timeout);

    if (auto reverseActor = mReverseActor.lock()) {
        if (!reverseActor->enable()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::VcpuAutomaticEventHandler_enableReverseActorDelay_failed_to_start_camera);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::VcpuAutomaticEventHandler_enableReverseActorDelay_reverse_actor_is_null);
    }
}

void VcpuAutomaticEventHandler::disableChatteringActorDelay()
{
    MLOGD(LogFuncId::NRVC,
          LogId::VcpuAutomaticEventHandler_disableChatteringActorDelay_Stopping_camera_by_timeout);

    if (auto chatteringActor = mChatteringActor.lock()) {
        if (!chatteringActor->disable()) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::VcpuAutomaticEventHandler_disableChatteringActorDelay_failed_to_stop_camera);
        }
    }
    else {
        MLOGW(
            LogFuncId::NRVC,
            LogId::VcpuAutomaticEventHandler_disableChatteringActorDelay_chattering_actor_is_null);
    }
}

void VcpuAutomaticEventHandler::onCameraRoleChanged() { mIsCameraRoleChanged = true; }

void VcpuAutomaticEventHandler::onRoleChanged() { mIsTouchControlRoleChanged = true; }

bool VcpuAutomaticEventHandler::isCameraRoleChanged() const { return mIsCameraRoleChanged; }

bool VcpuAutomaticEventHandler::isTouchControlRoleChanged() const
{
    return mIsTouchControlRoleChanged;
}
