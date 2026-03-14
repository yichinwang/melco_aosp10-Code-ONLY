/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EarlyMainStateFactory.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlymain {
namespace impl {

std::unique_ptr<IEarlyMainState> EarlyMainStateFactory::getState(
    EarlyMainStateId stateId,
    IEarlyMainStateMachine& stateMachine)
{
    return mCreatorMap[stateId](stateMachine);
}

void EarlyMainStateFactory::addCreator(EarlyMainStateId stateId, state_creator stateCreator)
{
    mCreatorMap[stateId] = stateCreator;
}

}  // namespace impl
}  // namespace earlymain
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
