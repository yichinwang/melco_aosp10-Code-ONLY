/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "OpenUpdateArchive.h"

#include "EpmdLog.h"
#include "IEpmdFsmContext.h"
#include "IResultNotifier.h"
#include "IUpdateFileStorage.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

OpenUpdateArchive::OpenUpdateArchive(IEpmdStateMachine& stateMachine,
                                     IUpdateFileStorage& UpdateFileStorage,
                                     IResultNotifier& resultNotifier)
    : EpmdAbstractState{stateMachine}
    , mUpdateFileStorage{UpdateFileStorage}
    , mResultNotifier{resultNotifier}
{
}

void OpenUpdateArchive::onEnter()
{
    if (mUpdateFileStorage.loadUpdateFiles(context().getUpdateFilesPath())) {
        transitionTo(EpmdStateId::CheckStartupResult);
    }
    else {
        mResultNotifier.onUpdateResult(EUpdateResult::OTHER_ERROR);
        transitionTo(EpmdStateId::NormalOperation);
    }
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
