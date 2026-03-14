/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FileControl.h"

#include <fcntl.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

int FileControl::open(const std::string& path, int mode) { return ::open(path.c_str(), mode); }

void FileControl::close(int fd) { ::close(fd); }

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
