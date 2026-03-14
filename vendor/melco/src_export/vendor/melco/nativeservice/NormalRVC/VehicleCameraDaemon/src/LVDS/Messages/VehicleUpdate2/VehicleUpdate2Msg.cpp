/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "LVDS/Messages/VehicleUpdate2/VehicleUpdate2Msg.h"
#include "LVDS/MessageConverters/BitOrderConverter.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

VehicleUpdate2Msg::VehicleUpdate2Msg(ILvdsMsgSender& sender,
                                     ILvdsMsgConverter<VehicleUpdate2Data>& converter,
                                     IVehicleSpeedHolder& speedHolder,
                                     IShiftLeverPositionProvider& shiftLeverPositionProvider,
                                     ISteeringAngleHolder& steeringAngelHolder,
                                     IZoomStateHolder& zoomStateHolder,
                                     IASCMStatProvider& ASCMStatProvider,
                                     IVcSteeringCfactorProvider& vcSteeringCfactorProvider,
                                     IReverseGearStatusProvider& reverseGearStatusProvider,
                                     INeutralStatusProvider& neutralStatusProvider,
                                     IReverseStatusProvider& reverseStatusProvider,
                                     IPamTuningSetProvider& pamTuningSetProvider)
    : LvdsMsgBase<VehicleUpdate2Data>(sender, converter, ELvdsMsgIds::VehicleUpdate2)
    , mSpeedHolder(speedHolder)
    , mShiftLeverPositionProvider(shiftLeverPositionProvider)
    , mSteeringAngelHolder(steeringAngelHolder)
    , mZoomStateHolder(zoomStateHolder)
    , mASCMStatProvider{ASCMStatProvider}
    , mVcSteeringCfactorProvider{vcSteeringCfactorProvider}
    , mReverseGearStatusProvider{reverseGearStatusProvider}
    , mNeutralStatusProvider{neutralStatusProvider}
    , mReverseStatusProvider{reverseStatusProvider}
    , mPamTuningSetProvider{pamTuningSetProvider}
{
}

bool VehicleUpdate2Msg::update(VehicleUpdate2Data& outData)
{
    outData.VCSteeringCfactor = mVcSteeringCfactorProvider.getVcSteeringCfactor();
    outData.ASCMStat = mASCMStatProvider.getASCMStat();
    outData.LwsAngle = mSteeringAngelHolder.getSteeringAngle();
    outData.LwsAngle =
        BitOrderConverter::changeBitsOrder(mSteeringAngelHolder.getSteeringAngle(), LWS_ANGLE_SIZE);
    outData.ShiftLeverPosition = mShiftLeverPositionProvider.getShiftLeverPosition();
    outData.VehicleSpeedVSOSig = BitOrderConverter::changeBitsOrder(
        mSpeedHolder.getSpeed().vehicleSpeedVsoSig, VEHICLE_SPEED_VSO_SIG_SIZE);
    outData.ZoomViewReq = mZoomStateHolder.getZoomState();
    outData.ReverseStatus = mReverseStatusProvider.getReverseStatus();
    outData.NeutralSwSts = mNeutralStatusProvider.getNeutralStatus();
    outData.ReverseGearStatus = mReverseGearStatusProvider.getReverseGearStatus();
    outData.PamTuningSet = mPamTuningSetProvider.getPamTuningSet();

    return true;
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
