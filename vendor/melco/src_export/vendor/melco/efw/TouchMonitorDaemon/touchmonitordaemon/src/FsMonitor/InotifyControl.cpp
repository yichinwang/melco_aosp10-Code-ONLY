/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InotifyControl.h"

#include "TmdLog.h"

#include <errno.h>
#include <sys/inotify.h>
#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

int InotifyControl::init(const std::string& dir)
{
    const int fd = inotify_init();
    mWatchDescriptor = inotify_add_watch(fd, dir.c_str(), IN_CREATE | IN_DELETE);

    if (mWatchDescriptor < 0) {
        MLOGW(FuncId::TMD_ID, LogId::InotifyControl_cantInitializeInotify, errno);
    }

    return fd;
}

void InotifyControl::terminate(int fd)
{
    inotify_rm_watch(fd, mWatchDescriptor);
    close(fd);
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
