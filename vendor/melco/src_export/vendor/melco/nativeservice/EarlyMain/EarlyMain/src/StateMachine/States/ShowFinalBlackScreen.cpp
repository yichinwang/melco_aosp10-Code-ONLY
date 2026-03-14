/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowFinalBlackScreen.h"

#include <IScreenHandler.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

ShowFinalBlackScreen::ShowFinalBlackScreen(IEarlyMainStateMachine& sm,
                                           IScreenHandler& screenHandler)
    : EarlyMainBaseState(sm)
    , mScreenHandler(screenHandler)
{
}

void ShowFinalBlackScreen::onEnter()
{
    mScreenHandler.showBlackScreen();
    if (mStateMachine.context().isReverseGearOn() ||
        mStateMachine.context().isEarlyCameraFinished()) {
        mStateMachine.setState(EarlyMainStateId::EarlyMainFinished);
    }
    else {
        mStateMachine.setState(EarlyMainStateId::WaitEarlyCameraFinished);
    }
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
