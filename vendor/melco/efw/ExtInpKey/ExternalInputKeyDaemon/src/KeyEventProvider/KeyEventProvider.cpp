/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "KeyEventProvider.h"

#include <chrono>

using std::chrono::milliseconds;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace extinpkey {
namespace impl {

KeyEventProvider::KeyEventProvider(IKeyEventProcessor& keyEventProcessor,
                                   IKeyTimerManager& keyTimerManager,
                                   milliseconds longPressDetectionTime,
                                   IExecutor& eventExecutor)
    : mKeyEventProcessor{keyEventProcessor}
    , mKeyTimerManager{keyTimerManager}
    , mLongPressDetectionTime{longPressDetectionTime}
    , mEventExecutor{eventExecutor}
{
}

KeyEventProvider::~KeyEventProvider()
{
    bool isTimerExpired{false};
    for (auto& timer : mActiveTimers) {
        mKeyTimerManager.removeTimer(timer, isTimerExpired);
    }
}

void KeyEventProvider::onKeyStateChanged(KeyUniqueId keyUniqueId, KeyState state, int data)
{
    mEventExecutor.execute([=] {
        switch (state) {
        case KeyState::Pressed:
            setKeyPressTimer(keyUniqueId);
            notifyPressEvent(keyUniqueId);
            break;

        case KeyState::Released:
            if (isShortPressEvent(keyUniqueId)) {
                notifyShortPressEvent(keyUniqueId);
            }
            notifyReleaseEvent(keyUniqueId);
            break;

        case KeyState::Turned:
            notifyKnobTurnEvent(keyUniqueId, data);
            break;

        default:
            break;
        }
    });
}

auto KeyEventProvider::onLongPressDetected(KeyUniqueId keyUniqueId) -> void
{
    // defer long press event processing to a wroker thread
    // to make race-conditions between onLongPressDetected and OnRelease impossible to appear
    mEventExecutor.execute([=] { notifyLongPressEvent(keyUniqueId); });
}

auto KeyEventProvider::setKeyPressTimer(KeyUniqueId keyUniqueId) -> void
{
    mKeyTimerManager.addTimer(keyUniqueId, milliseconds(mLongPressDetectionTime),
                              std::bind(&KeyEventProvider::onLongPressDetected, this, keyUniqueId));
    mActiveTimers.insert(keyUniqueId);
}

auto KeyEventProvider::isShortPressEvent(KeyUniqueId keyUniqueId) -> bool
{
    bool timerExpired{false};
    mKeyTimerManager.removeTimer(keyUniqueId, timerExpired);
    mActiveTimers.erase(keyUniqueId);
    return timerExpired == false;
}

auto KeyEventProvider::notifyPressEvent(KeyUniqueId keyUniqueId) -> void
{
    mKeyEventProcessor.processKeyPressEvent(keyUniqueId);
}

auto KeyEventProvider::notifyShortPressEvent(KeyUniqueId keyUniqueId) -> void
{
    mKeyEventProcessor.processKeyShortPressEvent(keyUniqueId);
}

auto KeyEventProvider::notifyLongPressEvent(KeyUniqueId keyUniqueId) -> void
{
    mKeyEventProcessor.processKeyLongPressEvent(keyUniqueId);
}

auto KeyEventProvider::notifyReleaseEvent(KeyUniqueId keyUniqueId) -> void
{
    mKeyEventProcessor.processKeyReleaseEvent(keyUniqueId);
}

auto KeyEventProvider::notifyKnobTurnEvent(KeyUniqueId keyUniqueId, int data) -> void
{
    mKeyEventProcessor.processKnobTurnEvent(keyUniqueId, data);
}

}  // namespace impl
}  // namespace extinpkey
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
