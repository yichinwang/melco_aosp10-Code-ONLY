/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "CarLineBase.h"

#include <CpuCommand.h>

#include "AutomaticModeControllerUnit/AutomaticModeConfig.h"
#include "AutomaticModeControllerUnit/VcpuEventUnit.h"
#include "AutomaticModeControllerUnit/VcpuReverseGearEventUnit.h"
#include "Camera/CameraHandler/ErrorProcessing/QCarCamEventMonitor.h"
#include "CameraIconManager/CameraIconHandler.h"
#include "CameraIconManager/CameraIconHandlerSmart.h"
#include "DTC/DTCManager/VehicleConfigurationMismatch.h"
#include "ManualMode/ManualModeControllerSmart.h"
#include "ManualMode/ManualView.h"
#include "ManualMode/ManualViewSmart.h"
#include "ServiceProvider/DisplayViewSynchronizer/CVPMSynchronizer/CVPMDisplayStatusSynchronizer.h"
#include "ServiceProvider/DisplayViewSynchronizer/CameraDisplayViewSynchronizer/CameraDisplayStatusSynchronizer.h"
#include "ServiceProvider/DisplayViewSynchronizer/RVCMSynchronizer/RVCMDisplayStatusCondition.h"
#include "ServiceProvider/DisplayViewSynchronizer/RVCMSynchronizer/RVCMDisplayViewSynchronizer.h"
#include "ServiceProvider/DisplayViewSynchronizer/TrailerDisplayViewSynchronizer/TrailerDisplayStatusSynchronizer.h"
#include "ServiceProvider/TrailerSettingsSubscription/TrailerSettingsFacade.h"

using namespace com::mitsubishielectric::ahu::normalrvc;
using namespace com::mitsubishielectric::ahu::common;
using std::chrono_literals::operator""ms;

namespace {
const std::chrono::milliseconds sDtvWaitingTime{800ms};
}  // namespace

const CpuCommand WALL_ALERT_REQUEST{0x53, 0x02};
const CpuCommand WALL_ALERT_NOTIFICATION{0x53, 0x82};

CarLineBase::CarLineBase(CarlineType carline, IFileWrapperFactory& fileWrapperFactory)
    : FacadeBase{carline, fileWrapperFactory}
    , mSpeedChecker{AutomaticModeConfig::getSpeedChecker(mCarlineType)}
    , mAnalogueCameraChecker{mConfigProvider.getProvider<CameraTypeProvider>()}
    , mAutomaticModeChecker{mCamType}
    , mHighSpeedTimer{mUserInputFlowDispatcher, FacadeBase::mSpeedChecker,
                      AutomaticModeConfig::getStopDelay(), mCameraModeContext}
{
}

android::sp<TouchEventManager> CarLineBase::getTouchEventManager() { return mTouchEventManager; }

android::sp<ICameraOptionsManager> CarLineBase::getICameraOptionsManager()
{
    return mCameraOptionsManager;
}

std::shared_ptr<ICameraOptionsController> CarLineBase::getICameraOptionsController()
{
    return mCameraOptionsController;
}

std::shared_ptr<IManualView> CarLineBase::getManualView()
{
    if (!mManualView) {
        return FacadeBase::getManualView();
    }

    return mManualView;
}

void CarLineBase::cleanUpCarLine() { FacadeBase::cleanUpCarLine(); }

void CarLineBase::createTRSCStatusHandler()
{
    mTRSCStatusHandler = std::make_shared<TRSCStatusHandler>();
}

void CarLineBase::createQCarCamAdapter()
{
    mQCarCamAdapter =
        std::make_shared<QCarCamAdapter>(mCameraSwitchController->getQCarCamWrapper());

    mFirmwareUpdateFacade = std::make_shared<FirmwareUpdateFacade>(
        mCpuComClient, mCpuComClient, *mQCarCamAdapter, mDispatcherFactory);
}

void CarLineBase::createSteeringAngleHandler()
{
    mSteeringAngleHandler = std::make_shared<SteeringAngleHandler>();
}

void CarLineBase::createSteeringAngleHandlerSR22()
{
    mSteeringAngleHandler = std::make_shared<SteeringAngleHandlerSR22>();
}

void CarLineBase::createLVDSFacade()
{
    mLvdsErrorHandler =
        std::make_shared<LvdsErrorHandler>(mDTCNotificationController, mDtcCodeProvider);

    switch (mCarlineType) {
    case CarlineType::CL_DT25:
        mCarLineLvdsFacade = std::make_shared<DT25LvdsFacade>(
            *mSteeringAngleHandler, *mShiftLeverPositionHandler, mVehicleSpeedHandlerHolder,
            *mAirSuspensionStatusHandler, mConfigProvider, mCameraVehicleConfigReader,
            *mQCarCamAdapter, *mLvdsErrorHandler, *mLvdsErrorHandler, mCameraSwitchController,
            mZoomUnit, mSettingsUnit);
        break;
    case CarlineType::CL_DT:
        mCarLineLvdsFacade = std::make_shared<DTLvdsFacade>(
            *mSteeringAngleHandler, *mShiftLeverPositionConverter, mVehicleSpeedHandlerHolder,
            mReverseGearHandler, *mAirSuspensionStatusHandler, mConfigProvider,
            mCameraVehicleConfigReader, *mTransmissionTypeChecker, *mQCarCamAdapter,
            *mLvdsErrorHandler, *mLvdsErrorHandler, mCameraSwitchController, mZoomUnit,
            mSettingsUnit);
        break;
    case CarlineType::CL_D2:
    case CarlineType::CL_DF:
    case CarlineType::CL_DJ:
    case CarlineType::CL_DP:
    case CarlineType::CL_DD:
        mCarLineLvdsFacade = std::make_shared<HDCCLvdsFacade>(
            *mSteeringAngleHandler, *mShiftLeverPositionConverter, mVehicleSpeedHandlerHolder,
            mReverseGearHandler, *mAirSuspensionStatusHandler, mConfigProvider,
            mCameraVehicleConfigReader, *mTransmissionTypeChecker, *mQCarCamAdapter,
            *mLvdsErrorHandler, *mLvdsErrorHandler, mCameraSwitchController, mDispatcherFactory,
            mZoomUnit, mSettingsUnit);
        break;
    case CarlineType::CL_WL:
        mCarLineLvdsFacade = std::make_shared<WLLvdsFacade>(
            *mSteeringAngleHandler, *mShiftLeverPositionHandler, mVehicleSpeedHandlerHolder,
            *mWallAlertParser, *mAirSuspensionStatusHandler, mConfigProvider,
            mCameraVehicleConfigReader, *mQCarCamAdapter, *mLvdsErrorHandler, *mLvdsErrorHandler,
            mDispatcherFactory, mCameraSwitchController, mZoomUnit, mSettingsUnit);
        break;
    default:
        break;
    }
}

void CarLineBase::createGearBoxTypeProvider()
{
    mTransmissionTypeChecker = std::make_shared<GearBoxTypeProvider>(mCameraVehicleConfigReader);
    mShiftLeverPositionHandler = std::make_shared<ShiftLeverPositionHandler>();
    mDelayChecker =
        AutomaticModeConfig::getDelayAccordanceChecker(mCarlineType, *mTransmissionTypeChecker);
}

