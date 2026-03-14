/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogd"

#include <android-base/file.h>
#include <stdio.h>
#include <unistd.h>
#include <time.h>
#include <errno.h>
#include <list>
#include <string>
#include <fstream>
#include <inttypes.h>
#include <stdint.h>

#include "common/CommandUtil.h"
#include "LogcatManager.h"
#include "logdogd.h"

#include <log/log.h>

namespace mitsubishielectric {
namespace ahu {
namespace logdogdaemon {

LogcatManager* LogcatManager::m_instance = nullptr;


struct LogcatInfo logcatInfoData[LDD_LOGCAT_LOG_TYPE_MAX] = {
    { LDD_LOGCAT_LOG_TYPE_MAIN, "default", "logcat_default", "txt"},
    { LDD_LOGCAT_LOG_TYPE_RADIO, "radio", "logcat_radio", "txt"},
    { LDD_LOGCAT_LOG_TYPE_EVENTS, "events", "logcat_events", "txt"},
    { LDD_LOGCAT_LOG_TYPE_CRASH, "crash", "logcat_crash", "txt"}
};

/**
 * Constructor
 */
LogcatManager::LogcatManager()
{
    m_printBuff.resize(5 * 1024);
    m_binaryBuff.resize(4 * 1024);

    std::ifstream ftags(LOGCAT_EVENT_TAG_MAP_FILE);
    if (ftags.is_open()) {
        std::string line;
        while (std::getline(ftags, line)) {
            size_t s1 = line.find(' ');
            if (s1 != std::string::npos) {
                std::string tagName;
                std::string tagId = line.substr(0, s1);
                size_t s2 = line.find(' ', s1 + 1);
                if (s2 != std::string::npos) {
                    tagName = line.substr(s1 + 1, s2 - s1 - 1);
                }
                else {
                    tagName = line.substr(s1 + 1);
                }
                uint32_t itag;
                if (!tagName.empty() && sscanf(tagId.c_str(), "%" SCNu32, &itag)) {
                    m_logcatTags[itag] = tagName;
                }
            }
        }
    }
    else {
        LDD_WARN_LOG("[%s(%d)] Open file event-log-tags failed", __FUNCTION__, __LINE__);
    }
}

/**
 * Destructor
 */
LogcatManager::~LogcatManager()
{
}

/**
 * Getting instance.
 * @return LogcatManager object
 */
LogcatManager& LogcatManager::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new LogcatManager();
    }

