/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogdogCyclic.h"
#include "core/logdogcyclic.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdoglib {

/**
 * singleton instances.
 */
std::map<int, LogdogCyclic*> LogdogCyclic::m_instance;
std::map<int, FixedLogdogCyclic*> FixedLogdogCyclic::m_instance;
std::map<int, BinaryLogdogCyclic*> BinaryLogdogCyclic::m_instance;

/**
 * mutex.
 */
std::mutex AbstructLogdogCyclic::m_mutex;

/**
 * constructor.
 * @param functionId Function type ID
 */
AbstructLogdogCyclic::AbstructLogdogCyclic(const int functionId) : m_functionId(functionId) {
    // nop
}

/**
 * destructor.
 */
AbstructLogdogCyclic::~AbstructLogdogCyclic() {
    clog_terminate(m_functionId);
}

/**
 * initialize cyclic loglib.
 * @return 0 if success, -1 otherwise
 */
int AbstructLogdogCyclic::initialize() {
    return clog_initialize(m_functionId, CLOG_MUTEX_LOCK_ON);
}

/**
 * terminate cyclic loglib.
 * @return 0 if success, -1 otherwise
 */
int AbstructLogdogCyclic::terminate() {
    return clog_terminate(m_functionId);
}

/**
 * get FixedLogdogCyclic instance.
 * @param functionId Function type ID
 */
FixedLogdogCyclic& FixedLogdogCyclic::getInstance(const int functionId) {
    std::lock_guard<std::mutex> lk(m_mutex);

    if (m_instance[functionId] == nullptr) {
        m_instance[functionId] = new (std::nothrow) FixedLogdogCyclic(functionId);
    }
    return *m_instance[functionId];
}

/**
 * write cyclic log.
 * @param data instance of LogdogCyclicData
 * @param level log level
 * @return 0 if success, -1 otherwise
 */
int FixedLogdogCyclic::write(const LogdogCyclicData& data, const int level) const {
    return clog_write(m_functionId, data.getLogId(), data.toString(), level);
}

/**
 * write binary data directly to cyclic log.
 * @param logId log ID
 * @param data binary data
 * @param size data size
 * @param level log level
 * @return 0 if success, -1 otherwise
 */
int FixedLogdogCyclic::writeDirectly(const int logId, const unsigned char* data,
        unsigned short size, const int level) const {
    return clog_write_binary(m_functionId, logId, data, size, level);
}

/**
 * constructor.
 * @param functionId Function type ID
 */
FixedLogdogCyclic::FixedLogdogCyclic(const int functionId) : AbstructLogdogCyclic(functionId) {
}

/**
 * get LogdogCyclic instance.
 * @param functionId Function type ID
 */
LogdogCyclic& LogdogCyclic::getInstance(const int functionId) {
    std::lock_guard<std::mutex> lk(m_mutex);

    if (m_instance[functionId] == nullptr) {
        m_instance[functionId] = new (std::nothrow) LogdogCyclic(functionId);
    }
    return *m_instance[functionId];
}

/**
 * write cyclic log.
 * @param data instance of LogdogCyclicData
 * @param level log level
 * @return 0 if success, -1 otherwise
 */
int LogdogCyclic::write(const LogdogCyclicData& data, const int level) const {
    return clog_write(m_functionId, data.getLogId(), data.toString(), level);
}

/**
 * write binary data directly to cyclic log.
 * @param logId log ID
 * @param data binary data
 * @param size data size
 * @param level log level
 * @return 0 if success, -1 otherwise
 */
int LogdogCyclic::writeDirectly(const int logId, const unsigned char* data,
        unsigned short size, const int level) const {
    return clog_write_binary(m_functionId, logId, data, size, level);
}

/**
 * constructor.
 * @param functionId Function type ID
 */
LogdogCyclic::LogdogCyclic(const int functionId) : AbstructLogdogCyclic(functionId) {
}

/**
 * get BinaryLogdogCyclic instance.
 * @param functionId Function type ID
 */
BinaryLogdogCyclic& BinaryLogdogCyclic::getInstance(const int functionId) {
    std::lock_guard<std::mutex> lk(m_mutex);

    if (m_instance[functionId] == nullptr) {
        m_instance[functionId] = new BinaryLogdogCyclic(functionId);
    }
    return *m_instance[functionId];
}

/**
 * write continuous binary log.
 * @param data binary data
 * @param size binary data size
 * @return 0 if success, -1 otherwise
 */
int BinaryLogdogCyclic::write(const unsigned char *data, const unsigned short size) const {
    return clog_write_continuous_binary(m_functionId, data, size);
}

/**
 * constructor.
 * @param functionId Function type ID
 */
BinaryLogdogCyclic::BinaryLogdogCyclic(const int functionId) : AbstructLogdogCyclic(functionId) {
}

}
}
}
