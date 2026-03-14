/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VcSteeringCfactorAdapter.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VcSteeringCfactorAdapter::VcSteeringCfactorAdapter(
    IConfigProvider<SteeringRatioRackPinionType>& steeringRatioRackPinionTypeProvider)
    : mVCSteeringCfactor{readVcSteeringCfactor(steeringRatioRackPinionTypeProvider)}
{
}

EVCSteeringCfactor VcSteeringCfactorAdapter::getVcSteeringCfactor() const
{
    return mVCSteeringCfactor;
}

EVCSteeringCfactor VcSteeringCfactorAdapter::readVcSteeringCfactor(
    IConfigProvider<SteeringRatioRackPinionType>& provider)
{
    SteeringRatioRackPinionType steeringRatioRackPinionType = provider.receiveParameter();
    EVCSteeringCfactor result{EVCSteeringCfactor::Type1};
    if (steeringRatioRackPinionType == SteeringRatioRackPinionType::TYPE_2) {
        result = EVCSteeringCfactor::Type2;
    }
    else if (steeringRatioRackPinionType == SteeringRatioRackPinionType::TYPE_3) {
        result = EVCSteeringCfactor::Type3;
    }
    else {
        MLOGW(LogFuncId::NRVC, LogId::VcSteeringCfactorAdapter_readVCSteeringCfactor_unknownValue,
              static_cast<uint8_t>(steeringRatioRackPinionType));
    }

    MLOGD(LogFuncId::NRVC, LogId::VcSteeringCfactorAdapter_readVCSteeringCfactor_readValue,
          static_cast<uint8_t>(result));

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
