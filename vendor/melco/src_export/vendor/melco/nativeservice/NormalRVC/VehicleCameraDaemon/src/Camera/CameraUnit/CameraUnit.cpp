/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraUnit.h"
#include "Camera/CameraControl/CameraControlActor.h"
#include "Camera/CameraHandler/ErrorProcessing/QCarCamEventMonitor.h"

namespace com::mitsubishielectric::ahu::normalrvc {

CameraUnit::CameraUnit(const CarlineType carlineType,
                       const ECameraTarget targetCamera,
                       const EOptionCamType optionCamType,
                       ICameraTypeProvider& cameraTypeProvider,
                       std::shared_ptr<IEventQueuePusher<ECameraEvent>> cameraEventQueuePusher,
                       std::shared_ptr<IEventQueue<CameraRequest>> cameraRequestQueue,
                       IDisplayInfoProvider& displayInfoTypeProvider,
                       ISurfaceManager& surfaceManager,
                       ISurfaceErrorHandler& surfaceErrorHandler,
                       std::weak_ptr<IAutoModeEventNotifier> autoModeEventNotifier,
                       std::weak_ptr<IChatteringEventNotifier> chatteringEventNotifier,
                       qcarcam_input_desc_t videoInputType)
    : mCameraEventDispatcher{}
    , mFrameRateDispatcher{}
    , mCameraType{(targetCamera == ECameraTarget::MainCam) ? cameraTypeProvider.getCameraType()
                                                           : CamType::CT_NOCAM}
    , mOptionCamType{optionCamType}
    , mAnalogueCameraChecker{cameraTypeProvider}
    , mCameraControl{std::make_shared<CameraControl>(targetCamera, cameraRequestQueue)}
    , mCameraMaintenanceCtrl{std::make_shared<CameraMaintenanceCtrl>(targetCamera,
                                                                     cameraRequestQueue)}
    , mCameraModeController{targetCamera}
    , mInitialCrop{targetCamera, mAnalogueCameraChecker}
    , mFrameRateManager{mFrameRateDispatcher}
    , mCameraRenderer{std::make_shared<CameraRenderer>(
          targetCamera,
          displayInfoTypeProvider,
          mAnalogueCameraChecker,
          mInitialCrop,
          surfaceManager.getCameraSurfaceHolder(targetCamera),
          mOptionCamType)}
    , mQCarCamWrapper{std::make_shared<QCarCamWrapper>()}
    , mCameraErrorHandler{targetCamera, mCameraMaintenanceCtrl}
    , mCameraHandler{std::make_shared<CameraHandler>(targetCamera,
                                                     *mCameraRenderer,
                                                     mFrameRateManager,
                                                     surfaceErrorHandler,
                                                     mQCarCamWrapper,
                                                     QCarCamEventMonitor::getInstance(),
                                                     videoInputType)}

    , mCameraEventController{std::make_shared<CameraEventController>(targetCamera,
                                                                     cameraEventQueuePusher,
                                                                     mCameraUnitEventSubscription,
                                                                     mCameraHandler,
                                                                     mCameraErrorHandler)}
    , mStatesManager{createStatesManager(targetCamera,
                                         mCameraType,
                                         carlineType,
                                         mCameraControl,
                                         mCameraModeController,
                                         cameraEventQueuePusher,
                                         autoModeEventNotifier,
                                         chatteringEventNotifier)}
    , mCameraRequestHandler{std::make_shared<CameraRequestHandler>(targetCamera,
                                                                   *mCameraEventController,
                                                                   *mCameraEventController)}
    , mVideoInputChecker{std::make_shared<VideoInputChecker>(targetCamera,
                                                             mCameraHandler,
                                                             mCameraEventController)}
    , mCameraUnitEventSubscription{}
{
    initCameraActors();
    auto& camEventMonitor = QCarCamEventMonitor::getInstance();

    if (mQCarCamWrapper) {
        mListenersStack.push(
            [&] { camEventMonitor.addEventListener(mQCarCamWrapper, mCameraErrorHandler); },
            [&] { camEventMonitor.removeEventListener(mQCarCamWrapper, mCameraErrorHandler); });

        if (mVideoInputChecker) {
            IQCarCamEventListener* videoInputChecker = mVideoInputChecker.get();
            mListenersStack.push(
                [&] { camEventMonitor.addEventListener(mQCarCamWrapper, *videoInputChecker); },
                [&] { camEventMonitor.removeEventListener(mQCarCamWrapper, *videoInputChecker); });
        }
    }

    mListenersStack.push(
        [&] { mCameraUnitEventSubscription.addCameraEventListener(mCameraErrorHandler); },
        [&] { mCameraUnitEventSubscription.removeCameraEventListener(mCameraErrorHandler); });

    if (mVideoInputChecker) {
        mListenersStack.push(
            [&] { mCameraUnitEventSubscription.addCameraEventListener(*mVideoInputChecker); },
            [&] { mCameraUnitEventSubscription.removeCameraEventListener(*mVideoInputChecker); });
    }

    mCameraModeController.setStatesManager(mStatesManager);
    mFrameRateManager.connectToCamera(mCameraEventController);
}

CameraUnit::~CameraUnit()
{
    mCameraEventDispatcher.Stop();
    mFrameRateDispatcher.Stop();
    mCameraRequestHandler.reset();
}

std::shared_ptr<ICameraActor> CameraUnit::getCameraActor(const CameraMode cameraMode)
{
    std::shared_ptr<ICameraActor> cameraActor{nullptr};

    auto it = mCameraActors.find(cameraMode);

    if (it != mCameraActors.end()) {
        if (it->second != nullptr) {
            cameraActor = mCameraActors[it->first];
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::CameraUnit_getCameraActor_camera_actor_is_nullptr,
                  static_cast<uint8_t>(cameraMode));
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::CameraUnit_getCameraActor_wrong_camera_mode,
              static_cast<uint8_t>(cameraMode));
    }

