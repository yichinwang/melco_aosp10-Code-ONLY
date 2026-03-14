/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ConfigStatesFactory.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

auto ConfigStatesFactory::makeConfigState(IConfigStateMachine& stateMachine,
                                          const ConfigStateId stateId) const
    -> std::unique_ptr<IConfigState>
{
    const auto it = mCreatorMap.find(stateId);
    if (it == mCreatorMap.end()) {
        return nullptr;
    }
    return it->second(stateMachine);
}

auto ConfigStatesFactory::addCreator(const ConfigStateId stateId, state_creator stateCreator)
    -> void
{
    mCreatorMap[stateId] = stateCreator;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
