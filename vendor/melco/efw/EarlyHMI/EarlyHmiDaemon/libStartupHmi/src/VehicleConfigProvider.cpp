/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "VehicleConfigProvider.h"
#include "EarlyHMIDaemonLog.h"
#include "Error.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

static const std::string PROXI_BRAND_CONFIGURATION_2 = "PROXI_BRAND_CONFIGURATION_2";
static const std::string PROXI_AUDIO_BRAND = "PROXI_AUDIO_BRAND";
static const std::string PROXI_SDARS_PRESENCE = "PROXI_SDARS_PRESENCE";
static const std::string ME_VEHICLE_LINE_CONFIGURATION = "ME_VEHICLE_LINE_CONFIGURATION";

static const int DEFAULT_BRAND_ID = 1;  // FIAT
static const int MAX_BRAND_ID = 15;     // See list below

uint8_t VehicleConfigProvider::getVehicleBrandId()
{
    uint8_t ret = DEFAULT_BRAND_ID;
    readProxi(PROXI_BRAND_CONFIGURATION_2, ret);
    if (ret > MAX_BRAND_ID)
        ret = DEFAULT_BRAND_ID;
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::VehicleConfigProvider_getVehicleBrandId_ret,
          (uint32_t)ret);
    return ret;
}

uint8_t VehicleConfigProvider::getVehicleLineConfigId()
{
    uint8_t ret = 0;
    readProxi(ME_VEHICLE_LINE_CONFIGURATION, ret);
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::VehicleConfigProvider_getVehicleLineConfigId_ret,
          (uint32_t)ret);
    return ret;
}

uint8_t VehicleConfigProvider::getAudioBrandId()
{
    uint8_t ret = 0;
    readProxi(PROXI_AUDIO_BRAND, ret);
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::VehicleConfigProvider_getAudioBrandId_ret,
          (uint32_t)ret);
    return ret;
}

bool VehicleConfigProvider::getSdarsPresence()
{
    uint8_t presence = 0;
    readProxi(PROXI_SDARS_PRESENCE, presence);
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::VehicleConfigProvider_getSdarsPresence_ret,
          (uint32_t)presence);
    bool ret = static_cast<bool>(presence);
    return ret;
}

void VehicleConfigProvider::readProxi(const std::string& proxiName, uint8_t& value)
{
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::VehicleConfigProvider_readProxi_reading_proxi,
          proxiName);

    if (!m_reader) {
        return;
    }

    uint8_t oldValue = value;
    int errorCode = m_reader->getByte(proxiName, value);

    if (errorCode == common::ERR_SUCCESS) {
        MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::VehicleConfigProvider_readProxi);
    }
    else {
        value = oldValue;
        MLOGW(impl::LogFuncId::EARLYHMI,
              impl::LogId::VehicleConfigProvider_readProxi_failed_to_read_proxi, errorCode);
    }
}

}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
