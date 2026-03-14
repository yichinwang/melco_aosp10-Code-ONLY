/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemPropertyBool.h"

#include <cutils/properties.h>

// LCOV_EXCL_START
// This is excluded from a unit test coverage report because this unit uses functions
// and methods that cannot be mocked and tested.

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

bool SystemPropertyBool::getSystemProperty(const std::string& key, int8_t defaultValue) const
{
    return static_cast<bool>(property_get_bool(key.c_str(), defaultValue));
};

int SystemPropertyBool::setSystemProperty(const std::string& key, bool enable)
{
    return property_set(key.c_str(), enable ? "1" : "0");
};

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

// LCOV_EXCL_STOP
