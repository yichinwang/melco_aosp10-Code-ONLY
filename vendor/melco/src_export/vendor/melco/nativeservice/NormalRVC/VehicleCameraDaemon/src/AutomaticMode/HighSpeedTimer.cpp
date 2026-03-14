/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HighSpeedTimer.h"
#include "Base/CameraDaemonConstants.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

HighSpeedTimer::HighSpeedTimer(
    std::weak_ptr<IDispatcher> dispatcher,
    std::shared_ptr<IChecker<SpeedData>> speedChecker,
    std::chrono::microseconds timeout,
    std::weak_ptr<IHighSpeedTimerEventNotifier> highSpeedTimerEventNotifier)
    : mDispatcher{dispatcher}
    , mHighSpeedTimerEventNotifier{highSpeedTimerEventNotifier}
    , mTimeout{timeout}
    , mHandle{}
    , mSpeedChecker{speedChecker}
    , mSpeed{0, 0}
    , mIsReversePosition{false}
    , mIsTimerActive{false}
    , mIsCameraActive{false}
{
}

HighSpeedTimer::~HighSpeedTimer() { rejectTimer(); }

void HighSpeedTimer::onCameraImageShown(ECameraTarget shownCamera)
{
    bool isShown = isValidCameraValue(shownCamera);

    MLOGD(LogFuncId::NRVC, LogId::HighSpeedTimer_onCameraImageShown_camera_is_shown,
          static_cast<int8_t>(shownCamera));

    std::lock_guard<std::mutex> lock(mMutex);

    if (isShown != mIsCameraActive) {
        mIsCameraActive = isShown;
        process();
    }
}

void HighSpeedTimer::onSpeed(SpeedData speedData)
{
    std::lock_guard<std::mutex> lock(mMutex);

    if (speedData != mSpeed) {
        mSpeed = speedData;
        process();
    }
}

void HighSpeedTimer::onShiftLeverPositionNotified(EShiftLeverPosition position)
{
    MLOGD(LogFuncId::NRVC, LogId::HighSpeedTimer_onShiftLeverPositionNotified_shift_position,
          static_cast<uint8_t>(position));

    std::lock_guard<std::mutex> lock(mMutex);
    mIsReversePosition = position == EShiftLeverPosition::REVERSE;

    if (position != EShiftLeverPosition::PARK) {
        process();
    }
    else {
        rejectTimer();
    }
}

void HighSpeedTimer::onReverseGearStatusNotified(EReverseGearStatus reverseGearStatus)
{
    MLOGD(LogFuncId::NRVC, LogId::HighSpeedTimer_onReverseGearStatusNotified_reverse_gear_status,
          static_cast<uint8_t>(reverseGearStatus));

    std::lock_guard<std::mutex> lock(mMutex);
    mIsReversePosition = reverseGearStatus == EReverseGearStatus::INSERTED;
    process();
}

void HighSpeedTimer::process()
{
    if (mSpeedChecker && mSpeedChecker->check(mSpeed) && mIsCameraActive && !mIsReversePosition) {
        if (!mIsTimerActive) {
            mIsTimerActive = true;
            MLOGD(LogFuncId::NRVC, LogId::HighSpeedTimer_process_Started_disabling_timeout);
            if (auto notifier = mHighSpeedTimerEventNotifier.lock())
                notifier->onHighSpeedTimerActivated();

            if (auto dispatcher = mDispatcher.lock()) {
                mHandle = dispatcher->RunAsync(mTimeout, [this] {
                    MLOGD(LogFuncId::NRVC, LogId::HighSpeedTimer_process_Running_task_by_timeout);
                    if (auto notifier = mHighSpeedTimerEventNotifier.lock())
                        notifier->onHighSpeedTimerCompleted();
                    notifyListeners<&IHighSpeedTimerListener::onTimerExpired>();
                    mIsTimerActive = false;
                });
            }
            else {
                MLOGW(LogFuncId::NRVC, LogId::HighSpeedTimer_process_Dispatcher_is_not_created);
            }
        }
    }
    else {
        rejectTimer();
    }
}

void HighSpeedTimer::rejectTimer()
{
    MLOGD(LogFuncId::NRVC, LogId::HighSpeedTimer_rejectTimer_call_with_timer_active,
          mIsTimerActive);

    if (auto notifier = mHighSpeedTimerEventNotifier.lock())
        notifier->onHighSpeedTimerRejected();

    if (mIsTimerActive) {
        mIsTimerActive = false;

        if (auto dispatcher = mDispatcher.lock()) {
            dispatcher->RemoveAsyncTask(mHandle);
        }
    }
}
