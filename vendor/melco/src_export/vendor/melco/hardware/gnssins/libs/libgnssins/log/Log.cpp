// -*- C++ -*-
/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#define LOG_TAG "LocSvcMe_Log"

#include "log/Log.h"

#include <LogdogCyclic.h>

#include "conf/Conf.h"
#include "log/Sensor.h"
#include "log/LocIns.h"
#include "log/Macros.h"

namespace libgnssins {

namespace logdoglib = ::mitsubishielectric::ahu::logdoglib;

namespace log {

template<typename _Tp>
inline void
initialize()
{
    int ret = logdoglib::LogdogCyclic::getInstance(_Tp::FUNCTION_ID).initialize();
    if (ret != 0) {
        LOC_LOGE("%s]: LogdogCyclic::getInstance(%d).initialize() returns %d",
                 __func__, _Tp::FUNCTION_ID, ret);
    }
}

template<typename _Tp>
inline void
finalize()
{
    int ret = logdoglib::LogdogCyclic::getInstance(_Tp::FUNCTION_ID).terminate();
    if (ret != 0) {
        LOC_LOGE("%s]: LogdogCyclic::getInstance(%d).terminate() returns %d",
                 __func__, _Tp::FUNCTION_ID, ret);
    }
}

void
initialize()
{
    if (conf::get().isGeodeticCoordsRegulated) {
        return;
    }

#ifndef LIBGNSSINS_NO_LOG_SENSOR
    initialize<Sensor>();
#endif
#ifndef LIBGNSSINS_NO_LOG_LOCINS
    initialize<LocIns>();
#endif
}

void
finalize()
{
    if (conf::get().isGeodeticCoordsRegulated) {
        return;
    }

#ifndef LIBGNSSINS_NO_LOG_SENSOR
    finalize<Sensor>();
#endif
#ifndef LIBGNSSINS_NO_LOG_LOCINS
    finalize<LocIns>();
#endif
}

}  // namespace log
}  // namespace libgnssins
