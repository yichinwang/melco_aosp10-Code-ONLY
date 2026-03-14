/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "src/ServiceProvider/CameraService.h"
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
#include "AndroidFakes/binder/Status.h"
#include "Base/Dispatcher/Dispatcher.h"
#include "Base/Dispatcher/MockDelayIDispatcher.h"
#include "Base/MockSubscriptionBase.h"
#include "Camera/SwitchController/MockITargetCameraProvider.h"
#include "ConfigProvider/MockICameraTypeProvider.h"
#include "ConfigProvider/MockIOptionCamTypeProvider.h"
#include "CpuComInteraction/MockICameraDisplayModeNotifier.h"
#include "CpuComInteraction/MockIHatchStatusProvider.h"
#include "DTC/DTCManager/MockIVehicleConfigurationMismatch.h"
#include "DTC/VideoInputChecker/MockICameraVideoInputChecker.h"
#include "EngineeringMode/MockIEMFacade.h"
#include "ISMInteraction/MockIRVCStatusSubscriber.h"
#include "ManualMode/MockIManualView.h"
#include "Renderer/MockISurfaceHolder.h"
#include "ServiceProvider/CameraOptionsManager/MockICameraOptionsController.h"
#include "ServiceProvider/ImageDefeat/MockServiceMoreCamsButtonHandler.h"
#include "ServiceProvider/MockICameraServiceActivator.h"
#include "Settings/MockISettingsUnit.h"
#include "TouchEvents/CameraRoleSubscription/MockICameraRoleStatusProvider.h"
#include "TouchEvents/TouchControlSubscription/MockITouchControlStatusProvider.h"
#include "Zoom/MockIZoomUnit.h"
#include "src/CpuComInteraction/DisplayView/CameraDisplayView/CameraDisplayViewHandler.h"
#include "test/stubs/external/AidlRelated/Mocks/MockIDynamicGridStatusListener.h"
#include "test/stubs/external/AidlRelated/Mocks/MockIStaticGridStatusListener.h"
#include "test/stubs/external/AidlRelated/Mocks/MockITrgLockOutPopUpListener.h"

#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Ref;
using ::testing::Return;
using ::testing::ReturnRef;

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraServiceTest : public ::testing::Test {
public:
    CameraServiceTest()
        : mCameraDisplayViewHandler{new CameraDisplayViewHandler}
        , mMockITargetCameraProvider{new MockITargetCameraProvider}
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
        , mMockIGearEngagedStatusSubscription{new MockSubscriptionBase<
              IGearEngagedStatusListenerExt>(mDispatcher)}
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
        , mCameraService{mMockIEMFacade,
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
                         *mMockIGearEngagedStatusSubscription,
                         *mMockIShiftLeverPositionSubscription,
                         *mMockIReverseGearStatusSubscription,
                         *mMockITrgLockOutPopUpSubscription,
                         *mMockIDynamicGridStatusSubscription,
                         *mMockIStaticGridStatusSubscription,
                         mCameraDisplayViewHandler,
                         mMockITargetCameraProvider,
                         mUserInputFlowDispatcher}
    {
    }

    void SetUp() override
    {
        ASSERT_NE(mDispatcher, nullptr);
        ASSERT_NE(mMockICameraOptionsController, nullptr);
        ASSERT_NE(mMockIManualView, nullptr);
        ASSERT_NE(mMockISurfaceHolder, nullptr);
    }

    std::shared_ptr<CameraService> SetUpInvalidCameraService()
    {
        return std::make_shared<CameraService>(
            mMockIEMFacade, mMockDiag, mMockICameraIconManager, mMockITouchEventManager,
            mMockISettingsUnit, mMockIZoomUnit, *mMockICameraStatusSubscription,
            *mMockIDTCSubscription, *mMockIHatchStatusSubscription, *mMockITouchControlSubscription,
            *mMockICameraRoleSubscription, mMockIDisplayViewSubscription,
            mMockIServiceMoreCamsStsSubscription, mMockIOptionalCameraButtonPressSubscription,
            mMockITouchControlStatusProvider, mMockICameraRoleStatusProvider,
            mMockICameraTypeProvider, mMockICameraVideoInputChecker, mMockIRVCStatusSubscriber,
            mMockIHatchStatusProvider, mMockISurfaceHolder, mMockIManualView,
            mMockICameraServiceActivator, mMockIVehicleConfigurationMismatch, nullptr, nullptr,
            mMockICameraOptionsController, mMockServiceMoreCamsButtonHandler,
            *mMockITRSCStatusSubscription, *mMockITHAStatusSubscription,
            *mMockIGearEngagedStatusSubscription, *mMockIShiftLeverPositionSubscription,
            *mMockIReverseGearStatusSubscription, *mMockITrgLockOutPopUpSubscription,
            *mMockIDynamicGridStatusSubscription, *mMockIStaticGridStatusSubscription,
            mCameraDisplayViewHandler, mMockITargetCameraProvider, mUserInputFlowDispatcher);
    }

protected:
    std::shared_ptr<IDispatcher> mDispatcher{new MockDelayIDispatcher};
    MockICameraDisplayModeNotifier mMockICameraDisplayModeNotifier;
    MockIOptionCamTypeProvider mMockIOptionCamTypeProvider;

    std::shared_ptr<CameraDisplayViewHandler> mCameraDisplayViewHandler;
    std::shared_ptr<MockITargetCameraProvider> mMockITargetCameraProvider;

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
        mMockIGearEngagedStatusSubscription;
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

    android::sp<IRVCStatusListener> mMockIRVCStatusListener;
    android::sp<ISettingsListener> mMockISettingsListener;
    android::sp<ICameraStatusListener> mMockICameraStatusListener;
    android::sp<IDTCListener> mMockIDTCListener;
    android::sp<IHatchStatusListener> mMockIHatchStatusListener;
    android::sp<IGearEngagedStatusListenerExt> mMockIGearEngagedStatusListener;
    android::sp<ITrgLockOutPopUpListener> mMockITrgLockOutPopUpListener;
    android::sp<IDynamicGridStatusListener> MockIDynamicGridStatusListener;
    android::sp<IStaticGridStatusListener> MockIStaticGridStatusListener;
    int32_t mInt_aidl_return;
    bool mBool_aidl_return;
    android::view::Surface mSurface_aidl_return;
    android::sp<IDiag> mIDiag_aidl_return;
    android::sp<IEngineeringMode> mEM_aidl_return;
    android::sp<ICameraIconManager> mIconManager_aidl_return;
    android::sp<ISettingManager> mSettingsManager_aidl_return;
    android::sp<ITouchEventManager> mTouchEventManager_aidl_return;
    android::sp<IZoomManager> mZoomManager_aidl_return;
    android::sp<IParkingAssistanceManager> mParkingAssistanceManager_aidl_return;
    android::sp<ICameraOptionsManager> mCameraOptionsManager_aidl_return;
    std::shared_ptr<IDispatcher> mUserInputFlowDispatcher{std::make_shared<Dispatcher>()};

    CameraService mCameraService;
};

