/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InotifyEventReader.h"

#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

static inline EInotifyEventType maskToType(int mask)
{
    EInotifyEventType event;

    if (mask & IN_CREATE) {
        event = EInotifyEventType::Create;
    }
    else if (mask & IN_DELETE) {
        event = EInotifyEventType::Delete;
    }
    else {
        event = EInotifyEventType::Unknown;
    }

    return event;
}

std::vector<InotifyEvent> InotifyEventReader::readEvents(int fd)
{
    constexpr size_t BUFF_SIZE = 512;
    std::vector<InotifyEvent> events;

    size_t bytesRead = 0, eventPos = 0;
    inotify_event* inotifyEvent;
    char buff[BUFF_SIZE] = {0};

    bytesRead = read(fd, buff, BUFF_SIZE);

    if (bytesRead < sizeof(inotify_event)) {
        return events;
    }

    while (eventPos < bytesRead - sizeof(inotify_event)) {
        inotifyEvent = (inotify_event*)(buff + eventPos);

        if (inotifyEvent->len) {
            events.push_back({
                .type = maskToType(inotifyEvent->mask),
                .name = std::string(inotifyEvent->name, inotifyEvent->len),
            });
        }

        eventPos += sizeof(inotify_event) + inotifyEvent->len;
    }

    return events;
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
