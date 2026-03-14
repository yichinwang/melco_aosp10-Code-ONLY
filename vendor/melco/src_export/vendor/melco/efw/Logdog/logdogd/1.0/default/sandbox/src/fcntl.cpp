/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <fcntl.h>
#include <stdarg.h>
#include <stdio.h>
#include <string>
#include <sys/stat.h>
#include <sys/types.h>

extern "C" int __real_open(const char* pathname, int flags, ...);

extern "C" int __wrap_open(const char* pathname, int flags, ...)
{
    mode_t mode = 0;
    if ((flags & O_CREAT) || (flags & O_TMPFILE)) {
        va_list ap;
        va_start(ap, flags);
        mode = va_arg(ap, mode_t);
        va_end(ap);
    }

    if (pathname) {
        std::string pname(pathname);
        if (pname == "/proc/logdog_config") {
            return __real_open("/dev/null", flags, mode);
        }
        else if (pname == "/dev/vendor/logdog/snapshot/pids/") {
            return -1;
        }
        else {
            //            printf("__wrap_open(\"%s\", %o, %o)\n", pathname, flags, mode);
        }
    }
    return __real_open(pathname, flags, mode);
}
