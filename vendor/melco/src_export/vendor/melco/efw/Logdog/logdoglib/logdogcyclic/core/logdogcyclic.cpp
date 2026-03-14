/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "logdogcyclic.h"
#include "logdogdriver.h"
#include "logdogdriverserial.h"
#include "LogdogSerial.h"
#include "BufferIDConfig.h"
#include "json/json-c/json.h"
#include <string.h>
#include <android/log.h>
#include <bits/timespec.h>
#include <time.h>
#include <fcntl.h>
#include <unistd.h>
#include <pthread.h>
#include <stdint.h>
#include <inttypes.h>
#include <limits.h>
#include <log/log.h>
#include <sys/syscall.h>

#include <map>
#include <mutex>

/**
 * debug flag.
 */
//#define CLOG_DEBUG_ON

using namespace mitsubishielectric::ahu::logdoglib;

/**
 * Initialized LogdogSerial
 */
static int logdog_serial_initialized = -1;

typedef struct mld_logdog_serial_header slog_t;

#define CLOG_BT_TAG_N_LEN (MLD_LOGDOG_SERIAL_TAG_LENGTH - 1)

#define CLOG_BT_TAG "Logdog"

/**
 * Loglevel string array
 */
static const char level_arry[][CLOG_LEVEL_STR_SIZE_MAX] = {
    CLOG_LEVEL_FATAL_STR, CLOG_LEVEL_ERROR_STR, CLOG_LEVEL_WARN_STR, 
    CLOG_LEVEL_INFO_STR, CLOG_LEVEL_DEBUG_STR, CLOG_LEVEL_VERBOSE_STR
};

/**
 * information of each function type.
 */
typedef struct function_type_info {
    struct mld_log_definition m_log_def;
    int m_fd; // file descriptor
    struct function_type_info* m_next;
    size_t m_refCount;
} clog_function_type_info_t;

/**
 * linked list which contains information of each function type.
 */
static clog_function_type_info_t* s_info_list;

/**
 * mutex for using function type info.
 */
static pthread_mutex_t s_mutex = PTHREAD_MUTEX_INITIALIZER;

/**
 * Map of func_ids and the count of requests to dump logging errors to each func_id
 */
static std::map<int, int> g_log_filter;

/**
 * Mutex to protect a map with the set of func_ids
 */
static std::mutex g_mutex_log_filter;

/**
 * Percentage of logging errors to dump
 */
const int g_filter_percentage = 1;

/**
 * Defines a number of logging errors to skip before dump the one
 */
const int g_filter_value = (int)(100 / g_filter_percentage);

/**
 * Returns Function Id of Serial Log.
 * @return id
 */
static int get_serial_fid() {
    return getFirstFid();
}

/**
 * Function defines if logging errors has to be dumped to the logdog serial
 *
 * @param func_id - id of failed module
 * @param to_filter - defines if to dump each logging error
 * @return <true> if to dump
 */
static bool to_dump_error_to_serial_log(int func_id, bool to_filter) {
    if (get_serial_fid() == func_id)
        return false;
    if (!to_filter)
        return true;

    std::lock_guard<std::mutex> guard(g_mutex_log_filter);
    int counter = 1;
    auto value_pair = g_log_filter.find(func_id);
    if (value_pair == g_log_filter.end()) {
        g_log_filter[func_id] = counter;
        return true;
    }
    else {
        counter = (value_pair->second + 1) % g_filter_value;
        value_pair->second = counter;
        if (counter == 0)
            return true;
        return false;
    }
}

// macros
#define CLOG_TAG "LogdogCyclic"
#define CLOG_ERROR_LOG_SERIAL(...) { \
        if (to_dump_error_to_serial_log(func_id, false)) \
            __android_logdog_print(ANDROID_LOGDOG_ERROR, CLOG_TAG, __VA_ARGS__); \
    }

#define CLOG_ERROR_LOG_SERIAL_FILTERED(...) { \
        if (to_dump_error_to_serial_log(func_id, true)) \
            __android_logdog_print(ANDROID_LOGDOG_ERROR, CLOG_TAG, __VA_ARGS__); \
    }

#ifdef CLOG_DEBUG_ON
#define CLOG_INFO_LOG(...) __android_log_print(ANDROID_LOG_INFO, CLOG_TAG, __VA_ARGS__)
#define CLOG_ERROR_LOG(...) __android_log_print(ANDROID_LOG_ERROR, CLOG_TAG, __VA_ARGS__)

#undef CLOG_ERROR_LOG_SERIAL
#define CLOG_ERROR_LOG_SERIAL(...) { \
        if (to_dump_error_to_serial_log(func_id, false)) \
            __android_logdog_print(ANDROID_LOGDOG_ERROR, CLOG_TAG, __VA_ARGS__); \
        __android_log_print(ANDROID_LOG_ERROR, CLOG_TAG, __VA_ARGS__); \
    }

#undef CLOG_ERROR_LOG_SERIAL_FILTERED
#define CLOG_ERROR_LOG_SERIAL_FILTERED(...) { \
        if (to_dump_error_to_serial_log(func_id, true)) \
            __android_logdog_print(ANDROID_LOGDOG_ERROR, CLOG_TAG, __VA_ARGS__); \
        __android_log_print(ANDROID_LOG_ERROR, CLOG_TAG, __VA_ARGS__); \
    }
#else
#define CLOG_INFO_LOG(...)
#define CLOG_ERROR_LOG(...)
#endif

#define CLOG_CHECK_CLOG_JSON_OBJ(json_obj) \
if (!json_obj) { \
    CLOG_ERROR_LOG("[%s]json_obj is null.", __FUNCTION__); \
    return -1; \
} \
if (!json_obj->json_obj) { \
    CLOG_ERROR_LOG("[%s]json_obj->json_obj is null.", __FUNCTION__); \
    return -1; \
}

#define CLOG_CHECK_JSON_OBJ(json_obj) \
if (!json_obj) { \
    CLOG_ERROR_LOG("[%s]json_obj is null.", __FUNCTION__); \
    return -1; \
} \

// function prototype
#ifndef CLOG_DEVELOPING_PHASE
static int clog_parse_json_data(struct json_object* json_obj, char* logdata);
static int clog_parse_content(struct json_object* content_obj, char* dst, const int size, bool isfloat);
#else
static int clog_parse_json_data(struct json_object* json_obj, char* logdata,
        char* logcat_str);
static int clog_parse_content(struct json_object* content_obj, char* dst,
        const int size, bool isfloat, char* logcat_str);
#endif
static void clog_add_size(struct json_object* param_obj,
        const unsigned short size);
static void clog_add_isfloat(struct json_object* param_obj, bool isfloat);
static int clog_add_param_to_log_array(clog_json_object_t* json_obj, struct json_object* param_obj);
static int clog_add_function_type_info(const clog_function_type_info_t* info);
static int clog_remove_function_type_info(const int func_id);
static clog_function_type_info_t* clog_get_function_type_info(const int func_id);
static unsigned short clog_add_footer(char* logdata, unsigned short size,
        const int log_id, const int data_type, const int level);
static int clog_write_data(const int func_id, const int log_id, const char* logdata, const unsigned short size,
        const int fd, const int backup_enabled, const int level);
static int clog_write_backup_trigger(const int func_id, const int log_id, const int level);
static int clog_to_alog(const int level);
static void clog_level_to_str(const int level, char* level_str);
#ifdef CLOG_DEBUG_ON
static void clog_dump_data(const char* data, const int size);
#endif

/**
 * Cyclic log level to android log priority
 *
 * @param level cyclic log level
 * @return android log priority
 */
static int clog_to_alog(const int level) {
    int ret;
    switch (level) {
    case CLOG_LEVEL_FATAL:
        ret = ANDROID_LOGDOG_FATAL;
        break;
    case CLOG_LEVEL_ERROR:
        ret =  ANDROID_LOGDOG_ERROR;
        break;
    case CLOG_LEVEL_WARN:
        ret = ANDROID_LOGDOG_WARN;
        break;
    case CLOG_LEVEL_INFO:
        ret = ANDROID_LOGDOG_INFO;
        break;
    case CLOG_LEVEL_DEBUG:
        ret = ANDROID_LOGDOG_DEBUG;
        break;
    case CLOG_LEVEL_VERBOSE:
    default:
        ret = ANDROID_LOGDOG_VERBOSE;
        break;
    }
    return ret;
}

