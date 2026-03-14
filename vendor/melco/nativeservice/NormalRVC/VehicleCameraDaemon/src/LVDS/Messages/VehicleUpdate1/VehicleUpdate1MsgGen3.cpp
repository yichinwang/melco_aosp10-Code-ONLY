/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleUpdate1MsgGen3.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VehicleUpdate1MsgGen3::VehicleUpdate1MsgGen3(ILvdsMsgSender& sender,
                                             ILvdsMsgConverter<VehicleUpdate1DataGen3>& converter,
                                             IVcVehLineRVCMProvider& vcVehLineRVCMProvider,
                                             ITransmissionEquippedProvider& vcTransEquippedProvider,
                                             IVcTCaseTypeProvider& vcTCaseTypeProvider,
                                             INetCfgASCMProvider& netCfgASCMProvider,
                                             IVcWhlBaseLengthProvider& vcWhlBaseLengthProvider,
                                             IVcXwdProvider& vcXwdProvider,
                                             IVcOffRoadProvider& vcOffRoadProvider,
                                             IRrDuallyPresentProvider& rrDuallyPresentProvider,
                                             ICameraDisplayStatusHolder& cameraDisplayStatusHolder,
                                             IWallAlertHolder& wallAlertHolder,
                                             ITrscmHolder& trscmHolder)
    : LvdsMsgBase<VehicleUpdate1DataGen3>(sender, converter, ELvdsMsgIds::VehicleUpdate1)
    , mVcVehLineRVCMProvider{vcVehLineRVCMProvider}
    , mVcTransEquippedProvider{vcTransEquippedProvider}
    , mVcTCaseTypeProvider{vcTCaseTypeProvider}
    , mNetCfgASCMProvider{netCfgASCMProvider}
    , mVcWhlBaseLengthProvider{vcWhlBaseLengthProvider}
    , mVcXwdProvider{vcXwdProvider}
    , mVcOffRoadProvider{vcOffRoadProvider}
    , mRrDuallyPresentProvider{rrDuallyPresentProvider}
    , mCameraDisplayStatusHolder{cameraDisplayStatusHolder}
    , mWallAlertHolder{wallAlertHolder}
    , mTrscmHolder{trscmHolder}
{
}

bool VehicleUpdate1MsgGen3::update(VehicleUpdate1DataGen3& outData)
{
    outData.VCVehLineRVCM = mVcVehLineRVCMProvider.getVcVehLineRVCM();
    outData.VCTransEquipped = mVcTransEquippedProvider.getTransmissionEquipped();
    outData.TCaseType = mVcTCaseTypeProvider.getTCaseType();
    outData.NetCfgASCM = mNetCfgASCMProvider.getNetCfgASCM();
    outData.VCWhlBaseLength = mVcWhlBaseLengthProvider.getVcWhlBaseLength();
    outData.VcXwd = mVcXwdProvider.getXwd();
    outData.VcOffRoad = mVcOffRoadProvider.getOffRoad();
    outData.VcRrDuallyPrsnt = mRrDuallyPresentProvider.getDuallyPresent();
    outData.TgwCameraDispStat = mCameraDisplayStatusHolder.getTgwCameraDisplayStatus();
    outData.WallAlertInnerLeft = mWallAlertHolder.getInnerLeft();
    outData.WallAlertInnerRight = mWallAlertHolder.getInnerRight();
    outData.WallAlertOuterLeft = mWallAlertHolder.getOuterLeft();
    outData.WallAlertOuterRight = mWallAlertHolder.getOuterRight();
    outData.Trscm = mTrscmHolder.getTrscm();

    return true;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
