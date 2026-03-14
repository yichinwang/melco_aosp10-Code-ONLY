/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SystemLogReader.h"

#include "IFileDataReader.h"
#include "ISystemLogLogger.h"
#include "ISystemLogParser.h"
#include "ITbonResponseValidator.h"
#include "SystemLogEntry.h"

#include "EpmdLog.h"
#include "Tbon.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

static const std::string SYSTEM_LOG_PATH = "/log/system.log";

SystemLogReader::SystemLogReader(IFileDataReader& fileDataReader,
                                 ITbonResponseValidator& systemLogValidator,
                                 ISystemLogParser& systemLogParser,
                                 ISystemLogLogger& systemLogLogger)
    : mFileDataReader{fileDataReader}
    , mSystemLogValidator{systemLogValidator}
    , mSystemLogParser{systemLogParser}
    , mSystemLogLogger{systemLogLogger}
{
}

void SystemLogReader::readSystemLog(uint32_t systemLogExpectedSize)
{
    mFileDataReader.readData(SYSTEM_LOG_PATH, systemLogExpectedSize);
}

void SystemLogReader::onFileData(const std::vector<uint8_t>& data)
{
    const auto objectsBytes = fromRootObjects(std::cbegin(data), std::cend(data));
    std::vector<SystemLogEntry> systemLogEntries;

    for (const auto& objectBytes : objectsBytes) {
        const auto objectParams = fromByteArray(objectBytes);
        if (mSystemLogValidator.isValid(objectParams)) {
            systemLogEntries.emplace_back(mSystemLogParser.parseLogMessage(objectParams));
        }
        else {
            MLOGW(LogId::SystemLogReader_invalid_object);
        }
    }

    mSystemLogLogger.logEntries(systemLogEntries);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
