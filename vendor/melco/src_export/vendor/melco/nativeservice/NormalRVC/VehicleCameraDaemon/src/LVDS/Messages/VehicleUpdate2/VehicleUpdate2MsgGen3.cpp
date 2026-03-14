/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "VehicleUpdate2MsgGen3.h"
#include "LVDS/MessageConverters/BitOrderConverter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VehicleUpdate2MsgGen3::VehicleUpdate2MsgGen3(
    ILvdsMsgSender& sender,
    ILvdsMsgConverter<VehicleUpdate2DataGen3>& converter,
    IZoomStateHolder& zoomStateHolder,
    IVcBodyStyleProvider& vcBodyStyleProvider,
    IVcChassisTypeProvider& vcChassisTypeProvider,
    IPrndStatProvider& prndStatProvider,
    ILwrProvider& lwrProvider,
    IPtsAlrProvider& ptsAlrProvider,
    IReverseStatusProvider& reverseStatusProvider,
    IASCMStatProvider& ASCMStatProvider,
    IVcSteeringCfactorProvider& vcSteeringCfactorProvider,
    IVehicleSpeedHolder& speedHolder,
    IShiftLeverPositionProvider& shiftLeverPositionProvider,
    ISteeringAngleHolder& steeringAngelHolder,
    INeutralStatusProvider& neutralStatusProvider,
    ITrscStatHolder& trscStatProvider,
    IDataRequestProvider& dataRequestProvider)
    : LvdsMsgBase<VehicleUpdate2DataGen3>(sender, converter, ELvdsMsgIds::VehicleUpdate2)
    , mZoomStateHolder{zoomStateHolder}
    , mVcBodyStyleProvider{vcBodyStyleProvider}
    , mVcChassisTypeProvider{vcChassisTypeProvider}
    , mPrndStatProvider{prndStatProvider}
    , mLwrProvider{lwrProvider}
    , mPtsAlrProvider{ptsAlrProvider}
    , mReverseStatusProvider{reverseStatusProvider}
    , mASCMStatProvider{ASCMStatProvider}
    , mVcSteeringCfactorProvider{vcSteeringCfactorProvider}
    , mSpeedHolder{speedHolder}
    , mShiftLeverPositionProvider{shiftLeverPositionProvider}
    , mSteeringAngelHolder{steeringAngelHolder}
    , mNeutralStatusProvider{neutralStatusProvider}
    , mTrscStatProvider{trscStatProvider}
    , mDataRequestProvider{dataRequestProvider}
{
    (void)mNeutralStatusProvider;
    (void)mSteeringAngelHolder;
    (void)mShiftLeverPositionProvider;
}

bool VehicleUpdate2MsgGen3::update(VehicleUpdate2DataGen3& outData)
{
    outData.ZoomViewReq = mZoomStateHolder.getZoomState();
    outData.BodyStyle = mVcBodyStyleProvider.getBodyStyle();
    uint8_t chassisType = mVcChassisTypeProvider.getChassisType();
    outData.ChassisType_high2bit = ((chassisType & 0x60u) >> 5u);
    outData.ChassisType_low5bit = (chassisType & 0x1fu);
    outData.PrndStat = mPrndStatProvider.getPrndStat();
    outData.LRW = BitOrderConverter::changeBitsOrder(mLwrProvider.getLwr(), LRW_SIZE);
    outData.PtsAlrRR = mPtsAlrProvider.getPtsAlrRl();
    outData.PtsAlrRC = mPtsAlrProvider.getPtsAlrRc();
    outData.PtsAlrRL = mPtsAlrProvider.getPtsAlrRr();
    outData.ASCMStat = mASCMStatProvider.getASCMStat();
    outData.ReverseStatus = mReverseStatusProvider.getReverseStatus();
    outData.VCSteeringCfactor = mVcSteeringCfactorProvider.getVcSteeringCfactor();
    outData.VehSpeed = BitOrderConverter::changeBitsOrder(
        mSpeedHolder.getSpeed().vehicleSpeedVsoSig, VEH_SPEED_SIZE);
    outData.TrscStat = mTrscStatProvider.getTrscStat();
    outData.DataReq = mDataRequestProvider.getDataRequest();
    // sending default values
    outData.LtAmbSens = 255;
    outData.DayLgtMdDisp = EDayLgtMdDisp::NIGHT;
    outData.PrndlDisp = EPrndlDisp::SNA;
    return true;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
