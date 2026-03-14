/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SR22CameraDisplayModeHandler.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

SR22CameraDisplayModeHandler::SR22CameraDisplayModeHandler(
    CamType cameraType,
    ICameraDisplayModeNotifier& cameraDisplayModeNotifier,
    ITGWDisplayStatusProvider& TGWDisplayStatusProvider,
    std::weak_ptr<ITargetCameraProvider> cameraTargetProvider)
    : mCameraDisplayModeNotifier{cameraDisplayModeNotifier}
    , mTGWDisplayStatusProvider{TGWDisplayStatusProvider}
    , mCameraTargetProvider{cameraTargetProvider}
    , mTgwCameraDispStat{ETgwCameraDispStat::SNA}
    , mCameraDisplayStsEngMode{calculateCameraDispStatForEngMode(cameraType)}
{
}

void SR22CameraDisplayModeHandler::onCameraEvent(InternalCameraEvent event)
{
    ECameraEvent eventtype = event.getEvent();
    ECameraTarget camera = event.getCamera();

    if (eventtype == ECameraEvent::ECameraStarted) {
        if (!mActivatedCameras.count(camera)) {
            mActivatedCameras.insert(camera);
        }
    }
    else if (eventtype == ECameraEvent::ECameraStopped) {
        auto toErase = mActivatedCameras.find(camera);
        if (toErase != mActivatedCameras.end()) {
            mActivatedCameras.erase(toErase);
        }
    }

    bool isAnyActiveCam = !mActivatedCameras.empty();
    mTgwCameraDispStat = mTGWDisplayStatusProvider.getTGWDisplayStatus(camera);
    if (mTgwCameraDispStat != ETgwCameraDispStat::SNA) {
        if (isAnyActiveCam) {
            if (eventtype == ECameraEvent::ECameraStarted) {
                mCameraDisplayModeNotifier.notifyCameraDisplayMode(
                    {static_cast<uint8_t>(mTgwCameraDispStat),
                     static_cast<uint8_t>(ECameraDisplaySts::DEFAULT),
                     static_cast<uint8_t>(ETrailerViewReq::DEFAULT)});
            }
        }
        else {
            if (eventtype == ECameraEvent::ECameraStopped) {
                sendDispNonCamera();
            }
        }
    }
    MLOGD(LogFuncId::NRVC,
          LogId::SR22CameraDisplayModeHandler_onCameraEvent_event_isCameraPreviewStarted,
          static_cast<int8_t>(eventtype), static_cast<uint8_t>(camera),
          static_cast<bool>(isAnyActiveCam), static_cast<uint8_t>(mTgwCameraDispStat));
}

void SR22CameraDisplayModeHandler::onEngineeringModeStateChange(const bool isEngModeOn)
{
    if (isEngModeOn) {
        mCameraDisplayModeNotifier.notifyCameraDisplayMode(
            {static_cast<uint8_t>(mTgwCameraDispStat),
             static_cast<uint8_t>(mCameraDisplayStsEngMode),
             static_cast<uint8_t>(ETrailerViewReq::DEFAULT)});
    }
}

void com::mitsubishielectric::ahu::normalrvc::SR22CameraDisplayModeHandler::sendDispNonCamera()
{
    do {
        auto targetCameraProvider = mCameraTargetProvider.lock();

        if (targetCameraProvider) {
            ECameraTarget target = targetCameraProvider->getTargetCamera();

            if (isValidCameraValue(target)) {
                MLOGD(LogFuncId::NRVC,
                      LogId::SR22CameraDisplayModeHandler_skippedToSendDispNonCameraHavingTarget,
                      static_cast<int32_t>(target));

                break;
            }
        }

        mTgwCameraDispStat = ETgwCameraDispStat::DISP_NON_CAMERA;
        mCameraDisplayModeNotifier.notifyCameraDisplayMode(
            {static_cast<uint8_t>(mTgwCameraDispStat),
             static_cast<uint8_t>(ECameraDisplaySts::DEFAULT),
             static_cast<uint8_t>(ETrailerViewReq::DEFAULT)});
    } while (false);
}

ECameraDisplaySts SR22CameraDisplayModeHandler::calculateCameraDispStatForEngMode(
    CamType cameraType)
{
    ECameraDisplaySts cameraDisplaySts{ECameraDisplaySts::DEFAULT};

    switch (cameraType) {
    case CamType::CT_ARVC:
    case CamType::CT_DRVC:
        break;
    case CamType::CT_SVC:
        cameraDisplaySts = ECameraDisplaySts::VIEW_1;
        break;
    case CamType::CT_FFC:
        cameraDisplaySts = ECameraDisplaySts::VIEW_2;
        break;
    default:
        break;
    }

    MLOGD(
        LogFuncId::NRVC,
        LogId::
            SR22CameraDisplayModeHandler_calculateCameraDispStatForEngMode_camType_cameraDisplaySts,
        static_cast<uint8_t>(cameraType), static_cast<uint8_t>(cameraDisplaySts));

    return cameraDisplaySts;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