void CarLineBase::createTransmissionEquipedProvider()
{
    mTransmissionTypeChecker =
        std::make_shared<TransmissionEquippedProvider>(mCameraVehicleConfigReader);
    mShiftLeverPositionHandlerSR22 = std::make_shared<ShiftLeverPositionHandlerSR22>();
    mShiftLeverPositionConverter = std::make_shared<ShiftLeverPositionConverter>();
    mDelayChecker =
        AutomaticModeConfig::getDelayAccordanceChecker(mCarlineType, *mTransmissionTypeChecker);
}

void CarLineBase::createAutomaticModeController()
{
    if (mAutomaticModeChecker.check(mCarlineType)) {
        if (mTransmissionTypeChecker->isManualTransmission()) {
            mAutomaticModeControllerUnit = std::make_unique<VcpuReverseGearEventUnit>(
                FacadeBase::mCarlineType, mCamType, *mTransmissionTypeChecker,
                mCameraSwitchController
                    ? mCameraSwitchController->getCameraActor(CameraMode::REVERSE)
                    : nullptr,
                mCameraSwitchController
                    ? mCameraSwitchController->getCameraActor(CameraMode::CHATTERING)
                    : nullptr,
                mSettingsUnit, mVehicleSpeedHandlerHolder, mReverseGearHandler,
                FacadeBase::mAutomaticEnableTimerHandler, FacadeBase::mAutomaticDisableTimerHandler,
                FacadeBase::mCameraModeContext, FacadeBase::mUserInputFlowDispatcher);

            mListenersStack.registerListener(mReverseGearHandler, mHighSpeedTimer);
        }
        else {
            std::shared_ptr<ShiftLeverPositionEventNotifier> shiftLeverPositionNotifier;
            if (mShiftLeverPositionConverter)
                shiftLeverPositionNotifier = mShiftLeverPositionConverter;
            else
                shiftLeverPositionNotifier = mShiftLeverPositionHandler;

            mAutomaticModeControllerUnit = std::make_unique<VcpuEventUnit>(
                FacadeBase::mCarlineType, mCamType, *mTransmissionTypeChecker,
                mCameraSwitchController
                    ? mCameraSwitchController->getCameraActor(CameraMode::REVERSE)
                    : nullptr,
                mCameraSwitchController
                    ? mCameraSwitchController->getCameraActor(CameraMode::CHATTERING)
                    : nullptr,
                mSettingsUnit, mVehicleSpeedHandlerHolder, *shiftLeverPositionNotifier,
                FacadeBase::mAutomaticEnableTimerHandler, FacadeBase::mAutomaticDisableTimerHandler,
                FacadeBase::mCameraModeContext, FacadeBase::mUserInputFlowDispatcher);

            mListenersStack.registerListener(*shiftLeverPositionNotifier, mHighSpeedTimer);
        }

        if (mAutomaticModeControllerUnit && mIsmDaemonListener) {
            if (mIgnitionAdapter) {
                mListenersStack.registerListener(*mIgnitionAdapter, *mAutomaticModeControllerUnit);
            }
            else if (mIgnitionAdapterSR22) {
                mListenersStack.registerListener(*mIgnitionAdapterSR22,
                                                 *mAutomaticModeControllerUnit);
            }

            mListenersStack.push(
                [this] {
                    this->mIsmDaemonListener->addTouchControlRoleListener(
                        *mAutomaticModeControllerUnit);
                },
                [this] {
                    this->mIsmDaemonListener->removeTouchControlRoleListener(
                        *mAutomaticModeControllerUnit);
                });

            mListenersStack.push(
                [this] {
                    this->mIsmDaemonListener->addCameraRoleListener(*mAutomaticModeControllerUnit);
                },
                [this] {
                    this->mIsmDaemonListener->removeCameraRoleListener(
                        *mAutomaticModeControllerUnit);
                });
        }
    }
}

void CarLineBase::createFFCViewAWDJudge()
{
    mAWDStatusHandler = std::make_shared<AWDStatusHandler>();
    mFFCViewAWDJudge = std::make_shared<FFCViewAWDStatusJudge>();
    mFFCViewAWD4LOListener = std::make_shared<FFCViewAWD4LOListener>(
        mCameraSwitchController->getCameraActor(CameraMode::FFC_VIEW));
}

void CarLineBase::createDTVFeatureProvider()
{
    mLaunchButtonStatusHandler = std::make_shared<CameraLaunchButtonStatusHandler>();
    mSynchronizer =
        std::make_shared<Synchronizer<CameraDisplayViewData>>(sDtvWaitingTime, "DtvController");
    mDTVFeatureProvider = std::make_shared<DTVFeatureProvider>(mCameraVehicleConfigReader);

    if (mDTVFeatureProvider->receiveParameter() == EDtvFeature::ENABLED &&
        mCamType == CamType::CT_SVC) {
        mDTVController = std::make_unique<DTVController>(
            mCameraSwitchController->getCameraActor(CameraMode::MANUAL), *mSynchronizer);
        mListenersStack.registerListener(*mLaunchButtonStatusHandler, *mDTVController);
        if (mCameraDisplayViewHandler) {
            mListenersStack.registerListener(*mCameraDisplayViewHandler, *mDTVController);
        }
        mListenersStack.registerListener(*mDTVController, *mCameraDisplayViewSubscription);
    }
}

void CarLineBase::subscribeToGridStatus()
{
    mGuidelinesLVDSHandler =
        std::make_shared<GuidelinesLVDSHandler>(mSettingsUnit.getSettingsHolderPtr());

    mListenersStack.push(
        [this] { mCarLineLvdsFacade->subscribeToDynamicGridSts(mDynamicGridStatusSubscription); },
        [this] {
            mCarLineLvdsFacade->unsubscribeFromDynamicGridSts(mDynamicGridStatusSubscription);
        });
    mListenersStack.push(
        [this] { mCarLineLvdsFacade->subscribeToStaticGridSts(mStaticGridStatusSubscription); },
        [this] {
            mCarLineLvdsFacade->unsubscribeFromStaticGridSts(mStaticGridStatusSubscription);
        });

    mListenersStack.push(
        [this] { mCarLineLvdsFacade->subscribeToDynamicGridSts(*mGuidelinesLVDSHandler); },
        [this] { mCarLineLvdsFacade->unsubscribeFromDynamicGridSts(*mGuidelinesLVDSHandler); });
    mListenersStack.push(
        [this] { mCarLineLvdsFacade->subscribeToStaticGridSts(*mGuidelinesLVDSHandler); },
        [this] { mCarLineLvdsFacade->unsubscribeFromStaticGridSts(*mGuidelinesLVDSHandler); });
}

