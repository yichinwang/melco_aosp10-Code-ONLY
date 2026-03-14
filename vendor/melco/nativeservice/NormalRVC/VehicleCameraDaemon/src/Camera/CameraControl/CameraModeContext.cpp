/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraModeContext.h"
#include "Camera/ECameraTarget.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

CameraModeContext::CameraModeContext(
    std::shared_ptr<IEventQueuePusher<InternalCameraEvent>> eventQueue)
    : mEventQueue{eventQueue}
    , mFlags{0}
    , mStartedCamera{ECameraTarget::NONE}
    , mShiftLeverPosition{EShiftLeverPosition::NO_SELECTION_ACTIVE_OR_AVAILABLE}
{
}

void CameraModeContext::onReverseDebDelayActivated()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraModeContext_onReverseDebDelayActivated);
    std::lock_guard<std::shared_mutex> lk{mSMutex};
    mFlags.set(EStateReverseDebDelayActivated);
}

void CameraModeContext::onReverseDebDelayRejected()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraModeContext_onReverseDebDelayRejected);
    std::lock_guard<std::shared_mutex> lk{mSMutex};
    mFlags.reset(EStateReverseDebDelayActivated);
}

bool CameraModeContext::isReverseDebDelayActivated()
{
    std::shared_lock<std::shared_mutex> lk{mSMutex};
    return mFlags.test(EStateReverseDebDelayActivated);
}

void CameraModeContext::onAutoModeActivated()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraModeContext_onAutoModeActivated);
    std::lock_guard<std::shared_mutex> lk{mSMutex};
    mFlags.set(EStateAutoModeActivated);
    mFlags.reset(EStateReverseDebDelayActivated);
    mFlags.reset(EStateAutoModeCompleting);
    mFlags.reset(EStateChatteringActivated);
    mFlags.reset(EStateChatteringCompleting);
}

void CameraModeContext::onAutoModeRejected()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraModeContext_onAutoModeRejected);
    std::lock_guard<std::shared_mutex> lk{mSMutex};
    mFlags.reset(EStateAutoModeActivated);
    mFlags.reset(EStateAutoModeCompleting);
}

void CameraModeContext::onAutoModeCompleted()
{
    std::lock_guard<std::shared_mutex> lk{mSMutex};
    if (!mActivatedCameras.empty() && mFlags.test(EStateAutoModeActivated)) {
        mFlags.set(EStateAutoModeCompleting);
        MLOGD(LogFuncId::NRVC,
              LogId::CameraModeContext_onAutoModeCompleted_main_camera_stop_is_expected);
    }
    else {
        mFlags.reset(EStateAutoModeActivated);
        mFlags.reset(EStateAutoModeCompleting);
        MLOGD(LogFuncId::NRVC, LogId::CameraModeContext_onAutoModeCompleted_auto_mode_was_rejected);
    }
}

bool CameraModeContext::isAutoModeActivated()
{
    std::shared_lock<std::shared_mutex> lk{mSMutex};
    return mFlags.test(EStateAutoModeActivated);
}

bool CameraModeContext::isAutoModeCompleting()
{
    std::shared_lock<std::shared_mutex> lk{mSMutex};
    return mFlags.test(EStateAutoModeCompleting);
}

void CameraModeContext::onChatteringActivated()
{
    std::lock_guard<std::shared_mutex> lk{mSMutex};
    mFlags.set(EStateChatteringActivated);
    mFlags.reset(EStateChatteringCompleting);

    if (mShiftLeverPosition != EShiftLeverPosition::PARK && isValidCameraValue(mStartedCamera)) {
        mEventQueue->putEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated, mStartedCamera));

        MLOGD(LogFuncId::NRVC, LogId::CameraModeContext_onChatteringActivated_notified,
              static_cast<int32_t>(mStartedCamera));
    }
    else {
        MLOGD(LogFuncId::NRVC,
              LogId::CameraModeContext_onChatteringActivated_notified_pending_camera_started);
    }
}

void CameraModeContext::onChatteringRejected()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraModeContext_onChatteringRejected);
    std::lock_guard<std::shared_mutex> lk{mSMutex};
    mFlags.reset(EStateChatteringActivated);
    mFlags.reset(EStateChatteringCompleting);
    mFlags.reset(EStateAutoModeActivated);
    mFlags.reset(EStateAutoModeCompleting);
}

void CameraModeContext::onChatteringCompleted()
{
    std::lock_guard<std::shared_mutex> lk{mSMutex};
    if (!mActivatedCameras.empty() && mFlags.test(EStateChatteringActivated)) {
        mFlags.set(EStateChatteringCompleting);
        MLOGD(LogFuncId::NRVC,
              LogId::CameraModeContext_onChatteringCompleted_main_camera_stop_is_expected);
    }
    else {
        mFlags.reset(EStateChatteringActivated);
        mFlags.reset(EStateChatteringCompleting);
        mFlags.reset(EStateAutoModeActivated);
        mFlags.reset(EStateAutoModeCompleting);
        MLOGD(LogFuncId::NRVC,
              LogId::CameraModeContext_onChatteringCompleted_chattering_was_rejected);
    }
}

