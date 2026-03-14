/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "logdogcyclic.h"

int m_return = RETURN_TRUE;

void set_Ret(const int ret) {
     m_return = ret;
}

/**
 * initialize cyclic loglib.
 * @param func_id Function type ID
 * @param do_lock do pthread_mutex_lock()
 * @return 0 if success, -1 otherwise
 */
int clog_initialize(const int func_id, const int do_lock) {
    if(m_return == RETURN_FALSE_INIT) {
        return -1;
    } else {
        return 0;
    }
}

/**
 * write continuous binary data. (for logdog serial)
 * @param data binary data
 * @param tag log output tag string
 * @param level log level
 * @return 0 if success, -1 otherwise
 */
int clog_write_continuous_binary_level(const int func_id, char* data, const char* tag, const int level) {
    if (m_return == RETURN_FALSE_WRITE){
        return -1;
    } else {
        return 0;
    }
}