void CarLineBase::registerVCpuListeners()
{
    std::list<std::reference_wrapper<ICpuComHandler>> cpuComClientListeners{mHatchStatusHandler};

    if (mTransmissionTypeChecker->isManualTransmission()) {
        cpuComClientListeners.push_back(mReverseGearHandler);
    }

    if (mShiftLeverPositionHandler) {
        cpuComClientListeners.push_back(*mShiftLeverPositionHandler);
    }
    if (mShiftLeverPositionHandlerSR22) {
        cpuComClientListeners.push_back(*mShiftLeverPositionHandlerSR22);
    }
    if (mIgnitionStatusHandler) {
        cpuComClientListeners.push_back(*mIgnitionStatusHandler);
    }
    if (mIgnitionStatusHandlerSR22) {
        cpuComClientListeners.push_back(*mIgnitionStatusHandlerSR22);
    }

    if (!mAnalogueCameraChecker.check(ECameraTarget::MainCam)) {
        if (mTHAStatusHandler) {
            cpuComClientListeners.push_back(*mTHAStatusHandler);
        }
        else if (mTRSCStatusHandler) {
            cpuComClientListeners.push_back(*mTRSCStatusHandler);
        }

        if (mTrailerDisplayViewHandler) {
            cpuComClientListeners.push_back(*mTrailerDisplayViewHandler);
        }
        if (mCameraDisplayViewHandler) {
            cpuComClientListeners.push_back(*mCameraDisplayViewHandler);
        }
        if (mAirSuspensionStatusHandler) {
            cpuComClientListeners.push_back(*mAirSuspensionStatusHandler);
        }
        if (mWallAlertParser) {
            cpuComClientListeners.push_back(*mWallAlertParser);
        }
        if (mAWDStatusHandler) {
            cpuComClientListeners.push_back(*mAWDStatusHandler);
        }

        if (mSteeringAngleHandler) {
            cpuComClientListeners.push_back(*mSteeringAngleHandler);
        }
        if (mLaunchButtonStatusHandler) {
            cpuComClientListeners.push_back(*mLaunchButtonStatusHandler);
        }
        if (mGearEngagedStatusHandler) {
            cpuComClientListeners.push_back(*mGearEngagedStatusHandler);
        }
    }

    mListenersStack.registerVCpuListeners(mCpuComClient, std::move(cpuComClientListeners));
}

void CarLineBase::registerListeners()
{
    if (mTRSCStatusHandler) {
        mListenersStack.registerListener(*mTRSCStatusHandler, mTRSCStatusSubscription);

        if (mTRSCTrailerReverseAssistStatusAdapter) {
            mListenersStack.registerListener(*mTRSCStatusHandler,
                                             *mTRSCTrailerReverseAssistStatusAdapter);
        }

        if (mTRSCZoomTrailerReverseAssistStatusAdapter) {
            mListenersStack.registerListener(*mTRSCStatusHandler,
                                             *mTRSCZoomTrailerReverseAssistStatusAdapter);
        }
    }

    if (!mTransmissionTypeChecker->isManualTransmission() && mShiftLeverPositionHandlerSR22) {
        mListenersStack.registerListener(*mShiftLeverPositionHandlerSR22,
                                         *mShiftLeverPositionConverter);
        mListenersStack.registerListener(*mShiftLeverPositionConverter,
                                         mShiftLeverPositionSubscription);
        mListenersStack.registerListener(*mShiftLeverPositionConverter,
                                         *FacadeBase::mCameraModeContext);
    }

    if (mShiftLeverPositionHandler) {
        mListenersStack.registerListener(*mShiftLeverPositionHandler,
                                         *FacadeBase::mCameraModeContext);
    }

    if (mTHAStatusHandler && mTHATrailerReverseAssistStatusAdapter) {
        mListenersStack.registerListener(*mTHAStatusHandler, mTHAStatusSubscription);
        mListenersStack.registerListener(*mTHAStatusHandler,
                                         *mTHATrailerReverseAssistStatusAdapter);

        if (FacadeBase::mCamType == CamType::CT_TRSC_RVCM ||
            FacadeBase::mCamType == CamType::CT_CVADAS) {
            mListenersStack.registerListener(*mTHAStatusHandler,
                                             *mTHAZoomTrailerReverseAssistStatusAdapter);
        }
    }

    if (mGearEngagedStatusHandler) {
        mListenersStack.registerListener(*mGearEngagedStatusHandler,
                                         mGearEngagedStatusSubscription);
    }

    if (mCameraDisplayModeHandler) {
        mListenersStack.push(
            [&] {
                mInternalCameraEventSubscription.addCameraEventListener(*mCameraDisplayModeHandler);
            },
            [&] {
                mInternalCameraEventSubscription.removeCameraEventListener(
                    *mCameraDisplayModeHandler);
            });
    }

    if (mCameraDisplayModeHandlerSR22) {
        mListenersStack.push(
            [&] {
                mInternalCameraEventSubscription.addCameraEventListener(
                    *mCameraDisplayModeHandlerSR22);
            },
            [&] {
                mInternalCameraEventSubscription.removeCameraEventListener(
                    *mCameraDisplayModeHandlerSR22);
            });
    }

    mListenersStack.push(
        [&] { mCameraImageShownEvent.addCameraEventListener(mHighSpeedTimer); },
        [&] { mCameraImageShownEvent.removeCameraEventListener(mHighSpeedTimer); });

    if (mCameraImageShownFilter) {
        mListenersStack.push(
            [&] { mCameraImageShownEvent.addCameraEventListener(*mCameraImageShownFilter); },
            [&] { mCameraImageShownEvent.removeCameraEventListener(*mCameraImageShownFilter); });
    }

    if (mIgnitionAdapterSR22) {
        mListenersStack.registerListener(*mIgnitionAdapterSR22, mIgnitionCameraActorAdapter);
        mListenersStack.registerListener(*mIgnitionStatusHandlerSR22, *mIgnitionAdapterSR22);
    }
    if (mIgnitionAdapterSR22 && mNormalIgnitionAdapterSR22) {
        mListenersStack.registerListener(*mIgnitionStatusHandlerSR22, *mNormalIgnitionAdapterSR22);
        mListenersStack.registerListener(*mNormalIgnitionAdapterSR22, mCameraSystemHandler);
    }

    if (mCameraOptionsController && mNormalIgnitionAdapterSR22) {
        mListenersStack.registerListener(*mNormalIgnitionAdapterSR22, *mCameraOptionsController);
    }

    if (mCameraOptionsController && mNormalIgnitionAdapter) {
        mListenersStack.registerListener(*mNormalIgnitionAdapter, *mCameraOptionsController);
    }

    if (mVcpuEventHandler && mIsmDaemonListener) {
        mListenersStack.registerListener(*mIgnitionAdapter, *mVcpuEventHandler);

        mListenersStack.push(
            [this] { this->mIsmDaemonListener->addTouchControlRoleListener(*mVcpuEventHandler); },
            [this] {
                this->mIsmDaemonListener->removeTouchControlRoleListener(*mVcpuEventHandler);
            });

        mListenersStack.push(
            [this] { this->mIsmDaemonListener->addCameraRoleListener(*mVcpuEventHandler); },
            [this] { this->mIsmDaemonListener->removeCameraRoleListener(*mVcpuEventHandler); });
    }

    if (mVcpuEventHandler && mShiftLeverPositionHandler) {
        mListenersStack.registerListener(*mShiftLeverPositionHandler, *mVcpuEventHandler);
        mVehicleSpeedHandlerHolder.registerListener(*mVcpuEventHandler);
    }

    if (mNormalIgnitionAdapter) {
        mListenersStack.registerListener(*mIgnitionStatusHandler, *mNormalIgnitionAdapter);
        mListenersStack.registerListener(*mNormalIgnitionAdapter, mCameraSystemHandler);
    }

    mVehicleSpeedHandlerHolder.registerListener(mHighSpeedTimer);

    if (mIgnitionAdapter) {
        mListenersStack.registerListener(*mIgnitionAdapter, mIgnitionCameraActorAdapter);
        mListenersStack.registerListener(*mIgnitionStatusHandler, *mIgnitionAdapter);
    }

    if (mFFCViewAWDJudge) {
        if (mCamType == CamType::CT_SVC || mCamType == CamType::CT_TRSC_CVPM) {
            mListenersStack.registerListener(*mAWDStatusHandler, *mFFCViewAWDJudge);

            if (mCameraDisplayViewHandler && mManualModeController && mSpeedChecker &&
                mIsmDaemonListener) {
                mListenersStack.registerListener(*mCameraDisplayViewHandler, *mFFCViewAWDJudge);
            }
        }

        if (mAutomaticModeControllerUnit) {
            mListenersStack.registerListener(*mFFCViewAWDJudge, *mAutomaticModeControllerUnit);
        }

        if (mFFCViewAWD4LOListener) {
            mListenersStack.registerListener(*mFFCViewAWDJudge, *mFFCViewAWD4LOListener);
        }

        mListenersStack.registerListener(*mFFCViewAWDJudge, mHighSpeedTimer);

        mListenersStack.push(
            [&] { mInternalCameraEventSubscription.addCameraEventListener(*mFFCViewAWDJudge); },
            [&] { mInternalCameraEventSubscription.removeCameraEventListener(*mFFCViewAWDJudge); });
    }

    if (mServiceMoreCamsButtonHandler) {
        mListenersStack.push(
            [&] { mCameraImageShownEvent.addCameraEventListener(*mServiceMoreCamsButtonHandler); },
            [&] {
                mCameraImageShownEvent.removeCameraEventListener(*mServiceMoreCamsButtonHandler);
            });
    }

    if (mManualModeController) {
        if (mShiftLeverPositionHandlerSR22 && mShiftLeverPositionConverter) {
            mListenersStack.registerListener(*mShiftLeverPositionConverter, *mManualModeController);
        }
        else if (mShiftLeverPositionHandler) {
            mListenersStack.registerListener(*mShiftLeverPositionHandler, *mManualModeController);
        }
        mListenersStack.registerListener(mHighSpeedTimer, *mManualModeController);
    }

    if (mShiftLeverPositionHandler) {
        mListenersStack.registerListener(*mShiftLeverPositionHandler,
                                         mShiftLeverPositionSubscription);
    }

    if (mCamType == CamType::CT_SVC || mCamType == CamType::CT_TRSC_CVPM) {
        mVehicleSpeedHandlerHolder.registerListener(mTrgLockOutPopUpSubscription);
        if (mCameraDisplayViewHandler) {
            mListenersStack.registerListener(*mCameraDisplayViewHandler,
                                             mTrgLockOutPopUpSubscription);
        }
    }
}

