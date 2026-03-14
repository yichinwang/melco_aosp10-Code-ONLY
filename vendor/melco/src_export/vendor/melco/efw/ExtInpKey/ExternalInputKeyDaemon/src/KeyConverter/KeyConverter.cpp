/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyConverter.h"
#include "AndroidFwKey.h"
#include "Keys.h"
#include "SecondPartyAppKey.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

KeyConverter::KeyConverter()
{
    mKeyUniqueIdToEkeyMapping = {
        {KeyUniqueId::BROWSE_ENTER, BROWSE_ENTER},
        {KeyUniqueId::SCREEN_OFF, SCREEN_OFF},
        {KeyUniqueId::TUNE_SCROLL, TUNE_SCROLL},
        {KeyUniqueId::SEEK_UP, SEEK_UP},
        {KeyUniqueId::SEEK_DOWN, SEEK_DOWN},
        {KeyUniqueId::PHONE_ANSWER, PHONE_ANSWER},
        {KeyUniqueId::PHONE_HANGUP, PHONE_HANGUP},
        {KeyUniqueId::MODE_ADVANCE, MODE_ADVANCE},
        {KeyUniqueId::VOICE_RECOGNITION, VOICE_RECOGNITION},
        {KeyUniqueId::PRESET, PRESET},
        {KeyUniqueId::RIGHT, RIGHT},
        {KeyUniqueId::LEFT, LEFT},
        {KeyUniqueId::OK, OK},
        {KeyUniqueId::PHONE, PHONE},
        {KeyUniqueId::BACK, BACK},
    };

    mKeyUniqueIdToAndroidFwKeyMapping = {};

    mKeyUniqueIdToSecondPartyAppKeyMapping = {};
}

auto KeyConverter::keyUniqueIdToEkey(KeyUniqueId keyUniqueId, EKey& key) -> bool
{
    auto keyIt = mKeyUniqueIdToEkeyMapping.find(keyUniqueId);

    if (keyIt != mKeyUniqueIdToEkeyMapping.end()) {
        key = keyIt->second;
        return true;
    }

    return false;
}

auto KeyConverter::keyUniqueIdToAndroidFwKey(KeyUniqueId keyUniqueId, AndroidFwKey& androidFwKey)
    -> bool
{
    auto keyIt = mKeyUniqueIdToAndroidFwKeyMapping.find(keyUniqueId);

    if (keyIt != mKeyUniqueIdToAndroidFwKeyMapping.end()) {
        androidFwKey = keyIt->second;
        return true;
    }

    return false;
}

auto KeyConverter::keyUniqueIdToSecondPartyAppKey(KeyUniqueId keyUniqueId,
                                                  SecondPartyAppKey& secondPartyAppKey) -> bool
{
    auto keyIt = mKeyUniqueIdToSecondPartyAppKeyMapping.find(keyUniqueId);

    if (keyIt != mKeyUniqueIdToSecondPartyAppKeyMapping.end()) {
        secondPartyAppKey = keyIt->second;
        return true;
    }

    return false;
}

auto KeyConverter::secondPartyAppKeyToEkey(SecondPartyAppKey secondPartyAppKey, EKey& key) -> bool
{
    KeyUniqueId keyUniqueId;

    if (secondPartyAppKeyToKeyUniqueId(secondPartyAppKey, keyUniqueId)) {
        return keyUniqueIdToEkey(keyUniqueId, key);
    }

    return false;
}

auto KeyConverter::secondPartyAppKeyToKeyUniqueId(SecondPartyAppKey secondPartyAppKey,
                                                  KeyUniqueId& keyUniqueId) -> bool
{
    auto keyIt = std::find_if(
        mKeyUniqueIdToSecondPartyAppKeyMapping.begin(),
        mKeyUniqueIdToSecondPartyAppKeyMapping.end(),
        [secondPartyAppKey](const auto& entry) { return entry.second == secondPartyAppKey; });

    if (keyIt != mKeyUniqueIdToSecondPartyAppKeyMapping.end()) {
        keyUniqueId = keyIt->first;
        return true;
    }

    return false;
}

auto KeyConverter::eKeyToKeyUniqueId(EKey key, KeyUniqueId& keyUniqueId) -> bool
{
    bool isKeyConverted{false};

    for (auto keyIt = mKeyUniqueIdToEkeyMapping.begin(); keyIt != mKeyUniqueIdToEkeyMapping.end();
         keyIt++) {
        if (keyIt->second == key) {
            keyUniqueId = keyIt->first;
            isKeyConverted = true;
            break;
        }
    }

    return isKeyConverted;
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
