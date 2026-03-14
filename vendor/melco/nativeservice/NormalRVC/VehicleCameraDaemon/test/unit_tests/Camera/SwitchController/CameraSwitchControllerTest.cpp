/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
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

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

class CameraSwitchControllerTest : public Test {
public:
    CameraSwitchControllerTest()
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

    void startDrvcCamera(CameraMode mode)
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
            InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));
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
    }

    void stopMainCameraManually()
    {
        for (auto& it : mUnits) {
            EXPECT_CALL(*mUnits[it.first], getCameraActor(CameraMode::MANUAL))
                .WillOnce(Return(mUnitActors[it.first]));
            EXPECT_CALL(*mUnitActors[it.first], disable()).WillOnce(Return(true));
        }

        mCameraSwitchController.stopCurrentCamera();
        auto manualactor = mCameraSwitchController.getCameraActor(CameraMode::MANUAL);
        manualactor->disable();

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], isSurfaceVisible()).WillOnce(Return(true));
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], hideSurface()).WillOnce(Return(true));
        EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::NONE));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageHidden, ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));
    }

    void stopMainCameraAutomatically(ECameraTarget shownCamera)
    {
        for (auto& it : mUnits) {
            if (it.first != ECameraTarget::MainCam) {
                EXPECT_CALL(*it.second, getCameraActor(CameraMode::MANUAL))
                    .WillOnce(Return(mUnitActors[it.first]));

                EXPECT_CALL(*mUnitActors[it.first], disable()).WillOnce(Return(true));
            }
        }

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::REVERSE))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));

        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], disable()).WillOnce(Return(true));

        auto manualactor = mCameraSwitchController.getCameraActor(CameraMode::REVERSE);
        manualactor->disable();

        EXPECT_CALL(*mUnits[shownCamera], isSurfaceVisible()).WillOnce(Return(true));
        EXPECT_CALL(*mUnits[shownCamera], hideSurface()).WillOnce(Return(true));
        EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::NONE));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraDeactivated, ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageHidden, shownCamera));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, shownCamera));
    }

    void pressOptionCameraOnAppDrawer(ECameraTarget optionCam)
    {
        ECameraTarget nextOption;

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::SUSPEND))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));

        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], enable()).WillOnce(Return(true));

        EXPECT_CALL(*mUnits[optionCam], getCameraActor(CameraMode::SUSPEND))
            .WillOnce(Return(mUnitActors[optionCam]));

        EXPECT_CALL(*mUnitActors[optionCam], disable()).WillRepeatedly(Return(false));

        for (auto& it : mUnits) {
            if (it.first != ECameraTarget::MainCam) {
                EXPECT_CALL(*it.second, getCameraActor(CameraMode::MANUAL))
                    .WillOnce(Return(mUnitActors[it.first]));

                if (it.first != optionCam)
                    nextOption = it.first;
            }
        }

        EXPECT_CALL(*mUnitActors[optionCam], enable()).WillOnce(Return(true));
        EXPECT_CALL(*mUnitActors[nextOption], disable()).WillOnce(Return(true));

        // show sub1 camera
        mCameraSwitchController.setTargetCamera(optionCam, CameraMode::MANUAL);

        EXPECT_EQ(optionCam, mCameraSwitchController.getTargetCamera());

        EXPECT_CALL(*mUnits[optionCam], showSurface()).WillOnce(Return(true));

        EXPECT_CALL(*mImageShownEventQueue, putEvent(optionCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraActivatedManually, optionCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, optionCam));

        mCameraSwitchController.onCameraEvent({ECameraEvent::ECameraInputUnavailable, optionCam});

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageShown, optionCam));
    }

    void pressOptionCameraOnOptionCameraImage(ECameraTarget optionCam)
    {
        ECameraTarget prevOption;

        for (auto& it : mUnits) {
            if (it.first != ECameraTarget::MainCam) {
                EXPECT_CALL(*it.second, getCameraActor(CameraMode::MANUAL))
                    .WillOnce(Return(mUnitActors[it.first]));

                if (it.first != optionCam)
                    prevOption = it.first;
            }
        }

        EXPECT_CALL(*mUnits[optionCam], getCameraActor(CameraMode::SUSPEND))
            .WillOnce(Return(mUnitActors[optionCam]));

        EXPECT_CALL(*mUnitActors[optionCam], disable()).WillRepeatedly(Return(false));

        EXPECT_CALL(*mUnitActors[optionCam], enable()).WillOnce(Return(true));
        EXPECT_CALL(*mUnitActors[prevOption], disable()).WillOnce(Return(true));

        {
            ::testing::InSequence s;

            EXPECT_CALL(*mUnits[optionCam], showSurface()).WillOnce(Return(true));
            EXPECT_CALL(*mUnits[prevOption], hideSurface()).WillOnce(Return(true));
        }
        EXPECT_CALL(*mImageShownEventQueue, putEvent(optionCam));

        // show sub1 camera
        mCameraSwitchController.setTargetCamera(optionCam, CameraMode::MANUAL);

        EXPECT_EQ(optionCam, mCameraSwitchController.getTargetCamera());

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraActivatedManually, optionCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraDeactivated, prevOption));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, prevOption));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, optionCam));

        mCameraSwitchController.onCameraEvent({ECameraEvent::ECameraInputAvailable, optionCam});

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageShown, optionCam));
    }

    void pressOptionCameraOnOptionCameraImage_blueScreen(ECameraTarget optionCam)
    {
        ECameraTarget prevOption;

        for (auto& it : mUnits) {
            if (it.first != ECameraTarget::MainCam) {
                EXPECT_CALL(*it.second, getCameraActor(CameraMode::MANUAL))
                    .WillOnce(Return(mUnitActors[it.first]));

                if (it.first != optionCam)
                    prevOption = it.first;
            }
        }

        EXPECT_CALL(*mUnits[optionCam], getCameraActor(CameraMode::SUSPEND))
            .WillOnce(Return(mUnitActors[optionCam]));

        EXPECT_CALL(*mUnitActors[optionCam], disable()).WillRepeatedly(Return(false));

        EXPECT_CALL(*mUnitActors[optionCam], enable()).WillOnce(Return(true));
        EXPECT_CALL(*mUnitActors[prevOption], disable()).WillOnce(Return(true));

        {
            ::testing::InSequence s;

            EXPECT_CALL(*mUnits[optionCam], showSurface()).WillOnce(Return(true));
            EXPECT_CALL(*mUnits[prevOption], hideSurface()).WillOnce(Return(true));
        }
        EXPECT_CALL(*mImageShownEventQueue, putEvent(optionCam));

        mCameraSwitchController.setTargetCamera(optionCam, CameraMode::MANUAL);

        EXPECT_EQ(optionCam, mCameraSwitchController.getTargetCamera());

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraActivatedManually, optionCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraDeactivated, prevOption));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, prevOption));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, optionCam));

        mCameraSwitchController.onCameraEvent({ECameraEvent::ECameraInputUnavailable, optionCam});

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageShown, optionCam));
    }

    void pressOptionCameraOnDrvcCameraImage(ECameraTarget optionCam)
    {
        ECameraTarget nextOption;
        for (auto& it : mUnits) {
            if (it.first != ECameraTarget::MainCam) {
                EXPECT_CALL(*it.second, getCameraActor(CameraMode::MANUAL))
                    .WillOnce(Return(mUnitActors[it.first]));

                if (it.first != optionCam)
                    nextOption = it.first;
            }
        }

        EXPECT_CALL(*mUnits[optionCam], getCameraActor(CameraMode::SUSPEND))
            .WillOnce(Return(mUnitActors[optionCam]));

        EXPECT_CALL(*mUnitActors[optionCam], disable()).WillRepeatedly(Return(false));

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::SUSPEND))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));

        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], enable()).WillOnce(Return(true));

        EXPECT_CALL(*mUnitActors[optionCam], enable()).WillOnce(Return(true));
        EXPECT_CALL(*mUnitActors[nextOption], disable()).WillOnce(Return(true));

        // show sub1 camera
        mCameraSwitchController.setTargetCamera(optionCam, CameraMode::MANUAL);

        EXPECT_EQ(optionCam, mCameraSwitchController.getTargetCamera());

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], hideSurface()).WillOnce(Return(true));

        EXPECT_CALL(*mUnits[optionCam], showSurface()).WillOnce(Return(true));

        EXPECT_CALL(*mImageShownEventQueue, putEvent(optionCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, optionCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageShown, optionCam));
    }

    void pressOptionCameraOnArvcCameraImage()
    {
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::SUSPEND))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));

        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], getCameraActor(CameraMode::MANUAL))
            .WillOnce(Return(mUnitActors[ECameraTarget::OptionCam1]));

        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], getCameraActor(CameraMode::SUSPEND))
            .WillOnce(Return(mUnitActors[ECameraTarget::OptionCam1]));

        EXPECT_CALL(*mUnitActors[ECameraTarget::OptionCam1], disable())
            .WillRepeatedly(Return(false));

        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam2], getCameraActor(CameraMode::MANUAL))
            .WillOnce(Return(nullptr));

        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], enable()).WillOnce(Return(true));
        EXPECT_CALL(*mUnitActors[ECameraTarget::OptionCam1], enable()).WillOnce(Return(true));

        // show sub1 camera
        mCameraSwitchController.setTargetCamera(ECameraTarget::OptionCam1, CameraMode::MANUAL);

        EXPECT_EQ(ECameraTarget::OptionCam1, mCameraSwitchController.getTargetCamera());

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], hideSurface()).WillOnce(Return(true));
        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], showSurface()).WillOnce(Return(true));

        EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::OptionCam1));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageHidden, ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::OptionCam1));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::OptionCam1));
    }

    void startDrvcCameraOnOptionalCameraImage(ECameraTarget optionCam, CameraMode mode)
    {
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::SUSPEND))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(mode))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));

        EXPECT_CALL(*mUnits[optionCam], getCameraActor(CameraMode::SUSPEND))
            .WillOnce(Return(mUnitActors[optionCam]));

        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], enable()).WillOnce(Return(true));
        EXPECT_CALL(*mUnitActors[optionCam], enable()).WillOnce(Return(true));
        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], disable()).WillOnce(Return(true));

        mCameraSwitchController.setTargetCamera(ECameraTarget::MainCam, mode);

        EXPECT_EQ(ECameraTarget::MainCam, mCameraSwitchController.getTargetCamera());

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], showSurface()).WillOnce(Return(true));

        EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::MainCam));

        EXPECT_CALL(*mUnits[optionCam], hideSurface()).WillRepeatedly(Return(true));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageHidden, optionCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, optionCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));
    }

    void startArvcCameraOnOptionalCameraImage(ECameraTarget optionCam, CameraMode mode)
    {
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::SUSPEND))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(mode))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));

        EXPECT_CALL(*mUnits[optionCam], getCameraActor(CameraMode::MANUAL))
            .WillOnce(Return(mUnitActors[optionCam]));

        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], enable()).WillOnce(Return(true));
        EXPECT_CALL(*mUnitActors[optionCam], disable()).WillOnce(Return(true));
        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], disable()).WillOnce(Return(true));

        mCameraSwitchController.setTargetCamera(ECameraTarget::MainCam, mode);

        EXPECT_EQ(ECameraTarget::MainCam, mCameraSwitchController.getTargetCamera());

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], showSurface()).WillOnce(Return(true));

        EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::MainCam));

        EXPECT_CALL(*mUnits[optionCam], hideSurface()).WillRepeatedly(Return(true));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageHidden, optionCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, optionCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));
    }

    void pressXButtonOnChmslCameraScreen(ECameraTarget optCamera)
    {
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::MANUAL))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));
        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], disable()).WillOnce(Return(true));
        EXPECT_CALL(*mUnits[optCamera], getCameraActor(CameraMode::MANUAL))
            .WillOnce(Return(mUnitActors[optCamera]));
        EXPECT_CALL(*mUnitActors[optCamera], disable()).WillOnce(Return(true));

        mCameraSwitchController.stopCurrentCamera();

        // camera hidden before
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], isSurfaceVisible()).WillOnce(Return(false));

        EXPECT_CALL(*mUnits[optCamera], isSurfaceVisible()).WillOnce(Return(true));
        EXPECT_CALL(*mUnits[optCamera], hideSurface()).WillOnce(Return(true));
        EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::NONE));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageHidden, optCamera));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, optCamera));
    }

    void pressXButtonOnAuxCameraScreenWhenItActivatedFromAppDrawer(ECameraTarget optionCam)
    {
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::MANUAL))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));
        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], disable()).WillOnce(Return(true));
        EXPECT_CALL(*mUnits[optionCam], getCameraActor(CameraMode::MANUAL))
            .WillOnce(Return(mUnitActors[optionCam]));
        EXPECT_CALL(*mUnitActors[optionCam], disable()).WillOnce(Return(true));

        mCameraSwitchController.stopCurrentCamera();

        EXPECT_CALL(*mUnits[optionCam], isSurfaceVisible()).WillOnce(Return(true));
        EXPECT_CALL(*mUnits[optionCam], hideSurface()).WillOnce(Return(true));
        EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::NONE));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageHidden, optionCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, optionCam));
    }

    void pressXButtonOnAuxCameraScreenWhenItActivatedFromDrvcCameraScreen(ECameraTarget optionCam)
    {
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::SUSPEND))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));

        EXPECT_CALL(*mUnits[optionCam], getCameraActor(CameraMode::SUSPEND))
            .WillOnce(Return(mUnitActors[optionCam]));

        EXPECT_CALL(*mUnitActors[optionCam], enable()).WillOnce(Return(true));
        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], disable()).WillOnce(Return(true));

        mCameraSwitchController.stopCurrentCamera();

        EXPECT_CALL(*mUnits[optionCam], hideSurface()).WillOnce(Return(true));
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], showSurface()).WillOnce(Return(true));

        EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageHidden, optionCam));
        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, optionCam));
        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));
    }

    void pressXButtonOnAuxCameraScreenWhenItActivatedFromArvcCameraScreen()
    {
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(CameraMode::SUSPEND))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));

        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], getCameraActor(CameraMode::MANUAL))
            .WillOnce(Return(mUnitActors[ECameraTarget::OptionCam1]));

        EXPECT_CALL(*mUnitActors[ECameraTarget::OptionCam1], disable()).WillOnce(Return(true));
        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], disable()).WillOnce(Return(true));

        mCameraSwitchController.stopCurrentCamera();

        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], hideSurface()).WillOnce(Return(true));
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], showSurface()).WillOnce(Return(true));

        EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageHidden, ECameraTarget::OptionCam1));
        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, ECameraTarget::OptionCam1));
        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));
    }

    void pressXButtonOnAuxCameraScreenWhenActivatedFromChmslOrTrailerCameraScreen(
        ECameraTarget optionCam)
    {
        ECameraTarget nextOption;

        for (auto& it : mUnits) {
            if (it.first != ECameraTarget::MainCam) {
                EXPECT_CALL(*it.second, getCameraActor(CameraMode::MANUAL))
                    .WillOnce(Return(mUnitActors[it.first]));

                if (it.first != optionCam)
                    nextOption = it.first;
            }
        }

        EXPECT_CALL(*mUnitActors[optionCam], disable()).WillOnce(Return(true));
        EXPECT_CALL(*mUnitActors[nextOption], enable()).WillOnce(Return(true));

        mCameraSwitchController.stopCurrentCamera();

        EXPECT_CALL(*mUnits[optionCam], hideSurface()).WillOnce(Return(true));
        EXPECT_CALL(*mUnits[nextOption], showSurface()).WillOnce(Return(true));

        EXPECT_CALL(*mImageShownEventQueue, putEvent(nextOption));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageHidden, optionCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStopped, optionCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, nextOption));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageShown, nextOption));
    }

    void startArvcCamera(CameraMode mode)
    {
        auto actor = mCameraSwitchController.getCameraActor(mode);

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(mode))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));

        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], enable()).WillRepeatedly(Return(true));

        actor->enable();  // Manual Actor

        EXPECT_EQ(ECameraTarget::MainCam, mCameraSwitchController.getTargetCamera());

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], showSurface()).WillOnce(Return(true));

        EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));
    }

    void startMainCameraIgnOn()
    {
        CameraMode mode{CameraMode::REVERSE};

        auto actor = mCameraSwitchController.getCameraActor(mode);

        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], enable()).WillRepeatedly(Return(true));

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], getCameraActor(mode))
            .WillOnce(Return(mUnitActors[ECameraTarget::MainCam]));

        EXPECT_CALL(*mUnitActors[ECameraTarget::MainCam], disable()).WillRepeatedly(Return(false));

        actor->enable();  // Manual Actor

        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], showSurface()).WillOnce(Return(true));

        EXPECT_CALL(*mImageShownEventQueue, putEvent(ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraUpdatedTarget, ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraOpened, ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));

        mCameraSwitchController.onCameraEvent(
            InternalCameraEvent(ECameraEvent::ECameraImageShown, ECameraTarget::MainCam));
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

