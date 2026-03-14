/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MonitorNotifier.h"

#include "ExternalInputKeyDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

MonitorNotifier::MonitorNotifier(IMessageServer& messageServer,
                                 MonitorNotifier::IMonitorListenerProvider& listenerProvider)
    : mMessageServer{messageServer}
    , mMonitorListenerProvider{listenerProvider}
{
}

bool MonitorNotifier::notifyKeyPressEvent(EKey key) { return notifyListeners(key, PRESS_EVENT); }

void MonitorNotifier::notifyKeyShortPressEvent(EKey key)
{
    notifyListeners(key, SHORT_PRESS_EVENT);
}

void MonitorNotifier::notifyKeyLongPressEvent(EKey key) { notifyListeners(key, LONG_PRESS_EVENT); }

void MonitorNotifier::notifyKeyReleaseEvent(EKey key) { notifyListeners(key, RELEASE_EVENT); }

bool MonitorNotifier::notifyKnobTurnEvent(EKey key, int data)
{
    bool result{false};

    EKeyEvent value{data};
    std::vector<Listener> listeners = mMonitorListenerProvider.getMonitorListeners(key);
    if (!listeners.empty()) {
        for (auto listener : listeners) {
            MLOGD(EIKD, MonitorNotifier_notifyKnobTurnEvent_Client_notified, listener.toString(),
                  static_cast<uint8_t>(key), static_cast<uint8_t>(value));

            mMessageServer.sendMonitorKeyEventMsg(listener, key, value);

            result = true;
        }
    }

    return result;
}

bool MonitorNotifier::notifyKeyPressEvent(AndroidFwKey) { return false; }

void MonitorNotifier::notifyKeyShortPressEvent(AndroidFwKey) {}

void MonitorNotifier::notifyKeyLongPressEvent(AndroidFwKey) {}

void MonitorNotifier::notifyKeyReleaseEvent(AndroidFwKey) {}

bool MonitorNotifier::notifyKnobTurnEvent(AndroidFwKey, int) { return false; }

bool MonitorNotifier::notifyKeyPressEvent(SecondPartyAppKey) { return false; }

void MonitorNotifier::notifyKeyShortPressEvent(SecondPartyAppKey) {}

void MonitorNotifier::notifyKeyLongPressEvent(SecondPartyAppKey) {}

void MonitorNotifier::notifyKeyReleaseEvent(SecondPartyAppKey) {}

bool MonitorNotifier::notifyKnobTurnEvent(SecondPartyAppKey, int) { return false; }

bool MonitorNotifier::notifyListeners(EKey key, EKeyEvent event)
{
    bool result{false};

    std::vector<Listener> listeners = mMonitorListenerProvider.getMonitorListeners(key);
    if (!listeners.empty()) {
        for (auto listener : listeners) {
            MLOGD(EIKD, MonitorNotifier_Client_notified, eKeyEventToStr(event), listener.toString(),
                  static_cast<uint8_t>(key));

            mMessageServer.sendMonitorKeyEventMsg(listener, key, event);

            result = true;
        }
    }

    return result;
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
