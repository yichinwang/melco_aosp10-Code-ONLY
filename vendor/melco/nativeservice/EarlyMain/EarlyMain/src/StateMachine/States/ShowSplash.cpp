/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowSplash.h"

#include <IScreenHandler.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

ShowSplash::ShowSplash(IEarlyMainStateMachine& sm, IScreenHandler& screenHandler)
    : EarlyMainBaseState(sm)
    , mScreenHandler(screenHandler)
{
}

void ShowSplash::onEnter()
{
    if (mStateMachine.context().isSplashDisplayed()) {
        mScreenHandler.showSplashLastFrame();
    }
    else {
        mScreenHandler.showSplash();
    }

    if (mStateMachine.context().isBootDaemonReady()) {
        bootDaemonReady();
    }
}

void ShowSplash::bootDaemonReady() { mStateMachine.setState(EarlyMainStateId::WaitSplashComplete); }

void ShowSplash::reverseGearChanged()
{
    if (mStateMachine.context().isReverseGearOn()) {
        mStateMachine.setState(EarlyMainStateId::DisplayRvc);
    }
}

void ShowSplash::userStatusChanged()
{
    if (!mStateMachine.context().isUserOn()) {
        mStateMachine.setState(EarlyMainStateId::ShowBlackScreen);
    }
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
