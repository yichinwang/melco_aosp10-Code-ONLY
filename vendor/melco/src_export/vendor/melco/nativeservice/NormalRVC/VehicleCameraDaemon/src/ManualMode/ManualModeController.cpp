/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ManualModeController.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

ManualModeController::ManualModeController(std::weak_ptr<ICameraActor> manualControl,
                                           std::weak_ptr<ICameraActor> shiftControl)
    : mManualControl{manualControl}
    , mShiftControl{shiftControl}
    , mShiftLeverPosition{EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE}
{
}

bool ManualModeController::enable()
{
    bool result{false};
    if (auto manualActor = mManualControl.lock()) {
        result = manualActor->enable();
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ManualModeController_enable_manual_actor_is_null);
    }
    return result;
}

bool ManualModeController::disable()
{
    bool result{false};
    if (auto manualActor = mManualControl.lock()) {
        result = manualActor->disable();
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ManualModeController_disable_manual_actor_is_null);
    }
    notifyListeners<&IActorDisable::disable>();

    return result;
}

bool ManualModeController::disableByShift()
{
    bool result{false};
    if (auto shiftActor = mShiftControl.lock()) {
        result = shiftActor->disable();
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::ManualModeController_disable_shift_actor_is_null);
    }
    notifyListeners<&IActorDisable::disable>();

    return result;
}

void ManualModeController::onShiftLeverPositionNotified(EShiftLeverPosition shiftLeverPosition)
{
    if (mShiftLeverPosition != shiftLeverPosition) {
        MLOGD(LogFuncId::NRVC,
              LogId::ManualModeController_onShiftLeverPositionNotified_updateEShiftLeverPosition);
        mShiftLeverPosition = shiftLeverPosition;

        if (mShiftLeverPosition == EShiftLeverPosition::PARK) {
            if (!disableByShift()) {
                MLOGD(LogFuncId::NRVC,
                      LogId::ManualModeController_onShiftLeverPositionNotified_CameraWasNotStopped);
            }
        }
    }
}

void ManualModeController::onTimerExpired()
{
    MLOGD(LogFuncId::NRVC, LogId::ManualModeController_onTimerExpired_DisablingCameraByTimeout);
    if (!disable()) {
        MLOGD(LogFuncId::NRVC,
              LogId::
                  ManualModeController_onTimerExpired_DisablingCameraByTimeout_CameraWasNotStopped);
    }
}
