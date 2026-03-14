/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "EMConfigProvider.h"

#include "Log/VehicleCameraDaemonLog.h"
#include <Error.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::string NRVC_VEHICLE_SHAPE("PROXI_CAR_SHAPE_CONFIGURATION");
const std::string PNET_BODY_STYLE("PNET_PROXI_BODY_STYLE");
}  // namespace

EMConfigProvider::EMConfigProvider(const vehicleconfig::IVehicleConfigReader& reader,
                                   IVehicleLineIDProvider& provider)
    : mReader{reader}
    , mVehicleLineIDProvider{provider}
{
}

bool EMConfigProvider::getCarLine(std::string& value)
{
    bool status = false;

    uint8_t id = mVehicleLineIDProvider.getVehicleLineID();

    if (mVehicleLineIDProvider.isTruck()) {
        auto line = VehicleLinesSR22.find(static_cast<VehicleLineIdSR22>(id));
        if (line != VehicleLinesSR22.end()) {
            value = line->second;
            status = true;
        }
    }
    else {
        auto line = VehicleLines.find(static_cast<VehicleLineID>(id));
        if (line != VehicleLines.end()) {
            value = line->second;
            status = true;
        }
    }
    if (!status) {
        MLOGW(LogFuncId::NRVC, LogId::EMConfigProvider_getCarLine_fail);
    }

    return status;
}

bool EMConfigProvider::getCarType(std::string& value) const
{
    bool status = false;
    uint8_t tmp;
    if (common::ERR_SUCCESS ==
        mReader.getByte(mVehicleLineIDProvider.isTruck() ? PNET_BODY_STYLE : NRVC_VEHICLE_SHAPE,
                        tmp)) {
        auto shape = VehicleShapes.find(static_cast<VehicleShapeID>(tmp));
        if (shape != VehicleShapes.end()) {
            value = shape->second;
            status = true;
        }
        else {
            MLOGW(LogFuncId::NRVC, LogId::EMConfigProvider_getCarType_fail);
        }
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::EMConfigProvider_getCarType_getByte_error);
    }

    return status;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com