/**
 * Cyclic log level to string
 *
 * @param level Cyclic log level
 * @param level_str Cyclic log level string
 */
static void clog_level_to_str(const int level, char* level_str) {
    if (level < CLOG_LEVEL_FATAL || CLOG_LEVEL_VERBOSE < level) {
        strcpy(level_str, CLOG_LEVEL_UNKNOWN_STR);
        return;
    }

    strcpy(level_str, level_arry[level]);
}

/**
 * initialize cyclic loglib.
 * @param func_id Function type ID
 * @param do_lock do pthread_mutex_lock()
 * @return 0 if success, -1 otherwise
 */
int clog_initialize(const int func_id, const int do_lock) {
    CLOG_INFO_LOG("%s in. func_id=%d", __FUNCTION__, func_id);

    if (do_lock) {
        pthread_mutex_lock(&s_mutex);
    }

    clog_function_type_info_t* cur_info = clog_get_function_type_info(func_id);
    if (cur_info) {
        cur_info->m_refCount++;
        CLOG_INFO_LOG("[%s]already initialized in this process. func_id=%d ref_count=%zu",
                __FUNCTION__, func_id, cur_info->m_refCount);
        if (do_lock) {
            pthread_mutex_unlock(&s_mutex);
        }
        return 0;
    }

    clog_function_type_info_t func_info = { };
    CLOG_INFO_LOG("call open(%s, O_RDONLY)", MLD_CONFIG_FILE);
    int tryCount = 10;
    int fd = open(MLD_CONFIG_FILE, O_RDONLY);
    while (fd < 0 && --tryCount) {
        sleep(1);
        fd = open(MLD_CONFIG_FILE, O_RDONLY);
    }
    if (fd < 0) {
        if (do_lock) {
            pthread_mutex_unlock(&s_mutex);
        }
        CLOG_ERROR_LOG_SERIAL("[%s]failed to open config file(err: %d). func_id=%d", __FUNCTION__,
            fd, func_id);
        return -1;
    }

    func_info.m_log_def.id = func_id;
    func_info.m_refCount = 1;
    if (ioctl(fd, MLD_GET_LOG_DEF, (unsigned long) &(func_info.m_log_def))
            != 1) {
        int res = close(fd);
        if (do_lock) {
            pthread_mutex_unlock(&s_mutex);
        }
        CLOG_ERROR_LOG_SERIAL("[%s]failed to get config file. func_id=%d", __FUNCTION__, func_id);
        if (res) {
            CLOG_ERROR_LOG_SERIAL("[%s]failed to close config file.", __FUNCTION__);
        }
        return -1;
    }
    CLOG_INFO_LOG("Function Type ID:%d", func_info.m_log_def.id);
    CLOG_INFO_LOG("File Name       :%s", func_info.m_log_def.filename);
    CLOG_INFO_LOG("Data Type       :%s",
            (func_info.m_log_def.data_type == CLOG_DATA_TYPE_VARIABLE)?"VARIABLE":(func_info.m_log_def.data_type == CLOG_DATA_TYPE_FIXED)?"FIXED":"BINARY");
    if (func_info.m_log_def.data_type == CLOG_DATA_TYPE_FIXED) {
        CLOG_INFO_LOG("Fixed Data Size :%d",
                func_info.m_log_def.fixed_data_size);
    }
    CLOG_INFO_LOG("Output FATAL    :%s",
            func_info.m_log_def.level_output[CLOG_LEVEL_FATAL]?"true":"false");
    CLOG_INFO_LOG("Output ERROR    :%s",
            func_info.m_log_def.level_output[CLOG_LEVEL_ERROR]?"true":"false");
    CLOG_INFO_LOG("Output WARN     :%s",
            func_info.m_log_def.level_output[CLOG_LEVEL_WARN]?"true":"false");
    CLOG_INFO_LOG("Output INFO     :%s",
            func_info.m_log_def.level_output[CLOG_LEVEL_INFO]?"true":"false");
    CLOG_INFO_LOG("Output DEBUG    :%s",
            func_info.m_log_def.level_output[CLOG_LEVEL_DEBUG]?"true":"false");
    CLOG_INFO_LOG("Output VERBOSE  :%s",
            func_info.m_log_def.level_output[CLOG_LEVEL_VERBOSE]?"true":"false");
    CLOG_INFO_LOG("Trigger FATAL   :%s",
            func_info.m_log_def.backup_enabled[CLOG_LEVEL_FATAL]?"true":"false");
    CLOG_INFO_LOG("Trigger ERROR   :%s",
            func_info.m_log_def.backup_enabled[CLOG_LEVEL_ERROR]?"true":"false");
    CLOG_INFO_LOG("Trigger WARN    :%s",
            func_info.m_log_def.backup_enabled[CLOG_LEVEL_WARN]?"true":"false");
    CLOG_INFO_LOG("Trigger INFO    :%s",
            func_info.m_log_def.backup_enabled[CLOG_LEVEL_INFO]?"true":"false");
    CLOG_INFO_LOG("Trigger DEBUG   :%s",
            func_info.m_log_def.backup_enabled[CLOG_LEVEL_DEBUG]?"true":"false");
    CLOG_INFO_LOG("Trigger VERBOSE :%s",
            func_info.m_log_def.backup_enabled[CLOG_LEVEL_VERBOSE]?"true":"false");
    CLOG_INFO_LOG("Output Enabled  :%s",
            func_info.m_log_def.output_enabled ? "true" : "false");

    if (close(fd)) {
        if (do_lock) {
            pthread_mutex_unlock(&s_mutex);
        }
        CLOG_ERROR_LOG_SERIAL("[%s]failed to close config file.", __FUNCTION__);
        return -1;
    }

    char pathname[CLOG_STRING_SIZE_MAX];
    if (strlen(MLD_FILE_PATH) < SIZE_MAX - strlen(func_info.m_log_def.filename))
    {
        if (strlen(MLD_FILE_PATH) + strlen(func_info.m_log_def.filename)
                > CLOG_STRING_SIZE_MAX - 1) {
            if (do_lock) {
             pthread_mutex_unlock(&s_mutex);
            }
            CLOG_ERROR_LOG_SERIAL("[%s]file path is too long. pathname=%s%s", __FUNCTION__,
                    MLD_FILE_PATH, func_info.m_log_def.filename);
            return -1;
        }
    }
    else
    {
        CLOG_ERROR_LOG_SERIAL("[%s] unsigned integer wrapping fail", __FUNCTION__);
        return -1;
    }

    strcpy(pathname, MLD_FILE_PATH);
    strcat(pathname, func_info.m_log_def.filename);
    CLOG_INFO_LOG("call open(%s, O_WRONLY)", pathname);
    tryCount = 10;
    func_info.m_fd = open(pathname, O_WRONLY);
    while (func_info.m_fd < 0 && --tryCount) {
        sleep(1);
        func_info.m_fd = open(pathname, O_WRONLY);
    }
    if (func_info.m_fd < 0) {
        if (do_lock) {
            pthread_mutex_unlock(&s_mutex);
        }
        CLOG_ERROR_LOG_SERIAL("[%s]failed to open log buffer.", __FUNCTION__);
        return -1;
    }

    if (clog_add_function_type_info(&func_info)) {
        int res = close(func_info.m_fd);
        if (do_lock) {
            pthread_mutex_unlock(&s_mutex);
        }
        CLOG_ERROR_LOG_SERIAL("[%s]failed to add function type info.", __FUNCTION__);
        if (res < 0) {
            CLOG_ERROR_LOG_SERIAL("[%s]failed to close log buffer.", __FUNCTION__);
        }
        return -1;
    }

    if (do_lock) {
        pthread_mutex_unlock(&s_mutex);
    }
    return 0;
}

/**
 * terminate cyclic loglib.
 * @param func_id Function type ID
 * @return 0 if executed, -1 target resource can't be found
 */
