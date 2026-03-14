/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleSpeedHandler.h"
#include "Base/CameraDaemonConstants.h"
#include "CpuComInteraction/CpuComInteractionConstants.h"
#include "Log/VehicleCameraDaemonLog.h"

using std::array;
using std::vector;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

const uint8_t SPEED_UNIT_KM_H = 0x00;
const size_t VEHICLE_SPEED_HIGH = 0;
const size_t VEHICLE_SPEED_LOW = 1;
const size_t VEHICLE_SPEED_UNIT = 2;
const size_t VEHICLE_SPEED_DATA_SIZE = 6;
const size_t VEHICLE_SPEED_VSO_SIG_VALUE_INDEX = 4;

namespace {
// translate speed from km/h to m/h
uint16_t km_h_from_miles(uint16_t speed)
{
    constexpr uint16_t SpeedVariableMax = std::numeric_limits<uint16_t>::max();
    uint32_t tmp = (static_cast<uint32_t>(speed) * 1609U) / 1000;
    if (tmp > SpeedVariableMax) {
        tmp = SpeedVariableMax;
    }
    return tmp;
}
}  // namespace

const common::CpuCommand& VehicleSpeedHandler::getCommand() const
{
    return VEHICLE_SPEED_NOTIFICATION;
}

const common::CpuCommand& VehicleSpeedHandler::getRequestCommand() const { return NA_REQUEST; }

bool VehicleSpeedHandler::process(const std::vector<uint8_t>& payload)
{
    if (VEHICLE_SPEED_DATA_SIZE != payload.size()) {
        MLOGW(LogFuncId::NRVC, LogId::VehicleSpeedHandler_process_Data_size_is_wrong,
              payload.size());
    }
    else {
        uint16_t speed = (payload[VEHICLE_SPEED_HIGH] << 8) + payload[VEHICLE_SPEED_LOW];
        if (SPEED_UNIT_KM_H != payload[VEHICLE_SPEED_UNIT]) {
            speed = km_h_from_miles(speed);
        }
        if (speed > VEHICLE_SPEED_UNKNOWN) {
            speed = VEHICLE_SPEED_UNKNOWN;
        }

        uint16_t speedVsoSig = (payload[VEHICLE_SPEED_VSO_SIG_VALUE_INDEX] << 8) +
                               payload[VEHICLE_SPEED_VSO_SIG_VALUE_INDEX + 1];
        if (speedVsoSig >= VEHICLE_SPEED_VSO_SNA_VALUE) {
            speedVsoSig = VEHICLE_SPEED_VSO_SNA_VALUE;
            speed = VEHICLE_SPEED_UNKNOWN;
        }
        mVehicleSpeedLogger.logSpeed(speed);
        notifyListeners<&IVcpuSpeedEventListener::onSpeed>({speed, speedVsoSig});
    }

    return true;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
