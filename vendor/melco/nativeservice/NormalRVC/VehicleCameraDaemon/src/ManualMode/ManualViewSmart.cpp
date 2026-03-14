/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ManualMode/ManualViewSmart.h"
#include "Camera/CameraControl/IAutoModeStatusChecker.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

ManualViewSmart::ManualViewSmart(
    std::weak_ptr<IViewSynchronizer> viewSynchronizer,
    std::weak_ptr<ICameraActor> cameraActor,
    std::weak_ptr<ICameraSwitchController> cameraSwitchController,
    CameraStatusSubscription& cameraStatusSubscription,
    IDelayChecker& delayChecker,
    std::weak_ptr<IReverseDebDelayStatusChecker> reverseDebDelayStatusChecker,
    std::weak_ptr<IAutoModeStatusChecker> autoModeStatusChecker,
    std::weak_ptr<IChatteringStatusChecker> chatteringStatusChecker,
    std::weak_ptr<IHighSpeedTimerStatusChecker> highSpeedTimerStatusChecker)
    : mViewSynchronizer{viewSynchronizer}
    , mCameraActor{cameraActor}
    , mCameraSwitchController{cameraSwitchController}
    , mCameraStatusSubscription{cameraStatusSubscription}
    , mDelayChecker{delayChecker}
    , mReverseDebDelayStatusChecker{reverseDebDelayStatusChecker}
    , mAutoModeStatusChecker{autoModeStatusChecker}
    , mChatteringStatusChecker{chatteringStatusChecker}
    , mHighSpeedTimerStatusChecker{highSpeedTimerStatusChecker}
{
}

bool ManualViewSmart::start(int view)
{
    bool result{false};

    do {
        auto reverseDebDelayChecker = mReverseDebDelayStatusChecker.lock();
        if (reverseDebDelayChecker && reverseDebDelayChecker->isReverseDebDelayActivated()) {
            MLOGW(LogFuncId::NRVC, LogId::ManualViewSmart_start_blocked_by_reverse_deb_delay);
            break;
        }

        auto autoModeChecker = mAutoModeStatusChecker.lock();
        if (autoModeChecker && autoModeChecker->isAutoModeCompleting()) {
            MLOGW(LogFuncId::NRVC, LogId::ManualViewSmart_start_blocked_by_auto_mode_completion);
            break;
        }

        auto chatteringChecker = mChatteringStatusChecker.lock();
        if (chatteringChecker && chatteringChecker->isChatteringCompleting()) {
            MLOGW(LogFuncId::NRVC, LogId::ManualViewSmart_start_blocked_by_chattering_completion);
            break;
        }

        auto highSpeedTimerChecker = mHighSpeedTimerStatusChecker.lock();
        if (highSpeedTimerChecker && highSpeedTimerChecker->isHighSpeedTimerCompleting()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::ManualViewSmart_start_blocked_by_high_speed_timer_completion);
            break;
        }

        auto viewSynchronizer = mViewSynchronizer.lock();
        if (!viewSynchronizer) {
            MLOGW(LogFuncId::NRVC, LogId::ManualViewSmart_start_view_synchronizer_is_nullptr);
            break;
        }

        if (!viewSynchronizer->requestView(view)) {
            MLOGW(LogFuncId::NRVC, LogId::ManualViewSmart_start_request_view_failed, view);
            break;
        }

        if (auto cameraActorPtr = mCameraActor.lock()) {
            result = cameraActorPtr->enable();
            if (!result) {
                MLOGW(LogFuncId::NRVC, LogId::ManualViewSmart_start_failed_due_to_camera_actor);
            }
        }
    } while (false);

    if (!result) {
        auto switchController = mCameraSwitchController.lock();
        if (switchController) {
            if (!isValidCameraValue(switchController->getTargetCamera())) {
                // If there is no other active cameras, cameraHMI loses the chance to finish
                // itself. To finish, ECameraDeactivated should be sent.
                mCameraStatusSubscription.sendCameraStatus(ECameraEvent::ECameraDeactivated);
                result = true;
            }
            else {
                // If there is an active cameras, send ECameraBlocked for cameraHMI to get
                // the change to recover current camera HMI contents.
                mCameraStatusSubscription.sendCameraStatus(ECameraEvent::ECameraBlocked);
                result = true;
            }
        }
    }

    return result;
}

bool ManualViewSmart::stop()
{
    bool result{false};

    if (auto cameraActorPtr = mCameraActor.lock()) {
        if (!mDelayChecker.isDelayOn()) {
            result = cameraActorPtr->disable();
        }
        else {
            result = true;
        }
    }

    return result;
}
