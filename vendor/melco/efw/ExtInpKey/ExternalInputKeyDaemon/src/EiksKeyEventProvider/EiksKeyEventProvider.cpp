/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EiksKeyEventProvider.h"
#include "ExternalInputKeyDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

EiksKeyEventProvider::EiksKeyEventProvider(IEiksKeyEventProcessor& keyEventProcessor,
                                           IExecutor& eventExecutor)
    : mKeyEventProcessor{keyEventProcessor}
    , mEventExecutor{eventExecutor}
{
}

auto EiksKeyEventProvider::onRequestKeyEventProcessing(SessionID sessionId,
                                                       SecondPartyAppKey secondPartyAppKey,
                                                       EKeyEvent keyEvent) -> void
{
    mEventExecutor.execute([=] {
        switch (keyEvent) {
        case PRESS_EVENT:
            MLOGD(EIKD, EiksKeyEventProvider_onRequestKeyEventProcessing_PRESS_event_received,
                  sessionId.toString(), static_cast<uint8_t>(secondPartyAppKey));
            mKeyEventProcessor.processKeyPressEvent(secondPartyAppKey);
            break;

        case SHORT_PRESS_EVENT:
            MLOGD(EIKD, EiksKeyEventProvider_onRequestKeyEventProcessing_SHORT_PRESS_event_received,
                  sessionId.toString(), static_cast<uint8_t>(secondPartyAppKey));
            mKeyEventProcessor.processKeyShortPressEvent(secondPartyAppKey);
            break;

        case LONG_PRESS_EVENT:
            MLOGD(EIKD, EiksKeyEventProvider_onRequestKeyEventProcessing_LONG_PRESS_event_received,
                  sessionId.toString(), static_cast<uint8_t>(secondPartyAppKey));
            mKeyEventProcessor.processKeyLongPressEvent(secondPartyAppKey);
            break;

        case RELEASE_EVENT:
            MLOGD(EIKD, EiksKeyEventProvider_onRequestKeyEventProcessing_RELEASE_event_received,
                  sessionId.toString(), static_cast<uint8_t>(secondPartyAppKey));
            mKeyEventProcessor.processKeyReleaseEvent(secondPartyAppKey);
            break;

        default:
            MLOGE(EIKD, EiksKeyEventProvider_onRequestKeyEventProcessing_Unknown_event_received,
                  sessionId.toString(), static_cast<uint8_t>(secondPartyAppKey), keyEvent);
            break;
        }
    });
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
