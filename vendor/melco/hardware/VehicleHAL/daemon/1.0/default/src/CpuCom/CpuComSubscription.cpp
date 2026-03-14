/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComSubscription.h"
#include "Utils.h"
#include "VehicleHalLog.h"

namespace vendor {
namespace hardware {
namespace automotive {
namespace vehicle {
namespace V1_0 {

using namespace com::mitsubishielectric::ahu::cpucom::v2;
using namespace com::mitsubishielectric::ahu::common;

CpuComSubscription::CpuComSubscription(std::shared_ptr<ICpuCom> cpuCom)
    : mCpuCom{cpuCom}
{
}

void CpuComSubscription::onReceiveCommand(const CpuCommand& command,
                                          const std::vector<uint8_t>& data)
{
    MLOGI(LogId::CpuComSubscription_onReceiveCommand, command.first, command.second,
          toString(data));
    if (mSubscriptions.count(command)) {
        mSubscriptions[command]->onReceive(command, data);
    }
}

void CpuComSubscription::subscribe(const CpuCommand& command, ICpuCmdReceiver& receiver)
{
    if (mSubscriptions.count(command) == 0) {
        mCpuCom->subscribe(command, std::bind(&CpuComSubscription::onReceiveCommand, this,
                                              std::placeholders::_1, std::placeholders::_2));
        mSubscriptions[command] = &receiver;
        MLOGI(LogId::CpuComSubscription_subscribedToCommand, command.first, command.second);
    }
    else {
        MLOGW(LogId::CpuComSubscription_already_subscribed, command.first, command.second);
    }
}

}  // namespace V1_0
}  // namespace vehicle
}  // namespace automotive
}  // namespace hardware
}  // namespace vendor