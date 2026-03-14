/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <stdio.h>
#include <string.h>
#include <string>
#include <sys/inotify.h>
#include <flags.h>

extern "C" int __real_inotify_add_watch(int fd, const char *pathname, uint32_t mask);

extern "C" int __wrap_inotify_add_watch(int fd, const char *pathname, uint32_t mask)
{
    //printf("__wrap_inotify_add_watch fd = %d path = %s\n", fd, pathname);
    std::string path(pathname);
    int res = __real_inotify_add_watch(fd, pathname, mask);

    if (path == "/storage")
    {
        Flags::fdStorage = fd;
        Flags::watchFd = res;
        //printf("Fd = %d is watching for path = %s\n", fd, pathname);
    }
    return res;
}
