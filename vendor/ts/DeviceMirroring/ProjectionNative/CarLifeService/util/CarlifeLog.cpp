/////////////////////////////////////////////////////////////////
/// Copyright (C) 2018-2018 ThunderSoft Co., Ltd.
/// All rights reserved.
/////////////////////////////////////////////////////////////////
/// @file     CarlifeLog.cpp
/// @brief    Carlife log
/// @details  Carlife log
/// @version 1.0
/// @author  hemingxuan
/// @date    2020-03-06
/////////////////////////////////////////////////////////////////
/// Edit History
/// -----------------------------------------------------------
/// DATE                     NAME          DESCRIPTION
/// 2020-03-06               heminguxna        Create.
/////////////////////////////////////////////////////////////////
#include "CarlifeLog.h"
#include <stdarg.h>
#include <stdio.h>
#include <time.h>
#include <string.h>
#ifdef __ANDROID__
#include <android/log.h>
#endif

#include "CarlifeLogdog.h"

#define LOG_CARLIFE_TAG "carlife_native"

#define TIME_BUF_SIZE 128

#define CARLIFE_LOG_ERROR 0
#define CARLIFE_LOG_WARN 1
#define CARLIFE_LOG_INFO 2
#define CARLIFE_LOG_DEBUG 3

#define PRINT_LOGDOG

int CarlifeLog::s_LogLevel = CARLIFE_LOG_DEBUG;

void CarlifeLog::e(const char *format, ...) {
    if (s_LogLevel >= CARLIFE_LOG_ERROR) {
        va_list vas;
        va_start(vas, format);
#ifdef __ANDROID__
        __android_log_vprint(ANDROID_LOG_ERROR, LOG_CARLIFE_TAG, format, vas);
#else
        char buf[TIME_BUF_SIZE];
        getSystemTime(buf);
        fprintf(stderr, RED "%s[Thread-%ld][ERROR]" NONE, buf, (int64_t)pthread_self());
        vfprintf(stderr, format, vas);
#endif

#ifdef PRINT_LOGDOG
        // Logdog does not allow log output with error level
        carlife_print_logdog(ID_IAPSERVICE, _LOG_LEVEL_WARN, format, vas);
#endif  // PRINT_LOGDOG

        va_end(vas);
    }
}

void CarlifeLog::w(const char *format, ...) {
    if (s_LogLevel >= CARLIFE_LOG_WARN) {
        va_list vas;
        va_start(vas, format);
#ifdef __ANDROID__
        __android_log_vprint(ANDROID_LOG_WARN, LOG_CARLIFE_TAG, format, vas);
#else
        char buf[TIME_BUF_SIZE];
        getSystemTime(buf);
        fprintf(stderr, YELLOW "%s[Thread-%ld][WARN]" NONE, buf, (int64_t)pthread_self());
        vfprintf(stderr, format, vas);
#endif

#ifdef PRINT_LOGDOG
        carlife_print_logdog(ID_IAPSERVICE, _LOG_LEVEL_WARN, format, vas);
#endif  // PRINT_LOGDOG
        va_end(vas);
    }
}

void CarlifeLog::i(const char *format, ...) {
    if (s_LogLevel >= CARLIFE_LOG_INFO) {
        va_list vas;
        va_start(vas, format);
#ifdef __ANDROID__
        __android_log_vprint(ANDROID_LOG_INFO, LOG_CARLIFE_TAG, format, vas);
#else
        char buf[TIME_BUF_SIZE];
        getSystemTime(buf);
        fprintf(stderr, GREEN "%s[Thread-%ld][INFO]" NONE, buf, (int64_t)pthread_self());
        vfprintf(stderr, format, vas);
#endif

#ifdef PRINT_LOGDOG
        carlife_print_logdog(ID_IAPSERVICE, _LOG_LEVEL_INFO, format, vas);
#endif  // PRINT_LOGDOG
        va_end(vas);
    }
}

void CarlifeLog::d(const char *format, ...) {
    if (s_LogLevel >= CARLIFE_LOG_DEBUG) {
        va_list vas;
        va_start(vas, format);
#ifdef __ANDROID__
        __android_log_vprint(ANDROID_LOG_DEBUG, LOG_CARLIFE_TAG, format, vas);
#else
        vfprintf(stderr, format, vas);
#endif

#ifdef PRINT_LOGDOG
        carlife_print_logdog(ID_IAPSERVICE, _LOG_LEVEL_DEBUG, format, vas);
#endif  // PRINT_LOGDOG
        va_end(vas);
    }
}

void CarlifeLog::getSystemTime(char *timebuf) {
    if (timebuf == NULL) {
        return;
    }

    struct timeval now;

    time_t nowTT;

    struct tm *nowTM, retTM;

    char buf[TIME_BUF_SIZE] = {0};

    gettimeofday(&now, NULL);

    nowTT = now.tv_sec;

    nowTM = localtime_r(&nowTT, &retTM);

    if (nowTM == NULL) {
        return;
    }

    snprintf(buf, sizeof(buf), "%d-%d-%d %d:%d:%d:%ld", nowTM->tm_year, nowTM->tm_mon,
             nowTM->tm_mday, nowTM->tm_hour, nowTM->tm_min, nowTM->tm_sec, now.tv_usec % 1000000);

    strncpy(timebuf, buf, strlen(buf));
}