void CarLineBase::createAirSuspensionValidity()
{
    mAirSuspensionStatusHandler = std::make_shared<AirSuspensionStatusHandler>();
}

void CarLineBase::createCameraOptionsController()
{
    mCameraOptionsController = std::make_shared<DispatchedCameraOptionsController>(
        mCameraSwitchController, mConfigProvider.getProvider<OptionCamTypeProvider>(),
        *mCameraOptionsStatusSubscription, mCameraModeContext, mCameraModeContext,
        mCameraModeContext, mCameraModeContext, mUserInputFlowDispatcher);

    if (mCameraOptionsController && mCameraOptionsStatusSubscription) {
        mCameraOptionsManager = new CameraOptionsManager(
            *mCameraOptionsStatusSubscription,
            FacadeBase::mConfigProvider.getProvider<OptionCamTypeProvider>(),
            mCameraServiceActivator, mCameraOptionsController);
    }
}

void CarLineBase::createWallAlert()
{
    mWallAlertParser =
        std::make_shared<CpuComHandlerSubscription>(WALL_ALERT_REQUEST, WALL_ALERT_NOTIFICATION);
}

void CarLineBase::createCameraConfiguration()
{
    switch (mCarlineType) {
    case CarlineType::CL_DT25:
        createDT25CameraConfiguration();
        break;
    case CarlineType::CL_DT:
        createDTCameraConfiguration();
        break;
    case CarlineType::CL_D2:
    case CarlineType::CL_DF:
    case CarlineType::CL_DJ:
    case CarlineType::CL_DP:
    case CarlineType::CL_DD:
        createHDCCCameraConfiguration();
        break;
    case CarlineType::CL_WL:
        createWLCameraConfiguration();
        break;
    case CarlineType::CL_DS:
        createDSCameraConfiguration();
        break;
    default:
        break;
    }
}

void CarLineBase::createTrailerCameraConfiguration()
{
    if (mCamType == CamType::CT_SVC || mCamType == CamType::CT_TRSC_CVPM ||
        mConfigProvider.getProvider<OptionCamTypeProvider>().isOptionCamTypeSupported(
            EOptionCamType::OC_TRAILER)) {
        auto trailerSettingsFacade = std::make_unique<TrailerSettingsFacade>(
            mSubscriptionDispatcher, mCpuComClient, mCpuComClient);

        mTrailerSettingsFacade = std::move(trailerSettingsFacade);
        mCameraOptionsManager->setTrailerSettingManager(
            mTrailerSettingsFacade->getITrailerSettingsManager());

        createTrailerViewSynchronizer();
        createServiceMoreCamsStsSubscription();
        createOptionalCameraButtonPressSubscription();

        mServiceMoreCamsButtonHandler = std::make_unique<ServiceMoreCamsButtonHandler>(
            *mCameraDisplayModeNotifier, mConfigProvider.getProvider<OptionCamTypeProvider>());
        createCameraIconManagerForSvcFfc();
    }
}

void CarLineBase::createCameraImageShownFilter()
{
    mCameraImageShownFilter = std::make_shared<CameraImageShownFilter>(
        mConfigProvider.getProvider<CameraTypeProvider>(),
        mConfigProvider.getProvider<OptionCamTypeProvider>(),
        std::initializer_list<CamType>{CamType::CT_SVC},
        std::initializer_list<EOptionCamType>{EOptionCamType::OC_TRAILER});
}

void CarLineBase::createCameraDisplayModeHandler()
{
    mTGWDisplayStatusProvider = std::make_shared<TGWDisplayStatusProvider>(
        mCamType, mConfigProvider.getProvider<OptionCamTypeProvider>().getOrderedOptionCameras());

    if (mTGWDisplayStatusProvider && mCameraDisplayModeNotifier) {
        switch (mCarlineType) {
        case CarlineType::CL_D2:
        case CarlineType::CL_DF:
        case CarlineType::CL_DJ:
        case CarlineType::CL_DP:
        case CarlineType::CL_DD:
        case CarlineType::CL_DT:
            mCameraDisplayModeHandlerSR22 = std::make_shared<SR22CameraDisplayModeHandler>(
                mCamType, *mCameraDisplayModeNotifier, *mTGWDisplayStatusProvider,
                mCameraSwitchController);

            if (mEMFacade) {
                mEMFacade->subsribeOnEM(*mCameraDisplayModeHandlerSR22);
            }
            break;
        case CarlineType::CL_DT25:
        case CarlineType::CL_WL:
        case CarlineType::CL_DS:
            mCameraDisplayModeHandler = std::make_shared<CameraDisplayModeHandler>(
                mCamType, *mCameraDisplayModeNotifier, *mTGWDisplayStatusProvider);

            if (mEMFacade) {
                mEMFacade->subsribeOnEM(*mCameraDisplayModeHandler);
            }

            break;
        default:
            break;
        }
    }
}

void CarLineBase::createDisplayModeNotifier()
{
    mCameraDisplayModeNotifier =
        std::make_shared<CameraDisplayModeNotifier>(mCpuComClient, mTrgLockOutPopUpSubscription);
}

