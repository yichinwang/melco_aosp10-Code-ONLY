/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraEventSubscription/MockICameraEventSubscription.h"
#include "Camera/CameraHandler/MockICameraEventController.h"
#include "Camera/CameraHandler/MockIQCarCamVideoInputStatusProvider.h"
#include "Camera/CameraHandler/MockIQCarCamWrapper.h"
#include "Camera/CameraHandler/MockIVideoInputTypeProvider.h"
#include "Camera/SwitchController/MockICameraSwitchController.h"
#include "DTC/VideoInputChecker/VideoInputChecker.h"
#include <gtest/gtest.h>

namespace com::mitsubishielectric::ahu::normalrvc {

using namespace testing;

class CACDF_150221 : public testing::Test {
public:
    void SetUp() override
    {
        ASSERT_NE(mCameraSwitchController, nullptr);

        mVideoInputChecker = std::make_unique<VideoInputChecker>(
            ECameraTarget::MainCam, mMockIQCarCamVideoInputStatusProvider,
            mMockICameraEventController);

        mVideoCheckerCam2 = std::make_unique<VideoInputChecker>(
            ECameraTarget::OptionCam2, mMockIQCarCamVideoInputStatusProvider,
            mMockICamera2EventController);
    }

    void setUpVideoInputStatusListenerExpectations()
    {
        EXPECT_CALL(*mMockICameraEventController,
                    forceEventInternal(ECameraEvent::ECameraInputAvailable))
            .RetiresOnSaturation();

        EXPECT_CALL(*mMockICamera2EventController,
                    forceEventInternal(ECameraEvent::ECameraInputAvailable))
            .RetiresOnSaturation();

        EXPECT_CALL(*mMockICamera2EventController,
                    forceEventInternal(ECameraEvent::ECameraInputAvailable))
            .RetiresOnSaturation();
    }

    void setUpSequence()
    {
        EXPECT_CALL(*mCameraSwitchController, getTargetCamera())
            .WillRepeatedly(Return(ECameraTarget::MainCam));

        setUpVideoInputStatusListenerExpectations();

        EXPECT_CALL(*mMockIQCarCamVideoInputStatusProvider, getVideoInputStatus())
            .Times(AtLeast(1))
            .WillRepeatedly(Return(VideoInputStatus::AVAILABLE))
            .RetiresOnSaturation();

        mVideoInputChecker->onCameraEvent(ECameraEvent::ECameraStarted);

        mVideoInputChecker->onCameraEvent(ECameraEvent::ECameraStopped);

        mVideoCheckerCam2->onCameraEvent(ECameraEvent::ECameraStarted);

        mVideoInputChecker->onCameraEvent(ECameraEvent::ECameraStopped);

        mVideoCheckerCam2->onCameraEvent(ECameraEvent::ECameraStopped);

        mVideoCheckerCam2->onCameraEvent(ECameraEvent::ECameraStarted);
    }

    MockICameraEventSubscription mCameraEventSubscription;
    std::shared_ptr<MockICameraSwitchController> mCameraSwitchController{
        new MockICameraSwitchController};

    std::shared_ptr<MockIQCarCamVideoInputStatusProvider> mMockIQCarCamVideoInputStatusProvider{
        std::make_shared<MockIQCarCamVideoInputStatusProvider>()};

    std::shared_ptr<MockICameraEventController> mMockICameraEventController{
        std::make_shared<MockICameraEventController>()};

    std::shared_ptr<MockICameraEventController> mMockICamera2EventController{
        std::make_shared<MockICameraEventController>()};

    std::unique_ptr<VideoInputChecker> mVideoInputChecker;
    std::unique_ptr<VideoInputChecker> mVideoCheckerCam2;
};

TEST_F(CACDF_150221, sequence) { setUpSequence(); }

}  // namespace com::mitsubishielectric::ahu::normalrvc
