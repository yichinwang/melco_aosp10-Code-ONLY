/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleSpeedHolder.h"
#include "Base/CameraDaemonConstants.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VehicleSpeedHolder::VehicleSpeedHolder(uint16_t snaValue)
    : mSpeedData({VEHICLE_SPEED_UNKNOWN, snaValue}){};

SpeedData VehicleSpeedHolder::getSpeed() const { return mSpeedData; }

void VehicleSpeedHolder::onSpeed(SpeedData speedData) { mSpeedData = speedData; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
