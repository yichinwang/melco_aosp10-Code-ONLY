/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VideoInputChecker.h"
#include "Log/VehicleCameraDaemonLog.h"
#include <mutex>
#include <sys/types.h>

using namespace com::mitsubishielectric::ahu::normalrvc;

VideoInputChecker::VideoInputChecker(
    ECameraTarget targetCamera,
    std::weak_ptr<IQCarCamVideoInputStatusProvider> videoInputStatusProvider,
    std::weak_ptr<ICameraEventController> cameraEventController)
    : mTargetCamera{targetCamera}
    , mVideoInputStatusProvider{videoInputStatusProvider}
    , mCameraEventController{cameraEventController}
    , mVideoInputStatus{VideoInputStatus::UNDEFINED}
    , mCameraState{0}

{
}

VideoInputStatus VideoInputChecker::getVideoInputStatus()
{
    std::lock_guard<std::mutex> lock{mInputStatusGuard};

    VideoInputStatus status{VideoInputStatus::UNDEFINED};

    if (isValidCameraValue(mTargetCamera)) {
        status = mVideoInputStatus;
        MLOGD(LogFuncId::NRVC, LogId::VideoInputChecker_getVideoInputStatus,
              static_cast<int8_t>(mTargetCamera), static_cast<uint8_t>(status));
    }
    else {
        status = VideoInputStatus::UNDEFINED;
        MLOGD(LogFuncId::NRVC, LogId::VideoInputChecker_getVideoInputStatus_no_target_camera);
    }

    return status;
}

VideoInputStatus VideoInputChecker::toVideoInputStatus(unsigned signal) const
{
    switch (signal) {
    case QCARCAM_INPUT_SIGNAL_VALID:
        return VideoInputStatus::AVAILABLE;
        break;
    case QCARCAM_INPUT_SIGNAL_LOST:
        return VideoInputStatus::UNAVAILABLE;
        break;
    default:
        MLOGW(LogFuncId::NRVC,
              LogId::VideoInputChecker_toVideoInputStatus_UndefinedInputStatus_Signal,
              static_cast<uint32_t>(signal));
        return VideoInputStatus::UNDEFINED;
        break;
    }
}

void VideoInputChecker::processInputStatusEvent(const VideoInputStatus status)
{
    auto eventController = mCameraEventController.lock();
    if (eventController) {
        switch (status) {
        case VideoInputStatus::AVAILABLE:
            eventController->forceEventInternal(ECameraEvent::ECameraInputAvailable);
            break;
        case VideoInputStatus::UNAVAILABLE:
            eventController->forceEventInternal(ECameraEvent::ECameraInputUnavailable);
            break;
        default:
            break;
        }
    }
}

void VideoInputChecker::processVideoInputStatus(const VideoInputStatus status)
{
    auto& cameraState = mCameraState;
    auto& cameraStatus = mVideoInputStatus;

    MLOGD(LogFuncId::NRVC, LogId::VideoInputChecker_processVideoInputStatus,
          static_cast<int8_t>(mTargetCamera), static_cast<uint8_t>(status),
          static_cast<uint8_t>(mVideoInputStatus));

    if (isValidCameraValue(mTargetCamera)) {
        if ((status != cameraStatus && cameraState.test(ECameraStateFlag::EStateStartedBit)) ||
            cameraState.test(ECameraStateFlag::EStateRecoveredBit)) {
            if (!cameraState.test(ECameraStateFlag::EStatePendingRecoveringBit)) {
                MLOGD(LogFuncId::NRVC,
                      LogId::VideoInputChecker_processVideoInputStatus_notifySubscribers,
                      static_cast<int8_t>(mTargetCamera), static_cast<uint8_t>(status));

                // moved onVideoInputStatusChange to camera event
                processInputStatusEvent(status);
            }
            if (mVideoInputStatus == VideoInputStatus::UNAVAILABLE &&
                status == VideoInputStatus::AVAILABLE) {
                cameraState.set(ECameraStateFlag::EStatePendingRecoveringBit);
            }
            mVideoInputStatus = status;
        };
    }
    else {
        MLOGE(LogFuncId::NRVC, LogId::VideoInputChecker_processVideoInputStatus_invalid_camera,
              static_cast<int8_t>(mTargetCamera));
    }
}

void VideoInputChecker::onCameraEvent(ECameraEvent cameraEvent)
{
    MLOGD(LogFuncId::NRVC, LogId::VideoInputChecker_onCameraEvent,
          static_cast<int32_t>(mTargetCamera), static_cast<int32_t>(cameraEvent));

    switch (cameraEvent) {
    case ECameraEvent::ECameraStarted:
    case ECameraEvent::ECameraUnavailable:
    case ECameraEvent::ECameraStopped:
    case ECameraEvent::ECameraStopStartMaintenanceIsSuccessful:
    case ECameraEvent::ECameraStopStartMaintenanceIsUnsuccessful: {
        std::lock_guard<std::mutex> lock{mInputStatusGuard};

        VideoInputStatus status = mVideoInputStatus;
        auto& cameraState = mCameraState;
        if (cameraEvent == ECameraEvent::ECameraStarted) {
            auto videoInputStatusProvider = mVideoInputStatusProvider.lock();
            if (videoInputStatusProvider) {
                status = videoInputStatusProvider->getVideoInputStatus();
            }
            else {
                // TODO:log
            }
            cameraState.set(ECameraStateFlag::EStateStartedBit);
        }
        else if (cameraEvent == ECameraEvent::ECameraUnavailable ||
                 cameraEvent == ECameraEvent::ECameraStopStartMaintenanceIsUnsuccessful) {
            status = VideoInputStatus::UNAVAILABLE;
            cameraState.reset(ECameraStateFlag::EStatePendingRecoveringBit);
            cameraState.set(ECameraStateFlag::EStateStartedBit);
        }
        else if (cameraEvent == ECameraEvent::ECameraStopped) {
            status = VideoInputStatus::UNDEFINED;
        }
        else if (cameraEvent == ECameraEvent::ECameraStopStartMaintenanceIsSuccessful) {
            cameraState.reset(ECameraStateFlag::EStatePendingRecoveringBit);
            cameraState.set(ECameraStateFlag::EStateRecoveredBit);
        }

        processVideoInputStatus(status);

        if (cameraEvent == ECameraEvent::ECameraStopped) {
            cameraState.reset(ECameraStateFlag::EStateStartedBit);
        }
        else if (cameraEvent == ECameraEvent::ECameraStopStartMaintenanceIsSuccessful) {
            cameraState.reset(ECameraStateFlag::EStateRecoveredBit);
        }
    } break;
    default:
        break;
    }
}

void VideoInputChecker::onQCarCamEvent(qcarcam_event_t eventId, unsigned payload)
{
    if (eventId == QCARCAM_EVENT_INPUT_SIGNAL) {
        MLOGD(LogFuncId::NRVC, LogId::VideoInputChecker_onQCarCamEvent,
              static_cast<uint32_t>(payload), static_cast<int8_t>(mTargetCamera));

        std::lock_guard<std::mutex> lock{mInputStatusGuard};
        processVideoInputStatus(toVideoInputStatus(payload));
    }
}
