/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LdtCommunicationRestartHandler.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

LdtCommunicationRestartHandler::LdtCommunicationRestartHandler(ILdtControl& ldtControl)
    : mLdtControl{ldtControl}
{
}

void LdtCommunicationRestartHandler::restartCommunicationWithLdt()
{
    auto reqFuture = std::async(std::launch::async, [this]() {
        const std::lock_guard<std::mutex> lock{mRequestMutex};

        mLdtControl.cyclicDataReceiveStopNotify();
        std::this_thread::sleep_for(START_REQUEST_DELAY_MS);
        mLdtControl.cyclicDataReceiveRequest();
        // Note: the result of cyclicDataReceiveRequest is logged in LdtControl
        // in case of "failed" or "busy" result, the reconnection will be requested in
        // StartupStateMachine and no need to be handled here
    });

    mPendingFutures.remove_if([](const auto& future) {
        return future.wait_for(std::chrono::seconds(0)) == std::future_status::ready;
    });

    mPendingFutures.push_back(std::move(reqFuture));
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
