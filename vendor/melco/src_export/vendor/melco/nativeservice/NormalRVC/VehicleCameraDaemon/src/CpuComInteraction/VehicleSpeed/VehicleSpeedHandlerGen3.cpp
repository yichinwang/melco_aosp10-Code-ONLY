/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleSpeedHandlerGen3.h"

#include "Base/CameraDaemonConstants.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const size_t VEHICLE_SPEED_DATA_SIZE = 2;
const size_t VEHICLE_SPEED_HIGH = 0;
const size_t VEHICLE_SPEED_LOW = 1;
const double VEHICLE_SPEED_TO_VSO_SPEED_RATIO = 0.078125;

uint16_t convertVehicleVsoSpeedToVehicleSpeed(uint16_t vsoSpeed)
{
    uint16_t speed = 0;
    if (vsoSpeed != VEHICLE_SPEED_VSO_SNA_GEN3_VALUE) {
        speed = vsoSpeed * VEHICLE_SPEED_TO_VSO_SPEED_RATIO;
    }
    return speed;
}

}  // namespace

const common::CpuCommand& VehicleSpeedHandlerGen3::getCommand() const
{
    return VEHICLE_SPEED_GEN3_NOTIFICATION;
}

const common::CpuCommand& VehicleSpeedHandlerGen3::getRequestCommand() const
{
    return VEHICLE_SPEED_GEN3_REQUEST;
}

bool VehicleSpeedHandlerGen3::process(const std::vector<uint8_t>& payload)
{
    if (VEHICLE_SPEED_DATA_SIZE != payload.size()) {
        MLOGW(LogFuncId::NRVC, LogId::VehicleSpeedHandlerGen3_process_Data_size_is_wrong,
              static_cast<uint32_t>(payload.size()));
    }
    else {
        uint16_t vsoSpeed = (payload[VEHICLE_SPEED_HIGH] << 8) + payload[VEHICLE_SPEED_LOW];
        if (vsoSpeed < VEHICLE_SPEED_VSO_SNA_GEN3_VALUE) {
            uint16_t speed = convertVehicleVsoSpeedToVehicleSpeed(vsoSpeed);
            notifyListeners<&IVcpuSpeedEventListener::onSpeed>({speed, vsoSpeed});
            mVehicleSpeedLogger.logSpeed(speed);
        }
    }

    return true;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
