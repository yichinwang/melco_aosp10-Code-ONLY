/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitVpsReady.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

WaitVpsReady::WaitVpsReady(IBootdStateMachine& sm)
    : BootdBaseState{sm}
{
}

void WaitVpsReady::onEnter()
{
    if (mStateMachine.context().isVpsReady()) {
        vpsReady();
    }
}

void WaitVpsReady::vpsReady() { mStateMachine.setState(BootdStateId::WaitAcceptButton); }

void WaitVpsReady::rvcDisplayCompleted()
{
    mStateMachine.setState(BootdStateId::ShowTransparentScreenViaSurfaceflinger);
}

void WaitVpsReady::userStatusChanged()
{
    if (!mStateMachine.context().isUserOn()) {
        mStateMachine.setState(BootdStateId::ShowBlackScreenViaSurfaceflinger);
    }
}

void WaitVpsReady::shutdownAnimationRequest()
{
    mStateMachine.setState(BootdStateId::ShutdownAnimationRequested);
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
