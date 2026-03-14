/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "tpapplogexportlib"

#include <cstdio>
#include <ctime>
#include <android-base/file.h>

#include "CommonUtil.h"
#include "CyclicLogWrite.h"

namespace mitsubishielectric {
namespace ahu {
namespace tpapplogexportlib {

/**
 * Getting current time string
 *
 * @return current time string
 */
std::string CommonUtil::getCurrentTimeString()
{
    char cTimeString[TLX_UTILS_TIME_LEN];

    struct timespec ts = getCurrentTime();
    struct tm time;
    localtime_r(&ts.tv_sec, &time);

    (void)snprintf(cTimeString, TLX_UTILS_TIME_LEN, "%04d%02d%02d_%02d%02d%02d",
        time.tm_year + 1900, time.tm_mon + 1, time.tm_mday, time.tm_hour, time.tm_min, time.tm_sec);
    return  std::string(cTimeString);
}

/**
 * Getting current time
 *
 * @return current time
 */
struct timespec CommonUtil::getCurrentTime()
{
    struct timespec ts;
    clock_gettime(CLOCK_REALTIME, &ts);

    return ts;
}

} // namespace tpapplogexportlib
} // namespace ahu
} // namespace mitsubishielectric
