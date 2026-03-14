/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "BEV500LvdsFacade.h"

#include "Base/CameraDaemonConstants.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

BEV500LvdsFacade::BEV500LvdsFacade(
    ListenersContainer<ISteeringAngleListener>& steeringAngleEventNotifier,
    ListenersContainer<IShiftLeverPositionListener>& shiftLeverPositionEventNotifier,
    IVehicleSpeedHandlerHolder& vehicleSpeedHandlerHolder,
    ConfigProvider& configProvider,
    ITransmissionTypeChecker& transmissonTypeChecker,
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

    , mVcTransEquippedAdapter{transmissonTypeChecker}
    , mStubNetCfgASCMProvider{}
    , mCameraDisplayStatusAdapter{}
    , mStubVcWhlBaseLengthProvider{}
    , mStubWallAlertProvider{}
    , mStubVirtualWallStateProvider{}
    , mStubRrDuallyPresentHolder{}

    , mStubASCMStatProvider{}
    , mStubZoomStateProvider{}
    , mStubNeutralStatusProvider{}
    , mStubReverseStatusProvider{}
    , mStubReverseGearStatusProvider{}
    , mShiftLeverPositionHolder{}
    , mStubPamTuningSetProvider{}

    , mStubStaticGridStatusProvider{}
    , mStubVirtualWallStatusProvider{}

    , mSteeringCFactorProvider{cameraVehicleConfigReader}
    , mVcSteeringCfactorAdapter{mSteeringCFactorProvider}

    , mVehicleUpdate1Msg{BaseLvdsFacade::mLvdsMsgSender,
                         BaseLvdsFacade::mVehicleUpdate1Converter,
                         mStubVirtualWallStateProvider,
                         mCameraDisplayStatusAdapter,
                         mStubNetCfgASCMProvider,
                         mVcTransEquippedAdapter,
                         BaseLvdsFacade::mVcVehLineRVCMAdapter,
                         mStubVcWhlBaseLengthProvider,
                         mStubWallAlertProvider,
                         mStubRrDuallyPresentHolder}
    , mVehicleUpdate2Msg{BaseLvdsFacade::mLvdsMsgSender,
                         BaseLvdsFacade::mVehicleUpdate2Converter,
                         BaseLvdsFacade::mVehicleSpeedHolder,
                         mShiftLeverPositionHolder,
                         BaseLvdsFacade::mSteeringAngleHolder,
                         mStubZoomStateProvider,
                         mStubASCMStatProvider,
                         mVcSteeringCfactorAdapter,
                         mStubReverseGearStatusProvider,
                         mStubNeutralStatusProvider,
                         mStubReverseStatusProvider,
                         mStubPamTuningSetProvider}
    , mGridZoomRequestMsg{BaseLvdsFacade::mLvdsMsgSender, BaseLvdsFacade::mGridZoomRequestConverter,
                          mStubVirtualWallStatusProvider, mStubStaticGridStatusProvider,
                          BaseLvdsFacade::mDynamicGridStatusAdapter}
{
    mListenersStack.registerListener(shiftLeverPositionEventNotifier, mShiftLeverPositionHolder);

    if (cameraSwitchController) {
        auto cameraUnit = cameraSwitchController->getMainCamera();
        if (cameraUnit && cameraUnit->getICameraStateListener()) {
            mListenersStack.registerListener(*cameraUnit->getICameraStateListener(),
                                             mCameraDisplayStatusAdapter);
        }
    }

    std::list<std::reference_wrapper<ILvdsMsg>> lvdsMsgListeners{
        {mGridZoomRequestMsg},
        {BaseLvdsFacade::mShutDownNotificationMsg},
        {BaseLvdsFacade::mSystemStatusMsg},
        {mVehicleUpdate1Msg},
        {mVehicleUpdate2Msg}};
    mListenersStack.registerVCpuListeners(mLvdsMsgExecutor, std::move(lvdsMsgListeners));
}
