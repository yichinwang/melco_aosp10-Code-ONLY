/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraSwitchController.h"
#include "Camera/CameraControl/CameraControlActor.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CameraSwitchController::CameraSwitchController(
    std::weak_ptr<IEventQueuePusher<ImageShownEvent>> imageShownEventQueue,
    std::weak_ptr<ICameraModeContext> cameraModeContext,
    ISurfaceRecoverStatusSubscriber& surfaceRecoverStatusSubscriber)
    : mPreviousCamera{ECameraTarget::NONE}
    , mSavedTargetCamera{ECameraTarget::NONE}
    , mShownCamera{ECameraTarget::NONE}
    , mStartedCamera{ECameraTarget::NONE}
    , mIsBlueScreen{false}
    , mIsDrvcCameraStarted{false}
    , mCameraModeContext{cameraModeContext}
    , mSurfaceRecoverStatusSubscriber{surfaceRecoverStatusSubscriber}
    , mMultiCameraControl{*this}
    , mManualActivateCameraControl{*this}
    , mFFC4LOCameraControl{}
    , mAutoActivateCameraControl{*this, mFFC4LOCameraControl}
    , mChatteringCameraControl{*this}
    , mImageShownEvent{imageShownEventQueue}
{
    mSurfaceRecoverStatusSubscriber.addSurfaceRecoverStatusListener(*this);
    mCameraUnitList[ECameraTarget::NONE] = nullptr;
    mCameraStartedStatusList[ECameraTarget::NONE] = false;

    mActorsList[CameraMode::DIAG] =
        std::make_shared<CameraControlActor>(mAutoActivateCameraControl, CameraMode::DIAG);
    mActorsList[CameraMode::ENG] =
        std::make_shared<CameraControlActor>(mAutoActivateCameraControl, CameraMode::ENG);
    mActorsList[CameraMode::REVERSE] =
        std::make_shared<CameraControlActor>(mAutoActivateCameraControl, CameraMode::REVERSE);
    mActorsList[CameraMode::CHATTERING] =
        std::make_shared<CameraControlActor>(mChatteringCameraControl, CameraMode::CHATTERING);
    mActorsList[CameraMode::CAM_IGN] =
        std::make_shared<CameraControlActor>(mMultiCameraControl, CameraMode::CAM_IGN);
    mActorsList[CameraMode::CAM_SYS] =
        std::make_shared<CameraControlActor>(mMultiCameraControl, CameraMode::CAM_SYS);
    mActorsList[CameraMode::MANUAL] =
        std::make_shared<CameraControlActor>(mManualActivateCameraControl, CameraMode::MANUAL);
    mActorsList[CameraMode::BED_EXT] =
        std::make_shared<CameraControlActor>(mAutoActivateCameraControl, CameraMode::BED_EXT);
    mActorsList[CameraMode::SHIFT] =
        std::make_shared<CameraControlActor>(mAutoActivateCameraControl, CameraMode::SHIFT);
    mActorsList[CameraMode::FFC_VIEW] =
        std::make_shared<CameraControlActor>(mFFC4LOCameraControl, CameraMode::FFC_VIEW);
}

CameraSwitchController::~CameraSwitchController()
{
    mSurfaceRecoverStatusSubscriber.removeSurfaceRecoverStatusListener(*this);
    mCameraUnitList.clear();
    mCameraStartedStatusList.clear();
}

bool CameraSwitchController::putCamera(ECameraTarget key, std::unique_ptr<ICameraUnit> unit)
{
    bool res = false;
    MLOGD(LogFuncId::NRVC, LogId::CameraSwitchController_putCamera_add_camera_unit_item,
          static_cast<int>(key));

    if (isValidCameraValue(key)) {
        mCameraUnitList[key] = std::move(unit);
        mCameraStartedStatusList[key] = false;
        updateControls(key);
        res = true;
    }

    if (ECameraTarget::MainCam == key)
        mMainCamera = mCameraUnitList[key];

    return res;
}

std::shared_ptr<ICameraUnit> CameraSwitchController::getMainCamera() { return mMainCamera; }

std::shared_ptr<IScalingSettings> CameraSwitchController::getScallingSettings()
{
    return mMainCamera ? mMainCamera->getScallingSettings() : nullptr;
}

std::shared_ptr<IClippingSettings> CameraSwitchController::getClippingSettings()
{
    return mMainCamera ? mMainCamera->getClippingSettings() : nullptr;
}

