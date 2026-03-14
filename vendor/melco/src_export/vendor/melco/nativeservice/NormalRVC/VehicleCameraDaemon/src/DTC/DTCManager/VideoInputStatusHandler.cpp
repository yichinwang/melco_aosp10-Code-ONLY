/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VideoInputStatusHandler.h"
#include "Base/EDTCStatus.h"
#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

VideoInputStatusHandler::VideoInputStatusHandler(
    IDTCNotificationSender& dtcNotificationSender,
    IDTCChangeListener& dtcChangeListener,
    std::shared_ptr<ICameraSwitchController> cameraSwitchController,
    const IDtcCodeProvider& dtcCodeProvider)
    : mDTCNotificationSender{dtcNotificationSender}
    , mDTCChangeListener{dtcChangeListener}
    , mCameraSwitchController{cameraSwitchController}
    , mDtcCodeProvider{dtcCodeProvider}
    , mVideoInputStatus{{VideoInputStatus::UNDEFINED, VideoInputStatus::UNDEFINED,
                         VideoInputStatus::UNDEFINED, VideoInputStatus::UNDEFINED}}
    , mIsMaintenanceRequired{0}
{
}

void VideoInputStatusHandler::onVideoInputStatusChange(VideoInputStatus inputStatus,
                                                       ECameraTarget cameraTarget)
{
    const size_t i = getCameraTargetOffset(cameraTarget);
    if (!(0 <= i && i < mVideoInputStatus.size())) {
        MLOGD(LogFuncId::NRVC,
              LogId::VideoInputStatusHandler_onVideoInputStatusChange_notValidInputStatusForCamera,
              static_cast<int32_t>(i), static_cast<int32_t>(mVideoInputStatus.size()));
        return;
    }

    if (isCameraTargetOffsetValid(i) && mActivatedCameras.count(cameraTarget)) {
        MLOGD(LogFuncId::NRVC, VideoInputStatusHandler_onVideoInputStatusChange,
              static_cast<int32_t>(mVideoInputStatus[i]), static_cast<int32_t>(inputStatus),
              static_cast<int32_t>(cameraTarget));

        if ((mVideoInputStatus[i] == VideoInputStatus::UNAVAILABLE) &&
            (inputStatus == VideoInputStatus::AVAILABLE)) {
            mIsMaintenanceRequired[i] = true;
            MLOGD(LogFuncId::NRVC,
                  VideoInputStatusHandler_onVideoInputStatusChange_IsMaintenanceRequired,
                  static_cast<int32_t>(cameraTarget));
        }
        mVideoInputStatus[i] = inputStatus;

        processVideoInputStatus(cameraTarget);
    }
}

void VideoInputStatusHandler::onCameraEvent(InternalCameraEvent event)
{
    std::lock_guard<std::mutex> lock{mMutex};

    const ECameraTarget camera{event.getCamera()};
    const ECameraEvent cameraEvent{event.getEvent()};

    MLOGD(LogFuncId::NRVC, LogId::VideoInputStatusHandler_onCameraEvent,
          static_cast<int32_t>(camera), static_cast<int32_t>(cameraEvent));

    size_t i = getCameraTargetOffset(camera);
    if (!(0 <= i && i < mVideoInputStatus.size())) {
        MLOGD(LogFuncId::NRVC,
              LogId::VideoInputStatusHandler_onCameraEvent_notValidInputStatusForCamera,
              static_cast<int32_t>(i), static_cast<int32_t>(mVideoInputStatus.size()));
        return;
    }

    if (cameraEvent == ECameraEvent::ECameraInputUnavailable) {
        onVideoInputStatusChange(VideoInputStatus::UNAVAILABLE, camera);
    }

    if (cameraEvent == ECameraEvent::ECameraInputAvailable) {
        onVideoInputStatusChange(VideoInputStatus::AVAILABLE, camera);
    }

    if (cameraEvent == ECameraEvent::ECameraActivated ||
        cameraEvent == ECameraEvent::ECameraActivatedManually ||
        cameraEvent == ECameraEvent::ECameraActivatedEngMode ||
        cameraEvent == ECameraEvent::ECameraUpdatedTarget) {
        if (!mActivatedCameras.count(camera)) {
            mActivatedCameras.insert(camera);
        }
    }
    else if (cameraEvent == ECameraEvent::ECameraStopped) {
        auto toErase = mActivatedCameras.find(camera);
        if (toErase != mActivatedCameras.end()) {
            mActivatedCameras.erase(toErase);
            mIsMaintenanceRequired[i] = false;
            mVideoInputStatus[i] = VideoInputStatus::UNDEFINED;
        }
    }
    else if (cameraEvent == ECameraEvent::ECameraStopStartMaintenanceIsSuccessful) {
        if (mActivatedCameras.count(camera)) {
            mIsMaintenanceRequired[i] = false;

            notifyAll(camera);
        }
    }
    else if (cameraEvent == ECameraEvent::ECameraStopStartMaintenanceIsUnsuccessful) {
        if (mActivatedCameras.count(camera)) {
            mVideoInputStatus[i] = VideoInputStatus::UNAVAILABLE;
        }
    }
}

