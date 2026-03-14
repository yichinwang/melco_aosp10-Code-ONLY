/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "MeVehicleLineProvider.h"
#include "Config.h"
#include "Log/VehicleCameraDaemonLog.h"
#include "ProxiValueGetter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {

const std::string PROXI_ME_VEHICLE_LINE{"ME_VEHICLE_LINE_CONFIGURATION"};

}  // namespace

using vehicleconfig::IVehicleConfigReader;

MeVehicleLineProvider::MeVehicleLineProvider(const IVehicleConfigReader& reader)
    : mReader{reader}
    , mIsRead{false}
{
}

uint8_t MeVehicleLineProvider::getMeVehicleLineID()
{
    if (!mIsRead) {
        mIsRead = true;
        uint8_t proxiValue;
        if (!ProxiValueGetter::getProxiValue(PROXI_ME_VEHICLE_LINE, mReader, proxiValue)) {
            MLOGW(LogFuncId::NRVC,
                  LogId::MeVehicleLineProvider_getMeVehicleLineID_setDefaultD2Carline,
                  static_cast<uint8_t>(VehicleLineIdSR22::VL_D2));
            proxiValue = static_cast<uint8_t>(VehicleLineIdSR22::VL_D2);
        }
        mMeVehiceLineID = proxiValue;
    }
    return mMeVehiceLineID;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
