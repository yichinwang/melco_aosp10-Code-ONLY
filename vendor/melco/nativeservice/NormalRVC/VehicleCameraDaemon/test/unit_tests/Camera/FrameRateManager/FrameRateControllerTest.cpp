/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/FrameRateManager/FrameRateController.h"
#include "Camera/EventQueue/EventTypes/CameraRequest.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"
#include "Camera/SwitchController/MockITargetCameraProvider.h"

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using ::testing::Return;

class FrameRateControllerTest : public ::testing::Test {
protected:
    std::shared_ptr<MockITargetCameraProvider> mTargetCameraProvider{new MockITargetCameraProvider};
    std::shared_ptr<MockIEventQueuePusher<CameraRequest>> mEventQueuePusher =
        std::make_shared<MockIEventQueuePusher<CameraRequest>>();
    FrameRateController mFrameRateController{mEventQueuePusher, mTargetCameraProvider};
};

TEST_F(FrameRateControllerTest, onVideoInputStatusChange_UnavailableStatus)
{
    EXPECT_CALL(*mTargetCameraProvider, getTargetCamera()).WillOnce(Return(ECameraTarget::MainCam));
    EXPECT_CALL(*mEventQueuePusher,
                putEvent(CameraRequest(ECameraRequests::ECameraPauseFrame, ECameraTarget::MainCam)))
        .Times(1);

    mFrameRateController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam));
}

TEST_F(FrameRateControllerTest, onVideoInputStatusChange_UnavailableStatusAndAvailable)
{
    EXPECT_CALL(*mTargetCameraProvider, getTargetCamera()).WillOnce(Return(ECameraTarget::MainCam));
    EXPECT_CALL(*mEventQueuePusher,
                putEvent(CameraRequest(ECameraRequests::ECameraPauseFrame, ECameraTarget::MainCam)))
        .Times(1);

    mFrameRateController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam));

    EXPECT_CALL(*mTargetCameraProvider, getTargetCamera()).WillOnce(Return(ECameraTarget::MainCam));

    EXPECT_CALL(*mEventQueuePusher, putEvent(CameraRequest(ECameraRequests::ECameraResumeFrame,
                                                           ECameraTarget::MainCam)))
        .Times(1);

    mFrameRateController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraInputAvailable, ECameraTarget::MainCam));
}

TEST_F(FrameRateControllerTest, onVideoInputStatusChange_AvailableStatusWithOutUnavailable)
{
    EXPECT_CALL(*mTargetCameraProvider, getTargetCamera()).WillOnce(Return(ECameraTarget::MainCam));

    EXPECT_CALL(*mEventQueuePusher, putEvent(CameraRequest(ECameraRequests::ECameraResumeFrame,
                                                           ECameraTarget::MainCam)))
        .Times(0);

    mFrameRateController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraInputAvailable, ECameraTarget::MainCam));
}

TEST_F(FrameRateControllerTest, onVideoInputStatusChange_UnavailableStatusTwice)
{
    EXPECT_CALL(*mTargetCameraProvider, getTargetCamera()).WillOnce(Return(ECameraTarget::MainCam));
    EXPECT_CALL(*mEventQueuePusher,
                putEvent(CameraRequest(ECameraRequests::ECameraPauseFrame, ECameraTarget::MainCam)))
        .Times(1);

    mFrameRateController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam));

    EXPECT_CALL(*mTargetCameraProvider, getTargetCamera()).WillOnce(Return(ECameraTarget::MainCam));
    EXPECT_CALL(*mEventQueuePusher,
                putEvent(CameraRequest(ECameraRequests::ECameraPauseFrame, ECameraTarget::MainCam)))
        .Times(0);

    mFrameRateController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam));
}

TEST_F(FrameRateControllerTest, onVideoInputStatusChange_UnavailableAndUndefinedStatus)
{
    EXPECT_CALL(*mTargetCameraProvider, getTargetCamera()).WillOnce(Return(ECameraTarget::MainCam));
    EXPECT_CALL(*mEventQueuePusher,
                putEvent(CameraRequest(ECameraRequests::ECameraPauseFrame, ECameraTarget::MainCam)))
        .Times(1);

    mFrameRateController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam));

    EXPECT_CALL(*mTargetCameraProvider, getTargetCamera()).WillOnce(Return(ECameraTarget::MainCam));
    EXPECT_CALL(*mEventQueuePusher,
                putEvent(CameraRequest(ECameraRequests::ECameraPauseFrame, ECameraTarget::MainCam)))
        .Times(0);

    mFrameRateController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam));
}

TEST_F(FrameRateControllerTest, onVideoInputStatusChange_InvalidCamera)
{
    EXPECT_CALL(*mTargetCameraProvider, getTargetCamera()).Times(0);
    EXPECT_CALL(*mEventQueuePusher,
                putEvent(CameraRequest(ECameraRequests::ECameraPauseFrame, ECameraTarget::MainCam)))
        .Times(0);

    EXPECT_CALL(*mEventQueuePusher, putEvent(CameraRequest(ECameraRequests::ECameraResumeFrame,
                                                           ECameraTarget::MainCam)))
        .Times(0);

    mFrameRateController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraInputUnavailable, ECameraTarget::NONE));
}

TEST_F(FrameRateControllerTest, onVideoInputStatusChange_TargetProviderNull)
{
    EXPECT_CALL(*mTargetCameraProvider, getTargetCamera()).Times(0);
    EXPECT_CALL(*mEventQueuePusher,
                putEvent(CameraRequest(ECameraRequests::ECameraPauseFrame, ECameraTarget::MainCam)))
        .Times(0);

    EXPECT_CALL(*mEventQueuePusher, putEvent(CameraRequest(ECameraRequests::ECameraResumeFrame,
                                                           ECameraTarget::MainCam)))
        .Times(0);
    mTargetCameraProvider.reset();

    mFrameRateController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam));
}

TEST_F(FrameRateControllerTest, onVideoInputStatusChange_WrongTargetCamera)
{
    EXPECT_CALL(*mTargetCameraProvider, getTargetCamera()).WillOnce(Return(ECameraTarget::MainCam));
    EXPECT_CALL(*mEventQueuePusher,
                putEvent(CameraRequest(ECameraRequests::ECameraPauseFrame, ECameraTarget::MainCam)))
        .Times(0);

    EXPECT_CALL(*mEventQueuePusher, putEvent(CameraRequest(ECameraRequests::ECameraResumeFrame,
                                                           ECameraTarget::OptionCam1)))
        .Times(0);

    mFrameRateController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraInputUnavailable, ECameraTarget::OptionCam1));
}

TEST_F(FrameRateControllerTest,
       onVideoInputStatusChange_UnavailableStatusForMainCameraAndAvailableOption)
{
    EXPECT_CALL(*mTargetCameraProvider, getTargetCamera()).WillOnce(Return(ECameraTarget::MainCam));
    EXPECT_CALL(*mEventQueuePusher,
                putEvent(CameraRequest(ECameraRequests::ECameraPauseFrame, ECameraTarget::MainCam)))
        .Times(1);

    mFrameRateController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraInputUnavailable, ECameraTarget::MainCam));

    EXPECT_CALL(*mTargetCameraProvider, getTargetCamera())
        .WillOnce(Return(ECameraTarget::OptionCam1));

    EXPECT_CALL(*mEventQueuePusher, putEvent(CameraRequest(ECameraRequests::ECameraResumeFrame,
                                                           ECameraTarget::OptionCam1)))
        .Times(0);

    mFrameRateController.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraInputAvailable, ECameraTarget::OptionCam1));
}

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
