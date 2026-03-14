/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#ifdef private
#undef private
#endif
#include "gmock/gmock.h"
#include <gtest/gtest.h>
#define private public

#include "LogdogInternalLog.h"

namespace
{

using mitsubishielectric::ahu::logdogdaemon::LogdogInternalLog;

TEST(LogdogInternalLogTest, logdog_log_print)
{
    std::cerr << "LogdogInternalLogTest_0" << std::endl;
    LogdogInternalLog::set_logdog_enabled(true);
    LogdogInternalLog::logdog_log_print(ANDROID_LOG_DEBUG, "fmt");
    LogdogInternalLog::logdog_log_print(ANDROID_LOG_VERBOSE, "fmt");
    LogdogInternalLog::logdog_log_print(ANDROID_LOG_FATAL, "fmt");
    LogdogInternalLog::logdog_log_print(ANDROID_LOG_ERROR, "fmt");
    LogdogInternalLog::logdog_log_print(ANDROID_LOG_WARN, "fmt");
    LogdogInternalLog::logdog_log_print(ANDROID_LOG_INFO, "fmt");
    LogdogInternalLog::logdog_log_print(ANDROID_LOG_UNKNOWN, "fmt");
}

TEST(LogdogInternalLogTest, is_logdog_log_string)
{
    LogdogInternalLog::is_logdog_log_string();
}

TEST(LogdogInternalLogTest, get_logdog_log_string)
{
    std::string str;
    LogdogInternalLog::get_logdog_log_string(str);
    std::cerr << "LogdogInternalLogTest_1" << std::endl;
}

} // namespace
