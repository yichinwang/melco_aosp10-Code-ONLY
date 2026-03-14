/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "ProxiValueGetter.h"
#include "VehicleProviderForIntValue.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

bool ProxiValueGetter::getProxiValue(const std::string& key,
                                     const vehicleconfig::IVehicleConfigReader& reader,
                                     uint8_t& value)
{
    value = VehicleProviderForIntValue(key, reader).receiveParameter();
    return value != CONFIG_UNDEFINED;
}

bool ProxiValueGetter::isProxiValueEqual(const std::string& key,
                                         const vehicleconfig::IVehicleConfigReader& reader,
                                         uint8_t targetValue)
{
    bool result = false;
    uint8_t value;
    if (getProxiValue(key, reader, value) && (value == targetValue)) {
        result = true;
    }
    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
