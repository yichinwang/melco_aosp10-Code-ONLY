/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "TransmissionEquippedProvider.h"
#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace cfg {
const std::string PNET_PROXI_TRANSMISSION_EQUIPED("PNET_PROXI_TRANSMISSION_EQUIPED");
}  // namespace cfg

TransmissionEquippedProvider::TransmissionEquippedProvider(
    const vehicleconfig::IVehicleConfigReader& configReader)
    : BaseConfigProvider(cfg::PNET_PROXI_TRANSMISSION_EQUIPED, configReader)
{
}

ETransmissionEquipped TransmissionEquippedProvider::getTransmissionEquipped()
{
    auto result = receiveParameter();

    MLOGD(LogFuncId::NRVC, LogId::TransmissionEquippedProvider_getTransmissionEquipped,
          static_cast<uint8_t>(result));

    return result;
}

bool TransmissionEquippedProvider::isManualTransmission()
{
    auto result = receiveParameter();

    return result == ETransmissionEquipped::MANUAL;
}

ETransmissionEquipped TransmissionEquippedProvider::convertToEnum(uint8_t value) const
{
    ETransmissionEquipped transmissionEquipped{ETransmissionEquipped::AUTOMATIC};

    switch (static_cast<ETransmissionEquipped>(value)) {
    case ETransmissionEquipped::AUTOMATIC:
        [[fallthrough]];
    case ETransmissionEquipped::MANUAL:
        transmissionEquipped = static_cast<ETransmissionEquipped>(value);
        break;
    default:
        MLOGD(LogFuncId::NRVC,
              LogId::TransmissionEquippedProvider_convertToEnum_Wrong_transmission_equipped, value);
    }

    return transmissionEquipped;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