TEST_F(CameraServiceTest, ActivateWithoutListener)
{
    EXPECT_CALL(mMockICameraServiceActivator, activate());
    mCameraService.activate();
}

TEST_F(CameraServiceTest, ActivateWithListener_Successful)
{
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_ARVC));
    EXPECT_CALL(mMockIRVCStatusSubscriber, setIRVCStatusListener(_));

    ASSERT_EQ(mCameraService.activate(mMockIRVCStatusListener), android::binder::Status::ok());
}

TEST_F(CameraServiceTest, ActivateWithListener_FailedUnavailableCamera)
{
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_NOCAM));
    EXPECT_CALL(mMockIRVCStatusSubscriber, setIRVCStatusListener(_)).Times(0);

    ASSERT_EQ(mCameraService.activate(mMockIRVCStatusListener), android::binder::Status::ok());
}

TEST_F(CameraServiceTest, Start_Successful)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIManualView, start(_)).WillOnce(Return(true));
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType()).Times(0);
    ASSERT_TRUE(mCameraService.start(0).isOk());
}

TEST_F(CameraServiceTest, Start_Successful_ManualModeFailed_CamType_TRSC_RVCM)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIManualView, start(_)).WillOnce(Return(false));
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_TRSC_RVCM));
    ASSERT_TRUE(mCameraService.start(0).isOk());
}

TEST_F(CameraServiceTest, Start_Successful_ManualModeFailed_CamType_TRSC_CVPM)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIManualView, start(_)).WillOnce(Return(false));
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType())
        .WillOnce(Return(CamType::CT_NOCAM))
        .WillOnce(Return(CamType::CT_TRSC_CVPM));
    ASSERT_TRUE(mCameraService.start(0).isOk());
}

TEST_F(CameraServiceTest, Start_FailedCameraServiceActivatorNotActivated)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(false));
    EXPECT_CALL(*mMockIManualView, start(_)).Times(0);
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType()).Times(0);
    ASSERT_FALSE(mCameraService.start(0).isOk());
}

TEST_F(CameraServiceTest, Start_FailedManualModeIsNotAvailable)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIManualView, start(_)).Times(0);
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType()).Times(0);
    mMockIManualView.reset();
    ASSERT_FALSE(mCameraService.start(0).isOk());
}

TEST_F(CameraServiceTest, Start_ManualModeFailedToStartInvalidCameraType)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIManualView, start(_)).WillOnce(Return(false));
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType())
        .WillOnce(Return(CamType::CT_NOCAM))
        .WillOnce(Return(CamType::CT_NOCAM));
    ASSERT_FALSE(mCameraService.start(0).isOk());
}

TEST_F(CameraServiceTest, Stop_Successful_StopByController)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockICameraOptionsController, stop()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIManualView, stop()).Times(0);
    ASSERT_TRUE(mCameraService.stop().isOk());
}

TEST_F(CameraServiceTest, Stop_Successful_ManualMode)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockICameraOptionsController, stop()).WillOnce(Return(false));
    EXPECT_CALL(*mMockIManualView, stop()).WillOnce(Return(true));
    ASSERT_TRUE(mCameraService.stop().isOk());
}

TEST_F(CameraServiceTest, Stop_Successful_InvalidSwitchController)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockICameraOptionsController, stop()).Times(0);
    EXPECT_CALL(*mMockIManualView, stop()).WillOnce(Return(true));
    mMockICameraOptionsController.reset();
    ASSERT_TRUE(mCameraService.stop().isOk());
}

TEST_F(CameraServiceTest, Stop_Failed_ServiceActivatorNotActivated)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(false));
    EXPECT_CALL(*mMockICameraOptionsController, stop()).Times(0);
    EXPECT_CALL(*mMockIManualView, stop()).Times(0);
    ASSERT_FALSE(mCameraService.stop().isOk());
}