bool CameraModeContext::isChatteringActivated()
{
    std::shared_lock<std::shared_mutex> lk{mSMutex};
    return mFlags.test(EStateChatteringActivated);
}

bool CameraModeContext::isChatteringCompleting()
{
    std::shared_lock<std::shared_mutex> lk{mSMutex};
    return mFlags.test(EStateChatteringCompleting);
}

void CameraModeContext::onHighSpeedTimerActivated()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraModeContext_onHighSpeedTimerActivated);
    std::lock_guard<std::shared_mutex> lk{mSMutex};
    mFlags.set(EStateHighSpeedTimerActivated);
    mFlags.reset(EStateHighSpeedTimerCompleting);
}

void CameraModeContext::onHighSpeedTimerRejected()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraModeContext_onHighSpeedTimerRejected);
    std::lock_guard<std::shared_mutex> lk{mSMutex};
    mFlags.reset(EStateHighSpeedTimerActivated);
    mFlags.reset(EStateHighSpeedTimerCompleting);
}

void CameraModeContext::onHighSpeedTimerCompleted()
{
    std::lock_guard<std::shared_mutex> lk{mSMutex};
    if (!mActivatedCameras.empty() && mFlags.test(EStateHighSpeedTimerActivated)) {
        mFlags.set(EStateHighSpeedTimerCompleting);
        MLOGD(LogFuncId::NRVC,
              LogId::CameraModeContext_onHighSpeedTimerCompleted_main_camera_stop_is_expected);
    }
    else {
        mFlags.reset(EStateHighSpeedTimerActivated);
        mFlags.reset(EStateHighSpeedTimerCompleting);
        MLOGD(LogFuncId::NRVC,
              LogId::CameraModeContext_onHighSpeedTimerCompleted_high_speed_timer_was_rejected);
    }
}

bool CameraModeContext::isHighSpeedTimerActivated()
{
    std::shared_lock<std::shared_mutex> lk{mSMutex};
    return mFlags.test(EStateHighSpeedTimerActivated);
}

bool CameraModeContext::isHighSpeedTimerCompleting()
{
    std::shared_lock<std::shared_mutex> lk{mSMutex};
    return mFlags.test(EStateHighSpeedTimerCompleting);
}

void CameraModeContext::onCameraEvent(InternalCameraEvent event)
{
    ECameraEvent currentEvent = event.getEvent();
    ECameraTarget targetCamera = event.getCamera();

    MLOGD(LogFuncId::NRVC, LogId::CameraModeContext_onCameraEvent_notified,
          static_cast<int32_t>(currentEvent), static_cast<int32_t>(targetCamera));

    std::lock_guard<std::shared_mutex> lk{mSMutex};

    switch (currentEvent) {
    case ECameraEvent::ECameraActivated:
    case ECameraEvent::ECameraActivatedManually:
    case ECameraEvent::ECameraActivatedEngMode:
    case ECameraEvent::ECameraUpdatedTarget:
        mActivatedCameras.insert(targetCamera);
        break;

    case ECameraEvent::ECameraStarted:
    case ECameraEvent::ECameraUnavailable:
        if (mActivatedCameras.count(targetCamera)) {
            mStartedCamera = targetCamera;
            if (mShiftLeverPosition != EShiftLeverPosition::PARK &&
                mFlags.test(EStateChatteringActivated)) {
                if (!mFlags.test(EStateChatteringCompleting)) {
                    mEventQueue->putEvent(InternalCameraEvent{
                        ECameraEvent::ECameraStopChatteringActivated, targetCamera});
                    MLOGD(LogFuncId::NRVC,
                          LogId::CameraModeContext_onCameraEvent_chattering_enabled_notified,
                          static_cast<int32_t>(targetCamera));
                }
            }
            else {
                MLOGD(LogFuncId::NRVC,
                      LogId::CameraModeContext_onCameraEvent_pending_chattering_enabled,
                      static_cast<int32_t>(targetCamera));
            }
        }
        break;

    case ECameraEvent::ECameraStopped:
        mActivatedCameras.erase(targetCamera);
        if (mActivatedCameras.empty()) {
            mStartedCamera = ECameraTarget::NONE;
            if (mFlags.test(EStateAutoModeCompleting) || mFlags.test(EStateChatteringCompleting)) {
                MLOGD(LogFuncId::NRVC,
                      LogId::CameraModeContext_onCameraEvent_auto_mode_is_completed);
                mFlags.reset(EStateAutoModeActivated);
                mFlags.reset(EStateAutoModeCompleting);
                mFlags.reset(EStateChatteringActivated);
                mFlags.reset(EStateChatteringCompleting);
            }

            if (mFlags.test(EStateHighSpeedTimerCompleting)) {
                MLOGD(LogFuncId::NRVC,
                      LogId::CameraModeContext_onCameraEvent_high_speed_timer_is_completed);
                mFlags.reset(EStateHighSpeedTimerActivated);
                mFlags.reset(EStateHighSpeedTimerCompleting);
            }
        }
        break;

    default:
        break;
    }
}

void CameraModeContext::onShiftLeverPositionNotified(EShiftLeverPosition shiftLeverPosition)
{
    std::lock_guard<std::shared_mutex> lk{mSMutex};
    mShiftLeverPosition = shiftLeverPosition;
}
