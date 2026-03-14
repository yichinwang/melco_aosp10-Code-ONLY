/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AirSuspensionStatusHandler.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

/**
 * Constants for tracking AirSuspensionStatus.
 */
const size_t AIR_SUSPENSION_STATUS_DATA_SIZE = 1;
const size_t AIR_SUSPENSION_STATUS_DATA_INDEX = 0;

const common::CpuCommand& AirSuspensionStatusHandler::getCommand() const
{
    return AIR_SUSPENSION_STATUS_NOTIFICATION;
}
const common::CpuCommand& AirSuspensionStatusHandler::getRequestCommand() const
{
    return AIR_SUSPENSION_STATUS_REQUEST;
}

bool AirSuspensionStatusHandler::process(const std::vector<uint8_t>& payload)
{
    bool status{true};

    EAirSuspensionStatus result{EAirSuspensionStatus::SNA};

    if (payload.size() < AIR_SUSPENSION_STATUS_DATA_SIZE) {
        status = false;
    }
    else {
        uint8_t readData = payload[AIR_SUSPENSION_STATUS_DATA_INDEX];
        EAirSuspensionStatus airSuspensionStatusValue = static_cast<EAirSuspensionStatus>(readData);

        switch (airSuspensionStatusValue) {
        case EAirSuspensionStatus::NO_MESS:
        case EAirSuspensionStatus::DUMP:
        case EAirSuspensionStatus::PARK:
        case EAirSuspensionStatus::AERO:
        case EAirSuspensionStatus::NVL:
        case EAirSuspensionStatus::OR1:
        case EAirSuspensionStatus::OR2:
        case EAirSuspensionStatus::EEHNA:
        case EAirSuspensionStatus::RAISE:
        case EAirSuspensionStatus::LOWER:
        case EAirSuspensionStatus::RL_INT:
        case EAirSuspensionStatus::SRVS:
        case EAirSuspensionStatus::AERO2:
        case EAirSuspensionStatus::SNA:
            result = airSuspensionStatusValue;
            break;
        default:
            status = false;
            break;
        }
    }

    notifyListeners<&IASCMStatListener::onAirSuspensionStatusNotified>(result);

    return status;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
