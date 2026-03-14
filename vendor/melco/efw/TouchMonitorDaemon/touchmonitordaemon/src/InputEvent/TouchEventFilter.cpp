/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TouchEventFilter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

TouchEventFilter::TouchEventFilter(IInputEventListener& inputEventListener)
    : mInputEventListener{inputEventListener}
{
}

static inline bool isAbs(input_event event) { return event.type == EV_ABS; }

static inline bool isExpectedCode(input_event event)
{
    return event.code == ABS_MT_SLOT || event.code == ABS_MT_POSITION_X ||
           event.code == ABS_MT_POSITION_Y || event.code == ABS_MT_TRACKING_ID;
}

void TouchEventFilter::onInputEvent(const std::vector<input_event>& inputEvents)
{
    std::vector<input_event> touchEvents;
    std::copy_if(std::cbegin(inputEvents), std::cend(inputEvents), std::back_inserter(touchEvents),
                 [](const auto& event) { return isAbs(event) && isExpectedCode(event); });
    if (!touchEvents.empty()) {
        mInputEventListener.onInputEvent(touchEvents);
    }
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