    return cameraActor;
}

std::shared_ptr<ICameraResolution> CameraUnit::getCameraResolution() { return mCameraHandler; }

std::shared_ptr<IScalingSettings> CameraUnit::getScallingSettings() { return mCameraRenderer; }

std::shared_ptr<IClippingSettings> CameraUnit::getClippingSettings() { return mCameraRenderer; }

std::shared_ptr<ICameraMaintenanceCtrl> CameraUnit::getMaintenanceControl()
{
    return mCameraMaintenanceCtrl;
}

std::shared_ptr<IQCarCamWrapper> CameraUnit::getQCarCamWrapper() { return mQCarCamWrapper; }

std::shared_ptr<ListenersContainer<ICameraStateListener>> CameraUnit::getICameraStateListener()
{
    return mQCarCamWrapper;
}

std::shared_ptr<ICameraRequestsHandler<ECameraRequests>> CameraUnit::getICameraRequestsHandler()
{
    return mCameraRequestHandler;
}

void CameraUnit::close() { mCameraControl->close(); }

void CameraUnit::open() { mCameraControl->open(); }

bool CameraUnit::isSurfaceVisible() const
{
    return mCameraRenderer ? mCameraRenderer->isSurfaceVisible() : false;
}

bool CameraUnit::showSurface() { return mCameraRenderer ? mCameraRenderer->showSurface() : false; }

bool CameraUnit::hideSurface() { return mCameraRenderer ? mCameraRenderer->hideSurface() : false; }

CamType CameraUnit::getCameraType() const { return mCameraType; }

EOptionCamType CameraUnit::getCameraOptionType() const { return mOptionCamType; }

bool CameraUnit::isUnitStopped() { return mCameraControl->isTargetCameraStopped(); }

void CameraUnit::initCameraActors()
{
    mCameraActors[CameraMode::REVERSE] =
        std::make_shared<CameraControlActor>(mCameraModeController, CameraMode::REVERSE);
    mCameraActors[CameraMode::MANUAL] =
        std::make_shared<CameraControlActor>(mCameraModeController, CameraMode::MANUAL);
    mCameraActors[CameraMode::ENG] =
        std::make_shared<CameraControlActor>(mCameraModeController, CameraMode::ENG);
    mCameraActors[CameraMode::DIAG] =
        std::make_shared<CameraControlActor>(mCameraModeController, CameraMode::DIAG);
    mCameraActors[CameraMode::CHATTERING] =
        std::make_shared<CameraControlActor>(mCameraModeController, CameraMode::CHATTERING);
    mCameraActors[CameraMode::CAM_IGN] =
        std::make_shared<CameraControlActor>(mCameraModeController, CameraMode::CAM_IGN);
    mCameraActors[CameraMode::CAM_SYS] =
        std::make_shared<CameraControlActor>(mCameraModeController, CameraMode::CAM_SYS);
    mCameraActors[CameraMode::SUSPEND] =
        std::make_shared<CameraControlActor>(mCameraModeController, CameraMode::SUSPEND);
    mCameraActors[CameraMode::SHIFT] =
        std::make_shared<CameraControlActor>(mCameraModeController, CameraMode::SHIFT);
    mCameraActors[CameraMode::FFC_VIEW] =
        std::make_shared<CameraControlActor>(mCameraModeController, CameraMode::FFC_VIEW);
}

VideoInputStatus CameraUnit::getVideoInputStatus()
{
    return mVideoInputChecker == nullptr ? VideoInputStatus::UNDEFINED
                                         : mVideoInputChecker->getVideoInputStatus();
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
