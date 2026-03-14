/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "impl/LogMessage.h"

#if defined(HOST)
#include "impl/LogMessageHostImpl.h"
#elif defined(USE_LOGDOG)
#include "impl/LogMessageLogdogImpl.h"
#else
#include "impl/LogMessageLogcatImpl.h"
#endif

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {
namespace impl {

LogMessage::LogMessage(uint32_t functionID, uint32_t logID)
    : m_impl(new (std::nothrow) LogMessageImpl(functionID, logID))
{
}
LogMessage::~LogMessage() {}
void LogMessage::putArgument(int64_t value) { m_impl->putArgument(value); }
void LogMessage::putArgument(uint64_t value) { m_impl->putArgument(value); }
void LogMessage::putArgument(int value) { m_impl->putArgument(value); }
void LogMessage::putArgument(unsigned int value) { m_impl->putArgument(value); }
void LogMessage::putArgument(short value) { m_impl->putArgument(value); }
void LogMessage::putArgument(unsigned short value) { m_impl->putArgument(value); }
void LogMessage::putArgument(char value) { m_impl->putArgument(value); }
void LogMessage::putArgument(signed char value) { m_impl->putArgument(value); }
void LogMessage::putArgument(unsigned char value) { m_impl->putArgument(value); }
void LogMessage::putArgument(const char* value) { putArgument(std::string(value ? value : "")); }
void LogMessage::putArgument(const std::string& value) { m_impl->putArgument(value); }
void LogMessage::putArgument(double value) { m_impl->putArgument(value); }
void LogMessage::putArgument(float value) { m_impl->putArgument(value); }
void LogMessage::putArgument(bool value) { m_impl->putArgument(value); }
void LogMessage::putArgument(void* value)
{
    m_impl->putArgument(reinterpret_cast<uint64_t>(value));
}
void LogMessage::log(LogLevel level) { m_impl->log(level); }
void LogMessage::addFormats(uint32_t functionID, const LogMessageFormats& formats)
{
    LogMessageImpl::addFormats(functionID, formats);
}
void LogMessage::dumpToCsvConfig(uint32_t functionID, std::ostream& os)
{
    LogMessageImpl::dumpToCsvConfig(functionID, os);
}

}  // namespace impl
}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
