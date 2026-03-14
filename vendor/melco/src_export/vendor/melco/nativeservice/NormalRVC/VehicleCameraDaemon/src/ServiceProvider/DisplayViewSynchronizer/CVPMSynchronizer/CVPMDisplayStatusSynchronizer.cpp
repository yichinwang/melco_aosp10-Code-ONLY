/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CVPMDisplayStatusSynchronizer.h"
#include "CpuComInteraction/TRSCStatusHandler.h"
#include "ServiceProvider/DisplayViewSubscription/CameraDisplayViewSubscription/CameraDisplayViewConverter.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

namespace {
std::chrono::milliseconds ANSWER_EXPIRATION_TIMEOUT(900);
std::chrono::milliseconds CACHED_VALUE_DELAY(50);
const std::string IDENTIFIER{"CVPMDisplayStatusSynchronizer"};
}  // namespace

CVPMDisplayStatusSynchronizer::CVPMDisplayStatusSynchronizer(
    ICameraDisplayModeNotifier& cameraDisplayModeNotifier,
    IDispatcherFactory& dispatcherFactory)
    : mCameraDisplayModeNotifier{cameraDisplayModeNotifier}
    , mCachedData{}
    , mSynchronizer{ANSWER_EXPIRATION_TIMEOUT, IDENTIFIER}
    , mTargetCamera{ECameraTarget::NONE}
{
    mDispatcher = dispatcherFactory.createDispatcher();
    if (!mDispatcher) {
        MLOGE(LogFuncId::NRVC, LogId::CVPMDisplayStatusSynchronizer_failed_to_create_dispatcher,
              IDENTIFIER.c_str());
    }
}

bool CVPMDisplayStatusSynchronizer::notifyToVcpu(ECameraDisplaySts requestedStatus)
{
    ETgwCameraDispStat tgwCameraDispStat = mTargetCamera == ECameraTarget::MainCam
                                               ? ETgwCameraDispStat::DISP_SURROUND_VIEW_CAMERA
                                               : ETgwCameraDispStat::DISP_NON_CAMERA;
    return mCameraDisplayModeNotifier.notifyCameraDisplayMode(
        {static_cast<uint8_t>(tgwCameraDispStat), static_cast<uint8_t>(requestedStatus),
         static_cast<uint8_t>(ETrailerViewReq::DEFAULT)});
}

SynchronizerResultStatus CVPMDisplayStatusSynchronizer::requestCameraDisplayMode(
    ECameraDisplaySts requestedStatus,
    CameraDisplayViewData& displayView)
{
    // The following mutex is removed intentionally.
    // If it is enalbed, onTrscStatusChanged and onCameraDisplayNotification will be blocked.
    // std::lock_guard<std::mutex> lock(mMutex);
    SynchronizerResultStatus synchronizerResultStatus = SynchronizerResultStatus::Timeout;
    IDispatcher::Handle cachedValueNotifyHandle{0};

    mSynchronizer.runTask(
        [this, requestedStatus, &cachedValueNotifyHandle]() {
            auto res = notifyToVcpu(requestedStatus);
            cachedValueNotifyHandle = mDispatcher->RunAsync(CACHED_VALUE_DELAY, [this]() {
                if (!mSynchronizer.notifyResult(mCachedData)) {
                    MLOGW(LogFuncId::NRVC,
                          LogId::CVPMDisplayStatusSynchronizer_cachedValueNotify_ValuesDontMatch,
                          static_cast<uint8_t>(mCachedData.DisplayViewStatus),
                          static_cast<uint8_t>(mCachedData.TRSCStatus));
                }
            });
            return res;
        },
        [&synchronizerResultStatus, &displayView,
         requestedStatus](const CVPMSynchronizerData& result) {
            bool res{CameraDisplayViewConverter::isDisplayStsMatchToCameraDisplayView(
                result.DisplayViewStatus, requestedStatus, result.TRSCStatus)};
            if (!res) {
                displayView.CameraDisplayView = EDisplayView ::OFF;
                synchronizerResultStatus = SynchronizerResultStatus::False;
            }
            else {
                displayView.CameraDisplayView = result.DisplayViewStatus;
                synchronizerResultStatus = SynchronizerResultStatus::True;
            }
            return res;
        });
    mDispatcher->RemoveAsyncTask(cachedValueNotifyHandle);

    if (mTargetCamera == ECameraTarget::MainCam) {
        mCameraDisplayModeNotifier.notifyCameraDisplayMode(
            {static_cast<uint8_t>(ETgwCameraDispStat::DISP_SURROUND_VIEW_CAMERA),
             static_cast<uint8_t>(ECameraDisplaySts::DEFAULT),
             static_cast<uint8_t>(ETrailerViewReq::DEFAULT)});
    }

    return synchronizerResultStatus;
}

void CVPMDisplayStatusSynchronizer::onStatusChanged(ETRSCStatus status)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mCachedData.TRSCStatus = status;

    MLOGD(LogFuncId::NRVC, LogId::CVPMDisplayStatusSynchronizer_onTrscStatusChanged_received,
          static_cast<uint8_t>(mCachedData.TRSCStatus));

    if (!mSynchronizer.notifyResult(mCachedData)) {
        MLOGW(LogFuncId::NRVC,
              LogId::CVPMDisplayStatusSynchronizer_onTrscStatusChanged_ValuesDontMatch,
              static_cast<uint8_t>(mCachedData.TRSCStatus),
              static_cast<uint8_t>(mCachedData.DisplayViewStatus));
    }
}

void CVPMDisplayStatusSynchronizer::onCameraDisplayNotification(
    const CameraDisplayViewData& cameraDisplayData)
{
    std::lock_guard<std::mutex> lock(mMutex);
    mCachedData.DisplayViewStatus = cameraDisplayData.CameraDisplayView;

    MLOGD(LogFuncId::NRVC,
          LogId::CVPMDisplayStatusSynchronizer_onCameraDisplayNotification_received,
          static_cast<uint8_t>(mCachedData.DisplayViewStatus));

    if (mSynchronizer.notifyResult(mCachedData)) {
        MLOGI(LogFuncId::NRVC,
              LogId::CVPMDisplayStatusSynchronizer_onCameraDisplayNotification_processed,
              static_cast<uint8_t>(mCachedData.TRSCStatus),
              static_cast<uint8_t>(mCachedData.DisplayViewStatus));
    }
}

void CVPMDisplayStatusSynchronizer::onCameraEvent(InternalCameraEvent event)
{
    if (event.getCamera() == ECameraTarget::MainCam) {
        if (event.getEvent() == ECameraEvent::ECameraStarted) {
            mTargetCamera = event.getCamera();
        }
        else if (event.getEvent() == ECameraEvent::ECameraStopped) {
            mTargetCamera = ECameraTarget::NONE;
        }
    }
}
