/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleModelProviderCache.h"
#include "IVehicleConfigReader.h"
#include <VehicleModelProvider.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace vehicleinfo {
namespace impl {

VehicleModelProviderCache::VehicleModelProviderCache(IVehicleModelProvider& vehicleModelProvider)
    : mVehicleModelProvider{vehicleModelProvider}
{
    mModelValue = mVehicleModelProvider.getVehicleModel();
}

std::string VehicleModelProviderCache::getVehicleModel() { return mModelValue; }

}  // namespace impl
}  // namespace vehicleinfo
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
