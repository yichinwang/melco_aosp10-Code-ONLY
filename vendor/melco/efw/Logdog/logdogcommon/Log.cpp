/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log.h"
#if defined(HOST)
#include <cstdio>
#else
#if defined(USE_LOGDOG)
#include "LogdogCyclic.h"
#include "LogdogSerial.h"
#else
#include <log/log.h>
#endif
#endif

#include <string>

#include "Macros.h"
#include "impl/LogMessage.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

void InitializeFunctionID(FunctionID functionID, const LogMessageFormats& messages)
{
#if defined(USE_LOGDOG) && !defined(HOST)
    ::mitsubishielectric::ahu::logdoglib::FixedLogdogCyclic::getInstance(functionID).initialize();
#else
    _UNUSED(functionID);
#endif

    impl::LogMessage::addFormats(functionID, messages);
}

void TerminateFunctionID(FunctionID functionID)
{
#if defined(USE_LOGDOG) && !defined(HOST)
    ::mitsubishielectric::ahu::logdoglib::FixedLogdogCyclic::getInstance(functionID).terminate();
#else
    _UNUSED(functionID);
#endif
}

void DumpToCsvConfig(FunctionID functionID, std::ostream& os)
{
    impl::LogMessage::dumpToCsvConfig(functionID, os);
}

std::string host_format(const char* tag, const char* format)
{
    std::string f;
    if (tag) {
        f.append(tag);
    }
    f.append(": ");
    if (format) {
        f.append(format);
    }
    return f;
}

void MLOGV_SERIAL(const char* tag, const char* format, ...)
{
    va_list args;
    va_start(args, format);
#if defined(HOST)
    vprintf(host_format(tag, format).c_str(), args);
#else
#if defined(USE_LOGDOG)
    ::mitsubishielectric::ahu::logdoglib::__android_logdog_vprint(
        ::mitsubishielectric::ahu::logdoglib::ANDROID_LOGDOG_VERBOSE, tag, format, args);
#else
#if LOG_NDEBUG
    _UNUSED(tag);
    _UNUSED(format);
#else
    __android_log_vprint(ANDROID_LOG_VERBOSE, tag, format, args);
#endif
#endif
#endif
    va_end(args);
}

void MLOGD_SERIAL(const char* tag, const char* format, ...)
{
    va_list args;
    va_start(args, format);
#if defined(HOST)
    vprintf(host_format(tag, format).c_str(), args);
#else
#if defined(USE_LOGDOG)
    ::mitsubishielectric::ahu::logdoglib::__android_logdog_vprint(
        ::mitsubishielectric::ahu::logdoglib::ANDROID_LOGDOG_DEBUG, tag, format, args);
#else
    __android_log_vprint(ANDROID_LOG_DEBUG, tag, format, args);
#endif
#endif
    va_end(args);
}

void MLOGI_SERIAL(const char* tag, const char* format, ...)
{
    va_list args;
    va_start(args, format);
#if defined(HOST)
    vprintf(host_format(tag, format).c_str(), args);
#else
#if defined(USE_LOGDOG)
    ::mitsubishielectric::ahu::logdoglib::__android_logdog_vprint(
        ::mitsubishielectric::ahu::logdoglib::ANDROID_LOGDOG_INFO, tag, format, args);
#else
    __android_log_vprint(ANDROID_LOG_INFO, tag, format, args);
#endif
#endif
    va_end(args);
}

void MLOGW_SERIAL(const char* tag, const char* format, ...)
{
    va_list args;
    va_start(args, format);
#if defined(HOST)
    vprintf(host_format(tag, format).c_str(), args);
#else
#if defined(USE_LOGDOG)
    ::mitsubishielectric::ahu::logdoglib::__android_logdog_vprint(
        ::mitsubishielectric::ahu::logdoglib::ANDROID_LOGDOG_WARN, tag, format, args);
#else
    __android_log_vprint(ANDROID_LOG_WARN, tag, format, args);
#endif
#endif
    va_end(args);
}

void MLOGE_SERIAL(const char* tag, const char* format, ...)
{
    va_list args;
    va_start(args, format);
#if defined(HOST)
    vprintf(host_format(tag, format).c_str(), args);
#else
#if defined(USE_LOGDOG)
    ::mitsubishielectric::ahu::logdoglib::__android_logdog_vprint(
        ::mitsubishielectric::ahu::logdoglib::ANDROID_LOGDOG_ERROR, tag, format, args);
#else
    __android_log_vprint(ANDROID_LOG_ERROR, tag, format, args);
#endif
#endif
    va_end(args);
}

void MLOGF_SERIAL(const char* tag, const char* format, ...)
{
    va_list args;
    va_start(args, format);
#if defined(HOST)
    vprintf(host_format(tag, format).c_str(), args);
#else
#if defined(USE_LOGDOG)
    ::mitsubishielectric::ahu::logdoglib::__android_logdog_vprint(
        ::mitsubishielectric::ahu::logdoglib::ANDROID_LOGDOG_FATAL, tag, format, args);
#else
    __android_log_vprint(ANDROID_LOG_FATAL, tag, format, args);
#endif
#endif
    va_end(args);
}

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
