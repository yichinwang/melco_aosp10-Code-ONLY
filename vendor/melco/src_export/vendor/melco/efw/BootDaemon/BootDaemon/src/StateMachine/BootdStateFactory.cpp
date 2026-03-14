/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BootdStateFactory.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace bootdaemon {
namespace impl {

std::unique_ptr<IBootdState> BootdStateFactory::getState(BootdStateId stateId,
                                                         IBootdStateMachine& stateMachine)
{
    return mCreatorMap[stateId](stateMachine);
}

void BootdStateFactory::addCreator(BootdStateId stateId, state_creator stateCreator)
{
    mCreatorMap[stateId] = stateCreator;
}

bool BootdStateFactory::isFactoryMapCompleted()
{
    return (static_cast<size_t>(BootdStateId::State_count) == mCreatorMap.size());
}

}  // namespace impl
}  // namespace bootdaemon
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
