/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraDisplayModeHandler.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com::mitsubishielectric::ahu::normalrvc {

CameraDisplayModeHandler::CameraDisplayModeHandler(
    CamType cameraType,
    ICameraDisplayModeNotifier& cameraDisplayModeNotifier,
    ITGWDisplayStatusProvider& TGWDisplayStatusProvider)
    : mCameraDisplayModeNotifier{cameraDisplayModeNotifier}
    , mTGWDisplayStatusProvider{TGWDisplayStatusProvider}
    , mTgwCameraDispStat{ETgwCameraDispStat::SNA}
    , mCameraDisplayStsEngMode{calculateCameraDispStatForEngMode(cameraType)}
{
}

void CameraDisplayModeHandler::onCameraEvent(InternalCameraEvent event)
{
    bool displayModeSend = false;

    if (event.getEvent() == ECameraEvent::ECameraStarted) {
        if (!mActivatedCameras.count(event.getCamera())) {
            mActivatedCameras.insert(event.getCamera());
        }
    }
    else if (event.getEvent() == ECameraEvent::ECameraStopped) {
        auto toErase = mActivatedCameras.find(event.getCamera());
        if (toErase != mActivatedCameras.end()) {
            mActivatedCameras.erase(toErase);
        }
    }

    bool isAnyActiveCam = !mActivatedCameras.empty();

    if (isAnyActiveCam) {
        if (event.getEvent() == ECameraEvent::ECameraStarted) {
            mTgwCameraDispStat = mTGWDisplayStatusProvider.getTGWDisplayStatus(event.getCamera());
            if (mTgwCameraDispStat != ETgwCameraDispStat::SNA) {
                mCameraDisplayModeNotifier.notifyCameraDisplayMode(
                    {static_cast<uint8_t>(mTgwCameraDispStat),
                     static_cast<uint8_t>(ECameraDisplaySts::DEFAULT),
                     static_cast<uint8_t>(ETrailerViewReq::DEFAULT)});
                displayModeSend = true;
            }
        }
    }
    else {
        if (event.getEvent() == ECameraEvent::ECameraStopped) {
            mTgwCameraDispStat = ETgwCameraDispStat::DISP_NON_CAMERA;
            mCameraDisplayModeNotifier.notifyCameraDisplayMode(
                {static_cast<uint8_t>(mTgwCameraDispStat),
                 static_cast<uint8_t>(ECameraDisplaySts::DEFAULT),
                 static_cast<uint8_t>(ETrailerViewReq::DEFAULT)});
            displayModeSend = true;
        }
    }

    // avoid logging in every camera event
    if (displayModeSend) {
        MLOGD(LogFuncId::NRVC,
              LogId::CameraDisplayModeHandler_onCameraEvent_event_isCameraPreviewStarted,
              static_cast<int32_t>(event.getEvent()), static_cast<uint8_t>(event.getCamera()),
              static_cast<bool>(isAnyActiveCam), static_cast<uint8_t>(mTgwCameraDispStat));
    }
}

void CameraDisplayModeHandler::onEngineeringModeStateChange(const bool isEngModeOn)
{
    if (isEngModeOn) {
        mCameraDisplayModeNotifier.notifyCameraDisplayMode(
            {static_cast<uint8_t>(mTgwCameraDispStat),
             static_cast<uint8_t>(mCameraDisplayStsEngMode),
             static_cast<uint8_t>(ETrailerViewReq::DEFAULT)});
    }
}

ECameraDisplaySts CameraDisplayModeHandler::calculateCameraDispStatForEngMode(CamType cameraType)
{
    ECameraDisplaySts cameraDisplaySts{ECameraDisplaySts::DEFAULT};

    switch (cameraType) {
    case CamType::CT_ARVC:
    case CamType::CT_DRVC:
    case CamType::CT_CVADAS:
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
        LogId::CameraDisplayModeHandler_calculateCameraDispStatForEngMode_camType_cameraDisplaySts,
        static_cast<uint8_t>(cameraType), static_cast<uint8_t>(cameraDisplaySts));

    return cameraDisplaySts;
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
