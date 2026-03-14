/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CarLineDetector.h"
#include "CameraVehicleConfigReader.h"
#include "CanArchTypeProvider.h"
#include "MeVehicleLineProvider.h"
#include "VehicleLineIDProvider.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

CarlineType CarLineDetector::vehicleLineIDToCarLineType(
    const vehicleconfig::IVehicleConfigReader& reader,
    uint8_t vehicleLineID,
    uint8_t meVehicleLineID)
{
    CanArchTypeProvider canArchTypeProvider(reader);
    auto canArchType = canArchTypeProvider.getCanArchType();
    CarlineType carlineType{CarlineType::CL_UNDEFINED};

    if (canArchType == ECanArchType::PNET) {
        carlineType = vehicleLineIDTruckToCarLineType(vehicleLineID, meVehicleLineID);
    }
    else {
        carlineType = vehicleLineIDToCarLineType(vehicleLineID);
    }

    return carlineType;
}

CarlineType CarLineDetector::vehicleLineIDToCarLineType(uint8_t vehicleLineID)
{
    CarlineType carline = CarlineType::CL_UNDEFINED;
    switch (static_cast<VehicleLineID>(vehicleLineID)) {
    case VehicleLineID::VL_WL:
        carline = CarlineType::CL_WL;
        break;
    case VehicleLineID::VL_DT25:
        carline = CarlineType::CL_DT25;
        break;
    default:
        MLOGW(LogFuncId::NRVC,
              LogId::CarLineDetector_vehicleLineIDToCarLineType_CarlineType_not_found);
        break;
    }
    return carline;
}

CarlineType CarLineDetector::vehicleLineIDTruckToCarLineType(uint8_t vehicleLineID,
                                                             uint8_t meVehicleLineID)
{
    CarlineType carline = CarlineType::CL_UNDEFINED;
    switch (static_cast<VehicleLineIdSR22>(vehicleLineID)) {
    case VehicleLineIdSR22::VL_DS:
        carline = CarlineType::CL_DS;
        break;
    case VehicleLineIdSR22::VL_D2:
        carline = meVehicleLineIDTruckToCarLineType(meVehicleLineID);
        break;
    case VehicleLineIdSR22::VL_DJ:
        carline = CarlineType::CL_DJ;
        break;
    case VehicleLineIdSR22::VL_DT:
        carline = CarlineType::CL_DT;
        break;
    case VehicleLineIdSR22::VL_RU:
        carline = CarlineType::CL_RU;
        break;
    default:
        MLOGW(LogFuncId::NRVC,
              LogId::CarLineDetector_vehicleLineIDTruckToCarLineType_CarlineType_not_found);
        break;
    }
    return carline;
}

CarlineType CarLineDetector::meVehicleLineIDTruckToCarLineType(uint8_t meVehicleLineID)
{
    CarlineType carline = CarlineType::CL_D2;
    switch (static_cast<VehicleLineIdSR22>(meVehicleLineID)) {
    case VehicleLineIdSR22::VL_DD:
        carline = CarlineType::CL_DD;
        break;
    case VehicleLineIdSR22::VL_DP:
        carline = CarlineType::CL_DP;
        break;
    case VehicleLineIdSR22::VL_DF:
        carline = CarlineType::CL_DF;
        break;
    default:
        MLOGW(LogFuncId::NRVC,
              LogId::CarLineDetector_meVehicleLineIDTruckToCarLineType_D2CarLine_set);
        break;
    }
    return carline;
}

CarlineType CarLineDetector::getCarLineType(
    std::unique_ptr<vehicleconfig::IVehicleConfigReader> vehicleConfigReader)
{
    CarlineType carLineType = CarlineType::CL_UNDEFINED;

    CameraVehicleConfigReader reader{std::move(vehicleConfigReader)};
    CanArchTypeProvider canArchTypeProvider(reader);
    VehicleLineIDProvider vehicleLineIDDetector(canArchTypeProvider, reader);
    auto vehicleLineID = vehicleLineIDDetector.getVehicleLineID();
    MLOGI(LogFuncId::NRVC, LogId::CarLineDetector_getCarLineType_VehicleLineID_is_, vehicleLineID);
    if (vehicleLineIDDetector.isTruck()) {
        MeVehicleLineProvider meVehicleLineProvider(reader);
        auto meVehicleLineId = meVehicleLineProvider.getMeVehicleLineID();
        carLineType = vehicleLineIDTruckToCarLineType(vehicleLineID, meVehicleLineId);
    }
    else {
        carLineType = vehicleLineIDToCarLineType(vehicleLineID);
    }
    return carLineType;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
