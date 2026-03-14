/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraDisplayStatusSynchronizer.h"
#include "ServiceProvider/DisplayViewSubscription/CameraDisplayViewSubscription/CameraDisplayViewConverter.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

namespace {
std::chrono::milliseconds ANSWER_EXPIRATION_TIMEOUT(800);
std::chrono::milliseconds CACHED_VALUE_DELAY(50);
const std::string IDENTIFIER{"CameraDisplayStatusSynchronizer"};
}  // namespace

CameraDisplayStatusSynchronizer::CameraDisplayStatusSynchronizer(
    ICameraDisplayModeNotifier& cameraDisplayModeNotifier,
    IDispatcherFactory& dispatcherFactory)
    : mCameraDisplayModeNotifier{cameraDisplayModeNotifier}
    , mCachedData{}
    , mSynchronizer{ANSWER_EXPIRATION_TIMEOUT, IDENTIFIER}
    , mTargetCamera{ECameraTarget::NONE}
{
    mDispatcher = dispatcherFactory.createDispatcher();
    if (!mDispatcher) {
        MLOGE(LogFuncId::NRVC, LogId::CameraDisplayStatusSynchronizer_failed_to_create_dispatcher,
              IDENTIFIER.c_str());
    }
}

bool CameraDisplayStatusSynchronizer::notifyToVcpu(ECameraDisplaySts requestedStatus)
{
    ETgwCameraDispStat tgwCameraDispStat = mTargetCamera == ECameraTarget::MainCam
                                               ? ETgwCameraDispStat::DISP_SURROUND_VIEW_CAMERA
                                               : ETgwCameraDispStat::DISP_NON_CAMERA;
    return mCameraDisplayModeNotifier.notifyCameraDisplayMode(
        {static_cast<uint8_t>(tgwCameraDispStat), static_cast<uint8_t>(requestedStatus),
         static_cast<uint8_t>(ETrailerViewReq::DEFAULT)});
}

SynchronizerResultStatus CameraDisplayStatusSynchronizer::requestCameraDisplayMode(
    ECameraDisplaySts requestedStatus,
    CameraDisplayViewData& displayView)
{
    // std::lock_guard<std::mutex> lock(mMutex);

    SynchronizerResultStatus synchronizerResultStatus = SynchronizerResultStatus::Timeout;
    IDispatcher::Handle cachedValueNotifyHandle{0};

    mSynchronizer.runTask(
        [this, requestedStatus, &cachedValueNotifyHandle]() {
            auto res = notifyToVcpu(requestedStatus);
            cachedValueNotifyHandle = mDispatcher->RunAsync(CACHED_VALUE_DELAY, [this]() {
                if (!mSynchronizer.notifyResult(mCachedData)) {
                    MLOGW(LogFuncId::NRVC,
                          LogId::CameraDisplayStatusSynchronizer_cachedValueNotify_ValuesDontMatch,
                          static_cast<uint8_t>(mCachedData.CameraDisplayView));
                }
            });
            return res;
        },
        [&synchronizerResultStatus, &displayView,
         requestedStatus](const CameraDisplayViewData& result) {
            displayView = result;
            bool res{CameraDisplayViewConverter::isDisplayStsMatchToCameraDisplayView(
                displayView.CameraDisplayView, requestedStatus)};
            if (!res) {
                displayView.CameraDisplayView = EDisplayView ::OFF;
                synchronizerResultStatus = SynchronizerResultStatus::False;
            }
            else {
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

void CameraDisplayStatusSynchronizer::onCameraDisplayNotification(
    const CameraDisplayViewData& cameraDisplayData)
{
    {
        std::lock_guard<std::mutex> lock(mMutex);

        mCachedData.CameraDisplayView = cameraDisplayData.CameraDisplayView;
    }

    if (!mSynchronizer.notifyResult(cameraDisplayData)) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraDisplayStatusSynchronizer_onCameraDisplayNotification_ValuesDontMatch,
              static_cast<uint8_t>(cameraDisplayData.CameraDisplayView));
    }
}

void CameraDisplayStatusSynchronizer::onCameraEvent(InternalCameraEvent event)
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
