#include "IVehicleConfigReader.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleconfig {

std::unique_ptr<IVehicleConfigReader> IVehicleConfigReader::sIVehicleConfigReader;

std::unique_ptr<IVehicleConfigReader> IVehicleConfigReader::create()
{
    return std::move(sIVehicleConfigReader);
}

}  // namespace vehicleconfig
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
