/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DisplayRvc.h"

#include <IEarlyCameraNotificationSender.h>
#include <IScreenHandler.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

DisplayRvc::DisplayRvc(IEarlyMainStateMachine& sm,
                       IEarlyCameraNotificationSender& earlyCameraNotificationSender,
                       IScreenHandler& screenHandler)
    : EarlyMainBaseState(sm)
    , mEarlyCameraNotificationSender(earlyCameraNotificationSender)
    , mScreenHandler(screenHandler)
{
}

void DisplayRvc::onEnter()
{
    mEarlyCameraNotificationSender.rvcOn();
    mScreenHandler.showBlackScreen();
    if (mStateMachine.context().isBootDaemonReady()) {
        bootDaemonReady();
    }
}

void DisplayRvc::onExit() { mEarlyCameraNotificationSender.rvcOff(); }

void DisplayRvc::reverseGearChanged()
{
    if (!mStateMachine.context().isReverseGearOn()) {
        if (mStateMachine.context().isBootDaemonReady()) {
            mStateMachine.setState(EarlyMainStateId::WaitEarlyCameraFinished);
        }
        else {
            mStateMachine.setState(getNextState());
        }
    }
}

void DisplayRvc::bootDaemonReady()
{
    if (!mStateMachine.context().isEarlyCameraReady()) {
        mStateMachine.setState(EarlyMainStateId::EarlyMainFinished);
    }
}

EarlyMainStateId DisplayRvc::getNextState()
{
    auto nextState = EarlyMainStateId::ShowBlackScreen;

    if (mStateMachine.context().isUserOn()) {
        if (mStateMachine.context().isStartupAnimationDisplayed()) {
            nextState = EarlyMainStateId::ShowSplash;
        }
        else {
            nextState = EarlyMainStateId::ShowStartupAnimation;
        }
    }

    return nextState;
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
