/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticMode/VcpuManualEventHandler.h"

#include "AutomaticModeControllerUnit/AutomaticModeConfig.h"
#include "Base/CameraDaemonConstants.h"
#include "Base/EShiftLeverPosition.h"
#include "ConfigProvider/Config.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <chrono>
#include <functional>

using namespace com::mitsubishielectric::ahu::normalrvc;
using namespace std::chrono_literals;

namespace {
const std::chrono::microseconds sEarlyCameraStopDelay{200ms};
}  // namespace

VcpuManualEventHandler::VcpuManualEventHandler(
    CamType camType,
    std::weak_ptr<ICameraActor> reverseActor,
    std::weak_ptr<ICameraActor> chatteringActor,
    ISettingsUnit& settingsUnit,
    std::chrono::microseconds startDelay,
    std::chrono::microseconds stopDelay,
    const IChecker<SpeedData>& speedAndEngineOnChecker,
    IAutomaticTimerHandler& automaticEnableTimer,
    IAutomaticTimerHandler& automaticDisableTimer,
    std::weak_ptr<IReverseDebDelayEventNotifier> reverseDebDelayEventNotifier)
    : mCamType{camType}
    , mReverseActor{reverseActor}
    , mChatteringActor{chatteringActor}
    , mReverseDebDelayEventNotifier{reverseDebDelayEventNotifier}
    , mSettingsUnit{settingsUnit}
    , mIsReverse{false}
    , mSpeed{0, 0}
    , mStartCameraDelay{startDelay}
    , mStopCameraDelay{stopDelay}
    , mSpeedAndEngineOnChecker{speedAndEngineOnChecker}
    , mIsCameraRoleChanged{false}
    , mIsTouchControlRoleChanged{false}
    , mIgnitionStatus{false}
    , mAutomaticEnableTimer{automaticEnableTimer}
    , mAutomaticDisableTimer{automaticDisableTimer}
{
}

void VcpuManualEventHandler::onSpeed(const SpeedData speedData)
{
    if (mSpeed != speedData) {
        mSpeed = speedData;

        auto delayValuePtr =
            mSettingsUnit.getSettingValue(AutomaticModeConfig::getDelayType(mCamType))
                .get<EVehicleSettingStatus>();

        if (delayValuePtr && *delayValuePtr == EVehicleSettingStatus::ON &&
            mSpeedAndEngineOnChecker.check(mSpeed)) {
            MLOGI(LogFuncId::NRVC,
                  LogId::VcpuManualEventHandler_doOnSpeed_Speed_is_greater_than_limit,
                  static_cast<uint32_t>(mSpeed.vehicleSpeed));
            if (!mIsReverse) {
                mAutomaticDisableTimer.timerReset();
                disableReverseActor();
            }
        }
    }
}

void VcpuManualEventHandler::onReverseGearStatusNotified(EReverseGearStatus reverseGearStatus)
{
    MLOGI(LogFuncId::NRVC, LogId::VcpuManualEventHandler_onReverseGearStatusNotified_status,
          static_cast<uint8_t>(reverseGearStatus));
    bool isReverse = (reverseGearStatus == EReverseGearStatus::INSERTED);

    if (reverseGearStatus == EReverseGearStatus::NOT_USED || mIsReverse == isReverse) {
        return;
    }

    mIsReverse = isReverse;

    if (mIsReverse) {
        mAutomaticDisableTimer.timerReset();

        MLOGI(LogFuncId::NRVC,
              LogId::VcpuManualEventHandler_onReverseGearStatusNotified_Setup_enable_timer);

        if (mCamType != CamType::CT_NOCAM) {
            if (auto reverseDebDelayEventNotifier = mReverseDebDelayEventNotifier.lock()) {
                reverseDebDelayEventNotifier->onReverseDebDelayActivated();
            }
            mAutomaticEnableTimer.runTimer(
                mStartCameraDelay,
                std::bind(&VcpuManualEventHandler::enableReverseActorDelay, this));
        }
        else {
            MLOGI(LogFuncId::NRVC,
                  LogId::VcpuManualEventHandler_doOnReverseGearStatusNotified_cameraNotDetected);
        }
    }
    else {
        mAutomaticEnableTimer.timerReset();
        if (auto reverseDebDelayEventNotifier = mReverseDebDelayEventNotifier.lock()) {
            reverseDebDelayEventNotifier->onReverseDebDelayRejected();
        }
        processNonReversePosition();
    }
}

