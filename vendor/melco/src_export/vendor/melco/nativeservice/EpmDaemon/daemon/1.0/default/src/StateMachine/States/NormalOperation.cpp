/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NormalOperation.h"

#include "IUpdateFileStorage.h"

#include "IEpmdFsmContext.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

NormalOperation::NormalOperation(IEpmdStateMachine& stateMachine,
                                 IUpdateFileStorage& updateFileStorage)
    : EpmdAbstractState{stateMachine}
    , mUpdateFileStorage{updateFileStorage}
{
}

void NormalOperation::onEnter()
{
    context().clearContext();
    mUpdateFileStorage.deleteCachedFiles();
}

void NormalOperation::onStartUpdate(const std::string& path)
{
    context().setUpdateFilesPath(path);
    transitionTo(EpmdStateId::OpenUpdateArchive);
}

void NormalOperation::onStopUpdate() {}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
