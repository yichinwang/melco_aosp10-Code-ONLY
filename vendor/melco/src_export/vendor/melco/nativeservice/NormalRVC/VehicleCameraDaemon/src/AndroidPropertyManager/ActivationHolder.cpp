/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ActivationHolder.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <string>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

ActivationHolder::ActivationHolder(IAndroidInit& androidInit)
    : mAndroidInit{androidInit}
{
}

bool ActivationHolder::isActivated() const
{
    std::string propertyValue;

    bool isSuccess = mAndroidInit.propertyGet(ActivationPropertyName, propertyValue);
    if (!isSuccess) {
        MLOGW(LogFuncId::NRVC, LogId::AndroidHolder_isActivated_propertyGet_failure);
    }

    return isSuccess && propertyValue == ActivationPropertyValue;
}

void ActivationHolder::setActivate()
{
    if (!mAndroidInit.propertySet(ActivationPropertyName, ActivationPropertyValue)) {
        MLOGW(LogFuncId::NRVC, LogId::AndroidHolder_setActivate_propertySet_failure);
    }
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
