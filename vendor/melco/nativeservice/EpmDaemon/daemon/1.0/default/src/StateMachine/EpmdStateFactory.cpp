/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EpmdStateFactory.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

std::unique_ptr<IEpmdState> EpmdStateFactory::getState(EpmdStateId stateId,
                                                       IEpmdStateMachine& stateMachine)
{
    return mCreatorMap[stateId](stateMachine);
}

void EpmdStateFactory::addCreator(EpmdStateId stateId, state_creator stateCreator)
{
    mCreatorMap[stateId] = stateCreator;
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