// Sequence of Camera Detection
TEST_F(CameraSwitchControllerTest, OpenCameras)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_CHMSL, EOptionCamType::OC_AUX2);

    {
        InSequence seq;
        EXPECT_CALL(*mUnits[ECameraTarget::MainCam], open());
        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], open());
        EXPECT_CALL(*mUnits[ECameraTarget::OptionCam2], open());
    }

    EXPECT_EQ(mCameraSwitchController.getCameraOpenStatus(ECameraTarget::MainCam),
              ECameraStatus::Closed);
    EXPECT_EQ(mCameraSwitchController.getCameraOpenStatus(ECameraTarget::OptionCam1),
              ECameraStatus::Closed);
    EXPECT_EQ(mCameraSwitchController.getCameraOpenStatus(ECameraTarget::OptionCam2),
              ECameraStatus::Closed);

    mCameraSwitchController.open();

    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraOpened, ECameraTarget::MainCam));

    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraOpened, ECameraTarget::OptionCam1));

    mCameraSwitchController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraOpened, ECameraTarget::OptionCam2));

    EXPECT_EQ(mCameraSwitchController.getCameraOpenStatus(ECameraTarget::MainCam),
              ECameraStatus::Opened);
    EXPECT_EQ(mCameraSwitchController.getCameraOpenStatus(ECameraTarget::OptionCam1),
              ECameraStatus::Opened);
    EXPECT_EQ(mCameraSwitchController.getCameraOpenStatus(ECameraTarget::OptionCam2),
              ECameraStatus::Opened);
}

