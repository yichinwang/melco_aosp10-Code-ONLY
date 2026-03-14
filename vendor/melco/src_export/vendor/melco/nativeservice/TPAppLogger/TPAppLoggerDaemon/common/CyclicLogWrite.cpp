/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "tpapploggerd"

#include "CyclicLogWrite.h"

namespace mitsubishielectric {
namespace ahu {
namespace tpapploggerd {

void CyclicLogWrite::start()
{
    LogdogCyclic::getInstance(TPAPP_LOGGER_FUNCTION_ID).initialize();
}

void CyclicLogWrite::stop()
{
    LogdogCyclic::getInstance(TPAPP_LOGGER_FUNCTION_ID).terminate();
}

void CyclicLogWrite::LogOut(
        const int id,
        const int level)
{
    LogdogCyclic::getInstance(TPAPP_LOGGER_FUNCTION_ID).write(
        LogdogCyclicData(id).make(), level);
}

void CyclicLogWrite::LogOut(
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
    LogdogCyclic::getInstance(TPAPP_LOGGER_FUNCTION_ID).write(data, level);
}

void CyclicLogWrite::LogOut(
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
    LogdogCyclic::getInstance(TPAPP_LOGGER_FUNCTION_ID).write(data, level);
}

void CyclicLogWrite::LogOut(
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
    LogdogCyclic::getInstance(TPAPP_LOGGER_FUNCTION_ID).write(data, level);
}

} // namespace tpapploggerd
} // namespace ahu
} // namespace mitsubishielectric