std::shared_ptr<IQCarCamWrapper> CameraSwitchController::getQCarCamWrapper(
    ECameraTarget cameraTarget)
{
    return mCameraUnitList.find(cameraTarget) != mCameraUnitList.end()
               ? mCameraUnitList[cameraTarget]->getQCarCamWrapper()
               : nullptr;
}

std::shared_ptr<ICameraMaintenanceCtrl> CameraSwitchController::getMaintenanceControl(
    ECameraTarget cameraTarget)
{
    auto cameraUnit = findCameraUnit(cameraTarget);
    return cameraUnit ? cameraUnit->getMaintenanceControl() : nullptr;
}

std::shared_ptr<ICameraResolution> CameraSwitchController::getCameraResolution(
    ECameraTarget target_camera)
{
    std::shared_ptr<ICameraResolution> result;

    if (isValidCameraValue(target_camera)) {
        auto cameraUnit = findCameraUnit(target_camera);
        if (cameraUnit) {
            result = cameraUnit->getCameraResolution();
        }
    }
    return result;
}

bool CameraSwitchController::setTargetCamera(ECameraTarget target_camera, CameraMode mode)
{
    std::lock_guard<std::mutex> lock(mCameraFlagsMutex);
    bool result = true;

    MLOGD(LogFuncId::NRVC, LogId::CameraSwitchController_setTargetCamera,
          static_cast<int32_t>(target_camera));

    if (target_camera != mSavedTargetCamera) {
        if (isValidSubCameraValue(target_camera)) {
            if (mSavedTargetCamera == ECameraTarget::MainCam ||
                mSavedTargetCamera == ECameraTarget::NONE) {
                mSuspendCameraControl.enable(ECameraTarget::MainCam);
            }

            if (!mSuspendCameraControl.disable(target_camera)) {
                result = mManualActivateCameraControl.enable(CameraMode::MANUAL, target_camera);
            }
        }

        if (ECameraTarget::MainCam == target_camera) {
            mPreviousCamera = ECameraTarget::NONE;
            if (isDigitalQCarCamInput()) {
                mIsDrvcCameraStarted = true;
            }

            if (isValidSubCameraValue(mStartedCamera)) {
                // In the case if camera in SUSPEND_PENDING_MODE.
                mSuspendCameraControl.enable(target_camera, mode);
                if (mIsDrvcCameraStarted) {
                    mSuspendCameraControl.enable(mStartedCamera);
                }
                else {
                    mManualActivateCameraControl.disable(CameraMode::MANUAL, mStartedCamera);
                }

                mSuspendCameraControl.disable(target_camera);
            }
        }
        // switch to sub from main
        else if (mSavedTargetCamera == ECameraTarget::MainCam) {
            mPreviousCamera = mSavedTargetCamera;
        }
        // when switch to AUX from CHMSL or TRAILER, they become previous
        else if ((isSubCameraType(target_camera, EOptionCamType::OC_AUX1) ||
                  isSubCameraType(target_camera, EOptionCamType::OC_AUX2)) &&
                 (isSubCameraType(mSavedTargetCamera, EOptionCamType::OC_CHMSL) ||
                  isSubCameraType(mSavedTargetCamera, EOptionCamType::OC_TRAILER))) {
            mPreviousCamera = mSavedTargetCamera;
        }
    }
    if (result) {
        mSavedTargetCamera = target_camera;
    }
    return result;
}

