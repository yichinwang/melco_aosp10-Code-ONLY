/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DT25LvdsFacade.h"

#include "Base/CameraDaemonConstants.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

DT25LvdsFacade::DT25LvdsFacade(
    ListenersContainer<ISteeringAngleListener>& steeringAngleEventNotifier,
    ListenersContainer<IShiftLeverPositionListener>& shiftLeverPositionEventNotifier,
    IVehicleSpeedHandlerHolder& vehicleSpeedHandlerHolder,
    ListenersContainer<IASCMStatListener>& ASCMStatEventNotifier,
    ConfigProvider& configProvider,
    vehicleconfig::IVehicleConfigReader& cameraVehicleConfigReader,
    IQCarCamAdapter& qCarCamAdapter,
    IErrorStatusListener& errorStatusListener,
    ICommunicationsTimeoutListener& communicationsTimeoutListener,
    std::shared_ptr<ICameraSwitchController> cameraSwitchController,
    IZoomUnit& zoomUnit,
    ISettingsUnit& settingUnit)
    : BaseLvdsFacade{steeringAngleEventNotifier,
                     vehicleSpeedHandlerHolder,
                     configProvider,
                     cameraVehicleConfigReader,
                     qCarCamAdapter,
                     errorStatusListener,
                     communicationsTimeoutListener,
                     zoomUnit,
                     settingUnit,
                     VEHICLE_SPEED_VSO_SNA_VALUE}

    , mStubVcTransEquippedProvider{}

    , mCanNode27Provider{cameraVehicleConfigReader}
    , mNetCfgASCMAdapter{mCanNode27Provider}
    , mWheelbaseProvider{cameraVehicleConfigReader}
    , mCameraDisplayStatusAdapter{}
    , mVcWhlBaseLengthAdapter{mWheelbaseProvider}

    , mSteeringRatioRackPinionTypeProvider{cameraVehicleConfigReader}
    , mSteeringRatioRackPinionTypeAdapter{mSteeringRatioRackPinionTypeProvider}

    , mStubWallAlertProvider{}

    , mMarketAreaProvider{cameraVehicleConfigReader}
    , mStubVirtualWallStateProvider{}

    , mDualRearWheelsPresentProvider{cameraVehicleConfigReader}
    , mRrDuallyPresentHolder{mDualRearWheelsPresentProvider}

    , mASCMStatHolder{}
    , mZoomStateAdapter{}
    , mStubNeutralStatusProvider{}
    , mStubReverseStatusProvider{}
    , mStubReverseGearStatusProvider{}
    , mShiftLeverPositionHolder{}
    , mPamTuningSetProvider{cameraVehicleConfigReader}
    , mPamTuningSetAdapter{mPamTuningSetProvider}

    , mStubVirtualWallStatusProvider{}
    , mStubStaticGridStatusProvider{}

    , mVehicleUpdate1Msg{BaseLvdsFacade::mLvdsMsgSender,
                         BaseLvdsFacade::mVehicleUpdate1Converter,
                         mStubVirtualWallStateProvider,
                         mCameraDisplayStatusAdapter,
                         mNetCfgASCMAdapter,
                         mStubVcTransEquippedProvider,
                         BaseLvdsFacade::mVcVehLineRVCMAdapter,
                         mVcWhlBaseLengthAdapter,
                         mStubWallAlertProvider,
                         mRrDuallyPresentHolder}
    , mVehicleUpdate2Msg{BaseLvdsFacade::mLvdsMsgSender,
                         BaseLvdsFacade::mVehicleUpdate2Converter,
                         BaseLvdsFacade::mVehicleSpeedHolder,
                         mShiftLeverPositionHolder,
                         BaseLvdsFacade::mSteeringAngleHolder,
                         mZoomStateAdapter,
                         mASCMStatHolder,
                         mSteeringRatioRackPinionTypeAdapter,
                         mStubReverseGearStatusProvider,
                         mStubNeutralStatusProvider,
                         mStubReverseStatusProvider,
                         mPamTuningSetAdapter}
    , mGridZoomRequestMsg{BaseLvdsFacade::mLvdsMsgSender, BaseLvdsFacade::mGridZoomRequestConverter,
                          mStubVirtualWallStatusProvider, mStubStaticGridStatusProvider,
                          BaseLvdsFacade::mDynamicGridStatusAdapter}
{
    if (cameraSwitchController) {
        auto cameraUnit = cameraSwitchController->getMainCamera();
        if (cameraUnit && cameraUnit->getICameraStateListener()) {
            mListenersStack.registerListener(*cameraUnit->getICameraStateListener(),
                                             mCameraDisplayStatusAdapter);
        }
    }

    mListenersStack.registerListener(shiftLeverPositionEventNotifier, mShiftLeverPositionHolder);

    mListenersStack.registerListener(ASCMStatEventNotifier, mASCMStatHolder);

    zoomUnit.addZoomStateListener(mZoomStateAdapter);

    std::list<std::reference_wrapper<ILvdsMsg>> lvdsMsgListeners{
        {mGridZoomRequestMsg},
        {BaseLvdsFacade::mShutDownNotificationMsg},
        {BaseLvdsFacade::mSystemStatusMsg},
        {mVehicleUpdate1Msg},
        {mVehicleUpdate2Msg}};
    mListenersStack.registerVCpuListeners(mLvdsMsgExecutor, std::move(lvdsMsgListeners));
}
