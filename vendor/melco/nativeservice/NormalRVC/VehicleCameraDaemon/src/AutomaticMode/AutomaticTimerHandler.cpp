/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AutomaticTimerHandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

AutomaticTimerHandler::AutomaticTimerHandler(std::weak_ptr<IDispatcher> dispatcher)
    : mIsDelayOn{false}
    , mDispatcher{dispatcher}
{
}

void AutomaticTimerHandler::runTimer(std::chrono::microseconds delay, DelegateFunc timer)
{
    mTimer = std::make_shared<DelegateFunc>([this, timer] {
        timer();
        mIsDelayOn = false;
    });

    if (delay.count()) {
        mIsDelayOn = true;
    }

    if (auto dispatcher = mDispatcher.lock()) {
        dispatcher->RunAsync(delay, wrapDispatchedDelegate(mTimer));
    }
}

void AutomaticTimerHandler::timerReset()
{
    mIsDelayOn = false;
    mTimer.reset();
}

bool AutomaticTimerHandler::isDelayOn() const { return mIsDelayOn; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
