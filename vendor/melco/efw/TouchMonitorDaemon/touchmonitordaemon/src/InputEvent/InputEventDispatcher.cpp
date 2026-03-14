/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InputEventDispatcher.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

void InputEventDispatcher::onInputEvent(const std::vector<input_event>& inputEvents)
{
    for (const auto& listener : mListeners) {
        listener->onInputEvent(inputEvents);
    }
}

void InputEventDispatcher::addListener(IInputEventListener& listener)
{
    mListeners.emplace_back(&listener);
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
