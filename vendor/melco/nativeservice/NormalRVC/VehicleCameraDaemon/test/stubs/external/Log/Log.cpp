/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log.h"
#include <chrono>
#include <functional>
#include <iostream>
#include <string>
#include <thread>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

static LogMessageFormats s_descriptions{};

std::mutex logMutex;

void InitializeFunctionID(FunctionID functionID, const LogMessageFormats& descriptions)
{
    if (functionID == FunctionID::normalrvc_daemon && s_descriptions.empty())
        s_descriptions.insert(descriptions.begin(), descriptions.end());
}
void TerminateFunctionID(FunctionID functionID)
{
    if (functionID == FunctionID::normalrvc_daemon)
        s_descriptions.clear();
}

std::string getLogText(uint32_t logID)
{
    static std::chrono::time_point<std::chrono::steady_clock> sStartTP =
        std::chrono::steady_clock::now();

    if (s_descriptions.empty())
        return "[logs not initialized]";
    auto search = s_descriptions.find({logID, ""});
    if (search != s_descriptions.end()) {
        std::string msg(std::to_string(std::chrono::duration_cast<std::chrono::milliseconds>(
                                           std::chrono::steady_clock::now() - sStartTP)
                                           .count()) +
                        "ms, " +
                        std::to_string(std::hash<std::thread::id>{}(std::this_thread::get_id())) +
                        ", " + search->getMsgText());
        return msg;
    }
    return "[log text not found]";
}
static bool sIsLogsEnabled{false};
void enableLogs(bool enable) { sIsLogsEnabled = enable; }
bool isLogsEnabled() { return sIsLogsEnabled; }

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
