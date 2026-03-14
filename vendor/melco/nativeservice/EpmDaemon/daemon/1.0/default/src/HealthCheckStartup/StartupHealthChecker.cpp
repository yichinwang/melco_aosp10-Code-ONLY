/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "StartupHealthChecker.h"

#include "EpmdCommon.h"
#include "EpmdLog.h"
#include "IGetStatusRequestSender.h"
#include "IGetStatusResponseListener.h"

#include <memory>
#include <utility>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace appservice {
namespace epm {
namespace daemon {
namespace V1_0 {
namespace implementation {

StartupHealthChecker::StartupHealthChecker(std::shared_ptr<IGetStatusResponseListener> listener,
                                           IGetStatusRequestSender& sender)
    : mGetStatusResponseListener{listener}
    , mGetStatusRequestSender{sender}
{
}

void StartupHealthChecker::startHealthCheck()
{
    const bool result = mGetStatusRequestSender.sendGetStatusRequest(mGetStatusResponseListener);
    MLOGI(LogId::StartupHealthChecker_startHealthCheckWithResult, toString(result));
}

}  // namespace implementation
}  // namespace V1_0
}  // namespace daemon
}  // namespace epm
}  // namespace appservice
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
