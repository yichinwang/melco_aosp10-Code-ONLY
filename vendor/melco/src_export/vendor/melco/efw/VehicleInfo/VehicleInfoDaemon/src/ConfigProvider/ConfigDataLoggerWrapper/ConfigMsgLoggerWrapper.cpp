/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
// LCOV_EXCL_START
// Esclude class from the unit test coverage because it containes the template methods that is hard
// to test

#include "ConfigMsgLoggerWrapper.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

ConfigMsgLoggerWrapper::ConfigMsgLoggerWrapper()
    : mIsLogEnabled{true}
{
}

void ConfigMsgLoggerWrapper::setLogEnabled(bool logEnabled) { mIsLogEnabled = logEnabled; }

// LCOV_EXCL_STOP
}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
