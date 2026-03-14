/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NetCfgASCMAdapter.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

NetCfgASCMAdapter::NetCfgASCMAdapter(
    IConfigProvider<AirSuspensionValidity>& airSuspensionValidityProvider)
    : mNetCfgASCM{readNetCfgASCM(airSuspensionValidityProvider)}
{
}

ENetCfgASCM NetCfgASCMAdapter::getNetCfgASCM() const { return mNetCfgASCM; }

ENetCfgASCM NetCfgASCMAdapter::readNetCfgASCM(IConfigProvider<AirSuspensionValidity>& provider)
{
    ENetCfgASCM result{provider.receiveParameter() == AirSuspensionValidity::PRESENT
                           ? ENetCfgASCM::Present
                           : ENetCfgASCM::NotPresent};

    MLOGD(LogFuncId::NRVC, LogId::NetCfgASCMAdapter_readNetCfgASCM_resultValue,
          static_cast<uint8_t>(result));

    return result;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
