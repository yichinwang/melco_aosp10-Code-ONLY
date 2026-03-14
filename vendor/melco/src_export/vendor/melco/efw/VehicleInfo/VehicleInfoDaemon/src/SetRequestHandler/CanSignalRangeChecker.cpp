/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CanSignalRangeChecker.h"
#include "CanSignalConfig.h"
#include "ICanSignalConfigProvider.h"
#include "ICanSignalRangeCheckerTypeBased.h"
#include <VehicleInfoDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

using common::SetRequest;
using common::SetResponseStatus;

CanSignalRangeChecker::CanSignalRangeChecker(
    ICanChangeProcessor& processor,
    const std::unordered_map<common::ParamType, std::unique_ptr<ICanSignalRangeCheckerTypeBased>>&
        canSignalRangeCheckers,
    const std::unordered_map<std::string, CanSignalConfig> canSignalConfigs)
    : mProcessor{processor}
    , mCanSignalRangeCheckers{canSignalRangeCheckers}
    , mCanSignalConfigs{std::move(canSignalConfigs)}
{
}

SetResponseStatus CanSignalRangeChecker::process(int clientId, const SetRequest& request)
{
    SetResponseStatus resultStatus = SetResponseStatus::OUT_OF_RANGE;
    const auto config = mCanSignalConfigs.find(request.mKey);
    if (config != mCanSignalConfigs.end()) {
        if (isValueValid(config->second, request)) {
            resultStatus = mProcessor.process(clientId, request);
        }
    }
    else {
        MLOGW(LogFuncId::VID, LogId::CanSignalRangeChecker_process_Key_not_found_in_config,
              clientId, request.mKey.c_str());
        resultStatus = SetResponseStatus::KEY_NOT_FOUND;
    }

    return resultStatus;
}

bool CanSignalRangeChecker::isValueValid(const CanSignalConfig& config,
                                         const SetRequest& request) const
{
    bool result = false;
    const auto it = mCanSignalRangeCheckers.find(request.mType);
    if (it != mCanSignalRangeCheckers.end()) {
        result = it->second->validate(request, config);
    }
    else {
        MLOGW(LogFuncId::VID, LogId::CanSignalRangeChecker_CanSignalRangeCheckerForType_is_missing,
              paramTypeToString(request.mType));
    }

    return result;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