    return *m_instance;
}

void LogcatManager::setRingBufferSize()
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    for (size_t i = 0 ; i < LDD_LOGCAT_LOG_TYPE_MAX ; i++)
    {
        int fileSize = ConfigFileManager::getInstance().getLogdogConfig()->getLogcatLogFileSize(logcatInfoData[i].type);
        LDD_INFO_LOG("[%s(%d)] Backup Logcat log size[%s:%dK].", __FUNCTION__, __LINE__, logcatInfoData[i].logBuffer.c_str(), fileSize);

        std::list<std::string> buffers;
        if (logcatInfoData[i].logBuffer == "default") {
            buffers.push_back("main");
            buffers.push_back("system");
            buffers.push_back("crash");
        } else {
            buffers.push_back(logcatInfoData[i].logBuffer);
        }

        for (const auto &buffer : buffers) {
            struct logger_list* logger_list = android_logger_list_alloc(ANDROID_LOG_RDONLY, 0, 0);
            if (logger_list) {
                struct logger* logger = android_logger_open(logger_list, android_name_to_log_id(buffer.c_str()));
                if (logger) {
                    if (android_logger_set_log_size(logger, fileSize * 1024)) {
                        LDD_ERROR_LOG("android_logger_set_log_size() failed");
                    }
                }
                else {
                    LDD_ERROR_LOG("android_logger_open('%s') failed", buffer.c_str());
                }
                android_logger_list_close(logger_list);
            }
            else {
                LDD_ERROR_LOG("android_logger_list_alloc() failed");
            }
        }
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

void LogcatManager::collectFile(std::string dirPath)
{
    LDD_DEBUG_LOG("[%s(%d)] start.", __FUNCTION__, __LINE__);

    char pathname[LDD_LOGCAT_COMMAND_SIZE];
    for (size_t i = 0 ; i < LDD_LOGCAT_LOG_TYPE_MAX ; i++)
    {
        LDD_INFO_LOG("[%s(%d)] Backup Logcat START[%s].", __FUNCTION__, __LINE__, logcatInfoData[i].fileName.c_str());

        std::list<std::string> buffers;
        if (logcatInfoData[i].logBuffer == "default") {
            buffers.push_back("main");
            buffers.push_back("system");
            buffers.push_back("crash");
        } else {
            buffers.push_back(logcatInfoData[i].logBuffer);
        }

        struct logger_list* logger_list = android_logger_list_alloc(ANDROID_LOG_RDONLY | ANDROID_LOG_NONBLOCK, 0, 0);
        if (logger_list) {
            std::list<struct logger*> loggers;
            for (const auto &buffer : buffers) {
                struct logger* logger = android_logger_open(logger_list, android_name_to_log_id(buffer.c_str()));
                if (!logger) {
                    LDD_ERROR_LOG("android_logger_open('%s') failed", buffer.c_str());
                }
                loggers.push_back(logger);
            }
            if (!loggers.empty()) {
                snprintf(pathname, sizeof(pathname),
                         "%s/%s.%s",
                         dirPath.c_str(),
                         logcatInfoData[i].fileName.c_str(),
                         logcatInfoData[i].extension.c_str());
                int fd = open(pathname, O_WRONLY | O_APPEND | O_CREAT, S_IRUSR | S_IWUSR);
                if (fd >= 0) {
                    for (;fd >= 0;) {
                        int ret = android_logger_list_read(logger_list, &m_logMsg);
                        if (!ret) {
                            LDD_ERROR_LOG("android_logger_list_read: unexpected EOF!");
                            break;
                        }

                        if (ret < 0) {
                            if (ret == -EAGAIN) {
                                // ok - no more messages
                                break;
                            }
                            if (ret == -EIO) {
                                LDD_ERROR_LOG("android_logger_list_read: unexpected EOF!");
                                break;
                            }
                            if (ret == -EINVAL) {
                                LDD_ERROR_LOG("android_logger_list_read: unexpected length.");
                                break;
                            }
                            LDD_ERROR_LOG("android_logger_list_read: read failure %d", ret);
                            break;
                        }

                        LogcatEntry entry;
                        if (m_logMsg.id() == LOG_ID_EVENTS ||
                            m_logMsg.id() == LOG_ID_SECURITY ||
                            m_logMsg.id() == LOG_ID_STATS) {
                            if (parseBinaryLogEntry(m_logMsg, entry, m_binaryBuff.data(), m_binaryBuff.size())) {
                                if (!printLogEntry(fd, entry)) {
                                    LDD_WARN_LOG("printLogEntry failed, skip entry");
                                }
                            } else {
                                LDD_WARN_LOG("parseBinaryLogEntry failed, skip entry");
                            }
                        }
                        else {
                            if (parseLogEntry(m_logMsg, entry)) {
                                if (!printLogEntry(fd, entry)) {
                                    LDD_WARN_LOG("printLogEntry failed, skip entry");
                                }
                            } else {
                                LDD_WARN_LOG("parseLogEntry failed, skip entry");
                            }
                        }
                    }
                    close(fd);
                }
                else {
                    LDD_ERROR_LOG("failed open (create) log file: %s", pathname);
                }
            }
            else {
                LDD_ERROR_LOG("loggers list empty");
            }
            android_logger_list_close(logger_list);
        }
        else {
            LDD_ERROR_LOG("android_logger_list_alloc() failed");
        }

        std::string filePath = dirPath + "/" + logcatInfoData[i].fileName + "." + logcatInfoData[i].extension;
        struct stat s;
        stat(filePath.c_str(), &s);
        LDD_INFO_LOG("[%s(%d)] Backup Logcat END[%s(size:%d)].", __FUNCTION__, __LINE__, logcatInfoData[i].fileName.c_str(), (int)s.st_size);
    }

    LDD_DEBUG_LOG("[%s(%d)] end.", __FUNCTION__, __LINE__);
}

bool LogcatManager::parseLogEntry(log_msg& log_msg, LogcatEntry& entry)
{
    if (log_msg.entry_v1.len < 3) {
        return false;
    }

    // timestamp
    entry.tsSec = CommandUtil::i32_2time(log_msg.entry_v1.sec);
    entry.tsNsec = CommandUtil::i32_2long(log_msg.entry_v1.nsec);

    entry.uid = -1;
    entry.pid = log_msg.entry_v1.pid;
    entry.tid = log_msg.entry_v1.tid;

    int msgStart = -1;
    int msgEnd = -1;
    char* msg = log_msg.entry_v1.msg;

    if (log_msg.entry_v2.hdr_size) {
        if ((log_msg.entry_v2.hdr_size < sizeof(((struct log_msg*)NULL)->entry_v1)) ||
            (log_msg.entry_v2.hdr_size > sizeof(((struct log_msg*)NULL)->entry))) {
            return false;
        }
        msg = reinterpret_cast<char*>(&log_msg.buf[log_msg.entry_v2.hdr_size]);
        if (log_msg.entry_v2.hdr_size >= sizeof(struct logger_entry_v4)) {
            entry.uid = log_msg.entry_v4.uid;
        }
    }

    for (int i = 1; i < log_msg.entry_v1.len; ++i) {
        if (msg[i] == '\0') {
            if (msgStart == -1) {
                msgStart = i + 1;
            } else {
                msgEnd = i;
                break;
            }
        }
    }

    if (msgStart == -1) {
        for (int i = 1; i < log_msg.entry_v1.len; ++i) {
            if ((msg[i] <= ' ') || (msg[i] == ':') || (msg[i] >= 0x7f)) {
                msg[i] = '\0';
                msgStart = i + 1;
                break;
            }
        }
        if (msgStart == -1) {
            msgStart = log_msg.entry_v1.len - 1;
        }
    }
    if (msgEnd == -1) {
        unsigned int end = log_msg.entry_v1.len - 1;
        msgEnd = end;
        msg[end] = '\0';
    }

    entry.prio = static_cast<android_LogPriority>(msg[0]);
    entry.tag = msg + 1;
    entry.tagLen = msgStart - 1;
    entry.msg = msg + (msgStart >= 0 ? msgStart : 0);
    entry.msgLen = (msgEnd < msgStart) ? 0 : (msgEnd - msgStart);

    return true;
}

namespace
{

inline uint32_t get4le(const uint8_t* in)
{
    return in[0] | (in[1] << 8) | (in[2] << 16) | (in[3] << 24);
}

inline uint64_t get8le(const uint8_t* in)
{
  uint32_t low = in[0] | (in[1] << 8) | (in[2] << 16) | (in[3] << 24);
  uint32_t high = in[4] | (in[5] << 8) | (in[6] << 16) | (in[7] << 24);
  return ((uint64_t)high << 32) | (uint64_t)low;
}

}

bool LogcatManager::parseBinaryLogEvent(const uint8_t* &data, size_t &dataSize, char* &buff, size_t &buffSize)
{
    if (dataSize < 1) {
        return false;
    }
    uint8_t type = *data++;
    dataSize -= 1;
    int shift;

    switch (type) {
    case 0: // int
    {
        if (dataSize < 4) {
            return false;
        }
        int32_t val = get4le(data);
        data += 4;
        dataSize -= 4;

        shift = snprintf(buff, buffSize, "%" PRId32, val);
        if (shift >= 0 && shift < buffSize) {
            buff += shift;
            buffSize -= shift;
        }
    }
    break;

    case 1: // long (java)
    {
        if (dataSize < 8) {
            return false;
        }
        int64_t val = get8le(data);
        data += 8;
        dataSize -= 8;

        shift = snprintf(buff, buffSize, "%" PRId64, val);
        if (shift >= 0 && shift < buffSize) {
            buff += shift;
            buffSize -= shift;
        }
    }
    break;

    case 4: // float
    {
        if (dataSize < 4) {
            return false;
        }
        int32_t ival = get4le(data);
        float val = *(float *)&ival;
        data += 4;
        dataSize -= 4;

        shift = snprintf(buff, buffSize, "%f", val);
        if (shift >= 0 && shift < buffSize) {
            buff += shift;
            buffSize -= shift;
        }
    }
    break;

    case 2: // string utf-8
    {
        if (dataSize < 4) {
            return false;
        }
        uint32_t strLen = get4le(data);
        data += 4;
        dataSize -= 4;

        if (dataSize < strLen) {
            strLen = dataSize;
        }

        if (strLen < buffSize) {
            memcpy(buff, data, strLen);
            buff += strLen;
            buffSize -= strLen;
        }
        else if (buffSize > 0) {
            memcpy(buff, data, buffSize);
            buff += buffSize;
            buffSize -= buffSize;
        }
        data += strLen;
        dataSize -= strLen;
    }
    break;

    case 3: // list
    {
        if (dataSize < 1) {
            return false;
        }
        uint8_t count = *data++;
        dataSize -= 1;

        if (buffSize < 1) {
            return true;
        }
        *buff++ = '[';
        buffSize -= 1;

        for (uint8_t i = 0; i < count; ++i) {
            if (!parseBinaryLogEvent(data, dataSize, buff, buffSize)) {
                return false;
            }
            if (i < (count - 1)) {
                if (buffSize < 1) {
                    return true;
                }
                *buff++ = ',';
                buffSize -= 1;
            }
        }

        if (buffSize < 1) {
            return true;
        }
        *buff++ = ']';
        buffSize -= 1;
    }
    break;

    default:
        // unknown event type
        return false;
    }
    return true;
}

bool LogcatManager::parseBinaryLogEntry(log_msg& log_msg, LogcatEntry& entry, char* buff, size_t buffSize)
{
    if (buff == nullptr || buffSize == 0) {
        return false;
    }

    if (log_msg.entry_v1.len < 4) {
        return false;
    }

    // timestamp
    entry.tsSec = CommandUtil::i32_2time(log_msg.entry_v1.sec);
    entry.tsNsec = CommandUtil::i32_2long(log_msg.entry_v1.nsec);

    entry.uid = -1;
    entry.pid = log_msg.entry_v1.pid;
    entry.tid = log_msg.entry_v1.tid;

    entry.prio = ANDROID_LOG_INFO;
    const uint8_t* data = (const uint8_t*)log_msg.entry_v1.msg;
    size_t dataSize = log_msg.entry_v1.len;
    int shift;

    if (log_msg.entry_v2.hdr_size) {
        if ((log_msg.entry_v2.hdr_size < sizeof(((struct log_msg*)NULL)->entry_v1)) ||
            (log_msg.entry_v2.hdr_size > sizeof(((struct log_msg*)NULL)->entry))) {
            return false;
        }
        data = reinterpret_cast<const uint8_t*>(&log_msg.buf[log_msg.entry_v2.hdr_size]);
        if (log_msg.entry_v2.hdr_size >= sizeof(struct logger_entry_v3)) {
            if (log_msg.entry_v3.lid == LOG_ID_SECURITY) {
                entry.prio = ANDROID_LOG_WARN;
            }
        }
        if (log_msg.entry_v2.hdr_size >= sizeof(struct logger_entry_v4)) {
            entry.uid = log_msg.entry_v4.uid;
        }
    }
    if (dataSize < 4) {
        return false;
    }
    uint32_t itag = get4le(data);
    data += 4;
    dataSize -= 4;

    // tag
    entry.tag = nullptr;
    entry.tagLen = 0;
    auto it = m_logcatTags.find(itag);
    if (it != m_logcatTags.end()) {
        std::string& tag = it->second;
        entry.tag = (char *)tag.data();
        entry.tagLen = tag.size();
    }
    if (entry.tag == nullptr) {
        shift = snprintf(buff, buffSize, "[%" PRIu32 "]", itag);
        if (shift >= buffSize) {
            shift = buffSize - 1;
        }
        entry.tag = buff;
        entry.tagLen = shift;
        buff += shift + 1;
        buffSize = ((shift + 1) > buffSize) ? 0 : buffSize - (shift + 1);
    }

    // msg
    size_t buffLen = buffSize;
    entry.msg = buff;
    entry.msgLen = 0;

    bool r = parseBinaryLogEvent(data, dataSize, buff, buffSize);
    if (r) {
        *buff = '\0';
        entry.msgLen = (buffSize >= buffLen) ? 0 : buffLen - buffSize;
    }
    return r;
}

bool LogcatManager::printLogEntry(int fd, LogcatEntry& entry)
{
    if (fd < 0) {
        return false;
    }

    char prio = '?';
    switch (entry.prio) {
    case ANDROID_LOG_VERBOSE:
        prio = 'V';
        break;
    case ANDROID_LOG_DEBUG:
        prio = 'D';
        break;
    case ANDROID_LOG_INFO:
        prio = 'I';
        break;
    case ANDROID_LOG_WARN:
        prio = 'W';
        break;
    case ANDROID_LOG_ERROR:
        prio = 'E';
        break;
    case ANDROID_LOG_FATAL:
        prio = 'F';
        break;
    case ANDROID_LOG_SILENT:
        prio = 'S';
        break;
    default:
        break;
    }

    char* buff = m_printBuff.data();
    size_t buffLen = 0;

    char* cur = buff;
    size_t curSize = m_printBuff.size();
    int shift;

    // timestamp
    struct tm tmBuf = {};
    const struct tm* ptm = localtime_r(&entry.tsSec, &tmBuf);
    if (ptm == nullptr) {
        ptm = &tmBuf;
    }
    shift = strftime(cur, curSize, "%Y-%m-%d %H:%M:%S", ptm);
    cur += shift;
    curSize = (shift >= curSize) ? 0 : curSize - shift;
    if (buffLen > (SIZE_MAX - shift)) {
        return false;
    }
    buffLen += shift;

    shift = snprintf(cur, curSize, ".%03ld", entry.tsNsec / 1000000);
    if (shift > 0) {
        if (shift >= curSize) {
            shift = curSize - 1;
        }
        cur += shift;
        curSize -= shift;
        if (buffLen > (SIZE_MAX - shift)) {
            return false;
        }
        buffLen += shift;
    }

    if (entry.msg) {
        while (entry.msgLen && entry.msg[entry.msgLen - 1] == '\n') {
            entry.msg[entry.msgLen - 1] = '\0';
            --entry.msgLen;
        }
    }

    const char* tag = entry.tag ? entry.tag : "";
    int tagLen = entry.tag ? entry.tagLen : 0;
    const char* msg = entry.msg ? entry.msg : "";
    int msgLen = entry.msg ? entry.msgLen : 0;

    shift = snprintf(cur, curSize, " %5d %5d %c %-8.*s: %*s\n", entry.pid, entry.tid, prio, tagLen, tag, msgLen, msg);
    if (shift > 0) {
        if (shift >= curSize) {
            shift = curSize - 1;
        }
        cur += shift;
        curSize -= shift;
        if (buffLen > (SIZE_MAX - shift)) {
            return false;
        }
        buffLen = (buffLen > (SIZE_MAX - shift)) ? 0 : buffLen + shift;
    }

    if (buffLen == 0) {
        return false;
    }

    int res = TEMP_FAILURE_RETRY(write(fd, buff, buffLen));
    if (res < 0) {
        return false;
    }

    return true;
}

}
}
}