TEST_F(CameraSwitchControllerTest, IgnitionOnWithReverseMode)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2);

    doStartCameraSystem();

    startDrvcCamera(CameraMode::REVERSE);

    stopMainCameraAutomatically(ECameraTarget::MainCam);

    startMainCameraIgnOn();
}

TEST_F(CameraSwitchControllerTest, CloseCameras)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_CHMSL, EOptionCamType::OC_AUX2);

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], close());
    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], close());
    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam2], close());

    mCameraSwitchController.close();
}

TEST_F(CameraSwitchControllerTest, GetMintanceControl)
{
    std::unique_ptr<MockICameraUnit> mCameraUnit = std::make_unique<MockICameraUnit>();
    std::shared_ptr<MockICameraMaintenanceCtrl> mCameraMaintance =
        std::make_shared<MockICameraMaintenanceCtrl>();
    EXPECT_CALL(*mCameraUnit.get(), getMaintenanceControl()).WillOnce(Return(mCameraMaintance));

    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_CHMSL, EOptionCamType::OC_AUX2);

    EXPECT_TRUE(mCameraSwitchController.putCamera(ECameraTarget::MainCam, std::move(mCameraUnit)));
    EXPECT_EQ(mCameraSwitchController.getMaintenanceControl(ECameraTarget::NONE), nullptr);
    EXPECT_NE(mCameraSwitchController.getMaintenanceControl(ECameraTarget::MainCam), nullptr);

    mCameraSwitchController.close();
}

