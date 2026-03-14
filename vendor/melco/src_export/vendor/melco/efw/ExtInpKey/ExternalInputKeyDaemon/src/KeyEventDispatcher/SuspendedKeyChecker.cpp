/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SuspendedKeyChecker.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

SuspendedKeyChecker::SuspendedKeyChecker(IKeyEventProcessor& nextKeyEventProcessor,
                                         IKeySuspendStatus& keySuspendStatus)
    : mNextKeyEventProcessor{nextKeyEventProcessor}
    , mKeySuspendStatus{keySuspendStatus}
{
}

auto SuspendedKeyChecker::processKeyPressEvent(KeyUniqueId keyUniqueId) -> void
{
    if (!mKeySuspendStatus.isKeyNotificationSuspended(keyUniqueId)) {
        mPressedKeys.insert(keyUniqueId);
        mNextKeyEventProcessor.processKeyPressEvent(keyUniqueId);
    }
}

auto SuspendedKeyChecker::processKeyShortPressEvent(KeyUniqueId keyUniqueId) -> void
{
    if (mPressedKeys.find(keyUniqueId) != mPressedKeys.end()) {
        mNextKeyEventProcessor.processKeyShortPressEvent(keyUniqueId);
    }
}

auto SuspendedKeyChecker::processKeyLongPressEvent(KeyUniqueId keyUniqueId) -> void
{
    if (mPressedKeys.find(keyUniqueId) != mPressedKeys.end()) {
        mNextKeyEventProcessor.processKeyLongPressEvent(keyUniqueId);
    }
}

auto SuspendedKeyChecker::processKeyReleaseEvent(KeyUniqueId keyUniqueId) -> void
{
    auto pressedKeyIt = mPressedKeys.find(keyUniqueId);
    if (pressedKeyIt != mPressedKeys.end()) {
        mNextKeyEventProcessor.processKeyReleaseEvent(keyUniqueId);
        mPressedKeys.erase(pressedKeyIt);
    }
}

auto SuspendedKeyChecker::processKnobTurnEvent(KeyUniqueId keyUniqueId, int data) -> void
{
    if (!mKeySuspendStatus.isKeyNotificationSuspended(keyUniqueId)) {
        mNextKeyEventProcessor.processKnobTurnEvent(keyUniqueId, data);
    }
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
