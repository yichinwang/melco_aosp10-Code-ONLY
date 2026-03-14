/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EventProcessor/ExternalEventsHandler.h"
#include "EventProcessor/InternalEventConvertor.h"
#include "Log/LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

ExternalEventsHandler::ExternalEventsHandler(std::weak_ptr<IInternalEventPusher> dispatcher)
    : mDispatcher{dispatcher}
{
}

ExternalEventsHandler::~ExternalEventsHandler() {}

void ExternalEventsHandler::onQCarCamEvent(const EQCarCamEvent event)
{
    EInternalEvent intEvent = internaleventconvertor::qCarCamEventToInternalEvent(event);

    if (intEvent != EInternalEvent::UndefinedEvent) {
        if (auto dispatcher = mDispatcher.lock())
            dispatcher->pushEvent(intEvent);
    }
}

void ExternalEventsHandler::onEarlyMainEvent(const EEarlyMainEvent event)
{
    EInternalEvent intEvent = internaleventconvertor::earlyMainEventToInternalEvent(event);

    if (intEvent != EInternalEvent::UndefinedEvent) {
        if (auto dispatcher = mDispatcher.lock())
            dispatcher->pushEvent(intEvent);
    }
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
