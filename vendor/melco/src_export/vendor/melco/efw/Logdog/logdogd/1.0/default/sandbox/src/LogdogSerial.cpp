/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <LogdogSerial.h>
#include <stdarg.h>
#include <stdio.h>

namespace mitsubishielectric {
namespace ahu {
namespace logdoglib {

int __android_logdog_print(int /*prio*/, const char* /*tag*/, const char* fmt, ...)
{
    int r = -1;

    va_list ap;
    va_start(ap, fmt);
    r = vprintf(fmt, ap);
    va_end(ap);

    return r;
}

}  // namespace logdoglib
}  // namespace ahu
}  // namespace mitsubishielectric
