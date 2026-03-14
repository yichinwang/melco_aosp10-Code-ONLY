/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AndroidFwKeyEventProcessor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

AndroidFwKeyEventProcessor::AndroidFwKeyEventProcessor(
    IAndroidFwKeyEventNotifier& androidFwKeyEventNotifier,
    IKeyEventProcessor& secondPartyAppKeyEventProcessor,
    IKeyConverter& keyConverter)
    : mAndroidFwKeyEventNotifier{androidFwKeyEventNotifier}
    , mSecondPartyAppKeyEventProcessor{secondPartyAppKeyEventProcessor}
    , mKeyConverter{keyConverter}
{
}

void AndroidFwKeyEventProcessor::processKeyPressEvent(KeyUniqueId keyUniqueId)
{
    AndroidFwKey key;
    bool keyFound = mKeyConverter.keyUniqueIdToAndroidFwKey(keyUniqueId, key);

    bool keyNotified{false};
    if (keyFound) {
        keyNotified = mAndroidFwKeyEventNotifier.notifyKeyPressEvent(key);
    }

    if (keyNotified == false) {
        mSecondPartyAppKeyEventProcessor.processKeyPressEvent(keyUniqueId);
    }
    else {
        mPressedKeys.insert({keyUniqueId, key});
    }
}

auto AndroidFwKeyEventProcessor::processKeyShortPressEvent(KeyUniqueId keyUniqueId) -> void
{
    auto pressedKey{mPressedKeys.find(keyUniqueId)};
    if (pressedKey != mPressedKeys.end()) {
        auto androidFwKeyId{pressedKey->second};

        mAndroidFwKeyEventNotifier.notifyKeyShortPressEvent(androidFwKeyId);
    }
    else {
        mSecondPartyAppKeyEventProcessor.processKeyShortPressEvent(keyUniqueId);
    }
}

auto AndroidFwKeyEventProcessor::processKeyLongPressEvent(KeyUniqueId keyUniqueId) -> void
{
    auto pressedKey{mPressedKeys.find(keyUniqueId)};
    if (pressedKey != mPressedKeys.end()) {
        auto androidFwKeyId{pressedKey->second};

        mAndroidFwKeyEventNotifier.notifyKeyLongPressEvent(androidFwKeyId);
    }
    else {
        mSecondPartyAppKeyEventProcessor.processKeyLongPressEvent(keyUniqueId);
    }
}

auto AndroidFwKeyEventProcessor::processKeyReleaseEvent(KeyUniqueId keyUniqueId) -> void
{
    auto pressedKey{mPressedKeys.find(keyUniqueId)};
    if (pressedKey != mPressedKeys.end()) {
        auto androidFwKeyId{pressedKey->second};

        mAndroidFwKeyEventNotifier.notifyKeyReleaseEvent(androidFwKeyId);
        mPressedKeys.erase(pressedKey);
    }
    else {
        mSecondPartyAppKeyEventProcessor.processKeyReleaseEvent(keyUniqueId);
    }
}

auto AndroidFwKeyEventProcessor::processKnobTurnEvent(KeyUniqueId keyUniqueId, int data) -> void
{
    AndroidFwKey key;
    bool keyFound = mKeyConverter.keyUniqueIdToAndroidFwKey(keyUniqueId, key);

    bool keyNotified{false};
    if (keyFound) {
        keyNotified = mAndroidFwKeyEventNotifier.notifyKnobTurnEvent(key, data);
    }

    if (keyNotified == false) {
        mSecondPartyAppKeyEventProcessor.processKnobTurnEvent(keyUniqueId, data);
    }
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
