/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TrailerDisplayStatusSynchronizer.h"
#include "ServiceProvider/DisplayViewSubscription/TrailerDisplayViewSubscription/TrailerDisplayViewConverter.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

namespace {
std::chrono::milliseconds ANSWER_EXPIRATION_TIMEOUT(800);
std::chrono::milliseconds DELAY_SENDER_TIMEOUT(100);
std::chrono::milliseconds CACHED_VALUE_DELAY(50);
const std::string IDENTIFIER{"TrailerDisplayStatusSynchronizer"};
}  // namespace

TrailerDisplayStatusSynchronizer::TrailerDisplayStatusSynchronizer(
    ICameraDisplayModeNotifier& cameraDisplayModeNotifier,
    IDispatcherFactory& dispatcherFactory,
    std::weak_ptr<ITargetCameraProvider> cameraTargetProvider)
    : mCameraDisplayModeNotifier{cameraDisplayModeNotifier}
    , mCachedData{}
    , mSynchronizer{ANSWER_EXPIRATION_TIMEOUT, "TrailerDisplayStatusSynchronizer"}
    , mTargetCamera{ECameraTarget::NONE}
    , mDelaySender{DELAY_SENDER_TIMEOUT, "DelayForTrailerViewRequest"}
    , mCameraTargetProvider{cameraTargetProvider}
{
    mDispatcher = dispatcherFactory.createDispatcher();
    if (!mDispatcher) {
        MLOGE(LogFuncId::NRVC, LogId::TrailerDisplayStatusSynchronizer_failed_to_create_dispatcher,
              IDENTIFIER.c_str());
    }
}

SynchronizerResultStatus TrailerDisplayStatusSynchronizer::requestCameraDisplayMode(
    ETrailerViewReq trailerViewReq,
    TrailerDisplayViewData& trailerDisplayData)
{
    ETgwCameraDispStat tgwCameraDispStat = (mTargetCamera == ECameraTarget::NONE)
                                               ? ETgwCameraDispStat::DISP_NON_CAMERA
                                               : ETgwCameraDispStat::DISP_TRAILER_SURROUND_CAMERA;

    SynchronizerResultStatus synchronizerResultStatus = SynchronizerResultStatus::Timeout;
    IDispatcher::Handle cachedValueNotifyHandle{0};

    mSynchronizer.runTask(
        [this, trailerViewReq, tgwCameraDispStat, &cachedValueNotifyHandle]() {
            auto res = mCameraDisplayModeNotifier.notifyCameraDisplayMode(
                {static_cast<uint8_t>(tgwCameraDispStat),
                 static_cast<uint8_t>(ECameraDisplaySts::DEFAULT),
                 static_cast<uint8_t>(trailerViewReq)});

            cachedValueNotifyHandle = mDispatcher->RunAsync(CACHED_VALUE_DELAY, [this]() {
                if (!mSynchronizer.notifyResult(mCachedData)) {
                    MLOGW(LogFuncId::NRVC,
                          LogId::TrailerDisplayStatusSynchronizer_cachedValueNotify_ValuesDontMatch,
                          static_cast<uint8_t>(mCachedData.TrailerInfo),
                          static_cast<uint8_t>(mCachedData.TrailerDisplayView));
                };
            });

            return res;
        },
        [&synchronizerResultStatus, &trailerDisplayData,
         trailerViewReq](const TrailerDisplayViewData& result) {
            trailerDisplayData = result;
            bool res = result.TrailerInfo == ETrailerInfo::PROGRAMMED &&
                       TrailerDisplayViewConverter::isTrailerViewReqMatchToTrailerDisplayView(
                           result.TrailerDisplayView, trailerViewReq);
            if (!res) {
                trailerDisplayData.TrailerDisplayView = ETrailerDisplayView::OFF;
                synchronizerResultStatus = SynchronizerResultStatus::False;
            }
            else {
                synchronizerResultStatus = SynchronizerResultStatus::True;
            }

            return res;
        });
    mDispatcher->RemoveAsyncTask(cachedValueNotifyHandle);

    if (mTargetCamera == ECameraTarget::OptionCam1) {
        mCameraDisplayModeNotifier.notifyCameraDisplayMode(
            {static_cast<uint8_t>(ETgwCameraDispStat::DISP_TRAILER_SURROUND_CAMERA),
             static_cast<uint8_t>(ECameraDisplaySts::DEFAULT),
             static_cast<uint8_t>(ETrailerViewReq::DEFAULT)});
    }

    return synchronizerResultStatus;
}

void TrailerDisplayStatusSynchronizer::onTrailerDisplayNotification(
    const TrailerDisplayViewData& trailerDisplayData)
{
    mCachedData.TrailerInfo = trailerDisplayData.TrailerInfo;
    mCachedData.TrailerDisplayView = trailerDisplayData.TrailerDisplayView;
    if (!mSynchronizer.notifyResult(trailerDisplayData)) {
        MLOGW(LogFuncId::NRVC,
              LogId::TrailerDisplayStatusSynchronizer_onTrailerDisplayNotification_ValuesDontMatch,
              static_cast<uint8_t>(trailerDisplayData.TrailerInfo),
              static_cast<uint8_t>(trailerDisplayData.TrailerDisplayView));
    }
}

void TrailerDisplayStatusSynchronizer::onCameraEvent(InternalCameraEvent event)
{
    if (isValidCameraValue(event.getCamera())) {
        if (event.getEvent() == ECameraEvent::ECameraStarted) {
            mTargetCamera = event.getCamera();
        }
        else if (event.getEvent() == ECameraEvent::ECameraStopped) {
            auto targetCameraProvider = mCameraTargetProvider.lock();
            if (targetCameraProvider) {
                ECameraTarget target = targetCameraProvider->getTargetCamera();
                if (isValidCameraValue(target)) {
                    mTargetCamera = target;
                }
                else {
                    mTargetCamera = ECameraTarget::NONE;
                }
            }
        }
    }
}