TEST_F(CameraServiceTest, Stop_Failed_ManualModeNotAvailable)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockICameraOptionsController, stop()).WillOnce(Return(false));
    EXPECT_CALL(*mMockIManualView, stop()).Times(0);
    mMockIManualView.reset();
    ASSERT_FALSE(mCameraService.stop().isOk());
}

TEST_F(CameraServiceTest, Stop_Failed_ManualMode)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockICameraOptionsController, stop()).WillOnce(Return(false));
    EXPECT_CALL(*mMockIManualView, stop()).WillOnce(Return(false));
    ASSERT_FALSE(mCameraService.stop().isOk());
}

TEST_F(CameraServiceTest, getCameraType_Successful)
{
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_SVC));
    ASSERT_TRUE(mCameraService.getCameraType(&mInt_aidl_return).isOk());
    ASSERT_EQ(mInt_aidl_return, static_cast<int32_t>(CamType::CT_SVC));
}

TEST_F(CameraServiceTest, getCameraType_PassNullptr)
{
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType()).Times(0);
    ASSERT_FALSE(mCameraService.getCameraType(nullptr).isOk());
}

TEST_F(CameraServiceTest, getSurface_Successful)
{
    auto retString = new std::string("test");
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockISurfaceHolder, getSurface())
        .WillOnce(Return(android::sp<android::MockSurface>{new android::MockSurface}));
    EXPECT_CALL(*mMockISurfaceHolder, getSurfaceName()).WillOnce(ReturnRef(*retString));
    ASSERT_TRUE(mCameraService.getSurface(&mSurface_aidl_return).isOk());
    delete retString;
}

TEST_F(CameraServiceTest, getSurface_Failed_ServiceActivatorNotActivated)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(false));
    EXPECT_CALL(*mMockISurfaceHolder, getSurface()).Times(0);
    EXPECT_CALL(*mMockISurfaceHolder, getSurfaceName()).Times(0);
    ASSERT_FALSE(mCameraService.getSurface(&mSurface_aidl_return).isOk());
}

TEST_F(CameraServiceTest, getSurface_Failed_PassNullptr)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockISurfaceHolder, getSurface()).Times(0);
    EXPECT_CALL(*mMockISurfaceHolder, getSurfaceName()).Times(0);
    ASSERT_FALSE(mCameraService.getSurface(nullptr).isOk());
}

TEST_F(CameraServiceTest, getSurface_Failed_SurfaceHolderIsNull)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockISurfaceHolder, getSurface()).Times(0);
    EXPECT_CALL(*mMockISurfaceHolder, getSurfaceName()).Times(0);
    mMockISurfaceHolder.reset();
    ASSERT_FALSE(mCameraService.getSurface(&mSurface_aidl_return).isOk());
}

TEST_F(CameraServiceTest, getSurface_Failed_CannotGetSurface)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockISurfaceHolder, getSurface()).WillOnce(Return(nullptr));
    EXPECT_CALL(*mMockISurfaceHolder, getSurfaceName()).Times(0);
    ASSERT_FALSE(mCameraService.getSurface(&mSurface_aidl_return).isOk());
}

TEST_F(CameraServiceTest, getDiagnostic_Successful)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    ASSERT_TRUE(mCameraService.getDiagnostic(&mIDiag_aidl_return).isOk());
}

TEST_F(CameraServiceTest, getDiagnostic_Failed_ServiceActivatorNotActivated)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(false));
    ASSERT_FALSE(mCameraService.getDiagnostic(&mIDiag_aidl_return).isOk());
}

TEST_F(CameraServiceTest, getDiagnostic_Failed_PassNullptr)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    ASSERT_FALSE(mCameraService.getDiagnostic(nullptr).isOk());
}

TEST_F(CameraServiceTest, getVideoInputStatus_Successful)
{
    EXPECT_CALL(*mMockICameraVideoInputChecker, getTargetCameraVideoInputStatus())
        .WillOnce(Return(VideoInputStatus::AVAILABLE));
    ASSERT_TRUE(mCameraService.getVideoInputStatus(&mInt_aidl_return).isOk());
    ASSERT_EQ(mInt_aidl_return, static_cast<int32_t>(VideoInputStatus::AVAILABLE));
}

TEST_F(CameraServiceTest, getVideoInputStatus_Failed_PassNullptr)
{
    EXPECT_CALL(*mMockICameraVideoInputChecker, getTargetCameraVideoInputStatus()).Times(0);
    ASSERT_FALSE(mCameraService.getVideoInputStatus(nullptr).isOk());
}

TEST_F(CameraServiceTest, getVideoInputStatus_Failed_InputCheckerIsNull)
{
    EXPECT_CALL(*mMockICameraVideoInputChecker, getTargetCameraVideoInputStatus()).Times(0);
    mMockICameraVideoInputChecker.reset();
    ASSERT_TRUE(mCameraService.getVideoInputStatus(&mInt_aidl_return).isOk());
    ASSERT_EQ(static_cast<VideoInputStatus>(mInt_aidl_return), VideoInputStatus::UNDEFINED);
}

