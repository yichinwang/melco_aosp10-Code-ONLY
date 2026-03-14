/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "SecondPartyAppKeyEventProcessor.h"

#include "SecondPartyAppKey.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

SecondPartyAppKeyEventProcessor::SecondPartyAppKeyEventProcessor(
    ISecondPartyAppKeyEventNotifier& secPartAppKeyEventNotifier,
    IKeyEventProcessor& keyEventProcessor,
    IKeyConverter& keyConverter)
    : mSecPartAppKeyEventNotifier{secPartAppKeyEventNotifier}
    , mKeyEventProcessor{keyEventProcessor}
    , mKeyConverter{keyConverter}
{
}

auto SecondPartyAppKeyEventProcessor::processKeyPressEvent(KeyUniqueId keyUniqueId) -> void
{
    SecondPartyAppKey key;
    bool keyFound = mKeyConverter.keyUniqueIdToSecondPartyAppKey(keyUniqueId, key);

    bool keyNotified{false};
    if (keyFound) {
        keyNotified = mSecPartAppKeyEventNotifier.notifyKeyPressEvent(key);
    }

    if (keyNotified == false) {
        mKeyEventProcessor.processKeyPressEvent(keyUniqueId);
    }
    else {
        mPressedKeys.insert({keyUniqueId, key});
    }
}

auto SecondPartyAppKeyEventProcessor::processKeyShortPressEvent(KeyUniqueId keyUniqueId) -> void
{
    auto pressedKey{mPressedKeys.find(keyUniqueId)};
    if (pressedKey != mPressedKeys.end()) {
        auto secondPartyAppKeyId{pressedKey->second};

        mSecPartAppKeyEventNotifier.notifyKeyShortPressEvent(secondPartyAppKeyId);
    }
    else {
        mKeyEventProcessor.processKeyShortPressEvent(keyUniqueId);
    }
}

auto SecondPartyAppKeyEventProcessor::processKeyLongPressEvent(KeyUniqueId keyUniqueId) -> void
{
    auto pressedKey{mPressedKeys.find(keyUniqueId)};
    if (pressedKey != mPressedKeys.end()) {
        auto secondPartyAppKeyId{pressedKey->second};

        mSecPartAppKeyEventNotifier.notifyKeyLongPressEvent(secondPartyAppKeyId);
    }
    else {
        mKeyEventProcessor.processKeyLongPressEvent(keyUniqueId);
    }
}

auto SecondPartyAppKeyEventProcessor::processKeyReleaseEvent(KeyUniqueId keyUniqueId) -> void
{
    auto pressedKey{mPressedKeys.find(keyUniqueId)};
    if (pressedKey != mPressedKeys.end()) {
        auto secondPartyAppKeyId{pressedKey->second};

        mSecPartAppKeyEventNotifier.notifyKeyReleaseEvent(secondPartyAppKeyId);
        mPressedKeys.erase(pressedKey);
    }
    else {
        mKeyEventProcessor.processKeyReleaseEvent(keyUniqueId);
    }
}

auto SecondPartyAppKeyEventProcessor::processKnobTurnEvent(KeyUniqueId keyUniqueId, int data)
    -> void
{
    SecondPartyAppKey key;
    bool keyFound = mKeyConverter.keyUniqueIdToSecondPartyAppKey(keyUniqueId, key);

    bool keyNotified{false};
    if (keyFound) {
        keyNotified = mSecPartAppKeyEventNotifier.notifyKnobTurnEvent(key, data);
    }

    if (keyNotified == false) {
        mKeyEventProcessor.processKnobTurnEvent(keyUniqueId, data);
    }
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
