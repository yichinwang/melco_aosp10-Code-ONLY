/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "AidlRelated/Mocks/MockICameraIconManager.h"
#include "AidlRelated/Mocks/MockICameraOptionsManager.h"
#include "AidlRelated/Mocks/MockICameraStatusListener.h"
#include "AidlRelated/Mocks/MockIDTCListener.h"
#include "AidlRelated/Mocks/MockIDiag.h"
#include "AidlRelated/Mocks/MockIEngineeringMode.h"
#include "AidlRelated/Mocks/MockIHatchStatusListener.h"
#include "AidlRelated/Mocks/MockIParkingAssistanceManager.h"
#include "AidlRelated/Mocks/MockIRVCStatusListener.h"
#include "AidlRelated/Mocks/MockISettingsListener.h"
#include "AidlRelated/Mocks/MockITouchEventManager.h"
#include "Base/Dispatcher/Dispatcher.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "Base/MockSubscriptionBase.h"
#include "Camera/CameraControl/MockICameraActor.h"
#include "Camera/CameraControl/MockICameraMaintenanceCtrl.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/CameraHandler/MockIVideoInputTypeProvider.h"
#include "Camera/CameraUnit/CameraUnit.h"
#include "Camera/CameraUnit/MockICameraUnit.h"
#include "Camera/ECameraTarget.h"
#include "Camera/EventQueue/EventTypes/InternalCameraEvent.h"
#include "Camera/EventQueue/MockIEventQueue.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"
#include "Camera/SwitchController/CameraSwitchController.h"
#include "ConfigProvider/MockICameraTypeProvider.h"
#include "ConfigProvider/MockIOptionCamTypeProvider.h"
#include "CpuComInteraction/MockICameraDisplayModeNotifier.h"
#include "CpuComInteraction/MockIHatchStatusProvider.h"
#include "DTC/DTCManager/MockIVehicleConfigurationMismatch.h"
#include "DTC/VideoInputChecker/MockICameraVideoInputChecker.h"
#include "EngineeringMode/MockIEMFacade.h"
#include "ISMInteraction/MockIRVCStatusSubscriber.h"
#include "ManualMode/MockIManualView.h"
#include "Renderer/MockIDisplayInfoProvider.h"
#include "Renderer/MockISurfaceHolder.h"
#include "Renderer/MockISurfaceManager.h"
#include "Renderer/MockISurfaceRecoverStatusSubscriber.h"
#include "ServiceProvider/CameraOptionsManager/MockICameraOptionsController.h"
#include "ServiceProvider/ImageDefeat/MockServiceMoreCamsButtonHandler.h"
#include "ServiceProvider/MockICameraServiceActivator.h"
#include "Settings/MockISettingsUnit.h"
#include "TouchEvents/CameraRoleSubscription/MockICameraRoleStatusProvider.h"
#include "TouchEvents/TouchControlSubscription/MockITouchControlStatusProvider.h"
#include "Zoom/MockIZoomUnit.h"
#include "src/CpuComInteraction/DisplayView/CameraDisplayView/CameraDisplayViewHandler.h"
#include "src/ServiceProvider/CameraService.h"
#include "test/stubs/external/AidlRelated/Mocks/MockIDynamicGridStatusListener.h"
#include "test/stubs/external/AidlRelated/Mocks/MockIStaticGridStatusListener.h"
#include "test/stubs/external/AidlRelated/Mocks/MockITrgLockOutPopUpListener.h"

#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Ref;
using ::testing::Return;
using ::testing::ReturnRef;

namespace com::mitsubishielectric::ahu::normalrvc {

class CACDF_172323 : public ::testing::Test {
public:
    CACDF_172323()
        : mImageShownEventQueue{std::make_shared<MockIEventQueuePusher<ImageShownEvent>>()}
        , mCameraModeContext{std::make_shared<MockICameraModeContext>()}
        , mSurfaceRecoverStatusSubscriber{std::make_shared<MockISurfaceRecoverStatusSubscriber>()}
        , mUnits{{ECameraTarget::MainCam, new MockICameraUnit}}
        , mUnitActors{{ECameraTarget::MainCam, std::make_shared<MockICameraActor>()}}
        , mMainCameraUnit{std::unique_ptr<MockICameraUnit>(mUnits[ECameraTarget::MainCam])}
        , mCameraSwitchController{std::make_shared<CameraSwitchController>(
              mImageShownEventQueue,
              mCameraModeContext,
              *mSurfaceRecoverStatusSubscriber)}
        , mCameraDisplayViewHandler{new CameraDisplayViewHandler}

