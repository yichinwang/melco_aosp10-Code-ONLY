/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogdogConfig.h"
#include "LogdogExLoggerCyclicLog.h"
#include "LogdogExLoggerDaemon.h"
#include "LogdogExLoggerSerialLogReceiver.h"
#include "LogdogExLoggerSnapshotLogReceiver.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogexloggerd {


LogdogExLoggerDaemon::LogdogExLoggerDaemon()
{
}

LogdogExLoggerDaemon::~LogdogExLoggerDaemon()
{
    delete m_serialLogReceiver;
    delete m_snapshotLogReceiver;
}

LogdogExLoggerDaemon* LogdogExLoggerDaemon::getInstance()
{
    static LogdogExLoggerDaemon g_instance;
    return &g_instance;
}

void LogdogExLoggerDaemon::start()
{
    LogdogExLoggerCyclicLog::start();
    LogdogExLoggerCyclicLog::LogOutI(LOGID_DAEMON_START);

    LogdogConfig config;
    config.read();

    m_serialLogReceiver = new (std::nothrow) LogdogExLoggerSerialLogReceiver(
        config.getExternalLoggerSerialPort());
    if (m_serialLogReceiver != nullptr) {
        m_serialLogReceiver->start();
    }

    m_snapshotLogReceiver = new (std::nothrow) LogdogExLoggerSnapshotLogReceiver(
        config.getExternalLoggerSnapshotPort());
    if (m_snapshotLogReceiver != nullptr) {
        m_snapshotLogReceiver->start();
    }
}

void LogdogExLoggerDaemon::stop()
{
    if (m_serialLogReceiver != nullptr) {
        m_serialLogReceiver->stop();
    }
    if (m_snapshotLogReceiver != nullptr) {
        m_snapshotLogReceiver->stop();
    }
}

} // namespace logdogexloggerd
} // namespace ahu
} // namespace mitsubishielectric
