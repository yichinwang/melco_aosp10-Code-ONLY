/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Log.h"
#include "LogChecker.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {
namespace impl {

using earlyhmi::test::getLogChecker;

class LogMessageImpl {
};

LogMessage::LogMessage(unsigned int /*functionId*/, unsigned int logId)
{
    std::string message = "Log:" + std::to_string(logId) + "\n";
    getLogChecker().add(message);
}

LogMessage::~LogMessage() {}
void LogMessage::log(LogLevel) {}
void LogMessage::putArgument(int64_t value) { (void)value; }
void LogMessage::putArgument(uint64_t value) { (void)value; }
void LogMessage::putArgument(int value) { (void)value; }
void LogMessage::putArgument(unsigned int value) { (void)value; }
void LogMessage::putArgument(short value) { (void)value; }
void LogMessage::putArgument(unsigned short value) { (void)value; }
void LogMessage::putArgument(char value) { (void)value; }
void LogMessage::putArgument(unsigned char value) { (void)value; }
void LogMessage::putArgument(const char* value) { (void)value; }
void LogMessage::putArgument(const std::string& value) { (void)value; }
void LogMessage::putArgument(double value) { (void)value; }
void LogMessage::putArgument(float value) { (void)value; }
void LogMessage::putArgument(bool value) { (void)value; }
void LogMessage::putArgument(void* value) { (void)value; }

}  // namespace impl
}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
