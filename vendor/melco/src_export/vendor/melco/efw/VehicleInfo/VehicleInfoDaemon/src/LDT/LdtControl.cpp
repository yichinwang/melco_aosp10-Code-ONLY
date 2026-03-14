/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LdtControl.h"
#include "VehicleInfoDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

uint32_t getCyclicDataSize(int cyclicDataSize)
{
    return cyclicDataSize > 0 ? static_cast<uint32_t>(cyclicDataSize) : 0;
}

LdtControl::LdtControl(std::unique_ptr<ILargeDataTrans> largeDataTrans,
                       CyclicReceiveCallback& cyclicReceiveCallback,
                       const ILdtConfigProvider& ldtConfigProvider)
    : mLargeDataTrans{std::move(largeDataTrans)}
    , mCyclicReceiveCallback{cyclicReceiveCallback}
    , mLdtConfigProvider{ldtConfigProvider}
{
}

auto LdtControl::cyclicDataReceiveRequest() -> largedatatrans::RequestResult
{
    MLOGI(LogFuncId::VID, LogId::LdtControl_cyclicDataReceiveRequest);

    const auto cyclicDataSize{mLdtConfigProvider.getCyclicDataSize()};
    const std::chrono::milliseconds cyclicPeriod{mLdtConfigProvider.getCyclicPeriod()};

    std::future<RequestResult> futureResult = mLargeDataTrans->cyclicReceiveStart(
        tId, mCyclicReceiveCallback, getCyclicDataSize(cyclicDataSize), cyclicPeriod);
    auto result = futureResult.get();

    MLOGI(LogFuncId::VID, LogId::LdtControl_cyclicDataReceiveRequest_result,
          requestResultToString(result));

    return result;
}

void LdtControl::cyclicDataReceiveStopNotify()
{
    MLOGI(LogFuncId::VID, LogId::LdtControl_cyclicDataReceiveStopNotify, tId.command,
          tId.subcommand);
    mLargeDataTrans->cyclicReceiveStop(tId);
}

auto LdtControl::requestResultToString(RequestResult requestResult) -> const char*
{
    switch (requestResult) {
    case RequestResult::Succeeded:
        return "Succeeded";
    case RequestResult::Failed:
        return "Failed";
    case RequestResult::Canceled:
        return "Canceled";
    case RequestResult::Busy:
        return "Busy";
    }

    return "UNKNOWN_STATE";
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
