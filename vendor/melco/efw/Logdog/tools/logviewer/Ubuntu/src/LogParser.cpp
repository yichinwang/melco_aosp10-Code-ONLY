#include "LogParser.h"

#include <algorithm>
#include <map>

enum class LogParser::LogFileVersion
{
    UNKNOWN,
    CYCLIC301,
    CYCLIC401
};

LogParser::LogParser(const char *buffer, size_t size)
    : mBegin(buffer)
    , mEnd(buffer + size)
    , mLogsBegin(nullptr)
    , mLogsEnd(nullptr)
    , mVersion(LogFileVersion::UNKNOWN)
{
}

bool LogParser::parse(std::vector<LogData> &logs, std::string &errorMsg)
{
    CyclicLogFileHeader header;
    if (!parseHeader(header)) {
        errorMsg = mErrorMsg;
        return false;
    }

    LogData log;

    mLogsBegin = mBegin + sizeof(CyclicLogFileHeader);
    mLogsEnd = mBegin + header.writeAddr[header.writeIndex];
    while (parseLog(log)) {
        logs.push_back(std::move(log));
    }

    if (header.tailAddr != 0) {
        mLogsBegin = mBegin + header.writeAddr[header.writeIndex];
        mLogsEnd = mBegin + header.tailAddr;

        while (parseLog(log)) {
            logs.push_back(std::move(log));
        }
    }

    std::reverse(logs.begin(), logs.end());
    return true;
}

bool LogParser::parseHeader(CyclicLogFileHeader& header)
{
    static const std::map<std::string, LogFileVersion> versions = {
        {"CYCLICLOG301", LogFileVersion::CYCLIC301},
        {"CYCLICLOG401", LogFileVersion::CYCLIC401}
    };

    if (size_t(mEnd - mBegin) < sizeof(CyclicLogFileHeader)) {
        mErrorMsg = "Buffer size is smaller than CyclicLogFileHeader.";
        return false;
    }

    header = *(CyclicLogFileHeader *) mBegin;
    std::string versionStr(header.version, sizeof(header.version));
    auto it = versions.find(versionStr);
    if (it == versions.end()) {
        mErrorMsg = "Unsupported version: " + versionStr;
        return false;
    }

    mVersion = it->second;
    return true;
}

bool LogParser::parseLog(LogData &log)
{
    if (mVersion == LogFileVersion::CYCLIC301) {
        if (auto footer = parseLogRecord<Cyclic301LogRecordFooter>(log.params)) {
            log.ticks = footer->ticks;
            log.id = footer->id;
            return true;
        }
    } else if (mVersion == LogFileVersion::CYCLIC401) {
        if (auto footer = parseLogRecord<Cyclic401LogRecordFooter>(log.params)) {
            log.ticks = footer->ticks;
            log.id = footer->id;
            log.level = LogLevel(footer->level);
            return true;
        }
    }

    return false;
}


template <typename LogRecordFooterType>
LogRecordFooterType *LogParser::parseLogRecord(std::vector<char> &data)
{
    const char *footerBegin = mLogsEnd - sizeof(LogRecordFooterType);
    if (footerBegin < mLogsBegin) {
        return nullptr;
    }

    auto footer = (LogRecordFooterType *) footerBegin;
    if (footer->size > 0) {
        const char *recordBegin = mLogsEnd - footer->size;
        if (recordBegin < mLogsBegin) {
            return nullptr;
        }

        data.assign(recordBegin, footerBegin);
        mLogsEnd -= footer->size;
    }
    return footer;
}
