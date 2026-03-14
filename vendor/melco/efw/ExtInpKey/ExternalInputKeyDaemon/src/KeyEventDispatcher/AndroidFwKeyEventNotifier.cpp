/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AndroidFwKeyEventNotifier.h"
#include "ExternalInputKeyDaemonLog.h"

#include <Error.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

AndroidFwKeyEventNotifier::AndroidFwKeyEventNotifier(IMessageServer& messageServer)
    : mMessageServer{messageServer}
{
}

void AndroidFwKeyEventNotifier::onSubscribeAndroidFwKeyEvents(SessionID sessionId)
{
    std::lock_guard<std::mutex> lock(mSessionIdMutex);
    mSessionId = sessionId;
    mMessageServer.sendSubscribeAndroidFwKeyEventsResultMsg(sessionId, common::Error::ERR_SUCCESS);

    if (!mListenerSet) {
        mListenerSet = true;
        MLOGI(EIKD, AndroidFwKeyEventNotifier_onSubscribeAndroidFwKeyEvents_Listener_is_set,
              sessionId.toString());
    }
    else {
        MLOGW(EIKD, AndroidFwKeyEventNotifier_onSubscribeAndroidFwKeyEvents_Listener_is_reset,
              sessionId.toString());
    }
}

auto AndroidFwKeyEventNotifier::notifyKeyPressEvent(AndroidFwKey key) -> bool
{
    std::lock_guard<std::mutex> lock(mSessionIdMutex);
    bool success{false};

    if (mListenerSet) {
        MLOGD(EIKD, AndroidFwKeyEventNotifier_notifyKeyPressEvent_Send_PRESS_event_to_client,
              mSessionId.toString(), static_cast<uint8_t>(key));

        mMessageServer.sendAndroidFwKeyEventMsg(mSessionId, key, PRESS_EVENT);
        mPressedKeys.insert({key, mSessionId});

        success = true;
    }
    else {
        MLOGE(EIKD, AndroidFwKeyEventNotifier_notifyKeyPressEvent_No_listener_to_notify);
    }

    return success;
}

auto AndroidFwKeyEventNotifier::notifyKeyShortPressEvent(AndroidFwKey key) -> void
{
    auto pressedKey{mPressedKeys.find(key)};
    if (pressedKey != mPressedKeys.end()) {
        auto sessionId{pressedKey->second};

        MLOGD(EIKD, AndroidFwKeyEventNotifier_notifyKeyShortPressEvent_Send_SHORT_PRESS_to_client,
              sessionId.toString(), static_cast<uint8_t>(key));

        mMessageServer.sendAndroidFwKeyEventMsg(sessionId, key, SHORT_PRESS_EVENT);
    }
}

auto AndroidFwKeyEventNotifier::notifyKeyLongPressEvent(AndroidFwKey key) -> void
{
    auto pressedKey{mPressedKeys.find(key)};
    if (pressedKey != mPressedKeys.end()) {
        auto sessionId{pressedKey->second};

        MLOGD(EIKD, AndroidFwKeyEventNotifier_notifyKeyLongPressEvent_Send_LONG_PRESS_to_client,
              sessionId.toString(), static_cast<uint8_t>(key));

        mMessageServer.sendAndroidFwKeyEventMsg(sessionId, key, LONG_PRESS_EVENT);
    }
}

auto AndroidFwKeyEventNotifier::notifyKeyReleaseEvent(AndroidFwKey key) -> void
{
    auto pressedKey{mPressedKeys.find(key)};
    if (pressedKey != mPressedKeys.end()) {
        auto sessionId{pressedKey->second};

        MLOGD(EIKD, AndroidFwKeyEventNotifier_notifyKeyReleaseEvent_Send_RELEASE_to_client,
              sessionId.toString(), static_cast<uint8_t>(key));

        mMessageServer.sendAndroidFwKeyEventMsg(sessionId, key, RELEASE_EVENT);
        mPressedKeys.erase(pressedKey);
    }
}

auto AndroidFwKeyEventNotifier::notifyKnobTurnEvent(AndroidFwKey /*key*/, int /*data*/) -> bool
{
    std::lock_guard<std::mutex> lock(mSessionIdMutex);
    bool success{false};

    MLOGE(EIKD, AndroidFwKeyEventNotifier_notifyKnobTurnEvent_Not_implemented);

    return success;
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
