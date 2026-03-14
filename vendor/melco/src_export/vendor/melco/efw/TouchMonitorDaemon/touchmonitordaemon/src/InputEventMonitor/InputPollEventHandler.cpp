/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InputPollEventHandler.h"

#include "IInputEventListener.h"
#include "IInputEventReader.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace touchmonitordaemon {

InputPollEventHandler::InputPollEventHandler(IInputEventReader& inputEventReader,
                                             IInputEventListener& inputEventListener)
    : mInputEventReader{inputEventReader}
    , mInputEventListener(inputEventListener)
{
}

void InputPollEventHandler::onPollEvent(const std::vector<int>& fds)
{
    std::vector<input_event> inputEvents;

    for (const auto fd : fds) {
        const auto events = mInputEventReader.readEvents(fd);
        inputEvents.insert(std::cend(inputEvents), std::cbegin(events), std::cend(events));
    }

    if (!inputEvents.empty()) {
        mInputEventListener.onInputEvent(inputEvents);
    }
}

}  // namespace touchmonitordaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
