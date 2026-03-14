/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AnimationController.h"

#include "IBootdFsmContext.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

BootdStateId AnimationController::getNextDisplayState(IBootdFsmContext& context)
{
    BootdStateId nextState = BootdStateId::FinishEarlyHmi;

    if (isStartupAnimRequired(context)) {
        nextState = BootdStateId::RequestDisplayStartupAnimationViaSurfaceflinger;
    }
    else {
        if (isSplashRequired(context)) {
            nextState = BootdStateId::RequestSplashScreen;
        }
        else {
            if (isDisclaimerRequired(context)) {
                nextState = BootdStateId::ShowDiViaSurfaceflinger;
            }
        }
    }

    return nextState;
}

/**
 * animation NOT required if:
 * - animation already displayed or requested
 * - if current system state = IDLE and sequence not started from the black screen
 */

bool AnimationController::isStartupAnimRequired(IBootdFsmContext& context)
{
    return !(context.isStartupAnimationDisplayed() || context.isStartupAnimationRequested() ||
             ((!context.isSwitchOnStatusTrue()) && (!context.isBlackScreenOrShutdownAnim())));
}

/**
 * splash is NOT required if it is already displayed in the Full state. In any other cases the
 * splash screen still required
 *
 */
bool AnimationController::isSplashRequired(IBootdFsmContext& context)
{
    return !(context.isSplashDisplayed() && context.isSwitchOnStatusTrue());
}

/**
 * disclaimer required only in Full state and if "VpsReady" hasn't been received during reverse
 * gear. As the Idle state always been stoped on startup or splash checking, there is no reason to
 * check switchOn state here
 */
bool AnimationController::isDisclaimerRequired(IBootdFsmContext& context)
{
    return !(context.isVpsReady() && context.isRvcOnAndroidPhase());
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
