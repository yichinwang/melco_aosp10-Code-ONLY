/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "log_portability.h"
#include "log/log_time_util.h"

time_t ui32_2time(const uint32_t time) {
  return (unsigned long)(time);
}

uint32_t time_2ui32(const time_t time) {
  return (unsigned long)(time);
}

time_t i32_2time(const int32_t time)
{
    return (uint32_t)(time);
}

