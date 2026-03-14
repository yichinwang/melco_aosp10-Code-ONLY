/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <Formater.h>  // LOG
#include <algorithm>
#include <cstdint>  // LOG

#include "VehicleInfoResponseReceiver.h"
#include <CpuCommand.h>
#include <VehicleInfoDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

void VehicleInfoResponseReceiver::subscribe(
    IVehicleInfoResponseListener& vehicleInfoResponseListener)
{
    MLOGD(LogFuncId::VID, LogId::VehicleInfoResponseReceiver_subscribe,
          reinterpret_cast<uintptr_t>(&vehicleInfoResponseListener));

    mSubscriber = &vehicleInfoResponseListener;
}

void VehicleInfoResponseReceiver::unsubscribe(IVehicleInfoResponseListener&)
{
    MLOGD(LogFuncId::VID, LogId::VehicleInfoResponseReceiver_unsubscribe,
          reinterpret_cast<uintptr_t>(mSubscriber));

    mSubscriber = nullptr;
}

void VehicleInfoResponseReceiver::onReceiveCmd(const CpuCommand& command,
                                               const std::vector<uint8_t>& data)
{
    std::string logStr = common::formatCollection(data);
    MLOGD(LogFuncId::VID, LogId::VehicleInfoResponseReceiver_onReceiveCmd, command.first,
          command.second, logStr.c_str());

    if (mSubscriber != nullptr) {
        const bool dataBool = static_cast<bool>(*data.begin());
        mSubscriber->vehicleInfoStateDataResponse(!dataBool);
    }
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