TEST_F(CameraServiceTest, getDelaySetting_Successful_EVehicleSettingStatus_On)
{
    auto settingsVariant = SettingsVariant();
    settingsVariant.set(EVehicleSettingStatus::ON);
    EXPECT_CALL(mMockISettingsUnit, getSettingValue(_)).WillOnce(Return(settingsVariant));
    ASSERT_TRUE(mCameraService.getDelaySetting(&mBool_aidl_return).isOk());
    ASSERT_TRUE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, getDelaySetting_Successful_EVehicleSettingStatus_Off)
{
    auto settingsVariant = SettingsVariant();
    settingsVariant.set(EVehicleSettingStatus::OFF);
    EXPECT_CALL(mMockISettingsUnit, getSettingValue(_)).WillOnce(Return(settingsVariant));
    ASSERT_TRUE(mCameraService.getDelaySetting(&mBool_aidl_return).isOk());
    ASSERT_FALSE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, getDelaySetting_Successful_DelayValueIsNull)
{
    auto settingsVariant = SettingsVariant();
    EXPECT_CALL(mMockISettingsUnit, getSettingValue(_)).WillOnce(Return(settingsVariant));
    ASSERT_TRUE(mCameraService.getDelaySetting(&mBool_aidl_return).isOk());
    ASSERT_FALSE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, getDelaySetting_Failed_PassNullptr)
{
    EXPECT_CALL(mMockISettingsUnit, getSettingValue(_)).Times(0);
    ASSERT_FALSE(mCameraService.getDelaySetting(nullptr).isOk());
}

TEST_F(CameraServiceTest, setDelaySetting_Successful_On)
{
    EXPECT_CALL(mMockISettingsUnit, setSettingValue(ESettingType::DELAY, _));
    ASSERT_TRUE(mCameraService.setDelaySetting(true, &mBool_aidl_return).isOk());
    ASSERT_TRUE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, setDelaySetting_Successful_Off)
{
    EXPECT_CALL(mMockISettingsUnit, setSettingValue(ESettingType::DELAY, _));
    ASSERT_TRUE(mCameraService.setDelaySetting(false, &mBool_aidl_return).isOk());
    ASSERT_TRUE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, setDelaySetting_Failed_PassNullptr)
{
    EXPECT_CALL(mMockISettingsUnit, setSettingValue(_, _)).Times(0);
    ASSERT_FALSE(mCameraService.setDelaySetting(false, nullptr).isOk());
}

TEST_F(CameraServiceTest, getGuidelineSetting_Successful_EVehicleSettingStatus_On)
{
    auto settingsVariant = SettingsVariant();
    settingsVariant.set(EVehicleSettingStatus::ON);
    EXPECT_CALL(mMockISettingsUnit, getSettingValue(ESettingType::DYNAMIC_GUIDELINE))
        .WillOnce(Return(settingsVariant));
    ASSERT_TRUE(mCameraService.getGuidelineSetting(&mBool_aidl_return).isOk());
    ASSERT_TRUE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, getGuidelineSetting_Successful_EVehicleSettingStatus_Off)
{
    auto settingsVariant = SettingsVariant();
    settingsVariant.set(EVehicleSettingStatus::OFF);
    EXPECT_CALL(mMockISettingsUnit, getSettingValue(ESettingType::DYNAMIC_GUIDELINE))
        .WillOnce(Return(settingsVariant));
    ASSERT_TRUE(mCameraService.getGuidelineSetting(&mBool_aidl_return).isOk());
    ASSERT_FALSE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, getGuidelineSetting_Successful_DelayValueIsNull)
{
    auto settingsVariant = SettingsVariant();
    EXPECT_CALL(mMockISettingsUnit, getSettingValue(ESettingType::DYNAMIC_GUIDELINE))
        .WillOnce(Return(settingsVariant));
    ASSERT_TRUE(mCameraService.getGuidelineSetting(&mBool_aidl_return).isOk());
    ASSERT_FALSE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, getGuidelineSetting_Failed_PassNullptr)
{
    EXPECT_CALL(mMockISettingsUnit, getSettingValue(_)).Times(0);
    ASSERT_FALSE(mCameraService.getGuidelineSetting(nullptr).isOk());
}

TEST_F(CameraServiceTest, setGuidelineSetting_Successful_On)
{
    EXPECT_CALL(mMockISettingsUnit, setSettingValue(ESettingType::DYNAMIC_GUIDELINE, _));
    ASSERT_TRUE(mCameraService.setGuidelineSetting(true, &mBool_aidl_return).isOk());
    ASSERT_TRUE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, setGuidelineSetting_Successful_Off)
{
    EXPECT_CALL(mMockISettingsUnit, setSettingValue(ESettingType::DYNAMIC_GUIDELINE, _));
    ASSERT_TRUE(mCameraService.setGuidelineSetting(false, &mBool_aidl_return).isOk());
    ASSERT_TRUE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, setGuidelineSetting_Failed_PassNullptr)
{
    EXPECT_CALL(mMockISettingsUnit, setSettingValue(_, _)).Times(0);
    ASSERT_FALSE(mCameraService.setGuidelineSetting(false, nullptr).isOk());
}

TEST_F(CameraServiceTest, addSettingsListener)
{
    EXPECT_CALL(mMockISettingsUnit, addSettingsSubscriptionListener(mMockISettingsListener));
    ASSERT_TRUE(mCameraService.addSettingsListener(mMockISettingsListener).isOk());
}

TEST_F(CameraServiceTest, removeSettingsListener)
{
    EXPECT_CALL(mMockISettingsUnit, removeSettingsSubscriptionListener(mMockISettingsListener));
    ASSERT_TRUE(mCameraService.removeSettingsListener(mMockISettingsListener).isOk());
}

