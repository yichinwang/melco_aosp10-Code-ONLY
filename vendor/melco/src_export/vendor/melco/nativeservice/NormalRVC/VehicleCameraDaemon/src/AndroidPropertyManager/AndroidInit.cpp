/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AndroidInit.h"
#include "Log/VehicleCameraDaemonLog.h"

#include <cutils/properties.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

bool AndroidInit::propertySet(const std::string& propertyName,
                              const std::string& propertyValue) const
{
    MLOGI(LogFuncId::NRVC, LogId::AndroidInit_propertySet_Setting_property,
          std::string("'" + propertyName + "', value '" + propertyValue + "'").c_str());

    int returnCode = property_set(propertyName.c_str(), propertyValue.c_str());
    if (returnCode != 0) {
        MLOGW(LogFuncId::NRVC, LogId::AndroidInit_propertySet_property_set_failure_code,
              returnCode);
    }

    return returnCode == 0;
}

bool AndroidInit::propertyGet(const std::string& propertyName, std::string& propertyValue) const
{
    char value[PROPERTY_VALUE_MAX] = {'\0'};

    MLOGW(LogFuncId::NRVC, LogId::AndroidInit_propertyGet_Start_getting_property,
          propertyName.c_str());

    int length = property_get(propertyName.c_str(), value, nullptr);

    MLOGW(LogFuncId::NRVC, LogId::AndroidInit_propertyGet_Finish_getting_property,
          propertyName.c_str());
    if (length < 1) {
        MLOGW(LogFuncId::NRVC, LogId::AndroidInit_propertyGet_property_get_returned_strange_length,
              length);
    }

    propertyValue = value;

    MLOGI(LogFuncId::NRVC, LogId::AndroidInit_propertyGet_Setting_property,
          std::string("'" + propertyName + "', value '" + propertyValue + "'").c_str());

    return length > 0;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
