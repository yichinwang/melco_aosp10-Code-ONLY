/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <string.h>
#include <sys/inotify.h>
#include <unistd.h>
#include <flags.h>

extern "C" ssize_t __real_read(int fd, void *buf, size_t count);

extern "C" ssize_t __wrap_read(int fd, void *buf, size_t count)
{
    if (fd ==Flags::fdStorage)
    {
        char *name = "usbFFFF\0";
        inotify_event evt;
        evt.wd = Flags::watchFd;
        evt.mask = IN_CREATE;
        evt.len = strlen(name) + 1;
        memcpy(buf, &evt, sizeof(evt));
        memcpy(buf + sizeof(evt), name, evt.len);
        return sizeof(evt) + evt.len;
    }
    return __real_read(fd, buf, count);
}
