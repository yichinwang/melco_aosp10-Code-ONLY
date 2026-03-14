/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "FacadeBase.h"

#include "AutomaticModeControllerUnit/AutomaticModeConfig.h"
#include "Base/Dispatcher/SequentialDispatcher.h"
#include "Camera/EventQueue/EventTypes/InternalCameraEventAdapter.h"
#include "ClientCreator.h"
#include "DTC/CameraFailureDetection/DtcCodeProvider.h"
#include "DiagService/Diag.h"
#include "Settings/SettingsHolderBuilder.h"

#include <libbootd/BootdClientCreator.h>

#include <algorithm>
#include <vector>

using namespace com::mitsubishielectric::ahu::normalrvc;

using com::mitsubishielectric::ahu::vehiclepwrmgr::lib::ClientCreator;
using com::mitsubishielectric::ahu::vehiclepwrmgr::lib::INativeClient;

namespace {
// List of cameras where EngMode is not supported
std::vector<CamType> NON_EM_CAMERAS = {CamType::CT_CHMSL};
}  // namespace

FacadeBase::FacadeBase(CarlineType carline, IFileWrapperFactory& fileWrapperFactory)
    : mCarlineType{carline}

    , mSpeedChecker{AutomaticModeConfig::getSpeedChecker(FacadeBase::mCarlineType)}

    , mInternalCameraEventQueue{std::make_shared<EventQueue<InternalCameraEvent>>()}
    , mMainCameraEventAdapter{std::make_shared<InternalCameraEventAdapter>(
          mInternalCameraEventQueue,
          ECameraTarget::MainCam)}
    , mCameraVehicleConfigReader{vehicleconfig::IVehicleConfigReader::create()}
    , mConfigProvider{mCameraVehicleConfigReader}
    , mCamType{mConfigProvider.getProvider<CameraTypeProvider>().getCameraType()}

    , mSubscriptionDispatcher{std::make_shared<Dispatcher>()}
    , mCameraStatusSubscriptionDispatcher{std::make_shared<SequentialDispatcher>()}
    , mVideoInputTypeProvider{mCamType}

    , mDisplayInfoProvider{}
    , mSurfaceHolderFactory{}
    , mSurfaceManager{mConfigProvider.getProvider<CameraTypeProvider>(),
                      mConfigProvider.getProvider<OptionCamTypeProvider>(), mDisplayInfoProvider,
                      mSurfaceHolderFactory}
    , mSurfaceErrorHandler{mSurfaceManager}
    , mCameraRequestsQueue{std::make_shared<EventQueue<CameraRequest>>()}
    , mCameraRequestsQueueHandler{std::make_shared<CameraRequestsQueueHandler>(
          mCameraRequestsQueue)}
    , mCpuComProxy{cpucom::ICpuCom::create()}
    , mCpuComClient{mCpuComProxy, mDispatcherFactory}
    , mVehicleSpeedHandlerHolder{mCpuComClient, carline}
    , mZoomUnit{mCamType,
                carline,
                mSubscriptionDispatcher,
                mSpeedChecker,
                mVehicleSpeedHandlerHolder,
                mCameraVehicleConfigReader}
    , mCameraImageShownEvent{}
    , mCameraModeContext{std::make_shared<CameraModeContext>(mInternalCameraEventQueue)}
    , mCameraUnitFactory{mCarlineType,
                         mConfigProvider.getProvider<CameraTypeProvider>(),
                         mInternalCameraEventQueue,
                         mDisplayInfoProvider,
                         mSurfaceManager,
                         mSurfaceErrorHandler,
                         mVideoInputTypeProvider,
                         mCameraRequestsQueue,
                         mCameraModeContext,
                         mCameraModeContext}
    , mCameraSwitchControllerFactory{mCameraUnitFactory,
                                     mConfigProvider.getProvider<CameraTypeProvider>(),
                                     mConfigProvider.getProvider<OptionCamTypeProvider>(),
                                     mCameraImageShownEvent.getImageShownEventPusher(),
                                     *mCameraRequestsQueueHandler,
                                     mCameraModeContext,
                                     mSurfaceErrorHandler}
    , mCameraSwitchController{mCameraSwitchControllerFactory.createCameraSwitchController()}
    , mFrameRateController{mCameraRequestsQueue, mCameraSwitchController}
    , mSurfaceHMIController{mSurfaceManager.getSurfaceHolder(ESurfaceType::HMISurface),
                            mCameraSwitchController}
    , mCameraStatusSubscription{mCameraStatusSubscriptionDispatcher,
                                mConfigProvider.getProvider<CameraTypeProvider>()}
    , mCameraOptionsStatusSubscription{std::make_shared<CameraOptionsStatusSubscription>(
          mCameraStatusSubscriptionDispatcher)}
    , mInternalCameraEventSubscription{mCameraStatusSubscription, mCameraOptionsStatusSubscription}
    , mPreviewNotificationNotifier{mCpuComClient}
    , mDtcNotificationSender{mCpuComClient}

    , mDtcGeneralEnableHandler{}
    , mDtcClearNotificationHandler{}
    , mDtcSubscription{mSubscriptionDispatcher, mConfigProvider.getProvider<CameraTypeProvider>()}

    , mIgnitionCameraActorAdapter{mCameraSwitchController->getCameraActor(CameraMode::CAM_IGN)}

    , mHatchStatusSubscription{mSubscriptionDispatcher}
    , mTRSCStatusSubscription{mSubscriptionDispatcher}
    , mTHAStatusSubscription{mSubscriptionDispatcher}

    , mGearEngagedStatusSubscription{mSubscriptionDispatcher}
    , mShiftLeverPositionSubscription{mCameraStatusSubscriptionDispatcher}
    , mReverseGearStatusSubscription{mSubscriptionDispatcher}
    , mTouchControlSubscription{mSubscriptionDispatcher}
    , mCameraRoleSubscription{mSubscriptionDispatcher}

    , mBrightnessHandler{mCpuComClient}
    , mHatchStatusHandler{}
    , mReverseGearHandler{}

    , mDisplayAPIProxy{}
    , mQualitySettings{mBrightnessHandler, mDisplayAPIProxy}

    , mShowRVCScreenHandler{mCameraSwitchController->getCameraActor(CameraMode::DIAG),
                            mConfigProvider.getProvider<CameraTypeProvider>()}
    , mHideRVCScreenHandler{mCameraSwitchController->getCameraActor(CameraMode::DIAG),
                            mConfigProvider.getProvider<CameraTypeProvider>()}
    , mSignalStartCheckingHandler{mCameraSwitchController->getCameraActor(CameraMode::DIAG),
                                  mConfigProvider.getProvider<CameraTypeProvider>()}
    , mSignalStopCheckingHandler{mCameraSwitchController->getCameraActor(CameraMode::DIAG),
                                 mConfigProvider.getProvider<CameraTypeProvider>()}

    , mDiagCmdProcessor{}
    , mDiag{new Diag(mDiagCmdProcessor)}
    , mSignalGetCheckingResultHandler{mCameraSwitchController,
                                      mConfigProvider.template getProvider<CameraTypeProvider>()}

    , mAndroidInit{}
    , mActivationHolder{mAndroidInit}

    , mCameraIconManager{}

    , mCameraSystemHandler{mConfigProvider.getProvider<CameraTypeProvider>().getCameraType(),
                           mCpuComClient, *mCameraSwitchController,
                           mCameraSwitchController->getCameraActor(CameraMode::CAM_SYS)}

    , mPowerManagerAdapter{std::unique_ptr<INativeClient>(ClientCreator::CreateNativeClient())}

    , mDisplayControl{new DisplayControl(mCameraSwitchController->getClippingSettings(),
                                         mQualitySettings,
                                         mCameraSwitchController->getScallingSettings())}
    , mRadioDisplayTypeProvider{mCameraVehicleConfigReader}

    , mCameraActivatedAdapter{}

    , mSettingsUnit{mSubscriptionDispatcher,
                    std::make_unique<SettingsHolderBuilder>(
                        mCamType,
                        mCarlineType,
                        mAndroidInit,
                        mCpuComClient,
                        mCpuComClient,
                        mConfigProvider.getProvider<OptionCamTypeProvider>(),
                        mPowerManagerAdapter)}

    , mCameraServiceActivator{mActivationHolder, mCameraSystemHandler, mSurfaceManager}
    , mIsmDaemonListener{std::make_shared<IsmDaemonListener>(mCameraServiceActivator)}
    , mIsmDaemonNotifier{nullptr}
    , mDtcCodeProvider{mCarlineType, mConfigProvider.getProvider<CameraTypeProvider>()}
    , mDTCNotificationController{mDtcNotificationSender, mDtcCodeProvider}
    , mVideoInputStatusHandler{}
    , mTrgLockOutPopUpSubscription{mSubscriptionDispatcher}
    , mDynamicGridStatusSubscription{mSubscriptionDispatcher}
    , mStaticGridStatusSubscription{mSubscriptionDispatcher}
    , mCameraActivationCheckDispatcher{std::make_shared<Dispatcher>()}
    , mCameraDisplayViewHandler{}
    , mUserInputFlowDispatcher{std::make_shared<Dispatcher>()}
    , mAutomaticEnableTimerHandler{mUserInputFlowDispatcher}
    , mAutomaticDisableTimerHandler{mUserInputFlowDispatcher}
    , mManualView{std::make_shared<ChatteringStopView>(
          mCameraSwitchController->getCameraActor(CameraMode::MANUAL))}

