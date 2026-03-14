/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MonitorKeyConverter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

MonitorKeyConverter::MonitorKeyConverter()
{
    mKeyUniqueIdToMonitorEKeyMapping = {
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
        {KeyUniqueId::POWER, POWER},
        {KeyUniqueId::MUTE, MUTE},
        {KeyUniqueId::VOLUME, VOLUME},
        {KeyUniqueId::STEERING_WHEEL_VOLUME_UP, STEERING_WHEEL_VOLUME_UP},
        {KeyUniqueId::STEERING_WHEEL_VOLUME_DOWN, STEERING_WHEEL_VOLUME_DOWN},
        {KeyUniqueId::STEERING_WHEEL_MUTE, STEERING_WHEEL_MUTE},
        {KeyUniqueId::UP, UP},
        {KeyUniqueId::DOWN, DOWN},
    };
}

bool MonitorKeyConverter::keyUniqueIdToMonitorEKey(KeyUniqueId keyUniqueId, EKey& key)
{
    auto keyIt = mKeyUniqueIdToMonitorEKeyMapping.find(keyUniqueId);

    if (keyIt != mKeyUniqueIdToMonitorEKeyMapping.end()) {
        key = keyIt->second;
        return true;
    }

    return false;
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
