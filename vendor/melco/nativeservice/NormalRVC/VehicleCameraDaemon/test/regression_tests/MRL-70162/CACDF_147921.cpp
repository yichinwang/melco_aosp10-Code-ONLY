/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraHandler/MockICameraEventController.h"
#include "Camera/CameraHandler/MockIQCarCamVideoInputStatusProvider.h"
#include "Camera/CameraHandler/MockIQCarCamWrapper.h"
#include "Camera/CameraHandler/MockIVideoInputTypeProvider.h"
#include "Camera/SwitchController/MockICameraSwitchController.h"
#include "DTC/VideoInputChecker/VideoInputChecker.h"
#include <gtest/gtest.h>

namespace com {
namespace mitsubishielectric {
namespace ahu {
namespace normalrvc {

using namespace testing;

class CACDF_147921 : public testing::Test {
public:
    void SetUp() override
    {
        ASSERT_NE(mCameraSwitchController, nullptr);
        mVideoInputChecker = std::make_unique<VideoInputChecker>(
            ECameraTarget::MainCam, mMockIQCarCamVideoInputStatusProvider,
            mMockICameraEventController);
    }

    void setUpSequence()
    {
        EXPECT_CALL(*mCameraSwitchController, getTargetCamera())
            .WillRepeatedly(Return(ECameraTarget::MainCam));

        EXPECT_CALL(*mMockIQCarCamVideoInputStatusProvider, getVideoInputStatus())
            .Times(AtLeast(1))
            .WillRepeatedly(Return(VideoInputStatus::AVAILABLE));

        EXPECT_CALL(*mMockICameraEventController,
                    forceEventInternal(ECameraEvent::ECameraInputAvailable));

        mVideoInputChecker->onCameraEvent(ECameraEvent::ECameraStarted);

        EXPECT_CALL(*mMockICameraEventController,
                    forceEventInternal(ECameraEvent::ECameraInputUnavailable));

        mVideoInputChecker->onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, QCARCAM_INPUT_SIGNAL_LOST);

        EXPECT_CALL(*mMockICameraEventController,
                    forceEventInternal(ECameraEvent::ECameraInputAvailable));

        mVideoInputChecker->onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, QCARCAM_INPUT_SIGNAL_VALID);

        mVideoInputChecker->onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, QCARCAM_INPUT_SIGNAL_LOST);
        mVideoInputChecker->onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, QCARCAM_INPUT_SIGNAL_VALID);
        mVideoInputChecker->onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, QCARCAM_INPUT_SIGNAL_LOST);
        mVideoInputChecker->onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, QCARCAM_INPUT_SIGNAL_VALID);

        EXPECT_CALL(*mMockICameraEventController,
                    forceEventInternal(ECameraEvent::ECameraInputAvailable));
        mVideoInputChecker->onCameraEvent(ECameraEvent::ECameraStopStartMaintenanceIsSuccessful);

        EXPECT_CALL(*mMockICameraEventController,
                    forceEventInternal(ECameraEvent::ECameraInputUnavailable));

        mVideoInputChecker->onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, QCARCAM_INPUT_SIGNAL_LOST);

        EXPECT_CALL(*mMockICameraEventController,
                    forceEventInternal(ECameraEvent::ECameraInputAvailable));

        mVideoInputChecker->onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, QCARCAM_INPUT_SIGNAL_VALID);

        mVideoInputChecker->onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, QCARCAM_INPUT_SIGNAL_LOST);
        mVideoInputChecker->onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, QCARCAM_INPUT_SIGNAL_VALID);
        mVideoInputChecker->onQCarCamEvent(QCARCAM_EVENT_INPUT_SIGNAL, QCARCAM_INPUT_SIGNAL_LOST);

        EXPECT_CALL(*mMockICameraEventController,
                    forceEventInternal(ECameraEvent::ECameraInputUnavailable));

        mVideoInputChecker->onCameraEvent(ECameraEvent::ECameraStopStartMaintenanceIsSuccessful);
    }

    std::shared_ptr<MockICameraSwitchController> mCameraSwitchController{
        new MockICameraSwitchController};

    std::shared_ptr<MockIQCarCamVideoInputStatusProvider> mMockIQCarCamVideoInputStatusProvider{
        std::make_shared<MockIQCarCamVideoInputStatusProvider>()};

    std::shared_ptr<MockICameraEventController> mMockICameraEventController{
        std::make_shared<MockICameraEventController>()};

    std::unique_ptr<VideoInputChecker> mVideoInputChecker;
};

TEST_F(CACDF_147921, sequence) { setUpSequence(); }

}  // namespace normalrvc
}  // namespace ahu
}  // namespace mitsubishielectric
}  // namespace com
