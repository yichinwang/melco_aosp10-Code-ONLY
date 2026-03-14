/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include <cstdarg>
#include <cstdio>
#include <cstdlib>
#include <ctime>

#include <fcntl.h>
#include <unistd.h>
#include <sys/types.h>
#include <sys/syscall.h>
#include <pthread.h>

#include "LogdogSerial.h"
#include "logdogdriverserial.h"
#include "logdogdriver.h"
#include "logdogcyclic.h"
#include "BufferIDConfig.h"

namespace mitsubishielectric {
namespace ahu {
namespace logdoglib {

#ifdef NDEBUG
//#define LDS_NO_DEBUG_VERBOSE 1 // debug
#endif

//#define LDS_DEBUG_ON 1 // debug

// macros
#if (defined LDS_DEBUG_ON) && (! defined LDS_NO_DEBUG_VERBOSE)
#define LDS_TAG "LogdogSerial"
#include <log/log.h>
#define LDS_ERROR_LOG(...) __android_log_print(ANDROID_LOG_ERROR, LDS_TAG, __VA_ARGS__)
#define LDS_INFO_LOG(...) __android_log_print(ANDROID_LOG_INFO, LDS_TAG, __VA_ARGS__)
//#define LDS_NO_DEBUG_VERBOSE 1 // debug

#else
#define LDS_ERROR_LOG(...)
#define LDS_INFO_LOG(...)
#endif

struct Locker {
public:
	Locker() {
		pthread_mutex_lock(&s_mutex);
	}
	~Locker() {
		pthread_mutex_unlock(&s_mutex);
	}
private:
 	static pthread_mutex_t s_mutex;
};
pthread_mutex_t Locker::s_mutex = PTHREAD_MUTEX_INITIALIZER;

/**
 * android log priority to cyclic log level
 *
 * @param android log priority
 * @return cyclic log level
 */
static int alogToClog(int prio) {
	int ret;
	switch (prio) {
	case ANDROID_LOGDOG_FATAL:
		ret = CLOG_LEVEL_FATAL;
		break;
	case ANDROID_LOGDOG_ERROR:
		ret = CLOG_LEVEL_ERROR;
		break;
	case ANDROID_LOGDOG_WARN:
		ret = CLOG_LEVEL_WARN;
		break;
	case ANDROID_LOGDOG_INFO:
		ret = CLOG_LEVEL_INFO;
		break;
	case ANDROID_LOGDOG_DEBUG:
		ret = CLOG_LEVEL_DEBUG;
		break;
	case ANDROID_LOGDOG_VERBOSE:
	default:
		ret = CLOG_LEVEL_VERBOSE;
		break;
	}
	return ret;
}

typedef mld_logdog_serial_header slog_t;

#define TAG_N_LEN (sizeof(slog_t::tag) - 1)

/**
 * print text from data
 *
 * @param prio log level
 * @param tag log output tag string
 * @param buf write buffer (must include header's buffer, message must null terminate)
 * @return The number of bytes written.
 */
static int logSerial(int buffId, int prio, const char *tag, char *buf) {
	LDS_INFO_LOG("logSerial %s", tag);
	
#ifdef LDS_NO_DEBUG_VERBOSE
	if (prio <= ANDROID_LOGDOG_DEBUG) {
		return 0;
	}
#endif

	if (!isBuffIdExist(buffId)) {
		LDS_ERROR_LOG("[%s]invalid buffId=%d", __FUNCTION__, buffId);
		return -1;
	}

	int fid = buffIdToFuncId(buffId);
	int ret = clog_initialize(fid, CLOG_MUTEX_LOCK_ON);
	if (ret < 0) {
		LDS_ERROR_LOG("initialization failed");
		return -1;
	}

	ret = clog_write_continuous_binary_level(fid, buf, tag, alogToClog(prio));
	if (ret < 0) {
		LDS_ERROR_LOG("[%s]failed to write log buffer.", __FUNCTION__);
		return -1;
	}
	return ret;
}

/**
Alternative method for __android_log_print,
It uses to write a formatted string to the logcat
*/
int __android_logdog_print(int prio, const char *tag, const char *fmt,...) {
	LDS_INFO_LOG("__android_logdog_print");

	va_list ap;
	va_start(ap, fmt);
	int ret = __android_logdog_vprint(prio, tag, fmt, ap);
	va_end(ap);
	return ret;
}

/**
Alternative method for __android_log_print,
It uses to write a formatted string to the logcat
*/
int __android_logdog_ext_print(int buffId, int prio, const char *tag, const char *fmt,...) {
	LDS_INFO_LOG("__android_logdog_print");

	va_list ap;
	va_start(ap, fmt);
	int ret = __android_logdog_ext_vprint(buffId, prio, tag, fmt, ap);
	va_end(ap);
	return ret;
}

/**
Alternative method for __android_log_vprint, It uses to write a formatted string to the logcat
*/
int __android_logdog_vprint(int prio, const char *tag, const char *fmt, va_list ap) {
	LDS_INFO_LOG("__android_logdog_vprint");

	//return __android_log_vprint(prio,tag,fmt,ap);

	if (!tag) {
		return -1;
	}
	if (!fmt) {
		return -1;
	}

	char buf[MLD_LOGDOG_SERIAL_HEADER_SIZE + MLD_LOGDOG_SERIAL_MESSAGE_MAX];
	vsnprintf(buf + MLD_LOGDOG_SERIAL_HEADER_SIZE, MLD_LOGDOG_SERIAL_MESSAGE_MAX, fmt, ap);
	buf[sizeof(buf) - 1] = '\0'; // maybe not need
	return logSerial(0, prio, tag, buf);
}

/**
Alternative method for __android_log_vprint, It uses to write a formatted string to the logcat
*/
int __android_logdog_ext_vprint(int buffId, int prio, const char *tag, const char *fmt, va_list ap) {
	LDS_INFO_LOG("__android_logdog_vprint");

	//return __android_log_vprint(prio,tag,fmt,ap);

	if (!tag) {
		return -1;
	}
	if (!fmt) {
		return -1;
	}

	char buf[MLD_LOGDOG_SERIAL_HEADER_SIZE + MLD_LOGDOG_SERIAL_MESSAGE_MAX];
	(void)vsnprintf(buf + MLD_LOGDOG_SERIAL_HEADER_SIZE, MLD_LOGDOG_SERIAL_MESSAGE_MAX, fmt, ap);
	buf[sizeof(buf) - 1] = '\0'; // maybe not need
	return logSerial(buffId, prio, tag, buf);
}

/**
Alternative method for __android_log_write, It uses to write a formatted string to the logcat
*/
int __android_logdog_write(int prio, const char *tag, const char *text) {
	LDS_INFO_LOG("__android_logdog_write");

	if (!text) {
		return -1;
	}

	return __android_logdog_print(prio, tag, text);
}

/**
Alternative method for __android_log_write, It uses to write a formatted string to the logcat
*/
int __android_logdog_ext_write(int buffId, int prio, const char *tag, const char *text) {
	LDS_INFO_LOG("__android_logdog_write");

	if (!text) {
		return -1;
	}

	return __android_logdog_ext_print(buffId, prio, tag, text);
}
}
}
}