TEST_F(CameraSwitchControllerTest, onTrailerDisplayNotification)
{
    TrailerDisplayViewData mTrailerDisplayViewData;

    mCameraSwitchController.onTrailerDisplayNotification(mTrailerDisplayViewData);
    mTrailerDisplayViewData.TrailerImageDefeatSts = ETrailerImageDefeat::PRESSED;

    mCameraSwitchController.onTrailerDisplayNotification(mTrailerDisplayViewData);
}

TEST_F(CameraSwitchControllerTest, StartCycleDRVC_SetUp_CHMSL)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_CHMSL);

    doStartCameraSystem();

    startDrvcCamera(CameraMode::MANUAL);

    pressOptionCameraOnDrvcCameraImage(ECameraTarget::OptionCam2);

    pressXButtonOnChmslCameraScreen(ECameraTarget::OptionCam2);
}

TEST_F(CameraSwitchControllerTest, StartStopFullCycleDRVC_SetUp_AUX_AUX)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2);

    doStartCameraSystem();

    pressOptionCameraOnAppDrawer(ECameraTarget::OptionCam1);

    pressOptionCameraOnOptionCameraImage(ECameraTarget::OptionCam2);

    pressXButtonOnAuxCameraScreenWhenItActivatedFromAppDrawer(ECameraTarget::OptionCam2);
}

