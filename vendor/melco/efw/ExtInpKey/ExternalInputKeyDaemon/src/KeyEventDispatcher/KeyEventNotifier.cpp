/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyEventNotifier.h"
#include "ExternalInputKeyDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

KeyEventNotifier::KeyEventNotifier(IMessageServer& messageServer, ListenerManager& listenerManager)
    : mMessageServer{messageServer}
    , mListenerManager{listenerManager}
{
}

auto KeyEventNotifier::notifyKeyPressEvent(EKey key) -> bool
{
    bool success{false};

    EKeyPriority priority;
    SessionID sessionId;
    if (mListenerManager.getPressListener(key, priority, sessionId)) {
        MLOGD(EIKD, KeyEventNotifier_notifyKeyPressEvent_Send_PRESS_event_to_client,
              sessionId.toString(), static_cast<uint8_t>(key));

        mMessageServer.sendKeyEventMsg(sessionId, key, priority, PRESS_EVENT);
        mPressedKeys.insert({key, {sessionId, priority}});

        success = true;
    }

    return success;
}

auto KeyEventNotifier::notifyKeyShortPressEvent(EKey key) -> void
{
    auto pressedKey{mPressedKeys.find(key)};
    if (pressedKey != mPressedKeys.end()) {
        auto listenerInfo{pressedKey->second};

        MLOGD(EIKD, KeyEventNotifier_notifyKeyShortPressEvent_Send_SHORT_PRESS_to_client,
              listenerInfo.sessionId.toString(), static_cast<uint8_t>(key));

        mMessageServer.sendKeyEventMsg(listenerInfo.sessionId, key, listenerInfo.priority,
                                       SHORT_PRESS_EVENT);
    }

    notifyStandAloneKeyShortPressEvent(key);
}

auto KeyEventNotifier::notifyKeyLongPressEvent(EKey key) -> void
{
    auto pressedKey{mPressedKeys.find(key)};
    if (pressedKey != mPressedKeys.end()) {
        auto listenerInfo{pressedKey->second};

        MLOGD(EIKD, KeyEventNotifier_notifyKeyLongPressEvent_Send_LONG_PRESS_to_client,
              listenerInfo.sessionId.toString(), static_cast<uint8_t>(key));

        mMessageServer.sendKeyEventMsg(listenerInfo.sessionId, key, listenerInfo.priority,
                                       LONG_PRESS_EVENT);
    }

    notifyStandAloneKeyLongPressEvent(key);
}

auto KeyEventNotifier::notifyKeyReleaseEvent(EKey key) -> void
{
    auto pressedKey{mPressedKeys.find(key)};
    if (pressedKey != mPressedKeys.end()) {
        auto listenerInfo{pressedKey->second};

        MLOGD(EIKD, KeyEventNotifier_notifyKeyReleaseEvent_Send_RELEASE_to_client,
              listenerInfo.sessionId.toString(), static_cast<uint8_t>(key));

        mMessageServer.sendKeyEventMsg(listenerInfo.sessionId, key, listenerInfo.priority,
                                       RELEASE_EVENT);
        mPressedKeys.erase(pressedKey);
    }
}

auto KeyEventNotifier::notifyKnobTurnEvent(EKey key, int data) -> bool
{
    bool success{false};

    EKeyEvent value{data};

    EKeyPriority priority;
    SessionID sessionId;
    if (mListenerManager.getPressListener(key, priority, sessionId)) {
        MLOGD(EIKD, KeyEventNotifier_notifyKnobTurnEvent_Send_KNOB_TURN_to_client,
              sessionId.toString(), static_cast<uint8_t>(key), priority,
              static_cast<uint8_t>(value));

        mMessageServer.sendKeyEventMsg(sessionId, key, priority, value);

        success = true;
    }

    return success;
}

auto KeyEventNotifier::notifyStandAloneKeyShortPressEvent(EKey key) -> void
{
    auto priority{getPressListenerPriority(key)};

    if (priority < PRIORITY_INTERRUPT) {
        SessionID shortPressListener;
        if (mListenerManager.getShortPressListener(key, shortPressListener)) {
            MLOGD(EIKD,
                  KeyEventNotifier_notifyStandAloneKeyShortPressEvent_Send_SHORT_PRESS_to_client,
                  shortPressListener.toString(), static_cast<uint8_t>(key));

            mMessageServer.sendStandAloneKeyShortPressEventMsg(shortPressListener, key);
        }
    }
}

auto KeyEventNotifier::notifyStandAloneKeyLongPressEvent(EKey key) -> void
{
    auto priority{getPressListenerPriority(key)};

    if (priority < PRIORITY_INTERRUPT) {
        SessionID longPressListener;
        if (mListenerManager.getLongPressListener(key, longPressListener)) {
            MLOGD(EIKD,
                  KeyEventNotifier_notifyStandAloneKeyLongPressEvent_Send_LONG_PRESS_to_client,
                  longPressListener.toString(), static_cast<uint8_t>(key));

            mMessageServer.sendStandAloneKeyLongPressEventMsg(longPressListener, key);
        }
    }
}

auto KeyEventNotifier::getPressListenerPriority(EKey key) -> EKeyPriority
{
    EKeyPriority priority{PRIORITY_MIN};
    SessionID sessionId;
    if (mListenerManager.getPressListener(key, priority, sessionId) == false) {
        priority = PRIORITY_MIN;
    }
    return priority;
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