TEST_F(CameraServiceTest, addCameraStatusListener)
{
    ASSERT_TRUE(mCameraService.addCameraStatusListener(mMockICameraStatusListener).isOk());
}

TEST_F(CameraServiceTest, removeCameraStatusListener)
{
    ASSERT_TRUE(mCameraService.removeCameraStatusListener(mMockICameraStatusListener).isOk());
}

TEST_F(CameraServiceTest, addTrgLockOutPopUpListener)
{
    ASSERT_TRUE(mCameraService.addTrgLockOutPopUpListener(mMockITrgLockOutPopUpListener).isOk());
}

TEST_F(CameraServiceTest, removeTrgLockOutPopUpListener)
{
    ASSERT_TRUE(mCameraService.removeTrgLockOutPopUpListener(mMockITrgLockOutPopUpListener).isOk());
}

TEST_F(CameraServiceTest, addDynamicGridStatusListener)
{
    ASSERT_TRUE(mCameraService.addDynamicGridStatusListener(MockIDynamicGridStatusListener).isOk());
}

TEST_F(CameraServiceTest, removeDynamicGridStatusListener)
{
    ASSERT_TRUE(
        mCameraService.removeDynamicGridStatusListener(MockIDynamicGridStatusListener).isOk());
}

TEST_F(CameraServiceTest, addStaticGridStatusListener)
{
    ASSERT_TRUE(mCameraService.addStaticGridStatusListener(MockIStaticGridStatusListener).isOk());
}

TEST_F(CameraServiceTest, removeStaticGridStatusListener)
{
    ASSERT_TRUE(
        mCameraService.removeStaticGridStatusListener(MockIStaticGridStatusListener).isOk());
}

TEST_F(CameraServiceTest, addDTCListener)
{
    ASSERT_TRUE(mCameraService.addDTCListener(mMockIDTCListener).isOk());
}

TEST_F(CameraServiceTest, removeDTCListener)
{
    ASSERT_TRUE(mCameraService.removeDTCListener(mMockIDTCListener).isOk());
}

TEST_F(CameraServiceTest, addHatchStatusListener)
{
    ASSERT_TRUE(mCameraService.addHatchStatusListener(mMockIHatchStatusListener).isOk());
}

TEST_F(CameraServiceTest, removeHatchStatusListener)
{
    ASSERT_TRUE(mCameraService.removeHatchStatusListener(mMockIHatchStatusListener).isOk());
}

TEST_F(CameraServiceTest, addGearEngagedStatusListener)
{
    ASSERT_TRUE(
        mCameraService.addGearEngagedStatusListener(mMockIGearEngagedStatusListener).isOk());
}

TEST_F(CameraServiceTest, removeGearEngagedStatusListener)
{
    ASSERT_TRUE(
        mCameraService.removeGearEngagedStatusListener(mMockIGearEngagedStatusListener).isOk());
}

TEST_F(CameraServiceTest, getHatchOpenedStatus_Succssesful)
{
    EXPECT_CALL(mMockIHatchStatusProvider, getHatchOpenedStatus(_)).WillOnce(Return(true));
    ASSERT_TRUE(mCameraService.getHatchOpenedStatus(&mBool_aidl_return).isOk());
}

TEST_F(CameraServiceTest, getHatchOpenedStatus_Failed_StatusIsNotKnown)
{
    EXPECT_CALL(mMockIHatchStatusProvider, getHatchOpenedStatus(_)).WillOnce(Return(false));
    ASSERT_FALSE(mCameraService.getHatchOpenedStatus(&mBool_aidl_return).isOk());
}

TEST_F(CameraServiceTest, getHatchOpenedStatus_Failed_PassNullptr)
{
    EXPECT_CALL(mMockIHatchStatusProvider, getHatchOpenedStatus(_)).Times(0);
    ASSERT_FALSE(mCameraService.getHatchOpenedStatus(nullptr).isOk());
}

TEST_F(CameraServiceTest, addShiftLeverPositionListener)
{
    ASSERT_TRUE(
        mCameraService.addShiftLeverPositionListener(android::sp<IShiftLeverPositionListenerExt>())
            .isOk());
}

TEST_F(CameraServiceTest, removeShiftLeverPositionListener)
{
    ASSERT_TRUE(mCameraService
                    .removeShiftLeverPositionListener(android::sp<IShiftLeverPositionListenerExt>())
                    .isOk());
}

TEST_F(CameraServiceTest, addTRSCStatusListener)
{
    ASSERT_TRUE(mCameraService.addTRSCStatusListener(android::sp<ITRSCStatusListenerExt>()).isOk());
}

TEST_F(CameraServiceTest, removeTRSCStatusListener)
{
    ASSERT_TRUE(
        mCameraService.removeTRSCStatusListener(android::sp<ITRSCStatusListenerExt>()).isOk());
}

TEST_F(CameraServiceTest, addReverseGearStatusListener)
{
    ASSERT_TRUE(
        mCameraService.addReverseGearStatusListener(android::sp<IReverseGearStatusListenerExt>())
            .isOk());
}

TEST_F(CameraServiceTest, removeReverseGearStatusListener)
{
    ASSERT_TRUE(
        mCameraService.removeReverseGearStatusListener(android::sp<IReverseGearStatusListenerExt>())
            .isOk());
}

TEST_F(CameraServiceTest, addTouchControlListener)
{
    ASSERT_TRUE(
        mCameraService.addTouchControlListener(android::sp<ITouchControlListener>()).isOk());
}

