/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AuthDataMedia.h"
#include <sys/poll.h>
#include <sys/inotify.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace dauth {

namespace {
    typedef struct inotify_event inotify_t;
    const uint32_t EVENT_MAX = 10u;
    constexpr int BUFF_LEN (EVENT_MAX * (sizeof(inotify_t) + NAME_MAX +1));
    const std::string MOUNT_PATH_STORAGE = "/storage/";
    const std::string SKIP = "emulated";
}

AuthDataMedia::AuthDataMedia(AuthDataCb cb, std::shared_ptr<ISecNotifier> notifier)
    : m_cb(cb), m_notifier(notifier)
{
    t_running = false;
    device_fd = inotify_init();

    if (device_fd == -1)
    {
        MLOGW(LogFuncId::DAUTH, InotifyInitFailed);
        return;
    }

    fcntl(device_fd, F_SETFL, O_NONBLOCK);
}

AuthDataMedia::~AuthDataMedia()
{
    if (t_running)
    {
        stop();
    }
}

void AuthDataMedia::start()
{
    m_wid = inotify_add_watch(device_fd, MOUNT_PATH_STORAGE.c_str(), IN_CREATE | IN_DELETE);

    if(m_wid < 0)
    {
        MLOGW(LogFuncId::DAUTH, InotifyAndWatchFailed);
        close(device_fd);
    }
    else
    {
        t_running = true;
        poll();
    }
}

void AuthDataMedia::stop()
{
    t_running = false;
    inotify_rm_watch(device_fd, m_wid);
    close(device_fd);
}

void AuthDataMedia::poll()
{
    MLOGD(LogFuncId::DAUTH, PollThreadStarted, gettid());
    struct pollfd pfd = {device_fd, POLLIN, 0};
    while (t_running)
    {
        ssize_t p_res = ::poll(&pfd, 1, -1);
        if (p_res <= 0)
        {
            MLOGW(LogFuncId::DAUTH, PollOperationFailed);
            t_running = false;
            continue;
        }
        char buff[BUFF_LEN] __attribute__ ((aligned(__alignof__(inotify_t))));
        ssize_t length = read(device_fd, buff, BUFF_LEN);
        parse_event(buff, length);
    }
}

void AuthDataMedia::parse_event(char* buff, ssize_t read_len)
{
    if (read_len > 0 && buff != nullptr)
    {
        const inotify_t *event;
        for (char* ptr = buff; ptr < buff + read_len;
             ptr += sizeof(inotify_t) + event->len)
        {
            event = reinterpret_cast<const inotify_t*>(ptr);
            std::string eventName = std::string(event->name);
            if (eventName.length() <= 1 || eventName == SKIP)
            {
                continue;
            }
#ifdef DAUTH_TEST
            if (event->mask)
#else
            if (event->mask & IN_ISDIR)
#endif
            {
                //wait a bit while FS internal gears are moving (mount etc.)
                sleep(1);

                if ((event->mask & IN_CREATE) && (m_cb != nullptr))
                {
                    std::string mount_point = MOUNT_PATH_STORAGE + eventName;
                    MLOGD(LogFuncId::DAUTH, MediaMounted, mount_point.c_str());
                    if ((m_cb(mount_point)) == true && (m_notifier.get() != nullptr))
                    {
                        m_notifier->sendNotificationOff();
                        m_notifier->sendNotificationOn();
                    }
                    break;
                }
            }
        }
    }
}

} /* namespace dauth */
} /* namespace ahu */
} /* namespace mitsubishielectric */
} /* namespace com */
