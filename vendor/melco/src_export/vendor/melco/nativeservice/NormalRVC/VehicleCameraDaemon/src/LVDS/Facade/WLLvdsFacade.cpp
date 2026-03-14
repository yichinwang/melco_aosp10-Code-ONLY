/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "WLLvdsFacade.h"

#include "Base/CameraDaemonConstants.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

WLLvdsFacade::WLLvdsFacade(
    ListenersContainer<ISteeringAngleListener>& steeringAngleEventNotifier,
    ListenersContainer<IShiftLeverPositionListener>& shiftLeverPositionEventNotifier,
    IVehicleSpeedHandlerHolder& vehicleSpeedHandlerHolder,
    ListenersContainer<IVCpuDataListener>& wallAlertStatusEventNotifier,
    ListenersContainer<IASCMStatListener>& ASCMStatEventNotifier,
    ConfigProvider& configProvider,
    vehicleconfig::IVehicleConfigReader& cameraVehicleConfigReader,
    IQCarCamAdapter& qCarCamAdapter,
    IErrorStatusListener& errorStatusListener,
    ICommunicationsTimeoutListener& communicationsTimeoutListener,
    IDispatcherFactory& dispatcherFactory,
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
    , mAirSuspensionValidityProvider(cameraVehicleConfigReader)
    , mNetCfgASCMAdapter{mAirSuspensionValidityProvider}
    , mWheelbaseProvider{cameraVehicleConfigReader}
    , mCameraDisplayStatusAdapter{}
    , mVcWhlBaseLengthAdapter{mWheelbaseProvider}

    , mWallAlertInnertLeft{}
    , mWallAlertInnertRight{}
    , mWallAlertOutetLeft{}
    , mWallAlertOutetRight{}
    , mWallAlertAdapter{mWallAlertInnertLeft, mWallAlertInnertRight, mWallAlertOutetLeft,
                        mWallAlertOutetRight}

    , mMarketAreaProvider{cameraVehicleConfigReader}
    , mVirtualWallStateAdapter{mMarketAreaProvider}
    , mStubRrDuallyPresentHolder{}

    , mASCMStatHolder{}
    , mZoomStateAdapter{}
    , mStubNeutralStatusProvider{}
    , mStubReverseStatusProvider{}
    , mStubReverseGearStatusProvider{}
    , mShiftLeverPositionHolder{}
    , mStubPamTuningSetProvider{}

    , mStubStaticGridStatusProvider{}
    , mVirtualWallStatusAdapter{settingUnit}

    , mSteeringCFactorProvider{cameraVehicleConfigReader}
    , mVcSteeringCfactorAdapter{mSteeringCFactorProvider}

    , mVehicleUpdate1Msg{BaseLvdsFacade::mLvdsMsgSender,
                         BaseLvdsFacade::mVehicleUpdate1Converter,
                         mVirtualWallStateAdapter,
                         mCameraDisplayStatusAdapter,
                         mNetCfgASCMAdapter,
                         mStubVcTransEquippedProvider,
                         BaseLvdsFacade::mVcVehLineRVCMAdapter,
                         mVcWhlBaseLengthAdapter,
                         mWallAlertAdapter,
                         mStubRrDuallyPresentHolder}
    , mVehicleUpdate2Msg{BaseLvdsFacade::mLvdsMsgSender,
                         BaseLvdsFacade::mVehicleUpdate2Converter,
                         BaseLvdsFacade::mVehicleSpeedHolder,
                         mShiftLeverPositionHolder,
                         BaseLvdsFacade::mSteeringAngleHolder,
                         mZoomStateAdapter,
                         mASCMStatHolder,
                         mVcSteeringCfactorAdapter,
                         mStubReverseGearStatusProvider,
                         mStubNeutralStatusProvider,
                         mStubReverseStatusProvider,
                         mStubPamTuningSetProvider}
    , mGridZoomRequestMsg{BaseLvdsFacade::mLvdsMsgSender, BaseLvdsFacade::mGridZoomRequestConverter,
                          mVirtualWallStatusAdapter, mStubStaticGridStatusProvider,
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

    mListenersStack.registerListener(wallAlertStatusEventNotifier, mWallAlertInnertLeft);
    mListenersStack.registerListener(wallAlertStatusEventNotifier, mWallAlertInnertRight);
    mListenersStack.registerListener(wallAlertStatusEventNotifier, mWallAlertOutetLeft);
    mListenersStack.registerListener(wallAlertStatusEventNotifier, mWallAlertOutetRight);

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