{
    // for proper destruction chain of event listenet stack and hidden in unit listener
    mZoomUnit.initCameraImageShownSubscription(mListenersStack, mCameraImageShownEvent);

    auto cameraPos = std::find(NON_EM_CAMERAS.begin(), NON_EM_CAMERAS.end(), mCamType);
    if (cameraPos == NON_EM_CAMERAS.end()) {
        mMeDevinfoReader =
            std::make_shared<CameraSubpartitionReader>(me_devinfo::DEVICE_PATH, fileWrapperFactory);
        if (mMeDevinfoReader) {
            mCameraClippingProvider = std::make_shared<DefaultCameraClippingProvider>(
                mCarlineType, mCamType, mMeDevinfoReader);

            if (mCameraClippingProvider) {
                mEMFacade = std::make_shared<EMFacade>(
                    mCamType, mRadioDisplayTypeProvider,
                    mConfigProvider.getProvider<EMConfigProvider>(), mDisplayInfoProvider,
                    mCameraSwitchController->getClippingSettings(), mQualitySettings,
                    mCameraSwitchController->getScallingSettings(),
                    mCameraSwitchController->getCameraResolution(ECameraTarget::MainCam),
                    mCameraSwitchController->getCameraActor(CameraMode::ENG),
                    mMainCameraEventAdapter, mInternalCameraEventSubscription,
                    *mCameraClippingProvider, fileWrapperFactory,
                    mConfigProvider.getProvider<VehicleLineIDProvider>());
            }
        }
        if (mEMFacade) {
            mCameraConfig =
                std::make_shared<CameraConfiguration>(*mEMFacade, mInternalCameraEventSubscription);
            if (mCameraConfig) {
                mCameraEventHandler =
                    std::make_shared<CameraEventHandler>(mInternalCameraEventQueue, *mCameraConfig);
            }
            mEMFacade->subsribeOnEM(mBrightnessHandler);
        }
    }
    else {
        mCameraEventHandler = std::make_shared<CameraEventHandler>(
            mInternalCameraEventQueue, mInternalCameraEventSubscription);
    }

    initCameraEventSubscriptions();
    initVideoInputStatusHandler();
    if (mIsmDaemonListener) {
        mListenersStack.push(
            [this] { mIsmDaemonListener->addTouchControlRoleListener(mTouchControlSubscription); },
            [this] {
                mIsmDaemonListener->removeTouchControlRoleListener(mTouchControlSubscription);
            });

        mListenersStack.push(
            [this] { mIsmDaemonListener->addCameraRoleListener(mCameraRoleSubscription); },
            [this] { mIsmDaemonListener->removeCameraRoleListener(mCameraRoleSubscription); });

        mIsmDaemonNotifier = std::make_unique<IsmDaemonNotifier>(
            com::mitsubishielectric::ahu::bootdaemon::lib::BootdClientCreator::
                createCameraDaemonClient(mIsmDaemonListener));

        mListenersStack.registerListener(mCpuComClient, *mIsmDaemonNotifier);
    }

    mListenersStack.push([this] { mPowerManagerAdapter.addListener(mCameraSystemHandler); },
                         [this] { mPowerManagerAdapter.removeListener(mCameraSystemHandler); });

    std::list<std::reference_wrapper<IDiagHandler>> diagCmdProcessorListeners{
        mShowRVCScreenHandler, mHideRVCScreenHandler, mSignalStartCheckingHandler,
        mSignalStopCheckingHandler, mSignalGetCheckingResultHandler};

    mListenersStack.registerVCpuListeners(mDiagCmdProcessor, diagCmdProcessorListeners);

    std::list<std::reference_wrapper<ICpuComHandler>> cpuComClientListeners{
        mBrightnessHandler, mDtcClearNotificationHandler, mDtcGeneralEnableHandler};
    mListenersStack.registerVCpuListeners(mCpuComClient, std::move(cpuComClientListeners));

    if (mIsmDaemonListener) {
        mListenersStack.push(
            [this] { mIsmDaemonListener->addTouchControlRoleListener(mCameraStatusSubscription); },
            [this] {
                mIsmDaemonListener->removeTouchControlRoleListener(mCameraStatusSubscription);
            });
    }
}