        , mMockIEMFacade{new MockIEMFacade}
        , mMockDiag{new MockIDiag}
        , mMockICameraIconManager{new MockICameraStatusManager}
        , mMockITouchEventManager{new MockITouchEventManager}
        , mMockICameraStatusSubscription{new MockSubscriptionBase<ICameraStatusListener>(
              mDispatcher)}
        , mMockIDTCSubscription{new MockSubscriptionBase<IDTCListener>(mDispatcher)}
        , mMockIHatchStatusSubscription{new MockSubscriptionBase<IHatchStatusListener>(mDispatcher)}
        , mMockITouchControlSubscription{new MockSubscriptionBase<ITouchControlListener>(
              mDispatcher)}
        , mMockICameraRoleSubscription{new MockSubscriptionBase<ICameraRoleStatusListener>(
              mDispatcher)}
        , mMockIDisplayViewSubscription{new MockSubscriptionBase<IDisplayViewListener>(mDispatcher)}
        , mMockIServiceMoreCamsStsSubscription{new MockSubscriptionBase<
              IServiceMoreCamsStsListener>(mDispatcher)}
        , mMockIOptionalCameraButtonPressSubscription{new MockSubscriptionBase<
              IOptionalCameraButtonPressListener>(mDispatcher)}
        , mMockICameraVideoInputChecker{new MockICameraVideoInputChecker}
        , mMockISurfaceHolder{new MockISurfaceHolder}
        , mMockICameraOptionsController{new MockICameraOptionsController}
        , mMockIManualView{new MockIManualView}
        , mMockIVehicleConfigurationMismatch{new MockIVehicleConfigurationMismatch}
        , mMockIParkingAssistanceManager{new MockIParkingAssistanceManager}
        , mMockICameraOptionsManager{new MockICameraOptionsManager}
        , mMockServiceMoreCamsButtonHandler{new MockServiceMoreCamsButtonHandler(
              mMockICameraDisplayModeNotifier,
              mMockIOptionCamTypeProvider)}
        , mMockITRSCStatusSubscription{new MockSubscriptionBase<ITRSCStatusListenerExt>(
              mDispatcher)}
        , mMockITHAStatusSubscription{new MockSubscriptionBase<ITHAStatusListenerExt>(mDispatcher)}
        , mMockIGearEngagedStatusListener{new MockSubscriptionBase<IGearEngagedStatusListenerExt>(
              mDispatcher)}
        , mMockIShiftLeverPositionSubscription{new MockSubscriptionBase<
              IShiftLeverPositionListenerExt>(mDispatcher)}
        , mMockIReverseGearStatusSubscription{new MockSubscriptionBase<
              IReverseGearStatusListenerExt>(mDispatcher)}
        , mMockITrgLockOutPopUpSubscription{new MockSubscriptionBase<ITrgLockOutPopUpListener>(
              mDispatcher)}
        , mMockIDynamicGridStatusSubscription{new MockSubscriptionBase<IDynamicGridStatusListener>(
              mDispatcher)}
        , mMockIStaticGridStatusSubscription{new MockSubscriptionBase<IStaticGridStatusListener>(
              mDispatcher)}

        , mCameraService{
              std::make_shared<CameraService>(mMockIEMFacade,
                                              mMockDiag,
                                              mMockICameraIconManager,
                                              mMockITouchEventManager,
                                              mMockISettingsUnit,
                                              mMockIZoomUnit,
                                              *mMockICameraStatusSubscription,
                                              *mMockIDTCSubscription,
                                              *mMockIHatchStatusSubscription,
                                              *mMockITouchControlSubscription,
                                              *mMockICameraRoleSubscription,
                                              mMockIDisplayViewSubscription,
                                              mMockIServiceMoreCamsStsSubscription,
                                              mMockIOptionalCameraButtonPressSubscription,
                                              mMockITouchControlStatusProvider,
                                              mMockICameraRoleStatusProvider,
                                              mMockICameraTypeProvider,
                                              mMockICameraVideoInputChecker,
                                              mMockIRVCStatusSubscriber,
                                              mMockIHatchStatusProvider,
                                              mMockISurfaceHolder,
                                              mMockIManualView,
                                              mMockICameraServiceActivator,
                                              mMockIVehicleConfigurationMismatch,
                                              mMockIParkingAssistanceManager,
                                              mMockICameraOptionsManager,
                                              mMockICameraOptionsController,
                                              mMockServiceMoreCamsButtonHandler,
                                              *mMockITRSCStatusSubscription,
                                              *mMockITHAStatusSubscription,
                                              *mMockIGearEngagedStatusListener,
                                              *mMockIShiftLeverPositionSubscription,
                                              *mMockIReverseGearStatusSubscription,
                                              *mMockITrgLockOutPopUpSubscription,
                                              *mMockIDynamicGridStatusSubscription,
                                              *mMockIStaticGridStatusSubscription,
                                              mCameraDisplayViewHandler,
                                              mCameraSwitchController,
                                              mUserInputFlowDispatcher)}
    {
    }

