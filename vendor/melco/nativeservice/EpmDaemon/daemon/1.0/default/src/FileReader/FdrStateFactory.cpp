/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FdrStateFactory.h"

#include "FdrStateMachine.h"
#include "IFdrState.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

void FdrStateFactory::addCreator(FdrStateId id, state_creator creator)
{
    mCreatorsMap.emplace(id, creator);
}

size_t FdrStateFactory::getCreatorsMapSize() const { return mCreatorsMap.size(); }

std::unique_ptr<IFdrState> FdrStateFactory::getState(FdrStateId id, IFdrStateMachine& sm)
{
    return mCreatorsMap.at(id)(sm);
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