bool CameraSwitchController::stopCurrentCamera()
{
    bool result = false;
    auto cameraModeContext = mCameraModeContext.lock();
    if (!cameraModeContext) {
        MLOGE(LogFuncId::NRVC,
              LogId::CameraSwitchController_stopCurrentCamera_camera_mode_context_is_null);
        return result;
    }

    bool isAutoModeActivated = cameraModeContext->isAutoModeActivated();
    bool isChatteringActivated = cameraModeContext->isChatteringActivated();

    std::lock_guard<std::mutex> lock(mCameraFlagsMutex);

    MLOGD(LogFuncId::NRVC, LogId::CameraSwitchController_stopCurrentCamera,
          static_cast<int32_t>(mShownCamera), static_cast<int32_t>(mPreviousCamera),
          static_cast<int32_t>(mSavedTargetCamera), static_cast<bool>(isAutoModeActivated),
          static_cast<bool>(isChatteringActivated));

    auto disableShownCameraAndMainCamera = [this, &result]() {
        mManualActivateCameraControl.disable(CameraMode::MANUAL, mShownCamera);
        mManualActivateCameraControl.disable(CameraMode::MANUAL, ECameraTarget::MainCam);
        resetFlagsInternal();
        result = true;
    };

    do {
        if (mShownCamera != mSavedTargetCamera) {
            // still waiting for camera to show, reject x-button
            MLOGD(LogFuncId::NRVC,
                  LogId::CameraSwitchController_stopCurrentCamera_reject_camera_stop);
            result = true;
            break;
        }

        // stops sub cameras. mShownCamera = currently shown screen
        if (isValidSubCameraValue(mShownCamera)) {
            if (isSubCameraType(mShownCamera, EOptionCamType::OC_CHMSL) && isAutoModeActivated) {
                if (ECameraTarget::NONE == mPreviousCamera || isChatteringActivated) {
                    MLOGD(
                        LogFuncId::NRVC,
                        LogId::
                            CameraSwitchController_stopCurrentCamera_close_chmsl_within_chattering);
                    disableShownCameraAndMainCamera();
                    break;
                }
                else {
                    MLOGD(
                        LogFuncId::NRVC,
                        LogId::
                            CameraSwitchController_stopCurrentCamera_reject_closing_chmsl_in_auto_mode);
                    result = true;
                    break;
                }
            }

            if (ECameraTarget::NONE == mPreviousCamera) {
                MLOGD(
                    LogFuncId::NRVC,
                    LogId::
                        CameraSwitchController_stopCurrentCamera_close_optional_camera_when_main_camera_wasnt_activated);
                disableShownCameraAndMainCamera();
                break;
            }

            if (isSubCameraType(mSavedTargetCamera, EOptionCamType::OC_CHMSL)) {
                MLOGD(LogFuncId::NRVC,
                      LogId::CameraSwitchController_stopCurrentCamera_close_saved_chmsl);
                disableShownCameraAndMainCamera();
                break;
            }

            if (isSubCameraType(mSavedTargetCamera, EOptionCamType::OC_TRAILER) &&
                (isCameraType(mPreviousCamera, CamType::CT_SVC) ||
                 isCameraType(mPreviousCamera, CamType::CT_TRSC_CVPM)) &&
                (!isAutoModeActivated || isChatteringActivated) && !mIsBlueScreen) {
                MLOGD(
                    LogFuncId::NRVC,
                    LogId::CameraSwitchController_stopCurrentCamera_close_trailer_started_from_svc);
                disableShownCameraAndMainCamera();
                break;
            }

            if (isSubCameraType(mShownCamera, EOptionCamType::OC_CHMSL)) {
                MLOGD(LogFuncId::NRVC, LogId::CameraSwitchController_stopCurrentCamera_close_chmsl);
                disableShownCameraAndMainCamera();
                break;
            }

            if (isDigitalQCarCamInput()) {
                MLOGD(LogFuncId::NRVC,
                      LogId::CameraSwitchController_stopCurrentCamera_close_current_drvc);
                result = stopCurrentCameraDRVC();
            }
            else {
                MLOGD(LogFuncId::NRVC,
                      LogId::CameraSwitchController_stopCurrentCamera_close_current_arvc);
                result = stopCurrentCameraARVC();
            }
        }
    } while (false);

    return result;
}

void CameraSwitchController::resetState()
{
    std::lock_guard<std::mutex> lock(mCameraFlagsMutex);
    MLOGD(LogFuncId::NRVC, LogId::CameraSwitchController_resetState);
    mSavedTargetCamera = ECameraTarget::NONE;
    mPreviousCamera = ECameraTarget::NONE;
}

ECameraTarget CameraSwitchController::getTargetCamera() const
{
    std::lock_guard<std::mutex> lock(mCameraFlagsMutex);
    return mSavedTargetCamera;
}

bool CameraSwitchController::isTargetCameraAlreadyShown() const
{
    std::lock_guard<std::mutex> lock(mCameraFlagsMutex);
    bool result = true;
    if (isValidCameraValue(mSavedTargetCamera) && (mShownCamera != mSavedTargetCamera)) {
        // still waiting for camera to show
        result = false;
    }

    return result;
}

