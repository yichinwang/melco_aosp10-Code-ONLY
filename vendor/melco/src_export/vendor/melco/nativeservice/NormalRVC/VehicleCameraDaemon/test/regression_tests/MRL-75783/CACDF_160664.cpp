/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

#include "Camera/CameraControl/CameraModeContext.h"
#include "Camera/EventQueue/MockIEventQueuePusher.h"

using ::testing::Mock;
using ::testing::Return;

using namespace com::mitsubishielectric::ahu::normalrvc;

class CACDF_160664 : public ::testing::Test {
protected:
    CACDF_160664()
        : mCameraModeContext{mQueue}
    {
    }

    std::shared_ptr<MockIEventQueuePusher<InternalCameraEvent>> mQueue =
        std::make_shared<MockIEventQueuePusher<InternalCameraEvent>>();

    CameraModeContext mCameraModeContext;
};

TEST_F(CACDF_160664, test)
{
    EXPECT_CALL(*mQueue, putEvent(InternalCameraEvent(ECameraEvent::ECameraStopChatteringActivated,
                                                      ECameraTarget::NONE)))
        .Times(0);

    mCameraModeContext.onShiftLeverPositionNotified(EShiftLeverPosition::REVERSE);
    mCameraModeContext.onChatteringActivated();
    mCameraModeContext.onShiftLeverPositionNotified(EShiftLeverPosition::PARK);
    mCameraModeContext.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraActivated, ECameraTarget::MainCam));
    mCameraModeContext.onCameraEvent(
        InternalCameraEvent(ECameraEvent::ECameraStarted, ECameraTarget::MainCam));
}
