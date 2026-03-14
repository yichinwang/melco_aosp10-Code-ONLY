#include <log/log.h>
#include <string.h>
#include <errno.h>

struct logger
{
};

struct logger_list
{
};

static const char* LOG_NAME[LOG_ID_MAX] = {
    [LOG_ID_MAIN] = "main",
    [LOG_ID_RADIO] = "radio",
    [LOG_ID_EVENTS] = "events",
    [LOG_ID_SYSTEM] = "system",
    [LOG_ID_CRASH] = "crash",
    [LOG_ID_STATS] = "stats",
    [LOG_ID_SECURITY] = "security",
    [LOG_ID_KERNEL] = "kernel",
};


log_id_t android_name_to_log_id(const char* logName)
{
    if (!logName) {
        return LOG_ID_MAX;
    }

    for (int i = LOG_ID_MIN; i < LOG_ID_MAX; i++) {
        if (!strcmp(LOG_NAME[i], logName)) {
            return (log_id_t)i;
        }
    }

    return LOG_ID_MAX;
}

int android_logger_set_log_size(struct logger* logger, unsigned long size)
{
    return -ENODEV;
}

struct logger_list* android_logger_list_alloc(int mode, unsigned int tail, pid_t pid)
{
    return nullptr;
}

struct logger* android_logger_open(struct logger_list* logger_list, log_id_t id)
{
    return nullptr;
}

void android_logger_free(struct logger* logger)
{
}

void android_logger_list_free(struct logger_list* logger_list)
{
}

int android_logger_list_read(struct logger_list* logger_list, struct log_msg* log_msg)
{
    return -EAGAIN;
}