bool CameraSwitchController::isTargetCameraAlreadyStarted() const
{
    std::lock_guard<std::mutex> lock(mCameraFlagsMutex);
    bool result = true;
    if (isValidCameraValue(mSavedTargetCamera) && (mStartedCamera != mSavedTargetCamera)) {
        // still waiting for camera to start
        result = false;
    }

    return result;
}

std::shared_ptr<ICameraActor> CameraSwitchController::getCameraActor(const CameraMode cameraMode)
{
    std::shared_ptr<ICameraActor> res_actor = nullptr;
    auto actor_it = mActorsList.find(cameraMode);
    if (actor_it != mActorsList.end() && actor_it->second) {
        res_actor = actor_it->second;
    }

    return res_actor;
}

void CameraSwitchController::open()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraSwitchController_open);

    mOpenCloseControl.open();
}

void CameraSwitchController::close()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraSwitchController_close);
    mOpenCloseControl.close();
}

void CameraSwitchController::onCameraEvent(InternalCameraEvent event)
{
    ECameraEvent currentEvent = event.getEvent();
    ECameraTarget currentCamera = event.getCamera();

    std::lock_guard<std::mutex> lock(mCameraFlagsMutex);

    MLOGD(LogFuncId::NRVC, LogId::CameraSwitchController_onCameraEvent,
          static_cast<int32_t>(currentEvent), static_cast<int8_t>(currentCamera),
          static_cast<int32_t>(mSavedTargetCamera), static_cast<int32_t>(mPreviousCamera));

    do {
        mOpenCloseControl.onCameraEvent(event);

        if (currentEvent == ECameraEvent::ECameraUpdatedTarget) {
            mSavedTargetCamera = currentCamera;
            break;
        }

        if (currentEvent == ECameraEvent::ECameraNoTarget) {
            resetFlagsInternal();
            break;
        }

        if (currentEvent == ECameraEvent::ECameraStarted &&
            currentCamera == ECameraTarget::MainCam && isDigitalQCarCamInput()) {
            mIsDrvcCameraStarted = true;
        }
        updateCameraEventsState(event);

        if (updateShownCamera(event)) {
            if (auto imageShownEventQ = mImageShownEvent.lock()) {
                imageShownEventQ->putEvent(mShownCamera);
            }
        }
    } while (false);
}

void CameraSwitchController::updateCameraEventsState(const InternalCameraEvent event)
{
    const ECameraTarget camera = event.getCamera();
    const ECameraEvent camevent = event.getEvent();

    if (isValidCameraValue(camera)) {
        if ((camevent == ECameraEvent::ECameraStarted) ||
            (camevent == ECameraEvent::ECameraUnavailable)) {
            mCameraStartedStatusList[camera] = true;
        }
        if ((camevent == ECameraEvent::ECameraStopped)) {
            mCameraStartedStatusList[camera] = false;
        }
    }

    // track camera that corresponds to last camera started state
    if ((camevent == ECameraEvent::ECameraStarted) ||
        (camevent == ECameraEvent::ECameraUnavailable)) {
        mStartedCamera = camera;
    }
    if (camevent == ECameraEvent::ECameraStopped ||
        (camevent == ECameraEvent::ECameraDeactivated && mIsBlueScreen)) {
        if (mStartedCamera == camera) {
            mStartedCamera = ECameraTarget::NONE;
        }
    }
}

void CameraSwitchController::onTrailerDisplayNotification(
    const TrailerDisplayViewData& trailerDisplayData)
{
    if (trailerDisplayData.TrailerImageDefeatSts == ETrailerImageDefeat::PRESSED) {
        if (isSubCameraType(mShownCamera, EOptionCamType::OC_TRAILER)) {
            if (!stopCurrentCamera()) {
                MLOGW(
                    LogFuncId::NRVC,
                    LogId::
                        CameraSwitchController_onTrailerDisplayNotification_cant_stop_trailer_camera);
            }
        }
        else {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    CameraSwitchController_onTrailerDisplayNotification_trailer_camera_is_not_active);
        }
    }
}

ECameraStatus CameraSwitchController::getCameraOpenStatus(ECameraTarget key)
{
    ECameraStatus result = mOpenCloseControl.getCameraStatus(key);
    MLOGD(LogFuncId::NRVC, LogId::CameraSwitchController_getCameraOpenStatus_camera_status,
          static_cast<int8_t>(key), static_cast<uint8_t>(result));
    return result;
}

