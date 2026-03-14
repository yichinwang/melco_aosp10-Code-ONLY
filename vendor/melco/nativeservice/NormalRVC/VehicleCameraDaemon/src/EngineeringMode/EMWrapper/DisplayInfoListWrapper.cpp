/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisplayInfoListWrapper.h"
#include "DisplayConfigWrapper.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using android::sp;
using android::binder::Status;

DisplayInfoListWrapper::DisplayInfoListWrapper(const std::shared_ptr<IDisplayInfoList>& configList,
                                               IEMConfigSelectedListener& listener,
                                               IEMWrapperConfigFactory& factory)
{
    if (nullptr == configList) {
        MLOGW(LogFuncId::NRVC, LogId::DisplayInfoListWrapper_ctor_null_argument);
    }
    else {
        for (int i = 0; i < configList->getSize(); i++) {
            auto displayConfig = configList->getItem(i).lock();
            if (displayConfig) {
                mList.push_back(factory.createDisplayConfig(displayConfig, listener));
            }
            else {
                MLOGW(LogFuncId::NRVC, LogId::DisplayInfoListWrapper_ctor_empty_model_config);
            }
        }
        MLOGD(LogFuncId::NRVC, LogId::DisplayInfoListWrapper_ctor_configList_size, mList.size());
    }
}

Status DisplayInfoListWrapper::getSize(int32_t* _aidl_return)
{
    Status ret = Status::ok();

    if (nullptr == _aidl_return) {
        MLOGW(LogFuncId::NRVC, LogId::DisplayInfoListWrapper_getSize_aidl_return_is_null);
        ret = Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT);
    }
    else {
        *_aidl_return = mList.size();
    }
    return ret;
}

Status DisplayInfoListWrapper::getItem(int32_t index, sp<IEMDisplayConfig>* _aidl_return)
{
    Status ret = Status::ok();

    if (nullptr == _aidl_return ||
        (mList.empty() || !(0 <= index && index < static_cast<int32_t>(mList.size())))) {
        MLOGW(LogFuncId::NRVC, DisplayInfoListWrapper_getItem_illegal_arguments, index,
              mList.size());
        ret = Status::fromExceptionCode(Status::EX_ILLEGAL_ARGUMENT);
    }
    else {
        *_aidl_return = mList[index];
    }
    return ret;
}

void DisplayInfoListWrapper::reset()
{
    MLOGD(LogFuncId::NRVC, LogId::DisplayInfoListWrapper_reset);
    for (size_t i = 0; i < mList.size(); i++)
        mList[i]->reset();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
