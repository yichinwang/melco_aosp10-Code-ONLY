/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LoggingConfig.h"

#include "ISystemPropertyBool.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

const std::string loggingEnabledProperty{"persist.vendor.epmd.allow_debug_logging"};
constexpr int8_t defaultValue{0};

LoggingConfig::LoggingConfig(ISystemPropertyBool& systemPropertyBool)
    : mSystemPropertyBool(systemPropertyBool)
{
}

void LoggingConfig::updateLoggingStatus()
{
    mLoggingEnabled = mSystemPropertyBool.getSystemProperty(loggingEnabledProperty, defaultValue);
}

bool LoggingConfig::isLoggingEnabled() const { return mLoggingEnabled; }

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
