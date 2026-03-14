/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/*******************************************************************************
 * \file sxm_pal_time.c
 * \author Alexander Pylchagin
 * \date 11/17/2018
 * 
 * PAL Time related implementation
 * 
 *******************************************************************************/

#if defined(WIN32)
#   include <time.h>
#   include <sys/timeb.h>
#   include <Windows.h>
#else
#   include <time.h>
#   include <unistd.h>
#endif

#include "sxm_pal_posix.h"

#define MS_PER_SEC      1000ULL //!< 1000ms in second
#define US_PER_MS       1000ULL //!< 1000 microseconds in second
#define HNS_PER_US      10ULL   //!< HNS = hundred-nanoseconds (e.g., 1 hns = 100 ns)
#define NS_PER_US       1000ULL
#define HNS_PER_SEC     (MS_PER_SEC * US_PER_MS * HNS_PER_US)
#define NS_PER_HNS      (100ULL)    //!< NS = nanoseconds
#define NS_PER_SEC      (MS_PER_SEC * US_PER_MS * NS_PER_US)

/***************************************************************************//**
* This function returns current time for time difference calculations only
*
* \param[in] type clock type
* \param[out] pTime pointer to timeout structure which will get populated.
*
*******************************************************************************/
void sxm_clock_gettime(SXMPALClockType type, SXMTimeSpec *pTime) {
    if (pTime != NULL) {
#if defined(WIN32)
        if (type == SXM_PAL_CLOCK_MONO) {
            SXM_PAL_BOOL bCollected = SXM_PAL_FALSE;
            LARGE_INTEGER liFrequency;
            if (QueryPerformanceFrequency(&liFrequency) == TRUE) {
                LARGE_INTEGER liCount;
                if ((liFrequency.QuadPart > 0) && (QueryPerformanceCounter(&liCount) == TRUE)) {
                    pTime->tv_sec = liCount.QuadPart / liFrequency.QuadPart;
                    /* Calculate the nanoseconds */
                    pTime->tv_nsec =
                        (long)(((liCount.QuadPart % liFrequency.QuadPart) * SXM_PAL_MICROSEC_PER_SEC) / liFrequency.QuadPart) * SXM_PAL_NANOSEC_PER_MICROSEC;
                    bCollected = SXM_PAL_TRUE;
                }
            }
            /* If the high-performance timer is not working let's use the 
             * old fashion way via ticks counter
             */
            if (bCollected == SXM_PAL_FALSE) {
    #if defined(__MINGW32__) || defined(__MINGW64__)
                const DWORD ticks = GetTickCount();
                pTime->tv_sec = ticks / (DWORD)SXM_PAL_MILLISEC_PER_SEC;
                pTime->tv_nsec = (ticks % (DWORD)SXM_PAL_MILLISEC_PER_SEC) * (DWORD)SXM_PAL_NANOSEC_PER_MILLISEC;
    #else
                const ULONGLONG ticks = GetTickCount64();
                pTime->tv_sec = ticks / (ULONGLONG)SXM_PAL_MILLISEC_PER_SEC;
                pTime->tv_nsec = (ticks % (ULONGLONG)SXM_PAL_MILLISEC_PER_SEC) * (ULONGLONG)SXM_PAL_NANOSEC_PER_MILLISEC;
    #endif
            }
        }
        else {
            FILETIME ft;
            ULARGE_INTEGER ulInt;

            GetSystemTimeAsFileTime(&ft);

            ulInt.LowPart = ft.dwLowDateTime;
            ulInt.HighPart = ft.dwHighDateTime;

            /* To get POSIX Epoch as baseline, subtract the number of hns
             * intervals from Jan 1, 1601 to Jan 1, 1970.
             */
            ulInt.QuadPart -= (11644473600ULL * HNS_PER_SEC);

            /* modulus by hns intervals per second first, then convert to ns,
             * as not to lose resolution
             */
            pTime->tv_nsec = (long)((ulInt.QuadPart % HNS_PER_SEC) * NS_PER_HNS);
            pTime->tv_sec = (long)(ulInt.QuadPart / HNS_PER_SEC);
        }
#else /* defined(WIN32) */
        struct timespec ts;
        int rc;
        clockid_t clk_id = (type == SXM_PAL_CLOCK_MONO) ?  CLOCK_MONOTONIC : CLOCK_REALTIME;
        rc = clock_gettime(clk_id, &ts);
        if (rc == 0) {
            pTime->tv_sec = ts.tv_sec;
            pTime->tv_nsec = ts.tv_nsec;
        }
        else {
            pTime->tv_sec = 0;
            pTime->tv_nsec = 0;
        }
#endif /* defined(WIN32) */
    }
    return;
}

 /***************************************************************************//**
 * Sleep for the specified number of seconds.
 *
 *  \param [in] sec number of seconds to sleep the caller's thread
 *
 *******************************************************************************/
void sxm_sleep(unsigned int sec) {
#ifdef WIN32
    Sleep((DWORD)(sec * 1000U));
#else
    sleep(sec);
#endif
    return;
}

/***************************************************************************//**
 * Sleep for the specified number of microseconds.
 *
 *  \param [in] nsec number of microseconds to sleep the caller's thread
 *
 *******************************************************************************/
void sxm_usleep(unsigned int nsec)
{
#ifdef WIN32
    Sleep((DWORD)(nsec / 1000));
#else
    usleep((useconds_t)nsec);
#endif
    return;
}