VideoInputStatus CameraSwitchController::getCameraVideoInputStatus(const ECameraTarget camera)
{
    VideoInputStatus result = VideoInputStatus::UNDEFINED;
    auto cameraUnit = findCameraUnit(camera);
    if (cameraUnit) {
        result = cameraUnit->getVideoInputStatus();
    }

    return result;
}

VideoInputStatus CameraSwitchController::getTargetCameraVideoInputStatus()
{
    VideoInputStatus result = VideoInputStatus::UNDEFINED;

    std::lock_guard<std::mutex> lock(mCameraFlagsMutex);

    if (isValidCameraValue(mSavedTargetCamera)) {
        auto cameraUnit = findCameraUnit(mSavedTargetCamera);
        if (cameraUnit) {
            result = cameraUnit->getVideoInputStatus();
        }
    }

    return result;
}

void CameraSwitchController::onSurfacesRecovered()
{
    if (isValidCameraValue(mShownCamera)) {
        MLOGD(LogFuncId::NRVC, LogId::CameraSwitchController_onSurfacesRecovered_reset_shown_camera,
              static_cast<int8_t>(mShownCamera));
        mShownCamera = ECameraTarget::NONE;
    }
}

bool CameraSwitchController::hasAnyStartedCamera()
{
    bool result = false;
    for (auto& camEvent : mCameraStartedStatusList) {
        if (isCameraStarted(camEvent.first))
            result = true;
    }
    return result;
}

bool CameraSwitchController::isCameraStarted(const ECameraTarget key)
{
    bool result = false;
    if (mCameraStartedStatusList.count(key)) {
        result = mCameraStartedStatusList[key];
    }

    return result;
}

bool CameraSwitchController::updateShownCamera(const InternalCameraEvent event)
{
    bool isUpdated = false;
    if (event.getEvent() == ECameraEvent::ECameraImageShown ||
        event.getEvent() == ECameraEvent::ECameraUnavailable ||
        event.getEvent() == ECameraEvent::ECameraInputUnavailable ||
        event.getEvent() == ECameraEvent::ECameraStopStartMaintenanceIsSuccessful) {
        isUpdated = showTargetCamera(event);
    }

    if (event.getEvent() == ECameraEvent::ECameraStopped ||
        (event.getEvent() == ECameraEvent::ECameraDeactivated && mIsBlueScreen)) {
        isUpdated = hideTargetCamera();
    }
    return isUpdated;
}

bool CameraSwitchController::showTargetCamera(const InternalCameraEvent event)
{
    bool result{false};
    ECameraTarget camera = event.getCamera();
    ECameraEvent camevent = event.getEvent();
    ECameraTarget savedShownCamera = mShownCamera;

    if ((isValidCameraValue(camera) && (mSavedTargetCamera == camera))) {
        if (camevent == ECameraEvent::ECameraUnavailable ||
            camevent == ECameraEvent::ECameraInputUnavailable) {
            mIsBlueScreen = true;

            if (camera != mShownCamera) {
                if (showCameraSurface(camera)) {
                    mShownCamera = camera;

                    if (isValidCameraValue(savedShownCamera)) {
                        if (!hideCameraSurface(savedShownCamera)) {
                            MLOGW(
                                LogFuncId::NRVC,
                                LogId::
                                    CameraSwitchController_showTargetCamera_cant_hide_previous_camera_surface,
                                static_cast<int8_t>(savedShownCamera));
                        }
                    }

                    result = true;
                }
                else {
                    MLOGW(LogFuncId::NRVC,
                          LogId::CameraSwitchController_showTargetCamera_cant_show_camera_surface,
                          static_cast<int8_t>(mShownCamera));
                }
            }
            else {
                MLOGW(LogFuncId::NRVC,
                      LogId::CameraSwitchController_showTargetCamera_skip_camera_is_already_shown,
                      static_cast<int8_t>(camera), static_cast<int8_t>(mShownCamera));
            }
        }
        else if ((camevent == ECameraEvent::ECameraStopStartMaintenanceIsSuccessful) ||
                 (camevent == ECameraEvent::ECameraImageShown))
            mIsBlueScreen = false;

        if (camevent == ECameraEvent::ECameraImageShown) {
            // ECameraImageShown may come after ECameraUnavailable so camera is already shown, if
            // not skeap will be hidden
            if (mShownCamera != camera) {
                if (showCameraSurface(camera)) {
                    mShownCamera = camera;

                    if (isValidCameraValue(savedShownCamera)) {
                        if (!hideCameraSurface(savedShownCamera)) {
                            MLOGW(
                                LogFuncId::NRVC,
                                LogId::
                                    CameraSwitchController_showTargetCamera_cant_hide_previous_camera_surface,
                                static_cast<int8_t>(savedShownCamera));
                        }
                    }
                }
                else {
                    MLOGW(LogFuncId::NRVC,
                          LogId::CameraSwitchController_showTargetCamera_cant_show_camera_surface,
                          static_cast<int8_t>(camera));
                }

                result = true;
            }
            else {
                MLOGW(LogFuncId::NRVC,
                      LogId::CameraSwitchController_showTargetCamera_skip_camera_is_already_shown,
                      static_cast<int8_t>(camera), static_cast<int8_t>(mShownCamera));
            }
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraSwitchController_showTargetCamera_skip_camera_is_not_target,
              static_cast<int8_t>(camera), static_cast<int8_t>(mSavedTargetCamera));
    }

    return result;
}

