#include "CameraOptionsManager.h"
#include <map>

using namespace android;
using namespace android::binder;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

// Messages to be used as part of exceptions for Java clients:
namespace camera_options_manager_err_msg {
const char* AIDL_RETURN_IS_NOT_INITIALIZED = "Returned value is not initialized";
const char* TARGET_CAMERA_ILLEGAL_ARGUMENT = "Illegal argument for target camera in camera start";
const char* TARGET_CAMERA_START_FAILED = "Target camera start failed";
const char* OPTION_STATUS_LISTENER_IS_NULL = "Option status listener is null";
const char* TRAILER_VIEW_LISTENER_IS_NULL = "Trailer view listener is null";
const char* TRAILER_SETTINGS_IS_NOT_SUPPORTED = "Trailer settings is not supported";
const char* SERVICE_NOT_ACTIVATED = "NormalRVCService is not activated yet";
}  // namespace camera_options_manager_err_msg

namespace {
const std::map<EOptionCamType, uint8_t> OPTION_CAM_TYPE_ENUM_TO_INT = {
    {EOptionCamType::OC_NONE, CameraOptionsManager::OPTION_CAMTYPE_NONE},
    {EOptionCamType::OC_CHMSL, CameraOptionsManager::OPTION_CAMTYPE_CHMSL},
    {EOptionCamType::OC_AUX1, CameraOptionsManager::OPTION_CAMTYPE_AUX1},
    {EOptionCamType::OC_AUX2, CameraOptionsManager::OPTION_CAMTYPE_AUX2},
    {EOptionCamType::OC_TRAILER, CameraOptionsManager::OPTION_CAMTYPE_TRAILER}};
}  // namespace

CameraOptionsManager::CameraOptionsManager(
    ICameraOptionsStatusSubscription& cameraOptionsStatusSubscription,
    IOptionCamTypeProvider& optionCamTypeProvider,
    ICameraServiceActivator& cameraServiceActivator,
    std::weak_ptr<ICameraOptionsController> cameraOptionsController)
    : mCameraStatusSubscription{cameraOptionsStatusSubscription}
    , mOptionCamTypeProvider{optionCamTypeProvider}
    , mCameraServiceActivator{cameraServiceActivator}
    , mCameraOptionsController{cameraOptionsController}
{
}

CameraOptionsManager::~CameraOptionsManager() {}

android::binder::Status CameraOptionsManager::start(int32_t targetCamera, int32_t view)
{
    Status ret = Status::ok();
    int8_t iCamera = static_cast<int8_t>(targetCamera);
    ECameraTarget eCamera = static_cast<ECameraTarget>(targetCamera);

    MLOGI(LogFuncId::NRVC, LogId::CameraOptionsManager_start, iCamera, view);

    do {
        if (!mCameraServiceActivator.isActivated()) {
            ret = Status::fromServiceSpecificError(
                Status::EX_SERVICE_SPECIFIC, camera_options_manager_err_msg::SERVICE_NOT_ACTIVATED);
            break;
        }

        if (!(isValidSubCameraValue(eCamera))) {
            MLOGW(LogFuncId::NRVC, LogId::CameraOptionsManager_start_illegal_argument,
                  static_cast<int32_t>(targetCamera));

            ret = Status::fromServiceSpecificError(
                Status::EX_ILLEGAL_ARGUMENT,
                camera_options_manager_err_msg::TARGET_CAMERA_ILLEGAL_ARGUMENT);
            break;
        }

        auto cameraOptionsController = mCameraOptionsController.lock();
        if (cameraOptionsController) {
            if (cameraOptionsController->start(eCamera, view))
                MLOGD(LogFuncId::NRVC, LogId::CameraOptionsManager_start_success,
                      static_cast<int32_t>(eCamera));
            else {
                // we shall ignore this code if camera start was blocked by another camera starting
                // or if user tries to start camera repeatedly
                MLOGD(LogFuncId::NRVC, LogId::CameraOptionsManager_start_failed,
                      static_cast<int32_t>(eCamera));
                ret = Status::fromServiceSpecificError(
                    Status::EX_SERVICE_SPECIFIC,
                    camera_options_manager_err_msg::TARGET_CAMERA_START_FAILED);
            }
        }
    } while (false);

    return ret;
}

android::binder::Status CameraOptionsManager::getCameraOptions(std::vector<uint8_t>* _aidl_return)
{
    Status ret = Status::ok();
    MLOGI(LogFuncId::NRVC, LogId::CameraOptionsManager_getCameraOptions_call);

    do {
        if (nullptr == _aidl_return) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraOptionsManager_getCameraOptions_aidl_return_is_null);
            ret = Status::fromServiceSpecificError(
                Status::EX_SERVICE_SPECIFIC,
                camera_options_manager_err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);

            break;
        }
        std::vector<EOptionCamType> orderedOptionCameras =
            mOptionCamTypeProvider.getOrderedOptionCameras();
        (*_aidl_return)
            .assign(orderedOptionCameras.size(), CameraOptionsManager::OPTION_CAMTYPE_NONE);

        std::string cameraOptionsStrForLogging;
        for (int index = 0; index < static_cast<int>(orderedOptionCameras.size()); ++index) {
            auto optionCamIter = OPTION_CAM_TYPE_ENUM_TO_INT.find(orderedOptionCameras[index]);
            if (optionCamIter != OPTION_CAM_TYPE_ENUM_TO_INT.end()) {
                (*_aidl_return)[index] = optionCamIter->second;
            }
            if (index) {
                cameraOptionsStrForLogging += ",";
            }
            cameraOptionsStrForLogging += std::to_string((*_aidl_return)[index]);
        }
        MLOGI(LogFuncId::NRVC, LogId::CameraOptionsManager_getCameraOptions_returned_camera_options,
              cameraOptionsStrForLogging.c_str());
    } while (false);

    return Status::ok();
}

