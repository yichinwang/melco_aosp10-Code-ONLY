/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WaitSuspend.h"
#include "IEventHandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

WaitSuspend::WaitSuspend(IEarlyMainStateMachine& sm, IEventHandler& eventHandler)
    : EarlyMainBaseState(sm)
    , mEventHandler{eventHandler}
{
}

void WaitSuspend::onEnter() { mEventHandler.stop(); }

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