TEST_F(CameraSwitchControllerTest, StartStopFullCycle_DRVC_AUX)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2);

    doStartCameraSystem();

    startDrvcCamera(CameraMode::MANUAL);

    pressOptionCameraOnDrvcCameraImage(ECameraTarget::OptionCam2);

    pressXButtonOnAuxCameraScreenWhenItActivatedFromDrvcCameraScreen(ECameraTarget::OptionCam2);

    stopMainCameraManually();
}

TEST_F(CameraSwitchControllerTest, StartStopFullCycle_DRVC_AUX2_AUX1)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2);

    doStartCameraSystem();

    startDrvcCamera(CameraMode::MANUAL);

    pressOptionCameraOnDrvcCameraImage(ECameraTarget::OptionCam2);

    pressOptionCameraOnOptionCameraImage(ECameraTarget::OptionCam1);

    pressXButtonOnAuxCameraScreenWhenItActivatedFromDrvcCameraScreen(ECameraTarget::OptionCam1);

    stopMainCameraManually();
}

TEST_F(CameraSwitchControllerTest, StartStopFullCycle_DRVC_AUX1_AUX2_blueScreen)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2);

    doStartCameraSystem();

    pressOptionCameraOnAppDrawer(ECameraTarget::OptionCam1);

    pressOptionCameraOnOptionCameraImage_blueScreen(ECameraTarget::OptionCam2);
}

