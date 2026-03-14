/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include <gtest/gtest.h>

#include "Camera/CameraControl/MockICameraActor.h"
#include "Camera/CameraControl/MockICameraModeContext.h"
#include "Camera/CameraUnit/MockICameraUnit.h"
#include "Camera/ECameraTarget.h"
#include "Camera/EventQueue/EventTypes/InternalCameraEvent.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"
#include "Camera/SwitchController/CameraSwitchController.h"
#include "Renderer/MockISurfaceRecoverStatusSubscriber.h"
namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace testing;

class CACDF_149844 : public Test {
public:
    CACDF_149844()
        : mUnits{{ECameraTarget::MainCam, new MockICameraUnit},
                 {ECameraTarget::OptionCam1, new MockICameraUnit},
                 {ECameraTarget::OptionCam2, new MockICameraUnit}}
        , mUnitActors{{ECameraTarget::MainCam, std::make_shared<MockICameraActor>()},
                      {ECameraTarget::OptionCam1, std::make_shared<MockICameraActor>()},
                      {ECameraTarget::OptionCam2, std::make_shared<MockICameraActor>()}}
        , mImageShownEventQueue{std::make_shared<MockIEventQueuePusher<ImageShownEvent>>()}
        , mCameraSwitchController{mImageShownEventQueue, mCameraModeContext,
                                  mSurfaceRecoverStatusSubscriber}
        , mMainCameraUnit{std::unique_ptr<MockICameraUnit>(mUnits[ECameraTarget::MainCam])}
        , mSub1CameraUnit{std::unique_ptr<MockICameraUnit>(mUnits[ECameraTarget::OptionCam1])}
        , mSub2CameraUnit{std::unique_ptr<MockICameraUnit>(mUnits[ECameraTarget::OptionCam2])}

    {
    }

    void setUpCameras(CamType mainCam, EOptionCamType firstSub, EOptionCamType secondSub)
    {
        mCameraSwitchController.putCamera(ECameraTarget::MainCam, std::move(mMainCameraUnit));
        mCameraSwitchController.putCamera(ECameraTarget::OptionCam1, std::move(mSub1CameraUnit));
        mCameraSwitchController.putCamera(ECameraTarget::OptionCam2, std::move(mSub2CameraUnit));

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraType())
            .WillRepeatedly(Return(mainCam));
        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], getCameraType())
            .WillRepeatedly(Return(CamType::CT_NOCAM));
        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam2], getCameraType())
            .WillRepeatedly(Return(CamType::CT_NOCAM));

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraOptionType())
            .WillRepeatedly(Return(EOptionCamType::OC_NONE));
        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], getCameraOptionType())
            .WillRepeatedly(Return(firstSub));
        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam2], getCameraOptionType())
            .WillRepeatedly(Return(secondSub));
    }

    void doStartCameraSystem()
    {
        auto camsysActor = mCameraSwitchController.getCameraActor(CameraMode::CAM_SYS);
        auto camignActor = mCameraSwitchController.getCameraActor(CameraMode::CAM_IGN);

        std::shared_ptr<MockICameraActor> camsysUnitActor = std::make_shared<MockICameraActor>();
        std::shared_ptr<MockICameraActor> camignUnitActor = std::make_shared<MockICameraActor>();

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::CAM_SYS))
            .WillOnce(Return(camsysUnitActor));

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::CAM_IGN))
            .WillOnce(Return(camignUnitActor));

        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], getCameraActor(CameraMode::CAM_SYS))
            .WillOnce(Return(camsysUnitActor));

        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], getCameraActor(CameraMode::CAM_IGN))
            .WillOnce(Return(camignUnitActor));

        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam2], getCameraActor(CameraMode::CAM_SYS))
            .WillOnce(Return(camsysUnitActor));

        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam2], getCameraActor(CameraMode::CAM_IGN))
            .WillOnce(Return(camignUnitActor));

        EXPECT_CALL(*camsysUnitActor, enable()).WillRepeatedly(Return(true));
        EXPECT_CALL(*camignUnitActor, enable()).WillRepeatedly(Return(true));

        camsysActor->enable();
        camignActor->enable();
    }

    void startMainCamBlueScreenByVideoInputStatus(CameraMode mode)
    {
        auto actor = mCameraSwitchController.getCameraActor(mode);

        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], enable()).WillRepeatedly(Return(true));

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(mode))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));

        actor->enable();  // Manual Actor

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], showSurface()).WillOnce(Return(true));

        EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::MainCam));

        EXPECT_EQ(ECameraTarget::MainCam, mCameraSwitchController.getTargetCamera());

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam));

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], showSurface()).Times(0);

        mCameraSwitchController.onCameraEvent(InternalCameraEvent(
            ECameraEvent::ECameraStopStartMaintenanceIsSuccessful, ECameraTarget::MainCam));
    }

    void setUpSequence()
    {
        setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_CHMSL);
        doStartCameraSystem();
        startMainCamBlueScreenByVideoInputStatus(CameraMode::MANUAL);
    }

protected:
    std::map<ECameraTarget, MockICameraUnit*> mUnits;
    std::map<ECameraTarget, std::shared_ptr<MockICameraActor>> mUnitActors;

    std::shared_ptr<MockIEventQueuePusher<ImageShownEvent>> mImageShownEventQueue;
    std::shared_ptr<MockICameraModeContext> mCameraModeContext{
        std::make_shared<MockICameraModeContext>()};
    MockISurfaceRecoverStatusSubscriber mSurfaceRecoverStatusSubscriber;
    CameraSwitchController mCameraSwitchController;

private:
    std::unique_ptr<MockICameraUnit> mMainCameraUnit;
    std::unique_ptr<MockICameraUnit> mSub1CameraUnit;
    std::unique_ptr<MockICameraUnit> mSub2CameraUnit;
};

TEST_F(CACDF_149844, sequence) { setUpSequence(); }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
