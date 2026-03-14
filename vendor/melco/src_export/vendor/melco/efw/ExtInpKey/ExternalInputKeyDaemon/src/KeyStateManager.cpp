/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyStateManager.h"

#include "ExternalInputKeyDaemonLog.h"
#include "KeyConfig.h"

#include <CpuCom.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

const common::CpuCommand kKeyStateChangedCommand{0x11, 0x80};

KeyStateManager::KeyStateManager(std::unique_ptr<cpucom::v2::ICpuCom> cpuCom)
    : mCpuCom(std::move(cpuCom))
{
    std::fill(mPrevKeyState.begin(), mPrevKeyState.end(), KeyState::Released);
}

KeyStateManager::~KeyStateManager() = default;

bool KeyStateManager::initialize(StateChangeCallback callback)
{
    bool success = false;
    if (mCpuCom->initialize({}, {})) {
        if (mCpuCom->connect()) {
            using namespace std::placeholders;
            mCpuCom->subscribe(kKeyStateChangedCommand,
                               std::bind(&KeyStateManager::onNotificationReceived, this, _1, _2));
            mOnStateChanged = std::move(callback);
            success = true;
        }
        else {
            MLOGF(EIKD, KeyStateManager_initialize_CpuCom_connection_attempt_failed);
        }
    }
    else {
        MLOGF(EIKD, KeyStateManager_initialize_CpuCom_initialization_failed);
    }
    return success;
}

void KeyStateManager::onNotificationReceived(common::CpuCommand /*command*/,
                                             std::vector<uint8_t> keyState)
{
    for (auto&& parser : kKeyStateParsers) {
        KeyUniqueId key = parser->getKey();
        size_t keyIndex = static_cast<size_t>(key);
        // LCOV_EXCL_START - this check is precaution, impossible to simulate in unit-tests.
        if (keyIndex >= mPrevKeyState.size()) {
            MLOGW(EIKD, KeyStateManager_onNotificationReceived_Key_index_is_out_of_range,
                  static_cast<uint8_t>(key));
            return;
        }
        // LCOV_EXCL_STOP
        auto newState = parser->parse(keyState);
        switch (newState.state) {
        case KeyState::Pressed: {
            if (newState.state != mPrevKeyState[keyIndex]) {
                MLOGD(EIKD, KeyStateManager_onNotificationReceived_Key_pressed,
                      static_cast<uint8_t>(key));
                mOnStateChanged(key, newState.state, 0);
                mPrevKeyState[keyIndex] = newState.state;
            }
            break;
        }
        case KeyState::Released: {
            if (newState.state != mPrevKeyState[keyIndex]) {
                MLOGD(EIKD, KeyStateManager_onNotificationReceived_Key_released,
                      static_cast<uint8_t>(key));
                mOnStateChanged(key, newState.state, 0);
                mPrevKeyState[keyIndex] = newState.state;
            }
            break;
        }
        case KeyState::Turned:
            MLOGD(EIKD, KeyStateManager_onNotificationReceived_Knob_turned,
                  static_cast<uint8_t>(key), static_cast<int8_t>(newState.data));
            mOnStateChanged(key, newState.state, newState.data);
            break;
        default:
            break;
        }
    }
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