FacadeBase::~FacadeBase() {}

void FacadeBase::cleanUpCarLine()
{
    if (mCameraRequestsQueueHandler) {
        mCameraRequestsQueueHandler->stopThread();
        mCameraRequestsQueueHandler.reset();
    }

    mCameraRequestsQueue.reset();

    if (mCameraActivationCheckDispatcher)
        mCameraActivationCheckDispatcher->Stop();
    if (mSubscriptionDispatcher) {
        mSubscriptionDispatcher->Stop();
    }
    if (mCameraActivationCheckDispatcher)
        mCameraActivationCheckDispatcher->Stop();

    mCameraEventHandler.reset();
    mInternalCameraEventQueue.reset();

    mCameraImageShownEvent.stopThread();
}

void FacadeBase::initCameraEventSubscriptions()
{
    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_start, "mPowerManagerAdapter");
    mListenersStack.push(
        [&] { mInternalCameraEventSubscription.addCameraEventListener(mPowerManagerAdapter); },
        [&] { mInternalCameraEventSubscription.removeCameraEventListener(mPowerManagerAdapter); });
    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_stop, "mPowerManagerAdapter");

    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_start, "mShowRVCScreenHandler");
    mListenersStack.push(
        [&] { mInternalCameraEventSubscription.addCameraEventListener(mShowRVCScreenHandler); },
        [&] { mInternalCameraEventSubscription.removeCameraEventListener(mShowRVCScreenHandler); });
    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_stop, "mShowRVCScreenHandler");

    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_start, "mHideRVCScreenHandler");
    mListenersStack.push(
        [&] { mInternalCameraEventSubscription.addCameraEventListener(mHideRVCScreenHandler); },
        [&] { mInternalCameraEventSubscription.removeCameraEventListener(mHideRVCScreenHandler); });
    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_stop, "mHideRVCScreenHandler");

    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_start,
          "mSignalStartCheckingHandler");
    mListenersStack.push(
        [&] {
            mInternalCameraEventSubscription.addCameraEventListener(mSignalStartCheckingHandler);
        },
        [&] {
            mInternalCameraEventSubscription.removeCameraEventListener(mSignalStartCheckingHandler);
        });
    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_stop,
          "mSignalStartCheckingHandler");

    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_start,
          "mSignalStopCheckingHandler");
    mListenersStack.push(
        [&] {
            mInternalCameraEventSubscription.addCameraEventListener(mSignalStopCheckingHandler);
        },
        [&] {
            mInternalCameraEventSubscription.removeCameraEventListener(mSignalStopCheckingHandler);
        });
    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_stop,
          "mSignalStopCheckingHandler");

    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_start,
          "mSignalGetCheckingResultHandler");
    mListenersStack.push(
        [&] {
            this->mInternalCameraEventSubscription.addCameraEventListener(
                mSignalGetCheckingResultHandler);
        },
        [&] {
            this->mInternalCameraEventSubscription.removeCameraEventListener(
                mSignalGetCheckingResultHandler);
        });
    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_stop,
          "mSignalGetCheckingResultHandler");

    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_start,
          "mCameraActivatedAdapter");
    mListenersStack.push(
        [&] { mInternalCameraEventSubscription.addCameraEventListener(mCameraActivatedAdapter); },
        [&] {
            mInternalCameraEventSubscription.removeCameraEventListener(mCameraActivatedAdapter);
        });
    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_stop,
          "mCameraActivatedAdapter");

    mListenersStack.registerListener(mCameraActivatedAdapter, mSurfaceHMIController);

    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_start,
          "mPreviewNotificationNotifier");
    mListenersStack.push(
        [&] {
            mInternalCameraEventSubscription.addCameraEventListener(mPreviewNotificationNotifier);
        },
        [&] {
            mInternalCameraEventSubscription.removeCameraEventListener(
                mPreviewNotificationNotifier);
        });
    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_stop,
          "mPreviewNotificationNotifier");

    if (mCameraSwitchController) {
        mListenersStack.push(
            [&] { mSurfaceErrorHandler.addSurfaceRecoverStatusListener(*mCameraSwitchController); },
            [&] {
                mSurfaceErrorHandler.removeSurfaceRecoverStatusListener(*mCameraSwitchController);
            });
        mListenersStack.push(
            [&] {
                mInternalCameraEventSubscription.addCameraEventListener(*mCameraSwitchController);
            },
            [&] {
                mInternalCameraEventSubscription.removeCameraEventListener(
                    *mCameraSwitchController);
            });
    }
    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_start,
          "mChatteringEventNotifier");
    mListenersStack.push(
        [&] { mInternalCameraEventSubscription.addCameraEventListener(*mCameraModeContext); },
        [&] { mInternalCameraEventSubscription.removeCameraEventListener(*mCameraModeContext); });
    MLOGI(LogFuncId::NRVC, LogId::BaseFacade_addCameraEventListener_stop,
          "mChatteringEventNotifier");

    mListenersStack.registerListener(mHatchStatusHandler, mHatchStatusSubscription);
    mListenersStack.registerListener(mReverseGearHandler, mReverseGearStatusSubscription);
}

