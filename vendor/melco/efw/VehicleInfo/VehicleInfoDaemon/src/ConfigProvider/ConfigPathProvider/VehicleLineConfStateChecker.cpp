/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleLineConfStateChecker.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

const std::string VehicleLineConfStateChecker::VEHICLE_LINE_DEFAULT_VALUE{"0"};

VehicleLineConfStateChecker::VehicleLineConfStateChecker(IVehicleLineProvider& vehicleLineProvider)
    : mVehicleLineProvider{vehicleLineProvider}
{
}

auto VehicleLineConfStateChecker::isValidVehicleLineConfig() const -> bool
{
    return mVehicleLineProvider.getVehicleLine() != VEHICLE_LINE_DEFAULT_VALUE &&
           mVehicleLineProvider.getPnetVehicleLine() == VEHICLE_LINE_DEFAULT_VALUE;
}

auto VehicleLineConfStateChecker::isValidPnetVehicleLineConfig() const -> bool
{
    return mVehicleLineProvider.getVehicleLine() == VEHICLE_LINE_DEFAULT_VALUE &&
           mVehicleLineProvider.getPnetVehicleLine() != VEHICLE_LINE_DEFAULT_VALUE;
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
