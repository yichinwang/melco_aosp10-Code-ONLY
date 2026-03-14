/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ShowStartupAnimation.h"

#include <IScreenHandler.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

ShowStartupAnimation::ShowStartupAnimation(IEarlyMainStateMachine& sm,
                                           IScreenHandler& screenHandler)
    : EarlyMainBaseState(sm)
    , mScreenHandler(screenHandler)
{
}

void ShowStartupAnimation::onEnter()
{
    mStateMachine.context().setStartupAnimationDisplayed(true);
    mScreenHandler.showStartupAnimation();
}

void ShowStartupAnimation::userStatusChanged()
{
    if (!mStateMachine.context().isUserOn()) {
        mStateMachine.setState(EarlyMainStateId::ShowBlackScreen);
    }
}

void ShowStartupAnimation::reverseGearChanged()
{
    if (mStateMachine.context().isReverseGearOn()) {
        mStateMachine.setState(EarlyMainStateId::DisplayRvc);
    }
}

void ShowStartupAnimation::startupAnimationDisplayed()
{
    mStateMachine.setState(EarlyMainStateId::ShowSplash);
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
