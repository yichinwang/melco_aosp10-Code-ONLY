/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CpuComClient.h"
#include "CpuComSubscription.h"
#include "CpuCommands.h"
#include "VehicleHalLog.h"

namespace vendor {
namespace hardware {
namespace automotive {
namespace vehicle {
namespace V1_0 {

using namespace com::mitsubishielectric::ahu::cpucom::v2;

CpuComClient::CpuComClient(std::shared_ptr<ICpuCom> cpuCom,
                           ICpuCmdReceiver& receiver,
                           ICpuComSubscription& cpuComSubscription)
    : mCpuCom(cpuCom)
    , mReceiver(receiver)
    , mCpuComSubscription(cpuComSubscription)
    , mConnected(false)
{
    mCpuCom->initialize(
        std::bind(&CpuComClient::onError, this, std::placeholders::_1, std::placeholders::_2),
        std::bind(&CpuComClient::onConnectionClosed, this));
    connect();
}

void CpuComClient::connect()
{
    // Prevent second connect to CpuCom
    if (!mConnected.load()) {
        mCpuCom->connect();
        mConnected = true;

        MLOGI(LogId::CpuComClient_connected);
    }

    mCpuComSubscription.subscribe(VEHICLE_SPEED_CMD, mReceiver);
}

// LCOV_EXCL_START
// Following methods are excluded from a unit test coverage report because they cannot be called
void CpuComClient::onError(com::mitsubishielectric::ahu::common::CpuCommand cmd, int errorCode)
{
    MLOGW(LogId::CpuComClient_onError, cmd.first, cmd.second, errorCode);
}

void CpuComClient::onConnectionClosed() { MLOGW(LogId::CpuComClient_onConnectionClosed); }
// LCOV_EXCL_STOP

}  // namespace V1_0
}  // namespace vehicle
}  // namespace automotive
}  // namespace hardware
}  // namespace vendor
