/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventProcessor/InternalEventPusher.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

InternalEventPusher::InternalEventPusher(std::weak_ptr<IInternalEventPusher> dispatcher)
    : mDispatcher{dispatcher}
{
}

void InternalEventPusher::pushEvent(const EInternalEvent event)
{
    if (event <= EInternalEvent::UndefinedEvent) {
        if (auto dispatcher = mDispatcher.lock())
            dispatcher->pushEvent(event);
    }
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
