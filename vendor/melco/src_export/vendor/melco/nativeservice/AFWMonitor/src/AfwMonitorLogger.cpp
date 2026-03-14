/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#define LOG_TAG "afwmonitord"

#include "AfwMonitorLogger.h"
#include "logdogd.h"
#include "cutils/properties.h"
#include <unistd.h>

#include <iostream>

namespace mitsubishielectric {
namespace ahu {
namespace afwmonitor {

AfwMonitorLogger* AfwMonitorLogger::m_instance = nullptr;

AfwMonitorLogger* AfwMonitorLogger::getInstance()
{
    if(m_instance == nullptr)
    {
        m_instance = new AfwMonitorLogger();
    }

    return m_instance;
}

/**
 * Constructor
 */
AfwMonitorLogger::AfwMonitorLogger()
{
}

/**
 * Destructor
 */
AfwMonitorLogger::~AfwMonitorLogger()
{
    using ::com::mitsubishielectric::ahu::common::TerminateFunctionID;
    TerminateFunctionID(LogFuncId::MOTIONEVENT);
}

int AfwMonitorLogger::open_device(const char *device)
{
    int version;
    int fd;
    int clkid = CLOCK_MONOTONIC;
    struct pollfd *new_ufds;
    char **new_device_names;
    char name[80];
    char location[80];
    char idstr[80];
    struct input_id id;

    fd = open(device, O_RDWR);
    if(fd < 0) {
        MLOGI(afwmonitor::LogFuncId::MOTIONEVENT,
              afwmonitor::LogIdTouchEvent::AfwMonitor_open_error);
        return -1;
    }

    if(ioctl(fd, EVIOCGVERSION, &version)) {
        return -1;
    }
    if(ioctl(fd, EVIOCGID, &id)) {
        return -1;
    }
    name[sizeof(name) - 1] = '\0';
    location[sizeof(location) - 1] = '\0';
    idstr[sizeof(idstr) - 1] = '\0';
    if(ioctl(fd, EVIOCGNAME(sizeof(name) - 1), &name) < 1) {
        name[0] = '\0';
    }
    if(ioctl(fd, EVIOCGPHYS(sizeof(location) - 1), &location) < 1) {
        location[0] = '\0';
    }
    if(ioctl(fd, EVIOCGUNIQ(sizeof(idstr) - 1), &idstr) < 1) {
        idstr[0] = '\0';
    }

    ioctl(fd, EVIOCSCLOCKID, &clkid);

    new_ufds = (struct pollfd *) realloc(ufds, sizeof(ufds[0]) * (nfds + 1));
    if(new_ufds == NULL) {
        return -1;
    }
    ufds = new_ufds;
    new_device_names = (char **) realloc(device_names, sizeof(device_names[0]) * (nfds + 1));
    if(new_device_names == NULL) {
        return -1;
    }
    device_names = new_device_names;

    ufds[nfds].fd = fd;
    ufds[nfds].events = POLLIN;
    device_names[nfds] = strdup(device);
    nfds++;

    return 0;
}

int AfwMonitorLogger::close_device(const char *device)
{
    int i;
    for(i = 1; i < nfds; i++) {
        if(strcmp(device_names[i], device) == 0) {
            int count = nfds - i - 1;
            free(device_names[i]);
            memmove(device_names + i, device_names + i + 1, sizeof(device_names[0]) * count);
            memmove(ufds + i, ufds + i + 1, sizeof(ufds[0]) * count);
            nfds--;
            return 0;
        }
    }
    return -1;
}


int AfwMonitorLogger::read_notify(const char *dirname, int nfd)
{
    int res;
    char devname[PATH_MAX];
    char *filename;
    char event_buf[512];
    int event_size;
    int event_pos = 0;
    struct inotify_event *event;

    res = read(nfd, event_buf, sizeof(event_buf));

    if(res < (int)sizeof(*event)) {
        if(errno == EINTR)
            return 0;
        return 1;
    }

    strcpy(devname, dirname);
    filename = devname + strlen(devname);
    *filename++ = '/';

    while(res >= (int)sizeof(*event)) {
        event = (struct inotify_event *)(event_buf + event_pos);
        if(event->len) {
            strcpy(filename, event->name);
            if(event->mask & IN_CREATE) {
                open_device(devname);
            } else {
                close_device(devname);
            }
        }
        event_size = sizeof(*event) + event->len;
        res -= event_size;
        event_pos += event_size;
    }
    return 0;
}

int AfwMonitorLogger::scan_dir(const char *dirname)
{
    char devname[PATH_MAX];
    char *filename;
    DIR *dir;
    struct dirent *de;
    dir = opendir(dirname);
    if(dir == NULL)
        return -1;
    strcpy(devname, dirname);
    filename = devname + strlen(devname);
    *filename++ = '/';
    while((de = readdir(dir))) {
        if(de->d_name[0] == '.' &&
           (de->d_name[1] == '\0' ||
            (de->d_name[1] == '.' && de->d_name[2] == '\0')))
            continue;
        strcpy(filename, de->d_name);
        open_device(devname);
    }
    closedir(dir);
    return 0;
}

bool AfwMonitorLogger::is_logging_enabled(int code)
{
    switch(code) {
      // Please add event codes that are required to be logged
      case AfwMonitorCode::TYPE_CODE_SLOT:
      case AfwMonitorCode::TYPE_CODE_POSITION_X:
      case AfwMonitorCode::TYPE_CODE_POSITION_Y:
      case AfwMonitorCode::TYPE_CODE_TRACKING_ID:
          return true;

      default:
          return false;
    }
}

/**
 * Running the AfwMonitorLogger function.
 * @return void
 */
void AfwMonitorLogger::exec()
{
    int res, i;
    struct input_event event;
    const char *device_path = "/dev/input";
    char value[PROPERTY_VALUE_MAX];

    using com::mitsubishielectric::ahu::common::LogMessageFormats;
    using com::mitsubishielectric::ahu::common::DisplayTypeDecInt32;
    using com::mitsubishielectric::ahu::common::DisplayTypeString;
    using com::mitsubishielectric::ahu::common::InitializeFunctionID;

    const LogMessageFormats logMessagesMotion = {
        {LogIdTouchEvent::AfwMonitor_touch_event,
         "Type %d Code %d, Val %d",
         {DisplayTypeDecInt32{"type"},
         DisplayTypeDecInt32{"code"},
         DisplayTypeDecInt32{"value"}}},
        {LogIdTouchEvent::AfwMonitor_open_error,
         "File open error"},
    };

    while(1) {
        property_get("vendor.logdog", value, "");
        if (strcmp(value, "running") == 0) {
            break;
        }
    }

    InitializeFunctionID(LogFuncId::MOTIONEVENT, logMessagesMotion);

    nfds = 1;
    ufds = (struct pollfd *) calloc(1, sizeof(ufds[0]));
    ufds[0].fd = inotify_init();
    ufds[0].events = POLLIN;
    ufds[0].revents = POLLIN;

    res = inotify_add_watch(ufds[0].fd, device_path, IN_DELETE | IN_CREATE);
    if(res < 0) {
        return;
    }

    res = scan_dir(device_path);
    if(res < 0) {
        return;
    }

    while(1) {
        poll(ufds, nfds, -1);
        if(ufds[0].revents & POLLIN) {
            read_notify(device_path, ufds[0].fd);
        }
        for(i = 1; i < nfds; i++) {
            if(ufds[i].revents) {
                if(ufds[i].revents & POLLIN) {
                    res = read(ufds[i].fd, &event, sizeof(event));
                    if(res < (int)sizeof(event)) {
                        return;
                    }

                    // We need only motion_event_type(3)
                    if(event.type != AfwMonitorType::TYPE_EVENT_ABS) continue;
                    // We need to log only codes that are enabled via is_logging_enabled()
                    if(!is_logging_enabled(event.code)) continue;

                    MLOGI(afwmonitor::LogFuncId::MOTIONEVENT,
                            afwmonitor::LogIdTouchEvent::AfwMonitor_touch_event,
                            event.type,
                            event.code,
                            event.value);
                }
            }
        }
    }
}


} // afwmonitor
} // ahu
} // mitsubishielectric
