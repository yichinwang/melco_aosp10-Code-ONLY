/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <com/mitsubishielectric/ahu/normalrvc/BnCameraOptionsManager.h>

#include "Camera/CameraControl/IAutoModeStatusChecker.h"
#include "src/ServiceProvider/CameraOptionsManager/CameraOptionsController.h"

#include "Log/VehicleCameraDaemonLog.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

CameraOptionsController::CameraOptionsController(
    std::weak_ptr<ICameraSwitchController> cameraSwitchController,
    IOptionCamTypeProvider& optionCamTypeProvider,
    CameraOptionsStatusSubscription& cameraOptionsStatusSubscription,
    std::weak_ptr<IReverseDebDelayStatusChecker> reverseDebDelayStatusChecker,
    std::weak_ptr<IAutoModeStatusChecker> autoModeStatusChecker,
    std::weak_ptr<IChatteringStatusChecker> chatteringStatusChecker,
    std::weak_ptr<IHighSpeedTimerStatusChecker> highSpeedTimerStatusChecker)
    : mIsIgnOn{false}
    , mCameraSwitchController{cameraSwitchController}
    , mOptionCamTypeProvider{optionCamTypeProvider}
    , mCameraOptionsStatusSubscription{cameraOptionsStatusSubscription}
    , mReverseDebDelayStatusChecker{reverseDebDelayStatusChecker}
    , mAutoModeStatusChecker{autoModeStatusChecker}
    , mChatteringStatusChecker{chatteringStatusChecker}
    , mHighSpeedTimerStatusChecker{highSpeedTimerStatusChecker}
{
}

bool CameraOptionsController::start(ECameraTarget targetCamera, int32_t view)
{
    bool ret{false};

    do {
        if (view != ICameraOptionsManager::DEFAULT_VIEW) {
            if (isTrailerSVC(targetCamera)) {
                auto viewSynchronizer = mViewSynchronizer.lock();

                if (!viewSynchronizer) {
                    MLOGW(LogFuncId::NRVC,
                          LogId::CameraOptionsController_start_view_synchronizer_is_nullptr);
                    break;
                }

                if (!viewSynchronizer->requestView(view)) {
                    MLOGW(LogFuncId::NRVC, LogId::CameraOptionsController_start_request_view_failed,
                          view);
                    break;
                }
            }
            else {
                MLOGW(LogFuncId::NRVC,
                      LogId::CameraOptionsController_start_is_not_traier_camera_target,
                      static_cast<int32_t>(targetCamera));
            }
        }
        else {
            MLOGD(LogFuncId::NRVC, LogId::CameraOptionsController_start_default_view);
        }

        if (!mIsIgnOn) {
            MLOGW(LogFuncId::NRVC, LogId::CameraOptionsController_start_blocked_by_ignition,
                  static_cast<int32_t>(targetCamera));
            break;
        }

        auto reverseDebDelayChecker = mReverseDebDelayStatusChecker.lock();
        if (reverseDebDelayChecker && reverseDebDelayChecker->isReverseDebDelayActivated()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraOptionsController_start_blocked_by_reverse_deb_delay,
                  static_cast<int32_t>(targetCamera));
            break;
        }

        auto autoModeChecker = mAutoModeStatusChecker.lock();
        if (autoModeChecker && autoModeChecker->isAutoModeCompleting()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraOptionsController_start_blocked_by_auto_mode_completion,
                  static_cast<int32_t>(targetCamera));
            break;
        }

        auto chatteringChecker = mChatteringStatusChecker.lock();
        if (chatteringChecker && chatteringChecker->isChatteringCompleting()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraOptionsController_start_blocked_by_chattering_completion,
                  static_cast<int32_t>(targetCamera));
            break;
        }

        auto highSpeedTimerChecker = mHighSpeedTimerStatusChecker.lock();
        if (highSpeedTimerChecker && highSpeedTimerChecker->isHighSpeedTimerCompleting()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraOptionsController_start_blocked_by_high_speed_timer_completion,
                  static_cast<int32_t>(targetCamera));
            break;
        }

        if (auto switchController = mCameraSwitchController.lock()) {
            ret = switchController->setTargetCamera(targetCamera, CameraMode::MANUAL);
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraOptionsController_start_cameraSwitchController_nullptr,
                  static_cast<int32_t>(targetCamera));
        }
    } while (false);

    if (!ret) {
        if (auto switchController = mCameraSwitchController.lock()) {
            if (!isValidCameraValue(switchController->getTargetCamera())) {
                // If there is no other active cameras, cameraHMI loses the chance to finish
                // itself. To finish, ECameraDeactivated should be sent.
                mCameraOptionsStatusSubscription.sendCameraOptionsStatus(
                    targetCamera, ECameraEvent::ECameraDeactivated);
                ret = true;
            }
            else {
                // If there is an active cameras, send ECameraBlocked for cameraHMI to get
                // the change to recover current camera HMI contents.
                mCameraOptionsStatusSubscription.sendCameraOptionsStatus(
                    targetCamera, ECameraEvent::ECameraBlocked);
                ret = true;
            }
        }
    }

    return ret;
}

bool CameraOptionsController::stop()
{
    bool res{false};

    auto switchController = mCameraSwitchController.lock();
    if (switchController) {
        res = switchController->stopCurrentCamera();
    }
    return res;
}

bool CameraOptionsController::isTrailerSVC(ECameraTarget targetCamera)
{
    bool result{false};
    if (isValidSubCameraValue(targetCamera)) {
        auto index = static_cast<int32_t>(targetCamera) - 1;
        auto orderedCameras = mOptionCamTypeProvider.getOrderedOptionCameras();
        if (index >= 0 &&
            static_cast<uint32_t>(index) < static_cast<uint32_t>(orderedCameras.size())) {
            auto optionType = orderedCameras[index];
            result = optionType == EOptionCamType::OC_TRAILER;
        }
        else {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraOptionsController_isTrailerSVC_wrong_orderedOptions_size,
                  static_cast<uint32_t>(orderedCameras.size()));
        }
    }
    return result;
}

void CameraOptionsController::setViewSynchronizer(std::weak_ptr<IViewSynchronizer> viewSynchronizer)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraOptionsController_setViewSynchronizer);
    mViewSynchronizer = viewSynchronizer;
}

void CameraOptionsController::onIgnStatusChanged(bool isIgnOn)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraOptionsController_onIgnStatusChanged, isIgnOn);
    mIsIgnOn = isIgnOn;
}
