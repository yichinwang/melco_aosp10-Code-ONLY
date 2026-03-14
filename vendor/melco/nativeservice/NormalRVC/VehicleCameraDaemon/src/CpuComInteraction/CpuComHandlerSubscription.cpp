/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComHandlerSubscription.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CpuComHandlerSubscription::CpuComHandlerSubscription(const common::CpuCommand& request,
                                                     const common::CpuCommand& notification)
    : mRequest{request}
    , mNotification{notification}
{
}

const common::CpuCommand& CpuComHandlerSubscription::getCommand() const { return mNotification; }
const common::CpuCommand& CpuComHandlerSubscription::getRequestCommand() const { return mRequest; }

bool CpuComHandlerSubscription::process(const std::vector<uint8_t>& payload)
{
    notifyListeners<&IVCpuDataListener::onData>(payload);
    return true;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
