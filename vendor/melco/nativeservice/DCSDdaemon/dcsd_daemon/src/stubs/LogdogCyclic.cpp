#include "./LogdogCyclic.h"

#define UNUSED(x) (void)(x)

using namespace mitsubishielectric::ahu::logdoglib;

LogdogCyclicData* LogdogCyclicData::imit = new LogdogCyclicData(1);

LogdogCyclicData::LogdogCyclicData(const int id) { UNUSED(id); };

LogdogCyclicData::~LogdogCyclicData(){};

int LogdogCyclicData::getLogId() const { return 1; };

LogdogCyclic* LogdogCyclic::imit = new LogdogCyclic(1);

LogdogCyclic::LogdogCyclic(const int i) { UNUSED(i); };

LogdogCyclic::LogdogCyclic(const LogdogCyclic& other) { UNUSED(other); };

LogdogCyclic& LogdogCyclic::getInstance(const int functionId)
{
    return *imit;
    UNUSED(functionId);
}

LogdogCyclic& LogdogCyclic::operator=(const LogdogCyclic& other)
{
    return *imit;
    UNUSED(other);
};

void LogdogCyclic::initialize() {}

void LogdogCyclic::terminate() {}

int LogdogCyclic::writeDirectly(const int logId,
                                const unsigned char* data,
                                unsigned short size,
                                const int level) const
{
    return 0;
    UNUSED(logId);
    UNUSED(data);
    UNUSED(size);
    UNUSED(level);
};

int LogdogCyclic::write(const LogdogCyclicData& data, const int level) const
{
    return 0;
    UNUSED(data);
    UNUSED(level);
};

LogdogCyclicData& LogdogCyclicData::put(const int64_t content)
{
    return *imit;
    UNUSED(content);
};

LogdogCyclicData& LogdogCyclicData::put(const uint64_t content)
{
    return *imit;
    UNUSED(content);
};

LogdogCyclicData& LogdogCyclicData::put(const int content)
{
    return *imit;
    UNUSED(content);
};

LogdogCyclicData& LogdogCyclicData::put(const unsigned int content)
{
    return *imit;
    UNUSED(content);
};

LogdogCyclicData& LogdogCyclicData::put(const short content)
{
    return *imit;
    UNUSED(content);
};

LogdogCyclicData& LogdogCyclicData::put(const unsigned short content)
{
    return *imit;
    UNUSED(content);
};

LogdogCyclicData& LogdogCyclicData::put(const char content)
{
    return *imit;
    UNUSED(content);
};

LogdogCyclicData& LogdogCyclicData::put(const unsigned char content)
{
    return *imit;
    UNUSED(content);
};

LogdogCyclicData& LogdogCyclicData::put(const double content)
{
    return *imit;
    UNUSED(content);
};

LogdogCyclicData& LogdogCyclicData::put(const float content)
{
    return *imit;
    UNUSED(content);
};

LogdogCyclicData& LogdogCyclicData::put(const bool content)
{
    return *imit;
    UNUSED(content);
};

LogdogCyclicData& LogdogCyclicData::put(const int size, const std::string& content)
{
    return *imit;
    UNUSED(size);
    UNUSED(content);
};
LogdogCyclicData& make();

LogdogCyclicData& LogdogCyclicData::make() { return *imit; };
