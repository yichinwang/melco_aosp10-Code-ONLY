/**
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogdogExLoggerSnapshotLogSender.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdogexloggerd {

LogdogExLoggerSnapshotLogSender::LogdogExLoggerSnapshotLogSender(int port, ILogdogExLoggerStateCallback& callback)
    : LogdogExLoggerSender(port, *this, callback)
{
}

LogdogExLoggerSnapshotLogSender::~LogdogExLoggerSnapshotLogSender()
{
}

} // namespace logdogexloggerd
} // namespace ahu
} // namespace mitsubishielectric
