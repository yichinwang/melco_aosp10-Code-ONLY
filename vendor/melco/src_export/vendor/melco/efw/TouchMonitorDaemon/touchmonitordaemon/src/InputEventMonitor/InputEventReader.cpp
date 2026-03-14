/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InputEventReader.h"

#include <unistd.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

std::vector<input_event> InputEventReader::readEvents(int fd)
{
    // 32 events should be more than enough for two point multitouch,
    // e.g. pinch-zoom
    constexpr int EVENTS_BUFFER_SIZE = 32;
    size_t bytesRead = 0, eventsRead = 0;
    input_event eventsBuffer[EVENTS_BUFFER_SIZE];
    std::vector<input_event> inputEvents;

    bytesRead = read(fd, &eventsBuffer, sizeof(eventsBuffer));

    if (bytesRead < sizeof(input_event)) {
        return inputEvents;
    }

    eventsRead = bytesRead / sizeof(input_event);
    inputEvents.insert(std::cend(inputEvents), std::cbegin(eventsBuffer),
                       std::cbegin(eventsBuffer) + eventsRead);

    return inputEvents;
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