TEST_F(CameraSwitchControllerTest, StartStopFullCycle_DRVC_CHMSL_AUX)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX2, EOptionCamType::OC_CHMSL);

    doStartCameraSystem();

    startDrvcCamera(CameraMode::MANUAL);

    pressOptionCameraOnDrvcCameraImage(ECameraTarget::OptionCam2);

    pressOptionCameraOnOptionCameraImage(ECameraTarget::OptionCam1);

    pressXButtonOnAuxCameraScreenWhenActivatedFromChmslOrTrailerCameraScreen(
        ECameraTarget::OptionCam1);

    pressXButtonOnChmslCameraScreen(ECameraTarget::OptionCam2);
}

TEST_F(CameraSwitchControllerTest, StartStopFullCycle_DRVC_AUX_CHMSL)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX2, EOptionCamType::OC_CHMSL);

    doStartCameraSystem();

    startDrvcCamera(CameraMode::MANUAL);

    pressOptionCameraOnDrvcCameraImage(ECameraTarget::OptionCam1);

    pressOptionCameraOnOptionCameraImage(ECameraTarget::OptionCam2);

    pressXButtonOnChmslCameraScreen(ECameraTarget::OptionCam2);
}

TEST_F(CameraSwitchControllerTest, StartStopFullCycleDRVC_SetUp_CHMSL_AUX)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX2, EOptionCamType::OC_CHMSL);

    doStartCameraSystem();

    pressOptionCameraOnAppDrawer(ECameraTarget::OptionCam2);

    pressOptionCameraOnOptionCameraImage(ECameraTarget::OptionCam1);

    pressXButtonOnAuxCameraScreenWhenActivatedFromChmslOrTrailerCameraScreen(
        ECameraTarget::OptionCam1);

    pressXButtonOnChmslCameraScreen(ECameraTarget::OptionCam2);
}

