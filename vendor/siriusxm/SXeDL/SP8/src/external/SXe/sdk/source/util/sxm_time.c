/******************************************************************************/
/*                Copyright (c) Sirius XM Satellite Radio, Inc.               */
/*                            All Rights Reserved                             */
/*      Licensed Materials - Property of Sirius XM Satellite Radio, Inc.      */
/******************************************************************************/
/***************************************************************************//**
*
* \file sxm_time.c
* \author Leslie French
* \date 8/20/2013
* \brief This file contain functions related to time operations. Please, refer
*        to \ref sxe_time_page for implementation details. 
*
* \page sxe_time_page Time
*
* Operating systems and hardware will vary in their support of time-of-day functions.
* To simplify implementations, and provide a common framework for all modules,
* the SXe SDK uses only the SXi radio Time monitor as its source of time information. 
* The time indications are only accurate to the nearest minute, but this resolution is
* quite adequate for the broad-range of timeouts (typically 20-30 minutes or longer)
* handled by the modules.  More accurate timing may be required by the application,
* but this is outside the scope of the SXe SDK.
*
* The internal value is stored as "minutes since the start of 2012" which can easily
* be converted into standard unixtime, or another representation. The timestamps
* are in the local time of the radio.
*
*******************************************************************************/
#include "sxm_build.h"

#include <sxm_sdk.h>
#if (SXM_USE_GEN8)
#include <sxi8/sxm_sxi8_internal.h>
#else
#include <sxi/sxm_sxi_internal.h>
#endif

#include <util/sxm_time_internal.h>


#if defined(SXM_USE_SMS)
    #include "osal.h"
#endif

#ifndef WIN32
    #include <sys/time.h>
    #include <unistd.h>
    #include <sys/select.h>
#else
    #include <time.h>
    #include <Windows.h>
#endif

/** Define the offset in seconds between SXe own time
 *  and Unix one.
 */
#define  SXM_SXE_TIME_TO_UNIX_OFFSET ((SXMTime_t)(1325376000U))

#ifndef SDKFILES_STANDALONE_BUILD

/** Time bias in minutes (set by sxm_sxe_time_set_epoch_bias)
 * \warning This value is used only for development and code verification
 * purposes
 */
static uint sxeTimeBias = 0U;

/** Defines SXe time offset to get local time from UTC */
static uint utcOffset = 0U;

/***************************************************************************//**
* This function returns local time
*
* \return Value of local time in minutes since 00:00 Jan 1, 2012
*         0 in case of an error
*
*******************************************************************************/
SXESDK_INTERNAL_API SXMSXeTime_t sxm_sxe_time_now(void)
{
#ifndef SXM_USE_SMS
    SXMTime t;
    SXMSXeTime_t time = 0U;
    if (sxm_sxi_extract_time(&t) == SXM_E_OK) {
        time = sxm_sxe_time_encode(&t) + sxeTimeBias - utcOffset; 
    }
    return time;
#else
    UN32 un32Sec;

    if (OSAL.eTimeGet(&un32Sec) == OSAL_SUCCESS) {
        // Convert from seconds since 00:00:00 UTC January 1, 1970 to 
        // minutes since 00:00:00 UTC January 1, 2012 (1325376000)
        un32Sec -= SXM_SXE_TIME_TO_UNIX_OFFSET;
    }
    else {
        un32Sec = 0U;
    }

    return (un32Sec / SECONDS_IN_MINUTE) + sxeTimeBias - utcOffset;
#endif
}

/***************************************************************************//**
* This function returns UTC time
*
* \return Value of UTC time in minutes since 00:00 Jan 1, 2012
*         0 in case of an error
*
*******************************************************************************/
SXESDK_INTERNAL_API SXMSXeTime_t sxm_sxe_time_now_utc(void)
{
#ifndef SXM_USE_SMS
    SXMTime t;
    SXMSXeTime_t time;
    /* get the current time */
    if (sxm_sxi_extract_time(&t) == SXM_E_OK) {
        /* encode the time */
        time = sxm_sxe_time_encode(&t) + sxeTimeBias;
    }
    else {
        time = 0U;
    }
    return time;
#else
    UN32 un32Sec;

    if (OSAL.eTimeGet(&un32Sec) == OSAL_SUCCESS) {
        // Convert from seconds since 00:00:00 UTC January 1, 1970 to 
        // minutes since 00:00:00 UTC January 1, 2012 (1325376000)
        un32Sec -= SXM_SXE_TIME_TO_UNIX_OFFSET;
    }
    else {
        un32Sec = 0U;
    }

    return (un32Sec / SECONDS_IN_MINUTE) + sxeTimeBias;
#endif
}

/***************************************************************************//**
* This function sets positive epoch bias for the SXe time.
*
* \param[in] epochBias Epoch bias (number of days)
*
*******************************************************************************/
SXESDK_INTERNAL_API void sxm_sxe_time_set_epoch_bias(ushort epochBias)
{
    sxeTimeBias = epochBias * (uint)MINUTES_IN_DAY;
}