TEST_F(CameraServiceTest, removeTouchControlListener)
{
    ASSERT_TRUE(
        mCameraService.removeTouchControlListener(android::sp<ITouchControlListener>()).isOk());
}

TEST_F(CameraServiceTest, addCameraRoleStatusListener)
{
    ASSERT_TRUE(mCameraService.addCameraRoleStatusListener(android::sp<ICameraRoleStatusListener>())
                    .isOk());
}

TEST_F(CameraServiceTest, removeCameraRoleStatusListener)
{
    ASSERT_TRUE(
        mCameraService.removeCameraRoleStatusListener(android::sp<ICameraRoleStatusListener>())
            .isOk());
}

TEST_F(CameraServiceTest, addDisplayViewListener_Successful)
{
    ASSERT_TRUE(mCameraService.addDisplayViewListener(android::sp<IDisplayViewListener>()).isOk());
}

TEST_F(CameraServiceTest, addDisplayViewListener_Failed)
{
    mMockIDisplayViewSubscription.reset();
    ASSERT_TRUE(mCameraService.addDisplayViewListener(android::sp<IDisplayViewListener>()).isOk());
}

TEST_F(CameraServiceTest, removeDisplayViewListener_Successful)
{
    ASSERT_TRUE(
        mCameraService.removeDisplayViewListener(android::sp<IDisplayViewListener>()).isOk());
}

TEST_F(CameraServiceTest, removeDisplayViewListener_Failed)
{
    mMockIDisplayViewSubscription.reset();
    ASSERT_TRUE(
        mCameraService.removeDisplayViewListener(android::sp<IDisplayViewListener>()).isOk());
}

TEST_F(CameraServiceTest, moreCamsRequestStatus_Successful_PassPressedFalse)
{
    bool pressed = false;
    EXPECT_CALL(mMockICameraDisplayModeNotifier, notifyCameraDisplayMode(_)).WillOnce(Return(true));
    ASSERT_TRUE(mCameraService.moreCamsRequestStatus(pressed).isOk());
}

TEST_F(CameraServiceTest, moreCamsRequestStatus_Failed_PassPressedTrue)
{
    bool pressed = true;
    EXPECT_CALL(mMockICameraDisplayModeNotifier, notifyCameraDisplayMode(_)).Times(0);
    ASSERT_FALSE(mCameraService.moreCamsRequestStatus(pressed).isOk());
}

TEST_F(CameraServiceTest, moreCamsRequestStatus_Failed_InvalidButtonHandler)
{
    EXPECT_CALL(mMockICameraDisplayModeNotifier, notifyCameraDisplayMode(_)).Times(0);
    mMockServiceMoreCamsButtonHandler.reset();
    ASSERT_TRUE(mCameraService.moreCamsRequestStatus(true).isOk());
}

TEST_F(CameraServiceTest, addMoreCamsStsListener_Successful)
{
    ASSERT_TRUE(
        mCameraService.addMoreCamsStsListener(android::sp<IServiceMoreCamsStsListener>()).isOk());
}

TEST_F(CameraServiceTest, addMoreCamsStsListener_Failed)
{
    mMockIServiceMoreCamsStsSubscription.reset();
    ASSERT_TRUE(
        mCameraService.addMoreCamsStsListener(android::sp<IServiceMoreCamsStsListener>()).isOk());
}

TEST_F(CameraServiceTest, removeMoreCamsStsListener_Successful)
{
    ASSERT_TRUE(mCameraService.removeMoreCamsStsListener(android::sp<IServiceMoreCamsStsListener>())
                    .isOk());
}

TEST_F(CameraServiceTest, removeMoreCamsStsListener_Failed)
{
    mMockIServiceMoreCamsStsSubscription.reset();
    ASSERT_TRUE(mCameraService.removeMoreCamsStsListener(android::sp<IServiceMoreCamsStsListener>())
                    .isOk());
}

TEST_F(CameraServiceTest, addOptionalCameraButtonPressListener_Successful)
{
    ASSERT_TRUE(
        mCameraService
            .addOptionalCameraButtonPressListener(android::sp<IOptionalCameraButtonPressListener>())
            .isOk());
}

TEST_F(CameraServiceTest, addOptionalCameraButtonPressListener_Failed)
{
    mMockIOptionalCameraButtonPressSubscription.reset();
    ASSERT_TRUE(
        mCameraService
            .addOptionalCameraButtonPressListener(android::sp<IOptionalCameraButtonPressListener>())
            .isOk());
}

TEST_F(CameraServiceTest, removeOptionalCameraButtonPressListener_Successful)
{
    ASSERT_TRUE(mCameraService
                    .removeOptionalCameraButtonPressListener(
                        android::sp<IOptionalCameraButtonPressListener>())
                    .isOk());
}

TEST_F(CameraServiceTest, removeOptionalCameraButtonPressListener_Failed)
{
    mMockIOptionalCameraButtonPressSubscription.reset();
    ASSERT_TRUE(mCameraService
                    .removeOptionalCameraButtonPressListener(
                        android::sp<IOptionalCameraButtonPressListener>())
                    .isOk());
}

TEST_F(CameraServiceTest, isTouchControlRoleChanged_Successful)
{
    EXPECT_CALL(mMockITouchControlStatusProvider, isRoleChanged()).WillOnce(Return(true));
    ASSERT_TRUE(mCameraService.isTouchControlRoleChanged(&mBool_aidl_return).isOk());
    ASSERT_TRUE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, isTouchControlRoleChanged_Failed_PassNullptr)
{
    EXPECT_CALL(mMockITouchControlStatusProvider, isRoleChanged()).Times(0);
    ASSERT_FALSE(mCameraService.isTouchControlRoleChanged(nullptr).isOk());
}