TEST_F(CameraSwitchControllerTest, StartStopFullCycle_ARVC_AUX_MANUAL)
{
    setUpCameras(CamType::CT_ARVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_NONE);

    doStartCameraSystem();

    startArvcCamera(CameraMode::MANUAL);

    pressOptionCameraOnArvcCameraImage();

    pressXButtonOnAuxCameraScreenWhenItActivatedFromArvcCameraScreen();

    stopMainCameraManually();
}

TEST_F(CameraSwitchControllerTest, StartManualStopAutomaticFullCycle_ARVC_AUX)
{
    setUpCameras(CamType::CT_ARVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_NONE);

    doStartCameraSystem();

    startArvcCamera(CameraMode::MANUAL);

    pressOptionCameraOnArvcCameraImage();

    stopMainCameraAutomatically(ECameraTarget::OptionCam1);
}

TEST_F(CameraSwitchControllerTest, StartStopFullCycle_ARVC_CHMSL)
{
    setUpCameras(CamType::CT_ARVC, EOptionCamType::OC_CHMSL, EOptionCamType::OC_NONE);

    doStartCameraSystem();

    startArvcCamera(CameraMode::MANUAL);

    pressOptionCameraOnArvcCameraImage();

    pressXButtonOnChmslCameraScreen(ECameraTarget::OptionCam1);
}

TEST_F(CameraSwitchControllerTest, StartCycleARVC_SetUp_CHMSL)
{
    setUpCameras(CamType::CT_ARVC, EOptionCamType::OC_CHMSL, EOptionCamType::OC_NONE);

    doStartCameraSystem();

    pressOptionCameraOnAppDrawer(ECameraTarget::OptionCam1);

    pressXButtonOnChmslCameraScreen(ECameraTarget::OptionCam1);
}

TEST_F(CameraSwitchControllerTest, StartCycleARVC_SetUp_AUX)
{
    setUpCameras(CamType::CT_ARVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_NONE);

    doStartCameraSystem();

    pressOptionCameraOnAppDrawer(ECameraTarget::OptionCam1);

    pressXButtonOnAuxCameraScreenWhenItActivatedFromAppDrawer(ECameraTarget::OptionCam1);
}

TEST_F(CameraSwitchControllerTest, StartStopFullCycle_ReverseOn_AUX_AUX_ReverseOff)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2);

    doStartCameraSystem();

    startDrvcCamera(CameraMode::REVERSE);

    pressOptionCameraOnDrvcCameraImage(ECameraTarget::OptionCam2);

    pressOptionCameraOnOptionCameraImage(ECameraTarget::OptionCam1);

    stopMainCameraAutomatically(ECameraTarget::OptionCam1);
}

TEST_F(CameraSwitchControllerTest, StartStopFullCycle_ReverseOn_AUX2_ReverseOff)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2);

    doStartCameraSystem();

    startDrvcCamera(CameraMode::REVERSE);

    pressOptionCameraOnDrvcCameraImage(ECameraTarget::OptionCam2);

    stopMainCameraAutomatically(ECameraTarget::OptionCam2);
}

