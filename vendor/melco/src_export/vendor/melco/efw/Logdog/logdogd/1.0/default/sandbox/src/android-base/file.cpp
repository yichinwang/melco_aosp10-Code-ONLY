/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <android-base/file.h>

#include <unistd.h>

namespace android {
namespace base {

bool ReadFdToString(int fd, std::string* content)
{
    if (!content) {
        return false;
    }

    content->clear();

    char buf[128];
    ssize_t n;
    while ((n = (read(fd, &buf[0], sizeof(buf)))) > 0) {
        content->append(buf, n);
    }
    return (n == 0) ? true : false;
}

}  // namespace base
}  // namespace android