    void SetUp() override
    {
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], isUnitStopped()).WillRepeatedly(Return(true));

        ON_CALL(*mCameraModeContext.get(), isAutoModeActivated()).WillByDefault(Return(false));
        ON_CALL(*mCameraModeContext.get(), isAutoModeCompleting()).WillByDefault(Return(false));

        ON_CALL(*mCameraModeContext.get(), isChatteringActivated()).WillByDefault(Return(true));
        ON_CALL(*mCameraModeContext.get(), isChatteringCompleting()).WillByDefault(Return(false));

        ON_CALL(*mCameraModeContext.get(), isHighSpeedTimerActivated())
            .WillByDefault(Return(false));
        ON_CALL(*mCameraModeContext.get(), isHighSpeedTimerCompleting())
            .WillByDefault(Return(false));
    }

    void TearDown() override
    {
        EXPECT_CALL(*mSurfaceRecoverStatusSubscriber, removeSurfaceRecoverStatusListener(_));
        EXPECT_CALL(mMockICameraServiceActivator, deactivate());
    }

protected:
    std::shared_ptr<MockIEventQueuePusher<ImageShownEvent>> mImageShownEventQueue;
    std::shared_ptr<MockICameraModeContext> mCameraModeContext;
    std::shared_ptr<MockISurfaceRecoverStatusSubscriber> mSurfaceRecoverStatusSubscriber;
    std::map<ECameraTarget, MockICameraUnit*> mUnits;
    std::map<ECameraTarget, std::shared_ptr<MockICameraActor>> mUnitActors;
    std::unique_ptr<MockICameraUnit> mMainCameraUnit;
    std::shared_ptr<CameraSwitchController> mCameraSwitchController;

    std::shared_ptr<IDispatcher> mDispatcher{new MockDelayIDispatcher};
    MockICameraDisplayModeNotifier mMockICameraDisplayModeNotifier;
    MockIOptionCamTypeProvider mMockIOptionCamTypeProvider;
    std::shared_ptr<CameraDisplayViewHandler> mCameraDisplayViewHandler;
    std::shared_ptr<MockIEMFacade> mMockIEMFacade;
    android::sp<IDiag> mMockDiag;
    android::sp<ICameraIconManager> mMockICameraIconManager;
    android::sp<ITouchEventManager> mMockITouchEventManager;
    MockISettingsUnit mMockISettingsUnit;
    std::unique_ptr<MockSubscriptionBase<ICameraStatusListener>> mMockICameraStatusSubscription;
    std::unique_ptr<MockSubscriptionBase<IDTCListener>> mMockIDTCSubscription;
    std::unique_ptr<MockSubscriptionBase<IHatchStatusListener>> mMockIHatchStatusSubscription;
    std::unique_ptr<MockSubscriptionBase<ITouchControlListener>> mMockITouchControlSubscription;
    std::unique_ptr<MockSubscriptionBase<ICameraRoleStatusListener>> mMockICameraRoleSubscription;
    std::shared_ptr<MockSubscriptionBase<IDisplayViewListener>> mMockIDisplayViewSubscription;
    std::shared_ptr<MockSubscriptionBase<IServiceMoreCamsStsListener>>
        mMockIServiceMoreCamsStsSubscription;
    std::shared_ptr<MockSubscriptionBase<IOptionalCameraButtonPressListener>>
        mMockIOptionalCameraButtonPressSubscription;
    MockITouchControlStatusProvider mMockITouchControlStatusProvider;
    MockICameraRoleStatusProvider mMockICameraRoleStatusProvider;
    MockICameraTypeProvider mMockICameraTypeProvider;
    std::shared_ptr<MockICameraVideoInputChecker> mMockICameraVideoInputChecker;
    MockIRVCStatusSubscriber mMockIRVCStatusSubscriber;
    MockIHatchStatusProvider mMockIHatchStatusProvider;
    std::shared_ptr<MockISurfaceHolder> mMockISurfaceHolder;
    std::shared_ptr<MockICameraOptionsController> mMockICameraOptionsController;
    std::shared_ptr<MockIManualView> mMockIManualView;
    MockICameraServiceActivator mMockICameraServiceActivator;
    std::shared_ptr<MockIVehicleConfigurationMismatch> mMockIVehicleConfigurationMismatch;
    android::sp<IParkingAssistanceManager> mMockIParkingAssistanceManager;
    android::sp<ICameraOptionsManager> mMockICameraOptionsManager;
    std::shared_ptr<MockServiceMoreCamsButtonHandler> mMockServiceMoreCamsButtonHandler;
    std::shared_ptr<SubscriptionBase<ITRSCStatusListenerExt>> mMockITRSCStatusSubscription;
    std::shared_ptr<SubscriptionBase<ITHAStatusListenerExt>> mMockITHAStatusSubscription;
    std::shared_ptr<SubscriptionBase<IGearEngagedStatusListenerExt>>
        mMockIGearEngagedStatusListener;
    std::shared_ptr<SubscriptionBase<IShiftLeverPositionListenerExt>>
        mMockIShiftLeverPositionSubscription;
    std::shared_ptr<SubscriptionBase<IReverseGearStatusListenerExt>>
        mMockIReverseGearStatusSubscription;
    std::unique_ptr<MockSubscriptionBase<ITrgLockOutPopUpListener>>
        mMockITrgLockOutPopUpSubscription;
    std::unique_ptr<MockSubscriptionBase<IDynamicGridStatusListener>>
        mMockIDynamicGridStatusSubscription;
    std::unique_ptr<MockSubscriptionBase<IStaticGridStatusListener>>
        mMockIStaticGridStatusSubscription;
    MockIZoomUnit mMockIZoomUnit;
    std::shared_ptr<IDispatcher> mUserInputFlowDispatcher{std::make_shared<Dispatcher>()};

    std::shared_ptr<CameraService> mCameraService;
};

