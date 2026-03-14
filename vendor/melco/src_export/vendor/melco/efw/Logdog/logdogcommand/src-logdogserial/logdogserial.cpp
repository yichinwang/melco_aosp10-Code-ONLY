/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "logdogserial"

#include <cstring>
#include <csignal>

#include <iostream>
#include <map>

#include <unistd.h>
#include <sys/stat.h>
#include <grp.h>
#include <pwd.h>

#include <log/log.h>

#include "logdogdriverserial.h"
#include "commandinternal.h"

#define LDSC_DCMD MLD_LOGDOG_SERIAL_DCMD_FILE
#define LDSC_PIDS MLD_LOGDOG_SERIAL_PIDS_PATH

#define LDSC_ERROR_MSG_PREFIX "logdogserial:"

/*
 * Note: also accepts 0-9 priorities
 * returns ANDROID_LOG_UNKNOWN if the character is unrecognized
 */
android_LogPriority filterCharToPri(char c) {
  android_LogPriority pri;
  c = tolower(c);
  if (c >= '0' && c <= '9') {
    if (c >= ('0' + ANDROID_LOG_SILENT)) {
      pri = ANDROID_LOG_VERBOSE;
    } else {
      pri = (android_LogPriority)(c - '0');
    }
  } else if (c == 'v') {
    pri = ANDROID_LOG_VERBOSE;
  } else if (c == 'd') {
    pri = ANDROID_LOG_DEBUG;
  } else if (c == 'i') {
    pri = ANDROID_LOG_INFO;
  } else if (c == 'w') {
    pri = ANDROID_LOG_WARN;
  } else if (c == 'e') {
    pri = ANDROID_LOG_ERROR;
  } else if (c == 'f') {
    pri = ANDROID_LOG_FATAL;
  } else if (c == 's') {
    pri = ANDROID_LOG_SILENT;
  } else if (c == '*') {
    pri = ANDROID_LOG_DEFAULT;
  } else {
    pri = ANDROID_LOG_UNKNOWN;
  }
  return pri;
}

char filterPriToChar(int32_t pri) {
  switch (pri) {
    /* clang-format off */
    case ANDROID_LOG_VERBOSE: return 'V';
    case ANDROID_LOG_DEBUG:   return 'D';
    case ANDROID_LOG_INFO:    return 'I';
    case ANDROID_LOG_WARN:    return 'W';
    case ANDROID_LOG_ERROR:   return 'E';
    case ANDROID_LOG_FATAL:   return 'F';
    case ANDROID_LOG_SILENT:  return 'S';
    case ANDROID_LOG_DEFAULT:
    case ANDROID_LOG_UNKNOWN:
    default:                  return '?';
    /* clang-format on */
  }
}

typedef mld_logdog_serial_header slog_t;

/**
 * print logdog serial header
 * @param slog serial log
 */
int print_serial_header(slog_t &slog) {
    struct timespec ts {
        slog.sec, slog.nsec
    };
    LDC_DEBUG_LOG("tv_sec=%ld  tv_nsec=%ld", ts.tv_sec, ts.tv_nsec);

    struct tm tm;
    localtime_r(&ts.tv_sec, &tm);

    return printf("%02d-%02d %02d:%02d:%02d.%03ld" " %5d %5d %c %s: ",
        tm.tm_mon + 1,
        tm.tm_mday,
        tm.tm_hour,
        tm.tm_min,
        tm.tm_sec,
        ts.tv_nsec / 1000 / 1000,

        slog.pid,
        slog.tid,
        filterPriToChar(slog.priority),
        slog.tag
        );
}

static bool isColor = false;

/**
 * change console text color
 * @param prio priority
 */
static void changeColor(int prio) {
    switch (prio) {
    case ANDROID_LOG_ERROR:
    case ANDROID_LOG_FATAL:
        printf("\x1b[31m");
        break;
    case ANDROID_LOG_WARN:
        printf("\x1b[33m");
        break;
    case ANDROID_LOG_INFO:
        printf("\x1b[32m");
        break;
    case ANDROID_LOG_DEBUG:
        printf("\x1b[34m");
        break;
    case ANDROID_LOG_VERBOSE:
    default:
        printf("\x1b[0m");
        break;
    }
}

/**
 * print one log
 * @param slog one log
 * @return num of prints
 */