TEST_F(CameraServiceTest, isCameraRoleChanged_Successful)
{
    EXPECT_CALL(mMockICameraRoleStatusProvider, isCameraRoleChanged()).WillOnce(Return(true));
    ASSERT_TRUE(mCameraService.isCameraRoleChanged(&mBool_aidl_return).isOk());
    ASSERT_TRUE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, isCameraRoleChanged_Failed_PassNullptr)
{
    EXPECT_CALL(mMockICameraRoleStatusProvider, isCameraRoleChanged()).Times(0);
    ASSERT_FALSE(mCameraService.isCameraRoleChanged(nullptr).isOk());
}

TEST_F(CameraServiceTest, enableEngineeringMode_Successful_EMAlreadyEnabled)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIEMFacade, isEnabled()).WillOnce(Return(true));
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType()).Times(0);
    EXPECT_CALL(*mMockIEMFacade, enable()).Times(0);
    ASSERT_TRUE(mCameraService.enableEngineeringMode(&mBool_aidl_return).isOk());
    ASSERT_TRUE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, enableEngineeringMode_Successful_EMDisabled_CameraAvailble)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIEMFacade, isEnabled()).WillOnce(Return(false));
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_SVC));
    EXPECT_CALL(*mMockIEMFacade, enable()).WillOnce(Return(true));
    ASSERT_TRUE(mCameraService.enableEngineeringMode(&mBool_aidl_return).isOk());
    ASSERT_TRUE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, enableEngineeringMode_EMDisabled_CameraUnavalible)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIEMFacade, isEnabled()).WillOnce(Return(false));
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_NOCAM));
    EXPECT_CALL(*mMockIEMFacade, enable()).Times(0);
    ASSERT_TRUE(mCameraService.enableEngineeringMode(&mBool_aidl_return).isOk());
    ASSERT_FALSE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, enableEngineeringMode_CameraAvailble_CannotEnableEM)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIEMFacade, isEnabled()).WillOnce(Return(false));
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType()).WillOnce(Return(CamType::CT_SVC));
    EXPECT_CALL(*mMockIEMFacade, enable()).WillOnce(Return(false));
    ASSERT_TRUE(mCameraService.enableEngineeringMode(&mBool_aidl_return).isOk());
    ASSERT_FALSE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, enableEngineeringMode_Failed_ServiceActivatorNotActivated)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(false));
    EXPECT_CALL(*mMockIEMFacade, isEnabled()).Times(0);
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType()).Times(0);
    EXPECT_CALL(*mMockIEMFacade, enable()).Times(0);
    ASSERT_FALSE(mCameraService.enableEngineeringMode(&mBool_aidl_return).isOk());
}

TEST_F(CameraServiceTest, enableEngineeringMode_Failed_PassNullptr)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIEMFacade, isEnabled()).Times(0);
    EXPECT_CALL(mMockICameraTypeProvider, getCameraType()).Times(0);
    EXPECT_CALL(*mMockIEMFacade, enable()).Times(0);
    ASSERT_FALSE(mCameraService.enableEngineeringMode(nullptr).isOk());
}

TEST_F(CameraServiceTest, disableEngineeringMode_Successful)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    ASSERT_TRUE(mCameraService.disableEngineeringMode(&mBool_aidl_return).isOk());
    ASSERT_TRUE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, disableEngineeringMode_Failed_ServiceActivatorNotActivated)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(false));
    ASSERT_FALSE(mCameraService.disableEngineeringMode(&mBool_aidl_return).isOk());
}

TEST_F(CameraServiceTest, disableEngineeringMode_Failed_PassNullptr)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    ASSERT_FALSE(mCameraService.disableEngineeringMode(nullptr).isOk());
}

TEST_F(CameraServiceTest, getEngineeringMode_Successful_EMEnabled)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIEMFacade, isEnabled()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIEMFacade, getEngineeringMode(mEM_aidl_return));
    ASSERT_TRUE(mCameraService.getEngineeringMode(&mEM_aidl_return).isOk());
}

TEST_F(CameraServiceTest, getEngineeringMode_Failed_EMDisabled)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIEMFacade, isEnabled()).WillOnce(Return(false));
    EXPECT_CALL(*mMockIEMFacade, getEngineeringMode(mEM_aidl_return)).Times(0);
    ASSERT_FALSE(mCameraService.getEngineeringMode(&mEM_aidl_return).isOk());
    ASSERT_FALSE(mEM_aidl_return);
}

TEST_F(CameraServiceTest, getEngineeringMode_Failed_ServiceActivatorNotActivated)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(false));
    EXPECT_CALL(*mMockIEMFacade, isEnabled()).Times(0);
    EXPECT_CALL(*mMockIEMFacade, getEngineeringMode(mEM_aidl_return)).Times(0);
    ASSERT_FALSE(mCameraService.getEngineeringMode(&mEM_aidl_return).isOk());
}

TEST_F(CameraServiceTest, getEngineeringMode_Failed_PassNullptr)
{
    EXPECT_CALL(mMockICameraServiceActivator, isActivated()).WillOnce(Return(true));
    EXPECT_CALL(*mMockIEMFacade, isEnabled()).Times(0);
    EXPECT_CALL(*mMockIEMFacade, getEngineeringMode(mEM_aidl_return)).Times(0);
    ASSERT_FALSE(mCameraService.getEngineeringMode(nullptr).isOk());
}

