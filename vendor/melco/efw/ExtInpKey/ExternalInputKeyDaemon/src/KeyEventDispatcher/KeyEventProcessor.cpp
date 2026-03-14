/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyEventProcessor.h"
#include "ExternalInputKeyDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

KeyEventProcessor::KeyEventProcessor(IKeyEventNotifier& keyNotifier, IKeyConverter& keyConverter)
    : mKeyEventNotifier{keyNotifier}
    , mKeyConverter{keyConverter}
{
}

auto KeyEventProcessor::processKeyPressEvent(KeyUniqueId keyUniqueId) -> void
{
    EKey key;
    bool keyFound = mKeyConverter.keyUniqueIdToEkey(keyUniqueId, key);

    if (keyFound) {
        mKeyEventNotifier.notifyKeyPressEvent(key);
        mPressedKeys.insert({keyUniqueId, key});
    }
}

auto KeyEventProcessor::processKeyShortPressEvent(KeyUniqueId keyUniqueId) -> void
{
    auto pressedKey{mPressedKeys.find(keyUniqueId)};
    if (pressedKey != mPressedKeys.end()) {
        auto keyId{pressedKey->second};

        mKeyEventNotifier.notifyKeyShortPressEvent(keyId);
    }
}

auto KeyEventProcessor::processKeyLongPressEvent(KeyUniqueId keyUniqueId) -> void
{
    auto pressedKey{mPressedKeys.find(keyUniqueId)};
    if (pressedKey != mPressedKeys.end()) {
        auto keyId{pressedKey->second};

        mKeyEventNotifier.notifyKeyLongPressEvent(keyId);
    }
}

auto KeyEventProcessor::processKeyReleaseEvent(KeyUniqueId keyUniqueId) -> void
{
    auto pressedKey{mPressedKeys.find(keyUniqueId)};
    if (pressedKey != mPressedKeys.end()) {
        auto keyId{pressedKey->second};

        mKeyEventNotifier.notifyKeyReleaseEvent(keyId);
        mPressedKeys.erase(pressedKey);
    }
}

auto KeyEventProcessor::processKnobTurnEvent(KeyUniqueId keyUniqueId, int data) -> void
{
    EKey key;
    bool keyFound = mKeyConverter.keyUniqueIdToEkey(keyUniqueId, key);

    if (keyFound) {
        mKeyEventNotifier.notifyKnobTurnEvent(key, data);
    }
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
