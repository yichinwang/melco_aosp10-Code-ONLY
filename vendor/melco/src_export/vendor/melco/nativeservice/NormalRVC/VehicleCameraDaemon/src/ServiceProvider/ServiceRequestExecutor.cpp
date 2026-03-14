/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ServiceProvider/ServiceRequestExecutor.h"

#include "Log/VehicleCameraDaemonLog.h"

// Messages to be used as part of exceptions for Java clients:
namespace err_msg {
extern const char* SERVICE_NOT_ACTIVATED;
extern const char* AIDL_RETURN_IS_NOT_INITIALIZED;
extern const char* CAMERA_START_FAILED;
extern const char* CAMERA_STOP_FAILED;
}  // namespace err_msg

using namespace android::binder;
using namespace com::mitsubishielectric::ahu::normalrvc;

ServiceRequestExecutor::ServiceRequestExecutor(
    ICameraServiceActivator& cameraServiceActivator,
    ICameraTypeProvider& cameraTypeProvider,
    std::weak_ptr<IManualView> manualView,
    std::weak_ptr<ICameraOptionsController> cameraOptionsController,
    std::weak_ptr<ITargetCameraProvider> targetCameraProvider)
    : mCameraServiceActivator{cameraServiceActivator}
    , mCameraTypeProvider{cameraTypeProvider}
    , mManualView{manualView}
    , mCameraOptionsController{cameraOptionsController}
    , mTargetCameraProvider{targetCameraProvider}
{
}

android::binder::Status ServiceRequestExecutor::start(int cameraView)
{
    Status ret = Status::ok();
    MLOGI(LogFuncId::NRVC, LogId::CameraService_start, static_cast<int8_t>(cameraView));

    do {
        if (!mCameraServiceActivator.isActivated()) {
            ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                   err_msg::SERVICE_NOT_ACTIVATED);
            break;
        }

        std::shared_ptr<IManualView> sharedManualView = mManualView.lock();

        if (!sharedManualView) {
            MLOGW(LogFuncId::NRVC, LogId::CameraService_start_manual_mode_is_not_available);
            ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                   err_msg::CAMERA_START_FAILED);
            break;
        }

        if (!sharedManualView->start(cameraView)) {
            MLOGW(LogFuncId::NRVC, LogId::CameraService_start_failed_to_start);
            if (mCameraTypeProvider.getCameraType() != CamType::CT_TRSC_RVCM &&
                mCameraTypeProvider.getCameraType() != CamType::CT_TRSC_CVPM) {
                ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                       err_msg::CAMERA_START_FAILED);
            }
            break;
        }

        MLOGD(LogFuncId::NRVC, LogId::CameraService_start_started);
    } while (false);

    return ret;
}

android::binder::Status ServiceRequestExecutor::stop()
{
    Status ret = Status::ok();
    MLOGI(LogFuncId::NRVC, LogId::CameraService_stop);

    do {
        if (!mCameraServiceActivator.isActivated()) {
            ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                   err_msg::SERVICE_NOT_ACTIVATED);
            break;
        }

        bool isStoppedByController = false;
        auto cameraOptionsController = mCameraOptionsController.lock();
        if (cameraOptionsController) {
            // checks for sub camera screen to stop
            isStoppedByController = cameraOptionsController->stop();
        }

        // disable all manual mode when this is not sub camera case
        if (!isStoppedByController) {
            std::shared_ptr<IManualView> sharedManualView = mManualView.lock();

            if (!sharedManualView) {
                MLOGW(LogFuncId::NRVC, LogId::CameraService_stop_manual_mode_is_not_available);
                ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                       err_msg::CAMERA_STOP_FAILED);
                break;
            }
            // should work only on main camera screen
            if (!sharedManualView->stop()) {
                MLOGW(LogFuncId::NRVC, LogId::CameraService_stop_failed);
                ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                       err_msg::CAMERA_STOP_FAILED);
                break;
            }
        }

        MLOGD(LogFuncId::NRVC, LogId::CameraService_stopped);
    } while (false);

    return ret;
}

android::binder::Status ServiceRequestExecutor::isAllCamerasClosed(bool* _aidl_return)
{
    Status ret = Status::ok();
    MLOGD(LogFuncId::NRVC, LogId::CameraService_isAllCamerasClosed);
    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraService_isAllCamerasClosed_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                               err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        auto status = false;
        auto targetCameraProvider = mTargetCameraProvider.lock();

        if (targetCameraProvider) {
            status = targetCameraProvider->isAllCamerasClosed();
        }
        *_aidl_return = status;
        MLOGI(LogFuncId::NRVC,
              LogId::CameraService_isAllCamerasClosed_Returning_camera_closed_status,
              *_aidl_return);
    }

    return ret;
}
