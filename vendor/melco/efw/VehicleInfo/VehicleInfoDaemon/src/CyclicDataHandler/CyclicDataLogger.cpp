/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CyclicDataLogger.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

CyclicDataLogger::CyclicDataLogger(const std::vector<std::shared_ptr<ICyclicDataLogger>>& loggers)
    : mLoggers{loggers}
{
}

void CyclicDataLogger::logData(const std::vector<uint8_t>& data)
{
    for (auto& logger : mLoggers) {
        logger->logData(data);
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