void CarLineBase::createVcpuEventHandler()
{
    if (mCamType == CamType::CT_DRVC || mCamType == CamType::CT_TRSC_RVCM) {
        if (mSpeedChecker && mDelayChecker) {
            mVcpuEventHandler = std::make_unique<DispatchedVcpuAutomaticEventHandler>(
                mCamType, mCameraSwitchController->getCameraActor(CameraMode::REVERSE),
                mCameraSwitchController->getCameraActor(CameraMode::CHATTERING), mSettingsUnit,
                AutomaticModeConfig::getStartDelay(FacadeBase::mCarlineType, mCamType,
                                                   *mTransmissionTypeChecker),
                AutomaticModeConfig::getStopDelay(), *mSpeedChecker, *mDelayChecker,
                FacadeBase::mAutomaticEnableTimerHandler, FacadeBase::mAutomaticDisableTimerHandler,
                FacadeBase::mCameraModeContext, FacadeBase::mUserInputFlowDispatcher);
        }
    }
}

void CarLineBase::createTrailerReverseAssistStatusAdapter()
{
    switch (mCarlineType) {
    case CarlineType::CL_D2:
    case CarlineType::CL_DF:
    case CarlineType::CL_DJ:
    case CarlineType::CL_DP:
    case CarlineType::CL_DD:
    case CarlineType::CL_DT:
        mTRSCTrailerReverseAssistStatusAdapter =
            std::make_shared<TrailerReverseAssistStatusAdapter<ETRSCStatus>>(
                std::initializer_list<ETRSCStatus>{ETRSCStatus::STANDBY, ETRSCStatus::PREACTIVE,
                                                   ETRSCStatus::ACTIVE, ETRSCStatus::SNA},
                std::initializer_list<ETRSCStatus>{ETRSCStatus::CALIBRATING,
                                                   ETRSCStatus::NOT_RECEIVED});
        break;

    case CarlineType::CL_DT25:
        mTHATrailerReverseAssistStatusAdapter =
            std::make_shared<TrailerReverseAssistStatusAdapter<ETHAStatus>>(
                std::initializer_list<ETHAStatus>{ETHAStatus::IDLE, ETHAStatus::SNA},
                std::initializer_list<ETHAStatus>{ETHAStatus::INITIAL, ETHAStatus::ENABLED,
                                                  ETHAStatus::ENGAGED, ETHAStatus::COMPLETE,
                                                  ETHAStatus::FAULTED});
        break;
    default:
        break;
    }
}

void CarLineBase::createZoomTrailerReverseAssistStatusAdapter()
{
    switch (mCarlineType) {
    case CarlineType::CL_DT:
        mTRSCZoomTrailerReverseAssistStatusAdapter =
            std::make_shared<TrailerReverseAssistStatusAdapter<ETRSCStatus>>(
                std::initializer_list<ETRSCStatus>{ETRSCStatus::ACTIVE},
                std::initializer_list<ETRSCStatus>{ETRSCStatus::STANDBY, ETRSCStatus::PREACTIVE,
                                                   ETRSCStatus::CALIBRATING, ETRSCStatus::SNA,
                                                   ETRSCStatus::NOT_RECEIVED});
        break;
    case CarlineType::CL_DT25:
        mTHAZoomTrailerReverseAssistStatusAdapter =
            std::make_shared<TrailerReverseAssistStatusAdapter<ETHAStatus>>(
                std::initializer_list<ETHAStatus>{ETHAStatus::ENABLED, ETHAStatus::ENGAGED},
                std::initializer_list<ETHAStatus>{ETHAStatus::IDLE, ETHAStatus::SNA,
                                                  ETHAStatus::INITIAL, ETHAStatus::COMPLETE,
                                                  ETHAStatus::FAULTED});
        break;
    default:
        break;
    }
}

void CarLineBase::createTHAStatusHandler()
{
    mTHAStatusHandler = std::make_shared<THAStatusHandler>();
}

void CarLineBase::createGearEngagedStatusHandler()
{
    mGearEngagedStatusHandler = std::make_shared<GearEngagedForDisplayStatusHandler>();
}

// private methods

void CarLineBase::createHDCCCameraConfiguration()
{
    switch (mCamType) {
    case CamType::CT_DRVC:
        mZoomUnit.subsribeOnSteeringAngle(*mSteeringAngleHandler);
        createManualView();
        activateLVDSShedulerController();
        createCameraIconManagerForAnalogAndDrvc();
        break;
    case CamType::CT_TRSC_RVCM:
        createDisplayViewClasses();
        createRVCMSynchronizer();
        createMoreCamsButtonHandler();
        createManualViewSmart();
        activateLVDSShedulerController();
        createCameraIconManagerForAnalogAndDrvc();
        break;
    case CamType::CT_ARVC:
    case CamType::CT_CHMSL:
        createManualView();
        createCameraIconManagerForAnalogAndDrvc();
        break;
    case CamType::CT_SVC:
    case CamType::CT_TRSC_CVPM:
        createMoreCamsButtonHandler();
        createDisplayViewClasses();
        if (mCamType == CamType::CT_SVC) {
            createCameraViewSynchronizer();
        }
        else {
            createCVPMSynchronizer();
        }
        createManualViewSmart();
        createTouchEvents();

        break;
    default:
        break;
    }
}

void CarLineBase::createDTCameraConfiguration()
{
    switch (mCamType) {
    case CamType::CT_DRVC:
        mZoomUnit.subsribeOnSteeringAngle(*mSteeringAngleHandler);
        createManualView();
        createCameraIconManagerForAnalogAndDrvc();
        activateLVDSShedulerController();
        break;
    case CamType::CT_TRSC_RVCM:
        mZoomUnit.subscribeOnShiftLeverPositionStatus(*mShiftLeverPositionConverter);
        mZoomUnit.subscribeOnTrailerReverseAssistStatusStatus(
            *mTRSCZoomTrailerReverseAssistStatusAdapter);
        createDisplayViewClasses();
        createRVCMSynchronizer();
        createMoreCamsButtonHandler();
        createManualViewSmart();
        createCameraIconManagerForAnalogAndDrvc();
        activateLVDSShedulerController();
        break;
    case CamType::CT_TRSC_CVPM:
        createDisplayViewClasses();
        createCVPMSynchronizer();
        createMoreCamsButtonHandler();
        createManualViewSmart();
        createTouchEvents();
        break;
    case CamType::CT_SVC:
        createDisplayViewClasses();
        createMoreCamsButtonHandler();
        createCameraViewSynchronizer();
        createManualViewSmart();
        createTouchEvents();
        break;
    default:
        break;
    }
}

void CarLineBase::createDT25CameraConfiguration()
{
    switch (mCamType) {
    case CamType::CT_DRVC:
        createDisplayViewClasses();
        createCameraIconManagerForAnalogAndDrvc();
        createManualView();
        activateLVDSShedulerController();
        break;
    case CamType::CT_TRSC_RVCM:
        mZoomUnit.subscribeOnShiftLeverPositionStatus(*mShiftLeverPositionHandler);
        mZoomUnit.subscribeOnTrailerReverseAssistStatusStatus(
            *mTHAZoomTrailerReverseAssistStatusAdapter);
        createDisplayViewClasses();
        createRVCMSynchronizer();
        createCameraIconManagerForAnalogAndDrvc();
        createManualView();
        activateLVDSShedulerController();
        break;
    case CamType::CT_CVADAS:
        createDisplayViewClasses();
        createCameraIconManagerForAnalogAndDrvc();
        createCameraViewSynchronizer();
        createManualViewSmart();
        createTouchEvents();
        break;
    default:
        break;
    }
}