/*******************************************************************************//**
 * Sets UTC offset to get device's local time. The application is responsible
 * for keeping eye on current timezone and DST to provide the current offset.
 * 
 * \note this function shall be called prior any time related operation, but
 * after the SXe is started.
 *
 * \param[in] mins  negative value as offset in minutes from UTC to local time.
 *                  The value shall be in range from -24H to 0 (aka back to UTC)
 *
 * \retval SXM_E_OK       success
 * \retval SXM_E_INVAL    invalid parameter encountered
 *******************************************************************************/
SXESDK_API int sxm_time_set_utc_offset(int mins)
{
    SXMResultCode rc;
    if ((mins < -MINUTES_IN_DAY) || (mins > 0)) {
        rc = SXM_E_INVAL;
    }
    else {
        /* The value is kept positive while the passed value
         * has to be negative
         */
        utcOffset = (uint)(-mins);
        rc = SXM_E_OK;
    }
    return rc;
}

/*******************************************************************************//**
 * Gets current UTC offset which is used for adjusting device's local time.
 *
 * \sa sxm_audio_set_utc_offset
 * \return Current UTC offset in minutes.
 * 
 *******************************************************************************/
SXESDK_API int sxm_time_get_utc_offset(void)
{
    return -((int)utcOffset);
}

/***************************************************************************//**
* This function returns local time
*
* \return Value of local time in seconds since 00:00:00 Jan 1, 1970
*         0 in case of an error
*
*******************************************************************************/
SXESDK_API SXMTime_t sxm_time_now(void)
{
    const SXMTime_t now = sxm_sxe_time_now();
    return (now != 0) ? (now * SECONDS_IN_MINUTE + SXM_SXE_TIME_TO_UNIX_OFFSET) : 0;
}

/***************************************************************************//**
* This function returns UTC time
*
* \return Value of UTC time in seconds since 00:00:00 Jan 1, 1970
*         0 in case of an error
*
*******************************************************************************/
SXESDK_API SXMTime_t sxm_time_now_utc(void)
{
    const SXMTime_t now = sxm_sxe_time_now_utc();
    return (now != 0) ? (now * SECONDS_IN_MINUTE + SXM_SXE_TIME_TO_UNIX_OFFSET) : 0;
}

/***************************************************************************//**
 * The function formats the broken-down time SXMTime according to the format
 * specification format and places the result in the character array \p pBUff of
 * size max \p buffSize.
 * \param[out] pBuff target array
 * \param[in] buffSize size of the \p pBuff
 * \param[in] pTime the time to output
 * \return Number of written symbols.
 *******************************************************************************/
SXESDK_API int sxm_time_strftime(char *pBuff, size_t buffSize, const SXMTime *pTime) {
    static char *acMonth[] = { "", "Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul",
                                   "Aug", "Sep", "Oct", "Nov", "Dec" };
    int iReturn = 0;

    // Checking for input parameters' validity
    if ((pBuff != NULL) && (buffSize > 0) && (pTime != NULL)) {
        iReturn = sxm_snprintf(pBuff, buffSize,
            "%s %2d %02d:%02d:%02d %04d",
            acMonth[pTime->mon],
            pTime->day,
            pTime->hour,
            pTime->min,
            pTime->sec,
            pTime->year);
    }
    return iReturn;
}

/***************************************************************************//**
* Converts SXMTime to local time in minutes since 00:00 Jan 1, 2012
*
* \param[in] t address of the SXMTine structure the caller wished to encode
*
* \return Local time in minutes since 00:00 Jan 1, 2012
*
*******************************************************************************/
SXESDK_INTERNAL_API SXMSXeTime_t sxm_sxe_time_encode_local(const SXMTime *t)
{
    return (sxm_sxe_time_encode(t) + sxeTimeBias - utcOffset);
}

#endif

/***************************************************************************//**
* This function returns absolute difference between two times in milliseconds
*
* \note the \p t1 shall be later than \p t2
*
* \param[in] t1 the first time
* \param[in] t2 the second time
*
* \return difference in milliseconds
*
*******************************************************************************/
SXESDK_INTERNAL_API SXMTime_t sxm_time_get_absolute_time_diff(const SXMTimeSpec* t1,
    const SXMTimeSpec* t2)
{
    SXMTime_t sec = (SXMTime_t)(t1->tv_sec - t2->tv_sec);
    long nsec;
    /* Does it have enough nanoseconds ? */
    if (t1->tv_nsec >= t2->tv_nsec) {
        nsec = t1->tv_nsec - t2->tv_nsec;
    }
    /* Calculate the leftover from the borrowed second */
    else if (sec > 0) {
        --sec; /* Borrow one second */
        /* Subtract the leftover */
        nsec = (long)SXM_NANOSEC_PER_SEC - (t2->tv_nsec - t1->tv_nsec);
    }
    else {
        nsec = 0U;
    }
    /* Add half of the interval to have math rounded value up to the nearest
     * millisecond
     */
    nsec += (SXM_NANOSEC_PER_MILLISEC / 2);
    /* Convert into milliseconds */
    return (sec * SXM_MILLISEC_PER_SEC) + (SXMTime_t)(nsec / SXM_NANOSEC_PER_MILLISEC);
}

