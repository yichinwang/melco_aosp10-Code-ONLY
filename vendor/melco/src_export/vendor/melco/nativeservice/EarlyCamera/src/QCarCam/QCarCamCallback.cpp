/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "QCarCamCallback.h"
#include "LogConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlycamera {

QCarCamCallback& QCarCamCallback::getInstance()
{
    static QCarCamCallback instance{};
    return instance;
}

void QCarCamCallback::setCallBackSubscriber(IQCarCamEventSubscriber* callbackSubscriber)
{
    EarlyLogI("QCarCamCallback::setCallBackSubscriber");

    mCallbackSubscriber = callbackSubscriber;
}

void QCarCamCallback::onQCarCamEvent(qcarcam_hndl_t handle,
                                     qcarcam_event_t eventId,
                                     qcarcam_event_payload_t* payload)
{
    auto& qcarCamCallback = QCarCamCallback::getInstance();

    do {
        if (!qcarCamCallback.mCallbackSubscriber) {
            EarlyLogW("QCarCamCallback::onQCarCamEvent: qcarcam subscriber is nullptr");
            break;
        }

        if (!qcarCamCallback.mCallbackSubscriber->isEligibleHandle(handle)) {
            EarlyLogW("QCarCamCallback::onQCarCamEvent: received event for unknown handle");
            break;
        }

        if (!payload) {
            EarlyLogW("QCarCamCallback::onQCarCamEvent: received payload is nullptr");
            break;
        }

        EQCarCamEvent event = qcarCamCallback.processQCarCamEvent(eventId, payload->uint_payload);
        qcarCamCallback.mCallbackSubscriber->processEvent(event);

    } while (false);
}

EQCarCamEvent QCarCamCallback::processQCarCamEvent(qcarcam_event_t eventId, uint32_t payload)
{
    EQCarCamEvent event{EQCarCamEvent::EUndefinedEvent};
    switch (eventId) {
    case QCARCAM_EVENT_FRAME_READY:
        event = EQCarCamEvent::EFrameReadyEvent;
        break;
    case QCARCAM_EVENT_INPUT_SIGNAL:
        switch (payload) {
        case QCARCAM_INPUT_SIGNAL_VALID:
            event = EQCarCamEvent::EInputAvailableEvent;
            break;
        case QCARCAM_INPUT_SIGNAL_LOST:
            event = EQCarCamEvent::EInputUnavailableEvent;
            break;
        default:
            EarlyLogW("QCarCamCallback::processQCarCamEvent: undefined input payload %d",
                      static_cast<int32_t>(payload));
            break;
        }
        break;
    case QCARCAM_EVENT_ERROR:
        event = EQCarCamEvent::EErrorEvent;
        break;
    default:
        EarlyLogW("QCarCamCallback::processQCarCamEvent: undefined event id %d",
                  static_cast<int32_t>(eventId));
        break;
    }

    return event;
}

QCarCamCallback::QCarCamCallback()
    : mCallbackSubscriber{nullptr}
{
}

QCarCamCallback::~QCarCamCallback()
{
    EarlyLogI("QCarCamCallback:: destructor");
    mCallbackSubscriber = nullptr;
}

}  // namespace earlycamera
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
