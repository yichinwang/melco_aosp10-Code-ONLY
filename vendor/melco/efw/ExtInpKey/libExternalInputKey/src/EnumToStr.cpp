/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Keys.h"

#include <unordered_map>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {

static const std::unordered_map<EKeyEvent, const char*> eKeyEventToStrMap = {
    {RELEASE_EVENT, "RELEASE_EVENT"},
    {PRESS_EVENT, "PRESS_EVENT"},
    {SHORT_PRESS_EVENT, "SHORT_PRESS_EVENT"},
    {LONG_PRESS_EVENT, "LONG_PRESS_EVENT"},
};

const char* eKeyEventToStr(EKeyEvent event)
{
    const char* eventName = "UNKNOWN";

    if (eKeyEventToStrMap.count(event)) {
        eventName = eKeyEventToStrMap.at(event);
    }

    return eventName;
}

}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