TEST_F(CameraServiceTest, getCameraIconManager_Successful)
{
    ASSERT_TRUE(mCameraService.getCameraIconManager(&mIconManager_aidl_return).isOk());
    ASSERT_TRUE(mIconManager_aidl_return);
}

TEST_F(CameraServiceTest, getCameraIconManager_Failed_PassNullptr)
{
    ASSERT_FALSE(mCameraService.getCameraIconManager(nullptr).isOk());
}

TEST_F(CameraServiceTest, getSettingManager_Successful)
{
    EXPECT_CALL(mMockISettingsUnit, getSettingManager(mSettingsManager_aidl_return));
    ASSERT_TRUE(mCameraService.getSettingManager(&mSettingsManager_aidl_return).isOk());
}

TEST_F(CameraServiceTest, getSettingManager_Failed_PassNullptr)
{
    ASSERT_FALSE(mCameraService.getSettingManager(nullptr).isOk());
}

TEST_F(CameraServiceTest, getTouchEventManager_Successful)
{
    ASSERT_TRUE(mCameraService.getTouchEventManager(&mTouchEventManager_aidl_return).isOk());
}

TEST_F(CameraServiceTest, getTouchEventManager_Failed_PassNullptr)
{
    ASSERT_FALSE(mCameraService.getTouchEventManager(nullptr).isOk());
}

TEST_F(CameraServiceTest, isEngineeringMode_Successful)
{
    EXPECT_CALL(*mMockIEMFacade, isEnabled()).WillOnce(Return(true));
    ASSERT_TRUE(mCameraService.isEngineeringMode(&mBool_aidl_return).isOk());
    ASSERT_TRUE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, isEngineeringMode_Failed_PassNullptr)
{
    EXPECT_CALL(*mMockIEMFacade, isEnabled()).Times(0);
    ASSERT_FALSE(mCameraService.isEngineeringMode(nullptr).isOk());
}

TEST_F(CameraServiceTest, getZoomManager_Successful)
{
    EXPECT_CALL(mMockIZoomUnit, getZoomManager(mZoomManager_aidl_return));
    ASSERT_TRUE(mCameraService.getZoomManager(&mZoomManager_aidl_return).isOk());
}

TEST_F(CameraServiceTest, getZoomManager_Failed_PassNullptr)
{
    EXPECT_CALL(mMockIZoomUnit, getZoomManager(mZoomManager_aidl_return)).Times(0);
    ASSERT_FALSE(mCameraService.getZoomManager(nullptr).isOk());
}

TEST_F(CameraServiceTest, getParkingAssistanceManager_Successful)
{
    ASSERT_TRUE(
        mCameraService.getParkingAssistanceManager(&mParkingAssistanceManager_aidl_return).isOk());
}

TEST_F(CameraServiceTest, getParkingAssistanceManager_Failed_PassNullptr)
{
    ASSERT_FALSE(mCameraService.getParkingAssistanceManager(nullptr).isOk());
}

TEST_F(CameraServiceTest, getParkingAssistanceManager_Failed_ParkingAssistanceManagerIsNullptr)
{
    auto cam_service = SetUpInvalidCameraService();
    ASSERT_FALSE(
        cam_service->getParkingAssistanceManager(&mParkingAssistanceManager_aidl_return).isOk());
}

TEST_F(CameraServiceTest, isVehicleConfigurationMatch_Successful)
{
    EXPECT_CALL(*mMockIVehicleConfigurationMismatch, isVehicleConfigurationMatch())
        .WillOnce(Return(true));
    ASSERT_TRUE(mCameraService.isVehicleConfigurationMatch(&mBool_aidl_return).isOk());
    ASSERT_TRUE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, isVehicleConfigurationMatch_VehicleConfigurationMismatchIsNull)
{
    EXPECT_CALL(*mMockIVehicleConfigurationMismatch, isVehicleConfigurationMatch()).Times(0);
    mMockIVehicleConfigurationMismatch.reset();
    ASSERT_TRUE(mCameraService.isVehicleConfigurationMatch(&mBool_aidl_return).isOk());
    ASSERT_FALSE(mBool_aidl_return);
}

TEST_F(CameraServiceTest, isVehicleConfigurationMatch_Failed_PassNullptr)
{
    EXPECT_CALL(*mMockIVehicleConfigurationMismatch, isVehicleConfigurationMatch()).Times(0);
    ASSERT_FALSE(mCameraService.isVehicleConfigurationMatch(nullptr).isOk());
}

TEST_F(CameraServiceTest, getICameraOptionsManager_Successful)
{
    ASSERT_TRUE(mCameraService.getICameraOptionsManager(&mCameraOptionsManager_aidl_return).isOk());
}

TEST_F(CameraServiceTest, getICameraOptionsManager_Failed_PassNullptr)
{
    ASSERT_FALSE(mCameraService.getICameraOptionsManager(nullptr).isOk());
}

TEST_F(CameraServiceTest, getICameraOptionsManager_Failed_CameraOptionsManagerIsNullptr)
{
    auto cam_service = SetUpInvalidCameraService();
    ASSERT_FALSE(cam_service->getICameraOptionsManager(&mCameraOptionsManager_aidl_return).isOk());
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
