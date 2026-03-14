/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InputEventLogger.h"

#include "TmdLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

void InputEventLogger::onInputEvent(const std::vector<input_event>& inputEvents)
{
    for (const auto& inputEvent : inputEvents) {
        MLOGI(FuncId::MOTION_EVENT_ID, MotionLogId::MotionEvent, inputEvent.type, inputEvent.code,
              inputEvent.value);
    }
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
