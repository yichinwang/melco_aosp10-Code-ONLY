/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "InitialState.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

InitialState::InitialState(IEarlyMainStateMachine& sm)
    : EarlyMainBaseState{sm}
{
}

void InitialState::onEnter() { mStateMachine.setState(getNextState()); }

EarlyMainStateId InitialState::getNextState()
{
    auto nextState = EarlyMainStateId::ShowBlackScreen;

    if (mStateMachine.context().isReverseGearOn()) {
        nextState = EarlyMainStateId::DisplayRvc;
    }
    else {
        if (mStateMachine.context().isUserOn()) {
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
