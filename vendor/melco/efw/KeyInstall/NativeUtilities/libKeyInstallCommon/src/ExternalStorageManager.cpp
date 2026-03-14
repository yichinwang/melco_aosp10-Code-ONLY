/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ExternalStorageManager.h"

#include <sys/poll.h>
#include <sys/inotify.h>
#include <unistd.h>
#include <cerrno>

#include "KeyInstallCommonLogDog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace libkeyinstallcommon {


namespace {
typedef struct inotify_event inotify_t;
constexpr uint32_t EVENT_MAX = 10u;
constexpr int BUFF_LEN = (EVENT_MAX * (sizeof(inotify_t) + NAME_MAX + 1));
const std::string MOUNT_PATH_STORAGE = "/storage/";
const std::string SKIP = "emulated";
}

ExternalStorageManager::ExternalStorageManager()
{
    mContinuePolling = false;
    mDeviceFd = inotify_init();
    if (mDeviceFd == -1)
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "inotify_init failed: %d", errno);
        return;
    }
    fcntl(mDeviceFd, F_SETFL, O_NONBLOCK);
}

ExternalStorageManager::~ExternalStorageManager()
{
    if (mContinuePolling)
    {
        stop();
    }
}

void ExternalStorageManager::start(OnMountCallBack cb)
{
    mWatchIdentifier = inotify_add_watch(mDeviceFd, MOUNT_PATH_STORAGE.c_str(),
                                         IN_CREATE | IN_DELETE);
    if (mWatchIdentifier < 0)
    {
        LOGW(GuardWrapperCommon::getGuard().getLogger(),
            "inotify_add_watch failed: %d", errno);
        close(mDeviceFd);
    }
    else
    {
        mContinuePolling = true;
        poll(cb);
    }
}

void ExternalStorageManager::stop()
{
    mContinuePolling = false;
    inotify_rm_watch(mDeviceFd, mWatchIdentifier);
    close(mDeviceFd);
}

void ExternalStorageManager::poll(OnMountCallBack cb)
{
    LOGD(GuardWrapperCommon::getGuard().getLogger(), "poll started");

    struct pollfd pfd = {mDeviceFd, POLLIN, 0};
    while (mContinuePolling)
    {
        ssize_t p_res = ::poll(&pfd, 1, -1);
        if (p_res <= 0)
        {
            LOGW(GuardWrapperCommon::getGuard().getLogger(),
                "poll failed: %d", errno);
            mContinuePolling = false;
            continue;
        }
        char buff[BUFF_LEN] __attribute__ ((aligned(__alignof__(inotify_t))));
        ssize_t length = read(mDeviceFd, buff, BUFF_LEN);
        parseEvent(cb, buff, length);
    }
}

void ExternalStorageManager::parseEvent(OnMountCallBack cb, char* buff, ssize_t read_len)
{
    if (read_len > 0 && buff != nullptr)
    {
        const inotify_t *event;
        for (char* ptr = buff; ptr < buff + read_len; ptr += sizeof(inotify_t) + event->len)
        {
            event = reinterpret_cast<const inotify_t*>(ptr);
            std::string eventName = std::string(event->name);
            if (eventName.length() <= 1 || eventName == SKIP)
            {
                continue;
            }
            if (event->mask & IN_ISDIR)
            {
                // wait a bit while FS internal gears are moving (mount etc.)
                sleep(1);
                if (event->mask & IN_CREATE)
                {
                    std::string mountPoint = MOUNT_PATH_STORAGE + eventName;
                    LOGD(GuardWrapperCommon::getGuard().getLogger(),
                        "Media mounted: %s", mountPoint.c_str());
                    cb(mountPoint);
                    break;
                }
            }
        }
    }
}

} /* namespace libkeyinstallcommon */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