void FacadeBase::initVideoInputStatusHandler()
{
    mVideoInputStatusHandler = std::make_unique<VideoInputStatusHandler>(
        mDTCNotificationController, mDtcSubscription, mCameraSwitchController, mDtcCodeProvider);

    mListenersStack.push(
        [&] { mInternalCameraEventSubscription.addCameraEventListener(mFrameRateController); },
        [&] { mInternalCameraEventSubscription.removeCameraEventListener(mFrameRateController); });

    mListenersStack.push(
        [&] { mInternalCameraEventSubscription.addCameraEventListener(*mVideoInputStatusHandler); },
        [&] {
            mInternalCameraEventSubscription.removeCameraEventListener(*mVideoInputStatusHandler);
        });

    mListenersStack.registerListener(mDtcGeneralEnableHandler, mDTCNotificationController);
    mListenersStack.registerListener(mDtcClearNotificationHandler, mDTCNotificationController);
}

android::sp<IParkingAssistanceManager> FacadeBase::getIParkingAssistanceManager()
{
    return nullptr;
}

android::sp<TouchEventManager> FacadeBase::getTouchEventManager() { return nullptr; }

android::sp<ICameraOptionsManager> FacadeBase::getICameraOptionsManager() { return nullptr; }

std::shared_ptr<ICameraOptionsController> FacadeBase::getICameraOptionsController()
{
    return nullptr;
}

std::shared_ptr<IManualView> FacadeBase::getManualView() { return mManualView; }
