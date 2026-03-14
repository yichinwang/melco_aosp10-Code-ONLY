/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TouchEventManager.h"
#include "ConfigProvider/DisplayResolutionHolder.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

// Messages to be used as part of exceptions for Java clients:
namespace err_msg {
const char* AIDL_RETURN_IS_NOT_INITIALIZED_TEM = "Returned value is not initialized";
}  // namespace err_msg

namespace {
const Resolution TRAILER_SVC_FIXED_RESOLUTION{640, 480};
}

using android::binder::Status;

TouchEventManager::TouchEventManager(ICpuComClient& cpuComClient,
                                     ICameraResolutionProvider& camResProvider,
                                     IDisplayInfoProvider& displayInfoProvider,
                                     IOptionCamTypeProvider& optionCamTypeProvider)
    : mCpuComClient{cpuComClient}

    , mICamResProvider{camResProvider}
    , mOptionCamTypeProvider{optionCamTypeProvider}
    , mIsConvertable{false}
    , mIsTrailerSVC{false}
{
    if (!displayInfoProvider.getDisplayResolution(mDisplayResolution)) {
        MLOGI(LogFuncId::NRVC, LogId::TouchEventManager_c_tor_getDisplayResolution_failed);
    }
}

Status TouchEventManager::OnTouchEvent(bool isPressed, const Point& screenCoords)
{
    const std::lock_guard<std::mutex> locker{mMutex};

    if (!mDisplayResolution.isDefault()) {
        MLOGI(LogFuncId::NRVC, LogId::TouchEventManager_OnTouchEvent_before_convert, isPressed,
              screenCoords.getX(), screenCoords.getY());
        Point cameraCoords;
        if (convert(screenCoords, cameraCoords)) {
            uint16_t camX{static_cast<uint16_t>(cameraCoords.getX())},
                camY{static_cast<uint16_t>(cameraCoords.getY())};
            uint8_t CM_TCH_STAT = isPressed ? TCH_PSD : TCH_NOT_PSD;
            uint8_t CM_TCH_X_COORD_HI = (uint8_t)((camX & 0xFF00) >> 8);
            uint8_t CM_TCH_X_COORD_LOW = (uint8_t)(camX & 0x00FF);
            uint8_t CM_TCH_Y_COORD_HI = (uint8_t)((camY & 0xFF00) >> 8);
            uint8_t CM_TCH_Y_COORD_LOW = (uint8_t)(camY & 0x00FF);
            std::vector<uint8_t> value{CM_TCH_STAT, CM_TCH_X_COORD_HI, CM_TCH_X_COORD_LOW,
                                       CM_TCH_Y_COORD_HI, CM_TCH_Y_COORD_LOW};
            if (!mCpuComClient.sendCommand(TOUCH_EVENT_NOTIFICATION, value)) {
                MLOGW(LogFuncId::NRVC,
                      LogId::TouchEventManager_OnTouchEvent_fail_CpuComClient_sendCommand);
            }
        }
    }

    return Status::ok();
}

void TouchEventManager::onCameraEvent(InternalCameraEvent event)
{
    const std::lock_guard<std::mutex> locker{mMutex};

    MLOGD(LogFuncId::NRVC, LogId::TouchEventManager_onCameraEvent,
          static_cast<int32_t>(event.getEvent()), static_cast<int8_t>(event.getCamera()));

    if (isValidCameraValue(event.getCamera())) {
        mIsTrailerSVC = isTrailerSVC(event.getCamera());
        if (event.getEvent() == ECameraEvent::ECameraImageShown) {
            auto iCamResolutionPtr = mICamResProvider.getCameraResolution(event.getCamera());
            if (iCamResolutionPtr) {
                iCamResolutionPtr->getCurrentResolution(mCameraResolution);
            }
            MLOGI(LogFuncId::NRVC, LogId::TouchEventManager_onCameraEvent_camera_resolution_changed,
                  mCameraResolution.width, mCameraResolution.height);
            mIsConvertable = !(mCameraResolution == mDisplayResolution);
        }
        else if (event.getEvent() == ECameraEvent::ECameraStopped) {
            std::vector<uint8_t> value{0, 0, 0, 0, 0};
            mCpuComClient.sendCommand(TOUCH_EVENT_NOTIFICATION, value);
        }
    }
}

android::binder::Status TouchEventManager::convertToCameraCoords(const Point& screenCoords,
                                                                 Point* _aidl_return)
{
    const std::lock_guard<std::mutex> locker{mMutex};

    MLOGI(LogFuncId::NRVC, LogId::TouchEventManager_convertToCameraCoords_before_convert,
          screenCoords.getX(), screenCoords.getY());
    auto result = Status::ok();
    if (nullptr == _aidl_return) {
        result = Status::fromServiceSpecificError(Status::EX_SERVICE_SPECIFIC,
                                                  err_msg::AIDL_RETURN_IS_NOT_INITIALIZED_TEM);
    }
    else {
        convert(screenCoords, *_aidl_return);
    }
    return result;
}

bool TouchEventManager::convert(const Point& screenCoords, Point& cameraCoords)
{
    bool result = false;

    do {
        if (mCameraResolution.isDefault())
            break;

        if (!mIsConvertable) {
            cameraCoords = screenCoords;
            result =
                checkScopeOfCameraResolution(cameraCoords.getX(), cameraCoords.getY(),
                                             mDisplayResolution.width, mDisplayResolution.height);
            break;
        }

        Resolution cameraResolution =
            mIsTrailerSVC ? TRAILER_SVC_FIXED_RESOLUTION : mCameraResolution;

        float zoomInOutRatioY =
            mDisplayResolution.height / static_cast<float>(cameraResolution.height);

        uint16_t offsetX = static_cast<uint16_t>(
            (mDisplayResolution.width - cameraResolution.width * zoomInOutRatioY) / 2);

        uint16_t convertedX =
            static_cast<uint16_t>((screenCoords.getX() - offsetX) / zoomInOutRatioY);
        uint16_t convertedY = static_cast<uint16_t>(screenCoords.getY() / zoomInOutRatioY);

        cameraCoords.set(convertedX, convertedY);
        result = checkScopeOfCameraResolution(convertedX, convertedY, cameraResolution.width,
                                              cameraResolution.height);
    } while (false);

    if (!result) {
        MLOGI(LogFuncId::NRVC, LogId::TouchEventManager_convert_failed, screenCoords.getX(),
              screenCoords.getY());
    }

    return result;
}

bool TouchEventManager::isTrailerSVC(ECameraTarget targetCamera)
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
            MLOGW(LogFuncId::NRVC, LogId::TouchEventManager_isTrailerSVC_check_failed,
                  static_cast<uint32_t>(mOptionCamTypeProvider.getOrderedOptionCameras().size()),
                  static_cast<uint32_t>(index));
        }
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
