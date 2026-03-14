/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CameraConfigListWrapper.h"
#include "CameraConfigWrapper.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using android::sp;
using android::binder::Status;

CameraConfigListWrapper::CameraConfigListWrapper(const ICameraConfigListPtr& configList,
                                                 IEMConfigSelectedListener& listener,
                                                 IEMWrapperConfigFactory& factory)
{
    if (nullptr == configList) {
        MLOGW(LogFuncId::NRVC, LogId::CameraConfigListWrapper_ctor_null_argument);
    }
    else {
        for (int i = 0; i < configList->getSize(); i++) {
            auto cameraConfigModel = configList->getItem(i).lock();
            if (cameraConfigModel) {
                mList.push_back(factory.createCameraConfig(cameraConfigModel, listener));
            }
            else {
                MLOGD(LogFuncId::NRVC, LogId::CameraConfigListWrapper_ctor_empty_model_config);
            }
        }
        MLOGD(LogFuncId::NRVC, LogId::CameraConfigListWrapper_ctor_configList_size, mList.size());
    }
}

Status CameraConfigListWrapper::getSize(int32_t* _aidl_return)
{
    Status ret = Status::ok();

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::CameraConfigListWrapper_getSize_aidl_return_is_null);
        ret = Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT);
    }
    else {
        *_aidl_return = mList.size();
    }
    return ret;
}

Status CameraConfigListWrapper::getItem(int32_t index, sp<IEMCameraConfig>* _aidl_return)
{
    Status ret = Status::ok();

    if (mList.empty()) {
        MLOGW(LogFuncId::NRVC, CameraConfigListWrapper_getItem_list_is_empty);
        ret = Status::fromExceptionCode(Status::EX_ILLEGAL_STATE);
    }
    else if (nullptr == _aidl_return ||
             !(0 <= index && index < static_cast<int32_t>(mList.size()))) {
        MLOGW(LogFuncId::NRVC, CameraConfigListWrapper_getItem_illegal_arguments);
        ret = Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT);
    }
    else {
        *_aidl_return = mList[index];
    }
    return ret;
}

void CameraConfigListWrapper::reset()
{
    MLOGD(LogFuncId::NRVC, LogId::CameraConfigListWrapper_reset);
    for (size_t i = 0; i < mList.size(); i++)
        mList[i]->reset();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