int print_serial(slog_t &slog) {
    int ret = 0;
    const char *msg = slog.message;
    while (*msg) {
        const char *ch = strchrnul(msg, '\n');
        LDC_DEBUG_LOG("strlen: msg=%zu  ch=%zu", strlen(msg), strlen(ch));
        if (isColor) {
            changeColor(slog.priority);
        }
        ret += print_serial_header(slog);
        ret += printf("%.*s\n", (int)(ch-msg), msg);
        if (*ch == '\0') {
            break;
        }
        msg = ch + 1;
    }
    if (isColor) {
        printf("\x1b[0m");
    }
    return ret;
}

/** Filter class */
struct Filters {

    /**
     * match filter
     * @param prio priority
     * @param tag tag
     */
    bool match(int prio, std::string tag) {
        auto filter = filters.find(tag);
        if (filter != filters.end()) {
            return filter->second <= prio;
        }
        return defaultprio <= prio;
    }

    /**
     * add filter
     * @param prio priority
     * @param tag tag
     */
    void add(int prio, std::string tag) {
        if (tag == "*") {
            if (prio == ANDROID_LOG_DEFAULT) {
                defaultprio = ANDROID_LOG_DEBUG;
            } else {
                defaultprio = prio;
            }
            return;
        }

        auto filter = filters.find(tag);
        if (filter == filters.end()) {
            filters.insert(std::make_pair(tag, prio));
        } else {
            filter->second = prio;
        }
    }

private:
    std::map<std::string, int> filters;
    int defaultprio = ANDROID_LOG_DEFAULT;

};

/**
 * read log
 * @param f filters
 * @param fp read fifo
 */
void readLog(Filters &f, FILE *fp) {
    if (fp) {
        int ret = 1;
        while (ret > 0) {
            int32_t size;
            ret = fread(&size, sizeof(size), 1, fp);
            if (ret <= 0) {
                break; // normal end
            }
            LDC_DEBUG_LOG("size: %d", size);
            if((size >= sizeof(slog_t*)) && (size <= INT32_MAX))
            {
                slog_t *slog = (slog_t *)malloc(size);
                if (slog == NULL) {
                    LDC_WARN_LOG("cannot allocate %d", size);
                    break;
                }
                ret = fread(slog, size-sizeof(size), 1, fp);
                if (ret <= 0) {
                    LDC_WARN_LOG("cannot read %d", ret);
                    free(slog);
                    break;
                }
                LDC_DEBUG_LOG("read: %d", size);
                const std::string tag = std::string(slog->tag, MLD_LOGDOG_SERIAL_TAG_LENGTH);
                if (f.match(slog->priority, tag)) {
                    print_serial(*slog);
                } else {
                    LDC_DEBUG_LOG("(filtered) %d %s", slog->priority, tag.c_str());
                }
                free(slog);
            }
            else
            {
                LDC_ERROR_LOG("[%s] size variable over error.", __FUNCTION__);
            }
        }
        fflush(stdout);
    }
}

static int dmode = 0;
static Filters filters;
static int bufferId = 0;

/**
 * parse filter option
 * @param filter filter
 */
void parseFilter(const char filter[]) {
    if (filter != nullptr) {
        LDC_DEBUG_LOG("filter [%s]", filter);
        std::string str(filter);
        const char * collon = strchr(filter, ':');
        if (collon && collon[1]) {
            filters.add(filterCharToPri(collon[1]), str.substr(0, collon-filter));
        } else {
            filters.add(ANDROID_LOG_DEFAULT, str);
        }
    }
}

static bool isVmode = false;

/**
 * parse filter option
 * @param vopt input arg
 * @return true: if vmode
 */
bool parseVOption(const char vopt[]) {
    if (isVmode && vopt && vopt[0]) {
        LDC_DEBUG_LOG("vopt [%s]", vopt);
        isVmode = false;
        if (strncmp("color", vopt, strlen("color")) == 0) {
            isColor = true;
        } else {
        }
        return true;
    }
    return false;
}

/**
 * parse option
 * @param opt input arg
 */
void parseOption(const char opt[]) {
    LDC_DEBUG_LOG("opt [%s]", opt);
    while (char c = *opt++) {
        switch(c) {
        case 'd':
            dmode = 1;
            break;
        case 's':
            parseFilter("*:S");
            break;
        case 'v':
            isVmode = true;
            parseVOption(opt);
            return;
        case 'b':
            bufferId = atoi(&opt[0]);
            break;
        default:
            break;
        }
    }
}

