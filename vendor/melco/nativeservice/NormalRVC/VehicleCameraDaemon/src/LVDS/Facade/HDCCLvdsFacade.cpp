/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "HDCCLvdsFacade.h"

#include "Base/CameraDaemonConstants.h"

using namespace com::mitsubishielectric::ahu::normalrvc;

HDCCLvdsFacade::HDCCLvdsFacade(
    ListenersContainer<ISteeringAngleListener>& steeringAngleEventNotifier,
    ListenersContainer<IShiftLeverPositionListener>& shiftLeverPositionEventNotifier,
    IVehicleSpeedHandlerHolder& vehicleSpeedHandlerHolder,
    ListenersContainer<IReverseGearStatusListener>& reverseGearStatusEventNotifier,
    ListenersContainer<IASCMStatListener>& ASCMStatEventNotifier,
    ConfigProvider& configProvider,
    vehicleconfig::IVehicleConfigReader& cameraVehicleConfigReader,
    ITransmissionTypeChecker& transmissonTypeChecker,
    IQCarCamAdapter& qCarCamAdapter,
    IErrorStatusListener& errorStatusListener,
    ICommunicationsTimeoutListener& communicationsTimeoutListener,
    std::shared_ptr<ICameraSwitchController> cameraSwitchController,
    IDispatcherFactory& dispatcherFactory,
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
                     VEHICLE_SPEED_VSO_SNA_GEN3_VALUE}

    , mVcTransEquippedAdapter{transmissonTypeChecker}
    , mTCaseTypeProvider{cameraVehicleConfigReader}
    , mVcTCaseTypeProvider{mTCaseTypeProvider}
    , mAirSuspensionValidityProvider(cameraVehicleConfigReader)
    , mNetCfgASCMAdapter{mAirSuspensionValidityProvider}
    , mWheelBaseLengthProvider{cameraVehicleConfigReader}
    , mVcWhlBaseLengthAdapter{mWheelBaseLengthProvider}
    , mXwdProvider{cameraVehicleConfigReader}
    , mVcXwdProvider{mXwdProvider}
    , mOffRoadProvider{cameraVehicleConfigReader}
    , mVcOffRoadProvider{mOffRoadProvider}
    , mDuallyPresentProvider{cameraVehicleConfigReader}
    , mRrDuallyPresentHolder{mDuallyPresentProvider}
    , mCameraDisplayStatusAdapter{}
    , mStubWallAlertProvider{}
    , mTrscmProvider{cameraVehicleConfigReader}
    , mTrscmHolder{mTrscmProvider}

    , mZoomStateAdapter{}
    , mBodyStyleProvider{cameraVehicleConfigReader}
    , mVcBodyStyleProvider{mBodyStyleProvider}
    , mChassisTypeProvider{cameraVehicleConfigReader}
    , mVcChassisTypeProvider{mChassisTypeProvider}
    , mPrndStatHolder{}
    , mLwrHolder{}
    , mStubPtsAlrProvider{}
    , mASCMStatHolder{}
    , mStubSteeringAngleHolder{}
    , mStubNeutralStatusProvider{}
    , mStubTrscStatHolder{}
    , mStubDataRequestProvider{}

    , mStubVirtualWallStatusProvider{}

    , mSteeringCFactorProvider{cameraVehicleConfigReader}
    , mVcSteeringCfactorAdapter{mSteeringCFactorProvider}

    , mVehicleUpdate1Msg{BaseLvdsFacade::mLvdsMsgSender,
                         BaseLvdsFacade::mVehicleUpdate1Converter,
                         BaseLvdsFacade::mVcVehLineRVCMAdapter,
                         mVcTransEquippedAdapter,
                         mVcTCaseTypeProvider,
                         mNetCfgASCMAdapter,
                         mVcWhlBaseLengthAdapter,
                         mVcXwdProvider,
                         mVcOffRoadProvider,
                         mRrDuallyPresentHolder,
                         mCameraDisplayStatusAdapter,
                         mStubWallAlertProvider,
                         mTrscmHolder}

    , mVehicleUpdate2Msg{BaseLvdsFacade::mLvdsMsgSender,
                         BaseLvdsFacade::mVehicleUpdate2Converter,
                         mZoomStateAdapter,
                         mVcBodyStyleProvider,
                         mVcChassisTypeProvider,
                         mPrndStatHolder,
                         mLwrHolder,
                         mStubPtsAlrProvider,
                         mReverseStatusAdapter,
                         mASCMStatHolder,
                         mVcSteeringCfactorAdapter,
                         BaseLvdsFacade::mVehicleSpeedHolder,
                         mStubShiftLeverPositionHolder,
                         mStubSteeringAngleHolder,
                         mStubNeutralStatusProvider,
                         mStubTrscStatHolder,
                         mStubDataRequestProvider}

    , mGridZoomRequestMsg{BaseLvdsFacade::mLvdsMsgSender, BaseLvdsFacade::mGridZoomRequestConverter,
                          mStubVirtualWallStatusProvider, BaseLvdsFacade::mStaticGridStatusAdapter,
                          BaseLvdsFacade::mDynamicGridStatusAdapter}
{
    mListenersStack.registerListener(steeringAngleEventNotifier, mLwrHolder);
    mListenersStack.registerListener(shiftLeverPositionEventNotifier, mPrndStatHolder);
    mListenersStack.registerListener(reverseGearStatusEventNotifier, mReverseStatusAdapter);
    mListenersStack.registerListener(ASCMStatEventNotifier, mASCMStatHolder);

    zoomUnit.addZoomStateListener(mZoomStateAdapter);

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
