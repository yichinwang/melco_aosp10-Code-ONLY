/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SuspendedKeyManager.h"
#include "ExternalInputKeyDaemonLog.h"

#include <Error.h>

#include <algorithm>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

SuspendedKeyManager::SuspendedKeyManager(ISuspendKeyRequests& suspendKeyRequests,
                                         IMessageServer& messageServer)
    : mSuspendKeyRequests{suspendKeyRequests}
    , mMessageServer{messageServer}
{
}

SuspendedKeyManager::~SuspendedKeyManager() {}

auto SuspendedKeyManager::suspendKeyEvents(SessionID sessionId, EKey key) -> bool
{
    bool success{false};

    success = addSuspendKeyRequest(sessionId, key);
    common::Error msgResult = success ? common::Error::ERR_SUCCESS : common::Error::ERR_FAILED;
    mMessageServer.sendSuspendKeyEventsResultMsg(sessionId, key, msgResult);

    return success;
}

auto SuspendedKeyManager::suspendKeyEvents(SessionID sessionId, std::vector<EKey> keys) -> bool
{
    bool success{true};

    for (auto& key : keys) {
        addSuspendKeyRequest(sessionId, key);
    }
    common::Error msgResult = success ? common::Error::ERR_SUCCESS : common::Error::ERR_FAILED;
    mMessageServer.sendSuspendKeyEventsListResultMsg(sessionId, msgResult);

    return success;
}

auto SuspendedKeyManager::resumeKeyEvents(SessionID sessionId, EKey key) -> bool
{
    bool success{false};

    success = removeSuspendKeyRequest(sessionId, key);
    common::Error msgResult = success ? common::Error::ERR_SUCCESS : common::Error::ERR_FAILED;
    mMessageServer.sendResumeKeyEventsResultMsg(sessionId, key, msgResult);

    return success;
}

auto SuspendedKeyManager::resumeKeyEvents(SessionID sessionId, std::vector<EKey> keys) -> bool
{
    bool success{true};

    for (auto& key : keys) {
        removeSuspendKeyRequest(sessionId, key);
    }
    common::Error msgResult = success ? common::Error::ERR_SUCCESS : common::Error::ERR_FAILED;
    mMessageServer.sendResumeKeyEventsListResultMsg(sessionId, msgResult);

    return success;
}

auto SuspendedKeyManager::onClientDisconnected(SessionID sessionId) -> void
{
    auto& sessionKeys = mSessions[sessionId];

    std::for_each(sessionKeys.begin(), sessionKeys.end(),
                  [this, sessionId](const EKey& key) { mSuspendKeyRequests.remove(key); });

    mSessions.erase(sessionId);
}

auto SuspendedKeyManager::addSuspendKeyRequest(SessionID sessionId, EKey key) -> bool
{
    MLOGI(EIKD, Suspend_key_events_request_received, static_cast<uint8_t>(key),
          sessionId.toString());

    bool success{false};
    if (isKeyMonitoredOnly(key)) {
        MLOGD(EIKD, SuspendKeyManager_keySuspend_not_allowed, static_cast<uint8_t>(key));
    }
    else {
        auto& sessionKeys = mSessions[sessionId];
        auto keyIt = std::find(sessionKeys.begin(), sessionKeys.end(), key);
        if (keyIt == sessionKeys.end()) {
            sessionKeys.push_back(key);
            success = mSuspendKeyRequests.add(key);
        }
    }

    if (success) {
        MLOGI(EIKD, Key_events_suspended, static_cast<uint8_t>(key), sessionId.toString());
    }

    return success;
}

auto SuspendedKeyManager::removeSuspendKeyRequest(SessionID sessionId, EKey key) -> bool
{
    MLOGI(EIKD, Resume_key_events_request_received, static_cast<uint8_t>(key),
          sessionId.toString());

    bool success{false};

    auto& sessionKeys = mSessions[sessionId];
    auto keyIt = std::find(sessionKeys.begin(), sessionKeys.end(), key);
    if (keyIt != sessionKeys.end()) {
        sessionKeys.erase(keyIt);
        success = mSuspendKeyRequests.remove(key);
    }

    if (success) {
        MLOGI(EIKD, Key_events_resumed, static_cast<uint8_t>(key), sessionId.toString());
    }

    return success;
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
