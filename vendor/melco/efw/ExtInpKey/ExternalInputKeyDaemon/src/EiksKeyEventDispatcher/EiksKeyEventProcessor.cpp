/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EiksKeyEventProcessor.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

EiksKeyEventProcessor::EiksKeyEventProcessor(IKeyEventProcessor& keyEventProcessor,
                                             IKeyConverter& keyConverter)
    : mKeyEventProcessor{keyEventProcessor}
    , mKeyConverter{keyConverter}
{
}

void EiksKeyEventProcessor::processKeyPressEvent(SecondPartyAppKey secondPartyAppKey)
{
    KeyUniqueId keyUniqueId;
    bool keyFound = mKeyConverter.secondPartyAppKeyToKeyUniqueId(secondPartyAppKey, keyUniqueId);
    if (keyFound) {
        mKeyEventProcessor.processKeyPressEvent(keyUniqueId);
        mPressedKeys.insert({secondPartyAppKey, keyUniqueId});
    }
}

void EiksKeyEventProcessor::processKeyShortPressEvent(SecondPartyAppKey secondPartyAppKey)
{
    auto pressedKey{mPressedKeys.find(secondPartyAppKey)};
    if (pressedKey != mPressedKeys.end()) {
        auto keyId{pressedKey->second};

        mKeyEventProcessor.processKeyShortPressEvent(keyId);
    }
}

void EiksKeyEventProcessor::processKeyLongPressEvent(SecondPartyAppKey secondPartyAppKey)
{
    auto pressedKey{mPressedKeys.find(secondPartyAppKey)};
    if (pressedKey != mPressedKeys.end()) {
        auto keyId{pressedKey->second};

        mKeyEventProcessor.processKeyLongPressEvent(keyId);
    }
}

void EiksKeyEventProcessor::processKeyReleaseEvent(SecondPartyAppKey secondPartyAppKey)
{
    auto pressedKey{mPressedKeys.find(secondPartyAppKey)};
    if (pressedKey != mPressedKeys.end()) {
        auto keyId{pressedKey->second};

        mKeyEventProcessor.processKeyReleaseEvent(keyId);
        mPressedKeys.erase(pressedKey);
    }
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