static bool isRunning = false;
static const char *pipepath = NULL;

/**
 * unlink pipepath if created
 */
static void unlinklog() {
    if (pipepath) {
        unlink(pipepath); // signal safe func
        pipepath = NULL;
    }
}

static int sigdebug = 0;

/**
 * signal handler
 * @param signal signal
 */
void signal_handler(int signal) {
    if (std::signal(signal, SIG_DFL) == SIG_ERR) {
        /* error */
    }
    isRunning = false;
    unlinklog(); // for Ctrl-C or SIG
    sigdebug = signal;
}

/**
 * read log and print
 * @param pid pid
 * @return 0:ok -1:error
 */
static int readlogprint(pid_t pid) {
    // send command fifo to logdogd
    FILE *wfp = fopen(LDSC_DCMD, "wb");
    if (wfp) {
        char head = dmode ? 'N' : 'B';
        int ret = fprintf(wfp, "%c%u.%d\n", head, pid, bufferId);
        if (ret >= 0) {
            fflush(wfp);
        }
        fclose(wfp);
    } else {
        LDC_ERROR_LOG("open error " LDSC_DCMD);
        return -1;
    }

    if (pipepath == NULL) {  // not a case, to fix Coverity
        LDC_ERROR_LOG("pipepath not specified");
        return -1;
    }
    // open & read log fifo
    do {
        FILE *fp = fopen(pipepath, "rb");
        if (fp) {
            readLog(filters, fp);
            fclose(fp);
        } else {
            LDC_DEBUG_LOG("fp == NULL");
            if (pipepath) {
                unlinklog();
                return -1;
            }
        }
        LDC_INFO_LOG("reading %d", isRunning);
    } while (isRunning);

    return 0;
}

/**
 * send write pipe message
 * create read pipe
 * @param pid pid
 * @return 0:ok -1:error
 */
static int dologprint(pid_t pid) {
    // prepare read fifo
    char head = dmode ? 'N' : 'B';
    const char dsrv[] = LDSC_PIDS "/%c%u.%d";
    char pipebuf[sizeof(dsrv) + 21];
    snprintf(pipebuf, sizeof(pipebuf), dsrv, head, pid, bufferId);
    LDC_INFO_LOG("dologprint %s", pipebuf);

    // set signal action
    const int sigs[] = { SIGINT, SIGABRT, SIGFPE, SIGILL, SIGSEGV, SIGTERM, SIGHUP, };
    for (int i = 0; i < static_cast<int>(sizeof(sigs) / sizeof(sigs[0])); i++) {
        if (std::signal(sigs[i], signal_handler) == SIG_ERR) {
            LDC_WARN_LOG("cannot set signal %d\n", i);
        }
    }

    int ret = mkfifo(pipebuf, 00420);
    if (ret != 0) {
        LDC_ERROR_LOG("mkfifo error %d %s", ret, pipebuf);
        return ret;
    }
    pipepath = pipebuf;

    ret = readlogprint(pid);

    if (sigdebug != 0) {
        LDC_INFO_LOG("caught signal %d", sigdebug);
    }

    unlinklog(); // for -d or error
    return ret;
}

/**
 * main
 * @param argv argv
 * @return 0:ok -1:error
 */
int main(int /*argc*/, char *argv[]) {
    LDC_INFO_LOG("start");
    int ret = -1;

    const char name[] = "shell";
    struct passwd *pwd = getpwnam(name);
    if (pwd != NULL)
    {
        LDC_INFO_LOG("shell uid %d", pwd->pw_uid);
    }

    const uid_t uid = getuid();
    LDC_INFO_LOG("getuid %d", uid);
    if ((pwd != NULL) && (uid == pwd->pw_uid))
    {
        argv++; // program name
        while (char *arg = *argv++) {
            if (parseVOption(arg)) {
                continue;
            }
            switch (arg[0]) {
            case '-':
                parseOption(arg + 1);
                break;
            default:
                parseFilter(arg);
                break;
            }
        }
        isRunning = !dmode;

        ret = dologprint(getpid());
    }
    else
    {
        printf("%s%s\n", LDSC_ERROR_MSG_PREFIX, LDC_EXECUTION_ERROR_MSG);
    }

    LDC_INFO_LOG("finished %d", ret);
    return ret;
}
