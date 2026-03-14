/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FreeSequenceNumberChecker.h"
#include "ISequenceNumberGenerator.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

FreeSequenceNumberChecker::FreeSequenceNumberChecker(
    ISequenceNumberGenerator& sequenceNumberGenerator,
    ICanChangeProcessor& canChangeProcessor)
    : mSequenceNumberGenerator{sequenceNumberGenerator}
    , mCanChangeProcessor{canChangeProcessor}
{
}

auto FreeSequenceNumberChecker::process(int clientId, const common::SetRequest& request)
    -> common::SetResponseStatus
{
    auto status{common::SetResponseStatus::NO_FREE_SEQUENCE_NUMBER};

    if (mSequenceNumberGenerator.isThereFreeNumber()) {
        status = mCanChangeProcessor.process(clientId, request);
    }
    else {
        MLOGW(LogFuncId::VID,
              LogId::FreeSequenceNumberChecker_cant_process_no_free_sequence_number_request_id,
              static_cast<int32_t>(request.mRequestId));
    }

    return status;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
