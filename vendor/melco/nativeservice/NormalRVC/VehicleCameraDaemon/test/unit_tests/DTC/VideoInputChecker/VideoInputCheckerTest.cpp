/*
 * COPYRIGHT (C) 2023 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "DTC/VideoInputChecker/VideoInputChecker.h"
#include "Camera/CameraHandler/MockICameraEventController.h"
#include "Camera/CameraHandler/MockIQCarCamVideoInputStatusProvider.h"

#include <gtest/gtest.h>

using ::testing::_;
using ::testing::Return;

namespace com::mitsubishielectric::ahu::normalrvc {

class VideoInputCheckerTest : public ::testing::Test {
public:
    VideoInputCheckerTest() {}

protected:
    std::shared_ptr<MockIQCarCamVideoInputStatusProvider> mMockIQCarCamVideoInputStatusProvider{
        std::make_shared<MockIQCarCamVideoInputStatusProvider>()};

    std::shared_ptr<MockICameraEventController> mMockICameraEventController{
        std::make_shared<MockICameraEventController>()};
};

TEST_F(VideoInputCheckerTest, notActivatedCameraFailsAndRestore)
{
    VideoInputChecker mVideoInputChecker{
        ECameraTarget::MainCam, mMockIQCarCamVideoInputStatusProvider, mMockICameraEventController};

    EXPECT_CALL(*mMockICameraEventController, forceEventInternal(_)).Times(0);

    EXPECT_EQ(VideoInputStatus::UNDEFINED, mVideoInputChecker.getVideoInputStatus());
    mVideoInputChecker.onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, 1);
    mVideoInputChecker.onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, 0);
}

TEST_F(VideoInputCheckerTest, StartedCameraFailsAndRestore)
{
    VideoInputChecker mVideoInputChecker{
        ECameraTarget::MainCam, mMockIQCarCamVideoInputStatusProvider, mMockICameraEventController};

    {
        ::testing::InSequence sequence;

        EXPECT_CALL(*mMockICameraEventController,
                    forceEventInternal(ECameraEvent::ECameraInputAvailable));

        EXPECT_CALL(*mMockICameraEventController,
                    forceEventInternal(ECameraEvent::ECameraInputUnavailable))
            .Times(1);
        EXPECT_CALL(*mMockICameraEventController,
                    forceEventInternal(ECameraEvent::ECameraInputAvailable))
            .Times(2);
    }

    EXPECT_CALL(*mMockIQCarCamVideoInputStatusProvider, getVideoInputStatus())
        .WillOnce(Return(VideoInputStatus::AVAILABLE));

    EXPECT_EQ(VideoInputStatus::UNDEFINED, mVideoInputChecker.getVideoInputStatus());

    mVideoInputChecker.onCameraEvent(ECameraEvent::ECameraActivated);
    mVideoInputChecker.onCameraEvent(ECameraEvent::ECameraStarted);

    mVideoInputChecker.onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, 1);

    EXPECT_EQ(VideoInputStatus::UNAVAILABLE, mVideoInputChecker.getVideoInputStatus());

    mVideoInputChecker.onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, 0);
    mVideoInputChecker.onCameraEvent(ECameraEvent::ECameraStopStartMaintenanceIsSuccessful);

    EXPECT_EQ(VideoInputStatus::AVAILABLE, mVideoInputChecker.getVideoInputStatus());
}

TEST_F(VideoInputCheckerTest, StartedCameraFailsAndRestore_NONE)
{
    VideoInputChecker mVideoInputChecker{ECameraTarget::NONE, mMockIQCarCamVideoInputStatusProvider,
                                         mMockICameraEventController};

    EXPECT_CALL(*mMockICameraEventController, forceEventInternal(_)).Times(0);

    EXPECT_EQ(VideoInputStatus::UNDEFINED, mVideoInputChecker.getVideoInputStatus());

    EXPECT_CALL(*mMockIQCarCamVideoInputStatusProvider, getVideoInputStatus())
        .WillOnce(Return(VideoInputStatus::UNAVAILABLE));

    mVideoInputChecker.onCameraEvent(ECameraEvent::ECameraActivated);
    mVideoInputChecker.onCameraEvent(ECameraEvent::ECameraStarted);

    mVideoInputChecker.onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, 1);

    EXPECT_EQ(VideoInputStatus::UNDEFINED, mVideoInputChecker.getVideoInputStatus());

    mVideoInputChecker.onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, 0);
    mVideoInputChecker.onCameraEvent(ECameraEvent::ECameraStopStartMaintenanceIsSuccessful);

    EXPECT_EQ(VideoInputStatus::UNDEFINED, mVideoInputChecker.getVideoInputStatus());
}

TEST_F(VideoInputCheckerTest, StartedCameraFailsAndStops)
{
    VideoInputChecker mVideoInputChecker{
        ECameraTarget::MainCam, mMockIQCarCamVideoInputStatusProvider, mMockICameraEventController};

    {
        ::testing::InSequence sequence;
        EXPECT_CALL(*mMockICameraEventController,
                    forceEventInternal(ECameraEvent::ECameraInputAvailable));

        EXPECT_CALL(*mMockICameraEventController,
                    forceEventInternal(ECameraEvent::ECameraInputUnavailable))
            .Times(1);
    }

    EXPECT_EQ(VideoInputStatus::UNDEFINED, mVideoInputChecker.getVideoInputStatus());

    EXPECT_CALL(*mMockIQCarCamVideoInputStatusProvider, getVideoInputStatus())
        .WillOnce(Return(VideoInputStatus::AVAILABLE));

    mVideoInputChecker.onCameraEvent(ECameraEvent::ECameraActivated);
    mVideoInputChecker.onCameraEvent(ECameraEvent::ECameraStarted);

    mVideoInputChecker.onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, 1);

    mVideoInputChecker.onCameraEvent(ECameraEvent::ECameraInputUnavailable);

    EXPECT_EQ(VideoInputStatus::UNAVAILABLE, mVideoInputChecker.getVideoInputStatus());

    mVideoInputChecker.onCameraEvent(ECameraEvent::ECameraDeactivated);
    mVideoInputChecker.onCameraEvent(ECameraEvent::ECameraStopped);
    mVideoInputChecker.onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, 0);

    EXPECT_EQ(VideoInputStatus::UNDEFINED, mVideoInputChecker.getVideoInputStatus());
}

}  // namespace com::mitsubishielectric::ahu::normalrvc
