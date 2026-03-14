/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VirtualWallStateAdapter.h"

#include "Log/VehicleCameraDaemonLog.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VirtualWallStateAdapter::VirtualWallStateAdapter(IConfigProvider<EMarketArea>& provider)
    : mVirtualWallPrsnt{readVirtualWallPrsnt(provider)}
{
}

EVirtualWallPrsnt VirtualWallStateAdapter::readVirtualWallPrsnt(
    IConfigProvider<EMarketArea>& provider)
{
    EVirtualWallPrsnt result{EVirtualWallPrsnt::NotPresent};

    EMarketArea marketArea = provider.receiveParameter();
    if (marketArea != EMarketArea::NAFTA) {
        result = EVirtualWallPrsnt::Present;
    }

    MLOGD(LogFuncId::NRVC, LogId::VirtualWallStateAdapter_readVirtualWallPrsnt_resultValue,
          static_cast<uint8_t>(marketArea), static_cast<uint8_t>(result));

    return result;
}

EVirtualWallPrsnt VirtualWallStateAdapter::getVirtualWallState() const { return mVirtualWallPrsnt; }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
