/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraConfigWrapper.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using android::sp;
using android::String16;
using android::binder::Status;

CameraConfigWrapper::CameraConfigWrapper(const std::shared_ptr<ICameraConfig>& cameraConfig,
                                         IEMConfigSelectedListener& listener,
                                         IEMWrapperConfigFactory& factory)
    : mpICameraConfig(cameraConfig)
    , mListener(listener)
{
    if (nullptr == cameraConfig) {
        MLOGW(LogFuncId::NRVC, LogId::CameraConfigWrapper_ctor_null_argument);
    }
    else {
        auto displayInfoList = cameraConfig->getDisplayInfoList().lock();
        if (displayInfoList) {
            mIEMDisplayInfoList = factory.createDisplayConfigList(displayInfoList, listener);
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::CameraConfigWrapper_ctor_model_empty_config);
        }
    }
}

Status CameraConfigWrapper::getCameraResolutionWidth(int32_t* _aidl_return)
{
    Status ret = Status::ok();

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraConfigWrapper_getCameraResolutionWidth_aidl_return_is_null);
        ret = Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT);
    }
    else {
        auto cameraConfig = mpICameraConfig.lock();

        if (nullptr == cameraConfig) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraConfigWrapper_getCameraResolutionWidth_mpICameraConfig_is_null);
            ret = Status::fromExceptionCode(Status::EX_ILLEGAL_STATE);
        }
        else {
            *_aidl_return = cameraConfig->getCameraResolutionWidth();

            MLOGD(LogFuncId::NRVC, LogId::CameraConfigWrapper_getCameraResolutionWidth_width,
                  *_aidl_return);
        }
    }

    return ret;
}

Status CameraConfigWrapper::getCameraResolutionHeight(int32_t* _aidl_return)
{
    Status ret = Status::ok();

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC,
              LogId::CameraConfigWrapper_getCameraResolutionHeight_aidl_return_is_null);
        ret = Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT);
    }
    else {
        auto cameraConfig = mpICameraConfig.lock();

        if (nullptr == cameraConfig) {
            MLOGW(LogFuncId::NRVC,
                  LogId::CameraConfigWrapper_getCameraResolutionHeight_mpICameraConfig_is_null);
            ret = Status::fromExceptionCode(Status::EX_ILLEGAL_STATE);
        }
        else {
            *_aidl_return = cameraConfig->getCameraResolutionHeight();

            MLOGD(LogFuncId::NRVC, LogId::CameraConfigWrapper_getCameraResolutionHeight_height,
                  *_aidl_return);
        }
    }
    return ret;
}

Status CameraConfigWrapper::getName(android::String16* _aidl_return)
{
    Status ret = Status::ok();

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraConfigWrapper_getName_aidl_return_is_null);
        ret = Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT);
    }
    else {
        auto cameraConfig = mpICameraConfig.lock();

        if (nullptr == cameraConfig) {
            MLOGW(LogFuncId::NRVC, LogId::CameraConfigWrapper_getName_mpICameraConfig_is_null);
            ret = Status::fromExceptionCode(Status::EX_ILLEGAL_STATE);
        }
        else {
            String16 tmpString(cameraConfig->getName().c_str());
            *_aidl_return = tmpString;
        }
    }
    return ret;
}

Status CameraConfigWrapper::select(sp<IEMDisplayInfoList>* _aidl_return)
{
    Status ret = Status::ok();

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraConfigWrapper_select_aidl_return_is_null);
        ret = Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT);
    }
    else {
        auto cameraConfig = mpICameraConfig.lock();

        if (!cameraConfig) {
            MLOGW(LogFuncId::NRVC, LogId::CameraConfigWrapper_select_mpICameraConfig_is_null);
        }
        else {
            if (!mListener.onCameraInfoSelected(*cameraConfig)) {
                MLOGW(LogFuncId::NRVC, LogId::CameraConfigWrapper_select_failed_to_select_camera);
            }
            else {
                *_aidl_return = mIEMDisplayInfoList;
            }
        }
    }
    return ret;
}

void CameraConfigWrapper::reset()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraConfigWrapper_reset);
    mpICameraConfig.reset();
    mIEMDisplayInfoList->reset();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
