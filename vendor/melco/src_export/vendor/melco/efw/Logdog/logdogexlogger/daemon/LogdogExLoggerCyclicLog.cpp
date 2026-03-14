/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogdogExLoggerCyclicLog.h"

#define LOG_CLASSNAME "CyclicLog"

namespace mitsubishielectric {
namespace ahu {
namespace logdogexloggerd {

void LogdogExLoggerCyclicLog::start()
{
    LogdogCyclic::getInstance(LOGDOG_EXLOGGER_FUNCTION_ID).initialize();
}

void LogdogExLoggerCyclicLog::stop()
{
    LogdogCyclic::getInstance(LOGDOG_EXLOGGER_FUNCTION_ID).terminate();
}

void LogdogExLoggerCyclicLog::LogOut(
        const int id,
        const int level)
{
    LogdogCyclic::getInstance(LOGDOG_EXLOGGER_FUNCTION_ID).write(
        LogdogCyclicData(id).make(), level);
}

void LogdogExLoggerCyclicLog::LogOut(
        const int id,
        const std::vector<int>& paramInt,
        const int level)
{
    LogdogCyclicData data(id);

    for (size_t i = 0; i < paramInt.size(); i++)
    {
        data.put(paramInt[i]);
    }
    data.make();
    LogdogCyclic::getInstance(LOGDOG_EXLOGGER_FUNCTION_ID).write(data, level);
}

void LogdogExLoggerCyclicLog::LogOut(
        const int id,
        const std::vector<std::string>& paramStr,
        const std::vector<int>& size,
        const int level)
{
    LogdogCyclicData data(id);

    for (size_t i = 0; i < paramStr.size(); i++)
    {
        data.put(size[i], paramStr[i]);
    }
    data.make();
    LogdogCyclic::getInstance(LOGDOG_EXLOGGER_FUNCTION_ID).write(data, level);
}

void LogdogExLoggerCyclicLog::LogOut(
        const int id,
        const std::vector<int>& paramInt,
        const std::vector<std::string>& paramStr,
        const std::vector<int>& size,
        const int level)
{
    LogdogCyclicData data(id);

    for (size_t i = 0; i < paramInt.size(); i++)
    {
        data.put(paramInt[i]);
    }
    for (size_t i = 0; i < paramStr.size(); i++)
    {
        data.put(size[i], paramStr[i]);
    }
    data.make();
    LogdogCyclic::getInstance(LOGDOG_EXLOGGER_FUNCTION_ID).write(data, level);
}

} // namespace logdogexloggerd
} // namespace ahu
} // namespace mitsubishielectric
