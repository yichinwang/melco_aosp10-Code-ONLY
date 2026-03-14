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
 * mutex.
 */
std::mutex LogdogCyclicData::m_mutex;

/**
 * constructor.
 * @param id function type ID
 * @return self reference
 */
LogdogCyclicData::LogdogCyclicData(const int id) : m_logId(id) {
    m_jsonObj = clog_create_json_object();
}

/**
 * constructor.
 * @param id function type ID
 * @return self reference
 */
LogdogCyclicData::~LogdogCyclicData() {
    std::lock_guard<std::mutex> lk(m_mutex);
    clog_release_json_object(m_jsonObj);
    m_jsonObj = NULL;
}

/**
 * add long data to JSON object.
 * @param content content
 * @return self reference
 */
LogdogCyclicData& LogdogCyclicData::put(const int64_t content) {
    clog_add_int64_data(m_jsonObj, content);
    return *this; // ignore error because we should not return nullptr
}

/**
 * add unsigned long data to JSON object.
 * @param content content
 * @return self reference
 */
LogdogCyclicData& LogdogCyclicData::put(const uint64_t content) {
    clog_add_uint64_data(m_jsonObj, content);
    return *this; // ignore error because we should not return nullptr
}

/**
 * add int data to JSON object.
 * @param content content
 * @return self reference
 */
LogdogCyclicData& LogdogCyclicData::put(const int content) {
    clog_add_int32_data(m_jsonObj, content);
    return *this; // ignore error because we should not return nullptr
}

/**
 * add unsigned int data to JSON object.
 * @param content content
 * @return self reference
 */
LogdogCyclicData& LogdogCyclicData::put(const unsigned int content) {
    clog_add_uint32_data(m_jsonObj, content);
    return *this; // ignore error because we should not return nullptr
}

/**
 * add short data to JSON object.
 * @param content content
 * @return self reference
 */
LogdogCyclicData& LogdogCyclicData::put(const short content) {
    clog_add_int16_data(m_jsonObj, content);
    return *this; // ignore error because we should not return nullptr
}

/**
 * add unsigned short data to JSON object.
 * @param content content
 * @return self reference
 */
LogdogCyclicData& LogdogCyclicData::put(const unsigned short content) {
    clog_add_uint16_data(m_jsonObj, content);
    return *this; // ignore error because we should not return nullptr
}

/**
 * add char data to JSON object.
 * @param content content
 * @return self reference
 */
LogdogCyclicData& LogdogCyclicData::put(const char content) {
    clog_add_int8_data(m_jsonObj, content);
    return *this; // ignore error because we should not return nullptr
}

/**
 * add signed char data to JSON object.
 * @param content content
 * @return self reference
 */
LogdogCyclicData& LogdogCyclicData::put(const signed char content) {
    clog_add_int8_data(m_jsonObj, content);
    return *this; // ignore error because we should not return nullptr
}

/**
 * add unsigned char data to JSON object.
 * @param content content
 * @return self reference
 */
LogdogCyclicData& LogdogCyclicData::put(const unsigned char content) {
    clog_add_uint8_data(m_jsonObj, content);
    return *this; // ignore error because we should not return nullptr
}

/**
 * add double data to JSON object.
 * @param content content
 * @return self reference
 */
LogdogCyclicData& LogdogCyclicData::put(const double content) {
    clog_add_double_data(m_jsonObj, content);
    return *this; // ignore error because we should not return nullptr
}

/**
 * add float data to JSON object.
 * @param content content
 * @return self reference
 */
LogdogCyclicData& LogdogCyclicData::put(const float content) {
    clog_add_float_data(m_jsonObj, content);
    return *this; // ignore error because we should not return nullptr
}

/**
 * add boolean data to JSON object.
 * @param content content
 * @return self reference
 */
LogdogCyclicData& LogdogCyclicData::put(const bool content) {
    clog_add_boolean_data(m_jsonObj, content ? 1 : 0);
    return *this; // ignore error because we should not return nullptr
}

/*
 * add std::string data to JSON object.
 * @param size content size
 * @param content content
 * @return self reference
 */
LogdogCyclicData& LogdogCyclicData::put(const int size, const std::string& content) {
    clog_add_string_data(m_jsonObj, static_cast<unsigned short>(size), content.c_str());
    return *this; // ignore error because we should not return nullptr
}

/**
 * set JSON data.
 * @return self reference
 */
LogdogCyclicData& LogdogCyclicData::make() {
    return *this;
}

/**
 * convert JSON object to JSON string.
 * @return JSON string
 */
const char* LogdogCyclicData::toString() const {
    return clog_to_json_string(m_jsonObj);
}

}
}
}

