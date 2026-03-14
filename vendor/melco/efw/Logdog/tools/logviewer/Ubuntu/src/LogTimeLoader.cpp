#include "LogTimeLoader.h"
#include "LogdogDataTypes.h"

struct [[gnu::packed]] LogTime
{
    uint16_t year;
    uint16_t mon;
    uint16_t reserved1;
    uint16_t day;
    uint16_t hour;
    uint16_t min;
    uint16_t sec;
    uint16_t ms;
    uint32_t ticks;
    uint32_t reserved2;
};

void LogTimeLoader::loadLogTimes(const QByteArray &logtimeData)
{
    auto header = (FixedLogFileHeader *) logtimeData.begin();
    auto it = logtimeData.begin() + sizeof(FixedLogFileHeader);
    auto end = logtimeData.begin() + header->writeAddr[header->writeIndex];
    for (; it != end; it += sizeof(LogTime)) {
        auto logtime = (LogTime *) &*it;
        QDate date(logtime->year, logtime->mon, logtime->day);
        QTime time(logtime->hour, logtime->min, logtime->sec, logtime->ms);
        mLogTimes.insert({ int(logtime->ticks), QDateTime(date, time) });
    }
}

void LogTimeLoader::clearLogTimes()
{
    mLogTimes.clear();
}

QDateTime LogTimeLoader::getLogTime(int ticks)
{
    auto it = mLogTimes.lower_bound(ticks);
    if (it != mLogTimes.begin()) {
        --it;
        int delta = ticks - it->first;
        return it->second.addMSecs(delta);
    }
    return { };
}