bool CameraSwitchController::hideTargetCamera()
{
    bool result{false};

    // check if camera switching shall happen, then hide when next camera is ready
    if (!isValidCameraValue(mSavedTargetCamera)) {
        mIsBlueScreen = false;

        if (!hasAnyStartedCamera()) {
            // hide all surfaces for sure
            hideAllSurfaces();
            result = true;
            mShownCamera = ECameraTarget::NONE;
        }
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraSwitchController_hideTargetCamera_waiting_for_target_camera_to_show,
              static_cast<int8_t>(mPreviousCamera), static_cast<int8_t>(mSavedTargetCamera));
    }

    return result;
}

void CameraSwitchController::hideAllSurfaces()
{
    for (auto& camUnit : mCameraUnitList) {
        if (camUnit.second) {
            if (camUnit.second->isSurfaceVisible())
                camUnit.second->hideSurface();
        }
    }
}

bool CameraSwitchController::hideCameraSurface(const ECameraTarget key)
{
    bool res = false;
    auto cameraUnit = findCameraUnit(key);
    if (cameraUnit) {
        MLOGD(LogFuncId::NRVC, LogId::CameraSwitchController_hideCameraSurface_hide_camera_surface,
              static_cast<int8_t>(key));
        res = cameraUnit->hideSurface();
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraSwitchController_hideCameraSurface_cant_find_camera_unit,
              static_cast<int8_t>(key));
    }
    return res;
}

bool CameraSwitchController::showCameraSurface(const ECameraTarget key)
{
    bool result = false;
    auto cameraUnit = findCameraUnit(key);
    if (cameraUnit) {
        MLOGD(LogFuncId::NRVC, LogId::CameraSwitchController_showCameraSurface_show_camera_surface,
              static_cast<int8_t>(key));
        result = cameraUnit->showSurface();
    }
    else {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraSwitchController_showCameraSurface_cant_find_camera_unit,
              static_cast<int8_t>(key));
    }
    return result;
}

void CameraSwitchController::updateControls(const ECameraTarget key)
{
    mFFC4LOCameraControl.putCamera(key, mCameraUnitList[key]);
    mMultiCameraControl.putCamera(key, mCameraUnitList[key]);
    mManualActivateCameraControl.putCamera(key, mCameraUnitList[key]);
    mAutoActivateCameraControl.putCamera(key, mCameraUnitList[key]);
    mOpenCloseControl.putCamera(key, mCameraUnitList[key]);
    mSuspendCameraControl.putCamera(key, mCameraUnitList[key]);
    mChatteringCameraControl.putCamera(key, mCameraUnitList[key]);
}

std::shared_ptr<ICameraUnit> CameraSwitchController::findCameraUnit(const ECameraTarget key)
{
    std::shared_ptr<ICameraUnit> result = nullptr;
    if (mCameraUnitList.count(key)) {
        result = mCameraUnitList[key];
    }

    return result;
}

bool CameraSwitchController::isSubCameraType(const ECameraTarget key, const EOptionCamType type)
{
    bool result = false;

    if (isValidSubCameraValue(key)) {
        auto cameraUnitIt = mCameraUnitList.find(key);
        if (cameraUnitIt != mCameraUnitList.end())
            if (cameraUnitIt->second) {
                if (cameraUnitIt->second->getCameraOptionType() == type) {
                    result = true;
                }
            }
    }
    return result;
}

