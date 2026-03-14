/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleLineIDProvider.h"
#include "ConfigProvider/Config.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "ProxiValueGetter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {

const std::string PROXI_VEHICLE_LINE{"PROXI_VEHICLE_LINE_CONFIGURATION"};

// SR22 carlines
const std::string PNET_PROXI_VEHICLE_LINE{"PNET_PROXI_VEHICLE_LINE"};

}  // namespace

using vehicleconfig::IVehicleConfigReader;

VehicleLineIDProvider::VehicleLineIDProvider(ICanArchTypeProvider& provider,
                                             const IVehicleConfigReader& reader)
    : mProvider{provider}
    , mReader{reader}
    , mIsRead{false}
{
}

bool VehicleLineIDProvider::isTruck() { return mProvider.getCanArchType() == ECanArchType::PNET; }

uint8_t VehicleLineIDProvider::getVehicleLineID()
{
    if (!mIsRead) {
        mIsRead = true;
        uint8_t proxiValue;
        if (isTruck()) {
            if (!ProxiValueGetter::getProxiValue(PNET_PROXI_VEHICLE_LINE, mReader, proxiValue)) {
                MLOGW(LogFuncId::NRVC,
                      LogId::VehicleLineIDProvider_getVehicleLineID_setDefaultVehicleLineIdSR22,
                      static_cast<uint8_t>(VehicleLineIdSR22::VL_DJ));
                proxiValue = static_cast<uint8_t>(VehicleLineIdSR22::VL_DJ);
            }
        }
        else {
            if (!ProxiValueGetter::getProxiValue(PROXI_VEHICLE_LINE, mReader, proxiValue)) {
                MLOGW(LogFuncId::NRVC,
                      LogId::VehicleLineIDProvider_getVehicleLineID_settingDefaultVehicleLine,
                      static_cast<uint8_t>(VehicleLineID::VL_DT25));
                proxiValue = static_cast<uint8_t>(VehicleLineID::VL_DT25);
            }
        }
        mVehiceLineID = proxiValue;
    }
    return mVehiceLineID;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