TEST_F(CACDF_172323, test)
{
    // set up Main Camere as SVC
    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraType())
        .WillRepeatedly(Return(CamType::CT_SVC));
    mCameraSwitchController->putCamera(ECameraTarget::MainCam, std::move(mMainCameraUnit));

    // recovering bug path:
    // start main camera manually
    auto manualActor = mCameraSwitchController->getCameraActor(CameraMode::MANUAL);
    std::shared_ptr<MockICameraActor> manualUnitActor = std::make_shared<MockICameraActor>();
    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::MANUAL))
        .WillRepeatedly(Return(manualUnitActor));

    EXPECT_CALL(*manualUnitActor, enable()).WillRepeatedly(Return(true));
    manualActor->enable();
    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], showSurface()).WillOnce(Return(true));

    EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::MainCam));

    mCameraSwitchController->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    mCameraSwitchController->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));

    // stop main camera manually
    EXPECT_CALL(*manualUnitActor, disable()).WillRepeatedly(Return(true));
    mCameraSwitchController->stopCurrentCamera();
    manualActor->disable();

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], isSurfaceVisible()).WillOnce(Return(true));
    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], hideSurface()).WillOnce(Return(true));
    EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::NONE));

    mCameraSwitchController->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageHidden, ECameraTarget::MainCam));

    mCameraSwitchController->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));
    /*
     * in old implementation isAllCamerasClosed made decision based on Saved Target Camera value
     * if this variable was ECameraTarget::NONE it returned true
     * but in case of fast camera switching events could be received with delay or in wrong order
     * so in specific time perionds this variable value is not
     * relible to check if all cameras was closed
     */
    // emulating this scenario:
    mCameraSwitchController->onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraUpdatedTarget, ECameraTarget::MainCam));
    EXPECT_EQ(mCameraSwitchController->getTargetCamera(), ECameraTarget::MainCam);

    // check if isAllCamerasClosed returns correct value
    bool aidl_return;
    mCameraService->isAllCamerasClosed(&aidl_return);
    ASSERT_TRUE(aidl_return);
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
