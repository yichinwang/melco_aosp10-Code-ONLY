/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogdogGeneralConfig.h"
#include "LogdogConfig.h"
#include "LogdogExLoggerCyclicLog.h"
#include "LogdogExLoggerLog.h"

#define LOG_CLASSNAME "LogdogConfig"

namespace mitsubishielectric {
namespace ahu {
namespace logdogexloggerd {

using mitsubishielectric::ahu::logdogconfig::LogdogGeneralConfig;

LogdogConfig::LogdogConfig()
    : m_externalLoggerSerialPort(0)
    , m_externalLoggerSnapshotPort(0)
{
}

LogdogConfig::~LogdogConfig()
{
}

void LogdogConfig::read()
{
    // serial port number
    m_externalLoggerSerialPort = LogdogGeneralConfig::EXTERNAL_LOGGER_SERIAL_PORT;
    LDD_LOGD(LOG_CLASSNAME, "m_externalLoggerSerialPort: %d", m_externalLoggerSerialPort);
    LogdogExLoggerCyclicLog::LogOutI(LOGID_CONFIG_EXTERNAL_SERIAL_PORT, {m_externalLoggerSerialPort});

    // snapshot port number
    m_externalLoggerSnapshotPort = LogdogGeneralConfig::EXTERNAL_LOGGER_SNAPSHOT_PORT;
    LDD_LOGD(LOG_CLASSNAME, "m_externalLoggerSnapshotPort: %d", m_externalLoggerSnapshotPort);
    LogdogExLoggerCyclicLog::LogOutI(LOGID_CONFIG_EXTERNAL_SNAPSHOT_PORT, {m_externalLoggerSnapshotPort});
}

} // namespace logdogexloggerd
} // namespace ahu
} // namespace mitsubishielectric