int clog_terminate(const int func_id) {
    CLOG_INFO_LOG("%s in. func_id=%d", __FUNCTION__, func_id);

    pthread_mutex_lock(&s_mutex);
    clog_function_type_info_t* func_info = clog_get_function_type_info(func_id);
    if (!func_info) {
        pthread_mutex_unlock(&s_mutex);
        CLOG_ERROR_LOG_SERIAL("[%s]Function Type ID is illegal. func_id=%d",
                __FUNCTION__, func_id);
        return -1;
    }
    func_info->m_refCount--;
    if (func_info->m_refCount) {
        CLOG_INFO_LOG("%s skip. func_id=%d ref_count=%zu", __FUNCTION__, func_id, func_info->m_refCount);
        pthread_mutex_unlock(&s_mutex);
        return 0;
    }
    CLOG_INFO_LOG("%s close. func_id=%d ref_count=%zu", __FUNCTION__, func_id, func_info->m_refCount);
    int res_close = close(func_info->m_fd);
    int res_remove = clog_remove_function_type_info(func_id);
    pthread_mutex_unlock(&s_mutex);

    if (res_close < 0) {
        CLOG_ERROR_LOG_SERIAL("[%s]failed to close log buffer.", __FUNCTION__);
        // continue processing
    }
    if (res_remove) {
        CLOG_ERROR_LOG_SERIAL("[%s]failed to remove function type info.",
                __FUNCTION__);
        // continue processing
    }
    return 0;
}

/**
 * write cyclic log.
 * @param func_id Function type ID
 * @param log_id Log ID
 * @param json_str JSON string
 * @param level log level
 * @return 0 if success, -1 otherwise
 */
