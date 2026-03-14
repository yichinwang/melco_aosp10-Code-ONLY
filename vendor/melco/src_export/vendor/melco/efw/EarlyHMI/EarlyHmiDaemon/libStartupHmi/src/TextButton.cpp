/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TextButton.h"
#include "TouchEvent.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

void TextButton::notifyEvent(std::shared_ptr<Event> event, const bool /* click */)
{
    if (event->getEventType() != Event::EventType_TouchEvent) {
        return;
    }

    std::shared_ptr<TouchEvent> touchEvent = std::static_pointer_cast<TouchEvent>(event);

    bool pressed = touchEvent->getAction() == TouchEvent::Action::ACTION_BUTTON_PRESS;
    setPressedState(pressed);
}

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
   // LCOV_EXCL_STOP