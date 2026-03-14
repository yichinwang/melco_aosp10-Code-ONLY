/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "VehicleConfigProviderPNet.h"
#include "EarlyHMIDaemonLog.h"
#include "IVehicleConfigReader.h"
#include <map>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using com::mitsubishielectric::ahu::vehicleconfig::IVehicleConfigReader;

static const std::string PNET_PROXI_BRAND_CONFIGURATION_2 = "PNET_PROXI_VEHICLE_BRAND";
static const std::string PNET_PROXI_AUDIO_BRAND = "PNET_PROXI_SPLASH_SCREEN_TYPE";
static const std::string ME_SDARS_PRESENCE = "ME_SDARS_PRESENCE";

static const int DEFAULT_ATL_BRAND_ID = 1;   // FIAT
static const int DEFAULT_PNET_BRAND_ID = 9;  // FIAT

static const std::map<uint8_t, uint8_t> VEHICLE_BRANDS_PNET_TO_ATL = {
    {0, 0}, {1, 8}, {2, 9}, {3, 10}, {8, 3}, {9, 1}, {10, 2}, {11, 6}, {12, 11}};

uint8_t VehicleConfigProviderPNet::getVehicleBrandId()
{
    uint8_t ret = DEFAULT_PNET_BRAND_ID;
    readProxi(PNET_PROXI_BRAND_CONFIGURATION_2, ret);
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::VehicleConfigProviderPNet_getVehicleBrandId_ret,
          (uint32_t)ret);
    return convertPNetVehicleBrandIdToAtl(ret);
}

uint8_t VehicleConfigProviderPNet::getAudioBrandId()
{
    uint8_t ret = 0;
    readProxi(PNET_PROXI_AUDIO_BRAND, ret);
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::VehicleConfigProviderPNet_getAudioBrandId_ret,
          (uint32_t)ret);
    return ret;
}

bool VehicleConfigProviderPNet::getSdarsPresence()
{
    uint8_t presence = 0;
    readProxi(ME_SDARS_PRESENCE, presence);
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::VehicleConfigProviderPNet_getSdarsPresence_ret,
          (uint32_t)presence);
    bool ret = static_cast<bool>(presence);
    return ret;
}

uint8_t VehicleConfigProviderPNet::convertPNetVehicleBrandIdToAtl(uint8_t pnetVehicleBrandId)
{
    uint8_t ret;
    auto brand = VEHICLE_BRANDS_PNET_TO_ATL.find(pnetVehicleBrandId);
    if (brand == VEHICLE_BRANDS_PNET_TO_ATL.end())
        ret = DEFAULT_ATL_BRAND_ID;
    else
        ret = brand->second;
    return ret;
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