TEST_F(CameraSwitchControllerTest, StartCycleDRVC_CHMSL_DRVC)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_CHMSL);

    doStartCameraSystem();

    startDrvcCamera(CameraMode::MANUAL);

    pressOptionCameraOnDrvcCameraImage(ECameraTarget::OptionCam2);

    startDrvcCameraOnOptionalCameraImage(ECameraTarget::OptionCam2, CameraMode::MANUAL);

    stopMainCameraManually();
}

TEST_F(CameraSwitchControllerTest, StartCycleDRVC_CHMSL_DRVC_Reverse)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_CHMSL);

    doStartCameraSystem();

    startDrvcCamera(CameraMode::MANUAL);

    pressOptionCameraOnDrvcCameraImage(ECameraTarget::OptionCam2);

    startDrvcCameraOnOptionalCameraImage(ECameraTarget::OptionCam2, CameraMode::REVERSE);

    stopMainCameraAutomatically(ECameraTarget::MainCam);
}

TEST_F(CameraSwitchControllerTest, StartCycleARVC_SetUp_AUX_ARVC_Reverse)
{
    setUpCameras(CamType::CT_ARVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_NONE);

    doStartCameraSystem();

    pressOptionCameraOnAppDrawer(ECameraTarget::OptionCam1);

    startArvcCameraOnOptionalCameraImage(ECameraTarget::OptionCam1, CameraMode::REVERSE);

    stopMainCameraAutomatically(ECameraTarget::MainCam);
}

TEST_F(CameraSwitchControllerTest, StartMainCameraBlueScreen)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_CHMSL);

    doStartCameraSystem();

    startMainCamBlueScreenByVideoInputStatus(CameraMode::MANUAL);
}

TEST_F(CameraSwitchControllerTest, StopStartMaintenanceIsSuccessful)
{
    setUpCameras(CamType::CT_DRVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_CHMSL);

    doStartCameraSystem();

    startDrvcCamera(CameraMode::REVERSE);

    mCameraSwitchController.onCameraEvent(InternalCameraEvent(
        ECameraEvent::ECameraStopStartMaintenanceIsSuccessful, ECameraTarget::MainCam));
}

TEST_F(CameraSwitchControllerTest, trailerIsPreviousForAUX)
{
    setUpCameras(CamType::CT_SVC, EOptionCamType::OC_TRAILER, EOptionCamType::OC_AUX2);

    doStartCameraSystem();

    startDrvcCamera(CameraMode::REVERSE);

    pressOptionCameraOnDrvcCameraImage(ECameraTarget::OptionCam1);

    pressOptionCameraOnOptionCameraImage(ECameraTarget::OptionCam2);

    pressXButtonOnAuxCameraScreenWhenActivatedFromChmslOrTrailerCameraScreen(
        ECameraTarget::OptionCam2);
}

TEST_F(CameraSwitchControllerTest,
       StartStopFullCycle_SVC_unitsStopped_isAllCamerasClosedReturnsTrue)
{
    setUpCameras(CamType::CT_SVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2);

    doStartCameraSystem();

    startDrvcCamera(CameraMode::MANUAL);

    stopMainCameraManually();

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], isUnitStopped()).WillRepeatedly(Return(true));
    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], isUnitStopped()).WillRepeatedly(Return(true));
    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam2], isUnitStopped()).WillRepeatedly(Return(true));

    EXPECT_EQ(mCameraSwitchController.isAllCamerasClosed(), true);
}

TEST_F(CameraSwitchControllerTest,
       StartStopFullCycle_SVC_unitsWasNotStopped_isAllCamerasClosedReturnsFalse)
{
    setUpCameras(CamType::CT_SVC, EOptionCamType::OC_AUX1, EOptionCamType::OC_AUX2);

    doStartCameraSystem();

    startDrvcCamera(CameraMode::MANUAL);

    EXPECT_CALL(*mUnits[ECameraTarget::MainCam], isUnitStopped()).WillRepeatedly(Return(false));
    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam1], isUnitStopped()).WillRepeatedly(Return(true));
    EXPECT_CALL(*mUnits[ECameraTarget::OptionCam2], isUnitStopped()).WillRepeatedly(Return(true));

    EXPECT_EQ(mCameraSwitchController.isAllCamerasClosed(), false);
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
