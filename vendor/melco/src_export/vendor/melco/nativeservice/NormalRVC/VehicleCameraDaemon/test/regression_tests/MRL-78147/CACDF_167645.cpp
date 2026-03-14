/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Camera/CameraControl/MockICameraActor.h"
#include "Camera/CameraControl/MockICameraMaintenanceCtrl.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/CameraUnit/MockICameraUnit.h"
#include "Camera/ECameraTarget.h"
#include "Camera/EventQueue/EventTypes/InternalCameraEvent.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"
#include "Camera/SwitchController/CameraSwitchController.h"
#include "Renderer/MockISurfaceRecoverStatusSubscriber.h"
using namespace testing;

namespace com::mitsubishielectric::ahu::normalrvc {

class CACDF_167645 : public Test {
public:
    CACDF_167645()
        : mUnits{{ECameraTarget::MainCam, new MockICameraUnit},
                 {ECameraTarget::OptionCam1, new MockICameraUnit},
                 {ECameraTarget::OptionCam2, new MockICameraUnit}}
        , mUnitActors{{ECameraTarget::MainCam, std::make_shared<MockICameraActor>()},
                      {ECameraTarget::OptionCam1, std::make_shared<MockICameraActor>()},
                      {ECameraTarget::OptionCam2, std::make_shared<MockICameraActor>()}}
        , mImageShownEventQueue{std::make_shared<MockIEventQueuePusher<ImageShownEvent>>()}
        , mCameraModeContext{std::make_shared<MockICameraModeContext>()}
        , mCameraSwitchController{mImageShownEventQueue, mCameraModeContext,
                                  mSurfaceRecoverStatusSubscriber}
        , mMainCameraUnit{std::unique_ptr<MockICameraUnit>(mUnits[ECameraTarget::MainCam])}
        , mSub1CameraUnit{std::unique_ptr<MockICameraUnit>(mUnits[ECameraTarget::OptionCam1])}
        , mSub2CameraUnit{std::unique_ptr<MockICameraUnit>(mUnits[ECameraTarget::OptionCam2])}
    {
    }

