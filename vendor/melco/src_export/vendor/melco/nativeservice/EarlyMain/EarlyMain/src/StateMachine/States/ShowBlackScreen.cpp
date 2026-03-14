/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowBlackScreen.h"

#include <IScreenHandler.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

ShowBlackScreen::ShowBlackScreen(IEarlyMainStateMachine& sm, IScreenHandler& screenHandler)
    : EarlyMainBaseState(sm)
    , mScreenHandler(screenHandler)
{
}

void ShowBlackScreen::onEnter()
{
    mScreenHandler.showBlackScreen();

    if (mStateMachine.context().isBootDaemonReady()) {
        bootDaemonReady();
    }
}

void ShowBlackScreen::userStatusChanged()
{
    if (mStateMachine.context().isUserOn()) {
        if (mStateMachine.context().isStartupAnimationDisplayed()) {
            mStateMachine.setState(EarlyMainStateId::ShowSplash);
        }
        else {
            mStateMachine.setState(EarlyMainStateId::ShowStartupAnimation);
        }
    }
}

void ShowBlackScreen::bootDaemonReady()
{
    mStateMachine.setState(EarlyMainStateId::WaitEarlyCameraFinished);
}

void ShowBlackScreen::reverseGearChanged()
{
    if (mStateMachine.context().isReverseGearOn()) {
        mStateMachine.setState(EarlyMainStateId::DisplayRvc);
    }
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