/***************************************************************************//**
* Converts SXMTime to time in seconds since 00:00:00 Jan 1, 1970
*
* \param[in] t address of the SXMTine structure the caller wished to encode
*
* \return Time in seconds since 00:00:00 Jan 1, 1970
*
*******************************************************************************/
SXESDK_API SXMTime_t sxm_time_encode(const SXMTime *t)
{
    SXMTime_t res;
    if (t != NULL) {
        const SXMTime_t encoded = (SXMTime_t)sxm_sxe_time_encode(t);
        res = encoded * SECONDS_IN_MINUTE +
            t->sec +
            SXM_SXE_TIME_TO_UNIX_OFFSET;
    }
    else {
        res = 0U;
    }
    return res;
}

/***************************************************************************//**
* Converts time in seconds since 00:00:00 Jan 1, 1970 to SXMTime format
*
* \param[in] now time in seconds to decode
* \param[out] t struct to store result
*
*******************************************************************************/
SXESDK_API void sxm_time_decode(SXMTime_t now, SXMTime *t)
{
    /* Be sure "now" time is greater than 01/01/2012 */
    now = (now > SXM_SXE_TIME_TO_UNIX_OFFSET) ? now : SXM_SXE_TIME_TO_UNIX_OFFSET;
    if (t != NULL) {
        sxm_sxe_time_decode((SXMSXeTime_t)((now - SXM_SXE_TIME_TO_UNIX_OFFSET) / SECONDS_IN_MINUTE), t);
        t->sec = (byte)(now % (SXMTime_t)SECONDS_IN_MINUTE);
    }
    return;
}

/***************************************************************************//**
* Converts SXMTime to time in minutes since 00:00 Jan 1, 2012
*
* \param[in] t address of the SXMTine structure the caller wished to encode
*
* \return Time in minutes since 00:00 Jan 1, 2012
*
* Calculation algorithm is taken from http://howardhinnant.github.io/date_algorithms.html
*******************************************************************************/
SXESDK_INTERNAL_API SXMSXeTime_t sxm_sxe_time_encode(const SXMTime *t)
{
    SXMSXeTime_t days;
    UINT32 y = (UINT32)t->year;
    UINT32 m = (UINT32)t->mon;
    UINT32 era, yoe, doy, doe;
    y -= ((m <= 2) ? 1 : 0);
    era =  y / 400;
    yoe = (UINT32)(y - era * 400);      // [0, 399]
    doy = (153 * (uint)((int)m + (m > 2 ? -3 : 9)) + 2) / 5 + (UINT32)t->day - 1;  // [0, 365]
    doe = yoe * 365 + yoe / 4 - yoe / 100 + doy;         // [0, 146096]
    days = (UINT32)(era * 146097 + doe - 719468) - (SXM_SXE_TIME_TO_UNIX_OFFSET / 60 / MINUTES_IN_DAY);
    return (days * 24U + t->hour) * 60U + t->min;
}

/*******************************************************************************
* Converts time in minutes since 00:00 Jan 1, 2012 to SXMTime format
*
* \param[in] now time in minutes,
* \param[out] t struct to store result
*
* Calculation algorithm is taken from http://howardhinnant.github.io/date_algorithms.html
*******************************************************************************/
SXESDK_INTERNAL_API void sxm_sxe_time_decode(SXMSXeTime_t now, SXMTime *t)
{
    SXMSXeTime_t tday = (now + (SXM_SXE_TIME_TO_UNIX_OFFSET / 60)) / MINUTES_IN_DAY;
    SXMSXeTime_t z = tday + 719468;
    SXMSXeTime_t era = z / 146097;
    SXMSXeTime_t doe = (SXMSXeTime_t)(z - era * 146097);                       // [0, 146096]
    SXMSXeTime_t yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365;  // [0, 399]
    SXMSXeTime_t y = yoe + era * 400;
    SXMSXeTime_t doy = doe - (365 * yoe + yoe / 4 - yoe / 100);                // [0, 365]
    SXMSXeTime_t mp = (5 * doy + 2) / 153;                                     // [0, 11]
    SXMSXeTime_t d = doy - (153 * mp + 2) / 5 + 1;                             // [1, 31]
    SXMSXeTime_t m = (uint)((int)mp + (mp < 10 ? 3 : -9));                     // [1, 12]

    t->year = (ushort)(y + ((m <= 2) ? 1 : 0));
    t->mon = (byte)m;
    t->day = (byte)d;
    t->hour = (byte)((now / MINUTES_IN_HOUR) % HOURS_IN_DAY);
    t->min = (byte)(now % MINUTES_IN_HOUR);
    t->sec = 0;
    return;
}
