/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SecondPartyAppKeyEventNotifier.h"

#include "ExternalInputKeyDaemonLog.h"

#include <Error.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

SecondPartyAppKeyEventNotifier::SecondPartyAppKeyEventNotifier(IMessageServer& messageServer)
    : mMessageServer{messageServer}
{
}

void SecondPartyAppKeyEventNotifier::onSubscribeSecondPartyAppKeyEvents(SessionID sessionId)
{
    std::lock_guard<std::mutex> lock(mSessionIdMutex);
    mSessionId = sessionId;
    mMessageServer.sendSubscribeSecondPartyAppKeyEventsResultMsg(sessionId,
                                                                 common::Error::ERR_SUCCESS);

    if (!mListenerSet) {
        mListenerSet = true;
        MLOGI(EIKD,
              SecondPartyAppKeyEventNotifier_onSubscribeSecondPartyAppKeyEvents_Listener_is_set,
              sessionId.toString());
    }
    else {
        MLOGW(EIKD,
              SecondPartyAppKeyEventNotifier_onSubscribeSecondPartyAppKeyEvents_Listener_is_reset,
              sessionId.toString());
    }
}

auto SecondPartyAppKeyEventNotifier::notifyKeyPressEvent(SecondPartyAppKey key) -> bool
{
    std::lock_guard<std::mutex> lock(mSessionIdMutex);
    bool success{false};

    if (mListenerSet) {
        MLOGD(EIKD, SecondPartyAppKeyEventNotifier_notifyKeyPressEvent_Send_PRESS_event_to_client,
              mSessionId.toString(), static_cast<uint8_t>(key));

        mMessageServer.sendSecondPartyAppKeyEventMsg(mSessionId, key, PRESS_EVENT);
        mPressedKeys.insert({key, mSessionId});

        success = true;
    }
    else {
        MLOGE(EIKD, SecondPartyAppKeyEventNotifier_notifyKeyPressEvent_No_listener_to_notify);
    }

    return success;
}

auto SecondPartyAppKeyEventNotifier::notifyKeyShortPressEvent(SecondPartyAppKey key) -> void
{
    auto pressedKey{mPressedKeys.find(key)};
    if (pressedKey != mPressedKeys.end()) {
        auto sessionId{pressedKey->second};

        MLOGD(EIKD,
              SecondPartyAppKeyEventNotifier_notifyKeyShortPressEvent_Send_SHORT_PRESS_to_client,
              sessionId.toString(), static_cast<uint8_t>(key));

        mMessageServer.sendSecondPartyAppKeyEventMsg(sessionId, key, SHORT_PRESS_EVENT);
    }
}

auto SecondPartyAppKeyEventNotifier::notifyKeyLongPressEvent(SecondPartyAppKey key) -> void
{
    auto pressedKey{mPressedKeys.find(key)};
    if (pressedKey != mPressedKeys.end()) {
        auto sessionId{pressedKey->second};

        MLOGD(EIKD,
              SecondPartyAppKeyEventNotifier_notifyKeyLongPressEvent_Send_LONG_PRESS_to_client,
              mSessionId.toString(), static_cast<uint8_t>(key));

        mMessageServer.sendSecondPartyAppKeyEventMsg(sessionId, key, LONG_PRESS_EVENT);
    }
}

auto SecondPartyAppKeyEventNotifier::notifyKeyReleaseEvent(SecondPartyAppKey key) -> void
{
    auto pressedKey{mPressedKeys.find(key)};
    if (pressedKey != mPressedKeys.end()) {
        auto sessionId{pressedKey->second};

        MLOGD(EIKD, SecondPartyAppKeyEventNotifier_notifyKeyReleaseEvent_Send_RELEASE_to_client,
              sessionId.toString(), static_cast<uint8_t>(key));

        mMessageServer.sendSecondPartyAppKeyEventMsg(sessionId, key, RELEASE_EVENT);
        mPressedKeys.erase(pressedKey);
    }
}

auto SecondPartyAppKeyEventNotifier::notifyKnobTurnEvent(SecondPartyAppKey /*key*/, int /*data*/)
    -> bool
{
    std::lock_guard<std::mutex> lock(mSessionIdMutex);
    bool success{false};

    MLOGE(EIKD, SecondPartyAppKeyEventNotifier_notifyKnobTurnEvent_Not_implemented);

    return success;
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