void VideoInputStatusHandler::processVideoInputStatus(const ECameraTarget camera)
{
    size_t i = getCameraTargetOffset(camera);
    if (!(0 <= i && i < mVideoInputStatus.size())) {
        MLOGD(LogFuncId::NRVC,
              LogId::VideoInputStatusHandler_processVideoInputStatus_notValidInputStatusForCamera,
              static_cast<int32_t>(i), static_cast<int32_t>(mVideoInputStatus.size()));
        return;
    }

    if (mIsMaintenanceRequired[i]) {
        // provide stopStartMaintenance
        if (mCameraSwitchController) {
            auto maintenanceCtrl = mCameraSwitchController->getMaintenanceControl(camera);
            if (maintenanceCtrl) {
                maintenanceCtrl->stopStartMaintenance();
            }
            else {
                MLOGW(
                    LogFuncId::NRVC,
                    LogId::
                        VideoInputStatusHandler_processInputStatusChange_MaintenanceCtrl_is_not_available,
                    static_cast<int32_t>(camera));
            }
        }
    }
    else if (mVideoInputStatus[i] != VideoInputStatus::UNDEFINED) {
        notifyAll(camera);
    }
}

void VideoInputStatusHandler::notifyAll(const ECameraTarget camera)
{
    // perform status notification
    notifySubscribers(camera);
    if (camera == ECameraTarget::MainCam)
        sendDtcNotification(camera);
}

void VideoInputStatusHandler::notifySubscribers(const ECameraTarget camera)
{
    size_t i = getCameraTargetOffset(camera);
    if (!(0 <= i && i < mVideoInputStatus.size())) {
        MLOGD(LogFuncId::NRVC,
              LogId::VideoInputStatusHandler_notifySubscribers_notValidInputStatusForCamera,
              static_cast<int32_t>(i), static_cast<int32_t>(mVideoInputStatus.size()));
        return;
    }
    auto status = mVideoInputStatus[i];
    switch (status) {
    case VideoInputStatus::AVAILABLE:
    case VideoInputStatus::UNAVAILABLE:
        mDTCChangeListener.onVideoInputStatusChanged(status == VideoInputStatus::UNAVAILABLE);
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::VideoInputStatusHandler_notifySubscribers_unhandled_status,
              static_cast<int32_t>(status), static_cast<int32_t>(camera));
    }
}

void VideoInputStatusHandler::sendDtcNotification(const ECameraTarget camera)
{
    size_t i = getCameraTargetOffset(camera);
    if (!(0 <= i && i < mVideoInputStatus.size())) {
        MLOGD(LogFuncId::NRVC,
              LogId::VideoInputStatusHandler_sendDtcNotification_notValidInputStatusForCamera,
              static_cast<int32_t>(i), static_cast<int32_t>(mVideoInputStatus.size()));
        return;
    }
    mDTCNotificationSender.sendDTCNotification(
        mDtcCodeProvider.getDtcCode(FailureDetectionType::VideoInputMissing),
        (mVideoInputStatus[i] == VideoInputStatus::AVAILABLE) ? EDTCStatus::RESTORE
                                                              : EDTCStatus::OCCUR);
}
