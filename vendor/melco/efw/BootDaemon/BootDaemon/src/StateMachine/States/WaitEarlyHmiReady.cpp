/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitEarlyHmiReady.h"

#include "IHwComposerSwitcher.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

WaitEarlyHmiReady::WaitEarlyHmiReady(IBootdStateMachine& stateMachine,
                                     IHwComposerSwitcher& hwComposerSwitcher)
    : BootdBaseState{stateMachine}
    , mHwComposerSwitcher{hwComposerSwitcher}
{
}

void WaitEarlyHmiReady::earlyHmiReady()
{
    mStateMachine.setState(BootdStateId::WaitSurfaceFlinger);
}

void WaitEarlyHmiReady::onExit() { mHwComposerSwitcher.disableDisplaying(); }

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
