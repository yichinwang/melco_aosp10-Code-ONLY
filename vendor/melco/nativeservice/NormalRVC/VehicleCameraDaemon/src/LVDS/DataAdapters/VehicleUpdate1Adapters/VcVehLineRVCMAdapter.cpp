/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcVehLineRVCMAdapter.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const std::map<VehicleLineID, EVehLineRVCM> VEH_LINE_TO_RVCM{
    {VehicleLineID::VL_WL, EVehLineRVCM::VEH_WL},
    {VehicleLineID::VL_DT25, EVehLineRVCM::VEH_DT25},
};

const std::map<VehicleLineIdSR22, EVehLineRVCM> VEH_LINE_SR22_TO_RVCM{
    {VehicleLineIdSR22::VL_DS, EVehLineRVCM::VEH_DS},
    {VehicleLineIdSR22::VL_D2, EVehLineRVCM::VEH_D2},
    {VehicleLineIdSR22::VL_DD, EVehLineRVCM::VEH_DD},
    {VehicleLineIdSR22::VL_DP, EVehLineRVCM::VEH_DP},
    {VehicleLineIdSR22::VL_DJ, EVehLineRVCM::VEH_DJ},
    {VehicleLineIdSR22::VL_RU, EVehLineRVCM::VEH_RU},
    {VehicleLineIdSR22::VL_DF, EVehLineRVCM::VEH_DF},
    {VehicleLineIdSR22::VL_DT, EVehLineRVCM::VEH_DT},
};
}  // namespace

VcVehLineRVCMAdapter::VcVehLineRVCMAdapter(IVehicleLineIDProvider& vehicleLineIDProvider,
                                           IMeVehicleLineProvider& meProvider,
                                           IBodyTypesProvider& bodyTypesProvider)
    : mEVehLineRVCM{readVcVehLineRVCM(vehicleLineIDProvider, meProvider, bodyTypesProvider)}
{
}

EVehLineRVCM VcVehLineRVCMAdapter::getVcVehLineRVCM() const { return mEVehLineRVCM; }

EVehLineRVCM VcVehLineRVCMAdapter::readVcVehLineRVCM(IVehicleLineIDProvider& provider,
                                                     IMeVehicleLineProvider& meProvider,
                                                     IBodyTypesProvider& bodyTypesProvider)
{
    auto vehicleLineID = provider.getVehicleLineID();
    if (static_cast<VehicleLineIdSR22>(vehicleLineID) == VehicleLineIdSR22::VL_D2) {
        vehicleLineID = meProvider.getMeVehicleLineID();
    }
    EVehLineRVCM result = convertVehicleLineToRvcm(vehicleLineID, bodyTypesProvider);
    if (result == EVehLineRVCM::SNA) {
        MLOGW(LogFuncId::NRVC, LogId::VcVehLineRVCMAdapter_readVCVehLineRVCM_unknownValue,
              static_cast<uint8_t>(vehicleLineID));
    }

    MLOGD(LogFuncId::NRVC, LogId::VcVehLineRVCMAdapter_readVCVehLineRVCM_resultValue,
          static_cast<uint8_t>(result));

    return result;
}

EVehLineRVCM VcVehLineRVCMAdapter::convertVehicleLineToRvcm(uint8_t vehicleLineId,
                                                            IBodyTypesProvider& bodyTypesProvider)
{
    EVehLineRVCM result{EVehLineRVCM::SNA};

    auto it = VEH_LINE_TO_RVCM.find(static_cast<VehicleLineID>(vehicleLineId));
    if (it != VEH_LINE_TO_RVCM.end()) {
        if (it->second == EVehLineRVCM::VEH_DT25) {
            auto bodyType = bodyTypesProvider.getBodyTypes();
            switch (bodyType) {
            case EBodyTypes::ABSENT:
                result = EVehLineRVCM::VEH_NONE;
                break;
            case EBodyTypes::TYPE_1:
                result = EVehLineRVCM::VEH_D2;
                break;
            case EBodyTypes::TYPE_2:
                result = EVehLineRVCM::VEH_DD;
                break;
            case EBodyTypes::TYPE_3:
                result = EVehLineRVCM::VEH_DF;
                break;
            case EBodyTypes::TYPE_4:
                result = EVehLineRVCM::VEH_DJ;
                break;
            case EBodyTypes::TYPE_5:
                result = EVehLineRVCM::VEH_DP;
                break;
            case EBodyTypes::TYPE_6:
                result = EVehLineRVCM::VEH_DX;
                break;
            case EBodyTypes::TYPE_7:
                result = EVehLineRVCM::VEH_DT25;
                break;
            default:
                result = EVehLineRVCM::SNA;
                break;
            }
        }
        else {
            result = it->second;
        }
    }
    else {
        auto itSR22 = VEH_LINE_SR22_TO_RVCM.find(static_cast<VehicleLineIdSR22>(vehicleLineId));
        if (itSR22 != VEH_LINE_SR22_TO_RVCM.end()) {
            result = itSR22->second;
        }
    }

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
