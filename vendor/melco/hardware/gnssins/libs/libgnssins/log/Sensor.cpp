// -*- C++ -*-
/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "log/Sensor.h"

#include <NSensorDataIO.h>
#include <NStrUtil.h>

namespace libgnssins {
namespace log {

unsigned short
store(void* buf, unsigned short size, AccOn, const struct tm* tm)
{
    constexpr unsigned short sizeLog = AccOn::SIZE;

    if ((buf == nullptr) || (size < sizeLog)) {
        return 0;
    }

    uint8_t* u = reinterpret_cast<uint8_t*>(buf);

    u[0] = 0;
    word2b(&u[1], sizeLog);
    if (tm == nullptr) {
        u[3] = 0;
        u[4] = 0;
        u[5] = 0;
        u[6] = 0;
        u[7] = 0;
        u[8] = 0;
    } else {
        u[3] = (uint8_t)(tm->tm_year % 100); // 2 digit year
        u[4] = (uint8_t)(tm->tm_mon + 1);    // tm_mon starts at zero
        u[5] = (uint8_t)(tm->tm_mday);
        u[6] = (uint8_t)(tm->tm_hour);
        u[7] = (uint8_t)(tm->tm_min);
        u[8] = (uint8_t)(tm->tm_sec);
    }

    u[sizeLog-1] = checksum(&u[0], &u[sizeLog-1]);

    return sizeLog;
}

unsigned short
store(void* buf, unsigned short size, InitialSensorData, const struct tm* tm)
{
    constexpr unsigned short sizeLog = InitialSensorData::SIZE;

    if ((buf == nullptr) || (size < sizeLog)) {
        return 0;
    }

    uint8_t* u = reinterpret_cast<uint8_t*>(buf);

    u[0] = 1;
    word2b(&u[1], sizeLog);
    if (tm == nullptr) {
        u[3] = 0;
        u[4] = 0;
        u[5] = 0;
    } else {
        u[3] = (uint8_t)(tm->tm_hour);
        u[4] = (uint8_t)(tm->tm_min);
        u[5] = (uint8_t)(tm->tm_sec);
    }
    u[6] = 0;

    u[sizeLog-1] = checksum(&u[0], &u[sizeLog-1]);

    return sizeLog;
}

unsigned short
store(void* buf, unsigned short size, LocatorLog, const struct tm* tm)
{
    constexpr unsigned short sizeLog = LocatorLog::SIZE;

    if ((buf == nullptr) || (size < sizeLog)) {
        return 0;
    }

    uint8_t* u = reinterpret_cast<uint8_t*>(buf);

    u[0] = 3;
    word2b(&u[1], sizeLog);
    if (tm == nullptr) {
        u[3] = 0;
        u[4] = 0;
        u[5] = 0;
    } else {
        u[3] = (uint8_t)(tm->tm_hour);
        u[4] = (uint8_t)(tm->tm_min);
        u[5] = (uint8_t)(tm->tm_sec);
    }
    u[6] = 0;

    // Comment record is not used. Dummy null-terminated string.
    constexpr char comment[LocatorLog::SIZE_COMMENT]{"Locator Log"};
    memcpy(&u[7], &comment[0], sizeof(comment));

    // LocatorLib backup area is filled by LocatorLib.

    return sizeLog;
}

unsigned short
store(void* buf, unsigned short size, GnssInformation, ::NGPSData* ngps)
{
    int32_t sizeLog = GnssInformation::SIZE;

    if ((buf == nullptr) || (size < sizeLog)) {
        return 0;
    }

    uint8_t* u = reinterpret_cast<uint8_t*>(buf);

    u[0] = ::NGPSDataIO::LOG_VER;
    u[1] = ::NGPSDataIO::LOG_SUBVER;
    sizeLog = 2 + 1;  // header + checksum
    int32_t stored = ::NGPSDataIO::Store(
        u[0], u[1], ngps, &u[2], (size - sizeLog));
    if ((stored > 0) && (stored <= (size - sizeLog))) {
        sizeLog += stored;
    }

    u[sizeLog-1] = checksum(&u[0], &u[sizeLog-1]);

    return (unsigned short)sizeLog;
}

unsigned short
store(void* buf, unsigned short size, NMultiAxisGyroData100ms, ::NMultiAxisGyroData100ms* ngyros)
{
    int32_t sizeLog = NMultiAxisGyroData100ms::SIZE;

    if ((buf == nullptr) || (size < sizeLog)) {
        return 0;
    }

    uint8_t* u = reinterpret_cast<uint8_t*>(buf);

    u[0] = ::NMultiAxisGyroData100msIO::LOG_VER;
    sizeLog = 1 + 1;  // header + checksum
    int32_t stored = ::NMultiAxisGyroData100msIO::Store(
        u[0], ::NMultiAxisGyroData100msIO::LOG_SUBVER, ngyros, &u[1], (size - sizeLog));
    if ((stored > 0) && (stored <= (size - sizeLog))) {
        sizeLog += stored;
    }

    u[sizeLog-1] = checksum(&u[0], &u[sizeLog-1]);

    return (unsigned short)sizeLog;
}

unsigned short
store(void* buf, unsigned short size, NMultiAxisAccData100ms, ::NMultiAxisAccData100ms* naccels)
{
    int32_t sizeLog = NMultiAxisAccData100ms::SIZE;

    if ((buf == nullptr) || (size < sizeLog)) {
        return 0;
    }

    uint8_t* u = reinterpret_cast<uint8_t*>(buf);

    u[0] = ::NMultiAxisAccData100msIO::LOG_VER;
    sizeLog = 1 + 1;  // header + checksum
    int32_t stored = ::NMultiAxisAccData100msIO::Store(
        u[0], ::NMultiAxisAccData100msIO::LOG_SUBVER, naccels, &u[1], (size - sizeLog));
    if ((stored > 0) && (stored <= (size - sizeLog))) {
        sizeLog += stored;
    }

    u[sizeLog-1] = checksum(&u[0], &u[sizeLog-1]);

    return (unsigned short)sizeLog;
}

unsigned short
store(void* buf, unsigned short size, N4WheelPulseNoMark100ms, ::N4WheelPulseNoMark100ms* nvsp)
{
    int32_t sizeLog = N4WheelPulseNoMark100ms::SIZE;

    if ((buf == nullptr) || (size < sizeLog)) {
        return 0;
    }

    uint8_t* u = reinterpret_cast<uint8_t*>(buf);

    u[0] = ::N4WheelPulseNoMark100msIO::LOG_VER;
    sizeLog = 1 + 1;  // header + checksum
    int32_t stored = ::N4WheelPulseNoMark100msIO::Store(
        u[0], ::N4WheelPulseNoMark100msIO::LOG_SUBVER, nvsp, &u[1], (size - sizeLog));
    if ((stored > 0) && (stored <= (size - sizeLog))) {
        sizeLog += stored;
    }

    u[sizeLog-1] = checksum(&u[0], &u[sizeLog-1]);

    return (unsigned short)sizeLog;
}

}  // namespace log
}  // namespace libgnssins
