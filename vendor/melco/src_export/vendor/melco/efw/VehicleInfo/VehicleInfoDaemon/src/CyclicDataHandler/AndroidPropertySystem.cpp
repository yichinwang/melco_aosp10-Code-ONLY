/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this class has system calls inside that
// cannot be checked by unit-test.

#include "AndroidPropertySystem.h"
#include <cutils/properties.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

int AndroidPropertySystem::propertyGet(const std::string& name, std::string& value) const
{
    char tmpValue[PROPERTY_VALUE_MAX] = {'\0'};
    int returnCode = property_get(name.c_str(), tmpValue, nullptr);
    value = tmpValue;
    return returnCode;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