void CarLineBase::createWLCameraConfiguration()
{
    switch (mCamType) {
    case CamType::CT_DRVC:
        createCameraIconManagerForAnalogAndDrvc();
        createManualView();
        activateLVDSShedulerController();
        break;
    case CamType::CT_FFC:
    case CamType::CT_SVC:
        createDisplayViewClasses();
        createManualViewSmart();
        createCameraIconManagerForSvcFfc();
        createVehicleConfigMismatchDetector();
        createCameraViewSynchronizer();
        createTouchEvents();
        break;
    default:
        break;
    }
}

void CarLineBase::createDSCameraConfiguration()
{
    switch (mCamType) {
    case CamType::CT_ARVC:
        createCameraIconManagerForAnalogAndDrvc();
        createManualView();
        break;
    default:
        break;
    }
}

void CarLineBase::createVehicleConfigMismatchDetector()
{
    mVehicleConfigurationMismatch = std::make_shared<VehicleConfigurationMismatch>(
        mDisplayInfoProvider, mRadioDisplayTypeProvider.receiveParameter());
    mVehicleConfigMismatchDetector = std::make_unique<VehicleConfigMismatchDetector>(
        mDTCNotificationController, mDtcCodeProvider, mVehicleConfigurationMismatch);

    if (mVehicleConfigMismatchDetector != nullptr) {
        mVehicleConfigMismatchDetector->detectVehicleConfigurationMismatch();
    }
}

void CarLineBase::createMoreCamsButtonHandler()
{
    if (mCameraDisplayModeNotifier) {
        mMoreCamsButtonHandler =
            std::make_shared<MoreCamsButtonHandler>(*mCameraDisplayModeNotifier);
    }
}

void CarLineBase::createDisplayViewClasses()
{
    mCameraDisplayViewHandler = std::make_shared<CameraDisplayViewHandler>();

    mCameraDisplayViewSubscription =
        std::make_shared<CameraDisplayViewSubscription>(mSubscriptionDispatcher);
}

void CarLineBase::createIgnitionCameraSystemAdapter()
{
    switch (mCarlineType) {
    case CarlineType::CL_D2:
    case CarlineType::CL_DF:
    case CarlineType::CL_DJ:
    case CarlineType::CL_DP:
    case CarlineType::CL_DD:
        if (mCamType != CamType::CT_NOCAM) {
            mIgnitionStatusHandlerSR22 = std::make_shared<IgnitionStatusHandler<EIgnitionSR22>>();
            mIgnitionAdapterSR22 =
                std::make_shared<IgnitionAdapter<EIgnitionSR22, EIgnitionSR22::RUN>>();

            mNormalIgnitionAdapterSR22 = std::make_unique<NormalIgnitionAdapter<EIgnitionSR22>>(
                std::initializer_list<EIgnitionSR22>{EIgnitionSR22::RUN},
                std::initializer_list<EIgnitionSR22>{EIgnitionSR22::OFF_ACC, EIgnitionSR22::SNA,
                                                     EIgnitionSR22::START, EIgnitionSR22::IGN_LK});
        }

        break;
    case CarlineType::CL_DT:
        if (mCamType != CamType::CT_NOCAM) {
            mIgnitionStatusHandlerSR22 = std::make_shared<IgnitionStatusHandler<EIgnitionSR22>>();
            mIgnitionAdapterSR22 =
                std::make_shared<IgnitionAdapter<EIgnitionSR22, EIgnitionSR22::RUN>>();
        }
        if (mCamType == CamType::CT_DRVC) {
            mNormalIgnitionAdapterSR22.reset(new NormalIgnitionAdapter<EIgnitionSR22>{
                {EIgnitionSR22::RUN, EIgnitionSR22::START},
                {EIgnitionSR22::OFF_ACC, EIgnitionSR22::SNA}});
        }
        else if (mCamType == CamType::CT_SVC || mCamType == CamType::CT_TRSC_CVPM ||
                 mCamType == CamType::CT_TRSC_RVCM) {
            mNormalIgnitionAdapterSR22.reset(new NormalIgnitionAdapter<EIgnitionSR22>{
                {EIgnitionSR22::RUN}, {EIgnitionSR22::OFF_ACC, EIgnitionSR22::SNA}});
        }
        break;
    case CarlineType::CL_DS:
        if (mCamType != CamType::CT_NOCAM) {
            mIgnitionStatusHandlerSR22 = std::make_shared<IgnitionStatusHandler<EIgnitionSR22>>();
            mIgnitionAdapterSR22 =
                std::make_shared<IgnitionAdapter<EIgnitionSR22, EIgnitionSR22::RUN>>();

            mNormalIgnitionAdapterSR22.reset(new NormalIgnitionAdapter<EIgnitionSR22>{
                {EIgnitionSR22::RUN, EIgnitionSR22::START},
                {EIgnitionSR22::OFF_ACC, EIgnitionSR22::SNA}});
        }
        break;
    case CarlineType::CL_RU:
        if (mCamType != CamType::CT_NOCAM) {
            mIgnitionStatusHandlerSR22 = std::make_shared<IgnitionStatusHandler<EIgnitionSR22>>();
            mIgnitionAdapterSR22 =
                std::make_shared<IgnitionAdapter<EIgnitionSR22, EIgnitionSR22::RUN>>();

            mNormalIgnitionAdapterSR22.reset(new NormalIgnitionAdapter<EIgnitionSR22>{
                {EIgnitionSR22::RUN}, {EIgnitionSR22::OFF_ACC, EIgnitionSR22::SNA}});
        }
        break;
    case CarlineType::CL_DT25:
        if (mCamType != CamType::CT_NOCAM) {
            mIgnitionStatusHandler = std::make_shared<IgnitionStatusHandler<EIgnition>>();
            mIgnitionAdapter = std::make_shared<IgnitionAdapter<EIgnition, EIgnition::RUN>>();
        }

        if (mCamType == CamType::CT_DRVC || mCamType == CamType::CT_TRSC_RVCM ||
            mCamType == CamType::CT_CVADAS) {
            mNormalIgnitionAdapter.reset(new NormalIgnitionAdapter<EIgnition>{
                {EIgnition::START, EIgnition::RUN}, {EIgnition::IGN_LK, EIgnition::SNA}});
        }

        break;
    case CarlineType::CL_WL:

        if (mCamType != CamType::CT_NOCAM) {
            mIgnitionStatusHandler = std::make_shared<IgnitionStatusHandler<EIgnition>>();
            mIgnitionAdapter = std::make_shared<IgnitionAdapter<EIgnition, EIgnition::RUN>>();
        }
        if (mCamType == CamType::CT_DRVC) {
            mNormalIgnitionAdapter.reset(new NormalIgnitionAdapter<EIgnition>{
                {EIgnition::START, EIgnition::RUN}, {EIgnition::IGN_LK, EIgnition::SNA}});
        }
        if (mCamType == CamType::CT_FFC || mCamType == CamType::CT_SVC) {
            mNormalIgnitionAdapter.reset(new NormalIgnitionAdapter<EIgnition>{
                {EIgnition::RUN}, {EIgnition::IGN_LK, EIgnition::SNA}});
        }
        break;
    default:
        break;
    }
}

