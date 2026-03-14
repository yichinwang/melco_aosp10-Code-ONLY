/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LogInitializer.h"

//#define LOG_LOGDOG_INITIALIZATION

#ifdef LOG_LOGDOG_INITIALIZATION
#include <log/log.h>
#endif

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace common {

std::map<int, struct LogInitializerData> LogInitializer::m_map;
std::mutex LogInitializer::m_mut;


LogInitializer::LogInitializer(int funcId, const char* name)
        : m_funcId(funcId), m_name(name) {
    std::lock_guard<std::mutex> guard(m_mut);
    prepare_init(nullptr, nullptr);
}

LogInitializer::LogInitializer(int funcId, f_initializer init, f_terminator term, const char* name)
        : m_funcId(funcId), m_name(name) {
    std::lock_guard<std::mutex> guard(m_mut);
    do_init(prepare_init(init, term));
}

void LogInitializer::do_init(f_initializer init) {
    if (init != nullptr) {
#ifdef LOG_LOGDOG_INITIALIZATION
        __android_log_print(ANDROID_LOG_INFO, getTag(), "%s: %s +++", m_name, __FUNCTION__);
        (*init)();
        __android_log_print(ANDROID_LOG_INFO, getTag(), "%s: %s ---", m_name, __FUNCTION__);
#else
        (*init)();
#endif
    }
}

void LogInitializer::do_term(f_terminator term) {
    if (term != nullptr) {
#ifdef LOG_LOGDOG_INITIALIZATION
        __android_log_print(ANDROID_LOG_INFO, getTag(), "%s: %s +++", m_name, __FUNCTION__);
        (*term)();
        __android_log_print(ANDROID_LOG_INFO, getTag(), "%s: %s ---", m_name, __FUNCTION__);
#else
        (*term)();
#endif
    }
};

f_initializer LogInitializer::prepare_init(f_initializer init, f_terminator term) {
    f_initializer f_init = nullptr;
    int counter = 1;
    auto value_pair = m_map.find(m_funcId);
    if (value_pair == m_map.end()) {
        m_map[m_funcId] = LogInitializerData(init, term, counter);
        f_init = init;
    }
    else {
        counter = value_pair->second.m_count + 1;
        value_pair->second.m_count = counter;
        if (value_pair->second.m_init == nullptr && init != nullptr) {
            value_pair->second.m_init = init;
            f_init = init;
        }
    }

#ifdef LOG_LOGDOG_INITIALIZATION
    __android_log_print(ANDROID_LOG_INFO, getTag(), "%s: %s: %d:%d do: %s", m_name, __FUNCTION__,
        m_funcId, counter, f_init == nullptr ? "no" : "yes");
#endif
    return f_init;
}

f_terminator LogInitializer::prepare_term(){
    f_terminator f_term = nullptr;
    int counter = 0;
    auto value_pair = m_map.find(m_funcId);
    if (value_pair == m_map.end()) {
#ifdef LOG_LOGDOG_INITIALIZATION
        __android_log_print(ANDROID_LOG_ERROR, getTag(), "%s: %s: %d: term of 0", m_name,
            __FUNCTION__, m_funcId);
#endif
    }
    else {
        counter = value_pair->second.m_count - 1;
        if (counter == 0) {
            f_term = value_pair->second.m_term;
            m_map.erase(m_funcId);
        }
        else {
            value_pair->second.m_count = counter;
        }
#ifdef LOG_LOGDOG_INITIALIZATION
        __android_log_print(ANDROID_LOG_INFO, getTag(), "%s: %s: %d:%d do: %s", m_name, __FUNCTION__,
            m_funcId, counter, f_term == nullptr ? "no" : "yes");
#endif
    }
    return f_term;
}

LogInitializer::~LogInitializer() {
    std::lock_guard<std::mutex> guard(m_mut);
    do_term(prepare_term());
}

}  // namespace common
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com

#undef LOG_LOGDOG_INITIALIZATION
