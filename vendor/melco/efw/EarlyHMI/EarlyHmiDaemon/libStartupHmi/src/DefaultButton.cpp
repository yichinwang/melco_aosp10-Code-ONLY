/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DefaultButton.h"
#include "TouchEvent.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

void DefaultButton::notifyEvent(std::shared_ptr<Event> event, const bool /* click */)
{
    if (event->getEventType() != Event::EventType_TouchEvent) {
        return;
    }

    std::shared_ptr<TouchEvent> touchEvent = std::static_pointer_cast<TouchEvent>(event);

    bool pressed = touchEvent->getAction() == TouchEvent::Action::ACTION_BUTTON_PRESS;
    setPressedState(pressed);
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
// LCOV_EXCL_START
}  // namespace com
   // LCOV_EXCL_STOP