    std::map<ECameraTarget, MockICameraUnit*> mUnits;
    std::map<ECameraTarget, std::shared_ptr<MockICameraActor>> mUnitActors;
    std::shared_ptr<MockIEventQueuePusher<ImageShownEvent>> mImageShownEventQueue;
    std::shared_ptr<MockICameraModeContext> mCameraModeContext;
    MockISurfaceRecoverStatusSubscriber mSurfaceRecoverStatusSubscriber;
    CameraSwitchController mCameraSwitchController;
    std::unique_ptr<MockICameraUnit> mMainCameraUnit;
    std::unique_ptr<MockICameraUnit> mSub1CameraUnit;
    std::unique_ptr<MockICameraUnit> mSub2CameraUnit;
};

TEST_F(
    CACDF_167645,
    SvcShiftLeverReverseIgnRunIgnOffIgnRun_SwitchToSubCamera_CloseCameraByXButton_ShouldReturnToSvc)
{
    // Set main camera SVC and Option cameras
    mCameraSwitchController.putCamera(ECameraTarget::MainCam, std::move(mMainCameraUnit));
    mCameraSwitchController.putCamera(ECameraTarget::OptionCam1, std::move(mSub1CameraUnit));
    mCameraSwitchController.putCamera(ECameraTarget::OptionCam2, std::move(mSub2CameraUnit));

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraType())
        .WillRepeatedly(Return(CamType::CT_SVC));
    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], getCameraType())
        .WillRepeatedly(Return(CamType::CT_NOCAM));
    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam2], getCameraType())
        .WillRepeatedly(Return(CamType::CT_NOCAM));

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraOptionType())
        .WillRepeatedly(Return(EOptionCamType::OC_NONE));
    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], getCameraOptionType())
        .WillRepeatedly(Return(EOptionCamType::OC_TRAILER));
    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam2], getCameraOptionType())
        .WillRepeatedly(Return(EOptionCamType::OC_AUX2));
    EXPECT_CALL(*mCameraModeContext, isAutoModeActivated()).WillRepeatedly(Return(true));

    // prepare cameras start
    auto camsysActor = mCameraSwitchController.getCameraActor(CameraMode::CAM_SYS);
    auto camignActor = mCameraSwitchController.getCameraActor(CameraMode::CAM_IGN);

    std::shared_ptr<MockICameraActor> camsysUnitActor = std::make_shared<MockICameraActor>();
    std::shared_ptr<MockICameraActor> camignUnitActor = std::make_shared<MockICameraActor>();

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::CAM_SYS))
        .WillRepeatedly(Return(camsysUnitActor));

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::CAM_IGN))
        .WillRepeatedly(Return(camignUnitActor));

    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], getCameraActor(CameraMode::CAM_SYS))
        .WillRepeatedly(Return(camsysUnitActor));

    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], getCameraActor(CameraMode::CAM_IGN))
        .WillRepeatedly(Return(camignUnitActor));

    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam2], getCameraActor(CameraMode::CAM_SYS))
        .WillRepeatedly(Return(camsysUnitActor));

    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam2], getCameraActor(CameraMode::CAM_IGN))
        .WillRepeatedly(Return(camignUnitActor));

    EXPECT_CALL(*camsysUnitActor, enable()).WillRepeatedly(Return(true));
    EXPECT_CALL(*camignUnitActor, enable()).WillRepeatedly(Return(true));
    EXPECT_CALL(*camignUnitActor, disable()).WillRepeatedly(Return(true));

    EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], enable()).WillRepeatedly(Return(true));

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::REVERSE))
        .WillRepeatedly(Return(mUnitActors[ECameraTarget::MainCam]));

    camsysActor->enable();
    camignActor->enable();

    // start main camera by reverse
    auto reverseActor = mCameraSwitchController.getCameraActor(CameraMode::REVERSE);

    reverseActor->enable();

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], showSurface()).WillOnce(Return(true));

    EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::MainCam));

    EXPECT_EQ(ECameraTarget::MainCam, mCameraSwitchController.getTargetCamera());

    // in current implementation after ECameraUpdated received the mIsDrvcCameraStarted flag
    // was not updated so we need to emulate receiving this event to check if fix works

    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraUpdatedTarget, ECameraTarget::MainCam));

    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));

    // stop Main camera after ignition bacome IGN_ACC

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::CAM_IGN))
        .WillRepeatedly(Return(mUnitActors[ECameraTarget::MainCam]));

    EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], disable()).WillOnce(Return(true));
    auto ignitionActor = mCameraSwitchController.getCameraActor(CameraMode::CAM_IGN);

    ignitionActor->disable();

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], isSurfaceVisible()).WillOnce(Return(true));
    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], hideSurface()).WillOnce(Return(true));
    EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::NONE));

    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));

    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageHidden, ECameraTarget::MainCam));

    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));

    // start Main camera after ignition became IGN_RUN
    reverseActor->enable();

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], showSurface()).WillOnce(Return(true));

    EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::MainCam));

    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));

    // lunch sub-camera from SVC
    ECameraTarget nextOption;
    for (auto& it : mUnits) {
        if (it.first != ECameraTarget::MainCam) {
            EXPECT_CALL(*it.second, getCameraActor(CameraMode::MANUAL))
                .WillOnce(Return(mUnitActors[it.first]));

            if (it.first != ECameraTarget::OptionCam1)
                nextOption = it.first;
        }
    }

    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], getCameraActor(CameraMode::SUSPEND))
        .WillOnce(Return(mUnitActors[ECameraTarget::OptionCam1]));

    EXPECT_CALL(*mUnitActors[ECameraTarget::OptionCam1], disable()).WillRepeatedly(Return(false));

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::SUSPEND))
        .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));

    EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], enable()).WillOnce(Return(true));

    EXPECT_CALL(*mUnitActors[ECameraTarget::OptionCam1], enable()).WillOnce(Return(true));
    EXPECT_CALL(*mUnitActors[nextOption], disable()).WillOnce(Return(true));

    // show sub1 camera
    mCameraSwitchController.setTargetCamera(ECameraTarget::OptionCam1, CameraMode::MANUAL);

    EXPECT_EQ(ECameraTarget::OptionCam1, mCameraSwitchController.getTargetCamera());

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], hideSurface()).WillOnce(Return(true));
    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], showSurface()).WillOnce(Return(true));

    EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::OptionCam1));

    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::OptionCam1));

    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::OptionCam1));

    // close sub camera using X button
    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::SUSPEND))
        .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));

    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], getCameraActor(CameraMode::SUSPEND))
        .WillOnce(Return(mUnitActors[ECameraTarget::OptionCam1]));

    EXPECT_CALL(*mUnitActors[ECameraTarget::OptionCam1], enable()).WillOnce(Return(true));
    EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], disable()).WillOnce(Return(true));

    mCameraSwitchController.stopCurrentCamera();

    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], hideSurface()).WillOnce(Return(true));

    // check if Main Camera is shown
    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], showSurface()).WillOnce(Return(true));

    EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::MainCam));

    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageHidden, ECameraTarget::OptionCam1));
    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::OptionCam1));
    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