int clog_write(const int func_id, const int log_id, const char* json_str,
        const int level) {
    CLOG_INFO_LOG("%s in. func_id=%d", __FUNCTION__, func_id);

    pthread_mutex_lock(&s_mutex);

    clog_function_type_info_t* func_info = clog_get_function_type_info(func_id);
    if (!func_info) {
        pthread_mutex_unlock(&s_mutex);
        CLOG_ERROR_LOG_SERIAL_FILTERED("[%s]Function Type ID is illegal. func_id=%d",
                __FUNCTION__, func_id);
        return -1;
    }
    if (func_info->m_log_def.data_type != CLOG_DATA_TYPE_VARIABLE
            && func_info->m_log_def.data_type != CLOG_DATA_TYPE_FIXED) {
        CLOG_ERROR_LOG("[%s]data type is illegal. data_type=%d", __FUNCTION__,
                func_info->m_log_def.data_type);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    if (level > CLOG_LEVEL_VERBOSE || level < CLOG_LEVEL_FATAL) {
        CLOG_ERROR_LOG("[%s]log level is illegal. level=%d", __FUNCTION__,
                level);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    if (!func_info->m_log_def.level_output[level]
            || !func_info->m_log_def.output_enabled) {
        CLOG_INFO_LOG("[%s]writing log is restrained. level=%d", __FUNCTION__,
                level);
        pthread_mutex_unlock(&s_mutex);
        return 0;
    }

    struct json_object* json_obj = NULL;
    int size = 0;
    int footer_size =
            (func_info->m_log_def.data_type == CLOG_DATA_TYPE_VARIABLE) ?
                    CLOG_FOOTER_SIZE : CLOG_FIXED_FOOTER_SIZE;
    char logdata[CLOG_LOG_SIZE_MAX + footer_size];
#ifdef CLOG_DEVELOPING_PHASE
    char logcat_str[CLOG_LOG_SIZE_MAX];
    logcat_str[0] = 0;
#endif
    if (json_str) {
        // parse JSON string and make JSON object
        enum json_tokener_error error = json_tokener_success;
        json_obj = json_tokener_parse_verbose(json_str, &error);
        if (!json_obj) {
            CLOG_ERROR_LOG("[%s]failed to parse JSON string. error=%d",
                    __FUNCTION__, error);
            pthread_mutex_unlock(&s_mutex);
            return -1;
        }

        // parse JSON object
#ifndef CLOG_DEVELOPING_PHASE
        size = clog_parse_json_data(json_obj, logdata);
#else
        size = clog_parse_json_data(json_obj, logdata, logcat_str);
#endif
        if (json_obj) {
            json_object_put(json_obj);
        }

        if (size < 0) {
            CLOG_ERROR_LOG("[%s]failed to parse JSON object.", __FUNCTION__);
            pthread_mutex_unlock(&s_mutex);
            return -1;
        }
        if (size > CLOG_LOG_SIZE_MAX) {
            CLOG_ERROR_LOG("[%s]log size is too large. size=%d", __FUNCTION__,
                    size);
            pthread_mutex_unlock(&s_mutex);
            return -1;
        }
    }

    // check size when log type is fixed size log
    if (func_info->m_log_def.data_type == CLOG_DATA_TYPE_FIXED) {
        if (size != func_info->m_log_def.fixed_data_size) {
            CLOG_ERROR_LOG(
                    "[%s]size is different from expected. expected=%d actual=%d",
                    __FUNCTION__, func_info->m_log_def.fixed_data_size, size);
            pthread_mutex_unlock(&s_mutex);
            return -1;
        }
    }
    size = clog_add_footer(logdata, (unsigned short) size, log_id,
            func_info->m_log_def.data_type, level);
    if (clog_write_data(func_id, log_id, logdata, (unsigned short) size, func_info->m_fd,
            func_info->m_log_def.backup_enabled[level], level)) {
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }

#ifdef CLOG_DEVELOPING_PHASE
    __android_log_print(ANDROID_LOG_INFO, CLOG_TAG, "[%s] ID:%d%s",
            func_info->m_log_def.filename, log_id, logcat_str);
#endif

    pthread_mutex_unlock(&s_mutex);
    return 0;
}

/**
 * write binary data to cyclic log.
 * @param func_id Function type ID
 * @param log_id Log ID
 * @param data binary data
 * @param size binary data size
 * @param level log level
 * @return 0 if success, -1 otherwise
 */
int clog_write_binary(const int func_id, const int log_id, const unsigned char* data,
        unsigned short size, const int level) {
    CLOG_INFO_LOG("%s in. func_id=%d", __FUNCTION__, func_id);

    pthread_mutex_lock(&s_mutex);

    clog_function_type_info_t* func_info = clog_get_function_type_info(func_id);
    if (!func_info) {
        pthread_mutex_unlock(&s_mutex);
        CLOG_ERROR_LOG_SERIAL_FILTERED("[%s]Function Type ID is illegal. func_id=%d",
                __FUNCTION__, func_id);
        return -1;
    }
    if (func_info->m_log_def.data_type != CLOG_DATA_TYPE_VARIABLE
            && func_info->m_log_def.data_type != CLOG_DATA_TYPE_FIXED) {
        CLOG_ERROR_LOG("[%s]data type is illegal. data_type=%d", __FUNCTION__,
                func_info->m_log_def.data_type);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    if (!data) {
        CLOG_ERROR_LOG("[%s]data is null.", __FUNCTION__);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    if (level > CLOG_LEVEL_VERBOSE || level < CLOG_LEVEL_FATAL) {
        CLOG_ERROR_LOG("[%s]log level is illegal. level=%d", __FUNCTION__,
                level);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    if (!func_info->m_log_def.level_output[level]
            || !func_info->m_log_def.output_enabled) {
        CLOG_INFO_LOG("[%s]writing log is restrained. level=%d", __FUNCTION__,
                level);
        pthread_mutex_unlock(&s_mutex);
        return 0;
    }

    // check size when log type is fixed size log
    if (func_info->m_log_def.data_type == CLOG_DATA_TYPE_FIXED) {
        if (size != func_info->m_log_def.fixed_data_size) {
            CLOG_ERROR_LOG(
                    "[%s]size is different from expected. expected=%d actual=%d",
                    __FUNCTION__, func_info->m_log_def.fixed_data_size, size);
            pthread_mutex_unlock(&s_mutex);
            return -1;
        }
    }

    int footer_size =
            (func_info->m_log_def.data_type == CLOG_DATA_TYPE_VARIABLE) ?
                    CLOG_FOOTER_SIZE : CLOG_FIXED_FOOTER_SIZE;
    if (size > CLOG_LOG_SIZE_MAX) {
        CLOG_ERROR_LOG("[%s]log size is too large. size=%d", __FUNCTION__,
                size);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }

    char logdata[CLOG_LOG_SIZE_MAX + footer_size];
    memcpy(logdata, data, size);

    size = clog_add_footer(logdata, size, log_id,
            func_info->m_log_def.data_type, level);
    if (clog_write_data(func_id, log_id, logdata, size, func_info->m_fd,
            func_info->m_log_def.backup_enabled[level], level)) {
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }

    pthread_mutex_unlock(&s_mutex);
    return 0;
}

/**
 * write continuous binary data.
 * @param func_id Function type ID
 * @param data binary data
 * @param size binary data size
 * @param level log level
 * @param bufmax buffer max size
 * @param do_lock do pthread_mutex_lock()
 * @return 0 if success, -1 otherwise
 */
static int clog_write_continuous_binary_level_bufmax(const int func_id, const unsigned char* data,
        const unsigned short size, const int level, const unsigned short bufmax, const int do_lock) {
    CLOG_INFO_LOG("%s in. func_id=%d", __FUNCTION__, func_id);

    if (do_lock) {
        pthread_mutex_lock(&s_mutex);
    }
    
    clog_function_type_info_t* func_info = clog_get_function_type_info(func_id);
    if (!func_info) {
        if (do_lock) {
            pthread_mutex_unlock(&s_mutex);
        }
        CLOG_ERROR_LOG_SERIAL_FILTERED("[%s]Function Type ID is illegal. func_id=%d",
                __FUNCTION__, func_id);
        return -1;
    }
    if (func_info->m_log_def.data_type != CLOG_DATA_TYPE_BINARY) {
        CLOG_ERROR_LOG("[%s]data type is illegal. data_type=%d", __FUNCTION__,
                func_info->m_log_def.data_type);
        if (do_lock) {
            pthread_mutex_unlock(&s_mutex);
        }
        return -1;
    }
    if (!data) {
        CLOG_ERROR_LOG("[%s]data is null.", __FUNCTION__);
        if (do_lock) {
            pthread_mutex_unlock(&s_mutex);
        }
        return -1;
    }
    if (!func_info->m_log_def.output_enabled) {
        CLOG_INFO_LOG("[%s]writing log is restrained.", __FUNCTION__);
        if (do_lock) {
            pthread_mutex_unlock(&s_mutex);
        }
        return 0;
    }
    if (level <= CLOG_LEVEL_VERBOSE && level >= CLOG_LEVEL_FATAL) {
        if (!func_info->m_log_def.level_output[level]) {
            CLOG_INFO_LOG("[%s]writing log is restrained. level=%d", __FUNCTION__,
                    level);
            if (do_lock) {
                pthread_mutex_unlock(&s_mutex);
            }
            return 0;
        }
    }
    if (size > bufmax) {
        CLOG_ERROR_LOG("[%s]log size is too large. size=%d", __FUNCTION__,
                size);
        if (do_lock) {
            pthread_mutex_unlock(&s_mutex);
        }
        return -1;
    }

#ifdef CLOG_DEBUG_ON
    CLOG_INFO_LOG("dump logdata...");
    clog_dump_data((const char*)data, size);
#endif

    if (write(func_info->m_fd, data, (size_t) size) < 0) {
        CLOG_ERROR_LOG("[%s]failed to write log buffer.", __FUNCTION__);
        if (do_lock) {
            pthread_mutex_unlock(&s_mutex);
        }
        return -1;
    }

    if (do_lock) {
        pthread_mutex_unlock(&s_mutex);
    }

    return 0;
}

/**
 * Create logdog serial header
 * 
 * @param buf binary data
 * @param tag log output tag string
 * @param level log level
 * @return logdog serial header
 */
slog_t* clog_get_seriallog_header(char *buf, const char *tag, const int level)
{
    slog_t *slog;
    if (!buf) {
        CLOG_ERROR_LOG("[%s]buf is null.", __FUNCTION__);
        slog = NULL;
    } else {
        struct timespec ts;
        clock_gettime(CLOCK_REALTIME, &ts);

        slog = (slog_t *)buf;
        slog->sec = ts.tv_sec;
        slog->nsec = ts.tv_nsec;
        slog->pid = getpid();
        slog->tid = syscall(SYS_gettid);
        slog->uid = getuid();
        slog->priority = clog_to_alog(level);

        strncpy(slog->tag, tag, CLOG_BT_TAG_N_LEN);
        slog->tag[CLOG_BT_TAG_N_LEN] = '\0'; // must terminate
        if(strlen(slog->message) < INT32_MAX - 1)
        {
            slog->length = strlen(slog->message) + 1;
        }
        else
        {
            slog->length = 0;
        }
        CLOG_INFO_LOG("%d clog_get_seriallog_header(%s, %s, %d)", slog->length, slog->message, tag, level);
    }

    return slog;
}

/**
 * write continuous binary data. (for logdog serial)
 * @param data binary data
 * @param tag log output tag string
 * @param level log level
 * @return 0 if success, -1 otherwise
 */
int clog_write_continuous_binary_level(const int func_id, char* data, const char* tag, const int level) {
    CLOG_INFO_LOG("%s in. func_id=%d", __FUNCTION__, func_id);
    int ret;
    slog_t *slog = clog_get_seriallog_header(data, tag, level);
    if (!slog) {
        ret = -1;
    } else {
        unsigned short buf_size = (unsigned short)(MLD_LOGDOG_SERIAL_HEADER_SIZE + slog->length); 
        ret = clog_write_continuous_binary_level_bufmax(func_id, (const unsigned char *)slog, buf_size, level, CLOG_LOG_SERIAL_SIZE_MAX, CLOG_MUTEX_LOCK_ON);
    }

    return ret;
}

/**
 * write continuous binary data.
 * @param func_id Function type ID
 * @param data binary data
 * @param size binary data size
 * @return 0 if success, -1 otherwise
 */
int clog_write_continuous_binary(const int func_id, const unsigned char* data,
        const unsigned short size) {
    CLOG_INFO_LOG("%s in. func_id=%d", __FUNCTION__, func_id);

    return clog_write_continuous_binary_level_bufmax(func_id, data, size, -1, CLOG_LOG_SIZE_MAX, CLOG_MUTEX_LOCK_ON);
}

/**
 * create JSON object for cyclic log.
 * @return JSON object
 */
clog_json_object_t* clog_create_json_object() {
    CLOG_INFO_LOG("%s in.", __FUNCTION__);

    clog_json_object_t* json_obj = (clog_json_object_t*) malloc(
            sizeof(clog_json_object_t));
    if (!json_obj) {
        CLOG_ERROR_LOG("[%s]cannot allocate memory.", __FUNCTION__);
        return NULL;
    }

    pthread_mutex_lock(&s_mutex);
    json_obj->json_obj = json_object_new_object();
    if (!json_obj->json_obj) {
        CLOG_ERROR_LOG("[%s]failed to create JSON object.", __FUNCTION__);
        free(json_obj);
        pthread_mutex_unlock(&s_mutex);
        return NULL;
    }

    struct json_object* log_array = json_object_new_array();
    if (!log_array) {
        CLOG_ERROR_LOG("[%s]failed to create JSON array.", __FUNCTION__);
        json_object_put(json_obj->json_obj);
        free(json_obj);
        pthread_mutex_unlock(&s_mutex);
        return NULL;
    }

    json_object_object_add(json_obj->json_obj, "logdata", log_array);
    pthread_mutex_unlock(&s_mutex);
    return json_obj;
}

/**
 * release JSON object for cyclic log.
 * @param json_obj JSON object
 */
void clog_release_json_object(clog_json_object_t* json_obj) {
    CLOG_INFO_LOG("%s in. json_obj=%p", __FUNCTION__, json_obj);

    pthread_mutex_lock(&s_mutex);
    if (!json_obj) {
        CLOG_ERROR_LOG("[%s]json_obj is null.", __FUNCTION__);
        pthread_mutex_unlock(&s_mutex);
        return;
    }

    json_object_put(json_obj->json_obj);
    free(json_obj);
    pthread_mutex_unlock(&s_mutex);
}

/**
 * convert JSON object to JSON string.
 * @param json_obj JSON object
 * @return JSON string
 */
const char* clog_to_json_string(const clog_json_object_t* json_obj) {
    CLOG_INFO_LOG("%s in. json_obj=%p", __FUNCTION__, json_obj);

    if (!json_obj) {
        CLOG_ERROR_LOG("[%s]json_obj is null.", __FUNCTION__);
        return NULL;
    }

    pthread_mutex_lock(&s_mutex);
    const char* json_str = json_object_to_json_string(json_obj->json_obj);
    pthread_mutex_unlock(&s_mutex);
    if (!json_str || !strcmp(json_str, "null")) {
        CLOG_ERROR_LOG("[%s]failed to convert to JSON string.", __FUNCTION__);
        return NULL;
    }
    CLOG_INFO_LOG("converted JSON string=%s", json_str);
    return json_str;
}

/**
 * add string data to JSON object.
 * @param json_obj JSON object
 * @param size content size
 * @param content content
 */
int clog_add_string_data(clog_json_object_t* json_obj,
        const unsigned short size, const char* content) {
    if (!content) {
        CLOG_ERROR_LOG("[%s]content is null.", __FUNCTION__);
        return -1;
    }

    CLOG_INFO_LOG("%s in. json_obj=%p, size=%d, content=\"%s\"",
            __FUNCTION__, json_obj, size, content);

    CLOG_CHECK_CLOG_JSON_OBJ(json_obj);

    if (size > CLOG_STRING_SIZE_MAX) {
        CLOG_ERROR_LOG("[%s]given size parameter is too large. size=%d",
                __FUNCTION__, size);
        return -1;
    }

    pthread_mutex_lock(&s_mutex);
    struct json_object* param_obj = json_object_new_object();
    if (!param_obj) {
        CLOG_ERROR_LOG("[%s]param_obj is null.", __FUNCTION__);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    clog_add_size(param_obj, size);
    struct json_object* content_obj = json_object_new_string(content);
    if (!content_obj) {
        CLOG_ERROR_LOG("[%s]content_obj is null.", __FUNCTION__);
        json_object_put(param_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    json_object_object_add(param_obj, "content", content_obj);
    if (clog_add_param_to_log_array(json_obj, param_obj)) {
        CLOG_ERROR_LOG("[%s]cannot add param to log array.", __FUNCTION__);
        json_object_put(param_obj);
        json_object_put(content_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    pthread_mutex_unlock(&s_mutex);
    return 0;
}

/**
 * add int64_t data to JSON object.
 * @param json_obj JSON object
 * @param content content
 */
int clog_add_int64_data(clog_json_object_t* json_obj, const int64_t content) {
    CLOG_INFO_LOG("%s in. json_obj=%p, content=%" PRId64 "", __FUNCTION__,
            json_obj, content);

    CLOG_CHECK_CLOG_JSON_OBJ(json_obj);

    pthread_mutex_lock(&s_mutex);
    struct json_object* param_obj = json_object_new_object();
    if (!param_obj) {
        CLOG_ERROR_LOG("[%s]param_obj is null.", __FUNCTION__);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    clog_add_size(param_obj, 8);
    struct json_object* content_obj = json_object_new_int64(content);
    if (!content_obj) {
        CLOG_ERROR_LOG("[%s]content_obj is null.", __FUNCTION__);
        json_object_put(param_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    json_object_object_add(param_obj, "content", content_obj);
    if (clog_add_param_to_log_array(json_obj, param_obj)) {
        CLOG_ERROR_LOG("[%s]cannot add param to log array.", __FUNCTION__);
        json_object_put(param_obj);
        json_object_put(content_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    pthread_mutex_unlock(&s_mutex);
    return 0;
}

/**
 * add uint64_t data to JSON object.
 * @param json_obj JSON object
 * @param content content
 */
int clog_add_uint64_data(clog_json_object_t* json_obj,
        const uint64_t content) {
    CLOG_INFO_LOG("%s in. json_obj=%p, content=%" PRIu64 "", __FUNCTION__,
            json_obj, content);

    CLOG_CHECK_CLOG_JSON_OBJ(json_obj);

    pthread_mutex_lock(&s_mutex);
    struct json_object* param_obj = json_object_new_object();
    if (!param_obj) {
        CLOG_ERROR_LOG("[%s]param_obj is null.", __FUNCTION__);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    clog_add_size(param_obj, 8);
    struct json_object* content_obj = json_object_new_int64(content);
    if (!content_obj) {
        CLOG_ERROR_LOG("[%s]content_obj is null.", __FUNCTION__);
        json_object_put(param_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    json_object_object_add(param_obj, "content", content_obj);
    if (clog_add_param_to_log_array(json_obj, param_obj)) {
        CLOG_ERROR_LOG("[%s]cannot add param to log array.", __FUNCTION__);
        json_object_put(param_obj);
        json_object_put(content_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    pthread_mutex_unlock(&s_mutex);
    return 0;
}

/**
 * add int data to JSON object.
 * @param json_obj JSON object
 * @param content content
 */
int clog_add_int32_data(clog_json_object_t* json_obj, const int content) {
    CLOG_INFO_LOG("%s in. json_obj=%p, content=%d", __FUNCTION__,
            json_obj, content);

    CLOG_CHECK_CLOG_JSON_OBJ(json_obj);

    pthread_mutex_lock(&s_mutex);
    struct json_object* param_obj = json_object_new_object();
    if (!param_obj) {
        CLOG_ERROR_LOG("[%s]param_obj is null.", __FUNCTION__);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    clog_add_size(param_obj, 4);
    struct json_object* content_obj = json_object_new_int(content);
    if (!content_obj) {
        CLOG_ERROR_LOG("[%s]content_obj is null.", __FUNCTION__);
        json_object_put(param_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    json_object_object_add(param_obj, "content", content_obj);
    if (clog_add_param_to_log_array(json_obj, param_obj)) {
        CLOG_ERROR_LOG("[%s]cannot add param to log array.", __FUNCTION__);
        json_object_put(param_obj);
        json_object_put(content_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    pthread_mutex_unlock(&s_mutex);
    return 0;
}

/**
 * add unsigned int data to JSON object.
 * @param json_obj JSON object
 * @param content content
 */
int clog_add_uint32_data(clog_json_object_t* json_obj,
        const unsigned int content) {
    CLOG_INFO_LOG("%s in. json_obj=%p, content=%u", __FUNCTION__,
            json_obj, content);

    CLOG_CHECK_CLOG_JSON_OBJ(json_obj);

    pthread_mutex_lock(&s_mutex);
    struct json_object* param_obj = json_object_new_object();
    if (!param_obj) {
        CLOG_ERROR_LOG("[%s]param_obj is null.", __FUNCTION__);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    clog_add_size(param_obj, 4);
    struct json_object* content_obj = json_object_new_int(content);
    if (!content_obj) {
        CLOG_ERROR_LOG("[%s]content_obj is null.", __FUNCTION__);
        json_object_put(param_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    json_object_object_add(param_obj, "content", content_obj);
    if (clog_add_param_to_log_array(json_obj, param_obj)) {
        CLOG_ERROR_LOG("[%s]cannot add param to log array.", __FUNCTION__);
        json_object_put(param_obj);
        json_object_put(content_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    pthread_mutex_unlock(&s_mutex);
    return 0;
}

/**
 * add short data to JSON object.
 * @param json_obj JSON object
 * @param content content
 */
int clog_add_int16_data(clog_json_object_t* json_obj, const short content) {
    CLOG_INFO_LOG("%s in. json_obj=%p, content=%d", __FUNCTION__,
            json_obj, content);

    CLOG_CHECK_CLOG_JSON_OBJ(json_obj);

    pthread_mutex_lock(&s_mutex);
    struct json_object* param_obj = json_object_new_object();
    if (!param_obj) {
        CLOG_ERROR_LOG("[%s]param_obj is null.", __FUNCTION__);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    clog_add_size(param_obj, 2);
    struct json_object* content_obj = json_object_new_int((int) content);
    if (!content_obj) {
        CLOG_ERROR_LOG("[%s]content_obj is null.", __FUNCTION__);
        json_object_put(param_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    json_object_object_add(param_obj, "content", content_obj);
    if (clog_add_param_to_log_array(json_obj, param_obj)) {
        CLOG_ERROR_LOG("[%s]cannot add param to log array.", __FUNCTION__);
        json_object_put(param_obj);
        json_object_put(content_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    pthread_mutex_unlock(&s_mutex);
    return 0;
}

/**
 * add unsigned short data to JSON object.
 * @param json_obj JSON object
 * @param content content
 */
int clog_add_uint16_data(clog_json_object_t* json_obj,
        const unsigned short content) {
    CLOG_INFO_LOG("%s in. json_obj=%p, content=%u", __FUNCTION__,
            json_obj, content);

    CLOG_CHECK_CLOG_JSON_OBJ(json_obj);

    pthread_mutex_lock(&s_mutex);
    struct json_object* param_obj = json_object_new_object();
    if (!param_obj) {
        CLOG_ERROR_LOG("[%s]param_obj is null.", __FUNCTION__);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    clog_add_size(param_obj, 2);
    struct json_object* content_obj = json_object_new_int((int) content);
    if (!content_obj) {
        CLOG_ERROR_LOG("[%s]content_obj is null.", __FUNCTION__);
        json_object_put(param_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    json_object_object_add(param_obj, "content", content_obj);
    if (clog_add_param_to_log_array(json_obj, param_obj)) {
        CLOG_ERROR_LOG("[%s]cannot add param to log array.", __FUNCTION__);
        json_object_put(param_obj);
        json_object_put(content_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    pthread_mutex_unlock(&s_mutex);
    return 0;
}

/**
 * add char data to JSON object.
 * @param json_obj JSON object
 * @param content content
 */
int clog_add_int8_data(clog_json_object_t* json_obj, const char content) {
    CLOG_INFO_LOG("%s in. json_obj=%p, content=%d", __FUNCTION__,
            json_obj, content);

    CLOG_CHECK_CLOG_JSON_OBJ(json_obj);

    pthread_mutex_lock(&s_mutex);
    struct json_object* param_obj = json_object_new_object();
    if (!param_obj) {
        CLOG_ERROR_LOG("[%s]param_obj is null.", __FUNCTION__);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    clog_add_size(param_obj, 1);
    struct json_object* content_obj = json_object_new_int((int) content);
    if (!content_obj) {
        CLOG_ERROR_LOG("[%s]content_obj is null.", __FUNCTION__);
        json_object_put(param_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    json_object_object_add(param_obj, "content", content_obj);
    if (clog_add_param_to_log_array(json_obj, param_obj)) {
        CLOG_ERROR_LOG("[%s]cannot add param to log array.", __FUNCTION__);
        json_object_put(param_obj);
        json_object_put(content_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    pthread_mutex_unlock(&s_mutex);
    return 0;
}

/**
 * add unsigned char data to JSON object.
 * @param json_obj JSON object
 * @param content content
 */
int clog_add_uint8_data(clog_json_object_t* json_obj,
        const unsigned char content) {
    CLOG_INFO_LOG("%s in. json_obj=%p, content=%u", __FUNCTION__,
            json_obj, content);

    CLOG_CHECK_CLOG_JSON_OBJ(json_obj);

    pthread_mutex_lock(&s_mutex);
    struct json_object* param_obj = json_object_new_object();
    if (!param_obj) {
        CLOG_ERROR_LOG("[%s]param_obj is null.", __FUNCTION__);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    clog_add_size(param_obj, 1);
    struct json_object* content_obj = json_object_new_int((int) content);
    if (!content_obj) {
        CLOG_ERROR_LOG("[%s]content_obj is null.", __FUNCTION__);
        json_object_put(param_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    json_object_object_add(param_obj, "content", content_obj);
    if (clog_add_param_to_log_array(json_obj, param_obj)) {
        CLOG_ERROR_LOG("[%s]cannot add param to log array.", __FUNCTION__);
        json_object_put(param_obj);
        json_object_put(content_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    pthread_mutex_unlock(&s_mutex);
    return 0;
}

/**
 * add double data to JSON object.
 * @param json_obj JSON object
 * @param content content
 */
int clog_add_double_data(clog_json_object_t* json_obj, const double content) {
    CLOG_INFO_LOG("%s in. json_obj=%p, content=%f", __FUNCTION__,
            json_obj, content);

    CLOG_CHECK_CLOG_JSON_OBJ(json_obj);

    pthread_mutex_lock(&s_mutex);
    struct json_object* param_obj = json_object_new_object();
    if (!param_obj) {
        CLOG_ERROR_LOG("[%s]param_obj is null.", __FUNCTION__);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    clog_add_size(param_obj, 8);
    clog_add_isfloat(param_obj, true);
    struct json_object* content_obj = json_object_new_double(content);
    if (!content_obj) {
        CLOG_ERROR_LOG("[%s]content_obj is null.", __FUNCTION__);
        json_object_put(param_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    json_object_object_add(param_obj, "content", content_obj);
    if (clog_add_param_to_log_array(json_obj, param_obj)) {
        CLOG_ERROR_LOG("[%s]cannot add param to log array.", __FUNCTION__);
        json_object_put(param_obj);
        json_object_put(content_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    pthread_mutex_unlock(&s_mutex);
    return 0;
}

/**
 * add float data to JSON object.
 * @param json_obj JSON object
 * @param content content
 */
int clog_add_float_data(clog_json_object_t* json_obj, const float content) {
    CLOG_INFO_LOG("%s in. json_obj=%p, content=%f", __FUNCTION__,
            json_obj, content);

    CLOG_CHECK_CLOG_JSON_OBJ(json_obj);

    pthread_mutex_lock(&s_mutex);
    struct json_object* param_obj = json_object_new_object();
    if (!param_obj) {
        CLOG_ERROR_LOG("[%s]param_obj is null.", __FUNCTION__);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    clog_add_size(param_obj, 4);
    clog_add_isfloat(param_obj, true);
    struct json_object* content_obj = json_object_new_double(
            (double) content);
    if (!content_obj) {
        CLOG_ERROR_LOG("[%s]content_obj is null.", __FUNCTION__);
        json_object_put(param_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    json_object_object_add(param_obj, "content", content_obj);
    if (clog_add_param_to_log_array(json_obj, param_obj)) {
        CLOG_ERROR_LOG("[%s]cannot add param to log array.", __FUNCTION__);
        json_object_put(param_obj);
        json_object_put(content_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    pthread_mutex_unlock(&s_mutex);
    return 0;
}

/**
 * add boolean data to JSON object.
 * @param json_obj JSON object
 * @param content content
 */
int clog_add_boolean_data(clog_json_object_t* json_obj, const int content) {
    CLOG_INFO_LOG("%s in. json_obj=%p, content=%d", __FUNCTION__,
            json_obj, content);

    CLOG_CHECK_CLOG_JSON_OBJ(json_obj);

    pthread_mutex_lock(&s_mutex);
    struct json_object* param_obj = json_object_new_object();
    if (!param_obj) {
        CLOG_ERROR_LOG("[%s]param_obj is null.", __FUNCTION__);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    clog_add_size(param_obj, 1);
    struct json_object* content_obj = json_object_new_boolean(content);
    if (!content_obj) {
        CLOG_ERROR_LOG("[%s]content_obj is null.", __FUNCTION__);
        json_object_put(param_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    json_object_object_add(param_obj, "content", content_obj);
    if (clog_add_param_to_log_array(json_obj, param_obj)) {
        CLOG_ERROR_LOG("[%s]cannot add param to log array.", __FUNCTION__);
        json_object_put(param_obj);
        json_object_put(content_obj);
        pthread_mutex_unlock(&s_mutex);
        return -1;
    }
    pthread_mutex_unlock(&s_mutex);
    return 0;
}

//====================================
// inner function
//====================================
/**
 * parse JSON data.
 * @param json_obj JSON object which contains output log information
 * @param logdata buffer where Cyclic log is written
 * @param logcat_str string output to logcat. it's used only developing phase
 * @return 0 if success, -1 otherwise
 */
#ifndef CLOG_DEVELOPING_PHASE
static int clog_parse_json_data(struct json_object* json_obj, char* logdata) {
#else
static int clog_parse_json_data(struct json_object* json_obj, char* logdata,
        char* logcat_str) {
#endif
#ifndef CLOG_DEVELOPING_PHASE
    if (!json_obj || !logdata) {
        return -1;
    }
#else
    if (!json_obj || !logdata || !logcat_str) {
        return -1;
    }
#endif

    char* wp = logdata;
    struct json_object* log_obj;
    if (!json_object_object_get_ex(json_obj, "logdata", &log_obj)) {
        CLOG_ERROR_LOG("[%s]failed to get \"logdata\" array.", __FUNCTION__);
        return -1;
    }
    if (json_object_get_type(log_obj) == json_type_array) {
        int num = json_object_array_length(log_obj);
        for (int i = 0; i < num; i++) {
            int size;
            struct json_object* param_obj = json_object_array_get_idx(log_obj,
                    i);

            // get size from JSON object
            struct json_object* size_obj;
            if (!json_object_object_get_ex(param_obj, "size", &size_obj)) {
                CLOG_ERROR_LOG("[%s]failed to get \"size\" object.",
                        __FUNCTION__);
                return -1;
            }
            if (json_object_get_type(size_obj) != json_type_int) {
                CLOG_ERROR_LOG("[%s]\"size\" object is not integer.",
                        __FUNCTION__);
                return -1;
            }
            size = json_object_get_int(size_obj);

            // isfloat ?
            bool isfloat = false;
            struct json_object* isfloat_obj = nullptr;
            if (json_object_object_get_ex(param_obj, "isfloat", &isfloat_obj)) {
                if (json_object_get_type(isfloat_obj) == json_type_boolean) {
                    isfloat = json_object_get_boolean(isfloat_obj);
                }
            }

            // size check
            if ((size > 0) && (wp - logdata) < (INT_MAX - size)) {
                if ((wp - logdata) + size > CLOG_LOG_SIZE_MAX) {
                    CLOG_ERROR_LOG("[%s]data size is too long.", __FUNCTION__);
                    return -1;
                }
            } else {
                CLOG_ERROR_LOG("[%s] size < 0 or addition operation is overflow.",
                        __FUNCTION__);
                return -1;
            }

            // get content
            struct json_object* content_obj;
            if (!json_object_object_get_ex(param_obj, "content",
                    &content_obj)) {
                CLOG_ERROR_LOG("[%s]failed to get \"content\" object.",
                        __FUNCTION__);
                return -1;
            }
#ifndef CLOG_DEVELOPING_PHASE
            if (clog_parse_content(content_obj, wp, size, isfloat)) {
#else
            if (clog_parse_content(content_obj, wp, size, isfloat, logcat_str)) {
#endif
                CLOG_ERROR_LOG("[%s]failed to parse \"content\" object.",
                        __FUNCTION__);
                return -1;
            }
            wp += size;
        }
    } else {
        CLOG_ERROR_LOG("[%s]\"logdata\" object is not array.", __FUNCTION__);
        return -1;
    }

    return (int) (wp - logdata);
}

/**
 * parse content.
 * @param content_obj JSON object whose key is "content"
 * @param dst buffer pointer used to write binary data
 * @param logcat_str string output to logcat. it's used only developing phase
 * @return 0 if success, -1 otherwise
 */
#ifndef CLOG_DEVELOPING_PHASE
static int clog_parse_content(struct json_object* content_obj, char* dst, const int size, bool isfloat) {
#else
static int clog_parse_content(struct json_object* content_obj, char* dst,
        const int size, bool isfloat, char* logcat_str) {
#endif
#ifndef CLOG_DEVELOPING_PHASE
    if (!content_obj || !dst) {
        return -1;
    }
#else
    if (!content_obj || !dst || !logcat_str) {
        return -1;
    }
#endif

    char chardata;
    short shortdata;
    int intdata;
    int64_t int64data;
    float floatdata;
    double doubledata;
    char booleandata;
#ifdef CLOG_DEVELOPING_PHASE
    char tmpstr[CLOG_STRING_SIZE_MAX];
#endif
    enum json_type type = json_object_get_type(content_obj);
    if (type == json_type_int && isfloat) {
        type = json_type_double;
    }

    if (type == json_type_int) {
        if(size == 8) {
            int64data = json_object_get_int64(content_obj);
        } else {
            intdata = json_object_get_int(content_obj);
        }

        if (size == 1) {
            chardata = (char) intdata;
            memcpy(dst, &chardata, (size_t) size);
        } else if (size == 2) {
            shortdata = (short) intdata;
            memcpy(dst, &shortdata, (size_t) size);
        } else if (size == 4) {
            memcpy(dst, &intdata, (size_t) size);
        } else if (size == 8) {
            memcpy(dst, &int64data, (size_t) size);
        } else {
            CLOG_ERROR_LOG("[%s]illegal size. size=%d", __FUNCTION__, size);
            return -1;
        }
#ifdef CLOG_DEVELOPING_PHASE
        if(size < 8) {
            snprintf(tmpstr, CLOG_STRING_SIZE_MAX, ":%d", intdata);
            strcat(logcat_str, tmpstr);
        } else {
            snprintf(tmpstr, CLOG_STRING_SIZE_MAX, ":%"PRId64"", int64data);
            strcat(logcat_str, tmpstr);
        }
#endif
    } else if (type == json_type_double) {
        doubledata = json_object_get_double(content_obj);
        if (size == 4) {
            floatdata = (float) doubledata;
            memcpy(dst, &floatdata, (size_t) size);
        } else if (size == 8) {
            memcpy(dst, &doubledata, (size_t) size);
        } else {
            CLOG_ERROR_LOG("[%s]illegal size. size=%d", __FUNCTION__, size);
            return -1;
        }
#ifdef CLOG_DEVELOPING_PHASE
        snprintf(tmpstr, CLOG_STRING_SIZE_MAX, ":%f", doubledata);
        strcat(logcat_str, tmpstr);
#endif
    } else if (type == json_type_boolean) {
        booleandata = (char) json_object_get_boolean(content_obj);
        if (size == 1) {
            memcpy(dst, &booleandata, (size_t) size);
        } else {
            CLOG_ERROR_LOG("[%s]illegal size. size=%d", __FUNCTION__, size);
            return -1;
        }
#ifdef CLOG_DEVELOPING_PHASE
        snprintf(tmpstr, CLOG_STRING_SIZE_MAX, ":%s",
                booleandata ? "true" : "false");
        strcat(logcat_str, tmpstr);
#endif
    } else if (type == json_type_string) {
        if (size <= CLOG_STRING_SIZE_MAX) {
            strncpy(dst, json_object_get_string(content_obj), (size_t) size);
        } else {
            CLOG_ERROR_LOG("[%s]illegal size. size=%d", __FUNCTION__, size);
            return -1;
        }
#ifdef CLOG_DEVELOPING_PHASE
        snprintf(tmpstr, CLOG_STRING_SIZE_MAX, ":%s",
                json_object_get_string(content_obj));
        strcat(logcat_str, tmpstr);
#endif
    } else {
        CLOG_ERROR_LOG("[%s]unknown type", __FUNCTION__);
        return -1;
    }

    return 0;
}

/**
 * inner function which just add size to JSON object.
 * @param param_obj JSON object for parameter
 * @param size size of the parameter
 */
static void clog_add_size(struct json_object* param_obj,
        const unsigned short size) {
    if (!param_obj) {
        return;
    }
    struct json_object* size_obj = json_object_new_int(size);
    if (size_obj) {
        json_object_object_add(param_obj, "size", size_obj);
    }
}

/**
 * inner function which just add isfloat flag.
 * @param param_obj JSON object for parameter
 * @param isfloat true if float, double
 */
static void clog_add_isfloat(struct json_object* param_obj, bool isfloat) {
    if (!param_obj) {
        return;
    }
    struct json_object* size_obj = json_object_new_boolean(isfloat ? 1 : 0);
    if (size_obj) {
        json_object_object_add(param_obj, "isfloat", size_obj);
    }
}

/**
 * add parameter to JSON array of logdata.
 * @param json_obj JSON object which contains "logdata" array
 * @param param_obj parameter JSON object
 * @return 0 if success, -1 otherwise
 */
static int clog_add_param_to_log_array(clog_json_object_t* json_obj, struct json_object* param_obj) {
    if (!json_obj || !param_obj) {
        return -1;
    }
    struct json_object* log_obj;
    if (!json_object_object_get_ex(json_obj->json_obj, "logdata", &log_obj)) {
        CLOG_ERROR_LOG("[%s]cannot find \"logdata\" from given JSON object.",
                __FUNCTION__);
        return -1;
    }
    json_object_array_add(log_obj, param_obj);
    return 0;
}

/**
 * add the information to linked list.
 * @param info function type information
 * @return 0 if success, -1 otherwise
 */
static int clog_add_function_type_info(const clog_function_type_info_t* info) {
    if (!info) {
        return -1;
    }
    clog_function_type_info_t* new_elem;
    new_elem = (clog_function_type_info_t*) malloc(sizeof(clog_function_type_info_t));
    if (!new_elem) {
        return -1;
    }
    memcpy(new_elem, info, sizeof(clog_function_type_info_t));
    new_elem->m_next = NULL;
    if (!s_info_list) {
        s_info_list = new_elem;
        return 0;
    }
    clog_function_type_info_t* last_elem = s_info_list;
    while (last_elem->m_next) {
        last_elem = last_elem->m_next;
    }
    last_elem->m_next = new_elem;
    return 0;
}

/**
 * remove the information from linked list.
 * @param func_id function type ID
 * @return 0 if success, -1 otherwise
 */
static int clog_remove_function_type_info(const int func_id) {
    if (!s_info_list) {
        return -1;
    }
    clog_function_type_info_t* tmp_elem;
    if (s_info_list->m_log_def.id == func_id) {
        tmp_elem = s_info_list;
        s_info_list = tmp_elem->m_next;
        free(tmp_elem);
        return 0;
    }
    clog_function_type_info_t* target_elem = s_info_list;
    while (target_elem->m_next) {
        if (target_elem->m_next->m_log_def.id == func_id) {
            tmp_elem = target_elem->m_next;
            target_elem->m_next = tmp_elem->m_next;
            free(tmp_elem);
            return 0;
        }
        target_elem = target_elem->m_next;
    }
    return -1;
}

/**
 * get the information of given function type id.
 * @param func_id function type id
 * @return function type information
 */
static clog_function_type_info_t* clog_get_function_type_info(const int func_id) {
    clog_function_type_info_t* elem = s_info_list;
    while (elem) {
        if (elem->m_log_def.id == func_id) {
            break;
        }
        elem = elem->m_next;
    }
    return elem;
}

/**
 * add footer data to encoded cyclic log data.
 * @param logdata encoded cyclic logdata
 * @param size log data size
 * @param log_id log ID
 * @param data_type data type (VARIABLE, FIXED, BINARY)
 * @param level log level
 * @return modified log data size
 */
static unsigned short clog_add_footer(char* logdata, unsigned short size,
        const int log_id, const int data_type, const int level) {
    if (!logdata) {
        return 0;
    }

    // add tick
    unsigned int tick;
    struct timespec tp;
    clock_gettime(CLOCK_MONOTONIC_RAW, &tp);
    if((((unsigned int) tp.tv_sec) <  UINT_MAX / 1000) && (((unsigned int) tp.tv_sec) * 1000) < UINT_MAX - (tp.tv_nsec / 1000000))
    {
        tick = (unsigned int) (((unsigned int) tp.tv_sec) * 1000
                + (tp.tv_nsec / 1000000));
        memcpy(logdata + size, &tick, CLOG_TICK_SIZE);
        size += CLOG_TICK_SIZE;
    }
    else
    {
        CLOG_ERROR_LOG("[%s] variable tick is overfow",
                __FUNCTION__);
        return 0;
    }
    //add level
    memcpy(logdata + size, &level, CLOG_LOG_LEVEL_SIZE);
    size += CLOG_LOG_LEVEL_SIZE;

    // add log ID
    memcpy(logdata + size, &log_id, CLOG_LOG_ID_SIZE);
    size += CLOG_LOG_ID_SIZE;

    // add size (only variable)
    // note: in SystemDesign, size is defined as 2 bytes data.
    //       but actually LogViewer reads 4 bytes and use upper 2 bytes as an unsigned short value.
    //       therefore we sets size as if it was an int value.
    if (data_type == CLOG_DATA_TYPE_VARIABLE) {
        int total_size = (int) size + CLOG_RECORD_SIZE;
        memcpy(logdata + size, &total_size, CLOG_RECORD_SIZE);
        size += CLOG_RECORD_SIZE;
    }

    return size;
}

/**
 * write cyclic log backup trigger
 * @param func_id Function type ID
 * @param log_id Log ID
 * @param level log level
 * @return 0 if success, -1 otherwise
 */
int clog_write_backup_trigger(const int func_id, const int log_id, const int level)
{
    CLOG_INFO_LOG("%s in. func_id=%d, log_id=%d", __FUNCTION__, func_id, log_id);
    // initialize
    if (logdog_serial_initialized == -1) {
        int serialId = getFirstFid();
        // int serialId = -101;
        CLOG_INFO_LOG("initialize  %d", serialId);
        logdog_serial_initialized = clog_initialize(serialId, CLOG_MUTEX_LOCK_OFF);
        CLOG_INFO_LOG("initialized %d", serialId);
    }

    clog_function_type_info_t* func_info = clog_get_function_type_info(func_id);
    
    char data[MLD_LOGDOG_SERIAL_MESSAGE_MAX];
    char level_str[CLOG_LEVEL_STR_SIZE_MAX];
    clog_level_to_str(level, level_str);

    int r = snprintf(data, MLD_LOGDOG_SERIAL_MESSAGE_MAX, "<CyclicLog Backup Trigger> Log File Name:[%s], Log Level:[%s], Function ID:[%d], Log ID:[0x%x]"
                        , func_info->m_log_def.filename, level_str, func_id, log_id);
    if (r < 0) {
        data[0] = '\0';
    }
    int size = sizeof(data);

    char buf[MLD_LOGDOG_SERIAL_HEADER_SIZE + MLD_LOGDOG_SERIAL_MESSAGE_MAX];        
    strncpy(buf + MLD_LOGDOG_SERIAL_HEADER_SIZE, data, size);
    buf[MLD_LOGDOG_SERIAL_HEADER_SIZE + size - 1] = '\0';

    int internalLevel = CLOG_LEVEL_INFO;
    slog_t *slog = clog_get_seriallog_header(buf, CLOG_BT_TAG, internalLevel);
    if (!slog) {
        return -1;
    }

    unsigned short buf_size = (unsigned short)(MLD_LOGDOG_SERIAL_HEADER_SIZE + slog->length); 

    int serialId = getFirstFid();
    int ret = clog_write_continuous_binary_level_bufmax(serialId, (const unsigned char *)slog, buf_size, internalLevel, CLOG_LOG_SERIAL_SIZE_MAX, CLOG_MUTEX_LOCK_OFF);
    if (ret < 0) {
        CLOG_INFO_LOG("[%s]failed to write log buffer.", __FUNCTION__);
        return -1;
    }

    return 0;
}

/**
 * write cyclic log data to log buffer.
 * @param func_id Function type ID
 * @param log_id Log ID
 * @param logdata encoded cyclic log data
 * @param size log data size
 * @param fd file descriptor
 * @param backup_enabled whether backup is enabled or not
 * @param level log level
 * @return 0 if success, -1 otherwise
 */
static int clog_write_data(const int func_id, const int log_id, const char* logdata, const unsigned short size,
        const int fd, const int backup_enabled, const int level) {
    if (!logdata) {
        return -1;
    }

#ifdef CLOG_DEBUG_ON
    CLOG_INFO_LOG("dump logdata...");
    clog_dump_data(logdata, size);
#endif

    if (write(fd, logdata, (size_t) size) < 0) {
        CLOG_ERROR_LOG("[%s]failed to write log buffer.", __FUNCTION__);
        return -1;
    }

    if (backup_enabled) {

        clog_write_backup_trigger(func_id, log_id, level);

        CLOG_INFO_LOG("[%s]invoke trigger to backup. level=%d", __FUNCTION__,
                level);
        if (ioctl(fd, MLD_BACKUP_REQUEST, func_id)) {
            CLOG_ERROR_LOG("[%s]failed to invoke log backup trigger.",
                    __FUNCTION__);
            return -1;
        }
    }

    return 0;
}

#ifdef CLOG_DEBUG_ON
/**
 * dump binary data.
 * @param data binary data
 * @param size binary data size
 */
static void clog_dump_data(const char* data, const int size) {
    if (!data) {
        return;
    }

    char logstr[CLOG_STRING_SIZE_MAX];
    logstr[0] = 0;
    int i;
    for (i = 0; i < size; i++) {
        char tmpstr[4];
        sprintf(tmpstr, "%02X ", (unsigned char) data[i]);
        strcat(logstr, tmpstr);
        if (i % 16 == 15) {
            CLOG_INFO_LOG("%s", logstr);
            logstr[0] = 0;
        }
    }
    if (i % 16) {
        CLOG_INFO_LOG("%s", logstr);
    }
}
#endif
