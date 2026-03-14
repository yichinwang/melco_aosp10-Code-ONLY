/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisplayConfigWrapper.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using android::sp;
using android::binder::Status;

DisplayConfigWrapper::DisplayConfigWrapper(const std::shared_ptr<IDisplayConfig>& config,
                                           IEMConfigSelectedListener& listener)
    : mpIDisplayConfig(config)
    , mConfigSelectedListener(listener)
{
    if (nullptr == config) {
        MLOGW(LogFuncId::NRVC, LogId::DisplayConfigWrapper_ctor_null_argument);
    }
}

Status DisplayConfigWrapper::getDisplayResolutionWidth(int32_t* _aidl_return)
{
    Status ret = Status::ok();

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC,
              LogId::DisplayConfigWrapper_getDisplayResolutionWidth_aidl_return_is_null);
        ret = Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT);
    }
    else {
        auto displayConfig = mpIDisplayConfig.lock();

        if (nullptr == displayConfig) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DisplayConfigWrapper_getDisplayResolutionWidth_mpIDisplayConfig_is_null);
            ret = Status::fromExceptionCode(Status::EX_ILLEGAL_STATE);
        }
        else {
            *_aidl_return = displayConfig->getDisplayResolutionWidth();
        }
    }
    return ret;
}

Status DisplayConfigWrapper::getDisplayResolutionHeight(int32_t* _aidl_return)
{
    Status ret = Status::ok();

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC,
              LogId::DisplayConfigWrapper_getDisplayResolutionHeight_aidl_return_is_null);
        ret = Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT);
    }
    else {
        auto displayConfig = mpIDisplayConfig.lock();

        if (nullptr == displayConfig) {
            MLOGW(LogFuncId::NRVC,
                  LogId::DisplayConfigWrapper_getDisplayResolutionHeight_mpIDisplayConfig_is_null);
            ret = Status::fromExceptionCode(Status::EX_ILLEGAL_STATE);
        }
        else {
            *_aidl_return = displayConfig->getDisplayResolutionHeight();
        }
    }
    return ret;
}

Status DisplayConfigWrapper::select(sp<IEMDisplayControl>* _aidl_return)
{
    Status ret = Status::ok();

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::DisplayConfigWrapper_select_aidl_return_is_null);
        ret = Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT);
    }
    else {
        auto displayConfig = mpIDisplayConfig.lock();

        if (nullptr == displayConfig) {
            MLOGE(LogFuncId::NRVC, LogId::DisplayConfigWrapper_select_mpIDisplayConfig_is_null);
            ret = Status::fromExceptionCode(Status::EX_ILLEGAL_STATE);
        }
        else {
            auto displayControl = mConfigSelectedListener.onDisplayConfigSelected(*displayConfig);
            if (displayControl.get()) {
                *_aidl_return = displayControl;
            }
            else {
                MLOGW(LogFuncId::NRVC, LogId::DisplayConfigWrapper_failed_to_select_display);
            }
        }
    }
    return ret;
}

void DisplayConfigWrapper::reset()
{
    MLOGD(LogFuncId::NRVC, LogId::DisplayConfigWrapper_reset);
    mpIDisplayConfig.reset();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