void CarLineBase::createManualView()
{
    if (mCameraSwitchController) {
        mManualModeController.reset(
            new ManualModeController{mCameraSwitchController->getCameraActor(CameraMode::MANUAL),
                                     mCameraSwitchController->getCameraActor(CameraMode::SHIFT)});
        mManualView = std::make_unique<ManualView>(
            mManualModeController, mCameraSwitchController, mCameraStatusSubscription,
            FacadeBase::mAutomaticEnableTimerHandler, mCameraModeContext, mCameraModeContext,
            mCameraModeContext, mCameraModeContext);
    }
}

void CarLineBase::createManualViewSmart()
{
    std::shared_ptr<ICameraActor> manualActor;
    if (mCameraSwitchController) {
        manualActor = FacadeBase::mCameraSwitchController->getCameraActor(CameraMode::MANUAL);
    }

    ManualModeControllerSmart* smartManualController = new ManualModeControllerSmart(
        manualActor, mCameraSwitchController->getCameraActor(CameraMode::SHIFT));
    mManualModeController.reset(smartManualController);

    mManualView = std::make_unique<ManualViewSmart>(
        mCameraDisplayViewSynchronizer, mManualModeController, mCameraSwitchController,
        mCameraStatusSubscription, FacadeBase::mAutomaticEnableTimerHandler, mCameraModeContext,
        mCameraModeContext, mCameraModeContext, mCameraModeContext);

    if (mCameraDisplayViewHandler) {
        if (smartManualController) {
            mListenersStack.registerListener(*mCameraDisplayViewHandler, *smartManualController);
        }

        if (mMoreCamsButtonHandler) {
            mListenersStack.registerListener(*mCameraDisplayViewHandler, *mMoreCamsButtonHandler);
        }
    }
}

void CarLineBase::createCameraIconManagerForAnalogAndDrvc()
{
    auto cameraIconHandler = std::make_unique<CameraIconHandler>();
    auto cameraIconManager = new CameraIconManager{mSubscriptionDispatcher};

    if (cameraIconHandler && cameraIconManager) {
        if (mIgnitionAdapter) {
            mListenersStack.registerListener(*mIgnitionAdapter, *cameraIconHandler);
        }
        else if (mIgnitionAdapterSR22) {
            mListenersStack.registerListener(*mIgnitionAdapterSR22, *cameraIconHandler);
        }

        mCameraIconHandler = std::move(cameraIconHandler);
        mListenersStack.registerListener((*mCameraIconHandler), *cameraIconManager);
        mCameraIconManager = cameraIconManager;
    }
}

void CarLineBase::createCameraIconManagerForSvcFfc()
{
    auto cameraIconHandler = std::make_unique<CameraIconHandlerSmart>();
    auto cameraIconManager = new CameraIconManager{mSubscriptionDispatcher};

    if (cameraIconHandler && cameraIconManager) {
        if (mIgnitionAdapter) {
            mListenersStack.registerListener(*mIgnitionAdapter, *cameraIconHandler);
        }
        else if (mIgnitionAdapterSR22) {
            mListenersStack.registerListener(*mIgnitionAdapterSR22, *cameraIconHandler);
        }

        mVehicleSpeedHandlerHolder.registerListener(*cameraIconHandler);
        mCameraIconHandler = std::move(cameraIconHandler);
        mListenersStack.registerListener((*mCameraIconHandler), *cameraIconManager);
        mCameraIconManager = cameraIconManager;
    }
}

void CarLineBase::createCameraViewSynchronizer()
{
    if (mCameraDisplayModeNotifier) {
        auto cameraDisplayStatusSynchronizer =
            new CameraDisplayStatusSynchronizer(*mCameraDisplayModeNotifier, mDispatcherFactory);
        mCameraDisplayStatusSynchronizer.reset(cameraDisplayStatusSynchronizer);

        CameraDisplayViewSynchronizer* cameraDisplayViewSynchronizer =
            new CameraDisplayViewSynchronizer(mCameraDisplayStatusSynchronizer);
        mCameraDisplayViewSynchronizer.reset(cameraDisplayViewSynchronizer);

        mListenersStack.registerListener(*mCameraDisplayViewHandler,
                                         *cameraDisplayStatusSynchronizer);
        mListenersStack.push(
            [&] {
                mInternalCameraEventSubscription.addCameraEventListener(
                    *cameraDisplayStatusSynchronizer);
            },
            [&] {
                mInternalCameraEventSubscription.removeCameraEventListener(
                    *cameraDisplayStatusSynchronizer);
            });

        if (mCameraDisplayViewHandler) {
            mListenersStack.registerListener(*mCameraDisplayViewHandler,
                                             *cameraDisplayStatusSynchronizer);
            if (mCameraDisplayViewSubscription) {
                mListenersStack.registerListener(*mCameraDisplayViewHandler,
                                                 *mCameraDisplayViewSubscription);
            }
        }
        if (mCameraDisplayViewSubscription && cameraDisplayViewSynchronizer) {
            mListenersStack.registerListener(*cameraDisplayViewSynchronizer,
                                             *mCameraDisplayViewSubscription);
        }
        if (mCameraDisplayViewHandler && mMoreCamsButtonHandler)
            mListenersStack.registerListener(*mCameraDisplayViewHandler, *mMoreCamsButtonHandler);
    }
}

void CarLineBase::createCVPMSynchronizer()
{
    if (mCameraDisplayModeNotifier) {
        auto cameraDisplayStatusSynchronizer = std::make_shared<CVPMDisplayStatusSynchronizer>(
            *mCameraDisplayModeNotifier, mDispatcherFactory);
        mCameraDisplayStatusSynchronizer = cameraDisplayStatusSynchronizer;

        auto cameraDisplayViewSynchronizer =
            std::make_shared<CameraDisplayViewSynchronizer>(cameraDisplayStatusSynchronizer);
        mCameraDisplayViewSynchronizer = cameraDisplayViewSynchronizer;

        if (mCameraDisplayViewHandler) {
            mListenersStack.registerListener(*mCameraDisplayViewHandler,
                                             *cameraDisplayStatusSynchronizer);
        }

        mListenersStack.push(
            [&] {
                mInternalCameraEventSubscription.addCameraEventListener(
                    *cameraDisplayStatusSynchronizer);
            },
            [&] {
                mInternalCameraEventSubscription.removeCameraEventListener(
                    *cameraDisplayStatusSynchronizer);
            });

        if (mCameraDisplayViewHandler) {
            mListenersStack.registerListener(*mCameraDisplayViewHandler,
                                             *cameraDisplayStatusSynchronizer);
            if (mCameraDisplayViewSubscription) {
                mListenersStack.registerListener(*mCameraDisplayViewHandler,
                                                 *mCameraDisplayViewSubscription);
            }
        }
        if (mCameraDisplayViewSubscription && cameraDisplayViewSynchronizer) {
            mListenersStack.registerListener(*cameraDisplayViewSynchronizer,
                                             *mCameraDisplayViewSubscription);
        }

        if (mTRSCStatusHandler && cameraDisplayStatusSynchronizer) {
            mListenersStack.registerListener(*mTRSCStatusHandler, *cameraDisplayStatusSynchronizer);
        }
    }
}