bool CameraSwitchController::isCameraType(const ECameraTarget key, const CamType type)
{
    bool result = false;

    if (isValidCameraValue(key)) {
        auto cameraUnitIt = mCameraUnitList.find(key);
        if (cameraUnitIt != mCameraUnitList.end())
            if (cameraUnitIt->second) {
                if (cameraUnitIt->second->getCameraType() == type) {
                    result = true;
                }
            }
    }

    return result;
}

bool CameraSwitchController::isDigitalQCarCamInput()
{
    return isCameraType(ECameraTarget::MainCam, CamType::CT_DRVC) ||
           isCameraType(ECameraTarget::MainCam, CamType::CT_SVC) ||
           isCameraType(ECameraTarget::MainCam, CamType::CT_TRSC_RVCM) ||
           isCameraType(ECameraTarget::MainCam, CamType::CT_TRSC_CVPM) ||
           isCameraType(ECameraTarget::MainCam, CamType::CT_CVADAS);
}

bool CameraSwitchController::stopCurrentCameraDRVC()
{
    bool result = false;

    if ((!mIsDrvcCameraStarted && !isSubCameraType(mPreviousCamera, EOptionCamType::OC_CHMSL))) {
        // deactivate camera image
        mManualActivateCameraControl.disable(CameraMode::MANUAL, mShownCamera);
        mManualActivateCameraControl.disable(CameraMode::MANUAL, ECameraTarget::MainCam);

        resetFlagsInternal();
        result = true;
    }
    else if (isSubCameraType(mPreviousCamera, EOptionCamType::OC_CHMSL) ||
             isSubCameraType(mPreviousCamera, EOptionCamType::OC_TRAILER)) {
        mManualActivateCameraControl.enable(CameraMode::MANUAL, mPreviousCamera);
        mSavedTargetCamera = mPreviousCamera;
        if (mIsDrvcCameraStarted) {
            mPreviousCamera = ECameraTarget::MainCam;  // it was previous camera before CHMSL or
                                                       // TRAILER switched to AUX
        }

        result = true;
    }
    else {
        if (mIsDrvcCameraStarted) {  // if started from DRVC screen

            mSuspendCameraControl.enable(mShownCamera);
            mSuspendCameraControl.disable(mPreviousCamera);
        }

        result = true;

        mSavedTargetCamera = mPreviousCamera;
    }

    return result;
}

bool CameraSwitchController::stopCurrentCameraARVC()
{
    bool result = false;

    if (isSubCameraType(mPreviousCamera, EOptionCamType::OC_CHMSL) ||
        isSubCameraType(mPreviousCamera, EOptionCamType::OC_TRAILER)) {
        mManualActivateCameraControl.enable(CameraMode::MANUAL, mPreviousCamera);
        mSavedTargetCamera = mPreviousCamera;

        result = true;
    }
    else {
        if (isCameraType(mPreviousCamera, CamType::CT_ARVC)) {
            mManualActivateCameraControl.disable(CameraMode::MANUAL, mShownCamera);
            mSuspendCameraControl.disable(mPreviousCamera);
        }
        result = true;

        mSavedTargetCamera = mPreviousCamera;
    }

    return result;
}

void CameraSwitchController::resetFlagsInternal()
{
    mSavedTargetCamera = ECameraTarget::NONE;
    mPreviousCamera = ECameraTarget::NONE;
    mIsDrvcCameraStarted = false;
}

bool CameraSwitchController::disableShownCameraAndMainCamera()
{
    mManualActivateCameraControl.disable(CameraMode::MANUAL, mShownCamera);
    mManualActivateCameraControl.disable(CameraMode::MANUAL, ECameraTarget::MainCam);
    resetFlagsInternal();
    return true;
}

bool CameraSwitchController::isAllCamerasClosed()
{
    for (auto& camUnit : mCameraUnitList) {
        if (camUnit.second) {
            MLOGD(LogFuncId::NRVC,
                  LogId::CameraSwitchController_isAllCamerasClosed_unitTargetCamera,
                  static_cast<int8_t>(camUnit.first));
            if (!camUnit.second->isUnitStopped()) {
                return false;
            }
        }
    }
    return true;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
