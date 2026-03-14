/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
#include "SystemVarsProvider.h"
#include "EarlyHMIDaemonLog.h"
#include "Error.h"
#include "IVehicleConfigReader.h"
#include "VehicleConfigProviderPNet.h"
#include "libVehicleConfig.h"
#include <cutils/properties.h>
#include <map>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace earlyhmi {
namespace lib {

using com::mitsubishielectric::ahu::vehicleconfig::InitializeLibVehicleConfigLogMessages;
using com::mitsubishielectric::ahu::vehicleconfig::IVehicleConfigReader;

static const std::string PROPERTY_LOCALE_PERSIST = "persist.sys.locale";
static const std::string PROPERTY_LOCALE_READONLY = "ro.product.locale";
static const std::string CAN_ARCHI = "CAN_ARCHI";

const int8_t CAN_ARCHI_ATL = 1;
const int8_t CAN_ARCHI_PNET = 3;

static const std::map<uint8_t, std::string> VEHICLE_BRANDS_MAP = {
    {1, "FIAT"},         {2, "LANCIA"},       {3, "ALFA_ROMEO"}, {4, "FIAT_PROFESSIONAL"},
    {5, "ABARTH"},       {6, "MASERATI"},     {7, "FERRARI"},    {8, "CHRYSLER"},
    {9, "DODGE"},        {10, "JEEP"},        {11, "RAM"},       {12, "SRT"},
    {13, "PSA_CITROEN"}, {14, "PSA_PEUGEOT"}, {15, "FORD"}};

static const std::vector<std::string> DISPLAY_RESOLUTIONS = {"1280x768", "1024x768", "1920x720",
                                                             "1920x1200", "1200x1920"};

SystemVarsProvider::SystemVarsProvider()
{
    InitializeLibVehicleConfigLogMessages();
    initVehicleConfig();
}

/*!
 * @brief get vehicle brand ID from the proxy data and convert to string
 * @return Vehicle brand string
 */
std::string SystemVarsProvider::getVehicleBrand()
{
    std::string ret;
    auto brand = VEHICLE_BRANDS_MAP.find(getVehicleBrandId());
    if (brand == VEHICLE_BRANDS_MAP.end())
        ret = std::string();
    else
        ret = brand->second;
    return ret;
}  // LCOV_EXCL_LINE

std::string SystemVarsProvider::getAndroidLocale()
{
    char locale[PROPERTY_VALUE_MAX] = "";

    // Getting persist locale
    property_get(PROPERTY_LOCALE_PERSIST.c_str(), locale, "");
    MLOGD(impl::LogFuncId::EARLYHMI, impl::LogId::AssetProvider_get_locale_debug, locale);

    // If no persist locale - getting readonly locale
    if (locale[0] == 0) {
        property_get(PROPERTY_LOCALE_READONLY.c_str(), locale, "");
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::AssetProvider_get_default_locale, locale);
    }

    return std::string(locale);
}

std::string SystemVarsProvider::getDisplayResolution()
{
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::AssetProvider_get_display_resolution,
          m_displayResolution);
    return m_displayResolution;
}

/*!
 * @brief get display resolution ID from the proxy data
 * @return display resolution ID
 */
std::string SystemVarsProvider::getDisplayResolutionId()
{
    auto iter =
        std::find(DISPLAY_RESOLUTIONS.begin(), DISPLAY_RESOLUTIONS.end(), m_displayResolution);

    int resolutionId = 0;
    if (iter < DISPLAY_RESOLUTIONS.end()) {
        resolutionId = iter - DISPLAY_RESOLUTIONS.begin();
    }
    else {
        MLOGW(impl::LogFuncId::EARLYHMI, impl::LogId::AssetProvider_get_display_resolution_warn);
    }

    auto resolutionString = std::to_string(resolutionId);
    MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::AssetProvider_get_display_resolution_info,
          resolutionString);

    return resolutionString;
}  // LCOV_EXCL_LINE

SystemVarsProvider& SystemVarsProvider::getInstance()
{
    static SystemVarsProvider instance;  // LCOV_EXCL_LINE
    return instance;
}

void SystemVarsProvider::setDisplayResolution(const std::string& res) { m_displayResolution = res; }

void SystemVarsProvider::readCANArchitectureId(IVehicleConfigReader& reader)
{
    uint8_t ret = 0;
    int errorCode = reader.getByte(CAN_ARCHI, ret);

    if (errorCode == common::ERR_SUCCESS) {
        MLOGI(impl::LogFuncId::EARLYHMI, impl::LogId::SystemVarsProvider_getCANArchitectureId_ret,
              (int32_t)ret);
    }
    else {
        MLOGW(impl::LogFuncId::EARLYHMI,
              impl::LogId::SystemVarsProvider_getCANArchitectureId_failed_to_read_proxi, errorCode);
    }
    m_canArchitecture = ret;
}

void SystemVarsProvider::initVehicleConfig()
{
    std::unique_ptr<VehicleConfigProvider> provider;
    auto reader = IVehicleConfigReader::create();

    if (reader) {
        readCANArchitectureId(*reader);
        switch (m_canArchitecture) {
        case CAN_ARCHI_PNET:
            provider = std::make_unique<VehicleConfigProviderPNet>(reader.get());
            MLOGD(impl::LogFuncId::EARLYHMI,
                  impl::LogId::SystemVarsProvider_initVehicleConfigProvider_PNet);
            break;
        case CAN_ARCHI_ATL:
            provider = std::make_unique<VehicleConfigProvider>(reader.get());
            MLOGD(impl::LogFuncId::EARLYHMI,
                  impl::LogId::SystemVarsProvider_initVehicleConfigProvider_Atl);
            break;
        default:
            provider = std::make_unique<VehicleConfigProvider>(reader.get());
            MLOGD(impl::LogFuncId::EARLYHMI,
                  impl::LogId::SystemVarsProvider_initVehicleConfigProvider_Default);
        }
    }
    else {
        // Get default values from provider
        provider = std::make_unique<VehicleConfigProvider>(nullptr);
        MLOGW(impl::LogFuncId::EARLYHMI,
              impl::LogId::SystemVarsProvider_getCANArchitectureId_failed_to_create_reader);
    }

    m_vehicleBrandId = provider->getVehicleBrandId();
    m_audioBrandId = provider->getAudioBrandId();
    m_sdarsPresence = provider->getSdarsPresence();
    m_vehicleLineConfigId = provider->getVehicleLineConfigId();
}

// LCOV_EXCL_START
}  // namespace lib
}  // namespace earlyhmi
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
// LCOV_EXCL_STOP