android::binder::Status CameraOptionsManager::addCameraOptionsStatusListener(
    const ::android::sp<ICameraOptionsStatusListener>& listener)
{
    Status status{Status::ok()};
    MLOGI(LogFuncId::NRVC, LogId::CameraOptionsManager_addCameraOptionsStatusListener);
    if (listener.get()) {
        mCameraStatusSubscription.addSubscriber(listener);
    }
    else {
        status = Status::fromServiceSpecificError(
            Status::EX_SERVICE_SPECIFIC,
            camera_options_manager_err_msg::OPTION_STATUS_LISTENER_IS_NULL);
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                CameraOptionsManager_addCameraOptionsStatusListener_option_status_listener_is_nullptr);
    }

    return status;
}

android::binder::Status CameraOptionsManager::removeCameraOptionsStatusListener(
    const ::android::sp<ICameraOptionsStatusListener>& listener)
{
    Status status{Status::ok()};
    MLOGI(LogFuncId::NRVC, LogId::CameraOptionsManager_removeCameraOptionsStatusListener);
    if (listener.get()) {
        mCameraStatusSubscription.removeSubscriber(listener);
    }
    else {
        status = Status::fromServiceSpecificError(
            Status::EX_SERVICE_SPECIFIC,
            camera_options_manager_err_msg::OPTION_STATUS_LISTENER_IS_NULL);
        MLOGW(
            LogFuncId::NRVC,
            LogId::
                CameraOptionsManager_removeCameraOptionsStatusListener_option_status_listener_is_nullptr);
    }
    return status;
}

Status CameraOptionsManager::addTrailerViewListener(
    const ::android::sp<ITrailerViewListener>& listener)
{
    Status status{Status::ok()};
    MLOGI(LogFuncId::NRVC, LogId::CameraOptionsManager_addTrailerViewListener);
    do {
        if (!listener.get()) {
            MLOGW(LogFuncId::NRVC,
                  LogId::
                      CameraOptionsManager_addTrailerViewListener_trailer_view_listener_is_nullptr);
            status = Status::fromServiceSpecificError(
                Status::EX_SERVICE_SPECIFIC,
                camera_options_manager_err_msg::TRAILER_VIEW_LISTENER_IS_NULL);
            break;
        }

        auto subscription = mTrailerViewSubscription.lock();

        if (!subscription) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    CameraOptionsManager_addTrailerViewListener_trailer_view_notifications_are_not_supported);
            break;
        }

        subscription->addSubscriber(listener);

    } while (false);

    return status;
}

Status CameraOptionsManager::removeTrailerViewListener(
    const ::android::sp<ITrailerViewListener>& listener)
{
    Status status{Status::ok()};
    MLOGI(LogFuncId::NRVC, LogId::CameraOptionsManager_removeTrailerViewListener);
    do {
        if (!listener.get()) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    CameraOptionsManager_removeTrailerViewListener_trailer_view_listener_is_nullptr);
            status = Status::fromServiceSpecificError(
                Status::EX_SERVICE_SPECIFIC,
                camera_options_manager_err_msg::TRAILER_VIEW_LISTENER_IS_NULL);
            break;
        }

        auto subscription = mTrailerViewSubscription.lock();

        if (!subscription) {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    CameraOptionsManager_removeTrailerViewListener_trailer_view_notifications_are_not_supported);
            break;
        }

        subscription->removeSubscriber(listener);

    } while (false);
    return status;
}

void CameraOptionsManager::setTrailerViewSubscription(
    std::weak_ptr<ITrailerDisplayViewSetter::ITrailerViewSubscription> trailerViewSubscription)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraOptionsManager_setTrailerViewSubscription);
    mTrailerViewSubscription = trailerViewSubscription;
}

void CameraOptionsManager::setTrailerSettingManager(
    ::android::sp<ITrailerSettingsManager> trailerManager)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraOptionsManager_setTrailerSettingManager);
    mTrailerSettingManager = trailerManager;
}

Status CameraOptionsManager::getTrailerSettingsManager(
    ::android::sp<ITrailerSettingsManager>* _aidl_return)
{
    MLOGI(LogFuncId::NRVC, LogId::CameraOptionsManager_getTrailerSettingManager);
    Status ret = Status::ok();
    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraOptionsManager_getTrailerSettingManager_aidl_return_is_null);
        ret = Status::fromServiceSpecificError(
            Status::EX_SERVICE_SPECIFIC,
            camera_options_manager_err_msg::AIDL_RETURN_IS_NOT_INITIALIZED);
    }
    else {
        if (mTrailerSettingManager != nullptr) {
            *_aidl_return = mTrailerSettingManager;
        }
        else {
            MLOGW(
                LogFuncId::NRVC,
                LogId::
                    CameraOptionsManager_getTrailerSettingManager_Trailer_settings_is_not_supported);
            ret = Status::fromServiceSpecificError(
                Status::EX_SERVICE_SPECIFIC,
                camera_options_manager_err_msg::TRAILER_SETTINGS_IS_NOT_SUPPORTED);
        }
    }
    return ret;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
