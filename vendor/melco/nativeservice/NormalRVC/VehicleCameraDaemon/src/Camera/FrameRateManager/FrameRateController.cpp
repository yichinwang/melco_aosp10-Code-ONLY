/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FrameRateController.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

FrameRateController::FrameRateController(
    std::shared_ptr<IEventQueuePusher<CameraRequest>> requestQueuePusher,
    std::weak_ptr<ITargetCameraProvider> cameraTargetProvider)
    : mRequestQueuePusher{requestQueuePusher}
    , mCameraTargetProvider(cameraTargetProvider)
    , mVideoStatuses{{ECameraTarget::MainCam, VideoInputStatus::UNDEFINED},
                     {ECameraTarget::OptionCam1, VideoInputStatus::UNDEFINED},
                     {ECameraTarget::OptionCam2, VideoInputStatus::UNDEFINED}}
{
}

void FrameRateController::onCameraEvent(InternalCameraEvent event)
{
    const ECameraTarget camera{event.getCamera()};
    const ECameraEvent cameraEvent{event.getEvent()};

    switch (cameraEvent) {
    case ECameraEvent::ECameraStarted:
    case ECameraEvent::ECameraUnavailable:
        onVideoInputStatusChange(VideoInputStatus::UNDEFINED, camera);
        break;
    case ECameraEvent::ECameraInputAvailable:
        onVideoInputStatusChange(VideoInputStatus::AVAILABLE, camera);
        break;
    case ECameraEvent::ECameraInputUnavailable:
        onVideoInputStatusChange(VideoInputStatus::UNAVAILABLE, camera);
        break;
    default:
        break;
    }
}

void FrameRateController::onVideoInputStatusChange(VideoInputStatus inputStatus,
                                                   ECameraTarget cameraTarget)
{
    // TODO: Simplify

    do {
        if (!isValidCameraValue(cameraTarget)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::FrameRateController_onVideoInputStatusChange_invalidTargetCamera,
                  static_cast<int8_t>(cameraTarget));
            break;
        }

        auto targetCameraProvider = mCameraTargetProvider.lock();

        if (!targetCameraProvider) {
            MLOGW(LogFuncId::NRVC,
                  LogId::FrameRateController_onVideoInputStatusChange_targetCameraProvideIsNull,
                  static_cast<int8_t>(cameraTarget));
            break;
        }

        if (targetCameraProvider->getTargetCamera() != cameraTarget) {
            MLOGW(LogFuncId::NRVC,
                  LogId::FrameRateController_onVideoInputStatusChange_targetCameraIsNotActive,
                  static_cast<int8_t>(cameraTarget));
            break;
        }

        if (mVideoStatuses[cameraTarget] != inputStatus) {
            switch (inputStatus) {
            case VideoInputStatus::AVAILABLE:
                if (mVideoStatuses[cameraTarget] == VideoInputStatus::UNAVAILABLE) {
                    mRequestQueuePusher->putEvent(
                        CameraRequest(ECameraRequests::ECameraResumeFrame, cameraTarget));
                    MLOGI(
                        LogFuncId::NRVC,
                        LogId::
                            FrameRateController_onVideoInputStatusChange_resumeFrameDueToAvailableStatus,
                        static_cast<int8_t>(cameraTarget));
                }
                break;
            case VideoInputStatus::UNAVAILABLE:
                mRequestQueuePusher->putEvent(
                    CameraRequest(ECameraRequests::ECameraPauseFrame, cameraTarget));

                MLOGI(
                    LogFuncId::NRVC,
                    LogId::
                        FrameRateController_onVideoInputStatusChange_pauseFrameDueToUnavailableStatus,
                    static_cast<int8_t>(cameraTarget));
                break;
            default:
                break;
            }

            mVideoStatuses[cameraTarget] = inputStatus;
        }

    } while (false);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
