/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleLineProvider.h"
#include "VehicleInfoDaemonLog.h"

#include <Error.h>

#include <sstream>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

const std::string VehicleLineProvider::PROXI_VEHICLE_LINE_CONFIGURATION_KEY{
    "PROXI_VEHICLE_LINE_CONFIGURATION"};
const std::string VehicleLineProvider::PNET_PROXI_VEHICLE_LINE_CONFIGURATION_KEY{
    "PNET_PROXI_VEHICLE_LINE"};

const std::string VehicleLineProvider::VEHICLE_LINE_DEFAULT_VALUE{"0"};

VehicleLineProvider::VehicleLineProvider(vehicleconfig::IVehicleConfigReader& configReader)
    : mConfigReader{configReader}
{
}

auto VehicleLineProvider::getVehicleLine() const -> std::string
{
    uint8_t propData;
    std::string vehicleLine{VEHICLE_LINE_DEFAULT_VALUE};

    const auto propReadStatus =
        mConfigReader.getByte(PROXI_VEHICLE_LINE_CONFIGURATION_KEY, propData);

    if (propReadStatus == common::ERR_SUCCESS) {
        vehicleLine = hexIntToString(propData);
    }

    MLOGI(LogFuncId::VID, VehicleLineProvider_getVehicleLine, vehicleLine.c_str());

    return vehicleLine;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto VehicleLineProvider::getPnetVehicleLine() const -> std::string
{
    uint8_t propData;
    std::string pnetVehicleLine{VEHICLE_LINE_DEFAULT_VALUE};

    const auto propReadStatus =
        mConfigReader.getByte(PNET_PROXI_VEHICLE_LINE_CONFIGURATION_KEY, propData);

    if (propReadStatus == common::ERR_SUCCESS) {
        pnetVehicleLine = hexIntToString(propData);
    }

    MLOGI(LogFuncId::VID, VehicleLineProvider_getPnetVehicleLine, pnetVehicleLine.c_str());

    return pnetVehicleLine;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

auto VehicleLineProvider::hexIntToString(int value) const -> std::string
{
    std::stringstream ss;
    ss << std::hex << std::uppercase << value;
    return ss.str();
}

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
