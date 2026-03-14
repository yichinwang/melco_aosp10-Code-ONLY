/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <stdio.h>
#include <string.h>
#include <string>
#include <sys/stat.h>
#include <sys/types.h>

extern "C" int __real_stat(const char* path, struct stat* buf);

extern "C" int __wrap_stat(const char* path, struct stat* buf)
{
    //printf("__wrap_stat %s\n", path);
    if (path && buf) {
        std::string pth(path);
        int r = -1;
        memset(buf, 0, sizeof(*buf));
        if (pth == "/storage/usbFFFF/__diagSpecialFile") {
            buf->st_mode = S_IFREG;
            r = 0;
        }
        else if (pth == "/storage/usbFFFF/__copyLogFiles") {
            buf->st_mode = S_IFREG;
            r = 0;
        }
        else if (pth == "/storage/usbFFFF") {
            buf->st_mode = S_IFDIR;
            r = 0;
        }
        else if (pth == "/storage/sdAAAA") {
            buf->st_mode = S_IFDIR;
            r = 0;
        }
        else {
            //            printf("__wrap_stat(\"%s\")\n", path);
        }
        if (r == 0) {
            return r;
        }
    }
    return __real_stat(path, buf);
}
