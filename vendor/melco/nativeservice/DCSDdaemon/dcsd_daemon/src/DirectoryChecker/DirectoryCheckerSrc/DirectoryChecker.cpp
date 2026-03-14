/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DirectoryChecker.h"
#include <fcntl.h>
#include <sys/ioctl.h>
#include <sys/stat.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dcsd_daemon {

bool DirectoryChecker::isDirExists(const std::string& path)
{
    struct stat dir;
    const int stat = lstat(path.c_str(), &dir);
    return (stat == 0) && (S_ISDIR(dir.st_mode));
}

}  // namespace dcsd_daemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
