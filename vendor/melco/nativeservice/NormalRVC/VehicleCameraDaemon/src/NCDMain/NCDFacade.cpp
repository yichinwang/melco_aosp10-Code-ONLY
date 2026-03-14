/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "NCDFacade.h"
#include "CarLineBase.h"
#include "FacadeBase.h"

#include "CpuComInteraction/CpuCommands.h"

#include <binder/IServiceManager.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

namespace {
const char* SERVICE_NAME = "com.mitsubishielectric.ahu.normalrvc.NormalRVCService";
}

NCDFacade::NCDFacade(CarlineType carline, IFileWrapperFactory& fileWrapperFactory)
    : CarLineBase{carline, fileWrapperFactory}

    , mISMListenerDispatcher{}
    , mISMInternalStatusListener{mISMListenerDispatcher}
{
}

void NCDFacade::createNCDFacade()
{
    mService = std::make_shared<CameraService>(
        FacadeBase::mEMFacade, this->mDiag, FacadeBase::mCameraIconManager,
        this->getTouchEventManager(), this->mSettingsUnit, this->mZoomUnit,
        this->mCameraStatusSubscription, this->mDtcSubscription, this->mHatchStatusSubscription,
        this->mTouchControlSubscription, this->mCameraRoleSubscription,
        this->mCameraDisplayViewSubscription, this->mServiceMoreCamsStsSubscription,
        this->mOptionalCameraButtonPressSubscription, this->mTouchControlSubscription,
        this->mCameraRoleSubscription,
        this->mConfigProvider.template getProvider<CameraTypeProvider>(),
        FacadeBase::mCameraSwitchController, mISMInternalStatusListener, this->mHatchStatusHandler,
        this->mSurfaceManager.getSurfaceHolder(ESurfaceType::HMISurface), this->getManualView(),
        this->mCameraServiceActivator, FacadeBase::mVehicleConfigurationMismatch,
        this->getIParkingAssistanceManager(), this->getICameraOptionsManager(),
        this->getICameraOptionsController(), this->mServiceMoreCamsButtonHandler,
        FacadeBase::mTRSCStatusSubscription, FacadeBase::mTHAStatusSubscription,
        FacadeBase::mGearEngagedStatusSubscription, FacadeBase::mShiftLeverPositionSubscription,
        FacadeBase::mReverseGearStatusSubscription, FacadeBase::mTrgLockOutPopUpSubscription,
        FacadeBase::mDynamicGridStatusSubscription, FacadeBase::mStaticGridStatusSubscription,
        FacadeBase::mCameraDisplayViewHandler, FacadeBase::mCameraSwitchController,
        this->mUserInputFlowDispatcher);

    mListenersStack.push(
        [&] {
            FacadeBase::mInternalCameraEventSubscription.addCameraEventListener(
                mISMInternalStatusListener);
        },
        [&] {
            FacadeBase::mInternalCameraEventSubscription.removeCameraEventListener(
                mISMInternalStatusListener);
        });

    mListenersStack.push(
        [&] {
            FacadeBase::mCameraImageShownEvent.addCameraEventListener(mISMInternalStatusListener);
        },
        [&] {
            FacadeBase::mCameraImageShownEvent.removeCameraEventListener(
                mISMInternalStatusListener);
        });

    std::list<std::reference_wrapper<ICpuComHandler>> cpuComClientListeners{
        FacadeBase::mDtcClearNotificationHandler, FacadeBase::mDtcGeneralEnableHandler};
    mListenersStack.registerVCpuListeners(this->mCpuComClient, std::move(cpuComClientListeners));

    registerService();

    FacadeBase::mCameraActivationCheckDispatcher->RunAsync([this] {
        if (this->mActivationHolder.isActivated()) {
            MLOGD(LogFuncId::NRVC, LogId::NCDFacade_init_autoactivation);
            mService->activate();
        }
    });

    if (FacadeBase::mIsmDaemonNotifier) {
        mListenersStack.push(
            [&] {
                FacadeBase::mInternalCameraEventSubscription.addCameraEventListener(
                    *(FacadeBase::mIsmDaemonNotifier));
            },
            [&] {
                FacadeBase::mInternalCameraEventSubscription.removeCameraEventListener(
                    *(FacadeBase::mIsmDaemonNotifier));
            });

        mListenersStack.push(
            [this] {
                this->mIsmDaemonListener->addTouchControlRoleListener(
                    *(FacadeBase::mIsmDaemonNotifier));
            },
            [this] {
                this->mIsmDaemonListener->removeTouchControlRoleListener(
                    *(FacadeBase::mIsmDaemonNotifier));
            });
    }

    this->mPowerManagerAdapter.init();
}

void NCDFacade::registerService()
{
    MLOGD(LogFuncId::NRVC, LogId::NCDFacade_registerService);
    ::android::status_t status = android::defaultServiceManager()->addService(
        android::String16(SERVICE_NAME), mService.get());
    MLOGD(LogFuncId::NRVC, LogId::NCDFacade_registerService_Service_registration_status, status);
    if (status == ::android::NO_ERROR) {
        MLOGI(
            LogFuncId::NRVC,
            LogId::NCDFacade_registerService_Service_was_successfully_registered_in_ServiceManager);
    }
    else {
        MLOGE(LogFuncId::NRVC,
              LogId::NCDFacade_registerService_Registration_in_ServiceManager_failed);
    }
}

NCDFacade::~NCDFacade() {}

void NCDFacade::cleanUp()
{
    CarLineBase::cleanUpCarLine();
    mISMListenerDispatcher.Stop();

    if (this->mUserInputFlowDispatcher)
        this->mUserInputFlowDispatcher->Stop();
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