void VcpuManualEventHandler::onIgnStatusChanged(bool isIgnOn) { mIgnitionStatus = isIgnOn; }

void VcpuManualEventHandler::onFFCViewAWD4LOStatusChanged(EFFC4LO isFFC4LOMode)
{
    if (isFFC4LOMode == EFFC4LO::FFCNon4LO || isFFC4LOMode == EFFC4LO::FFC4LO) {
        mAutomaticDisableTimer.timerReset();
    }
}

void VcpuManualEventHandler::processNonReversePosition()
{
    MLOGI(LogFuncId::NRVC, LogId::VcpuManualEventHandler_processNonReversePosition);

    auto delayValuePtr = mSettingsUnit.getSettingValue(AutomaticModeConfig::getDelayType(mCamType))
                             .get<EVehicleSettingStatus>();

    if (delayValuePtr && *delayValuePtr == EVehicleSettingStatus::ON && isCameraRoleChanged() &&
        mIgnitionStatus) {
        if (mSpeedAndEngineOnChecker.check(mSpeed)) {
            MLOGI(LogFuncId::NRVC,
                  LogId::VcpuManualEventHandler_processChattering_Speed_is_greater_than_limit,
                  static_cast<uint32_t>(mSpeed.vehicleSpeed));
            disableReverseActor();
        }
        else {
            processChattering();
        }
    }
    else {
        mAutomaticDisableTimer.timerReset();
        disableReverseActor();
    }
}

void VcpuManualEventHandler::processChattering()
{
    if (auto chatteringActor = mChatteringActor.lock()) {
        if (chatteringActor->enable()) {
            MLOGI(LogFuncId::NRVC,
                  LogId::VcpuManualEventHandler_processChattering_Wait_for_stop_timeout);
            // start disable timer
            mAutomaticDisableTimer.runTimer(
                isTouchControlRoleChanged() ? mStopCameraDelay : sEarlyCameraStopDelay,
                std::bind(&VcpuManualEventHandler::disableChatteringActorDelay, this));
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::VcpuManualEventHandler_processChattering_failed_to_start_chattering);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::VcpuManualEventHandler_processChattering_chattering_actor_is_null);
    }
}

void VcpuManualEventHandler::disableReverseActor()
{
    if (isCameraRoleChanged() && !isTouchControlRoleChanged()) {
        processChattering();
    }
    else if (auto reverseActor = mReverseActor.lock()) {
        if (!reverseActor->disable()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::VcpuManualEventHandler_disableReverseActor_failed_to_stop_camera);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::VcpuManualEventHandler_disableReverseActor_reverse_actor_is_null);
    }
}

void VcpuManualEventHandler::enableReverseActorDelay()
{
    MLOGD(LogFuncId::NRVC,
          LogId::VcpuManualEventHandler_enableReverseActorDelay_Starting_camera_by_timeout);

    if (auto reverseActor = mReverseActor.lock()) {
        if (!reverseActor->enable()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::VcpuManualEventHandler_enableReverseActorDelay_failed_to_start_camera);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::VcpuManualEventHandler_enableReverseActorDelay_reverse_actor_is_null);
    }
}

void VcpuManualEventHandler::disableChatteringActorDelay()
{
    MLOGD(LogFuncId::NRVC,
          LogId::VcpuManualEventHandler_disableChatteringActorDelay_Stopping_camera_by_timeout);

    if (auto chatteringActor = mChatteringActor.lock()) {
        if (!chatteringActor->disable()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::VcpuManualEventHandler_disableChatteringActorDelay_failed_to_stop_camera);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::VcpuManualEventHandler_disableChatteringActorDelay_chattering_actor_is_null);
    }
}

void VcpuManualEventHandler::onCameraRoleChanged() { mIsCameraRoleChanged = true; }

void VcpuManualEventHandler::onRoleChanged() { mIsTouchControlRoleChanged = true; }

bool VcpuManualEventHandler::isCameraRoleChanged() const { return mIsCameraRoleChanged; }

bool VcpuManualEventHandler::isTouchControlRoleChanged() const
{
    return mIsTouchControlRoleChanged;
}
