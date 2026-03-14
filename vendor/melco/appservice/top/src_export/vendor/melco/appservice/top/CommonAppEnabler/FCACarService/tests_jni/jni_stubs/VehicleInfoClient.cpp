#include "IVehicleInfoClient.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {

std::unique_ptr<IVehicleInfoClient> IVehicleInfoClient::sIVehicleInfoClient;

std::unique_ptr<IVehicleInfoClient> IVehicleInfoClient::create()
{
    return std::move(sIVehicleInfoClient);
}

}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