void CarLineBase::createRVCMSynchronizer()
{
    if (mCameraDisplayModeNotifier) {
        RVCMDisplayStatusCondition* displayStatusCondition =
            new RVCMDisplayStatusCondition(*mCameraDisplayModeNotifier);

        mCameraDisplayStatusCondition.reset(displayStatusCondition);

        auto cameraDisplayViewSynchronizer =
            std::make_shared<RVCMDisplayViewSynchronizer>(mCameraDisplayStatusCondition);

        mCameraDisplayViewSynchronizer = cameraDisplayViewSynchronizer;

        if (mCameraDisplayViewSubscription) {
            mListenersStack.registerListener(*cameraDisplayViewSynchronizer,
                                             *mCameraDisplayViewSubscription);
        }

        if (displayStatusCondition) {
            if (mTHATrailerReverseAssistStatusAdapter)
                mListenersStack.registerListener(*mTHATrailerReverseAssistStatusAdapter,
                                                 *displayStatusCondition);
            else if (mTRSCTrailerReverseAssistStatusAdapter) {
                mListenersStack.registerListener(*mTRSCTrailerReverseAssistStatusAdapter,
                                                 *displayStatusCondition);
            }

            mListenersStack.push(
                [this, displayStatusCondition] {
                    mCarLineLvdsFacade->subscribeToZoomViewResp(*displayStatusCondition);
                },
                [this, displayStatusCondition] {
                    mCarLineLvdsFacade->unsubscribeFromZoomViewResp(*displayStatusCondition);
                });
        }
    }
}

void CarLineBase::createTrailerViewSynchronizer()
{
    if (mCameraDisplayModeNotifier) {
        mTrailerDisplayViewHandler = std::make_unique<TrailerDisplayViewHandler>();

        auto trailerDisplayStatusSynchronizer = std::make_shared<TrailerDisplayStatusSynchronizer>(
            *mCameraDisplayModeNotifier, mDispatcherFactory, mCameraSwitchController);

        mTrailerDisplayViewSynchronizer =
            std::make_shared<TrailerDisplayViewSynchronizer>(trailerDisplayStatusSynchronizer);

        mTrailerDisplayViewSubscription =
            std::make_shared<TrailerDisplayViewSubscription>(mSubscriptionDispatcher);

        mCameraOptionsManager->setTrailerViewSubscription(mTrailerDisplayViewSubscription);
        if (mCameraOptionsController)
            mCameraOptionsController->setViewSynchronizer(mTrailerDisplayViewSynchronizer);

        mListenersStack.registerListener(*mTrailerDisplayViewSynchronizer,
                                         *mTrailerDisplayViewSubscription);

        mListenersStack.push(
            [&] {
                mTrailerDisplayViewHandler->addTrailerInfoNotificationListener(
                    *mTrailerDisplayViewSubscription);
            },
            [&] {
                mTrailerDisplayViewHandler->removeTrailerInfoNotificationListener(
                    *mTrailerDisplayViewSubscription);
            });

        mListenersStack.push(
            [&] {
                mTrailerDisplayViewHandler->addTrailerDisplayNotificationListener(
                    *trailerDisplayStatusSynchronizer);
            },
            [&] {
                mTrailerDisplayViewHandler->removeTrailerDisplayNotificationListener(
                    *trailerDisplayStatusSynchronizer);
            });

        mListenersStack.push(
            [&] {
                mInternalCameraEventSubscription.addCameraEventListener(
                    *trailerDisplayStatusSynchronizer);
            },
            [&] {
                mInternalCameraEventSubscription.removeCameraEventListener(
                    *trailerDisplayStatusSynchronizer);
            });

        mListenersStack.push(
            [&] {
                mTrailerDisplayViewHandler->addTrailerDisplayNotificationListener(
                    *mMoreCamsButtonHandler);
            },
            [&] {
                mTrailerDisplayViewHandler->removeTrailerDisplayNotificationListener(
                    *mMoreCamsButtonHandler);
            });

        if (mCameraSwitchController) {
            mListenersStack.push(
                [&] {
                    mTrailerDisplayViewHandler->addTrailerDisplayNotificationListener(
                        *mCameraSwitchController);
                },
                [&] {
                    mTrailerDisplayViewHandler->removeTrailerDisplayNotificationListener(
                        *mCameraSwitchController);
                });
        }

        mTrailerDisplayStatusSynchronizer = trailerDisplayStatusSynchronizer;
    }
}

void CarLineBase::createServiceMoreCamsStsSubscription()
{
    mServiceMoreCamsStsSubscription =
        std::make_shared<ServiceMoreCamsStsSubscription>(mSubscriptionDispatcher);

    mListenersStack.push(
        [&] { mCameraImageShownEvent.addCameraEventListener(*mServiceMoreCamsStsSubscription); },
        [&] {
            mCameraImageShownEvent.removeCameraEventListener(*mServiceMoreCamsStsSubscription);
        });

    if (mCameraDisplayViewHandler) {
        mListenersStack.registerListener(*mCameraDisplayViewHandler,
                                         *mServiceMoreCamsStsSubscription);
    }

    if (mConfigProvider.getProvider<OptionCamTypeProvider>().isOptionCamTypeSupported(
            EOptionCamType::OC_TRAILER)) {
        if (mTrailerDisplayViewHandler) {
            mListenersStack.push(
                [&] {
                    mTrailerDisplayViewHandler->addTrailerDisplayNotificationListener(
                        *mServiceMoreCamsStsSubscription);
                },
                [&] {
                    mTrailerDisplayViewHandler->removeTrailerDisplayNotificationListener(
                        *mServiceMoreCamsStsSubscription);
                });
        }
    }
}

void CarLineBase::createOptionalCameraButtonPressSubscription()
{
    mOptionalCameraButtonPressSubscription =
        std::make_shared<OptionalCameraButtonPressSubscription>(
            mSubscriptionDispatcher, mConfigProvider.getProvider<OptionCamTypeProvider>());

    if (mCameraDisplayViewHandler) {
        mListenersStack.registerListener(*mCameraDisplayViewHandler,
                                         *mOptionalCameraButtonPressSubscription);
    }
}

void CarLineBase::activateLVDSShedulerController()
{
    if (mCarLineLvdsFacade && mFirmwareUpdateFacade) {
        mGatewayMsgScheduler = std::make_shared<GatewayMsgScheduler>(*mCarLineLvdsFacade);

        mLVDSSchedulerController = std::make_shared<LVDSSchedulerController>(
            *mGatewayMsgScheduler, mFirmwareUpdateFacade->provideFirmwareMsgScheduler(),
            *mCarLineLvdsFacade);

        if (mCameraSwitchController) {
            auto cameraUnit = mCameraSwitchController->getMainCamera();
            if (cameraUnit && cameraUnit->getICameraStateListener()) {
                mListenersStack.registerListener(*cameraUnit->getICameraStateListener(),
                                                 *mLVDSSchedulerController);

                auto& camEventMonitor = QCarCamEventMonitor::getInstance();
                camEventMonitor.addEventListener(cameraUnit->getQCarCamWrapper(),
                                                 *mLVDSSchedulerController);
            }

            mFirmwareUpdateFacade->activate(*mLVDSSchedulerController);
        }
    }
}

void CarLineBase::createTouchEvents()
{
    mTouchEventManager =
        new TouchEventManager{mCpuComClient, *mCameraSwitchController, mDisplayInfoProvider,
                              mConfigProvider.getProvider<OptionCamTypeProvider>()};

    if (mTouchEventManager->isValid()) {
        mListenersStack.push(
            [&] { mInternalCameraEventSubscription.addCameraEventListener(*mTouchEventManager); },
            [&] {
                mInternalCameraEventSubscription.removeCameraEventListener(*mTouchEventManager);
            });
    }
}
