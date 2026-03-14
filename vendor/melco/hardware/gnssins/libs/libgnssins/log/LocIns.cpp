// -*- C++ -*-
/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "log/LocIns.h"

#include <NStrUtil.h>

namespace libgnssins {
namespace log {

unsigned short
store(void* buf, unsigned short size, PositioningCallback, const LOC_CurrentVehiclePosition& vp)
{
    constexpr unsigned short sizeLog = PositioningCallback::SIZE;

    if ((buf == nullptr) || (size < sizeLog)) {
        return 0;
    }

    uint8_t* u = reinterpret_cast<uint8_t*>(buf);

    dword2b(&u[0], (uint32_t)(vp.Longitude));
    dword2b(&u[4], (uint32_t)(vp.Latitude));
    word2b(&u[8], vp.Direction);
    word2b(&u[10], vp.Bearing);
    word2b(&u[12], vp.Speed);
    u[14] = vp.ReliabilityPos;
    u[15] = vp.Reliability;
    dword2b(&u[16], (uint32_t)(vp.AccuracyPos));
    dword2b(&u[20], (uint32_t)(vp.AccuracyHdg));
    dword2b(&u[24], (uint32_t)(vp.PulseSF));
    u[28] = vp.PulseLevel;
    word2b(&u[29], (unsigned short)(vp.GyroCoefficientSL));
    word2b(&u[31], (unsigned short)(vp.GyroCoefficientSR));
    u[33] = vp.GyroLevelSL;
    u[34] = vp.GyroLevelSR;

    return sizeLog;
}

unsigned short
store(void* buf, unsigned short size, LocatorLibStart, const struct tm* tm, int32_t result)
{
    constexpr unsigned short sizeLog = LocatorLibStart::SIZE;

    if ((buf == nullptr) || (size < sizeLog)) {
        return 0;
    }

    uint8_t* u = reinterpret_cast<uint8_t*>(buf);

    u[0] = 0;
    word2b(&u[1], 9);
    if (tm == nullptr) {
        u[3] = 0;
        u[4] = 0;
        u[5] = 0;
    } else {
        u[3] = (uint8_t)(tm->tm_hour);
        u[4] = (uint8_t)(tm->tm_min);
        u[5] = (uint8_t)(tm->tm_sec);
    }
    u[6] = 100;
    u[7] = 0;
    u[8] = (uint8_t)result;

    return sizeLog;
}

}  // namespace log
}  // namespace libgnssins
