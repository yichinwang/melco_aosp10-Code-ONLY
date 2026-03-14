/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleModelProvider.h"
#include <Error.h>
#include <IVehicleConfigReader.h>

#include <VehicleInfoDaemonLog.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

const std::string CAN_ARCHITECTURE{"VEHICLE_MODEL"};

VehicleModelProvider::VehicleModelProvider(vehicleconfig::IVehicleConfigReader& configReader)
    : mConfigReader{configReader}
{
}

auto VehicleModelProvider::getVehicleModel() -> std::string
{
    std::string architecture;

    if (mConfigReader.getString(CAN_ARCHITECTURE, architecture) != common::ERR_SUCCESS) {
        MLOGE(LogFuncId::VID_ERROR,
              LogId::VehicleModelProvider_getVehicleModel_Cannot_read_CAN_Arch);

        MLOGE(LogFuncId::VID, LogId::VehicleModelProvider_getVehicleModel_Cannot_read_CAN_Arch);

        architecture.clear();
    }
    else {
        MLOGI(LogFuncId::VID, LogId::VehicleModelProvider_architecture, architecture.c_str());
    }

    return architecture;
}  // LCOV_EXCL_LINE - exclude compiler specific generated stuff

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
