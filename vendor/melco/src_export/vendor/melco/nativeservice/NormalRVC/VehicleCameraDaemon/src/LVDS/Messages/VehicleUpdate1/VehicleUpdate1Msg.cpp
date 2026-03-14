/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LVDS/Messages/VehicleUpdate1/VehicleUpdate1Msg.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VehicleUpdate1Msg::VehicleUpdate1Msg(ILvdsMsgSender& sender,
                                     ILvdsMsgConverter<VehicleUpdate1Data>& converter,
                                     IVirtualWallStateHolder& virtualWallStateHolder,
                                     ICameraDisplayStatusHolder& cameraDisplayStatusHolder,
                                     INetCfgASCMProvider& netCfgASCMProvider,
                                     ITransmissionEquippedProvider& vcTransEquippedProvider,
                                     IVcVehLineRVCMProvider& vcVehLineRVCMProvider,
                                     IVcWhlBaseLengthProvider& vcWhlBaseLengthProvider,
                                     IWallAlertHolder& wallAlertHolder,
                                     IRrDuallyPresentProvider& rrDuallyPresentProvider)
    : LvdsMsgBase<VehicleUpdate1Data>(sender, converter, ELvdsMsgIds::VehicleUpdate1)
    , mVirtualWallStateHolder(virtualWallStateHolder)
    , mCameraDisplayStatusHolder(cameraDisplayStatusHolder)
    , mNetCfgASCMProvider{netCfgASCMProvider}
    , mVcTransEquippedProvider{vcTransEquippedProvider}
    , mVcVehLineRVCMProvider{vcVehLineRVCMProvider}
    , mVcWhlBaseLengthProvider{vcWhlBaseLengthProvider}
    , mWallAlertHolder(wallAlertHolder)
    , mRrDuallyPresentProvider{rrDuallyPresentProvider}
{
}

bool VehicleUpdate1Msg::update(VehicleUpdate1Data& outData)
{
    outData.NetCfgASCM = mNetCfgASCMProvider.getNetCfgASCM();
    outData.VCTransEquipped = mVcTransEquippedProvider.getTransmissionEquipped();
    outData.VCVehLineRVCM = mVcVehLineRVCMProvider.getVcVehLineRVCM();
    outData.VCWhlBaseLength = mVcWhlBaseLengthProvider.getVcWhlBaseLength();
    outData.VirtualWallPrsnt = mVirtualWallStateHolder.getVirtualWallState();
    outData.TgwCameraDispStat = mCameraDisplayStatusHolder.getTgwCameraDisplayStatus();
    outData.VcRrDuallyPrsnt = mRrDuallyPresentProvider.getDuallyPresent();
    outData.WallAlertInnerLeft = mWallAlertHolder.getInnerLeft();
    outData.WallAlertInnerRight = mWallAlertHolder.getInnerRight();
    outData.WallAlertOuterLeft = mWallAlertHolder.getOuterLeft();
    outData.WallAlertOuterRight = mWallAlertHolder.getOuterRight();

    return true;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
