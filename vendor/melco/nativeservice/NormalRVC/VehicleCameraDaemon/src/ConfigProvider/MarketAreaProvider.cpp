/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MarketAreaProvider.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string PROXI_MARKET_AREA{"PROXI_MARKET_AREA"};
}

MarketAreaProvider::MarketAreaProvider(const vehicleconfig::IVehicleConfigReader& reader)
    : BaseConfigProvider(PROXI_MARKET_AREA, reader)
{
}

EMarketArea MarketAreaProvider::convertToEnum(uint8_t byte) const
{
    MLOGD(LogFuncId::NRVC, LogId::MarketAreaProvider_convertToEnum_value, byte);

    EMarketArea result{EMarketArea::UNDEFINED};

    EMarketArea readValue = static_cast<EMarketArea>(byte);
    switch (readValue) {
    case EMarketArea::NAFTA:
        [[fallthrough]];
    case EMarketArea::EMEA:
        [[fallthrough]];
    case EMarketArea::LATAM:
        [[fallthrough]];
    case EMarketArea::APAC:
        result = readValue;
        break;
    default:
        MLOGW(LogFuncId::NRVC, LogId::MarketAreaProvider_convertToEnum_error, byte);
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
