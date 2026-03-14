/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Camera/ECameraTarget.h"
#include "Camera/EventHandler/ImageShown/CameraImageShownHandler.h"
#include "Camera/SwitchController/CameraSwitchController.h"

#include "Camera/CameraControl/MockICameraActor.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/CameraUnit/MockICameraUnit.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"
#include "Renderer/MockISurfaceRecoverStatusSubscriber.h"
namespace com::mitsubishielectric::ahu::normalrvc {

class CACDF_165640 : public ::testing::Test {
public:
    CACDF_165640()
        : mEventQueuePusherPtr{new MockIEventQueuePusher<ImageShownEvent>()}
        , mEventQueuePusher{std::shared_ptr<IEventQueuePusher<ImageShownEvent>>(
              mEventQueuePusherPtr)}
        , mCameraSwitchController{mEventQueuePusher, mCameraModeContext,
                                  mSurfaceRecoverStatusSubscriber}
        , mMainCameraActorManual{std::make_shared<MockICameraActor>()}
        , mSub1CameraActorManual{std::make_shared<MockICameraActor>()}
        , mMainCameraActorSuspend{std::make_shared<MockICameraActor>()}
        , mSub1CameraActorSuspend{std::make_shared<MockICameraActor>()}
    {
    }

    MockIEventQueuePusher<ImageShownEvent>* mEventQueuePusherPtr;
    std::shared_ptr<IEventQueuePusher<ImageShownEvent>> mEventQueuePusher;
    std::shared_ptr<MockICameraModeContext> mCameraModeContext{
        std::make_shared<MockICameraModeContext>()};
    MockISurfaceRecoverStatusSubscriber mSurfaceRecoverStatusSubscriber;
    CameraSwitchController mCameraSwitchController;

    std::shared_ptr<MockICameraActor> mMainCameraActorManual;
    std::shared_ptr<MockICameraActor> mSub1CameraActorManual;

    std::shared_ptr<MockICameraActor> mMainCameraActorSuspend;
    std::shared_ptr<MockICameraActor> mSub1CameraActorSuspend;
};

TEST_F(CACDF_165640, SvcBlueScreen)
{
    using namespace testing;

    auto mainCameraUnitPtr = new MockICameraUnit();
    auto mainCameraUnit = std::unique_ptr<ICameraUnit>(mainCameraUnitPtr);

    auto optionalCameraUnitPtr = new MockICameraUnit();
    auto optionalCameraUnit = std::unique_ptr<ICameraUnit>(optionalCameraUnitPtr);

    EXPECT_CALL(*mainCameraUnitPtr, getCameraActor(CameraMode::MANUAL))
        .WillOnce(Return(mMainCameraActorManual));

    EXPECT_CALL(*mainCameraUnitPtr, getCameraActor(CameraMode::SUSPEND))
        .WillRepeatedly(Return(mMainCameraActorSuspend));

    EXPECT_CALL(*optionalCameraUnitPtr, getCameraActor(CameraMode::MANUAL))
        .WillOnce(Return(mSub1CameraActorManual));

    EXPECT_CALL(*optionalCameraUnitPtr, getCameraActor(CameraMode::SUSPEND))
        .WillRepeatedly(Return(mSub1CameraActorSuspend));

    EXPECT_CALL(*mainCameraUnitPtr, getCameraType()).WillRepeatedly(Return(CamType::CT_SVC));
    EXPECT_CALL(*optionalCameraUnitPtr, getCameraOptionType())
        .WillRepeatedly(Return(EOptionCamType::OC_AUX1));

    mCameraSwitchController.putCamera(ECameraTarget::MainCam, std::move(mainCameraUnit));
    mCameraSwitchController.putCamera(ECameraTarget::OptionCam1, std::move(optionalCameraUnit));

    EXPECT_CALL(*mMainCameraActorSuspend, enable()).WillOnce(Return(true)).RetiresOnSaturation();
    EXPECT_CALL(*mSub1CameraActorSuspend, disable()).WillOnce(Return(false));
    EXPECT_CALL(*mSub1CameraActorManual, enable()).WillOnce(Return(true));

    EXPECT_CALL(*optionalCameraUnitPtr, showSurface()).WillOnce(Return(true));
    mCameraSwitchController.setTargetCamera(ECameraTarget::OptionCam1, CameraMode::MANUAL);

    mCameraSwitchController.onCameraEvent(
        {ECameraEvent::ECameraActivatedManually, ECameraTarget::OptionCam1});

    mCameraSwitchController.onCameraEvent(
        {ECameraEvent::ECameraStarted, ECameraTarget::OptionCam1});

    mCameraSwitchController.onCameraEvent(
        {ECameraEvent::ECameraImageShown, ECameraTarget::OptionCam1});

    // start svc
    EXPECT_CALL(*mMainCameraActorSuspend, disable()).WillOnce(Return(true));
    EXPECT_CALL(*mSub1CameraActorSuspend, enable()).WillOnce(Return(true));

    EXPECT_CALL(*optionalCameraUnitPtr, hideSurface()).WillOnce(Return(true));
    EXPECT_CALL(*mainCameraUnitPtr, showSurface()).WillOnce(Return(true));

    mCameraSwitchController.setTargetCamera(ECameraTarget::MainCam, CameraMode::MANUAL);

    mCameraSwitchController.onCameraEvent({ECameraEvent::ECameraActivated, ECameraTarget::MainCam});

    mCameraSwitchController.onCameraEvent(
        {ECameraEvent::ECameraDeactivated, ECameraTarget::OptionCam1});

    mCameraSwitchController.onCameraEvent(
        {ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam});

    mCameraSwitchController.onCameraEvent({ECameraEvent::ECameraStarted, ECameraTarget::MainCam});

    mCameraSwitchController.onCameraEvent(
        {ECameraEvent::ECameraStopped, ECameraTarget::OptionCam1});

    mCameraSwitchController.onCameraEvent(
        {ECameraEvent::ECameraImageShown, ECameraTarget::MainCam});
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
