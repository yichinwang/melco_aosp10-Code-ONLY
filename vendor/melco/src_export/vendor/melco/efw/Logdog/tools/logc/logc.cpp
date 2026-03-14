/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <errno.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <unistd.h>

#include <log/log.h>

static const char *PRIO_NAME[ANDROID_LOG_SILENT] = {
    /* clang-format off */
    [ANDROID_LOG_DEBUG] = "d",
    [ANDROID_LOG_INFO] = "i",
    [ANDROID_LOG_WARN] = "w",
    [ANDROID_LOG_ERROR] = "e",
    [ANDROID_LOG_FATAL] = "f",
    /* clang-format on */
};

android_LogPriority name_to_prio(const char *prioName)
{
    unsigned int ret;

    if (!prioName) {
        return ANDROID_LOG_SILENT;
    }

    for (ret = ANDROID_LOG_UNKNOWN; ret < ANDROID_LOG_SILENT; ++ret) {
        const char *p = PRIO_NAME[ret];
        if (p && !strcmp(p, prioName)) {
            return static_cast<android_LogPriority>(ret);
        }
    }

    return ANDROID_LOG_SILENT;
}

void help()
{
    fprintf(stderr, "usage: logc [-p PRI] [-t TAG] [-b BUFF] MESSAGE...\
\
Logs message to logcat.\
\
-p  Use the given priority instead of INFO:\
     d: DEBUG  e: ERROR  f: FATAL  i: INFO  w: WARN\
-t  Use the given tag instead of \"logc\"\
-b  Use the given buffer id instead of LOG_ID_MAIN:\
     main: LOG_ID_MAIN  radio: LOG_ID_RADIO  system: LOG_ID_SYSTEM\
     crash: LOG_ID_CRASH  kernel: LOG_ID_KERNEL\
\
    LOG_ID_EVENTS, LOG_ID_STATS, LOG_ID_SECURITY not supported!!!");
}

int main(int argc, char *argv[])
{
    int opt;
    int prio = ANDROID_LOG_INFO;
    const char *tag = "logc";
    log_id_t bufID = LOG_ID_MAIN;
    const char *text = "";
    while ((opt = getopt(argc, argv, "p:t:b:")) != -1) {
        switch (opt) {
        case 'p':
            prio = name_to_prio(optarg);
            if (prio == ANDROID_LOG_SILENT) {
                help();
                exit(-EINVAL);
            }
            break;

        case 't':
            tag = optarg;
            break;

        case 'b':
            bufID = android_name_to_log_id(optarg);
            if (bufID == LOG_ID_MAX) {
                help();
                exit(-EINVAL);
            }
            break;

        default:
            help();
            exit(-EINVAL);
        }
    }

    if (optind >= argc) {
        help();
        exit(-EINVAL);
    }
    text = argv[optind];

    return __android_log_buf_write(bufID, prio, tag, text);
}
